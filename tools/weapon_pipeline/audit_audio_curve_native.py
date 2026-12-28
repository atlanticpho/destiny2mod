"""Locate current-image conversion helpers from distinctive coefficient loads."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import struct
from pathlib import Path
from divinity_current_native_index import CurrentNativeIndex
from divinity_current_native_index import BASE
from capstone import x86 as cx


def run(out):
    out = _project_path(Path(out)); out.mkdir(parents=True, exist_ok=True); index = CurrentNativeIndex()
    report = []
    for number in [.0012712094, .04148775]:
        at = 0; hits = []
        while True:
            at = index.image.find(struct.pack('<f', number), at)
            if at < 0: break
            refs = index.rip_references(at)
            hits.append(dict(rva=hex(at), references=refs))
            for row in refs:
                owner = int(row['owner'], 16)
                if 0x1d40000 <= owner < 0x1f40000: index.dump(owner, out/(f'{owner:08X}.asm'))
            at += 1
        report.append(dict(constant=number, hits=hits))
    calls = []
    for target in [0x18bf220, 0x1d54d10]:
        at = 0
        while True:
            at = index.image.find(b'\xe8', at, 0x215c000)
            if at < 0: break
            if at + 5 + struct.unpack_from('<i', index.image, at+1)[0] == target:
                entry = index.entry(at)
                if entry:
                    calls.append(dict(target=hex(target), at=hex(at), owner=hex(index.owners[entry[0]])))
                    index.dump(at, out/f'caller-{index.owners[entry[0]]:08X}.asm')
            at += 1
    (out/'candidates.json').write_text(json.dumps(dict(constants=report, calls=calls), indent=2)+'\n')
    constants = {}
    for entry in index.entries:
        if not (0x1d54000 <= entry[0] < 0x1d553d0 or 0x1d5e000 <= entry[0] < 0x1d5f000): continue
        for ins in index.md.disasm(index.image[entry[0]:entry[1]], BASE+entry[0]):
            for op in ins.operands:
                if op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP:
                    at = ins.address+ins.size+op.mem.disp-BASE
                    if 0 <= at <= len(index.image)-4:
                        constants[f'{ins.address-BASE:08X}'] = dict(target=hex(at), float=struct.unpack_from('<f',index.image,at)[0], bits=struct.unpack_from('<I',index.image,at)[0])
        index.dump(entry[0], out/f'adjacent-{index.owners[entry[0]]:08X}.asm')
    (out/'constants.json').write_text(json.dumps(constants,indent=2)+'\n')
    print(json.dumps(dict(call_count=len(calls), constant_count=len(constants), constants=report,
        adjacent_functions=sorted({hex(index.owners[e[0]]) for e in index.entries if 0x1d54000 <= e[0] < 0x1d553d0})),indent=2))


if __name__ == '__main__': run('build/business-native-audio-20261009/curve-native')
