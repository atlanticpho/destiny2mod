"""Latest Guardian sword clips -> native-composed, articulated MC player tracks.

Resource selection and native bytes are kept in the report. The holding sample,
72-joint to MC proportions and collision sweep are explicit host adaptations;
raw 80808C1A integer events are not assigned invented gameplay meanings.
"""
import argparse
import json
import struct
from pathlib import Path
import numpy as np
from source_motion import skeleton_rows, sha, write
from inspect_clips import inspect, array
from decode_action_selectors import fnv

C = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0.]])
ROLES = {'head': ('b_head', None), 'torso': ('b_spine_3', None),
         'leftArm': ('b_l_upperarm', 'b_l_forearm'), 'rightArm': ('b_r_upperarm', 'b_r_forearm'),
         'leftLeg': ('b_l_thigh', 'b_l_calf'), 'rightLeg': ('b_r_thigh', 'b_r_calf')}


def retarget(poses, bones, times):
    """Connected MC pelvis/limbs, preserving source joint rotations and twist."""
    from scipy.spatial.transform import Rotation
    ids = {b['hash']: b['index'] for b in bones}
    def bone(name): return ids[fnv(name)]
    pivots = {'torso': np.array([0., 0, 0]), 'head': np.array([0., 0, 0]),
              'leftArm': np.array([5., 2, 0]), 'rightArm': np.array([-5., 2, 0]),
              'leftLeg': np.array([1.9, 12, 0]), 'rightLeg': np.array([-1.9, 12, 0])}
    def mapped(label):
        i = bone(label)
        return C @ Rotation.from_quat(poses[:, i, :4]).as_matrix() @ Rotation.from_quat(bones[i]['rotation']).as_matrix().T @ C.T
    pelvis_r, chest_r = mapped('b_pelvis'), mapped('b_spine_3')
    # Actor translation is owned by MC's hitbox. Preserve intra-pose pelvis
    # motion relative to the source root, not animation-driven teleportation.
    pelvis_bind = np.array(bones[bone('b_pelvis')]['position'])
    unit = 12 / pelvis_bind[2]
    root = poses[:, 0, 4:7].copy(); root[:, 2] = 0
    hip = (poses[:, bone('b_pelvis'), 4:7] - root - pelvis_bind) @ C.T * unit + [0, 12, 0]
    torso = hip - pelvis_r @ np.array([0., 12, 0])
    waist = torso + pelvis_r @ np.array([0., 6, 0])
    positions = {'torso': torso, 'head': waist + chest_r @ np.array([0., -6, 0])}
    for part in ('leftArm', 'rightArm'): positions[part] = waist + chest_r @ (pivots[part] - [0, 6, 0])
    for part in ('leftLeg', 'rightLeg'): positions[part] = hip + pelvis_r @ (pivots[part] - [0, 12, 0])
    rotations = {'torso': pelvis_r, 'head': mapped('b_head')}
    joints = {'torso': pelvis_r.transpose(0, 2, 1) @ chest_r}
    def align(reference, direction):
        y = direction / np.linalg.norm(direction, axis=1)[:, None]
        x = reference[:, :, 0] - y * np.sum(reference[:, :, 0] * y, axis=1)[:, None]
        for k in range(len(x)):
            if np.linalg.norm(x[k]) < 1e-6: x[k] = reference[k, :, 2] - y[k] * np.dot(reference[k, :, 2], y[k])
        x /= np.linalg.norm(x, axis=1)[:, None]
        return np.stack((x, y, np.cross(x, y)), axis=2)
    for part, (label, child) in ROLES.items():
        if not child: continue
        i, j, end = bone(label), bone(child), bone(label.replace('upperarm', 'hand').replace('thigh', 'foot'))
        upper = (poses[:, j, 4:7] - poses[:, i, 4:7]) @ C.T
        lower = (poses[:, end, 4:7] - poses[:, j, 4:7]) @ C.T
        rotations[part] = align(mapped(label), upper)
        lower_r = align(mapped(child), lower)
        joints[part] = rotations[part].transpose(0, 2, 1) @ lower_r
        if np.max(abs((rotations[part] @ joints[part])[:, :, 1] - lower / np.linalg.norm(lower, axis=1)[:, None])) > 1e-6:
            raise ValueError('Retarget lower segment differs from original direction')
    tracks = {}
    def put(key, values): tracks[key] = np.round(np.column_stack((times, values)), 7).tolist()
    for part in pivots:
        put(part + '.position', positions[part] - pivots[part])
        put(part + '.rotation', np.rad2deg(np.unwrap(Rotation.from_matrix(rotations[part]).as_euler('xyz'), axis=0)))
        if part in joints:
            joint = joints[part]
            put(part + '.joint_rotation', np.rad2deg(np.unwrap(Rotation.from_matrix(joint).as_euler('xyz'), axis=0)))
            direction = joint[:, :, 1]
            put(part + '.bend', np.column_stack((np.rad2deg(np.unwrap(np.arctan2(direction[:, 0], direction[:, 2]))), np.rad2deg(np.arccos(np.clip(direction[:, 1], -1, 1))), np.zeros(len(times)))))
    # Preserve the source right-hand attachment's wrist twist relative to the
    # articulated MC forearm. Its index is resolved by hash, never borrowed from
    # the weapon mesh's separate two-bone rig.
    attachment = ids['EF4BAB19']
    lower = rotations['rightArm'] @ joints['rightArm']
    weapon = lower.transpose(0, 2, 1) @ C @ Rotation.from_quat(poses[:, attachment, :4]).as_matrix() @ C.T
    put('weapon.rotation', np.rad2deg(np.unwrap(Rotation.from_matrix(weapon).as_euler('xyz'), axis=0)))
    # The attachment is not the wrist joint: both its animated translation and
    # rotation are needed. Express its wrist-relative offset in the same MC
    # forearm frame that heldRoot consumes; source metres become 16 MC pixels.
    offset = (poses[:, attachment, 4:7] - poses[:, bone('b_r_hand'), 4:7]) @ C.T * 16
    put('weapon.position', (lower.transpose(0, 2, 1) @ offset[..., None])[..., 0])
    put('body.bend', np.zeros((len(times), 3)))
    return tracks


def raw_events(data):
    result = []
    # Existing typed event pointer table; every payload remains raw.
    for entry in array(data, 0x160, 8):
        p = entry + struct.unpack_from('<q', data, entry)[0] - 4
        schema, frame, category = struct.unpack_from('<IHH', data, p)
        row = dict(offset=p, schema=f'{schema:08X}', frame=frame, category=category)
        if schema == 0x80808c1a: row['integer_code'] = struct.unpack_from('<I', data, p + 8)[0]
        if schema == 0x80808c13: row['hash64'] = f'{struct.unpack_from("<Q", data, p + 36)[0]:016X}'
        result.append(row)
    return result


def export(source, output, tags, oracle, base='80A8A909'):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from decode_latest import LatestRuntime
    from check_source_pose_layers_native import create
    from source_sword_holding import raw_path
    source, output = Path(source), Path(output)
    runtime = LatestRuntime(source, '80C3AC72', '80C3ABDE', oracle)
    sources = {tag: raw_path(source,tag).read_bytes() for tag in set(tags) | {base}}
    stack = create(runtime, (source / 'raw/80C3AC72.bin').read_bytes(), sources)
    bones = skeleton_rows((source / 'raw/80C3ABDE.bin').read_bytes())
    report = dict(**runtime.provenance, adapter='connected_mc_joints_original_quaternion_twist', clips=[],
                  root_motion='horizontal root stays with MC hitbox; intra-pose pelvis retained',
                  additive_base=dict(clip=base, frame=0, policy='explicit MC holding basis sampled from original sword attack; native graph base selection not recovered'))
    if all(inspect(sources[t],t)['composition_mode_raw']==0 for t in tags):
        report['additive_base']=None
    for tag in tags:
        raw = sources[tag]; header = inspect(raw, tag)
        times = np.linspace(0, (header['frames'] - 1) / 30, max(2, (header['frames'] - 1) * 4 + 1))
        cached = source / 'decoded' / (tag + '.npz')
        poses=None
        if cached.exists() and header['composition_mode_raw'] == 0:
            with np.load(cached) as saved:
                # A matching frame count alone cannot prove the cache was made
                # from this latest revision, skeleton or original backend.
                required=dict(source_sha256=sha(raw),rig_sha256=runtime.provenance['rig_sha256'],
                    skeleton_sha256=runtime.provenance['skeleton_sha256'],backend_sha256=runtime.backend_sha256)
                if all(k in saved and str(saved[k])==v for k,v in required.items()):
                    poses=saved['object_poses'].copy()
                    if len(poses)!=len(times):poses=None
        if poses is None:
            poses = []
            for second in times:
                stack.begin()
                if header['composition_mode_raw']:
                    stack.append(0, 1., [(base, 0., 1.)])
                    stack.append(1, 1., [(tag, second * 30, 1.)])
                else: stack.append(0, 1., [(tag, second * 30, 1.)])
                stack.finalize(); poses.append(runtime.evaluate(stack.evaluate()))
            poses = np.array(poses)
            cached.parent.mkdir(parents=True, exist_ok=True)
            np.savez_compressed(cached, object_poses=poses, normalized_times=np.linspace(0, 1, len(times)),
                source_sha256=sha(raw),rig_sha256=runtime.provenance['rig_sha256'],
                skeleton_sha256=runtime.provenance['skeleton_sha256'],backend_sha256=runtime.backend_sha256)
        result = dict(length_ticks=max(1, int(np.ceil(times[-1] * 20))), rig='blockbench_local_v2',
                      blend_in_ticks=0, blend_out_ticks=0, source_clip=tag, source_sha256=sha(raw),
                      source_strategy='DESTINY2_LATEST', tracks=retarget(poses, bones, times * 20))
        write(output / 'assets/destiny2mod/guardian_animations/swords' / f'{tag.lower()}.json', result)
        report['clips'].append(dict(tag=tag, sha256=sha(raw), frames=header['frames'], duration_seconds=float(times[-1]),
                                   composition_mode_raw=header['composition_mode_raw'], base_clip=base if header['composition_mode_raw'] else None,
                                   raw_events=raw_events(raw)))
        print(tag, header['frames'], 'exported', flush=True)
    write(output / 'sword_motion_report.json', report)
    return report


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('source', type=Path); p.add_argument('output', type=Path)
    p.add_argument('--oracle', type=Path, required=True); p.add_argument('--tags', nargs='+', required=True)
    a = p.parse_args(); export(a.source, a.output, a.tags, a.oracle)
