"""Compile a charge-time candidate without guessing stripped investment-input IDs.

The API's Charge Time (2961396640) is a displayed duration in milliseconds.
It is NOT the raw investment value and not an RPM or inter-bolt interval.
This report alone never authorizes installing a fusion/linear-fusion package.
"""
import math

CHARGE_TIME = 2961396640
CHARGED_TYPES = (11, 22)


def count_from_charge_relation(gameplay, duration_ms):
    """Eliminate a shared curve input; do not assign it an investment-stat ID.

    Integer API milliseconds define a rounding interval. Evaluate the count
    over *every* preimage segment in that interval, including plateaus and
    non-monotonic curves. Only one constant integer output is usable. This is
    a relation between two owned outputs, not a guessed engine input mapping.
    """
    barrel=gameplay.get('barrel_assignments',{})
    count=barrel.get('assignments',{}).get('count',{})
    channels=[c for c in gameplay.get('selected_channels',[]) if
              any(m['name']=='standard_charge_time_channel' for m in c.get('members',[]))]
    if count.get('value') is not None or len(channels)!=1 or not count.get('samples'):
        return None
    charge=channels[0]
    if (charge['component'],charge['group'],charge['table_index'],charge['input_stat_index']) != (
            barrel['source_component'],barrel['group'],count['table_index'],count['input_stat_index']):
        raise ValueError('Charge/count curves do not share an owned input')
    times=charge['samples'];counts=count['samples']
    if len(times)!=len(counts) or len(times)<2:
        raise ValueError('Charge/count sample domains disagree')
    if not all(math.isfinite(x) for x in [*times,*counts]):
        raise ValueError('Nonfinite charge/count relation')
    lo=(duration_ms-.5001)/1000;hi=(duration_ms+.5001)/1000
    intervals=[];values=[]
    for i,(a,b) in enumerate(zip(times,times[1:])):
        if a==b:
            if not lo<=a<=hi:continue
            left,right=0.,1.
        else:
            bounds=sorted(((lo-a)/(b-a),(hi-a)/(b-a)))
            left,right=max(0.,bounds[0]),min(1.,bounds[1])
            if left>right:continue
        pair=[counts[i]+t*(counts[i+1]-counts[i]) for t in (left,right)]
        intervals.append(dict(segment=i,fraction=[left,right],count_bounds=pair));values.extend(pair)
    if not values:
        return dict(resolved=False,reason='Displayed charge duration has no native curve preimage')
    integer=round(values[0])
    resolved=1<=integer<=128 and all(abs(v-integer)<1e-7 for v in values)
    return dict(resolved=resolved,count=integer if resolved else None,
        method='constant count over all preimages of displayed charge-time rounding interval',
        component=barrel['source_component'],source_sha256=barrel['source_sha256'],
        group=barrel['group'],table_index=count['table_index'],charge_column=charge['column_index'],
        count_column=count['column_index'],duration_ms=duration_ms,
        native_input_mapping_verified=False,intervals=intervals,
        reason=None if resolved else 'Native count is ambiguous or noninteger over charge-time preimage')


def inspect(item, gameplay):
    if item.get('type') not in CHARGED_TYPES:
        return None
    displayed = [s['value'] for s in item.get('stats', []) if s['hash'] == CHARGE_TIME]
    report = dict(schema=1, inventory_hash=item['hash'], duration_ms=None,
                  timing_ready=False, ready_to_install=False, native_input_mapping_verified=False,
                  remaining=['owned volley count and intra-volley cadence',
                             'owned charge action/audio dispatch',
                             'native charge investment-input binding'])
    barrel = gameplay.get('barrel_assignments')
    if barrel:
        report['barrel_assignments'] = barrel
        rate = barrel['assignments']['rate']['value']
        count = barrel['assignments']['count']['value']
        report['native_barrel_rate_per_second'] = rate
        report['native_barrel_interval_ms'] = 1000 / rate if rate else None
        report['native_bolts_per_volley'] = count
        report['remaining'][0:1] = ([] if count is not None else ['owned volley count']) + (
            [] if rate is not None else ['owned intra-volley cadence'])
        report['timed_volley_adapter_available'] = True
        if count is not None and rate is not None:
            interval = 1000 / rate
            if count != int(count) or not 1 <= count <= 128 or interval < 1 or interval*(count-1)>60000:
                raise ValueError('Native volley exceeds supported runtime limits')
            # A single bolt uses the normal charged-shot path. Never generate a
            # simultaneous pellet configuration for a timed native volley.
            if count > 1:
                report['candidate_volley_profile'] = dict(schema=1,projectile_count=int(count),interval_ms=interval)
                report['volley_damage_policy'] = 'configured whole-volley damage shared equally across physical projectiles'
    if len(displayed) != 1 or isinstance(displayed[0], bool) or not isinstance(displayed[0], (int, float)) \
            or not math.isfinite(displayed[0]) or not 1 <= displayed[0] <= 60000:
        report['error'] = 'Missing, ambiguous or invalid displayed API Charge Time'
        return report
    # Keep the native channel as evidence, even when its input is still unresolved.
    channels = [r for r in gameplay.get('channel_evaluation', [])
                if any(m['name'] == 'standard_charge_time_channel' for m in r.get('members', []))]
    rates=[r for r in gameplay.get('channel_evaluation',[]) if
           any(m['name']=='standard_rof_channel' for m in r.get('members',[])) and r.get('value') is not None]
    if len(rates)==1:
        report['native_cycle_rate_per_second']=rates[0]['value']
        report['native_cycle_rate_source']=rates[0]
    report.update(timing_ready=True, duration_ms=round(displayed[0]),
                  provenance=dict(source='Bungie DestinyInventoryItemDefinition.stats',
                                  stat_hash=CHARGE_TIME, units='milliseconds', displayed_value=displayed[0]),
                  native_channels=channels,
                  candidate_profile=dict(schema=1, duration_ms=round(displayed[0]), repeat=False),
                  repeat_policy='MC press edge until native hold-repeat dispatch is bound')
    relation=count_from_charge_relation(gameplay,displayed[0])
    if relation:
        report['native_count_relation']=relation
        if relation['resolved']:
            report['native_bolts_per_volley']=relation['count']
            report['remaining']=[r for r in report['remaining'] if r not in
                ('owned volley count','native charge investment-input binding')]
            # The ABI index is still unnamed, but is no longer necessary for
            # this output. Runtime charge-time perks do not reselect archetype.
            rate=report.get('native_barrel_rate_per_second')
            if rate and relation['count']>1:
                interval=1000/rate
                if not math.isfinite(interval) or interval<1 or interval*(relation['count']-1)>60000:
                    raise ValueError('Native volley exceeds supported runtime limits')
                report['candidate_volley_profile']=dict(schema=1,projectile_count=relation['count'],interval_ms=1000/rate)
                report['volley_damage_policy']='configured whole-volley damage shared equally across physical projectiles'
    return report


if __name__ == '__main__':
    import argparse
    from pathlib import Path
    from source_motion import read, write
    from source_gameplay import inspect as inspect_gameplay
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root',type=Path)
    args=parser.parse_args()
    item=read(args.root/'api_inventory.json')
    if read(args.root/'source/catalog.json')['items'][0]['inventory_hash']!=item['hash']:
        raise ValueError('Charge report source/API ownership mismatch')
    report=inspect(item,inspect_gameplay(args.root,item))
    if report is None:raise ValueError('Weapon is not an API fusion or linear fusion subtype')
    write(args.root/'converted/source_charge_trigger.json',report)
    print(dict(inventory_hash=report['inventory_hash'],timing_ready=report['timing_ready'],
               duration_ms=report['duration_ms'],ready_to_install=report['ready_to_install']))
