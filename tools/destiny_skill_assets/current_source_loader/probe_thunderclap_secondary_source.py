"""Prove the current work26 branch and retain its two unbound clip candidates.

Original source-only searches are executed against each actual lookup. The
protected actor/controller resolver is deliberately not fabricated or executed.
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

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
import numpy as np
import unicorn
from unicorn import x86_const as ux
from divinity_current_native_index import CurrentNativeIndex, BASE
from trace_action_graph import typed
from trace_player import resource, pointer
from current_control_codec import parse_clip, evaluate_clip

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
WORK = _project_path(ROOT/'build/current-thunderclap-secondary-action-20261011')
IMAGE = _project_path(ROOT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')


def sha(p):
    return hashlib.sha256(_project_path(Path(p)).read_bytes()).hexdigest()


def ref(p):
    p = _project_path(Path(p)).resolve()
    return dict(path=str(p), bytes=p.stat().st_size, sha256=sha(p))


def load(p):
    return json.loads(_project_path(Path(p)).read_text('utf-8-sig'))


def need(v, message):
    if not v:
        raise ValueError(message)


def original_source_search(n, b, selected_offset, poison):
    src, key, stack, stop = 0x300000000, 0x310000000, 0x400000000, 0x500000000
    sp = stack+0x18000
    u = unicorn.Uc(unicorn.UC_ARCH_X86, unicorn.UC_MODE_64)
    u.mem_map(BASE, (len(n.image)+4095)&~4095)
    u.mem_write(BASE, n.image)
    u.mem_protect(BASE, (len(n.image)+4095)&~4095, unicorn.UC_PROT_READ|unicorn.UC_PROT_EXEC)
    u.mem_map(src, (len(b)+4095)&~4095)
    u.mem_write(src, b)
    u.mem_protect(src, (len(b)+4095)&~4095, unicorn.UC_PROT_READ)
    u.mem_map(key, 4096)
    u.mem_write(key, struct.pack('<I', 0x13D833A4))
    u.mem_protect(key, 4096, unicorn.UC_PROT_READ)
    u.mem_map(stack, 0x20000)
    u.mem_write(stack, bytes([poison])*0x20000)
    u.mem_write(sp, struct.pack('<Q', stop))
    for reg, value in ((ux.UC_X86_REG_RSP,sp), (ux.UC_X86_REG_RCX,src), (ux.UC_X86_REG_RDX,key),
                       (ux.UC_X86_REG_R8,0x600000000), (ux.UC_X86_REG_R9,0)):
        u.reg_write(reg, value)
    trace, reads, calls = [], [], []
    def oncode(vm, at, size, _):
        r = at-BASE
        need(0x3DA590 <= r < 0x3DA711 or 0x16EA2C0 <= r < 0x16EA36F, 'Escaped original source-only search functions')
        ins = next(n.md.disasm(n.image[r:r+15], at))
        need(ins.size == size, 'Invalid original instruction boundary')
        if ins.mnemonic == 'call':
            need(r == 0x3DA6E7 and ins.op_str == '0x1416ea2c0', 'Unverified call/RNG rejected')
            q = vm.reg_read(ux.UC_X86_REG_RCX)-src
            need(q == selected_offset and struct.unpack_from('<I', b, q)[0] == 1, 'Only actual single-choice path admitted')
            calls.append(dict(rva=f'{r:08X}', target='016EA2C0', source_offset=q))
        trace.append(dict(rva=f'{r:08X}', raw_hex=ins.bytes.hex(), instruction=ins.mnemonic+' '+ins.op_str))
    def onread(vm, access, at, size, value, _):
        if src <= at and at+size <= src+len(b):
            reads.append(dict(kind='unchanged_source', offset=at-src, bytes=size))
        elif key <= at and at+size <= key+4:
            reads.append(dict(kind='explicit_actual_key', offset=at-key, bytes=size))
        elif stack <= at and at+size <= stack+0x20000:
            pass
        else:
            raise ValueError(f'Unresolved input read rejected: {at:X}/{size}')
    u.hook_add(unicorn.UC_HOOK_CODE, oncode)
    u.hook_add(unicorn.UC_HOOK_MEM_READ, onread)
    u.emu_start(BASE+0x3DA590, stop, count=10000)
    need(u.reg_read(ux.UC_X86_REG_RIP) == stop, 'Original return not reached')
    need(bytes(u.mem_read(src,len(b))) == b and len(calls) == 1, 'Source modified or single-choice path changed')
    return dict(stack_poison=f'{poison:02X}', original_return_eax=u.reg_read(ux.UC_X86_REG_RAX)&0xFFFFFFFF,
                instructions=trace, source_reads=reads, direct_calls=calls, actor_cache_or_active_state_constructed=False,
                ABI=dict(RCX='unchanged current2612 lookup source',RDX='actual source work26 key13D833A4',
                         R8='unmapped unresolved context, never read',R9='explicit omitted optional output pointer(0)'))


def run(out):
    need(not out.exists(), 'Refuse existing output')
    scanpath=WORK/'action_lookup_scan_run1/current_action_lookup_scan_contract.json'
    need(sha(scanpath)=='76b2ffc895f3e98226e6f0e8ae82c11003cdb9cbe6767acf0f42cc26ddf11be5', 'Changed bounded scan')
    scan=load(scanpath)
    n=CurrentNativeIndex(IMAGE,'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064')
    out.mkdir(parents=True)
    functions=[]
    starts=(0xCCE410,0x3EFF30,0x3EF780,0x3EF2E0,0xD7EEB0,0xD724B0,0xD80510,0xB26C0,0x3DA590,0x16EA2C0)
    decoded={}
    for start in starts:
        p=out/f'{start:08X}.asm'
        parts=n.dump(start,p)
        body=[]
        for a,z,_ in parts:
            body.extend(n.md.disasm(n.image[a:z],BASE+a))
        decoded.update({i.address-BASE:i for i in body})
        functions.append(dict(asm=ref(p), owned_parts=[dict(start=f'{a:08X}',end=f'{z:08X}',raw_hex=n.image[a:z].hex()) for a,z,_ in parts]))
    assertions={0xCCE502:('cmp','byte ptr [rbx + 0x28], r15b'),0xCCE581:('cmp','byte ptr [rbx + 0x29], r15b'),
                0xCCE587:('call','0x1403eff30'),0xCCE5B4:('call','0x1403ef780'),
                0xD7EEC6:('call','0x140d724b0'),0xD724BF:('cmp','dword ptr [rcx + 0x20], -1'),
                0xD72508:('mov','r8d, dword ptr [rbx + 0x20]'),0xD8051D:('mov','r8d, dword ptr [rcx + 0x110]'),
                0xD80555:('call','0x1400b3250')}
    sites=[]
    for at,expected in assertions.items():
        i=decoded[at]
        need((i.mnemonic,i.op_str)==expected,'Current branch instruction mismatch')
        sites.append(dict(rva=f'{at:08X}',raw_hex=i.bytes.hex(),instruction=i.mnemonic+' '+i.op_str))
    # Candidate discovery used metadata adjacency only; ownership below comes
    # from actual25F8 payload references, not physical proximity.
    controller_log=next((WORK/'nearby_controller_raw').glob('extraction_*.json'))
    pool_log=next((WORK/'candidate_pool_raw').glob('extraction_*.json'))
    clip_log=next((WORK/'candidate_clip_raw').glob('extraction_*.json'))
    cr={r['hash']:r for r in load(controller_log)}
    pr={r['hash']:r for r in load(pool_log)}
    ar={r['hash']:r for r in load(clip_log)}
    records={}
    for folder, table, expected in (('nearby_controller_raw',cr,'80809B06'),('candidate_pool_raw',pr,'8080289F'),('candidate_clip_raw',ar,'80808BE0')):
        for tag,r in table.items():
            p=WORK/folder/(tag+'.bin');b=p.read_bytes()
            need(r['status']=='extracted' and r['class']==expected and len(b)==r['bytes'] and sha(p)==r['sha256'], 'Changed actual candidate raw')
            need(r['source_version']==scan['source_version'] and struct.unpack_from('<Q',b)[0]==len(b),'Wrong candidate version/header')
            records[tag]=(b,ref(p),r)
    candidate_keys={r['hash']:r for r in scan['candidate_key_hits'] if r['key']=='13D833A4'}
    controllers=[]
    for tag,r in cr.items():
        b,rr,receipt=records[tag];res=resource(b,24)
        if res is None or res[0]!=0x808025F8:
            continue
        q=res[1];pool=f'{struct.unpack_from("<I",b,q+0xA8)[0]:08X}';lookup=f'{struct.unpack_from("<I",b,q+0xB4)[0]:08X}'
        if lookup not in candidate_keys:
            continue
        need(pool in pr,'Candidate pool not extracted')
        hit=candidate_keys[lookup]
        choices=hit['choices'];need(len(choices)==1,'Candidate no longer single-choice')
        choice=choices[0]
        p=_project_path(Path(hit['raw_file']['path']));lookupbytes=p.read_bytes()
        need(sha(p)==hit['raw_file']['sha256'],'Changed typed lookup')
        executions=[original_source_search(n,lookupbytes,hit['payload_offset'],poison) for poison in (0xA5,0x5A)]
        need(all(x['original_return_eax']==choice['bank_row'] for x in executions),'Original source search disagrees with actual choice')
        pb,pref,preceipt=records[pool];descriptors=typed(pb,0x58,48,0x80808BDE);handles=typed(pb,8,16,0x80808BDF)
        dp=descriptors[choice['bank_row']];hi=struct.unpack_from('<I',pb,dp+40)[0]
        need(hi<len(handles) and pb[dp+24:dp+40]==pb[handles[hi]:handles[hi]+16],'Pool descriptor/handle equality failed')
        h64=f'{struct.unpack_from("<Q",pb,dp+32)[0]:016X}'
        with sqlite3.connect('file:'+(EV/'package_index.sqlite3').as_posix()+'?mode=ro',uri=True) as db:
            db.row_factory=sqlite3.Row
            mapping,=[dict(x) for x in db.execute('select * from hash64 where hash64=?',(h64,))]
        target=f"{mapping['hash32']:08X}"
        need(target in ar and mapping['class']==0x80808BE0,'Candidate clip target differs')
        # Verify the actual current physical Hash64 row as well as derivative SQLite.
        with _project_path(Path(mapping['package'])).open('rb') as f:
            f.seek(mapping['record_offset']);physical=f.read(16)
        need(struct.unpack('<QII',physical)==(int(h64,16),mapping['hash32'],mapping['class']),'Physical package Hash64 row differs')
        controllers.append(dict(controller=tag,controller_raw=rr,typed_source_payload='808025F8',payload_offset=q,
                                pool_field_offset=q+0xA8,lookup_field_offset=q+0xB4,pool=pool,lookup=lookup,
                                lookup_raw=hit['raw_file'],single_choice=choice,original_source_only_searches=executions,
                                pool_raw=pref,pool_descriptor_offset=dp,pool_descriptor_raw48_hex=pb[dp:dp+48].hex(),
                                pool_handle_index=hi,hash64=h64,current_package_hash64=mapping,physical_hash64_raw16_hex=physical.hex(),
                                clip=target,actual_secondary_host_or_controller_bound=False))
    need(len(controllers)==19,'Changed typed candidate-controller set')
    clips=[]
    arrays={}
    for tag,r in ar.items():
        b,rr,receipt=records[tag];c=parse_clip(b)
        need(c['frames']==2 and c['model_nodes']==c['channel_span'] and c['model_nodes'] in (76,97),'Changed source clip dimensions')
        times=np.array([0.,1.],dtype='<f4');vs=[];ms=[]
        for time in times:
            v,m=evaluate_clip(c,float(time));vs.append(v);ms.append(m)
        events=typed(b,0x160,8,0x80808C08)
        need(not events and all(m.all() for m in ms),'Changed candidate events/presence')
        arrays[tag+'_primary_controls']=np.stack(vs);arrays[tag+'_primary_presence']=np.stack(ms)
        clips.append(dict(hash=tag,raw=rr,frames=c['frames'],model_nodes=c['model_nodes'],channel_span=c['channel_span'],mode_raw=c['mode_raw'],
                          codec_counts_SRT=[x['counts'] for x in c['codecs']],source_frame_times=times.tolist(),
                          source_ordered_groups=[b[p:p+8].hex() for p in typed(b,0x170,8,0x80808C5F)],event_count=0,
                          raw_controls_frame0_equals_frame1=vs[0].tobytes()==vs[1].tobytes(),
                          max_raw_control_difference=float(np.max(np.abs(vs[1]-vs[0]))),original_rig_or_pose_composition_bound=False,
                          view=None,phase=None,release_event_bound=False,duration_seconds=None))
    npz=out/'unbound_secondary_candidate_controls.npz';np.savez(npz,**arrays)
    report=dict(status='PASS_static_current_secondary_branch_and_unbound_candidates',tool=ref(__file__),image=ref(IMAGE),
                source_version=scan['source_version'],bounded_key_scan=ref(scanpath),
                extraction_receipts=[ref(x) for x in (controller_log,pool_log,clip_log)],
                inputs=[ref(WORK/'nearby_controller_candidates.json'),ref(WORK/'nearby_controller_candidates.txt'),ref(EV/'source_lock_extended.json')],
                imports=[ref(_project_path(Path(sys.modules[m].__file__))) for m in ('divinity_current_native_index','trace_player','trace_action_graph','current_control_codec','current_codec_primitives')],
                actual_source_work=scan['actual_work'],owned_functions=functions,asserted_original_instructions=sites,
                static_branch=['Actualwork26 source334B+28=1/+29=0 entersCCE410→3EFF30/3EF780.',
                               '3EF2E0 resolves actorrepresentation+2C→6F2BB0/+60 and a protected3342268 pool. This resolver was not executed.',
                               '3EFF30→D7EEB0(host+250)→D724B0 uses substate+20 controller and parentroot+2C actor→B26C0.',
                               '3EF780→D80510 fallback uses host+110 controller and host+2C actor→B26C0→B31F0→B3250.',
                               'Nineteen actual25F8 candidate sources point to matching2612 lookups and289F pools; actual live host ownership is still missing.'],
                typed_candidate_controllers=controllers,unbound_candidate_clips=clips,candidate_control_artifact=ref(npz),
                counts=dict(candidate_controllers=19,distinct_candidate_clips=2,source_only_original_searches=38,
                            actual_secondary_clip_bindings=0,complete_skill_samples=0),
                confirmed=dict(source_work26_branch=True,typed_candidate_lookup_pool_links=True,physical_Hash64_rows_verified=True,
                               original_source_only_single_choice_results=True,candidate_raw_controls_decoded=True,
                               actual_named_skill_activation=False,actual_secondary_actor_controller_or_rig=False,FP_TP=False,
                               release=False,converted=False,MOD_integrated=False,in_game_verified=False),
                boundaries=['Key matching and metadata adjacency were candidate discovery, not binding evidence.',
                            'Candidate289F/25F8 links and physical Hash64 rows are now verified from current source bytes.',
                            'Two-frame clips have no8C08 source events; do not invent a distinct release phase or damage time.',
                            'Five unreadable2612 files remain unresolved; full inventory decode is not claimed.',
                            'No protected global, fake actor/controller/cache or original full graph was executed.',
                            'No user model, MOD code, runtime animation or four-element acceptance state changed.'])
    p=out/'thunderclap_secondary_source_contract.json';p.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=str(p),sha256=sha(p),counts=report['counts'],clips=clips)))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',required=True,type=Path)
    run(p.parse_args().out.resolve())
