"""Apply the artist's 14 September revision, without regenerating their clips.

Creates a timestamped source/runtime backup and refuses concurrent BB saves.
Re-running on an already corrected source is safe (quarter turns aren't halved again).
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import hashlib
import json
import math
import shutil
import uuid
from datetime import datetime
from pathlib import Path

import numpy as np
from guardian_blockbench import HUNTER_REFERENCE, CLIPS, HUNTER_BB_DIRECTIONS, import_project
from preview_guardian_rig import prepare_animation
from revise_arc_reference import rotation, euler_near, key, write

ROOT = _project_path(Path(__file__)).resolve().parents[1]
ROOT_BONES = ('torso', 'head', 'leftArm', 'rightArm', 'leftLeg', 'rightLeg')


def mirrored_bone(name):
    if name.startswith('left'): return 'right' + name[4:]
    if name.startswith('right'): return 'left' + name[5:]
    return name


def mirror_animation(left, right, groups):
    result = copy.deepcopy(left)
    result['name'], result['uuid'] = right['name'], right['uuid']
    result['selected'] = False
    result['animators'] = {}
    for animator in left['animators'].values():
        bone = mirrored_bone(animator['name'])
        if bone not in groups:
            raise ValueError('Cannot mirror unknown animator ' + bone)
        mirrored = copy.deepcopy(animator)
        mirrored['name'] = bone
        for frame in mirrored.get('keyframes', []):
            frame['uuid'] = str(uuid.uuid4())
            ch = frame['channel']
            axes = ('x',) if ch == 'position' else ('y', 'z') if ch == 'rotation' else ()
            if ch not in ('position', 'rotation', 'scale'):
                raise ValueError('Cannot mirror channel ' + ch)
            for point in frame['data_points']:
                for axis in axes:
                    point[axis] = str(-float(point[axis]))
        result['animators'][groups[bone]['uuid']] = mirrored
    return result


def sampled(prepared, uid, channel, t):
    frames = prepared.get(uid, {}).get(channel)
    if frames is None: return np.zeros(3)
    return np.array([np.interp(t, frames[:, 0], frames[:, i]) for i in (1, 2, 3)])


def quarter_turn(animation, groups):
    """Reduce world heading, not Euler Y: rotate the complete pose about its pelvis.

    All independent root sockets receive the same rigid correction. Chest,
    elbows, knees and their relative twists stay exactly as authored.
    """
    prepared = prepare_animation(animation)
    end = animation['length'] * 20
    times = sorted(set([float(t) for t in np.arange(0, end + .001, .125)] +
                       [float(k['time']) * 20 for b in animation['animators'].values()
                        for k in b.get('keyframes', [])]))
    tid = groups['torso']['uuid']
    oldrot = [rotation(sampled(prepared, tid, 'rotation', t)) for t in times]
    headings = np.unwrap([math.atan2(r[0, 2], r[2, 2]) for r in oldrot])
    peak = math.degrees(float(np.max(np.abs(headings))))
    if peak <= 95:
        return {'before_degrees': peak, 'after_degrees': peak, 'already_quarter_turn': True}
    if peak > 200:
        raise ValueError('Unexpected heading; refusing to change ' + animation['name'])
    origins = {name: np.array(groups[name]['origin'], dtype=float) for name in ROOT_BONES}
    heading_times = times.copy()
    def target(t):
        old_torso = rotation(sampled(prepared, tid, 'rotation', t))
        h = math.atan2(old_torso[0, 2], old_torso[2, 2])
        heading = h + 2 * math.pi * round((np.interp(t, heading_times, headings) - h) / (2 * math.pi))
        pivot = origins['torso'] + sampled(prepared, tid, 'position', t) + old_torso @ (np.array([0., -12., 0.]) - origins['torso'])
        correction = rotation([0, -math.degrees(heading) / 2, 0])
        result = {}
        for name in ROOT_BONES:
            uid = groups[name]['uuid']; origin = origins[name]
            old_position = sampled(prepared, uid, 'position', t)
            old_rotation = rotation(sampled(prepared, uid, 'rotation', t))
            pos = pivot + correction @ (origin + old_position - pivot) - origin
            result[name] = (pos, correction @ old_rotation)
        return result
    # Nonlinear heading correction must also match between authored samples,
    # especially near old Euler gimbal branches. Subdivide only those spans.
    targets = {t: target(t) for t in times}
    for iteration in range(18):
        previous = {name: np.zeros(3) for name in ROOT_BONES}
        poses = {}
        for t in times:
            poses[t] = {}
            for name in ROOT_BONES:
                pos, matrix = targets[t][name]
                rot = euler_near(matrix, previous[name]); previous[name] = rot
                poses[t][name] = (pos, rot)
        additions = {}
        for a, b in zip(times, times[1:]):
            if b-a < .000002: continue  # runtime keys have six-decimal tick resolution
            t = round((a+b)/2, 6)
            desired = target(t); w = (t-a)/(b-a)
            for name in ROOT_BONES:
                p0, r0 = poses[a][name]; p1, r1 = poses[b][name]
                p, r = desired[name]
                error = max(float(np.max(np.abs(p - (p0*(1-w)+p1*w)))),
                            32*float(np.max(np.abs(r - rotation(r0*(1-w)+r1*w)))))
                if error > .002:
                    additions[t] = desired
                    break
        if not additions: break
        targets.update(additions); times = sorted(targets)
    else: raise ValueError('Quarter-turn curve refinement did not converge')
    keys = {name: [] for name in ROOT_BONES}
    for t in times:
        for name in ROOT_BONES:
            pos, rot = poses[t][name]
            keys[name].extend([key(t, 'position', np.round(pos, 9)), key(t, 'rotation', np.round(rot, 9))])
    for name in ROOT_BONES:
        animation['animators'][groups[name]['uuid']]['keyframes'] = keys[name]
    return {'before_degrees': peak, 'after_degrees': peak / 2, 'sample_count': len(times)}


def repair_jump(animation):
    # One leftover zero key between matching smooth left/right hip translations.
    leg = next(b for b in animation['animators'].values() if b['name'] == 'leftLeg')
    keys = sorted([k for k in leg['keyframes'] if k['channel'] == 'position'], key=lambda k: k['time'])
    if len(keys) < 3: raise ValueError('Unexpected jump timeline')
    bad = keys[1]
    if abs(bad['time'] - .00003) > 1e-8: raise ValueError('Jump source has changed')
    if float(bad['data_points'][0]['y']) != 0: return []
    other = next(b for b in animation['animators'].values() if b['name'] == 'rightLeg')
    same = next(k for k in other['keyframes'] if k['channel'] == 'position' and k['time'] == bad['time'])
    if not (.9 < float(same['data_points'][0]['y']) < 1.01): raise ValueError('Unexpected reference hip position')
    before = copy.deepcopy(bad)
    bad['data_points'] = copy.deepcopy(same['data_points'])
    return [{'bone': 'leftLeg', 'channel': 'position', 'time_seconds': bad['time'],
             'before': before['data_points'], 'after': bad['data_points']}]


def main():
    original = HUNTER_REFERENCE.read_bytes()
    source = json.loads(original)
    project = copy.deepcopy(source)
    groups = {g['name']: g for g in project['groups']}
    anims = {a['name']: a for a in project['animations']}
    report = {'source_sha256': hashlib.sha256(original).hexdigest(),
              'source_saved_at': datetime.fromtimestamp(HUNTER_REFERENCE.stat().st_mtime).isoformat(),
              'bb_to_game': HUNTER_BB_DIRECTIONS, 'marksman': {}}
    left, right = anims['gambler_dodge_left'], anims['gambler_dodge_right']
    mirrored = mirror_animation(left, right, groups)
    project['animations'][project['animations'].index(right)] = mirrored
    for name, anim in anims.items():
        if name.startswith('marksman_dodge_'):
            report['marksman'][name] = quarter_turn(anim, groups)
    report['jump_repair'] = repair_jump(anims['hunter_jump'])
    for name in ('gambler_dodge_forward', 'gambler_dodge_back', 'gambler_dodge_left'):
        assert anims[name] == next(a for a in source['animations'] if a['name'] == name)
    stage = _project_path(ROOT / 'build/hunter-reference-checks/artist-20260914')
    staged_project = stage / HUNTER_REFERENCE.name
    write(staged_project, project)
    durations = {a['name']: round(a['length'] * 20) for a in project['animations']}
    import_project(staged_project, stage / 'exports', durations, HUNTER_BB_DIRECTIONS)
    if HUNTER_REFERENCE.read_bytes() != original:
        raise RuntimeError('BB saved a newer version during processing; no source/runtime files changed. Run again.')
    backup = _project_path(ROOT / 'art/guardian_animations/backups' / ('hunter-artist-' + datetime.now().strftime('%Y%m%d-%H%M%S')))
    backup.mkdir(parents=True, exist_ok=False)
    (backup / HUNTER_REFERENCE.name).write_bytes(original)
    for name in durations:
        path = CLIPS / (name + '.json')
        if path.exists(): shutil.copy2(path, backup / path.name)
    report['backup'] = str(backup)
    shutil.copyfile(staged_project, HUNTER_REFERENCE)
    for path in (stage / 'exports').glob('*.json'): shutil.copyfile(path, CLIPS / path.name)
    report['result_sha256'] = hashlib.sha256(HUNTER_REFERENCE.read_bytes()).hexdigest()
    write(stage / 'report.json', report)
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == '__main__': main()
