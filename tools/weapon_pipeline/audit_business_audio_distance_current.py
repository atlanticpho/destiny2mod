"""Execute original listener distance and its actual 2ACC9909 publisher.

Actor/listener records and the RTPC sink are fixtures. Selected native
instructions execute unmodified; no full gameplay or audio engine is claimed.
"""
import argparse
import math
import struct
from pathlib import Path
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex, BASE
from check_bow_current_object_vm import ObjectOracle
from source_audio_distance_inputs import binding
from source_motion import write


def run(out):
    out = Path(out); out.mkdir(parents=True, exist_ok=True)
    index = CurrentNativeIndex(); oracle = ObjectOracle(index); u = oracle.u
    h = oracle.heap; stack = oracle.stack + 0xf008
    listener, position, result, runtime, frame = [h+n for n in (0, 0x3000, 0x3100, 0x4000, 0x5000)]
    verified = []
    def require(rva, mnemonic, operands):
        ins = next(index.md.disasm(index.image[rva:rva+15], BASE+rva))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands), (hex(rva), ins.mnemonic, ins.op_str)
        verified.append(dict(rva=f'{rva:08X}', instruction=mnemonic+' '+operands,
                             bytes=index.image[rva:rva+ins.size].hex()))
    for row in [
        (0xaac8bf, 'lea', 'rax, [rdi + 0x488]'),
        (0xaac8cb, 'mov', 'qword ptr [rsp + 0x20], rax'),
        (0xaac8d0, 'call', '0x140a89420'),
        (0xa8dd4e, 'movss', 'xmm0, dword ptr [r12 + 0x488]'),
        (0xa8dd58, 'movss', 'dword ptr [rbp + 0x3d0], xmm0'),
        (0xa8e203, 'movss', 'xmm2, dword ptr [rbp + 0x3d0]'),
        (0xa8e217, 'mov', 'eax, dword ptr [rip + 0x1ee3cb7]'),
        (0xa8e228, 'call', '0x14045a7a0'),
    ]: require(*row)
    assert struct.unpack_from('<I', index.image, 0x2971ed4)[0] == 718051593
    # Read constants from the instructions themselves, rather than fixed host guesses.
    def rip_constant(rva):
        ins = next(index.md.disasm(index.image[rva:rva+15], BASE+rva))
        target = rva + ins.size + ins.operands[1].mem.disp
        return index.image[target:target+4]
    mask = rip_constant(0xa8e1c8); epsilon = rip_constant(0xa8e1d4)
    publications = []
    def hook(machine, address, size, data):
        if address != BASE+0x45a7a0: return
        key = struct.unpack('<I', u.mem_read(u.reg_read(x.UC_X86_REG_RDX), 4))[0]
        value = struct.unpack('<f', u.reg_read(x.UC_X86_REG_XMM2).to_bytes(16, 'little')[:4])[0]
        publications.append(dict(parameter=f'{key:08X}', value=value))
        rsp = u.reg_read(x.UC_X86_REG_RSP)
        target = struct.unpack('<Q', u.mem_read(rsp, 8))[0]
        u.reg_write(x.UC_X86_REG_RSP, rsp+8); u.reg_write(x.UC_X86_REG_RIP, target)
    u.hook_add(uc.UC_HOOK_CODE, hook)
    def registers(rows):
        for reg, value in rows: u.reg_write(reg, value)
    cases = []
    for same in (False, True):
        for xyz in [(0,0,0), (1,0,0), (2,0,0), (3,4,0), (0,12,-5), (499,0,0), (500,0,0), (-11,7,3)]:
            u.mem_write(listener, bytes(0x1800)); u.mem_write(result, bytes(32))
            u.mem_write(listener+0x100, struct.pack('<i', 7 if same else 9))
            u.mem_write(listener+0x16a0, struct.pack('<i', 1))
            u.mem_write(listener+0x16a4, bytes([0]))
            u.mem_write(listener+0x1640, struct.pack('<4f', 0,0,0,0))
            u.mem_write(position, struct.pack('<4f', *xyz, 0))
            registers([(x.UC_X86_REG_RSP, stack), (x.UC_X86_REG_RSI, listener),
                (x.UC_X86_REG_R14, position), (x.UC_X86_REG_R15, result),
                (x.UC_X86_REG_R12, result+8), (x.UC_X86_REG_R13, result+16),
                (x.UC_X86_REG_RDI, 7)])
            u.reg_write(x.UC_X86_REG_XMM4, int.from_bytes(struct.pack('<4f', *([1e30]*4)), 'little'))
            u.emu_start(BASE+0xa898e3, BASE+0xa89a0f, count=1000)
            distance = struct.unpack('<f', u.mem_read(result+8,4))[0]
            expected = struct.unpack('<f', struct.pack('<f', 0 if same else math.sqrt(sum(v*v for v in xyz))))[0]
            assert distance == expected, (xyz, same, distance, expected)
            for previous in (distance, -1000.):
                u.mem_write(frame+0x3d0, struct.pack('<f', distance))
                u.mem_write(runtime+0x5b0, struct.pack('<f', previous))
                before = len(publications)
                registers([(x.UC_X86_REG_RSP, stack), (x.UC_X86_REG_RBP, frame),
                    (x.UC_X86_REG_RDI, runtime), (x.UC_X86_REG_RBX, 123)])
                u.reg_write(x.UC_X86_REG_XMM6, int.from_bytes(mask+bytes(12), 'little'))
                u.reg_write(x.UC_X86_REG_XMM7, int.from_bytes(epsilon+bytes(12), 'little'))
                u.emu_start(BASE+0xa8e1fb, BASE+0xa8e23d, count=1000)
                actual = publications[before:]
                assert actual == ([] if previous == distance else [dict(parameter='2ACC9909', value=distance)])
                assert struct.unpack('<f',u.mem_read(runtime+0x5b0,4))[0] == distance
                cases.append(dict(same_owner=same, xyz=xyz, distance=distance, previous=previous, publications=actual))
    for rva in (0xa8d520,0xaabb20,0xa89420): index.dump(rva,out/f'current-{rva:08X}.asm')
    report = dict(status='passed', current_image_sha256=index.sha256,
        original_instructions_unmodified=True, checks=verified, cases=cases,
        source_binding=binding(), stubs=['45A7A0 RTPC sink capture'],
        controlled_inputs=['Actor/listener records and source XYZ positions'],
        original_actor_audio_engine_executed=False)
    write(out/'distance-producer-proof.json',report)
    print('BUSINESS_AUDIO_DISTANCE_CURRENT passed',len(verified),'instructions,',len(cases),'cases')
    return report


if __name__ == '__main__':
    p=argparse.ArgumentParser(); p.add_argument('--out',type=Path,required=True)
    a=p.parse_args(); run(a.out)
