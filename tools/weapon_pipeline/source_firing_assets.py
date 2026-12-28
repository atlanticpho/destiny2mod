"""Permanent owned firing/ADS input and activity-plan export.

Plans preserve every authored variant and bank-row choice. They are source
data, not a claim that all input producers, coordinate consumers or the full
in-game compositor are implemented. No recursive player-layer discovery.
"""
from pathlib import Path
import copy
from decode_action_selectors import fnv,decode_layer_links
from source_motion import read, write, sha
from source_activity_layers import ActivityAssets
from source_animation_inputs import discover as discover_inputs
from source_animation_random import export as export_random


ACTION_NAMES=('fire','fire_1','iron_sight_fire','idle','iron_sight_idle')


def refresh_routes(root):
    """Reevaluate current raw selector actions; never trust legacy evaluations."""
    from player_motion import conditional_choices
    from source_layer_routes import resolve
    root=Path(root);assets=ActivityAssets(root);selectors=copy.deepcopy(assets.selectors)
    selectors['evaluations']=[dict(action_hash=a['action_hash'],names=a.get('names',[]),
        variants=conditional_choices(a,assets.fixed,assets.registry)) for a in selectors['actions']]
    parameters=read(root/'converted/source_animation_parameters.json')
    layers=decode_layer_links(assets.table,assets.hash64,{})
    assets.routes=resolve(assets.table,layers,selectors,parameters)
    assets.routes['source_evaluations_recomputed']=True
    write(root/'converted/source_action_layer_routes.json',assets.routes)
    return assets


def plans(root,assets=None):
    root=Path(root);assets=assets or refresh_routes(root)
    parameters=read(root/'converted/source_animation_parameters.json')['parameters']
    names={fnv(name):name for name in ACTION_NAMES}
    result=[];scope=[]
    for action_hash,name in names.items():
        actions=[a for a in assets.routes['actions'] if a['action_hash']==action_hash]
        if not actions:
            scope.append(dict(action=name,action_hash=action_hash,status='absent',variants=0,choices=0));continue
        if len(actions)!=1:raise ValueError('Ambiguous source firing action '+action_hash)
        action=actions[0];choice_count=0
        for variant_index,variant in enumerate(action['variants']):
            conditions=variant.get('runtime_conditions',{})
            metadata=dict(action=name,action_hash=action_hash,variant_index=variant_index,
                runtime_conditions=conditions,source_variant_unresolved=bool(variant.get('source_action_unresolved')))
            choices=variant.get('choices')
            if choices is None or not choices:
                result.append(dict(**metadata,status='unresolved_variant' if choices is None or metadata['source_variant_unresolved'] else 'empty_variant',
                    source_variant=variant,structure_resolved=False,runtime_executable=False));continue
            for choice_index,choice in enumerate(choices):
                choice_count+=1
                identity=dict(**metadata,choice_index=choice_index,choice_weight=choice.get('choice_weight'),
                    bank_row=choice['bank_row'],clip=choice['clip'])
                try:
                    plan=assets.plan(action_hash,choice['bank_row'],conditions)
                    if plan['clip']!=choice['clip']:raise ValueError('Activity bank row belongs to another clip')
                    required=set();reasons=[]
                    if metadata['source_variant_unresolved']:reasons.append('source action conditions unresolved')
                    for layer in plan['layers']:
                        layer_reasons=[];node=layer['selected_node']
                        if layer['status'] not in ('resolved','no_match'):
                            layer_reasons.append('layer selection requires runtime conditions')
                        if node is not None:
                            required.update(node[key] for key in ('weight_parameter','time_parameter','vector_parameter') if node.get(key))
                            if layer['family']=='primary' and not node['clock']['clock_executable']:
                                layer_reasons.append('source clock instance flags are not recovered')
                            if layer['family']=='secondary' and node['coordinate'].get('consumer_mode') is None:
                                layer_reasons.append('nonzero pose-space input needs its coordinate consumer mapping')
                        layer.update(execution_requirements=layer_reasons,
                            source_selection_resolved=layer['status'] in ('resolved','no_match'))
                        reasons.extend(layer_reasons)
                    references=[]
                    for key in sorted(required):
                        row=parameters.get(key)
                        references.append(dict(key=key,present=row is not None,status=row.get('status') if row else 'missing',
                            dependencies=row.get('dependencies',[]) if row else []))
                        if row is None:reasons.append('referenced parameter absent: '+key)
                    plan.update(identity)
                    plan.update(status='plan_decoded',structure_resolved=all(l['source_selection_resolved'] for l in plan['layers']),
                        parameter_requirements=references,execution_requirements=sorted(set(reasons)),
                        # The host must supply actual activity instances, transition
                        # weights, input values and a working original compositor.
                        runtime_executable=False,full_dynamic_layers_applied=False)
                    result.append(plan)
                except (ValueError,KeyError,IndexError,FileNotFoundError) as error:
                    result.append(dict(**identity,status='unresolved_plan',reason=str(error),source_choice=choice,
                        structure_resolved=False,runtime_executable=False))
        scope.append(dict(action=name,action_hash=action_hash,status='present',variants=len(action['variants']),choices=choice_count))
    return dict(schema=1,inventory_hash=read(root/'api_inventory.json')['hash'],
        scope=scope,plans=result,layer_table_sha256=sha(assets.table),bank_sha256=sha(assets.bank),
        parameter_program_sha256=read(root/'converted/source_animation_parameters.json')['sha256'],
        requested_action_hashes=list(names),complete_variant_enumeration=True,
        unresolved_plans=sum(p['status']!='plan_decoded' for p in result),
        runtime_installed=False,full_dynamic_layers_applied=False,latest_executable_parity_verified=False)


def export(root,game,charm,powershell):
    root=Path(root);out=root/'converted'
    assets=refresh_routes(root)
    inputs=discover_inputs(root);write(out/'source_animation_inputs.json',inputs)
    random=export_random(root,game,charm,powershell)
    activity=plans(root,assets);write(out/'source_firing_activity_plans.json',activity)
    report=dict(schema=1,inputs='source_animation_inputs.json',random='source_animation_random.json',
        activity_plans='source_firing_activity_plans.json',input_bindings=len(inputs['bindings']),
        random_event_bindings=len(random['bindings']),plan_count=len(activity['plans']),
        unresolved_plans=activity['unresolved_plans'],runtime_installed=False,full_dynamic_layers_applied=False)
    write(out/'source_firing_assets.json',report)
    return report


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--game',required=True)
    p.add_argument('--charm',required=True);p.add_argument('--powershell',required=True)
    a=p.parse_args();print(export(a.root,a.game,a.charm,a.powershell))
