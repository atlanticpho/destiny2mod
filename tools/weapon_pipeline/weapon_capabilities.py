"""MC trigger capabilities keyed by the API's DestinyItemSubType.

These are admission rules, not geometry, animation or per-weapon templates.
Source conversion must still validate each weapon's own resource chain.
"""
PRIMARY_TYPES = {
    6: ('auto_rifle', 'auto'),
    9: ('hand_cannon', 'semi'),
    13: ('pulse_rifle', 'burst'),
    14: ('scout_rifle', 'semi'),
    17: ('sidearm', 'semi'),
    24: ('smg', 'auto'),
}
SPECIAL_PROJECTILE_TYPES = {7: ('shotgun', 'semi'), 12: ('sniper_rifle', 'semi'), 11: ('fusion_rifle', 'semi')}
HEAVY_PROJECTILE_TYPES = {8: ('machine_gun', 'auto'), 10: ('rocket_launcher', 'semi')}
TRACE_TYPES = {25: ('trace_rifle', 'auto')}
BOW_TYPES = {31: ('bow', 'semi')}


def source_trace(item):
    return item.get('type') in TRACE_TYPES and item.get('ammo') == 2


def source_bow(item):
    return item.get('type') in BOW_TYPES and item.get('ammo') == 1


def source_primary(item):
    return item.get('type') in PRIMARY_TYPES and item.get('ammo') == 1


def source_projectile(item):
    return (source_primary(item) or (item.get('type') in SPECIAL_PROJECTILE_TYPES and item.get('ammo') == 2)
            or (item.get('type') in HEAVY_PROJECTILE_TYPES and item.get('ammo') == 3))


def direct_route(item):
    if item.get('type') == 23:
        return 'grenade'
    if source_primary(item):
        return 'source_primary'
    if source_projectile(item):
        return 'source_special'
    if source_trace(item):
        return 'source_trace'
    if source_bow(item):
        return 'source_bow'
    return None
