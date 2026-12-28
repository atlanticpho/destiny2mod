"""Join owned Solar source programs to current emitter consumers, without evaluation.

Retains dynamic expressions and their external leaves. Does not execute a VM,
run an effect, install resources, choose a phase or invent an emission count.
"""
import argparse
import hashlib
import json
import struct
from pathlib import Path


def pin(path):
    path = Path(path).resolve()
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def terms(node):
    if not isinstance(node, dict):
        return
    yield node
    if 'arg' in node:
        yield from terms(node['arg'])
    for child in node.get('args', []):
        yield from terms(child)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--inventory', type=Path, required=True)
    ap.add_argument('--native-abi', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    a = ap.parse_args()
    if a.out.exists():
        raise FileExistsError('Fresh source evidence output required')
    inventory = json.loads(a.inventory.read_text(encoding='utf8'))
    abi = json.loads(a.native_abi.read_text(encoding='utf8'))
    if abi['source_version'] != inventory['source_version']:
        raise ValueError('Source/native version mismatch')
    rows = []
    for owned in inventory['rows']:
        source = pin(owned['program_source']['path'])
        if source['sha256'] != owned['program_source']['sha256']:
            raise ValueError('Original CPU program drift')
        raw = Path(source['path']).read_bytes()
        decoded_path = Path(owned['decoded_program'])
        decoded = json.loads(decoded_path.read_text(encoding='utf8'))
        if decoded['source_sha256'] != source['sha256']:
            raise ValueError('Decoded AST is not for these source bytes')
        defaults = sum(decoded['defaults'], [])
        roles = {}
        for offset, role in abi['roles'].items():
            relative = int(offset, 16)
            bank, scalar = struct.unpack_from('BB', raw, 0x88+relative)
            reg, lane = divmod(scalar, 4)
            item = dict(role=role['role'], descriptor_relative_offset=offset,
                        program_offset=hex(0x88+relative), bank=bank,
                        scalar_index=scalar, register=reg, lane=lane,
                        current_consumer_evidence=role)
            if bank == 0xFF:
                item.update(optional_descriptor_absent=True)
            elif bank == 6:
                item.update(static_original_default=defaults[scalar])
            else:
                writers = []
                # All source writers are retained; initialization is stage7
                # then0, and stage1 runs before emission in the current code.
                for stage, statements in enumerate(decoded['stages']):
                    for statement in statements:
                        target = statement.get('target')
                        if not target or target[:2] != [bank, reg]:
                            continue
                        # Decoder field selector describes vector components.
                        fields = {0:[0,1,2,3], 1:[0,1,2], 2:[0,1], 3:[2,3],
                                  4:[0], 5:[1], 6:[2], 7:[3]}
                        if lane not in fields[target[2]]:
                            continue
                        leaves = list(terms(statement['expression']))
                        writers.append(dict(stage=stage, statement=statement,
                            read_addresses=sorted({tuple(t['address']) for t in leaves if t.get('op')=='read'}),
                            channels=sorted({t['key'] for t in leaves if t.get('op')=='channel'}),
                            host_scalars=sorted({t['index'] for t in leaves if t.get('op')=='host_scalar'}),
                            expression_evaluated=False))
                item.update(source_writers=writers, dynamic_provider_closed=False)
            roles[offset] = item
        rows.append(dict(group=owned['group'], particle=owned['particle'],
                         program=owned['program'], source=source,
                         decoded_ast=pin(decoded_path), emission_roles=roles,
                         original_stage_lengths=list(struct.unpack_from('<8H', raw, 0x78)),
                         original_program_flags=f'{struct.unpack_from("<I", raw, 0x44)[0]:08X}',
                         source_phase_verified=owned['source_phase_verified'],
                         native_record_gate_and_LOD_required=True))
    report = dict(schema=1, source_version=inventory['source_version'],
                  inventory=pin(a.inventory), native_abi=pin(a.native_abi), tool=pin(__file__),
                  owned_declarations=len(rows), unique_programs=len({r['program'] for r in rows}),
                  rows=rows, expression_evaluated=False, native_code_executed=False,
                  VM_executed=False, GL_run=False, MC_run=False,
                  individual_effect_test_run=False, production_modified=False,
                  exhaustive_whole_skill_proven=False, complete_skill=False,
                  full_skill_test_allowed=False)
    a.out.mkdir(parents=True)
    with (a.out/'report.json').open('x', encoding='utf8') as f:
        json.dump(report, f, indent=2, allow_nan=False)
        f.write('\n')
    print(json.dumps(dict(out=str(a.out), declarations=len(rows),
                         unique_programs=report['unique_programs'], expression_evaluated=False)))


if __name__ == '__main__':
    main()
