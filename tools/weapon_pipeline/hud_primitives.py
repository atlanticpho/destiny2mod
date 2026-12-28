"""Typed CUI primitive bindings, traced through the SK2999 line-art consumer.

This decodes expression ownership. It does not assign hip/sprint states or
claim that the downstream GPU blend/coverage shader has been reproduced.
"""
import struct
from hud_graphics import typed, evaluate, f32


def primitives(data, expression_count):
    origins = set(typed(data, 0x30, 16, 0x80803bdd))
    styles = set(typed(data, 0x50, 16, 0x80803be4))
    points = set(typed(data, 0x60, 16, 0x80803bdd))

    def index(at):
        value = struct.unpack_from('<Q', data, at)[0]
        if value >= expression_count:
            raise ValueError(f'CUI primitive expression outside table at {at:#x}')
        return value

    def pair(at, arena, optional=False):
        relative = struct.unpack_from('<q', data, at)[0]
        if not relative and optional: return None
        dest = at + relative
        if dest not in arena:
            raise ValueError(f'CUI primitive pointer outside its typed arena at {at:#x}')
        return dict(offset=dest, expression_indices=[index(dest), index(dest+8)])

    result = []
    for header, width, schema, kind in [(0x10, 72, 0x80803bd8, 'line_segment'),
                                        (0x20, 56, 0x80803bd7, 'radial_quad')]:
        for at in typed(data, header, width, schema):
            style = pair(at+0x20, styles)
            row = dict(offset=at, schema=f'{schema:08X}', kind=kind,
                       origin=pair(at, origins), style=style,
                       thickness_expression=style['expression_indices'][0],
                       opacity_expression=style['expression_indices'][1],
                       rotation_degrees_expression=index(at+0x10),
                       mirror_x=data[at+8] != 0, mirror_y=data[at+9] != 0,
                       symmetry_raw=struct.unpack_from('<I', data, at+12)[0],
                       image_container=struct.unpack_from('<I', data, at+24)[0])
            if kind == 'line_segment':
                row.update(previous=pair(at+0x28, points, True),
                           start=pair(at+0x30, points), end=pair(at+0x38, points),
                           following=pair(at+0x40, points, True))
            else:
                row.update(half_extent=pair(at+0x28, points), size_mode_raw=data[at+0x30])
            result.append(row)
    return dict(pixel_alignment_raw=struct.unpack_from('<b', data, 10)[0],
                primitives=result, downstream_draw_semantics_verified=False)


def parameters(program, inputs, *, viewport_extent=720):
    """Evaluate source bindings with explicit inputs; no implicit gameplay defaults."""
    if program['primitive_bindings'].get('status') != 'decoded':
        raise ValueError('Unsupported CUI primitive bindings')
    values = [evaluate(row, inputs, reference_extent=program['reference_extent'],
                       viewport_extent=viewport_extent) for row in program['expressions']]
    rows = []
    for row in program['primitive_bindings']['primitives']:
        result = {key:row[key] for key in ('offset','kind','mirror_x','mirror_y','symmetry_raw','image_container')}
        result.update(thickness=values[row['thickness_expression']],
                      opacity=values[row['opacity_expression']],
                      rotation_degrees=values[row['rotation_degrees_expression']])
        for key in ('origin', 'previous', 'start', 'end', 'following', 'half_extent'):
            if key in row:
                binding = row[key]
                result[key] = None if binding is None else [values[i] for i in binding['expression_indices']]
        if row['kind'] == 'radial_quad':
            result['size_mode_raw'] = row['size_mode_raw']
            # Native 01648D0F: mode zero expands both extents by half thickness.
            expansion = f32(result['thickness']*0.5) if not row['size_mode_raw'] else 0
            result['expanded_half_extent'] = [f32(v+expansion) for v in result['half_extent']]
        rows.append(result)
    return rows
