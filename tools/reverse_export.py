"""把**当前游戏内**的动画反向转换为"坐标正确"的 Blockbench 源。

背景：`tools/guardian_blockbench.py` 原来在导出时做了两件反直觉的事——
  * `convert(...,'position')` → `[x, -y, z]`（BB 往上 = 游戏往下）
  * `local_rotation` → `[-x, y, -z]`（BB 与游戏左右/朝向镜像）
本工具把两处改成**忠实映射**，并把 BB 数据做等价变换，使运行时输出与改动前**零偏差**
（角度用 [0,1) 圈规范化后比较，`180` 与 `-180` 视为同一个角度）。

用法：
  python tools/reverse_export.py apply    # 忠实化 + 转 BB 数据 + 重新导出并写回资源
  python tools/reverse_export.py revert   # 从 art/backup/animations-20260913 还原 rig 与导出器
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys, json, pathlib, shutil, math

ROOT = _project_path(pathlib.Path(__file__)).resolve().parents[1]
sys.path.insert(0, str(_project_path(ROOT / 'tools')))
EXPORTER = _project_path(ROOT / 'tools' / 'guardian_blockbench.py')
BACKUP = _project_path(ROOT / 'art' / 'backup' / 'animations-20260913')
ORIG = _project_path(ROOT / 'build' / 'guardian_blockbench.py.orig')
DST = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')

REFLECTED_ROT = """def local_rotation(values):
    # Blockbench free uses ZYX Euler order, as does ModelPart. Reflect Y:
    # S * (Rz Ry Rx) * S = Rz(-z) Ry(y) Rx(-x).
    return [-values[0], values[1], -values[2]]"""
FAITHFUL_ROT = """def wrap360(values):
    \"\"\"角度规范化：把角度规约到 [0, 360)，使 180 与 -180 这类等价分支不产生 360 的假差异。\"\"\"
    return [v % 360.0 for v in values]


def local_rotation(values):
    # 忠实映射：BB 里怎么转，游戏里就怎么转（不做任何反射/镜像）。
    return [values[0], values[1], values[2]]  # 不做 wrap：角度等价分支交给校验侧的 angdiff"""
REFLECTED_POS = """    if kind == 'position':
        return [x, -y, z]"""
FAITHFUL_POS = """    if kind == 'position':
        # 忠实映射：BB 里往上抬 = 游戏里往上抬。
        return [x, y, z]"""


def rigs():
    for rig in sorted(ROOT.glob('art/**/*.bbmodel')):
        if BACKUP in rig.parents:
            continue
        d = json.loads(rig.read_text(encoding='utf-8'))
        anims = d.get('animations') or []
        if anims and any(a.get('animators') for a in anims):
            yield rig, d, anims


def shift_rig(path, data):
    """BB 数据 ↔ 忠实坐标 的等价变换（对合：跑两次即回到原状）。"""
    n = 0
    for a in data.get('animations') or []:
        for anim in (a.get('animators') or {}).values():
            for kf in anim.get('keyframes', []):
                ch = kf.get('channel')
                for dp in (kf.get('data_points') or []):
                    if ch == 'rotation':
                        for k in ('x', 'z'):
                            try:
                                dp[k] = str(-float(dp[k])); n += 1
                            except (TypeError, ValueError):
                                pass
                    elif ch == 'position':
                        try:
                            dp['y'] = str(-float(dp['y'])); n += 1
                        except (TypeError, ValueError):
                            pass
    path.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')
    return n


def durations(rig_anims, shipped):
    out = {}
    for a in rig_anims:
        n = a['name']
        out[n] = shipped[n]['length_ticks'] if n in shipped else round(a['length'] * 20)
    return out


def angdiff(a, b):
    """角度差（按 [0,1) 圈），用于把 360 的等价分支视作相等。"""
    d = abs(a - b) % 360.0
    return min(d, 360.0 - d)


def main(mode):
    if mode == 'revert':
        if not ORIG.exists():
            print('没有保存过导出器原文件，无法回退'); return 2
        shutil.copyfile(ORIG, EXPORTER)
        for rig in BACKUP.glob('*.bbmodel'):
            shutil.copyfile(rig, _project_path(ROOT / 'art' / 'guardian_animations' / rig.name))
        print('已还原导出器与 %d 个 rig' % len(list(BACKUP.glob('*.bbmodel'))))
    else:
        if not ORIG.exists():
            shutil.copyfile(EXPORTER, ORIG)
        t = EXPORTER.read_text(encoding='utf-8')
        if REFLECTED_ROT in t:
            t = t.replace(REFLECTED_ROT, FAITHFUL_ROT)
        if REFLECTED_POS in t:
            t = t.replace(REFLECTED_POS, FAITHFUL_POS)
        EXPORTER.write_text(t, encoding='utf-8')

        # 清掉缓存后重新导入（否则拿到的是旧函数）
        for m in [k for k in list(sys.modules) if k.startswith('guardian_blockbench')]:
            del sys.modules[m]
        from guardian_blockbench import import_project, swing

        shipped = {p.stem: json.loads(p.read_text(encoding='utf-8')) for p in DST.glob('*.json')}

        # 先做一次数学自检：clip 的 *.bend 是否等于 swing(clip 的 *.joint_rotation)
        for name, clip in shipped.items():
            for k, v in clip['tracks'].items():
                if not k.endswith('.joint_rotation'):
                    continue
                b = clip['tracks'].get(k.replace('.joint_rotation', '.bend'))
                if b is None or len(b) != len(v):
                    continue
                for i in range(len(v)):
                    s = swing(v[i][1:4])
                    if max(angdiff(s[c], b[i][1 + c]) for c in range(3)) > 1e-6:
                        print('  ! %s %s 第%d帧 bend≠swing(joint_rotation)' % (name, k, i))
                        break

        total = 0
        for rig, data, anims in rigs():
            total += shift_rig(rig, data)
        print('BB 数据等价变换关键帧:', total)

        def export_all():
            written, gaps = 0, []
            for rig, data, anims in rigs():
                dur = durations(anims, shipped)
                out = _project_path(ROOT / 'build' / 'arc-classes' / 'unref')
                try:
                    import_project(rig, out, dur)
                except Exception as ex:
                    gaps.append((rig.name, 'skip ' + repr(ex)[:50])); continue
                for n in dur:
                    p = out / (n + '.json')
                    if not p.exists() or n not in shipped:
                        continue
                    new, old = json.loads(p.read_text(encoding='utf-8')), shipped[n]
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
                    if dv < 1e-6:
                        (DST / (n + '.json')).write_text(p.read_text(encoding='utf-8'), encoding='utf-8')
                        written += 1
                    else:
                        gaps.append((n, 'deviation %.4f' % dv))
            return written, gaps

        written, gaps = export_all()
        bad = {n for n, why in gaps if str(why) not in ('shape', 'not shipped')}
        if bad:
            # 有的 rig 本来就处在"忠实"约定（例如 *_adapted 的手改版本），对它取反反而会破坏姿势。
            # 这些 rig 自动跳过补偿后再验一次 —— 判定标准始终是"能否逐段还原现有运行时输出"。
            for rig, data, anims in rigs():
                if any(a['name'] in bad for a in anims):
                    shift_rig(rig, json.loads(rig.read_text(encoding='utf-8')))
                    print('  跳过补偿的 rig:', rig.name)
            written, gaps = export_all()
        print('零偏差写回 %d 段；未通过 %s' % (written, gaps[:6] if gaps else '无'))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv[1] if len(sys.argv) > 1 else 'apply'))
