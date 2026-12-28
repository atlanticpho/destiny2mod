"""Decode final angular-motion parameters through the owned translator program.

SK2999 CC2120 registers index i at state E0+30*i and reads definition
10+20*i. CB3750/CB36B0/CB3870 read C80/CB0/CE0 respectively. Latest
translators retain the eight named direction destinations 54..61; the adjacent
62..64 assignments agree with their declared cap/kick/return constants.
Selected scope multipliers are bound separately through owned render entities.
Player input consumption and the full state-curve producer remain unbound.
"""
import math
from pathlib import Path
from source_motion import read
from source_translation_expressions import lower,leaves,conditions,evaluate


PARAMETERS={
    'angle_cap':(62,0xc80,'00CB3750','recoil_max_angle'),
    'outward_speed':(63,0xcb0,'00CB36B0','recoil_kick_speed'),
    'return_speed':(64,0xce0,'00CB3870','recoil_return_speed'),
}
STATE_PARAMETERS={
    'fraction_recovery_time':(52,0xaa0,'00CBC5B0','recoil_deceleration_time'),
    'simulated_input_scale':(65,0xd10,'00CBC8C0',None),
    'fraction_growth_0':(10,0x2c0,'00CAF449',None),
    'fraction_growth_1':(12,0x320,'00CAF454',None),
    'fraction_growth_2':(11,0x2f0,'00CAF467',None),
    'fraction_growth_3':(13,0x350,'00CAF475',None),
    'spring_phase_recovery':(69,0xdd0,'00CB50B4',None),
    'spring_planar_impulse_scale':(70,0xe00,'00CB4FEA',None),
    'spring_roll_impulse_scale':(71,0xe30,'00CB4FBC',None),
}


def resolve(owner,group):
    if owner.get('table_schema')!='80802BDF':raise ValueError('Unknown angular parameter program')
    state,writers=lower(owner,group)
    constants=owner.get('constants',{}).get('groups',[])
    position=owner.get('groups',[]).index(group) if group in owner.get('groups',[]) else -1
    constants=constants[position] if 0<=position<len(constants) else {}
    bindings={};state_bindings={}
    for name,(index,offset,getter,label) in (PARAMETERS|STATE_PARAMETERS).items():
        key=(2,index,-1,'811C9DC5',0);value=state.get(key)
        if value is None:
            if name in PARAMETERS:raise ValueError('Unknown final angular parameter writer: '+name)
            row=writers.get(key)
            state_bindings[name]=dict(status='unresolved',index=index,state_offset=f'{offset:04X}',
                consumer_rva=getter,reason='Unsupported operation or dependency' if row else 'No translator assignment; source default not bound',
                final_writer=row)
            continue
        nodes=leaves(value)
        if any(v<0 for n in nodes for v in ([n['value']] if n['op']=='constant' else n['values'])):
            raise ValueError('Negative angular parameter: '+name)
        constant=constants.get(label) if label else None
        # A later writer can multiply the base constant by this weapon's own
        # rate curve (snipers and sidearms). Preserve the expression instead of
        # mistaking the declaration for the final runtime value.
        required_conditions=conditions(value)
        literal=all(n['op']=='constant' for n in nodes) and not required_conditions
        number=evaluate(value) if literal else None
        if number is not None and not math.isfinite(number):raise ValueError('Angular parameter overflow')
        uses_constant=constant is not None and any(n['op']=='constant' and abs(n['value']-constant['value'])<1e-6 for n in nodes)
        # The state recovery writer may bypass its declared constant entirely:
        # e.g. property 52 = property 4 * 2, where 4 is the native burst interval.
        # Only the three base angular properties use declarations as a binding
        # cross-check. Do not replace an explicit state expression with a label.
        if name in PARAMETERS and constant is not None and not uses_constant:
            raise ValueError('Named angular constant absent from final expression: '+name)
        row=writers[key]
        target=bindings if name in PARAMETERS else state_bindings
        target[name]=dict(status='decoded',value=number,expression=value,index=index,state_offset=f'{offset:04X}',getter_rva=getter,
            required_runtime_inputs=required_conditions,runtime_inputs_bound=not required_conditions,
            record_offset=row['offset'],order=row['order'],
            declared_constant=label if constant else None,
            declared_constant_present_in_expression=uses_constant,
            declared_constant_offset=constant['offset'] if constant else None)
    return dict(schema=2,base_parameter_binding='indexed_native_properties',
        source_component=owner['tag'],source_sha256=owner['sha256'],group=group['hash'],
        units=dict(angle_cap='radians',outward_speed='radians_per_second',return_speed='radians_per_second'),
        parameters=bindings,state_parameters=state_bindings,
        state_fraction_input=dict(meaning='recoil_accumulation',ads_progress=False,
            source_curve_provider_bound=False,source_clamp_bounds_bound=False,
            provider_slot_property_indices=[10,12,11,13],
            shot_formula='clamp((selected_growth + provider(previous_fraction)) * shot_multiplier, lower, upper)',
            decay_formula='clamp(current - dt / recovery_time, lower, upper)',
            decay_near_zero_time_rate=10000000.,decay_gate='state+16F9 != 1 and current > 0',
            original_consumers=['00CAF438..00CAF55F','00CCED10','00CBC5B0','00DAAF20']),
        scope_modifiers_bound=False,player_aim_consumer_bound=False,runtime_installed=False)


def inspect_all(resources,index):
    from source_gameplay import inspect
    from source_recoil_program import resolve as directions
    rows=[]
    for row in read(index):
        if not row.get('root'):
            rows.append(dict(weapon=row['weapon'],status='legacy_no_source_root'));continue
        root=Path(row['root']);item=read(resources/'assets/destiny2_gunpack/native'/(row['weapon']+'_inventory.json'))
        try:
            report=inspect(root,item,recoil_only=True)
            candidates=[(o,g) for o in report['owners'] for g in o['groups'] if g['hash']==report.get('selected_group')]
            if len(candidates)!=1:raise ValueError('No unique owned translation group')
            owner,group=candidates[0]
            directions(owner,group) # Require the proven eight direction destinations as well.
            result=resolve(owner,group)
            bind_scope(result,root)
            bind_state_resources(result,root)
            rows.append(dict(weapon=row['weapon'],status='decoded',**result))
        except (ValueError,FileNotFoundError,KeyError) as error:
            rows.append(dict(weapon=row['weapon'],status='unresolved',reason=str(error)))
    return rows


def bind_scope(parameters,root):
    from source_scope import selected_recoil_modifiers
    root=Path(root)
    rig=root/'converted/first_person/rig.json'
    if not rig.exists():rig=root/'converted/rig.json' # Earlier pipeline layout, same owned skeleton.
    scope=selected_recoil_modifiers(root/'source',read(rig) if rig.exists() else None)
    parameters['selected_scope']=scope
    parameters['scope_modifiers_bound']=True
    parameters['zoom_runtime_input_bound']=False
    # Keep the final ordered expression, including this weapon's rate curve.
    for name,binding in parameters['parameters'].items():
        factor=scope['modifiers'][name]['value']
        binding['scope_expression']=dict(op='multiply',args=[binding['expression'],dict(op='constant',value=factor)])
        binding['scope_value']=binding['value']*factor if binding['value'] is not None else None
    return parameters


def bind_state_resources(parameters,root):
    from source_barrel_recoil import discover,PROVIDER_EPSILON
    resources=discover(Path(root)/'source')
    parameters['barrel_resources']=resources
    parameters['state_fraction_input'].update(source_curve_provider_bound=True,
        source_clamp_bounds_bound=True,
        source_clamp_bounds_location='barrel_resources.fraction_bounds',
        source_curve_provider_epsilon=PROVIDER_EPSILON,
        source_curve_provider_location='barrel_resources.fraction_provider_curves',
        curve_selection_inputs_bound=False)
    parameters['spring_damping_frequency_bound']=True
    parameters['spring_impulse_math_profile']='SK2999'
    parameters['spring_impulse_inputs_bound']=False
    parameters['spring_phase_timer_bounds_bound']=True
    parameters['spring_cap_expressions_bound']=True
    parameters['spring_cap_runtime_inputs_bound']=resources['spring']['cap_runtime_inputs_bound']
    parameters['shot_multiplier']=dict(default_value=1.,default_verified=True,
        initialization_consumer='04D5FF55',setter_consumer='01869F70',getter_consumer='01869F80',
        old_state_offset=0xfd4,gameplay_writers_bound=False,
        note='Original initialization and raw setter/getter verified; no inferred MC event or perk mapping')
    # Only absence of a writer can use the declared initial property. A known
    # unsupported writer must remain unresolved rather than silently reverting.
    phase=parameters['state_parameters']['spring_phase_recovery']
    if phase['status']=='unresolved' and phase['final_writer'] is None:
        default=resources['property_defaults'][69]
        if default['value']<0:raise ValueError('Negative spring phase recovery')
        phase.update(status='decoded',value=default['value'],
            expression=dict(op='constant',value=default['value']),
            binding='source_property_default_no_translator_writer',default_source=default,
            required_runtime_inputs=[],runtime_inputs_bound=True)
        phase.pop('reason',None)
    # Damping/frequency are decoded; impulse generation, cap providers and
    # selection gates are separate requirements for a complete controller.
    parameters['full_controller_ready']=False
    return parameters


if __name__=='__main__':
    import argparse
    from source_motion import write
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('resources','index','output'):p.add_argument('--'+name,type=Path,required=True)
    args=p.parse_args();rows=inspect_all(args.resources,args.index);write(args.output,rows)
    print({key:sum(r['status']==key for r in rows) for key in ('decoded','unresolved','legacy_no_source_root')})
