"""Bind actual new barrel owners to retained original shared projectile resources.

An existing weapon supplies retained bytes only. Its element, barrel ownership
and compiled profile are never substituted for the new weapon's own inputs.
Null links and unavailable source entities remain explicit gaps.
"""
import argparse
import copy
import json
from pathlib import Path
import sqlite3
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from workspace_paths import resolve_project_path
from artifact_store import atomic_json, sha
from source_projectile_chain import barrels
from source_projectile_effects import sequence_nodes, selected_nodes, compile_layer
from source_motion import read
from shared_textures import install_references

WEAPONS = (1863583117, 2819552809, 1419158093, 3146657388, 3210792817,
           3146657389, 3984776322, 2873508409, 71057630, 4062069077,
           954563454, 1685137410, 4284533075)


def retained_entities(resources):
    result = {}
    for path in sorted((resources / 'assets/destiny2_gunpack/native').glob('*_projectile_effects.json')):
        profile = read(path)
        root = profile.get('barrel', {}).get('root')
        if not root:
            continue
        folder = Path(resolve_project_path(root)) / 'source/projectile_effects'
        proof_path = folder / 'source_chain_audit.json'
        if not proof_path.is_file():
            continue
        proof = read(proof_path)
        entity = proof['entity_proof']['tag']
        if entity != profile['source_entity']:
            raise ValueError('Retained entity/profile ownership differs: ' + str(path))
        seq = proof['sequence']
        raw = folder / 'raw' / (seq['component'] + '.bin')
        if sha(raw) != seq['proof']['sha256']:
            raise ValueError('Retained original sequence changed: ' + str(raw))
        prior = result.get(entity)
        if prior and prior[1]['sequence']['proof']['sha256'] != seq['proof']['sha256']:
            raise ValueError('Ambiguous retained source version: ' + entity)
        result.setdefault(entity, (folder, proof, path))
    return result


def bind(resources, sources, index, output):
    output.mkdir(parents=True, exist_ok=True)
    shared = output / 'shared'
    retained = retained_entities(resources)
    connection = sqlite3.connect('file:' + index.as_posix() + '?mode=ro', uri=True)
    rows = []
    for inventory in WEAPONS:
        slug = 'weapon_' + str(inventory)
        root = sources / str(inventory)
        item = read(root / 'api_inventory.json')
        if item['hash'] != inventory:
            raise ValueError('Weapon inventory ownership changed')
        owners, missing, _ = barrels(root)
        row = dict(weapon=slug, element=item['element'], status='unresolved', missing=missing,
                   original_barrels=owners, layers=[], omitted=[], runtime_verified=False)
        rows.append(row)
        if len(owners) != 1 or missing:
            row['reason'] = 'Barrel declaration unavailable or ambiguous'
            continue
        owner = copy.deepcopy(owners[0])
        owner['root'] = str(root)
        resolved = set()
        for link in owner['entity_links']:
            if link['status'] == 'null':
                continue
            matches = connection.execute('select hash32,class,package,record_offset from hash64 where hash64=?',
                                         (link['hash64'],)).fetchall()
            identities = {(r[0], r[1]) for r in matches}
            if len(identities) != 1 or next(iter(identities))[1] != 0x80809AD8:
                raise ValueError('Frozen projectile entity resolution differs: ' + link['hash64'])
            tag = f'{next(iter(identities))[0]:08X}'
            link.update(status='resolved_in_frozen_source_index', entity=tag,
                        frozen_index_rows=[dict(hash32=f'{r[0]:08X}', schema=f'{r[1]:08X}',
                                                package=r[2], record_offset=r[3]) for r in matches])
            resolved.add(tag)
        if len(resolved) != 1:
            row['reason'] = 'Null/multiple projectile links need their original shot/trace dispatcher'
            continue
        entity = next(iter(resolved))
        if entity not in retained:
            row.update(reason='Original entity resources not retained; extraction required', source_entity=entity)
            continue
        folder, proof, reference_profile = retained[entity]
        nodes = sequence_nodes((folder / 'raw' / (proof['sequence']['component'] + '.bin')).read_bytes())
        import struct
        seqraw = (folder / 'raw' / (proof['sequence']['component'] + '.bin')).read_bytes()
        for node in nodes:
            if node['schema'] == '808091D9':
                lo, hi, at, key = struct.unpack_from('<ffII', seqraw, node['offset'] + 64)
                node['scalar_gate'] = dict(lower=lo, upper=hi, input_index=at, channel=f'{key:08X}')
        materials = {m['material']: m for m in read(folder / 'materials/materials.json')}
        layers, omitted = [], []
        for node, ancestry in selected_nodes(nodes, item['element']):
            for tag in node['particles']:
                try:
                    layers.append(compile_layer(folder, node, ancestry, tag, materials, shared, item['element']))
                except (ValueError, KeyError, FileNotFoundError, StopIteration) as error:
                    omitted.append(dict(node=node['index'], particle=tag, reason=str(error)))
        row.update(source_entity=entity, source_sequence=proof['sequence']['component'],
                   source_sequence_sha256=proof['sequence']['proof']['sha256'],
                   retained_resource_profile=str(reference_profile),
                   layers=[dict(particle=l['particle'], mode=l['mode']) for l in layers], omitted=omitted)
        if not layers:
            row['reason'] = 'No original selected layers can currently be converted'
            continue
        profile = dict(schema=1, source='barrel_owned_projectile_entity', source_entity=entity,
                       source_sequence=proof['sequence']['component'], barrel=owner,
                       units_per_metre=read(root / 'converted/rig.json')['units_per_metre'],
                       layers=layers, omitted=omitted, packages_fingerprint=proof['packages_fingerprint'],
                       emission_interval=.05,
                       adapter='MC confirmed immutable world path and 20Hz births; own inventory element selects original groups; original resources reused by proven entity identity, not weapon resemblance',
                       unknown_inputs={'69420EF1': dict(value=0, semantics='unresolved; existing explicit neutral MC emitter adapter')},
                       native_sequence_execution=False, native_emitter_complete=False,
                       partial_effect=True, visual_acceptance=False,
                       retained_source=dict(index=str(index), index_sha256=sha(index),
                                            sequence_sha256=row['source_sequence_sha256']))
        target = resources / 'assets/destiny2_gunpack/native' / (slug + '_projectile_effects.json')
        atomic_json(output / (slug + '_projectile_effects.json'), profile)
        refs = [r for layer in layers for texture in layer['textures']
                for r in [texture, *texture.get('mips', [])]]
        install_references(refs, shared, resources)
        atomic_json(target, profile)
        row.update(status='installed_partial_original_effect', runtime_profile=str(target), sha256=sha(target))
        atomic_json(output / 'coverage.json', dict(schema=1, issues=[7], weapons=rows, tests_run=False))
        print(slug, 'original layers', len(layers), 'omitted', len(omitted), flush=True)
    connection.close()
    result = dict(schema=1, issues=[7], weapons=rows, tests_run=False,
                  runtime_visually_verified=False)
    atomic_json(output / 'coverage.json', result)
    return result


def bind_preferred(resources, sources, contract_path, material_folder, output):
    """Compile this inventory's proved preferred entity, keeping null barrels.

    The selected content branch and the effect sequence have independent source
    proofs. Identical sequence bytes may share textures; another gun's compiled
    profile is never used as input.
    """
    contract = read(contract_path)
    if contract.get('scope') != 'original selected-content preferred projectile entity contract' \
            or not contract.get('emission_consumer', {}).get('preferred_reference_reaches_actual_entity_builder'):
        raise ValueError('Preferred entity actual firing consumer is unproved')

    def pin(path):
        path = Path(path)
        return dict(path=str(path.resolve()), sha256=sha(path), bytes=path.stat().st_size)

    def check_pins(value):
        if isinstance(value, dict):
            if 'path' in value and 'sha256' in value:
                if sha(Path(value['path'])) != value['sha256']:
                    raise ValueError('Preferred source pin changed: ' + value['path'])
            for child in value.values():
                check_pins(child)
        elif isinstance(value, list):
            for child in value:
                check_pins(child)

    check_pins(contract)
    image = Path(contract['image']['path']).read_bytes()
    for instruction in contract['verified_instructions']:
        at = int(instruction['rva'], 16)
        raw = bytes.fromhex(instruction['bytes'])
        if image[at:at+len(raw)] != raw:
            raise ValueError('Preferred source firing instruction changed')
    del image
    entity = contract['entity']
    sequence = entity['sequence']
    source_sequence = Path(entity['sequence_proof']['path'])
    raw = source_sequence.read_bytes()
    if sha(material_folder / 'raw' / (sequence + '.bin')) != entity['sequence_proof']['sha256']:
        raise ValueError('Material input sequence is not the authenticated owner sequence')
    # This exact admitted sequence has one unconditional repeating group and
    # two immediate works. Do not admit other groups from their names/defaults.
    route = next(r for r in read(material_folder / 'sequence-start-and-groups.json')
                 if r['component'] == sequence)
    groups = {n['index']: n for n in route['nodes'] if n['group'] == 'group'}
    if len(groups) != 1:
        raise ValueError('Preferred sequence requires another original selector')
    group = groups[0]
    if group['parent'] != -1 or group['start'] != 0 or group['dispatch_kind'] != 1 \
            or group['start_predicate'] is not None or group['finish_predicate'] is not None:
        raise ValueError('Preferred unconditional group contract changed')
    nodes = sequence_nodes(raw)
    works = [n for n in nodes if n.get('particles')]
    if {(n['index'], tuple(n['particles'])) for n in works} != \
            {(0, ('80A6C7F8',)), (1, ('80A6C80B',))}:
        raise ValueError('Preferred original sequence works changed')
    expected = {2819552809: '21319BB1', 3146657388: 'D9AD8411', 3146657389: 'AA7F27E0'}
    if {w['inventory_hash']: w['content_group'] for w in contract['weapons']} != expected:
        raise ValueError('Preferred inventory content identities changed')
    materials = {m['material']: m for m in read(material_folder / 'materials/materials-runtime.json')}
    shared = output / 'shared'
    output.mkdir(parents=True, exist_ok=True)
    results = []
    for weapon in contract['weapons']:
        inventory = weapon['inventory_hash']
        root = sources / str(inventory)
        item = read(root / 'api_inventory.json')
        if item['hash'] != inventory or weapon['preferred_entity']['entity'] != contract['hash64']['target'] \
                or weapon['preferred_entity']['hash64'] != contract['hash64']['value'] \
                or weapon['per_shot_extension_count'] != 0:
            raise ValueError('Preferred own source row changed')
        owners, missing, _ = barrels(root)
        if len(owners) != 1 or missing or any(link['status'] != 'null' for link in owners[0]['entity_links']):
            raise ValueError('Original null barrel declaration changed')
        if sha(Path(owners[0]['component_proof']['path'])) != owners[0]['component_proof']['sha256']:
            raise ValueError('Original barrel source pin changed')
        layers, omitted = [], []
        for node in works:
            if node['start'] != 0 or node['parent'] != 0:
                raise ValueError('Preferred work timing/parent changed')
            for tag in node['particles']:
                try:
                    layer = compile_layer(material_folder, node, [group], tag, materials, shared, item['element'])
                    layer['source_sequence'] = sequence
                    layers.append(layer)
                except (ValueError, KeyError, FileNotFoundError, StopIteration) as error:
                    omitted.append(dict(sequence=sequence, node=node['index'], particle=tag, reason=str(error)))
        if not layers:
            raise ValueError('No admitted original preferred entity layer')
        profile = dict(schema=1, source='selected_content_projectile_entity',
            source_entity=contract['hash64']['target'], source_sequence=sequence,
            source_dispatch=dict(contract=pin(contract_path), inventory=inventory,
                content_group=weapon['content_group'], row_index=weapon['row_index'],
                row_offset=weapon['row_offset'], content_proof=weapon['content_proof'],
                original_preferred_reference=weapon['preferred_entity'],
                original_barrels=owners, dynamic_override_restored=False),
            source_proof=dict(entity=entity['proof'], sequence=entity['sequence_proof'],
                routing=pin(material_folder / 'sequence-start-and-groups.json'),
                materials=pin(material_folder / 'materials/materials-runtime.json')),
            units_per_metre=read(root / 'converted/rig.json')['units_per_metre'],
            emission_interval=.05, own_inventory_element=item['element'], layers=layers, omitted=omitted,
            native_sequence_execution=False, native_emitter_complete=False,
            partial_effect=True, visual_acceptance=False,
            adapter='MC confirmed-shot birth selects this inventory authenticated original content row and entity; immutable world history and20Hz births; original null barrel fields retained; one source birth, not one per null slot',
            remaining=contract['remaining'])
        refs = [r for layer in layers for texture in layer['textures']
                for r in [texture, *texture.get('mips', [])]]
        install_references(refs, shared, resources)
        target = resources / 'assets/destiny2_gunpack/native' / f'weapon_{inventory}_projectile_effects.json'
        atomic_json(target, profile)
        results.append(dict(weapon=inventory, source_entity=profile['source_entity'],
            runtime_profile=pin(target), layers=[dict(particle=l['particle'], mode=l['mode']) for l in layers],
            omitted=omitted, source_dispatch=profile['source_dispatch']))
    receipt = dict(schema=1, contract=pin(contract_path), tool=pin(__file__), weapons=results,
        installed=True, built=False, client_tested=False, visual_acceptance=False)
    atomic_json(output / 'preferred-install-receipt.json', receipt)
    return receipt


def install_seven_vector(resources, sources, freeze_path, output):
    """Merge four independently pinned own layers, preserving other branches."""
    freeze = read(freeze_path)
    def pin(path):
        path = Path(path)
        return dict(path=str(path.resolve()), sha256=sha(path), bytes=path.stat().st_size)
    def check(value):
        if isinstance(value, dict):
            if 'path' in value and 'sha256' in value and sha(Path(value['path'])) != value['sha256']:
                raise ValueError('Seven-vector source pin changed: ' + value['path'])
            for child in value.values():
                check(child)
        elif isinstance(value, list):
            for child in value:
                check(child)
    check(freeze)
    expected = {1685137410: ('80CEDB96', 3), 2819552809: ('80A6C810', 4),
                3146657388: ('80A6C810', 6), 3146657389: ('80A6C810', 2)}
    candidates = [read(p['path']) for p in freeze['candidates']]
    if {p['own_inventory']: p['own_inventory_element'] for p in candidates} != \
            {k: v[1] for k, v in expected.items()}:
        raise ValueError('Seven-vector own inventory/element set changed')
    staged = freeze_path.parent / 'staged-resources'
    results = []
    for candidate_pin, layer in zip(freeze['candidates'], candidates):
        check(layer)
        inventory = layer['own_inventory']
        item_path = sources / str(inventory) / 'api_inventory.json'
        item = read(item_path)
        if item['hash'] != inventory or item['element'] != expected[inventory][1] \
                or pin(item_path)['sha256'] != layer['source_inventory_proof']['sha256']:
            raise ValueError('Seven-vector installed inventory ownership differs')
        if (layer['mode'], layer['source_sequence'], layer['particle'], layer['node']) != \
                (12, '80A6C80C', '80A6C7F8', 0):
            raise ValueError('Seven-vector own sequence work changed')
        if layer['source_initial_basis_proof'] != freeze['original_initial_basis']:
            raise ValueError('Seven-vector initial source frame differs')
        target = resources / 'assets/destiny2_gunpack/native' / f'weapon_{inventory}_projectile_effects.json'
        before = pin(target)
        profile = read(target)
        if profile['source_entity'] != expected[inventory][0]:
            raise ValueError('Seven-vector profile does not own this source entity')
        matches = [i for i, old in enumerate(profile['layers'])
                   if old['particle'] == '80A6C80B' and old.get('source_sequence') == '80A6C80C']
        if len(matches) != 1:
            raise ValueError('Seven-vector own sequence sibling/ordering is unavailable')
        if any(old['particle'] == layer['particle'] for old in profile['layers']):
            raise ValueError('Seven-vector source layer is already installed; refusing duplicate')
        profile['layers'].insert(matches[0], layer)
        profile['omitted'] = [r for r in profile['omitted']
            if not (r['particle'] == layer['particle'] and r.get('sequence') == layer['source_sequence'])]
        profile['source_seven_vector_install'] = dict(source_freeze=pin(freeze_path), candidate=candidate_pin,
            owner_frame_adapter='Original initial builder direction/up/quaternion and angle encode/decode from the accepted MC shot direction; immutable MC projectile owner frame, not native later steering',
            source_world_adapter='Existing MC immutable world-metre path,20Hz births and geometry subdivisions; actual8 source axial slices retained',
            installed=True, client_tested=False, visual_acceptance=False)
        refs = [r for t in layer['textures'] for r in [t, *t.get('mips', [])]]
        install_references(refs, staged, resources)
        if sha(target) != before['sha256']:
            raise ValueError('Projectile profile changed concurrently')
        atomic_json(target, profile)
        results.append(dict(weapon=inventory, before=before, after=pin(target),
            layers=[dict(particle=l['particle'], mode=l['mode']) for l in profile['layers']],
            omitted=profile['omitted']))
    receipt = dict(schema=1, source_freeze=pin(freeze_path), tool=pin(__file__), weapons=results,
        installed=True, built=False, client_tested=False, native_emitter_complete=False, visual_acceptance=False)
    atomic_json(output / 'seven-vector-install-receipt.json', receipt)
    return receipt


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--resources', type=Path, required=True)
    parser.add_argument('--sources', type=Path, required=True)
    parser.add_argument('--index', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--preferred-contract', type=Path)
    parser.add_argument('--materials-folder', type=Path)
    parser.add_argument('--seven-vector-freeze', type=Path)
    args = parser.parse_args()
    if args.seven_vector_freeze:
        if args.preferred_contract:
            parser.error('Choose one exact integration operation')
        install_seven_vector(args.resources, args.sources, args.seven_vector_freeze, args.output)
    elif args.preferred_contract:
        if args.materials_folder is None:
            parser.error('--preferred-contract requires --materials-folder')
        bind_preferred(args.resources, args.sources, args.preferred_contract, args.materials_folder, args.output)
    else:
        bind(args.resources, args.sources, args.index, args.output)
