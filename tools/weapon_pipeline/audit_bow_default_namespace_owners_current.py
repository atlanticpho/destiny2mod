"""Bound current bow namespace imports to their actual source owner sets.

The object graph's +178 table contains namespace imports. Its source-table
label 'parent' does not imply a runtime parent actor: 811C9DC5 is the empty
FNV namespace, while 5F6317D5 is the named 'parent' namespace. This research
audit never supplies an unknown value or changes a production asset.
"""
import argparse
import hashlib
import struct
from pathlib import Path

from decode_action_selectors import fnv
from divinity_current_native_index import CurrentNativeIndex
from source_damage_labels import typed_rows
from source_material_object_scope import source_objects
from source_motion import component_body, read, sha, write
from source_object_channels import component


TARGETS = {'DC11C6CF', '3592477A'}


def fingerprint(game):
    files = sorted((Path(game)/'packages').glob('*.pkg'))
    if not files:
        raise ValueError('Current source packages missing')
    return hashlib.sha256('\n'.join(
        f'{p.name}:{p.stat().st_size}:{p.stat().st_mtime_ns}' for p in files).encode()).hexdigest()


def checked(folder, tag):
    path = Path(folder)/'raw'/(tag+'.bin')
    data = path.read_bytes()
    meta = read(path.with_suffix('.json'))
    if sha(data) != meta['sha256'].lower():
        raise ValueError('Current evidence SHA mismatch '+str(path))
    return data


def run(roots, cache, live, game, out):
    roots = list(map(Path, roots))
    cache, live, out = map(Path, (cache, live, out))
    native = CurrentNativeIndex()
    current = fingerprint(game)
    cache_fingerprint_matches_current = cache.name == current
    bindings = [read(p/'source/player_motion/actor_camera_binding.json') for p in roots]
    if any(b['game_packages_fingerprint'] != cache.name for b in bindings):
        raise ValueError('Selected weapon actor evidence does not match the supplied cache')
    if any(b['actors'] != bindings[0]['actors'] for b in bindings):
        raise ValueError('Selected weapons do not have the same verified actor owner set')
    namespaces = {'default': fnv(''), 'parent': fnv('parent')}
    assert namespaces == {'default': '811C9DC5', 'parent': '5F6317D5'}
    actors = []
    for actor in bindings[0]['actors']:
        owner = actor['entity']
        payload = (cache/'owners/raw'/(owner+'.bin')).read_bytes()
        current_payload = checked(live, owner)
        if payload != current_payload or sha(payload) != actor['entity_sha256']:
            raise ValueError('Live actor bytes differ from their current binding proof')
        tags = [f'{struct.unpack_from("<I", payload, p)[0]:08X}'
                for p in typed_rows(payload, 8, 12, 0x80809ACD)]
        graphs, native_components, hits = [], [], []
        for tag in tags:
            data = checked(cache/'components', tag)
            body, schema = component_body(data)
            for key in TARGETS:
                needle = struct.pack('<I', int(key, 16))
                offsets = [p for p in range(0, len(data)-3, 4) if data[p:p+4] == needle]
                if offsets:
                    hits.append(dict(component=tag, key=key, offsets=offsets))
            if schema not in (0x80809597, 0x80802C28):
                continue
            if checked(live, tag) != data:
                raise ValueError('Live actor graph/definition differs from the current cache')
            if schema == 0x80809597:
                graph = component(data, tag)
                graphs.append(dict(component=tag, sha256=sha(data),
                    local_export_count=len(graph['namespace_tables']['local']),
                    import_count=len(graph['namespace_tables']['parent']),
                    related_exports=[e for e in graph['namespace_tables']['local']
                        if e['hash'] in TARGETS | {'369E2D86', '8B1CAF28'}]))
            else:
                record = body+0x678
                native_components.append(dict(component=tag, sha256=sha(data),
                    schema=f'{schema:08X}', property_offset=record,
                    property_record_hex=data[record:record+40].hex(),
                    accessor=f'{struct.unpack_from("<I", data, record+8)[0]:08X}',
                    property_hash=f'{struct.unpack_from("<I", data, record+32)[0]:08X}'))
        actors.append(dict(entity=owner, sha256=sha(payload), component_count=len(tags),
            component_tags=tags, graphs=graphs, native_components=native_components,
            target_literal_hits=hits,
            target_literal_scan_source='Cached component set; only the actor, graph and 2C28 bytes are independently re-extracted live in this audit.'))
    weapons = []
    for root in roots:
        objects, selection = source_objects(root)
        imports = []
        for obj in objects:
            for entry in obj['namespace_tables']['parent']:
                if entry['target_hash'] not in TARGETS:
                    continue
                providers = [dict(object=peer['id'], sha256=peer['sha256'], entry=e)
                    for peer in objects for e in peer['namespace_tables']['local']
                    if (e['namespace'], e['hash']) == (entry['namespace'], entry['hash'])]
                actor_providers = [dict(actor=a['entity'], component=g['component'], entry=e)
                    for a in actors for g in a['graphs'] for e in g['related_exports']
                    if (e['namespace'], e['hash']) == (entry['namespace'], entry['hash'])]
                imports.append(dict(consumer=obj['id'], owner=obj['owner'], sha256=obj['sha256'],
                    import_entry=entry, namespace_kind='default' if entry['namespace'] == namespaces['default'] else 'named',
                    owned_peer_providers=providers, verified_fp_actor_providers=actor_providers,
                    value_source_recovered=False,
                    source_conclusion='No provider in the closed pattern/selected-art set or the current verified fp-camera actor set; no inference about other live runtime associations.'))
        weapons.append(dict(root=str(root), selection=selection, imports=imports))
    # These are source/caller facts, not a replay of the protected game factory.
    dispatch = dict(
        E4330='Searches the producer graph local export table by key; does not establish its actor association.',
        E2D30='Returns the import range for a namespace, with no hardcoded parent meaning.',
        E1AA0='Calls E17A0 for graph components enumerated from the same actor.',
        E0E10='Calls E17A0 using the runtime actor namespace association records.',
        DAB10='Associates the two actual actor handles and caller-supplied namespace keys; the empty key skips reverse registration.',
        E17A0='Resolves an unbound imported channel against an associated producer graph local export by key.')
    report = dict(schema=1, current_image_sha256=native.sha256,
        game_packages_fingerprint=current, namespaces=namespaces,
        actor_binding_package_stat_fingerprint=cache.name,
        actor_binding_package_stat_fingerprint_matches_current=cache_fingerprint_matches_current,
        live_actor_and_graph_bytes_verified=True, actors=actors, weapons=weapons,
        current_dispatch_evidence=dispatch,
        original_game_instance_factory_executed=False,
        missing_default_import_is_not_a_missing_parent_proof=True,
        missing_provider_is_not_proof_of_original_live_zero=True,
        cross_weapon_same_hash_substitution_allowed=False,
        production_changed=False)
    write(out/'report.json', report)
    print('BOW_DEFAULT_NAMESPACE_OWNERS_CURRENT', len(actors), 'live actors,',
        sum(len(w['imports']) for w in weapons), 'unresolved default imports')
    return report


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('roots', nargs='+')
    for key in ('cache', 'live', 'game', 'out'):
        p.add_argument('--'+key, required=True)
    a = p.parse_args()
    run(a.roots, a.cache, a.live, a.game, a.out)
