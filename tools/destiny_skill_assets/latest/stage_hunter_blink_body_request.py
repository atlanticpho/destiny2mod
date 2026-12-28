"""Bind Hunter Blink's own item -> owned request -> shared original TP clip.

Reads existing frozen sources. Does not extract or copy a native image, action
clip, first-person asset, model, weapon or animation bank.
"""
import argparse
import hashlib
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(ROOT/'tools'))
from workspace_paths import resolve_project_path
sys.path[:0]=[str(resolve_project_path(ROOT/'build/weapon-tools/python')),str(ROOT/'tools/weapon_pipeline'),str(Path(__file__).parent)]
from trace_action_graph import typed
from trace_player import resource,u32
from decode_action_selectors import decode,decode_registry,select,fnv


def sha(data):return hashlib.sha256(data).hexdigest()
def ref(path):
    path=Path(path).resolve();return dict(path=str(path),bytes=path.stat().st_size,sha256=sha(path.read_bytes()))
def write(path,value):
    path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf8')


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    out=ap.parse_args().out.resolve();out.mkdir(parents=True,exist_ok=True)
    ev=resolve_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
    previous=ev/'priority_actions_20261012/owned_run1/prepare.json';proof=json.loads(previous.read_bytes())
    own,=[r for r in proof['routes'] if r['inventory_hash']==95544329 and r['action_key']=='18057C7B']
    assert own['item_hash']=='80DE1232' and own['wrapper']=='80C2E65D'
    assert own['family_inventory_hashes']==[95544329,1237488984]
    inputs={}
    def read(tag):
        old=proof['inputs'].get(tag)
        candidates=[previous.parent/'raw'/f'{tag}.bin',ev/'raw'/f'{tag}.bin']
        if old:candidates.append(resolve_project_path(Path(old['path'])))
        p=next(p for p in candidates if p.is_file() and (old is None or sha(p.read_bytes())==old['sha256']))
        inputs[tag]=ref(p);return p.read_bytes()
    item=read(own['item_hash']);assert u32(item,136)==95544329
    prop=own['property'];assert prop['local_parameter_key']=='811C9DC5' and prop['conditional_source_slot']==3
    assert item[prop['source_offset']:prop['source_offset']+40].hex()==prop['raw40_hex']
    wrapper=read(own['wrapper']);graph=read('80C39C30')
    assert any(u32(wrapper,p)==0x80C39C30 and p==188 for p in typed(wrapper,8,12,0x80809ACD))
    schema,at=resource(graph,24);assert schema==0x80808179
    instance=resource(graph,16)[1]
    source=typed(graph,at+0x1D8,24,0x808091F1);runtime=typed(graph,instance+0xD0,48,0x808091F0)
    requests=[]
    for request in own['requests']:
        work=request['work'];s=source[work];r=runtime[work]
        assert (s,r)==(request['source_row'],request['runtime_row'])
        assert struct.unpack_from('<IIQ',graph,s)==(0x80C39C30,0x808091F0,r)
        assert struct.unpack_from('<IIQ',graph,r)==(0x80C39C30,0x808091F1,s)
        tag,node=resource(graph,s+16)
        assert tag==0x8080334B and node==request['node_offset'] and graph[node+0x1C]==0x12
        assert u32(graph,node+0x24)==0x18057C7B and graph[node:node+44].hex()==request['node_raw44_hex']
        requests.append(dict(work=work,node_offset=node,source_row=s,runtime_row=r,request='18057C7B',raw44_hex=graph[node:node+44].hex()))
    bank=read('80C2FF98');descriptors=typed(bank,88,48,0x80808BDE)
    selector,=[r for r in decode(read('80C2FF9C'),[{} for _ in descriptors],{}) if r['action_hash']=='18057C7B']
    registry=decode_registry(read('80C2FF9B'),{})
    with sqlite3.connect((ev/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True) as db:
        for group in selector['choices']:
            for choice in group:
                h=f'{struct.unpack_from("<Q",bank,descriptors[choice["bank_row"]]+32)[0]:016X}'
                candidates=set(db.execute('SELECT hash32,class FROM hash64 WHERE hash64=?',(h,)))
                assert len(candidates)==1 and next(iter(candidates))[1]==0x80808BE0
                choice['clip']=f'{next(iter(candidates))[0]:08X}'
    families=['unarmed','rifle','pistol','sidearm','sniper_rifle','shotgun','fusion_rifle','rocket_launcher','machine_gun','smg','bow','sword','glaive','grenade_launcher']
    checks=[]
    for family in families:
        result=select(selector,{0:fnv(''),3:fnv(family)},registry)
        assert [(r['bank_row'],r['clip'],r['weight']) for r in result['choices']]==[(319,'80A8A6D5',1)]
        checks.append(dict(family=family,source_token=fnv(family),path=result['path'],source_clip='80A8A6D5',source_bank_row=319))
    clip='native_245048_priority_action_18057c7b_a6d5'
    body=ROOT/f'src/main/resources/assets/destiny2mod/guardian_animations/{clip}.json'
    content=json.loads(body.read_bytes());assert content['source_clip']=='80A8A6D5' and content['family_inventory_hashes']==[95544329,1237488984]
    assert content['target_scope']=='upper_body' and not content['auxiliary_streams_included'] and not content['complete_clip_decoded']
    end=max(row[0] for rows in content['tracks'].values() for row in rows)
    fp=ROOT/'src/main/resources/assets/destiny2mod/guardian_fp_profiles.json'
    manifest=dict(schema=1,inventory_hash=95544329,character_class='hunter',element='arc',source_request='18057C7B',
        source_clip='80A8A6D5',source_bank_row=319,target_clip=clip,target_clip_sha256=sha(body.read_bytes()),
        source_version=proof['source_version'],owned_request=dict(item='80DE1232',wrapper='80C2E65D',graph='80C39C30',
            conditional_source_slot=3,local_parameter_key='811C9DC5',binding_scope='exact_hunter_item_owned_typed334B_request',requests=requests),
        selector=dict(source='80C2FF9C',bank='80C2FF98',registry_source='80C2FF9B',
            token_registry={0:registry[0],3:{fnv(f):registry[3][fnv(f)] for f in families}},actions=[selector]),
        host_families={f:fnv(f) for f in families},
        clocks=dict(source_end_tick=end,source_frames=36,gameplay_duration_ticks=14,gameplay_release_tick=6,
            source_range_over_accepted_packet='SOURCE_ONCE MC_adapter',original_phase_clock_verified=False),
        independent_fp=dict(source_clip='80A8A59E',profile_action=42,hash_before=sha(fp.read_bytes()),changed=False),
        coverage=dict(target_scope='upper_body',source_primary_counts=content['source_coverage']['primary_counts'],
            completed_native_composition=False,auxiliary_streams_included=False,lower_body='existing native Hunter air base',
            native_graph_activation_clock_verified=False,input0_origin='explicit MC default context; original live producer unresolved'),
        source_inputs=inputs)
    target=ROOT/'src/main/resources/assets/destiny2mod/hunter/blink_body_request.json';write(target,manifest)
    write(out/'blink-body-source-proof.json',dict(schema=1,inventory_hash=95544329,resource=ref(target),previous=ref(previous),
        own_item=inputs['80DE1232'],own_requests=requests,contexts=checks,shared_clip=ref(body),clip_or_FP_modified=False,
        independent_fp_profile=ref(fp),game_started=False,gradle_started=False,visual_accepted=False,
        boundary='Own original published request and conditional upper primary are established. Native graph activation timing, complete auxiliary composition, gameplay displacement and native VFX/audio remain separate.'))
    print(json.dumps(dict(own_item='80DE1232',own_requests=len(requests),contexts=len(checks),source='80A8A6D5',new_clip_copies=0,FP_modified=False)))


if __name__=='__main__':main()
