"""Trace material inputs through owned channel tables and typed properties.

This resolves resource identity, NOT the engine function producing a value.
No global hash scan, guessed shot envelope, or weapon-ID fallback is used.
"""
import argparse
import struct
from pathlib import Path
from source_motion import read, sha, write
from source_object_channels import load, NAMES, RUNTIME_BINDINGS


def fnv_name(name):
    result = 0x811c9dc5
    for value in name.encode('ascii'):
        result = ((result * 0x1000193) & 0xffffffff) ^ value
    return f'{result:08X}'


def verified(raw, tag):
    path = raw / f'{tag}.bin'
    data = path.read_bytes()
    if sha(data).lower() != read(path.with_suffix('.json'))['sha256'].lower():
        raise ValueError('Input provenance SHA mismatch: ' + tag)
    return data


def property_records(data, definition, tag, keys):
    """Recognize the observed float-output descriptor, including its backlink.

    Metadata 80800073 introduces a default field payload. Only the observed
    0x34-byte output-property layout is accepted; other fields are not guessed.
    """
    if len(data) < 32: return []
    body = 24 + struct.unpack_from('<q', data, 24)[0]
    rows = []
    for at in range(0, len(definition)-72, 4):
        schema, width, offset, key = struct.unpack_from('<IQQI', definition, at)
        key = f'{key:08X}'
        if schema != 0x80800073 or width != 0x34 or key not in keys: continue
        p = body + offset
        if p < 4 or p+width > len(data): raise ValueError('Property field out of bounds')
        if f'{struct.unpack_from("<I",data,p)[0]:08X}' != key:
            raise ValueError('Property field identity mismatch')
        owner, accessor, backlink = struct.unpack_from('<IIQ', data, p+8)
        if owner != int(tag,16) or accessor != 0x80802ecb: continue
        if backlink+16 > len(data): raise ValueError('Property backlink out of bounds')
        reverse_owner, reverse_schema, reverse = struct.unpack_from('<IIQ', data, backlink)
        if (reverse_owner,reverse_schema,reverse) != (owner,0x80802ecc,p+8):
            raise ValueError('Property backlink mismatch')
        rows.append(dict(hash=key,component=tag,component_sha256=sha(data),
            metadata_offset=at,body_offset=body,field_offset=offset,absolute_offset=p,
            descriptor=data[p:p+width].hex(),accessor_schema='80802ECB',
            backlink_offset=backlink,backlink_schema='80802ECC',
            producer_formula_decoded=False))
    return rows


def trace(root, keys, gameplay=None):
    root=Path(root); raw=root/'source/raw'; keys=set(keys)
    graphs=load(root); properties=[]
    for row in read(root/'source/components.json'):
        tag=row['hash']; path=raw/f'{tag}.bin'
        if not path.exists(): continue
        data=verified(raw,tag)
        if len(data)<32: continue
        body=24+struct.unpack_from('<q',data,24)[0]
        if body<4 or body>len(data): continue
        definition=f'{struct.unpack_from("<I",data,body-4)[0]:08X}'
        if not (raw/f'{definition}.bin').exists(): continue
        metadata=verified(raw,definition)
        for p in property_records(data,metadata,tag,keys):
            p.update(definition=definition,definition_sha256=sha(metadata))
            properties.append(p)
    result={}
    for key in sorted(keys):
        name=NAMES.get(key)
        if name and fnv_name(name)!=key: raise ValueError('Input name hash mismatch')
        owners=[g for g in graphs if key in g['channels']]
        result[key]=dict(candidate_name=name,name_evidence='FNV-1 match; not producer algorithm',
            runtime_binding_available=key in RUNTIME_BINDINGS,
            channels=[dict(component=g['component'],sha256=g['sha256'],
                channel=g['channels'][key],namespace_references={
                    n:[e for e in es if e['hash']==key] for n,es in g['namespace_tables'].items()}) for g in owners],
            properties=[p for p in properties if p['hash']==key])
    report=dict(schema=1,inputs=result,
        engine_accuracy_formula_decoded=False,
        limitations=['Output descriptor and channel routing do not contain the engine accuracy calculation.',
                     'A matching parameter name does not authorize substitution with recoil or decorative bloom.'])
    if gameplay is not None:
        spread=gameplay.get('inaccuracy',{})
        report['mc_ballistics']=dict(configured_inaccuracy=spread,
            all_configured_postures_zero=bool(spread) and all(v==0 for v in spread.values()),
            normalized_error_fraction_binding=False,
            note='Current posture spread is not the original normalized error fraction; normalization and recovery are unresolved.')
    return report


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root',type=Path)
    parser.add_argument('--key',action='append',dest='keys')
    parser.add_argument('--gameplay',type=Path)
    parser.add_argument('--output',type=Path,required=True)
    args=parser.parse_args()
    write(args.output,trace(args.root,args.keys or ['F061CA4E'],read(args.gameplay) if args.gameplay else None))


if __name__=='__main__': main()
