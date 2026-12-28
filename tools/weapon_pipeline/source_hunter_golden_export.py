"""Export Golden Gun's selected TP body curves to isolated candidate assets.

The actual 64A7DE8C category owns the selected primary bank rows. Its AD36
contact layer is composed before the retained native rig/auxiliary/IK backend.
Actions whose FFB7 index is 65535 retain that absence and start from the same
completed Golden standing control state rather than an unrelated gun pose.
"""
import argparse
import copy
import hashlib
import json
import math
from pathlib import Path
import shutil
import struct
import sys

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),
             str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from scipy.spatial.transform import Rotation
from artifact_store import ArtifactStore
from catalog_body_actions import EV,read,write,digest
from source_activity_phase import phase_at_source_frame,clip_duration
from decode_action_selectors import fnv
from export_catalog_body_actions import Exporter
from inspect_clips import inspect
from source_layer_driver import advance
from current_pose_space import authored_mode,sample as pose_space_sample
from decode_current_auxiliary_motion import parse_independent_type2
import current_control_codec as codec
from source_super_route_composition import route_status
from trace_action_graph import typed
from trace_player import resource,u32

DEFAULT=Path('E:/destiny2mod-workspace/research/runs/hunter-skills-20261022/golden-source')
IMAGE=Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image/synthetic-image.bin')
BOOTSTRAP=IMAGE.parent/'probe.json'


def matrix(values):
    out=np.eye(4)
    out[:3,:3]=Rotation.from_quat(values[:4]).as_matrix()*values[7]
    out[:3,3]=values[4:7]
    return out


def pose(value):
    scale=np.linalg.norm(value[:3,0])
    return np.r_[Rotation.from_matrix(value[:3,:3]/scale).as_quat(),value[:3,3],scale].astype('<f4')


class GoldenExporter(Exporter):
    def contacts(self,weapon,base):
        path=DEFAULT/'held-components1/raw/80C2E042.bin'
        raw=path.read_bytes()
        kind,origin=resource(raw,24)
        if kind!=0x8080819D:
            raise ValueError('Golden held locator component differs')
        points={}
        for at in typed(raw,origin+0xB8,48,0x808081A9):
            key=u32(raw,at+40)
            if key not in (int(fnv('grip'),16),int(fnv('support'),16)):
                continue
            if key in points or u32(raw,at+36)!=0:
                raise ValueError('Golden contact must be unique and owned by rigid root')
            points[key]=(at,np.array(struct.unpack_from('<8f',raw,at)))
        if set(points)!={0x2E085C75,0x92F2F49E}:
            raise ValueError('Golden original grip/support pair absent')
        inverse=np.linalg.inv(matrix(points[0x2E085C75][1]))
        contacts={(3,key):pose(inverse@matrix(value))for key,(_,value)in points.items()}
        return contacts,dict(policy='actual_golden_actor_grip_support_in_inverse_grip_frame',
            actor='80C2E045',component=str(path),component_sha256=digest(path),
            grip_offset=points[0x2E085C75][0],support_offset=points[0x92F2F49E][0],
            source_version='245114.26.10.13.2000.v500_live.main',
            mesh_frame_contract='source model is converted into inverse native grip frame once',
            grip_object_matrix=matrix(points[0x2E085C75][1]).tolist(),
            support_object_matrix=matrix(points[0x92F2F49E][1]).tolist())


def prepare(out):
    source=DEFAULT/'body-clips1/raw'
    prior=read(DEFAULT/'old-body-receipts.json')
    (out/'raw').mkdir(parents=True,exist_ok=True)
    equivalence=[]
    for tag,row in sorted(prior.items()):
        path=source/(tag+'.bin')
        if not path.exists():path=DEFAULT/'body-extra1/raw'/(tag+'.bin')
        if not path.exists():path=DEFAULT.parent/'golden-source-245114/raw'/(tag+'.bin')
        if digest(path)!=row['sha256'] or path.stat().st_size!=row['bytes']:
            raise ValueError('245114 source is not byte-identical to frozen backend source: '+tag)
        shutil.copyfile(path,out/'raw'/(tag+'.bin'))
        equivalence.append(dict(tag=tag,current_sha256=digest(path),
                                frozen_sha256=row['sha256'],identical=True))
    write(out/'source-byte-equivalence.json',dict(schema=1,
        current_version='245114.26.10.13.2000.v500_live.main',
        decoder_source_version='245048.26.10.05.2202.v500_live.main',
        preserved_original_receipt=True,records=equivalence))
    write(out/'extraction_receipt.json',list(prior.values()))
    write(out/'body_action_bindings.json',dict(source_version='245114.26.10.13.2000.v500_live.main',profiles=[]))
    ArtifactStore().depend_on([IMAGE.parent,source,DEFAULT/'held-components1'])


def activation(out):
    """Decode the existing AD8C activation itself, preserving its action144 ID."""
    out.mkdir(parents=True,exist_ok=True);prepare(out)
    exporter=GoldenExporter(out,IMAGE,BOOTSTRAP,publish_contacts=False)
    tag='80A8AD8C';data=exporter.decoder.read_raw(tag);header=inspect(data,tag)
    contacts,socket=exporter.contacts('super_375052468','80A8A62E')
    poses=[];audits=[]
    for frame in range(header['frames']):
        controls,composition=exporter.vm.sample(data,exporter.decoder.rig,float(frame))
        objects,primary=exporter.decoder.vm.solve(controls)
        completed,aux=exporter.completed_pose(data,float(frame),objects,contacts)
        poses.append(completed)
        if frame in(0,header['frames']//2,header['frames']-1):
            audits.append(dict(frame=frame,composition=composition,primary=primary,auxiliary=aux))
    times=np.arange(header['frames'])*20/30
    clip='native_245048_priority_action_afa95a4a_ad8c'
    value=dict(schema=1,length_ticks=max(1,math.ceil(times[-1])),rig='blockbench_local_v2',
        interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
        tracks=exporter.tracks(np.array(poses),times,True),source_clip=tag,
        source_sha256=hashlib.sha256(data).hexdigest(),source_actor='80C304B0',
        source_socket=socket,source_composition=True,native_auxiliary_math=True,
        source_version='245114.26.10.13.2000.v500_live.main',
        frozen_backend_version='245048.26.10.05.2202.v500_live.main',
        source_image_sha256=exporter.decoder.native.sha256,inventory_hash=375052468,
        family_inventory_hashes=[375052468,375052469],target_view='tp',target_scope='body_partial',
        action=144,original_action_request='AFA95A4A',source_end_ticks=float(times[-1]),
        complete_clip_decoded=True,actual_item_modifier_selected=False,
        original_event_semantics_verified=False,client_tested=False,checks=audits,
        mc_adapter='existing activation144 identity and source clock; full native compositor/defaults/rig/auxiliary with actual Golden source contacts')
    path=out/'assets/destiny2mod/guardian_animations'/(clip+'.json');write(path,value)
    write(out/'activation-candidate.json',dict(clip=clip,path=str(path),sha256=digest(path),
        action=144,source_clip=tag,source_end_ticks=float(times[-1]),length_ticks=value['length_ticks']))
    print('GOLDEN_ACTIVATION',path,float(times[-1]),flush=True)


def run(out,actions_only=False):
    out.mkdir(parents=True,exist_ok=True)
    prepare(out)
    selected=read(DEFAULT/'selection/golden-selected-routes.json')
    exporter=GoldenExporter(out,IMAGE,BOOTSTRAP,publish_contacts=False)
    raw={tag:exporter.decoder.read_raw(tag)for tag in exporter.decoder.rows}
    headers={tag:inspect(value,tag)for tag,value in raw.items()if tag.startswith('80A8')}
    contacts,socket=exporter.contacts('super_375052468','80A8A62E')
    def layer_controls(row,frame):
        tag=row['source_clip'];data=raw[tag];plan=row['plan']
        controls=exporter.vm.sample(data,exporter.decoder.rig,float(frame))[0]
        if plan is None:return controls
        activity_phase=phase_at_source_frame(float(frame),data,duration_scale=plan['duration_scale'])
        for layer in sorted(plan['layers'],key=lambda value:value['id']):
            if layer['effective_weight']<=0:continue
            source=raw[layer['source_clip']];clock=layer['clock']
            if clock['mode']==1:
                raise ValueError('Golden selected route has an independent clock requiring explicit conversion')
            value=activity_phase if layer.get('clock_input_binding') else layer.get('clock_input')
            time=min(headers[layer['source_clip']]['frames']-1,
                advance(clock,0,clip_duration(source),0,new=True,parameter=value)*30)
            if exporter.vm.build(source,time):
                raise ValueError('Golden layer adds an uncombined auxiliary request')
            controls=exporter.vm.sample(source,exporter.decoder.rig,time,initial=controls,
                                        weight=layer['effective_weight'])[0]
        for layer in plan['secondary_layers']:
            if (layer['status']=='active_pose_space_consumer_not_restored'
                    and len(layer.get('secondary_handle_sources',[]))==1):
                source=layer['secondary_handle_sources'][0]['clip']
                if authored_mode(raw[source])==-1:
                    layer.update(status='disabled_by_original_missing_coordinate_data',
                        source_clip=source,mode_reader='00D79890',consumer_gate='0174FB95 ->0174FD3A',
                        original_mode_result=-1,
                        input_boundary='actual secondary source clip has no coordinate data; original consumer emits no sample')
                elif (layer['node_offset']==102456 and layer['vector_parameter']=='1:61'
                      and layer['input_kind']==3 and source=='80A8ADC2'):
                    original=pose_space_sample(exporter.vm,raw[source],[0.,0.])
                    layer.update(status='current_native_pose_space_sampled_missing_vector',
                        source_clip=source,samples=original['samples'],current_sampler=original,
                        input_boundary='original new-instance missing-vector query path; source aim_velocity producer not yet bound in this neutral candidate')
            if layer['status']=='current_native_pose_space_sampled_missing_vector':
                source=raw[layer['source_clip']]
                if any(exporter.vm.build(source,sample['frame'])for sample in layer['samples']):
                    raise ValueError('Golden source pose-space layer has uncombined auxiliary requests')
                controls=exporter.vm.sample_weighted(source,exporter.decoder.rig,
                    layer['samples'],initial=controls,weight=layer['literal_weight'])[0]
                continue
            if layer['status']not in('disabled_by_original_unavailable_weight_query',
                                     'disabled_by_original_missing_coordinate_data','original_literal_zero'):
                raise ValueError('Golden secondary route requires original current pose-space conversion')
        return controls

    standing=next(row for row in selected['ground']if row['sex']=='male'and row['stance']=='stand')['standing'][0]
    base_controls=layer_controls(standing,0)
    base_objects,_=exporter.decoder.vm.solve(base_controls)
    base_pose,_=exporter.completed_pose(raw[standing['source_clip']],0,base_objects,contacts)
    staged=out/'assets/destiny2mod/guardian_animations'
    action_rows=[]
    action_ids={'ready':186,'fire_1':187,'put_away':188}
    for action,action_id in action_ids.items():
        owned=next(a for a in selected['actions']if a['action']==action and a['sex']=='male'
                   and a['stance']=='stand'and a['phase']=='ground')['routes']
        if len(owned)!=1 or owned[0]['plan']is not None:
            raise ValueError('Golden source action absence-of-layer-route changed')
        row=owned[0];tag=row['source_clip'];data=raw[tag];frames=headers[tag]['frames']
        poses=[]
        for frame in range(frames):
            controls=exporter.vm.sample(data,exporter.decoder.rig,float(frame),initial=base_controls)[0]
            objects,_=exporter.decoder.vm.solve(controls)
            completed,_=exporter.completed_pose(data,float(frame),objects,contacts)
            poses.append(completed)
        times=np.arange(frames)*20/30
        clip='native_245114_priority_action_'+fnv(action).lower()+'_'+tag[-4:].lower()
        reference=clip+'_reference'
        value=dict(schema=1,length_ticks=max(1,math.ceil(times[-1])),rig='blockbench_local_v2',
            interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
            tracks=exporter.tracks(np.array(poses),times,True),source_clip=tag,
            source_sha256=hashlib.sha256(data).hexdigest(),source_actor='80C304B0',
            source_base=standing['source_clip'],source_base_bank_row=standing['bank_row'],
            source_base_route=standing['plan'],source_bank_row=row['bank_row'],source_route_index=65535,
            source_route_absent=True,source_socket=socket,source_composition=True,native_auxiliary_math=True,
            source_version=selected['source_version'],source_image_sha256=exporter.decoder.native.sha256,
            source_phase_contract_version=2,client_tested=False,
            mc_adapter='Golden native standing controls initialize the actual additive action; source wrist pair retargeted once')
        write(staged/(clip+'.json'),value)
        write(staged/(reference+'.json'),dict(schema=1,length_ticks=1,rig='blockbench_local_v2',
            interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
            tracks=exporter.tracks(base_pose[None,...],np.array([0.]),True),source_clip=standing['source_clip'],
            source_bank_row=standing['bank_row'],source_route=standing['plan'],source_socket=socket))
        result=dict(action=action,action_id=action_id,clip=clip,reference_clip=reference,
            source_clip=tag,source_bank_row=row['bank_row'],source_route_index=65535,
            source_end_ticks=float(times[-1]),length_ticks=value['length_ticks'],
            path=str(staged/(clip+'.json')),sha256=digest(staged/(clip+'.json')))
        action_rows.append(result)
        print('GOLDEN_ACTION',json.dumps(result),flush=True)
    write(out/'golden-action-candidates.json',dict(schema=1,source=selected['evidence'],
        actor=selected['actor'],category=selected['category'],actions=action_rows,
        integrated=False,client_verified=False))
    actions=[]
    bindings=[]
    for row in action_rows:
        actions.append(dict(action=row['action_id'],clip=row['clip'],
            duration_ticks=row['length_ticks'],target_scope='upper_body',
            source_clip=row['source_clip'],source_phase=row['action'],
            native_phase_verified=False,native_event_time_verified=False,
            source_selection='actual Golden held category64A7DE8C in Guardian action selector',
            source_bank_row=row['source_bank_row'],source_route_index=65535,
            source_route_absent=True,source_version=selected['source_version'],
            source_backend_version='245048.26.10.05.2202.v500_live.main',
            MC_composition='accepted upper body action over independent native locomotion'))
        for inventory,title in ((375052468,'黄金枪：神枪手'),(375052469,'黄金枪：死亡射击')):
            bindings.append(dict(character_class='hunter',element='solar',category='super',
                inventory_hash=inventory,title=title,action=row['action_id'],
                source_key=fnv(row['action']),MC_primary=False,native_phase_verified=False,
                item_modifier_phase_selection_verified=False))
    write(out/'guardian_native_sequence_actions.additions.json',dict(actions=actions,bindings=bindings))
    if actions_only:return

    converted={}
    contracts={}
    def export_row(row,inventory,*,period=False):
        identity=(inventory,row['bank_row'])
        if identity in converted:return converted[identity]
        tag=row['source_clip'];data=raw[tag];header=headers[tag]
        plan=copy.deepcopy(row['plan'])
        if plan is None:raise ValueError('Locomotion requires the own source route')
        request={**row,'plan':plan}
        frames=header['frames'];times=np.arange(frames)*20/30;poses=[]
        for frame in range(frames):
            controls=layer_controls(request,frame)
            objects,_=exporter.decoder.vm.solve(controls)
            completed,_=exporter.completed_pose(data,float(frame),objects,contacts)
            poses.append(completed)
        clip=f'super_layered/solar_{inventory}_row_{row["bank_row"]}'
        value=dict(schema=1,length_ticks=max(1,math.ceil(times[-1])),rig='blockbench_local_v2',
            interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
            tracks=exporter.tracks(np.array(poses),times,True),source_clip=tag,
            source_sha256=hashlib.sha256(data).hexdigest(),source_base=standing['source_clip'],
            source_actor='80C304B0',source_bank_row=row['bank_row'],source_route_index=plan['route_index'],
            source_socket=socket,source_version=selected['source_version'],
            source_image_sha256=exporter.decoder.native.sha256,source_composition=True,
            native_auxiliary_math=True,source_route=plan,source_route_status=route_status(plan),
            source_phase_contract_version=2,client_tested=False,
            mc_adapter='actual Golden category selected primary/layers; source same-frame wrist pair; accepted MC movement clock')
        write(staged/(clip+'.json'),value)
        loop=header['loop_raw'];closure=20/30 if loop==1 else 0
        result=dict(clip=clip,source_end_ticks=float(times[-1]),source_loop_raw=loop,
            loop_closure_ticks=closure,source_bank_row=row['bank_row'],source_route_index=plan['route_index'],
            source_actor='80C304B0',source_clip=tag,source_sha256=value['source_sha256'],
            native_composition=True,**route_status(plan))
        if period:result['period_ticks']=result['source_end_ticks']+closure
        converted[identity]=result
        contracts[clip]=dict(inventory_hash=inventory,bank_row=row['bank_row'],route_index=plan['route_index'],
            **route_status(plan),source_clip=tag,layers=plan['layers'],secondary_layers=plan['secondary_layers'],driver=None)
        print('GOLDEN_ROUTE',inventory,row['bank_row'],tag,frames,flush=True)
        return result

    def displacement(row):
        tag=row['source_clip'];data=raw[tag];frames=headers[tag]['frames']
        trajectory=resource(data,0x60)
        if not trajectory or trajectory[0]!=0x80808B42:raise ValueError('Golden movement has no supported original trajectory')
        decoded=parse_independent_type2(data,trajectory[1],frames)
        first=codec.evaluate(decoded['tracks'][1],0,frames)
        last=codec.evaluate(decoded['tracks'][1],frames-1,frames)
        delta=(last-first)[:2];distance=float(np.linalg.norm(delta))
        if distance<=0:raise ValueError('Golden selected locomotion has zero cycle displacement')
        return distance,float(distance/((frames-1)*20/30)),(delta/distance).tolist()

    ground_profiles=[]
    air_profiles=[]
    for inventory,name in ((375052468,'golden_marksman'),(375052469,'golden_deadshot')):
        for stance in ('stand','crouch'):
            binding=next(g for g in selected['ground']if g['sex']=='male'and g['stance']==stance)
            motions=[]
            for motion in binding['motions']:
                samples=[(sample,*displacement(sample['normal']))for sample in motion['samples']]
                normal=min(samples,key=lambda value:abs(value[2]-(.06 if stance=='crouch'else .11)))
                chosen=[(normal,'normal')]
                direction=normal[3]
                if stance=='stand'and direction[0]>.9:
                    sprint=max(samples,key=lambda value:value[2])
                    if sprint[0]['normal']['bank_row']!=normal[0]['normal']['bank_row']:
                        chosen.append((sprint,'sprint'))
                cycles=[]
                for (sample,distance,speed,vector),tier in chosen:
                    result=copy.deepcopy(export_row(sample[tier],inventory,period=True))
                    result.update(cycle_distance_blocks=distance,direction_source_forward_left=vector,
                        source_cycle_speed_blocks_per_tick=speed)
                    cycles.append(result)
                motions.append(dict(direction_source_forward_left=direction,cycles=cycles))
            key=name+('_crouch'if stance=='crouch'else'')
            ground_profiles.append(dict(context=key,standing=copy.deepcopy(export_row(binding['standing'][0],inventory,period=True)),
                motion_sets=motions,source_binding=dict(actor='80C2E045',component='80C38C75',category='64A7DE8C',
                    source_context=binding['context'],group=binding['group']),
                mc_adapter='compact normal/sprint sample tier selected by actual MC displacement; source own-category curves'))
        air_actions={}
        for action in ('double_jump','airborne','glide_activate','glide','glide_deactivate'):
            choices=next(a for a in selected['actions']if a['action']==action and a['sex']=='male'
                and a['stance']=='stand'and a['phase']=='airborne')['routes']
            if len(choices)!=1:raise ValueError('Golden own-category air action is ambiguous')
            air_actions[action]=copy.deepcopy(export_row(choices[0],inventory))
        air_profiles.append(dict(context=name,actions=air_actions,
            source_binding=dict(actor='80C2E045',component='80C38C75',category='64A7DE8C'),
            mc_adapter='existing MC air state chooses the actual Golden category native actions'))
    write(out/'guardian_ground_profiles.additions.json',dict(profiles=ground_profiles))
    write(out/'guardian_airborne_profiles.additions.json',dict(profiles=air_profiles))
    write(out/'guardian_super_motion_routes.additions.json',dict(clips=contracts,
        input_boundary='actual activity clock supplied; other source exposed-property producers retain explicit missing-input query behavior',
        primary_clip_deduplication=False))
    write(out/'runtime-export.json',dict(schema=1,source_version=selected['source_version'],
        backend_version='245048.26.10.05.2202.v500_live.main',source_image_sha256=exporter.decoder.native.sha256,
        own_category='64A7DE8C',ground_profiles=len(ground_profiles),air_profiles=len(air_profiles),
        actions=len(action_rows),locomotion_clips=len(converted),integrated=False,client_verified=False))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,default=DEFAULT/'converted')
    parser.add_argument('--actions-only',action='store_true')
    parser.add_argument('--activation-only',action='store_true')
    args=parser.parse_args()
    if args.activation_only:activation(DEFAULT/'activation-converted')
    else:run(args.out,args.actions_only)
