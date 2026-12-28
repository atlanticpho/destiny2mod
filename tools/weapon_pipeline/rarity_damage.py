"""User-approved Minecraft damage conversion, not native PvE/PvP balance.

API tier 2 is white/Basic (called COMMON by the MC registry); tier 3 is
green/Common (called UNCOMMON by that registry). Never map by display text.
"""
import math

TIERS = {2: ('basic', .1), 3: ('common', .2), 4: ('rare', .3),
         5: ('legendary', .5), 6: ('exotic', .7)}


def apply(report, item, data):
    tier = item.get('tier')
    if tier not in TIERS:
        return dict(status='missing_rarity', installed=False)
    rarity, multiplier = TIERS[tier]
    result = dict(policy='rarity_damage_v1', rarity=rarity, api_tier=tier,
                  multiplier=multiplier, target_policy='same_base_conversion_for_pve_and_pvp',
                  native_target_response_decoded=False, installed=False)
    if data['bullet'].get('explosion', {}).get('explode'):
        return apply_explosive(report, data, result, multiplier)
    source_column='damage_per_shot_column' if data['bullet'].get('bullet_amount',1)>1 else 'damage_per_bullet_column'
    base = report.get('values', {}).get(source_column)
    # A value is usable only when its original translation group is bound.
    if not base or not report.get('selected_group') or report.get('blockers'):
        return dict(result, status='missing_source_base', retained_existing_damage=True)
    amount = base['value']
    if not isinstance(amount, (int, float)) or not math.isfinite(amount) or amount <= 0:
        raise ValueError('Invalid original damage base')
    bullet = data['bullet']
    if bullet.get('explosion', {}).get('explode'):
        # A single scalar must not silently replace split direct/blast damage.
        return dict(result, status='missing_source_direct_blast_split', retained_existing_damage=True)
    precision = report.get('values', {}).get('precision_damage_scalar_column')
    if precision:
        scalar = precision['value']
        if not isinstance(scalar, (int, float)) or not math.isfinite(scalar) or scalar <= 0:
            raise ValueError('Invalid original precision scalar')
        bullet.setdefault('extra_damage', {})['head_shot_multiplier'] = round(scalar, 6)
    converted = round(amount * multiplier, 6)
    bullet['damage'] = converted
    # The new policy replaces native target-profile conversion, not an extra
    # runtime multiplier on top of that older optional path.
    data.pop('target_damage', None)
    result.update(status='installed', installed=True, source_base=base,
                  source_column=source_column,
                  selected_group=report['selected_group'], converted_body_damage=converted,
                  precision_source='native_scalar' if precision else 'existing_mc_scalar',
                  precision_multiplier=bullet.get('extra_damage', {}).get('head_shot_multiplier', 1))
    data['damage_conversion'] = result
    return result


def apply_explosive(report, data, result, multiplier):
    """Named, separate source bases; never split a total damage value by guess."""
    values=report.get('values',{})
    direct=values.get('impact_damage_column');blast=values.get('detonation_damage_column')
    if not direct or not blast or not report.get('selected_group') or report.get('blockers'):
        return dict(result,status='missing_source_direct_blast_split',retained_existing_damage=True)
    for row in (direct,blast):
        amount=row.get('value')
        if not isinstance(amount,(int,float)) or not math.isfinite(amount) or amount<0:
            raise ValueError('Invalid original explosive damage base')
    if direct['value']+blast['value']<=0:raise ValueError('Empty original explosive damage base')
    # Inputs are per-projectile values. The explosive entity consumes them once
    # per impact/blast; do not reuse the ordinary pellet division policy.
    direct_amount=round(direct['value']*multiplier,6);blast_amount=round(blast['value']*multiplier,6)
    data['bullet']['damage']=direct_amount
    data['bullet']['explosion']['damage']=blast_amount
    data.pop('target_damage',None)
    result.update(status='installed',installed=True,selected_group=report['selected_group'],
        source_column='impact_damage_column + detonation_damage_column',
        source_base=dict(direct=direct,blast=blast),converted_body_damage=direct_amount,
        converted_blast_damage=blast_amount,precision_source='existing_mc_scalar',
        precision_multiplier=data['bullet'].get('extra_damage',{}).get('head_shot_multiplier',1))
    data['damage_conversion']=result
    return result
