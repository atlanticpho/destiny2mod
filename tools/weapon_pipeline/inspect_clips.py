"""Read latest-build clip headers and masks without inventing channel semantics."""
import argparse
import collections
import hashlib
import json
from pathlib import Path
import re
import struct


def array(data, offset, width):
    count, = struct.unpack_from('<I', data, offset)
    if count == 0:
        return []
    relative, = struct.unpack_from('<q', data, offset + 8)
    start = offset + 24 + relative
    if start < 16 or start + count * width > len(data):
        raise ValueError(f'Array at {offset:#x} exceeds file')
    if struct.unpack_from('<I', data, start - 16)[0] != count:
        raise ValueError(f'Array count mismatch at {offset:#x}')
    return [start + i * width for i in range(count)]


def inspect(data, tag):
    if len(data) < 0x182:
        raise ValueError('Truncated latest clip header')
    if struct.unpack_from('<Q', data)[0] != len(data):
        raise ValueError('Declared clip length differs from file size')
    # Latest 80808BE0 header differs from SK2999 80808F49 by four bytes here.
    frames, nodes, channels, mode = struct.unpack_from('<4H', data, 0x140)
    if not (frames > 0 and 0 < nodes <= 1024 and 0 < channels <= 1024):
        raise ValueError('Invalid clip dimensions')
    blocks = []
    covered = [set(), set(), set()]
    for pointer, mask, dynamic in [(0x10,0xa8,False),(0x18,0xd8,True)]:
        rel, = struct.unpack_from('<q', data, pointer)
        if not rel: continue
        at = pointer + rel
        if not 0 <= at <= len(data)-8: raise ValueError('Codec pointer exceeds file')
        codec, *counts = struct.unpack_from('<4H', data, at)
        masks = []
        for kind, count in enumerate(counts):
            ids = [struct.unpack_from('<H',data,o)[0] for o in array(data,mask+16*kind,2)]
            if len(ids) != count or len(set(ids)) != count or any(i >= channels for i in ids):
                raise ValueError('Codec/channel mask disagreement')
            if covered[kind].intersection(ids): raise ValueError('Overlapping constant/animated channel')
            covered[kind].update(ids); masks.append(ids)
        blocks.append(dict(offset=at, codec=codec, dynamic=dynamic, counts=counts,
                           channel_masks=masks))
    return dict(tag=tag, sha256=hashlib.sha256(data).hexdigest(),
                frames=frames,nodes=nodes,channels=channels,mode_raw=mode,
                # Stream encoding and pose composition are separate fields.
                # Keep the old mode_raw API; never relabel it as layer mode.
                composition_mode_raw=data[0x181],loop_raw=data[0x180],
                name_hash=f'{struct.unpack_from("<I",data,0x120)[0]:08X}',
                secondary_name_hash=f'{struct.unpack_from("<I",data,0x124)[0]:08X}',
                blocks=blocks,
                embedded_event_paths=[s.decode() for s in re.findall(rb'content\\[ -~]+',data)],
                bone_binding_verified=False, weapon_role_verified=False)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source',type=Path)
    args=parser.parse_args()
    rows=json.loads((args.source/'package_index.json').read_text(encoding='utf-8-sig'))
    results=[]; failures=[]
    for row in rows:
        if row['reference']!='80808BE0': continue
        tag=row['hash']
        try: results.append(inspect((args.source/'raw'/f'{tag}.bin').read_bytes(),tag))
        except (ValueError,struct.error,OSError) as exc: failures.append(dict(tag=tag,error=str(exc)))
    report=dict(layout='DESTINY2_LATEST_80808BE0_header_0x140',clips=results,failures=failures,
                scope='Structural extraction only. Does not identify the weapon, evaluate a control rig, or confirm latest sparse interpolation.')
    (args.source/'latest_clip_catalog.json').write_text(json.dumps(report,indent=2))
    print(json.dumps(dict(clips=len(results),failures=len(failures),
                         codecs=dict(collections.Counter(b['codec'] for r in results for b in r['blocks'])))))
    if failures: raise SystemExit(1)


if __name__=='__main__': main()
