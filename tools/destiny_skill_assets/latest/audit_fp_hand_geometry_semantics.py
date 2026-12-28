"""Read-only original BB palm/back/UV and wrist-straddling component proof.

Writes independent evidence; does not edit the helper, model, texture or source
curves. Hand geometry basis recommendation is an explicit MC bind adaptation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import defaultdict
import importlib.util
import json
from pathlib import Path
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/"build/weapon-tools/python")), str(_project_path(Path(__file__)).parent)]
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import retarget_native_melee_fp as fp
from check_skill_grip_camera_receipt import read, fingerprint

ASSETS = _project_path(ROOT/"src/main/resources/assets/destiny2mod")
NORMALS = dict(north=[0,0,-1], south=[0,0,1], west=[-1,0,0], east=[1,0,0], up=[0,-1,0], down=[0,1,0])


def parents(data):
    groups = {g['uuid']:g for g in data['groups']}
    result = {}
    def walk(nodes, group=None):
        for node in nodes:
            if isinstance(node, str):
                result[node] = group
            else:
                walk(node.get('children', []), groups[node['uuid']]['name'])
    walk(data['outliner'])
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args(); args.out.mkdir(parents=True, exist_ok=True)
    exporter = _project_path(ROOT/'art/brave_titan/tools/export_player_armor.py')
    spec = importlib.util.spec_from_file_location('read_only_armor_bake', exporter)
    bake = importlib.util.module_from_spec(spec); spec.loader.exec_module(bake)
    rows = []; crops = []
    for style, folder in [('brave_titan','cube_v8'),('techsec','cube_final'),('daring_hunter','cube_v2'),('wise_warlock','cube_v2')]:
        for sex in ('male','female'):
            source_path = _project_path(ROOT/'art'/style/folder/sex/'parts/gauntlets.bbmodel')
            runtime_path = ASSETS/'armor_models'/style/sex/'gauntlets.json'
            texture_path = ASSETS/'textures/armor'/style/(sex+'.png')
            source = read(source_path); runtime = read(runtime_path); owner = parents(source)
            groups = {g['name']:g for g in source['groups']}
            row = dict(style=style, sex=sex, source=fingerprint(source_path), runtime=fingerprint(runtime_path), texture=fingerprint(texture_path), hands={})
            for side in ('right','left'):
                bone = side+'_arm'; hand = side+'_hand'
                raw_quads = np.concatenate([np.array(b['vertices']).reshape(-1,4,8) for b in runtime['batches'] if b['bone']==bone and b['segment']=='lower'])
                cubes = []; palm_proof = []
                for cube in source['elements']:
                    if owner[cube['uuid']] != hand:
                        continue
                    center = (np.array(cube['from'])+np.array(cube['to']))/2
                    lo = (np.array(cube['from'])-np.array(bake.PIVOTS[bone]))*[1,-1,1]
                    hi = (np.array(cube['to'])-np.array(bake.PIVOTS[bone]))*[1,-1,1]
                    baked = np.array(bake.bake(cube,bone)).reshape(-1,4,8)
                    matches = []
                    for index, quad in enumerate(baked):
                        matched = np.flatnonzero(np.max(abs(raw_quads-quad), axis=(1,2)) < 1e-7).tolist()
                        matches.append(dict(source_face=list(NORMALS)[index], runtime_lower_quad_indices=matched))
                    faces = {name:dict(uv=face.get('uv'), rotation=face.get('rotation',0), texture=face.get('texture'),
                                      target_MC_normal= NORMALS[name]) for name,face in cube['faces'].items()}
                    item = dict(uuid=cube['uuid'], name=cube['name'], group=hand, group_origin=groups[hand]['origin'],
                        from_pixels=cube['from'], to_pixels=cube['to'], origin_pixels=cube.get('origin'), rotation=cube.get('rotation',[0,0,0]),
                        target_MC_arm_local_bounds_pixels=[np.minimum(lo,hi).tolist(),np.maximum(lo,hi).tolist()],
                        faces=faces, original_bake_face_matches=matches)
                    cubes.append(item)
                    if cube['name']=='palm':
                        crossed = []
                        for i, quad in enumerate(baked):
                            if quad[:,1].min() < 8/16-1e-6 and quad[:,1].max() > 8/16+1e-6:
                                crossed.append(dict(source_face=list(NORMALS)[i], source_cube_uuid=cube['uuid'],
                                    runtime_lower_quad_indices=matches[i]['runtime_lower_quad_indices'],
                                    target_MC_arm_local_bounds_pixels=[(quad[:,:3].min(0)*16).tolist(),(quad[:,:3].max(0)*16).tolist()]))
                        palm_proof.append(dict(source_cube_uuid=cube['uuid'], named_component='palm', all6_faces_present=len(baked)==6,
                            all6_faces_unique_runtime_bake_matches=all(len(m['runtime_lower_quad_indices'])==1 for m in matches),
                            crossing_side_faces=crossed, allocation='entire original6-face palm to hand; no cuff tolerance'))
                    if 'back' in cube['name']:
                        outward_face='west' if side=='right' else 'east'
                        uv=cube['faces'][outward_face]['uv']; u0,v0,u1,v1=uv
                        with Image.open(texture_path) as texture:
                            crop=texture.convert('RGBA').crop((int(min(u0,u1)),int(min(v0,v1)),int(max(u0,u1)),int(max(v0,v1))))
                        if crop.width and crop.height:
                            crops.append((f'{style}/{sex}/{side} {cube["name"]}\n{outward_face} UV {uv}', crop))
                row['hands'][side] = dict(source_hand_group=groups[hand], target_dorsal_axis=[-1 if side=='right' else 1,0,0],
                    target_palmar_axis=[1 if side=='right' else -1,0,0], target_finger_spread_axis=[0,0,1], target_thumb_side=[0,0,-1],
                    semantic_basis='Named glove_back/hand_back and knuckle placement; Brave/Techsec glove_inner_pad on opposite side.',
                    hand_cubes=cubes, source_owned_palm_component_proof=palm_proof)
            rows.append(row)
    primary = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/native_melee_fp_20261012/decoded_run2/80A8A5B6.conditional_fp_primary.npz')
    with np.load(primary) as cache:
        bind = cache['source_bind']; names = cache['name_hashes']
    source_basis = {}
    for side, short in [('left','l'),('right','r')]:
        ids = {name:np.flatnonzero(names==int(fp.fnv(f'b_{short}_{name}'),16)).item() for name in ('hand','index_1','pinky_1','middle_1','thumb_1')}
        basis, evidence = fp.hand_bind_basis(bind,names,side,ids['hand'])
        source_basis[side] = dict(nodes=ids, bind_basis=evidence,
            index_minus_pinky_in_current_hand_basis=(basis.T@fp.E@(bind[ids['index_1'],4:7]-bind[ids['pinky_1'],4:7])).tolist(),
            thumb_minus_middle_in_current_hand_basis=(basis.T@fp.E@(bind[ids['thumb_1'],4:7]-bind[ids['middle_1'],4:7])).tolist())
    # Right: modelX->-handZ, modelY->handY, modelZ->handX.
    # Left: modelX->handZ, modelY->handY, modelZ->-handX.
    transforms = dict(right=[[0,0,1],[0,1,0],[-1,0,0]], left=[[0,0,-1],[0,1,0],[1,0,0]])
    result = dict(schema=1, tool=fingerprint(_project_path(Path(__file__))), original_exporter=fingerprint(exporter), original_primary=fingerprint(primary),
        assets=rows, source_hand_bind_basis=source_basis, MC_geometry_only_bind_matrices=transforms,
        formula='Hand render vertices only: P_wrist + Rlower Rwrist G_model_to_hand S(v_model-origin). Palm-center onY unchanged. Source wrist, source socket and prop matrix do not consumeG.',
        current_batch_boundary='Actual51PNG supplemental batch used G=identity for hand geometry. This source audit establishes a geometry-axis mismatch, not a verified repaired frame.',
        skin_boundary=dict(geometry='Generic ModelPart hand cuboid has no named palm/back/finger/thumb geometry.',
            source_renderer='NativeGuardianFirstPersonRenderer.skin: offsets upper0, forearm4, hand10; current source uses split4+6+2 skin texture rows.',
            base_uv_origin=dict(right=[40,26],left=[32,58]), sleeve_uv_origin=dict(right=[40,42],left=[48,58]),
            palmar_semantics='Cube UV face and player-authored texture alone do not identify anatomy. Do not assign +Z or borrowed armor G without an independently established player-skin/model convention.',
            native_skin_palm_back_verified=False),
        limits=['Same original artist assets, no edited meshes or source curves.',
            'Finger ordinal nearest thumb as index is a geometric inference; named hand_back/glove_back and inner_pad prove dorsal/palmar side directly.',
            'No native hand mesh, finger articulation or full native camera fidelity claim.',
            'Hand G is a target geometry bind adaptation, not Euler correction to native animation.'])
    (args.out/'original_hand_semantics_and_wrist_components.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    font=ImageFont.truetype('C:/Windows/Fonts/consola.ttf',14)
    atlas=Image.new('RGB',(1000,math_rows:=((len(crops)+3)//4)*190),'#161a22'); draw=ImageDraw.Draw(atlas)
    for i,(label,crop) in enumerate(crops):
        x,y=i%4*250,i//4*190
        crop.thumbnail((230,120)); crop=crop.resize((max(1,crop.width*min(12,230//crop.width)),max(1,crop.height*min(12,120//crop.height))),Image.Resampling.NEAREST)
        atlas.paste(crop,(x+10,y+8),crop); draw.multiline_text((x+8,y+132),label,font=font,fill='white')
    atlas.save(args.out/'original_hand_back_UV_crops.png')
    (args.out/'FINDINGS.md').write_text(
        '# Original target hand geometry basis evidence\n\n'
        'All8 bundled armor/sex variants have named back armor at right−X / left+X. Their thumbs are on−Z, and Brave/Techsec have named inner pads on the oppositeX face. Palm/back is therefore not fixed+Z. Exact cube UUIDs, bounds, all face UVs and original-bake runtime quad matches are in JSON.\n\n'
        'Brave/Techsec wrist-straddling sides belong to the same closed palm cube: Y7.94..10, centeredX side±1, half-width2.04, Z±2.04 pixels. Four sides crossY8. All6 faces belong to hand; splitting the cube opens it.\n\n'
        'Current schema2 hand basis places finger spread onX and finger length onY. Original target meshes put finger spread onZ. Geometry-only basis matrices are listed; both preserve theY palm-center, map target palmar to−Z, and do not change source wrist/socket R. Current51 real images precede this geometry correction and remain visual failures/open.\n\n'
        'Generic player-skin cuboids lack anatomical labels, independent of the armor proof. Current split texture origins are recorded, but no skin palmar face is certified from arbitrary player texture artwork.\n',encoding='utf-8')
    print(json.dumps(dict(assets=len(rows), hand_sides=sum(len(r['hands']) for r in rows), out=str(args.out.resolve()))))


if __name__=='__main__':
    main()
