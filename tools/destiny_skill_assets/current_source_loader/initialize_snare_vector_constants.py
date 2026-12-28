"""Execute four current original constant writers used by Snare3653.

Each leaf has an immutable function-pointer-table entry and exactly three
original instructions. This does not claim that game startup or a live skill
executed them; it supplies a reproducible derived image for bounded math work.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT/p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline')]
from divinity_current_native_index import BASE, CurrentNativeIndex
import unicorn as uc
import unicorn.x86_const as ux
from capstone.x86_const import X86_OP_MEM, X86_REG_RIP

IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
WRITERS = (
    (0x39690, 0x2161E88, 0x21DE330, 0x302F960, '35fa8e3c'*4),
    (0x39880, 0x2161E90, 0x21DE400, 0x302F970, 'e12e6542'*4),
    (0x397E0, 0x2161E98, 0x21DE1D0, 0x302F980, '000080bf'*4),
    (0x39820, 0x2161EB8, 0x21D61F0, 0x302F9C0, '0000003f'*4),
)


def need(v, message):
    if not v:
        raise ValueError(message)


def sha(raw):
    return hashlib.sha256(raw).hexdigest()


def rip(ins, operand):
    need(operand.type == X86_OP_MEM and operand.mem.base == X86_REG_RIP,
         'Expected original RIP memory operand')
    return ins.address + ins.size + operand.mem.disp


def run(out):
    need(not out.exists(), 'Preserve earlier evidence: output must be fresh')
    n = CurrentNativeIndex(_project_path(PROJECT/IMAGE), IMAGE_SHA)
    out.mkdir(parents=True)
    vm = uc.Uc(uc.UC_ARCH_X86, uc.UC_MODE_64)
    vm.mem_map(BASE, len(n.image), uc.UC_PROT_ALL)
    vm.mem_write(BASE, n.image)
    stack, sentinel = 0x200000000, 0x300000000
    vm.mem_map(stack, 4096)
    vm.mem_map(sentinel, 4096)
    sp = stack+2048+8
    reports = []
    for entry, table, src, dst, expected in WRITERS:
        instructions = list(n.md.disasm(n.image[entry:entry+15],BASE+entry))
        need(len(instructions) == 3 and [i.mnemonic for i in instructions] == ['movaps','movaps','ret'],
             'Original leaf instruction shape changed')
        need(instructions[-1].address+instructions[-1].size == BASE+entry+15,
             'Original leaf extent changed')
        need(n.image[entry+15] == 0xCC, 'Original leaf padding differs')
        need(struct.unpack_from('<Q',n.image,table)[0] == BASE+entry,
             'Immutable function pointer does not select this leaf')
        need(rip(instructions[0],instructions[0].operands[1]) == BASE+src and
             rip(instructions[1],instructions[1].operands[0]) == BASE+dst,
             'Original constant load/store source differs')
        need(n.image[src:src+16].hex() == expected, 'Source constant bits changed')
        old = bytes(vm.mem_read(BASE+dst,16))
        vm.mem_write(sp,struct.pack('<Q',sentinel))
        vm.reg_write(ux.UC_X86_REG_RSP,sp)
        vm.reg_write(ux.UC_X86_REG_XMM0,int.from_bytes(b'\xA5'*16,'little'))
        visits, reads, writes = [], [], []
        allowed = {i.address:i for i in instructions}
        def code(machine,address,size,_):
            need(address in allowed and size == allowed[address].size,'Unknown instruction')
            visits.append(f'{address-BASE:08X}')
        def read(machine,access,address,size,value,_):
            ip=machine.reg_read(ux.UC_X86_REG_RIP)
            need((ip==instructions[0].address and size in (8,16) and BASE+src<=address and address+size<=BASE+src+16)
                 or (ip==instructions[2].address and address==sp and size==8),
                 'Unknown original data read')
            reads.append(dict(address=hex(address),bytes=size))
        def write(machine,access,address,size,value,_):
            need(machine.reg_read(ux.UC_X86_REG_RIP)==instructions[1].address
                 and size in (8,16) and BASE+dst<=address and address+size<=BASE+dst+16,
                 'Unknown original data write')
            writes.append(dict(rva=f'{address-BASE:08X}',bytes=size,
                               instruction=f'{machine.reg_read(ux.UC_X86_REG_RIP)-BASE:08X}'))
        def invalid(machine,access,address,size,value,_):
            raise ValueError(f'Unprovided original memory {address:X}+{size}')
        hooks = [vm.hook_add(uc.UC_HOOK_CODE,code),
                 vm.hook_add(uc.UC_HOOK_MEM_READ,read),
                 vm.hook_add(uc.UC_HOOK_MEM_WRITE,write),
                 vm.hook_add(uc.UC_HOOK_MEM_INVALID,invalid)]
        vm.emu_start(BASE+entry,sentinel,count=10,timeout=1_000_000)
        for h in hooks:
            vm.hook_del(h)
        need(vm.reg_read(ux.UC_X86_REG_RIP)==sentinel and len(visits)==3,
             'Original writer did not return after three instructions')
        after = bytes(vm.mem_read(BASE+dst,16))
        read_bytes={at for x in reads if BASE+src<=int(x['address'],16)<BASE+src+16
                    for at in range(int(x['address'],16),int(x['address'],16)+x['bytes'])}
        written_bytes={at for x in writes for at in range(int(x['rva'],16),int(x['rva'],16)+x['bytes'])}
        need(after.hex()==expected and read_bytes==set(range(BASE+src,BASE+src+16))
             and written_bytes==set(range(dst,dst+16)),'Original constant output or hook byte coverage differs')
        asm='\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}' for i in instructions)+'\n'
        (out/f'{entry:08X}.asm').write_text(asm,encoding='utf-8')
        (out/f'{entry:08X}.bin').write_bytes(n.image[entry:entry+15])
        reports.append(dict(entry_rva=f'{entry:08X}',function_pointer_rva=f'{table:08X}',
                            pointer_raw8_hex=n.image[table:table+8].hex(),
                            original_code_sha256=sha(n.image[entry:entry+15]),
                            source_rva=f'{src:08X}',destination_rva=f'{dst:08X}',
                            source_raw16_hex=expected,source_f32=list(struct.unpack('<4f',after)),
                            before_raw16_hex=old.hex(),after_raw16_hex=after.hex(),
                            original_instruction_visits=visits,reads=reads,writes=writes,
                            original_return_reached=True))
    derived=bytes(vm.mem_read(BASE,len(n.image)))
    changed=[i for i,(a,b) in enumerate(zip(n.image,derived)) if a!=b]
    need(all(any(dst<=at<dst+16 for _,_,_,dst,_ in WRITERS) for at in changed),
         'Derived image changed outside the four admitted destinations')
    need(sha((_project_path(PROJECT/IMAGE)).read_bytes()) == IMAGE_SHA,'Input disk image changed')
    (out/'snare-vector-constants-image.bin').write_bytes(derived)
    report=dict(status='PASS_four_current_original_constant_writers_only',
                tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),
                input_image=dict(path=IMAGE,sha256=IMAGE_SHA),writers=reports,
                executed_instructions=12,native_stubs=[],
                derived_image_sha256=sha(derived),changed_bytes=len(changed),
                immutable_pointer_block=dict(start_rva='0215D250',end_rva_exclusive='0216DD30',
                    pointer_count=8540,block_role='function-pointer block; actual startup invocation/order not established'),
                boundaries=dict(game_initialization_executed=False,game_skill_executed=False,
                    original_code_unmodified=True,source_classIDs_substituted=False,
                    actual_vector_provider_known=False,actual_release_clock_known=False,
                    expression_output_units_verified=False,skill_events_verified=False,
                    source_clip_or_view_binding_verified=False,MOD_or_user_assets_modified=False),
                use='Explicitly derived math context for the Snare3653 caller; not a game cache or live actor snapshot.')
    path=out/'snare_vector_constant_receipt.json'
    path.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(status=report['status'],receipt=str(path),sha256=sha(path.read_bytes()),
                         derived_image_sha256=report['derived_image_sha256']),indent=2))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    run(parser.parse_args().out.resolve())
