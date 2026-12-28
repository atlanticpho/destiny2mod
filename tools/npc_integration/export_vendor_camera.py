"""Export verified constant vendor lenses; keep MC placement policy separate.

Reads research receipts, never imports the idle exporter (which mutates models).
"""
import hashlib
import json
from pathlib import Path
import numpy as np

REPO = Path(__file__).resolve().parents[2]
RESEARCH = Path('E:/destiny2mod-workspace/research/runs/sanctuary-native-dispatch-20261203/native-dispatch')
ART = Path('E:/destiny2mod-workspace/art/npcs/tower_runtime_20261018')


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def rotate(degrees):
    x, y, z = np.radians(degrees)
    sx, sy, sz = np.sin([x, y, z]); cx, cy, cz = np.cos([x, y, z])
    return np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]]) @ np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]]) @ np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])


def model_corners(geometry):
    """Rest geometry, including every bone and cube pivot/rotation; Gecko's Bedrock basis."""
    bones = {b['name']: b for b in geometry['minecraft:geometry'][0]['bones']}
    matrices = {}
    signs = np.array([-1,1,1]); angle_signs = np.array([-1,-1,1])
    def world(name):
        if name in matrices: return matrices[name]
        b = bones[name]; pivot = np.asarray(b.get('pivot',[0,0,0])) * signs
        rotation = rotate(np.asarray(b.get('rotation',[0,0,0])) * angle_signs)
        m = np.eye(4); m[:3,:3] = rotation; m[:3,3] = pivot - rotation @ pivot
        if b.get('parent'): m = world(b['parent']) @ m
        matrices[name] = m
        return m
    result = []
    for name,b in bones.items():
        for cube in b.get('cubes',[]):
            inflate = cube.get('inflate',0)
            lo = np.asarray(cube['origin']) - inflate; hi = np.asarray(cube['origin']) + cube['size'] + inflate
            corners = np.array([[x,y,z] for x in [lo[0],hi[0]] for y in [lo[1],hi[1]] for z in [lo[2],hi[2]]]) * signs
            pivot = np.asarray(cube.get('pivot',[0,0,0])) * signs
            corners = (corners-pivot) @ rotate(np.asarray(cube.get('rotation',[0,0,0])) * angle_signs).T + pivot
            m = world(name); result.extend((corners @ m[:3,:3].T + m[:3,3]) / 16)
    return np.asarray(result)


def main():
    poses = read(RESEARCH / 'view-provider-20261204-proof.json')
    lenses = read(RESEARCH / 'vendor-camera-lens-replay-20261209.json')
    projection = read(RESEARCH / 'vendor-projection-consumer-20261209.json')
    actor_anchors = read(RESEARCH / 'vendor-actor-anchor-20261210-proof.json')
    assert poses['image_sha256'] == lenses['image_sha256']
    assert projection['image_sha256'] == poses['image_sha256']
    assert actor_anchors['image_sha256'] == poses['image_sha256']
    assert actor_anchors['default_actor_relative_qts'] == [0,0,0,1,0,0,0,1]
    bindings = read(ART / 'animation_bindings.json')
    if isinstance(bindings, dict):
        bindings = bindings['npcs']
    rows = []
    for owner in poses['owners']:
        npc = owner['npc']
        actor = next(x for x in actor_anchors['rows'] if x['npc'] == npc)
        assert actor['sequence'] == owner['sequence'] and actor['executed_copy_equal']
        assert actor['actor_optional_binding'] == actor['actor_transform_override'] == 0
        lens = next(x for x in lenses['rows'] if x['npc'] == npc)
        binding = next(x for x in bindings if x['id'] == npc)
        geometry_path = REPO / f'src/main/resources/assets/destiny2mod/geo/npc/{npc}.geo.json'
        geometry = read(geometry_path)
        source_dir = Path(binding['source'].replace('E:\\destiny2mod-template-1.21.10\\art\\npcs', str(ART.parent)))
        mesh_path = source_dir / 'models' / (binding['entity'] + '.json')
        meshes = read(mesh_path)
        native_points = np.concatenate([m['positions'] for m in meshes])
        mc_points = model_corners(geometry)
        source_bottom, source_top = map(float, [native_points[:,2].min(), native_points[:,2].max()])
        mc_bottom, mc_top = map(float, [mc_points[:,1].min(), mc_points[:,1].max()])
        scale = (mc_top - mc_bottom) / (source_top - source_bottom)
        vertical_origin = mc_bottom - source_bottom * scale
        assert np.isfinite([scale,vertical_origin]).all() and scale > 0
        assert lens['clip'] == owner['clip'] and lens['sequence'] == owner['sequence']
        rows.append(dict(id=npc, sequence=owner['sequence'], clip=owner['clip'],
                         clip_sha256=owner['clip_sha256'],
                         local_qts=owner['constant_codec_output'],
                         reference_horizontal_radians=lens['angle_radians'],
                         mc_adapter=dict(anchor='entity_feet_and_render_yaw',
                             source_initial_anchor='camera and actor inherit the same sequence-owner QTS; actor+30/+38 overrides absent',
                             source_actor_entity=actor['actor_entity'],
                             source_actor_row_offset=actor['actor_row_offset'],
                             basis='D2_X_forward_Y_left_Z_up_to_BB_minusZ_forward_minusX_left_Y_up',
                             blocks_per_source_unit=scale, vertical_origin_blocks=vertical_origin,
                             scale_derivation='uniform height fit between complete original mesh and rotated MC rest geometry; not limb retarget units',
                             source_height_bounds=[source_bottom,source_top], mc_height_bounds=[mc_bottom,mc_top],
                             geometry_sha256=hashlib.sha256(geometry_path.read_bytes()).hexdigest(),
                             original_mesh_sha256=hashlib.sha256(mesh_path.read_bytes()).hexdigest(),
                             original_mesh_entity=binding['entity'],
                             original_scene_placement_reconstructed=False)))
    result = dict(schema=1, image_sha256=poses['image_sha256'],
                  reference_aspect=projection['reference_aspect'],
                  projection_consumer='19446E0: +40 reference horizontal -> +D4 vertical -> +40 display horizontal; B29CD0 consumes it',
                  aspect_policy='MC viewport keeps reference vertical lens; original optional 726D40 display mode not reproduced',
                  entry_policy='MC screen ownership; no fabricated native transition curve or duration',
                  model_fit_scope='Preserves full-height ratio and camera angles. Initial shared actor/camera owner verified; MC limb proportions and root retarget remain explicit adaptations. Post-spawn layered motion is outside the initial-anchor proof.',
                  sources={name: hashlib.sha256((RESEARCH / name).read_bytes()).hexdigest() for name in
                           ['view-provider-20261204-proof.json', 'vendor-camera-lens-replay-20261209.json',
                            'vendor-projection-consumer-20261209.json','vendor-actor-anchor-20261210-proof.json']},
                  vendors=rows)
    output = REPO / 'src/main/resources/assets/destiny2mod/sanctuary/vendor_camera.json'
    output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(f'Exported {len(rows)} constant source cameras: {output}')


if __name__ == '__main__':
    main()
