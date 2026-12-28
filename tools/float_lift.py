"""术士漂浮动画整体向上位移（默认 3 个单位）。

参考系（见 `tools/rig_frame_fix.py`）：rig 现在与游戏模型空间一致，即 **(左, 下, 后)**，
所以 **+Y 是"下"**；"向上 N 个单位" = 关键帧 `y -= N`。

位移作用于这些动画的**全部 position 通道**（所有骨骼一起抬 = 整体平移，姿势不变）。
改完会把受影响的片段重新导出到 `src/main/resources/.../guardian_animations/`（导出器是恒等映射）。

用法：python tools/float_lift.py [apply|revert] [步长]      # 默认 apply 3
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json, pathlib, sys

ROOT = _project_path(pathlib.Path(__file__)).resolve().parents[1]
sys.path.insert(0, str(_project_path(ROOT / 'tools')))
ART = _project_path(ROOT / 'art/guardian_animations')
CLIPS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')

FLOAT_ANIMS = ['storm_idle', 'storm_cast', 'storm_attack', 'storm_attack_hold', 'storm_attack_end',
               'storm_jump', 'storm_jump_land', 'rift_cast', 'warlock_glide']


def shift(rig, step, names):
    data = json.loads(rig.read_text(encoding='utf-8'))
    touched = []
    for anim in data.get('animations') or []:
        if anim['name'] not in names:
            continue
        n = 0
        for joint in (anim.get('animators') or {}).values():
            for kf in joint.get('keyframes', []):
                if kf.get('channel') != 'position':
                    continue
                for dp in kf.get('data_points') or []:
                    if 'y' in dp:
                        dp['y'] = str(float(dp['y']) + step)
                        n += 1
        if n:
            touched.append(anim['name'])
    if touched:
        rig.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')
    return touched


def main(mode='apply', amount=3.0):
    step = -abs(amount) if mode == 'apply' else abs(amount)
    done = {}
    for rig in sorted(ART.glob('*.bbmodel')):
        names = set(FLOAT_ANIMS)
        touched = shift(rig, step, names)
        if touched:
            done[rig.name] = touched
            print('  %s: %s' % (rig.name, ', '.join(touched)))
    if not done:
        print('没有找到目标动画')
        return 1
    # 重新导出受影响的片段（导出器恒等 ⇒ 导出值 = rig 值）
    for m in [k for k in list(sys.modules) if k.startswith('guardian_blockbench')]:
        del sys.modules[m]
    from guardian_blockbench import import_project
    shipped = {p.stem: json.loads(p.read_text(encoding='utf-8')) for p in CLIPS.glob('*.json')}
    out = _project_path(ROOT / 'build/arc-classes/float')
    for rig in sorted(ART.glob('*.bbmodel')):
        data = json.loads(rig.read_text(encoding='utf-8'))
        anims = data.get('animations') or []
        if not anims or not any(a.get('animators') for a in anims):
            continue
        dur = {a['name']: (shipped[a['name']]['length_ticks'] if a['name'] in shipped else round(a['length'] * 20))
               for a in anims}
        import_project(rig, out, dur)
        for name in FLOAT_ANIMS:
            p = out / (name + '.json')
            if p.exists() and name in shipped:
                (CLIPS / (name + '.json')).write_text(p.read_text(encoding='utf-8'), encoding='utf-8')
    # 报告每个动画的 Y 范围（提示哪些动画的落地/起始被一起抬高了）
    for name in FLOAT_ANIMS:
        p = CLIPS / (name + '.json')
        if not p.exists():
            continue
        t = json.loads(p.read_text(encoding='utf-8'))['tracks'].get('torso.position')
        if t:
            print('  %-18s torso.position Y: 起 %.2f 末 %.2f 范围 %.2f~%.2f'
                  % (name, t[0][2], t[-1][2], min(f[2] for f in t), max(f[2] for f in t)))
    return 0


if __name__ == '__main__':
    mode = sys.argv[1] if len(sys.argv) > 1 else 'apply'
    amount = float(sys.argv[2]) if len(sys.argv) > 2 else 3.0
    raise SystemExit(main(mode, amount))
