"""Export native control curves without assuming they are Minecraft bone tracks."""
import argparse
import collections
import hashlib
import json
from pathlib import Path
import struct
import numpy as np
import native_codec
from catalog import DEFAULT_OUT
from trace import array, save, u32


def main(root, tags):
    native_codec.RAW = root / 'raw'
    out = root / 'decoded_controls'
    out.mkdir(exist_ok=True)
    report, failures = [], []
    for count, tag in enumerate(tags):
        path = native_codec.RAW / f'{tag}.bin'
        try:
            b = path.read_bytes()
            source = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
            if source['metadata']['Reference']['Hash32'] != 0x80808f49:
                raise ValueError('Not an animation clip')
            if len(b) != u32(b, 0) or len(b) != source['bytes']:
                raise ValueError('Clip length differs from package metadata')
            frames, nodes, span, mode = struct.unpack_from('<4H', b, 0x13c)
            if not (0 < frames <= 10000 and 0 < span <= 512):
                raise ValueError(f'Unexpected dimensions: frames={frames}, channels={span}')
            masks = {}
            for kind, first, second in [('scale', 0xa8, 0xd8), ('rotation', 0xb8, 0xe8), ('translation', 0xc8, 0xf8)]:
                ids = [struct.unpack_from('<H', b, p)[0]
                       for o in (first, second) for p in array(b, o, 2)]
                if len(ids) != len(set(ids)) or any(i >= span for i in ids):
                    raise ValueError('Channel maps overlap or exceed their declared span')
                # Partial/additive clips legitimately omit channels. Preserve an explicit
                # presence mask; the identity-filled holes are NOT authored rest poses.
                mask = np.zeros(span, dtype=bool)
                mask[ids] = True
                masks[kind + '_present'] = mask
            s, q, t, meta = native_codec.decode(tag)
            np.savez_compressed(out / f'{tag}.npz', scale=s, rotation_xyzw=q, translation=t, **masks)
            meta.update(source_package=source['package'], sha256=hashlib.sha256(b).hexdigest(),
                        fps=None, rig_binding_verified=False, root_motion_applied=False,
                        channel_presence={k: int(v.sum()) for k, v in masks.items()},
                        source_loop_byte=b[0x180], source_additive_byte=b[0x181],
                        root_endpoint_raw=list(struct.unpack_from('<8f', b, 0x70)))
            report.append(meta)
        except (ValueError, AssertionError, IndexError, struct.error, FileNotFoundError) as error:
            failures.append(dict(tag=tag, error=type(error).__name__ + ': ' + str(error)))
        if count and count % 500 == 0:
            print('Processed', count, 'decoded', len(report), 'unresolved', len(failures), flush=True)
    save(out, 'catalog.json', report)
    save(out, 'unresolved.json', failures)
    summary = dict(requested=len(tags), decoded=len(report), unresolved=len(failures),
                   frames=sum(x['frames'] for x in report),
                   codecs=dict(collections.Counter(str(c['version']) for x in report for c in x['codecs'])))
    save(out, 'summary.json', summary)
    print(summary)


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--root', type=Path, default=DEFAULT_OUT)
    p.add_argument('--tags', type=Path)
    args = p.parse_args()
    main(args.root, (args.tags or args.root / 'sandbox_clip_tags.txt').read_text().split())
