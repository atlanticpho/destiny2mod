"""Resolve candidate FNV-1 names against the installed Charm word list."""
import gzip
import json
from pathlib import Path
import struct
from catalog import DEFAULT_OUT
from trace import save


def fnv1(word):
    h = 2166136261
    for c in word:
        h = ((h * 16777619) & 0xffffffff) ^ c
    return h


def main(root=DEFAULT_OUT):
    targets = {int(x['hash'], 16) for x in json.loads((root / 'ability_pool_records.json').read_text())}
    for filename in ['skeletons.json', 'external_skeletons.json']:
        if (root / filename).exists():
            targets.update(int(b['hash'], 16) for sk in json.loads((root / filename).read_text()) for b in sk['bones'])
    for tag in (root / 'sandbox_clip_tags.txt').read_text().split():
        b = (root / 'raw' / f'{tag}.bin').read_bytes()
        targets.add(struct.unpack_from('<I', b, 0x120)[0])
    found = {}
    def candidate(word):
        h = fnv1(word)
        if h in targets:
            text = word.decode('utf-8', errors='replace')
            if text not in found.setdefault(f'{h:08X}', []):
                found[f'{h:08X}'].append(text)
    with gzip.open('D:/download/Charm_Latest/wordlist.txt.gz', 'rb') as f:
        for line in f:
            candidate(line.rstrip(b'\r\n'))
    # Symmetric bone names are absent in some word lists. Still require exact hashes.
    for side in ['l', 'r']:
        for name in ['upperarm', 'forearm', 'hand', 'clavicle', 'thigh', 'calf', 'foot', 'toe', 'ball']:
            candidate(f'b_{side}_{name}'.encode())
    save(root, 'resolved_names.json', found)
    print('Resolved candidate names for', len(found), 'hashes')


if __name__ == '__main__':
    main()
