"""Assemble decoded player motion onto its own weapon mesh, without weapon profiles.

The Guardian role contract is shared across weapon types; bone indices and gun
internals are resolved from source hashes/hierarchy. This is an MC coordinate
adaptation, not a reconstruction of native layer scheduling or external IK.
"""
import argparse
import copy
from pathlib import Path
import shutil
import subprocess
import sys
import numpy as np
from source_motion import read,write,sha,HERE
from decode_action_selectors import fnv
from export_animations import transform,RUNTIME_BASIS,continuous_euler,local_channels,fixed_number,runtime_number
from hand_mounts import hand_binding,add_arm_preview_cubes


def resolve_roles(bones,weapon):
    by_hash={f"{int(b['hash'],16):08X}":b for b in bones}
    if len(by_hash)!=len(bones):raise ValueError('Duplicate player bone identity')
    def named(label):
        key=fnv(label)
        if key not in by_hash:raise ValueError('Missing Guardian role '+label)
        return by_hash[key]
    camera=named('b_utility');hands={}
    # These are source hand attachment identities used by the recovered Guardian
    # rig contract, not guessed indices, weapon identifiers or mesh fingerprints.
    attachments={'left':'CAA7BCC3','right':'EF4BAB19'}
    for side,short in [('left','l'),('right','r')]:
        wrist=named(f'b_{short}_hand');elbow=named(f'b_{short}_forearm')
        contact=by_hash.get(attachments[side])
        if not contact or contact['parent']!=wrist['index'] or wrist['parent']!=elbow['index']:
            raise ValueError('Unsupported Guardian hand attachment hierarchy: '+side)
        hands[side]=dict(wrist=wrist['index'],elbow=elbow['index'],contact=contact['index'])
    matches={}
    model={b['index']:b for b in weapon};roots=[b for b in weapon if b['parent']==-1]
    if len(roots)!=1:raise ValueError('Weapon must have one source root')
    source_root=by_hash.get(f"{int(roots[0]['hash'],16):08X}")
    attachment=[side for side,ids in hands.items() if source_root and source_root['parent']==ids['contact']]
    if len(attachment)!=1:raise ValueError('Weapon root lacks an owned Guardian hand attachment')
    holding_hand=attachment[0]
    for b in weapon:
        match=by_hash.get(f"{int(b['hash'],16):08X}")
        if match is None:raise ValueError('Player rig lacks weapon bone '+b['hash'])
        expected=hands[holding_hand]['contact'] if b['parent']==-1 else matches[b['parent']]
        if match['parent']!=expected:raise ValueError('Player/weapon attachment ancestry differs')
        matches[b['index']]=match['index']
    return dict(camera=camera['index'],hands=hands,weapon_indices=matches,holding_hand=holding_hand,
                contract='Guardian source semantic hashes and hand attachment ancestry',
                camera_policy='source b_utility, inherited first-person Guardian convention')


def reference_pose(selectors,decoded):
    available={c['tag']:c for c in decoded['clips']};candidates={}
    for a in selectors['evaluations']:
        if a['action_hash']!=fnv('idle'):continue
        for variant in a['variants']:
            for c in variant.get('choices') or []:
                if c['clip'] in available:
                    candidates.setdefault(c['clip'],dict(clip=c['clip'],weight=c['weight'],conditions=[]))['conditions'].append(variant['runtime_conditions'])
    if not candidates:raise ValueError('No decoded source idle for a reference pose; refusing an arbitrary action')
    # A coordinate reference only: it never picks a runtime idle or changes the
    # selector's conditional/weighted alternatives.
    chosen=sorted(candidates.values(),key=lambda c:(-c['weight'],c['clip']))[0]
    return dict(clip=chosen['clip'],sample=0,candidates=list(candidates.values()),
                policy='coordinate reference from decoded source idle; all runtime alternatives retained')


def assemble(root,slug,oracle=None):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=Path(root);out=root/'converted';dest=out/'first_person';dest.mkdir(exist_ok=True)
    # Shared holding conversion precedes assembly. Only now is its recorded
    # coordinate reference available for the separate original ADS action.
    from source_ads_fire_native import prepare_runtime as prepare_ads_runtime
    prepare_ads_runtime(root,oracle)
    player=read(out/'native'/f'{slug}_player_rig.json');bones=player['source']
    rig=copy.deepcopy(read(out/'rig.json'));roles=resolve_roles(bones,rig['source'])
    decoded=root/'animation_research/player_decoded';report=read(decoded/'decode_report.json')
    selectors=read(out/'native'/f'{slug}_player_selectors.json')
    from player_motion import export_clip_rows
    report=dict(report,clips=export_clip_rows(selectors,report['clips']))
    reference=reference_pose(selectors,report)
    from source_locomotion_basis import prepare
    composed,composition=prepare(root,selectors,report,reference,oracle)
    pose=np.load(decoded/f"{reference['clip']}.npz")['object_poses'][0]
    matrix=lambda i:transform(pose[i,:4],pose[i,4:7],pose[i,7])
    root_bone=next(b for b in rig['source'] if b['parent']==-1)
    from source_fp_camera import load_binding,sampling_camera
    binding=load_binding(root)
    if binding:
        rig['actor_camera']=binding
        roles['camera_policy']='actor-owned fp_camera selected-row local transform (D5D4F6); no b_utility cancellation'
    gun=matrix(roles['weapon_indices'][root_bone['index']]);camera=sampling_camera(pose,rig,roles['camera'])
    rig.update(reference_camera_gun=(np.linalg.inv(camera)@gun).tolist(),reference_clip=reference['clip'],
               reference_frame=0,hands={},source_roles=roles)
    geo=read(out/'geo_models/gun'/f'{slug}_geo.json');gb=geo['minecraft:geometry'][0]['bones']
    generated={'view','idle_view','camera','righthand','lefthand','righthand_pos','lefthand_pos'}
    if any(b['name'] in generated for b in gb):raise ValueError('Source mesh already has generated mounts')
    if not any(b['name']=='root' for b in gb):raise ValueError('Missing neutral mesh root')
    view=np.linalg.inv(gun)@camera;scale=rig['units_per_metre']
    p=(np.array([view[1,3],view[2,3],-view[0,3]])*scale).tolist()
    r=continuous_euler([RUNTIME_BASIS@view[:3,:3]@RUNTIME_BASIS.T])[0].tolist()
    gb.extend([dict(name='view',pivot=[0,0,0]),dict(name='idle_view',parent='view',pivot=p,rotation=r),dict(name='camera',pivot=p,rotation=r)])
    bow=read(root/'api_inventory.json').get('type')==31
    for side,ids in roles['hands'].items():
        name=side+'hand';rest=[6 if side=='right' else -6,20,0]
        gb.extend([dict(name=name,parent='root',pivot=rest),dict(name=name+'_pos',parent=name,pivot=[0,8,0])])
        rig['hands'][name]=hand_binding(pose,gun,side,ids['wrist'],ids['elbow'],ids['contact'],
            bind_skeleton=bones if bow else None,source_arm_axis=True)
    add_arm_preview_cubes(gb)
    source_anims=read(out/'animations'/f'{slug}_player.animation.json')['animations'];animations={};errors=[]
    for clip in report['clips']:
        if clip['mode_raw']!=0:raise ValueError('Uncomposed additive data must not be presented as an absolute pose')
        values=composed.get(clip['tag'])
        if values is None:values=np.load(decoded/f"{clip['tag']}.npz")['object_poses']
        channels,error,_=local_channels(values,bones,rig,roles['camera'])
        if error>1e-5:raise ValueError('Assembled pose roundtrip mismatch')
        name='native.'+clip['tag'].lower();a=copy.deepcopy(source_anims[name]);times=np.linspace(0,a['animation_length'],len(values))
        a['bones']={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in value] for i,value in enumerate(samples)}
                                for kind,samples in kinds.items()} for bone,kinds in channels.items()}
        animations[name]=a;errors.append(error)
    from source_holding_parts import compose as compose_holding_parts,load_ads_source_animations
    animations, holding_parts = compose_holding_parts(animations, selectors, rig,load_ads_source_animations(root,rig))
    write(out/'source_holding_parts.json', dict(schema=1, corrections=holding_parts,
        policy='MC equipped part layer from owned combat consensus; preserve source ADS fixed axes agreed by its own ADS firing clips',
        decoded_samples_modified=False))
    write(dest/'rig.json',rig);write(dest/'geo_models/gun'/f'{slug}_geo.json',geo)
    write(dest/'animations'/f'{slug}_native.animation.json',dict(format_version='1.8.0',animations=animations))
    # Copy without changing the existing mesh preview or any hand-edited BB file.
    shutil.copytree(out/'textures',dest/'textures',dirs_exist_ok=True)
    from source_surface_emission import bind as bind_surface_emission
    bind_surface_emission(dest/'textures/gun/uv',slug)
    if (out/'sounds.json').exists():
        shutil.copy2(out/'sounds.json',dest/'sounds.json')
        shutil.copytree(out/'sounds',dest/'sounds',dirs_exist_ok=True)
    write(dest/'native'/f'{slug}_player_selectors.json',selectors)
    subprocess.run([sys.executable,str(HERE/'export_blockbench.py'),str(root),'--weapon',slug,
        '--converted-directory',str(dest),'--decoded-directory',str(decoded),
        '--skeleton-path',str(root/'source/player_motion/first_person_skeleton.json'),
        '--camera-index',str(roles['camera']),
        '--composed-directory',str(root/'animation_research/player_composed')],check=True)
    result=dict(schema=1,clips=len(animations),source_roles=roles,reference=reference,
        camera_relative=True,mc_arm_proxies=True,locomotion_composition=composition,hand_contact_kind='native attachment; _pos is MC shoulder',
        weapon_motion='Guardian prefix/default composition alone does not prove internal weapon-part motion; require source-owned event composition before native auxiliary IK',
        internal_weapon_part_motion_verified=False,
        max_roundtrip_error=max(errors,default=0),source_animation_sha256=sha((out/'animations'/f'{slug}_player.animation.json').read_bytes()),
        directory=str(dest),playable_weapon_ready=False,latest_executable_parity_verified=False,
        remaining=['shared rig and additive layer composition','owned internal weapon-part actor and event composition','ADS placement and runtime input scheduling','in-game visual validation'])
    write(out/'player_assembly_report.json',result)
    path=out/'player_motion_report.json'
    if path.exists():
        motion=read(path);motion.update(assembled_preview_clips=len(animations),mc_arm_proxies=True,
            camera_relative_preview=True,remaining=result['remaining'])
        write(path,motion)
    print(result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--oracle-directory',type=Path)
    p.add_argument('--allow-incomplete',action='store_true',help='Keep source conversion usable when an assembly contract is unsupported')
    a=p.parse_args()
    try:assemble(a.root,a.weapon,a.oracle_directory)
    except ValueError as exc:
        write(a.root/'converted/player_assembly_report.json',dict(schema=1,clips=0,camera_relative=False,
            mc_arm_proxies=False,playable_weapon_ready=False,status='unsupported',reason=str(exc)))
        if not a.allow_incomplete:raise
        print('Source assembly preserved as incomplete: '+str(exc))
