"""Freeze original child action references and 405C/4063 admission; static only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'build/weapon-tools/python')), str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from audit_solar_collision_sources import typed_array
from trace_player import resource

RAW = _project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run7/raw'))
SK = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010')

def pin(p):
    p = _project_path(Path(p)).resolve(); b = p.read_bytes()
    return dict(path=str(p), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    if a.out.exists(): raise FileExistsError('Fresh static receipt required')
    a.out.mkdir(parents=True); n=CurrentNativeIndex();s=CurrentSchemaIndex(n);sources=[]
    for tag in ['80C31069','80C31163']:
        p=RAW/(tag+'.bin');b=p.read_bytes();assert resource(b,24)==(0x80803FFC,3224)
        groups=typed_array(b,3224+0x210,s);assert groups['count']==1
        group=groups['rows'][0]['offset'];assert group==5104
        conditions=typed_array(b,group+0x68,s);assert conditions['element_schema']=='8080405C' and conditions['count']==2
        rows=[]
        for i,row in enumerate(conditions['rows']):
            at=row['offset'];ca=typed_array(b,at+8,s);aa=typed_array(b,at+24,s)
            assert ca['count']==aa['count']==1
            ct,co=resource(b,ca['rows'][0]['offset']);act,ao=resource(b,aa['rows'][0]['offset'])
            assert ct==0x80803F43 and act==0x80803F37 and b[co]==3 and b[ao]==3
            assert b[co+0x98:co+0x9A]==bytes([1,1]) and b[co+0x88]==0
            mt,mo=resource(b,co+0x90);assert mt==0x8080976E
            words=struct.unpack_from('<28I',b,mo);expected=[0]*28;expected[11 if i==0 else 25]=0x00800000
            assert list(words)==expected and b[mo+0x70:mo+0x72]==(bytes([0,1]) if i==0 else bytes([1,0]))
            scalar=struct.unpack_from('<I',b,ao+4)[0];assert scalar==[0x42C80000,0x33D6BF95][i]
            rows.append(dict(row_offset=at,condition_offset=co,condition_schema=f'{ct:08X}',
                condition_raw=b[co:co+160].hex(),mask_schema=f'{mt:08X}',mask_offset=mo,
                mask_raw=b[mo:mo+116].hex(),required_bit=375 if i==0 else None,excluded_bit=375 if i==1 else None,
                action_offset=ao,action_schema=f'{act:08X}',action_kind=3,action_raw=b[ao:ao+8].hex(),scalar_bits=f'{scalar:08X}'))
        thresholds=typed_array(b,group+0x88,s);assert thresholds['count']==1
        threshold=thresholds['rows'][0]['offset'];actions=typed_array(b,threshold+0xB8,s);assert actions['count']==1
        pt,po=resource(b,actions['rows'][0]['offset']);assert pt==0x808040AB and po==7148
        sources.append(dict(tag=tag,source=pin(p),group_offset=group,conditions=rows,
            threshold=dict(offset=threshold,schema='80804063',raw=b[threshold:threshold+208].hex(),
                action_schema=f'{pt:08X}',action_offset=po,action_raw=b[po:po+16].hex(),contains_40B2=False)))
    # Join the exact consumer's type pointer through an immutable identity row.
    assert struct.unpack_from('<Q',n.image,0x2A77838)[0]==BASE+0x3EA6620
    assert struct.unpack_from('<QII',n.image,0x236F5A0)==(BASE+0x3EA6620,0xBE27638A,0)
    assert s.schema(0x808040B2)['name_hash']=='BE27638A'
    native=[]
    for r in [0x110120,0x1727EF0,0xED0660,0x93D20,0x854470,0xEDAB60,0xECFDF0,0x8466C0,0x16ED3E0,0x16EE980,0x84EA40,0x10FD20,0x110310,0x1104F0,0x16F0880,0x855AE0,0x855EC0]:
        p=a.out/'native'/f'{r:08X}.asm';n.dump(r,p);native.append(pin(p))
    for start,end in [(0x853AE0,0x853B93),(0xED07F0,0xED081D)]:
        ins=list(n.md.disasm(n.image[start:end],BASE+start))
        assert ins[-1].mnemonic=='ret' and ins[-1].address+ins[-1].size==BASE+end
        assert all(BASE+start<=i.operands[0].imm<BASE+end for i in ins if i.mnemonic.startswith('j'))
        p=a.out/'native'/f'{start:08X}_bounded_leaf.asm'
        p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in ins)+'\n',encoding='utf8');native.append(pin(p))
    stage3path=_project_path(ROOT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
    stage3=stage3path.read_bytes();assert hashlib.sha256(stage3).hexdigest()=='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
    prologues=[]
    for start,end,target in [(0x1C05C0D,0x1C05C56,0xECFE34),(0x1160EB9,0x1160EE6,0x8466E8)]:
        ins=list(n.md.disasm(stage3[start:end],BASE+start));assert ins[0].address==BASE+start and ins[-1].address+ins[-1].size==BASE+end
        assert ins[-1].mnemonic=='jmp' and ins[-1].operands[0].imm==BASE+target
        p=a.out/'native'/f'{start:08X}_stage3_business_prologue.asm'
        p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in ins)+'\n',encoding='utf8')
        prologues.append(dict(start=f'{start:X}',end=f'{end:X}',continuation=f'{target:X}',
            same_bytes_in_stage2=n.image[start:end]==stage3[start:end],source=pin(p),
            protected_entry_reachability='open; preserved business prologue and continuation are separate evidence'))
    packages=[];expected=bytes.fromhex('00006dc9de9e3b31ffffffff000000c0')
    for patch,at in [(0,98608),(1,114800)]:
        p=_project_path(Path(f'E:/SteamLibrary/steamapps/common/Destiny 2/packages/w64_sr_audio_0130_{patch}.pkg'));b=p.read_bytes()
        count,table=struct.unpack_from('<II',b,0xB8)
        assert b[at:at+16]==expected and at>=table+0x60 and (at-table-0x60)%16==0
        packages.append(dict(source=pin(p),header_sha256=hashlib.sha256(b[:0x170]).hexdigest(),hash64_table_count=count,
            table_offset=table,record_offset=at,record_ordinal=(at-table-0x60)//16,record_raw=expected.hex(),
            hash64='313B9EDEC96D0000',hash32='FFFFFFFF',class_id='C0000000'))
    types={f'{t:08X}':dict(schema=s.schema(t),fields=declared_fields(s,s.schema(t)))
        for t in [0x8080405C,0x80803F43,0x80803F37,0x80804105,0x8080976E,0x80804063,0x808040AB,0x808040B2]}
    report=dict(status='static_source_conversion_only',source_native=pin(n.path),source_stage3=pin(stage3path),
        previous_lifecycle=pin('E:/A2/solar_child_entity_lifecycle_20261013_run6/report.json'),sources=sources,schemas=types,
        original_prologues=prologues,hash64_invalid_source_records=packages,native=native,
        source_port=[pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability'/name)) for name in
            ['NativeSolarChildAdmission.java','NativeSolarChildEntityLifecycle.java','NativeSolarChildFeedbackSource.java']],
        contracts=dict(condition='110120 ORs all conditions per row, no early exit;1727EF0 byte0=3 jumps1727FF6;854930 reads context40,854470 copies context2D compacttags;ED0660 skips both category masks because4105+18/+19=1;093D20 mode0 consumes976E any-required/no-excluded 14word masks. Rows require/exclude bit375 respectively.',
            action_scope='16ED3E0@16EE8CA passes405C selection mask via stack60 to16F0880@16EE914;16F08A3 reads that argument,8A26F0 iterates selected rows;16F0A1D actionkind3 branches16F0A57. Selected groupF8=0 is source-proven. Current selected value comes fromED07F0/855AE0 and scale855EC0 timescaller scalar.16F0C52 loads3F37+4;16F0C76 multiplies admitted amount then divides100. Finite context2F4 chooses percentage*cap plusamount-cap;16F0D65 calls853AE0 to reducecontext2D0 using the same original15float modifier record. Exact source operation ordering and clear/flag branches converted inNativeSolarChildAdmission.applyConditionAction.',
            expiry='ECFDF0 preserved business prologue passes originalRCX context and three local outpointers toEDAB60.EDAB60 enumerates4091+88/4063+B8, accepts only40B2 withbyte2bit0. Both sourceactors contain only40AB, thusfalse, andECFE3B jumpsED022C returning withoutgeneratedactor branch.',
            invalid_action='C304BF3FB8 positive resource hash313B9EDEC96D0000 has an explicit original hash32FFFFFFFF/classC0000000 record in both audio0130 patches. It is not an omitted package-index match or a predicate.EDCA84 skips an already-invalid resolvedhandle beforeEDD3E0; hash64 loader materialization still requires current-source proof.'),
        remaining_original_logic=['C0000000 hash64 record materialization into runtime action resource handle','4088/4087/AF16/4078 remaining consumers;855AE0 protected scalar getter actual selected actor state','protected entry-to-preserved-prologue reachability for8466C0/ECFDF0/852DD0'],
        scene_inputs=['actual14word damagecontext tags; no invented bit375 semantic','actual receiver/authority/typed-message routing and original configuration'],
        no_tests=True,no_native_execution=True,no_vm_execution=True,no_compile=True)
    (a.out/'report.json').write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(a.out/'report.json'),condition_rows=4,expiry_spawn_branch_excluded=2,invalid_package_records=2)))

if __name__=='__main__': main()
