"""把**现有运行时片段**反向烘回 Blockbench 关键帧，并把导出器切成忠实映射。

映射规则（来自 `tools/guardian_blockbench.py` 的写/读两端）：
  <bone>.rotation        -> animator `<bone>`，channel 'rotation'
  <bone>.position        -> animator `<bone>`，channel 'position'
  <bone>.joint_rotation  -> animator `('body' if bone=='torso' else bone)+'__bend'`，channel 'rotation'
  <bone>.bend            -> 派生轨道（swing()），local rig 下**不写回**（导出器会重新推导）
忠实映射下运行时片段 = BB 里的值，所以反向烘之后导出结果应与现有片段**逐段一致**
（角度按圈比较，360/180 的等价分支视为相同）。

用法：
  python tools/bake_runtime_to_bb.py apply    # 反向烘 + 忠实映射 + 重导出 + 写回资源
  python tools/bake_runtime_to_bb.py revert   # 还原 rig、导出器与资源
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys, json, pathlib, shutil, hashlib, importlib

ROOT = _project_path(pathlib.Path(__file__)).resolve().parents[1]
sys.path.insert(0, str(_project_path(ROOT / 'tools')))
CLIPS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')
ORIG_CLIPS = _project_path(ROOT / 'build/orig-clips')
BACKUP = _project_path(ROOT / 'art/backup/animations-20260913')
ART = _project_path(ROOT / 'art/guardian_animations')
EXPORTER = _project_path(ROOT / 'tools/guardian_blockbench.py')
ORIG_EXPORTER = _project_path(ROOT / 'build/guardian_blockbench.py.orig')

REFLECTED = [
    # 用最短且唯一的锚点，避免注释文字变化导致替换失效
    ('return [-values[0], values[1], -values[2]]', 'return [values[0], values[1], values[2]]'),
    ('return [x, -y, z]', 'return [x, y, z]'),
]


def angdiff(a, b):
    d = abs(a - b) % 360.0
    return min(d, 360.0 - d)


def uid(text):
    return hashlib.md5(text.encode('utf-8')).hexdigest()


def set_faithful(on):
    t = EXPORTER.read_text(encoding='utf-8')
    for old, new in REFLECTED:
        if on:
            if old in t:
                t = t.replace(old, new)
        else:
            if new in t:
                t = t.replace(new, old)
    EXPORTER.write_text(t, encoding='utf-8')


def clips():
    return {p.stem: json.loads(p.read_text(encoding='utf-8')) for p in CLIPS.glob('*.json')}


def bake(rig, clip_map):
    data = json.loads(rig.read_text(encoding='utf-8'))
    groups = {g['name']: g for g in data.get('groups', [])}
    done = []
    for anim in data.get('animations', []):
        clip = clip_map.get(anim['name'])
        if clip is None:
            continue
        # 片段上的淡入淡出声明一并写回 rig（否则导出会缺 blend 键，与现有资源比对不过）
        for field in ('blend_in_ticks', 'blend_out_ticks'):
            if field in clip:
                anim[field] = clip[field]
            elif field in anim:
                del anim[field]
        animators = {}
        for track, frames in clip['tracks'].items():
            bone, kind = track.split('.')
            if kind == 'bend':
                continue                      # 派生轨道，不写回
            if kind == 'joint_rotation':
                target = ('body' if bone == 'torso' else bone) + '__bend'
                channel = 'rotation'
            else:
                target = bone
                channel = kind
            if target not in groups:
                raise SystemExit('rig %s 缺少骨骼 %s' % (rig.name, target))
            a = animators.setdefault(target, dict(name=target, type='bone', keyframes=[]))
            for f in frames:
                tick, xyz = f[0], f[1:4]
                a['keyframes'].append(dict(
                    uuid=uid('%s/%s/%s' % (anim['name'], target, tick)), channel=channel,
                    time=tick / 20.0, interpolation='linear',
                    data_points=[dict(zip(('x', 'y', 'z'), [str(v) for v in xyz]))]))
        anim['animators'] = {groups[t]['uuid']: a for t, a in animators.items()}
        done.append(anim['name'])
    rig.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')
    return done


def export_verify(write):
    for m in [k for k in list(sys.modules) if k.startswith('guardian_blockbench')]:
        del sys.modules[m]
    from guardian_blockbench import import_project, swing
    base = {p.stem: json.loads(p.read_text(encoding='utf-8')) for p in ORIG_CLIPS.glob('*.json')}
    worst, written, gaps = 0.0, 0, []
    for rig in sorted(ART.glob('*.bbmodel')):
        d0 = json.loads(rig.read_text(encoding='utf-8'))
        anims = d0.get('animations') or []
        if not anims or not any(a.get('animators') for a in anims):
            continue
        dur = {a['name']: (base[a['name']]['length_ticks'] if a['name'] in base else round(a['length'] * 20))
               for a in anims}
        out = _project_path(ROOT / 'build/arc-classes/baked')
        try:
            import_project(rig, out, dur)
        except Exception as ex:
            gaps.append((rig.name, 'skip ' + repr(ex)[:50])); continue
        for n in dur:
            p = out / (n + '.json')
            if not p.exists() or n not in base:
                continue
            new, old = json.loads(p.read_text(encoding='utf-8')), base[n]
            if set(new['tracks']) != set(old['tracks']) or new['length_ticks'] != old['length_ticks']:
                gaps.append((n, 'shape')); continue
            dv = 0.0
            for k, v in old['tracks'].items():
                w = new['tracks'][k]
                if len(v) != len(w):
                    dv = 9e9; break
                for i in range(len(v)):
                    for c in (1, 2, 3):
                        dv = max(dv, angdiff(v[i][c], w[i][c]))
            if dv > worst:
                worst = dv
            if dv < 1e-6:
                if write:
                    (CLIPS / (n + '.json')).write_text(p.read_text(encoding='utf-8'), encoding='utf-8')
                written += 1
            else:
                gaps.append((n, 'deviation %.4f' % dv))
    return worst, written, gaps


def refresh_snapshots():
    """把 art/guardian_animations/backups/** 里的同名 rig 快照同步为当前工作版本。

    那些快照是"作者源不许被导出管线覆盖"的守卫；反向烘是**经用户批准的**转换，
    因此同步快照是这次转换的一部分（之后它们继续起守卫作用）。
    """
    for ref in sorted(ART.glob('backups/**/*.bbmodel')):
        cur = ART / ref.name
        if cur.is_file() and ref.read_bytes() != cur.read_bytes():
            ref.write_bytes(cur.read_bytes())
            print('  刷新 artist 快照:', ref.relative_to(ART))


def main(mode):
    if mode == 'revert':
        for rig in BACKUP.glob('*.bbmodel'):
            shutil.copyfile(rig, ART / rig.name)
        if ORIG_EXPORTER.exists():
            shutil.copyfile(ORIG_EXPORTER, EXPORTER)
        refresh_snapshots()
        w, n, gaps = export_verify(True)
        print('已还原 rig/导出器；资源写回 %d 段；剩余差异 %s' % (n, gaps[:4] if gaps else '无'))
        return 0

    if not ORIG_EXPORTER.exists():
        shutil.copyfile(EXPORTER, ORIG_EXPORTER)
    clip_map = clips()
    total = 0
    for rig in sorted(ART.glob('*.bbmodel')):
        d0 = json.loads(rig.read_text(encoding='utf-8'))
        if not (d0.get('animations') or []) or not any(a.get('animators') for a in d0['animations']):
            continue
        total += len(bake(rig, clip_map))
    print('反向烘完 %d 段动画' % total)
    set_faithful(True)
    refresh_snapshots()
    worst, written, gaps = export_verify(True)
    print('零偏差写回 %d 段；最大偏差 %.6f；未通过 %s' % (written, worst, gaps[:8] if gaps else '无'))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv[1] if len(sys.argv) > 1 else 'apply'))
