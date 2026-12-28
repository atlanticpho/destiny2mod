"""Trace one current Thunderclap authored action work through its real source lookup.

Executes only two original, source-only search functions with an explicit ABI;
no actor/cache/RNG model, native game, pose solver or MOD integration is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import sqlite3
import struct
import sys
from pathlib import Path

sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
import numpy as np
import unicorn
from unicorn import x86_const as ux
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex
from trace_action_graph import typed
from trace_player import resource, pointer
from current_control_codec import parse_clip, evaluate_clip

EV='art/abilities/d2_skills_245048_20261010/'
IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
PINS={
    IMAGE:'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    'build/current-thunderclap-sequence-20261011/run1/thunderclap_sequence_contract.json':'bd3b82e948bf35c27623401c91f631e57aa85d03c3ee73b1e47741c531e2d7c8',
    EV+'raw/80C2FF9C.bin':'671bddcea89011adbcf2052f14391bc371847f495ad867535a46f62d2e484651',
    EV+'raw/80C2FF98.bin':'4fc64c6bc3401d2f64e639010c2d2ca0d8b2e7835e41c5095cc325f02fe0ae45',
    EV+'raw/80A8ABF6.bin':'98d431e05eed51e194ee3ec36efdd84fac42aff0c825c49d19681f24c98441c0',
    EV+'source_lock_extended.json':'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
}


def sha(b):return hashlib.sha256(b).hexdigest()


def need(v,m):
    if not v:raise ValueError(m)


def record(p):
    p=_project_path(Path(p));return dict(path=str(p.resolve()),bytes=p.stat().st_size,sha256=sha(p.read_bytes()))


def run_search(n,b,key):
    source=0x300000000;keyptr=0x310000000;stack=0x400000000;sp=stack+0x18000;stop=0x500000000;unmapped_context=0x600000000
    uc=unicorn.Uc(unicorn.UC_ARCH_X86,unicorn.UC_MODE_64)
    uc.mem_map(BASE,(len(n.image)+4095)&~4095);uc.mem_write(BASE,n.image);uc.mem_protect(BASE,(len(n.image)+4095)&~4095,unicorn.UC_PROT_READ|unicorn.UC_PROT_EXEC)
    uc.mem_map(source,(len(b)+4095)&~4095);uc.mem_write(source,b);uc.mem_protect(source,(len(b)+4095)&~4095,unicorn.UC_PROT_READ)
    uc.mem_map(keyptr,4096);uc.mem_write(keyptr,struct.pack('<I',key));uc.mem_protect(keyptr,4096,unicorn.UC_PROT_READ)
    uc.mem_map(stack,0x20000);uc.mem_write(sp,struct.pack('<Q',stop))
    for reg,val in ((ux.UC_X86_REG_RSP,sp),(ux.UC_X86_REG_RCX,source),(ux.UC_X86_REG_RDX,keyptr),(ux.UC_X86_REG_R8,unmapped_context),(ux.UC_X86_REG_R9,0)):
        uc.reg_write(reg,val)
    trace=[];reads=[];calls=[];rejected=[]
    def code(vm,at,size,_):
        r=at-BASE
        need(0x3DA590<=r<0x3DA711 or 0x16EA2C0<=r<0x16EA36F,'Execution escaped the two original owned functions')
        i=next(n.md.disasm(n.image[r:r+15],at));need(i.size==size,'Instruction boundary mismatch')
        if i.mnemonic=='call':
            if r==0x3DA6E7 and i.op_str=='0x1416ea2c0':
                q=vm.reg_read(ux.UC_X86_REG_RCX)-source
                need(q==157376 and struct.unpack_from('<I',b,q)[0]==1,'Reject unverified selector input or weighted RNG path')
                calls.append(dict(rva=f'{r:08X}',target='016EA2C0',source_offset=q,raw_hex=i.bytes.hex()))
            else:
                rejected.append(dict(rva=f'{r:08X}',instruction=i.mnemonic+' '+i.op_str))
                raise ValueError('Unknown callback/RNG rejected')
        trace.append(dict(rva=f'{r:08X}',raw_hex=i.bytes.hex(),instruction=i.mnemonic+' '+i.op_str))
    def read(vm,access,at,size,value,_):
        if source<=at and at+size<=source+len(b):reads.append(dict(kind='unchanged_source',offset=at-source,bytes=size))
        elif keyptr<=at and at+size<=keyptr+4:reads.append(dict(kind='explicit_key',offset=at-keyptr,bytes=size))
        elif stack<=at and at+size<=stack+0x20000:pass
        else:raise ValueError(f'Unknown input read rejected: {at:X}/{size}')
    uc.hook_add(unicorn.UC_HOOK_CODE,code);uc.hook_add(unicorn.UC_HOOK_MEM_READ,read)
    uc.emu_start(BASE+0x3DA590,stop,count=10000)
    need(uc.reg_read(ux.UC_X86_REG_RIP)==stop,'Did not reach true return')
    need(bytes(uc.mem_read(source,len(b)))==b,'Source changed')
    return dict(key=f'{key:08X}',return_eax=uc.reg_read(ux.UC_X86_REG_RAX)&0xFFFFFFFF,
        instruction_count=len(trace),trace=trace,source_reads=reads,executed_direct_calls=calls,rejected_calls=rejected,
        ABI=dict(RCX='unchanged80C2FF9C raw source',RDX='separate4B source key',R8='unmapped unresolved context sentinel, never read',R9='explicit omitted optional output pointer(0)'),
        original_source_modified=False,actor_or_cache_constructed=False,RNG_executed=False,actual_runtime_lookup_observed=False)


def run(out):
    need(not out.exists(),'Refuse existing output directory')
    data={p:(_project_path(ROOT/p)).read_bytes() for p in PINS}
    for p,h in PINS.items():need(sha(data[p])==h,'Pinned input changed: '+p)
    contract=json.loads(data['build/current-thunderclap-sequence-20261011/run1/thunderclap_sequence_contract.json'])
    work,=[r for r in contract['action_works'] if r['index']==6]
    need((work['schema'],work['node_offset'],work['action_key'],work['source_bytes_28_29_2A_2B'])==('8080334B',18824,'607690F8',[0,0,1,0]),'Actual action work changed')
    n=CurrentNativeIndex(_project_path(ROOT/IMAGE),PINS[IMAGE]);s=CurrentSchemaIndex(n)
    lookup=data[EV+'raw/80C2FF9C.bin'];bank=data[EV+'raw/80C2FF98.bin'];raw=data[EV+'raw/80A8ABF6.bin']
    keys=typed(lookup,8,8,0x808025DB);definitions=typed(lookup,24,16,0x808025DC)
    hit,=[p for p in keys if struct.unpack_from('<I',lookup,p)[0]==0x607690F8]
    idx=struct.unpack_from('<I',lookup,hit+4)[0];dp=definitions[idx]
    need((hit,idx,dp)==(2960,424,14496),'Actual source key/definition differs')
    typ,target=resource(lookup,dp+8)
    need((struct.unpack_from('<I',lookup,dp)[0],typ,target)==(1,0x808025E1,157376),'Actual source choice type differs')
    choices=typed(lookup,target,8,0x808025E6)
    need(len(choices)==1,'Actual single-choice count changed')
    cp=choices[0];row,weight=struct.unpack_from('<If',lookup,cp)
    need((cp,row,weight)==(157424,1928,1.),'Actual direct choice row changed')
    bankrows=typed(bank,0x58,48,0x80808BDE);bp=bankrows[row]
    handles=typed(bank,8,16,0x80808BDF);handle=struct.unpack_from('<I',bank,bp+40)[0]
    need((bp,handle)==(127760,1644) and bank[bp+24:bp+40]==bank[handles[handle]:handles[handle]+16],'Actual bank-row/handle differs')
    h64=struct.unpack_from('<Q',bank,bp+32)[0]
    need(h64==0x6CFB160D36E10000,'Actual Hash64 differs')
    index=_project_path(ROOT/(EV+'package_index.sqlite3'));index_receipt=record(index)
    with sqlite3.connect('file:'+index.as_posix()+'?mode=ro',uri=True) as db:
        db.row_factory=sqlite3.Row
        maps=[dict(r) for r in db.execute('select * from hash64 where hash64=?',(f'{h64:016X}',))]
        entry,=[dict(r) for r in db.execute('select * from entries where hash=?',(0x80A8ABF6,))]
    need(len(maps)==1 and (maps[0]['hash32'],maps[0]['class'],maps[0]['record_offset'])==(0x80A8ABF6,0x80808BE0,66432),'Current Hash64 target differs')
    lock=json.loads(data[EV+'source_lock_extended.json']);pkg=_project_path(Path(maps[0]['package']));pkgl,=[r for r in lock['package_files'] if r['path']==str(pkg)]
    need(pkg.stat().st_size==pkgl['bytes'],'Package size changed')
    with pkg.open('rb') as f:
        hdr=f.read(0x130);need(sha(hdr)==pkgl['header_sha256'],'Package header changed')
        count,off=struct.unpack_from('<II',hdr,0xB8);f.seek(off);table=f.read(0x60)
        start=off+16+struct.unpack_from('<q',table,16)[0]+16
        ro=maps[0]['record_offset'];need(start<=ro and ro+16<=start+count*16 and (ro-start)%16==0,'Physical Hash64 row outside table')
        f.seek(ro);physical=f.read(16)
    need(struct.unpack('<QII',physical)==(h64,0x80A8ABF6,0x80808BE0),'Physical package Hash64 row changed')
    extraction=_project_path(ROOT/(EV+'raw/extraction_20261010T043211187.json'))
    er,=[r for r in json.loads(extraction.read_text('utf-8-sig')) if r.get('hash')=='80A8ABF6']
    need(er['status']=='extracted' and er['sha256']==PINS[EV+'raw/80A8ABF6.bin'] and er['source_version']==lock['exe_version'],'Original raw extraction receipt differs')
    original_positive=run_search(n,lookup,0x607690F8)
    original_missing_key=run_search(n,lookup,0x13D833A4)
    need(original_positive['return_eax']==1928 and len(original_positive['executed_direct_calls'])==1,'Original single-choice result differs')
    need(original_missing_key['return_eax']==0xFFFFFFFF and not original_missing_key['executed_direct_calls'],'Original missing key negative differs')
    clip=parse_clip(raw);need((clip['frames'],clip['model_nodes'],clip['channel_span'])==(24,72,72),'Current control dimensions differ')
    rigpath=_project_path(ROOT/(EV+'raw/80C3AC72.bin'));rig=rigpath.read_bytes();rp=resource(rig,24)[1]
    def groups(b,head):return [dict(offset=p,raw8_hex=b[p:p+8].hex()) for p in typed(b,head,8,0x80808C5F)]
    cg,rg=groups(raw,0x170),groups(rig,rp+0xA8)
    need([r['raw8_hex'] for r in cg]==[r['raw8_hex'] for r in rg],'Current ordered source groups differ from player rig')
    times=np.array([0.,.5,23.],dtype='<f4');values=[];masks=[];samples=[]
    for time in times:
        v,m=evaluate_clip(clip,float(time));values.append(v);masks.append(m)
        samples.append(dict(source_frame_time=float(time),presence_SRT=m.sum(axis=1).tolist(),absent_indices_SRT=[np.flatnonzero(~a).tolist() for a in m],control_values_sha256=sha(v.astype('<f4').tobytes())))
    need(all(m.all() for m in masks),'Do not fill absent channels')
    events=[];event_schemas={}
    for i,p in enumerate(typed(raw,0x160,8,0x80808C08)):
        q=pointer(raw,p);tag=f'{struct.unpack_from("<I",raw,q-4)[0]:08X}';z=s.schema(tag);event_schemas[tag]=z
        size=z['declared_value_size'];frame,category=struct.unpack_from('<hH',raw,q)
        ev=dict(index=i,pointer_offset=p,object_offset=q,schema=tag,declared_size=size,source_frame_index=frame,raw_category=category,raw_class_and_value_hex=raw[q-4:q+size].hex())
        if tag=='80808C1A':ev['raw_marker']=struct.unpack_from('<H',raw,q+4)[0]
        events.append(ev)
    need([(r['schema'],r['source_frame_index']) for r in events]==[('80808C1A',0),('80808C12',0)] and events[0]['raw_marker']==13,'Actual two source events differ')
    out.mkdir(parents=True);npz=out/'80A8ABF6.primary_controls.npz'
    np.savez(npz,source_frame_times=times,primary_controls_xyzw_xyzs=np.stack(values),primary_presence_scale_rotation_translation=np.stack(masks))
    copied=out/'raw/80A8ABF6.bin';copied.parent.mkdir();copied.write_bytes(raw)
    functions=[]
    for f in (0x3DA590,0x16EA2C0):
        p=out/f'{f:08X}.asm';parts=n.dump(f,p)
        functions.append(dict(path=str(p.resolve()),sha256=sha(p.read_bytes()),parts=[dict(start=f'{a:08X}',end=f'{z:08X}',raw_hex=n.image[a:z].hex()) for a,z,_ in parts]))
    imports=[record(_project_path(Path(sys.modules[m].__file__))) for m in ('divinity_current_native_index','current_native_schema_index','trace_action_graph','trace_player','current_control_codec','current_codec_primitives')]
    report=dict(status='current_Thunderclap_work6_conditional_action_to_single_current_clip_contract',tool=record(__file__),
        pinned_inputs={p:dict(sha256=PINS[p],bytes=len(data[p])) for p in PINS},import_inputs=imports,
        source=dict(class_name='titan',element='arc',skill='Thunderclap',item=2708585279,selector=79,item_key='7EEBD423',wrapper='80C30FFA',component='80C39361',work=6,node_type='8080334B',node_offset=18824,action_key='607690F8',branch_bytes_28_29_2A_2B=[0,0,1,0]),
        lookup=dict(hash='80C2FF9C',key_row_offset=hit,key_raw8_hex=lookup[hit:hit+8].hex(),definition_index=idx,definition_offset=dp,definition_raw16_hex=lookup[dp:dp+16].hex(),
            variant_word=1,payload_type='808025E1',payload_offset=target,payload_raw32_hex=lookup[target:target+32].hex(),
            single_choice_offset=cp,single_choice_raw8_hex=lookup[cp:cp+8].hex(),bank_row=row,weight=weight,bank_offset=bp,bank_raw48_hex=bank[bp:bp+48].hex(),handle_index=handle,handle_raw16_hex=bank[handles[handle]:handles[handle]+16].hex()),
        original_source_only_execution=dict(positive=original_positive,missing_lookup_key_negative=original_missing_key,
            interpretation='Original source-only3DA590→16EA2C0 returns1928. This supplies an explicit source key; it does not execute upstream actor/group activation or runtime interface selection. The negative key is absent in this FF9C table, not proof that work26 has no separate animation lookup.'),
        derivative_index=index_receipt,hash64_record=maps[0],entry_metadata=entry,physical_hash64_record_raw16_hex=physical.hex(),
        package=dict(path=str(pkg),bytes=pkg.stat().st_size,header_sha256=sha(hdr),version=lock['exe_version'],physical_hash64_record_verified=True),
        extraction_receipt=dict(input=record(extraction),record=er),raw_copy=record(copied),
        clip=dict(hash32='80A8ABF6',hash64=f'{h64:016X}',frames=24,model_nodes=72,channel_span=72,mode_raw=clip['mode_raw'],view=None,phase=None,source_frame_times=times.tolist(),duration_seconds=None),
        controls=dict(codecs=[dict(pointer_offset=c['pointer_offset'],version=c['version'],counts_SRT=c['counts']) for c in clip['codecs']],
            ordered_group_records=cg,rig_source=record(rigpath),rig_ordered_group_records=rg,ordered_groups_match=True,samples=samples,npz=record(npz),
            all_primary_channels_present=True,absence_filled=False,rig_pose_composition_executed=False),
        events=events,current_event_schemas=event_schemas,
        confirmed=dict(conditional_authored_action_request_edge=True,source_lookup_original_single_choice_return=True,current_clip_hash64_package_identity=True,
            primary_controls_extracted=True,full_primary_presence=True,current_player_rig_ordered_groups_match=True,
            source_event_objects_extracted=True,release_event_bound=False,actual_group_selection=False,actual_named_skill_activation=False,
            source_FP_TP_verified=False,time_unit_verified=False,pose_solver_executed=False,converted=False,MOD_integrated=False,in_game_verified=False),
        remaining=['The actual activation of work6 depends on authored group gates, actor/representation and materialized runtime workstate; these were not executed.',
            'Events are raw marker0D and typed8C12 at source frame0. They are not named release, damage, sound or phase; marker1 and marker13(hex) are absent.',
            '72/72/72 controls and ordered-rig equality allow conditional primary pose work; complete original composition/root/correction/FP-TP ownership remains separate.',
            'No MOD, user model, shared index, existing frozen output, game or actor/cache model was modified.'])
    p=out/'thunderclap_action_clip_contract.json';p.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=str(p.resolve()),sha256=sha(p.read_bytes()),return_bank_row=1928,clip='80A8ABF6',frames=24,primary_SRT=[72,72,72],events=2)))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',required=True,type=Path)
    run(p.parse_args().out.resolve())
