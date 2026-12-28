"""Audit current call-site namespace operands; no live actor identity inference.

This is a bounded continuation of the DC/359 import-owner audit. It reads only
the already located DAB10 callers and current SHA-frozen instructions. A nearby
constant is recorded as a candidate, never silently treated as a dominating
definition across branches or an instantiated weapon-owned publisher.
"""
import argparse
import struct
from pathlib import Path

from capstone import x86 as cx
from decode_action_selectors import fnv
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_motion import read, write


def run(callers, out):
    out = Path(out)
    index = CurrentNativeIndex()
    labels = {fnv(s): s for s in ('', 'parent', 'weapon', 'owner', 'projectile',
        'player', 'child', 'equipment', 'first_person', 'character', 'target',
        'creator', 'source', 'actor', 'attachment', 'perk')}
    rows = []
    for row in read(callers):
        if row['target'] != '000DAB10':
            continue
        owner, call = int(row['owner'], 16), int(row['call'], 16)
        insns = [i for a, b, _ in index.groups[owner]
                 for i in index.md.disasm(index.image[a:b], BASE+a)]
        where = next(i for i, ins in enumerate(insns) if ins.address == BASE+call)
        scope = insns[max(0, where-24):where]
        constants = []
        for ins in scope:
            if ins.mnemonic != 'mov' or len(ins.operands) != 2:
                continue
            src = ins.operands[1]
            if src.type == cx.X86_OP_MEM and src.mem.base == cx.X86_REG_RIP and src.size == 4:
                at = ins.address+ins.size+src.mem.disp-BASE
                value = struct.unpack_from('<I', index.image, at)[0]
                constants.append(dict(instruction=f'{ins.address-BASE:08X}',
                    source_rva=f'{at:08X}', value=f'{value:08X}',
                    fnv_label=labels.get(f'{value:08X}')))
            elif src.type == cx.X86_OP_IMM and src.size == 4:
                value = src.imm & 0xffffffff
                constants.append(dict(instruction=f'{ins.address-BASE:08X}',
                    value=f'{value:08X}', fnv_label=labels.get(f'{value:08X}')))
        rows.append(dict(owner=row['owner'], call=row['call'],
            preceding_instructions=[f'{ins.address-BASE:08X}: {ins.mnemonic} {ins.op_str}' for ins in scope],
            nearby_constant_operands=constants,
            actual_actor_identity_recovered=False))
    report = dict(schema=1, current_image_sha256=index.sha256,
        bounded_call_sites=len(rows), call_sites=rows,
        original_runtime_factory_executed=False, production_changed=False,
        policy='Nearby operands are static call-site evidence only; namespace-to-actual-actor and publisher still require a typed source relationship.')
    write(out/'report.json', report)
    print('CURRENT_NAMESPACE_CALL_SITES', len(rows))
    for row in rows:
        print(row['owner'], row['call'], [(x['value'], x.get('fnv_label')) for x in row['nearby_constant_operands']])


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--callers', required=True)
    p.add_argument('--out', required=True)
    a = p.parse_args()
    run(a.callers, a.out)
