"""Execute current original source-type constructors in an isolated VM.

The primary immutable identity table includes Snare365C/3685/3653. This
executes their original constructor and list registration without guessing
type IDs, game handles, resource pools, actor state or gameplay timing.
Constructor completion does not mean runtime type resolution is complete.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline')]
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex, IDENTITY_COUNT
import capstone.x86_const as cx
import unicorn as un
import unicorn.x86_const as ux

IMAGE = 'build/current-native-win32-model-20261011/absent-replay/synthetic-image.bin'
IMAGE_SHA = '8c6b050cd2d96b9152d3a49fd097aef3c799a05559ae66fb3a19c5dd3f6335d4'
RANGES = ((0x1A892E0, 0x1A94E32), (0x1A94E40, 0x1A94E77), (0x14052E0, 0x140532E))


def need(condition, message):
    if not condition:
        raise ValueError(message)


def digest(raw):
    return hashlib.sha256(raw).hexdigest()


def rip_address(ins, op):
    need(op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP, 'Expected original RIP field')
    return ins.address + ins.size + op.mem.disp


def run(out):
    need(not out.exists(), 'Refusing existing output directory')
    n = CurrentNativeIndex(_project_path(PROJECT / IMAGE), expected_sha=IMAGE_SHA)
    schemas = CurrentSchemaIndex(n)
    instructions, functions = {}, []
    for a, z in RANGES:
        rows = list(n.md.disasm(n.image[a:z], BASE + a))
        need(rows and rows[-1].address + rows[-1].size == BASE + z, 'Incomplete original instruction extent')
        need(all(row.address == (BASE + a if i == 0 else rows[i-1].address + rows[i-1].size)
                 for i, row in enumerate(rows)), 'Noncontiguous original decoding')
        instructions.update((row.address, row) for row in rows)
        functions.append(dict(start_rva=f'{a:08X}', end_rva_exclusive=f'{z:08X}',
                              bytes=z-a, sha256=digest(n.image[a:z]), unwind_entry=n.entry(a)))
    constructor = [instructions[BASE + a] for a in (0x1A892E0, 0x1A892E7)]
    low, high = [rip_address(row, row.operands[1]) for row in constructor]
    need((high-low) == IDENTITY_COUNT*0x20, 'Original descriptor constructor count differs')
    count_ins, table_ins = instructions[BASE+0x14052E0], instructions[BASE+0x14052E7]
    count_address = rip_address(count_ins, count_ins.operands[1])
    table_address = rip_address(table_ins, table_ins.operands[1])
    count_before = struct.unpack_from('<i', n.image, count_address-BASE)[0]
    need(count_before == 0, 'Seed is not the audited cold registration-list context')
    allowed_writes = [(low,high), (count_address,count_address+4), (table_address,table_address+16)]
    for a,z in RANGES:
        for ins in n.md.disasm(n.image[a:z],BASE+a):
            if ins.mnemonic == 'mov' and ins.operands[0].type == cx.X86_OP_MEM and ins.operands[0].mem.base == cx.X86_REG_RIP:
                address = rip_address(ins,ins.operands[0]);allowed_writes.append((address,address+ins.operands[0].size))
            if ins.group(cx.X86_GRP_JUMP) or ins.group(cx.X86_GRP_CALL):
                need(ins.operands[0].type == cx.X86_OP_IMM and ins.operands[0].imm in instructions,
                     'Unadmitted original control-flow target')
    targets = {}
    for tag in (0x8080365C,0x80803685,0x80803653):
        row=schemas.schema(tag);identities=row['native_identities']
        need(len(identities)==1 and identities[0]['identity_group']=='primary_native_3423','Ambiguous Snare source identity')
        descriptor=int(identities[0]['descriptor'],16)
        need(low<=descriptor<high and (descriptor-low)%0x20==0,'Snare descriptor outside actual constructor interval')
        targets[f'{tag:08X}']=dict(source_schema=row,descriptor_before_hex=n.image[descriptor-BASE:descriptor-BASE+32].hex())
    vm=un.Uc(un.UC_ARCH_X86,un.UC_MODE_64)
    vm.mem_map(BASE,len(n.image));vm.mem_write(BASE,n.image)
    stack,stop=0x200000000,0x200020000
    vm.mem_map(stack,0x20000);vm.mem_map(stop,4096)
    sp=stack+0x10000-8;vm.mem_write(sp,struct.pack('<Q',stop));vm.reg_write(ux.UC_X86_REG_RSP,sp)
    visits,writes=Counter(),[]
    def code(machine,address,size,_):
        need(address in instructions and size==instructions[address].size,'Unknown original instruction')
        visits[f'{address-BASE:08X}']+=1
    def write(machine,access,address,size,value,_):
        if stack<=address and address+size<=stack+0x20000:return
        need(any(a<=address and address+size<=z for a,z in allowed_writes),'Unadmitted constructor write')
        writes.append(dict(rva=f'{address-BASE:08X}',bytes=size,
                           instruction_rva=f'{machine.reg_read(ux.UC_X86_REG_RIP)-BASE:08X}'))
    def invalid(machine,access,address,size,value,_):
        raise ValueError(f'Unprovided original memory {address:X}+{size}')
    vm.hook_add(un.UC_HOOK_CODE,code);vm.hook_add(un.UC_HOOK_MEM_WRITE,write);vm.hook_add(un.UC_HOOK_MEM_INVALID,invalid)
    vm.emu_start(BASE+0x1A94E40,stop,count=100000,timeout=5_000_000)
    need(vm.reg_read(ux.UC_X86_REG_RIP)==stop,'Original constructor did not return')
    image=bytes(vm.mem_read(BASE,len(n.image)))
    need(struct.unpack_from('<i',image,count_address-BASE)[0]==1,'Original list registration count differs')
    for target in targets.values():
        descriptor=int(target['source_schema']['native_identities'][0]['descriptor'],16)-BASE
        target['descriptor_after_hex']=image[descriptor:descriptor+32].hex()
        target['type_id_after_u32']=struct.unpack_from('<I',image,descriptor)[0]
        need(target['type_id_after_u32']==0xffffffff,'Original constructor sentinel differs')
    for at in range(low-BASE,high-BASE,32):
        need(struct.unpack_from('<I',image,at)[0]==0xffffffff,'Constructor did not initialize every original descriptor')
    out.mkdir(parents=True)
    (out/'constructed-image.bin').write_bytes(image)
    for a,z in RANGES:
        (out/f'{a:08X}.bin').write_bytes(n.image[a:z])
        (out/f'{a:08X}.asm').write_text('\n'.join(f'{row.address-BASE:08X}: {row.mnemonic} {row.op_str}'
            for row in n.md.disasm(n.image[a:z],BASE+a))+'\n',encoding='utf-8')
    report=dict(status='PASS_original_current_primary_type_constructor_only',
        analysis_tool_sha256=digest(_project_path(Path(__file__)).read_bytes()),input_image=dict(path=IMAGE,sha256=IMAGE_SHA),
        original_functions=functions,constructor_entry='01A94E40',descriptor_count=IDENTITY_COUNT,
        descriptor_interval=[hex(low),hex(high)],source_snare_types=targets,
        instruction_count=sum(visits.values()),instruction_visits=dict(visits),image_writes=writes,
        registration_list=dict(count_field=hex(count_address),table=hex(table_address),before_count=count_before,
            after_count=1,actual_record_hex=image[table_address-BASE:table_address-BASE+16].hex()),
        constructed_image_sha256=digest(image),original_return_reached=True,
        boundaries=dict(original_static_constructor_executed=True,original_type_ids_resolved=False,
            type_ids_assigned_by_probe=False,resource_handle_pool_fabricated=False,actual_game_order_proved=False,
            actor_or_live_game_initialized=False,skill_selection_or_events_verified=False,
            host_game_or_DLL_execution=False,MOD_or_user_assets_modified=False),
        next_boundary='Original compiler/source registration must resolve the FFFFFFFF sentinel before typed runtime modifier execution. No source schema ID is substituted as a runtime type ID.')
    (out/'type_constructor_receipt.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({k:report[k] for k in ('status','descriptor_count','instruction_count','constructed_image_sha256','next_boundary')},indent=2))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',required=True,type=Path)
    run(parser.parse_args().out.resolve())
