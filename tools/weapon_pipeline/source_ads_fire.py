"""Keep the original shot delta in the weapon's original ADS holding frame.

Only the camera-relative ADS contract (identical idle/iron views) needs this
composition. An absolute hip-fire clip must not replace its ADS holding frame.
This is an explicit MC layer adapter, not an authored recoil animation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from export_animations import transform,local_channels,fixed_number,runtime_number


def within_duration(channels, duration):
    """Retain source samples only on the shot's interval, including its endpoint.

    A deployed part's holding clip may last longer than the shot. The runtime
    computes animation length from channel keys, so copying that full timeline
    silently extends the entire firing action. This does not retime the curve.
    """
    if not np.isfinite(duration) or duration < 0:raise ValueError('Invalid shot duration')
    result=copy.deepcopy(channels)
    for kind,values in channels.items():
        if not isinstance(values,dict):continue
        times=sorted(float(k) for k in values)
        if not times or times[0]<0:raise ValueError('Invalid holding channel times')
        if times[-1]<=duration:continue
        rows=np.asarray([values[k] for k in sorted(values,key=float)],float)
        if rows.ndim!=2 or rows.shape[1]!=3 or not np.isfinite(rows).all():
            raise ValueError('Expected numeric source holding vectors')
        end=[float(np.interp(duration,times,rows[:,i])) for i in range(3)]
        clipped={k:copy.deepcopy(v) for k,v in values.items() if float(k)<=duration}
        clipped[f'{duration:.7f}']=end
        result[kind]=clipped
    return result


def preserve_ads_static_parts(animation,holding,parts):
    """Keep source-deployed sights during fire; never freeze moving mechanisms."""
    from source_holding_parts import samples,same_pose
    preserved=[]
    for bone in parts:
        shot=animation['bones'].get(bone);aim=holding.get('bones',{}).get(bone)
        if not shot or not aim or set(shot)!=set(aim):continue
        if any(not np.allclose(samples(v),samples(v)[0],atol=.002,rtol=0) for ch in (shot,aim) for v in ch.values()):continue
        if not np.allclose(samples(shot['position'])[0],samples(aim['position'])[0],atol=.002,rtol=0):continue
        angle=(samples(shot['rotation'])[0]-samples(aim['rotation'])[0]+180)%360-180
        if np.max(np.abs(angle))<1:continue # Quantized source noise is not deployment.
        # A source rotation difference at the same pivot is a deployable part.
        if same_pose({k:samples(v)[0] for k,v in shot.items()},{k:samples(v)[0] for k,v in aim.items()}):continue
        duration=animation.get('animation_length',max((float(t) for ch in animation['bones'].values()
            for v in ch.values() if isinstance(v,dict) for t in v),default=0))
        animation['bones'][bone]=within_duration(aim,duration)
        preserved.append(dict(bone=bone,fire_rotation=samples(shot['rotation'])[0].tolist(),ads_rotation=samples(aim['rotation'])[0].tolist()))
    return preserved


def repair_static_part_timelines(document,runtime):
    """Migrate only parts explicitly recorded by the ADS deployment adapter."""
    changed=[]
    for entry in runtime.get('mc_ads_static_parts',[]):
        name=entry['animation'];animation=document['animations'][name]
        if name not in runtime.get('mc_ads_fire_clips',{}).values():
            raise ValueError('Unowned ADS part correction')
        for part in entry['parts']:
            bone=part['bone'];before=animation['bones'][bone]
            after=within_duration(before,animation['animation_length'])
            if after!=before:
                changed.append(dict(animation=name,bone=bone,duration=animation['animation_length'],
                    previous_end=max(float(t) for v in before.values() if isinstance(v,dict) for t in v)))
                animation['bones'][bone]=after
    return changed


def build(root,slug,directory=None):
    from source_ads_fire_native import build as build_original_ads_fire
    return build_original_ads_fire(root,slug,directory)


def legacy_hip_rebase(root,slug,directory=None):
    """Historical adapter kept for explicit reproduction, never normal export."""
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from source_fp_camera import sampling_camera
    root=_project_path(Path(root));out=_project_path(Path(directory)) if directory else _project_path(root/'converted/first_person')
    mounts=read(out/'native'/f'{slug}_mounts.json')
    if not mounts['source'].get('native_ads_camera'):return None
    path=out/'native'/f'{slug}_runtime.json';runtime=read(path)
    rig=read(out/'rig.json');roles=rig['source_roles']
    skeleton=read(_project_path(root/'converted/native'/f'{slug}_player_rig.json'))['source']
    weapon_root=next(b['index'] for b in rig['source'] if b['parent']==-1)
    gun=roles['weapon_indices'][str(weapon_root)];camera=roles['camera']
    aim=np.asarray(mounts['source']['native_ads_camera']['camera_gun'])
    animation_path=out/'animations'/f'{slug}.animation.json';document=read(animation_path)
    ads_tag=runtime['action_evidence']['idle_aim']['candidates'][0]['clip']
    holding=document['animations']['native.'+ads_tag.lower()]
    parts=[rig['bone_names'][str(b['index'])] for b in rig['source'] if b['parent']!=-1]
    mappings={};proof=[]
    for choice in runtime['action_evidence']['shoot']['candidates']:
        tag=choice['clip'];source_name='native.'+tag.lower();name='mc_ads.'+tag.lower()
        sample_path=_project_path(root/'animation_research/player_decoded'/f'{tag}.npz')
        poses=np.load(sample_path)['object_poses'];first=poses[0]
        matrix=lambda i:transform(first[i,:4],first[i,4:7],first[i,7])
        start=np.linalg.inv(sampling_camera(first,rig,camera))@matrix(gun)
        delta=aim@np.linalg.inv(start)
        adapted=copy.deepcopy(rig)
        adapted['reference_camera_gun']=(np.linalg.inv(delta)@np.asarray(rig['reference_camera_gun'])).tolist()
        channels,error,_=local_channels(poses,skeleton,adapted,camera)
        if error>1e-5:raise ValueError('ADS shot composition roundtrip failed')
        animation=copy.deepcopy(document['animations'][source_name])
        times=np.linspace(0,animation['animation_length'],len(poses))
        animation['bones']={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in value]
                                     for i,value in enumerate(samples)} for kind,samples in kinds.items()}
                            for bone,kinds in channels.items()}
        preserved=preserve_ads_static_parts(animation,holding,parts)
        document['animations'][name]=animation;mappings[source_name]=name
        proof.append(dict(source=source_name,output=name,samples_sha256=sha(sample_path.read_bytes()),
                          holding_delta=delta.tolist(),max_roundtrip_error=error,ads_static_parts=preserved,ads_holding_clip=ads_tag))
    runtime['mc_ads_fire_clips']=mappings
    runtime['mc_ads_static_parts']=[dict(animation=p['output'],holding='native.'+p['ads_holding_clip'].lower(),parts=p['ads_static_parts'])
                                    for p in proof if p['ads_static_parts']]
    runtime['required_clips']=sorted(set(runtime['required_clips'])|set(mappings.values()))
    runtime['mc_ads_fire_evidence']=dict(policy='source ADS hold * inverse(source fire start) * source fire; unchanged source samples and events',
                                       native_layer_program_recovered=False,clips=proof)
    write(animation_path,document);write(path,runtime)
    return runtime['mc_ads_fire_evidence']
