"""Retain original Solar scene-input allocation and immutable initialization.

This is static decoding only. No source expression, native instruction, VM,
shader, individual effect, or Minecraft client is executed.
"""
import argparse
import json
import struct
from pathlib import Path

from close_solar_grenade_work_clocks import CurrentNativeIndex, BASE, pin
from capstone import x86 as cx


def static_field_uses(native, displacement):
    """Admit byte candidates only at indexed full-function boundaries."""
    rows, examined = [], set()
    needle = struct.pack('<i', displacement)
    at = 0x1000
    while True:
        at = native.image.find(needle, at, 0x215c000)
        if at < 0:
            break
        entry = native.entry(at)
        at += 1
        if entry is None or entry[0] in examined:
            continue
        examined.add(entry[0])
        for ins in native.md.disasm(native.image[entry[0]:entry[1]], BASE + entry[0]):
            if any(o.type == cx.X86_OP_MEM and o.mem.base != cx.X86_REG_RIP
                   and o.mem.disp == displacement for o in ins.operands):
                rows.append(dict(rva=f'{ins.address-BASE:08X}',
                                 owner=f'{native.owners[entry[0]]:08X}',
                                 instruction=ins.mnemonic + ' ' + ins.op_str))
    return rows


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', required=True, type=Path)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('A fresh static source directory is required')
    args.out.mkdir(parents=True)
    native = CurrentNativeIndex()
    snapshots = []
    for rva in (0x18FC410, 0x18FCF50, 0x75AFF0, 0x77C5F0, 0x771800,
                0x213950, 0x390E80, 0x18FF030, 0x18FD340, 0x77B710,
                0x3896F0, 0x1615F70, 0xB1F5F0, 0x5EE260, 0x5EE690,
                0x18D9490):
        path = args.out / f'{rva:08X}.asm'
        native.dump(rva, path)
        snapshots.append(pin(path))
    leaves = ((0x4CB20, 0x4CB2F), (0x4CBB0, 0x4CBBF),
              (0x4CBC0, 0x4CBCF), (0x4CBE0, 0x4CBEF),
              (0x4CBF0, 0x4CC06), (0x5EDF00, 0x5EE0D9),
              (0x5EE650, 0x5EE656), (0x643340, 0x643379),
              (0x5EDDE0, 0x5EDE2F))
    for start, end in leaves:
        instructions = list(native.md.disasm(native.image[start:end], BASE + start))
        if instructions[-1].mnemonic != 'ret' or instructions[-1].address + instructions[-1].size != BASE + end:
            raise ValueError('Original bounded leaf changed')
        path = args.out / f'{start:08X}_bounded_leaf.asm'
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in instructions)+'\n', encoding='utf8')
        snapshots.append(pin(path))
    constants = {}
    for rva, count in ((0x227A710, 4), (0x21DDF20, 4), (0x227A680, 4),
                       (0x227A6E0, 4), (0x227A760, 4), (0x227A654, 1)):
        constants[f'{rva:08X}'] = dict(
            float32=list(struct.unpack_from('<'+'f'*count, native.image, rva)),
            bits=[f'{x:08X}' for x in struct.unpack_from('<'+'I'*count, native.image, rva)])
    initializer_table = {}
    for at, target in ((0x2166F80, 0x4CBB0), (0x2166F88, 0x4CBC0),
                       (0x2166F90, 0x4CBE0), (0x2166F98, 0x4CBF0),
                       (0x2166FA0, 0x4CB20)):
        actual = struct.unpack_from('<Q', native.image, at)[0] - BASE
        if actual != target:
            raise ValueError('Immutable initializer pointer changed')
        initializer_table[f'{at:08X}'] = f'{actual:08X}'
    instructions = {}
    for rva, expected in {
        0x18FD322: 'call 0x14075aff0',
        0x18FD32A: 'mov qword ptr [rdi + 0x10], rcx',
        0x18FCCB6: 'mov rax, qword ptr [rbp - 0x50]',
        0x77C88C: 'mov qword ptr [rdi + 0xd8], rax',
        0x772511: 'mov rax, qword ptr [r15 + 0xd8]',
        0x77252F: 'mov qword ptr [rbx + rsi + 8], rax',
        0x18FF539: 'mov r9, r14',
        0x18FD515: 'mov r9, rbp',
        0x18FD633: 'cmp qword ptr [rsi + 0x258], 0',
        0x18FD6B5: 'call 0x1405edf00',
        0x389968: 'cmp dword ptr [rdi + 0x30], -1',
        0x3899D1: 'call 0x141615f70',
        0x3899D6: 'mov dword ptr [rdi + 0x30], eax',
        0x1615FBF: 'movsx eax, word ptr [rax + 8]',
        0xB1F795: 'call 0x1405edde0',
        0xB1F79A: 'mov qword ptr [rsi + 0x49ed0], rax',
        0x5EE34E: 'mov dword ptr [rip + 0x23877f4], ecx',
        0x5EE6B0: 'mov dword ptr [rip + 0x238748e], 0xffffffff',
        0x5EDFAB: 'mov rdx, qword ptr [r9 + 0x49ed0]',
        0x5EE073: 'addss xmm1, dword ptr [rcx + 0x10]',
        0x5EE080: 'addss xmm0, xmm1',
        0x5EE084: 'addss xmm0, xmm2',
        0x5EE650: 'movss xmm0, dword ptr [rcx + 0xc]',
    }.items():
        ins = next(native.md.disasm(native.image[rva:rva+15], BASE+rva))
        actual = ins.mnemonic + ' ' + ins.op_str
        if actual != expected:
            raise ValueError(f'Current instruction changed at {rva:X}: {actual}')
        instructions[f'{rva:08X}'] = actual
    scene_uses = static_field_uses(native, 0x49ed0)
    for owner in sorted({int(row['owner'], 16) for row in scene_uses}):
        path = args.out / f'{owner:08X}_scene_field.asm'
        native.dump(owner, path)
        snapshots.append(pin(path))
    report = dict(schema=1, source_version='245048.26.10.05.2202.v500_live.main',
                  tool=pin(__file__), native_image_sha256=native.sha256,
                  exact_current_instructions=instructions, immutable_constants=constants,
                  immutable_initializer_table=initializer_table,
                  original_initialization=dict(default='3461C50 <- (0,0,0,1)',
                      position_offset='3461C60 <- (0,0,.1,0)',
                      coefficient='3461C80 <- float32(227A760 * 227A6E0)',
                      absent_cell_or_invalid_sample='3461C90 <- (0,0,0,.5)',
                      mutable_offline_zero_not_a_default=True),
                  original_allocation_path=[
                      '18FCF50 computes dynamic parameter count at output+8',
                      '75AFF0 allocates count*32 bytes into output+10',
                      '18FC410 passes output+10 as77C5F0 argument -> effect+D8',
                      '771800 copies effect+D8 to frame indexed record+8',
                      '213950 ->390E80 ->18FF030 passes frame header to18FD340',
                      '18FD340 ->77B710 copies indexed record+8 to runtime+258',
                      'runtime+258 absent -> literal1; present ->5EDF00(flags0) ->5EE650.w'],
                  original_cell_index_path=[
                      '77C5F0 initializes effect+30=-1',
                      '3896F0 resolves source work owner actor only while+30=-1',
                      '1615F70 gates on actor+28!=-1;643340 starts actor+C and follows actor+3C chain to terminal handle',
                      'resolved actor flag bit5 gates pool lookup',
                      'actor+84 low13 bits select pool record; signed word record+8 is cached cell ID'],
                  original_scene_table_path=[
                      '5EE690 initializes active resource handle2975B48=-1',
                      '18D9490 resource notifications4/6 add/remove resource handles to registry3461420/24',
                      '5EE260 selects registered resource whose source+70 equals the supplied scene key',
                      '5EE34E publishes selected resource handle to2975B48',
                      '5EDDE0 resolves active handle from original tag pool, or returns null for-1',
                      'B1F5F0 scene constructor writes that returned pointer to scene+49ED0',
                      '5EDF00 reads original mapping/count and48-byte coefficient records from that scene resource'],
                  field49ed0_indexed_uses=scene_uses, native_snapshots=snapshots,
                  remaining=['scene+49ED0 actual table owner and Minecraft world binding',
                             '2975B30 source feature flag ownership',
                             'complete skill lifecycle, other work types, and original render target composition'],
                  source_only=True, native_code_executed=False, VM_run=False,
                  GL_run=False, MC_run=False, whole_skill_complete=False,
                  full_skill_test_allowed=False)
    path = args.out / 'report.json'
    path.write_text(json.dumps(report, indent=2, allow_nan=False)+'\n', encoding='utf8')
    print(json.dumps(dict(report=pin(path), field49ed0_uses=scene_uses,
                          whole_skill_complete=False)))


if __name__ == '__main__':
    main()
