"""Generate the first-person arm rig so the chain-lightning cast can be keyed in Blockbench.

The game's first-person arms are drawn by code (`ArcFirstPersonRenderer`): for each hand the pose is
a camera-space translation plus X/Y/Z rotations, applied to the vanilla arm model. This script writes
a tiny two-arm rig with exactly those channels so the motion can be keyed visually:

  * one bone per arm, shoulder pivot at (0, 12, 0), cube extending downward (4x12x4 px like the player arm)
  * bone `position` = camera-space offset in **pixels** (the code uses blocks, so 1 block = 16 px;
    x is mirrored per hand: +x is the LEFT hand, -x is the right hand)
  * bone `rotation` = X pitch / Y yaw / Z roll in degrees, with yaw and roll mirrored per hand
  * animation `chain_lightning_fp`, 16 ticks, matching the current numbers in
    `ArcFirstPersonRenderer.CHAIN` (right hand's table; the left hand is the mirror)

Key it here, then the numbers are ported back into the code 1:1 (see the animation README).
Re-runnable: it always rebuilds the file from the table below.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import uuid
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[1]
TARGET = _project_path(ROOT / 'art/guardian_animations/guardian_first_person_mc_rig.bbmodel')

# tick, x, y, z (blocks), pitch, yaw, roll -- right hand; the left hand mirrors x/yaw/roll.
KEYS = [
    (0, .52, -.46, -.24, 35, 18, 0),
    (3, .30, -.34, -.46, 64, -6, -16),
    (7, .08, -.04, -.62, 92, -22, -10),
    (10, .05, .02, -.70, 104, -26, -6),
    (13, .28, -.30, -.46, 66, -6, 8),
    (16, .52, -.46, -.24, 35, 18, 0),
]


def keyframe(time, values):
    return {"channel": "rotation", "data_points": [{"x": str(values[0]), "y": str(values[1]), "z": str(values[2])}],
            "uuid": str(uuid.uuid4()), "time": time, "color": -1, "interpolation": "linear"}


def position(time, values):
    frame = keyframe(time, values)
    frame["channel"] = "position"
    return frame


def bone(name, x0, x1):
    return {
        "name": name, "origin": [0, 12, 0], "color": 0 if x0 > 0 else 2, "uuid": str(uuid.uuid4()),
        "export": True, "mirror_uv": False, "isOpen": True, "locked": False, "visibility": True,
        "autouv": 0, "children": [],
    }, {
        "name": name + "_cube", "box_uv": False, "rescale": False, "locked": False, "render_order": "default",
        "allow_mirror_modeling": True, "from": [x0, 0, -2], "to": [x1, 12, 2], "autouv": 0, "color": 0,
        "origin": [0, 12, 0], "uuid": str(uuid.uuid4()),
        "faces": {side: {"uv": [0, 0, 4, 4]} for side in ("north", "east", "south", "west", "up", "down")},
        "type": "cube", "name": name + "_cube",
    }


def main():
    groups, elements = [], []
    for name, x0, x1 in (("leftArm", 4, 8), ("rightArm", -8, -4)):
        group, cube = bone(name, x0, x1)
        groups.append(group)
        elements.append(cube)
    animators = {}
    for group in groups:
        left = group['name'].startswith('left')
        side = 1 if left else -1
        frames = []
        for tick, x, y, z, pitch, yaw, roll in KEYS:
            frames.append(position(tick / 20, [side * x * 16, y * 16, z * 16]))
            frames.append(keyframe(tick / 20, [pitch, -side * yaw, -side * roll]))
        animators[group['uuid']] = {"name": group['name'], "type": "bone", "rotation_global": True,
                                   "quaternion_interpolation": False,
                                   "keyframes": sorted(frames, key=lambda f: (f['time'], f['channel']))}
    project = {
        "meta": {"format_version": "5.0", "model_format": "free", "box_uv": False},
        "name": "guardian_first_person_mc_rig", "model_identifier": "", "visible_box": [1, 1, 0],
        "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [],
        "unhandled_root_fields": {}, "resolution": {"width": 64, "height": 64},
        "elements": elements, "groups": groups, "outliner": [g['uuid'] for g in groups],
        "textures": [], "animations": [{
            "uuid": str(uuid.uuid4()), "name": "chain_lightning_fp", "loop": "once", "override": False,
            "length": 0.8, "snapping": 20, "selected": False, "group_name": "", "scope": 0,
            "anim_time_update": "", "blend_weight": "", "start_delay": "", "loop_delay": "",
            "animators": animators,
        }],
    }
    TARGET.write_text(json.dumps(project), encoding='utf-8')
    print('wrote %s (%d groups, 1 animation)' % (TARGET.relative_to(ROOT), len(groups)))


if __name__ == '__main__':
    main()
