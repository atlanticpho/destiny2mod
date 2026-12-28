"""Retain actual TFX dispatch/source/constants. No expression or effect is evaluated."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from capstone.x86 import X86_OP_MEM, X86_REG_RIP


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    n = CurrentNativeIndex()
    handlers, constants = [], {}
    for op, name, expected in ((11, 'dot', 0x524dac), (29, 'fract', 0x52537f),
                              (33, 'sin_rotations', 0x52552e), (34, 'cos_rotations', 0x5254a8),
                              (47, 'jitter', 0x525ac4), (48, 'wander', 0x525b66),
                              (69, 'spline4', 0x526ba1)):
        entry = 0x5277dc + op*4
        rva = struct.unpack_from('<I', n.image, entry)[0]
        if rva != expected:
            raise ValueError((op, hex(rva)))
        instructions = []
        for ins in n.md.disasm(n.image[rva:rva+1600], BASE+rva):
            instructions.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
            for operand in ins.operands:
                if operand.type == X86_OP_MEM and operand.mem.base == X86_REG_RIP:
                    target = ins.address + ins.size + operand.mem.disp - BASE
                    raw = n.image[target:target+operand.size]
                    constants[f'{target:08X}'] = dict(rva=f'{target:08X}', bytes=raw.hex(),
                        u32=list(struct.unpack('<'+'I'*(len(raw)//4), raw)))
            if ins.mnemonic == 'jmp':
                if ins.op_str not in ('0x1405276c2', '0x1405276cc', '0x1405276cf'):
                    raise ValueError('Unclosed handler continuation '+ins.op_str)
                break
        else:
            raise ValueError('Unbounded source handler')
        dest = args.out/f'op{op:02X}_{rva:08X}.asm'
        dest.write_text('\n'.join(instructions)+'\n')
        handlers.append(dict(opcode=op, name=name, dispatch_RVA=f'{entry:08X}', handler_RVA=f'{rva:08X}', source=pin(dest)))
    full = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/solar_grenade_full_source_closure_run1')
    java = _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod')
    report = dict(schema=1, source_only=True, skill=2216698406, tool=pin(__file__), image=pin(n.path),
        inventory=pin(full/'current_recursive_raster_TFX_operation_inventory_run1.json'),
        handlers=handlers, constants=list(constants.values()),
        semantics=dict(dot='MULPS then SHUFPS4E/add and SHUFPS93/add. Preserve four lanes and addition groups.',
            fract='Below magnitude2^23: CVTTPS2DQ/CVTDQ2PS subtract1 on source<input; otherwise keep original input. Subtract floor from original.',
            sin_cos='CVTPS2DQ/CVTDQ2PS range reduction with magnitude mask, source polynomial, cos input adds.25. No CRT sin/cos substitution.',
            jitter='Splatx, four original frequency/offset lanes, reduced polynomial times.25, source horizontal addition then (3-2t)*t*t with original grouping.',
            wander='Splatx, two sets of four original frequency/offset lanes, polynomial products and source weights then source horizontal addition plus.5.',
            spline4='Five original constant vectors. Threshold comparison XOR shifted masks; ((c3*x+c2)*(x*x))+(c1*x+c0); AND mask then XOR reduction. Not sum reduction.'),
        authored_sources=[pin(java/'client/render/NativeSolarSourceTfx.java'),
            pin(java/'client/render/NativeSolarTfxOperations.java'),
            pin(java/'client/render/NativeSolarOriginalMath.java'),
            pin(java/'ability/NativeSolarFloatMath.java'),
            pin(_project_path(ROOT/'tools/destiny_skill_assets/latest/native_solar_math/solar_math.cpp'))],
        remaining=['Complete source provider binding and whole-skill renderer assembly',
                   'Build native source math only after whole-skill closure gate; runtime FP environment remains unverified'],
        formulas_executed=False, compiled=False, VM_run=False, GL_run=False, MC_run=False,
        registered=False, whole_skill_complete=False, whole_skill_test_allowed=False)
    dest = args.out/'report.json'
    dest.write_text(json.dumps(report, indent=2)+'\n', encoding='utf8')
    print(json.dumps(pin(dest)))


if __name__ == '__main__':
    main()
