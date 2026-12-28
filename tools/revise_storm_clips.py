"""Re-author the Stormtrance clips (`storm_cast` / `storm_idle` / `storm_attack`).

Problems in the generated data this fixes:
  1. The old pose raised both arms 60-100 deg FORWARD with 40-95 deg of elbow flexion and a
     `spread` constant applied as `∓Z`, which folds the forearms across the chest: measured
     hand position was x≈±2.7 / z≈-11 while the shoulder is at x=±5, i.e. the hands meet in
     front ("fishing"). Outward splay is left `+Z` / right `-Z`, and it only tilts the arm,
     so the pose is now built from an explicit outward angle with straight-ish elbows.
  2. That spread was baked into every frame including the first, so it could not build up
     during the cast. `storm_cast` now opens from the neutral pose outward.
  3. `storm_idle` (and every `*idle`) had NO leg tracks at all, while torso/head/arms carried
     the hover offset - the legs were left behind and the hip stretched.
  4. The hip-drop compensation used different thigh factors per leg (right 5*d, left 3.5*d),
     splaying the legs differently; both legs now share one factor, and the cast no longer
     dips the feet below the ground.

Only these three clips are replaced. `rift_cast` and the other nine clips are copied
through untouched, and the previous project is backed up before writing.

One-off revision: it discards whatever those three clips currently hold, so do not re-run it
after hand-authoring them. Hand edits go back to the game with
`guardian_blockbench.py import --hunter-warlock`.

Rig conventions: arm `x` raises forward, arm `out` splays the arm away from the body
(left `+Z`, right `-Z`; 90 = straight out to the side), elbow flexion is positive,
`lift` moves the whole model up in model pixels, negative `pitch` bows forward.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import shutil
import sys
from datetime import datetime
from pathlib import Path
import numpy as np
from revise_arc_reference import rotation, euler_near, key, write
from guardian_blockbench import import_project

ROOT = _project_path(Path(__file__)).resolve().parents[1]
PROJECT = _project_path(ROOT / 'art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel')
CLIPS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')
NAMES = ('storm_cast', 'storm_idle', 'storm_attack')

FIELDS = ('t', 'lift', 'pitch', 'yaw',
          'raX', 'raOut', 'raElbow',
          'laX', 'laOut', 'laElbow')
F = {name: i for i, name in enumerate(FIELDS)}

HOLD = (20, 50, 15)          # settled Stormtrance pose: arms open, elbows nearly straight
KEYS = {
    'storm_cast': [
        (0,  0,   0,   0,  0,   0,   0,   0,   0,   0),
        (5,  0,   6,   0,  45,  20,  65,  45,  20,  65),
        (10, 1,   0,   0,  28,  52,  22,  28,  52,  22),
        (15, 2,   0,   0,  23,  51,  18,  23,  51,  18),
        (20, 1,   0,   0, *HOLD, *HOLD),
    ],
    'storm_idle': [
        (0,  1,   0,   0, *HOLD, *HOLD),
        (20, 1.3, 3,   0,  24,  47,  12,  17,  53,  18),
        (40, 1,   0,   0, *HOLD, *HOLD),
    ],
    'storm_attack': [
        (0,  1,   0,   0, *HOLD, *HOLD),
        (3,  1,  -6,  -8,  72,  14,  28,  16,  55,  12),
        (6,  1,  -8,   5,  20,  45,  15,  72,  14,  28),
        (10, 1,   0,   0, *HOLD, *HOLD),
    ],
}


def sample(keys, t, field):
    return float(np.interp(t, [k[0] for k in keys], [k[F[field]] for k in keys]))


def build(keys, length, groups):
    previous = {n: np.zeros(3) for n in groups}
    animators = {}
    for t in np.arange(0, length + 0.01, .5):
        lift, pitch, yaw = sample(keys, t, 'lift'), sample(keys, t, 'pitch'), sample(keys, t, 'yaw')
        drop = max(0.0, -lift)
        body = rotation([pitch, yaw, 0])
        pivot = np.array([0, 12, 0])
        offset = np.array([0, lift, 0])
        for bone, g in groups.items():
            a = animators.setdefault(g['uuid'], dict(name=bone, type='bone', keyframes=[]))
            if bone.endswith('__bend'):
                if bone == 'rightArm__bend':
                    angle = sample(keys, t, 'raElbow')
                elif bone == 'leftArm__bend':
                    angle = sample(keys, t, 'laElbow')
                else:
                    angle = -drop * 9
                a['keyframes'].append(key(float(t), 'rotation', [angle, 0, 0]))
                continue
            origin = np.array(g['origin'])
            pos = pivot + body @ (origin - pivot) + offset - origin
            m = body
            if bone.endswith('Leg'):
                m = rotation([drop * 5, yaw * .5, 0])
                pos = offset
            elif bone.endswith('Arm'):
                right = bone == 'rightArm'
                prefix = 'ra' if right else 'la'
                m = body @ rotation([sample(keys, t, prefix + 'X'), -12 if right else 12,
                                     -sample(keys, t, prefix + 'Out') if right else sample(keys, t, prefix + 'Out')])
            elif bone == 'head':
                m = body @ rotation([-pitch * .6, -yaw * .6, 0])
            angles = euler_near(m, previous[bone])
            previous[bone] = angles
            a['keyframes'].extend([key(float(t), 'position', pos), key(float(t), 'rotation', angles)])
    return animators


def main():
    if '--force' not in sys.argv:
        raise SystemExit('Refusing to run: storm_cast/storm_idle/storm_attack are hand-authored now. '
                         'Pass --force only if you really want to replace them (a backup is still written).')
    data = json.loads(PROJECT.read_text(encoding='utf-8'))
    groups = {g['name']: g for g in data['groups']}
    backup = _project_path(ROOT / 'art/guardian_animations/backups' / ('storm-clips-' + datetime.now().strftime('%Y%m%d-%H%M%S')))
    backup.mkdir(parents=True, exist_ok=True)
    shutil.copy2(PROJECT, _project_path(backup / PROJECT.name))
    for name in NAMES:
        anim = next(a for a in data['animations'] if a['name'] == name)
        length = round(float(anim['length']) * 20)
        anim['animators'] = build(KEYS[name], length, groups)
        if (CLIPS / (name + '.json')).exists():
            shutil.copy2(CLIPS / (name + '.json'), backup / (name + '.json'))
        print('%s: %d ticks, %d animators (legs included)' % (name, length, len(anim['animators'])))
    write(PROJECT, data)
    durations = {a['name']: round(float(a['length']) * 20) for a in data['animations']}
    import_project(PROJECT, CLIPS, durations)
    print('backup =', backup.name)


if __name__ == '__main__':
    main()
