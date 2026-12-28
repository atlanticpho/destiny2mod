"""Audit raw damage-label references without mistaking them for final damage.

Consumes charm_bridge findrefs output. Hash occurrences in compiled programs are
search leads, not verified calls or target-response coefficients. No runtime
gun-data file is written by this tool.
"""
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import struct
from source_damage_labels import registry_labels,decode_3f70


def audit(reference_report,raw,labels):
    labels={f'{int(label,16):08X}' for label in labels}
    evidence=[]
    for match in reference_report['matches']:
        tag=match['hash'];data=(Path(raw)/(tag+'.bin')).read_bytes()
        if len(data)!=match['size']:raise ValueError('Reference search bytes changed: '+tag)
        occurrences=[]
        for link in match['links']:
            label=link['target'].upper()
            if label not in labels:continue
            at=link['offset']
            if link['width']!=4 or at<0 or at+4>len(data) or struct.unpack_from('<I',data,at)[0]!=int(label,16):
                raise ValueError('Reference bytes disagree with search: '+tag)
            occurrences.append(dict(label=label,offset=at))
        if not occurrences:continue
        row=dict(tag=tag,reference=match['reference'],package=match['package'],
                 sha256=hashlib.sha256(data).hexdigest(),occurrences=occurrences,
                 coefficient_semantics_verified=False)
        if match['reference']=='808097A2':
            entries=registry_labels(data)
            row.update(kind='label_registry',label_count=len(entries),
                       matched_entries=[x for x in entries if x['hash'] in labels])
        elif match['reference']=='80809B06':
            if len(data)<32 or struct.unpack_from('<Q',data)[0]!=len(data):
                raise ValueError('Invalid component resource: '+tag)
            body=24+struct.unpack_from('<q',data,24)[0]
            if body<4 or body+8>len(data):raise ValueError('Invalid component body: '+tag)
            row.update(kind='component_occurrence',body_offset=body,
                       body_schema=f'{struct.unpack_from("<I",data,body-4)[0]:08X}')
            if row['body_schema']=='80803F70':
                row['compiled_label_bindings']=decode_3f70(data,body,raw)
        else:
            row['kind']='unresolved_occurrence'
        evidence.append(row)
    return dict(schema=1,status='target_response_unresolved',runtime_installable=False,
                labels=sorted(labels),searched_tags=reference_report['checked'],
                matched_resources=len(evidence),kinds=dict(Counter(x['kind'] for x in evidence)),
                evidence=evidence,
                unresolved=['consumer dispatch and field semantics',
                            'player and enemy rank response coefficients',
                            'precision and split direct/blast response',
                            'native activity/power interaction'],
                policy=dict(damage_source='original_resource_decode_only',empirical_fill=False,
                            mc_unit='single_global_scale_not_yet_configured'),
                note='Registry membership and raw hash occurrences do not prove a damage formula.')


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--references',required=True,type=Path)
    p.add_argument('--raw',required=True,type=Path)
    p.add_argument('--label',required=True,action='append')
    p.add_argument('--output',required=True,type=Path)
    args=p.parse_args()
    report=audit(json.loads(args.references.read_text(encoding='utf-8-sig')),args.raw,args.label)
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({k:v for k,v in report.items() if k!='evidence'},ensure_ascii=False))


if __name__=='__main__':main()
