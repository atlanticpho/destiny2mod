"""Freeze source-only Solar Grenade input/getter/writer/opcode evidence.

No evaluator, native VM, effect preview, game or renderer is run. The output
records the closed charge-duration path and keeps generic parameter updates
and the distance-to-target ancestor provider explicitly open.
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
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(ROOT/'tools/destiny_skill_assets/latest')), str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from inspect_clips import array


def pin(path):
    path = _project_path(Path(path)); data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', required=True, type=Path)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh evidence directory required')
    args.out.mkdir(parents=True); copies = args.out/'source'; copies.mkdir()
    native = CurrentNativeIndex(); schemas = CurrentSchemaIndex(native)
    paths = {
        '80A5A74D': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80A5A74D.bin')),
        '80C3474B': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C3474B.bin')),
        '80A5A74B': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80A5A74B.bin')),
        '80A5A672': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80A5A672.bin')),
        '80C34750': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C34750.bin')),
        '80C35726': _project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C35726.bin')),
        '80C36ABF': _project_path(ROOT/'build/current-pulse-action-chain-20261010/accessor_raw/80C36ABF.bin'),
        '80C3A6A3': _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/raw/80C3A6A3.bin'),
    }
    source = {}; data = {}
    for tag, path in paths.items():
        dest = copies/path.name; shutil.copyfile(path, dest); data[tag] = dest.read_bytes()
        source[tag] = dict(original=pin(path), snapshot=pin(dest))
    extraction = _project_path(ROOT/'build/current-pulse-action-chain-20261010/accessor_raw/extraction_20261010T151634023.json')
    extraction_rows = json.loads(extraction.read_text(encoding='utf-8-sig'))
    provenance = next(row for row in extraction_rows if row['hash'] == '80C36ABF')
    if (provenance['sha256'] != source['80C36ABF']['snapshot']['sha256']
        or provenance['source_version'] != '245048.26.10.05.2202.v500_live.main'):
        raise ValueError('Charge accessor extraction provenance differs')
    source['charge_accessor_extraction'] = dict(receipt=pin(extraction), row=provenance)
    wrapper = data['80A5A74D']; binding_offsets = set(array(wrapper, 24, 56))
    expected = [(2544, 'D2163A00', '80C3474B', 0x24B8, 0, 0x1900, 41, '80C36ABF'),
                (3272, 'B0A4D3F0', '80A5A672', 0x890, 7, 0x1AA0, 1, '80C3A6A3')]
    bindings = {}
    for at, key, tag, interface, ordinal, graph_interface, selector, accessor in expected:
        if at not in binding_offsets:
            raise ValueError('Binding is outside the actual wrapper table')
        first = struct.unpack_from('<IIQII', wrapper, at)
        second = struct.unpack_from('<IIQII', wrapper, at+24)
        if (first != (0x80C34750, 0x808095B0, graph_interface, 0x811C9DC5, 8)
            or second != (int(tag, 16), 0x808098D2, interface, 0x811C9DC5, ordinal)):
            raise ValueError('Owned input binding changed')
        payload = data[tag]
        relative, got_accessor, reserved = struct.unpack_from('<qII', payload, interface)
        handle = interface+relative
        owner, runtime_schema, runtime = struct.unpack_from('<IIQ', payload, handle)
        other_owner, definition_schema, back = struct.unpack_from('<IIQ', payload, runtime)
        expected_runtime, expected_definition = ((0x8080364D, 0x8080381D)
            if key == 'D2163A00' else (0x8080875C, 0x8080875D))
        if (owner != int(tag,16) or other_owner != owner or back != handle
            or runtime_schema != expected_runtime or definition_schema != expected_definition
            or got_accessor != int(accessor,16) or reserved):
            raise ValueError('Input reference/row reciprocal pair changed')
        if struct.unpack_from('<I', payload, interface+0x20)[0] != int(key,16):
            raise ValueError('Actual interface channel key changed')
        decoded = decode_interface_accessor(data[accessor])
        if [(row['owner_schema'], row['selector']) for row in decoded['entries']] != [(f'{expected_runtime:08X}', selector)]:
            raise ValueError('Actual source accessor selector changed')
        bindings[key] = dict(wrapper_binding_offset=at, wrapper_binding_hex=wrapper[at:at+56].hex(),
            graph='80C34750', graph_interface_offset=graph_interface, owner_component=tag,
            interface_offset=interface, interface_reference_offset=handle,
            native_instance_row_offset=runtime, runtime_schema=f'{runtime_schema:08X}',
            definition_schema=f'{definition_schema:08X}', accessor=accessor, selector=selector,
            decoded_accessor=decoded, interface_flags=struct.unpack_from('<I',payload,interface+0x24)[0])
        if key == 'B0A4D3F0':
            bindings[key].update(authored_default_offset=handle+0x40,
                authored_default=list(struct.unpack_from('<4f',payload,handle+0x40)),
                native_value_offset=runtime+0x20,
                initialization_rva='01649C30', getter_rva='016CADA0',
                live_updates_closed=False)

    wanted = ['8080364D','80803657','8080875C','8080875D','80808760',
              '80803832','8080366D','80803833','8080384A','8080384B','80803849','80803870','8080386B']
    declarations = {key:dict(schema=schemas.schema(key), fields=declared_fields(schemas,schemas.schema(key))) for key in wanted}
    descriptors = {row['schema']['native_identities'][0]['descriptor']:key for key,row in declarations.items()}
    methods = []
    for start,end in ((0x6D30BC,0x6D82B9),(0xDBFACC,0xDC0CA6)):
        for row in registrations(native,start,end):
            if row['descriptor'] in descriptors:
                methods.append(dict(row,schema=descriptors[row['descriptor']]))
    callbacks = {row['schema']:{m['ordinal']:int(m['callback'],16)-BASE for m in row['methods']} for row in methods}
    if (callbacks['8080364D'][41] != 0x6646F0 or callbacks['8080364D'][30] != 0x664410
        or callbacks['8080875C'] != {0:0x1649C30,1:0x16CADA0}
        or callbacks['80803832'][1] != 0x2C6D70 or callbacks['80803832'][14] != 0x2C60E0):
        raise ValueError('Current registered input methods changed')

    functions = []
    leaf_ends = {0x1649C30:0x1649C88,0x16CADA0:0x16CADAA,0x665EB0:0x665ECD,
                 0xA3A4F0:0xA3A53C,
                 0x397E0:0x397EF,0x39820:0x3982F,0x398B0:0x398BF,0x443A24:0x443AF7}
    for rva in (0x6646F0,0x661A10,0x664740,0x664410,0x1807FE0,0x65ED60,0x664B20,
                0x665EB0,0x665D50,0x1649C30,0x16CADA0,0x397E0,0x39820,0x398B0,0x443A24,
                0x2C6B30,0x2C60E0,0x2C6D70,0x8D800,0x8D920,0x8D3B0,0xA3A4F0):
        dest = args.out/f'{rva:08X}.asm'
        if rva in leaf_ends:
            end = leaf_ends[rva]
            instructions = list(native.md.disasm(native.image[rva:end],BASE+rva))
            if sum(i.size for i in instructions) != end-rva:
                raise ValueError('Bounded source instruction range is incomplete')
            dest.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}' for i in instructions)+'\n',encoding='utf8')
            parts = [(rva,end,None)]
        else:
            parts = native.dump(rva,dest)
        functions.append(dict(rva=f'{rva:08X}', disassembly=pin(dest),
            original_parts=[dict(start=f'{a:08X}',end=f'{b:08X}',sha256=hashlib.sha256(native.image[a:b]).hexdigest()) for a,b,_ in parts]))
    globals = []
    for init,src,dst in ((0x397E0,0x21DE1D0,0x302F980),(0x39820,0x21D61F0,0x302F9C0),(0x398B0,0x21DE310,0x302F910)):
        ins = list(native.md.disasm(native.image[init:leaf_ends[init]],BASE+init))
        if (ins[0].address+ins[0].size+ins[0].operands[1].mem.disp != BASE+src
            or ins[1].address+ins[1].size+ins[1].operands[0].mem.disp != BASE+dst
            or ins[2].mnemonic != 'ret'):
            raise ValueError('Original immutable global initializer changed')
        globals.append(dict(initializer=f'{init:08X}',source=f'{src:08X}',target=f'{dst:08X}',
            raw_code=native.image[init:leaf_ends[init]].hex(),immutable_bytes=native.image[src:src+16].hex(),
            values=list(struct.unpack_from('<4f',native.image,src)),execution_required=False,
            bootstrap_zero_rejected=True))

    graphs = {tag:component(data[tag],tag) for tag in ('80C34750','80C35726')}
    channel = graphs['80C34750']['channels']['72AC5D68']
    if (channel['bytecode'] != '4a004a010429002a2a290045002a29004c00'
        or channel['inputs'] != ['D2163A00','B0A4D3F0'] or 'interpolation' in channel):
        raise ValueError('Original charge-derived expression changed')
    expression = dict(op='native_guarded_divide_f32', args=[dict(op='input',key=k) for k in channel['inputs']],
        original_handler='00443A24', threshold_bits='1FEC1E4A',
        semantics='Each lane: use numerator/denominator when max(-denominator,denominator)>float32(1e-19); otherwise multiply sign-select(numerator) by positive infinity. The original bitwise masks preserve IEEE zero/NaN behavior; do not replace with a zero fallback.')
    for op in ('swizzle_xxxx','saturate','saturate','swizzle_xxxx'):
        expression=dict(op=op,arg=expression)
    expression=dict(op='spline4',constants=channel['constants'],arg=expression,original_opcode='45 00')
    expression=dict(op='swizzle_xxxx',arg=dict(op='saturate',arg=expression))

    payload=data['80A5A74B']; body=24+struct.unpack_from('<q',payload,24)[0]
    prop_rows=array(payload,body+0xB8,16)
    if struct.unpack_from('<I',payload,prop_rows[0]-8)[0] != 0x8080384B:
        raise ValueError('Original action-bundle parameter table changed')
    prop=next(at for at in prop_rows if struct.unpack_from('<I',payload,at)[0] == 0xB0A4D3F0)
    nodes=array(payload,body+0xA8,56);node=nodes[5]
    event=node+0x30+struct.unpack_from('<q',payload,node+0x30)[0]
    if (event != 0x2790 or struct.unpack_from('<I',payload,event-4)[0] != 0x80803849
        or struct.unpack_from('<II',payload,event+0x20) != (2,2)
        or prop != prop_rows[3]):
        raise ValueError('Original modulation event/range changed')
    vector=data['80A5A672'];vector_body=24+struct.unpack_from('<q',vector,24)[0]
    vector_definitions=array(vector,vector_body+0xB8,80)
    vector_index=vector_definitions.index(bindings['B0A4D3F0']['interface_reference_offset'])
    if vector_index != 5 or struct.unpack_from('<I',vector,vector_body+0xA8)[0] != 0:
        raise ValueError('Original secondary vector parameter index changed')
    parameter_modulation=dict(component='80A5A74B',root_definition_body=body,
        declared_owner='80803833',declared_field_hash='F316AC51',declared_field_offset=0xB8,
        array_element_schema='8080384B',row_offset=prop,raw_hex=payload[prop:prop+16].hex(),
        values=list(struct.unpack_from('<IffI',payload,prop)),native_consumer_closed=True,
        event=dict(node_index=5,node_offset=node,raw_input_hashes=[f'{x:08X}' for x in struct.unpack_from('<II',payload,node+0x10)],
            raw_flags=list(struct.unpack_from('<III',payload,node+0x18)),definition=event,
            definition_schema='80803849',range_start=2,range_count=2,
            event_type_guard_global='02A7E4F8',event_type_descriptor='143EB4CB0',
            MC_event_equivalence_verified=False),
        index_resolver='002C6B30 -> 0008D800',secondary_parameter_index=vector_index,
        event_consumer='002C60E0',mode0_semantics='Assign float4(row+8); nonzero mode adds row+8 to the current value.',
        assigned_value=struct.unpack_from('<f',payload,prop+8)[0],mode0_branch='002C6738',value_load='002C6752',
        baseline_reset=dict(runtime_base_schema='80803832',selector=1,callback='002C6D70',
            rebind_indices='002C6DE3',value_load='002C6F8E',setter_call='002C6FA3',
            value=list(struct.unpack_from('<f',payload,prop+4))*4,
            semantics='Clear node state, rebuild key/index cache, assign each row+4 baseline through the same local/global setter route.'),
        setter='0008D920 -> 0008D3B0',setter_authority_gate='Bitset at RVA032A3680; secondary parameter writes require the original authority bit.',
        value_destination='Same owned 8080875C instance row+0x20; original secondary setter clamps each lane to [-100,100] and removes a queued interpolation for the same index.',
        note='The table is referenced by root+0xB8. Nearby 80803865 is a separate neighboring object. The current inherited reset callback independently establishes row+4 baseline=1.0.')
    gate_prop=prop_rows[9];gate_node=nodes[32]
    gate_event=gate_node+0x30+struct.unpack_from('<q',payload,gate_node+0x30)[0]
    if (struct.unpack_from('<IffI',payload,gate_prop)!=(0x3C7695DB,0.0,1.0,0)
        or struct.unpack_from('<II',payload,gate_node+0x10)!=(0x3C7695DB,0x811C9DC5)
        or gate_event!=0x3748 or struct.unpack_from('<II',payload,gate_event+0x20)!=(9,1)):
        raise ValueError('Original main group3 parameter event differs')
    charge_modifier_prop=prop_rows[2]
    if struct.unpack_from('<IffI',payload,charge_modifier_prop)!=(0xF6F1C6C2,0.0,1.0,0):
        raise ValueError('Original source charge modifier differs')
    if (0xC58 not in binding_offsets
        or struct.unpack_from('<IIQII',wrapper,0xC58)!=(0x80C34750,0x808095B0,0x1A60,0x811C9DC5,8)
        or struct.unpack_from('<IIQII',wrapper,0xC58+24)!=(0x80A5A672,0x808098D2,0x750,0x811C9DC5,7)
        or struct.unpack_from('<I',vector,0x750+8)[0]!=0x80C3A6A3
        or struct.unpack_from('<I',vector,0x750+0x20)[0]!=0xF6F1C6C2):
        raise ValueError('Original source F6 vector binding differs')
    event_siblings=dict(source_trigger_semantics_named=False,
        charge_modifier=dict(hash='F6F1C6C2',parameter_row=charge_modifier_prop,
            original_values=list(struct.unpack_from('<IffI',payload,charge_modifier_prop)),
            same_node5_event_range_assigns_modifier_one_and_B0_point6=True,
            owned_component='80A5A672',source_interface=0x750,source_accessor='80C3A6A3',
            wrapper_binding=0xC58,graph_input='80C34750:F6F1C6C2',
            note='Original node5 range2/count2 contains both the F6 value and the B0 duration parameter; do not call F6 a known MC aspect or animation phase.'),
        main_group3_gate=dict(hash='3C7695DB',parameter_row=gate_prop,
            original_values=list(struct.unpack_from('<IffI',payload,gate_prop)),
            event_node_index=32,event_node_offset=gate_node,event_raw_flags=list(struct.unpack_from('<III',payload,gate_node+0x18)),
            event_definition=gate_event,event_definition_schema='80803849',event_range=[9,1],
            initializer_reset_value=0.0,event_assigned_value=1.0,
            setter_route='Same2C6B30 cache and2C60E0/2C6D70 consumers;8D800 local lookup thenDC0D20 registry fallback.29C410 writes actor-scoped fallback parameters.',
            graph='34750 parent import811C9DC5;3474F group3 uses sequence channel index1 and range[.5001,maxFloat)',
            actual_parent_provider_binding_closed=False))
    charge=dict(channel='D2163A00',name_evidence='charge_duration',binding=bindings['D2163A00'],
        current_getter='006646F0',state_resolver='00661A10',state_type_guard='80803657',
        guard_global='02A7F120',guard_descriptor='143EB7FD0',state_duration_offset=0x124,
        current_update_callback='00664410',current_duration_writer='01807FE0',
        accumulation=dict(phase_enum=4,active_byte_offset=0x120,addition='original xmm1 dt',
            load_site='0180816E',store_site='0180817F',active_timer_update='01085FA0'),
        activation=dict(active_timer_offset=0x20,timer_query='01085EF0',activation_function='00665D50',active_store='00665DFC'),
        zero_reset_sites=['0065EDA5','00664BDE','00665EB7'],source_getter_and_writer_closed=True,
        original_phase4_to_MC_phase_equivalence_verified=False)
    adapter=dict(status='source-only candidate; no production edit or execution',
        D2163A00='Server-authoritative per-event active charge seconds, accumulated from actual elapsed ticks while charging is accepted; zero on explicit cancellation/reset. Preserve the source activation-delay/active predicate before claiming original timing.',
        release='Capture a distinct immutable release input snapshot if the child source scope outlives the charge action; do not clear a legally released field on normal animation recovery.',
        B0A4D3F0='Initialize the owned vector parameter from its original four ones; inherited 3832 selector1 resets its authored row+4 baseline to one. The accepted original 3849 node5 event assigns float32(0.6) to all four lanes through the same authority-gated setter. Preserve original trigger input hashes and lifetime; MC event equivalence is still unproved.',
        derived_72AC5D68=expression,FF04497C='Unbound ancestor producer; neither MC radius nor impact distance nor serialized zero is admitted as an original value.',
        ready_for_full_skill_test=False)
    report=dict(schema=1,inventory_hash=2216698406,source_version='245048.26.10.05.2202.v500_live.main',
        tool=pin(__file__),image=dict(path=str(native.path.resolve()),sha256=native.sha256),
        sources=source,source_bindings=bindings,current_declarations=declarations,current_registrations=methods,
        functions=functions,original_global_initializers=globals,charge_duration=charge,
        parameter_modulation_source=parameter_modulation,derived_channel=dict(original=channel,expression=expression,
            native_opcode04_closed=True,source_expression_decoded_statically=True,evaluator_executed=False),
        original_parameter_event_siblings=event_siblings,
        child_parent_imports=graphs['80C35726']['namespace_tables']['parent'],MC_adapter_candidate=adapter,
        remaining=['B0A4D3F0 native parent event/scheduling and owning parameter-component selection mapped to the MC action lifecycle',
                   'FF04497C actual ancestor producer and original scope/lifetime propagation'],
        all_dynamic_inputs_closed=False,native_executed=False,VM_GL_MC_run=False,
        production_or_QA_modified=False,individual_effect_test_run=False)
    (args.out/'receipt.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(output=str(args.out),source_charge_getter_and_writer_closed=True,
        opcode04_closed=True,all_dynamic_inputs_closed=False,VM_GL_MC_run=False)))


if __name__ == '__main__':
    main()
