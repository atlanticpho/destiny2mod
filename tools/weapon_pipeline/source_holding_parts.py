"""Equip static weapon parts from agreeing owned combat boundary poses.

Guardian holding clips can contain constant internals from a different weapon.
Keep their body/hand motion, but use the current weapon's equipped part pose.
This is an explicit MC layer composition, not a change to decoded source data.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import numpy as np
from decode_action_selectors import fnv

HOLDING = ('idle', 'iron_sight_idle', 'ready', 'put_away', 'sprint_enter', 'sprint_exit', 'sprint_loop')


def tags_for(selectors, action):
    if selectors.get('actions') and 'source_context' in selectors and 'token_registry' in selectors:
        from player_motion import conditional_choices
        actions=[row for row in selectors['actions'] if row['action_hash']==fnv(action)]
        if len(actions)>1:raise ValueError('Duplicate owned holding action')
        if not actions:return set()
        variants=conditional_choices(actions[0],{int(k):v for k,v in selectors['source_context'].items()},
                                     {int(k):v for k,v in selectors['token_registry'].items()})
        if any(v.get('choices') is None for v in variants):return set()
        return {c['clip'] for v in variants for c in v['choices']}
    return {c['clip'] for e in selectors['evaluations'] if e['action_hash'] == fnv(action)
            for v in e['variants'] for c in (v.get('choices') or [])}


def samples(channel):
    if isinstance(channel, dict):
        return np.asarray([channel[k] for k in sorted(channel, key=float)], float)
    return np.asarray([channel], float)


def same_pose(a,b):
    return all(np.allclose((a[k]-b[k]+180)%360-180 if k=='rotation' else a[k]-b[k],0,atol=.002,rtol=0) for k in a)


def equipped_pose(entries):
    target={k:samples(entries[0][k])[0] for k in entries[0]}
    if all(same_pose({k:samples(e[k])[0] for k in target},target) for e in entries):return target,'combat_entry_consensus'
    # Some fire clips start with the bolt already recoiled. Their first frame
    # cannot define the equipped rest. Accept only a stable, unanimous terminal
    # pose from BOTH owned fire and reload actions; never invent an offset.
    target={k:samples(entries[0][k])[-1] for k in entries[0]}
    for e in entries:
        if not same_pose({k:samples(e[k])[-1] for k in target},target):return None,None
        if not same_pose({k:samples(e[k])[-min(2,len(samples(e[k])))] for k in target},target):return None,None
    return target,'combat_stable_terminal_consensus'


def protect_ads_fixed_axes(holding, combat_target, firing):
    """Keep an authored ADS part basis shared by its own ADS shot.

    Only a translational axis that stays fixed throughout EVERY selected ADS
    clip can override the ordinary fire/reload rest consensus. Rotation and
    scale must also remain equal to the holding pose, so mixing coordinates
    from a turning mechanism is never permitted. Dynamic travel axes retain
    the existing combat terminal consensus; no new offsets are authored.
    """
    target={k:np.array(v,dtype=float,copy=True) for k,v in combat_target.items()}
    if not firing or set(holding)!={'position','rotation','scale'}:return target,[]
    if any(not np.allclose(samples(v),samples(v)[0],atol=.002,rtol=0) for v in holding.values()):return target,[]
    source={k:samples(v)[0] for k,v in holding.items()}
    if not np.allclose((target['rotation']-source['rotation']+180)%360-180,0,atol=.002,rtol=0):return target,[]
    if not np.allclose(target['scale'],source['scale'],atol=.002,rtol=0):return target,[]
    for shot in firing:
        if not shot or set(shot)!=set(source):return target,[]
        if not np.isfinite(np.concatenate([samples(v).ravel() for v in shot.values()])).all():
            raise ValueError('Nonfinite source ADS part samples')
        if not np.allclose((samples(shot['rotation'])-source['rotation']+180)%360-180,0,atol=.002,rtol=0):return target,[]
        if not np.allclose(samples(shot['scale']),source['scale'],atol=.002,rtol=0):return target,[]
    protected=[]
    for axis in range(3):
        if abs(source['position'][axis]-target['position'][axis])<=.002:continue
        if all(np.allclose(samples(shot['position'])[:,axis],source['position'][axis],atol=.002,rtol=0) for shot in firing):
            target['position'][axis]=source['position'][axis]
            protected.append(axis)
    return target,protected


def load_ads_source_animations(root,rig):
    """Read only the owned, SHA-guarded compositor samples for ADS fire."""
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from pathlib import Path
    from source_motion import read,sha
    from source_ads_fire_native import selection,validate_pose_owner
    from export_animations import local_channels,fixed_number
    from assemble_source_player import resolve_roles
    root=_project_path(Path(root));path=_project_path(root/'animation_research/ads_fire_decoded/report.json')
    if not path.exists():return {}
    report=read(path);validate_pose_owner(root,report)
    if selection(root)!=report['selection']:raise ValueError('ADS holding evidence has stale source selection')
    if report['selection']['status']=='absent':return {}
    roles=resolve_roles(report['skeleton'],rig['source']);result={}
    for row in report['clips']:
        tag=row['tag'];samples_path=path.parent/(tag+'.npz')
        if sha(samples_path.read_bytes())!=row['samples_sha256']:raise ValueError('ADS holding evidence has changed samples')
        if sha((_project_path(root/'source/player_motion/raw'/(tag+'.bin'))).read_bytes())!=row['provenance']['source_sha256']:
            raise ValueError('ADS holding evidence has changed source clip')
        channels,error,_=local_channels(np.load(samples_path)['object_poses'],report['skeleton'],rig,roles['camera'])
        if error>1e-5:raise ValueError('ADS holding evidence pose roundtrip failed')
        result['native.'+tag.lower()]=dict(bones={bone:{kind:{str(i):[float(fixed_number(v)) for v in values]
                                            for i,values in enumerate(samples)} for kind,samples in kinds.items()}
                                              for bone,kinds in channels.items()})
    return result


def compose(animations, selectors, rig, source_ads_animations=None):
    """Require both combat roles and unanimous entry or stable terminal samples.

    A part with motion in a holding clip is never replaced. Rotation-only
    differences can open a folding sight in ADS and are preserved. Fire/reload
    clips, weapon root, camera and arms are never modified.
    """
    result = copy.deepcopy(animations)
    fire = tags_for(selectors, 'fire')
    reload = tags_for(selectors, 'reload_full') | tags_for(selectors, 'reload_empty')
    combat = fire | reload
    if not fire or not reload or any('native.' + t.lower() not in animations for t in combat):
        return result, []
    holding = set().union(*(tags_for(selectors, a) for a in HOLDING)) - combat
    ads_holding=tags_for(selectors,'iron_sight_idle')
    ads_fire=tags_for(selectors,'iron_sight_fire')
    ads_available={**animations,**(source_ads_animations or {})}
    complete_ads=bool(ads_fire) and all('native.'+t.lower() in ads_available for t in ads_fire)
    parts = [rig['bone_names'][str(b['index'])] for b in rig['source'] if b['parent'] != -1]
    proof = []
    for bone in parts:
        entries = [animations['native.' + t.lower()]['bones'].get(bone) for t in sorted(combat)]
        if any(e is None or set(e) != {'position', 'rotation', 'scale'} for e in entries):
            continue
        target,basis = equipped_pose(entries)
        if target is None:continue
        for tag in sorted(holding):
            name = 'native.' + tag.lower()
            channels = result.get(name, {}).get('bones', {}).get(bone)
            if not channels or set(channels) != set(target):
                continue
            if any(not np.allclose(samples(v), samples(v)[0], atol=.002, rtol=0) for v in channels.values()):
                continue
            corrected=target;protected=[]
            if tag in ads_holding and complete_ads:
                shots=[ads_available['native.'+t.lower()]['bones'].get(bone) for t in sorted(ads_fire)]
                corrected,protected=protect_ads_fixed_axes(channels,target,shots)
            if np.allclose(samples(channels['position'])[0], corrected['position'], atol=.002, rtol=0):
                continue
            result[name]['bones'][bone] = {k: {'0.0000000': v.tolist()} for k,v in corrected.items()}
            proof.append(dict(clip=tag, bone=bone, entry_sources=sorted(combat),equipped_basis=basis,
                              before={k:samples(v)[0].tolist() for k,v in channels.items()},
                              after={k:v.tolist() for k,v in corrected.items()},
                              **(dict(ordinary_combat_after={k:v.tolist() for k,v in target.items()},
                                      ads_preserved_translation_axes=protected,ads_entry_sources=sorted(ads_fire),
                                      ads_basis_policy='owned ADS firing constant axes agree with original ADS holding') if protected else {})))
    return result, proof


def reconcile_existing_ads_holding(document,runtime,rig):
    """Undo only conflicting axes of previously recorded MC holding corrections.

    Intended after source_ads_fire_native.build has verified and inserted the
    owned source shots. Source fire/reload and all root/hand channels are left
    byte-for-byte unchanged. Returns modified source holding clips and aliases.
    """
    dispatch=runtime.get('source_ads_fire_dispatch',{})
    if dispatch.get('status')!='resolved' or not dispatch.get('original_ads_action_dispatch_recovered'):return []
    tags=[r['tag'] for r in dispatch.get('clips',[])]
    animations=document['animations']
    if not tags or any('native.'+t.lower() not in animations for t in tags):return []
    idle_tags={c['clip'] for c in runtime.get('action_evidence',{}).get('idle_aim',{}).get('candidates',[])}
    parts={rig['bone_names'][str(b['index'])] for b in rig['source'] if b['parent']!=-1}
    changes=[]
    for entry in runtime.get('mc_holding_parts',[]):
        if entry['clip'] not in idle_tags or entry['bone'] not in parts:continue
        name='native.'+entry['clip'].lower();bone=entry['bone']
        if name not in animations or bone not in animations[name]['bones']:raise ValueError('Missing recorded ADS holding part')
        original={k:{'0':v} for k,v in entry['before'].items()}
        target={k:np.asarray(v,float) for k,v in entry.get('ordinary_combat_after',entry['after']).items()}
        shots=[animations['native.'+t.lower()]['bones'].get(bone) for t in tags]
        corrected,protected=protect_ads_fixed_axes(original,target,shots)
        if not protected:continue
        current=animations[name]['bones'][bone]
        recorded={k:np.asarray(v,float) for k,v in entry['after'].items()}
        if any(not np.allclose(samples(v),samples(v)[0],atol=.002,rtol=0) for v in current.values()) or not same_pose({k:samples(v)[0] for k,v in current.items()},recorded):
            raise ValueError('ADS holding part changed outside its recorded correction')
        if same_pose(recorded,corrected):continue
        names=[name]
        for alias,evidence in runtime.get('action_evidence',{}).items():
            if alias in animations and evidence.get('candidates') and evidence['candidates'][0]['clip']==entry['clip']:
                names.append(alias)
        for affected in names:
            if bone not in animations[affected]['bones']:raise ValueError('Missing ADS holding alias part')
            channel=animations[affected]['bones'][bone]['position']
            replacement=copy.deepcopy(channel)
            if isinstance(replacement,dict):
                for value in replacement.values():
                    for axis in protected:value[axis]=float(corrected['position'][axis])
            else:
                for axis in protected:replacement[axis]=float(corrected['position'][axis])
            animations[affected]['bones'][bone]['position']=replacement
        before=copy.deepcopy(entry['after'])
        entry.update(after={k:v.tolist() for k,v in corrected.items()},
                     ordinary_combat_after={k:v.tolist() for k,v in target.items()},
                     ads_preserved_translation_axes=protected,ads_entry_sources=tags,
                     ads_basis_policy='owned ADS firing constant axes agree with original ADS holding')
        changes.append(dict(clip=entry['clip'],bone=bone,animations=names,before=before,after=entry['after'],
                            protected_translation_axes=protected,source_ads_clips=tags))
    if changes:
        runtime['source_ads_holding_basis']=dict(schema=1,policy='preserve source ADS fixed part axes; retain ordinary combat consensus on moving axes',
                                               changes=changes,fire_and_reload_unchanged=True,source_motion_retimed=False)
    return changes
