"""Collect current actor-owned standing/crouch movement-bank references.

Only typed source arrays and exact physical hash64 records are accepted. Explicit
registered context probes are static tree interpretations, not recovered native
input scheduling. Motion directions/speeds require decoded original trajectories.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import itertools
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from collect_named_melee_actions import ref,save
from trace_player import resource,u32
from trace_action_graph import typed
from decode_action_selectors import decode_registry,fnv,select
from inspect_clips import inspect


def require(value,message):
    if not value:raise ValueError(message)


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--finalize',action='store_true')
    ap.add_argument('--core-dir',type=Path,help='Reuse a fingerprinted current core extraction without re-extracting it')
    ap.add_argument('--weapons',nargs='+',default=['unarmed','rifle','sniper_rifle'],help='Exact current registered FNV preimages to probe; not live input proof')
    a=ap.parse_args();out=a.out.resolve();raw=a.core_dir.resolve() if a.core_dir else out/'raw'
    out.mkdir(parents=True,exist_ok=True)
    if a.finalize:
        doc=json.loads((out/'reference_index.json').read_bytes());clips=[]
        logs=list((out/'clips_raw').glob('extraction_*.json'));require(len(logs)==1,'Use one fresh clip extraction')
        records={r['hash']:r for r in json.loads(logs[0].read_text(encoding='utf-8-sig'))}
        require(set(records)==set(doc['requested_clip_tags']),'Extracted clip set differs')
        for tag,r in records.items():
            require(r['status']=='extracted' and r['source_version']==doc['source_version'] and r['class']=='80808BE0','Wrong current clip '+tag)
            p=out/'clips_raw'/(tag+'.bin');require(ref(p)['sha256']==r['sha256'],'Clip fingerprint differs')
            b=p.read_bytes();h=inspect(b,tag)
            clips.append(dict(tag=tag,source=ref(p),package=r['package'],frames=h['frames'],nodes=h['nodes'],channels=h['channels'],
                mode=h['mode_raw'],loop=h['loop_raw'],group_keys=[b[o:o+8].hex() for o in typed(b,0x170,8,0x80808C5F)],
                source_bank_references=[dict(group=g['group_index'],kind=kind,offset=z['offset'],hash64=z['hash64']) for g in doc['groups']
                     for kind,rows in [('standing',g['standing']),('turn_candidate',g['turn_candidates']),('motion_sample',[s for m in g['motion_sets'] for s in m['samples']])]
                     for z in rows if z['clip']==tag],
                source_direction_verified=False,source_speed_verified=False,converted=False,integrated=False))
        save(out/'extraction_index.json',dict(status='native_ground_base_resources_extracted',source_version=doc['source_version'],
            references=ref(out/'reference_index.json'),extraction_log=ref(logs[0]),tool=ref(__file__),clips=clips,
            source_groups=len(doc['groups']),unique_clips=len(clips),converted=0,integrated=0,game_verified=0,
            limitations=['Standing/crouch ground context probes only; runtime context assignment not recovered.',
                'No direction names inferred from bank/set order or loader fields.',
                'Original trajectory, pose decoding, loops, base/upper-body composition and game validation still pending.',
                'Jump/fall/landing and other actor-owned bank/selector pairs remain separate research.']))
        print(json.dumps(dict(extracted=len(clips),converted=0,report=str(out/'extraction_index.json'))));return

    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    core_logs=list(raw.glob('extraction_*.json'));require(len(core_logs)==1,'Use one fresh core extraction')
    receipts={r['hash']:r for r in json.loads(core_logs[0].read_text(encoding='utf-8-sig'))};inputs={}
    def read(tag,schema):
        p=raw/(tag+'.bin');r=receipts[tag];require(r['status']=='extracted' and r['class']==schema,'Wrong core type '+tag)
        require(ref(p)['sha256']==r['sha256'],'Core fingerprint differs');inputs[tag]=dict(**ref(p),package=r['package'],schema=schema);return p.read_bytes()
    actor=read('80C304B0','80809AD8');owned={u32(actor,o):o for o in typed(actor,8,12,0x80809ACD)}
    require(all(int(t,16) in owned for t in ('80C2FFB0','80C3AC72','80C3ABDE')),'Actor does not own expected components')
    component=read('80C2FFB0','80809B06');cls,origin=resource(component,24);require(cls==0x808025F8,'Wrong body action component')
    require((u32(component,origin+0xCC),u32(component,origin+0xD0))==(0x80C2FF9D,0x80C2FF9E),'Typed movement owner fields changed')
    bank=read('80C2FF9D','8080260C');selector=read('80C2FF9E','80802625');regraw=read('80C2FF9B','80808AB6')
    read('80C3AC72','80809B06');read('80C3ABDE','80809B06')
    registry=decode_registry(regraw,{})
    groups=typed(bank,24,96,0x80802522);nodes=[]
    for q in typed(selector,24,36,0x8080262A):
        v=struct.unpack_from('<7I3hH',selector,q)
        nodes.append(dict(offset=q,packed_fields=list(v[:6]),name_hash=f'{v[6]:08X}',names=[],greater=v[7],less=v[8],result=v[9],flags=v[10]))
    tree=dict(type=2,conditions=nodes,links=[list(struct.unpack_from('<hh',selector,q)) for q in typed(selector,40,4,0x80802629)],choices=[[i] for i in range(len(groups))])
    contexts=[];selected_groups=set();tags=set()
    for stance,weapon,kind,sex in itertools.product(('stand','crouch'),a.weapons,('titan','hunter','warlock'),('male','female')):
        labels={0:'',1:stance,3:weapon,10:'combat',11:'ground',20:kind,21:sex};context={k:fnv(v) for k,v in labels.items()}
        require(all(v in registry[k] for k,v in context.items()),'Context token absent from current registry')
        result=select(tree,context,registry)
        require(result.get('choices') is not None and len(result['choices'])==1,'Unresolved static movement context')
        selected_groups.update(result['choices'])
        contexts.append(dict(labels=labels,tokens=context,selection=result,
            label_method='Exact FNV preimages of current registered tokens; no claim of source literal strings or live input assignment.',native_consumer_executed=False))
    def entry(offset,hash_offset,stride):
        key=f'{struct.unpack_from("<Q",bank,offset+hash_offset)[0]:016X}'
        rows=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(key,)).fetchall()
        require(len({(r[0],r[1]) for r in rows})==1 and rows[0][1]==0x80808BE0,'Missing/ambiguous clip hash64 '+key)
        tag=f'{rows[0][0]:08X}';tags.add(tag)
        return dict(offset=offset,raw_hex=bank[offset:offset+stride].hex(),hash64=key,clip=tag,
            physical_resolution=[dict(hash=f'{h:08X}',schema=f'{c:08X}',package=p,offset=o) for h,c,p,o in rows])
    selected=[]
    for index in sorted(selected_groups):
        g=groups[index];require(u32(bank,g+80)==index,'Selected movement group identity differs')
        standing=[]
        for o in typed(bank,g,32,0x80802538):
            standing.append(dict(**entry(o,16,32),weight=struct.unpack_from('<f',bank,o+24)[0]))
        turns=[entry(o,16,48) for o in typed(bank,g+32,48,0x80802535)]
        moves=[]
        for o in typed(bank,g+48,72,0x80802527):
            samples=[dict(**entry(q,24,56),source_index=u32(bank,q+4),timing_fields_raw=list(struct.unpack_from('<2f',bank,q+8))) for q in typed(bank,o+40,56,0x8080252A)]
            moves.append(dict(offset=o,flags_raw=list(struct.unpack_from('<2I',bank,o+32)),loader_direction_fields_raw=list(struct.unpack_from('<3f',bank,o+56)),samples=samples,direction_and_speed_unassigned=True))
        selected.append(dict(group_index=index,offset=g,standing=standing,turn_candidates=turns,motion_sets=moves))
    (out/'clip_tags.txt').write_text('\n'.join(sorted(tags))+'\n',encoding='ascii')
    save(out/'reference_index.json',dict(status='current_actor_owned_ground_base_references',source_version=receipts['80C2FFB0']['source_version'],
        tool=ref(__file__),source_lock=ref(EV/'source_lock_extended.json'),core_extraction_log=ref(core_logs[0]),inputs=inputs,
        ownership=dict(entity='80C304B0',component='80C2FFB0',payload_offset=origin,bank_field_offset=origin+0xCC,bank='80C2FF9D',selector_field_offset=origin+0xD0,selector='80C2FF9E'),
        requested_weapon_contexts=a.weapons,core_extraction_reused=bool(a.core_dir),
        bank_total_groups=len(groups),profile_context_probes=contexts,groups=selected,requested_clip_tags=sorted(tags),
        interpreted_static_selector=True,actual_native_runtime_inputs_verified=False,source_direction_or_speed_inferred=False))
    print(json.dumps(dict(contexts=len(contexts),groups=len(selected),requested_clips=len(tags),tags=str(out/'clip_tags.txt'))))


if __name__=='__main__':main()
