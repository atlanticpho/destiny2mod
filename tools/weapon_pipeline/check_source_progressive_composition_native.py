"""Compare complete native hip/ADS same-layer composition with bone operators."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation,Slerp
from source_motion import read,write
from source_activity_layers import ActivityAssets,ActivityComposer
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create
from export_animations import local_channels,JSON_REFLECTION
from assemble_source_player import resolve_roles


def matrix_channels(poses,rt,rig):
    channels,_,_=local_channels(np.array([poses]),rt.skeleton_rows,rig,resolve_roles(rt.skeleton_rows,rig['source'])['camera'])
    result={}
    for name,c in channels.items():
        m=np.eye(4);m[:3,:3]=Rotation.from_euler('xyz',c['rotation'][0],degrees=True).as_matrix()*c['scale'][0]
        m[:3,3]=JSON_REFLECTION@c['position'][0];result[name]=m
    return result


def blend(a,b,t):
    if t<=0:return a.copy()
    if t>=1:return b.copy()
    out=np.eye(4);s0=np.linalg.norm(a[:3,:3],axis=0);s1=np.linalg.norm(b[:3,:3],axis=0)
    rotations=Rotation.from_matrix([a[:3,:3]/s0,b[:3,:3]/s1])
    out[:3,:3]=Slerp([0,1],rotations)(t).as_matrix()*((1-t)*s0+t*s1)
    out[:3,3]=(1-t)*a[:3,3]+t*b[:3,3];return out


def errors(expected,actual):
    result={}
    for name,a in expected.items():
        b=actual[name];s0=np.linalg.norm(a[:3,:3],axis=0);s1=np.linalg.norm(b[:3,:3],axis=0)
        result[name]=dict(position=float(np.linalg.norm(a[:3,3]-b[:3,3])),
            rotation_degrees=float(np.rad2deg(Rotation.from_matrix((a[:3,:3]/s0).T@(b[:3,:3]/s1)).magnitude())),
            scale=float(np.max(abs(s0-s1))))
    return result


def run(root,fixture,oracle,output):
    root=_project_path(Path(root));assets=ActivityAssets(root);d=assets.discovery;document=read(fixture)
    source_layers=[r for e in document['experiments'] for s in e['selected'] for r in s['stack']['layers']]
    tags={s['source'] for r in source_layers for s in r['sources']}
    rt=LatestRuntime(_project_path(root/'source/player_motion'),d['control']['tag'],d['skeleton']['tag'],_project_path(Path(oracle)))
    stack=create(rt,assets.load(d['control']['tag']),{t:assets.load(t) for t in tags})
    ActivityComposer(assets,stack,None,None,{})
    rig=read(_project_path(root/'converted/first_person/rig.json'))
    def sample(layers):
        stack.begin()
        for row in layers:
            weights=[];remaining=1.
            for source in reversed(row['sources']):
                alpha=source['sequential_alpha'];weights.append(alpha*remaining);remaining*=1-alpha
            stack.append(row['id'],row['weight'],[(r['source'],r['frame_time'],w) for r,w in zip(row['sources'],reversed(weights))])
        stack.finalize();return matrix_channels(rt.evaluate(stack.evaluate()),rt,rig)
    def layer(tag,frame,weight=1.,lid=0):
        return dict(id=lid,weight=weight,sources=[dict(source=tag,frame_time=frame,sequential_alpha=1.)])
    hip='80A8A16F';ads='80A8A179';rows=[]
    neutral={t:sample([layer(t,0.)]) for t in (hip,ads)}
    for experiment in document['experiments']:
        scope=experiment['aim_weight_fixture']
        for selected in experiment['selected']:
            layers=selected['stack']['layers'];progressive=next((r for r in layers if r['id']==15),None)
            if progressive is None:continue
            full=sample(layers);without=sample([r for r in layers if r['id']!=15]);operators=[]
            for source in progressive['sources']:
                base=ads if source['source']=='80A8ADCC' else hip
                active=sample([layer(base,0.),layer(source['source'],source['frame_time'],lid=15)])
                operators.append({name:active[name]@np.linalg.inv(neutral[base][name]) for name in active})
            combined=operators[0]
            for op,source in zip(operators[1:],progressive['sources'][1:]):
                combined={name:blend(combined[name],op[name],source['sequential_alpha']) for name in combined}
            combined={name:blend(np.eye(4),op,progressive['weight']) for name,op in combined.items()}
            predicted={name:combined[name]@without[name] for name in without}
            e=errors(full,predicted)
            rows.append(dict(scope=scope,frame=selected['frame'],original_layer=progressive,
                maximum_position=max(v['position'] for v in e.values()),
                maximum_rotation_degrees=max(v['rotation_degrees'] for v in e.values()),errors=e))
    result=dict(source_fixture=str(fixture),original_compositor_executed=True,source_hip_and_ADS_progressive_combined=True,
        matrix_operator='TRS-blend each source pre-delta in original source order; blend identity by original accumulated layer weight; pre-multiply complete previous local pose',
        tests=rows,max_position=max(r['maximum_position'] for r in rows),max_rotation_degrees=max(r['maximum_rotation_degrees'] for r in rows))
    write(output,result);print(result['max_position'],result['max_rotation_degrees']);return result


if __name__=='__main__':
    run('E:/A1/weapons/workbench/531591352/runs/794de7ba8596',
        'build/ads-fire-live-blend-20261006/activity-layers/source-dispatched-stack.json',
        'E:/A1/fallen/blockbench_native_animation/recipe',
        'build/ads-native-fire-20261006/forte-progressive-composition.json')
