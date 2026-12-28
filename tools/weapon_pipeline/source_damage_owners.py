"""Classify incoming resource references without treating self IDs as calls.

This is storage/ownership evidence, not execution of damage arithmetic. A
sequence reference alone does not establish target-response semantics.
"""
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import struct

from source_fire_effects import sequence_nodes


def body(data, pointer_offset):
    if len(data) < 32 or struct.unpack_from('<Q', data)[0] != len(data):
        raise ValueError('Invalid component size')
    at = pointer_offset + struct.unpack_from('<q', data, pointer_offset)[0]
    if not 4 <= at <= len(data)-16:
        raise ValueError('Component pointer outside resource')
    return at, struct.unpack_from('<I', data, at-4)[0]


def classify(data, tag, at, target):
    if at < 0 or at+4 > len(data) or struct.unpack_from('<I', data, at)[0] != int(target, 16):
        raise ValueError('Reference bytes disagree with search')
    definition, schema = body(data, 24)
    instance, instance_schema = body(data, 16)
    if tag == target and schema == 0x80803F70 and instance_schema == 0x80803F6F:
        if at in (definition, instance):
            other = instance if at == definition else definition
            paired_schema, paired_offset = struct.unpack_from('<IQ', data, at+4)
            if paired_schema != (instance_schema if at == definition else schema) or paired_offset != other:
                raise ValueError('Invalid reciprocal component identity')
            return dict(kind='component_identity', offset=at, paired_offset=other)
    if schema != 0x80808179:
        return dict(kind='unresolved_reference', offset=at, owner_schema=f'{schema:08X}')
    nodes = sequence_nodes(data)
    direct = [n for n in nodes if n['schema'] == '80803F2F' and n['offset']+0x30 == at]
    if direct:
        if len(direct) != 1 or at+16 > len(data) or struct.unpack_from('<IQ', data, at+4) != (1, 0):
            raise ValueError('Unsupported sequence component reference')
        return dict(kind='sequence_node_reference', offset=at, owner_schema=f'{schema:08X}',
                    node=direct[0], field_offset=0x30)
    # A nested 3F33 record is a separate serialized object. Do not attribute it
    # to the nearest preceding sequence node: that is not a pointer relationship.
    record = at-8
    if record >= 4 and struct.unpack_from('<I', data, record-4)[0] == 0x80803F33:
        if at+16 > len(data) or struct.unpack_from('<Q', data, record)[0] != 0 or struct.unpack_from('<IQ', data, at+4) != (1, 0):
            raise ValueError('Unsupported nested component reference')
        pointers = [p for p in range(0, len(data)-7, 8)
                    if p != record and p+struct.unpack_from('<q', data, p)[0] == record]
        return dict(kind='sequence_nested_record_reference', offset=at, owner_schema=f'{schema:08X}',
                    record_schema='80803F33', record_offset=record, field_offset=8,
                    relative_pointer_candidates=pointers, owning_node_resolved=False)
    return dict(kind='unresolved_sequence_reference', offset=at, owner_schema=f'{schema:08X}')


def trace(report, raw, targets_raw):
    raw, targets_raw = Path(raw), Path(targets_raw)
    edges=[]
    for match in report['matches']:
        data=(raw/(match['hash']+'.bin')).read_bytes()
        if len(data) != match['size']:
            raise ValueError('Reference resource size changed')
        for link in match['links']:
            target=link['target']
            target_data=(targets_raw/(target+'.bin')).read_bytes()
            if body(target_data,24)[1] != 0x80803F70:
                raise ValueError('Unsupported target definition')
            if link['width'] != 4 or match['reference'] != '80809B06':
                raise ValueError('Unsupported owner reference encoding')
            edge=classify(data,match['hash'],link['offset'],target)
            edges.append(dict(**edge,owner=match['hash'],target=target,
                              owner_sha256=hashlib.sha256(data).hexdigest(),
                              target_sha256=hashlib.sha256(target_data).hexdigest()))
    return dict(schema=1,reference_counts=dict(Counter(e['kind'] for e in edges)),edges=edges,
                distinct_targets=len({e['target'] for e in edges}),
                external_owner_count=len({e['owner'] for e in edges if e['kind']!='component_identity'}),
                target_response_resolved=False,runtime_installable=False,
                conclusion='References establish sequence ownership, not PvE/PvP response arithmetic.')


def main():
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('references','raw','targets-raw','output'):
        p.add_argument('--'+name,type=Path,required=True)
    args=p.parse_args()
    result=trace(json.loads(args.references.read_text(encoding='utf-8-sig')),args.raw,args.targets_raw)
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({k:v for k,v in result.items() if k!='edges'}))


if __name__=='__main__':main()
