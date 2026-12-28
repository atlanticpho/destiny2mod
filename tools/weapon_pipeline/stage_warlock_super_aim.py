"""Daybreak row1458: its own complete source output at five authored aim knots."""
import argparse
import hashlib
import struct
import sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from catalog_body_actions import read,write
from export_catalog_body_actions import Exporter
from source_super_route_composition import Routes
from source_activity_phase import phase_at_source_frame,clip_duration
from source_layer_driver import advance
from current_pose_space import sample as sample_space,authored_mode
from trace_action_graph import typed


def run(source,out,image,bootstrap):
    old=read(source/'guardian_animations/warlock/daybreak_row_1458.json');plan=old['source_route']
    if (plan['bank_row'],plan['route_index'],old['source_clip'])!=(1458,956,'80A8AA56'):
        raise ValueError('Foreign Daybreak sprint source')
    out.mkdir(parents=True,exist_ok=True)
    exporter=Exporter(source,image,bootstrap,publish_contacts=False)
    raw=exporter.decoder.read_raw('80A8AA56');aim=exporter.decoder.read_raw('80A8ADC2')
    if authored_mode(aim)!=1:raise ValueError('Own aim coordinate mode changed')
    handle=Routes().secondary_clip(656)
    if handle!=dict(handle_index=656,hash64='C5FC38ED61290000',clip='80A8ADC2'):
        raise ValueError('Own secondary handle changed')
    node=next(s for s in plan['secondary_layers'] if s['node_offset']==102456)
    if node['vector_parameter']!='1:61' or node['id']!=32 or node['literal_weight']!=1:
        raise ValueError('Own source aim layer changed')
    at=0x50+struct.unpack_from('<q',aim,0x50)[0]
    xy=[struct.unpack_from('<2f',aim,a) for a in typed(aim,at,8,0x80808B3F)]
    axis=[p[0] for p in xy]
    if len(axis)!=5 or axis[2]!=0 or axis!=sorted(set(axis)) or any(y!=0 for x,y in xy):
        raise ValueError('Own authored coordinate domain changed')
    selected=[sample_space(exporter.vm,aim,p) for p in xy]
    for i,s in enumerate(selected):
        if s['samples']!=[dict(frame=i,weight=1.)]:raise ValueError('Own authored coordinate knot changed')
    midpoint=[]
    for i in range(4):
        result=sample_space(exporter.vm,aim,[(axis[i]+axis[i+1])/2,0.])
        weights={s['frame']:s['weight'] for s in result['samples']}
        if set(weights)!={i,i+1} or any(abs(w-.5)>1e-6 for w in weights.values()):
            raise ValueError('Own source interval is not linear')
        midpoint.append(result)
    contacts,evidence=exporter.contacts('super_2274196886',old['source_base'])
    poses=[[] for _ in axis];frames=struct.unpack_from('<H',raw,0x140)[0]
    if frames!=17:raise ValueError('Own source sprint frame domain changed')
    for frame in range(frames):
        stack=[dict(layer_id=0,weight=1.,sources=[dict(clip=raw,frame=float(frame),weight=1.)])]
        phase=phase_at_source_frame(float(frame),raw,duration_scale=plan['duration_scale'])
        for layer in plan['layers']:
            if layer['effective_weight']<=0:continue
            if layer['clock']['mode']!=2 or layer.get('clock_input_binding') is None:
                raise ValueError('Independent source clock requires separate integration')
            lr=exporter.decoder.read_raw(layer['source_clip'])
            tick=min(struct.unpack_from('<H',lr,0x140)[0]-1,advance(layer['clock'],0,clip_duration(lr),0,new=True,parameter=phase)*30)
            stack.append(dict(layer_id=layer['id'],weight=layer['effective_weight'],sources=[dict(clip=lr,frame=tick,weight=1.)]))
        for i,s in enumerate(selected):
            layers=stack+[dict(layer_id=32,weight=1.,sources=[dict(clip=aim,frame=k['frame'],weight=k['weight']) for k in s['samples']])]
            controls,composition=exporter.vm.sample_stack(exporter.decoder.rig,layers)
            before,_=exporter.decoder.vm.solve(controls)
            owner=exporter.vm.compose_target(before[exporter.parent],exporter.locator);targets={}
            for auxiliary in exporter.vm.build_stack(layers):
                parent,space,flags,key=struct.unpack_from('<hBBI',auxiliary,16)
                if space==3 and (space,key) in contacts:targets[(space,key)]=(exporter.vm.compose_target(owner,contacts[(space,key)]),-1)
                elif space==0 and key in exporter.body_sockets:
                    local,bone=exporter.body_sockets[key];targets[(space,key)]=(exporter.vm.compose_target(before[bone],local),bone)
                else:raise ValueError(f'Unbound own auxiliary target {space}:{key:08X}')
            pose,aux=exporter.vm.solve_stack(layers,before,targets,preserve_bone=exporter.parent,first_person=False)
            poses[i].append(pose)
        print('DAYBREAK_AIM_COMPLETE_FRAME',frame,'/',frames-1,flush=True)
    times=np.arange(frames)*20/30;tracks=[exporter.tracks(np.array(p),times,True) for p in poses]
    channels=list(old['tracks'])
    maximum=max(float(np.max(np.abs(np.array(tracks[2][key])-np.array(old['tracks'][key])))) for key in channels)
    write(out/'neutral-comparison.json',dict(maximum_absolute_difference=maximum,exact=maximum==0))
    if maximum!=0:raise ValueError('Neutral complete pose changed; preserve both results')
    values=np.empty((17,5,len(channels),3),dtype='<f4')
    for i in range(5):
        for c,key in enumerate(channels):values[:,i,c,:]=np.array(tracks[i][key])[:,1:]
    payload=values.tobytes();sha=hashlib.sha256(payload).hexdigest();relative='native/super_motion/'+sha+'.bin'
    path=out/relative;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(payload)
    parameters=Routes().program['parameters']
    dynamic=dict(schema=1,kind='completed_solar_aim_grid',inventory_hash=2274196886,bank_row=1458,route_index=956,
        primary_clip='80A8AA56',aim_clip='80A8ADC2',source_node_offset=102456,source_handle=handle,
        primary_source_sha256=hashlib.sha256(raw).hexdigest(),source_sha256=hashlib.sha256(aim).hexdigest(),
        resource='destiny2mod:'+relative,sha256=sha,points=85,time_ticks=times.tolist(),aim_coordinates=axis,
        channels=channels,neutral_index=2,parameter_program=dict(parameters={k:parameters[k] for k in ('1:60','1:61')}),
        complete_source_stack_before_rig_aux_ik=True,neutral_matches_installed_source_exactly=True,
        source_socket=evidence,source_layer_order=[0]+[l['id'] for l in plan['layers'] if l['effective_weight']>0]+[32],
        remaining_inputs=[p for p in old['remaining_inputs'] if p['kind']!='unrecovered_route'],
        mc_input_adapter='Actual MC view direction history in seconds, original angular filter/clamp; not D2 live input replay.',
        mc_output_adapter='Interpolate completed source-output knots; source nonlinear IK is not reexecuted between grid knots.',
        client_verified=False)
    write(out/'daybreak_aim.json',dynamic)
    write(out/'receipt.json',dict(source_points=85,payload_sha256=sha,neutral_exact=True,source_knots=selected,
        source_midpoints=midpoint,source_provenance=exporter.decoder.provenance,installed=False,client_verified=False))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for k in ('source','out','image','bootstrap'):p.add_argument('--'+k,type=Path,required=True)
    a=p.parse_args();run(a.source,a.out,a.image,a.bootstrap)
