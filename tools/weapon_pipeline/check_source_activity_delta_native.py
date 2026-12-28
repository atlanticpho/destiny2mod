"""Measure whether one original control layer factors into a bone delta.

This is a bounded factorization audit, not permission to add independent
position channels. Every source sample is composed before the original FK.
"""
import argparse
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_activity_layers import ActivityAssets
from source_motion import read,write
from inspect_clips import inspect
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create
from export_animations import local_channels,JSON_REFLECTION
from assemble_source_player import resolve_roles


def audit(root,oracle):
    root=Path(root);a=ActivityAssets(root);d=a.discovery
    rt=LatestRuntime(root/'source/player_motion',d['control']['tag'],d['skeleton']['tag'],Path(oracle))
    plan=a.plan('iron_sight_fire',4);base=plan['clip']
    layer=next(l['selected_node']['clip'] for l in plan['layers'] if l['layer_id']==15)
    sources={t:a.load(t) for t in (base,layer)}
    stack=create(rt,a.load(d['control']['tag']),sources)
    rig=read(root/'converted/first_person/rig.json')
    roles=resolve_roles(rt.skeleton_rows,rig['source'])
    base_frames=inspect(sources[base],base)['frames']-1
    layer_frames=inspect(sources[layer],layer)['frames']-1
    samples=[];keys=[]
    for base_phase in (0.,.25,.5,.75,1.):
        for weight in (0.,.5,1.):
            for layer_phase in (0.,.25,.5,.75,1.):
                stack.begin();stack.append(0,1.,[(base,base_phase*base_frames,1.)])
                stack.append(15,weight,[(layer,layer_phase*layer_frames,1.)]);stack.finalize()
                samples.append(rt.evaluate(stack.evaluate()))
                keys.append((base_phase,weight,layer_phase))
    channels,error,_=local_channels(np.asarray(samples),rt.skeleton_rows,rig,roles['camera'])
    indices={k:i for i,k in enumerate(keys)};rows=[]
    for bone,c in channels.items():
        rotations=Rotation.from_euler('xyz',c['rotation'],degrees=True).as_matrix()
        response={};relative={};position={};post_translation={};maximum_rotation=0.
        for i,(base_phase,weight,phase) in enumerate(keys):
            j=indices[(base_phase,0.,0.)]
            zero=indices[(base_phase,weight,0.)]
            delta=rotations[j].T@rotations[i]
            relative[(base_phase,weight,phase)]=delta
            position[(base_phase,weight,phase)]=c['position'][i]-c['position'][j]
            # Full local-matrix post-delta translation, not a world-space
            # translation shortcut. The constant local rest pivot cancels.
            post_translation[(base_phase,weight,phase)]=np.linalg.solve(
                rotations[j]@np.diag(c['scale'][j]),
                JSON_REFLECTION@(c['position'][i]-c['position'][j]))
            response[(base_phase,weight,phase)]=c['position'][i]-c['position'][zero]
            maximum_rotation=max(maximum_rotation,float(Rotation.from_matrix(delta).magnitude()))
        position_variance=max(float(np.linalg.norm(v-position[(0.,w,p)]))
                              for (b,w,p),v in position.items())
        rotation_variance=max(float(Rotation.from_matrix(relative[(0.,w,p)].T@v).magnitude())
                              for (b,w,p),v in relative.items())
        post_variance=max(float(np.linalg.norm(v-post_translation[(0.,w,p)]))
                          for (b,w,p),v in post_translation.items())
        linear_error=max(float(np.linalg.norm(response[(b,.5,p)]-.5*response[(b,1.,p)]))
                         for b in (0.,.25,.5,.75,1.) for p in (0.,.25,.5,.75,1.))
        rows.append(dict(bone=bone,max_local_rotation_delta_radians=maximum_rotation,
            phase0_layer_delta_model_units=position[(0.,1.,0.)].tolist(),
            phase1_layer_delta_model_units=position[(0.,1.,1.)].tolist(),
            delta_variation_across_base_phase_model_units=position_variance,
            post_delta_translation_variation_model_units=post_variance,
            delta_rotation_variation_across_base_phase_radians=rotation_variance,
            half_weight_linearity_error_model_units=linear_error))
    return dict(base_clip=base,layer_clip=layer,samples=len(samples),
        original_control_compositor_and_fk_executed=True,runtime_roundtrip_error=error,
        all_weapon_guarantee=False,bones=rows,
        warning='Factorization is measured only for this base and this layer; source order and other layers remain required')


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--oracle',required=True)
    p.add_argument('--output',required=True);args=p.parse_args()
    report=audit(args.root,args.oracle);write(args.output,report)
    print([(b['bone'],b['delta_variation_across_base_phase_model_units'],b['delta_rotation_variation_across_base_phase_radians']) for b in report['bones']])
