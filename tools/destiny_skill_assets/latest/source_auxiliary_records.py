"""Exact source prefixes consumed by Work23/33/39 lifecycle readers."""
import struct
from trace_player import array


def snapshot(data, at, runtime, kind, sequence, work):
    work_bytes = {23: 256, 33: 304, 39: 64}[kind]
    runtime_bytes = 96 if kind == 39 else 40
    if at < 0 or runtime < 0 or at + work_bytes > len(data) or runtime + runtime_bytes > len(data):
        raise ValueError('Incomplete original auxiliary source record')
    result = dict(original_work=data[at:at + work_bytes].hex(),
                  original_runtime=data[runtime:runtime + runtime_bytes].hex())
    if kind == 39:
        # Keep the original curves independently of the64-byte prefix. These
        # two selected sources use the same proven constant opacity branch;
        # a different curve requires its real live evaluator, never a default.
        from hud_transition import decode_scalar_curve
        curves = []
        for relative in (0x40, 0x88, 0xD0):
            offset = at + relative
            decoded = decode_scalar_curve(data, offset, 'latest', input_names=['age', 'bound'])
            code = bytes(data[p] for p in array(data, offset, 1))
            constants = [[f'{v:08X}' for v in struct.unpack_from('<4I', data, p)] for p in array(data, offset + 16, 16)]
            refs = [struct.unpack_from('<I', data, p)[0] for p in array(data, offset + 48, 4)]
            if code != bytes.fromhex('42004c00') or refs or constants != [['3F800000'] * 4] or decoded['expression'] != dict(op='constant', value=[1.] * 4):
                raise ValueError('Selected Work39 opacity needs its actual live curve consumer')
            curves.append(dict(relative_offset=relative, source_offset=offset, source_raw72=data[offset:offset + 72].hex(),
                               bytecode=code.hex(), constant_bits=constants, bound_references=refs, expression=decoded['expression']))
        fades = [struct.unpack_from('<I', data, at + x)[0] for x in (0x80, 0xC8)]
        flags = struct.unpack_from('<I', data, at + 8)[0]
        # 1F04B1/1646F80 and 1F0509/1F0535 consume these curves and
        # fade fields, not the generic Work+8 flags. Keep those flags for
        # their timeline consumer instead of narrowing opacity to flags=0.
        if fades != [0, 0]:
            raise ValueError('Selected Work39 requires its actual fade consumer')
        result['owned_frame_opacity_contract'] = dict(schema=1, policy='SOURCE_WORK39_CONSTANT_CURVES', value=1., constant_bits='3F800000',
            source_sequence=sequence, source_work=work, definition_offset=at, curve_offsets=[64, 136, 208], curves=curves,
            fade_offsets=[128, 200], fade_bits=['00000000', '00000000'], source_flags_bits=f'{flags:08X}')
    return result
