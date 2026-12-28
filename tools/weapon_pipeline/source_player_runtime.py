"""Compile discovered player selectors for the existing MC native-pose scheduler.

Original choices and weights survive. Unknown native input assignments are not
claimed recovered: MC selects an intact compatible branch by source pose boundary
continuity, records every alternative, and uses per-action conditions. No weapon
hash, family fingerprint or clip ID is a conversion rule.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from source_action_library import compile_library
from build_native_runtime import ALIASES
from decode_action_selectors import fnv,select


def choose_branch(action,variants,source_context,score,reference_context,fire_mode=None):
    candidates=[]
    for v in variants:
        if v['status']!='selectable':continue
        conditions=v['runtime_conditions']
        if any(k in source_context and source_context[k]!=value for k,value in conditions.items()):
            raise ValueError('Runtime branch changes fixed source context')
        weight=sum(c['weight'] for c in v['choices'])
        if weight<=0 or any(not np.isfinite(c['weight']) or c['weight']<0 for c in v['choices']):
            raise ValueError('Invalid source candidate weights')
        boundary=sum(score(c['clip'],action)*c['weight'] for c in v['choices'])/weight
        if not np.isfinite(boundary):raise ValueError('Invalid source boundary pose')
        # Combat is a recovered source name; other dimension meanings stay opaque.
        noncombat=int('10' in conditions and conditions['10']!=fnv('combat'))
        changes=sum(k in reference_context and reference_context[k]!=value for k,value in conditions.items())
        # This source condition hashes to fire_auto. Do not select it merely
        # because its pose is closer: it can omit a manual chambering cycle.
        # The trigger mode is the MC adapter input, not a recovered native VM.
        fire_mismatch=0
        if action in ('fire','fire_1') and fire_mode is not None and conditions.get('14') in (fnv(''),fnv('fire_auto')):
            fire_mismatch=int((conditions['14']==fnv('fire_auto')) != (fire_mode=='auto'))
        rank=(fire_mismatch,noncombat,changes,boundary,tuple(sorted(conditions.items())))
        candidates.append((rank,dict(context={**source_context,**conditions},choices=v['choices'],boundary_score=boundary)))
    if not candidates:raise ValueError('No complete source branch for required MC action '+action)
    candidates.sort(key=lambda c:c[0])
    return candidates[0][1],[v for _,v in candidates]


def compile_runtime(selectors,animations,score,sprint,fire_mode=None):
    from source_selector_adapter import adapt_actions
    from player_motion import conditional_choices
    selectors=copy.deepcopy(selectors)
    selectors['actions'],adaptations=adapt_actions(selectors['actions'],
        {int(k):v for k,v in selectors['source_context'].items()},
        {int(k):v for k,v in selectors['token_registry'].items()},conditional_choices)
    _,library,_=compile_library(selectors,animations)
    source={str(k):v for k,v in selectors['source_context'].items()}
    actions={a['action_hash']:a for a in library['actions']}
    registry={int(k):v for k,v in selectors['token_registry'].items()}
    contexts={};proof={};required=set();result=copy.deepcopy(animations);idle_context={}
    from source_action_contract import runtime_aliases,compile_segmented_timing,compile_heat_timing
    contract=dict(evaluations=library['actions'])
    if selectors.get('source_reload_contract'):contract['source_reload_contract']=selectors['source_reload_contract']
    if selectors.get('source_heat_contract'):contract['source_heat_contract']=selectors['source_heat_contract']
    for alias,action in runtime_aliases(contract).items():
        if fnv(action) not in actions:raise ValueError('Missing source action '+action)
        picked,alternatives=choose_branch(action,actions[fnv(action)]['variants'],source,score,idle_context,fire_mode)
        context=picked['context'];contexts[action]={k:v for k,v in context.items() if k not in source}
        if action=='idle':idle_context=context
        original=next(a for a in selectors['actions'] if a['action_hash']==fnv(action))
        selected=select(original,{int(k):v for k,v in context.items()},registry)
        if selected['choices']!=picked['choices']:raise ValueError('Branch enumeration disagrees with source selector')
        choices=picked['choices'];names=['native.'+c['clip'].lower() for c in choices];required.update(names)
        result[alias]=dict(result[names[0]],loop=alias in ('idle','idle_aim'))
        proof[alias]=dict(action=action,context=context,path=selected['path'],candidates=choices,
            alternatives=alternatives,input_policy='MC trigger mode / combat / holding-context continuity / source pose boundary',
            native_input_assignment_recovered=False)
    if fire_mode is not None:proof['shoot']['mc_trigger_mode']=fire_mode
    if sprint not in animations:raise ValueError('Missing composed source sprint layer')
    result['run']=dict(animations[sprint],loop=True);required.add(sprint)
    resource=dict(schema=1,scheduler='native_full_pose_v1',weapon_family_required=False,
        context=source,action_contexts=contexts,
        selectors={k:copy.deepcopy(selectors[k]) for k in ('actions','token_registry')},
        required_clips=sorted(required),motion_overrides={'sprint_loop':sprint},
        mc_transition_seconds=.12,mc_sprint_cycle_distance=2.,original_scheduler_recovered=False,
        native_input_assignment_recovered=False,action_evidence=proof,mc_selector_adaptations=adaptations)
    segmented=compile_segmented_timing(proof,result)
    if segmented:resource['segmented_reload']=segmented
    heat=compile_heat_timing(proof,result)
    if heat:resource['heat_vent']=heat
    if selectors.get('source_reload_contract'):resource['source_reload_contract']=selectors['source_reload_contract']
    return resource,result


def boundary_scorer(root,assembly):
    """Camera-relative source poses in metres/radians; no authored keyframes."""
    from export_animations import transform
    from source_fp_camera import sampling_camera,load_binding
    decoded=_project_path(root/'animation_research/player_decoded');roles=assembly['source_roles']
    binding=load_binding(root);camera_rig={'actor_camera':binding} if binding else {}
    indices=list(roles['weapon_indices'].values())+[h['contact'] for h in roles['hands'].values()]
    def matrices(row):
        camera=np.linalg.inv(sampling_camera(row,camera_rig,roles['camera']))
        return [camera@transform(row[i,:4],row[i,4:7],row[i,7]) for i in indices]
    baseline=matrices(np.load(decoded/f"{assembly['reference']['clip']}.npz")['object_poses'][0])
    cache={}
    def score(tag,action):
        if tag not in cache:
            rows=np.load(decoded/f'{tag}.npz')['object_poses'];errors=[]
            for row in (rows[0],rows[-1]):
                total=0.
                for base,value in zip(baseline,matrices(row)):
                    relative=np.linalg.inv(base)@value
                    angle=np.arccos(np.clip((np.trace(relative[:3,:3])-1)/2,-1,1))
                    total+=float(np.dot(relative[:3,3],relative[:3,3])+angle*angle)
                errors.append(total/len(baseline))
            cache[tag]=errors
        start,end=cache[tag]
        return end if action in ('ready','land_soft') else start if action=='put_away' else (start+end)/2
    return score


def trigger_mode(item):
    """Use the same declared trigger adapter as gameplay packaging."""
    from weapon_capabilities import PRIMARY_TYPES,SPECIAL_PROJECTILE_TYPES,HEAVY_PROJECTILE_TYPES,TRACE_TYPES,BOW_TYPES
    from source_trigger_mode import apply
    entry=(PRIMARY_TYPES | SPECIAL_PROJECTILE_TYPES | HEAVY_PROJECTILE_TYPES | TRACE_TYPES | BOW_TYPES).get(item.get('type'))
    if entry is None:return None
    data={'fire_mode':[entry[1]]};apply(item,data)
    return data['fire_mode'][0]


def build(root,slug):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from source_action_library import build as library_build
    root=_project_path(Path(root));out=_project_path(root/'converted');dest=out/'first_person'
    selectors=read(out/'native'/f'{slug}_player_selectors.json')
    from source_action_contract import qualify_source_reload
    from source_gameplay import inspect as inspect_gameplay
    gameplay=inspect_gameplay(root,read(_project_path(root/'api_inventory.json')))
    selectors=qualify_source_reload(selectors,gameplay)
    write(out/'native'/f'{slug}_player_selectors.json',selectors)
    library_build(root,slug)  # Rechecks owning selector bytes and assembly availability.
    assembly=read(out/'player_assembly_report.json');layer=read(out/'source_player_layers_report.json')
    if 'locomotion_composition' in assembly:
        from source_locomotion_basis import verify as verify_locomotion
        verify_locomotion(root,assembly['locomotion_composition'])
    if not assembly.get('mc_arm_proxies') or not layer.get('sprint_clip'):
        raise ValueError('Player assembly or composed sprint layer incomplete')
    path=dest/'animations'/f'{slug}_native.animation.json';document=read(path)
    from bind_native_audio import motion_clip_paths,restore_player_timeline
    paths=motion_clip_paths(root,document,'player',read(out/'player_motion_discovery.json'))
    document=restore_player_timeline(root,slug,document,paths)
    write(path,document)
    from verify_shared_player_motion import verify
    validation=verify(root)
    resource,animations=compile_runtime(selectors,document['animations'],boundary_scorer(root,assembly),layer['sprint_clip'],trigger_mode(read(_project_path(root/'api_inventory.json'))))
    if resource.get('segmented_reload'):
        from source_action_contract import bind_segmented_rounds
        resource['segmented_reload']=bind_segmented_rounds(resource['segmented_reload'],gameplay)
    resource.update(weapon=slug,source_sha256=selectors['source_sha256'],animation_sha256=sha(path.read_bytes()))
    holding=out/'source_holding_parts.json'
    if holding.exists():resource['mc_holding_parts']=read(holding)['corrections']
    previous_path=dest/'native'/f'{slug}_runtime.json'
    if previous_path.exists():
        from source_progressive_control_runtime import preserve_on_runtime_rebuild
        preserve_on_runtime_rebuild(read(previous_path),resource)
    write(dest/'native'/f'{slug}_runtime.json',resource)
    write(dest/'animations'/f'{slug}.animation.json',dict(format_version='1.8.0',animations=animations))
    write(dest/'native'/f'{slug}_display_fragment.json',dict(animation=f'destiny2_gunpack:{slug}',
        state_machine='destiny2_gunpack:native_source_state_machine',state_machine_param={'native_profile':f'destiny2_gunpack:{slug}'}))
    report=dict(schema=1,weapon=slug,source_clips=len(document['animations']),aliases=len(animations)-len(document['animations']),
        required_clips=len(resource['required_clips']),actions=len(resource['action_contexts']),
        shared_samples_verified=validation['samples'],max_source_delta_error=validation['max_delta_matrix_error'],
        mc_scheduler_ready=True,weapon_family_required=False,original_scheduler_recovered=False,
        native_input_assignment_recovered=False,playable_weapon_ready=False,complete_conversion=False,
        remaining=['ADS/muzzle/display placement and gameplay installation','runtime shot/perspective/environment audio',
            'HUD reticle state bindings and complete perks','in-game acceptance'],
        input_policy='Explicit MC adapter chooses complete source branches by combat and boundary continuity; original opaque token meanings remain unknown')
    assembly['remaining']=['unsupported source action/layer branches','ADS/muzzle placement','in-game visual validation']
    assembly['mc_scheduler_ready']=True;write(out/'player_assembly_report.json',assembly)
    motion=read(out/'player_motion_report.json')
    decoded=read(_project_path(root/'animation_research/player_decoded/decode_report.json'))['clips']
    motion.update(decoded_clips=len(decoded),direct_decoded_clips=sum(not c.get('shared_control_transfer') for c in decoded),
        shared_or_layer_clips=sum(bool(c.get('shared_control_transfer')) for c in decoded),mc_scheduler_ready=True)
    write(out/'player_motion_report.json',motion)
    write(out/'source_player_runtime_report.json',report);print(report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--allow-incomplete',action='store_true')
    a=p.parse_args()
    try:build(a.root,a.weapon)
    except ValueError as exc:
        write(a.root/'converted/source_player_runtime_report.json',dict(status='unsupported',reason=str(exc),mc_scheduler_ready=False,
            playable_weapon_ready=False,complete_conversion=False))
        if not a.allow_incomplete:raise
        print('Source runtime incomplete: '+str(exc))
