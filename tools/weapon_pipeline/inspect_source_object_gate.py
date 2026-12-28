"""Audit a weapon-owned material gate through scalar interfaces and consumers.

This is an evidence exporter, not a runtime adapter. Native method selectors,
Wwise switch IDs and material scalar values are deliberately kept separate.
"""
import argparse
from pathlib import Path
import struct
import xml.etree.ElementTree as ET

from bind_mountaintop_audio import field
from source_motion import component_body, read, sha, source_names, write
from source_named_fields import decode_class, decode_interface_accessor
from source_object_channels import load
from source_weapon_audio import sequence_sounds
from reticle_material import evaluate
from source_render_globals import package_identity


def verified(path):
    data = path.read_bytes()
    meta = read(path.with_suffix('.json'))
    if sha(data).lower() != meta['sha256'].lower():
        raise ValueError('Changed source resource: ' + str(path))
    return data, meta


def self_provider(data, tag, key, at):
    """Admit only a scalar interface with a reciprocal self-owner reference."""
    body, definition = component_body(data)
    p = at - 32
    if p < body or at + 8 > len(data):
        raise ValueError('Scalar property lies outside component body')
    actual, flags = struct.unpack_from('<II', data, at)
    relative, accessor, reserved = struct.unpack_from('<qII', data, p)
    if actual != int(key, 16) or flags not in (0, 1) or reserved or any(data[p+16:at]):
        raise ValueError('Unsupported scalar property layout')
    if p + relative != body or not 0x80810000 <= accessor < 0x82000000:
        raise ValueError('Scalar interface is not bound to its own component')
    owner, instance, config = struct.unpack_from('<IIQ', data, body)
    if owner != int(tag, 16) or config + 16 > len(data):
        raise ValueError('Invalid self-owner identity')
    if struct.unpack_from('<IIQ', data, config) != (owner, definition, body):
        raise ValueError('Self-owner reciprocal reference mismatch')
    return dict(channel=key, component=tag, component_sha256=sha(data),
        property_offset=at, flags=flags, interface_offset=p, body_offset=body,
        accessor=f'{accessor:08X}', definition_schema=f'{definition:08X}',
        instance_schema=f'{instance:08X}', configuration_offset=config,
        runtime_scalar_mapping_verified=False)


def providers(source, supplemental, keys):
    raw = source / 'raw'
    def path(tag):
        candidates = [raw / (tag + '.bin'), supplemental / (tag + '.bin')]
        return next((p for p in candidates if p.exists()), None)
    out = []
    for owner in read(source / 'components.json'):
        tag = owner['hash']; data, _ = verified(raw / (tag + '.bin'))
        for key in keys:
            needle = struct.pack('<I', int(key, 16))
            for at in range(32, len(data)-7, 4):
                if data[at:at+4] != needle:
                    continue
                try:
                    row = self_provider(data, tag, key, at)
                except ValueError:
                    continue
                accessor_path = path(row['accessor'])
                if accessor_path is None:
                    row['status'] = 'accessor_not_extracted'; out.append(row); continue
                a, meta = verified(accessor_path)
                if meta['metadata']['Reference']['Hash32'] != 0x80809B23:
                    raise ValueError('Unsupported current accessor schema')
                descriptor = decode_interface_accessor(a)
                if (descriptor['definition_interface'], descriptor['instance_interface']) != ('808098D2', '808098D3'):
                    raise ValueError('Property accessor is not a scalar interface')
                instance_path = path(row['instance_schema'])
                instance_blob = verified(instance_path)[0] if instance_path else None
                instance_class = decode_class(instance_blob) if instance_blob else None
                # Package classes inherit native method owners. The declared
                # method's schema/selector pair supplies that exact ownership.
                matches = [e for e in descriptor['entries'] if e['owner_schema'] == row['instance_schema']
                    or (instance_class and any(f['schema'] == e['owner_schema']
                        and f['offset'] == e['selector'] and f['flags'] == 22
                        for f in instance_class['fields'].values()))]
                if len(matches) != 1:
                    raise ValueError('No unique accessor owner selector')
                row.update(status='source_provider_resolved', accessor_sha256=sha(a),
                    accessor_descriptor=descriptor, selector=matches[0]['selector'])
                declaration = path(row['definition_schema'])
                if declaration:
                    blob, _ = verified(declaration); d = decode_class(blob)
                    row['definition_class'] = d['name']; row['definition_sha256'] = sha(blob)
                    fields = [f for f in d['fields'].values()
                              if f['offset'] + row['body_offset'] == row['interface_offset']
                              and f['schema'] == '808098D2']
                    if len(fields) != 1:
                        raise ValueError('Self-provider has no unique named scalar field')
                    row['declared_property_field'] = fields[0]
                declaration = path(row['instance_schema'])
                if declaration:
                    blob, _ = verified(declaration); d = decode_class(blob)
                    row['instance_class'] = d['name']; row['instance_sha256'] = sha(blob)
                    methods = [f for f in d['fields'].values()
                               if f['offset'] == row['selector'] and f['flags'] == 22
                               and f['schema'] == matches[0]['owner_schema']]
                    if len(methods) != 1:
                        raise ValueError('Self-provider selector has no unique declared method')
                    row['declared_method'] = methods[0]
                else:
                    row['native_method_name_unresolved'] = True
                out.append(row)
    return out


def inputs(n):
    values = {n['key']} if n.get('op') == 'input' and n.get('kind') == 'object_channel' else set()
    for arg in n.get('args', []): values |= inputs(arg)
    if 'arg' in n: values |= inputs(n['arg'])
    return values


def inspect(root, supplemental, key, wordlist):
    root = Path(root); source = root / 'source'; graphs = load(root)
    owners = [g for g in graphs if key in g['channels']]
    if len(owners) != 1: raise ValueError('Gate has no unique weapon-owned graph')
    graph = owners[0]; needed = {}
    def visit(k):
        if k in needed: return
        needed[k] = graph['channels'][k]
        for child in needed[k]['inputs']: visit(child)
    visit(key)
    leaves = [k for k, v in needed.items() if v['status'] == 'engine_leaf']
    bindings = providers(source, Path(supplemental), leaves)
    source_lens = read(root / 'converted/source_lens_runtime.json'); materials = []
    for proof in source_lens['proof']:
        outputs = {slot: output for slot, output in proof.get('tfx', {}).get('outputs', {}).items()
                   if key in inputs(output['expression'])}
        if outputs: materials.append(dict(material=proof['material'], outputs=outputs))
    audio = []; names = set(leaves); banks = {}
    xml = source / 'audio_sequences/runtime_banks.xml'
    if xml.exists():
        tree = ET.fromstring('<banks>' + xml.read_text(encoding='utf-8') + '</banks>')
        banks = {Path(b.get('filename')).stem: {field(n, 'ulID'): n
            for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
    links = {r['hash64']: r['target'] for r in read(source / 'audio_sequences/hash64_links.json')}
    for p in (source / 'raw').glob('*.bin'):
        data, _ = verified(p)
        try: _, schema = component_body(data)
        except ValueError: continue
        if schema != 0x80808179: continue
        rows = sequence_sounds(data, links)
        for row in rows:
            gates = []
            for parent in row['parent_chain']:
                if parent['schema'] != '808091D9': continue
                lo, hi, index, channel = struct.unpack_from('<ffII', data, parent['offset']+64)
                gates.append(dict(**parent, minimum=lo, maximum=hi, input_index=index, channel=f'{channel:08X}'))
            if not any(g['channel'] == key for g in gates): continue
            sound_path = source / 'raw' / (row['sound'] + '.bin')
            sound, _ = verified(sound_path); bank = f'{struct.unpack_from("<I", sound, 24)[0]:08X}'
            switches = []
            for ident, node in banks.get(bank, {}).items():
                if node.get('name') != 'CAkSwitchCntr': continue
                group = f'{field(node, "ulGroupID"):08X}'
                if group not in leaves: continue
                branches = [dict(id=f'{field(v,"ulSwitchID"):08X}',
                    children=[int(n.get('value')) for n in v.findall('.//field[@name="NodeID"]')])
                    for v in node.findall('.//object[@name="CAkSwitchPackage"]')]
                names.add(group); names.update(x['id'] for x in branches)
                switches.append(dict(node=ident, group=group, branches=branches,
                    continuous_validation=field(node, 'bIsContinuousValidation'),
                    scalar_to_switch_mapping_verified=False))
            audio.append(dict(component=p.stem, sha256=sha(data), node=row, gates=gates,
                bank=bank, sound_sha256=sha(sound), switches=switches))
    labels = source_names(names, wordlist)
    scalar_probes = []
    for material in materials:
        for slot, output in material['outputs'].items():
            ast = output['expression']
            if inputs(ast) != {key, '59E4FF8D'}: continue
            samples = []
            try:
                for gate in (-1., 0., .25, .5, 1., 2.):
                    for firing in (0., 1.):
                        value = evaluate(ast, {key: [gate]*4, '59E4FF8D': [firing]*4})
                        samples.append(dict(gate=gate, firing=firing, value=value))
            except (ValueError, KeyError):
                continue  # This report does not neutralize other material externs.
            scalar_probes.append(dict(material=material['material'], slot=slot, samples=samples,
                note='Source scalar sweep, not a claim that these values represent MC states.'))
    result = dict(schema=1, strategy='DESTINY2_LATEST', source_root=str(root),
        inventory=read(source / 'catalog.json')['items'][0]['inventory_hash'],
        gate=key, graph_component=graph['component'], graph_sha256=graph['sha256'],
        channels=needed, providers=bindings, names=labels,
        material_consumers=materials, audio_consumers=audio,
        source_scalar_probes=scalar_probes,
        namespace_tables=graph['namespace_tables'],
        runtime_mapping_ready=False, runtime_changed=False,
        verified=['Owned channel arithmetic and source property/interface references.',
                  'Named package-class getter selector where a current declaration exists.',
                  'Material scalar ASTs, audio scalar gate bounds and Wwise symbolic state IDs.'],
        unresolved=['The native getter return values/enum and native provider semantics are not decoded.',
                    'Wwise symbolic locking/locked IDs do not prove the numeric material scalar mapping.',
                    'Do not replace the source sum with weapon_firing, a constant lock value, or a guessed ordinal.'])
    search_path = Path(supplemental).parent / 'native_owner_declarations.json'
    if search_path.exists():
        search = read(search_path)
        version = search.get('source_version', {})
        game = read(source / 'catalog.json')['game']
        if (search.get('strategy') != 'DESTINY2_LATEST' or not search.get('checked')
                or version.get('packages_fingerprint') != package_identity(game)['packages_fingerprint']):
            raise ValueError('Native declaration search is incomplete or from different packages')
        result['native_declaration_search'] = search
        if not search['matches']:
            result['unresolved'].append(f"No {search['owner']} declaration reference in {search['checked']} "
                'current package BScript classes; this does not recover or rule out the native executable method.')
    return result


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('root', type=Path); p.add_argument('--supplemental-raw', type=Path, required=True)
    p.add_argument('--channel', default='CF0637C7'); p.add_argument('--output', type=Path, required=True)
    p.add_argument('--wordlist', type=Path, default=Path('D:/download/Charm_Latest/wordlist.txt.gz'))
    a = p.parse_args(); report = inspect(a.root, a.supplemental_raw, a.channel, a.wordlist)
    write(a.output, report)
    print({k: report[k] for k in ('inventory', 'gate', 'names', 'runtime_mapping_ready')})
