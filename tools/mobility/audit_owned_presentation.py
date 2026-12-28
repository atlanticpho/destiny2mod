"""Trace actual Wayfarer art components and Ghost transmat clip events.

This closes asset ownership, not the native scheduler/IK/particle runtime.
Requires the read-only Charm extracts recorded in the generated report.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import struct
import sys
from pathlib import Path

REPO = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(REPO / 'tools/ghost')), str(_project_path(REPO / 'tools/weapon_pipeline'))]
from decode_sequences import Source, graph
from decode_action_selectors import decode, decode_layer_links, fnv
from inspect_clips import array, inspect
from bind_mountaintop_audio import clip_events
from particle_curves import decode as decode_particle

MOBILITY = _project_path(Path('E:/A1/mobility/sparrow'))
PRESENTATION = MOBILITY / 'presentation'
GHOST = _project_path(Path('E:/A1/ghost'))
read = lambda p: json.loads(p.read_text(encoding='utf-8-sig'))
sha = lambda p: hashlib.sha256(p.read_bytes()).hexdigest()


def owned_engine():
    inventory = read(MOBILITY / 'source/shells.json')
    item = next(row for row in inventory if row['inventory_hash'] == 238898903)
    assert item['name'] == 'Wayfarer Zero' and '80C4FAE9' in item['entities']
    path = MOBILITY / 'source/raw/80C4FAE9.bin'
    data = path.read_bytes()
    assert struct.unpack_from('<Q', data)[0] == len(data)
    rows = array(data, 8, 12)
    assert struct.unpack_from('<I', data, rows[0] - 8)[0] == 0x80809ACD
    matches = [p for p in rows if struct.unpack_from('<I', data, p)[0] == 0x80C457F5]
    assert matches == [224], 'Wayfarer engine-art component changed'
    component = Source(PRESENTATION / 'wayfarer-exhaust', '80C457F5')
    g = graph(component, {})
    particles = sorted({t for work in g['works'] for t in work.get('particle_tags', [])})
    assert '80C45750' in particles and '80C45774' in particles
    assert len(g['flows']) == 10 and len(g['works']) == 14
    assert sum(f['node_class'] == '808091D9' for f in g['flows']) == 2
    return dict(inventory_hash=item['inventory_hash'], inventory_name=item['name'],
        inventory_export_sha256=sha(MOBILITY / 'source/shells.json'),
        art_entity='80C4FAE9', art_entity_sha256=sha(path),
        component_array_schema='80809ACD', component_reference_offset=matches[0],
        graph=g, referenced_particles=particles, art_component_binding_verified=True,
        selected_conditional_branches_verified=False, nozzle_transform_verified=False,
        runtime_ready=False)


def transmat():
    links = {r['hash64']: r['target'] for r in read(GHOST / 'transmat/resolved64.json')}
    result = []
    for clip, expected, component in [('80A8A460', '80CEBD2C', '80CF155E'),
                                       ('80A8A45B', '80CEBD45', '80CF1527'),
                                       ('80A8A461', '80CEBD45', '80CF1527')]:
        path = GHOST / 'source/raw' / (clip + '.bin')
        data = path.read_bytes()
        events = clip_events(data)
        assert len(events) == 1 and events[0]['type'] == '80808C13'
        event = events[0]
        assert links[event['hash64']] == expected
        pointer = event['offset'] + 20
        start = pointer + struct.unpack_from('<q', data, pointer)[0]
        name = data[start:data.index(b'\0', start)].decode('utf-8')
        wrapper = Source(GHOST / 'transmat', expected)
        assert wrapper.reference == 0x80809AD8
        dependencies = [f'{wrapper.u32(p):08X}' for p in wrapper.array(8, 0x80809ACD, 12)]
        assert component in dependencies
        result.append(dict(clip=clip, clip_sha256=sha(path), event_path=name, event=event,
            wrapper=expected, wrapper_sha256=wrapper.sha, wrapper_dependencies=dependencies,
            graph=graph(Source(GHOST / 'transmat', component), {}),
            clip_event_binding_verified=True, summon_recall_dispatch_verified=False,
            runtime_ready=False))
    return result


def player_layers_and_transitions():
    source = PRESENTATION / 'player'
    selectors = read(source / 'driver_selectors.json')
    selector_path = source / 'raw/80C2FF9C.bin'
    actions = decode(selector_path.read_bytes(), selectors['bank'], {})
    resolved = {r['hash64']: r['target'] for r in read(PRESENTATION / 'transitions/resolved64.json')}
    records = []
    for name in ['driver_enter_left', 'driver_enter_right', 'driver_exit_left', 'driver_exit_right',
                 'driver_dodge_left', 'driver_dodge_right', 'driver_jump']:
        action = next(a for a in actions if a['action_hash'] == fnv(name))
        assert action['type'] == 1 and len(action['choices']) == 1 and len(action['choices'][0]) == 1
        choice = action['choices'][0][0]
        tag = resolved[choice['hash64']]
        header = inspect((PRESENTATION / 'transitions/raw' / (tag + '.bin')).read_bytes(), tag)
        skimmer = any('skimmer' in p for p in header['embedded_event_paths'])
        records.append(dict(action_name_candidate=name, action_hash=fnv(name),
            selector_type=action['type'], choice=choice, clip=tag, clip_sha256=header['sha256'],
            frames=header['frames'], mode_raw=header['mode_raw'],
            events=header['embedded_event_paths'], sparrow_driver_context_tested=False,
            skimmer_event_present=skimmer, installable_as_wayfarer_action=False,
            reason='Unconditional action is not the sparrow_driver-specific branch; non-absolute mode needs native composition.'))
    layer_path = PRESENTATION / 'base_owner/raw/80C2FFB7.bin'
    steering = read(PRESENTATION / 'steering/resolved64.json')
    links = {r['hash64']: r['target'] for r in steering}
    # Preserve unknown references while requiring the named steering node itself to resolve.
    class Unresolved(dict):
        def __missing__(self, key): return 'unresolved'
    layers = decode_layer_links(layer_path.read_bytes(), Unresolved(links), {fnv('vehicle_steering'): ['vehicle_steering']})
    layer = next(l for l in layers if l['name_hash'] == fnv('vehicle_steering'))
    nodes = [n for g in layer['groups'] for n in g['nodes']]
    assert len(nodes) == 1 and nodes[0]['clip'] == '80A8ACF4'
    return dict(selector='80C2FF9C', selector_sha256=sha(selector_path), actions=records,
        steering=dict(table='80C2FFB7', table_sha256=sha(layer_path), layer=layer,
            decoded_samples=read(PRESENTATION / 'steering/decoded/decode_report.json'),
            composition_verified=False, vehicle_input_domain_verified=False, runtime_ready=False))


def particle_dependencies():
    root = _project_path(Path('E:/A1/mobility/native-presentation-20261001'))
    records = []
    for row in read(_project_path(root / 'particles.json')):
        particle = Source(root, row['particle'])
        program = Source(root, row['program'])
        material = Source(root, row['material'])
        assert particle.reference == 0x80806920 and program.reference == 0x80806927
        assert material.reference == 0x80806DAA
        assert particle.u32(0) == int(program.tag, 16) and particle.u32(24) == int(material.tag, 16)
        result = dict(**row, program_sha256=program.sha, material_sha256=material.sha,
            decoded=False, runtime_ready=False)
        try:
            decoded = decode_particle(program.data)
            host_scalars=set();channels=set()
            def inputs(node):
                if isinstance(node,dict):
                    if node.get('op')=='host_scalar':host_scalars.add(node['index'])
                    if node.get('op')=='channel':channels.add(node['key'])
                    for value in node.values():inputs(value)
                elif isinstance(node,list):
                    for value in node:inputs(value)
            inputs(decoded['stages'])
            result.update(decoded=True, stage_writes=[len(s) for s in decoded['stages']],
                required_host_scalar_indices=sorted(host_scalars),required_channel_keys=sorted(channels),
                remaining='Host scalars/banks, emitter scheduler, transforms and material binding')
        except ValueError as error:
            result['decoder_stop'] = str(error)
        records.append(result)
    return records


def main():
    bb = _project_path(REPO / 'art/mobility/sparrow_rider_waist_20261001/sparrow_rider_waist.bbmodel')
    held = _project_path(REPO / 'src/main/resources/assets/destiny2mod/guardian_animations/sparrow/rider.json')
    assert sha(bb) == '35e7d40c9b65a19c0262a1d741b0ec244623188d80b91956f588ef26f3bf75c8'
    assert read(held)['authoring_sha256'] == sha(bb)
    result = dict(schema=1, wayfarer=owned_engine(), ghost_transmat=transmat(),
        rider=player_layers_and_transitions(), particles=particle_dependencies(),
        preserved_artist_bb_sha256=sha(bb),
        preserved_held_pose_sha256=sha(held), production_runtime_changed=False,
        full_original_presentation_complete=False,
        next_dependencies=['Evaluate conditional 808091D9 and particle selector expressions before enabling emitters.',
            'Resolve native particle host banks, nozzle transforms, material externs and alpha/emission passes.',
            'Resolve Ghost summon/recall dispatch separately from transmat clip-event references.',
            'Resolve actual Sparrow riding/mount state graph; do not install Skimmer actions or assume a layer clip is a full pose.'])
    path = _project_path(REPO / 'docs/mobility/owned-presentation-audit-2026-10-01.json')
    path.write_text(json.dumps(result, indent=2, ensure_ascii=False, allow_nan=False) + '\n', encoding='utf-8')
    print(json.dumps(dict(wayfarer_art_component_verified=True,
        wayfarer_particles=len(result['wayfarer']['referenced_particles']),
        ghost_transmat_events=len(result['ghost_transmat']),
        rejected_unbound_driver_actions=len(result['rider']['actions']),
        artist_bb_preserved=True, production_runtime_changed=False)))


if __name__ == '__main__': main()
