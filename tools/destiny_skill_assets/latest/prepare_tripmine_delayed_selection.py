"""Recheck only Tripmine's actual terminal and delayed-recipient source edges.

This source contract does not manufacture the orange origin explosion visible
in the supplied reference. It keeps the selected byte/reader facts separate
from the still-unresolved native surface and local-message recipients.
"""
import argparse, hashlib, json, sqlite3, struct, sys
from pathlib import Path

import prepare_tripmine_continuation as t
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex
from audit_solar_collision_sources import typed_array
from trace_player import resource
import audit_solar_a752_feedback_curves as curves

sys.dont_write_bytecode=True
OUT=t.SOURCE/'delayed_visible_20261018_run1'
SOURCES={
    '80C2E130':t.FLIGHT/'80C2E130.bin',
    '80C37222':OUT/'direct/raw/80C37222.bin',
    '80C2E137':t.SOURCE/'damage_run1/direct/raw/80C2E137.bin',
    '80C3A44C':Path('E:/A2/solar_grenade_a752_audio_more_20261013_run1/raw/80C3A44C.bin'),
    '80C3A71D':Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run6/raw/80C3A71D.bin'),
    '80C38F73':t.SOURCE/'contact_components/raw/80C38F73.bin',
    '80C3BA57':t.SOURCE/'damage_run1/direct/raw/80C3BA57.bin',
    '80C3BA55':t.SOURCE/'damage_run1/visual_components/raw/80C3BA55.bin',
    '80C44B6E':t.SOURCE/'inputs/raw/80C44B6E.bin',
}


def pin(path):
    path=Path(path).resolve();b=path.read_bytes()
    return dict(path=str(path),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())


def export():
    n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
    db=sqlite3.connect((t.base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    controller=SOURCES['80C2E130'].read_bytes()
    assert resource(controller,24)==(0x80802AA1,0x10E0)
    fallback=0x10E0+0x1D0
    assert struct.unpack_from('<IIQ',controller,fallback)==(0x80C37222,1,0)
    actions=[]
    # These four source blocks are checked by their actual typed headers.
    # Their presence does not assert that every selector runs in one cast.
    for g in (0x1BE0,0x1C40,0x1CA0,0x1D00):
        assert struct.unpack_from('<I',controller,g+4)[0]==0x808029CB
        group=typed_array(controller,g+0x50,s)
        assert group['element_schema']=='808029CF' and group['element_declared_size']==552
        for a in group['rows']:
            at=a['offset'];ends=typed_array(controller,at+0x218,s)
            assert ends['element_schema']=='808029FC' and ends['element_declared_size']==16
            for row in ends['rows']:
                p=row['offset']
                if controller[p+8]!=9:continue
                cls,v=resource(controller,p)
                assert cls==0x808029F8
                assert struct.unpack_from('<IIQ',controller,v+8)==(0xFFFFFFFF,1,0)
                actions.append(dict(group=g,group_selector=f'{struct.unpack_from("<I",controller,g+16)[0]:08X}',
                    action=at,terminal_record=p,terminal_payload=v,
                    terminal_original16=controller[p:p+16].hex(),
                    override_original16=controller[v+8:v+24].hex(),override_absent=True))
    assert len(actions)==10
    feedback=[]
    for component,expected in [('80C37222','80C3A44C'),('80C2E137','80C3A71D')]:
        b=SOURCES[component].read_bytes();assert resource(b,24)==(0x80803F70,224)
        rows=t.base.array(b,224+0xC0+32,24);assert len(rows)==1
        h64=struct.unpack_from('<Q',b,rows[0]+16)[0]
        resolved=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',))))
        assert resolved==[(int(expected,16),0x808031DE)]
        fb=SOURCES[expected].read_bytes();declared=[]
        for at in curves.typed(fb,8,36,0x80803005):
            declared.append(dict(offset=at,original36=fb[at:at+36].hex(),mode=fb[at],flags=fb[at+1],
                selected_slots={str(o):f'{struct.unpack_from("<I",fb,at+o)[0]:08X}'for o in (4,8,12,16,20)}))
        feedback.append(dict(component=component,feedback=expected,feedback_hash64=f'{h64:016X}',
            feedback_row=rows[0],source_3F71_original16=b[224+0x110:224+0x120].hex(),
            rows=declared,consumer='848F90 ->16EB590 ->E88E70 ->1919FF0 ->191B090',
            recipient_boundary='31DE feedback is dispatched to accepted feedback recipients; no unconditional origin world effect is implied.'))
    cpu=t.base.decoder.decode(SOURCES['80C44B6E'].read_bytes())
    warning_reads=[]
    from prepare_tripmine_burst_selection import named_channels
    for stage_no,stage in enumerate(cpu['stages']):
        for row in stage:
            if named_channels(row):warning_reads.append(dict(stage=stage_no,**row))
    assert set(named_channels(cpu))=={'31786B3A','C4173DA8','DC44E70B','E729F6E8'}
    proof=[]
    for at,want in {
        0xBD3A0A:'mov r12d, dword ptr [rcx + 8]',
        0xBD3A40:'mov r12d, dword ptr [rdi + r13 + 0x1d0]',
        0xBD3A51:'mov rcx, qword ptr [rdi + r13 + 0x1d8]',
        0x84B262:'call 0x1416eb590',
        0x1848723:'mov ecx, dword ptr [rax + 0x78]',
        0x184879D:'mov dword ptr [rax], ecx',
        0x18487EE:'call 0x14144d900',
    }.items():
        ins=next(n.md.disasm(n.image[at:at+15],BASE+at,count=1))
        assert ins.mnemonic+' '+ins.op_str==want
        proof.append(dict(rva=f'{at:08X}',instruction=want,bytes=ins.bytes.hex()))
    return dict(schema=1,inventory_hash=t.ITEM,native_image_sha256=n.sha256,
        sources={k:pin(v)for k,v in SOURCES.items()},native_instructions=proof,
        terminal9=dict(controller='80C2E130',definition_offset=0x10E0,
            fallback_offset=fallback,fallback_original16=controller[fallback:fallback+16].hex(),
            selected_fallback='80C37222',all_declared_terminal9_overrides_absent=True,actions=actions,
            not_all_group_selectors_simultaneously_admitted=True),
        feedback=feedback,
        delayed_recipient_children=dict(sequence='80C38F73',work2=dict(component='80C2E137',
            conditional_child='80C3BA57',child_definition='80C3BA55',child_schema='80808757',
            unconditional_origin_8179_producer_proved=False),
            work3=dict(component='80C2E137',child='80C3A65F',child_hash64='3496B1E69EDE0000',
                selector=0x91,per_accepted_recipient=True,unconditional_origin_producer_proved=False),
            MC_boundary='Current hostile Living/Barricade adapter does not prove original mine/ground actor-kind or surface-recipient admission.'),
        warning_dynamic_inputs=dict(CPU='80C44B6E',reads=warning_reads,
            producer='2DCC getters13/14 read actual snapshot104/108 and104>0, started by BDE040.',
            MC_bridge='Phase.channels provides elapsed/.7 and elapsed>0; trigger does not stop warning. Normal field stop clears source heads and preserves source CPU128 tails.',
            bound_key_list_is_not_complete_CPU_input_inventory=True),
        unresolved=dict(orange_origin_explosion='Reference video has a distinct orange burst about .7s after the wide fan; the exact selected visible producer remains open.',
            Work75='B78948-byte event61F76DE3 is queued to localPlayer.record78 only after actual typed recipient admission. Candidate C2FF3C selector17->B3D030 consumes a different payload; selector16->B3C900 is not substituted.',
            terminal_surface='C37222 contains nonzero3F71 and other3F70 fields. Complete native material/surface recipients and their downstream visible consequences are not claimed restored.'),
        superseded_claims=[
            'C3C722 was a digit-order misread of the actual C37222 fallback. C3C722 remains an unbound private candidate, never a selected production effect.',
            'source9 absence of another origin explosion is not proved by the selected C44B68 subchain; reference orange-burst gap remains open.',
            'C44B8B bound_keys alone cannot exclude31786B3A/C4173DA8 reads by its actual particle CPU.'],
        MC_inputs=t.current_metric_inputs(),production_visual_payload_changed=False,
        native_executed=False,MC_executed=False,visual_acceptance_passed=False)


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,default=OUT);a=p.parse_args()
    payload=(json.dumps(export(),ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
    target=a.out/'contract.json';target.parent.mkdir(parents=True,exist_ok=True)
    if target.exists() and target.read_bytes()!=payload:raise FileExistsError('Preserve existing source contract')
    target.write_bytes(payload);print(dict(path=str(target),bytes=len(payload),sha256=hashlib.sha256(payload).hexdigest()))


if __name__=='__main__':main()
