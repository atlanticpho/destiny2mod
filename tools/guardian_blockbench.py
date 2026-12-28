"""Export/import editable Blockbench projects for Guardian clips (numeric keys only)."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import math
import uuid
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[1]
CLIPS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')
PROJECT = _project_path(ROOT / 'art/guardian_animations/guardian_barricades_mc_rig.bbmodel')
HUNTER_WARLOCK = _project_path(ROOT / 'art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel')
HUNTER_REFERENCE = _project_path(ROOT / 'art/guardian_animations/guardian_hunter_reference_20260913.bbmodel')
# This project's artist uses BB view-left/view-right. At neutral game yaw,
# its BB-left roll leans toward -X, which is the player's right (D).
# Remap clip names only; bone names, coordinates and authored curves stay intact.
HUNTER_BB_DIRECTIONS = {
    f'{kind}_dodge_{side}': f'{kind}_dodge_{other}'
    for kind in ('gambler', 'marksman')
    for side, other in (('left', 'right'), ('right', 'left'))
}
NAMES = ('barricade', 'rally_barricade', 'barricade_sword', 'rally_barricade_sword')


def project_durations(path):
    """Per-clip lengths as authored in Blockbench, so hand-edited clips export as-is."""
    data = json.loads(path.read_text(encoding='utf-8'))
    return {anim['name']: int(round(float(anim['length']) * 20)) for anim in data['animations']}


def uid(name):
    return str(uuid.uuid5(uuid.NAMESPACE_URL, 'destiny2mod/guardian/' + name))


def convert(values, kind):
    x, y, z = values
    # This mapping is its own inverse. Bend helpers: X=flexion, Z=bend axis.
    if kind == 'bend':
        return [y, z, x]
    if kind == 'position':
        return [x, y, z]
    return [-x, -y, z]


def restore(values, kind):
    return [values[2], values[0], values[1]] if kind == 'bend' else convert(values, kind)


def local_rotation(values):
    # The authoring rig already matches ModelPart's local axes and ZYX order.
    return [values[0], values[1], values[2]]


def swing(values):
    """Direction-preserving swing for PlayerAnimator's two-parameter skin bend.

    Full three-axis rotation is also retained for rigid armor and held items.
    """
    x, y, z = map(math.radians, values)
    # Transform the local down axis (0,1,0) by Rz Ry Rx.
    dx = math.cos(z)*math.sin(y)*math.sin(x)-math.sin(z)*math.cos(x)
    dy = math.sin(z)*math.sin(y)*math.sin(x)+math.cos(z)*math.cos(x)
    dz = math.cos(y)*math.sin(x)
    angle = math.acos(max(-1, min(1, dy)))
    axis = math.atan2(dx, dz) if abs(dx)+abs(dz)>1e-9 else 0
    return [math.degrees(axis), math.degrees(angle), 0]


def bake_keys(keys):
    """Bake numeric linear/Catmull-Rom curves at half-tick intervals for runtime."""
    keys = sorted(keys, key=lambda k: float(k['time']))
    times = [round(float(k['time']) * 20, 6) for k in keys]
    if len(set(times)) != len(times):
        raise ValueError('Duplicate keyframe time')
    values = []
    for k in keys:
        if len(k['data_points']) != 1:
            raise ValueError('Split pre/post keyframes are not supported')
        if k.get('interpolation', 'linear') not in ('linear', 'catmullrom'):
            raise ValueError('Use linear or Catmull-Rom interpolation')
        values.append([float(k['data_points'][0][axis]) for axis in ('x', 'y', 'z')])
    if not times:
        return []
    samples = sorted(set(times + [i / 2 for i in range(math.ceil(times[-1]*2)+1) if times[0] <= i / 2 <= times[-1]]))
    result = []
    for t in samples:
        if t in times:
            result.append([t, *values[times.index(t)]])
            continue
        i = next(i for i in range(len(times)-1) if times[i] < t < times[i+1])
        u = (t-times[i])/(times[i+1]-times[i])
        catmull = any(k.get('interpolation') == 'catmullrom' for k in keys[i:i+2])
        v = []
        for axis in range(3):
            a, b = values[i][axis], values[i+1][axis]
            if catmull:
                p, q = values[max(0,i-1)][axis], values[min(len(values)-1,i+2)][axis]
                v.append(.5*((2*a)+(-p+b)*u+(2*p-5*a+4*b-q)*u*u+(-p+3*a-3*b+q)*u*u*u))
            else:
                v.append(a+(b-a)*u)
        result.append([t, *v])
    return result


def export_project(path):
    elements, outliner = [], []

    def cube(name, lo, hi, color):
        element = dict(name=name, type='cube', uuid=uid(name), origin=[0, 0, 0],
                       rotation=[0, 0, 0], color=color, **{'from': lo, 'to': hi},
                       faces={f: {'uv': [0, 0, 4, 4], 'texture': False}
                              for f in ('north', 'south', 'east', 'west', 'up', 'down')})
        elements.append(element)
        return element['uuid']

    def group(name, origin, children):
        return dict(name=name, uuid=uid(name), origin=origin, rotation=[0, 0, 0],
                    export=True, visibility=True, children=children)

    outliner.append(group('head', [0, 24, 0], [cube('head_cube', [-4, 24, -4], [4, 32, 4], 0)]))
    outliner.append(group('torso', [0, 24, 0], [
        group('body__bend', [0, 18, 0], [cube('chest', [-4, 18, -2], [4, 24, 2], 1)]),
        cube('waist', [-4, 12, -2], [4, 18, 2], 1)]))
    for side, x in [('left', 5), ('right', -5)]:
        outliner.append(group(side + 'Arm', [x, 22, 0], [
            cube(side + '_upper_arm', [x-2, 18, -2], [x+2, 22, 2], 2),
            group(side + 'Arm__bend', [x, 18, 0], [
                cube(side + '_forearm', [x-2, 10, -2], [x+2, 18, 2], 3)])]))
        x = 1.9 if side == 'left' else -1.9
        outliner.append(group(side + 'Leg', [x, 12, 0], [
            cube(side + '_thigh', [x-2, 6, -2], [x+2, 12, 2], 4),
            group(side + 'Leg__bend', [x, 6, 0], [
                cube(side + '_shin', [x-2, 0, -2], [x+2, 6, 2], 5)])]))
    animations = []
    for name in NAMES:
        clip = json.loads((CLIPS / (name + '.json')).read_text(encoding='utf-8'))
        animators = {}
        for track, frames in clip['tracks'].items():
            bone, kind = track.split('.')
            local = clip.get('rig') == 'blockbench_local_v2'
            if local and kind == 'bend':
                continue  # Skin swings are derived from the full rigid joint rotation.
            joint = kind == 'joint_rotation'
            target = ('body' if bone == 'torso' else bone) + '__bend' if joint else bone + '__bend' if kind == 'bend' else bone
            animator = animators.setdefault(uid(target), dict(name=target, type='bone', keyframes=[]))
            for tick, *values in frames:
                xyz = local_rotation(values) if local and kind in ('rotation','joint_rotation') else convert(values, kind)
                animator['keyframes'].append(dict(uuid=uid(f'{name}/{track}/{tick}'),
                    channel='rotation' if kind in ('bend','joint_rotation') else kind, time=tick/20,
                    interpolation='linear', data_points=[dict(zip(('x', 'y', 'z'), map(str, xyz)))]))
        animations.append(dict(uuid=uid(name), name=name, loop='once', override=False,
                               length=clip['length_ticks']/20, snapping=20, animators=animators))
    data = dict(meta={'format_version': '4.10', 'model_format': 'free', 'box_uv': False},
                name='Guardian barricade animation editor', resolution={'width': 64, 'height': 64},
                elements=elements, outliner=outliner, textures=[], animations=animations)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')
    print(path)


def import_project(path, output, durations=None, name_map=None, interpolations=None):
    durations = durations or dict.fromkeys(NAMES, 30)
    interpolations = interpolations or {}
    if not set(interpolations) <= set(durations) or any(value not in ('linear', 'smoothstep') for value in interpolations.values()):
        raise ValueError('Interpolation must be linear/smoothstep for an expected animation')
    if name_map is None:
        # 2026-09-16：闪避的左右名字不再对调 —— Blockbench 里的名字就是游戏里的名字。
        name_map = {}
    data = json.loads(path.read_text(encoding='utf-8'))
    pending = {}
    for anim in data['animations']:
        name = anim['name']
        if name not in durations:
            raise ValueError('Do not rename animations: ' + name)
        if name in pending:
            raise ValueError('Duplicate animation: ' + name)
        # Cast duration is fixed by the server. Do not silently rescale the release timing.
        length = durations[name]
        if abs(float(anim['length']) * 20 - length) > .001:
            raise ValueError(f'Keep {name} length at {length / 20} seconds to match server timing.')
        tracks = {}
        for animator in anim['animators'].values():
            bone = animator.get('name', '')
            bend = bone.endswith('__bend')
            target = bone.removesuffix('__bend')
            if target not in ('torso', 'head', 'leftArm', 'rightArm', 'leftLeg', 'rightLeg', 'body'):
                # 运行时没有对应骨骼（例如 Blockbench 给根组自动建的 animator）→ 跳过并提示，不阻断导入。
                print('  skip bone without runtime slot: ' + bone)
                continue
            channels = {}
            for key in animator.get('keyframes', []):
                channels.setdefault(key['channel'], []).append(key)
            for channel, keys in channels.items():
                if bend and channel != 'rotation':
                    if channel == 'position' and all(all(float(p.get(a, 0)) == 0 for a in ('x','y','z')) for k in keys for p in k['data_points']):
                        continue  # Blockbench may insert neutral helper-position keys.
                    raise ValueError('Bend helpers support rotation only')
                kind = 'bend' if bend else channel
                if kind not in ('position', 'rotation', 'bend') or (target == 'body' and kind != 'bend'):
                    raise ValueError('Unsupported transform')
                for tick, *point in bake_keys(keys):
                    values = local_rotation(point) if kind in ('rotation', 'bend') else restore(point, kind)
                    if not 0 <= tick <= length or not all(math.isfinite(v) for v in values):
                        raise ValueError('Invalid keyframe')
                    runtime_target = 'torso' if bend and target == 'body' else target
                    if bend:
                        tracks.setdefault(runtime_target + '.joint_rotation', []).append([tick, *values])
                        values = swing(values)
                    tracks.setdefault(runtime_target + '.' + kind, []).append([tick, *values])
        for frames in tracks.values():
            frames.sort(key=lambda f: f[0])
            if len({f[0] for f in frames}) != len(frames):
                raise ValueError('Duplicate keyframe time')
        # Torso-local bend must not be reapplied as a global bend to head/arms.
        tracks['body.bend'] = [[0,0,0,0],[length,0,0,0]]
        pending[name] = dict(length_ticks=length, rig='blockbench_local_v2', description='Identity local rig; full rigid joint rotations and skin swing; half-tick curve baking.', tracks=tracks)
        if name in interpolations:
            pending[name]['interpolation'] = interpolations[name]
    for name, clip in pending.items():
        if name.startswith('thundercrash_'):
            clip['blend_in_ticks'] = 2 if name.endswith('_cast') else 0
            clip['blend_out_ticks'] = 3 if name.endswith('_impact') else 0
        elif name.startswith('storm_attack'):
            # 这三段是**首尾相接**的（attack 末帧 = hold 首帧 = end 首帧；end 末帧 = storm_idle 首帧），
            # 默认的 blendIn=2 / blendOut=3 会把手臂按回 incoming（持枪/基础）姿态 —— 就是"手臂抬起/放下"。
            # 这里显式写 0/0；其它片段仍走加载器默认值，行为不变。
            clip['blend_in_ticks'] = 0
            clip['blend_out_ticks'] = 0
    if set(pending) != set(durations):
        raise ValueError('Keep all expected named animations')
    exported_names = [name_map.get(name, name) for name in pending]
    if len(set(exported_names)) != len(exported_names):
        raise ValueError('Animation name mapping must be one-to-one')
    output.mkdir(parents=True, exist_ok=True)
    for name, clip in pending.items():
        runtime_name = name_map.get(name, name)
        if runtime_name != name:
            clip['source_animation'] = name
            print(f'  BB {name} -> game {runtime_name}')
        (output / (runtime_name + '.json')).write_text(json.dumps(clip, indent=2) + '\n', encoding='utf-8')
    print(f'Wrote {len(pending)} clips to', output)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('mode', choices=('export', 'import'))
    parser.add_argument('--project', type=Path, default=None,
                        help='Blockbench project (default: barricade rig, or the Hunter/Warlock rig with --hunter-warlock)')
    parser.add_argument('--output', type=Path, default=CLIPS)
    parser.add_argument('--interpolation', choices=('linear','smoothstep'), default=None,
                        help='Explicit runtime interpolation for baked imports; omitted keeps existing clip behavior')
    parser.add_argument('--arc', action='store_true', help='Import pulse_throw (26 ticks) and seismic_strike (22 ticks)')
    parser.add_argument('--mobility', action='store_true', help='Import Ballistic Slam and four Thruster directions')
    parser.add_argument('--thunderclap', action='store_true', help='Import thunderclap charge/release')
    parser.add_argument('--combat', action='store_true', help='Import basic melee and Fists of Havoc animations')
    parser.add_argument('--hunter-warlock', action='store_true',
                        help='Import the 13 Hunter/Warlock clips; lengths are taken from the project, so hand-authored edits export as-is')
    parser.add_argument('--hunter-reference', action='store_true',
                        help='Import the dedicated 2026-09-13 Hunter video-reference project')
    args = parser.parse_args()
    project = args.project or (HUNTER_REFERENCE if args.hunter_reference else HUNTER_WARLOCK if args.hunter_warlock else PROJECT)
    if args.mode == 'export':
        export_project(project)
    else:
        if args.hunter_warlock or args.hunter_reference:
            durations = project_durations(project)
            for name, length in durations.items():
                shipped = CLIPS / (name + '.json')
                if shipped.exists() and json.loads(shipped.read_text(encoding='utf-8'))['length_ticks'] != length:
                    print('Length changed: %s is now %d ticks; update the matching server action duration in ArcClassAbilities.' % (name, length))
        else:
            durations = {'ballistic_slam':40,'ballistic_land':10,'thruster_forward':8,'thruster_back':8,'thruster_left':8,'thruster_right':8} if args.mobility else {'thunderclap_charge':40,'thunderclap_release':14} if args.thunderclap else {'basic_melee':12,'fists_cast':18,'fists_punch':12,'fists_slam':40,'fists_land':10,'fists_idle':40} if args.combat else {'pulse_throw':26,'seismic_strike':22} if args.arc else None
        import_project(project, args.output, durations,
                       name_map=HUNTER_BB_DIRECTIONS if args.hunter_reference else None,
                       interpolations=dict.fromkeys(durations or NAMES, args.interpolation) if args.interpolation else None)
