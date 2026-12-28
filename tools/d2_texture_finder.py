#!/usr/bin/env python3
"""D2 原始资源查找工具：哈希 / 名字 / 文件 互查，并可转成 Minecraft 可用的贴图。

## 为什么需要它

Destiny 2 的资源（贴图 / 材质 / 模型）在游戏里、在各种导出器里都是**按哈希/tag 索引**的，
只有"哈希"没有"名字"时很难找东西。本工具把散落在各导出目录里的文件建成一张索引，之后就能：

* 手上有一个哈希（十进制 `3511312029` 或十六进制 tag `80A6835D`）→ 直接反查文件；
* 手上只有一个概念（"电弧噪声"、"径向渐变"、"扩散环"）→ 按名字/关键词找候选；
* 找到后一条命令抠出来，并可选转成 MC 用的"白遮罩 + alpha=亮度"。

## 数据来源（本机现状）

| 来源 | 位置 | 说明 |
|---|---|---|
| Charm 的实体导出 | `E:/D2RIPPER/DARE OUTPUT/<TAG>/` | 文件夹名 = 32 位 tag（如 `80CCA16A`），内含 `Materials/*.json`、`Textures/*.png`、`.fbx` |
| Charm 的贴图导出 | `E:/D2RIPPER/DARE OUTPUT/Textures/<包名>/<TAG>.png` | 只有 tag 没有名字 |
| MDE/DARE 的贴图导出 | `<武器/物品>/Textures/<名字>/<哈希>_<贴图名>.png` | **文件名前缀就是哈希**，名字也在文件名里（最好用的一类） |
| Charm 的 tag→实体名 | `D:/download/Charm_Latest/EntityNames.json` | 反查实体 tag 命中的人类可读名字 |

注意：`MontevenDynamicExtractor`（按 `-i <hash>` 抠图）在本机对当前游戏版本是坏的
（`FAILED GETTING PACKAGES FOR H64 ERR5632: 2`），所以新的资源仍要靠 Charm 导出到上面的目录，
导出后重跑本工具的 `index` 即可。另外实测 D2 的 tag **不是**名字的 FNV 哈希
（用 `Tiger.Helpers.Fnv1a32` 扫过 380 万条 wordlist，0 命中），所以"名字 → tag"这条路走不通，
只能"tag/哈希 → 文件"。

## 用法

```bash
PY="C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe"

# 1) 建索引（扫所有导出目录，写 build/d2_texture_index.json）
$PY tools/d2_texture_finder.py index

# 2) 按哈希找（十进制或十六进制都行，支持前缀）
$PY tools/d2_texture_finder.py find 3511312029
$PY tools/d2_texture_finder.py find 80A6835D
$PY tools/d2_texture_finder.py find 80CCA16A --mode entity      # 实体 tag → 名字 + 该实体导出的贴图

# 3) 按名字/关键词找
$PY tools/d2_texture_finder.py find electricity --mode name
$PY tools/d2_texture_finder.py guess arc pulse grenade glow     # 按关键词给候选排序

# 4) 抠出来（可同时转成 MC 遮罩）
$PY tools/d2_texture_finder.py grab electricity_noise --to build/pulse_extract --mask

# 5) 批量导出所有特效贴图（原图 + MC 遮罩 + manifest + 接触表）
$PY tools/d2_texture_finder.py bulk --to art/effects/d2_originals

# 6) 可选：算名字的 FNV（需要 pythonnet + Charm 的 Tiger.dll）
$PY tools/d2_texture_finder.py fnv electricity_noise
```

## 索引结构

```jsonc
{
  "by_hash": {"3511312029": [{"name": "electricity_noise", "path": "...", "size": 35267, "w": 128, "h": 128}]},
  "by_tag":  {"80A6835D": [{"kind": "texture", "path": "..."}]},   // 也含实体目录与材质 json
  "by_name": {"electricity_noise": [ ... ]},
  "entities": {"80CCA16A": ["Viscera of Nezarec", "Blightmaker"]}
}
```
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import hashlib
import json
import pathlib
import re
import shutil
import sys

IMAGE_EXT = {'.png', '.jpg', '.jpeg', '.dds', '.tga'}
MAT_EXT = {'.json', '.cfg', '.mtl', '.fbx'}

DEC_PREFIX = re.compile(r'^(\d{6,})_(.+)$')      # 3511312029_electricity_noise
HEX8 = re.compile(r'^[0-9A-Fa-f]{8}$')           # 80A6835D
HEX16 = re.compile(r'^[0-9A-Fa-f]{16}$')         # 64 位 tag

DEFAULT_ROOTS = [r'E:\D2RIPPER\DARE OUTPUT']
DEFAULT_CHARM = r'D:\download\Charm_Latest'
DEFAULT_INDEX = 'build/d2_texture_index.json'

# 特效贴图关键词（按 token 匹配，避免 "arc" 误吃 "arctic"）
EFFECT_TOKENS = (
    'vfx', 'electric', 'electricity', 'energy', 'glow', 'flare', 'spark', 'sparks',
    'lightning', 'arc', 'beam', 'ring', 'flash', 'pulse', 'smoke', 'fire', 'flame',
    'flames', 'void', 'solar', 'stasis', 'strand', 'rift', 'shock', 'shockwave',
    'explosion', 'burst', 'trail', 'contrail', 'noise', 'gradient', 'halo', 'aura',
    'wisp', 'wispy', 'crack', 'impact', 'muzzle', 'detonation', 'shield', 'barrier',
    'saber', 'swirl', 'swirls', 'streaked', 'pinlight', 'warpmap', 'godray',
    'scanlines', 'nebula', 'star', 'cat', 'digital', 'slime', 'plate',
)
TOKEN_RE = re.compile(r'(^|_)(' + '|'.join(EFFECT_TOKENS) + r')(_|$)', re.I)

# 关键词 → 技能特效槽位建议（给 guess 用）
slot_hints = {
    'arc': ['electric', 'electricity', 'energy', 'spark', 'lightning', 'contrail'],
    'pulse': ['pulse', 'ring', 'glow', 'electric'],
    'grenade': ['flash', 'explosion', 'burst', 'smoke', 'flare'],
    'explosion': ['explosion', 'burst', 'flash', 'flare', 'smoke'],
    'rift': ['gradient', 'glow', 'ring', 'wisp'],
    'heal': ['gradient', 'glow', 'wisp', 'halo'],
    'super': ['energy', 'aura', 'flare', 'burst'],
    'trail': ['contrail', 'trail', 'beam'],
    'shield': ['barrier', 'shield', 'hex', 'plate'],
    'cast': ['vfx', 'gradient', 'glow', 'noise'],
}


# --------------------------------------------------------------------------- 索引
def _entry(path: pathlib.Path, root: pathlib.Path, with_dim: bool, kind: str = 'texture',
           name: str | None = None) -> dict:
    e = {'kind': kind, 'path': str(path), 'rel': str(path.relative_to(root)), 'size': path.stat().st_size}
    if name:
        e['name'] = name
    if with_dim and path.suffix.lower() == '.png':
        try:
            from PIL import Image
            with Image.open(path) as im:
                e['w'], e['h'] = im.size
        except Exception:
            pass
    return e


def build_index(roots, charm_dir=None, verbose=True) -> dict:
    idx = {'version': 1, 'roots': [str(r) for r in roots], 'by_hash': {}, 'by_tag': {},
           'by_name': {}, 'entities': {}}

    def add(bucket, key, entry):
        idx[bucket].setdefault(key, []).append(entry)

    for root in roots:
        root = _project_path(pathlib.Path(root))
        if not root.exists():
            if verbose:
                print('!! 跳过不存在的目录', root)
            continue
        # 顶层 8 位 hex 目录 = Charm 的实体导出
        entity_dirs = {}
        for d in root.iterdir():
            if d.is_dir() and HEX8.match(d.name):
                entity_dirs[d.name.upper()] = d
                add('by_tag', d.name.upper(), {'kind': 'entity-dir', 'path': str(d),
                                               'rel': d.name, 'size': 0})
        for p in root.rglob('*'):
            if not p.is_file():
                continue
            stem, ext, name = p.stem, p.suffix.lower(), p.name
            m = DEC_PREFIX.match(stem)
            if m and ext in IMAGE_EXT:
                h, tex_name = m.group(1), m.group(2)
                add('by_hash', h, _entry(p, root, True, 'texture', tex_name))
                add('by_name', tex_name.lower(), _entry(p, root, True, 'texture', tex_name))
                continue
            if HEX8.match(stem) and ext in IMAGE_EXT:
                # Charm 按 tag 导出的贴图（含实体目录里的 Materials/Textures 子目录）
                add('by_tag', stem.upper(), _entry(p, root, True, 'texture'))
                continue
            if HEX8.match(stem) and ext in MAT_EXT:
                kind = {'.json': 'material-json', '.cfg': 'info-cfg',
                        '.fbx': 'mesh', '.mtl': 'mtl'}.get(ext, 'other')
                add('by_tag', stem.upper(), _entry(p, root, False, kind))
                continue
            if HEX16.match(stem):
                add('by_tag', stem.upper(), _entry(p, root, False, 'tag64'))
        if verbose:
            print('已扫 %s（实体目录 %d 个）' % (root, len(entity_dirs)))

    # Charm 的 tag → 实体名
    if charm_dir:
        en = _project_path(pathlib.Path(charm_dir)) / 'EntityNames.json'
        if en.exists():
            data = json.loads(en.read_text(encoding='utf-8'))
            for ver, m in data.get('EntityNames', {}).items():
                if not ver.startswith('DESTINY2'):
                    continue
                for tag, names in m.items():
                    idx['entities'].setdefault(tag.upper(), [])
                    for n in names:
                        if n not in idx['entities'][tag.upper()]:
                            idx['entities'][tag.upper()].append(n)
            if verbose:
                print('已并入 Charm EntityNames：%d 个实体 tag' % len(idx['entities']))

    for bucket in ('by_hash', 'by_tag', 'by_name'):
        for k in idx[bucket]:
            idx[bucket][k].sort(key=lambda e: (e.get('kind') != 'texture', e.get('size', 0)))
    return idx


def load_index(path) -> dict:
    p = _project_path(pathlib.Path(path))
    if not p.exists():
        print('索引不存在：%s —— 先跑 `index` 子命令。' % p)
        sys.exit(2)
    return json.loads(p.read_text(encoding='utf-8'))


# --------------------------------------------------------------------------- 查询
def query(idx, q: str, mode: str = 'auto', limit: int = 20):
    """返回 [(bucket, key, entry, 说明)]。"""
    hits = []
    qs = q.strip()

    def from_bucket(bucket, key):
        for e in idx[bucket].get(key, [])[:limit]:
            hits.append((bucket, key, e))

    def prefix(bucket, keyupper=None):
        for k in idx[bucket]:
            if k.startswith(qs if bucket == 'by_hash' else qs.upper()):
                from_bucket(bucket, k)

    if mode in ('auto', 'hash'):
        if qs.lower().startswith('0x'):
            hexpart = qs[2:]
        else:
            hexpart = qs
        if qs.isdigit():
            from_bucket('by_hash', qs)          # 十进制哈希前缀
        if len(hexpart) >= 4 and re.fullmatch(r'[0-9A-Fa-f]+', hexpart):
            key = hexpart.upper()
            if len(key) == 8:
                from_bucket('by_tag', key)
            else:
                prefix('by_tag', key)           # tag 前缀
        if qs.isdigit() and not hits:
            prefix('by_hash')
    if mode in ('auto', 'entity'):
        if qs.isdigit() or (re.fullmatch(r'[0-9A-Fa-f]{6,8}', qs) and not qs.isdigit()):
            key = qs.upper() if not qs.isdigit() else qs
            for tag, names in idx['entities'].items():
                if tag == key or tag.startswith(key):
                    hits.append(('entities', tag, {'kind': 'entity', 'names': names,
                                                   'path': '', 'size': 0}))
    if mode in ('auto', 'name') and not hits:
        low = qs.lower()
        for nm in idx['by_name']:
            if low in nm:
                from_bucket('by_name', nm)
    # 去重
    seen, out = set(), []
    for b, k, e in hits:
        sig = (e.get('path'), e.get('kind'))
        if sig in seen:
            continue
        seen.add(sig)
        out.append((b, k, e))
    return out[:limit]


def print_hits(hits, idx):
    if not hits:
        print('没有命中。')
        return
    for b, k, e in hits:
        if e.get('kind') == 'entity':
            names = ', '.join(e['names'][:4])
            print('  [%s %s] 实体：%s' % (b, k, names))
            continue
        dim = '%dx%d' % (e.get('w', 0), e.get('h', 0)) if e.get('w') else ''
        print('  [%s %s] %-13s %9d B  %-9s %s' % (b, k, e.get('kind', ''), e.get('size', 0), dim, e.get('rel') or e.get('path')))


def guess(idx, words, limit=15):
    """按技能关键词给贴图候选打分排序。"""
    words = [w.lower() for w in words]
    hints = []
    for w in words:
        hints += slot_hints.get(w, [w])
    scored = []
    for nm, entries in idx['by_name'].items():
        tokens = set(t for t in re.split(r'[_\-0-9]+', nm) if t)
        score = 0
        for w in words:
            if w in tokens:
                score += 6
            elif w in nm:
                score += 3
        for h in hints:
            if h in tokens:
                score += 4
            elif h in nm:
                score += 2
        if score:
            scored.append((score, nm, entries[0]))
    scored.sort(key=lambda x: (-x[0], x[1]))
    print('关键词 %s 的候选（分数 / 名字 / 哈希 / 文件）：' % ', '.join(words))
    for score, nm, e in scored[:limit]:
        h = DEC_PREFIX.match(_project_path(pathlib.Path(e['path'])).stem)
        print('  %2d  %-34s hash=%-11s %s' % (score, nm, h.group(1) if h else '-', e.get('rel')))
    return scored


# --------------------------------------------------------------------------- 取用
def to_mask(src: pathlib.Path, dst: pathlib.Path, size=None, gamma=1.0):
    """转成 MC 用的遮罩：RGB 全白，alpha = 归一化亮度。"""
    import numpy as np
    from PIL import Image
    img = Image.open(src).convert('RGB')
    a = np.asarray(img).astype(np.float32) / 255.0
    lum = 0.2126 * a[:, :, 0] + 0.7152 * a[:, :, 1] + 0.0722 * a[:, :, 2]
    hi = float(np.percentile(lum, 99.5))
    lum = np.clip(lum / max(hi, 1e-3), 0.0, 1.0) ** gamma
    out = np.dstack([np.full_like(lum, 255.0)] * 3 + [lum * 255.0]).astype(np.uint8)
    img = Image.fromarray(out, 'RGBA')
    if size:
        img = img.resize((size, size), Image.LANCZOS)
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)
    return dst


def sha1_short(p: pathlib.Path) -> str:
    h = hashlib.sha1()
    with open(p, 'rb') as f:
        for chunk in iter(lambda: f.read(65536), b''):
            h.update(chunk)
    return h.hexdigest()[:12]


def append_manifest(path: pathlib.Path, records: dict):
    data = {}
    if path.exists():
        try:
            data = json.loads(path.read_text(encoding='utf-8'))
        except Exception:
            data = {}
    data.update(records)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding='utf-8')


def cmd_grab(idx, query, out_dir, mask=False, size=None, gamma=1.0, as_name=None, limit=8):
    hits = [h for h in query_hits(idx, query, limit=limit) if h[2].get('path')]
    if not hits:
        print('没有命中：', query)
        return 1
    out_dir = _project_path(pathlib.Path(out_dir))
    out_dir.mkdir(parents=True, exist_ok=True)
    records = {}
    for i, (b, k, e) in enumerate(hits):
        src = _project_path(pathlib.Path(e['path']))
        if not src.exists():
            continue
        if as_name and len(hits) == 1:
            base = _project_path(pathlib.Path(as_name))
            base = base.with_suffix('').name if base.suffix else base.name
        else:
            base = re.sub(r'[^0-9A-Za-z_.\-]', '_', _project_path(pathlib.Path(e.get('rel') or src.name)).stem)
        dst = out_dir / (base + ('.png' if mask else src.suffix))
        if mask:
            to_mask(src, dst, size, gamma)
        else:
            shutil.copy2(src, dst)
        records[dst.name] = {
            'hash': k if b == 'by_hash' else None,
            'tag': k if b == 'by_tag' else None,
            'origin': e.get('rel'),
            'source': str(src),
            'sha1_12': sha1_short(src),
            'converted': 'mask' if mask else 'raw',
            'size': dst.stat().st_size,
        }
        print('  %s  <-  %s' % (dst, e.get('rel')))
    append_manifest(out_dir / 'manifest.json', records)
    print('已写 manifest：%s（%d 条）' % (out_dir / 'manifest.json', len(records)))
    return 0


def query_hits(idx, q, limit=20, mode='auto'):
    return query(idx, q, mode=mode, limit=limit)


def cmd_install(idx, q, as_name, to, size, gamma, raw):
    """查 → 抠 → 转 MC 遮罩 → 写进 mod 资源目录，并打印接入要用的 ResourceLocation。"""
    hits = [h for h in query(idx, q, limit=5) if h[2].get('path')]
    if not hits:
        print('没有命中：', q)
        return 1
    b, k, e = hits[0]
    src = _project_path(pathlib.Path(e['path']))
    dst = _project_path(pathlib.Path(to)) / (as_name + '.png')
    if raw:
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(src, dst)
        form = 'raw'
    else:
        to_mask(src, dst, size, gamma)
        form = 'mask(alpha=亮度)'
    rec = {dst.name: {'hash': k if b == 'by_hash' else None, 'tag': k if b == 'by_tag' else None,
                      'origin': e.get('rel'), 'source': str(src), 'sha1_12': sha1_short(src),
                      'converted': form, 'size': dst.stat().st_size}}
    append_manifest(_project_path(pathlib.Path('art/effects/d2_originals/installed.json')), rec)
    print('装入 %s（%s，来自 %s）' % (dst, form, e.get('rel')))
    print('  Java: ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/effect/%s.png")' % as_name)
    print('  接入：shader json 里声明 "samplers": [{"name":"Sampler0"}]，渲染前 RenderSystem.setShaderTexture(0, 该 id)')
    return 0


# --------------------------------------------------------------------------- 批量
def pick_best(entries):
    """同名多份时挑一份：优先 png、优先带真实哈希前缀（非 _FFFFFFFF_）、优先非 gbit。"""
    def rank(e):
        stem = _project_path(pathlib.Path(e['path'])).stem
        return (
            0 if 'gbit' not in stem.lower() else 1,
            0 if not stem.startswith('_FFFFFFFF_') else 1,
            0 if e['path'].lower().endswith('.png') else 1,
            e.get('size', 0),
        )
    return sorted(entries, key=rank)[0]


def cmd_bulk(idx, out_dir, include_all=False, keys=(), mask_dir=None, size=None, gamma=1.0):
    out_dir = _project_path(pathlib.Path(out_dir))
    out_dir.mkdir(parents=True, exist_ok=True)
    chosen = {}
    for h, entries in idx['by_hash'].items():
        for e in entries:
            nm = e.get('name') or ''
            if not nm:                                  # 兼容旧索引：从文件名反推
                mm = DEC_PREFIX.match(_project_path(pathlib.Path(e['path'])).stem)
                nm = mm.group(2) if mm else ''
            if not nm or 'gbit' in nm.lower():
                continue
            if include_all or TOKEN_RE.search(nm) or any(k.lower() in nm.lower() for k in keys):
                chosen.setdefault(nm, []).append(e)
    records = {}
    print('批量导出 %d 个贴图名 → %s' % (len(chosen), out_dir))
    for nm in sorted(chosen):
        e = pick_best(chosen[nm])
        src = _project_path(pathlib.Path(e['path']))
        if not src.exists():
            continue
        dst = out_dir / src.name
        shutil.copy2(src, dst)
        m = DEC_PREFIX.match(src.stem)
        rec = {'hash': m.group(1) if m else None, 'name': nm, 'origin': e.get('rel'),
               'source': str(src), 'sha1_12': sha1_short(src),
               'w': e.get('w'), 'h': e.get('h'), 'size': dst.stat().st_size}
        if mask_dir:
            mp = _project_path(pathlib.Path(mask_dir)) / (nm + '.png')
            to_mask(src, mp, size, gamma)
            rec['mask'] = str(mp.relative_to(out_dir.parent)) if out_dir.parent in mp.parents else str(mp)
        records[dst.name] = rec
    manifest = out_dir / 'manifest.json'
    append_manifest(manifest, records)
    print('原图 %d 个，manifest：%s' % (len(records), manifest))
    return records


def contact_sheet(files, out_png, cols=8, cell=110, title=''):
    from PIL import Image, ImageDraw
    files = [_project_path(pathlib.Path(f)) for f in files]
    rows = (len(files) + cols - 1) // cols
    pad, label = 6, 14
    W, H = cols * (cell + pad) + pad, rows * (cell + label + pad) + pad + (18 if title else 0)
    sheet = Image.new('RGB', (W, H), (18, 20, 26))
    d = ImageDraw.Draw(sheet)
    if title:
        d.text((pad, 4), title, fill=(230, 230, 240))
    for i, f in enumerate(files):
        r, c = divmod(i, cols)
        x = pad + c * (cell + pad)
        y = pad + (18 if title else 0) + r * (cell + label + pad)
        try:
            im = Image.open(f).convert('RGBA')
        except Exception:
            continue
        bg = Image.new('RGBA', (cell, cell), (40, 44, 54, 255))
        im.thumbnail((cell, cell), Image.LANCZOS)
        bg.alpha_composite(im, ((cell - im.width) // 2, (cell - im.height) // 2))
        sheet.paste(bg.convert('RGB'), (x, y))
        d.text((x + 2, y + cell + 2), f.stem[:cols * 2], fill=(200, 205, 215))
    _project_path(pathlib.Path(out_png)).parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out_png)
    print('接触表：%s（%d 个格子）' % (out_png, len(files)))
    return out_png


# --------------------------------------------------------------------------- FNV（可选）
def cmd_fnv(name, le=False):
    """用 Charm 的 Tiger.dll 算 32 位 FNV（需要 pythonnet；算不出也不影响其它功能）。"""
    charm = _project_path(pathlib.Path(DEFAULT_CHARM))
    try:
        import clr  # type: ignore
        sys.path.append(str(charm))
        clr.AddReference(str(charm / 'Tiger.dll'))
        from System import AppDomain
        from System.Reflection import BindingFlags, ReflectionTypeLoadException
    except Exception as ex:
        print('需要 pythonnet + CoreCLR 运行时（PYTHONNET_RUNTIME=coreclr）：%s' % ex)
        return 2
    flags = (BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Static | BindingFlags.DeclaredOnly)
    fnv = None
    for asm in AppDomain.CurrentDomain.GetAssemblies():
        if asm.GetName().Name != 'Tiger':
            continue
        try:
            types = asm.GetTypes()
        except ReflectionTypeLoadException as e:
            types = [t for t in e.Types if t is not None]
        for t in types:
            if str(t.FullName) == 'Tiger.Helpers':
                for m in t.GetMethods(flags):
                    if str(m.Name) == 'Fnv1a32':
                        fnv = m
    if fnv is None:
        print('没在 Tiger.dll 里找到 Fnv1a32')
        return 2
    v = int(fnv.Invoke(None, [name, le]))
    print('%s  FNV1a32(le=%s) = %08X (%d)' % (name, le, v, v))
    print('注意：实测 D2 的 asset tag 并不是这样算出来的（扫过 380 万条 wordlist 零命中），'
          '此命令只用于核对工具实现。')
    return 0


# --------------------------------------------------------------------------- CLI
def main(argv=None):
    ap = argparse.ArgumentParser(description='D2 原始资源查找（哈希 / 名字 / 文件）')
    ap.add_argument('--index', default=DEFAULT_INDEX, help='索引文件路径')
    ap.add_argument('--roots', nargs='*', default=DEFAULT_ROOTS, help='导出目录')
    ap.add_argument('--charm', default=DEFAULT_CHARM, help='Charm 目录（读 EntityNames.json）')
    sub = ap.add_subparsers(dest='cmd', required=True)

    sub.add_parser('index', help='扫描导出目录建索引')

    f = sub.add_parser('find', help='按哈希/tag/名字/实体查找')
    f.add_argument('query')
    f.add_argument('--mode', default='auto', choices=['auto', 'hash', 'name', 'entity'])
    f.add_argument('--limit', type=int, default=20)

    g = sub.add_parser('guess', help='按技能关键词给候选排序')
    g.add_argument('words', nargs='+')
    g.add_argument('--limit', type=int, default=15)

    gr = sub.add_parser('grab', help='抠出命中文件（可选转 MC 遮罩）')
    gr.add_argument('query')
    gr.add_argument('--to', required=True)
    gr.add_argument('--mask', action='store_true')
    gr.add_argument('--size', type=int, default=None)
    gr.add_argument('--gamma', type=float, default=1.0)
    gr.add_argument('--as', dest='as_name', default=None)

    b = sub.add_parser('bulk', help='批量导出所有特效贴图')
    b.add_argument('--to', default='art/effects/d2_originals')
    b.add_argument('--all', action='store_true', help='不限关键词，导出所有带哈希前缀的贴图')
    b.add_argument('--keys', nargs='*', default=[], help='额外关键词')
    b.add_argument('--mask-dir', default=None)
    b.add_argument('--size', type=int, default=None)
    b.add_argument('--gamma', type=float, default=1.0)
    b.add_argument('--sheet', default=None, help='接触表输出路径')

    fn = sub.add_parser('fnv', help='用 Tiger.dll 算名字的 FNV1a32（可选）')
    fn.add_argument('name')
    fn.add_argument('--le', action='store_true')

    ins = sub.add_parser('install', help='抠一张、转 MC 遮罩、按 mod 命名装进资源目录')
    ins.add_argument('query', help='哈希 / tag / 名字')
    ins.add_argument('--as', dest='as_name', required=True, help='mod 里的文件名（不含扩展名），如 d2_pulse_arc')
    ins.add_argument('--to', default='src/main/resources/assets/destiny2mod/textures/effect')
    ins.add_argument('--size', type=int, default=None)
    ins.add_argument('--gamma', type=float, default=1.0)
    ins.add_argument('--raw', action='store_true', help='不转遮罩，直接拷原图')

    a = ap.parse_args(argv)

    if a.cmd == 'index':
        idx = build_index(a.roots, a.charm)
        out = _project_path(pathlib.Path(a.index))
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(json.dumps(idx, ensure_ascii=False), encoding='utf-8')
        print('索引：%s（哈希 %d，tag %d，名字 %d，实体 %d，%.1f MB）' % (
            out, len(idx['by_hash']), len(idx['by_tag']), len(idx['by_name']),
            len(idx['entities']), out.stat().st_size / 1048576))
        return 0

    if a.cmd == 'fnv':
        return cmd_fnv(a.name, a.le)

    idx = load_index(a.index)
    if a.cmd == 'find':
        print_hits(query(idx, a.query, a.mode, a.limit), idx)
        return 0
    if a.cmd == 'guess':
        guess(idx, a.words, a.limit)
        return 0
    if a.cmd == 'grab':
        return cmd_grab(idx, a.query, a.to, a.mask, a.size, a.gamma, a.as_name)
    if a.cmd == 'install':
        return cmd_install(idx, a.query, a.as_name, a.to, a.size, a.gamma, a.raw)
    if a.cmd == 'bulk':
        rec = cmd_bulk(idx, a.to, a.all, a.keys, a.mask_dir, a.size, a.gamma)
        sheet = a.sheet or str(_project_path(pathlib.Path(a.to)) / 'contact_sheet.png')
        contact_sheet([_project_path(pathlib.Path(a.to)) / n for n in rec], sheet,
                      title='Destiny 2 original VFX textures (%d)' % len(rec))
        return 0
    return 0


if __name__ == '__main__':
    sys.exit(main())
