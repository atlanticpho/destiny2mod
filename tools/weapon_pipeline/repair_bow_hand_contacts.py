"""Re-export bow arm proxies from owned wrists instead of weapon locators.

This is a geometry retargeting adapter. It does not edit original clips, invent
motion, infer a native IK solver, or install anything into a live pack.
"""
import copy
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from export_animations import local_channels,runtime_number,transform
from hand_mounts import hand_binding
from runtime_animation_provenance import synchronize


def repair(root,slug,assets,out):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root,assets,out=Path(root),Path(assets),Path(out)
    if read(root/'api_inventory.json')['type']!=31:raise ValueError('Not an owned bow')
    runtime_path=assets/'native'/f'{slug}_runtime.json'
    animation_path=assets/'animations'/f'{slug}_native.animation.json'
    runtime=read(runtime_path);bundle=runtime['source_charge_controls']
    rig=copy.deepcopy(bundle['weapon_rig']);skeleton=bundle['source_rig']['skeleton']
    old=copy.deepcopy(rig['hands']);roles=rig['source_roles'];decoded=root/'animation_research/player_decoded'
    reference=np.load(decoded/(rig['reference_clip']+'.npz'))['object_poses'][rig['reference_frame']]
    source_root=next(b for b in rig['source'] if b['parent']==-1)
    gun_index=roles['weapon_indices'][str(source_root['index'])]
    gun=transform(reference[gun_index,:4],reference[gun_index,4:7],reference[gun_index,7])
    for side,ids in roles['hands'].items():
        rig['hands'][side+'hand']=hand_binding(reference,gun,side,ids['wrist'],ids['elbow'],ids['contact'],bind_skeleton=skeleton)
    document=read(animation_path);previous=copy.deepcopy(document);rows=[]
    ads_report=read(root/'animation_research/ads_fire_runtime_decoded/report.json')
    ads={c['tag']:c for c in ads_report['clips']}
    for name,animation in document['animations'].items():
        if not name.startswith('native.'):raise ValueError('Unexpected generated bow action alias')
        tag=name[7:].upper();sample=decoded/(tag+'.npz')
        composed=root/'animation_research/player_composed'/(tag+'.npz')
        if composed.exists():sample=composed
        if tag in ads:
            sample=root/'animation_research'/('ads_fire_decoded' if ads[tag]['identity'] else 'ads_fire_runtime_decoded')/(tag+'.npz')
        poses=np.load(sample)['object_poses'];channels,error,_=local_channels(poses,skeleton,rig,roles['camera'])
        if error>1e-5:raise ValueError('Original weapon mapping changed')
        times=np.linspace(0,animation['animation_length'],len(poses))
        for hand in rig['hands']:
            animation['bones'][hand]={kind:{f'{times[i]:.7f}':[runtime_number(v) for v in value]
                for i,value in enumerate(samples)} for kind,samples in channels[hand].items()}
        for bone,value in previous['animations'][name]['bones'].items():
            if bone not in rig['hands'] and animation['bones'][bone]!=value:raise ValueError('Non-arm channel modified')
        rows.append(dict(clip=tag,samples=len(poses),owned_pose_sha256=sha(sample.read_bytes())))
    bundle['weapon_rig']=rig
    bundle['provenance']['weapon_rig_sha256']=sha((__import__('json').dumps(rig,ensure_ascii=False,indent=2)+'\n').encode())
    bundle['provenance']['hand_contact_policy']='authored bind hand-contact offset transformed by its own animated wrist; weapon attachment animation is not a physical palm'
    output_animation=out/'animations'/f'{slug}_native.animation.json'
    write(output_animation,document)
    animation_provenance=synchronize(runtime,output_animation)
    write(out/'native'/f'{slug}_runtime.json',runtime)
    write(out/'rig.json',rig)
    raw_contact_distance=float(np.linalg.norm(reference[roles['hands']['left']['contact'],4:7]-reference[roles['hands']['right']['contact'],4:7]))
    contacts=[]
    for side,ids in roles['hands'].items():
        w=reference[ids['wrist']];m=transform(w[:4],w[4:7],w[7])
        contacts.append((m@np.r_[rig['hands'][side+'hand']['source_contact_bind_local'],1])[:3])
    report=dict(weapon=slug,source_animation_sha256=sha(animation_path.read_bytes()),clips=rows,
        output_animation_provenance=animation_provenance,
        old_contact_policy=old,source_shared_weapon_locator_distance_metres=raw_contact_distance,
        own_wrist_bind_contact_distance_metres=float(np.linalg.norm(contacts[0]-contacts[1])),
        non_arm_animation_channels_unchanged=True,source_samples_modified=False,
        adapter='native authored bind hand contact, original animated wrist; rigid MC arm retains vanilla dimensions',
        original_external_ik_recovered=False)
    write(out/'hand-contact-repair.json',report);return report


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('--root',required=True);p.add_argument('--weapon',required=True)
    p.add_argument('--assets',required=True);p.add_argument('--output',required=True);a=p.parse_args()
    print(repair(a.root,a.weapon,a.assets,a.output))
