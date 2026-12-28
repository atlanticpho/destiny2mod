"""Read-only index of local Destiny 2 build 86657 package metadata; no game execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import hashlib
import json
from pathlib import Path
import re
import sqlite3
import struct

ROOT = _project_path(Path(__file__)).resolve().parents[2]
DEFAULT_OUT = _project_path(ROOT / 'art/guardian_animations/d2_original_20260921')
CLASSES = {0x808036F6: 'animation_bank', 0x808036BF: 'animation_graph',
           0x80808F49: 'animation_clip', 0x80809C0F: 'entity',
           0x80809C36: 'entity_resource', 0x80807D84: 'investment_root'}


def index(packages, out):
    out.mkdir(parents=True, exist_ok=True)
    chosen = {}
    files = sorted(packages.glob('*.pkg'))
    for path in files:
        with path.open('rb') as f:
            header = f.read(0x180)
        if len(header) < 0x180 or struct.unpack_from('<H', header)[0] != 38:
            raise ValueError('Unsupported package header: ' + str(path))
        pid = struct.unpack_from('<H', header, 4)[0]
        patch = struct.unpack_from('<H', header, 0x20)[0]
        localized = bool(re.search(r'_(en|fr|de|es|it|ja|ko|pl|ru|pt|zh|zhs|cht)_', path.name))
        rank = (not localized, '_en_' in path.name, patch, path.name)
        if pid not in chosen or rank > chosen[pid][0]:
            chosen[pid] = rank, path, header
    db = sqlite3.connect(out / 'package_index.sqlite3')
    db.executescript('''CREATE TABLE IF NOT EXISTS entries(
      hash INTEGER PRIMARY KEY, class INTEGER, type INTEGER, subtype INTEGER,
      size INTEGER, package TEXT, entry_index INTEGER);
      DELETE FROM entries; CREATE INDEX IF NOT EXISTS class_idx ON entries(class);''')
    counts = collections.Counter()
    for pid, (_, path, header) in chosen.items():
        count = struct.unpack_from('<I', header, 0xB4)[0]
        offset = struct.unpack_from('<I', header, 0x110)[0] + 96
        if count > 8192 or offset + 16 * count > path.stat().st_size:
            raise ValueError('Invalid entry table: ' + str(path))
        with path.open('rb') as f:
            f.seek(offset)
            records = f.read(count * 16)
        rows = []
        for i in range(count):
            cls, kind, placement = struct.unpack_from('<IIQ', records, i*16)
            rows.append((0x80800000 + (pid << 13) + i, cls, (kind >> 9) & 127,
                         (kind >> 6) & 7, placement >> 28, str(path), i))
            counts[cls] += 1
        db.executemany('INSERT INTO entries VALUES (?,?,?,?,?,?,?)', rows)
    db.commit()
    summary = {'package_files': len(files), 'selected_package_ids': len(chosen),
               'entry_count': sum(counts.values()),
               'known_classes': {name: counts[cls] for cls, name in CLASSES.items()}}
    (out / 'package_summary.json').write_text(json.dumps(summary, indent=2), encoding='utf-8')
    for cls, name in CLASSES.items():
        hashes = [f'{r[0]:08X}' for r in db.execute('SELECT hash FROM entries WHERE class=? ORDER BY hash', (cls,))]
        (out / (name + '_tags.txt')).write_text('\n'.join(hashes) + '\n', encoding='utf-8')
    db.close()
    print(json.dumps(summary, indent=2))


def classify_hkx(directory, out):
    results = []
    for path in sorted(directory.glob('*.hkx')):
        data = path.read_bytes()
        strings = re.findall(rb'[ -~]{6,}', data)
        classes = sorted({s.decode('ascii') for s in strings if s.startswith((b'hka', b'hkp', b's_physics_'))})
        results.append({'file': str(path), 'bytes': len(data), 'sha256': hashlib.sha256(data).hexdigest(),
                        'classes': classes, 'has_hka_class': any(s.startswith('hka') for s in classes),
                        'has_physics_class': any(s.startswith(('hkp', 's_physics_')) for s in classes)})
    out.mkdir(parents=True, exist_ok=True)
    (out / 'existing_hkx_inventory.json').write_text(json.dumps(results, indent=2), encoding='utf-8')
    print({'hkx_files': len(results), 'with_animation_class': sum(r['has_hka_class'] for r in results),
           'with_physics_class': sum(r['has_physics_class'] for r in results)})


def named_tags(out):
    db = sqlite3.connect(out / 'package_index.sqlite3')
    db.executescript('CREATE TABLE IF NOT EXISTS names(hash INTEGER,class INTEGER,name TEXT,package TEXT); DELETE FROM names;')
    total = 0
    for (package,) in db.execute('SELECT DISTINCT package FROM entries').fetchall():
        with open(package, 'rb') as f:
            header = f.read(244)
            variant = header[26]
            misc = struct.unpack_from('<I', header, 240)[0]
            if not misc:
                continue
            if variant not in (0, 1):
                raise ValueError('Unsupported misc directory')
            directory = misc + (16 if variant == 1 else 8)
            f.seek(directory)
            count, relative, _ = struct.unpack('<QQQ', f.read(24))
            if count > 8192:
                raise ValueError('Invalid named tag count')
            table = directory + 24 + relative
            rows = []
            for i in range(count):
                offset = table + i*16
                f.seek(offset)
                tag, cls, relative = struct.unpack('<IIQ', f.read(16))
                f.seek(offset + 8 + relative)
                value = f.read(2048).split(b'\0', 1)[0].decode('utf-8')
                if not value or len(value) >= 2048:
                    raise ValueError('Invalid tag name')
                rows.append((tag, cls, value, package))
            db.executemany('INSERT INTO names VALUES (?,?,?,?)', rows)
            total += len(rows)
    db.commit()
    matches = [dict(hash=f'{h:08X}', cls=f'{c:08X}', name=n, package=p)
               for h,c,n,p in db.execute('SELECT hash,class,name,package FROM names')
               if re.search(r'player|guardian|grenade|super|warlock|titan|hunter|ability', n, re.I)]
    (out / 'named_skill_candidates.json').write_text(json.dumps(matches, indent=2), encoding='utf-8')
    db.close()
    print({'named_tags': total, 'skill_name_candidates': len(matches)})
    for match in matches[:30]:
        print(match['hash'], match['cls'], match['name'])


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('mode', choices=['index', 'hkx', 'names'])
    p.add_argument('--game', type=Path, default=_project_path(Path('E:/OLDD2/111')))
    p.add_argument('--out', type=Path, default=DEFAULT_OUT)
    args = p.parse_args()
    if args.mode == 'index':
        index(args.game / 'packages', args.out)
    elif args.mode == 'hkx':
        classify_hkx(args.game / 'grenade_export', args.out)
    else:
        named_tags(args.out)
