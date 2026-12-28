"""Read-only index and source lock for the installed post-Beyond-Light package layout.

Offsets are from Charm Tiger DESTINY2_BEYONDLIGHT_3402/Package.cs. They are
validated against file bounds and filename IDs; extraction additionally checks
Tiger metadata. This is NOT the 86657 package parser or an animation decoder.
"""
import argparse
import collections
import hashlib
import json
from pathlib import Path
import re
import sqlite3
import struct
import subprocess


def sha(data):
    return hashlib.sha256(data).hexdigest()


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--game', type=Path, required=True)
    p.add_argument('--out', type=Path, required=True)
    p.add_argument('--tiger', type=Path, required=True)
    args = p.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    exe = args.game / 'destiny2.exe'
    # LiteralPath is supplied through an environment variable, never shell interpolation.
    import os
    env = dict(os.environ, D2_SKILL_EXE=str(exe))
    version = subprocess.check_output(['pwsh', '-NoProfile', '-Command',
        '(Get-Item -LiteralPath $env:D2_SKILL_EXE).VersionInfo.FileVersion'], env=env, text=True).strip()
    files, chosen, excluded = [], {}, []
    for path in sorted((args.game / 'packages').glob('*.pkg')):
        match = re.search(r'_([0-9a-f]{4})_(\d+)\.pkg$', path.name, re.I)
        if not match:
            excluded.append(dict(path=str(path), bytes=path.stat().st_size,
                                 reason='non_standard_package_name_not_indexed'))
            continue
        with path.open('rb') as f:
            h = f.read(0x130)
        if len(h) != 0x130:
            raise ValueError('Short header: ' + path.name)
        pid, patch = struct.unpack_from('<H', h, 0x10)[0], struct.unpack_from('<H', h, 0x30)[0]
        count, offset = struct.unpack_from('<I', h, 0x60)[0], struct.unpack_from('<I', h, 0x44)[0]
        if (pid, patch) != (int(match[1], 16), int(match[2])):
            raise ValueError('Package header/filename mismatch: ' + path.name)
        if not 0 < count <= 8192 or offset < 0x100 or offset + count * 16 > path.stat().st_size:
            raise ValueError('Invalid entry table: ' + path.name)
        r = dict(path=str(path), package_id=pid, patch=patch, entries=count,
                 table_offset=offset, bytes=path.stat().st_size, header_sha256=sha(h))
        files.append(r)
        # Keep localization namespaces separate. Do not silently substitute another language.
        key = path.name.rsplit('_', 1)[0]
        if key not in chosen or patch > chosen[key]['patch']:
            chosen[key] = r
    lock = dict(game_path=str(args.game.resolve()), exe_version=version,
                exe_sha256=sha(exe.read_bytes()), tiger_path=str(args.tiger.resolve()),
                tiger_sha256=sha(args.tiger.read_bytes()), package_files=files,
                package_fingerprint_kind='first_0x130_bytes_and_length_not_full_package_hash',
                layout='post_beyond_light_3402_validated_bounds',
                excluded_packages=excluded,
                steam_manifest=None)
    steam = args.game.parents[1] / 'appmanifest_1085660.acf'
    if steam.exists():
        raw = steam.read_bytes()
        lock['steam_manifest'] = dict(path=str(steam), sha256=sha(raw), content=raw.decode('utf-8'))
    target = args.out / 'source_lock.json'
    if target.exists() and json.loads(target.read_text('utf-8')) != lock:
        raise ValueError('Source changed. Use a NEW output directory; do not mix builds.')
    target.write_text(json.dumps(lock, indent=2) + '\n', encoding='utf-8')
    db = sqlite3.connect(args.out / 'package_index.sqlite3')
    db.executescript('''DROP TABLE IF EXISTS entries;
      CREATE TABLE entries(hash INTEGER, class INTEGER, type INTEGER, subtype INTEGER,
      size INTEGER, package TEXT, entry_index INTEGER, package_id INTEGER, patch INTEGER);
      CREATE INDEX by_hash ON entries(hash); CREATE INDEX by_class ON entries(class);''')
    counts = collections.Counter()
    for r in chosen.values():
        with open(r['path'], 'rb') as f:
            f.seek(r['table_offset'])
            data = f.read(r['entries'] * 16)
        rows = []
        for i in range(r['entries']):
            cls, kind, placement = struct.unpack_from('<IIQ', data, i * 16)
            rows.append((0x80800000 + (r['package_id'] << 13) + i, cls, (kind >> 9) & 127,
                         (kind >> 6) & 7, placement >> 28, r['path'], i, r['package_id'], r['patch']))
            counts[cls] += 1
        db.executemany('INSERT INTO entries VALUES (?,?,?,?,?,?,?,?,?)', rows)
    db.commit()
    summary = dict(exe_version=version, packages=len(files), excluded_packages=excluded, selected_namespaces=len(chosen),
                   entries=sum(counts.values()), classes={f'{c:08X}': n for c, n in counts.most_common()},
                   source_lock_sha256=sha(target.read_bytes()))
    (args.out / 'index_summary.json').write_text(json.dumps(summary, indent=2) + '\n', encoding='utf-8')
    print(json.dumps({k: v for k, v in summary.items() if k not in ('classes','excluded_packages')} | {'excluded_package_count':len(excluded)}, indent=2))


if __name__ == '__main__':
    main()
