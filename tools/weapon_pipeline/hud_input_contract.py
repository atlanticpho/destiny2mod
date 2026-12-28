"""Read only the shared weapon reticle's named input slots, not the HUD runtime."""
from source_motion import sha

# Shared UI entry for the supported latest package layout. Schema and actual
# import/assignment structure are checked; these are not per-weapon templates.
ROOT_LAYOUT = '80A9F1BE'
RETICLE_LAYOUT = '80A9F033'
CORE_INPUTS = {'C29096C3', 'C4255DF6', '4EC47F43'}


def extract(source):
    from hud_program_links import checked_raw
    from hud_cui_links import decode_layout
    from hud_cui_groups import DEFAULT_KEYS, GROUP_DOMAIN
    files = {tag: checked_raw(source, tag, 0x80803c6f) for tag in (ROOT_LAYOUT, RETICLE_LAYOUT)}
    missing = [tag for tag, data in files.items() if data is None]
    if missing: return dict(status='source_missing', required_tags=missing)
    root, child = (decode_layout(files[tag]) for tag in (ROOT_LAYOUT, RETICLE_LAYOUT))
    imports = [r for r in root['imports'] if r['layout'] == RETICLE_LAYOUT]
    if len(imports) != 1: return dict(status='unsupported_import_layout', required_tags=[])
    names = {}
    for a in child['assignments']:
        if a['value'].get('kind') == 'name_hash' and not a['path']:
            names.setdefault(a['node'], []).append(a)
    candidates = [n for n, rows in names.items() if CORE_INPUTS <= {a['value']['hash'] for a in rows}
                  and any(c['target']['node'] == n and c['target']['port'] == 0x400 for c in child['connections'])]
    if len(candidates) != 1: return dict(status='ambiguous_weapon_reticle_node', required_tags=[])
    node = candidates[0]; absolute = node + imports[0]['node_base']
    # A parent/connection that changes names defeats this static contract.
    name_ports = set(range(0x406, 0x416, 2))
    slots = {}
    default_keys=[f'{value:016X}' for value in (*DEFAULT_KEYS,GROUP_DOMAIN)]
    default_groups={g['offset'] for g in child['property_groups'] if g['keys']==default_keys}
    for a in names[node]:
        if a['port'] not in name_ports or a['port'] in slots or a['group_offset'] not in default_groups:
            return dict(status='conditional_or_unknown_name_slot', required_tags=[])
        slots[a['port']] = a['value']['hash']
    for layout, owner in ((root, absolute), (child, node)):
        if any(c['target']['node'] == owner and c['target']['port'] in name_ports for c in layout['connections']):
            return dict(status='dynamic_name_slot', required_tags=[])
    if any(a['node'] == absolute and a['port'] in name_ports for a in root['assignments']):
        return dict(status='parent_name_override', required_tags=[])
    return dict(status='static_source_name_slots', required_tags=[],
                node=node, layout=RETICLE_LAYOUT, root=ROOT_LAYOUT,
                source_sha256={tag: sha(data) for tag, data in files.items()},
                supplied_names=sorted(slots.values()),
                missing_name_result=0.0, lookup_profile='sk2999_01655370',
                latest_native_execution_verified=False,
                scope='MC uses the source widget name slots and the verified old missing-name lookup rule; dynamic weapon effects are not reproduced')


def absent_inputs(contract, hashes):
    if not contract or contract.get('status') != 'static_source_name_slots': return set()
    if contract.get('lookup_profile') != 'sk2999_01655370' or contract.get('missing_name_result') != 0:
        raise ValueError('Unsupported HUD input lookup contract')
    if not CORE_INPUTS <= set(contract.get('supplied_names', [])):
        raise ValueError('Incomplete source widget input contract')
    return set(hashes) - set(contract['supplied_names'])
