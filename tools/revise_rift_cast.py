"""Re-author `rift_cast` from the 2026-09-12 video reference (Warlock healing rift).

Reference motion (docs/ARC_WARLOCK_ABILITY_REFERENCE.md §2), on a 24 tick cast:
  0.00-0.20s  stand, arms at the chest (still the gun pose)
  0.25-0.50s  waist bends slightly, body turns sideways, left arm rises across the
              head to the right, right arm drops relaxed, knees bend and the body
              starts to float
  0.50-0.95s  hold that pose (the glow builds)
  0.98-1.20s  left arm sweeps from upper-right to lower-left, the float ends
  end         legs straighten and both hands return to the chest / gun pose

Only `rift_cast` is replaced; the other twelve Hunter/Warlock clips are copied through
untouched, and the previous project is backed up before writing.

One-off revision: it discards whatever `rift_cast` currently holds, so do NOT re-run it
after hand-authoring that clip in Blockbench. Hand edits go back to the game with
`guardian_blockbench.py import --hunter-warlock`, which preserves the project as-is.

Sign conventions (see guardian_blockbench.py): arm/leg bone X raises the limb forward,
arm elbow flexion is positive on the `__bend` helper while knee flexion is negative,
and a positive model-space Y offset lifts every bone (the accepted clips pass a negative
one for their crouch).
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import shutil
from datetime import datetime
from pathlib import Path
import numpy as np
from revise_arc_reference import rotation, euler_near, key, write
from guardian_blockbench import import_project

ROOT = _project_path(Path(__file__)).resolve().parents[1]
PROJECT = _project_path(ROOT / 'art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel')
CLIPS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')
NAME = 'rift_cast'

FIELDS = ('t', 'lift', 'pitch', 'yaw',
          'laX', 'laY', 'laZ', 'laElbow',
          'raX', 'raY', 'raZ', 'raElbow',
          'thigh', 'knee')
F = {name: i for i, name in enumerate(FIELDS)}

KEYS = [
    (0,   0,    0,   0,     0,  0,   0,  0,     0,   0,  0,  0,     0,   0),
    (4,   1.5, -4,  12,    60,  8,  16, 20,    12, -16, 10, 30,     8, -16),
    (8,   5,  -10,  32,   140, 8,   38, 15,    18, -20, 12, 25,    22, -45),
    (15,  5,  -10,  32,   140, 8,   38, 15,    18, -20, 12, 25,    22, -45),
    (19,  2,   -6,  18,    -6,  6, -60, 35,    14, -14, 10, 20,    12, -24),
    (24,  0,    0,   0,     0,  0,   0,  0,     0,   0,  0,  0,     0,   0),
]


def sample(t, field):
    return float(np.interp(t, [k[0] for k in KEYS], [k[F[field]] for k in KEYS]))


def main():
    if '--force' not in sys.argv:
        raise SystemExit('Refusing to run: rift_cast is hand-authored now. '
                         'Pass --force only if you really want to replace it (a backup is still written).')
    data = json.loads(PROJECT.read_text(encoding='utf-8'))
    clip = next(a for a in data['animations'] if a['name'] == NAME)
    length = round(float(clip['length']) * 20)
    groups = {g['name']: g for g in data['groups']}
    previous = {n: np.zeros(3) for n in groups}
    animators = {}
    for t in np.arange(0, length + 0.01, .5):
        lift, pitch, yaw = sample(t, 'lift'), sample(t, 'pitch'), sample(t, 'yaw')
        body = rotation([pitch, yaw, 0])
        pivot = np.array([0, 12, 0])
        offset = np.array([0, lift, 0])
        for bone, g in groups.items():
            a = animators.setdefault(g['uuid'], dict(name=bone, type='bone', keyframes=[]))
            if bone.endswith('__bend'):
                if bone == 'leftArm__bend':
                    angle = sample(t, 'laElbow')
                elif bone == 'rightArm__bend':
                    angle = sample(t, 'raElbow')
                else:
                    angle = sample(t, 'knee')
                a['keyframes'].append(key(float(t), 'rotation', [angle, 0, 0]))
                continue
            origin = np.array(g['origin'])
            pos = pivot + body @ (origin - pivot) + offset - origin
            m = body
            if bone.endswith('Leg'):
                m = rotation([sample(t, 'thigh'), yaw * .5, 0])
                pos = offset
            elif bone.endswith('Arm'):
                prefix = 'la' if bone == 'leftArm' else 'ra'
                m = body @ rotation([sample(t, prefix + 'X'), sample(t, prefix + 'Y'), sample(t, prefix + 'Z')])
            elif bone == 'head':
                m = body @ rotation([-pitch * .6, -yaw * .6, 0])
            angles = euler_near(m, previous[bone])
            previous[bone] = angles
            a['keyframes'].extend([key(float(t), 'position', pos), key(float(t), 'rotation', angles)])
    clip['animators'] = animators

    backup = _project_path(ROOT / 'art/guardian_animations/backups' / ('rift-cast-' + datetime.now().strftime('%Y%m%d-%H%M%S')))
    backup.mkdir(parents=True, exist_ok=True)
    shutil.copy2(PROJECT, _project_path(backup / PROJECT.name))
    if (CLIPS / (NAME + '.json')).exists():
        shutil.copy2(CLIPS / (NAME + '.json'), backup / (NAME + '.json'))
    write(PROJECT, data)
    durations = {a['name']: round(float(a['length']) * 20) for a in data['animations']}
    import_project(PROJECT, CLIPS, durations)
    print('rift_cast %d ticks rewritten; backup=%s' % (length, backup.name))


if __name__ == '__main__':
    main()
