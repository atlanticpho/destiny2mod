"""Read-only configured Solar ownership -> explicit MC event recommendations.

No extraction, shader/VM execution, production changes or native phase inference.
Never joins material-wide owner sets into one skill or one emission schedule.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import gzip
import hashlib
import json
import shutil
import struct

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
JAVA = _project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod')


def read(path):
    return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))


def ref(path):
    path = _project_path(Path(path)).resolve()
    b = path.read_bytes()
    return dict(path=str(path), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def checked(identity):
    actual = ref(identity['path'])
    if any(actual[k] != identity[k] for k in ('sha256', 'bytes')):
        raise ValueError('Changed evidence: ' + identity['path'])
    return _project_path(Path(identity['path']))


def save(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open('x', encoding='utf8') as f:
        json.dump(value, f, ensure_ascii=False, indent=2, allow_nan=False)
        f.write('\n')


def fnv(word):
    h = 0x811C9DC5
    for c in word.encode('utf8'):
        h = ((h * 0x01000193) & 0xffffffff) ^ c
    return f'{h:08X}'


def context_unique(rows):
    return list({json.dumps(r, sort_keys=True): r for r in rows}.values())


def node_evidence(node, comp):
    raw = checked(comp['source']).read_bytes()
    at = node['offset']
    if f'{struct.unpack_from("<I", raw, at-4)[0]:08X}' != node['schema']:
        raise ValueError('Node schema changed')
    if f'{struct.unpack_from("<I", raw, at)[0]:08X}' != node['name_hash']:
        raise ValueError('Node name changed')
    if struct.unpack_from('<h', raw, at+6)[0] != node['parent']:
        raise ValueError('Node parent changed')
    if struct.unpack_from('<f', raw, at+16)[0] != node['start']:
        raise ValueError('Node start changed')
    next_markers = [n['offset']-4 for n in comp['nodes'] if n['offset'] > at]
    stop = min(next_markers) if next_markers else at+36
    return dict(**node, source_base36_hex=raw[at:at+36].hex(),
                raw_storage_until_next_node_schema_hex=raw[at:stop].hex(),
                raw_storage_span_bytes=stop-at,
                raw_storage_boundary='next indexed node schema; may contain inline data, not a recovered typed struct size',
                untyped_base04_i16=struct.unpack_from('<h', raw, at+4)[0],
                typed_gate_fields_recovered=False)


def ancestry(node, comp):
    groups = {n['index']: n for n in comp['nodes'] if n['group'] == 'group'}
    result, seen, index = [], set(), node['parent']
    while index >= 0:
        if index in seen or index not in groups:
            raise ValueError('Invalid source group ancestry')
        seen.add(index)
        n = groups[index]
        result.append(node_evidence(n, comp))
        index = n['parent']
    return result


def source_owners(particle, item_inventory, prop_inventory):
    rows = []
    for ii, item in enumerate(item_inventory['items']):
        for pi, prop in enumerate(item['properties']):
            for ci, comp in enumerate(prop.get('components', [])):
                for ni, node in enumerate(comp.get('nodes', [])):
                    if particle not in node.get('particles', []):
                        continue
                    rows.append(dict(scope='item_conditional_wrapper_component', inventory_hash=item['inventory_hash'],
                        item_tag=item['item_tag'], catalog_contexts=context_unique(item['catalog_contexts']),
                        inventory_json_pointer=f'/items/{ii}/properties/{pi}/components/{ci}/nodes/{ni}',
                        item_source=item['source_item'], selector_property=prop['selector_property'],
                        wrapper=prop['wrapper'], wrapper_source=prop['wrapper_source'],
                        sequence=comp['tag'], sequence_source=comp['source'], sequence_package=comp['metadata']['package'],
                        sequence_owner_array_row=comp['offset'], work=node_evidence(node, comp),
                        parent_groups_nearest_first=ancestry(node, comp), configured_ownership_confirmed=True,
                        native_selected_branch_verified=False, native_view_verified=False, native_phase_verified=False))
    for si, skill in enumerate(prop_inventory['skills']):
        contract = skill['source_contract']
        for ci, comp in enumerate(skill['components']):
            for ni, node in enumerate(comp.get('nodes', [])):
                if particle not in node.get('particles', []):
                    continue
                rows.append(dict(scope='confirmed_item_owned_prop_entity_component', inventory_hash=skill['inventory_hash'],
                    item_tag=contract['item_hash'], catalog_contexts=contract['catalog_contexts'],
                    inventory_json_pointer=f'/skills/{si}/components/{ci}/nodes/{ni}',
                    source_contract=contract, prop_entity=skill['entity'], prop_entity_source=skill['entity_source'],
                    sequence=comp['tag'], sequence_source=comp['source'], sequence_package=comp['metadata']['package'],
                    sequence_owner_array_row=comp['entity_owner_row'], work=node_evidence(node, comp),
                    parent_groups_nearest_first=ancestry(node, comp), configured_ownership_confirmed=True,
                    native_selected_branch_verified=False, native_view_verified=False, native_phase_verified=False))
    return rows


def recommendation(material, particle, owner):
    """MC choices are explicit proposals; only the parent's 32458 choice is selected."""
    contexts = owner['catalog_contexts']
    categories = sorted({c['category'] for c in contexts})
    name = contexts[0]['name']
    status = 'requires_source_branch_or_role_selection'
    priority = 4
    proposed, anchor = [], None
    reason = 'Configured ownership alone does not identify native phase, view, attachment or emission count.'
    selected = False
    if material == '80C32454':
        proposed, anchor, priority = ['impact'], 'actual server-created barricade position', 0
        status = 'parent_selected_explicit_MC_adapter'
        reason = 'Parent explicitly selected particle80C32458 after successful MC barricade creation; one MC birth, zero MC delay.'
        selected = True
    elif material == '80C3249B':
        proposed, anchor, priority = ['impact'], 'actual server-created barricade position', 3
        status = 'blocked_different_source_ancestor_branch'
        reason = 'Sibling work34 has parent20/19/18/17, unlike 32458 work20 parent16/15/14/13. Native view/variant gates are untyped; do not enable both.'
    elif name == 'Phoenix Dive':
        proposed, anchor, priority = ['impact'], 'MC landing position from NativeClassGameplay.landed', 1
        status = 'narrow_skill_single_birth_proposal'
        reason = 'Exact PhoenixDive-owned source particle has .429s source life. MC landing event is a meaningful explicit adaptation; source phase is unknown.'
    elif name == 'Well of Radiance':
        proposed, anchor, priority = ['field_start'], 'actual MC Well field origin', 1
        status = 'narrow_skill_single_birth_proposal'
        reason = 'Only Well owns this source branch. One source-lifetime burst at successful MC field creation is an adapter proposal, not original sustained dispatch.'
    elif name == 'Song of Flame' and material in ('80C346EA', '80C34728', '80C3472F'):
        proposed, anchor, priority = ['super_start'], 'MC super owner position', 2
        status = 'narrow_skill_role_still_unknown'
        reason = 'Only SongOfFlame owns this particle, but source role/attachment within its wrapper is unknown; super-start is a proposed MC mapping only.'
    elif owner['scope'] == 'confirmed_item_owned_prop_entity_component':
        proposed, anchor, priority = ['super_start'], 'existing original prop primary_weapon locator, follow accepted super lifetime', 1
        status = 'exact_prop_attachment_proposal'
        reason = 'Confirmed item->held-prop->sequence ownership is narrower than wrapper-wide attribution; source live emission/count and phase are still unknown.'
    elif categories == ['grenade']:
        proposed, anchor = ['release', 'projectile_birth', 'impact', 'field_start'], 'unresolved: actor hand, projectile or field'
        reason = 'The same particle is present in all eight grenade wrappers. Do not assume it is an impact from color/material. Select one MC role after branch evidence.'
    elif categories == ['melee']:
        proposed, anchor = ['release', 'projectile_birth', 'impact'], 'unresolved: actor hand or actual melee projectile'
        status = 'blocked_shared_CelestialFire_IncineratorSnap_wrapper'
        reason = 'Both skills reference80A5B133/80C32988 with distinct nested group branches; unresolved selected branch cannot be duplicated into both abilities.'
    else:
        proposed, anchor = ['release', 'super_start', 'projectile_birth', 'impact'], 'unresolved: owner, prop, projectile or hit point'
    return dict(material=material, particle=particle, inventory_hash=owner['inventory_hash'],
        contexts=contexts, priority=priority, status=status, proposed_MC_events=proposed,
        proposed_anchor=anchor, reason=reason, selected_by_parent=selected,
        MC_birth_count=1 if selected else None, MC_delay_seconds=0 if selected else None,
        other_candidates_must_not_be_combined=True, native_phase_verified=False,
        native_view_verified=False, original_emission_count_verified=False,
        production_change_performed_by_this_tool=False)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, default=EV/'solar_scene_event_bindings_run1')
    parser.add_argument('--scene-stage', type=Path, default=EV/'solar_mc_scene_adapters_run2')
    parser.add_argument('--prop-scene-stage', type=Path, default=EV/'solar_mc_scene_adapters_run4')
    parser.add_argument('--wordlist', type=Path, default=_project_path(Path('D:/download/Charm_Latest/wordlist.txt.gz')))
    args = parser.parse_args()
    out = args.out.resolve()
    if out.exists():
        raise FileExistsError('Fresh evidence required')
    out.mkdir(parents=True)
    item_path = EV/'solar_element_sources_run1/item_owned_inventory.json'
    prop_path = EV/'solar_source_layers_run1/owned_inventory.json'
    direct_path = EV/'solar_element_sources_run1/direct_particle_inputs.json'
    prop_direct_path = EV/'solar_source_layers_run1/direct_particle_inputs.json'
    item_inventory, prop_inventory = read(item_path), read(prop_path)
    inputs = {p['particle']: p for p in read(direct_path)['particles']}
    inputs.update({p['particle']: p for p in read(prop_direct_path)['particles']})
    pins = {str(p): ref(p) for p in (item_path, prop_path, direct_path, prop_direct_path, args.scene_stage/'index.json')}
    rows, supplemental = [], []
    def material_row(entry, batch):
        profile_path = checked(entry['profile']); profile = read(profile_path)
        pins[str(profile_path)] = ref(profile_path)
        particles = []
        for particle in entry['particles']:
            direct = inputs[particle]
            if direct['raster_material'] != entry['material'] or direct['program'] not in entry['programs']:
                raise ValueError('Material/program/particle edge differs')
            stream_entry = next(p for p in profile['closed_cpu_programs'] if p['program'] == direct['program'])
            stream_path = checked(stream_entry['stream']); stream = read(stream_path)
            pins[str(stream_path)] = ref(stream_path)
            lives = [v['lifetime_seconds'] for v in stream['variants']]
            owners = source_owners(particle, item_inventory, prop_inventory)
            if not owners:
                raise ValueError('No configured owner: ' + particle)
            particles.append(dict(particle=particle, program=direct['program'], source_particle=direct['source'],
                source_package=direct['metadata']['package'], source_direct_slots=direct['direct_slots'],
                source_stream=stream_entry['stream'], source_life_min_seconds=min(lives), source_life_max_seconds=max(lives),
                configured_owners=owners, MC_event_recommendations=[recommendation(entry['material'],particle,o) for o in owners]))
        return dict(material=entry['material'], batch=batch, scene_adapter=entry['profile'],
                    needs_real_MC_depth=entry['needs_real_MC_depth'], particles=particles,
                    shader_color_is_not_role_evidence=True, native_phase_verified=False,
                    native_dispatch_verified=False, native_visual_match_verified=False)
    for entry in read(args.scene_stage/'index.json'):
        rows.append(material_row(entry, 'requested_first_30'))
    # Separate complement: do not relabel the requested batch as containing prop layers.
    prop_index = args.prop_scene_stage/'index.json'
    if prop_index.exists():
        pins[str(prop_index)] = ref(prop_index)
        original = {r['material'] for r in rows}
        for entry in read(prop_index):
            if entry['material'] not in original:
                supplemental.append(material_row(entry, 'separate_later_prop_complement'))
    wanted = set()
    for row in rows+supplemental:
        for particle in row['particles']:
            for owner in particle['configured_owners']:
                wanted.add(owner['work']['name_hash'])
                wanted.update(n['name_hash'] for n in owner['parent_groups_nearest_first'])
    # The bounded barrier query includes siblings only to preserve selection evidence.
    barrier = next(c for i in item_inventory['items'] for p in i['properties'] for c in p.get('components',[]) if c['tag']=='80C32510')
    wanted.update(n['name_hash'] for n in barrier['nodes'])
    matches, lines = {}, 0
    with gzip.open(args.wordlist, 'rt', encoding='utf-8-sig') as f:
        for line in f:
            lines += 1; word = line.rstrip('\r\n'); key = fnv(word)
            if key in wanted:
                matches.setdefault(key, set()).add(word)
    labels = {h: sorted(words) for h,words in matches.items()}
    label_report = dict(wordlist=ref(args.wordlist), algorithm='exact FNV1-32 UTF8; no suffix/case/bruteforce guesses',
        lines_checked=lines, target_hashes=len(wanted), matches=labels,
        unresolved=sorted(wanted-labels.keys()), source_literal_strings_recovered=False,
        labels_do_not_prove_phase_view_gate_or_live_selection=True)
    for row in rows+supplemental:
        for p in row['particles']:
            for owner in p['configured_owners']:
                for n in [owner['work']]+owner['parent_groups_nearest_first']:
                    n['dictionary_exact_preimages'] = labels.get(n['name_hash'], [])
    barrier_nodes = [node_evidence(n,barrier) for n in barrier['nodes'] if n['group']=='group' or n['index'] in (20,34)]
    for n in barrier_nodes:
        n['dictionary_exact_preimages'] = labels.get(n['name_hash'], [])
    barrier_report = dict(sequence='80C32510', sequence_source=barrier['source'], nodes=barrier_nodes,
        selected_parent_adapter=dict(particle='80C32458', MC_event='impact', semantic='barrier_created', MC_births=1, MC_delay_seconds=0),
        blocked_particle='80C3249C', source_branch_equivalence_verified=False,
        native_first_third_person_branch_verified=False, native_phase_verified=False,
        typed_node_base_only=dict(Name=dict(offset=0,type='TigerHash'), Unk04=dict(offset=4,type='Int16'),
            ParentIndex=dict(offset=6,type='Int16'),StartTime=dict(offset=16,type='Single'),Duration=dict(offset=24,type='Single')),
        gate_field_semantics='Current installed Tiger.dll has no annotated schema808091E3/808091D9/808091E5 type; untyped raw tails retained.')
    # Current Java text evidence, not claims of a compiled or executed adapter.
    event_files = ['ability/NativeClassGameplay.java','ability/NativeMeleeAnimations.java',
        'ability/NativeMeleeGameplay.java','ability/NativeGrenadeGameplay.java','ability/NativeSuperGameplay.java',
        'ability/NativeRoamingSupers.java','ability/GuardianElementFx.java',
        'client/effects/GuardianElementEffects.java','client/NativeSkillReleaseClient.java',
        'entity/GuardianSkillProjectileEntity.java','network/GuardianElementEffectPacket.java']
    event_rows = []
    for name in event_files:
        p = JAVA/name; b=p.read_bytes(); identity=ref(p);pins[str(p)]=identity
        target=out/'current_java_evidence'/name;target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(b)
        text=b.decode('utf-8-sig');hits=[]
        for line_no,line in enumerate(text.splitlines(),1):
            if any(t in line for t in ('GuardianElementFx.send','"field_start"','"super_start"','GuardianSkillReleasePacket',
                    'birthGameTime()', 'entityData.set(BIRTH','nativeEvents()', 'private static void visual(')):
                hits.append(dict(line=line_no,text=line.strip()))
        event_rows.append(dict(file=identity, copied=ref(target), relevant_lines=hits))
    table = []
    for row in rows+supplemental:
        for particle in row['particles']:
            for recommendation_row in particle['MC_event_recommendations']:
                key=(recommendation_row['material'],recommendation_row['particle'],recommendation_row['inventory_hash'])
                if key not in {tuple(x['identity']) for x in table}:
                    table.append(dict(identity=list(key), **recommendation_row))
    save(out/'source_to_MC_event_bindings.json',dict(schema=1,source_version=item_inventory['source_version'],
        requested_materials=rows, later_prop_complement=supplemental, boundaries=dict(production_changed=False,
        builds_run=False,MC_run=False,source_sampling_repeated=False,native_phase_verified=False,
        source_emitter_count_recovered=False,native_visual_match_verified=False)))
    save(out/'MC_binding_recommendations.json', sorted(table,key=lambda r:(r['priority'],r['material'],r['particle'],r['inventory_hash'])))
    save(out/'dictionary_labels.json',label_report)
    save(out/'barrier_branch_evidence.json',barrier_report)
    save(out/'current_MC_event_hooks.json',dict(files=event_rows,notes=[
        'impact/field_start/super_start packets already enter the accepted nativeEvents view after validation and dedup.',
        'release packet is accepted separately by NativeSkillReleaseClient; it is not present in nativeEvents().',
        'projectile_birth is actual tracked GuardianSkillProjectileEntity inventoryHash/birthGameTime, not an ElementEffect phase.',
        'NativeSuperGameplay.visual remains empty; its primary kind=super impacts have no generic ElementFx impact packet.',
        'No adapter should use duplicate selector rows or material-wide owner lists as emission counts.',
        'Original work/ancestor start values remain local sequence data. They are not MC release delays.']))
    save(out/'input_pins.json',dict(inputs=list(pins.values())))
    (out/'README.txt').write_text(
        'First 30 source material -> particle -> configured owner -> source work/group evidence.\n'
        'Recommendations are per skill/hash and particle; shared wrappers remain separate.\n'
        'All native phase/view/live dispatch/emission-count fields remain false.\n'
        'Only parent-selected 80C32458 is a selected MC event adapter, one birth/delay0.\n'
        '80C3249C belongs to a different untyped ancestor branch and is blocked.\n'
        'Phoenix Dive impact, Well field_start and Song of Flame super_start are explicit MC proposals, not recovered original phases.\n'
        'The later 80C3B3B8 Burning Maul prop layer is a separate supplemental record.\n'
        'No old CPU stream was sampled, no shader/GPU/Gradle/MC tests run and no production file changed.\n',encoding='utf8')
    shutil.copyfile(__file__,out/_project_path(Path(__file__)).name)
    receipt=dict(schema=1,requested_materials=len(rows),requested_material_particle_pairs=sum(len(r['particles']) for r in rows),
        later_prop_materials=len(supplemental),per_skill_recommendations=len(table),
        dictionary_matches=len(matches),barrier_9C_admitted=False,
        native_phase_recovered=0,production_modified=False,MC_run=False,tool=ref(__file__),
        inputs=ref(out/'input_pins.json'),outputs=[ref(p) for p in sorted(out.rglob('*')) if p.is_file()])
    save(out/'receipt.json',receipt)
    print(json.dumps(dict(receipt=ref(out/'receipt.json'),requested_materials=len(rows),recommendations=len(table),
        prop_complement=len(supplemental),dictionary_matches=len(matches))))


if __name__ == '__main__':
    main()
