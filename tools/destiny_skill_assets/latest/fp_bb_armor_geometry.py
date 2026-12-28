"""Export current FP armor segmentation without modifying armor or animation.

Public API:
    geometry = load_armor_geometry(gauntlets_json, assets_root=None)
    part = geometry['parts']['right']['hand']  # upper / forearm / hand
    element = bb_mesh(part, width, height, texture_index=0)
    report = validate_geometry(geometry)

Each part contains Java-order ``local_quads`` of 8-component vertices
``x,y,z,u,v,nx,ny,nz`` in MC blocks, its original bind origin and BB pivot.
``bb_mesh`` returns one editable Blockbench mesh element. Its origin is zero;
vertices are absolute bind coordinates ``bb_pivot + D * localMC * 16``, matching
the existing weapon BB exporter. Attach its UUID to the corresponding existing
Geometry group. Upper/forearm/hand pivots are [0,0,0]/[0,-4,0]/[0,-8,0].

Do not additionally translate the mesh by its pivot. This helper does NOT bake
HandGeometry's +/-90deg rotation, animation scale, source Hand R or camera.
The parent exporter owns those groups, textures and camera.

UVs in armor JSON are already baked normalized top-left texture coordinates.
Multiply U/V by the PNG width/height, without a V flip. ``texture_asset`` exposes
the real PNG path, dimensions and SHA for the parent to embed; no files are
written here. D=diag(1,-1,-1) has determinant +1. The source quad order is kept
in local_quads, but BB faces are oriented to their supplied outward normal
(reversing vertex references AND their UV bindings when necessary).

Segmentation reproduces NativeGuardianFPGeometry.java: current source-specific
central origins +/-1px, upper0, elbow4, wrist8; clipping keeps original surfaces
and does not invent caps. Brave/Techsec's EXACT 7.94..10px palm box is retained
as a complete hand only when all six original faces occur exactly once.

The current renderer draws ``continuous_forearms`` instead of the historical
split forearm/hand parts: every original lower face, rebased at the elbow, is
kept once and follows the lower-arm rotation. The source Hand bone remains a
semantic grip frame and has no independent visible surface.

CLI ``--check-defaults`` validates Brave Titan male and Daring Hunter male,
both arms, prints JSON only and never writes evidence or a BB project.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import math
from pathlib import Path
import struct
import uuid

ROOT = Path(__file__).resolve().parents[3]
ASSETS = ROOT / 'src/main/resources/assets'
JAVA_CONTRACT = 'src/main/java/com/atlanticpho/destiny2mod/client/render/armor/NativeGuardianFPGeometry.java'
PIXEL = 1 / 16
EPSILON = struct.unpack('<f', struct.pack('<f', 1e-6))[0]
BB_PIVOTS = {'upper': [0, 0, 0], 'forearm': [0, -4, 0], 'hand': [0, -8, 0]}
ADMITTED = {f'textures/armor/{style}/{sex}.png'
            for style in ('brave_titan', 'techsec', 'daring_hunter', 'wise_warlock')
            for sex in ('male', 'female')}


def _f(value):
    return struct.unpack('<f', struct.pack('<f', value))[0]


def _sub(a, b):
    return [a[i] - b[i] for i in range(3)]


def _dot(a, b):
    return sum(x * y for x, y in zip(a, b))


def _cross(a, b):
    return [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]


def _normal(vertices):
    # Newell's area vector also handles clipped quads with a collinear edge.
    return [sum((a[(i+1) % 3]-b[(i+1) % 3])*(a[(i+2) % 3]+b[(i+2) % 3])
                for a, b in zip(vertices, vertices[1:]+vertices[:1])) for i in range(3)]


def _area(vertices):
    return math.sqrt(_dot(_normal(vertices), _normal(vertices))) / 2


def _lerp(a, b, t):
    return _f(a + _f(_f(b-a)*t))


def _intersection(a, b, plane):
    denominator = _f(b[1]-a[1])
    t = 0 if denominator == 0 else _f(_f(plane-a[1])/denominator)
    t = min(1, max(0, t))
    value = [_lerp(x, y, t) for x, y in zip(a, b)]
    value[1] = plane
    squared = _f(_f(_f(value[5]*value[5])+_f(value[6]*value[6]))+_f(value[7]*value[7]))
    length = _f(math.sqrt(squared))
    value[5:8] = [_f(n/length) for n in value[5:8]] if length > 1e-8 else a[5:8]
    return value


def _same(a, b):
    return all(abs(_f(x-y)) < EPSILON for x, y in zip(a, b))


def _clip(polygon, plane, below):
    def inside(v):
        return v[1] <= _f(plane+EPSILON) if below else v[1] >= _f(plane-EPSILON)
    result = []
    a = polygon[-1]
    a_inside = inside(a)
    for b in polygon:
        b_inside = inside(b)
        if a_inside != b_inside:
            result.append(_intersection(a, b, plane))
        if b_inside:
            result.append(b)
        a, a_inside = b, b_inside
    for i in range(len(result)-1, 0, -1):
        if _same(result[i], result[i-1]):
            result.pop(i)
    if len(result) > 1 and _same(result[0], result[-1]):
        result.pop()
    return result


def _palm_face(quad, hand_origin):
    radius = _f(_f(2.04)*PIXEL)
    low = [_f(hand_origin[0]-radius), _f(_f(7.94)*PIXEL), -radius]
    high = [_f(hand_origin[0]+radius), _f(10*PIXEL), radius]
    corners = 0
    for vertex in quad:
        corner = 0
        for axis in range(3):
            if abs(_f(vertex[axis]-low[axis])) <= EPSILON:
                continue
            if abs(_f(vertex[axis]-high[axis])) <= EPSILON:
                corner |= 1 << axis
            else:
                return -1
        if corners & (1 << corner):
            return -1
        corners |= 1 << corner
    for axis in range(3):
        for side in range(2):
            plane = sum(1 << c for c in range(8) if ((c >> axis) & 1) == side)
            if corners == plane:
                return axis*2+side
    return -1


def _quads(polygon):
    if len(polygon) < 3:
        return []
    if len(polygon) == 4:
        return [polygon]
    return [[polygon[0], polygon[i], polygon[i+1], polygon[i+1]]
            for i in range(1, len(polygon)-1)]


def _texture_asset(resource, assets_root):
    namespace, relative = resource.split(':', 1)
    path = assets_root / namespace / relative
    data = path.read_bytes()
    if data[:8] != b'\x89PNG\r\n\x1a\n' or data[12:16] != b'IHDR':
        raise ValueError(f'Expected a PNG armor texture: {path}')
    width, height = struct.unpack('>II', data[16:24])
    return dict(resource=resource, path=str(path.resolve()), width=width, height=height,
                sha256=hashlib.sha256(data).hexdigest())


def load_armor_geometry(path, assets_root=None):
    """Read one current gauntlets JSON and return both arms' three rigid parts."""
    path = Path(path)
    assets_root = Path(assets_root) if assets_root is not None else ASSETS
    raw = path.read_bytes()
    data = json.loads(raw.decode('utf-8-sig'))
    namespace, texture_path = data['texture'].split(':', 1)
    if namespace != 'destiny2mod' or texture_path not in ADMITTED:
        raise ValueError('No source-specific currentBind for ' + data['texture'])
    sides = {}
    for side in ('left', 'right'):
        x = PIXEL if side == 'left' else -PIXEL
        origins = {'upper': [x, 0, 0], 'forearm': [x, 4*PIXEL, 0], 'hand': [x, 8*PIXEL, 0]}
        parts = {part: dict(side=side, segment=part, source_origin_blocks=origin,
                           bb_pivot=BB_PIVOTS[part].copy(), local_quads=[], provenance=[])
                 for part, origin in origins.items()}
        source = []
        for batch_index, batch in enumerate(data['batches']):
            if batch['bone'] != side+'_arm' or batch.get('segment') not in ('upper', 'lower'):
                continue
            values = list(map(_f, batch['vertices']))
            if len(values) % 32:
                raise ValueError('Incomplete armor quad')
            for offset in range(0, len(values), 32):
                quad = [values[i:i+8] for i in range(offset, offset+32, 8)]
                source.append(dict(batch=batch_index, quad=offset//32, segment=batch['segment'], vertices=quad))
        if not source:
            raise ValueError('Missing arm geometry: ' + side)
        palm_faces = [0]*6
        if texture_path.startswith(('textures/armor/brave_titan/', 'textures/armor/techsec/')):
            for item in source:
                face = _palm_face(item['vertices'], origins['hand']) if item['segment'] == 'lower' else -1
                if face >= 0:
                    palm_faces[face] += 1
        whole_palm = all(count == 1 for count in palm_faces)
        diagnostics = dict(sourceUpperQuads=0, sourceLowerQuads=0, wristCoplanarQuads=0,
                           wristStraddlingQuads=0, forearmQuads=0, handQuads=0, sourceOwnedHandQuads=0)
        plane = origins['hand'][1]

        def emit(part, polygon, item, kind):
            for quad in _quads(polygon):
                origin = origins[part]
                local = [[_f(vertex[i]-origin[i]) if i < 3 else vertex[i] for i in range(8)] for vertex in quad]
                parts[part]['local_quads'].append(local)
                parts[part]['provenance'].append(dict(source_batch=item['batch'], source_quad=item['quad'], kind=kind))

        for item in source:
            quad = item['vertices']
            if item['segment'] == 'upper':
                diagnostics['sourceUpperQuads'] += 1
                emit('upper', quad, item, 'unchanged_upper')
                continue
            diagnostics['sourceLowerQuads'] += 1
            low, high = min(v[1] for v in quad), max(v[1] for v in quad)
            if abs(_f(low-plane)) <= EPSILON and abs(_f(high-plane)) <= EPSILON:
                diagnostics['wristCoplanarQuads'] += 1
            if low < _f(plane-EPSILON) and high > _f(plane+EPSILON):
                diagnostics['wristStraddlingQuads'] += 1
            if whole_palm and _palm_face(quad, origins['hand']) >= 0:
                diagnostics['sourceOwnedHandQuads'] += 1
                emit('hand', quad, item, 'complete_original_palm')
                continue
            emit('forearm', _clip(quad, plane, True), item, 'clipped_forearm_surface')
            emit('hand', _clip(quad, plane, False), item, 'clipped_hand_surface')
        diagnostics['forearmQuads'] = len(parts['forearm']['local_quads'])
        diagnostics['handQuads'] = len(parts['hand']['local_quads'])
        continuous = dict(side=side, segment='continuousForearm',
            source_origin_blocks=origins['forearm'], bb_pivot=BB_PIVOTS['forearm'].copy(),
            local_quads=[], provenance=[])
        for item in source:
            if item['segment'] != 'lower':continue
            continuous['local_quads'].append([
                [_f(v[i]-origins['forearm'][i]) if i<3 else v[i] for i in range(8)]
                for v in item['vertices']])
            continuous['provenance'].append(dict(source_batch=item['batch'], source_quad=item['quad'],
                                                kind='unchanged_continuous_lower_surface'))
        sides[side] = dict(parts=parts, continuous_forearm=continuous, diagnostics=diagnostics, source_quads=source,
                           complete_original_palm=whole_palm, original_palm_face_counts=palm_faces)
    return dict(source=dict(path=str(path.resolve()), sha256=hashlib.sha256(raw).hexdigest()),
                java_contract=JAVA_CONTRACT, texture_asset=_texture_asset(data['texture'], assets_root),
                parts={side: value['parts'] for side, value in sides.items()}, arms=sides,
                continuous_forearms={side: value['continuous_forearm'] for side,value in sides.items()},
                visible_geometry_policy='upper_and_continuous_forearm_no_separate_wrist_surface',
                mc_to_bb=dict(matrix_diagonal=[1, -1, -1], pixels_per_block=16, determinant=1),
                hand_geometry_yaw_baked=False)


def bb_mesh(part, texture_width, texture_height, texture_index=0, *, name=None):
    """Return an editable BB mesh; attach it beneath the existing Geometry group.

    Faces follow stored outward normals. Source normals and Java quad order
    remain available in part['local_quads']; vertices/UVs are never unpaired.
    """
    if texture_width <= 0 or texture_height <= 0:
        raise ValueError('Texture dimensions must be positive')
    name = name or part['side']+'_'+part['segment']+'_armor'
    vertices, faces = {}, {}
    pivot = part['bb_pivot']
    for face_index, quad in enumerate(part['local_quads']):
        polygon = quad[:3] if _same(quad[2], quad[3]) else quad
        keys = []
        uv = {}
        for corner, vertex in enumerate(polygon):
            key = f'v{face_index}_{corner}'
            keys.append(key)
            vertices[key] = [pivot[0]+vertex[0]*16, pivot[1]-vertex[1]*16, pivot[2]-vertex[2]*16]
            uv[key] = [vertex[3]*texture_width, vertex[4]*texture_height]
        points = [vertices[key] for key in keys]
        normal = [polygon[0][5], -polygon[0][6], -polygon[0][7]]
        if _dot(_normal(points), normal) < 0:
            keys.reverse()
        faces[f'f{face_index}'] = dict(vertices=keys, uv=uv, texture=texture_index)
    identity = uuid.uuid5(uuid.NAMESPACE_URL, 'destiny2/current-fp-armor/'+name)
    return dict(name=name, uuid=str(identity), type='mesh', origin=[0, 0, 0], rotation=[0, 0, 0],
                vertices=vertices, faces=faces, color=0, visibility=True, export=True, shade=True)


def validate_geometry(geometry):
    """Check real target geometry, clipping surface conservation, winding and UV.

    Source positions are compared after reversing recentering; new cut vertices
    must lie on original edges with interpolated UV. Coplanar wrist duplication
    and exact whole-palm ownership are explicitly accounted for, not discarded.
    """
    report = {}
    width, height = (geometry['texture_asset'][key] for key in ('width', 'height'))
    for side, arm in geometry['arms'].items():
        source = {(item['batch'], item['quad']):item for item in arm['source_quads']}
        output_by_source = {key: [] for key in source}
        max_position_error = max_uv_error = max_normal_error = 0.0
        reversed_faces = degenerate_faces = 0
        emitted_faces = 0
        for part in arm['parts'].values():
            element = bb_mesh(part, width, height)
            for i, (quad, provenance) in enumerate(zip(part['local_quads'], part['provenance'])):
                key = (provenance['source_batch'], provenance['source_quad'])
                original = source[key]['vertices']
                absolute = [[v[j]+part['source_origin_blocks'][j] if j < 3 else v[j] for j in range(8)] for v in quad]
                output_by_source[key].append(absolute)
                for vertex in absolute:
                    candidates = []
                    for a, b in zip(original, original[1:]+original[:1]):
                        delta = _sub(b, a)
                        denominator = _dot(delta, delta)
                        t = min(1, max(0, _dot(_sub(vertex, a), delta)/denominator)) if denominator else 0
                        point = [a[j]+(b[j]-a[j])*t for j in range(3)]
                        candidates.append((math.dist(vertex[:3], point), a, b, t))
                    error, a, b, t = min(candidates, key=lambda value:value[0])
                    max_position_error = max(max_position_error, error)
                    max_uv_error = max(max_uv_error, *(abs(vertex[j]-(a[j]+(b[j]-a[j])*t)) for j in (3, 4)))
                    max_normal_error = max(max_normal_error, *(abs(vertex[j]-(a[j]+(b[j]-a[j])*t)) for j in (5, 6, 7)))
                face = element['faces'][f'f{i}']
                points = [element['vertices'][key] for key in face['vertices']]
                normal = [quad[0][5], -quad[0][6], -quad[0][7]]
                signed = _dot(_normal(points), normal)
                if abs(signed) < 1e-12:
                    degenerate_faces += 1
                elif signed < 0:
                    raise AssertionError('BB face points inward')
                if face['vertices'][0].endswith('_3') or face['vertices'][0].endswith('_2'):
                    reversed_faces += 1
                for corner, vertex in enumerate(quad[:3] if _same(quad[2],quad[3]) else quad):
                    uv = face['uv'][f'v{i}_{corner}']
                    assert uv == [vertex[3]*width, vertex[4]*height]
                emitted_faces += 1
        max_area_error = 0.0
        for key, pieces in output_by_source.items():
            original = source[key]['vertices']
            expected = _area(original)
            # Java intentionally gives a face exactly on wrist8 to both pieces.
            if source[key]['segment'] == 'lower' and all(abs(v[1]-.5) <= EPSILON for v in original):
                expected *= 2
            actual = sum(_area(piece) for piece in pieces)
            max_area_error = max(max_area_error, abs(expected-actual))
        assert max_position_error < 2e-6, max_position_error
        assert max_uv_error < 2e-6, max_uv_error
        assert max_normal_error < 2e-6, max_normal_error
        assert max_area_error < 2e-6, max_area_error
        continuous=arm['continuous_forearm']
        lower=[item for item in arm['source_quads'] if item['segment']=='lower']
        assert len(continuous['local_quads'])==len(lower)
        continuous_error=0.0
        for quad,item in zip(continuous['local_quads'],lower):
            for v,original in zip(quad,item['vertices']):
                restored=[v[j]+continuous['source_origin_blocks'][j] if j<3 else v[j] for j in range(8)]
                continuous_error=max(continuous_error,*(abs(a-b) for a,b in zip(restored,original)))
        assert continuous_error<2e-6
        if arm['complete_original_palm']:
            assert arm['diagnostics']['sourceOwnedHandQuads'] == 6
            assert arm['original_palm_face_counts'] == [1]*6
        report[side] = dict(diagnostics=arm['diagnostics'], complete_original_palm=arm['complete_original_palm'],
            original_palm_face_counts=arm['original_palm_face_counts'], bb_faces=emitted_faces,
            bb_faces_reoriented_to_supplied_outward_normal=reversed_faces, degenerate_faces=degenerate_faces,
            max_inverse_recenter_position_or_cut_edge_error_blocks=max_position_error,
            max_original_or_interpolated_uv_error=max_uv_error,
            max_normal_error=max_normal_error, max_surface_area_error_blocks_squared=max_area_error,
            uv_pixel_binding_preserved=True, passed=True)
        report[side].update(visible_geometry_policy=geometry['visible_geometry_policy'],
            continuous_lower_original_quads=len(lower), continuous_lower_vertices_uv_normals_preserved_error=continuous_error)
    return report


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check-defaults', action='store_true')
    arguments = parser.parse_args()
    if not arguments.check_defaults:
        parser.error('Import this helper, or use --check-defaults for read-only checks')
    result = {}
    for style in ('brave_titan', 'daring_hunter'):
        geometry = load_armor_geometry(ASSETS/'destiny2mod/armor_models'/style/'male/gauntlets.json')
        result[style+'/male'] = dict(source=geometry['source'], texture_asset=geometry['texture_asset'],
                                    validation=validate_geometry(geometry))
    print(json.dumps(result, indent=2))
