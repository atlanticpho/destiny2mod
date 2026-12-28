"""Original first-person ADS action replacement, independent of weapon IDs.

SK2999 E30F60 asks E2FDD0/E32E10 for an iron-sight replacement. Only a
successful replacement attenuates the ordinary action. The replacement uses
the ordinary action's normalized playback phase, not its elapsed seconds.
Live scope amount and ordinary action transition weights remain host inputs.
"""
from decode_action_selectors import fnv, select

ACTION_NAMES = ('iron_sight_idle', 'iron_sight_fire',
                'iron_sight_reload_full', 'iron_sight_reload_empty')
# E325D0 binds these authored action hashes to slots; E2FDD0 selects them.
SOURCE_BINDINGS = {
    '9FAC79C9': ('95B824E4', 3, 12),  # fire -> iron_sight_fire
    '1812FA7E': ('D8541A21', 4, 24),
    '915A6543': ('B8BA54DA', 12, 36),
    'DCA2827A': ('C19BF1A1', 2, 48),
    'AD21BA2B': ('C19BF1A1', 2, 48),
    '28F43BD2': ('B45590D5', 10, 60),
    '6D507AD8': ('83121A49', 11, 72),
}


def annotate_names(actions):
    """Add names proven by FNV, including the previously unnamed ADS fire."""
    names = {fnv(name): name for name in ACTION_NAMES}
    for action in actions:
        if action['action_hash'] in names:
            action['names'] = list(dict.fromkeys(action.get('names', []) +
                                                [names[action['action_hash']]]))
    return actions


def replacement(action_hash, available_hashes, kind_override=None):
    """Resolve E2FDD0's absolute-action slot; absent fire slot is no match."""
    bindings = SOURCE_BINDINGS
    if kind_override is not None:
        matches = [v for v in bindings.values() if v[1] == kind_override]
        target = matches[0][0] if matches else 'F9F8CE0E' if kind_override == 1 else None
    elif action_hash in bindings:
        target, kind, slot = bindings[action_hash]
        # Original optional reload/other slots fall back to idle; fire slots
        # select their dedicated kind even when the dedicated slot is absent.
        if kind not in (3, 4) and target not in available_hashes:
            target = 'F9F8CE0E'
    else:
        target = 'F9F8CE0E'
    return target if target in available_hashes else None


def resolve_fire(selectors, context):
    """Return the weapon's own authored ADS fire choices, never another gun's."""
    rows = [a for a in selectors['actions'] if a['action_hash'] == fnv('iron_sight_fire')]
    if not rows:
        return dict(status='absent', hip_weight_when_ads=1., choices=[])
    if len(rows) != 1:
        raise ValueError('Ambiguous original iron_sight_fire selector')
    registry = {int(k): v for k, v in selectors['token_registry'].items()}
    result = select(rows[0], {int(k): v for k, v in context.items()}, registry)
    if result.get('choices') is None:
        return dict(status='unresolved_condition', selection=result)
    return dict(status='resolved', action_hash=fnv('iron_sight_fire'),
                choices=result['choices'], selection=result,
                replacement_time='clamp(source_time/source_duration,0,1)*ads_duration')


def weights(scope, ordinary_weight, replacement_succeeded):
    """E30F60: failed replacements leave the ordinary action untouched."""
    # E2FDD0 rejects negligible incoming replacement contributions before
    # resolving an action. Its false return must not attenuate the hip action.
    if scope <= 0 or ordinary_weight*scope <= 0.0001 or not replacement_succeeded:
        return ordinary_weight, 0.
    return ordinary_weight * max(0., min(1., 1.-scope)), ordinary_weight * scope


def replacement_time(source_seconds, source_duration, ads_duration):
    """F527F0 -> E32E10, for non-idle absolute ADS actions."""
    if source_duration <= 0 or ads_duration < 0:
        raise ValueError('Original action durations must be valid')
    return max(0., min(ads_duration, source_seconds/source_duration*ads_duration))
