"""Trace a current original target-FX query to a target-associated message.

This proves the shared player query's nonempty resource and copy instructions.
It does not prove that Eyes of Tomorrow selects the source action-context key.
Do not install this shared override as Eyes FX without that selection proof.
Eyes' separate own nonempty default is proved by audit_eyes_default_marker_current;
shared override selection is not a prerequisite for converting that own default.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
import unicorn.x86_const as x

from audit_bow_factory_source_callers_current import declared_fields
from current_native_schema_index import CurrentSchemaIndex
from decode_action_selectors import fnv
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_damage_labels import typed_rows
from source_fire_effects import sequence_nodes
from source_motion import component_body, read, sha, write
from source_named_fields import decode_class, decode_interface_accessor
from source_render_globals import package_identity

BLOCKS=((0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),
        (0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66))
ENTITY_SHA='df163a5816b886d662d9b693e8f75a2928fea4268e058b9bf5c5ef08a3799454'


def checked(folder,tag):
    path=_project_path(Path(folder))/(tag+'.bin');data=path.read_bytes()
    if sha(data)!=read(path.with_suffix('.json'))['sha256'].lower():
        raise ValueError('Current raw SHA differs: '+tag)
    return data


def ability_defaults(root, schemas):
    """Prove the authored shared ability row, without assigning it to Eyes.

    Package BScript components store the definition body first in the outer
    pointer, while that body's header references the instance body. Validate
    the schema *before* both bodies to avoid reversing their meanings.
    """
    raw=_project_path(root/'eyes-target-action-key-producer/raw')
    player_raw=_project_path(root/'eyes-ability-source/raw')
    definition=decode_class(checked(raw,'80C0D76D'))
    player_definition=decode_class(checked(player_raw,'80C0D76C'))
    if definition['name']!='sandbox.sandbox_configuration.c_sandbox_configuration_definition':
        raise ValueError('Current shared ability class differs')
    if player_definition['name']!='players.player_datum.c_player_datum_definition':
        raise ValueError('Current player datum class differs')
    sources={tag:checked(folder,tag) for tag,folder in
             (('80C0D76F',raw),('80C0D775',player_raw))}
    bodies={}
    for tag,definition_schema,instance_schema in (
        ('80C0D76F',0x80C0D76D,0x80C0D76E),
        ('80C0D775',0x80C0D76C,0x80C0D76B)):
        data=sources[tag];body,actual=component_body(data)
        owner,instance,back=struct.unpack_from('<IIQ',data,body)
        if actual!=definition_schema or (owner,instance)!=(int(tag,16),instance_schema):
            raise ValueError('Current BScript definition/instance body differs: '+tag)
        if struct.unpack_from('<I',data,back-4)[0]!=instance_schema:
            raise ValueError('Current BScript reciprocal instance schema differs: '+tag)
        if struct.unpack_from('<IIQ',data,back)!=(owner,definition_schema,body):
            raise ValueError('Current BScript reciprocal definition reference differs: '+tag)
        bodies[tag]=dict(definition_body=body,definition_schema=f'{actual:08X}',
                         instance_body=back,instance_schema=f'{instance:08X}')
    field=definition['fields']['abilities']
    if (field['schema'],field['offset'])!=('80802091',16):
        raise ValueError('Current authored ability array field differs')
    data=sources['80C0D76F'];array_at=bodies['80C0D76F']['definition_body']+field['offset']
    element=schemas.schema('80802F9A')
    if element['declared_value_size']!=24:
        raise ValueError('Current authored ability element size differs')
    if not any(f['name_hash']=='A8BC8DA5' and f['offset']==8 and f['schema']=='80809F78'
               for f in declared_fields(schemas,'80802F9A')):
        raise ValueError('Current authored ability modifier member differs')
    rows=[]
    for index,at in enumerate(typed_rows(data,array_at,24,0x80802F9A)):
        mods=[f'{struct.unpack_from("<I",data,p)[0]:08X}'
              for p in typed_rows(data,at+8,4,0x80800070)]
        rows.append(dict(index=index,offset=at,opaque_key_bytes=data[at:at+8].hex(),
                         modifier_keys=mods))
    if len(rows)!=109 or rows[74]['opaque_key_bytes']!='0bcaa5bd89fbb323':
        raise ValueError('Current authored ability row identity/count differs')
    if rows[74]['modifier_keys']!=['8136C08E','8626D0F0','237ACD7B','68EE13F9','863AFAA0','BEF8CFC2']:
        raise ValueError('Current authored ability target modifier group differs')
    field=player_definition['fields']['abilities_configuration']
    if (field['schema'],field['offset'])!=('8080004A',40):
        raise ValueError('Current player ability configuration field differs')
    player=sources['80C0D775'];at=bodies['80C0D775']['definition_body']+field['offset']
    if struct.unpack_from('<IIQ',player,at)!=(0x80C0D76F,0x80802091,array_at):
        raise ValueError('Current player shared ability configuration reference differs')
    debug_field=player_definition['fields']['preset_debug_builds']
    debug_schema=schemas.schema('8080601C');width=debug_schema['declared_value_size']
    debug=typed_rows(player,bodies['80C0D775']['definition_body']+debug_field['offset'],width,0x8080601C)
    hits=[];needle=data[rows[74]['offset']:rows[74]['offset']+4];position=0
    while (position:=player.find(needle,position))>=0:
        owners=[i for i,start in enumerate(debug) if start<=position<start+width]
        hits.append(dict(offset=position,preset_debug_build_rows=owners));position+=1
    if len(debug)!=90 or len(hits)!=4 or any(len(h['preset_debug_build_rows'])!=1 for h in hits):
        raise ValueError('Current player key references are no longer limited to debug builds')
    return dict(sources={tag:dict(sha256=sha(data),**bodies[tag]) for tag,data in sources.items()},
        declaration_classes=dict(abilities=definition['name'],player=player_definition['name']),
        abilities_array_offset=array_at,ability_element=element,ability_rows=rows,
        player_configuration_reference_offset=at,preset_debug_build_count=len(debug),
        preset_debug_key_references=hits,key_value_semantics_proved=False,
        source_default_configuration_connected=True,eyes_selected_ability_proved=False)


def run(root,out):
    root=_project_path(Path(root));native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    current=package_identity('E:/SteamLibrary/steamapps/common/Destiny 2')
    if current!=read(_project_path(root/'source/source_version.json')):
        raise ValueError('Current Steam/package identity changed; refresh source')
    shared=_project_path(root/'eyes-query-source/raw');fx=_project_path(root/'eyes-target-fx-source/raw')
    source=checked(shared,'80C2E79B')
    accessor=decode_interface_accessor(checked(shared,'80C36A9F'))
    if accessor['definition_interface']!='80803883' or [r['selector'] for r in accessor['entries'][:3]]!=[1,2,3]:
        raise ValueError('Current query interface changed')
    entity=(_project_path(root/'eyes-target-action-schema-refs/raw/80C2E79F.bin')).read_bytes()
    if sha(entity)!=ENTITY_SHA:
        raise ValueError('Current shared action entity differs')
    selected=[]
    for at in typed_rows(entity,24,56,0x80809A8F):
        a=struct.unpack_from('<IIQII',entity,at);b=struct.unpack_from('<IIQII',entity,at+24)
        if (a[0],a[1],a[2],b[0],b[1],b[2])==(0x80C39E33,0x80809A9F,0x4900,0x80C2E79B,0x80803883,0xDC8):
            selected.append(dict(offset=at,from_component='80C39E33',from_property=0x4900,
                to_component='80C2E79B',to_property=0xDC8,definition_interface='80803883'))
    if len(selected)!=1:raise ValueError('Current shared action query binding changed')
    base_fields=declared_fields(schemas,'80802E05')
    if not any(r['name_hash']=='D5C42F5B' and r['offset']==0x870 for r in base_fields):
        raise ValueError('Current inherited action query field differs')
    if struct.unpack_from('<IIQ',source,0xC0)!=(0x80C2E79B,0x80803387,0xD80):
        raise ValueError('Current shared query reciprocal runtime header differs')
    if struct.unpack_from('<IIQ',source,0xD80)!=(0x80C2E79B,0x80803386,0xC0):
        raise ValueError('Current shared query reciprocal definition header differs')
    if struct.unpack_from('<I',source,0x2B0)[0]!=20:
        raise ValueError('Current shared query action count differs')
    rows=[]
    for index in range(20):
        runtime=0x330+index*64;configuration=struct.unpack_from('<Q',source,runtime+8)[0]
        relative=struct.unpack_from('<q',source,configuration+0x30)[0]
        modifier=configuration+0x30+relative
        rows.append(dict(index=index,runtime_offset=runtime,configuration_offset=configuration,
            action_key=f'{struct.unpack_from("<I",source,configuration+0x10)[0]:08X}',
            modifier_offset=modifier,modifier_schema=f'{struct.unpack_from("<I",source,modifier-4)[0]:08X}'))
    row=rows[19]
    if (row['action_key'],row['modifier_schema'],row['modifier_offset'])!=('863AFAA0','80803390',0x1D98):
        raise ValueError('Current target-FX modifier changed')
    typed=source[0x1DB0:0x1DC0]
    if struct.unpack('<IIQ',typed)!=(0xFFFFFFFF,0,0x1E38A9CCE5B30000):
        raise ValueError('Current original target-FX typed16 differs')
    resolved=read(_project_path(root/'eyes-target-fx-source/resolved64.json'))
    if resolved!=[dict(hash64='1E38A9CCE5B30000',target='80C2E9FC')]:
        raise ValueError('Current Hash64Map target differs')
    target=checked(fx,'80C2E9FC')
    members=[struct.unpack_from('<I',target,p)[0] for p in typed_rows(target,8,12,0x80809ACD)]
    if members!=[0x80C3B8AF,0x80C3A256]:raise ValueError('Current target entity ownership changed')
    marker=checked(fx,'80C3B8AF');sequence=checked(fx,'80C3A256')
    if struct.unpack_from('<IIQ',marker,0xC0)!=(0x80C3B8AF,0x808032CA,0x108):
        raise ValueError('Current marker runtime/config reciprocal header differs')
    message_key=struct.unpack_from('<I',marker,0x108+0x70)[0]
    if message_key!=0xC966A857:raise ValueError('Current target-associated message key differs')
    if fnv('marked_target')!=f'{message_key:08X}':raise ValueError('Original message name hash differs')
    nodes=sequence_nodes(sequence)
    if [r['schema'] for r in nodes]!=['808091E3','80803247']:
        raise ValueError('Current marker sequence work differs')
    marker_interface=decode_interface_accessor(checked(fx,'80C3B8AE'))
    if marker_interface['entries']!=[dict(offset=64,owner_schema='808032C9',selector=1)]:
        raise ValueError('Current marker interface selector differs')
    identities={t:schemas.schema(t) for t in ('80803386','80803390','80803832','808032C9','80802E1A')}
    registry=[r for a,b in BLOCKS for r in registrations(native,a,b)]
    regs={t:next(r for r in registry if r['descriptor'] in
        {i['descriptor'] for i in identities[t]['native_identities']})
        for t in ('80803386','80803832','808032C9')}
    if [regs['80803832']['methods'][i]['callback'] for i in (2,3)]!=['0x1402c5590','0x1402c5b90']:
        raise ValueError('Current original query methods differ')
    if regs['80803386']['methods'][1]['callback']!='0x1417f3560':
        raise ValueError('Current original target-FX modifier consumer differs')
    if regs['808032C9']['methods'][1]['callback']!='0x141828260':
        raise ValueError('Current original marker consumer differs')
    expected={0x17F37BC:'movups xmmword ptr [rcx + r9 + 0x48], xmm0',
        0x4D45EF:'movups xmmword ptr [rbx + 0xac0], xmm0',
        0x18283C2:'mov ecx, dword ptr [r13 + 0x70]',
        0x18283C6:'mov dword ptr [rbx + 0xc], ecx',
        0x18283DC:'movups xmmword ptr [rbx + 0x10], xmm0'}
    for address,assembly in expected.items():
        ins=next(native.md.disasm(native.image[address:address+16],BASE+address))
        if ins.mnemonic+' '+ins.op_str!=assembly:raise ValueError(f'Original consumer changed: {address:X}')
    u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(BASE,(len(native.image)+4095)&~4095);u.mem_write(BASE,native.image)
    heap,query,tracker,stack=0x60000000,0x60004000,0x60006000,0x60009000
    u.mem_map(heap,0x10000);u.mem_write(heap,source)
    for reg,value in ((x.UC_X86_REG_R10,heap+row['configuration_offset']),
        (x.UC_X86_REG_R8,row['modifier_offset']-row['configuration_offset']-0x30),
        (x.UC_X86_REG_RCX,query),(x.UC_X86_REG_R9,0),
        (x.UC_X86_REG_RBP,stack),(x.UC_X86_REG_RSP,stack-0x100)):
        u.reg_write(reg,value)
    u.emu_start(BASE+0x17F3784,BASE+0x17F37C2,count=100)
    copied=bytes(u.mem_read(query+0x48,16))
    if copied!=typed:raise AssertionError('Original target-FX typed16 copy differs')
    u.reg_write(x.UC_X86_REG_R14,query+0x48);u.reg_write(x.UC_X86_REG_RBX,tracker)
    u.emu_start(BASE+0x4D45EB,BASE+0x4D45F6,count=10)
    if bytes(u.mem_read(tracker+0xAC0,16))!=typed:raise AssertionError('Original tracker override copy differs')
    for address in (0x429130,0x1867670,0xB040C0,0x2C5590,0x2C5B90,0x17F3560,0x4D4520,0x4D1D60,0x1828260):
        if native.entry(address):native.dump(address,_project_path(root/f'native/target-marker-proof-{address:08X}.asm'))
    defaults=ability_defaults(root,schemas)
    proof=dict(status='PASS_SHARED_QUERY_ONLY',current_source=current,native_image_sha256=native.sha256,
        shared_ability_defaults=defaults,
        shared_entity=dict(tag='80C2E79F',sha256=sha(entity)),binding=selected[0],action_rows=rows,
        modifier=dict(**row,typed16_hex=typed.hex(),hash64='1E38A9CCE5B30000',resolved_entity='80C2E9FC'),
        resources={t:dict(sha256=sha(checked(fx,t))) for t in ('80C2E9FC','80C3B8AF','80C3A256')},
        actual_native_copy=dict(query_segment='017F3784..017F37C2',override_segment='004D45EB..004D45F6',
            no_copy_stubs=True,branch_selection_fixture=False),identities=identities,registrations=regs,
        marker=dict(component='80C3B8AF',native_selector=1,consumer_rva='01828260',
            emitted_message_schema='80802E1A',message_key=f'{message_key:08X}',source_key_offset=0x178,
            message_key_name='marked_target',message_key_name_fnv1_verified=True,
            key_semantics_proved=False,world_marker_hud_consumer_proved=False,
            sequence=nodes,texture_lookup_proved=False),
        eyes_action_context_selects_863AFAA0=False,ready_to_install_as_eyes_fx=False,
        initialized_destiny_runtime=False,gpu_verified=False,boundary=__doc__)
    write(out,proof);print('CURRENT_SHARED_TARGET_MARKER_OK; shared override selection unresolved; own default proved separately')
    return proof


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--root',type=Path,default=_project_path(Path('build/ntte-current-20261010')))
    p.add_argument('--out',type=Path,default=_project_path(Path('build/ntte-current-20261010/eyes-target-fx-source/current-target-marker-query.json')))
    a=p.parse_args();run(a.root,a.out)
