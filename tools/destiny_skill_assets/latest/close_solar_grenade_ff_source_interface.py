"""Freeze FF04497C interface and current native distance producer, source only.

The explicit 2960/interface binding is a comparison owner (Healing), not an
invented Solar ancestor. No evaluator, original code, VM, GL or MC is run.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, shutil, struct, sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent),
               str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from trace_player import array, resource

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
NEIGHBORHOOD = EV/'solar_grenade_ff_package_sources_run1'


def pin(path):
    path = _project_path(Path(path)); data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data),
                sha256=hashlib.sha256(data).hexdigest())


def require(condition, message):
    if not condition:
        raise ValueError(message)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    require(not args.out.exists(), 'Fresh evidence directory required')
    args.out.mkdir(parents=True); (args.out/'source').mkdir()
    native = CurrentNativeIndex(); schemas = CurrentSchemaIndex(native)
    paths = {
        '80A5A7C4': NEIGHBORHOOD/'raw/80A5A7C4.bin',
        '80A5A7F8': NEIGHBORHOOD/'wrappers/80A5A7F8.bin',
        '80C35DA4': NEIGHBORHOOD/'raw/80C35DA4.bin',
        '80C3A1AA': NEIGHBORHOOD/'accessors/80C3A1AA.bin',
        '80C3A1AB': NEIGHBORHOOD/'wrappers/80C3A1AB.bin',
        '80A5A74D': NEIGHBORHOOD/'wrappers/80A5A74D.bin',
        '80A5A77F': NEIGHBORHOOD/'wrappers/80A5A77F.bin',
        '80A5A7BD': NEIGHBORHOOD/'wrappers/80A5A7BD.bin',
        '80C34750': NEIGHBORHOOD/'raw/80C34750.bin',
        '80C35726': NEIGHBORHOOD/'raw/80C35726.bin',
        '80C333C5': _project_path(Path('E:/A2/solar_grenade_full_entities_20261013_run1/raw/80C333C5.bin')),
        '80C372C1': NEIGHBORHOOD/'wrappers/80C372C1.bin',
    }
    sources = {}; data = {}
    for tag, path in paths.items():
        copy = args.out/'source'/path.name
        shutil.copyfile(path, copy); data[tag] = copy.read_bytes()
        sources[tag] = dict(original=pin(path), snapshot=pin(copy))
    logs = []
    provenance = {}
    for directory in ('raw', 'wrappers', 'accessors'):
        log = next((NEIGHBORHOOD/directory).glob('extraction_*.json'))
        logs.append(pin(log))
        for row in json.loads(log.read_text(encoding='utf-8-sig')):
            require(row['status'] == 'extracted', 'Source extraction contains failure')
            require(row['source_version'] == '245048.26.10.05.2202.v500_live.main', 'Source version changed')
            provenance[row['hash']] = row
    for tag, record in sources.items():
        if tag in provenance:
            require(record['snapshot']['sha256'] == provenance[tag]['sha256'], 'Source extraction SHA mismatch')
            record['extraction'] = provenance[tag]

    source = data['80A5A7C4']; interface = 0x630
    require(struct.unpack_from('<I', source, interface+0x20)[0] == 0xFF04497C,
            'FF key must be interface+20, not the following interface')
    relative, accessor, reserved = struct.unpack_from('<qII', source, interface)
    reference = interface+relative
    owner, runtime, instance = struct.unpack_from('<IIQ', source, reference)
    require((owner, runtime, instance) == (0x80A5A7C4, 0x80802D47, 0x120), 'FF reference changed')
    require(struct.unpack_from('<IIQ', source, instance) == (owner, 0x80802960, reference), 'FF reciprocal pair changed')
    require((accessor, reserved) == (0x80C3A1AA, 0), 'FF actual accessor changed')
    actual = decode_interface_accessor(data['80C3A1AA'])
    neighbor = decode_interface_accessor(data['80C3A1AB'])
    require([(e['owner_schema'], e['selector']) for e in actual['entries']] == [('80802D47', 14)], 'FF selector changed')
    require([(e['owner_schema'], e['selector']) for e in neighbor['entries']] == [('80802D47', 15)], 'Neighbor selector changed')
    wrapper = data['80A5A7F8']; binding = 0xB30
    require(binding in array(wrapper, 24, 56), 'Comparison binding outside actual table')
    endpoints = [struct.unpack_from('<IIQII', wrapper, binding+delta) for delta in (0, 24)]
    require(endpoints == [(0x80C35DA4, 0x808095B0, 0xF70, 0x811C9DC5, 16),
                          (owner, 0x808098D2, interface, 0x811C9DC5, 8)], 'Comparison FF binding changed')

    declaration = schemas.schema('80802D47')
    descriptors = {r['descriptor'] for r in declaration['native_identities']}
    method_tables = []
    for start, end in ((0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),
                       (0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66)):
        method_tables.extend(r for r in registrations(native,start,end) if r['descriptor'] in descriptors)
    require(len(method_tables) == 1, 'Current FF method registration must be unique')
    require(method_tables[0]['methods'][14]['callback'] == '0x1400b98d0', 'Current FF getter changed')
    require(method_tables[0]['methods'][15]['callback'] == '0x1400b8ce0', 'Adjacent getter changed')

    instructions = {
        0xB98E0:'movups xmmword ptr [rdx], xmm0',
        0xB98E6:'cmp byte ptr [rcx + 0x16e], 0',
        0xB98EF:'call 0x1400b7bc0',
        0xB98FA:'movss xmm0, dword ptr [rbx + 0x164]',
        0xB9902:'shufps xmm0, xmm0, 0',
        0xB8CE0:'movss xmm0, dword ptr [rcx + 0x160]',
        0xB7DD7:'mov dword ptr [rdi + 0x164], eax',
        0xB7E3F:'subps xmm2, xmm1', 0xB7E42:'mulps xmm2, xmm2',
        0xB7E67:'rsqrtps xmm3, xmm4', 0xB7EA4:'movss dword ptr [rdi + 0x164], xmm0',
        0xBA95F:'mov dword ptr [rsi + 0x164], 0',
        0xBAA5F:'subps xmm1, xmm2', 0xBAA62:'mulps xmm1, xmm1',
        0xBAA80:'rsqrtps xmm2, xmm4', 0xBAABD:'movss dword ptr [rsi + 0x164], xmm0',
        0x956534:'call 0x1400b7ca0', 0xBD9170:'call 0x1400ba7b0',
        0xE1936:'call 0x1400e3450', 0xE1941:'je 0x1400e1953',
        0xE194E:'call 0x1400e08f0', 0xE393E:'mov rcx, qword ptr [rdi + 0x58]',
        0xE395B:'movups xmm4, xmmword ptr [rcx]',
        0xE16D7:'mov rcx, qword ptr [rcx + rax + 0x58]', 0xE16FD:'call 0x1400e0710',
        0xE07B3:'movdqa xmmword ptr [rax], xmm0',
        0xD5524:'movss xmm1, dword ptr [rdi + 0x1c]', 0xD5558:'call 0x1402309c0',
    }
    checked = []
    for rva, expected in instructions.items():
        ins = next(native.md.disasm(native.image[rva:rva+15],BASE+rva,count=1))
        require(ins.mnemonic+' '+ins.op_str == expected, f'Current source instruction differs {rva:X}')
        checked.append(dict(rva=f'{rva:08X}', instruction=expected, raw_hex=ins.bytes.hex()))
    functions = []
    for rva in (0xB98D0,0xB7BC0,0xB7CA0,0xBA7B0,0xB9310,0x955D50,0xBD8F80,0xBD5C90,0xBE7060,
                0xE03C0,0xE17A0,0xE3450,0xE08F0,0xE0710,0xE1480,0xE2F50,0xE3560,0xD5290,0x2309C0):
        dest = args.out/f'{rva:08X}.asm'; parts = native.dump(rva,dest)
        functions.append(dict(rva=f'{rva:08X}', disassembly=pin(dest), original_parts=[
            dict(start=f'{a:08X}',end=f'{b:08X}',sha256=hashlib.sha256(native.image[a:b]).hexdigest()) for a,b,_ in parts]))

    graphs = {tag:component(data[tag],tag) for tag in ('80C34750','80C35726','80C333C5','80C35DA4')}
    namespaces = {tag:{name:[row for row in rows if row['hash']=='FF04497C']
                      for name,rows in graph['namespace_tables'].items()} for tag,graph in graphs.items()}
    require(not graphs['80C34750']['channels'].get('FF04497C'), 'Solar root gained an FF channel')
    require(namespaces['80C35726']['parent'] and not namespaces['80C35726']['local'], 'Solar FF parent import changed')
    require(namespaces['80C35DA4']['external'] and not namespaces['80C35DA4']['parent'], 'Comparison direct binding differs')
    solar_export = graphs['80C333C5']['channels']['FF04497C']
    require(solar_export['bytecode'] == '42004c00' and solar_export['constants'] == [[1.0]*4]
            and namespaces['80C333C5']['local'] and not namespaces['80C333C5']['parent'],
            'Actual Solar FF exporter differs; it must not be misclassified as a parent import')
    interp = solar_export['interpolation']
    require((interp['offset'],interp['schema'],interp['mode'],interp['state_index'],interp['initial'],interp['fall'])
            == (0xEF8,'808095B8',3,1,[0.0]*4,4.0), 'Actual Solar FF interpolator differs')
    mode_table = list(struct.unpack_from('<6I',native.image,0xD58A0))
    require(mode_table[2] == 0xD54BB, 'Current original mode3 dispatch changed')
    secondary_membership = [f'{struct.unpack_from("<I",data["80C372C1"],at)[0]:08X}'
                           for at in array(data['80C372C1'],8,12)]
    require('80C333C5' in secondary_membership, 'Solar secondary does not own actual FF exporter')
    source_defaults = {}
    for tag in ('80C35726','80C333C5'):
        blob = data[tag]; runtime_schema,instance_body = resource(blob,16)
        values = array(blob,instance_body+0x50,16)
        index = graphs[tag]['channels']['FF04497C']['index']
        value_offset = values[index]
        parents = graphs[tag]['namespace_tables']['parent']
        parent_links = array(blob,instance_body+0x90,16)
        source_defaults[tag] = dict(runtime_schema=f'{runtime_schema:08X}',instance_body=instance_body,
            value_array_field=instance_body+0x50,value_array_pointer_field=instance_body+0x58,
            vector_index=index,vector_offset=value_offset,vector_bytes=blob[value_offset:value_offset+16].hex(),
            vector_value=list(struct.unpack_from('<4f',blob,value_offset)),
            parent_links=[dict(entry=entry,initial_bytes=blob[link:link+16].hex()) for entry,link in zip(parents,parent_links)])
        require(blob[value_offset:value_offset+16] == bytes(16), 'Source initial FF vector differs')
    limits = []
    for start,end,source,target in ((0x39890,0x3989F,0x21DE420,0x302F940),
                                   (0x398A0,0x398AF,0x21DE480,0x302F950),
                                   (0x3BEC0,0x3BECF,0x21E21C0,0x322B2D0)):
        ins = list(native.md.disasm(native.image[start:end],BASE+start))
        require(len(ins)==3 and ins[2].mnemonic=='ret'
                and ins[0].address+ins[0].size+ins[0].operands[1].mem.disp==BASE+source
                and ins[1].address+ins[1].size+ins[1].operands[0].mem.disp==BASE+target,
                'Original immutable limit initializer differs')
        limits.append(dict(initializer=f'{start:08X}',source=f'{source:08X}',target=f'{target:08X}',
            raw_hex=native.image[start:end].hex(),source_bytes=native.image[source:source+16].hex(),
            source_values=list(struct.unpack_from('<4f',native.image,source)),initializer_executed=False))
    lower = list(native.md.disasm(native.image[0x3BED0:0x3BEE2],BASE+0x3BED0))
    require([i.mnemonic for i in lower]==['xorps','subps','movaps','ret']
            and lower[1].address+lower[1].size+lower[1].operands[1].mem.disp==BASE+0x322B2D0
            and lower[2].address+lower[2].size+lower[2].operands[0].mem.disp==BASE+0x322B2E0,
            'Original lower limit initializer differs')
    limits.append(dict(initializer='0003BED0',source='0322B2D0 original initialized upper bound',
        target='0322B2E0',raw_hex=native.image[0x3BED0:0x3BEE2].hex(),
        expression='float4(0)-float4(1000000000)',initializer_executed=False))
    membership = {}
    for tag in ('80A5A74D','80A5A77F','80A5A7BD','80A5A7F8'):
        membership[tag] = [f'{struct.unpack_from("<I",data[tag],at)[0]:08X}' for at in array(data[tag],8,12)]
    search = json.loads((NEIGHBORHOOD/'hash_and_definition_search.json').read_text())
    declaration_owners = {row['hash'] for row in search['source_candidates']['FF04497C']
                         if row['overall_definition_schema'] in ('80802960','80802967')}
    require(all(not declaration_owners.intersection(membership[tag]) for tag in ('80A5A74D','80A5A77F','80A5A7BD')),
            'Solar explicit membership contains an FF interface owner')
    report = dict(schema=1,inventory_hash=2216698406,source_version='245048.26.10.05.2202.v500_live.main',
        scope='Static decoding of original resource interfaces and current native instructions; comparison owner is not a Solar binding.',
        tool=pin(__file__),image=pin(native.path),sources=sources,source_extraction_logs=logs,
        package_plan=pin(NEIGHBORHOOD/'plan.json'),wrapper_plan=pin(NEIGHBORHOOD/'wrapper_plan.json'),
        package_search=pin(NEIGHBORHOOD/'hash_and_definition_search.json'),
        comparison_binding=dict(wrapper='80A5A7F8',purpose='Explicit shared native ABI reference only; Healing owner excluded from Solar ownership',
            offset=binding,endpoints=endpoints,component='80A5A7C4',definition_schema='80802960',
            interface_offset=interface,reference_offset=reference,instance_offset=instance,
            accessor='80C3A1AA',decoded_accessor=actual,key_offset=interface+0x20),
        current_declaration=declaration,current_fields=declared_fields(schemas,declaration),current_registration=method_tables[0],
        source_producer=dict(getter='000B98D0',runtime_schema='80802D47',value_offset='0x164',
            getter_semantics='Output zero first; broadcast instance+164 only when instance+16E is nonzero and B7BC0 accepts the original target handle.',
            writers=['000B7CA0 -> 000B7EA4','000BA7B0 -> 000BAABD'],
            value='Original XYZ Euclidean length of instance+110 target position minus current position, using the original reciprocal-square-root refinement and IEEE mask handling.',
            writer_clear_sites=['000B7DD7','000BA95F'],actual_target_position_writer='000B9310; retained original conditional target selection',
            adjacent_channel_excluded=dict(accessor='80C3A1AB',selector=15,getter='000B8CE0',offset='0x160',reason='FF is at previous interface+20; the following interface reads accumulated state, not FF.'),
            primitive_source_producer_closed=True,Solar_instance_selection_closed=False),
        checked_instructions=checked,functions=functions,FF_namespace_entries=namespaces,explicit_wrapper_membership=membership,
        actual_Solar_exporter=dict(pattern='80C372C1',owned_component='80C333C5',
            actual_component_membership=secondary_membership,channel=solar_export,
            expression='Original constant float4(1) passed through authored95B8 mode3 interpolator; output is local export FF04497C in811C9DC5.',
            original_mode_dispatch=dict(table_rva='000D58A0',mode3_rva='000D54BB',original_acceleration_load='000D5524 +1C=4',
                original_math_call='000D5558 ->002309C0',reset_opposing_velocity=False),
            source_expression_and_current_consumer_closed=True,actual_372C1_to_A77F_scope_link_closed=False),
        original_source_defaults=source_defaults,original_immutable_limit_initializers=limits,
        optional_parent_fallback=dict(lookup='000E17A0 ->000E3450',failed_lookup_branch='000E1941 ->000E1953 skipsE08F0/E0710',
            no_provider='Retain the per-instance source vector;35726 FF has zero bytecode and no interpolator, so E3560 reads current vector atE395B then clamps to original[-1e9,1e9]. Initial zero stays zero.',
            unlink='E1480 resolves the definition reciprocal reference back to the original template instance, reads its value array atE16D7 and restores that source vector throughE16FD ->E0710.',
            getter='95B1 selector8/11 E2650 reads values[index] from instance+58 pointer plus68+16*index.',
            initial_zero_is_from_original_source_not_a_substitution=True,
            actual_ancestor_search_result_verified=False),
        original_Solar_ancestor_binding_verified=False,
        remaining=['Actual scope link from Solar372C1/333C5 local FF exporter to A77F/35726 parent FF import; original no-provider behavior is now separately closed',
                   'Original target selection and lifecycle mapped to the MC action only if that Solar scope really binds this shared interface'],
        native_code_executed=False,evaluator_executed=False,VM_GL_MC_run=False,
        individual_effect_test_run=False,production_or_QA_modified=False,full_skill_complete=False)
    receipt=args.out/'receipt.json';receipt.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(receipt=pin(receipt),primitive_source_producer_closed=True,Solar_ancestor_binding_closed=False,VM_GL_MC_run=False)))


if __name__ == '__main__':
    main()
