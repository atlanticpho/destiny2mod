"""Audit the installed D2 Ghost scan sequences; never infer emitters from names.

The current 80809AD8 wrapper uses 80809B06 graph components, unlike the older
grenade sequence layout. All arrays are bounded and typed; graph references
must reciprocate. Unknown fields remain offset-labelled source data.
"""
import argparse
import hashlib
import json
import math
import struct
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
ROOTS = {
    'scan_start': ('80CEBD01', '80CF14FF'),
    'scan_aura': ('80CEBDBF', '80CF1505'),
    'scan_loop': ('80CEBCFE', '80CF14AE'),
    'scan_end': ('80CEBDBD', '80CF1549'),
}


class Source:
    def __init__(self, root, tag):
        self.tag = tag
        self.data = (root / 'raw' / f'{tag}.bin').read_bytes()
        meta = json.loads((root / 'raw' / f'{tag}.json').read_text(encoding='utf-8-sig'))
        self.sha = hashlib.sha256(self.data).hexdigest()
        self.require(self.sha.upper() == meta['sha256'].upper(), 'source SHA mismatch')
        self.reference = meta['metadata']['Reference']['Hash32']

    def require(self, valid, message):
        if not valid:
            raise ValueError(f'{self.tag}: {message}')

    def value(self, fmt, offset):
        size = struct.calcsize('<' + fmt)
        self.require(0 <= offset <= len(self.data) - size, f'out of bounds {offset:#x}')
        return struct.unpack_from('<' + fmt, self.data, offset)[0]

    def u32(self, offset): return self.value('I', offset)
    def u64(self, offset): return self.value('Q', offset)
    def relative(self, offset): return offset + self.value('q', offset)

    def array(self, field, expected_type, stride):
        count = self.u32(field)
        if not count:
            return []
        header = self.relative(field + 8)
        self.require(self.u32(header - 4) == 0x80809FB8, f'array marker {field:#x}')
        self.require(self.u64(header) == count, f'array length {field:#x}')
        self.require(self.u32(header + 8) == expected_type, f'array type {field:#x}')
        self.require(header + 16 + count * stride <= len(self.data), 'array extent')
        return [header + 16 + i * stride for i in range(count)]


def graph(source, words):
    s = source
    s.require(s.reference == 0x80809B06, 'component type')
    instance = s.relative(16)
    s.require(s.u32(instance - 4) == 0x80809479, 'graph instance type')
    result = dict(tag=s.tag, sha256=s.sha, instance_offset=instance, flows=[], works=[])
    for group, field in [('flows', instance + 0xc0), ('works', instance + 0xd0)]:
        for row in s.array(field, 0x808091F0, 48):
            s.require(s.u32(row) == int(s.tag, 16) and s.u32(row + 4) == 0x808091F1, 'instance reference')
            definition = s.u64(row + 8)
            s.require(s.u32(definition) == int(s.tag, 16) and s.u32(definition + 4) == 0x808091F0, 'definition reference')
            s.require(s.u64(definition + 8) == row, 'reciprocal reference')
            node = s.relative(definition + 16)
            cls = s.u32(node - 4)
            name = f'{s.u32(node):08X}'
            item = dict(index=len(result[group]), instance_offset=row, definition_offset=definition,
                        node_offset=node, node_class=f'{cls:08X}', name_hash=name,
                        name_candidates=words.get(name, []))
            if cls != 0x808091D7:
                values = [s.value('f', node + offset) for offset in range(8, 28, 4)]
                s.require(all(math.isfinite(v) for v in values), 'non-finite timing field')
                item['source_float_fields_08_to_18'] = values
                item['start_seconds'] = s.value('f', node + 16)
                item['duration_seconds'] = s.value('f', node + 24)
            if group == 'flows':
                s.require(cls in (0x808091D9, 0x808091E3, 0x808091E5), 'unknown flow layout')
                item['children'] = [dict(group='flows' if s.u32(p) & 0xffff == 0 else 'works',
                                         kind=s.u32(p) & 0xffff, index=s.u32(p) >> 16)
                                    for p in s.array(node + 32, 0x808094E9, 4)]
                if cls == 0x808091D9:
                    # Same typed child array, but NOT a parallel flow. Preserve
                    # the conditional payload instead of enabling every child.
                    item['conditional_payload_hex'] = s.data[node + 48:node + 88].hex()
                    item['branch_evaluation_verified'] = False
            elif cls == 0x808067B9:
                entries = s.array(node + 40, 0x808067BB, 24)
                item['particle_entries'] = [dict(offset=p, particle=f'{s.u32(p + 16):08X}',
                    enabled_reference=s.u32(p + 16) not in (0, 0xffffffff),
                    selector_bytecode_hex=bytes(s.data[q] for q in s.array(p, 0x80800009, 1)).hex(),
                    field_14=f'{s.u32(p + 20):08X}') for p in entries]
                item['particle_tags'] = [e['particle'] for e in item['particle_entries'] if e['enabled_reference']]
            elif cls in (0x80806A52, 0x80806A48):
                item['light_tag' if cls == 0x80806A52 else 'lens_flare_tag'] = f'{s.u32(node + 36):08X}'
            elif cls == 0x808091D1:
                item['channel_index'] = s.u32(node + 40)
                code = s.array(node + 48, 0x80800009, 1)
                item['channel_bytecode_hex'] = bytes(s.data[p] for p in code).hex()
                item['channel_constants'] = [[s.value('f', p + i * 4) for i in range(4)]
                                             for p in s.array(node + 64, 0x80800090, 16)]
            else:
                item['unresolved'] = 'Node payload not interpreted'
            result[group].append(item)
    for flow in result['flows']:
        for child in flow['children']:
            s.require(child['kind'] in (0, 1), 'unknown child kind')
            s.require(child['index'] < len(result[child['group']]), 'invalid graph child')
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, default=Path('E:/A1/ghost/presentation'))
    parser.add_argument('--output', type=Path, default=REPO / 'docs/ghost/sequence_manifest.json')
    parser.add_argument('--resources', type=Path, default=Path('E:/A1/ghost/vfx'))
    args = parser.parse_args()
    words = json.loads((args.source / 'word_matches.json').read_text(encoding='utf-8-sig'))
    sequences = {}
    refs = set()
    for role, (wrapper, component) in ROOTS.items():
        s = Source(args.source, wrapper)
        s.require(s.reference == 0x80809AD8, 'wrapper type')
        s.require(s.u64(0) == len(s.data), 'wrapper size')
        dependencies = [f'{s.u32(p):08X}' for p in s.array(8, 0x80809ACD, 12)]
        s.require(component in dependencies, 'selected graph must be a typed dependency')
        parsed = graph(Source(args.source, component), words)
        sequences[role] = dict(wrapper=wrapper, sha256=s.sha, dependencies=dependencies, graph=parsed)
        for work in parsed['works']:
            refs.update(work.get('particle_tags', []))
            for key in ('light_tag', 'lens_flare_tag'):
                if key in work: refs.add(work[key])
    report = dict(sequences=sequences, referenced_resources=sorted(refs),
                  limitations=[
                      'Typed resource graph only; not a verified runtime emitter or material binding.',
                      'Node start and duration follow installed SSequenceNodeBase; scheduler semantics and wrapper property overrides are unresolved.',
                      'Channel bytecode and constants are source data, not a guessed eye-intensity curve.',
                      'Word-list matches are name candidates and never used to select resources.',
                      'Player summon/recall transmat sequences are not supplied by these scan graphs.'
                  ])
    # Optional second pass after charm_bridge -Action tags has extracted the
    # typed resources. Current particle layout differs from the older grenade
    # layout: +0x14 is a compute material; +0x18 is the raster material.
    resources = []
    next_refs = set()
    raster_materials = set()
    for tag in sorted(refs):
        if not (args.resources / 'raw' / f'{tag}.json').exists():
            continue
        s = Source(args.resources, tag)
        item = dict(tag=tag, reference=f'{s.reference:08X}', sha256=s.sha, bytes=len(s.data))
        if s.reference == 0x80806920:
            s.require(len(s.data) == 72, 'particle header size')
            item['fields'] = []
            for offset, role in [(0, 'particle_program'), (4, 'material_04'), (8, 'material_08'),
                                 (12, 'material_0c'), (20, 'material_14'), (24, 'raster_material')]:
                value = s.u32(offset)
                if value in (0, 0xffffffff): continue
                target = f'{value:08X}'
                edge = dict(offset=offset, role=role, target=target)
                next_refs.add(target)
                if offset == 24: raster_materials.add(target)
                if (args.resources / 'raw' / f'{target}.json').exists():
                    dependency = Source(args.resources, target)
                    s.require(dependency.reference == (0x80806927 if offset == 0 else 0x80806DAA), 'particle dependency class')
                    edge.update(reference=f'{dependency.reference:08X}', sha256=dependency.sha)
                    if offset == 0:
                        code = bytes(dependency.data[p] for p in dependency.array(88, 0x80800009, 1))
                        lengths = [dependency.value('H', 120 + i * 2) for i in range(8)]
                        s.require(sum(lengths) == len(code), 'particle stage boundaries')
                        defaults = [[dependency.value('f', p + i * 4) for i in range(4)] for p in dependency.array(8, 0x80800090, 16)]
                        constants = [[dependency.value('f', p + i * 4) for i in range(4)] for p in dependency.array(104, 0x80800090, 16)]
                        cursor = 0; stages = []
                        for stage, length in enumerate(lengths):
                            stages.append(dict(index=stage, start=cursor, length=length, bytecode_hex=code[cursor:cursor+length].hex()))
                            cursor += length
                        edge['program'] = dict(default_vectors=defaults, constants=constants, stages=stages,
                                               bytecode_sha256=hashlib.sha256(code).hexdigest(),
                                               cpu_emitter_semantics_verified=False,
                                               note='Latest 0x4c/0x4d bank reads/writes must not be decoded using material-VM opcodes or older particle-VM numbering.')
                item['fields'].append(edge)
        elif s.reference == 0x80806C71:
            item.update(kind='ExpensiveLight', transform_offset=96,
                        source_light_to_world=[[s.value('f', 96 + row * 16 + col * 4) for col in range(4)] for row in range(4)],
                        far_plane=s.value('f', 192), half_fov=s.value('f', 196), shading=f'{s.u32(208):08X}')
        elif s.reference == 0x80806A78:
            item['kind'] = 'LensFlare'
            item['entries'] = [dict(material=f'{s.u32(p):08X}', buffer=f'{s.u32(p+4):08X}', raw_flags=s.u32(p+8))
                               for p in s.array(32, 0x80806A7D, 12)]
        resources.append(item)
    report['resources'] = resources
    report['particle_material_dispatch_verified'] = False
    material_path = args.resources / 'materials' / 'materials.json'
    inputs_path = args.resources / 'material_inputs.json'
    inputs = {m['material']: m['stages'] for m in json.loads(inputs_path.read_text(encoding='utf-8-sig'))} if inputs_path.exists() else {}
    if material_path.exists():
        report['materials'] = []
        for material in json.loads(material_path.read_text(encoding='utf-8-sig')):
            if material['material'] not in raster_materials: continue
            stages = {}
            for stage, info in material['stages'].items():
                hlsl = material_path.parent / f'{material["material"]}_{stage}.hlsl'
                data = hlsl.read_bytes()
                stages[stage] = dict(shader=info['shader'], hlsl_sha256=hashlib.sha256(data).hexdigest(),
                                     cbuffer_vectors=len(info['cbuffer']), tfx_bytes=len(info['bytecode']),
                                     tfx_constant_vectors=len(info['tfx_constants']))
            report['materials'].append(dict(tag=material['material'], stages=stages, texture_and_sampler_inputs=inputs.get(material['material'], {})))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2, ensure_ascii=False, allow_nan=False) + '\n', encoding='utf-8')
    (args.source / 'vfx_resources.txt').write_text('\n'.join(sorted(refs)) + '\n', encoding='ascii')
    if resources:
        (args.resources / 'resource_deps.txt').write_text('\n'.join(sorted(next_refs)) + '\n', encoding='ascii')
        (args.resources / 'material_tags.txt').write_text('\n'.join(sorted(raster_materials)) + '\n', encoding='ascii')
    print(json.dumps(dict(sequences=len(sequences), resources=sorted(refs))))


if __name__ == '__main__':
    main()
