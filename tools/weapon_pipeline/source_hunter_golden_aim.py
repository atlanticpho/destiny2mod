"""Golden own-category sprint's actual ADC2 complete-pose coordinate grid."""
import argparse
import copy
import hashlib
from pathlib import Path
import struct
import sys

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),
             str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from source_hunter_golden_export import DEFAULT,GoldenExporter,IMAGE,BOOTSTRAP
from catalog_body_actions import read,write,digest
from source_activity_phase import phase_at_source_frame,clip_duration
from source_layer_driver import advance
from current_pose_space import sample as pose_space_sample,authored_mode
from source_super_route_composition import Routes
from source_super_dynamic_aim import bind_dynamic
from inspect_clips import inspect
from trace_action_graph import typed


def run():
    source=DEFAULT/'activation-converted';out=DEFAULT/'dynamic-aim'
    exporter=GoldenExporter(source,IMAGE,BOOTSTRAP,publish_contacts=False)
    clip='super_layered/solar_375052468_row_1492'
    old=read(DEFAULT/'converted/assets/destiny2mod/guardian_animations'/(clip+'.json'))
    plan=old['source_route'];secondary=next(s for s in plan['secondary_layers']if s.get('node_offset')==102456)
    handle=Routes().secondary_clip(656)
    if (old['source_bank_row']!=1492 or plan['route_index']!=978
        or old['source_clip']!='80A8B51E' or handle['clip']!='80A8ADC2'
        or secondary['vector_parameter']!='1:61' or secondary['input_kind']!=3
        or secondary['pool_rows']!=[dict(bank_row=656,weight=1.)]):
        raise ValueError('Golden actual sprint row/secondary-handle selection changed')
    primary=exporter.decoder.read_raw('80A8B51E');aim=exporter.decoder.read_raw('80A8ADC2')
    header=inspect(primary,'80A8B51E')
    if header['frames']!=17 or authored_mode(aim)!=1:raise ValueError('Golden original sprint/aim coordinate domain changed')
    at=0x50+struct.unpack_from('<q',aim,0x50)[0]
    coordinates=[struct.unpack_from('<2f',aim,q)for q in typed(aim,at,8,0x80808B3F)]
    axis=[point[0]for point in coordinates]
    if len(axis)!=5 or axis[2]!=0 or axis!=sorted(set(axis))or any(point[1]!=0 for point in coordinates):
        raise ValueError('Golden aim source must own the admitted five-knot domain')
    selections=[pose_space_sample(exporter.vm,aim,point)for point in coordinates]
    for index,selected in enumerate(selections):
        if selected['samples']!=[dict(frame=index,weight=1.)]:raise ValueError('Golden source knot does not select itself')
    midpoints=[]
    for index in range(4):
        selected=pose_space_sample(exporter.vm,aim,[(axis[index]+axis[index+1])/2,0.])
        weights={row['frame']:row['weight']for row in selected['samples']}
        if set(weights)!={index,index+1}or any(abs(weight-.5)>1e-6 for weight in weights.values()):
            raise ValueError('Golden original coordinate interpolation changed')
        midpoints.append(selected)
    overlays={row['source_clip']:exporter.decoder.read_raw(row['source_clip'])for row in plan['layers']}
    contacts,proof=exporter.contacts('super_375052468',old['source_base'])
    poses=[[]for _ in axis]
    for frame in range(header['frames']):
        controls=exporter.vm.sample(primary,exporter.decoder.rig,float(frame))[0]
        progress=phase_at_source_frame(float(frame),primary,duration_scale=plan['duration_scale'])
        for layer in sorted(plan['layers'],key=lambda value:value['id']):
            if layer['effective_weight']!=1 or layer['clock']['mode']!=2 or layer['clock']['parameter']!='0:111':
                raise ValueError('Golden sprint actual primary layer weight/clock changed')
            raw=overlays[layer['source_clip']]
            time=min(inspect(raw,layer['source_clip'])['frames']-1,
                advance(layer['clock'],0,clip_duration(raw),0,new=True,parameter=progress)*30)
            if exporter.vm.build(raw,time):raise ValueError('Golden primary overlay adds uncombined auxiliary jobs')
            controls=exporter.vm.sample(raw,exporter.decoder.rig,time,initial=controls,weight=1.)[0]
        for index,selected in enumerate(selections):
            if any(exporter.vm.build(aim,row['frame'])for row in selected['samples']):
                raise ValueError('Golden pose-space overlay adds uncombined auxiliary jobs')
            combined=exporter.vm.sample_weighted(aim,exporter.decoder.rig,selected['samples'],initial=controls,weight=1.)[0]
            objects=exporter.decoder.vm.solve(combined)[0]
            completed=exporter.completed_pose(primary,float(frame),objects,contacts)[0]
            poses[index].append(completed)
        print('GOLDEN_DYNAMIC_AIM',frame,header['frames'],flush=True)
    times=np.arange(header['frames'])*20/30
    tracks=[exporter.tracks(np.array(values),times,True)for values in poses]
    channels=list(old['tracks'])
    if any(set(track)!=set(channels)for track in tracks):raise ValueError('Golden dynamic output channel contract changed')
    neutral=max(float(np.abs(np.array(tracks[2][name])-np.array(old['tracks'][name])).max())for name in channels)
    if neutral!=0:raise ValueError('Golden actual neutral source route changed; do not overwrite')
    values=np.empty((len(times),len(axis),len(channels),3),dtype='<f4')
    for knot in range(5):
        for channel,name in enumerate(channels):values[:,knot,channel,:]=np.array(tracks[knot][name])[:,1:]
    payload=values.tobytes();sha=hashlib.sha256(payload).hexdigest();relative='native/super_motion/'+sha+'.bin'
    target=out/'assets/destiny2mod'/relative;target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(payload)
    program=Routes().program['parameters'];contracts=read(DEFAULT/'converted/guardian_super_motion_routes.additions.json')
    additions={}
    for inventory in(375052468,375052469):
        name=f'super_layered/solar_{inventory}_row_1492';contract=copy.deepcopy(contracts['clips'][name])
        dynamic=dict(schema=1,kind='completed_solar_aim_grid',inventory_hash=inventory,
            bank_row=1492,route_index=978,primary_clip='80A8B51E',aim_clip='80A8ADC2',
            source_node_offset=102456,source_handle=handle,
            primary_source_sha256=hashlib.sha256(primary).hexdigest(),
            primary_layer_source_sha256=hashlib.sha256(overlays[plan['layers'][0]['source_clip']]).hexdigest(),
            primary_layer_sources=[dict(id=layer['id'],clip=layer['source_clip'],sha256=hashlib.sha256(overlays[layer['source_clip']]).hexdigest())for layer in plan['layers']],
            source_sha256=hashlib.sha256(aim).hexdigest(),resource='destiny2mod:'+relative,sha256=sha,
            points=85,time_ticks=times.tolist(),aim_coordinates=axis,channels=channels,neutral_index=2,
            parameter_program=dict(parameters={key:program[key]for key in('1:60','1:61')}),
            complete_source_stack_before_rig_aux_ik=True,neutral_matches_installed_source_exactly=True,
            source_layer_order=[layer['id']for layer in plan['layers']]+[32],source_clamp=[axis[0],axis[-1],0.,0.],
            original_coordinate_sampling='003E0870 mode1; actual five authored knots and four interval midpoints verified',
            mc_input_adapter='actual player view angular history in seconds; original division10/XY swap/filter shared body source producer',
            mc_output_adapter='completed source output knot blend; native nonlinear IK is not rerun between knots',
            source_socket=proof,client_verified=False)
        bind_dynamic(contract,dynamic);additions[name]=contract
    write(out/'guardian_super_motion_routes.dynamic_additions.json',dict(clips=additions))
    write(out/'conversion-receipt.json',dict(source_row=1492,source_route=978,source_category='64A7DE8C',
        binary=str(target),sha256=sha,bytes=len(payload),neutral_source_error=neutral,
        source_sampler_knots=selections,source_sampler_midpoints=midpoints,
        original_primary_layers=[layer['source_clip']for layer in plan['layers']],
        source_provenance=exporter.decoder.provenance,integrated=False,client_verified=False))
    print('GOLDEN_DYNAMIC_COMPLETE',sha,len(payload),flush=True)


def iron_sight(out):
    """Export the actual Golden layer47 with its own completed grip contacts.

    This is the existing body's ADS delta adapter, not the hidden hotbar gun's
    aim profile and not a replacement for the separately recovered sprint grid.
    """
    assets=ROOT/'src/main/resources/assets/destiny2mod'
    routes=read(assets/'guardian_super_motion_routes.json')
    owned={name:row for name,row in routes['clips'].items()
           if row.get('inventory_hash') in (375052468,375052469)}
    admitted=[]
    for name,row in owned.items():
        layers=[layer for layer in row['layers'] if layer.get('id')==47]
        if not layers:continue
        if len(layers)!=1:raise ValueError('Ambiguous Golden iron_sight_offset '+name)
        layer=layers[0]
        if (layer['source_clip']!='80A8A724' or layer['weight_parameter']!='1:15'
            or layer['clock']['mode']!=2 or layer['clock']['parameter']!='1:19'):
            raise ValueError('Golden original ADS source route changed '+name)
        admitted.append(name)
    if len(admitted)!=30:raise ValueError('Golden ADS requires all30 own ground/air routes')
    source=DEFAULT/'activation-converted'
    exporter=GoldenExporter(source,IMAGE,BOOTSTRAP,publish_contacts=False)
    base=exporter.decoder.read_raw('80A8A62E');aim=exporter.decoder.read_raw('80A8A724')
    if aim[0x181]!=1:raise ValueError('Golden ADS is no longer an additive source clip')
    controls=exporter.vm.sample(base,exporter.decoder.rig,0.)[0]
    standing=owned['super_layered/solar_375052468_row_36']
    for layer in standing['layers']:
        if layer['id']==47:continue
        if layer['effective_weight']!=1 or layer['clock']['parameter']!='0:111':
            raise ValueError('Golden standing reference needs a newly recovered source clock')
        raw=exporter.decoder.read_raw(layer['source_clip'])
        controls=exporter.vm.sample(raw,exporter.decoder.rig,0.,initial=controls,weight=1.)[0]
    contacts,socket=exporter.contacts('super_375052468','80A8A62E')
    objects,_=exporter.decoder.vm.solve(controls)
    reference,_=exporter.completed_pose(base,0.,objects,contacts)
    header=inspect(aim,'80A8A724');poses=[]
    for frame in range(header['frames']):
        current=exporter.vm.sample(aim,exporter.decoder.rig,float(frame),initial=controls)[0]
        objects,_=exporter.decoder.vm.solve(current)
        completed,_=exporter.completed_pose(aim,float(frame),objects,contacts)
        poses.append(completed)
    times=np.arange(len(poses))*20/30
    clip='hunter_golden/native_245114_iron_sight_80a8a724'
    common=dict(schema=1,rig='blockbench_local_v2',interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
                source_actor='80C304B0',inventory_hashes=[375052468,375052469],source_socket=socket,
                source_image_sha256=exporter.decoder.native.sha256,source_composition=True,native_auxiliary_math=True,
                source_version='245114.26.10.13.2000.v500_live.main',client_tested=False)
    target=out/'assets/destiny2mod/guardian_animations'/(clip+'.json')
    ref=target.with_name(target.stem+'_reference.json')
    write(target,dict(common,length_ticks=max(1,int(np.ceil(times[-1]))),source_clip='80A8A724',
        source_sha256=hashlib.sha256(aim).hexdigest(),source_base='80A8A62E',
        tracks=exporter.tracks(np.array(poses),times,True)))
    write(ref,dict(common,length_ticks=1,source_clip='80A8A62E',
        tracks=exporter.tracks(reference[None,...],np.array([0.]),True)))
    ordinary=read(assets/'guardian_weapon_aim.json')['parameter_program']
    keys=('1:14','1:15','1:17','1:18','1:19','1:215')
    if (ordinary['parameters']['1:17']['property_hash']!='43A361CE'
        or ordinary['parameters']['1:215']['engine_kind_raw']!=10):
        raise ValueError('Original body ADS input program changed')
    for key in keys:
        if any(dep not in keys for dep in ordinary['parameters'][key]['dependencies']):
            raise ValueError('Golden ADS parameter dependency is absent '+key)
    layer=next(layer for layer in standing['layers']if layer['id']==47)
    write(out/'assets/destiny2mod/native_skills/hunter/golden_gun/aim.json',dict(schema=1,
        actor='80C304B0',held_actor='80C2E045',category='64A7DE8C',source_clip='80A8A724',
        clip=clip,reference=clip+'_reference',sha256=digest(target),reference_sha256=digest(ref),
        end_ticks=float(times[-1]),weight_parameter='1:15',clock=layer['clock'],source_routes=sorted(admitted),
        parameter_program=dict(parameters={key:ordinary['parameters'][key]for key in keys}),
        mc_input_adapter='own Golden local or server-synchronized ADS; body-relative view yaw/pitch in source radians',
        mc_output_adapter='completed original ADS deltas over current locomotion/action; existing two-segment palm fit',
        native_actor_input_producer_recovered=False,client_tested=False))
    print('GOLDEN_IRON_SIGHT',len(admitted),len(poses),target,flush=True)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--iron-sight-out',type=Path)
    args=parser.parse_args()
    if args.iron_sight_out:iron_sight(args.iron_sight_out)
    else:run()
