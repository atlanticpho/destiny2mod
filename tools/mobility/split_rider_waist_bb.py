"""Add a waist hinge to the delivered BB file without overwriting artist work."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import hashlib
import json
import uuid
from pathlib import Path

import numpy as np
from scipy.spatial.transform import Rotation

ROOT = _project_path(Path(__file__)).resolve().parents[2]
SOURCE = _project_path(ROOT / 'art/mobility/sparrow_rider_20261001/sparrow_rider_edit.bbmodel')
OUTPUT = _project_path(ROOT / 'art/mobility/sparrow_rider_waist_20261001/sparrow_rider_waist.bbmodel')


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open('x', encoding='utf-8') as handle:
        json.dump(data, handle, ensure_ascii=False, separators=(',', ':'))


def groups(nodes):
    for node in nodes:
        if isinstance(node, dict):
            yield node
            yield from groups(node.get('children', []))


def main():
    original = SOURCE.read_bytes()
    model = json.loads(original)
    bones = {g['name']: g for g in groups(model['outliner'])}
    elements = {e['name']: e for e in model['elements']}
    torso = bones['torso']
    waist = elements['waist']
    chest = elements['chest']
    assert chest['to'][1] == waist['from'][1], 'Chest and waist must share a seam'
    assert 'body__bend' not in bones, 'Waist already split'
    hinge_id = str(uuid.uuid5(uuid.NAMESPACE_URL, 'destiny2mod/sparrow-rider-editor/body__bend'))
    hinge = dict(name='body__bend', uuid=hinge_id,
                 origin=[0, waist['from'][1], 0], rotation=[0, 0, 0],
                 children=[c for c in torso['children'] if c != waist['uuid']],
                 export=True, visibility=True, locked=False, isOpen=True)
    torso['children'] = [waist['uuid'], hinge]
    for animation in model['animations']:
        animation['animators'][hinge_id] = dict(name='body__bend', type='bone', keyframes=[
            dict(uuid=str(uuid.uuid4()), channel='rotation', time=0, interpolation='linear',
                 data_points=[dict(x='0', y='0', z='0')])])
    model['name'] = 'Sparrow rider — separate waist joint'
    model['model_identifier'] = 'sparrow_rider_waist'
    model['destiny2mod_authoring'].update(schema='connected_sparrow_rider_v2',
        edited_from=str(SOURCE), edited_from_sha256=hashlib.sha256(original).hexdigest(),
        waist_joint='body__bend',
        import_method='Flatten evaluated world transforms; map body__bend to torso joint_rotation and skin bend')
    write(OUTPUT, model)

    # Neutral hinge must preserve every previously checked runtime-space joint.
    expected = json.loads(SOURCE.with_name(SOURCE.stem + '_expected_poses.json').read_text())
    row = expected['rider_hold']
    anim = next(a for a in model['animations'] if a['name'] == 'rider_hold')
    key = anim['animators'][torso['uuid']]['keyframes'][0]['data_points'][0]
    rotation = Rotation.from_euler('xyz', [-float(key['x']), -float(key['y']), float(key['z'])], degrees=True).as_matrix()
    basis = np.diag([1., -1., -1.])
    world_rotation = basis @ rotation
    pelvis = basis @ np.array([0., -12 + 2.4, 0.])
    pivot = pelvis + world_rotation @ np.array([0., -6., 0.])
    row['bone_uuids'].extend([torso['uuid'], hinge_id])
    row['positions'][0].extend([pelvis.tolist(), pivot.tolist()])
    row['rotation_matrices'][0].extend([world_rotation.tolist(), world_rotation.tolist()])
    write(OUTPUT.with_name(OUTPUT.stem + '_expected_poses.json'), expected)

    # Separate QA-only artifact bends the new hinge 25 degrees. The chest,
    # head and arms must follow; torso/pelvis and legs must remain unchanged.
    qa = _project_path(ROOT / 'build/mobility-bbqa/waist-bend-check/sparrow_rider_waist_check.bbmodel')
    check_model = copy.deepcopy(model)
    check_model['animations'][0]['animators'][hinge_id]['keyframes'][0]['data_points'][0]['x'] = '-25'
    check = copy.deepcopy(expected)
    qrow = check['rider_hold']
    bend = Rotation.from_euler('x', 25, degrees=True).as_matrix()
    delta = world_rotation @ bend @ world_rotation.T
    upper = {g['uuid'] for g in groups([hinge])}
    for index, ident in enumerate(qrow['bone_uuids']):
        if ident in upper:
            qrow['positions'][0][index] = (pivot + delta @ (np.array(row['positions'][0][index]) - pivot)).tolist()
            qrow['rotation_matrices'][0][index] = (delta @ np.array(row['rotation_matrices'][0][index])).tolist()
    write(qa, check_model)
    write(qa.with_name(qa.stem + '_expected_poses.json'), check)
    assert SOURCE.read_bytes() == original, 'Source project was modified'
    print(OUTPUT)
    print(qa)


if __name__ == '__main__':
    main()
