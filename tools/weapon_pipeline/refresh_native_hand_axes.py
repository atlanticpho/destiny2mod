"""Refresh rigid Minecraft arm orientation from owned forearm/contact samples.

Keep the original animated contact, every non-hand channel and all action/audio
timing. Input animations must first match their recorded source pose mapping.
"""
import argparse,copy,json
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read,write,sha
from export_animations import local_channels,runtime_number,transform,RUNTIME_BASIS,JSON_REFLECTION
from source_fp_camera import sampling_camera
from hand_mounts import hand_binding


def unchanged(document):
    result=copy.deepcopy(document)
    for a in result['animations'].values():
        for name in ('lefthand','righthand'):
            if name in a.get('bones',{}):a['bones'][name].pop('rotation',None)
    return result


def values(track,kind):
    return np.asarray([track[kind][k] for k in sorted(track[kind],key=float)],float)


def angular(a,b):
    return np.degrees((Rotation.from_euler('xyz',a,degrees=True).inv()*Rotation.from_euler('xyz',b,degrees=True)).magnitude())


def refresh(root,slug,resources,output,apply=False):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root,resources,output=Path(root),Path(resources),Path(output)/slug
    asset=resources/'assets/destiny2_gunpack';rigpath=root/'converted/first_person/rig.json'
    rig=read(rigpath);oldrig=copy.deepcopy(rig)
    skeleton=read(root/'converted/native'/f'{slug}_player_rig.json')['source']
    reference=np.load(root/'animation_research/player_decoded'/f"{rig['reference_clip']}.npz")['object_poses'][rig['reference_frame']]
    indices=rig['source_roles']['weapon_indices'];root_index=next(b['index'] for b in rig['source'] if b['parent']==-1)
    source_index=int(indices[str(root_index)])
    gun=transform(reference[source_index,:4],reference[source_index,4:7],reference[source_index,7])
    for name,h in oldrig['hands'].items():
        if h.get('source_contact_bind_local') is not None:raise ValueError('Use the separately owned bind-contact workflow for independent source locators')
        rig['hands'][name]=hand_binding(reference,gun,'left' if name=='lefthand' else 'right',h['source_bone'],h['source_elbow'],h['source_contact_bone'],source_arm_axis=True)
        for field in ('source_bone','source_elbow','source_contact_bone','rest_pivot_pixels','wrist_point_pixels'):
            if rig['hands'][name][field]!=h[field]:raise ValueError('Original arm endpoint contract changed')
    native=read(asset/'animations'/f'{slug}_native.animation.json')['animations']
    sources={};checks=[];fixtures=[]
    for name,a in native.items():
        if not name.startswith('native.'):raise ValueError('Expected a recorded source clip name')
        tag=name[7:].upper();candidates=[]
        for folder in ('player_composed','ads_fire_runtime_decoded','ads_fire_decoded','player_decoded'):
            p=root/'animation_research'/folder/f'{tag}.npz'
            if not p.exists():continue
            poses=np.load(p)['object_poses']
            if len(poses)!=len(a['bones']['lefthand']['rotation']):continue
            old,error,_=local_channels(poses,skeleton,oldrig,rig['source_roles']['camera'])
            gap=0.
            for hand in rig['hands']:
                for kind in ('position','scale'):
                    gap=max(gap,float(np.abs(values(a['bones'][hand],kind)-old[hand][kind]).max()))
                gap=max(gap,float(angular(values(a['bones'][hand],'rotation'),old[hand]['rotation']).max()))
            if gap<.016:candidates.append((p,poses,gap))
        if not candidates:raise ValueError('Existing hand channels do not match a recorded source pose: '+name)
        p,poses,gap=candidates[0]
        new,error,_=local_channels(poses,skeleton,rig,rig['source_roles']['camera'])
        if error>1e-5:raise ValueError('Weapon mapping roundtrip changed')
        sources[name]=dict(channels=new,poses=poses,source=p)
        axis={};terminal={}
        reference_inv=np.linalg.inv(np.asarray(rig['reference_camera_gun']))
        for hand,h in rig['hands'].items():
            ar=Rotation.from_euler('xyz',new[hand]['rotation'],degrees=True).as_matrix();axes=[];endpoints=[]
            for frame,pose in enumerate(poses):
                camera=reference_inv@np.linalg.inv(sampling_camera(pose,rig,rig['source_roles']['camera']))
                cp=(camera@np.r_[pose[h['source_contact_bone'],4:7],1])[:3]
                ep=(camera@np.r_[pose[h['source_elbow'],4:7],1])[:3]
                up=RUNTIME_BASIS@(ep-cp);up/=np.linalg.norm(up)
                axes.append(np.degrees(np.arccos(np.clip(np.dot(up,ar[frame,:,1]),-1,1))))
                rest=JSON_REFLECTION@np.asarray(h['rest_pivot_pixels'])
                endpoint=rest+JSON_REFLECTION@new[hand]['position'][frame]+ar[frame]@(JSON_REFLECTION@np.asarray(h['wrist_point_pixels'])-rest)
                endpoints.append(np.linalg.norm(endpoint-RUNTIME_BASIS@cp*rig['units_per_metre']))
            axis[hand]=float(max(axes));terminal[hand]=float(max(endpoints))
        checks.append(dict(clip=name,source=str(p),source_sha256=sha(p.read_bytes()),samples=len(poses),old_mapping_gap=gap,
                           native_elbow_contact_axis_error_degrees=axis,native_attachment_endpoint_error_mc38=terminal))
        for frame in sorted({0,len(poses)//2,len(poses)-1}):
            fixtures.append(dict(clip=name,frame=frame,object_poses=poses[frame].tolist(),hands={h:dict(rotation_xyzw=Rotation.from_euler('xyz',new[h]['rotation'][frame],degrees=True).as_quat().tolist(),position_pixels=new[h]['position'][frame].tolist()) for h in rig['hands']}))
    pending=[];animation_changes=[]
    directories=[asset/'animations',root/'converted/first_person/animations',root/'resourcepack/assets/destiny2_gunpack/animations']
    for directory in directories:
        for filename in (f'{slug}_native.animation.json',f'{slug}.animation.json'):
            p=directory/filename
            if not p.exists():continue
            document=read(p);before=copy.deepcopy(document);changed=[]
            for name,a in document['animations'].items():
                chosen=name if name in sources else None
                if chosen is None:
                    matches=[key for key in sources if all(a.get('bones',{}).get(hand)==native[key]['bones'][hand] for hand in rig['hands'])]
                    if not matches:raise ValueError('Unmapped original arm alias: '+str(p)+' '+name)
                    chosen=matches[0]
                for hand in rig['hands']:
                    track=a['bones'][hand];old=native[chosen]['bones'][hand]
                    if track!=old:raise ValueError('Animation copy has independent edited hand channels: '+str(p)+' '+name)
                    keys=sorted(track['rotation'],key=float);rotation=sources[chosen]['channels'][hand]['rotation']
                    if len(keys)!=len(rotation):raise ValueError('Source timing grid mismatch')
                    track['rotation']={k:[runtime_number(v) for v in rotation[i]] for i,k in enumerate(keys)}
                changed.append(dict(animation=name,source=chosen))
            if unchanged(document)!=unchanged(before):raise AssertionError('Non-rotation channels or timing/audio changed')
            staged=output/'staged'/f'{len(pending):02d}-{p.name}';write(staged,document)
            pending.append((p,sha(p.read_bytes()),document,staged));animation_changes.append(dict(path=str(p),before_sha256=sha(p.read_bytes()),after_sha256=sha(staged.read_bytes()),animations=changed,non_hand_rotation_fields_preserved=True))
    provenance=dict(schema=1,contract='original animated contact endpoint; native forearm roll plus per-sample elbow/contact axis',source_animation_clips=len(sources),source_samples=sum(c['samples'] for c in checks),report=str(output/'report.json'),external_ik_recovered=False,source_motion_modified=False,only_mc_rigid_arm_orientation_changed=True)
    for directory in directories:
        p=directory.parent/'native'/f'{slug}_runtime.json'
        if not p.exists():continue
        doc=read(p);native_path=directory/f'{slug}_native.animation.json'
        staged=next(staged for target,_,_,staged in pending if target==native_path)
        doc['animation_sha256']=sha(staged.read_bytes());doc['mc_rigid_arm_mapping']=provenance
        target=output/'staged'/f'{len(pending):02d}-{p.name}';write(target,doc);pending.append((p,sha(p.read_bytes()),doc,target))
    staged=output/'staged'/f'{len(pending):02d}-rig.json';write(staged,rig);pending.append((rigpath,sha(rigpath.read_bytes()),rig,staged))
    write(output/'java-fixture.json',dict(weapon_rig=rig,source_rig=dict(skeleton=skeleton),camera_index=rig['source_roles']['camera'],cases=fixtures))
    if apply:
        for p,digest,doc,staged in pending:
            if sha(p.read_bytes())!=digest:raise ValueError('File changed during staging: '+str(p))
        for i,(p,digest,doc,staged) in enumerate(pending):
            b=output/'before'/f'{i:02d}-{p.name}';b.parent.mkdir(parents=True,exist_ok=True);b.write_bytes(p.read_bytes());p.write_bytes(staged.read_bytes())
    report=dict(weapon=slug,source_root=str(root),applied=apply,changes=animation_changes,checks=checks,
                files=[str(p) for p,_,_,_ in pending],bb_modified=False,non_hand_rotation_fields_preserved=True,actual_client_test=False,
                max_native_axis_error_degrees=max(max(c['native_elbow_contact_axis_error_degrees'].values()) for c in checks),
                max_native_attachment_endpoint_error_mc38=max(max(c['native_attachment_endpoint_error_mc38'].values()) for c in checks))
    write(output/'report.json',report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True);p.add_argument('--resources',type=Path,default=Path('src/main/resources'));p.add_argument('--output',type=Path,required=True);p.add_argument('--apply',action='store_true')
    a=p.parse_args();r=refresh(a.root,a.weapon,a.resources,a.output,a.apply)
    print(json.dumps({k:r[k] for k in ('weapon','applied','bb_modified','max_native_axis_error_degrees','max_native_attachment_endpoint_error_mc38')}))
