"""Current Thunderclap's typed authored sequence and bounded original dispatch.

Pure source/static-code inspection. Does not execute native callbacks or fill caches.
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

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import array, resource
from trace_action_graph import typed
from source_named_fields import decode_interface_accessor

IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
SOURCE = 'build/current-thunderclap-source-20261011/raw/'
PINS = {
    IMAGE: '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    SOURCE+'80C39361.bin': '86b3554fa60a5ebcf39cef6c5cb86e1be5a4d807ffc69791228bfd423d7c2895',
    SOURCE+'80C3D7E6.bin': 'ee3b700b503e83277971054e43506c6302c1d97b9f49e8e813f7258faf062793',
    'build/current-thunderclap-source-20261011/run1/thunderclap_source_contract.json': 'c3215baa05687be316626c46c8f5da6b2213e79d5c2b5b56c9685e0f63c9a55a',
    'build/current_ability_bind_followup/selector_ad8_raw/80C30FFA.bin': 'd08045173ff48b4a98efc80f02d013ea2bc1c7e7222d67c5b2438f6f2c6f7a00',
    'art/abilities/d2_skills_245048_20261010/raw/80C3A808.bin': '967ff93cca7c76c109de1e9275fbdfc441352f178b88278e56638d6a2eb8b8b0',
    'build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json': 'fcde7617447bfaa0d5bde28c0983242376749a87e934ee31e47a352475f518d9',
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'tools/weapon_pipeline/current_native_schema_index.py': '2a19f7459576c93f97a0978dd34cd6fb44673dac74a67d28fef3f116aa5840c3',
    'tools/weapon_pipeline/source_named_fields.py': '32eba67d2fc9368af94affbfde1008f431d576597a21a73d61b3ff863f630ea0',
}


def sha(b):
    return hashlib.sha256(b).hexdigest()


def need(value, message):
    if not value:
        raise ValueError(message)


def run(out):
    need(not out.exists(), 'Refuse existing output directory')
    inputs = {p: (_project_path(ROOT/p)).read_bytes() for p in PINS}
    for p, h in PINS.items():
        need(sha(inputs[p]) == h, 'Input changed: '+p)
    n = CurrentNativeIndex(_project_path(ROOT/IMAGE), PINS[IMAGE])
    s = CurrentSchemaIndex(n)
    b = inputs[SOURCE+'80C39361.bin']
    mod = inputs[SOURCE+'80C3D7E6.bin']
    wrapper = inputs['build/current_ability_bind_followup/selector_ad8_raw/80C30FFA.bin']
    need(resource(b,16) == (0x80809479,208) and resource(b,24) == (0x80808179,8432), 'Named sequence origins changed')
    schemas = {}
    def schema(tag):
        if tag not in schemas:
            z = s.schema(tag)
            z['declared_fields'] = declared_fields(s,z)
            at = int(z['metadata_rva'],16)
            z['metadata_raw_hex'] = n.image[at:at+z['metadata_size']].hex()
            schemas[tag] = z
        return schemas[tag]
    def field(tag, offset, typ):
        f, = [x for x in schema(tag)['declared_fields']['fields'] if x['byte_offset'] == offset]
        need(f['type_handle'] == typ, 'Current field type changed')
        return f
    declarations = [field('80808179',0x1C8,'8080816B'), field('80808179',0x1D8,'8080816B'),
        field('80809479',0xC0,'80808161'),field('80809479',0xD0,'80808161'),
        field('808091F1',0x10,'808091F2'),field('808091F0',0x20,'808091EF')]
    groups = typed(b,8432+0x1C8,24,0x808091F1)
    works = typed(b,8432+0x1D8,24,0x808091F1)
    runtime_groups = typed(b,208+0xC0,48,0x808091F0)
    runtime_works = typed(b,208+0xD0,48,0x808091F0)
    need((len(groups),len(works),len(runtime_groups),len(runtime_works)) == (17,35,17,35), 'Typed group/work counts changed')
    nodes = {'groups': [], 'works': []}
    for category,rows,runtime in [('groups',groups,runtime_groups),('works',works,runtime_works)]:
        for i,(p,q) in enumerate(zip(rows,runtime)):
            need(struct.unpack_from('<IIQ',b,p) == (0x80C39361,0x808091F0,q), 'Source-to-runtime reciprocal row changed')
            need(struct.unpack_from('<IIQ',b,q) == (0x80C39361,0x808091F1,p), 'Runtime-to-source reciprocal row changed')
            cls,target = resource(b,p+16)
            tag = f'{cls:08X}'
            size = schema(tag)['declared_value_size']
            need(target+size <= len(b), 'Node extent outside source')
            r = dict(index=i,source_row_offset=p,source_row_raw24_hex=b[p:p+24].hex(),runtime_row_offset=q,
                runtime_row_raw48_hex=b[q:q+48].hex(),schema=tag,node_offset=target,node_raw_hex=b[target:target+size].hex(),
                name_hash=f'{struct.unpack_from("<I",b,target)[0]:08X}',parent_group=struct.unpack_from('<h',b,target+6)[0],
                raw_flags_u64=f'{struct.unpack_from("<Q",b,target+8)[0]:016X}',
                raw_float_fields_10_14_18=list(struct.unpack_from('<3f',b,target+0x10)),
                native_dispatch_kind=struct.unpack_from('<b',b,target+0x1C)[0])
            if category == 'groups':
                children = typed(b,target+0x20,4,0x808094E9)
                r['children'] = [dict(offset=c,raw4_hex=b[c:c+4].hex(),kind=struct.unpack_from('<H',b,c)[0],index=struct.unpack_from('<H',b,c+2)[0]) for c in children]
            nodes[category].append(r)
    refs = []
    for g in nodes['groups']:
        for c in g['children']:
            need(c['kind'] in (0,1), 'Unknown child selector kind')
            target_set = nodes['groups' if c['kind']==0 else 'works']
            need(c['index'] < len(target_set) and target_set[c['index']]['parent_group'] == g['index'], 'Child extent/parent differs')
            refs.append((c['kind'],c['index']))
    need(sorted(refs) == sorted([(0,i) for i in range(1,17)]+[(1,i) for i in range(35)]), 'Hierarchy is not exactly one reference per nonroot node')
    need(nodes['groups'][0]['parent_group'] == -1, 'Root parent changed')
    actions = [r for r in nodes['works'] if r['schema'] == '8080334B']
    need([r['index'] for r in actions] == [6,26], 'Bounded action work set changed')
    for r,key,flag in zip(actions,(0x607690F8,0x13D833A4),(0,1)):
        p=r['node_offset'];need(b[p+0x1C] == 0x12 and struct.unpack_from('<I',b,p+0x24)[0] == key and b[p+0x28] == flag, 'Actual334B dispatch/key branch differs')
        r['action_key'] = f'{key:08X}'
        r['source_bytes_28_29_2A_2B'] = list(b[p+0x28:p+0x2C])
        r['key_field_raw4_hex'] = b[p+0x24:p+0x28].hex()
        r['branch'] = 'CCE410 normal branch calls B3420/B3250' if flag == 0 else 'CCE410 nonzero28 branch queries3EFF30/3EF780 when29==0; not interpreted as a phase'
    # Exact authored connection: named item row32 DF -> nested FF -> typed918C.
    declarations += [field('808034DF',0x18,'808034FF'),field('808034FF',0x30,'8080918C'),
        field('808034DE',0x20,'808034FE'),field('808034FE',0x20,'8080918B')]
    need(struct.unpack_from('<IIQ',mod,19000) == (0x80C3D7E6,0x8080918B,6304), 'Source918C pair differs')
    need(struct.unpack_from('<IIQ',mod,6304) == (0x80C3D7E6,0x8080918C,19000), 'Runtime918B pair differs')
    need(struct.unpack_from('<I',mod,19000+0x18)[0] == 0x8080918F, 'Expected interface differs')
    connection = array(wrapper,24,56)[30]
    expected_connection = 'e6d7c3808c918080384a000000000000c59d1c81020000006193c380909180809821000000000000c59d1c81030000000000000000000000'
    need(wrapper[connection:connection+56].hex() == expected_connection, 'Actual wrapper connection changed')
    need(struct.unpack_from('<I',b,8600+8)[0] == 0x80C3A808 and 8600+struct.unpack_from('<q',b,8600)[0] == 8432, 'Sequence definition export/accessor differs')
    need(struct.unpack_from('<IIQ',b,8432) == (0x80C39361,0x80809479,208), 'Definition-to-instance reciprocal changed')
    accessor = decode_interface_accessor(inputs['art/abilities/d2_skills_245048_20261010/raw/80C3A808.bin'])
    need(accessor['instance_interface'] == '8080918F' and accessor['definition_interface'] == '80809190' and [(x['owner_schema'],x['selector']) for x in accessor['entries']] == [('80809479',3)], 'Source accessor owner/selector differs')
    registry = registrations(n,0x16D76A6,0x16D965D)
    regs = {}
    for tag in ('80809479','8080918F'):
        ids={x['descriptor'] for x in schema(tag)['native_identities']}
        reg, = [x for x in registry if x['descriptor'] in ids]
        regs[tag]=reg
    need(regs['80809479']['methods'][5]['callback'] == hex(BASE+0x10EAF00) and regs['80809479']['methods'][3]['callback'] == hex(BASE+0x29BC40), 'Sequence registered methods differ')
    need(regs['8080918F']['methods'][0]['signature'] == regs['80809479']['methods'][3]['signature'] == '3088896A', 'Source accessor signature differs')
    # Verify only relevant real instruction sites against owned instruction starts.
    expected = {
        0x10EB653:'mov r8, qword ptr [rbp - 0x41]',0x10EB657:'mov rdx, r15',0x10EB65A:'mov rcx, rdi',0x10EB65D:'call 0x1410ea430',
        0x10EA520:'movsx rax, byte ptr [r14 + 0x1c]',0x10EA525:'imul rcx, rax, 0x68',
        0x10EA5BC:None,0x10EA6CC:'call r9',0x10E7F24:None,0x10E7F58:'call rax',
        0xAF7DB6:'mov ecx, 0x12',0xAF7DBF:None,0xAF7DD2:None,0xAF7DE8:None,0xAF7E03:'call 0x1410f0340',
        0x17EB51C:'call 0x140cce410',0xCCE44A:'call 0x1410f1130',0xCCE44F:'xor r15d, r15d',0xCCE463:'call 0x1410f1370',
        0xCCE502:'cmp byte ptr [rbx + 0x28], r15b',0xCCE564:'mov esi, dword ptr [rbx + 0x24]',
        0xCCE587:'call 0x1403eff30',0xCCE5B4:'call 0x1403ef780',
        0xCCE61E:'cmp byte ptr [rbx + 0x28], r15b',0xCCE6A4:'mov eax, dword ptr [rbx + 0x24]',
        0xCCE6AA:None,0xCCE6AE:'call 0x1400b3420',0xCCE6D4:'call 0x1400b3250',
    }
    sites=[];owned={}
    for at,want in expected.items():
        e=n.entry(at);need(e is not None,'Instruction has no owned boundary')
        owner=n.owners[e[0]]
        if owner not in owned:
            owned[owner]={i.address-BASE:i for a,z,_ in n.groups[owner] for i in n.md.disasm(n.image[a:z],BASE+a)}
        ins=owned[owner][at];text=ins.mnemonic+' '+ins.op_str
        need(want is None or text == want, f'Instruction changed at {at:X}: {text}')
        sites.append(dict(rva=f'{at:08X}',owner=f'{owner:08X}',raw_hex=ins.bytes.hex(),instruction=text))
    out.mkdir(parents=True)
    artifacts=[]
    for entry in (0x16D7650,0x10EAF00,0x10EA430,0x10E7D40,0xAF7D90,0x17EB4E0,0xCCE410,0xCCE830):
        p=out/f'{entry:08X}.asm';parts=n.dump(entry,p)
        artifacts.append(dict(path=str(p.resolve()),sha256=sha(p.read_bytes()),pdata_owned=True,
            parts=[dict(start=f'{a:08X}',end=f'{z:08X}',raw_hex=n.image[a:z].hex(),sha256=sha(n.image[a:z])) for a,z,_ in parts]))
    for start,end,label in ((0x10F0340,0x10F038E,'copy104B'),(0x10F1130,0x10F1159,'source_row_pointer'),
                            (0x10F1370,0x10F139F,'runtime_row_pointer'),(0x29BC40,0x29BC43,'ret_zero'),(0x17EB530,0x17EB535,'tail_update')):
        ins=list(n.md.disasm(n.image[start:end],BASE+start))
        need(ins[-1].address+ins[-1].size == BASE+end and ins[-1].mnemonic in ('ret','jmp'), 'Leaf/tail boundary differs')
        p=out/f'{start:08X}.{label}.asm';p.write_text('\n'.join(f'{i.address-BASE:08X}: {i.bytes.hex()} {i.mnemonic} {i.op_str}' for i in ins)+'\n')
        artifacts.append(dict(path=str(p.resolve()),sha256=sha(p.read_bytes()),pdata_owned=False,start=f'{start:08X}',end=f'{end:08X}',raw_hex=n.image[start:end].hex(),bounded_leaf_or_tail=True))
    report=dict(status='current_Thunderclap_authored_multigroup_sequence_static_action_request_contract',
        tool=dict(path=str(_project_path(Path(__file__)).resolve()),sha256=sha(_project_path(Path(__file__)).read_bytes())),
        inputs={p:dict(sha256=PINS[p],bytes=len(inputs[p])) for p in PINS},
        extra_import_inputs={str((_project_path(ROOT/p)).resolve()):sha((_project_path(ROOT/p)).read_bytes()) for p in ('tools/destiny_skill_assets/latest/trace_player.py','tools/destiny_skill_assets/latest/trace_action_graph.py','tools/destiny_skill_assets/latest/probe_current_native_schemas.py')},
        source=dict(version='245048.26.10.05.2202.v500_live.main',inventory_hash=2708585279,character_class='titan',element='arc',skill='Thunderclap',
            native_item='80DE1204',selector=79,item_key='7EEBD423',conditional_slot=2,wrapper='80C30FFA',sequence='80C39361',
            instance_schema='80809479',instance_offset=208,definition_schema='80808179',definition_offset=8432,
            release_or_time_semantics_assigned=False),schemas=schemas,field_declarations=declarations,
        groups=nodes['groups'],works=nodes['works'],group_count=17,work_count=35,children_count=len(refs),reciprocal_arrays_and_hierarchy_verified=True,
        wrapper_connection=dict(index=30,offset=connection,raw56_hex=expected_connection,
            source_path='item key7EEBD423 modifier row32 →34DF@18928 +18/34FF +30/918C@19000 ↔runtime918B@6304',
            source_raw56_hex=mod[19000:19056].hex(),runtime_raw80_hex=mod[6304:6384].hex(),
            provider='80C39361 export9190@8600 rel→definition8179@8432 reciprocal→instance9479@208; accessor80C3A808→918F ordinal0→9479 selector3',
            accessor=accessor,selector3_behavior='Closed3-byte C20000 RET imm16=0; does not setEAX/AL and has no memory side effect. No return-value0 or sequence activation is established.'),
        historical_label_correction=dict(previous_report='build/current-thunderclap-sequence-20261011/run1/thunderclap_sequence_contract.json',
            previous_sha256='bd3b82e948bf35c27623401c91f631e57aa85d03c3ee73b1e47741c531e2d7c8',
            correction='Earlier RET0/returns-zero wording confused stack-pop immediate0 with a return value. Original C20000 writes no return register; only the no-side-effect/noop boundary is established. Original frozen reports/tools remain retained.'),
        current_registrations=regs,asserted_instructions=sites,asm_artifacts=artifacts,
        callback_contract=dict(table_rva='032AA5A0',stride=104,kind=18,initializer='AF7D90→10F0340',
            initializer_prefix_end='00AF7E08',original_table_current_bytes_hex=n.image[0x32AA5A0+18*104:0x32AA5A0+19*104].hex(),
            initializer_executed=False,slots={'08':'017EB4E0','10':'017EB4D0','18':'017EB480','30':'017EB530','38':'010F0E20'},
            start_dispatch='10E7D40 source work+1C signed kind; kind*104; callback+8. Context[0]=workindex,[8]=runtime9479,[10]=definition8179.',
            update_dispatch='9479 method5/10EAF00→10EA430 resolves paired 24B source and48B runtime rows; kind+1C selects update callback+30 and termination callback+10.',
            source_row_pointer_formula='definition8179+0x200+relative(definition+0x1E0)+index*24 → source91F1+16',
            runtime_row_pointer_formula='runtime9479+0x108+relative(runtime+0xD8)+index*48 → runtime91F0+32'),
        action_works=actions,
        conditional_action_contract=dict(path='work6 actual334B(kind12)+24 key607690F8/+28=0→17EB4E0→CCE410→B3420/B3250',
            known_downstream_proof='Pinned Marksman contract contains the same original B3420→B26C0→controller3EA2E0→3D9F20→3D9730 pool/action lookup path; this is a shared consumer, not shared skill identity.',
            gates='Group/work selection, runtime workstate+18/+20 selected object, actor and representation resolution, and source expression remain conditional/unexecuted.',
            work26='source334B+24 key13D833A4, +28=1; separate CCE410 nonzero28 path, +29=0 selects3EFF30/3EF780. Not called a second phase, view or release.'),
        confirmed=dict(typed_multigroup_structure_verified=True,original_callback_dispatch_contract_verified=True,
            conditional_authored_work6_action_request_edge_verified=True,whole_named_skill_activation_verified=False,
            actual_group_or_work_selection_verified=False,actual_runtime_state_materialization_verified=False,
            source_view_verified=False,release_event_verified=False,time_unit_verified=False,FP_verified=False,TP_verified=False,
            converted=False,integrated=False,in_game_verified=False,runtime_cache_filled=False,native_VM_executed=False),
        remaining=['918F selector3 is a no-side-effect RET imm16=0 body; it does not establish return-value0. This connection alone does not prove a trigger. Actual authored group gates/actor inputs have not been executed.',
            'Only334B work6 uses the proven normal action-request branch. Work26 +28=1 follows another query branch and is not assigned phase semantics.',
            'Raw scalar fields do not establish seconds or release timing.67B9/67BB FX references are not treated as skill animations.',
            'No production MOD, user assets, root work index, existing source tools, native process or runtime cache was modified.'])
    p=out/'thunderclap_sequence_contract.json';p.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=str(p.resolve()),sha256=sha(p.read_bytes()),groups=17,works=35,action_work_keys=[r['action_key'] for r in actions],native_executed=False)))


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',required=True,type=Path)
    run(p.parse_args().out.resolve())
