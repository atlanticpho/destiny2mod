"""Current complete ADS poses with the owned absolute weapon charge layer.

The property A904B0C6 producer is not reconstructed. MC's owned ADS-charge
clock drives its declared absolute layer parameter, recorded in the receipt.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,struct,time
from pathlib import Path
from current_weapon_motion import CurrentWeaponMotion,np
from source_motion import read,write,sha
from current_pose_selection import resource
from export_animations import local_channels,runtime_number

def run(root):
    root=_project_path(Path(root));motion=CurrentWeaponMotion(root);out=_project_path(root/'current_complete_motion/charge_v1')
    if out.exists():raise ValueError('Preserve prior charge attempt')
    out.mkdir(parents=True);plans=read(_project_path(root/'converted/current_charge_plans.json'))
    plan=next(p for p in plans if p['action']=='iron_sight_idle')
    layer=next(l for l in plan['layers'] if l['name_hash']=='8DAF79C2');node=layer['selected_node']
    if node['clock']['mode']!=2 or node['clock']['parameter']!='1:161' or node['literal_weight']!=1 or len(node['pool'])!=1:raise ValueError('Charge consumer changed')
    tag=node['pool'][0]['clip'];path=_project_path(root/'source/player_layers/raw'/(tag+'.bin'));raw=path.read_bytes()
    if sha(raw)!=read(path.with_suffix('.json'))['sha256'].lower() or resource(raw,0x30) is not None:raise ValueError('Unverified source charge or independent auxiliary activity')
    base=motion.decoder.read_raw(plan['clip']);frames=struct.unpack_from('<H',base,0x140)[0]
    rig=read(_project_path(root/'converted/current_runtime/rig.json'));animations={};records=[]
    for step in range(9):
        poses=[];start=time.monotonic()
        for frame in range(frames):
            controls,_=motion.vm.sample(base,motion.decoder.rig,float(frame))
            controls,_=motion.vm.sample(raw,motion.decoder.rig,step/8,initial=controls)
            primary,_=motion.decoder.vm.solve(controls)
            targets={};preserve=-1
            for row in motion.vm.build(base,float(frame)):
                parent,space,flags,key=struct.unpack_from('<hBBI',row,16)
                if (space,key) in motion.ambiguous_targets:raise ValueError('Ambiguous charge socket')
                local,bone=motion.targets[(space,key)];targets[(space,key)]=(motion.vm.compose_target(primary[bone],local),-1)
                endpoint=struct.unpack_from('<h',row,2)[0];ancestor=bone
                while ancestor>=0 and ancestor!=endpoint:ancestor=motion.bones[ancestor]['parent']
                if ancestor==endpoint:
                    if preserve not in (-1,bone):raise ValueError('Conflicting charge IK roots')
                    preserve=bone
            pose,aux=motion.vm.solve(base,float(frame),primary,targets,preserve_bone=preserve)
            poses.append(pose)
        values=np.stack(poses);np.savez_compressed(out/(str(step)+'.npz'),object_poses=values)
        channels,error,_=local_channels(values,motion.bones,rig,motion.roles['camera'])
        if error>1e-5:raise ValueError('Charge pose coordinate mismatch')
        name='current_charge.'+str(step)+'.'+plan['clip'].lower();times=np.arange(frames)/30
        animations[name]=dict(loop=True,animation_length=float(times[-1]),bones={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in sample] for i,sample in enumerate(samples)} for kind,samples in kinds.items()} for bone,kinds in channels.items()})
        records.append(dict(fraction=step/8,animation=name,sha256=sha((out/(str(step)+'.npz')).read_bytes()),max_roundtrip=error))
        print('CURRENT_CHARGE_POSES',step,frames,round(time.monotonic()-start,1),flush=True)
    write(out/'animations.json',animations)
    report=dict(schema=1,backend='current_native_MC_action_actor_v1',inventory_hash=int(root.name),base_clip=plan['clip'],layer=layer,
        source_layer_sha256=sha(raw),source_base_sha256=sha(base),current_image_sha256=motion.decoder.native.sha256,samples=records,
        mc_adapter='hold ADS supplies normalized source parameter 1:161; original property producer unrecovered',
        interpolation='MC quaternion interpolation between nine full original compositor/primary/IK pose samples',client_verified=False)
    write(out/'report.json',report)
    stage=_project_path(root/'converted/current_runtime');slug='weapon_'+root.name
    document=read(stage/'animations'/(slug+'.animation.json'));document['animations'].update(animations);write(stage/'animations'/(slug+'.animation.json'),document)
    runtime=read(stage/'native'/(slug+'_runtime.json'));runtime['current_aim_charge']=dict(schema=1,kind='mc_ads_charge_to_owned_absolute_layer',
        source_report_sha256=sha((out/'report.json').read_bytes()),clips={'native.'+plan['clip'].lower():[r['animation'] for r in records]})
    write(stage/'native'/(slug+'_runtime.json'),runtime)
    return report
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);a=p.parse_args();run(a.root)
