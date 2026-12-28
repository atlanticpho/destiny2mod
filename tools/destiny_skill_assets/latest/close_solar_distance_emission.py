"""Record current distance birth/history source, without executing any effect."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', required=True, type=Path)
    ap.add_argument('--emitter-manifest', type=Path)
    args = ap.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    n = CurrentNativeIndex()
    functions = []
    for rva in (0x7781a0, 0x38f0c0, 0x3909e0):
        path = args.out / f'{rva:08X}.asm'
        n.dump(rva, path)
        functions.append(pin(path))
    exact = []
    for rva, expected in {
        0x7781ae: 'cmp byte ptr [r11 + 0x62], 0xff',
        0x7781d1: 'cmp byte ptr [r8 + 0xc9], 1',
        0x778263: 'rsqrtps xmm3, xmm5',
        0x7782a5: 'addss xmm2, dword ptr [r8 + 0xb0]',
        0x7782ae: 'movzx ecx, word ptr [r11 + 0x64]',
        0x7782f2: 'cvttss2si rcx, xmm1',
        0x778304: 'movss dword ptr [r8 + 0xb0], xmm1',
        0x38ff5a: 'shr eax, 8',
        0x38ff82: 'shr eax, 0xb',
        0x38ffcd: 'cmp byte ptr [r14 + 0x2a8], 0',
        0x39002c: 'call 0x1403909e0',
        0x39004e: 'mov dword ptr [rbx + 0x80], eax',
        0x390060: 'cmova eax, ecx',
        0x390067: 'mov byte ptr [rbx + 0xc9], al',
        0x390a52: 'movzx edi, byte ptr [rax + 0x14c]',
        0x390a6e: 'cmp edx, 0x10000000',
        0x390ac5: 'imul eax, edi',
        0x390ac8: 'shr ecx, 4',
    }.items():
        ins = next(n.md.disasm(n.image[rva:rva+15], BASE+rva, count=1))
        actual = ins.mnemonic + ' ' + ins.op_str
        if actual != expected:
            raise ValueError((hex(rva), actual, expected))
        exact.append(dict(rva=f'{rva:08X}', instruction=actual, bytes=ins.bytes.hex()))
    constants = []
    for rva, bits in ((0x21d9870, 0x461c4000), (0x218e6b0, 0x3727c5ac),
                      (0x21d61f0, 0x3f000000), (0x21ddea0, 0x7f800000)):
        raw = n.image[rva:rva+4]
        if struct.unpack('<I', raw)[0] != bits:
            raise ValueError(hex(rva))
        constants.append(dict(rva=f'{rva:08X}', bits=f'{bits:08X}'))
    full = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/solar_grenade_full_source_closure_run1')
    raw = _project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run7/raw/80C33EFF.bin'))
    cpu = full/'recursive_particle_CPU_decode_run6/CPU/80C33EFF.json'
    data = raw.read_bytes()
    recursive = None
    if args.emitter_manifest:
        inventory = json.loads(args.emitter_manifest.read_text(encoding='utf8'))
        rows = []
        for row in inventory['rows']:
            if not row['distance_rate_present']:
                continue
            source = _project_path(Path(row['CPU_source']['path']))
            source_pin = pin(source)
            if source_pin['sha256'] != row['CPU_source']['sha256']:
                raise ValueError('Current original CPU source changed')
            source_bytes = source.read_bytes()
            rate = list(source_bytes[0xea:0xec])
            minimum = list(source_bytes[0xec:0xee])
            if rate != row['distance_rate'] or minimum != row['distance_minimum']:
                raise ValueError('Manifest descriptor mapping changed')
            rows.append(dict(particle=row['particle'], CPU=row['CPU'], CPU_source=source_pin,
                             distance_rate=rate, distance_minimum=minimum,
                             same_native_consumer='7781A0', runtime_banks_evaluated=False))
        recursive = dict(manifest=pin(args.emitter_manifest),
                         declared_particles=inventory['declared_particles'],
                         all_manifest_distance_emitters=rows)
    report = dict(schema=1, source_only=True, skill=2216698406,
        tool=pin(__file__), image=pin(n.path), functions=functions,
        exact_instructions=exact, constants=constants,
        original_CPU=pin(raw), decoded_CPU=pin(cpu),
        recursive_inventory=recursive,
        serialized_descriptors=dict(rate=list(data[0xea:0xec]), minimum=list(data[0xec:0xee])),
        descriptor_table='SerializedEA/EC map to native62/64. Signed bank byte, unsigned scalar index.',
        births='Rate absentFF or delta<=0/unordered returns0 without changing fractional carry. C9<1 starts accumulated0; otherwise refined original RSQRTPS distance times actual rate plus B0. Clamp actual minimum then10000, CVTTSS2SI64 low32 count, unsigned32-to-float subtraction writes B0.',
        history='After stage6/2/prepare: program bit100 and delta>bits3727C5AC and runtime2A4 bit800 clear. Iterate actual2AA records. Inactive2A8 resets onlyC9. Active shifts four32-byte transform entries, three integer render cursors, saturatesC9 at4.',
        render_cursor='3909E0 integer GPU record address: context-null or invalid buffer9C/negative active record returns0; otherwise recordIndex*strideByte+(buffer9C low28>>4). Not a time, float or random value.',
        Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarDistanceEmission.java')),
        remaining=['Bind actual prepared transform, emitter record, banks and GPU record allocator in complete skill runtime',
                   'Extend emitter manifest to every newly discovered particle and preserve source birth-mode dispatch'],
        formulas_executed=False, compiled=False, VM_run=False, GL_run=False, MC_run=False,
        registered=False, whole_skill_complete=False, whole_skill_test_allowed=False)
    dest = args.out/'report.json'
    dest.write_text(json.dumps(report, indent=2)+'\n', encoding='utf8')
    print(json.dumps(pin(dest)))


if __name__ == '__main__':
    main()
