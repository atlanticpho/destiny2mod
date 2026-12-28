"""Freeze current kind-44 clip-list sampling evidence; never runs game/native code."""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in (
    "build/weapon-tools/python", "tools/weapon_pipeline",
)]
from divinity_current_native_index import BASE, CurrentNativeIndex


def sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def record(path: Path) -> dict:
    return {"path": str(path.resolve()), "bytes": path.stat().st_size, "sha256": sha(path)}


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise ValueError("Output already exists; preserve the previous evidence")
    pins = {
        "build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json":
            "fcde7617447bfaa0d5bde28c0983242376749a87e934ee31e47a352475f518d9",
        "build/current-rig-property-table-followup-20261010/state_writer/controller_state_writer_probe.json":
            "152b54520df7f53afc24bd7b1ce3b3c6b02dac0607c27bd2bba2739e83111ca5",
        "build/current-hunter-dodge-source-20261011/asm/000B26C0.asm":
            None,
    }
    for relative, expected in pins.items():
        actual = sha(_project_path(PROJECT / relative))
        if expected is not None and actual != expected:
            raise ValueError(f"Source evidence changed: {relative}")
    native = CurrentNativeIndex()
    if native.sha256 != "351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031":
        raise ValueError("Expected the pinned current stage-2 image")

    expected_sites = {
        0x1E3FEA: "mov rcx, rdx", 0x1E3FED: "mov rdi, r8",
        0x1E3FF3: "call 0x1400b31f0", 0x1E3FFC: "mov rdx, rdi",
        0x1E3FFF: "mov rcx, rbx", 0x1E4002: "call 0x1400b3200",
        0xB320C: "mov r9, rdx", 0xB320F: "mov dword ptr [rdx + 0xc8], 0",
        0xB3219: "lea rdx, [rcx + 0x10]", 0xB321D: "movss xmm3, dword ptr [rcx + 0x24]",
        0xB3222: "cmp byte ptr [rcx + 9], 1", 0xB3226: "mov rcx, r9",
        0xB3229: "je 0x1400b3237", 0xB322B: "call 0x140d785b0",
        0xB3237: "call 0x140d78060",
        0xD78082: "mov r14, rdx", 0xD78085: "movaps xmm9, xmm3",
        0xD78089: "mov rdi, rcx", 0xD7808C: "maxss xmm9, xmm1",
        0xD780E4: "cmp byte ptr [rcx + 0xc8], bl",
        0xD78383: "xorps xmm0, xmm0", 0xD78386: "mov byte ptr [rax + rdi + 0x60], bl",
        0xD7838E: "lea rcx, [rax + rax*2]",
        0xD78394: "movups xmmword ptr [rdi + rcx*8], xmm0",
        0xD78398: "mov qword ptr [rdi + rcx*8 + 0x10], rax",
        0xD7839D: "lea rsi, [rdi + rcx*8]",
        0xD7841B: "mov eax, dword ptr [r14]", 0xD78423: "mov dword ptr [rsi], eax",
        0xD78425: "mov eax, dword ptr [r14 + 4]", 0xD78429: "mov dword ptr [rsi + 4], eax",
        0xD7842C: "mov eax, dword ptr [r14 + 8]", 0xD78430: "mov dword ptr [rsi + 8], eax",
        0xD78433: "movss dword ptr [rsi + 0xc], xmm6",
        0xD78438: "movss dword ptr [rsi + 0x10], xmm9",
        0xD7843E: "movsx ecx, byte ptr [rdi + 0xc8]",
        0xD78447: "cmp ecx, edx", 0xD7844C: "cmovg eax, edx",
        0xD7844F: "mov byte ptr [rdi + 0xc8], al",
        0xD785D2: "mov r14, rdx", 0xD785D5: "movaps xmm9, xmm3",
        0xD785D9: "mov rdi, rcx", 0xD785DC: "maxss xmm9, xmm1",
        0xD78634: "cmp byte ptr [rcx + 0xc9], bl",
        0xD78913: "lea rsi, [rdi + 0x64]",
        0xD78917: "xorps xmm0, xmm0", 0xD7891A: "mov byte ptr [rax + rdi + 0xc4], bl",
        0xD78925: "lea rcx, [rax + rax*2]",
        0xD7892B: "movups xmmword ptr [rsi + rcx*8], xmm0",
        0xD7892F: "mov qword ptr [rsi + rcx*8 + 0x10], rax",
        0xD78934: "lea rsi, [rsi + rcx*8]",
        0xD789B2: "mov eax, dword ptr [r14]", 0xD789BA: "mov dword ptr [rsi], eax",
        0xD789BC: "mov eax, dword ptr [r14 + 4]", 0xD789C0: "mov dword ptr [rsi + 4], eax",
        0xD789C3: "mov eax, dword ptr [r14 + 8]", 0xD789C7: "mov dword ptr [rsi + 8], eax",
        0xD789CA: "movss dword ptr [rsi + 0xc], xmm6",
        0xD789CF: "movss dword ptr [rsi + 0x10], xmm9",
        0xD789D5: "movsx ecx, byte ptr [rdi + 0xc9]",
        0xD789DE: "cmp ecx, edx", 0xD789E3: "cmovg eax, edx",
        0xD789E6: "mov byte ptr [rdi + 0xc9], al",
        0xB27B3: "mov dword ptr [rbx + 0x18], ecx",
        0xB27B6: "mov dword ptr [rbx + 0x10], eax",
        0xB27BD: "mov dword ptr [rbx + 0x14], eax",
        0xB27CF: "mov byte ptr [rbx + 9], cl",
    }
    instructions = []
    for rva, expected in expected_sites.items():
        insn = next(native.md.disasm(native.image[rva:rva + 16], BASE + rva))
        actual = f"{insn.mnemonic} {insn.op_str}".rstrip()
        if actual != expected:
            raise ValueError(f"Instruction {rva:08X}: {actual!r} != {expected!r}")
        instructions.append({"rva": f"{rva:08X}", "instruction": actual,
                             "raw_hex": bytes(insn.bytes).hex()})
    load = next(native.md.disasm(native.image[0xB3204:0xB3214], BASE + 0xB3204))
    constant_rva = load.address + load.size + load.operands[-1].mem.disp - BASE
    weight = struct.unpack_from("<f", native.image, constant_rva)[0]
    if weight != 1.0:
        raise ValueError("Expected original sampler weight 1.0")

    args.out.mkdir(parents=True)
    asm_dir = args.out / "asm"
    asm_dir.mkdir()
    asm = []
    for rva in (0x1E3FE0, 0xB3200, 0xD78060, 0xD785B0):
        entry = native.entry(rva)
        if entry is None or entry[0] != rva:
            raise ValueError(f"Expected owned entry {rva:08X}")
        lines = []
        for start, end, unwind in native.groups[native.owners[entry[0]]]:
            lines.append(f"; unwind part {start:08X}..{end:08X}, info {unwind:08X}")
            for insn in native.md.disasm(native.image[start:end], BASE + start):
                lines.append(f"{insn.address - BASE:08X}: {insn.mnemonic} {insn.op_str}".rstrip())
        path = asm_dir / f"{rva:08X}.asm"
        path.write_text("\n".join(lines) + "\n", encoding="utf8")
        asm.append(record(path))
    report = {
        "status": "current_kind44_callback_to_two_list_record_writers_static_contract",
        "analysis_tool": record(_project_path(Path(__file__))),
        "current_image": record(native.path),
        "evidence_inputs": [record(_project_path(PROJECT / p)) for p in pins],
        "callback": {
            "kind": 44, "entry": "001E3FE0", "vtable_offset": "78",
            "state_argument": "RDX", "output_argument": "R8",
            "validity_gate": "B31F0(state); false skips B3200",
            "sampler": "B3200(state, output)",
        },
        "state_inputs": {
            "reference": "12 bytes at state+10; populated by B26C0 from the original 3D9F20 result",
            "list_choice": "state byte+9 == 1 selects D78060, otherwise D785B0",
            "time": "state+24 float32, clamped to >=0 by either insertion function",
            "weight": {"value": weight, "constant_rva": f"{constant_rva:08X}",
                       "raw_hex": native.image[constant_rva:constant_rva + 4].hex()},
        },
        "output_contract": {
            "clear": "B3200 clears dword output+C8 before either call, including both list counts",
            "state_kind_1": {"writer": "D78060", "record_base": "00", "stride": 24,
                             "selector_base": "60", "count": "C8", "capacity": 4},
            "other_state_kind": {"writer": "D785B0", "record_base": "64", "stride": 24,
                                 "selector_base": "C4", "count": "C9", "capacity": 4},
            "record": {"00..0B": "copy of state+10..1B", "0C": "weight float32",
                       "10": "max(state+24, 0) float32",
                       "14..17": "cleared before optional 140BFC0 initialization; final value not established"},
            "important_boundary": "This sampler's output is not identified as 28CC solely from layout. A separately traced caller must prove the scratch-to-controller merge.",
        },
        "original_instruction_evidence": instructions,
        "asm_artifacts": asm,
        "confirmed": {
            "static_callback_to_list_writer": True,
            "actual_kind44_state_admission_observed": False,
            "actual_selected_clip_observed": False,
            "actual_output_is_28CC_proven_by_this_report": False,
            "complete_pose_composition_restored": False,
            "release_or_ammo_event_identified": False,
            "native_executed": False, "game_executed": False, "MOD_modified": False,
        },
    }
    path = args.out / "state_list_sampler_contract.json"
    path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf8")
    print(json.dumps({"report": str(path.resolve()), "sha256": sha(path),
                      "instructions_checked": len(instructions), "asm_files": len(asm),
                      "native_executed": False, "game_executed": False}))


if __name__ == "__main__":
    main()
