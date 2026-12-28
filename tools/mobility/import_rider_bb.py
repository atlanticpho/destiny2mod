"""Import the artist's held pose from actual Blockbench world-transform capture.

Capture with validate_blockbench.cjs --object-only --capture-poses first. Reading
evaluated transforms avoids guessing BB 4/5 animation sign migrations or parents.
The BB source is never rewritten. Only the held frame at time zero is supported.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation as R

ROOT = _project_path(Path(__file__)).resolve().parents[2]
CAPTURE = _project_path(ROOT / 'build/mobility-bbqa/user-rider-capture.json')
RUNTIME = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations/sparrow/rider.json')
GOLDEN = _project_path(ROOT / 'src/gameTest/resources/rider_bb_expected.json')


def main():
    result = json.loads(CAPTURE.read_text(encoding='utf-8'))['results'][0]
    source = _project_path(Path(result['file']))
    digest = hashlib.sha256(source.read_bytes()).hexdigest()
    assert digest == result['source_sha256'], 'BB changed since capture; capture again'
    model = json.loads(source.read_text(encoding='utf-8'))
    assert len(model['animations']) == 1 and model['animations'][0]['name'] == 'rider_hold'
    for animator in model['animations'][0]['animators'].values():
        for key in animator.get('keyframes', []):
            assert key['time'] == 0, 'Only the held frame is currently played by Sparrow'
    poses = {p['name']: p for p in result['evaluatedPoses']['rider_hold']}
    D = np.diag([1., -1., -1.])
    rotations = {name: D @ R.from_quat(p['quaternion']).as_matrix() for name, p in poses.items()}
    positions = {name: D @ np.array(p['position']) + [0, 24, 0] for name, p in poses.items()}
    for p in poses.values():
        assert np.allclose(p['scale'], 1), 'Scaled bones are not supported'
    # The editor's torso pivots at the hip; MC's ModelPart pivots at the neck.
    positions['torso'] += rotations['torso'] @ np.array([0., -12., 0.])
    base = dict(head=[0,0,0], torso=[0,0,0], leftArm=[5,2,0], rightArm=[-5,2,0], leftLeg=[1.9,12,0], rightLeg=[-1.9,12,0])
    tracks = {}
    def track(name, value):
        tracks[name] = [[0, *[round(float(v), 7) for v in value]]]
    for name, bind in base.items():
        track(name + '.position', positions[name] - bind)
        track(name + '.rotation', R.from_matrix(rotations[name]).as_euler('xyz', degrees=True))
        if name == 'head':
            continue
        child = 'body__bend' if name == 'torso' else name + '__bend'
        pivot = 4 if name.endswith('Arm') else 6
        assert np.linalg.norm(positions[child] - positions[name] - rotations[name] @ [0, pivot, 0]) < .001, 'Moved hinge requires separate runtime pivot support'
        joint = rotations[name].T @ rotations[child]
        track(name + '.joint_rotation', R.from_matrix(joint).as_euler('xyz', degrees=True))
        # PlayerAnimator's two-value skin swing cannot express joint twist;
        # rigid armor and the built-in skin renderer use exact joint_rotation.
        direction = joint @ [0., 1., 0.]
        angle = np.arccos(np.clip(direction[1], -1, 1))
        axis = np.arctan2(direction[0], direction[2]) if abs(direction[0])+abs(direction[2]) > 1e-8 else 0
        track(name + '.bend', [np.rad2deg(axis), np.rad2deg(angle), 0])
    track('body.bend', [0, 0, 0])  # Head/shoulder transforms already include waist bend.
    runtime = dict(length_ticks=20, rig='blockbench_local_v2', blend_in_ticks=0, blend_out_ticks=0,
        description='Artist-edited held Sparrow pose, evaluated by Blockbench; exact hierarchical joints flattened for MC.',
        authoring_source=str(source.relative_to(ROOT)), authoring_sha256=digest, tracks=tracks)
    RUNTIME.write_text(json.dumps(runtime, indent=2) + '\n', encoding='utf-8')
    golden = dict(source_sha256=digest, bones={name:dict(position=positions[name].tolist(),
        quaternion=R.from_matrix(rotations[name]).as_quat().tolist()) for name in base})
    golden['joints'] = {name:dict(position=positions[name].tolist(),quaternion=R.from_matrix(rotations[name]).as_quat().tolist())
        for name in ['body__bend','leftArm__bend','rightArm__bend','leftLeg__bend','rightLeg__bend']}
    # Source-cube corners are independent of the MC skin splitting implementation.
    groups = {g['name']:g for g in model['groups']}
    golden['body_vertices'] = []
    for cube in model['elements']:
        if cube.get('name') not in ('chest','waist'): continue
        parent = 'body__bend' if cube['name']=='chest' else 'torso'
        p = poses[parent]
        for x in (cube['from'][0],cube['to'][0]):
            for y in (cube['from'][1],cube['to'][1]):
                for z in (cube['from'][2],cube['to'][2]):
                    bb = np.array(p['position']) + R.from_quat(p['quaternion']).apply(np.array([x,y,z])-groups[parent]['origin'])
                    golden['body_vertices'].append((D@bb+[0,24,0]).tolist())
    GOLDEN.parent.mkdir(parents=True, exist_ok=True)
    GOLDEN.write_text(json.dumps(golden, indent=2) + '\n', encoding='utf-8')
    receipt = dict(source=str(source),sha256=digest,blockbench_version=result['version'],frame_seconds=0,
        runtime=str(RUNTIME.relative_to(ROOT)),runtime_sha256=hashlib.sha256(RUNTIME.read_bytes()).hexdigest(),
        golden=str(GOLDEN.relative_to(ROOT)),scope='Artist-authored held pose only; no new timeline playback')
    (_project_path(ROOT/'docs/mobility/rider-bb-import.json')).write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf-8')
    assert hashlib.sha256(source.read_bytes()).hexdigest() == digest
    print(json.dumps(receipt, indent=2))


if __name__ == '__main__':
    main()
