"""把游戏里**现有运行时片段**反向导出成可在 Blockbench 里逐个查看的工程（只读运行时，不改任何现有文件）。

规则与 `tools/guardian_blockbench.py` 的导出器互为逆运算：

    <bone>.rotation        -> 骨骼 `<bone>`，channel rotation
    <bone>.position        -> 骨骼 `<bone>`，channel position
    <bone>.joint_rotation  -> 骨骼 `('body' if bone=='torso' else bone)+'__bend'`，channel rotation
    <bone>.bend            -> `local` rig 片段里是派生轨道，不回写；其它 rig 写 `<bone>__bend`

    `convert()` 自身即逆映射（rotation 为 [-x,-y,z]，bend 为 [y,z,x]），
    但 `rig == blockbench_local_v2` 的片段旋转是**原样**存放的，回写时也不换算。

用法：
    python tools/export_anims_to_bb.py              # 导出到 art/guardian_animations/export/
    python tools/export_anims_to_bb.py <输出目录>
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import pathlib
import sys
import uuid

ROOT = _project_path(pathlib.Path(__file__)).resolve().parents[1]
CLIPS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')
ART = _project_path(ROOT / 'art/guardian_animations')
DEFAULT_OUT = ART / 'export'


def uid(name):
    return str(uuid.uuid5(uuid.NAMESPACE_URL, 'destiny2mod/guardian/' + name))


def convert(values, kind):
    x, y, z = values
    if kind == 'bend':
        return [y, z, x]
    if kind == 'position':
        return [x, y, z]
    return [-x, -y, z]


def group_index(data):
    """骨骼名 -> uuid：先按现有工程里的名字找，找不到再用导出器的确定性 uuid。"""
    found = {}

    def walk(items):
        for item in items:
            if isinstance(item, dict):
                if item.get('name'):
                    found.setdefault(item['name'], item['uuid'])
                walk(item.get('children') or [])
    walk(data.get('outliner') or [])
    for grp in data.get('groups', []) or []:
        if grp.get('name'):
            found.setdefault(grp['name'], grp['uuid'])
    return found


def animator(animators, bones, name):
    if name not in animators:
        u = bones.get(name, uid(name))
        animators[name] = dict(uuid=u, name=name, type='bone', keyframes=[])
    return animators[name]


def bake_clip(clip, bones):
    local = clip.get('rig') == 'blockbench_local_v2'
    animators = {}
    for track, frames in clip['tracks'].items():
        bone, kind = track.split('.', 1)
        if local and kind == 'bend':
            continue
        if kind == 'joint_rotation':
            target = ('body' if bone == 'torso' else bone) + '__bend'
        elif kind == 'bend':
            target = bone + '__bend'
        else:
            target = bone
        channel = 'rotation' if kind in ('bend', 'joint_rotation') else kind
        anim = animator(animators, bones, target)
        for tick, *values in frames:
            xyz = values if local and kind in ('rotation', 'joint_rotation') else convert(values, kind)
            anim['keyframes'].append(dict(
                uuid=uid('%s/%s/%s' % (clip.get('name', ''), track, tick)),
                channel=channel, time=tick / 20.0, interpolation='linear',
                data_points=[dict(zip(('x', 'y', 'z'), map(str, xyz)))]))
    for anim in animators.values():
        anim['keyframes'].sort(key=lambda k: k['time'])
    return animators


def main():
    out_dir = _project_path(pathlib.Path(sys.argv[1])) if len(sys.argv) > 1 else DEFAULT_OUT
    clips = {}
    for path in sorted(CLIPS.glob('*.json')):
        try:
            clips[path.stem] = json.loads(path.read_text(encoding='utf-8'))
        except Exception as e:  # noqa: BLE001
            print('跳过（读取失败）', path.name, e)
    rigs = sorted(ART.glob('*.bbmodel'))
    owners = {}
    for rig in rigs:
        try:
            d = json.loads(rig.read_text(encoding='utf-8'))
        except Exception as e:  # noqa: BLE001
            print('跳过 rig', rig.name, e)
            continue
        for a in d.get('animations', []) or []:
            if a.get('name') in clips:
                owners.setdefault(a['name'], rig)
    orphan = sorted(set(clips) - set(owners))
    fallback = ART / 'guardian_first_person_mc_rig.bbmodel'
    template = next((r for r in rigs if r.name == 'guardian_hunter_warlock_mc_rig.bbmodel'), rigs[0] if rigs else None)

    written = 0
    for rig in rigs:
        mine = [n for n, r in owners.items() if r == rig]
        if not mine:
            continue
        data = json.loads(rig.read_text(encoding='utf-8'))
        bones = group_index(data)
        previous = {a.get('name'): a for a in data.get('animations', []) or []}
        anims = []
        for name in sorted(mine):
            clip = clips[name]
            base = previous.get(name) or {}
            entry = dict(base) if base else {}
            entry.update(uuid=uid(name), name=name, loop='once', override=False,
                         length=clip['length_ticks'] / 20.0, snapping=20)
            entry['animators'] = bake_clip(clip, bones)
            anims.append(entry)
        data['animations'] = anims
        dest = out_dir / rig.name
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_text(json.dumps(data, ensure_ascii=False), encoding='utf-8')
        written += 1
        print('%s -> %s（%d 段：%s）' % (rig.name, dest, len(anims), ', '.join(sorted(mine))))

    if orphan and template:
        data = json.loads(template.read_text(encoding='utf-8'))
        bones = group_index(data)
        anims = []
        for name in orphan:
            clip = clips[name]
            anims.append(dict(uuid=uid(name), name=name, loop='once', override=False,
                              length=clip['length_ticks'] / 20.0, snapping=20,
                              animators=bake_clip(clip, bones)))
        data['animations'] = anims
        dest = out_dir / 'zz_no_rig_orphans.bbmodel'
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_text(json.dumps(data, ensure_ascii=False), encoding='utf-8')
        written += 1
        print('没有对应 rig 的片段 -> %s（%d 段：%s）' % (dest, len(anims), ', '.join(orphan)))
    print('共导出 %d 个工程，%d 段动画，输出目录 %s' % (written, len(clips), out_dir))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
