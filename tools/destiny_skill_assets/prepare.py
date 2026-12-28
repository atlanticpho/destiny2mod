"""Generate bounded extraction lists for successive read-only package passes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sqlite3
from catalog import DEFAULT_OUT
from trace import array, save, u32


def main(stage, root=DEFAULT_OUT):
    db = sqlite3.connect(_project_path(root / 'package_index.sqlite3'))
    tags = set()
    if stage == 'bootstrap':
        tags.update(h for h, in db.execute('SELECT hash FROM entries WHERE class=0x80807d84'))
        tags.update(h for h, in db.execute("SELECT hash FROM entries WHERE class IN (0x808036f6,0x808036bf) AND (package LIKE '%sandbox%' OR package LIKE '%globals%')"))
    elif stage == 'tables':
        roots = list(db.execute('SELECT hash FROM entries WHERE class=0x80807d84'))
        if len(roots) != 1:
            raise ValueError('Expected exactly one investment root for this build')
        b = (_project_path(root / 'raw' / f'{roots[0][0]:08X}.bin')).read_bytes()
        tags.add(u32(b, 8 + 97 * 16))
        tags.add(u32(b, 8 + 48 * 16))
    elif stage == 'sockets':
        b = (_project_path(root / 'raw/8131932C.bin')).read_bytes()
        tags.update(u32(b, o + 16) for o in array(b, 8, 24))
    elif stage == 'pools':
        b = (_project_path(root / 'raw/8131932C.bin')).read_bytes()
        for row in array(b, 8, 24):
            data = (_project_path(root / 'raw' / f'{u32(b, row + 16):08X}.bin')).read_bytes()
            tags.update(u32(data, o + 56) for o in array(data, 16, 64))
        tags -= {0, 0xffffffff, 0x811c9dc5}
    elif stage == 'clips':
        banks = []
        for h, package in db.execute("SELECT hash,package FROM entries WHERE class=0x808036f6 AND (package LIKE '%sandbox%' OR package LIKE '%globals%') ORDER BY hash"):
            b = (_project_path(root / 'raw' / f'{h:08X}.bin')).read_bytes()
            clips = [u32(b, o) for o in array(b, 8, 4)]
            banks.append(dict(hash=f'{h:08X}', clip_count=len(clips),
                              clips=[f'{t:08X}' for t in clips], graph=f'{u32(b, 0x80):08X}', package=package))
            tags.update(clips)
        tags.discard(0xffffffff)
        for h in tags:
            row = db.execute('SELECT class FROM entries WHERE hash=?', (h,)).fetchone()
            if row != (0x80808f49,):
                raise ValueError(f'Bank entry {h:08X} is not a clip')
        save(root, 'banks.json', banks)
        (_project_path(root / 'sandbox_clip_tags.txt')).write_text('\n'.join(f'{h:08X}' for h in sorted(tags)), encoding='utf-8')
    elif stage == 'resources':
        tags.update(h for h, in db.execute("SELECT hash FROM entries WHERE class IN (0x80809c0f,0x80809c36) AND package LIKE '%sandbox%'"))
    for tag in tags:
        if not db.execute('SELECT 1 FROM entries WHERE hash=?', (tag,)).fetchone():
            raise ValueError(f'Unindexed tag {tag:08X}')
    path = _project_path(root / f'plan_{stage}.txt')
    path.write_text('\n'.join(f'{h:08X}' for h in sorted(tags)), encoding='utf-8')
    print(stage, len(tags), path)


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('stage', choices=['bootstrap', 'tables', 'sockets', 'pools', 'clips', 'resources'])
    main(p.parse_args().stage)
