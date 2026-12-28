"""Compile Daybreak row1428's owned velocity-weighted pose-space layer.

The source controls, rig and auxiliary/IK are evaluated together at source
knots. MC inputs and interpolation of completed outputs remain explicit host
bindings; this does not publish the unknown glide property 64460169.
"""
import argparse
import hashlib
import math
import shutil
import struct
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from artifact_store import ArtifactStore
from catalog_body_actions import EV,ASSETS,read,write,digest
from export_catalog_body_actions import Exporter
from source_super_route_composition import Routes
from source_activity_phase import phase_at_source_frame,clip_duration
from source_layer_driver import advance
from current_pose_space import sample as sample_space,authored_mode
from trace_action_graph import typed
from source_activity_layers import parameter
from current_pose_selection import BASE
import unicorn as uc


def select(points,triangles,coordinate):
    """Barycentric source triangles, with closest boundary projection."""
    point=np.asarray(coordinate,dtype=np.float64);best=None
    for triangle in triangles:
        a,b,c=np.asarray([points[i] for i in triangle],dtype=np.float64)
        matrix=np.column_stack((a-c,b-c));uv=np.linalg.solve(matrix,point-c)
        weights=np.r_[uv,1-uv.sum()]
        if min(weights)>=-1e-7:
            weights=np.maximum(weights,0);weights/=weights.sum()
            return [(i,float(w)) for i,w in zip(triangle,weights) if w>1e-7]
        for first,second in ((0,1),(1,2),(2,0)):
            start=(a,b,c)[first];delta=(a,b,c)[second]-start
            fraction=float(np.clip(np.dot(point-start,delta)/np.dot(delta,delta),0,1))
            projected=start+delta*fraction;distance=float(np.dot(projected-point,projected-point))
            if best is None or distance<best[0]:
                best=(distance,[(triangle[first],1-fraction),(triangle[second],fraction)])
    return [(i,w) for i,w in best[1] if w>1e-7]


def prepare_mode3(vm):
    # Mode3's outside-triangle nearest-edge search reads the original SIMD
    # abs mask. The partial image is pre-init; execute its bounded real startup
    # initializer instead of admitting the cold-zero mutable global.
    start,end,source,target=0x39890,0x3989F,0x21DE420,0x302F940
    if vm.n.image[start:end].hex()!='0f2805894b1a020f2905a260ff02c3':raise ValueError('Original mode3 mask initializer changed')
    vm.globals.append((BASE+target,BASE+target+16));vm.initializer_target=(BASE+target,BASE+target+16)
    page=(BASE+target)&~4095;vm.u.mem_protect(page,4096,uc.UC_PROT_READ|uc.UC_PROT_WRITE);vm.initializing=True
    try:vm.call(start,{})
    finally:vm.initializing=False;vm.u.mem_protect(page,4096,uc.UC_PROT_READ)
    if bytes(vm.u.mem_read(BASE+target,16))!=vm.n.image[source:source+16]:raise ValueError('Original mode3 mask initializer did not match')


def run(out,image,bootstrap):
    old=read(ASSETS/'guardian_animations/warlock/daybreak_row_1428.json');plan=old['source_route'];routes=Routes()
    if (old['source_clip'],plan['bank_row'],plan['route_index'])!=('80A8AD3B',1428,932):
        raise ValueError('Foreign Daybreak airborne route')
    node=105216;table=routes.table;family=typed(table,24,24,0x808028F6);owner=family[6]
    layer_id=struct.unpack_from('<H',table,owner+20)[0]
    rows=typed(table,node+16,8,0x8080290C)
    handle=routes.secondary_clip(struct.unpack_from('<I',table,rows[0])[0])
    if (len(rows),handle,table[node+32],parameter(table,node+40),table[node+48],parameter(table,node+50))!=(
            1,dict(handle_index=448,hash64='2D12F321A1AB0000',clip='80A8A77E'),2,'1:42',3,'1:1'):
        raise ValueError('Changed Daybreak airborne secondary source')
    tags={'80C3AC72','80C3ABDE',old['source_base'],old['source_clip'],handle['clip']}|{l['source_clip'] for l in plan['layers']}
    ArtifactStore().depend_on([EV/'raw',image,bootstrap])
    out.mkdir(parents=True,exist_ok=True);(out/'raw').mkdir(exist_ok=True)
    receipts={}
    for manifest in (EV/'raw').glob('extraction_*.json'):
        for row in read(manifest):
            tag=row.get('hash','').upper()
            if tag in tags and row.get('status')=='extracted' and row.get('sha256')==digest(EV/'raw'/(tag+'.bin')):receipts[tag]=row
    if tags-set(receipts):raise ValueError('Missing authenticated source '+','.join(sorted(tags-set(receipts))))
    for tag in tags:shutil.copyfile(EV/'raw'/(tag+'.bin'),out/'raw'/(tag+'.bin'))
    write(out/'extraction_receipt.json',[receipts[tag] for tag in sorted(tags)])
    write(out/'body_action_bindings.json',dict(source_version=old['source_version'],profiles=[]))
    exporter=Exporter(out,image,bootstrap,publish_contacts=False)
    prepare_mode3(exporter.vm)
    raw=exporter.decoder.read_raw(old['source_clip']);secondary=exporter.decoder.read_raw(handle['clip'])
    if authored_mode(secondary)!=3:raise ValueError('Changed source 2D pose-space mode')
    block=0x50+struct.unpack_from('<q',secondary,0x50)[0]
    points=[list(struct.unpack_from('<2f',secondary,p)) for p in typed(secondary,block,8,0x80808B3F)]
    triangles=[list(secondary[p:p+3]) for p in typed(secondary,block+16,6,0x80808B3B)]
    if (len(points),len(triangles))!=(12,11):raise ValueError('Changed original triangulation')
    # Validate the port against the unchanged original sampler, including
    # diagonal MC inputs outside the authored convex boundary.
    checks=[]
    inputs=points+[[float(x),float(y)] for x in (-1,-.5,0,.5,1) for y in (-1,-.5,0,.5,1)]
    inputs+=[np.mean(np.asarray([points[i] for i in t]),axis=0).tolist() for t in triangles]
    for coordinate in inputs:
        actual=sample_space(exporter.vm,secondary,coordinate)['samples']
        expected=dict(select(points,triangles,coordinate));native={p['frame']:p['weight'] for p in actual}
        error=max(abs(expected.get(i,0)-native.get(i,0)) for i in set(expected)|set(native))
        checks.append(dict(coordinate=coordinate,maximum_error=error,native=actual))
        if error>2e-5:raise ValueError('Source triangle sampler differs: '+str(checks[-1]))
    weights=[0.,.25,.5,.75,1.];frames=struct.unpack_from('<H',raw,0x140)[0]
    if frames!=46:raise ValueError('Changed own airborne source time domain')
    contacts,evidence=exporter.contacts('super_2274196886',old['source_base'])
    base_controls,_=exporter.base_pose(old['source_base'])
    poses=[[[] for _ in points] for _ in weights]
    for frame in range(frames):
        stack=[dict(layer_id=0,weight=1.,sources=[dict(clip=raw,frame=float(frame),weight=1.)])]
        phase=phase_at_source_frame(float(frame),raw,duration_scale=plan['duration_scale'])
        for layer in sorted(plan['layers'],key=lambda value:value['id']):
            if layer['effective_weight']<=0:continue
            if layer['clock']['mode']!=2 or layer.get('clock_input_binding') is None:raise ValueError('Unbound own source layer clock')
            blob=exporter.decoder.read_raw(layer['source_clip'])
            sample=min(struct.unpack_from('<H',blob,0x140)[0]-1,advance(layer['clock'],0,clip_duration(blob),0,new=True,parameter=phase)*30)
            stack.append(dict(layer_id=layer['id'],weight=layer['effective_weight'],sources=[dict(clip=blob,frame=sample,weight=1.)]))
        for w,weight in enumerate(weights):
            for direction in range(len(points)):
                if w==0 and direction>0:poses[w][direction].append(poses[w][0][-1]);continue
                layers=stack+([] if weight==0 else [dict(layer_id=layer_id,weight=weight,sources=[dict(clip=secondary,frame=float(direction),weight=1.)])])
                controls,_=exporter.vm.sample_stack(exporter.decoder.rig,layers,initial=base_controls if raw[0x181] else None)
                before,_=exporter.decoder.vm.solve(controls)
                owner_pose=exporter.vm.compose_target(before[exporter.parent],exporter.locator);targets={}
                for auxiliary in exporter.vm.build_stack(layers):
                    parent,space,flags,key=struct.unpack_from('<hBBI',auxiliary,16)
                    if space==3 and (space,key) in contacts:targets[(space,key)]=(exporter.vm.compose_target(owner_pose,contacts[(space,key)]),-1)
                    elif space==0 and key in exporter.body_sockets:
                        local,bone=exporter.body_sockets[key];targets[(space,key)]=(exporter.vm.compose_target(before[bone],local),bone)
                    else:raise ValueError(f'Unbound own auxiliary target {space}:{key:08X}')
                pose,_=exporter.vm.solve_stack(layers,before,targets,preserve_bone=exporter.parent,first_person=False)
                poses[w][direction].append(pose)
        print('DAYBREAK_AIR_SOURCE_FRAME',frame,'/',frames-1,flush=True)
    times=np.arange(frames)*20/30;channels=list(old['tracks']);values=np.empty((frames,len(weights),len(points),len(channels),3),dtype='<f4')
    neutral_error=0.
    for w in range(len(weights)):
        for direction in range(len(points)):
            tracks=exporter.tracks(np.asarray(poses[w][direction]),times,True)
            if w==0:neutral_error=max(neutral_error,max(float(np.max(np.abs(np.asarray(tracks[key])-np.asarray(old['tracks'][key])))) for key in channels))
            for c,key in enumerate(channels):values[:,w,direction,c,:]=np.asarray(tracks[key])[:,1:]
    if neutral_error!=0:raise ValueError('Zero layer weight changed accepted source pose: '+str(neutral_error))
    payload=values.tobytes();sha=hashlib.sha256(payload).hexdigest();relative='native/super_motion/'+sha+'.bin'
    path=out/relative;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(payload)
    keys=('1:209','1:1','1:210','1:41','1:42')
    result=dict(schema=1,kind='completed_daybreak_air_grid',inventory_hash=2274196886,bank_row=1428,route_index=932,
        primary_clip='80A8AD3B',secondary_clip='80A8A77E',source_node_offset=node,source_layer_id=layer_id,source_handle=handle,
        primary_source_sha256=digest(out/'raw/80A8AD3B.bin'),secondary_source_sha256=digest(out/'raw/80A8A77E.bin'),
        source_image_sha256=exporter.decoder.native.sha256,source_pose_space_mode=3,source_points=points,source_triangles=triangles,
        time_ticks=times.tolist(),weight_coordinates=weights,channels=channels,resource='destiny2mod:'+relative,sha256=sha,
        parameter_program=dict(parameters={key:routes.program['parameters'][key] for key in keys}),
        complete_source_stack_before_rig_aux_ik=True,zero_weight_matches_installed_source_exactly=True,
        source_socket=evidence,source_layer_order=[l['layer_id'] for l in stack]+[layer_id],
        source_engine5_reader='16E69C0 ->9E2060 ->ctx+10E0 ->26EE10 ->body+230; inverse actor root quaternion; xyz mask',
        source_engine4_reader='16E69C0 kind4 ->same character input packet+140 ->character+B6C/B74 ->(Y,X,0,0)',
        mc_engine5_binding='Actual MC delta movement blocks/tick *20; z/x/y source axes, inverse interpolated bodyYaw root; no look pitch or gain',
        mc_engine4_binding='Actual MC movement intent forward=zza,left=xxa; not a recovered D2 input publisher',
        mc_output_adapter='Original source triangles; interpolate completed rig/IK outputs between direction/weight/time knots. Original nonlinear rig/IK is not reexecuted between knots.',
        remaining_inputs=['glide property 1:43 /64460169 writer','glide_activate own action0:27 live owner/phase','double_jump direction selectors','original airborne main clock'],
        client_verified=False)
    write(out/'daybreak_air_motion.json',result)
    write(out/'receipt.json',dict(payload_bytes=len(payload),payload_sha256=sha,source_frames=frames,source_knots=frames*len(weights)*len(points),
        neutral_maximum_error=neutral_error,sampler_checks=checks,source_provenance=exporter.decoder.provenance,installed=False,client_verified=False))


def check(out,image,bootstrap):
    """Six non-grid original VM outputs, for the actual Java sampler check."""
    old=read(ASSETS/'guardian_animations/warlock/daybreak_row_1428.json');plan=old['source_route']
    compiled=read(out/'daybreak_air_motion.json');exporter=Exporter(out,image,bootstrap,publish_contacts=False);prepare_mode3(exporter.vm)
    raw=exporter.decoder.read_raw('80A8AD3B');secondary=exporter.decoder.read_raw('80A8A77E')
    contacts,_=exporter.contacts('super_2274196886',old['source_base']);base_controls,_=exporter.base_pose(old['source_base'])
    checks=[]
    for x,y,weight,time in ((-.35,.25,.125,3.7),(.6,-.3,.625,12.9),(.2,.7,.9,24.3),(1.,1.,.375,7.4),(-1.,-1.,.875,29.1),(0.,0.,0.,15.1)):
        frame=time*30/20;phase=phase_at_source_frame(frame,raw,duration_scale=plan['duration_scale'])
        layers=[dict(layer_id=0,weight=1.,sources=[dict(clip=raw,frame=frame,weight=1.)])]
        for layer in sorted(plan['layers'],key=lambda value:value['id']):
            if layer['effective_weight']<=0:continue
            blob=exporter.decoder.read_raw(layer['source_clip'])
            sample=min(struct.unpack_from('<H',blob,0x140)[0]-1,advance(layer['clock'],0,clip_duration(blob),0,new=True,parameter=phase)*30)
            layers.append(dict(layer_id=layer['id'],weight=layer['effective_weight'],sources=[dict(clip=blob,frame=sample,weight=1.)]))
        selected=sample_space(exporter.vm,secondary,[x,y])['samples']
        if weight>0:layers.append(dict(layer_id=compiled['source_layer_id'],weight=weight,
            sources=[dict(clip=secondary,frame=float(sample['frame']),weight=sample['weight']) for sample in selected]))
        controls,_=exporter.vm.sample_stack(exporter.decoder.rig,layers,initial=base_controls if raw[0x181] else None)
        before,_=exporter.decoder.vm.solve(controls);owner=exporter.vm.compose_target(before[exporter.parent],exporter.locator);targets={}
        for auxiliary in exporter.vm.build_stack(layers):
            parent,space,flags,key=struct.unpack_from('<hBBI',auxiliary,16)
            if space==3 and (space,key) in contacts:targets[(space,key)]=(exporter.vm.compose_target(owner,contacts[(space,key)]),-1)
            elif space==0 and key in exporter.body_sockets:
                local,bone=exporter.body_sockets[key];targets[(space,key)]=(exporter.vm.compose_target(before[bone],local),bone)
            else:raise ValueError(f'Unbound source comparison target {space}:{key:08X}')
        pose,_=exporter.vm.solve_stack(layers,before,targets,preserve_bone=exporter.parent,first_person=False)
        tracks=exporter.tracks(np.asarray([pose]),np.asarray([time]),True)
        checks.append(dict(input=dict(x=x,y=y,strength=weight,time_ticks=time),original_direction_samples=selected,
                           source_output={key:values[0][1:] for key,values in tracks.items()}))
    write(out/'non-grid-original-oracles.json',dict(source_image_sha256=exporter.decoder.native.sha256,
        completed_payload_sha256=compiled['sha256'],cases=checks,host_game_execution=False,client_verified=False))


def install(out):
    """Install only this dynamic payload/profile binding, retaining clips."""
    compiled=read(out/'daybreak_air_motion.json');receipt=read(out/'receipt.json')
    if (compiled['inventory_hash'],compiled['bank_row'],compiled['route_index'],compiled['source_node_offset'])!=(2274196886,1428,932,105216):
        raise ValueError('Foreign dynamic Daybreak output')
    if not compiled['zero_weight_matches_installed_source_exactly'] or receipt['neutral_maximum_error']!=0:
        raise ValueError('Accepted static pose differs')
    relative=compiled['resource'].removeprefix('destiny2mod:');payload=(out/relative).read_bytes()
    if not relative.startswith('native/super_motion/') or hashlib.sha256(payload).hexdigest()!=compiled['sha256']:
        raise ValueError('Changed dynamic Daybreak payload')
    profile_path=ASSETS/'warlock/daybreak_air_profiles.json';profile=read(profile_path)
    airborne=profile['profiles'][0]['actions']['airborne']
    if (profile['inventory_hash'],airborne['clip'],airborne['source_clip'],airborne['source_bank_row'])!=(2274196886,'warlock/daybreak_row_1428','80A8AD3B',1428):
        raise ValueError('Foreign runtime airborne binding')
    airborne['runtime_dynamic']=dict(resource='destiny2mod:warlock/daybreak_air_motion.json',secondary_clip='80A8A77E',
        weight_parameter='1:42',vector_parameter='1:1',consumer='NativeWarlockSuperMotion.dynamicCycle',
        host_input_binding='MC_adapter_actual_movement_intent_and_root_local_physics_velocity',
        original_D2_input_publisher_replayed=False,completed_grid_sha256=compiled['sha256'])
    airborne['remaining_inputs']=[
        dict(kind='original_input_publisher',parameter='1:209',reason='Actual MC forward/left intent is bound; D2 character input publisher is not replayed'),
        dict(kind='original_physics_owner',parameter='1:210',reason='Actual MC root-local velocity is bound; D2 rigid-body handle ownership is not replayed'),
        dict(kind='original_airborne_clock',reason='Uses the existing actual MC air phase; original main activity scheduler is not recovered')]
    path=ASSETS/relative;path.parent.mkdir(parents=True,exist_ok=True)
    if path.exists() and path.read_bytes()!=payload:raise ValueError('Immutable payload path collision')
    if not path.exists():path.write_bytes(payload)
    shutil.copyfile(out/'daybreak_air_motion.json',ASSETS/'warlock/daybreak_air_motion.json')
    write(profile_path,profile)
    write(out/'installation.json',dict(installed_resources=['warlock/daybreak_air_motion.json',relative,'warlock/daybreak_air_profiles.json'],
        retained_model_and_animation_tracks=True,payload_sha256=compiled['sha256'],payload_bytes=len(payload),client_verified=False))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    for key in ('out','image','bootstrap'):parser.add_argument('--'+key,type=Path,required=True)
    parser.add_argument('--check-only',action='store_true',help='Execute six non-grid original source comparisons without regenerating the compiled grid')
    parser.add_argument('--install-only',action='store_true',help='Install the staged dynamic output without exporting any source again')
    args=parser.parse_args()
    if args.check_only and args.install_only:parser.error('Choose only one operation')
    if args.install_only:install(args.out)
    else:(check if args.check_only else run)(args.out,args.image,args.bootstrap)
