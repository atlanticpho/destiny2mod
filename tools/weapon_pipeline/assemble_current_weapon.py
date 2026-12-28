"""Assemble audited current complete poses onto their owned MC weapon geometry.

This route never consumes compatibility caches or opens the retired exporter.
Source actor camera and semantic hand attachments define the MC coordinate map.
"""
import argparse,copy,shutil
from pathlib import Path
from current_weapon_motion import CurrentWeaponMotion,np
from source_motion import read,write,sha
from export_animations import transform,RUNTIME_BASIS,continuous_euler,local_channels,runtime_number
from hand_mounts import hand_binding,add_arm_preview_cubes
from source_fp_camera import load_binding,sampling_camera
from source_player_runtime import compile_runtime,choose_branch,trigger_mode
from source_action_library import compile_library
from decode_action_selectors import fnv
from current_pose_selection import groups

def assemble(root,version='runtime_v2',*,source_player_arms=False):
    root=Path(root);slug='weapon_'+root.name;out=root/'converted';decoded=root/'current_complete_motion'/version
    plan=out/'material_plan.json'
    if plan.exists() and read(plan).get('uv_layout')=='material_owned_deduplicated_native_density':
        raise ValueError('Material plan belongs to the compact current_runtime atlas; repackage that assembly directly, or prepare source materials before assembling the original geometry again')
    report=read(decoded/'decode_report.json')
    if report['failures'] or report['backend']!='current_native_MC_action_actor_v1':raise ValueError('Current pose conversion incomplete')
    motion=CurrentWeaponMotion(root);bones=motion.bones;roles=motion.roles;rig=copy.deepcopy(motion.rig)
    selectors=read(decoded/'qualified_selectors.json');poses={}
    for row in report['clips']:
        path=decoded/(row['tag']+'.npz')
        if not row['whole_clip_decoded'] or not row['native_ik_applied'] or sha(path.read_bytes())!=row['output_sha256']:
            raise ValueError('Current complete pose receipt changed')
        hold=motion.shared_holds.get(tuple(groups(motion.decoder.read_raw(row['tag']))))
        if hold is not None:
            source,count,_=hold
            for check in row.get('checks',[]):
                binding=check.get('proof',{}).get('composition',{}).get('mc_shared_hold_retarget',{})
                if (binding.get('source_hold'),binding.get('target_hold'),binding.get('common_controls'))!=(source,motion.base_tag,count):
                    raise ValueError('Stale shared-hold conversion would reintroduce hand jumps: '+row['tag']+'; reconvert into a fresh version before assembly')
            if not row.get('checks'):raise ValueError('Missing shared-hold conversion witnesses: '+row['tag'])
        poses[row['tag']]=np.load(path)['object_poses']
    if source_player_arms:
        # Match the installed legacy rig. The selected coordinate reference
        # and the additive animation base are separate decisions.
        from assemble_source_player import reference_pose
        reference=reference_pose(selectors,report)['clip']
    else:
        reference=report['additive_base']['clip']
    pose=poses[reference][0]
    binding=load_binding(root)
    if binding:rig['actor_camera']=binding
    matrix=lambda i:transform(pose[i,:4],pose[i,4:7],pose[i,7])
    root_bone=next(b for b in rig['source'] if b['parent']==-1)
    gun=matrix(roles['weapon_indices'][root_bone['index']]);camera=sampling_camera(pose,rig,roles['camera'])
    rig.update(reference_camera_gun=(np.linalg.inv(camera)@gun).tolist(),reference_clip=reference,reference_frame=0,
        hands={},source_roles=roles,current_complete_pose_report_sha256=sha((decoded/'decode_report.json').read_bytes()))
    geo=read(out/'geo_models/gun'/f'{slug}_geo.json');gb=geo['minecraft:geometry'][0]['bones']
    if any(b['name'] in {'view','idle_view','camera','righthand','lefthand'} for b in gb):raise ValueError('Owned mesh has preexisting generated mounts')
    view=np.linalg.inv(gun)@camera;scale=rig['units_per_metre']
    p=(np.array([view[1,3],view[2,3],-view[0,3]])*scale).tolist()
    rot=continuous_euler([RUNTIME_BASIS@view[:3,:3]@RUNTIME_BASIS.T])[0].tolist()
    gb.extend([dict(name='view',pivot=[0,0,0]),dict(name='idle_view',parent='view',pivot=p,rotation=rot),dict(name='camera',pivot=p,rotation=rot)])
    for side,ids in roles['hands'].items():
        name=side+'hand';rest=[6 if side=='right' else -6,20,0]
        gb.extend([dict(name=name,parent='root',pivot=rest),dict(name=name+'_pos',parent=name,pivot=[0,8,0])])
        from weapon_capabilities import BOW_TYPES
        bow=read(root/'api_inventory.json')['type'] in BOW_TYPES
        rig['hands'][name]=hand_binding(pose,gun,side,ids['wrist'],ids['elbow'],ids['contact'],
            bind_skeleton=bones if bow else None,source_arm_axis=not source_player_arms)
        # Legacy player motion uses fixed-size MC arms. Bows retain their
        # authored wrist-local contact and elbow axis via bind_skeleton.
        if not source_player_arms:
            rig['hands'][name]['mc_forearm_length_adapter']=True
    add_arm_preview_cubes(gb)
    animations={};errors=[]
    for row in report['clips']:
        channels,error,_=local_channels(poses[row['tag']],bones,rig,roles['camera'])
        if error>1e-5:raise ValueError('Current MC pose coordinate roundtrip mismatch')
        times=np.arange(row['frames'])/30.
        animations['native.'+row['tag'].lower()]=dict(loop=False,animation_length=float(times[-1]),
            bones={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in value] for i,value in enumerate(samples)}
                for kind,samples in kinds.items()} for bone,kinds in channels.items()})
        errors.append(error)
    indices=list(roles['weapon_indices'].values())+[h['contact'] for h in roles['hands'].values()]
    def matrices(row):
        inverse=np.linalg.inv(sampling_camera(row,rig,roles['camera']))
        return [inverse@transform(row[i,:4],row[i,4:7],row[i,7]) for i in indices]
    baseline=matrices(pose);cache={}
    def score(tag,action):
        if tag not in cache:
            cache[tag]=[]
            for row in (poses[tag][0],poses[tag][-1]):
                total=0.
                for base,value in zip(baseline,matrices(row)):
                    relative=np.linalg.inv(base)@value;angle=np.arccos(np.clip((np.trace(relative[:3,:3])-1)/2,-1,1))
                    total+=float(relative[:3,3]@relative[:3,3]+angle*angle)
                cache[tag].append(total/len(baseline))
        a,b=cache[tag];return b if action in ('ready','land_soft') else a if action=='put_away' else (a+b)/2
    _,library,_=compile_library(selectors,animations)
    sprint=next(a for a in library['actions'] if a['action_hash']==fnv('sprint_loop'))
    picked,_=choose_branch('sprint_loop',sprint['variants'],selectors['source_context'],score,{})
    sprintclip='native.'+picked['choices'][0]['clip'].lower()
    runtime,animations=compile_runtime(selectors,animations,score,sprintclip,trigger_mode(read(root/'api_inventory.json')))
    runtime['current_complete_pose']=dict(report_sha256=sha((decoded/'decode_report.json').read_bytes()),
        native_image_sha256=motion.decoder.native.sha256,actor_policy=report['actor_policy'])
    ads=next((a for a in library['actions'] if a['action_hash']==fnv('iron_sight_fire')),None)
    if ads:
        selected,alternatives=choose_branch('iron_sight_fire',ads['variants'],selectors['source_context'],score,
            runtime['action_evidence']['shoot']['context'])
        hip=runtime['action_evidence']['shoot']['candidates'];aim=selected['choices']
        if len(hip)!=len(aim):raise ValueError('ADS firing candidate correspondence needs an explicit source branch')
        runtime['mc_ads_fire_clips']={'native.'+h['clip'].lower():'native.'+a['clip'].lower() for h,a in zip(hip,aim)}
        runtime['required_clips']=sorted(set(runtime['required_clips'])|set(runtime['mc_ads_fire_clips'].values()))
        runtime['action_contexts']['iron_sight_fire']={k:v for k,v in selected['context'].items() if k not in runtime['context']}
        runtime['source_ads_fire_dispatch']=dict(time_policy='normalized_source_action_phase')
        runtime['mc_ads_selection']=dict(policy='same source condition context and ordered authored candidates',alternatives=alternatives)
    dest=out/'current_runtime';dest.mkdir(exist_ok=True)
    write(dest/'rig.json',rig);write(dest/'geo_models/gun'/f'{slug}_geo.json',geo)
    write(dest/'animations'/f'{slug}.animation.json',dict(format_version='1.8.0',animations=animations))
    write(dest/'native'/f'{slug}_runtime.json',runtime)
    from package_current_weapon import runtime_texture_files
    textures,_=runtime_texture_files(out,base_textures=[f'destiny2_gunpack:gun/uv/{slug}'])
    for source,relative in textures:
        if relative.is_relative_to('assets/destiny2_gunpack/textures'):
            target=dest/'textures'/relative.relative_to('assets/destiny2_gunpack/textures')
        else:target=dest/relative
        target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,target)
    result=dict(schema=1,inventory_hash=int(root.name),animations=len(animations),required_clips=len(runtime['required_clips']),
        max_roundtrip_error=max(errors),source_roles=roles,reference=reference,mc_arm_proxies=True,
        source_pose_backend=report['backend'],original_scheduler_recovered=False,runtime_installed=False,client_verified=False)
    write(dest/'assembly_report.json',result)
    print('CURRENT_ASSEMBLY',result,flush=True);return result

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--version',default='runtime_v2');p.add_argument('--source-player-arms',action='store_true');a=p.parse_args();assemble(a.root,a.version,source_player_arms=a.source_player_arms)
