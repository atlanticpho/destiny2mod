"""Classify the four source Thruster trajectories against native bind anatomy.

This is a read-only source classification, not another animation replay/test or
an assertion that native source units equal MC blocks or native gameplay timing.
"""
import argparse,json
from pathlib import Path
from collect_named_melee_actions import ROOT,EV,ref,save
import numpy as np
from trace_player import resource
from current_control_codec import parse_clip,evaluate
from decode_current_auxiliary_motion import parse_independent_type2


def fnv(s):
    h=2166136261
    for c in s.encode():h=((h*16777619)&0xffffffff)^c
    return h


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--routes',type=Path,required=True);ap.add_argument('--conversion',type=Path,required=True);ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    routes=json.loads(a.routes.read_bytes());converted=json.loads(a.conversion.read_bytes())
    pose=EV/'current_primary_solver_followup/80A8A9F9.conditional_primary_source_poses.npz'
    with np.load(pose,allow_pickle=False) as z:bind=z['source_object_bind_xyzw_xyzs'].copy();hashes=z['source_name_hashes_u32'].copy()
    def p(name):
        ids=np.flatnonzero(hashes==fnv(name));assert len(ids)==1;return bind[ids[0],4:7].astype(float)
    eye=(p('b_l_eye')+p('b_r_eye'))/2-p('b_head')
    toe=(p('b_l_toe')+p('b_r_toe')-p('b_l_foot')-p('b_r_foot'))/2
    left=p('b_l_upperarm')-p('b_r_upperarm');up=p('b_head')-p('b_pelvis')
    assert eye[0]>0 and toe[0]>0 and left[1]>0 and up[2]>0
    mapping={'52086F6E':('forward',174,[1,0,0]),'55C7FD0C':('back',175,[-1,0,0]),'478E8886':('left',176,[0,1,0]),'F8217445':('right',177,[0,-1,0])}
    rows=[]
    for r in routes['routes']:
        raw=Path(r['clip_source']['path']).read_bytes();assert ref(r['clip_source']['path'])==r['clip_source']
        clip=parse_clip(raw);aux=parse_independent_type2(raw,resource(raw,0x60)[1],clip['frames'])
        track,=[t for t in aux['tracks'] if t['component']=='translation']
        frames=np.arange((clip['frames']-1)*2+1,dtype=float)*.5
        xyz=np.stack([evaluate(track,t,clip['frames']) for t in frames]).astype(float);delta=xyz-xyz[0]
        name,action,axis=mapping[r['action_key']];axis=np.array(axis,dtype=float);scalar=delta@axis
        residual=delta-scalar[:,None]*axis
        assert scalar[-1]>0 and np.abs(residual).max()<1e-6 and np.diff(scalar).min()>-1e-5
        ci,=[c for c in converted['clips'] if c['name']=='native_245048_'+r['runtime_slug']+'_'+r['clip_hash'][-4:].lower()]
        runtime=Path(ci['runtime']['path']);runtime_data=json.loads(runtime.read_bytes())
        curve=out/(r['clip_hash']+'.source_anatomical_curve.json')
        save(curve,dict(source_version=routes['source_version'],source_clip=r['clip_hash'],anatomical_direction=name,source_axis=axis.tolist(),
            source_unit='unconfirmed; original values retained',application='source evidence only; existing MC authoritative movement unchanged',
            samples=[dict(source_frame=float(f),source_translation_xyz=v.tolist(),source_axis_delta=float(d)) for f,v,d in zip(frames,xyz,scalar)]))
        rows.append(dict(action=action,source_key=r['action_key'],source_clip=r['clip_hash'],MC_direction=name,source_axis=axis.tolist(),
            source_frames=clip['frames'],source_displacement_delta=delta[-1].tolist(),source_signed_distance=float(scalar[-1]),
            native_source_anatomical_direction_confirmed=True,original_world_dispatch_verified=False,
            runtime=ref(runtime),runtime_name=runtime.stem,duration_ticks=runtime_data['length_ticks'],
            source_contract=ci.get('source_contract'),curve=ref(curve)))
    save(out/'anatomical_direction_record.json',dict(status='native_thruster_four_anatomical_directions_resolved',tool=ref(__file__),routes=ref(a.routes),conversion=ref(a.conversion),
        source_version=routes['source_version'],source_bind=ref(pose),basis=dict(forward=[1,0,0],left=[0,1,0],up=[0,0,1],
            eye_minus_head=eye.tolist(),toe_minus_foot=toe.tolist(),left_upperarm_minus_right=left.tolist(),head_minus_pelvis=up.tolist()),
        variants=rows,source_phase=None,native_event_times_verified=False,game_executed=False,compiled=False))
    print(json.dumps(dict(variants=rows),ensure_ascii=False))


if __name__=='__main__':main()
