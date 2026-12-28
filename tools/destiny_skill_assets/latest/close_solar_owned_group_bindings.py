"""Convert every actually owned Solar group and its input port; no formula runs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from collections import Counter
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent),
               str(_project_path(ROOT/'build/weapon-tools/python'))]
from source_fire_effects import sequence_nodes
from close_solar_grenade_group_dispatch import predicate
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')

def pin(path):
    path = _project_path(Path(path))
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

def h(value):
    return f'0x{value & 0xFFFFFFFF:08X}'

def f(value):
    return 'Float.intBitsToFloat('+h(struct.unpack('<I', struct.pack('<f', value))[0])+')'

def java_predicate(row):
    return 'null' if row is None else ('new NativeSolarSourceGroup.Predicate('
        +str(row['kind'])+','+str(row['offset'])+',hex("'+row['raw']+'"))')

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--recursive-report', type=Path, required=True)
    ap.add_argument('--graph-bindings', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--replace-owned-snapshot', type=Path)
    args = ap.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    recursive = json.loads(args.recursive_report.read_text())
    bindings = json.loads(args.graph_bindings.read_text())
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    schemas = CurrentSchemaIndex(native)
    schema_rows = {tag: schemas.schema(tag) for tag in (
        '808091D9','808091E3','808091E5','808091FD','8080976E')}
    if {tag: row['declared_value_size'] for tag,row in schema_rows.items()} != {
        '808091D9':88,'808091E3':64,'808091E5':64,'808091FD':24,'8080976E':116}:
        raise ValueError('Original group/predicate/mask declared size changed')
    bound = {}
    for row in bindings['binding_rows']:
        bound.setdefault((row['sequence'], row['bound_index']), []).append(row)
    rows = []
    methods = []
    cases = []
    kinds = Counter()
    predicates = Counter()
    source_locks = []
    for entry in recursive['expanded']:
        if entry['role'] != 'sequence':
            continue
        tag = entry['tag']
        path = _project_path(Path(entry['source']['path']))
        if pin(path)['sha256'] != entry['source']['sha256']:
            raise ValueError('Owned sequence source changed')
        source_locks.append(pin(path))
        data = path.read_bytes()
        nodes = sequence_nodes(data)
        by_index = {(node['group'], node['index']): node for node in nodes}
        java_rows = []
        for node in nodes:
            if node['group'] != 'group':
                continue
            at = node['offset']
            kind, repeats, forever, selector = data[at+28:at+32]
            if kind not in (0, 1, 6):
                raise ValueError('Unclosed group dispatch kind')
            kinds[kind] += 1
            start = predicate(data, at, 48)
            finish = predicate(data, at, 56)
            for condition in (start, finish):
                if condition is None:
                    continue
                predicates[condition['kind']] += 1
                if condition['kind'] not in (0, 3):
                    raise ValueError('Unclosed predicate kind')
                if condition['kind'] == 0:
                    condition['actual_bound_ports'] = bound.get((tag, condition['source_channel_index']), [])
                    if not condition['actual_bound_ports']:
                        raise ValueError('Range predicate has no original bound port')
                else:
                    # 91FD is24B.0941E0 receives source+8; its+8 pointer is source+16.
                    condition['raw'] = data[condition['offset']:condition['offset']+24].hex()
                    relative_mask = struct.unpack_from('<q', data, condition['offset']+16)[0]
                    if not relative_mask:
                        raise ValueError('New null typed mask requires its original branch')
                    mask_at = condition['offset']+16+relative_mask
                    if mask_at < 4 or mask_at+116 > len(data) or struct.unpack_from('<I',data,mask_at-4)[0] != 0x8080976E:
                        raise ValueError('Kind3 mask is not actual declared976E source')
                    condition['typed_mask'] = dict(schema='8080976E', offset=mask_at,
                        declared_size=116, raw=data[mask_at:mask_at+116].hex())
            count = struct.unpack_from('<I', data, at+32)[0]
            relative = struct.unpack_from('<q', data, at+40)[0]
            pointer = at+56+relative if relative else 0
            if count and (not pointer or pointer+count*4 > len(data)):
                raise ValueError('Group child array leaves source')
            children = []
            for value in struct.unpack_from(f'<{count}I', data, pointer) if count else ():
                child_type = 'work' if value & 255 else 'group'
                child_index = value >> 16
                child = by_index[(child_type, child_index)]
                flags = struct.unpack_from('<I', data, child['offset']+8)[0]
                children.append(dict(work=child_type == 'work', index=child_index,
                                     packed=h(value), blocking=(flags & 1) == 0))
            gate = None
            if kind == 6:
                low, high, index, key, restart, transform = struct.unpack_from('<ffII2B', data, at+64)
                gate = dict(minimum=low, maximum_exclusive=high, bound_index=index,
                            key=h(key), selector=selector, restart=restart != 0, transform=transform != 0,
                            actual_bound_ports=bound.get((tag, index), []))
                if not gate['actual_bound_ports']:
                    raise ValueError('Kind6 group has no original bound port')
                if selector != 255 or transform != 0:
                    raise ValueError('New kind6 scope branch requires its actual consumer')
            flags = struct.unpack_from('<I', data, at+8)[0]
            delays = struct.unpack_from('<2f', data, at+12)
            durations = struct.unpack_from('<2f', data, at+20)
            row = dict(sequence=tag, **node, kind=kind, flags=flags,
                       parent_packed=h(struct.unpack_from('<I', data, at+4)[0]),
                       delay_range=list(delays), duration_range=list(durations),
                       repeat_count=repeats, repeat_forever=forever != 0,
                       start_predicate=start, finish_predicate=finish,
                       channel_gate=gate, children=children,
                       original_record_hex=data[at:at+(88 if kind == 6 else 64)].hex())
            rows.append(row)
            child_code = 'List.of('+','.join('new NativeSolarSourceGroup.Child('
                +str(c['work']).lower()+','+str(c['index'])+','+str(c['blocking']).lower()+')' for c in children)+')'
            gate_code = 'null' if gate is None else 'new NativeSolarSourceGroup.Range('+f(gate['minimum'])+','+f(gate['maximum_exclusive'])+')'
            definition = 'new NativeSolarSourceGroup.Definition('+','.join([
                str(kind), h(flags), f(durations[0]), f(durations[1]), str(repeats),
                str(forever != 0).lower(), java_predicate(start), java_predicate(finish),
                gate_code, str(bool(gate and gate['restart'])).lower(), child_code])+')'
            clock = 'new NativeSolarWorkClock.SourceDefinition('+','.join([
                str(kind), h(flags), f(delays[0]), f(delays[1]), f(durations[0]), f(durations[1])])+')'
            java_rows.append('            new Row('+','.join([str(node['index']), str(at),
                h(int(node['name_hash'], 16)), row['parent_packed'],
                str(-1 if gate is None else gate['bound_index']),
                'hex("'+row['original_record_hex']+'")', definition, clock,
                'List.of('+','.join('new Mask('+str(p['offset'])+','
                    +str(p['typed_mask']['offset'])+',hex("'+p['typed_mask']['raw']+'"))'
                    for p in (start,finish) if p and p['kind']==3)+')'])+')')
        name = 'source'+tag
        cases.append('            case 0x'+tag+' -> '+name+'();')
        methods.append('    // Original SHA256 '+entry['source']['sha256']+'\n'
            +'    private static List<Row> '+name+'() {\n        return List.of(\n'
            +',\n'.join(java_rows)+'\n        );\n    }\n')
    content = '''package com.atlanticpho.destiny2mod.client.render;

import java.util.HexFormat;
import java.util.List;

/** All actual-owned group declarations. Unregistered; no source formula is evaluated. */
final class NativeSolarSequenceGroupSources {
    /** A typed976E pointed resource, distinct from the24-byte91FD definition. */
    record Mask(int predicateOffset, int sourceOffset, byte[] sourceBytes) {
        Mask { sourceBytes = sourceBytes.clone(); }
        @Override public byte[] sourceBytes() { return sourceBytes.clone(); }
    }
    record Row(int index, int offset, int nameHash, int parentPacked, int channelBoundIndex,
               byte[] sourceBytes, NativeSolarSourceGroup.Definition definition,
               NativeSolarWorkClock.SourceDefinition delayDefinition, List<Mask> masks) {
        Row { sourceBytes = sourceBytes.clone(); masks = List.copyOf(masks); }
        @Override public byte[] sourceBytes() { return sourceBytes.clone(); }
        NativeSolarSequenceOwner.Group ownerDefinition() {
            return new NativeSolarSequenceOwner.Group(definition, parentPacked, delayDefinition);
        }
        Mask originalMask(int predicateOffset) {
            for (Mask mask : masks) if (mask.predicateOffset() == predicateOffset) return mask;
            throw new IllegalArgumentException("Missing actual typed976E mask");
        }
    }
    static List<Row> source(int originalSequence) {
        return switch (originalSequence) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Not an actual-owned Solar sequence");
        };
    }
    private static byte[] hex(String bytes) { return HexFormat.of().parseHex(bytes); }
'''+ '\n'.join(methods)+'''    private NativeSolarSequenceGroupSources() {}
}
'''
    java = _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSequenceGroupSources.java')
    if java.exists() and java.read_text() != content:
        if not args.replace_owned_snapshot or java.read_bytes() != args.replace_owned_snapshot.read_bytes():
            raise ValueError('Preserve differing Java source')
    java.write_text(content)
    snapshot = args.out/java.name
    snapshot.write_bytes(java.read_bytes())
    evidence = EV/'solar_grenade_group_source_closure_run1'
    report = dict(schema=1, item=2216698406, tool=pin(__file__), recursive=pin(args.recursive_report),
                  graph_bindings=pin(args.graph_bindings), source_locks=source_locks,
                  image=pin(native.path), source_schemas=schema_rows,
                  native=[pin(evidence/name) for name in ('010E8680.asm','010ED290.asm')],
                  tag_predicate_native=[pin(_project_path(Path('E:/A2/solar_child_adjustment_closure_20261013_run3/native'))/name)
                    for name in ('000941E0.asm','000940F0.asm','00093D20.asm')],
                  groups=rows, kind_counts=dict(kinds), predicate_counts=dict(predicates),
                  unregistered_java=dict(current=pin(java), snapshot=pin(snapshot)),
                  original_predicate_missing_provider=False, source_only=True,
                  expressions_evaluated=False, native_executed=False, compiled=False,
                  VM_GL_MC_run=False, registered=False, whole_skill_complete=False,
                  whole_skill_test_allowed=False)
    dest = args.out/'report.json'
    dest.write_text(json.dumps(report, indent=2, allow_nan=False)+'\n')
    print(json.dumps(dict(receipt=pin(dest), sequences=len(source_locks), groups=len(rows),
                          kind_counts=dict(kinds), predicates=dict(predicates))))

if __name__ == '__main__':
    main()
