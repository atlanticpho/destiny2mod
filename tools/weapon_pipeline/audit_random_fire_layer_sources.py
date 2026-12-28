"""Bounded, source-owned random-fire inputs and native skeletal effect probes.

Only existing selected action plans and their referenced clips are traversed.
Probe layer weight one measures potential effect, not the game's live weight.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import gc
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read, write, sha
from source_activity_layers import ActivityAssets
from source_action_channels import ActionChannelDecoder, describe
from source_animation_random import clip_events
from native_original_oracle import OriginalOracle, IMAGE_SHA256
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create
from check_source_control_compositor_native import expand_native_budget
from export_animations import local_channels
from inspect_clips import inspect


def run():
    folder=_project_path(Path('build/ads-native-fire-20261006')); output=folder/'random-layer-source-proof.json'
    inventory={w['weapon']:w for w in read(folder/'control-all-weapons/summary.json')['weapons']}
    remaining=read(folder/'remaining-fire-layers.json')['weapons']
    decoder=ActionChannelDecoder(OriginalOracle()); curves={}; effects={}; weapons=[]
    for item in remaining:
        routes=[r for r in item['layers'] if r.get('name')=='E4E61EE3']
        if not routes:continue
        root=_project_path(Path(inventory[item['weapon']]['root'])); assets=ActivityAssets(root)
        params=read(_project_path(root/'converted/source_animation_parameters.json'))['parameters']
        rows=[];runtime=None
        for route in routes:
            base=route['base']; layer=route['layer']; node=layer['selected_node']; tag=node['clip']
            base_raw=assets.load(base); extra_raw=assets.load(tag); head=inspect(extra_raw,tag)
            row=dict(action=route['action'],base=base,base_sha256=sha(base_raw),layer=tag,
                     layer_sha256=sha(extra_raw),layer_id=layer['layer_id'],composition_mode=head['composition_mode_raw'],
                     weight=node['weight_parameter'],time=node['time_parameter'])
            event=[e for e in clip_events(base_raw,base) if e['hash64']=='BD9C9A834E440000']
            row['owned_frame_zero_events']=[e for e in event if e['frame']==0]
            weight=params[node['weight_parameter']]
            if weight['status']=='action_input':
                desc=describe(base_raw,base); name=weight['input_hash']
                if name in desc['names']:
                    identity=f'{sha(base_raw)}:{name}'
                    if identity not in curves:
                        frames=[i/4 for i in range((desc['frames']-1)*4+1)]
                        values=[decoder.sample(base_raw,desc,t)[name] for t in frames]
                        for i in (0,len(frames)//2,len(frames)-1):
                            if decoder.lookup(base_raw,desc,name,frames[i]/desc['frames'])!=values[i]:
                                raise AssertionError('Original action lookup disagrees with original named curve decoder')
                        linear_error=0.;linear_checks=0
                        for i in range(len(frames)-1):
                            for fraction in (.25,.5,.75):
                                actual=decoder.sample(base_raw,desc,frames[i]+fraction*.25)[name]
                                expected=[x+(y-x)*fraction for x,y in zip(values[i],values[i+1])]
                                linear_error=max(linear_error,max(abs(x-y) for x,y in zip(actual,expected)));linear_checks+=1
                        endpoint=decoder.lookup(base_raw,desc,name,1.)
                        if endpoint!=values[-1] or linear_error>1e-6:
                            raise AssertionError('Named curve needs denser sampling or different endpoint handling')
                        curves[identity]=dict(clip=base,input_hash=name,sha256=sha(base_raw),frames=desc['frames'],
                            sample_frames=frames,values=values,lookup_time='action_normalized_phase * source_frame_count',
                            functions=['0104F1F0','01050BD0','01046C30'],native_lookup_executed=True,
                            normalized_phase_one_value=endpoint,linear_interpolation_probe_count=linear_checks,
                            maximum_linear_interpolation_error=linear_error)
                    row['action_weight_curve']=identity
                else:row['missing_action_weight_hash']=name
            key=tuple([assets.discovery['control']['tag'],assets.discovery['skeleton']['tag'],sha(base_raw),sha(extra_raw)])
            key=':'.join(key)
            if key not in effects:
                resources=assets.discovery
                runtime=LatestRuntime(_project_path(root/'source/player_motion'),resources['control']['tag'],resources['skeleton']['tag'],
                                      _project_path(Path('E:/A1/fallen/blockbench_native_animation/recipe')))
                expand_native_budget(runtime)
                stack=create(runtime,assets.load(resources['control']['tag']),{base:base_raw,tag:extra_raw})
                base_head=inspect(base_raw,base); rig=read(_project_path(root/'converted/rig.json'))
                root_name=rig['bone_names'][str(next(b['index'] for b in rig['source'] if b['parent']==-1))]
                def evaluate(fraction=None):
                    stack.begin();stack.append(0,1.,[(base,.25*(base_head['frames']-1),1.)])
                    if fraction is not None:stack.append(layer['layer_id'],1.,[(tag,fraction*(head['frames']-1),1.)])
                    stack.finalize();pose=runtime.evaluate(stack.evaluate())
                    channels,_,_=local_channels(np.asarray([pose]),runtime.skeleton_rows,rig,2)
                    bone=channels[root_name]
                    return np.asarray(bone['position'][0]),Rotation.from_euler('xyz',bone['rotation'][0],degrees=True)
                bp,bq=evaluate();samples=[]
                for index in range(19):
                    phase=index/19.;p,q=evaluate(phase)
                    samples.append(dict(random_choice=index,phase=phase,position_delta_model_units=(p-bp).tolist(),
                                        rotation_delta_degrees=(bq.inv()*q).as_euler('xyz',degrees=True).tolist()))
                effects[key]=dict(weapon_example=item['weapon'],root=root_name,base_phase=.25,layer_weight_probe=1.,
                    source_rig_control=resources['control']['tag'],source_rig_skeleton=resources['skeleton']['tag'],
                    potential_effect_not_runtime_amplitude=True,original_compositor_and_rig_executed=True,samples=samples,
                    maximum_position_delta_model_units=max(float(np.linalg.norm(s['position_delta_model_units'])) for s in samples),
                    maximum_rotation_delta_degrees=max(float(np.linalg.norm(s['rotation_delta_degrees'])) for s in samples))
                del stack,runtime;runtime=None;gc.collect()
            row['effect_probe']=key
            rows.append(row)
        weapons.append(dict(weapon=item['weapon'],root=str(root),routes=rows))
        write(output,dict(schema=1,complete=False,native_image_sha256=IMAGE_SHA256,weapons=weapons,
                          action_curves=curves,effect_probes=effects,runtime_installed=False))
        print(item['weapon'],len(rows),flush=True)
    result=dict(schema=1,complete=True,native_image_sha256=IMAGE_SHA256,weapons=weapons,
                action_curves=curves,effect_probes=effects,runtime_installed=False)
    write(output,result);return result


if __name__=='__main__':run()
