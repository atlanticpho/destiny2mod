"""把 rig 的骨骼参考系对齐游戏模型空间，使 **Blockbench 视口 = 游戏画面**。

原理（子 agent 从运行时代码推出，见 `GuardianClipTransform` / `ArmorPlayerLayer` / `ARMOR_CUBE_AUTHORING_GUIDE.md`）：
  游戏模型空间 = (左, 下, 后)  右手系
  Blockbench  = (左, 上, 前)  左手系
两者相差一个 Y 反演（手性反射），所以"恒等导出"必然让竖直与偏航分量在视口里被镜像。
修法（**只动 rig 几何，不动动画数据/导出器/运行时/断言**）：
  1. 加一个根组 `rig`，静态旋转 `[180, 0, 0]`（＝ diag(1,−1,−1) = P），把原来的顶层骨骼全部收进去；
  2. 全部几何按 P 预镜像（elements 的 from/to/origin/rotation、groups 的 origin/rotation），
     这样"看起来的几何"完全不变；
  3. 动画关键帧、骨骼名、UUID、父子关系一律不动 ⇒ 导出结果与现有 JSON 逐字节一致（导出器只读 animators）。

用法：python tools/rig_frame_fix.py apply | revert
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json, pathlib, sys, uuid

ROOT = _project_path(pathlib.Path(__file__)).resolve().parents[1]
ART = _project_path(ROOT / 'art/guardian_animations')
GROUP_NAME = 'rig'


def mir(v):
    """P = diag(1,-1,-1)"""
    return [v[0], -v[1], -v[2]]


def flip_geometry(data, undo=False):
    for el in data.get('elements', []):
        f, t = el.get('from'), el.get('to')
        if f and t:
            nf, nt = mir(t), mir(f)          # 镜像后保持 from <= to
            el['from'], el['to'] = nf, nt
        for key in ('origin', 'rotation'):
            if key in el and el[key] is not None:
                el[key] = mir(el[key])
        faces = el.get('faces')
        if isinstance(faces, dict):
            swap = {'north': 'south', 'south': 'north', 'up': 'down', 'down': 'up',
                    'east': 'east', 'west': 'west'}
            el['faces'] = {swap.get(k, k): v for k, v in faces.items()}
    for g in data.get('groups', []):
        if g.get('name') == GROUP_NAME:
            continue
        for key in ('origin', 'rotation'):
            if key in g and g[key] is not None:
                g[key] = mir(g[key])


def wrap_outliner(data):
    old = data['outliner']
    if len(old) == 1 and isinstance(old[0], dict) and old[0].get('name') == GROUP_NAME:
        return False
    uid = str(uuid.uuid4())
    data['outliner'] = [dict(name=GROUP_NAME, uuid=uid, origin=[0, 0, 0], rotation=[180, 0, 0], children=old)]
    data.setdefault('groups', []).append(dict(name=GROUP_NAME, uuid=uid, origin=[0, 0, 0], rotation=[180, 0, 0]))
    return True


def unwrap_outliner(data):
    old = data['outliner']
    if len(old) == 1 and isinstance(old[0], dict) and old[0].get('name') == GROUP_NAME:
        data['outliner'] = old[0].get('children', [])
        data['groups'] = [g for g in data.get('groups', []) if g.get('name') != GROUP_NAME]
        return True
    return False


def main(mode):
    n = 0
    for rig in sorted(ART.glob('*.bbmodel')):
        data = json.loads(rig.read_text(encoding='utf-8'))
        anims = data.get('animations') or []
        if not anims or not any(a.get('animators') for a in anims):
            continue
        wrap = unwrap_outliner(data) if mode == 'revert' else wrap_outliner(data)
        if not wrap:
            print('  --  %s 已处理过，跳过' % rig.name)
            continue
        flip_geometry(data)
        rig.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')
        n += 1
        print('  ok  %s（%s）' % (rig.name, '还原' if mode == 'revert' else '参考系对齐游戏'))
    print('共 %d 个 rig' % n)
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv[1] if len(sys.argv) > 1 else 'apply'))
