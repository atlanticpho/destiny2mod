"""Stage source-owned random-fire layers whose complete input route is known.

Admission follows each selected action's event, writer and parameter closure.
The RNG and once-per-confirmed-shot dispatch are explicit Minecraft adapters;
native repeat avoidance and the sequence scheduler are not claimed recovered.
"""
import argparse
import shutil
import sys
from pathlib import Path
from source_motion import read,write,sha
from source_activity_layers import ActivityAssets
from source_animation_random import bindings
from source_animation_parameters import dependency_slice


def selected(rows,runtime):
    for row in rows:
        context={str(k):v for k,v in {**runtime['context'],**runtime.get('action_contexts',{}).get(row['action'],{})}.items()}
        if all(context.get(str(k))==v for k,v in row['conditions'].items()):yield row


def runtime_directory(root,slug):
    out=Path(root)/'converted/first_person'
    return out if (out/'native'/f'{slug}_runtime.json').is_file() else Path(root)/'converted'


def validate_owned_random(root,row,report,runtime,program,action_inputs=()):
    """Re-read original event/entity/writer bytes, not a caller's ready flag."""
    original=bindings(root,Path(root)/'source/player_sequences')
    if report!=original:raise ValueError('Random event/writer source changed')
    curves={}
    if action_inputs:
        from source_action_scalar_runtime import validate
        assets=ActivityAssets(root)
        for curve in action_inputs:
            validate(assets,curve)
            key=(curve['action'],curve['clip'],curve['parameter'])
            if key in curves:raise ValueError('Duplicate activity-scoped curve')
            curves[key]=curve
    used=set()
    found=False
    for plan in selected(row['plans'],runtime):
        for layer in plan['progressive_layers']:
            if layer['name_hash']!='E4E61EE3' or layer['status']!='resolved':continue
            found=True;node=layer['selected_node']
            if layer['flags'] or len(node['pool'])!=1 or node['clock']['mode']!=2 or not node['clock']['clock_executable']:
                raise ValueError('Unrecovered random-fire source selection or clock')
            leaves=set()
            for key in (node['weight_parameter'],node['clock']['parameter']):
                if key is None:continue
                dep=dependency_slice(program,key)
                if dep['unsupported']:raise ValueError('Unsupported random-fire parameter operation')
                for parameter in dep['parameters']:
                    p=program['parameters'][parameter]
                    if p['namespace']!=1:
                        key=(plan['action'],plan['base_clip'],parameter)
                        curve=curves.get(key)
                        if p['namespace']!=0 or p['status']!='action_input' or curve is None or p.get('input_hash')!=curve['input_hash']:
                            raise ValueError('Random-fire action input is not connected: '+parameter)
                        used.add(key);continue
                    if p['status']=='property_input':
                        if p['property_hash'] not in ('43A361CE','779901A3','FB2E53BC','0B440DA9'):
                            raise ValueError('Unbound random-fire property: '+parameter)
                        leaves.add(p['property_hash'])
                    elif p['status']!='expression' or p.get('expression_status')!='decoded':
                        raise ValueError('Unbound random-fire input: '+parameter)
                    if 'interpolation' in p and not p['interpolation'].get('execution_recovered'):
                        raise ValueError('Unrecovered random-fire interpolation')
            if '0B440DA9' not in leaves:raise ValueError('Random-fire layer does not consume the authored event channel')
            events=[e for e in report['bindings'] if e['clip']==plan['base_clip'] and e['sequence']['channel']=='0B440DA9']
            if len(events)!=1 or events[0]['frame']!=0:
                raise ValueError('Selected random-fire base lacks one owned frame-zero channel event: '+plan['base_clip'])
            if events[0]['sequence']['mc_adapter']!='authored_weighted_channel_choice':
                raise ValueError('Unbound random group adapter')
    if not found:raise ValueError('No selected original random-fire layer')
    if used!=set(curves):raise ValueError('Unconsumed activity-scoped source curve')


def candidate(root,slug,baseline,runtime,oracle=None,action_cache=None):
    """Return a source-checked optional extension; absence is not invented input."""
    root=Path(root);assets=ActivityAssets(root);probe={**baseline,'plans':[]}
    for p in selected(baseline['plans'],runtime):
        source=assets.plan(p['action'],p['bank_row'],p['conditions'])
        probe['plans'].append({**p,'progressive_layers':[l for l in source['layers'] if l['name_hash']=='E4E61EE3']})
    try:
        report=bindings(root,root/'source/player_sequences')
        program=read(root/'converted/source_animation_parameters.json');curves={}
        for plan in probe['plans']:
            for layer in plan['progressive_layers']:
                if layer['status']!='resolved':continue
                node=layer['selected_node']
                for parameter in (node['weight_parameter'],node['clock']['parameter']):
                    if parameter is None:continue
                    for key in dependency_slice(program,parameter)['parameters']:
                        p=program['parameters'][key]
                        if p['namespace']!=0 or p['status']!='action_input':continue
                        from source_action_scalar_runtime import export as export_action
                        identity=(plan['action'],plan['base_clip'],key)
                        if identity not in curves:
                            # CLI callers provide the oracle module directory;
                            # the scalar helper consumes a decoder/oracle object.
                            decoder=oracle
                            if isinstance(oracle,(str,Path)):
                                sys.path.insert(0,str(oracle));decoder=None
                            curve=export_action(assets,plan['base_clip'],key,p['input_hash'],decoder,action_cache)
                            curves[identity]={**curve,'action':plan['action']}
        validate_owned_random(root,probe,report,runtime,program,list(curves.values()))
    except (ValueError,FileNotFoundError) as exc:
        return None,dict(weapon=slug,status='not_admitted',reason=str(exc))
    admission=dict(weapon=slug,status='owned_random_inputs_closed',
        native_rng_verified=False,native_sequence_scheduler_verified=False)
    if curves:admission['action_inputs']=list(curves.values())
    return report,admission


def stage(inventory,oracle,resources,destination,cache=None,require_action_inputs=False):
    from source_progressive_controls import export
    from source_progressive_control_runtime import copy_shared_curves,compile_one
    inventory=inventory if isinstance(inventory,dict) else read(inventory)
    destination=Path(destination);source_rows=[];reports=[];random_by_weapon={};curves_by_weapon={};action_cache={}
    for item in inventory['weapons']:
        root=Path(item['root']);slug=item['weapon']
        runtime=read(runtime_directory(root,slug)/'native'/f'{slug}_runtime.json')
        baseline=read(Path(cache)/'weapons'/f'{slug}.json') if cache else None
        if baseline is None:raise ValueError('A freshly decoded baseline route report is required')
        report,admission=candidate(root,slug,baseline,runtime,oracle,action_cache)
        if report is None:reports.append(admission);continue
        if require_action_inputs and not admission.get('action_inputs'):
            reports.append(dict(weapon=slug,status='already_covered_state_input_route'));continue
        source_rows.append(dict(weapon=slug,root=str(root)));random_by_weapon[slug]=report
        curves_by_weapon[slug]=admission.get('action_inputs',[])
    if cache:
        shutil.copytree(Path(cache)/'clips',destination/'controls/clips',dirs_exist_ok=True)
    streams=export(dict(weapons=source_rows),oracle,destination/'controls',
                   layer_hashes=('8DAF79C2','E4E61EE3'))
    local_resources=destination/'resources'
    source_data=Path(resources)/'assets/destiny2_gunpack/data/guns'
    for item in source_rows:
        slug=item['weapon'];target=local_resources/'assets/destiny2_gunpack/data/guns'/f'{slug}_data.json'
        target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source_data/target.name,target)
    shared=copy_shared_curves(streams,local_resources)
    for row in streams['weapons']:
        slug=row['weapon'];bundle=compile_one(row,local_resources,random_report=random_by_weapon[slug],action_inputs=curves_by_weapon[slug])
        path=destination/'bundles'/f'{slug}.json';write(path,bundle)
        reports.append(dict(weapon=slug,status='staged_random_fire',path=str(path),sha256=sha(path.read_bytes()),
            random_routes=sum(l['name_hash']=='E4E61EE3' and l['status']=='resolved'
                for p in selected(row['plans'],read(runtime_directory(row['root'],slug)/'native'/f'{slug}_runtime.json'))
                for l in p['progressive_layers']),runtime_enabled=False))
    report=dict(schema=1,weapons=reports,admitted=len(source_rows),runtime_enabled=False,
                native_rng_verified=False,native_sequence_scheduler_verified=False,shared_resources=shared)
    write(destination/'report.json',report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for arg in ('inventory','oracle','resources','output','cache'):p.add_argument('--'+arg,type=Path,required=True)
    p.add_argument('--require-action-inputs',action='store_true')
    a=p.parse_args();r=stage(a.inventory,a.oracle,a.resources,a.output,a.cache,a.require_action_inputs)
    print(dict(admitted=r['admitted'],runtime_enabled=r['runtime_enabled']))
