"""Original driver_emote clips rebased on the artist's connected Sparrow pose.

Absolute source clips, not the unresolved vehicle_boost additive layer. Source
rotational deltas and pelvis motion are retained; MC proportions and the edited
held pose are adapters. Neither rider.json nor the artist's BB is rewritten.
"""
import hashlib
import json
import sys
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation as R

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools/mobility'))
sys.path.insert(0, str(ROOT / 'tools/weapon_pipeline'))
from export_emote_tracks import bone, C
from decode_action_selectors import fnv, select

SOURCE = Path('E:/A1/mobility/sparrow/presentation')
DEST = ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations/sparrow'
read = lambda p: json.loads(p.read_text(encoding='utf-8-sig'))
sha = lambda p: hashlib.sha256(p.read_bytes()).hexdigest()
PARTS = {'torso': 'b_pelvis', 'head': 'b_head', 'leftArm': 'b_l_upperarm',
         'rightArm': 'b_r_upperarm', 'leftLeg': 'b_l_thigh', 'rightLeg': 'b_r_thigh'}
CHILDREN = {'torso': 'b_spine_3', 'leftArm': 'b_l_forearm', 'rightArm': 'b_r_forearm',
            'leftLeg': 'b_l_calf', 'rightLeg': 'b_r_calf'}
PIVOTS = {k: np.array(v, dtype=float) for k, v in dict(head=[0,0,0], torso=[0,0,0],
    leftArm=[5,2,0], rightArm=[-5,2,0], leftLeg=[1.9,12,0], rightLeg=[-1.9,12,0]).items()}


def export():
    held_path = DEST / 'rider.json'
    held_hash = sha(held_path)
    held = read(held_path)
    artist = ROOT / held['authoring_source']
    assert sha(artist) == held['authoring_sha256'], 'Reimport changed BB before exporting gestures'
    track = lambda key: np.array(held['tracks'][key][0][1:])
    base_r = {p: R.from_euler('xyz', track(p+'.rotation'), degrees=True).as_matrix() for p in PARTS}
    base_p = {p: PIVOTS[p] + track(p+'.position') for p in PARTS}
    base_j = {p: R.from_euler('xyz', track(p+'.joint_rotation'), degrees=True).as_matrix() for p in CHILDREN}
    base_upper = base_r['torso'] @ base_j['torso']
    hip = base_p['torso'] + base_r['torso'] @ [0,12,0]
    waist = base_p['torso'] + base_r['torso'] @ [0,6,0]
    attachments = {p: (base_upper.T @ (base_p[p]-waist) if p in ('head','leftArm','rightArm')
                       else base_r['torso'].T @ (base_p[p]-hip)) for p in PARTS if p != 'torso'}
    selectors = read(SOURCE/'player/driver_selectors.json')
    resolved = {r['hash64']: r['target'] for r in read(SOURCE/'player/resolved64.json')}
    metadata = {c['tag']: c for c in read(SOURCE/'decoded/decode_report.json')['clips']}
    reports = []
    for direction in ('left', 'right', 'front', 'back'):
        name = 'driver_emote_'+direction
        action = next(a for a in selectors['actions'] if a['action_hash'] == fnv(name))
        chosen = select(action, {2: fnv('sparrow_driver')}, selectors['registry'])['choices']
        assert len(chosen) == 1 and chosen[0]['weight'] == 1, 'Ambiguous native driver branch'
        tag = resolved[chosen[0]['hash64']]
        poses = np.load(SOURCE/'decoded'/f'{tag}.npz')['object_poses']
        times = np.linspace(0, (metadata[tag]['frames']-1)*20/30, len(poses))
        def delta(label):
            matrices = R.from_quat(poses[:,bone(label),:4]).as_matrix()
            return C @ matrices @ matrices[0].T @ C.T
        rotations = {p: delta(label) @ base_r[p] for p, label in PARTS.items()}
        child_r = {p: delta(label) @ base_r[p] @ base_j[p] for p, label in CHILDREN.items()}
        pelvis = (poses[:,bone('b_pelvis'),4:7]-poses[0,bone('b_pelvis'),4:7]) @ C.T * 16 + hip
        positions = {'torso': pelvis - rotations['torso'] @ np.array([0,12,0.])}
        hinge = positions['torso'] + rotations['torso'] @ np.array([0,6,0.])
        for p in attachments:
            positions[p] = (hinge + child_r['torso'] @ attachments[p] if p in ('head','leftArm','rightArm')
                            else pelvis + rotations['torso'] @ attachments[p])
        tracks = {}
        def put(key, values): tracks[key] = np.round(np.column_stack((times, values)), 7).tolist()
        for p in PARTS:
            put(p+'.position', positions[p]-PIVOTS[p])
            put(p+'.rotation', np.rad2deg(np.unwrap(R.from_matrix(rotations[p]).as_euler('xyz'), axis=0)))
            if p in CHILDREN:
                joint = rotations[p].transpose(0,2,1) @ child_r[p]
                put(p+'.joint_rotation', np.rad2deg(np.unwrap(R.from_matrix(joint).as_euler('xyz'), axis=0)))
                direction_v = joint @ np.array([0.,1.,0.])
                angles = np.arccos(np.clip(direction_v[:,1],-1,1))
                axes = np.arctan2(direction_v[:,0],direction_v[:,2])
                put(p+'.bend', np.column_stack((np.rad2deg(np.unwrap(axes)),np.rad2deg(angles),np.zeros(len(times)))))
        put('body.bend', np.zeros((len(times),3)))
        first_error = max(float(np.max(abs(positions[p][0]-base_p[p]))) for p in PARTS)
        last_error = max(float(np.max(abs(positions[p][-1]-base_p[p]))) for p in PARTS)
        last_angle = max(float(np.linalg.norm(R.from_matrix(rotations[p][-1] @ base_r[p].T).as_rotvec())) for p in PARTS)
        assert first_error < 1e-6 and last_error < .01 and last_angle < .002, 'Source does not return to held pose'
        output = dict(length_ticks=int(np.ceil(times[-1])), rig='blockbench_local_v2', blend_in_ticks=0,
            blend_out_ticks=0, source_clip=tag, source_sha256=metadata[tag]['sha256'],
            authoring_sha256=held['authoring_sha256'], tracks=tracks)
        path = DEST/(name+'.json'); path.write_text(json.dumps(output,separators=(',',':'))+'\n',encoding='utf-8')
        reports.append(dict(action=name,action_hash=fnv(name),bank_row=chosen[0]['bank_row'],clip=tag,
            source_sha256=metadata[tag]['sha256'],duration_ticks=float(times[-1]),samples=len(times),
            first_position_error_pixels=first_error,last_position_error_pixels=last_error,
            last_rotation_error_radians=last_angle,output_sha256=sha(path)))
    assert sha(held_path) == held_hash and sha(artist) == held['authoring_sha256']
    report = dict(selector='80C2FF9C',context_dimension=2,context='sparrow_driver',
        artist_sha256=held['authoring_sha256'],held_sha256=held_hash,clips=reports,
        adapter='Source absolute rotational deltas rebased on artist hold; connected MC torso/waist/limbs; no native IK or boost blend graph.')
    (ROOT/'docs/mobility/driver-gestures-source.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(reports,indent=2))


if __name__ == '__main__': export()
