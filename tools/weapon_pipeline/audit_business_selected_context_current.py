"""Latest Sweet Business's actual global/assignment/interface boundaries.

No generic binder instance or arbitrary setter fixture establishes this weapon's
native maximum. This audit records selected typed resource edges and null fields.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,struct,sys
from pathlib import Path
sys.path[:0]=['tools/weapon_pipeline','build/weapon-tools/python']
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex,registrations,BASE
from audit_divinity_overload_modifier_current import fields
from source_named_fields import decode_interface_accessor
from inspect_clips import array
from check_bow_current_object_vm import ObjectOracle
from source_gameplay_plugs import decode as decode_gameplay_plug
import unicorn.x86_const as x

OUT=_project_path(Path('build/business-rate-modifier-20261009/selected-typed-context'))
ROOT=_project_path(Path('E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570'))
EXPORTED=_project_path(Path('build/business-rate-modifier-20261009/parent-barrel-interfaces/raw'))
GLOBAL=_project_path(Path('build/business-rate-modifier-20261009/globals'))

def check_blob(path):
    data=path.read_bytes();meta=json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
    assert hashlib.sha256(data).hexdigest().lower()==meta['sha256'].lower()
    return data

def typed_array(data,at,width,schema):
    rows=array(data,at,width)
    if rows:assert struct.unpack_from('<I',data,rows[0]-8)[0]==schema
    return rows

def run():
    OUT.mkdir(parents=True,exist_ok=True);native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    schema_records={f'{t:08X}':schemas.schema(t) for t in [0x808052AA,0x808052AE,0x808052AF,0x808052B0,0x808052B1,0x808052B9,0x8080978C,0x8080870F,
      0x80807387,0x8080ADE1,0x8080ADE2,0x8080ADE3,0x808073A1]}
    assert fields(native,schema_records['808052AE'])==[
      dict(name_hash='B9C71ECB',schema='808052B1',offset='0x8'),
      dict(name_hash='F524A27A',schema='808052AF',offset='0x20')]
    assert fields(native,schema_records['808052B0'])==[
      dict(name_hash='B9C71ECB',schema='808052B1',offset='0x8'),
      dict(name_hash='E823FEC7',schema='808052B9',offset='0x10')]
    blob=(GLOBAL/'80AA2144.bin').read_bytes();rows=typed_array(blob,8,48,0x808052AE)
    matches=[(i,p) for i,p in enumerate(rows) if struct.unpack_from('<2I',blob,p)==(1345867570,0x5F4547AC)]
    assert len(matches)==1;ordinal,at=matches[0]
    assert struct.unpack_from('<4I',blob,at+16)==(0x28D37E2A,0xCCC737C4,0x811C9DC5,0)
    optional=struct.unpack_from('<q',blob,at+8)[0];assert optional==0
    children=[]
    for i,p in enumerate(typed_array(blob,at+32,32,0x808052B0)):
        flags=struct.unpack_from('<I',blob,p)[0]
        assert not any(blob[p+4:p+32])
        children.append(dict(ordinal=i,offset=p,raw_flags=f'{flags:08X}',optional_808052B1_null=True,property_808052B9_array_empty=True))
    assert len(children)==7
    globals_record=dict(tag='80AA2144',sha256=hashlib.sha256(blob).hexdigest(),rows=len(rows),ordinal=ordinal,offset=at,
      inventory=1345867570,pattern_global='5F4547AC',content_group='28D37E2A',translator='CCC737C4',namespace='811C9DC5',
      optional_808052B1_null=True,typed_children=children,additional_modifier_reference_recovered=False,
      flags_semantics_assigned=False)
    blob=(GLOBAL/'80C0C0E3.bin').read_bytes();rows=typed_array(blob,8,24,0x8080870F)
    matches=[(i,p) for i,p in enumerate(rows) if struct.unpack_from('<I',blob,p)[0]==0x5F4547AC]
    assert len(matches)==1;ordinal,at=matches[0];assert struct.unpack_from('<I',blob,at+8)[0]==0xFFFFFFFF
    assignments_record=dict(tag='80C0C0E3',sha256=hashlib.sha256(blob).hexdigest(),rows=len(rows),ordinal=ordinal,offset=at,
      pattern_global='5F4547AC',entity_tag64=f'{struct.unpack_from("<Q",blob,at+16)[0]:016X}',entity='80CED5C1',
      edge='Only original selected pattern entity; no second Tag64 in admitted 24-byte row')
    source=check_blob(_project_path(ROOT/'source/raw/80CEDE09.bin'));base=18704;assert struct.unpack_from('<I',source,base+4)[0]==0x80802A9B
    interface_at=0x52E0
    assert interface_at+struct.unpack_from('<q',source,interface_at)[0]==base
    assert struct.unpack_from('<I',source,interface_at+8)[0]==0x80CEA560
    assert struct.unpack_from('<I',source,interface_at+12)[0]==0
    assert not any(source[interface_at+16:interface_at+32])
    # Reciprocal source metadata in the entity owns this typed interface; the
    # serialized interface has accessor backlink/owner in the runtime payload.
    accessor=check_blob(EXPORTED/'80CEA560.bin');desc=decode_interface_accessor(accessor)
    assert (desc['definition_interface'],desc['instance_interface'])==('80802BBB','80802C2F')
    reg=next(r for r in registrations(native,0x93F78C,0x9414D3) if r['descriptor']==schemas.schema('80802A9B')['native_identities'][0]['descriptor'])
    entries=[]
    for slot,e in enumerate(desc['entries']):
        assert e['owner_schema']=='80802A9B';m=reg['methods'][e['selector']]
        entries.append(dict(slot=slot,selector=e['selector'],offset=e['offset'],callback=m['callback'],signature=m['signature']))
    assert entries[0]['callback']=='0x14093f4c0'
    assert (entries[12]['selector'],entries[13]['selector'])==(29,30)
    # Execute the exact original property-index getter. The scratch object and
    # integer index are fixtures; results cannot prove an actual modifier link.
    oracle=ObjectOracle(native);runtime=oracle.heap+0x6000;stack=oracle.stack+0xF008;cases=[]
    for index,offset in [(0,0xE0),(1,0x118),(2,0x150),(3,0x188)]:
        u=oracle.u;u.mem_write(stack,struct.pack('<Q',oracle.stop));u.reg_write(x.UC_X86_REG_RSP,stack)
        u.reg_write(x.UC_X86_REG_RCX,runtime);u.reg_write(x.UC_X86_REG_RDX,index)
        u.emu_start(BASE+0x93F4C0,oracle.stop,count=8);actual=u.reg_read(x.UC_X86_REG_RAX)-runtime
        assert actual==offset;cases.append(dict(index=index,actual_offset=f'0x{actual:X}'))
    interface_record=dict(component='80CEDE09',sha256=hashlib.sha256(source).hexdigest(),interface_configuration_offset=interface_at,
      accessor='80CEA560',accessor_sha256=hashlib.sha256(accessor).hexdigest(),definition_interface=desc['definition_interface'],
      instance_interface=desc['instance_interface'],methods=entries,original_property_getter_cases=cases,
      source_external_scale=struct.unpack_from('<f',source,base+0xCE8)[0],
      setter_exposed_in_this_weapon=True,setter_invocation_or_magnitude_recovered=False)
    # These are the actual selected inventory metadata rows, not an invented
    # native enum or a replacement magnitude for the missing runtime binding.
    assert fields(native,schema_records['80807387'])==[
      dict(name_hash='EB6220DE',schema='8080ADE1',offset='0x8')]
    assert fields(native,schema_records['8080ADE1'])==[
      dict(name_hash='D347BF95',schema='8080ADE3',offset='0x8'),
      dict(name_hash='61881672',schema='8080ADE2',offset='0x10')]
    plug_fields=fields(native,schema_records['808073A1'])
    assert plug_fields[-2:]==[
      dict(name_hash='E4FF364E',schema='8080ADE1',offset='0x130'),
      dict(name_hash='E2CDE6AA',schema='8080ADE1',offset='0x148')]
    plug_root=_project_path(ROOT/'source/gameplay_plugs')
    manifest=json.loads((plug_root/'manifest.json').read_text(encoding='utf-8-sig'))
    map_record=manifest['sandbox_perk_map'];table=(plug_root/'raw'/(map_record['tag']+'.bin')).read_bytes()
    assert hashlib.sha256(table).hexdigest()==map_record['sha256'].lower()
    perk_rows=[]
    for inventory,expected_indices in [(1853177948,[506,507]),(3755070117,[505,508,509,4765])]:
        record=next(p for p in manifest['plugs'] if p['inventory_hash']==inventory)
        data=(plug_root/'raw'/(record['tag']+'.bin')).read_bytes()
        assert hashlib.sha256(data).hexdigest()==record['sha256'].lower()
        original=decode_gameplay_plug(data,record['stats_perks_offset'],table)
        assert [p['perk_index'] for p in original]==expected_indices
        entries=[]
        for p in original:
            at=p['inventory_row_offset'];assert not any(data[at+4:at+32])
            entries.append(dict(perk_index=p['perk_index'],source_offset=at,sandbox_hash=f"{p['sandbox_hash']:08X}",
              map_second_i32=p['damage_type_index'],map_flags=p['map_flags'],typed_8080ADE1_all_zero=True,
              runtime_effect_binding_recovered=False))
        # Admit the ResourcePointer by the source root, then its current schema.
        # Charm does not expose the two newly admitted 24-byte payloads.
        plug_pointer_at=0x40;plug_at=plug_pointer_at+struct.unpack_from('<q',data,plug_pointer_at)[0]
        assert plug_at==408 and struct.unpack_from('<I',data,plug_at-4)[0]==0x808073A1
        hidden=[]
        for offset in [0x130,0x148]:
            at=plug_at+offset;assert not any(data[at:at+24])
            hidden.append(dict(source_offset=at,definition_offset=f'0x{offset:X}',schema='8080ADE1',all_zero=True))
        perk_rows.append(dict(inventory=inventory,tag=record['tag'],sha256=record['sha256'],entries=entries,
          plug_808073A1_hidden_payloads=hidden))
    runtime_caches=[dict(rva=f'{at:08X}',raw_u64=f'{struct.unpack_from("<Q",native.image,at)[0]:016X}')
      for at in [0x31903C0,0x318FFA0,0x31900A0,0x3019600]]
    assert all(r['raw_u64']=='0000000000000000' for r in runtime_caches)
    report=dict(schema=1,current_image_sha256=native.sha256,latest_root=str(ROOT),global_record=globals_record,
      assignments_record=assignments_record,source_interface=interface_record,current_compiler_metadata=schema_records,
      selected_perk_rows=perk_rows,original_10BAC70_dynamic_resource_cache_values=runtime_caches,
      inventory_perk_index_to_runtime_perk_dispatch_recovered=False,
      native_max_rate_recovered=False,production_max_rate_changed=False,
      scope='Actual selected source rows and mapped interface, not full native actor/perk execution')
    (OUT/'selected-context-proof.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print('PASS: selected global/assignment, 7 typed null children, 19 interface methods, 4 original getter cases, 6 original perk rows, 4 hidden null payloads, 4 uninitialized snapshot resource caches; native maximum not recovered')

if __name__=='__main__':run()

