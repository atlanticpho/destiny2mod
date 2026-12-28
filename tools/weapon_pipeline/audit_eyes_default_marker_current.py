"""Prove Eyes' current nonempty default target entity and message receiver.

This does not claim the target entity's graphical renderer is converted. Its
95B1 script is a namespace provider, not an identified graphical emitter. The
original bounded typed16 branch executes without replacing any instruction or
callee; target acquisition, spawning, scheduling and rendering are outside it.
The target-list writer checks below prove original data movement, not a final
texture/material/primitive consumer or the own default emitting marked_target.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
import unicorn.x86_const as x

from audit_target_marker_query_current import BLOCKS, checked
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_damage_labels import typed_rows
from source_motion import component_body, read, sha, write
from source_named_fields import decode_interface_accessor
from source_render_globals import package_identity


def run(root, out):
    root=_project_path(Path(root));raw=_project_path(root/'eyes-default-target-fx/raw')
    current=package_identity('E:/SteamLibrary/steamapps/common/Destiny 2')
    if current!=read(_project_path(root/'source/source_version.json')):
        raise ValueError('Current package identity changed; refresh source')
    n=CurrentNativeIndex();schemas=CurrentSchemaIndex(n)
    tracker=checked(raw,'80CED584');body,kind=component_body(tracker)
    if (body,kind)!=(0x13C8,0x80802B5F):
        raise ValueError('Current tracker definition body/schema differs')
    if struct.unpack_from('<IIQ',tracker,body)!=(0x80CED584,0x80802B63,0xC0):
        raise ValueError('Current tracker definition/instance pair differs')
    if struct.unpack_from('<I',tracker,0xBC)[0]!=0x80802B63:
        raise ValueError('Current tracker reciprocal instance schema differs')
    if struct.unpack_from('<IIQ',tracker,0xC0)!=(0x80CED584,0x80802B5F,body):
        raise ValueError('Current tracker reciprocal definition reference differs')
    typed=tracker[body+0x280:body+0x290]
    if struct.unpack('<IIQ',typed)!=(0xFFFFFFFF,0,0x03BCE2EE48840000):
        raise ValueError('Current default target entity typed16 differs')
    if read(_project_path(root/'eyes-default-target-fx/resolved64.json'))!=[
            dict(hash64='03BCE2EE48840000',target='80CEEBC2')]:
        raise ValueError('Current default target Hash64Map resolution differs')
    entity=checked(raw,'80CEEBC2')
    owners=[f'{struct.unpack_from("<I",entity,a)[0]:08X}'
            for a in typed_rows(entity,8,12,0x80809ACD)]
    if owners!=['80CEDCE6']:raise ValueError('Current default target entity ownership differs')
    component=checked(raw,owners[0]);component_at,definition=component_body(component)
    if (component_at,definition)!=(0x788,0x80809597):
        raise ValueError('Current original target component differs')
    if struct.unpack_from('<IIQ',component,component_at)!=(0x80CEDCE6,0x808095B1,0x560):
        raise ValueError('Current original target component runtime reference differs')
    weapon=checked(raw,'80CED589')
    hash_rows=typed_rows(weapon,0x40,8,0x80809AF0)
    matches=[at for at in hash_rows if struct.unpack_from('<I',weapon,at)[0]==0x27E3954E]
    if len(matches)!=1:raise ValueError('Current weapon marker receiver lookup is ambiguous')
    at=matches[0];ordinal,count=struct.unpack_from('<HH',weapon,at+4)
    declarations=typed_rows(weapon,0x50,40,0x80809AED)
    instances=typed_rows(weapon,0x60,24,0x80809AEB)
    if (ordinal,count)!=(63,0x8001):raise ValueError('Current receiver lookup range differs')
    row=declarations[ordinal];instance_row=instances[ordinal]
    if struct.unpack_from('<IIIQI',weapon,row+12)!=(0x80802B63,0x80CED584,0x80809B1F,0x1950,0x80A6D538):
        raise ValueError('Current marker receiver definition binding differs')
    if struct.unpack_from('<IIQ',weapon,instance_row)!=(0x80CED584,0x80802B63,0xC0):
        raise ValueError('Current marker receiver instance binding differs')
    accessor=decode_interface_accessor(checked(_project_path(root/'eyes-marker-listeners/raw'),'80A6D538'))
    if accessor['entries']!=[dict(offset=64,owner_schema='80802B63',selector=6)]:
        raise ValueError('Current marker receiver accessor differs')
    identity=schemas.schema('80802B63')
    registry=next(r for a,b in BLOCKS for r in registrations(n,a,b)
        if r['descriptor'] in {i['descriptor'] for i in identity['native_identities']})
    if registry['methods'][6]['callback']!='0x1404d2f30':
        raise ValueError('Current marker receiver native consumer differs')
    if struct.unpack_from('<I',tracker,body+0x1A4)[0]!=0xC966A857:
        raise ValueError('Current Eyes receiver no longer accepts marked_target')
    instruction_checks={0x4D1E61:'movzx eax, word ptr [rdx + 0x285]',
        0x4D1E68:'mov r8d, dword ptr [rdx + 0x280]',
        0x4D1E82:'mov rdx, qword ptr [rdx + 0x288]',
        0x4D1F58:'mov dword ptr [rax + 0x20], ecx',
        0x4D2FE0:'cmp dword ptr [r15 + 0xc], eax',
        0x4D30BE:'movups xmm0, xmmword ptr [r15 + 0x10]',
        0x4D3AA9:'call 0x1404d3eb0',
        0x4D43F9:'movsxd rax, dword ptr [r12 + 0x5c0]',
        0x4D4401:'lea rbx, [r12 + 0x5c8]',
        0x4D4427:'lea rdi, [rbx + 0x10]',
        0x4D444E:'movsxd rcx, dword ptr [r13 + 0x5ac0]',
        0x4D4468:'mov dword ptr [r13 + 0x5ac0], eax',
        0x4D446F:'movups xmm0, xmmword ptr [rdi]',
        0x4D447A:'movups xmm1, xmmword ptr [rdi + 0x10]',
        0x4D4487:'imul rcx, rcx, 0x270',
        0x4D4493:'movsd xmm0, qword ptr [rdi + 0x20]',
        0x4D44A6:'add rcx, 0x5ad0',
        0x4D44B0:'call 0x141825e80',
        0x1825EC2:'mov dword ptr [rsi], ebx',
        0x1825ED9:'mov dword ptr [rsi + 0x6c], eax',
        0x1825F0A:'mov byte ptr [rsi + 0x1bf], dil',
        0x1825FE1:'call 0x1402343a0',
        0x1825FEF:'call 0x141453ea0',
        0x1825FF7:'movups xmmword ptr [rsi + 0x10], xmm0',
        0x7E2B66:'imul rax, rax, 0xbc30'}
    for address,expected in instruction_checks.items():
        ins=next(n.md.disasm(n.image[address:address+16],BASE+address))
        if ins.mnemonic+' '+ins.op_str!=expected:
            raise ValueError(f'Current original instruction changed at {address:X}')
    u=Uc(UC_ARCH_X86,UC_MODE_64)
    u.mem_map(BASE,(len(n.image)+4095)&~4095);u.mem_write(BASE,n.image)
    heap,config,runtime,stack=0x60000000,0x60001000,0x60003000,0x60009000
    u.mem_map(heap,0x10000);u.mem_write(config,tracker[body:])
    stops=[]
    def stop(uc,address,size,unused):
        if address-BASE in (0x4D1EDA,0x4D2001):
            stops.append(address-BASE);uc.emu_stop()
    u.hook_add(UC_HOOK_CODE,stop)
    cases=[]
    for label,override,expected in (
        ('original_default_with_null_override',struct.pack('<IIQ',0xFFFFFFFF,0,0),typed),
        ('shared_query_override_has_priority',struct.pack('<IIQ',0xFFFFFFFF,0,0x1E38A9CCE5B30000),
             struct.pack('<IIQ',0xFFFFFFFF,0,0x1E38A9CCE5B30000)),
        ('flagged_null_override_uses_original_default',struct.pack('<IIQ',0xFFFFFFFF,1,0),typed)):
        u.mem_write(runtime+0xAC0,override);u.mem_write(stack+0x60,b'\0'*16)
        for reg,value in ((x.UC_X86_REG_RDI,runtime),(x.UC_X86_REG_RDX,config),(x.UC_X86_REG_RSP,stack)):
            u.reg_write(reg,value)
        stops.clear();u.emu_start(BASE+0x4D1E41,BASE+0x4D2002,count=100)
        actual=bytes(u.mem_read(stack+0x60,16))
        if stops!=[0x4D1EDA] or actual!=expected:
            raise AssertionError('Original default/override eligibility differs: '+label)
        cases.append(dict(case=label,typed16=actual.hex(),eligible_create_branch='004D1EDA'))
    proof=dict(status='PASS_CURRENT_EYES_DEFAULT_SOURCE_AND_BRANCH',current_source=current,
        native_image_sha256=n.sha256,
        tracker=dict(tag='80CED584',sha256=sha(tracker),definition_body=body,
            definition_schema=f'{kind:08X}',runtime_body=0xC0,runtime_schema='80802B63',
            default_typed16_offset=body+0x280,default_typed16=typed.hex(),
            hash64='03BCE2EE48840000',resolved_entity='80CEEBC2',previous_null_claim_corrected=True),
        entity=dict(tag='80CEEBC2',sha256=sha(entity),owned_components=owners),
        component=dict(tag='80CEDCE6',sha256=sha(component),definition_body=component_at,
            definition_schema='80809597',runtime_body=0x560,runtime_schema='808095B1'),
        weapon_receiver=dict(tag='80CED589',sha256=sha(weapon),name_hash='27E3954E',
            hash_map_offset=at,ordinal=ordinal,flags_and_count=count,definition_row=row,
            instance_row=instance_row,property=0x1950,accessor='80A6D538',native_selector=6,
            native_consumer='004D2F30',accepted_message_key='C966A857',
            message_key_configuration_offset=body+0x1A4,source_position_consumed=True),
        original_target_list_consumer=dict(tick='004D3940',reader='004D3EB0',
            persistent_count=0x5C0,persistent_rows=0x5C8,persistent_stride=0x40,
            anchor_in_persistent_row=0x10,writer='01825E80',
            owner_resolver=['007E2B40','0055EC30','0056D900'],
            local_player_array='03350150',local_player_stride=0xBC30,
            published_count=0x5AC0,published_rows=0x5AD0,published_stride=0x270,
            target_handle_in_published_row=0,world_anchor_in_published_row=0x10,
            anchor_resolvers=['002343A0','01453EA0'],
            full_writer_executed=False,final_graphic_reader_identified=False,
            default_entity_is_proven_graphic_emitter=False,
            own_default_emits_marked_target_proven=False),
        original_instruction_checks={f'{a:08X}':v for a,v in instruction_checks.items()},
        bounded_original_branch_cases=cases,instruction_stubs=[],
        initialized_destiny_runtime=False,full_spawn_executed=False,
        graphical_consumer_converted=False,gpu_verified=False,ready_to_install=False,boundary=__doc__)
    write(out,proof);print('CURRENT_EYES_NONEMPTY_DEFAULT_AND_RECEIVER_OK; graphical consumer still open')
    return proof


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--root',type=Path,default=_project_path(Path('build/ntte-current-20261010')))
    p.add_argument('--out',type=Path,default=_project_path(Path('build/ntte-current-20261010/eyes-default-target-fx/current-default-marker.json')))
    a=p.parse_args();run(a.root,a.out)
