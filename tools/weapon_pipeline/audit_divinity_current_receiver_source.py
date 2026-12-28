"""Exact queried interface/source socket audit; no candidate FX selection."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_named_fields import decode_interface_accessor
from inspect_clips import array
from audit_sword_next_attack_current import endpoint

ROOT = _project_path(Path('build/divinity-world-cage-20261008'))
OUT = _project_path(ROOT/'current-effect-consumer/receiver-source')


def source(folder, tag):
    path = folder/(tag+'.bin')
    data = path.read_bytes()
    meta = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
    digest = hashlib.sha256(data).hexdigest()
    assert digest == meta['sha256'].lower()
    return data, dict(tag=tag,path=str(path),sha256=digest,bytes=len(data),
        schema=f"{meta['metadata']['Reference']['Hash32']:08X}")


def main():
    OUT.mkdir(parents=True,exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    schema = schemas.schema(0x80808607)
    assert (schema['metadata_rva'],schema['name_hash']) == ('0x44eb890','22602D90')
    assert any(row['descriptor']=='0x1432cc430' for row in schema['native_identities'])
    assert struct.unpack_from('<Q',native.image,0x286F9E0)[0] == BASE+0x32CC430
    component, component_proof = source(_project_path(ROOT/'components/raw'),'80CF2D35')
    pattern, pattern_proof = source(_project_path(ROOT/'components/raw'),'80CED382')
    # Assign ownership through the actual compiler field table. The schema
    # literal is the THIRD slot's +0x18, not the adjacent FOURTH pair at4B8.
    owner_schema = schemas.schema(0x80808646)
    owner_metadata = int(owner_schema['metadata_rva'],16)
    field_at = owner_metadata+0x50+struct.unpack_from('<q',native.image,owner_metadata+0x50)[0]
    assert struct.unpack_from('<I',native.image,field_at-4)[0] == 0x8080012F
    field_count = struct.unpack_from('<Q',native.image,field_at)[0]
    # This exact class starts with a 16-byte inherited-base descriptor, then
    # eleven 12-byte members. Do not promote it into a generic compiler parser.
    assert field_count == 11
    assert struct.unpack_from('<4I',native.image,field_at+8) == (0x811C9DC5,0x80809AF4,0,0)
    field_end = field_at+24+field_count*12
    assert field_end == owner_metadata+owner_schema['metadata_size']
    fields = [dict(name_hash=f'{name:08X}',schema=f'{kind:08X}',offset=offset)
              for name,kind,offset in struct.iter_unpack('<III',native.image[field_at+24:field_end])]
    slots = [field for field in fields if field['schema']=='80809A9F']
    assert [field['offset'] for field in slots] == [0x48,0x68,0x88,0xA8]
    assert schemas.schema(0x80809A9F)['declared_value_size'] == 0x20
    assert 0x410+slots[2]['offset'] == 0x498
    assert struct.unpack_from('<II',component,0x4B0) == (0x80808607,0)
    assert struct.unpack_from('<IIQ',component,0x498) == (0x80CF2D35,0x80809A9E,0x1D0)
    assert struct.unpack_from('<IIQ',component,0x1D0) == (0x80CF2D35,0x80809A9F,0x498)
    assert struct.unpack_from('<I',component,0x4D0)[0] == 0x808085EA
    members = [struct.unpack_from('<I',pattern,p)[0] for p in array(pattern,8,12)]
    found = []
    for at in array(pattern,24,56):
        first = endpoint(pattern,at,members)
        second = endpoint(pattern,at+24,members)
        if first['resource']=='80CF2D35' and first['schema']=='80809A9F' and first['target']==0x498:
            assert second.get('unbound') and pattern[at+48:at+56] == bytes(8)
            found.append(dict(offset=hex(at),first=first,second=second,tail_hex=pattern[at+48:at+56].hex()))
    assert len(found)==1 and found[0]['offset']=='0x298'
    other, other_proof = source(OUT/'raw','80CEA5C9')
    other_interface = decode_interface_accessor(other)
    assert (other_interface['definition_interface'],other_interface['instance_interface']) == ('80809399','80809398')
    assert other_interface['entries'] == [dict(offset=64,owner_schema='8080916A',selector=4)]
    direction_path=OUT/'input-slot-direction-receipt.json'
    direction=json.loads(direction_path.read_text(encoding='utf8'))
    assert direction['status']=='PASS' and direction['image_sha256']==native.sha256
    assert direction['declared_input_fields']==slots
    # Exact leaf with no unwind; do not append the unrelated protected bytes
    # immediately after its first and only RET.
    leaf = list(native.md.disasm(native.image[0x561970:0x5619B4],BASE+0x561970))
    assert leaf[-1].mnemonic=='ret' and leaf[-1].address+leaf[-1].size == BASE+0x5619B4
    (OUT/'0x561970.asm').write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in leaf)+'\n',encoding='utf8')
    native.dump(0x1677D40,OUT/'0x1677d40.asm')
    receipt = dict(status='PASS_bounded_source_socket_verified_concrete_receiver_unbound',
        frozen_image=dict(path=str(native.path),sha256=native.sha256),queried_interface=schema,
        queried_type_pointer_slot_rva='0x286f9e0',component=component_proof,pattern=pattern_proof,
        source_socket=dict(interface_schema_offset='0x4b0',interface_schema='80808607',
            owner_definition=owner_schema,owner_field_table_rva=hex(field_at),owner_slot_fields=slots,
            owner_field=slots[2],owner_field_size=32,owner_field_span=['0x498','0x4b8'],
            interface_schema_within_field_offset='0x18',
            definition_reference_offset='0x498',definition_reference_schema='80809A9E',
            reciprocal_instance_offset='0x1d0',reciprocal_instance_schema='80809A9F',
            excluded_adjacent_fourth_slot=dict(reference_offset='0x4b8',instance_offset='0x220',
                interface_literal_offset='0x4d0',interface_literal='808085EA'),
            binding=found[0],concrete_endpoint_provided_by_this_pattern=False),
        input_slot_direction_proof=dict(path=str(direction_path),sha256=hashlib.sha256(direction_path.read_bytes()).hexdigest(),
            first_endpoint_consumes_second=True,source_unbound_is_optional=True,
            original_unbound_branch_controls=2,original_functions_stubbed=0,
            literal_9A9F_plus18_native_conversion_verified=False,
            unbound_input_does_not_prove_global_actor_property_absent=True),
        excluded_adjacent_getter=dict(source=other_proof,decoded=other_interface,
            reason='Different interface 9398; proximity to the 8607 socket is not an owner/binding edge'),
        native_query=dict(activate_rva='0xd7df30',type_key_source='dword at pointer from286F9E0',
            actor_resource_source='actor+0x4c',chain=['644A00','DBB40','DBA80','561970','16778C0','1677D40'],
            class_resource_handle_source='dword at resolved actor resource+4',
            property_table_source='resolved class resource+0x38',
            hash_lookup_layout='seed+0, capacity+8, relative buckets+0x10; bucket key+0, row index+4, count/chain+6',
            concrete_actor_resource_handle_obtained=False),
        boundary='Actual target actor class resource/property row -> selected receiver metadata/data/calltable is still missing.',
        renderer_modified=False,Judgment_world_fx_dispatch_verified=False,game_or_OS_API_executed=False)
    path=OUT/'receiver-source-receipt.json'
    path.write_text(json.dumps(receipt,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
    print(json.dumps(dict(status=receipt['status'],receipt=str(path),sha256=hashlib.sha256(path.read_bytes()).hexdigest())))


if __name__=='__main__':
    main()
