"""Compile owned angular parameters and all four provider programs.

The Minecraft stance bridge is explicitly identified. It does not assert that
the unresolved second native selector has been reverse engineered.
"""
import copy
import math


def compile_motion(parameters, curves):
    state=parameters['state_parameters'];barrel=parameters['barrel_resources']
    growth=[state[f'fraction_growth_{i}']['expression'] for i in range(4)]
    providers=[c['expression'] for c in barrel['fraction_provider_curves']]
    if len(growth)!=4 or len(providers)!=4:raise ValueError('Four owned recoil branches required')
    pending={}
    def lower(e):
        op=e['op']
        if op=='constant':
            if not math.isfinite(e['value']):raise ValueError('Nonfinite motion constant')
            return dict(op=op,value=e['value'])
        if op=='curve':
            curve={k:v for k,v in e.items() if k!='op'}
            key=next((k for k,v in (curves|pending).items() if v==curve),None)
            if key is None:
                index=len(pending);key=f'recoil_motion_curve_{index}'
                while key in curves or key in pending:
                    index+=1;key=f'recoil_motion_curve_{index}'
                pending[key]=copy.deepcopy(curve)
            return dict(op='curve',curve=key)
        if op=='input' and e['hash']=='previous_recoil_fraction':return dict(op='previous_fraction')
        if op in ('multiply','divide_zero_safe','burst_interval','saturate'):
            return dict(op=op,args=[lower(a) for a in e['args']])
        raise ValueError('Unbound motion expression '+op)
    def provider(e,depth=0):
        if depth>64:raise ValueError('Provider expression too deep')
        op=e['op']
        arity={'constant':0,'input':0,'swizzle':1,'saturate':1,'is_zero':1,
               'lerp_const':1,'spline4_const':1,'spline8_const':1,
               'add':2,'subtract':2,'multiply':2,'divide':2,'min':2,'max':2,'step':2,'cubic':2,
               'multiply_add':3,'clamp':3}.get(op)
        if arity is None or len(e.get('args',[]))!=arity:raise ValueError('Unbound provider operation '+op)
        result=copy.deepcopy(e)
        def vector(v):
            if not isinstance(v,list):v=[v]*4
            if len(v)!=4 or not all(math.isfinite(x) for x in v):raise ValueError('Invalid provider vector')
            return v
        if op=='constant':result['value']=vector(e['value'])
        if op=='input' and e['hash']!='previous_recoil_fraction':raise ValueError('Unbound provider input')
        if op=='swizzle' and (len(e['components'])!=4 or any(i not in range(4) for i in e['components'])):raise ValueError('Invalid provider lanes')
        if op in ('lerp_const','spline4_const','spline8_const'):
            count={'lerp_const':2,'spline4_const':5,'spline8_const':10}[op]
            if len(e['constants'])!=count:raise ValueError('Invalid provider constants')
            result['constants']=[vector(v) for v in e['constants']]
        if arity:result['args']=[provider(a,depth+1) for a in e['args']]
        return result
    identical=all(e==growth[0] for e in growth[1:]) and all(e==providers[0] for e in providers[1:])
    result=dict(schema=2,selection='source_branches_identical' if identical else 'mc_ads_grounded_crouch_v1',
        growth_branches=[lower(e) for e in growth],provider_branches=[provider(e) for e in providers],
        selector_evidence=dict(first_native_rva='00CC3550',first_threshold=.5,
            second_native_predicate='!1824020(character+AF0) && float(character+D10)==1',
            second_native_semantics_verified=False,
            mc_policy='ADS progress > 0.5; stabilized slot only while grounded and crouching',
            native_slot_property_indices=[10,12,11,13]),
        recovery_time=lower(state['fraction_recovery_time']['expression']),
        source_fraction_bounds=[barrel['fraction_bounds'][k] for k in ('lower','upper')],
        provider_epsilon=parameters['state_fraction_input']['source_curve_provider_epsilon'],
        **{name:lower(row['scope_expression']) for name,row in parameters['parameters'].items()},
        bridge='mc_player_angle_deltas_v2',zoom_policy='mc_world_fov_angle_ratio',
        aim_policy='mc_source_shot_delta_v1',
        zero_cap_policy='mc_direct_source_delta_no_camera_offset',
        fraction_multiplier_policy='source_initial_one_no_script_dispatch',
        fraction_decay_policy='mc_continuous_unless_paused',
        spring_events_installed=False,original_input_camera_vm_installed=False)
    # Source defaults and unsupported programs must not be mutated on failure.
    for axis in ('yaw','pitch','radial_yaw','radial_pitch'):
        for end in ('min','max'):
            if f'recoil_{axis}_{end}' not in curves:raise ValueError('Missing radial source direction')
    curves.update(pending)
    return result
