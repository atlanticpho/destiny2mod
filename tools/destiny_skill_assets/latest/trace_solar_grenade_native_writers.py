"""Source-only static writer/caller evidence for Solar Grenade channels.

Uses the SHA-locked current executable image. No native code is executed and
no GL, MC, production resource or QA source is touched. Field offsets alone
are candidates, not proof that two unrelated objects have the same type.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(ROOT/'build/weapon-tools/python'))]
import numpy as np
from capstone import CS_AC_WRITE
from capstone import x86_const as cx
from divinity_current_native_index import BASE, CurrentNativeIndex


def pin(path):
    path = _project_path(Path(path)); blob = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(blob), sha256=hashlib.sha256(blob).hexdigest())


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--call-target', action='append', default=[])
    ap.add_argument('--field-offset', action='append', default=[])
    ap.add_argument('--include-member-reads', action='store_true')
    args = ap.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh evidence directory required')
    args.out.mkdir(parents=True)
    native = CurrentNativeIndex(); start, end = 0x1000, 0x215C000
    blob = native.image[start:end]; decoded = {}; dumped = {}

    def owner_instructions(position):
        entry = native.entry(position)
        if entry is None:
            return None, []
        if entry[0] not in decoded:
            decoded[entry[0]] = list(native.md.disasm(native.image[entry[0]:entry[1]], BASE+entry[0]))
        return native.owners[entry[0]], decoded[entry[0]]

    def evidence(owner):
        if owner not in dumped:
            destination = args.out/f'{owner:08X}.asm'; native.dump(owner, destination)
            dumped[owner] = pin(destination)
        return dumped[owner]

    calls = {}
    for value in args.call_target:
        target = int(value, 16); candidates = []
        for alignment in range(4):
            count = (len(blob)-alignment)//4
            offsets = np.arange(count, dtype='i8')*4+alignment+start
            values = np.frombuffer(blob, '<i4', count=count, offset=alignment).astype('i8')
            candidates.extend(offsets[np.flatnonzero(values+offsets+4 == target)].tolist())
        rows = []
        for displacement in sorted(candidates):
            owner, instructions = owner_instructions(displacement)
            for ins in instructions:
                if (ins.address == BASE+displacement-1 and ins.mnemonic in ('call', 'jmp')
                    and ins.operands[0].type == cx.X86_OP_IMM
                    and ins.operands[0].imm == BASE+target):
                    rows.append(dict(site=f'{ins.address-BASE:08X}', owner=f'{owner:08X}',
                        instruction=ins.mnemonic+' '+ins.op_str, disassembly=evidence(owner)))
        calls[f'{target:08X}'] = rows

    fields = {}
    for value in args.field_offset:
        offset = int(value, 16); needle = struct.pack('<I', offset); position = start; rows = []
        while True:
            position = native.image.find(needle, position, end)
            if position < 0:
                break
            owner, instructions = owner_instructions(position)
            for ins in instructions:
                if not ins.address <= BASE+position < ins.address+ins.size:
                    continue
                operands = [op for op in ins.operands if op.type == cx.X86_OP_MEM
                    and op.mem.disp == offset and op.mem.base != cx.X86_REG_RIP
                    and (args.include_member_reads or op.access & CS_AC_WRITE)]
                if operands:
                    rows.append(dict(site=f'{ins.address-BASE:08X}', owner=f'{owner:08X}',
                        instruction=ins.mnemonic+' '+ins.op_str, disassembly=evidence(owner),
                        object_type_verified=False))
            position += 1
        fields[f'{offset:X}'] = rows
    report = dict(schema=1, inventory_hash=2216698406, tool=pin(__file__),
        image=dict(path=str(native.path.resolve()), sha256=native.sha256),
        calls=calls, field_write_candidates=fields, includes_member_reads=args.include_member_reads,
        functions=list(dumped.values()),
        admission='Instruction operands in current unwind entries; leaf functions without unwind remain outside this candidate index.',
        native_executed=False, GL_MC_run=False, production_or_QA_modified=False)
    (args.out/'receipt.json').write_text(json.dumps(report, indent=2)+'\n', encoding='utf8')
    print(json.dumps(dict(output=str(args.out), call_counts={k:len(v) for k,v in calls.items()},
        field_candidate_counts={k:len(v) for k,v in fields.items()}, native_executed=False)))


if __name__ == '__main__':
    main()
