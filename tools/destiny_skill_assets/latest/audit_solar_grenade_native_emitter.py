"""Static 245048 emitter instruction evidence; no native/VM/GL/MC execution.

This records current consumers before assigning descriptor meanings to Solar
programs. Source program ownership and live channels are separate requirements.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'tools/weapon_pipeline'))]
from divinity_current_native_index import CurrentNativeIndex, BASE


def pin(path):
    path = _project_path(Path(path)).resolve()
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    a = ap.parse_args()
    if a.out.exists():
        raise FileExistsError('Use a fresh source evidence directory')
    native = CurrentNativeIndex()
    evidence = {}
    for rva in (0x3906D0, 0x38F0C0, 0x777C60, 0x7781A0, 0x776880,
                0x777830, 0x778330, 0x76F220, 0xC2B050, 0x75ADE0,
                0x75B300, 0x38E450, 0x1912770):
        path = a.out / 'native' / f'{rva:08X}.asm'
        if native.entry(rva):
            native.dump(rva, path)
        else:
            # Small leaf helpers need not have PE unwind records. Preserve a
            # bounded instruction window; do not claim a recovered function.
            path.parent.mkdir(parents=True, exist_ok=True)
            window = list(native.md.disasm(native.image[rva:rva+192], BASE+rva))
            lines = ['; Explicit 192-byte source window; no unwind boundary']
            for ins in window:
                lines.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
            path.write_text('\n'.join(lines)+'\n', encoding='utf8')
        evidence[f'{rva:08X}'] = pin(path)

    # Exact source instructions: fail closed if the frozen image changes.
    required = {
        0x3907B4: 'lea rax, [rdi + 0x88]',
        0x39089F: 'call 0x140c2b050',  # edx7 initialized immediately above
        0x3908AA: 'call 0x140c2b050',  # edx0 initialized immediately above
        0x3908C7: 'movzx ecx, word ptr [rax + 0x20]',
        0x3908D8: 'cvttss2si ecx, dword ptr [rax + rcx*4]',
        0x3908DD: 'mov word ptr [rbx + 0x220], cx',
        0x777C96: 'movzx r15d, word ptr [rax + 0x220]',
        0x777CA3: 'mov word ptr [rax + 0x220], r11w',
        0x777CF3: 'movzx edx, word ptr [rax + 0x14]',
        0x777D04: 'mulss xmm1, dword ptr [rax + rdx*4]',
        0x777D09: 'addss xmm1, dword ptr [r8 + 0x20c]',
        0x777D12: 'cvttss2si rcx, xmm1',
        0x777D19: 'add r15d, ecx',
        0x777D21: 'subss xmm1, xmm0',
        0x777D25: 'movss dword ptr [r8 + 0x20c], xmm1',
        0x777D38: 'movzx ecx, word ptr [rax + 0x22]',
        0x777D54: 'test r13d, r13d',
        0x777D57: 'cmove r13d, eax',
        0x777EE0: 'sub eax, dword ptr [rbx + 0xa8]',
        0x777EED: 'cmova edx, ecx',
        0x777EFF: 'mov dword ptr [rbx + 0xbc], edx',
        0x76F30A: 'lea r13, [rdi + 0x88]',
        0x76F399: 'lea rax, [rdi + 0x58]',
    }
    checked = []
    for rva, expected in required.items():
        ins = next(native.md.disasm(native.image[rva:rva+16], BASE+rva))
        actual = ins.mnemonic + ' ' + ins.op_str
        if actual != expected:
            raise ValueError(f'Instruction mismatch @{rva:X}: {actual!r} != {expected!r}')
        checked.append(dict(rva=f'{rva:08X}', instruction=actual, bytes=ins.bytes.hex()))

    roles = {
        '0x20': dict(role='initial burst count', serialized_program_offset='0xA8',
            producer='3906D0: stage7 then stage0; descriptor read is truncated to integer and stored as uint16 at runtime+220',
            consumer='777C60: conditional take of runtime+220 followed by unconditional zero; subsequently added to rate births',
            stage_or_flag_conditions_retained=True),
        '0x14': dict(role='birth rate per time unit', serialized_program_offset='0x9C',
            consumer='777C60: rate * caller delta + runtime fractional remainder+20C; truncate, add integral births, preserve fractional remainder',
            caller_delta_trace='38F0C0 passes xmm11, the function time argument, in stack argument+30',
            stage_or_flag_conditions_retained=True),
        '0x22': dict(role='live particle capacity', serialized_program_offset='0xAA',
            consumer='777C60: truncate; zero becomes FFFF; births limited by max(0,capacity-record live count+A8)',
            additional_limits='visibility/LOD scaling, 7FFF cap, record-active bit and external gating are retained in the native listing',
            stage_or_flag_conditions_retained=True),
        '0x62': dict(role='distance birth rate', serialized_program_offset='0xEA',
            consumer='7781A0: optional descriptor; distance between current/previous transformed positions times rate plus per-record fraction+B0',
            stage_or_flag_conditions_retained=True),
        '0x64': dict(role='distance birth minimum', serialized_program_offset='0xEC',
            consumer='7781A0: lower clamp before upper clamp, integer truncation and fractional carry',
            stage_or_flag_conditions_retained=True),
    }
    report = dict(schema=1, source_version='245048.26.10.05.2202.v500_live.main',
        image=dict(path=str(native.path.resolve()), sha256=native.sha256,
                   partial_bootstrap_snapshot=True, instructions_read_only=True),
        tool=pin(__file__), functions=evidence, exact_source_instructions=checked,
        descriptor_table_serialized_program_offset='0x88',
        bank_resolution='word low byte is signed bank; word high byte is scalar index; bank pointer indexed by8, scalar indexed by4',
        roles=roles, source_program_ownership_required=True,
        live_input_producers_required=True, full_schedule_closed=False,
        native_code_executed=False, VM_executed=False, individual_effect_test_run=False,
        GL_run=False, MC_run=False, production_modified=False, complete_skill=False,
        full_skill_test_allowed=False)
    path = a.out / 'report.json'
    with path.open('x', encoding='utf8') as f:
        json.dump(report, f, indent=2, allow_nan=False)
        f.write('\n')
    print(json.dumps(dict(out=str(a.out), native_functions=len(evidence),
                         exact_instruction_evidence=len(checked), roles=list(roles),
                         individual_effect_test_run=False, complete_skill=False)))


if __name__ == '__main__':
    main()
