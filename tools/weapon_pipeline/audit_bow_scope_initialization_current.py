"""Current typed graph initialization and the two unresolved bow factory values.

The runtime graph is 808095B1, not similarly named interface 80809598.
Serialized initial float4s are reported as source initial data only.  Neither
zero-filled source data nor a general setter proves a live bow producer.
"""
import argparse
import struct
from pathlib import Path

from capstone import x86 as cx
from unicorn import x86_const as ux

from audit_bow_current_native_inputs import GetterOracle
from audit_bow_scalar_writer_dispatch_current import direct_calls
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_material_object_scope import source_objects, checked
from source_motion import write


TARGETS = {'DC11C6CF', '3592477A'}


def run(roots, out):
    out = Path(out); out.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex(); schemas = CurrentSchemaIndex(native)
    registry = registrations(native, 0xDBFACC, 0xDC0CA6)
    typed = {}
    for key in ('808095B1', '80809599', '80809590', '80809597'):
        identity = schemas.schema(key)
        descriptors = {r['descriptor'] for r in identity['native_identities']}
        rows = [r for r in registry if r['descriptor'] in descriptors]
        if len(rows) != 1:
            raise ValueError('Ambiguous current graph/context registration '+key)
        typed[key] = dict(identity=identity, registration=rows[0])
    methods = typed['808095B1']['registration']['methods']
    expected = {2:0xE03C0, 8:0xE2650, 10:0xE0710, 11:0xE2650, 14:0xE4330}
    if any(int(methods[k]['callback'],16) != BASE+v for k,v in expected.items()):
        raise ValueError('Original graph method dispatch changed')
    if int(typed['80809599']['registration']['methods'][0]['callback'],16) != BASE+0x164A340:
        raise ValueError('Original factory append method changed')
    # Original E03C0 explicitly requests this typed context through 10F1750.
    slot = 0x2879D60
    if struct.unpack_from('<Q', native.image, slot)[0] != int(typed['80809599']['identity']['native_identities'][0]['descriptor'],16):
        raise ValueError('Factory context typed pointer does not match')
    for rva in (0xE03C0,0xE0710,0xE2680,0x929E0):
        native.dump(rva,out/f'current-{rva:08X}.asm')
    for rva,end in ((0x1647370,0x16473E0),(0x164A340,0x164A372)):
        rows=[]
        for ins in native.md.disasm(native.image[rva:end],BASE+rva):
            rows.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
        (out/f'current-{rva:08X}.asm').write_text('\n'.join(rows)+'\n',encoding='utf8')
    callers = direct_calls(native,[0x164A340,0x929E0,0xE2680,0xE03C0,0xE0710])
    append_owners = sorted({int(r['owner'],16) for r in callers['0164A340']})
    for owner in append_owners:
        native.dump(owner,out/f'factory-append-caller-{owner:08X}.asm')
    fixed_append_keys=[]
    for call_site,key_load in ((0x414808,0x4147E8),(0x851AE3,0x851ABC),
                               (0x851B48,0x851B32),(0x178CEE2,0x178CED3)):
        instruction=next(native.md.disasm(native.image[key_load:key_load+16],BASE+key_load))
        operand=instruction.operands[1]
        if instruction.mnemonic!='mov' or operand.type!=cx.X86_OP_MEM or operand.mem.base!=cx.X86_REG_RIP:
            raise ValueError('Original append key load changed')
        address=instruction.address+instruction.size+operand.mem.disp-BASE
        key=struct.unpack_from('<I',native.image,address)[0]
        fixed_append_keys.append(dict(call_site=f'{call_site:08X}',key_load_rva=f'{key_load:08X}',
            key_storage_rva=f'{address:08X}',hash=f'{key:08X}',
            matches_missing_bow_hash=f'{key:08X}' in TARGETS))
    if any(r['matches_missing_bow_hash'] for r in fixed_append_keys):
        raise ValueError('Review newly matching actual factory append key')
    configured_callers=direct_calls(native,[0x172C0C0])
    for row in configured_callers['0172C0C0']:
        owner=int(row['owner'],16)
        native.dump(owner,out/f'configured-append-caller-{owner:08X}.asm')
    oracle = GetterOracle(native); u=oracle.u
    arena=0x40000000; u.mem_map(arena,0x200000)
    registry_at=arena+0x180000; packages=arena+0x100000
    u.mem_write(BASE+0x3019600,struct.pack('<Q',registry_at))
    u.mem_write(registry_at,struct.pack('<Q',packages))
    sources=[]
    for root in map(Path,roots):
        objects, selection = source_objects(root)
        for graph in objects:
            for key in sorted(TARGETS & set(graph['channels'])):
                channel=graph['channels'][key]
                if channel['status']!='engine_leaf':
                    continue
                imports=[r for r in graph['namespace_tables']['parent'] if r['target_hash']==key]
                if len(imports)!=1 or imports[0]['namespace']!='811C9DC5':
                    continue
                blob,meta=checked(root/'source/raw',graph['component'])
                runtime=16+struct.unpack_from('<q',blob,16)[0]
                definition=24+struct.unpack_from('<q',blob,24)[0]
                # The B1 runtime starts with its original definition reference;
                # the definition starts with the reciprocal B1 reference.
                owner=int(graph['component'],16)
                if struct.unpack_from('<IIQ',blob,runtime)!=(owner,0x80809597,definition):
                    raise ValueError('Runtime graph definition reference mismatch')
                if struct.unpack_from('<IIQ',blob,definition)!=(owner,0x808095B1,runtime):
                    raise ValueError('Runtime graph reciprocal reference mismatch')
                count=struct.unpack_from('<Q',blob,runtime+0x50)[0]
                header=runtime+0x58+struct.unpack_from('<q',blob,runtime+0x58)[0]
                if struct.unpack_from('<I',blob,header-4)[0]!=0x80809FB8 or struct.unpack_from('<QI',blob,header)!=(count,0x80800090):
                    raise ValueError('Original float4 runtime array type differs')
                if count!=len(graph['channels']):
                    raise ValueError('Original runtime graph value count differs')
                value_at=header+16+channel['index']*16
                initial=blob[value_at:value_at+16]
                if len(initial)!=16:
                    raise ValueError('Graph initial value outside resource')
                # Explicit controlled loader mapping only. The getter and all
                # its resource-table/array loads execute unchanged; this does
                # not run the actor factory or its unknown creation overrides.
                signed=owner if owner<0x80000000 else owner-0x100000000
                shifted=signed>>13
                package=(((shifted|0x0ffc0000)&0xffffffff)>>18)&(shifted&0xffff)
                entry=owner&0x1fff; descriptor=packages+package*64
                table=arena; resource=table+entry*0x100
                u.mem_write(resource,blob)
                u.mem_write(descriptor+8,struct.pack('<Q',table+runtime))
                u.mem_write(descriptor+0x30,struct.pack('<Ii',0x100,0))
                accessor=oracle.heap; output=accessor+0x1000
                u.mem_write(accessor+0x20,struct.pack('<Ii',owner,channel['index']))
                rsp=oracle.stack+0xf008;u.mem_write(rsp,struct.pack('<Q',oracle.stop))
                u.reg_write(ux.UC_X86_REG_RSP,rsp);u.reg_write(ux.UC_X86_REG_RCX,accessor)
                u.reg_write(ux.UC_X86_REG_RDX,output)
                u.emu_start(BASE+0x1647370,oracle.stop,count=1000)
                result=bytes(u.mem_read(output,16))
                if result!=initial or u.reg_read(ux.UC_X86_REG_RIP)!=oracle.stop:
                    raise AssertionError('Original channel getter differs from serialized initial data')
                sources.append(dict(root=root.as_posix(),selection=selection,
                    owner=graph['owner'],graph=graph['component'],graph_sha256=meta['sha256'].lower(),
                    hash=key,index=channel['index'],definition_row_offset=channel['offset'],
                    default_namespace_import=imports[0],runtime_schema='808095B1',runtime_offset=runtime,
                    definition_offset=definition,value_array_header=header,value_offset=value_at,
                    serialized_initial_float4=list(struct.unpack('<4f',initial)),
                    serialized_initial_bits=[f'{v:08X}' for v in struct.unpack('<4I',initial)],
                    unmodified_getter_matches_source_initial=True,
                    factory_override_values_recovered=False,dynamic_writer_recovered=False,
                    accepted_as_live_production_input=False))
    if {r['hash'] for r in sources}!=TARGETS:
        raise ValueError('Both actual selected-art consumers were not reviewed')
    report=dict(schema=1,status='typed_factory_dispatch_recovered_actual_bow_values_unresolved',
        current_image_sha256=native.sha256,current_image_is_partial_bootstrap=True,
        typed_dispatch=typed,sources=sources,
        initialization=dict(runtime_method_ordinal=2,rva='000E03C0',
            factory_context_query_rva='010F1750',context_schema='80809599',
            context_type_pointer_slot_rva=f'{slot:08X}',apply_context_rva='000E2680',
            patch_table_count_offset='0x10',patch_table_rows_offset='0x20',patch_row_stride=32,
            patch_row_hash_offset=0,patch_row_float4_offset=16,
            inline_hash_offsets=['0x420','0x440','0x460','0x480'],
            inline_float4_offsets=['0x430','0x450','0x470','0x490'],
            inline_unused_hash='811C9DC5',actual_bow_creation_context_instance_obtained=False),
        write_interface=dict(runtime_method_ordinal=10,rva='000E0710',
            index_selects_original_float4_slot=True,not_a_gameplay_value_producer=True),
        factory_append=dict(context_method_ordinal=0,rva='0164A340',capacity=32,
            concrete_direct_call_sites=callers['0164A340'],
            fixed_append_keys=fixed_append_keys,
            remaining_configured_keys=dict(owner='0172C0C0',source_argument='RDX',
                first_key_offset='0x170',second_key_offset='0x174',
                first_call_site='0172C2C2',second_call_site='0172C2EE',
                original_direct_callers=configured_callers['0172C0C0'],
                actual_typed_source_configuration_and_bow_instance_obtained=False),
            target_bow_ownership_and_target_values_recovered=False),
        original_direct_callers=callers,
        original_getter_executed=True,resource_table_is_controlled_fixture=True,
        actual_factory_initialization_executed=False,
        production_modified=False,dynamic_writer_recovered=False,
        boundary='Serialized zero is only original initial storage, not a restored live DC/359 producer. Actual per-bow 80809599 creation overrides and later bound write events remain missing. No other-weapon same-hash mapping, draw/ADS guess, or new neutral production input is installed.',
        shortest_remaining_evidence='Resolve the selected art instance creation context 80809599 and/or its actual E0710 publication caller with matching owner, channel index and source float4. The generic setter and accessor already exist and are not the missing producer.')
    write(out/'report.json',report)
    print('BOW_SCOPE_TYPED_FACTORY',len(sources),'source initial getters PASS;',len(callers['0164A340']),'concrete append calls; live values unresolved')
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('roots',nargs='+');p.add_argument('--out',required=True)
    a=p.parse_args();run(a.roots,a.out)
