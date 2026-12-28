"""Compare exported rigid arms with the original wrist/forearm geometry."""
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read,write,sha
from export_animations import RUNTIME_BASIS,JSON_REFLECTION


def audit(root,slug,assets,stage):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root,assets,stage=Path(root),Path(assets),Path(stage)
    runtime=read(stage/'native'/f'{slug}_runtime.json');rig=runtime['source_charge_controls']['weapon_rig']
    before=read(assets/'native'/f'{slug}_runtime.json')['source_charge_controls']['weapon_rig']
    document=read(stage/'animations'/f'{slug}_native.animation.json')['animations']
    receipt=read(stage/'hand-contact-repair.json');ads=read(root/'animation_research/ads_fire_runtime_decoded/report.json')
    ads={c['tag']:c for c in ads['clips']};rows=[]
    if not rig.get('actor_camera'):raise ValueError('This audit requires the source-owned static actor camera contract')
    view=np.linalg.inv(np.array(rig['reference_camera_gun']))@np.linalg.inv(np.array(rig['actor_camera']['local_matrix']))
    linear=RUNTIME_BASIS@view[:3,:3];shift=RUNTIME_BASIS@view[:3,3];units=rig['units_per_metre']
    for proof in receipt['clips']:
        tag=proof['clip'];sample=root/'animation_research/player_decoded'/(tag+'.npz')
        composed=root/'animation_research/player_composed'/(tag+'.npz')
        if composed.exists():sample=composed
        if tag in ads:sample=root/'animation_research'/('ads_fire_decoded' if ads[tag]['identity'] else 'ads_fire_runtime_decoded')/(tag+'.npz')
        if sha(sample.read_bytes())!=proof['owned_pose_sha256']:raise ValueError('Pose sample provenance changed')
        poses=np.load(sample)['object_poses'];animation=document['native.'+tag.lower()]
        for name,h in rig['hands'].items():
            w=poses[:,h['source_bone']];rotations=Rotation.from_quat(w[:,:4])
            palms=w[:,4:7]+rotations.apply(np.broadcast_to(h['source_contact_bind_local'],(len(w),3)))*w[:,7:8]
            target=(palms@linear.T+shift)*units
            channels=animation['bones'][name];ordered=lambda k:np.array([v for _,v in sorted(channels[k].items(),key=lambda x:float(x[0]))])
            actual=ordered('position')@JSON_REFLECTION+JSON_REFLECTION@np.array(h['rest_pivot_pixels'])
            up=(poses[:,h['source_elbow'],4:7]-palms)@linear.T;up/=np.linalg.norm(up,axis=1)[:,None]
            after_up=Rotation.from_euler('xyz',ordered('rotation'),degrees=True).as_matrix()[:,:,1]
            old=before['hands'][name];old_up=(linear@rotations.as_matrix()@RUNTIME_BASIS.T@np.array(old['runtime_rotation_correction']))[:,:,1]
            old_up/=np.linalg.norm(old_up,axis=1)[:,None]
            angle=lambda a:float(np.rad2deg(np.arccos(np.clip(np.einsum('ij,ij->i',up,a),-1,1))).max())
            rows.append(dict(clip=tag,hand=name,samples=len(w),
                before_contact_error_metres=float(np.linalg.norm(poses[:,old['source_contact_bone'],4:7]-palms,axis=1).max()),
                after_contact_error_pixels=float(np.linalg.norm(actual-target,axis=1).max()),
                before_axis_error_degrees=angle(old_up),after_axis_error_degrees=angle(after_up)))
    result=dict(weapon=slug,clips=len(receipt['clips']),hand_pose_samples=sum(r['samples']for r in rows),rows=rows,
        max_before_contact_error_metres=max(r['before_contact_error_metres']for r in rows),
        max_after_contact_error_pixels=max(r['after_contact_error_pixels']for r in rows),
        max_before_axis_error_degrees=max(r['before_axis_error_degrees']for r in rows),
        max_after_axis_error_degrees=max(r['after_axis_error_degrees']for r in rows),
        reference='source authored bind hand contact, own animated wrist, source elbow direction; rigid MC geometry adapter',
        original_external_ik_recovered=False)
    if result['max_after_contact_error_pixels']>1e-6 or result['max_after_axis_error_degrees']>1e-4:raise AssertionError(result)
    write(stage/'hand-contact-audit.json',result);return result


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('--root',required=True);p.add_argument('--weapon',required=True)
    p.add_argument('--assets',required=True);p.add_argument('--stage',required=True);a=p.parse_args()
    r=audit(a.root,a.weapon,a.assets,a.stage);print({k:v for k,v in r.items()if k!='rows'})
