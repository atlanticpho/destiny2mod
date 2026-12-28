"""Validate and bind owned progressive inputs; never admit an unproved pose rule.

Original compositor audits are immutable inputs. A runtime binding additionally
needs the activity-composition proof produced for the actual player strategy.
"""
import argparse
from pathlib import Path
from source_motion import read, write, sha


def validate_parameters(program, overlays, allowed_properties=('43A361CE','779901A3','FB2E53BC'),allowed_action_inputs=()):
    from source_animation_parameters import dependency_slice
    keys = set()
    for overlay in overlays:
        inputs = overlay['original_inputs']
        clock = inputs['clock']
        if clock['mode'] != 2 or not clock.get('clock_executable'):
            raise ValueError('Progressive runtime requires the recovered absolute parameter clock')
        for key in (inputs['weight_parameter'], clock['parameter']):
            if key is None:
                continue
            dependency = dependency_slice(program, key)
            if dependency['unsupported']:
                raise ValueError('Unsupported progressive parameter expression')
            # Walk actual dependencies, rather than treating a shared program's
            # unrelated random/engine inputs as requirements of this route.
            pending = [key]
            while pending:
                current = pending.pop()
                if current in keys:
                    continue
                keys.add(current)
                row = program['parameters'][current]
                if current in allowed_action_inputs and row['namespace']==0 and row['status']=='action_input':
                    # The caller has checked a separate curve owned by each
                    # selected source activity. It is sampled by that activity's
                    # frozen phase, never installed as a shared state value.
                    continue
                if row['namespace'] != 1:
                    raise ValueError('Activity-scoped progressive input needs a separate lifetime proof')
                if row['status'] == 'property_input':
                    if row['property_hash'] not in allowed_properties:
                        raise ValueError('Unbound original progressive property ' + row['property_hash'])
                elif row['status'] != 'expression' or row.get('expression_status') != 'decoded':
                    raise ValueError('Unbound original progressive input ' + current)
                if 'interpolation' in row and not row['interpolation'].get('execution_recovered'):
                    raise ValueError('Unrecovered original progressive interpolation')
                pending.extend(row.get('dependencies', []))
    return sorted(keys)


def compile_binding(root, slug, directory, overlay_path):
    """Return validated staging data; does not touch any installed resource."""
    from source_activity_layers import ActivityAssets
    from source_ads_reference import load_reference
    from source_animation_inputs import discover
    from source_animation_parameters import owned_program, decode
    from source_animation_providers import export
    from check_source_progressive_factorization_native import action_selection
    root, directory, overlay_path = Path(root), Path(directory), Path(overlay_path)
    overlay_doc = read(overlay_path)
    if overlay_doc.get('weapon') != slug or not overlay_doc.get('overlays'):
        raise ValueError('Missing or foreign progressive overlay')
    assets = ActivityAssets(root)
    reference = load_reference(root)
    rig_path = directory / 'rig.json'
    rig_hash = sha(rig_path.read_bytes())
    adapter_hash = sha(Path(__file__).with_name('source_ads_reference.py').read_bytes())
    runtime = read(directory / 'native' / f'{slug}_runtime.json')
    if runtime.get('source_ads_fire_dispatch', {}).get('status') != 'resolved':
        raise ValueError('Separate original ADS base action must be installed first')
    for overlay in overlay_doc['overlays']:
        if not overlay.get('within_final_export_precision') or not overlay.get('original_control_compositor_and_fk_executed'):
            raise ValueError('Progressive overlay lacks original composition evidence')
        if overlay['gun_rig_sha256'] != rig_hash:
            raise ValueError('Progressive rig changed since composition audit')
        if overlay.get('mc_reference') != reference.evidence or overlay.get('mc_reference_implementation_sha256') != adapter_hash:
            raise ValueError('Progressive control reference changed since composition audit')
        for tag, digest in overlay['source_owner_sha256'].items():
            if sha(assets.load(tag)) != digest:
                raise ValueError('Progressive original resource changed: ' + tag)
        chosen = action_selection(assets, overlay['action'])
        choice = next((c for c in chosen['choices'] if c['bank_row'] == overlay['bank_row']), None)
        if choice is None or choice['clip'] != overlay['base_clip']:
            raise ValueError('Progressive action choice changed')
        plan = assets.plan(overlay['action'], overlay['bank_row'], chosen['context'])
        layers = [l for l in plan['layers'] if l['name_hash'] == overlay['layer_name_hash']]
        if len(layers) != 1 or layers[0]['status'] != 'resolved':
            raise ValueError('Progressive route is no longer uniquely resolved')
        layer, inputs = layers[0], overlay['original_inputs']
        node = layer['selected_node']
        if (layer['layer_id'] != overlay['layer_id'] or node['clip'] != overlay['layer_clip']
                or node['clock'] != inputs['clock'] or node['weight_mode'] != inputs['weight_mode']
                or node['weight_parameter'] != inputs['weight_parameter'] or node['literal_weight'] != inputs['literal_weight']
                or layer['flags'] != inputs['flags'] or node['offset'] != inputs['source_node_offset']):
            raise ValueError('Progressive original route/driver changed')
    cached = read(root / 'converted/source_animation_parameters.json')
    component = cached['owner']['component']
    owner = owned_program(assets.load(component), component)
    program = decode(assets.load(owner['target']), owner['target'], owner)
    routes = discover(root)
    if (routes['program'], routes['program_sha256'], routes['owner']) != (program['tag'], program['sha256'], program['owner']):
        raise ValueError('Progressive input program ownership mismatch')
    closure = validate_parameters(program, overlay_doc['overlays'])
    stats = read(directory / 'data/guns' / f'{slug}_data.json')['source_perk_stats']
    providers = export(root, stats)
    report = dict(schema=1, weapon=slug, status='ready_for_composition_proof' if providers['java_ready'] else 'blocked_source_provider',
                  blocked_slots=providers['blocked_slots'], required_parameters=closure,
                  overlay_sha256=sha(overlay_path.read_bytes()), full_dynamic_layer_stack_complete=False)
    if not providers['java_ready']:
        return report, None
    binding = dict(schema=1, parameters=program, input_routes=routes, providers=providers, overlays=overlay_doc,
                   provenance=report, full_dynamic_layer_stack_complete=False)
    return report, binding


def stage_inventory(inventory, overlay_directory, destination, resources):
    destination, overlay_directory, resources = Path(destination), Path(overlay_directory), Path(resources)
    rows = []
    for weapon in read(inventory)['weapons']:
        slug, root = weapon['weapon'], Path(weapon['root'])
        overlay = overlay_directory / (slug + '.json')
        if not overlay.exists():
            rows.append(dict(weapon=slug, status='no_review_overlay'))
            continue
        directory = root / 'converted/first_person'
        # Use the actual installed gameplay owner, without editing the cache.
        stage = destination / slug
        for rel in ('rig.json', f'native/{slug}_runtime.json'):
            write(stage / rel, read(directory / rel))
        write(stage / 'data/guns' / (slug + '_data.json'), read(resources / 'assets/destiny2_gunpack/data/guns' / (slug + '_data.json')))
        report, binding = compile_binding(root, slug, stage, overlay)
        if binding is not None:
            write(stage / 'binding.json', binding)
        rows.append(report)
    report = dict(schema=1, weapons=rows, runtime_installed=False,
                  ready=sum(r['status']=='ready_for_composition_proof' for r in rows),
                  blocked=sum(r['status']=='blocked_source_provider' for r in rows))
    write(destination / 'report.json', report)
    return report


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--inventory', type=Path, required=True)
    p.add_argument('--overlays', type=Path, required=True)
    p.add_argument('--output', type=Path, required=True)
    p.add_argument('--resources', type=Path, default=Path('src/main/resources'))
    a = p.parse_args()
    result = stage_inventory(a.inventory, a.overlays, a.output, a.resources)
    print({key: result[key] for key in ('ready', 'blocked', 'runtime_installed')})
