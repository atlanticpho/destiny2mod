"""Current Thunderclap's concrete authored range gates and kind0D source input.

Static source/native contract only. Raw parameter values are not named charge,
hold, release, damage, seconds or first/third-person without further evidence.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource, array
from trace_action_graph import typed

IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
HERE='build/current-thunderclap-control-flow-20261011/'
PINS={
    IMAGE:'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    'build/current-thunderclap-sequence-20261011/run1/thunderclap_sequence_contract.json':'bd3b82e948bf35c27623401c91f631e57aa85d03c3ee73b1e47741c531e2d7c8',
    'build/current-thunderclap-source-20261011/raw/80C39361.bin':'86b3554fa60a5ebcf39cef6c5cb86e1be5a4d807ffc69791228bfd423d7c2895',
    'build/current_ability_bind_followup/selector_ad8_raw/80C30FFA.bin':'d08045173ff48b4a98efc80f02d013ea2bc1c7e7222d67c5b2438f6f2c6f7a00',
    HERE+'behavior_raw/80C39739.bin':'38734c2f09b4f019d39ad7655e7d5172fe1b78d9edc02ffde4004c1ae1127857',
    'art/abilities/d2_skills_245048_20261010/source_lock_extended.json':'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
}


def sha(b):return hashlib.sha256(b).hexdigest()


def need(v,m):
    if not v:raise ValueError(m)


def rec(p):
    p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=sha(b))


def run(out):
    need(not out.exists(),'Refuse existing output directory')
    data={p:(_project_path(ROOT/p)).read_bytes() for p in PINS}
    for p,h in PINS.items():need(sha(data[p])==h,'Pinned input changed: '+p)
    seq=json.loads(data['build/current-thunderclap-sequence-20261011/run1/thunderclap_sequence_contract.json'])
    b=data['build/current-thunderclap-source-20261011/raw/80C39361.bin'];w=data['build/current_ability_bind_followup/selector_ad8_raw/80C30FFA.bin']
    raw=data[HERE+'behavior_raw/80C39739.bin'];lock=json.loads(data['art/abilities/d2_skills_245048_20261010/source_lock_extended.json'])
    logs=list((_project_path(ROOT/(HERE+'behavior_raw'))).glob('extraction_*.json'));need(len(logs)==1,'Ambiguous extraction receipt')
    extract,=json.loads(logs[0].read_text('utf-8-sig'))
    need((extract['hash'],extract['class'],extract['bytes'],extract['sha256'],extract['source_version'])==('80C39739','808031DE',261,PINS[HERE+'behavior_raw/80C39739.bin'],lock['exe_version']),'Current typed resource extraction differs')
    need((_project_path(ROOT/(HERE+'behavior_extraction_exit.txt'))).read_text('ascii')=='0','Extraction did not finish successfully')
    need(struct.unpack_from('<Q',raw)[0]==len(raw),'Source31DE file length prefix differs')
    n=CurrentNativeIndex(_project_path(ROOT/IMAGE),PINS[IMAGE]);s=CurrentSchemaIndex(n)
    schemas={}
    for tag in ('80809479','80808179','808091D9','808091EC','808091FE','80809590','80809591','80802FFD','80802FFF','808031DE','80803004','80803005','8080300C','80809080'):
        z=s.schema(tag);z['declared_fields']=declared_fields(s,z);at=int(z['metadata_rva'],16);z['metadata_raw_hex']=n.image[at:at+z['metadata_size']].hex();schemas[tag]=z
    querysource=typed(b,8432+0x208,40,0x80809591);queryruntime=typed(b,208+0x100,48,0x80809590)
    need(len(querysource)==len(queryruntime)==8,'Current source query arrays differ')
    conns=array(w,24,56);queries=[]
    for i,(p,q) in enumerate(zip(querysource,queryruntime)):
        need(struct.unpack_from('<IIQ',b,p)==(0x80C39361,0x80809590,q),'Query source reciprocal differs')
        need(struct.unpack_from('<IIQ',b,q)==(0x80C39361,0x80809591,p),'Query runtime reciprocal differs')
        matches=[(j,c) for j,c in enumerate(conns) if struct.unpack_from('<IIQ',w,c)==(0x80C39361,0x80809591,p)]
        (j,c),=matches
        need(struct.unpack_from('<IIQ',w,c+24)==(0x80C3D7E8,0x808095CF,6464),'Exact query provider source differs')
        queries.append(dict(index=i,source_offset=p,source_raw40_hex=b[p:p+40].hex(),runtime_offset=q,runtime_raw48_hex=b[q:q+48].hex(),
            expected_interface=f'{struct.unpack_from("<I",b,p+24)[0]:08X}',source_key=f'{struct.unpack_from("<I",b,p+32)[0]:08X}',
            wrapper_connection_index=j,wrapper_connection_offset=c,wrapper_connection_raw56_hex=w[c:c+56].hex(),wrapper_tail_words=list(struct.unpack_from('<II',w,c+48))))
    need([q['wrapper_tail_words'][0] for q in queries]==[38,17,47,6,48,63,64,4],'Query connection tails changed')
    gates=[]
    for g in seq['groups']:
        if g['schema']!='808091D9':continue
        p=g['node_offset'];index=struct.unpack_from('<I',b,p+0x48)[0];key=struct.unpack_from('<I',b,p+0x4C)[0]
        need(g['native_dispatch_kind']==6 and b[p+0x1F]==0xFF and index<len(queries),'Range input dispatch changed')
        need(queries[index]['source_key']==f'{key:08X}','Source group/query key disagrees')
        gate=dict(group=g['index'],source_offset=p,raw88_hex=b[p:p+88].hex(),input_query_index=index,input_source_key=f'{key:08X}',
            lower=struct.unpack_from('<f',b,p+0x40)[0],upper_exclusive=struct.unpack_from('<f',b,p+0x44)[0],
            key_or_value_human_semantics=None,children=g['children'],termination_predicate=None)
        stop=resource(b,p+0x38)
        if stop:
            tag,q=stop;need(tag==0x808091FE and b[q]==0,'Unsupported actual termination predicate')
            lower,upper,pi=struct.unpack_from('<ffI',b,q+4)
            need(pi==index,'Actual group termination uses a different input')
            gate['termination_predicate']=dict(schema='808091FE',source_offset=q,raw16_hex=b[q:q+16].hex(),kind=0,input_query_index=pi,lower=lower,upper_exclusive=upper,
                direct_consumer='10E8680 reads the resolved parameter float4 lane0 via query index; lower<=value<upper returnsAL1.10ED290 stores that result into groupstate+1B before updating children.')
        gates.append(gate)
    need([g['group'] for g in gates]==[2,3,4,6,9,12,14,15] and [g['group'] for g in gates if g['termination_predicate'] is not None]==[6,15],'Current range/cancel scope differs')
    jumps=list(struct.unpack_from('<7I',n.image,0x10ED5CC));need(jumps[6]==0x10ED3F9,'Actual kind6 jump table differs')
    controlled=[]
    for i in (1,2,3):
        a=seq['works'][i];p=a['node_offset'];need(a['schema']=='80802FFD' and a['native_dispatch_kind']==13,'Current kind0D source differs')
        need(struct.unpack_from('<II',b,p+0x30)==(0x80C39739,1),'Exact kind0D resource reference differs')
        controlled.append(dict(work=i,node_offset=p,parent_group=a['parent_group'],node_schema=a['schema'],raw864_hex=b[p:p+864].hex(),
            min_duration_raw=struct.unpack_from('<f',b,p+0x14)[0],max_duration_raw=struct.unpack_from('<f',b,p+0x18)[0],duration_time_unit_verified=False,
            declared_nested_type='80802FFF',nested_offset=p+0x28,resource_reference_offset=p+0x30,resource_reference_raw8_hex=b[p+0x30:p+0x38].hex(),resource='80C39739',expected_resource_class='808031DE'))
    profile=typed(raw,8,36,0x80803005);need(profile==[160],'Actual31DE entry array differs')
    expressions=[]
    for head in (0x28,0x58):
        code=typed(raw,head,1,0x80800009);need(len(code)==5,'Original source expression bytecode changed')
        expressions.append(dict(source_300C_offset=0x20,declared_9080_offset=head,array_head=head,bytecode_offsets=code,raw_bytecode_hex=bytes(raw[p] for p in code).hex(),executed=False,opcode_semantics=None))
    # Strict expected type identity at original conditional guard; cold descriptor is not patched.
    ptr=struct.unpack_from('<Q',n.image,0x2A810B0)[0]
    need(hex(ptr) in [r['descriptor'] for r in schemas['808031DE']['native_identities']],'Original expected31DE identity differs')
    sites=[];owned={}
    expected={0x10EA881:'call 0x1410ed290',0x10EA892:'call 0x1410ec2e0',
        0x10ED2D6:'call 0x1410e8680',0x10ED2DB:'mov byte ptr [rdi + 0x1b], al',0x10ED2F0:'movsx rax, byte ptr [rsi + 0x1c]',
        0x10ED407:'movsxd rax, dword ptr [rsi + 0x48]',0x10ED4A6:'call 0x141647370',0x10ED4B8:'movss xmm1, dword ptr [rsp + 0x40]',
        0x10ED4F9:'comiss xmm1, dword ptr [rsi + 0x40]',0x10ED504:'comiss xmm0, xmm1',0x10ED519:'mov byte ptr [rdi + 0x20], 1',
        0x10ED545:'mov byte ptr [rdi + 0x20], bpl',0x10ED549:'mov byte ptr [rdi + 0x1a], bpl',0x10ED5BC:'call 0x1410eec40',
        0x10E8742:'comiss xmm1, dword ptr [r9 + 4]',0x10E874F:'comiss xmm0, xmm1',
        0x10EC2ED:'cmp byte ptr [rdx + 0x1b], 0',0x10EC3DE:'jmp 0x1410ea040',
        0x10E7C19:'movss xmm6, dword ptr [rcx + 0x18]',0x10E7C23:'movss xmm7, dword ptr [rcx + 0x14]',0x10E7C28:'call 0x14160e8e0',
        0xA02B98:'mov ecx, 0xd',0xA02BE3:'call 0x1410f0340',0x1811C26:'call 0x1410f1130',0x1811F16:'call 0x141811f50',
        0x1812008:'lea rcx, [rsi + 0x28]',0x1812014:'call 0x141810810',0x181206B:'mov ebx, dword ptr [rax]',0x181206D:'call 0x14096b3c0',
        0x1812072:'cmp dword ptr [rax], ebx',0x1812074:'jne 0x141812286',0x1812271:'call 0x140e88e70'}
    for at,want in expected.items():
        e=n.entry(at);need(e is not None,'Unowned instruction');owner=n.owners[e[0]]
        if owner not in owned:owned[owner]={i.address-BASE:i for a,z,_ in n.groups[owner] for i in n.md.disasm(n.image[a:z],BASE+a)}
        ins=owned[owner][at];actual=ins.mnemonic+' '+ins.op_str;need(actual==want,f'Original instruction changed:{at:X} {actual}')
        sites.append(dict(rva=f'{at:08X}',owner=f'{owner:08X}',raw_hex=ins.bytes.hex(),instruction=actual))
    out.mkdir(parents=True);artifacts=[]
    for f in (0x10ED290,0x10EC2E0,0x10E8680,0x10E7C10,0xA02B80,0x1811BE0,0x1811F50,0x1810810):
        p=out/f'{f:08X}.asm';parts=n.dump(f,p);artifacts.append(dict(path=str(p.resolve()),sha256=sha(p.read_bytes()),parts=[dict(start=f'{a:08X}',end=f'{z:08X}',raw_hex=n.image[a:z].hex()) for a,z,_ in parts]))
    leafstart,leafend=0x1647370,0x16473E0;ins=list(n.md.disasm(n.image[leafstart:leafend],BASE+leafstart))
    need(n.entry(leafstart) is None and ins[-1].mnemonic=='ret' and ins[-1].address+ins[-1].size==BASE+leafend,'No-PDATA query leaf boundary differs')
    p=out/'01647370.closed_leaf.asm';p.write_text('\n'.join(f'{i.address-BASE:08X}: {i.bytes.hex()} {i.mnemonic} {i.op_str}' for i in ins)+'\n')
    artifacts.append(dict(path=str(p.resolve()),sha256=sha(p.read_bytes()),pdata_owned=False,start=f'{leafstart:08X}',end=f'{leafend:08X}',raw_hex=n.image[leafstart:leafend].hex(),zero_relative_branch='Reads absolute0 after xorEAX; not executed or replaced by a zero vector.'))
    imports=[rec(sys.modules[m].__file__) for m in ('divinity_current_native_index','current_native_schema_index','probe_current_native_schemas','trace_player','trace_action_graph')]
    report=dict(status='current_Thunderclap_authored_parameter_range_exit_and_kind0D_resource_contract',tool=rec(__file__),
        pinned_inputs={p:dict(sha256=PINS[p],bytes=len(data[p])) for p in PINS},imports=imports,schemas=schemas,
        source=dict(skill='Thunderclap',class_name='titan',element='arc',inventory_hash=2708585279,item_key='7EEBD423',wrapper='80C30FFA',component='80C39361'),
        source_queries=queries,parameter_gated_groups=gates,group_native_kind_jump_table=dict(rva='010ED5CC',raw28_hex=n.image[0x10ED5CC:0x10ED5E8].hex(),targets=[f'{x:08X}' for x in jumps],tail_bytes_are_data_not_instructions=True),
        native_range_contract=dict(source_condition='Group91D9 nativekind6, +1F=FF means resolved query record; +48 selects the48B source-paired runtime9590.',
            original_value_formula='1647370 resolves queryrecord+20 handle, reads index+24, then float4 at resolved+68+relative(resolved+58)+index*16.10ED290 consumes lane0.',
            enter='source+40<=value<source+44; groupstate+20 transitions0→1 then10EEC40 starts authored children.',
            leave='Previously inside with value outside clears groupstate+20/+1A, resets timer via340E10, clears childcompletion+19. Whole helper cleanup not executed.',
            termination='Each update first evaluates non-null source+38 through10E8680; true latches groupstate+1B.10EC2E0 sees this flag and tail-calls10EA040 with original parent-policy condition.',
            source_predicate='Actual predicates for groups6/15 are kind0; same indexed parameter lane0 lower<=value<upper. No keyboard release or death/cancel semantic is inferred.'),
        kind0D_works=controlled,kind0D_callback_contract=dict(initializer='A02B80→10F0340',kind=13,start='1811BE0',end='1811B90',update='10F0E20',
            source_path='1811BE0 resolves actual2FFD source; target actor branch→1811F50; source+28→1810810; result→96B3C0; returned type compared with strict31DE descriptor fromglobal2A810B0 beforeE88E70.',
            time_fields='10E7C10 always calls original RNG then computes min+random*(max-min); these3source works have equal min/max(.9,.6,.75). This is the original float duration input; its wall-clock unit and gameplay release role remain unestablished.'),
        behavior_resource=dict(raw=rec(_project_path(ROOT/(HERE+'behavior_raw/80C39739.bin'))),extraction=rec(logs[0]),metadata=extract,
            rows3005=[dict(offset=p,raw36_hex=raw[p:p+36].hex()) for p in profile],expressions=expressions,
            expected31DE_global='02A810B0',expected31DE_descriptor=hex(ptr),descriptor_current_firstword=struct.unpack_from('<I',n.image,ptr-BASE)[0],typeguard_or_original_source_loader_executed=False),
        extraction_support=[rec(_project_path(ROOT/(HERE+p))) for p in ('behavior_tags.txt','behavior_extraction.log','behavior_extraction_exit.txt')],
        asserted_instructions=sites,asm_artifacts=artifacts,
        confirmed=dict(authored_parameter_ranges_and_termination_predicates=True,current_source_query_provider_connections=True,
            original_control_work_to_typed31DE_resource=True,charge_hold_release_names_verified=False,actual_parameter_writer_or_activation_verified=False,
            gameplay_event_semantics=False,clip_event_to_gameplay_bound=False,time_units_verified=False,FP_TP_verified=False,converted=False,integrated=False,in_game_verified=False,native_callbacks_executed=False,runtime_cache_constructed=False),
        remaining=['Range-input keys68B203A3/8B399753/D16E1FA3/A069DD59 are raw current parameter identities. Their user input, charge, or timer producer has not been established.',
            'The wrapper statically connects the8query inputs to95CF export ofD7E8. Runtime materialization and the selected provider parameter values were not observed.',
            '31DE raw profile and code arrays are extracted; its resource child words/opcodes and E88E70 request semantics are not interpreted as a hit, release or damage.',
            'This is a source control-flow contract, not a complete skill or gameplay/FP-TP verification. No MOD, original assets, shared index, VM or game was changed.'])
    p=out/'thunderclap_control_source_contract.json';p.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=str(p.resolve()),sha256=sha(p.read_bytes()),range_groups=len(gates),termination_predicates=2,control_works=3,new_source_resources=1)))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',required=True,type=Path);run(p.parse_args().out.resolve())
