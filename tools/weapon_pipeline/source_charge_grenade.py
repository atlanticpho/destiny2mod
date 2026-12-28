"""Source-described charged-crystal launcher behavior with explicit MC adaptation values.

The latest raw trigger owns charge-fraction/time channels, but its opaque .75 input
has no proven time-unit consumer. Never identify that input as a charge duration.
"""
from copy import deepcopy

INTRINSIC = 1315870387
SHATTER_TRAIT = 1549056416
# Central adapter policy, not Bungie native numeric values. Keep provenance in output.
MC_ADAPTER = dict(schema=1, parameter_source='minecraft_adapter',
    crystal_count=5, crystal_spacing=.85, crystal_lifetime_ticks=200, crystal_health=6,
    freeze_ticks=40, freeze_radius=3.5, shatter_radius=3, shatter_damage=8,
    uncharged_crystal_multiplier=3, rapid_shatter_count=3,
    rapid_shatter_window_ticks=40, refill_rounds=1)
MC_CHARGE_DURATION_MS = 1000


def compile_profile(item):
    selected = [p for s in item.get('sockets', []) for p in s.get('plugs', [])
                if isinstance(p, dict) and p.get('hash') == s.get('initial')]
    if not any(p.get('hash') == INTRINSIC and p.get('category') == 'intrinsics' for p in selected):
        return None
    if item.get('type') != 23 or item.get('element') != 6:
        raise ValueError('Charged-crystal intrinsic requires the owned Stasis grenade inventory item')
    trait = next((p for p in selected if p.get('hash') == SHATTER_TRAIT), None)
    if not trait:
        raise ValueError('Charged-crystal launcher lacks its selected shatter/refill source trait')
    result = deepcopy(MC_ADAPTER)
    result['source'] = dict(inventory_hash=item['hash'], intrinsic_hash=INTRINSIC,
        trait_hash=SHATTER_TRAIT, evidence='latest Bungie Manifest selected plug descriptions',
        behavior=['hold to charge; release to discharge', 'charged impact creates crystals and freezes nearby targets',
                  'uncharged projectile damages crystals and freezes targets',
                  'rapid crystal destruction refills this weapon from its own reserves'])
    result['native_numeric_parameters_verified'] = False
    result['remaining'] = ['native charge-time input consumer and duration', 'native crystal geometry and particle dispatch',
        'native crystal count/spacing/damage/health/lifetime', 'native freeze and rapid-shatter timing/threshold',
        'native charge action/audio dispatch']
    return result


def apply(item, data):
    result=compile_profile(item)
    if result is None:return None
    data['source_charge_grenade']=result
    data['charge_trigger']=dict(schema=1,duration_ms=MC_CHARGE_DURATION_MS,repeat=False,fire_on_release=True,
        parameter_source='minecraft_adapter',native_time_verified=False)
    data['fire_mode']=['semi']
    return result
