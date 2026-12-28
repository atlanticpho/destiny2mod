"""Trace extracted Shadowkeep resources, keeping typed links apart from byte matches."""
import collections
import json
from pathlib import Path
import sqlite3
import struct
import numpy as np
from catalog import DEFAULT_OUT


def u32(b, o):
    return struct.unpack_from('<I', b, o)[0]


def pointer(b, o):
    p = o + struct.unpack_from('<q', b, o)[0]
    if not 0 <= p <= len(b):
        raise ValueError(f'Pointer outside resource: {o:x} -> {p:x}')
    return p


def array(b, o, stride):
    n = u32(b, o)
    if not n:
        return []
    p = pointer(b, o + 8) + 16
    if n > 1000000 or p + n * stride > len(b):
        raise ValueError(f'Array outside resource: {o:x}, {n} x {stride}')
    return range(p, p + n * stride, stride)


def save(r, name, value):
    (r / name).write_text(json.dumps(value, ensure_ascii=False, indent=2), encoding='utf-8')


def main(r=DEFAULT_OUT):
    db = sqlite3.connect(r / 'package_index.sqlite3')
    metadata = {h: (c, s) for h, c, s in db.execute('SELECT hash,class,size FROM entries')}
    banks = {int(x['hash'], 16) for x in json.loads((r / 'banks.json').read_text())}
    records = json.loads((r / 'ability_pool_records.json').read_text())
    # FNV offset basis is the empty string hash, not an ability.
    ability_hashes = {int(x['hash'], 16) for x in records} - {0, 0xffffffff, 0x811c9dc5}
    targets = np.array(sorted(banks | ability_hashes), dtype=np.uint32)
    owners, skeletons, candidates, resource_types = [], [], [], {}
    for count, (tag, cls, size) in enumerate(db.execute(
            "SELECT hash,class,size FROM entries WHERE class IN (0x80809c0f,0x80809c36) AND package LIKE '%sandbox%'")):
        path = r / 'raw' / f'{tag:08X}.bin'
        if not path.exists():
            raise FileNotFoundError(path)
        b = path.read_bytes()
        if len(b) != size:
            raise ValueError(f'Size mismatch: {path}')
        if cls == 0x80809c0f:
            resources = [f'{u32(b, o):08X}' for o in array(b, 16, 12)]
            owners.append(dict(entity=f'{tag:08X}', resources=resources))
        else:
            p = pointer(b, 16)
            kind = u32(b, p - 4) if p >= 4 else 0
            resource_types[f'{tag:08X}'] = f'{kind:08X}'
            if kind == 0x80808545:
                p = pointer(b, 24)
                if u32(b, p - 4) != 0x80808546:
                    raise ValueError('Unexpected skeleton payload')
                nodes = array(b, p + 0x80, 16)
                transforms = list(array(b, p + 0x90, 32))
                if len(nodes) != len(transforms):
                    raise ValueError('Skeleton counts differ')
                bones = []
                for i, o in enumerate(nodes):
                    h, parent, child, sibling = struct.unpack_from('<Iiii', b, o)
                    q = struct.unpack_from('<4f', b, transforms[i])
                    t = struct.unpack_from('<4f', b, transforms[i] + 16)
                    bones.append(dict(index=i, hash=f'{h:08X}', parent=parent,
                                      rotation_xyzw=q, translation_scale=t))
                skeletons.append(dict(resource=f'{tag:08X}', bone_count=len(bones), bones=bones))
        words = np.frombuffer(b[:len(b)//4*4], dtype='<u4')
        offsets = np.flatnonzero(np.isin(words, targets)) * 4
        for o in offsets:
            h = u32(b, o)
            candidates.append(dict(source=f'{tag:08X}', offset=int(o), target=f'{h:08X}',
                                   kind='bank_candidate' if h in banks else 'ability_hash_candidate'))
        if count and count % 10000 == 0:
            print('Scanned', count, flush=True)
    save(r, 'entity_resource_owners.json', owners)
    save(r, 'resource_types.json', resource_types)
    save(r, 'skeletons.json', skeletons)
    save(r, 'resource_reference_candidates.json', candidates)
    print('Skeletons', len(skeletons), 'candidate matches', len(candidates))
    counts = collections.Counter(x['target'] for x in candidates if x['kind'] == 'ability_hash_candidate')
    print('Ability hashes with byte matches', len(counts), counts.most_common(12))
    for target in ['80C0CA92', '80C1C86B']:
        print(target, [x for x in candidates if x['target'] == target][:8])


if __name__ == '__main__':
    main()
