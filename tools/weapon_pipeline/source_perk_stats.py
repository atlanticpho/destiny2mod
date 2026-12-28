"""Shared source socket-investment curves. No per-weapon behavioral templates."""
import math
from perk_pools import compile_pool
from source_translation_inputs import input_binding, input_bindings

CHANNELS={
 'magazine':(3871231066,'magazine_size_column'),
 'range':(1240592695,'damage_falloff_start_distance_column'),
 'accuracy':(1240592695,'initial_error_column'),
 'recoil':(155624089,'recoil_scale_column'),
 'flinch':(155624089,'flinch_received_scale_column'),
 'aim':(943549884,'ads_duration_column'),
 'draw':(943549884,'ready_duration_column'),
 'put_away':(943549884,'put_away_duration_column'),
 'aim_assist':(1345609583,'autoaim_angle_column'),
 'airborne':(2714457168,'accuracy_penalty_angle_column'),
 'recoil_yaw':(2715839340,'recoil_dir_max_yaw_column'),
 'heat_per_shot':(3481294762,'heat_generated_per_shot_column'),
 'cooling_per_second':(4006394725,'idle_heat_loss_per_second_column'),
}

def anonymous_autoaim(owner, group):
    """Recover an unnamed, unambiguous output of the typed AA table only."""
    if owner.get('table_schema') != '80802BDF':
        return None
    stat, _ = CHANNELS['aim_assist']
    candidates = []
    for table in group['tables']:
        binding = input_binding(table['input_stat_index'])
        if binding and binding['stat_hash'] == stat:
            candidates.append(table)
    if len(candidates) != 1 or candidates[0]['columns'] != [None]:
        return None
    t = candidates[0]
    if (t.get('interpolation') != 'linear' or (t['minimum'],t['maximum']) != (0,100)
            or len(t['rows']) != 11 or any(len(row) != 1 or not math.isfinite(row[0])
                                         or not 0 <= row[0] < math.pi/2 for row in t['rows'])):
        raise ValueError('Unsupported anonymous angle table')
    values=[row[0] for row in t['rows']]
    curve=dict(stat=str(stat), minimum=t['minimum'], maximum=t['maximum'],values=values)
    if group.get('program'):
        # Same keyboard/mouse owner branch as source_accuracy. Read the
        # final write to autoaim, not the derived falloff or precision cones.
        from source_translation_expressions import lower, NATIVE_CONDITION
        state,_=lower(owner,group)
        expr=state.get((0,12,-1,'811C9DC5',0))
        base=dict(op='curve',**curve)
        if expr==base:return curve
        if (not expr or expr.get('op')!='conditional' or expr['condition']!=NATIVE_CONDITION
                or expr['if_false']!=base or expr['if_true'].get('op')!='multiply'):
            raise ValueError('Unsupported final autoaim writer')
        left,right=expr['if_true']['args']
        if left!=base or right['op']!='constant' or not 0<right['value']<math.inf:
            raise ValueError('Unexpected autoaim branch operands')
        scaled=[v*right['value'] for v in values]
        if max(scaled)>=math.pi/2:raise ValueError('Invalid projected autoaim angle')
        curve.update(values=scaled)
    return curve


def compile_stats(item,report,extra_curves=None):
    group=report.get('selected_group')
    if not group:return None
    groups=[(o,g) for o in report['owners'] for g in o['groups'] if g['hash']==group]
    if len(groups)!=1:raise ValueError('Ambiguous source stat owner')
    owner,g=groups[0];curves={}
    for key,(stat,column) in CHANNELS.items():
        tables=[t for t in g['tables'] if column in t['columns']]
        if not tables:continue
        if len(tables)!=1:raise ValueError('Ambiguous source column '+column)
        t=tables[0]
        if owner.get('table_schema')=='80802BDF':
            binding=input_binding(t['input_stat_index'])
            if binding is None:raise ValueError('Unproven source curve input '+column)
            stat=binding['stat_hash']
        values=[r[t['columns'].index(column)] for r in t['rows']]
        if t.get('interpolation')!='linear' or len(values)<2 or t['maximum']<=t['minimum'] or not all(math.isfinite(v) for v in values):
            raise ValueError('Unsupported source curve '+column)
        curves[key]=dict(stat=str(stat),minimum=t['minimum'],maximum=t['maximum'],values=values)
    if 'aim_assist' not in curves:
        angle=anonymous_autoaim(owner,g)
        if angle is not None:curves['aim_assist']=angle
    # Extras may carry native fixed-input overrides or recovered anonymous
    # columns. Keep them when their input domain agrees with the owned table;
    # an old exported curve must not restore a disproved name-based stat ID.
    for key,curve in (extra_curves or {}).items():
        if key not in curves or curve['stat']==curves[key]['stat']:curves[key]=curve
    wanted={c['stat'] for c in curves.values()}
    inputs=input_bindings(owner.get('table_schema'))
    wanted.update(str(inputs[t['input_stat_index']]['stat_hash']) for t in g['tables']
                  if t['input_stat_index'] in inputs)
    def stats(rows):
        result={}
        for s in rows:
            k=str(s['statTypeHash'])
            if k in wanted and not s.get('isConditionallyActive',False):result[k]=result.get(k,0)+s['value']
        # Sword display hashes are aliases of existing investment channels.
        # Pick the displayed value when present, never sum both representations.
        # E.g. Vorpal has +5 stability AND +5 guard resistance, only one +5.
        for alias,channel in (('209426660','sword_block'),('3736848092','sword_decay')):
            if channel not in curves:continue
            override=sum(s['value'] for s in rows if str(s['statTypeHash'])==alias
                         and not s.get('isConditionallyActive',False))
            if override:result[curves[channel]['stat']]=override
        return result
    _,_,bindings=compile_pool(item,[]);columns={b['socket']:b['column'] for b in bindings}
    slots=[]
    for s in item['sockets']:
        values={str(p['hash']):stats(p.get('stats',[])) for p in s['plugs']}
        initial=str(s.get('initial') or 0)
        # New randomized sockets have no installed default (hash 0). Keep a
        # neutral baseline while still allowing their selected plug to supply
        # investment stats. Dropping such a socket silently disabled batteries.
        if initial=='0':values['0']={}
        if initial not in values:raise ValueError('Missing initial plug')
        if any(values.values()):slots.append(dict(column=columns[s['index']],initial=initial,values=values))
    return dict(schema=1,base=stats(item['investment_stats']),slots=slots,curves=curves,
                source=dict(inventory_hash=item['hash'],component=owner['tag'],sha256=owner['sha256'],group=group))
