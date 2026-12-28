"""Freeze the owned opcode54/provider chain from static source bytes only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, BASE, ROOT, pin

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh evidence directory required')
    args.out.mkdir(parents=True)
    n = CurrentNativeIndex()
    assert struct.unpack_from('<I', n.image, 0xC2EA0C+0x54*4)[0] == 0xC2D743
    functions = []
    for rva in (0xC2B0C0, 0xC2B050, 0x38F0C0, 0x38DEF0, 0x391CE0, 0x392360,
                0x390E80, 0x213950, 0x18EBFD0, 0x97AC70, 0x979AF0, 0xB1EF80,
                0xB20BE0, 0xB1DE50, 0xB21970, 0x10A71A0, 0x10A7570, 0x1095EB0):
        path = args.out/f'{rva:08X}.asm'
        n.dump(rva, path)
        functions.append(pin(path))
    leaves = {}
    for start, end in ((0x979D30, 0x979D51), (0x97A0C0, 0x97A14F),
                       (0x10CD5D0, 0x10CD5E1), (0x10CE200, 0x10CE208),
                       (0xB23290, 0xB232E4)):
        code = list(n.md.disasm(n.image[start:end], BASE+start))
        assert code[-1].address+code[-1].size == BASE+end
        assert code[-1].mnemonic == 'ret'
        leaves[f'{start:08X}..{end:08X}'] = [dict(rva=f'{i.address-BASE:08X}',
            bytes=i.bytes.hex(), instruction=i.mnemonic+' '+i.op_str) for i in code]
    checks = {}
    expected = {
        0xC2D743: 'mov rcx, qword ptr [r15 + 0x28]',
        0xC2D74B: 'test rcx, rcx',
        0xC2D754: 'movzx edx, byte ptr [rsi + 1]',
        0xC2D75F: 'call 0x140979d30',
        0x38F8F6: 'mov qword ptr [rbp + 0x288], rax',
        0x391260: 'mov qword ptr [rip + 0x25ebbC1], r12',
        0x21397C: 'lea r9, [rbx + 0x3d190]',
        0xB20CE4: 'lea rcx, [rdi + 0x3d190]',
        0xB20CEB: 'call 0x1418ebfd0',
        0x97AC82: 'mov r8d, dword ptr [rax + 0x34]',
        0xB1EFA4: 'mov eax, dword ptr [rip + 0x1e56502]',
        0xB1EFB3: 'call 0x14097a0c0',
        0xB1EFB8: 'mov dword ptr [rip + 0x1e564f2], eax',
        0xB20C4D: 'movd xmm0, dword ptr [rdi + 0x40638]',
        0xB20C5A: 'mov ecx, dword ptr [rip + 0x1e54850]',
        0xB20C60: 'cvtdq2ps xmm0, xmm0',
        0xB20C63: 'shufps xmm0, xmm0, 0',
        0xB20C6C: 'call 0x140979af0',
        0xB1DE7F: 'call qword ptr [rdx + 0x90]',
        0xB1DE9C: 'mov dword ptr [rdi + 0x40638], ebx',
        0x10A71BF: 'mov qword ptr [rax], rcx',
        0x10A71C9: 'call 0x1410ce200',
        0x10A75A0: 'movsx eax, byte ptr [rax + 0x3a]',
        0x10A75B6: 'xor eax, eax',
    }
    for rva, wanted in expected.items():
        i = next(n.md.disasm(n.image[rva:rva+15], BASE+rva))
        actual = i.mnemonic+' '+i.op_str
        if actual.lower() != wanted.lower():
            raise ValueError(f'{rva:X}: {actual} != {wanted}')
        checks[f'{rva:08X}'] = actual
    assert struct.unpack_from('<Q',n.image,0x2238DE8+0x90)[0] == BASE+0x10A7570
    assert struct.unpack_from('<I',n.image,0x29754AC)[0] == 0xE6AEB9EC
    source_dir = _project_path(Path('E:/A2/solar_scene_vectors_20261013_run3'))
    root = source_dir/'80C0D766.bin'
    table = source_dir/'80C0CF5E.bin'
    assert struct.unpack_from('<I',root.read_bytes(),0x34)[0] == 0x80C0CF5E
    b = table.read_bytes()
    count = struct.unpack_from('<I',b,8)[0]
    names = 0x20+struct.unpack_from('<q',b,0x10)[0]
    values = 0x30+struct.unpack_from('<q',b,0x20)[0]
    flags = 0x40+struct.unpack_from('<q',b,0x30)[0]
    assert count == 212
    assert struct.unpack_from('<I',b,names+135*4)[0] == 0xE6AEB9EC
    flag = bool(struct.unpack_from('<I',b,flags+(135//32)*4)[0] & (1<<(135%32)))
    assert not flag
    rows = [dict(index=i,key=f'{struct.unpack_from("<I",b,names+i*4)[0]:08X}',
        bits=[f'{x:08X}' for x in struct.unpack_from('<4I',b,values+i*16)]) for i in range(count)]
    exe = _project_path(Path('E:/SteamLibrary/steamapps/common/Destiny 2/destiny2.exe'))
    raw = exe.read_bytes()
    pe = struct.unpack_from('<I',raw,0x3c)[0]
    section_at = pe+24+struct.unpack_from('<H',raw,pe+20)[0]
    sections = []
    for p in range(section_at,section_at+40*struct.unpack_from('<H',raw,pe+6)[0],40):
        vs,va,rs,ro = struct.unpack_from('<4I',raw,p+8)
        if va <= 0x340DD28 and 0x340DD2C <= va+vs:
            assert va+rs <= 0x340DD28
            sections.append(dict(name=raw[p:p+8].rstrip(b'\0').decode(),
                virtual_address=va,virtual_size=vs,raw_size=rs,raw_offset=ro,
                exact_header=raw[p:p+40].hex()))
    assert len(sections)==1
    report = dict(schema=1,skill=2216698406,source_only=True,image=pin(n.path),executable=pin(exe),
        tool=pin(__file__),source_extraction=pin(source_dir/'scene-vectors.json'),
        source_resources=[pin(root),pin(table)],functions=functions,bounded_leaves=leaves,
        exact_instructions=checks,source_default_table=rows,owned_index=135,owned_key='E6AEB9EC',
        owned_flag=False,PE_retained_integer_cold_zero=sections,
        opcode=dict(handler='C2D743',operand_bytes=1,operand_unsigned=True,
            null_context='C2D802 exact float4 zero',valid='979D30 returns table[index]',
            invalid='getter writes nothing; caller retains scratch, potentially uninitialized. Never synthesize zero'),
        binding=dict(particle_context='38F0C0 arg3 ->VM context28',
            scene_snapshot='213950 supplies scene3D190 ->390E80 arg4 ->297CE28 ->38DEF0 job+A8 ->38F0C0 arg3',
            snapshot_writer='B20BE0 ->18EBFD0 copies 3A79128 float4s from3A79120 into frame allocator',
            defaults='B23290 render root+34 ->97AC70 initializes 212 source vectors',
            index_resolution='B1EF80 keyE6AEB9EC ->97A0C0 ->29754B0 is actual index135',
            per_frame='B20C4D..6C signed scene40638 ->float4 splat ->979AF0 index135, after global channel/environment updates',
            integer_source='B1DE50 and B21970: 10CD5D0 global31903B0 optional object virtual90; absent object retains340DD28',
            object='10A71A0 installs vtable2238DE8 via10CE200; slot90 is10A7570',
            getter='10A7570 queries active player F360B0 and settings1095EB0; either absent returns0, else signed byte3A',
            settings_semantic_name='Not inferred from neighbouring fields or enum range',
            mutable='212 values may have real scene callbacks; use the completed scene snapshot, not authored defaults as immutable values'),
        Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSceneVectors.java')),
        decoder=pin(_project_path(ROOT/'tools/destiny_skill_assets/latest/solar_cpu_opcode_decoder.py')),
        GLSL_source_generator=pin(_project_path(ROOT/'tools/destiny_skill_assets/latest/compile_solar_cpu_programs.py')),
        remaining=['Bind actual player/settings source and complete scene update order in the MC whole-skill bridge'],
        formulas_executed=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,
        registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
    dest=args.out/'report.json'
    dest.write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(pin(dest)))


if __name__ == '__main__':
    main()
