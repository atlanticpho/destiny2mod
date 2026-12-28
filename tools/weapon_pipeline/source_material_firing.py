"""Close an original material graph's owned barrel-phase dependency.

Admission follows the decoded channel, rather than a weapon name or spin-up
template. A graph that consumes weapon_firing must export its own providers;
missing providers cannot silently become render-frame pulses.
"""
from pathlib import Path


def requires_firing_profile(graph):
    return bool(graph and any(row.get('hash') == '59E4FF8D'
                              for row in graph.get('channels', [])))


def export_for_graph(root, slug, data_path, graph):
    if not requires_firing_profile(graph):
        return None
    from export_material_firing_inputs import export
    output = Path(root) / 'converted/first_person/native_material_firing' / (slug + '.json')
    return export(root, data_path, output)


def profile_errors(profile, inventory_hash):
    errors = []
    if (profile.get('schema') != 1 or profile.get('kind') != 'native_material_firing_input'
            or profile.get('source_channel') != '59E4FF8D'
            or profile.get('inventory_hash') != inventory_hash):
        errors.append('Material firing graph lacks its own source barrel phase profile')
    providers = profile.get('providers', {})
    if (set(providers.get('required_slots', [])) != {4, 5, 22, 23, 24, 25, 28, 29}
            or not providers.get('java_ready') or providers.get('blocked_slots')
            or providers.get('required_native_conditions')
            or providers.get('source', {}).get('inventory_hash') != inventory_hash):
        errors.append('Material firing graph has unavailable or foreign source providers')
    barrel = providers.get('barrel_source', {})
    trigger = profile.get('trigger', {})
    if (not barrel.get('component') or not barrel.get('sha256')
            or trigger.get('component') != barrel.get('component')
            or trigger.get('source_sha256') != barrel.get('sha256')
            or any(trigger.get(key) not in (0, 1, 2) for key in ('hip_mode', 'ads_mode'))):
        errors.append('Material firing trigger and barrel ownership mismatch')
    return errors
