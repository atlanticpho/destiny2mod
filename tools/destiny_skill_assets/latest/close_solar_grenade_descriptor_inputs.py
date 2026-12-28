"""Join original Solar CPU descriptor inputs to current native producers.

Static decoding only. Does not evaluate source expressions or execute native
code, VM, shader, Minecraft, or any individual effect.
"""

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

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'tools/weapon_pipeline'))]
from divinity_current_native_index import CurrentNativeIndex, BASE

FIELDS = ((0, 1, 2, 3), (0, 1, 2), (0, 1), (2, 3), (0,), (1,), (2,), (3,))


def pin(path):
    path = _project_path(Path(path)).resolve()
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def terms(node):
    if isinstance(node, dict):
        yield node
        for value in node.values():
            yield from terms(value)
    elif isinstance(node, list):
        for value in node:
            yield from terms(value)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--inventory', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    if args.out.exists():
        raise FileExistsError('A fresh static evidence directory is required')
    native = CurrentNativeIndex()
    args.out.mkdir(parents=True)
    snapshots = []
    for rva in (0x18FD340, 0x38F0C0, 0x3906D0, 0x1911E60, 0x77B710):
        p = args.out / f'{rva:08X}.asm'
        native.dump(rva, p)
        snapshots.append(pin(p))
    # Explicit, source-bounded leaf bodies. All direct conditional targets of
    # these bodies stay inside the given ranges; no bytes after final ret used.
    for start, end in ((0x5EDF00, 0x5EE0D9), (0x5EE650, 0x5EE656),
                       (0x38DE90, 0x38DEE5)):
        p = args.out / f'{start:08X}_bounded_leaf.asm'
        ins = list(native.md.disasm(native.image[start:end], BASE + start))
        if ins[-1].address + ins[-1].size != BASE + end or ins[-1].mnemonic != 'ret':
            raise ValueError('Leaf body does not end at the selected source return')
        p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in ins)+'\n', encoding='utf8')
        snapshots.append(pin(p))
    evidence = {}
    for address, expected in {
        0x18FD60A: 'call 0x14075b300',
        0x18FD61F: 'call 0x14075b300',
        0x18FD629: 'cmp byte ptr [rax + 0x50], 0xff',
        0x18FD633: 'cmp qword ptr [rsi + 0x258], 0',
        0x18FD6B5: 'call 0x1405edf00',
        0x18FD6DD: 'call 0x1405ee650',
        0x18FD6E2: 'movss dword ptr [rbx + rdi*4], xmm0',
        0x18FD6FF: 'mov dword ptr [rcx + rdx*4], 0x3f800000',
        0x38FA5A: 'call 0x141911e60',
        0x38FA93: 'call 0x14075b300',
        0x38FAA9: 'call 0x14075b300',
        0x38FB15: 'movzx ecx, word ptr [rax + 4]',
        0x38FB73: 'movss dword ptr [rcx + rdx*4], xmm1',
        0x39090A: 'mov dword ptr [rax + rcx*4], r14d',
        0x5EE650: 'movss xmm0, dword ptr [rcx + 0xc]',
    }.items():
        ins = next(native.md.disasm(native.image[address:address+15], BASE+address))
        actual = ins.mnemonic + ' ' + ins.op_str
        if actual != expected:
            raise ValueError(f'Current source instruction drift at {address:X}: {actual}')
        evidence[f'{address:08X}'] = actual
    roles = {
        2: dict(role='normalized emitter age', relative_offset='04',
                producer='3906D0 clears after stages7/0; 38F0C0 advances by delta/effect+88 and caps at1 before stage1',
                native_producer_closed=True, full_live_inputs_closed=False,
                remaining=['effect+88 lifetime value and whole-skill source phase selection']),
        32: dict(role='view distance fade', relative_offset='40',
                 producer='1911E60 result via75B300(index20); source effect flags may force1',
                 native_producer_closed=True, full_live_inputs_closed=False,
                 remaining=['actual view and bounds/scale providers; source effect flags']),
        40: dict(role='initial scene sample w', relative_offset='50',
                 producer='18FD340: provider258 exists =>5EDF00(position,scene)->5EE650.w; absent=>literal1',
                 native_producer_closed=True, full_live_inputs_closed=False,
                 remaining=['source instance258 provider and scene coefficients/globals; no inferred neutral fallback']),
        51: dict(role='scaled view-to-bounds surface distance', relative_offset='66',
                 producer='1911E60: max(length(view.xyz-bounds.xyz)-bounds.w,0)*sceneScale; via75B300(index33)',
                 native_producer_closed=True, full_live_inputs_closed=False,
                 remaining=['actual view and bounds/scale providers']),
    }
    inventory = json.loads(args.inventory.read_text(encoding='utf8'))
    rows = []
    seen = set()
    for owned in inventory['rows']:
        if owned['program'] in seen:
            continue
        seen.add(owned['program'])
        source = pin(owned['program_source']['path'])
        if source['sha256'] != owned['program_source']['sha256']:
            raise ValueError('Original CPU bytes changed')
        raw = _project_path(Path(source['path'])).read_bytes()
        decoded_path = _project_path(Path(owned['decoded_program']))
        decoded = json.loads(decoded_path.read_text(encoding='utf8'))
        if decoded['source_sha256'] != source['sha256']:
            raise ValueError('Decoded AST source mismatch')
        descriptors = []
        for index in range(0x39):
            bank, scalar = struct.unpack_from('BB', raw, 0x88+index*2)
            descriptors.append(dict(index=index, relative_offset=f'{index*2:02X}', bank=bank,
                                    scalar=scalar, register=scalar//4, lane=scalar%4,
                                    native_producer=roles.get(index)))
        reads = set()
        writes = {}
        for stage, statements in enumerate(decoded['stages']):
            for statement in statements:
                target = statement.get('target')
                if target and target[0] == 5:
                    for lane in FIELDS[target[2]]:
                        writes.setdefault((target[1], lane), []).append(dict(stage=stage, offset=statement['offset']))
                for node in terms(statement.get('expression')):
                    if node.get('op') == 'read' and node['address'][0] == 5:
                        _, reg, field = node['address']
                        reads.update((reg, lane) for lane in FIELDS[field])
        input_lanes = []
        for reg, lane in sorted(reads):
            matches = [d for d in descriptors if d['bank'] == 5 and d['register'] == reg and d['lane'] == lane]
            input_lanes.append(dict(register=reg, lane=lane, source_vm_writers=writes.get((reg,lane), []),
                                    matching_descriptors=matches,
                                    evaluation_or_test_performed=False))
        rows.append(dict(program=owned['program'], source=source, decoded=pin(decoded_path),
                         bank5_read_lanes=input_lanes,
                         original_distance_fade_fields=dict(zip(('far_cutoff_134','far_range_138','near_start_13C','near_range_140'),
                                                              struct.unpack_from('<4f', raw, 0x134)))))
    report = dict(schema=1, source_version=inventory['source_version'],
                  inventory=pin(args.inventory), tool=pin(__file__), native_image_sha256=native.sha256,
                  producer_roles=roles, exact_current_instructions=evidence, native_snapshots=snapshots,
                  original_cpu_programs=rows,
                  correction='Generic bank5 rows are program-specific;3574F row3 is descriptors40/51/32/2, not a fixed engine default vector',
                  source_only=True, expression_evaluated=False, VM_run=False, native_code_executed=False,
                  GL_run=False, MC_run=False, whole_skill_complete=False, full_skill_test_allowed=False)
    p = args.out / 'report.json'
    p.write_text(json.dumps(report,indent=2,allow_nan=False)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(p), program_count=len(rows), complete_skill=False)))


if __name__ == '__main__':
    main()
