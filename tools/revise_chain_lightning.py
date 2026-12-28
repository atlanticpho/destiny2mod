"""Author `chain_lightning` (Warlock charged melee, action 40) in the Hunter/Warlock rig.

Reference motion (docs/ARC_WARLOCK_ABILITY_REFERENCE.md §3, 2026-09-13 video), on a 16 tick cast:
  0-3    stow the gun, weight drops, the right arm starts to rise
  3-7    right arm extends forward, palm forward, left arm follows to the chest
  7-10   both hands gather in front of the body, glow builds
  10-13  push both hands forward (the orb and branching arcs leave the hands)
  13-16  recoil and return to the gun pose

Only this clip is created/replaced; the other seventeen are copied through untouched and
the project is backed up first. Re-running would discard hand-authored keyframes, so it
refuses unless `--force` is passed (Blockbench edits go back with
`guardian_blockbench.py import --hunter-warlock`).

Sign conventions: arm X raises the limb forward, elbow flexion is positive on `__bend`,
a negative model-space Y offset crouches (positive floats), negative torso pitch leans
forward, and arm Z is the outward spread (left positive / right negative).
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import shutil
import sys
import uuid
from datetime import datetime
from pathlib import Path
import numpy as np
from revise_arc_reference import rotation, euler_near, key, write
from guardian_blockbench import import_project

ROOT = _project_path(Path(__file__)).resolve().parents[1]
PROJECT = _project_path(ROOT / 'art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel')
CLIPS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')
NAME = 'chain_lightning'
TICKS = 16

FIELDS = ('t', 'lift', 'pitch', 'yaw',
          'laX', 'laY', 'laZ', 'laElbow',
          'raX', 'raY', 'raZ', 'raElbow',
          'thigh', 'knee')
F = {name: i for i, name in enumerate(FIELDS)}

KEYS = [
    (0,    0,    0,   0,     0,  0,  0,  0,     0,  0,   0,  0,     0,   0),
    (3,   -1.5, -3,   6,    14,  4,  6, 14,    30, -6, -10, 22,     4, -10),
    (7,   -2,   -6,  10,    60,  6,  8, 40,    72, -8,  -6, 38,    14, -22),
    (10,  -1,  -10,   6,    84,  4,  4, 30,    88, -6,  -2, 26,    16, -26),
    (13,  -0.5,-12,   2,    88,  2,  6, 16,    92, -4,  -6, 14,    10, -18),
    (16,   0,    0,   0,     0,  0,  0,  0,     0,  0,   0,  0,     0,   0),
]


def sample(t, field):
    return float(np.interp(t, [k[0] for k in KEYS], [k[F[field]] for k in KEYS]))


def build_animators(data):
    groups = {g['name']: g for g in data['groups']}
    previous = {name: np.zeros(3) for name in groups}
    animators = {}
    for t in np.arange(0, TICKS + 0.01, .5):
        lift, pitch, yaw = sample(t, 'lift'), sample(t, 'pitch'), sample(t, 'yaw')
        body = rotation([pitch, yaw, 0])
        pivot = np.array([0, 12, 0])
        offset = np.array([0, lift, 0])
        for bone, group in groups.items():
            animator = animators.setdefault(group['uuid'], dict(name=bone, type='bone', keyframes=[]))
            if bone.endswith('__bend'):
                if bone == 'leftArm__bend':
                    angle = sample(t, 'laElbow')
                elif bone == 'rightArm__bend':
                    angle = sample(t, 'raElbow')
                else:
                    angle = sample(t, 'knee')
                animator['keyframes'].append(key(float(t), 'rotation', [angle, 0, 0]))
                continue
            origin = np.array(group['origin'])
            pos = pivot + body @ (origin - pivot) + offset - origin
            matrix = body
            if bone.endswith('Leg'):
                matrix = rotation([sample(t, 'thigh'), yaw * .5, 0])
                pos = offset
            elif bone.endswith('Arm'):
                prefix = 'la' if bone == 'leftArm' else 'ra'
                matrix = body @ rotation([sample(t, prefix + 'X'), sample(t, prefix + 'Y'), sample(t, prefix + 'Z')])
            elif bone == 'head':
                matrix = body @ rotation([-pitch * .6, -yaw * .6, 0])
            angles = euler_near(matrix, previous[bone])
            previous[bone] = angles
            animator['keyframes'].extend([key(float(t), 'position', pos), key(float(t), 'rotation', angles)])
    return animators


def main():
    data = json.loads(PROJECT.read_text(encoding='utf-8'))
    existing = next((a for a in data['animations'] if a['name'] == NAME), None)
    if existing is not None and '--force' not in sys.argv:
        raise SystemExit('Refusing to run: ' + NAME + ' already exists in the project. '
                         'Pass --force to replace it (a backup is still written).')
    template = next(a for a in data['animations'] if a['name'] == 'rift_cast')
    clip = dict(template)
    clip['uuid'] = str(uuid.uuid4())
    clip['name'] = NAME
    clip['length'] = TICKS / 20
    clip['loop'] = 'once'
    clip['animators'] = build_animators(data)
    if existing is not None:
        data['animations'][data['animations'].index(existing)] = clip
    else:
        data['animations'].append(clip)

    backup = _project_path(ROOT / 'art/guardian_animations/backups' / ('chain-lightning-' + datetime.now().strftime('%Y%m%d-%H%M%S')))
    backup.mkdir(parents=True, exist_ok=True)
    shutil.copy2(PROJECT, _project_path(backup / PROJECT.name))
    if (CLIPS / (NAME + '.json')).exists():
        shutil.copy2(CLIPS / (NAME + '.json'), backup / (NAME + '.json'))
    write(PROJECT, data)
    durations = {a['name']: round(float(a['length']) * 20) for a in data['animations']}
    import_project(PROJECT, CLIPS, durations)
    print('%s %d ticks written; clips=%d; backup=%s' % (NAME, TICKS, len(durations), backup.name))


if __name__ == '__main__':
    main()
