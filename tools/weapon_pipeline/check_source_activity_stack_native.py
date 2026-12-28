"""Stationary firing experiment through all routed layers, original compositor.

Activity weights, 30 Hz clip duration adapter and exposed live leaves are
declared experiment inputs. Outputs do not establish original game scheduling.
"""
import argparse
import math
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_activity_layers import ActivityAssets,NativePoseSpace,ActivityComposer,compose
from source_animation_parameters import decode
from source_parameter_runtime import ParameterRuntime
from source_motion import read,write
from inspect_clips import inspect
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create
from assemble_source_player import resolve_roles
from export_animations import transform,RUNTIME_BASIS


def run(root,image,oracle,output,source_ads_dispatch=False):
    root=Path(root);assets=ActivityAssets(root);sampler=NativePoseSpace(image)
    report=read(root/'converted/source_animation_parameters.json')
    program=decode(assets.load(report['tag']),report['tag'],report['owner'])
    plans=[assets.plan('fire',3),assets.plan('95B824E4',4) if source_ads_dispatch
           else assets.plan('iron_sight_idle',7)]
    tags={p['clip'] for p in plans}
    for plan in plans:
        for layer in plan['layers']:
            node=layer['selected_node']
            if node:
                if node.get('clip'):tags.add(node['clip'])
                else:tags.update(c['clip'] for c in node['pool'])
    sources={tag:assets.load(tag) for tag in tags}
    durations={tag:(inspect(raw,tag)['frames']-1)/30. for tag,raw in sources.items()}
    resources=assets.discovery
    runtime=LatestRuntime(root/'source/player_motion',resources['control']['tag'],resources['skeleton']['tag'],Path(oracle))
    stack=create(runtime,assets.load(resources['control']['tag']),sources)
    roles=resolve_roles(runtime.skeleton_rows,read(root/'converted/rig.json')['source'])
    weapon=read(root/'converted/rig.json')['source'];root_bone=next(b['index'] for b in weapon if b['parent']==-1)
    gun=roles['weapon_indices'][root_bone];camera=roles['camera']
    basis=np.eye(4);basis[:3,:3]=RUNTIME_BASIS
    def camera_gun(controls):
        pose=runtime.evaluate(controls)
        c=pose[camera];g=pose[gun]
        return basis@np.linalg.inv(transform(c[:4],c[4:7],c[7]))@transform(g[:4],g[4:7],g[7])@basis.T
    rows=[];initial={}
    for aim in (0.,.5,1.):
        params=ParameterRuntime(program);playback=ActivityComposer(assets,stack,sampler,params,durations)
        matrices=[];selected=[]
        for frame in range(90):
            seconds=frame/60.;firing=frame>=15
            properties={row['property_hash']:[0.]*4 for row in program['parameters'].values() if row['status']=='property_input'}
            properties[program['parameters']['1:28']['property_hash']]=[float(firing)]*4
            properties[program['parameters']['1:25']['property_hash']]=[1.-aim]*4
            properties[program['parameters']['1:23']['property_hash']]=[aim]*4
            if source_ads_dispatch:
                # Native weapon getter traces this leaf to loaded magazine
                # count. This run supplies a loaded weapon, not all-zero leaves.
                properties[program['parameters']['1:72']['property_hash']]=[1.]*4
            engine={row['engine_kind_raw']:[0.]*4 for row in program['parameters'].values() if row['status']=='engine_input'}
            params.begin(1/60,properties=properties,engine=engine)
            # Deliberate fixture: the experiment varies the two absolute base
            # action weights while using the same source layer program.
            cycle=max(0.,seconds-.25)%durations[plans[0]['clip']]
            if source_ads_dispatch:
                from source_activity_dispatch import weights,replacement_time
                hip,ads=weights(aim,1.,True)
                phase=replacement_time(cycle,durations[plans[0]['clip']],durations[plans[1]['clip']])
                activities=[dict(identity='fire',action='fire',bank_row=3,**{'class':1},weight=hip,
                                base_frame=cycle*30. if firing else 0.),
                            dict(identity='ads',action='95B824E4',bank_row=4,**{'class':1},weight=ads,
                                base_frame=phase*30. if firing else 0.)]
            else:
                activities=[dict(identity='fire',action='fire',bank_row=3,**{'class':2},weight=1.-aim,
                                base_frame=cycle*30. if firing else 0.),
                            dict(identity='ads',action='iron_sight_idle',bank_row=7,**{'class':2},weight=aim,base_frame=0.)]
            result=playback.frame(activities,1/60,1.)
            matrix=camera_gun(result['controls']);matrices.append(matrix)
            if frame==14:initial[aim]=matrix
            if frame in (14,16,18,21,27,45,75):
                contributions=[];layers=sorted({r['id'] for r in result['stack']['layers']});enabled=[]
                for lid in layers:
                    enabled.append(lid)
                    partial=compose(stack,*playback.last_inputs,sampler,assets,params,enabled)
                    value=camera_gun(partial['controls'])
                    reference=initial.get(aim,matrix)
                    delta=np.linalg.inv(reference)@value
                    contributions.append(dict(layer_id=lid,rotation_degrees=Rotation.from_matrix(delta[:3,:3]).as_euler('xyz',degrees=True).tolist(),
                                              position_metres=delta[:3,3].tolist()))
                selected.append(dict(frame=frame,seconds=seconds,stack=result['stack'],trace=result['trace'],prefix_effects=contributions))
        baseline=initial[aim];angles=[Rotation.from_matrix((np.linalg.inv(baseline)@m)[:3,:3]).as_euler('xyz',degrees=True).tolist() for m in matrices]
        position=[(np.linalg.inv(baseline)@m)[:3,3].tolist() for m in matrices]
        rows.append(dict(aim_weight_fixture=aim,frame_count=len(matrices),angles_degrees=angles,positions_metres=position,
                         pitch_range_degrees=[min(a[0] for a in angles[15:]),max(a[0] for a in angles[15:])],selected=selected))
    result=dict(weapon_root=str(root),plans=plans,experiments=rows,
        native_compositor_executed=True,native_pose_space_sampler_executed=True,
        original_activity_producer_recovered=source_ads_dispatch,
        activity_producer_scope='E30F60 absolute ADS replacement only; trigger/transition inputs remain explicit',
        external_inputs='stationary engine/property leaves; explicit scope and firing, loaded magazine' if source_ads_dispatch
                        else 'stationary zero engine/property leaves; fire/hip/ADS weights explicitly varied',
        duration_adapter='(source frame count-1)/30; A603A0 base clip duration verified; layer postloader not executed',
        coordinate_binding='zero-vector invariant only; nonzero latest coordinate converter remains unbound',runtime_installed=False)
    write(output,result)
    print([(r['aim_weight_fixture'],r['pitch_range_degrees']) for r in rows])
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--image',required=True)
    p.add_argument('--oracle',required=True);p.add_argument('--output',required=True)
    p.add_argument('--source-ads-dispatch',action='store_true')
    a=p.parse_args();run(a.root,a.image,a.oracle,a.output,a.source_ads_dispatch)
