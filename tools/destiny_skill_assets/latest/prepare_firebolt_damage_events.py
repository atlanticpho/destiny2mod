"""Close Firebolt's selected factory and its two different terminal9 resources.

Only the already selected C2FCC0/C2FCAC/C2FCAB creation path is followed.
This source contract does not admit unknown factory inputs or convert native
health units to Minecraft health. Accepted source_run3 visual bytes stay fixed.
"""
import json
import sqlite3
import struct
from pathlib import Path

import prepare_solar_grenade_field_owner as base
from audit_solar_collision_sources import typed_array, pin
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex, BASE
from hud_transition import decode_scalar_curve
from source_named_fields import decode_interface_accessor
from trace_player import resource

SOURCE=Path('E:/A2/firebolt_source_20261016_run1')
ROOT=base.ROOT


def resolved(data, at, db):
    direct, flags, hash64=struct.unpack_from('<IIQ',data,at)
    if flags&1 and direct!=0xffffffff:
        return direct
    rows=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{hash64:016X}',))))
    if len(rows)!=1 or rows[0][1]!=0x80809ad8:
        raise ValueError(('Unclosed exact Firebolt factory reference',hex(at),rows))
    return rows[0][0]


def creation_factory(data, at, schemas, db):
    """29D3 starts with a typed29D8 array, followed by its base prefab ref."""
    children=typed_array(data,at,schemas)
    assert children['element_schema']=='808029D8'
    assert children['element_declared_size']==0x90
    result=dict(offset=at,base_wrapper=f'{resolved(data,at+0x28,db):08X}',children=[])
    for row in children['rows']:
        p=row['offset']
        result['children'].append(dict(offset=p,source_raw=data[p:p+0x90].hex(),
            mode0=data[p],wrapper=f'{resolved(data,p+0x80,db):08X}',
            conditional_input_boundary='18145C0 filters actual native actor kinds and row+60 before BC8D40 selects a target. Native category mapping for MC actors remains unresolved.'))
    return result


def main():
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    projectile=Path('E:/A2/solar_seven_grenade_owners_20261013_run1/raw/80C2FCC0.bin')
    wrapper=projectile.read_bytes()
    components=[base.u32(wrapper,at)for at in base.array(wrapper,8,12)]
    assert 0x80c2fcac in components and 0x80c2fd21 not in components
    factory_path=SOURCE/'convergence_components/raw/80C2FCAC.bin'
    factory=factory_path.read_bytes();assert resource(factory,24)==(0x808029a4,0x6d0)
    _,body=resource(factory,24)
    kind,specific=resource(factory,body+0x180)
    assert kind==0x808029a3
    query_factory=creation_factory(factory,specific+0x70,schemas,db)
    assert query_factory['base_wrapper']=='80C2FCFB'
    assert [r['wrapper']for r in query_factory['children']]==['80C2FD1F']
    parent=Path('E:/A2/solar_seven_grenade_components_20261013_run1/raw/80C2FCAB.bin')
    pd=parent.read_bytes();_,pb=resource(pd,24)
    group=typed_array(pd,pb+0x300,schemas)['rows'][0]['offset']
    action=typed_array(pd,group+0x50,schemas)['rows'][1]['offset']
    terminal=next(r['offset']for r in typed_array(pd,action+0x218,schemas)['rows']if pd[r['offset']+8]==14)
    assert resource(pd,terminal)[0]==0x808029d3
    contact_factory=creation_factory(pd,resource(pd,terminal)[1],schemas,db)
    assert contact_factory['base_wrapper']=='80C2FCFB'
    assert [r['wrapper']for r in contact_factory['children']]==['80C2FD1F']
    child_wrapper=SOURCE/'convergence_wrappers/raw/80C2FD1F.bin'
    cw=child_wrapper.read_bytes()
    assert 0x80c2fd01 in [base.u32(cw,at)for at in base.array(cw,8,12)]
    events=[]
    for name,controller,tag,damage in (
        ('parent_contact',parent,'80C2FCAB','80C2FCA9'),
        ('derived_bolt_contact',SOURCE/'convergence_components_new/raw/80C2FD01.bin','80C2FD01','80C2FCFF')):
        data=controller.read_bytes();assert resource(data,24)[0]==0x80802aa1
        bo=resource(data,24)[1]
        assert base.u32(data,bo+0x1d0)==int(damage,16)
        terminals=[]
        for g in typed_array(data,bo+0x300,schemas)['rows']:
            ga=g['offset']
            for a in typed_array(data,ga+0x50,schemas)['rows']:
                aa=a['offset']
                for row in typed_array(data,aa+0x218,schemas)['rows']:
                    p=row['offset']
                    if data[p+8]!=9:continue
                    _,at=resource(data,p)
                    assert base.u32(data,at+8)==0xffffffff
                    terminals.append(dict(group=f'{base.u32(data,ga+0x10):08X}',action=f'{base.u32(data,aa+0x10):08X}',
                        terminal_offset=p,payload_offset=at,dispatch=9,fallback_definition_offset='1D0'))
        assert terminals
        cp=SOURCE/'damage_run1/direct/raw'/(damage+'.bin')
        cb=cp.read_bytes();assert resource(cb,24)==(0x80803f70,0xe0)
        payloads=[]
        for row in typed_array(cb,0xe0+0xb0,schemas)['rows']:
            schema,at=resource(cb,row['offset'])
            payloads.append(dict(schema=f'{schema:08X}',offset=at,
                raw=cb[at:at+schemas.schema(schema)['declared_value_size']].hex()))
        expected='80803FC7'if name=='parent_contact'else'80803FB6'
        assert [r['schema']for r in payloads]==[expected]
        events.append(dict(role=name,controller=tag,controller_source=pin(controller),component=damage,
            component_source=pin(cp),component_raw=cb.hex(),terminals=terminals,payloads=payloads,
            native_source14_bits=f'{base.u32(cb,0xe0+0x14):08X}',native_source18_bits=f'{base.u32(cb,0xe0+0x18):08X}',
            health_boundary='Source3F70 scalar bits are preserved, not interpreted as Minecraft health. Child MC health5/scorch15 remain explicit adapters. This change adds no parent health event on the ordinary LivingEntity path. The existing Barricade generic direct-damage path remains outside this delivery scope; its native recipient category and event timing mapping are still open.'))
    curves=[]
    for off in (0x188,0x1e8,0x248,0x2a8,0x308,0x368):
        curve=decode_scalar_curve(factory,body+off+0x10,'latest',input_names=['caller','bound'])
        curves.append(dict(definition_offset=hex(off),curve=curve))
    accessors=[]
    for cp in sorted((SOURCE/'damage_run1/accessors/raw').glob('*.bin')):
        accessors.append(dict(tag=cp.stem,source=pin(cp),declaration=decode_interface_accessor(cp.read_bytes())))
    expected={
        0xbde54b:'test byte ptr [rdi + 0x358], 4',0xbde577:'call 0x140bd3950',
        0xbd3a0a:'mov r12d, dword ptr [rcx + 8]',0xbd3a1b:'cmp r12d, -1',
        0xbd3a40:'mov r12d, dword ptr [rdi + r13 + 0x1d0]',
        0xbd4846:'call 0x140bf22d0',0xbf2333:'cmp dword ptr [r8], 0',
        0xbf25d8:'mov ebx, dword ptr [rbx + 0x28]',
        0xbf2dcc:'mov rdx, qword ptr [r9 + 8]',0xbf2ddc:'lea rcx, [rax + rax*8]',
        0xbf2de0:'shl rcx, 4',0xbf2fcf:'call 0x141814850',
        0xbf2ff2:'cmp dword ptr [rdi + 0x80], -1',0xbf3040:'mov eax, dword ptr [rdi + 0x80]',
        0xbf3150:'call 0x141813740',0x181495f:'call 0x140bc8d40',
        0xbc8f36:'call 0x1416d6fe0',0xbc902c:'comiss xmm7, xmm6'}
    readers=[]
    for at,want in expected.items():
        ins=next(native.md.disasm(native.image[at:at+15],BASE+at,count=1))
        got=ins.mnemonic+' '+ins.op_str
        assert got==want,(hex(at),got,want)
        readers.append(dict(rva=f'{at:08X}',instruction=got,bytes=ins.bytes.hex()))
    result=dict(schema=1,inventory_hash=2202441959,native_image_sha256=native.sha256,
        actual_parent_wrapper=pin(projectile),selected_query_component=pin(factory_path),
        actual_factory=query_factory,same_contact_action_factory=contact_factory,child_wrapper=pin(child_wrapper),
        independent_damage_events=events,native_factory_curves=curves,accessors=accessors,readers=readers,
        supersedes='C2FD1F called a separate unselected terminal payload. It is a row child of the same29D3 creation action, also owned by the actual C2FCAC target factory.',
        MC_integration=dict(terminal='Actual swept distinct-target bolt contact ->ownC2FCFF event; once per child target.',
            preserve='Accepted source_run3 visual bytes, MC target cap3, scan delay8, child speed.75/lifetime12 and health5/scorch15.',
            no_native_work29_sphere=True),
        remaining=['C2FCAC two3+bound expressions require their actual graph inputs; fixed3 remains an MC basic choice, not a restored native constant.',
            'Native actor category/predicate mapping, original group event producer, target/creation timing inputs and complete3F70 status application remain unresolved.',
            'The MC once-delivery guard does not manufacture the complete native target358 snapshot.'],
        visual_payload_modified=False,real_paid_cast_test_run=False)
    out=ROOT/'src/main/resources/data/destiny2mod/native_firebolt_grenade_damage_event.json'
    out.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(dict(contract=pin(out),events=[(r['role'],r['component'])for r in events],
        factory_base=query_factory['base_wrapper'],factory_children=[r['wrapper']for r in query_factory['children']],native_reader_checks=len(readers)))


if __name__=='__main__':main()
