"""Rebase existing exports onto the verified actor camera without rebuilding art.

Only weapon-root and MC arm channels depend on the sampling camera. Preserve
part animation, sounds, event times, layer choices, textures and BB sources.
Stage the entire batch before applying, with byte backups and drift checks.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy
from pathlib import Path
from managed_research import bounded_research,snapshot_copy
from source_export_guards import require_current_pose_decoder
import numpy as np
from source_motion import read,write,sha
from source_fp_camera import resolve,local_camera
from export_animations import transform,local_channels,fixed_number,runtime_number,continuous_euler,RUNTIME_BASIS
from source_mounts import source_ads_camera,mounts_from_source
from source_camera import build as camera_build,apply as camera_apply


def channel_samples(channel):
    return np.asarray([channel[k] for k in sorted(channel,key=float)] if isinstance(channel,dict) else [channel],float)


def merge_camera_tracks(cached,changed,controlled,previous=None,include_ads=True):
    result=copy.deepcopy(cached)
    for name,animation in result['animations'].items():
        if name not in changed:raise ValueError('Unmapped cached clip '+name)
        for bone in controlled:
            for kind,old_values in animation['bones'][bone].items():
                values=channel_samples(changed[name]['bones'][bone][kind])
                if len(old_values)!=len(values):raise ValueError('Cached camera sample count changed '+name)
                if previous is not None and not np.allclose(channel_samples(old_values),
                    channel_samples(previous[name]['bones'][bone][kind]),atol=.00001,rtol=0):
                    raise ValueError('Cached root/arm differs from checked source '+name+'/'+bone+'/'+kind)
                animation['bones'][bone][kind]={k:v.tolist() for k,v in zip(sorted(old_values,key=float),values)}
    if include_ads:
        for name,a in changed.items():
            if name not in result['animations']:
                if not name.startswith('mc_ads.'):raise ValueError('Cached source animation is missing '+name)
                result['animations'][name]=copy.deepcopy(a)
    return result


def rebase_animation(animation,poses,bones,old,new):
    """Re-export only root/arm channels; first prove their existing source basis."""
    root=next(b for b in old['source'] if b['parent']==-1)
    old=copy.deepcopy(old);new=copy.deepcopy(new)
    old['source']=[root];new['source']=[root]
    previous,_,_=local_channels(poses,bones,old,old['source_roles']['camera'])
    updated,error,_=local_channels(poses,bones,new,new['source_roles']['camera'])
    result=copy.deepcopy(animation);maximum=0.
    for bone,kinds in updated.items():
        for kind,values in kinds.items():
            current=animation['bones'][bone][kind];prior=channel_samples(current)
            expected=np.asarray([[float(fixed_number(x)) for x in row] for row in previous[bone][kind]])
            precise=np.asarray([[runtime_number(x) for x in row] for row in previous[bone][kind]])
            if prior.shape!=expected.shape or not (
                np.allclose(prior,expected,atol=.00001,rtol=0)
                or np.allclose(prior,precise,atol=1e-7,rtol=0)):
                raise ValueError('Existing root/arm track differs from decoded source: '+bone+'/'+kind)
            maximum=max(maximum,float(np.max(np.abs(values-previous[bone][kind]))))
            # Preserve original timeline keys, including source audio duration rebasing.
            keys=sorted(current,key=float)
            result['bones'][bone][kind]={k:[runtime_number(x) for x in row] for k,row in zip(keys,values)}
    return result,dict(roundtrip_error=error,max_channel_change=maximum)


@bounded_research('actor-camera',per_slug=False,admission=require_current_pose_decoder)
def refresh(resources,index,output,binding,apply=False,weapons=None):
    local=local_camera(binding);assets=_project_path(Path(resources))/'assets/destiny2_gunpack';output=_project_path(Path(output))
    if (output/'backups.json').exists():raise ValueError('Use a fresh output directory')
    changes={};rows=[];deferred=[]
    def queue(path,value):
        changes[_project_path(Path(path))]=(sha(path.read_bytes()) if path.exists() else None,value)
    for entry in read(index):
        slug=entry['weapon']
        if weapons and slug not in weapons:continue
        if not entry.get('root'):
            deferred.append(dict(weapon=slug,reason='legacy export has no source root'));continue
        root=_project_path(Path(entry['root']));out=_project_path(root/'converted/first_person');decoded=_project_path(root/'animation_research/player_decoded')
        if not (decoded/'decode_report.json').exists():
            deferred.append(dict(weapon=slug,reason='source samples not in this root'));continue
        old=read(out/'rig.json')
        if old.get('actor_camera'):
            deferred.append(dict(weapon=slug,reason='already uses actor camera'));continue
        new=copy.deepcopy(old);new['actor_camera']=binding
        records={c['tag']:c for c in read(decoded/'decode_report.json')['clips']}
        composed_path=_project_path(root/'animation_research/player_composed/composition_report.json')
        composed={c['clip']:c for c in read(composed_path)['clips']} if composed_path.exists() else {}
        def samples(tag,allow_composed=True):
            path=decoded/f'{tag}.npz';digest=records[tag]['sample_sha256']
            if allow_composed and tag in composed:
                path=composed_path.parent/f'{tag}.npz';digest=composed[tag]['composed_sample_sha256']
            if sha(path.read_bytes())!=digest:raise ValueError('Changed source samples '+str(path))
            return np.load(path)['object_poses']
        player=read(_project_path(root/'converted/native'/f'{slug}_player_rig.json'))['source']
        ref=samples(old['reference_clip'],False)[old.get('reference_frame',0)]
        root_index=next(b['index'] for b in old['source'] if b['parent']==-1)
        gun_index=old['source_roles']['weapon_indices'][str(root_index)]
        a=ref[gun_index];gun=transform(a[:4],a[4:7],a[7])
        new['reference_camera_gun']=(np.linalg.inv(local)@gun).tolist()
        new['source_roles']['camera_policy']='actor fp_camera selected-row local (D5D4F6), not animated b_utility'
        stage=output/'staged'/slug;write(stage/'rig.json',new)
        rp=_project_path(Path('native'))/f'{slug}_runtime.json';runtime=read(assets/rp);write(stage/rp,runtime)
        mp=_project_path(Path('native'))/f'{slug}_mounts.json';mounts=read(assets/mp);old_aim=np.asarray(mounts['source']['native_ads_camera']['camera_gun'])
        mounts['source']['native_ads_camera']=source_ads_camera(root,stage,slug,new)
        new_aim=np.asarray(mounts['source']['native_ads_camera']['camera_gun'])
        ap=_project_path(Path('animations'))/f'{slug}.animation.json';document=read(assets/ap);previous=copy.deepcopy(document['animations']);changed={};proof=[]
        for name,animation in document['animations'].items():
            if not name.startswith(('native.','mc_ads.')):continue
            tag=name.split('.')[1].upper();pose=samples(tag,not name.startswith('mc_ads.'))
            old_rig,new_rig=old,new
            if name.startswith('mc_ads.'):
                first=pose[0];g=first[gun_index];g=transform(g[:4],g[4:7],g[7]);c=first[old['source_roles']['camera']]
                utility=transform(c[:4],c[4:7],c[7])
                old_delta=old_aim@np.linalg.inv(np.linalg.inv(utility)@g)
                new_delta=new_aim@np.linalg.inv(np.linalg.inv(local)@g)
                old_rig=copy.deepcopy(old);new_rig=copy.deepcopy(new)
                old_rig['reference_camera_gun']=(np.linalg.inv(old_delta)@np.asarray(old['reference_camera_gun'])).tolist()
                new_rig['reference_camera_gun']=(np.linalg.inv(new_delta)@np.asarray(new['reference_camera_gun'])).tolist()
                for evidence in runtime.get('mc_ads_fire_evidence',{}).get('clips',[]):
                    if evidence['output']==name:evidence['holding_delta']=new_delta.tolist()
            updated,evidence=rebase_animation(animation,pose,player,old_rig,new_rig)
            changed[name]=updated;proof.append(dict(clip=name,**evidence))
        aliases={name:'native.'+data['candidates'][0]['clip'].lower() for name,data in runtime['action_evidence'].items()}
        aliases['run']=runtime['motion_overrides']['sprint_loop']
        for name,animation in document['animations'].items():
            if name in changed:continue
            source=aliases.get(name)
            if not source or source not in changed:raise ValueError('Unknown animation basis '+slug+'/'+name)
            updated=copy.deepcopy(animation)
            for bone in (old['bone_names'][str(root_index)],*old['hands']):
                if animation['bones'][bone]!=document['animations'][source]['bones'][bone]:raise ValueError('Alias pose differs '+name)
                updated['bones'][bone]=changed[source]['bones'][bone]
            changed[name]=updated
        document['animations']=changed
        gp=_project_path(Path('geo_models/gun'))/f'{slug}_geo.json';geo=read(assets/gp)
        view=np.linalg.inv(gun)@local;units=new['units_per_metre']
        idle=dict(pivot=(np.array([view[1,3],view[2,3],-view[0,3]])*units).tolist(),
            rotation=continuous_euler([RUNTIME_BASIS@view[:3,:3]@RUNTIME_BASIS.T])[0].tolist())
        values,projectile=mounts_from_source(geo,new,mounts['source'])
        view_updates={'idle_view':idle,'camera':idle,'iron_view':values['iron_view']}
        for bone in geo['minecraft:geometry'][0]['bones']:
            if bone['name'] in view_updates:bone.update(view_updates[bone['name']])
        mounts['mounts']['iron_view']=values['iron_view'];mounts['projectile_muzzle']=projectile
        write(stage/gp,geo);write(stage/mp,mounts)
        camera=camera_build(root,slug,stage)
        if camera.get('scope_marker_audit',{}).get('status')=='unresolved':
            raise ValueError('Unresolved camera after rebase '+slug+': '+str(camera['scope_marker_audit']))
        camera['sampling_camera']=dict(kind='actor_fp_camera_local',source_component=binding['component'],dynamic_row_selection_executed=False)
        cp=_project_path(Path('native'))/f'{slug}_camera.json';dp=_project_path(Path('display/guns'))/f'{slug}_display.json'
        runtime['camera_basis']=camera['sampling_camera'];write(stage/ap,document)
        for rel,value in ((ap,document),(gp,geo),(mp,mounts),(cp,camera),(dp,camera_apply(read(assets/dp),camera)),(rp,runtime)):
            queue(assets/rel,value)
            if (out/rel).exists():
                cached=value
                if rel==gp:
                    cached=read(out/rel)
                    for bone in cached['minecraft:geometry'][0]['bones']:
                        if bone['name'] in view_updates:bone.update(view_updates[bone['name']])
                elif rel==ap:
                    cached=merge_camera_tracks(read(out/rel),changed,(old['bone_names'][str(root_index)],*old['hands']),previous)
                queue(out/rel,cached)
        native=out/'animations'/f'{slug}_native.animation.json'
        if native.exists():
            cached=merge_camera_tracks(read(native),changed,(old['bone_names'][str(root_index)],*old['hands']),previous,False)
            queue(native,cached)
            staged_native=stage/'animations'/native.name;write(staged_native,cached)
            runtime['animation_sha256']=sha(staged_native.read_bytes())
        assembly_path=_project_path(root/'converted/player_assembly_report.json')
        if assembly_path.exists():
            assembly=read(assembly_path);assembly['source_roles']=new['source_roles']
            assembly['actor_camera']=dict(component=binding['component'],local_read_verified=True,dynamic_row_selection_executed=False)
            queue(assembly_path,assembly)
        queue(out/'rig.json',new);queue(_project_path(root/'source/player_motion/actor_camera_binding.json'),binding)
        for path in (assets/'data/guns'/f'{slug}_data.json',_project_path(Path(resources))/'data/destiny2_gunpack/data/guns'/f'{slug}_data.json',out/'data/guns'/f'{slug}_data.json'):
            if path.exists():
                value=read(path);value['projectile_muzzle']=projectile;queue(path,value)
        rows.append(dict(weapon=slug,clips=proof,root=str(root)))
        print(slug,len(proof),'staged',flush=True)
    report=dict(weapons=rows,deferred=deferred,files=len(changes),applied=False,bb_modified=False,
        local_camera_read_verified=True,dynamic_provider_selection_executed=False,visual_parity_verified=False)
    write(output/'report.json',report)
    if apply:
        backups=[]
        for i,(path,(digest,value)) in enumerate(changes.items()):
            if (sha(path.read_bytes()) if path.exists() else None)!=digest:raise ValueError('Changed during staging '+str(path))
            backup=output/'before'/f'{i:04d}.json'
            if digest is not None:
                backup.parent.mkdir(parents=True,exist_ok=True);snapshot_copy(path,backup)
            backups.append(dict(path=str(path),backup=str(backup),sha256=digest))
        write(output/'backups.json',backups)
        for path,(_,value) in changes.items():write(path,value)
        report['applied']=True;write(output/'report.json',report)
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('resources','index','output','search','owners','components'):p.add_argument('--'+key,type=Path,required=True)
    p.add_argument('--weapons',help='Comma separated slugs for a staged/client trial');p.add_argument('--apply',action='store_true')
    a=p.parse_args();binding=resolve(a.search,a.owners,a.components)
    r=refresh(a.resources,a.index,a.output,binding,a.apply,set(a.weapons.split(',')) if a.weapons else None)
    print(dict(weapons=len(r['weapons']),deferred=len(r['deferred']),files=r['files'],applied=r['applied']))
