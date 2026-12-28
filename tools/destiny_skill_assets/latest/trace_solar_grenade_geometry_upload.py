"""Static current-image cross-references for original Solar geometry streams.

Only disassembles the SHA-frozen original image. No original function, VM,
shader, particle, renderer or game is executed.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import struct
import numpy as np
import prepare_solar_grenade_field_owner as base
from divinity_current_native_index import CurrentNativeIndex, BASE

IMAGE = _project_path(base.ROOT / 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'


def direct_references(native, target):
    result = []
    blob = native.image
    starts = np.frombuffer(blob[0x1000:0x215c000], dtype='u1')
    for opcode in (0xE8, 0xE9):
        for index in (np.flatnonzero(starts == opcode) + 0x1000).tolist():
            if index + 5 > len(blob) or index + 5 + struct.unpack_from('<i', blob, index+1)[0] != target:
                continue
            entry = native.entry(index)
            if entry is None:
                continue
            instructions = native.md.disasm(blob[entry[0]:entry[1]], BASE+entry[0])
            ins = next((x for x in instructions if x.address == BASE+index), None)
            if ins is not None and ins.mnemonic in ('call', 'jmp'):
                result.append(dict(rva=f'{index:08X}', owner=f'{native.owners[entry[0]]:08X}',
                    instruction=ins.mnemonic+' '+ins.op_str, target=f'{target:08X}'))
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    parser.add_argument('--targets', nargs='+', default=['76F220', '1912900', '77C410', '38F0C0'])
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh static evidence output required')
    args.out.mkdir(parents=True)
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    rows, functions = [], {}
    for target_text in args.targets:
        target = int(target_text, 16)
        references = direct_references(native, target)
        rip = native.rip_references(target)
        rows.append(dict(target=f'{target:08X}', direct_references=references, rip_references=rip))
        for rva in {target} | {int(r['owner'], 16) for r in references} | {int(r['owner'], 16) for r in rip}:
            if f'{rva:08X}' in functions:
                continue
            path = args.out / 'functions' / f'{rva:08X}.asm'
            if native.entry(rva):
                native.dump(rva, path)
            else:
                path.parent.mkdir(parents=True, exist_ok=True)
                instructions = []
                for ins in native.md.disasm(native.image[rva:rva+4096], BASE+rva):
                    instructions.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
                    if ins.mnemonic == 'ret':
                        break
                path.write_text('; Bounded leaf instructions, first ret only; no unwind boundary\n'+'\n'.join(instructions)+'\n', encoding='utf8')
            functions[f'{rva:08X}'] = base.ref(path)
    base.save(args.out / 'report.json', dict(source_image=base.ref(IMAGE), tool=base.ref(__file__),
        references=rows, functions=functions, source_only=True, native_code_executed=False,
        VM_run=False, GL_run=False, MC_run=False, complete_skill=False))
    print(dict(out=str(args.out), references=[(r['target'], len(r['direct_references']), len(r['rip_references'])) for r in rows]))


if __name__ == '__main__':
    main()
