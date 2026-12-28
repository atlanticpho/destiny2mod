"""Batch exact owned sequence requests, preserving phase and modifier gaps.

Each request remains an independently selectable source action. Graph/work order
does not become a playback sequence or a native release-phase assertion.
Prepare, extract tags.txt with read_tags.ps1, then --finalize.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import json
import sqlite3
import struct
import subprocess
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref, save
from trace_player import resource, u32
from trace_action_graph import typed
from decode_action_selectors import decode, decode_registry, fnv, select

ACTIVE_ASPECTS = {4194622037,4194622039,3066103996,3066103997,187655372,
    2984351206,2984351207,1602994571,1293395728,1293395730,83039194,83039195,
    2321824285,2321824286,2934767476,1563930741,3866705246,2642597904}


def need(value, message):
    if not value:
        raise ValueError(message)


def collect(read, targets):
    jp = _project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
    join = json.loads(jp.read_bytes())
    actor = read('80C304B0'); component = read('80C2FFB0')
    origin = resource(component, 24)
    need(origin[0] == 0x808025F8 and 0x80C2FFB0 in {u32(actor, o) for o in typed(actor, 8, 12, 0x80809ACD)}, 'Body owner differs')
    need([u32(component, origin[1]+o) for o in (0xA8, 0xAC, 0xB4)] == [0x80C2FF98, 0x80C2FF9B, 0x80C2FF9C], 'Owned tables differ')
    bank = read('80C2FF98'); descriptors = typed(bank, 88, 48, 0x80808BDE); handles = typed(bank, 8, 16, 0x80808BDF)
    actions = {r['action_hash']: r for r in decode(read('80C2FF9C'), [{} for _ in descriptors], {})}
    registry = decode_registry(read('80C2FF9B'), {})
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True)
    proof = EV/'source_authoring/thunderclap_work6_conditional_primary_20261011/action_reference/thunderclap_action_clip_contract.json'
    need(json.loads(proof.read_bytes())['confirmed']['conditional_authored_action_request_edge'], 'Typed334B evidence absent')
    routes = []; gaps = []; graph_cache = {}
    for item in join['records']:
        inventory = item['inventory_hash']
        if inventory not in targets:
            continue
        if item['catalog_contexts'][0]['category'] == 'aspect' and inventory not in ACTIVE_ASPECTS:
            continue
        data = read(item['source_hash']); need(u32(data, 136) == inventory, 'Item identity differs')
        matched = False
        for prop in item['property_rows']:
            need(data[prop['source_offset']:prop['source_offset']+40].hex() == prop['raw40_hex'], 'Item parameter differs')
            wrapper_hash = prop['conditional_wrapper']; wrapper = read(wrapper_hash)
            # Shared movement/dodge support wrappers are not a new skill's action.
            peers = [p for p in join['records'] if p['catalog_contexts'][0]['category'] == item['catalog_contexts'][0]['category']
                     and any(v['conditional_wrapper'] == wrapper_hash for v in p['property_rows'])]
            names = {p['catalog_contexts'][0]['name'] for p in peers}
            shared_family = names <= {'Towering Barricade', 'Rally Barricade'} or names <= {'Healing Rift', 'Empowering Rift'} or names <= {'Golden Gun: Deadshot', 'Golden Gun: Marksman'}
            if len(names) > 1 and not shared_family:
                gaps.append(dict(inventory_hash=inventory, wrapper=wrapper_hash, reason='shared_wrapper_requires_item_modifier_selection', peers=sorted(names)))
                continue
            requests = []
            for o in typed(wrapper, 8, 12, 0x80809ACD):
                graph_hash = f'{u32(wrapper, o):08X}'
                if graph_hash not in graph_cache:
                    graph = read(graph_hash); schema, at = resource(graph, 24)
                    found = []
                    if schema == 0x80808179:
                        instance = resource(graph, 16)[1]
                        source = typed(graph, at+0x1D8, 24, 0x808091F1)
                        runtime = typed(graph, instance+0xD0, 48, 0x808091F0)
                        need(len(source) == len(runtime), 'Graph work counts differ')
                        for index, (s, q) in enumerate(zip(source, runtime)):
                            need(struct.unpack_from('<IIQ', graph, s) == (int(graph_hash, 16), 0x808091F0, q)
                                 and struct.unpack_from('<IIQ', graph, q) == (int(graph_hash, 16), 0x808091F1, s), 'Graph reciprocal work differs')
                            node = resource(graph, s+16)
                            if node[0] != 0x8080334B or graph[node[1]+0x1C] != 0x12:
                                continue
                            p = node[1]; key = f'{u32(graph, p+0x24):08X}'
                            found.append(dict(graph=graph_hash, wrapper_member_offset=o, work=index, source_row=s, runtime_row=q,
                                source_row_raw24_hex=graph[s:s+24].hex(), runtime_row_raw48_hex=graph[q:q+48].hex(),
                                node_offset=p, node_raw44_hex=graph[p:p+44].hex(), parent_group=struct.unpack_from('<h', graph, p+6)[0], action_key=key))
                    graph_cache[graph_hash] = found
                requests.extend(graph_cache[graph_hash])
            by_key = collections.defaultdict(list)
            for request in requests:
                by_key[request['action_key']].append(request)
            for key, evidence in by_key.items():
                action = actions.get(key)
                if action is None:
                    gaps.append(dict(inventory_hash=inventory, wrapper=wrapper_hash, action_key=key, reason='external_request_not_in_owned_body_table'))
                    continue
                # Only small, useful MC contexts; no combinatorial weapon variants.
                contexts = [None] if action['type'] == 1 else [('stand', 'rifle'), ('crouch', 'rifle')]
                for context in contexts:
                    inputs = None if context is None else {0:fnv(''), 1:fnv(context[0]), 3:fnv(context[1]), 10:fnv('combat'), 11:fnv('air'),
                        20:fnv(item['catalog_contexts'][0]['character_class']), 21:fnv('male')}
                    selection = select(action, inputs or {}, registry)
                    if not selection.get('choices') or len(selection['choices']) != 1:
                        gaps.append(dict(inventory_hash=inventory, action_key=key, reason='selector_context_unresolved', context=context, selection=selection)); continue
                    choice, = selection['choices']; index = choice['bank_row']; d = descriptors[index]; h = handles[u32(bank, d+40)]
                    need(bank[d+24:d+40] == bank[h:h+16], 'Descriptor/handle differs')
                    h64 = f'{struct.unpack_from("<Q", bank, d+32)[0]:016X}'
                    physical = db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?', (h64,)).fetchall()
                    need(len({(p[0], p[1]) for p in physical}) == 1 and physical[0][1] == 0x80808BE0, 'Physical source differs')
                    clip = f'{physical[0][0]:08X}'
                    routes.append(dict(inventory_hash=inventory, catalog_contexts=item['catalog_contexts'], item_hash=item['source_hash'], property=prop,
                        wrapper=wrapper_hash, family_inventory_hashes=sorted({p['inventory_hash'] for p in peers}), requests=evidence,
                        binding_scope='exact_item_owned_typed334B_request_shared_family' if shared_family else 'exact_item_owned_typed334B_request',
                        item_modifier_phase_selection_verified=False, source_phase=None, native_graph_activation_verified=False,
                        action_key=key, selector=action, static_context=context, selection=selection, bank_index=index, bank_offset=d,
                        bank_raw48_hex=bank[d:d+48].hex(), handle_raw16_hex=bank[h:h+16].hex(), hash64=h64, clip_hash=clip,
                        physical_references=[dict(package=p[2], offset=p[3]) for p in physical]))
                    matched = True
        if not matched:
            gaps.append(dict(inventory_hash=inventory, name=item['catalog_contexts'][0]['name'], reason='no_admitted_owned_sequence_action'))
    db.close()
    unique = {}
    for row in routes:
        sig = (row['inventory_hash'], row['action_key'], row['clip_hash'])
        unique.setdefault(sig, row)
    return dict(source_version='245048.26.10.05.2202.v500_live.main', item_join=ref(jp), typed_request_evidence=ref(proof), routes=list(unique.values()), gaps=gaps,
        limitations=['Exact owned request binding only; shared family/item modifier and native phase selection remain unverified.',
                    'Each admitted action is independent. No graph order becomes a fabricated multi-phase playback sequence.',
                    'Two static MC contexts only for conditional selectors; no full native context scheduler, event timing or gameplay inferred.'])


def main():
    ap = argparse.ArgumentParser(description=__doc__); ap.add_argument('--out', type=Path, required=True); ap.add_argument('--finalize', action='store_true')
    ap.add_argument('--coverage',type=Path,default=EV/'coverage.json',help='Use a frozen pre-batch coverage file to reproduce the same target set.')
    a = ap.parse_args()
    out = a.out.resolve(); inputs = {}
    if not a.finalize:
        out.mkdir(parents=True, exist_ok=False)
        rows = json.loads(a.coverage.read_bytes())
        targets = {r['inventory_hash'] for r in rows if (r['category'] in ('class', 'melee', 'super') and not r.get('integrated_native_animation_hashes')) or r['category'] in ('aspect', 'movement')}
        cache = {}
        for name in subprocess.check_output(['rg', '--files', 'art/abilities/d2_skills_245048_20261010', 'build', '-g', '8???????.bin'], cwd=ROOT, text=True).splitlines():
            p = _project_path(Path(name))
            if p.parts[0] != 'build' or p.parts[1].startswith('current'): cache.setdefault(p.stem, _project_path(ROOT/p))
        def read(tag):
            p = cache[tag]; inputs[tag] = ref(p); return p.read_bytes()
        doc = collect(read, targets); tags = sorted(set(inputs)|{r['clip_hash'] for r in doc['routes']})
        (out/'tags.txt').write_text('\n'.join(tags)+'\n', encoding='ascii')
        save(out/'prepare.json', dict(tool=ref(__file__), coverage=ref(a.coverage), targets=sorted(targets), inputs=inputs, requested_tags=tags, **doc))
    else:
        prep = json.loads((out/'prepare.json').read_bytes()); logs = list((out/'raw').glob('extraction_*.json')); need(len(logs) == 1, 'One fresh extraction required')
        records = {r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))}; need(set(records) == set(prep['requested_tags']), 'Extraction extent differs')
        def read(tag):
            p = out/'raw'/(tag+'.bin'); row = records[tag]; need(row['status'] == 'extracted' and row['source_version'] == prep['source_version'] and row['sha256'] == ref(p)['sha256'], 'Fresh source differs')
            if tag in prep['inputs']: need(row['sha256'] == prep['inputs'][tag]['sha256'], 'Source changed')
            inputs[tag] = dict(**ref(p), package=row['package'], schema=row['class']); return p.read_bytes()
        doc = collect(read, set(prep['targets']))
        for route in doc['routes']:
            read(route['clip_hash']); route['clip_source'] = ref(out/'raw'/(route['clip_hash']+'.bin'))
        save(out/'action_routes.json', dict(tool=ref(__file__), inputs=inputs, extraction_receipt=ref(logs[0]), source_lock=ref(EV/'source_lock_extended.json'), **doc))
        converted = {}; specs = {}
        for row in doc['routes']:
            tag = row['clip_hash']
            if tag in converted: continue
            clone = dict(row); clone['runtime_slug'] = 'priority_action_'+row['action_key'].lower(); converted[tag] = clone
            specs[str(row['inventory_hash'])] = dict(slug=clone['runtime_slug'], scope='auto', group_policy='original_shared_prefix')
        save(out/'conversion_routes.json', dict(source_version=doc['source_version'], routes=list(converted.values()), full_routes=ref(out/'action_routes.json')))
        save(out/'conversion_specs.json', specs)
    print(json.dumps(dict(items=len({r['inventory_hash'] for r in doc['routes']}), routes=len(doc['routes']), clips=len({r['clip_hash'] for r in doc['routes']}), requested_inputs=len(inputs))))


if __name__ == '__main__': main()
