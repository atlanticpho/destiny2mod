"""Discover a sword's owned action requests in the current shared body graph.

The explicit-null FP reference is retained. Current body assets are freshly
extracted and checked against the independently traced configured rig pair.
This does not enable whole-pose export or invent a first-person gun rig.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import subprocess
import sys

PROJECT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(PROJECT/'build/weapon-tools/python'))]
from source_motion import read,write,sha,component_body,content_group_inputs
from inspect_clips import array,inspect
from player_motion import first_person_reference,AbsentFirstPersonSkeleton,conditional_choices
from decode_action_selectors import decode,decode_registry,fnv


def prepare(folder,powershell):
    folder=_project_path(Path(folder));item=read(folder/'api_inventory.json');entry=read(folder/'source/catalog.json')['items'][0]
    if item['type']!=18:raise ValueError('Only source sword inventory may use the body route')
    try:first_person_reference(folder/'source',entry)
    except AbsentFirstPersonSkeleton as error:null_fp=error.evidence
    else:raise ValueError('This route requires the explicit-null FP source relationship')
    proof_path=_project_path(PROJECT/'build/current-configured-player-rig-pair-20261011/configured_source_pair.json')
    proof=read(proof_path);output=folder/'source/body_motion';output.mkdir(exist_ok=True)
    def bridge(action,tags):
        request=output/(action+'-requested.txt');request.write_text('\n'.join(sorted(set(tags)))+'\n',encoding='ascii')
        subprocess.run([powershell,'-NoProfile','-File',str(_project_path(PROJECT/'tools/weapon_pipeline/charm_bridge.ps1')),
            '-Action',action,'-TagList',str(request),'-OutputDirectory',str(output)],check=True)
    # This is a search seed only; the typed body entity must own the action
    # component, and its own fields must lead to the bank/registry/selector.
    action_seed='80C2FFB0'
    bridge('tags',[*proof['source_sha256'],action_seed])
    raw=output/'raw'
    for tag,digest in proof['source_sha256'].items():
        if sha((raw/(tag+'.bin')).read_bytes())!=digest:raise ValueError('Configured body source changed: '+tag)
    entity=(raw/(proof['source_entity']+'.bin')).read_bytes()
    owners=[f'{struct.unpack_from("<I",entity,p)[0]:08X}' for p in array(entity,8,12)]
    if action_seed not in owners:raise ValueError('Body does not own the seeded action component')
    action=(raw/(action_seed+'.bin')).read_bytes();body,schema=component_body(action)
    if schema!=0x808025F8 or struct.unpack_from('<I',action,body+4)[0]!=0x80802613:raise ValueError('Body action schema differs')
    resources={name:f'{struct.unpack_from("<I",action,body+offset)[0]:08X}' for name,offset in [('bank',0xA8),('registry',0xAC),('selector',0xB4)]}
    bridge('tags',resources.values())
    bank_raw=(raw/(resources['bank']+'.bin')).read_bytes()
    bank=[dict(row=i,bank_offset=p,name=f'{struct.unpack_from("<I",bank_raw,p+16)[0]:08X}',
        hash64=f'{struct.unpack_from("<Q",bank_raw,p+32)[0]:016X}',pool=struct.unpack_from('<I',bank_raw,p+40)[0])
        for i,p in enumerate(array(bank_raw,88,48))]
    registry=decode_registry((raw/(resources['registry']+'.bin')).read_bytes(),{})
    actions={r['action_hash']:r for r in decode((raw/(resources['selector']+'.bin')).read_bytes(),bank,{})}
    content=content_group_inputs(folder/'source',entry)
    if content.get('status')!='decoded':raise ValueError('Sword content input is unresolved')
    subtype=content['tokens']['18']['hash']
    if subtype not in registry[3]:raise ValueError('Sword subtype absent from owned body registry')
    melee=[]
    for tag in entry['resources']:
        path=folder/'source/raw'/(tag+'.bin');data=path.read_bytes()
        if component_body(data)[1]==0x808036B6:melee.append((tag,data))
    if len(melee)!=1:raise ValueError('Sword melee action owner ambiguous')
    tag,data=melee[0];requests={};at=0
    while True:
        at=data.find(struct.pack('<I',0x808020E3),at)
        if at<0:break
        count=struct.unpack_from('<Q',data,at-8)[0];start=at+8
        if not 0<count<100 or start+count*0x180>len(data):raise ValueError('Invalid typed melee action collection')
        for p in range(start,start+count*0x180,0x180):
            key=f'{struct.unpack_from("<I",data,p+4)[0]:08X}';requests.setdefault(key,[]).append(p+4)
        at+=4
    # Existing sword host context: standing, combat, ordinary grounded input.
    # Unbound dimensions remain explicit conditional variants.
    context={0:'811C9DC5',1:'4866DB53',2:'811C9DC5',3:subtype,10:'A4C2F6BD',11:'96B84350'}
    rows=[]
    for key,offsets in requests.items():
        rows.append(dict(action_hash=key,owned_melee_offsets=offsets,
            variants=conditional_choices(actions[key],context,registry) if key in actions else [],
            selector_present=key in actions))
    keys={c['hash64'] for r in rows for v in r['variants'] for c in (v.get('choices') or [])}
    if not keys:raise ValueError('No owned sword action resolved through the current body graph')
    bridge('resolve64',keys)
    links={r['hash64']:r['target'] for r in read(output/'resolved64.json')}
    for row in rows:
        for variant in row['variants']:
            for choice in variant.get('choices') or []:
                target=links[choice['hash64']];source=(raw/(target+'.bin')).read_bytes();header=inspect(source,target)
                choice.update(clip=target,source_sha256=sha(source),frames=header['frames'],nodes=header['nodes'],
                    composition_mode_raw=source[0x181])
    result=dict(schema=1,inventory_hash=item['hash'],motion_route='shared_body_sword',null_first_person_reference=null_fp,
        configured_pair_proof=dict(path=str(proof_path),sha256=sha(proof_path.read_bytes()),fresh_source_hashes_verified=True),
        body_entity=proof['source_entity'],body_action_component=action_seed,resources=resources,
        content_input=content,melee_component=tag,melee_sha256=sha(data),actions=rows,source_context=context,
        context_policy='existing MC standing combat sword adapter; unresolved dimensions retained',
        source_fingerprints={p.name:sha(p.read_bytes()) for p in raw.iterdir() if p.is_file()},
        whole_clip_decoded=False,weapon_installation_allowed=False,
        remaining=['current body primary/blend/aux composition','Praxic throw/recall/reflect mechanics','client validation'])
    write(folder/'converted/body_motion_discovery.json',result)
    print('SWORD_BODY_DISCOVERED',item['hash'],'actions',len(rows),'clips',len(set(links.values())),flush=True)
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('folder');parser.add_argument('--powershell',required=True)
    a=parser.parse_args();prepare(a.folder,a.powershell)
