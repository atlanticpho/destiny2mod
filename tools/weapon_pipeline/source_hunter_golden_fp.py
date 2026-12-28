"""Recover Golden Gun's owned FP selector, 80-bone poses and 8-bone palettes."""
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import sqlite3
import struct
import sys

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),
             str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from scipy.spatial.transform import Rotation
from catalog_body_actions import EV,read,write,digest
from source_hunter_golden_extract import run as extract,WORK
from source_hunter_golden_export import IMAGE,BOOTSTRAP,matrix
from source_player_route_composition import PlayerActionRoutes,PlayerRouteComposer
from source_animation_parameters import owned_program,decode as decodeprogram
from source_parameter_runtime import ParameterRuntime
from decode_action_selectors import decode,decode_registry,select,fnv
from trace_action_graph import typed
from trace_player import resource,u32
from current_pose_decoder import CurrentPoseDecoder
from current_auxiliary_job import CurrentAuxiliaryJobVM
from source_motion import skeleton_rows
from inspect_clips import inspect
from artifact_store import ArtifactStore
from source_activity_phase import phase_at_source_frame,clip_duration
from source_layer_driver import LayerClock
from source_parameter_runtime import UnavailableInput
from current_auxiliary_channels import CurrentNamedChannelsVM
from current_pose_space import authored_mode,sample as sample_pose_space


def source(tag):
    paths=list(WORK.glob('*/raw/'+tag+'.bin'))
    if not paths:raise FileNotFoundError(tag)
    values=[p.read_bytes()for p in paths]
    if any(value!=values[0]for value in values):raise ValueError('Golden dependency source conflict '+tag)
    return values[0]


def discover():
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    class Links(dict):
        def __missing__(self,key):
            refs=set(db.execute('select hash32,class from hash64 where hash64=?',(key,)))
            canonical=key
            if not refs:
                canonical=f'{int(key,16)&~65535:016X}'
                refs=set(db.execute('select hash32,class from hash64 where hash64=?',(canonical,)))
            if len(refs)!=1:raise ValueError('Golden FP dependency handle ambiguous '+key)
            result=f'{next(iter(refs))[0]:08X}'
            self[key]=result
            return result
    links=Links()
    bank_data=source('80C44EAE')
    pool=[]
    for i,at in enumerate(typed(bank_data,8,16,0x80808BDF)):
        key=f'{struct.unpack_from("<Q",bank_data,at+8)[0]:016X}'
        pool.append(dict(index=i,hash64=key,clip=links[key]))
    bank=[]
    for i,at in enumerate(typed(bank_data,88,48,0x80808BDE)):
        key=f'{struct.unpack_from("<Q",bank_data,at+32)[0]:016X}'
        bank.append(dict(row=i,bank_offset=at,hash64=key,clip=links[key]))
    actions=decode(source('80C44EB1'),bank,{})
    registry=decode_registry(source('80C3C18B'),{})
    table=source('80C44EB7')
    owner=owned_program(source('80C44EB8'),'80C44EB8')
    program=decodeprogram(source('80C3C1A4'),'80C3C1A4',owner)
    assets=PlayerActionRoutes.__new__(PlayerActionRoutes)
    assets.selectors=dict(actions=actions)
    assets.table=table
    assets.reference=dict(target='80C44EB7')
    assets.program=program
    assets.load=source
    assets.links=links
    assets.dispatch=typed(table,40,2,0x80800006)
    assets.routes=typed(table,56,32,0x808026A0)
    assets.primary=typed(table,8,32,0x808028F9)
    assets.secondary=typed(table,24,24,0x808028F6)
    assets.layer_names=[f'{u32(bank_data,at):08X}'for at in typed(bank_data,72,4,0x80808AEA)]
    assets.pool=pool
    assets.registry=registry
    context={3:'64A7DE8C',10:fnv('combat'),12:'81808481'}
    selected=[]
    wanted={'80C3C215','80C3C216'}
    for name in ('idle','ready','put_away','fire','iron_sight_idle','iron_sight_fire',
                 'sprint_enter','sprint_loop','sprint_exit'):
        action=next(row for row in actions if row['action_hash']==fnv(name))
        ctx={**context,12:'DC094287'}if name=='sprint_loop'else context
        result=select(action,ctx,registry)
        for choice in result['choices']:
            plan=assets.plan(fnv(name),choice['bank_row'],ctx)
            selected.append(dict(action=name,choice=choice,plan=plan,selection=result))
            wanted.add(choice['clip'])
            for layer in plan['layers']:
                node=layer['selected']
                if node is None:continue
                wanted.update(row['clip']for row in node['pool'])
                if layer['family']=='primary':wanted.add(node['source_clip'])
                else:wanted.add(links[node['coordinate_hash64']])
            print('GOLDEN_FP_PLAN',name,choice['clip'],choice['bank_row'],'route',plan['route_index'],
                  [(l['family'],l['layer_id'],None if l['selected']is None else
                    (l['selected'].get('source_clip'),l['selected']['weight_parameter'],l['selected']['weight_mode']))for l in plan['layers']],flush=True)
    write(WORK/'fp-selection.json',dict(schema=1,actor='80C3C21E',skeleton='80C3C215',
        rig='80C3C216',category='64A7DE8C',actions=selected,program=program,links=dict(links),wanted=sorted(wanted)))
    return assets,selected,wanted


def prepare(out,wanted):
    out.mkdir(parents=True,exist_ok=True)
    (out/'raw').mkdir(exist_ok=True)
    old=read(WORK/'fp-old-receipts.json')
    equivalence=[]
    for tag in sorted(wanted):
        row=old[tag];data=source(tag)
        if len(data)!=row['bytes']or hashlib.sha256(data).hexdigest()!=row['sha256']:
            raise ValueError('Golden current FP source is not identical to frozen original '+tag)
        (out/'raw'/(tag+'.bin')).write_bytes(data)
        equivalence.append(dict(tag=tag,sha256=row['sha256'],bytes=len(data),identical=True))
    write(out/'extraction_receipt.json',[old[tag]for tag in sorted(wanted)])
    write(out/'source-byte-equivalence.json',dict(schema=1,
        source_version='245114.26.10.13.2000.v500_live.main',
        frozen_backend_version='245048.26.10.05.2202.v500_live.main',records=equivalence))
    ArtifactStore().depend_on([IMAGE.parent,WORK/'fp-components1',WORK/'fp-clips1',WORK/'fp-layers1'])


def inverse_matrix(values):
    return np.linalg.inv(matrix(values))


def decode_palettes(out,assets,selected,wanted):
    prepare(out,wanted)
    decoder=CurrentPoseDecoder(out/'raw','80C3C216','80C3C215',out/'extraction_receipt.json',
                               image=IMAGE,frozen_bootstrap=BOOTSTRAP)
    vm=CurrentAuxiliaryJobVM(decoder.native,decoder.rig,decoder.skeleton)
    fp_bones=skeleton_rows(decoder.skeleton)
    own_skeleton=source('80A5BFCC')
    own_bones=skeleton_rows(own_skeleton)
    fp_hashes={row['hash']:row['index']for row in fp_bones}
    indices=[fp_hashes[row['hash']]for row in own_bones]
    if indices!=list(range(72,80)):
        raise ValueError('Golden own model skeleton is not the exact FP suffix')
    fp_origin=resource(decoder.skeleton,24)[1]
    own_origin=resource(own_skeleton,24)[1]
    fp_bind=[np.array(struct.unpack_from('<8f',decoder.skeleton,at))for at in
             typed(decoder.skeleton,fp_origin+0xA0,32,0x80809F4F)]
    own_bind=[np.array(struct.unpack_from('<8f',own_skeleton,at))for at in
              typed(own_skeleton,own_origin+0xA0,32,0x80809F4F)]
    own_inverse=[np.array(struct.unpack_from('<8f',own_skeleton,at))for at in
                 typed(own_skeleton,own_origin+0xB0,32,0x80809F4F)]
    inverse_bind_root=inverse_matrix(own_bind[0])
    bind_error=0.
    for index,target in enumerate(indices):
        relative=inverse_matrix(fp_bind[indices[0]])@matrix(fp_bind[target])
        expected=inverse_bind_root@matrix(own_bind[index])
        bind_error=max(bind_error,float(np.abs(relative-expected).max()))
        if not np.allclose(matrix(own_bind[index])@matrix(own_inverse[index]),np.eye(4),atol=3e-5):
            raise ValueError('Golden original object bind/inverse does not compose to identity')
    if bind_error>3e-5:raise ValueError('Golden FP suffix/model object bind differs')
    rig_origin=resource(decoder.rig,24)[1]
    descriptors=typed(decoder.rig,rig_origin+0xB8,52,0x80808C56)
    defaults=np.array([struct.unpack_from('<8f',decoder.rig,at)for at in
                      typed(decoder.rig,rig_origin+0xC8,32,0x80809F4F)],dtype='<f4')
    target_to_control={struct.unpack_from('<h',decoder.rig,at+0x2C)[0]:i for i,at in enumerate(descriptors)}
    interior_controls=[target_to_control[index]for index in indices[1:]]
    for index in indices[1:]:
        descriptor=descriptors[target_to_control[index]]
        if struct.unpack_from('<h',decoder.rig,descriptor+4)[0]!=fp_bones[index]['parent']:
            raise ValueError('Golden suffix control parent differs; cannot factor out gun root')
    header=lambda tag:inspect(decoder.read_raw(tag),tag)
    overlays={node['source_clip']for row in selected for layer in row['plan']['layers']
              if layer['family']=='primary'and(node:=layer['selected'])is not None}
    overlays.update(pool['clip']for row in selected for layer in row['plan']['layers']
        if layer['family']=='secondary'and layer['selected']is not None for pool in layer['selected']['pool'])
    invariance=[]
    for tag in sorted(overlays):
        data=decoder.read_raw(tag);frames=header(tag)['frames'];error=0.
        for frame in range(frames):
            composed,_=vm.sample(data,decoder.rig,float(frame),initial=defaults)
            error=max(error,float(np.abs(composed[interior_controls]-defaults[interior_controls]).max()))
        invariance.append(dict(tag=tag,frames=frames,max_interior_control_delta=error,
                               root_control_changes_allowed=True,interior_controls_unchanged=error<3e-6))
        print('GOLDEN_PALETTE_LAYER',tag,'interior_delta',error,flush=True)
    write(out/'model-suffix-layer-invariance.json',dict(schema=1,
        actual_fp_actor='80C3C21E',model_actor='80C2E045',suffix_indices=indices,
        bind_max_error=bind_error,records=invariance,
        all_source_layers_preserve_internal_bone_controls=all(row['interior_controls_unchanged']for row in invariance)))
    rows=[]
    decoded={}
    for selected_row in selected:
        tag=selected_row['choice']['clip']
        if tag in decoded:
            rows.append({**decoded[tag],'action':selected_row['action'],'choice':selected_row['choice']})
            continue
        data=decoder.read_raw(tag);frames=header(tag)['frames'];values=[];full=[];checks=[]
        for frame in range(frames):
            controls,composition=vm.sample(data,decoder.rig,float(frame))
            before,proof=decoder.vm.solve(controls)
            root_inverse=inverse_matrix(before[indices[0]])
            relative=[root_inverse@matrix(before[index])for index in indices]
            srt=[];palette=[]
            for i,value in enumerate(relative):
                scale=float(np.linalg.norm(value[:3,0]))
                srt.append([*Rotation.from_matrix(value[:3,:3]/scale).as_quat(),*value[:3,3],scale])
                palette.append((value@matrix(own_inverse[i]))[:3,:].reshape(-1).tolist())
            values.append(dict(time_ticks=frame*20/30,source_frame=frame,
                relative_object_srt=srt,palette_rows3x4=palette,
                fp_weapon_root_srt=before[indices[0]].tolist()))
            full.append(before)
            if frame in(0,frames//2,frames-1):
                check,_=decoder.vm.solve(controls,poison=0x5A)
                if before.tobytes()!=check.tobytes():raise ValueError('Golden FP pose depends on stack poison')
                aux=vm.build(data,float(frame))
                checks.append(dict(frame=frame,composition=composition,primary=proof,
                    auxiliary_rows=[dict(effector=struct.unpack_from('<h',row,2)[0],
                        target_parent=struct.unpack_from('<h',row,16)[0],space=row[18],
                        key=f'{u32(row,20):08X}')for row in aux]))
        poses=np.array(full)
        np.savez_compressed(out/(tag+'.npz'),object_poses=poses,
            source_frame_times=np.arange(frames),source_bind=np.array(fp_bind),
            name_hashes=np.array([int(row['hash'],16)for row in fp_bones],dtype='<u4'))
        path=out/'palettes'/(tag.lower()+'.json')
        value=dict(schema=1,source_actor='80C3C21E',model_actor='80C2E045',
            source_clip=tag,source_sha256=hashlib.sha256(data).hexdigest(),
            source_version='245114.26.10.13.2000.v500_live.main',
            frozen_backend_version='245048.26.10.05.2202.v500_live.main',
            source_image_sha256=decoder.native.sha256,source_end_ticks=(frames-1)*20/30,
            source_loop_raw=data[0x180],bone_hashes=[row['hash']for row in own_bones],
            fp_suffix_indices=indices,own_inverse_bind_srt=[row.tolist()for row in own_inverse],
            space='actual FP gun root inverse times current original object bone; then own inverse bind',
            matrix_layout='per bone 3 row-major float4 rows, source units',frames=values,
            composition_boundary='primary80 actual authored controls; complete FP bank layers and external IK retained separately',
            source_layer_invariance=str(out/'model-suffix-layer-invariance.json'),checks=checks)
        write(path,value)
        result=dict(action=selected_row['action'],choice=selected_row['choice'],
            source_clip=tag,source_end_ticks=value['source_end_ticks'],source_loop_raw=data[0x180],
            path=str(path),sha256=digest(path),frames=frames,
            model_bone_count=8,source_suffix_fully_authored=True,
            complete_FP_layer_route=False,FP_layer_plan=selected_row['plan'])
        decoded[tag]=result;rows.append(result)
        print('GOLDEN_FP_PALETTE',tag,frames,flush=True)
    write(out/'golden-native-palettes.json',dict(schema=1,model_actor='80C2E045',
        skeleton='80A5BFCC',actual_FP_actor='80C3C21E',rig='80C3C216',FP_skeleton='80C3C215',
        bone_count=8,bone_hashes=[row['hash']for row in own_bones],source_bone_palette=True,
        source_bind_equivalence_max_error=bind_error,
        model_vertices_are_source_object_bind=True,
        rows=rows,layer_invariance=str(out/'model-suffix-layer-invariance.json'),
        complete_native_FP_composition=False,integrated=False,client_verified=False))


def compose_selected(out,assets,selected,wanted):
    """Execute every selected source layer with explicit original query misses.

    The complete selected stack and IK path are executed. Exposed properties
    without an MC producer stay unavailable and use the original query-miss
    consumer branches; their names/uses remain a separate completeness gate.
    """
    prepare(out,wanted)
    decoder=CurrentPoseDecoder(out/'raw','80C3C216','80C3C215',out/'extraction_receipt.json',
                               image=IMAGE,frozen_bootstrap=BOOTSTRAP)
    vm=CurrentAuxiliaryJobVM(decoder.native,decoder.rig,decoder.skeleton)
    bones=skeleton_rows(decoder.skeleton)
    indices=list(range(72,80));suffix_bones=skeleton_rows(source('80A5BFCC'))
    own=source('80A5BFCC');own_origin=resource(own,24)[1]
    inverse_bind=[np.array(struct.unpack_from('<8f',own,at))for at in
                  typed(own,own_origin+0xB0,32,0x80809F4F)]
    locator=source('80C2E042');locator_origin=resource(locator,24)[1]
    sockets={}
    for at in typed(locator,locator_origin+0xB8,48,0x808081A9):
        key=u32(locator,at+40)
        value=(np.array(struct.unpack_from('<8f',locator,at),dtype='<f4'),u32(locator,at+36)+72)
        sockets.setdefault((3,key),[]).append(value)
    rows=[]
    for selection in selected:
        tag=selection['choice']['clip'];data=decoder.read_raw(tag);header=inspect(data,tag)
        saved=out/'palettes'/(tag.lower()+'.json')
        if saved.exists()and(out/(tag+'.npz')).exists():
            prior=read(saved)
            if prior.get('composition_complete')and prior['source_sha256']==hashlib.sha256(data).hexdigest():
                rows.append(dict(action=selection['action'],choice=selection['choice'],source_clip=tag,
                    source_end_ticks=prior['source_end_ticks'],source_loop_raw=prior['source_loop_raw'],
                    loop_closure_ticks=prior['loop_closure_ticks'],period_ticks=prior['period_ticks'],
                    path=str(saved),sha256=digest(saved),frames=header['frames'],model_bone_count=8,
                    composition_complete=True,runtime_inputs_bound=prior['runtime_inputs_bound'],
                    native_complete_source_route=prior['native_complete_source_route'],
                    source_missing_inputs=prior['source_missing_inputs']))
                print('GOLDEN_FP_REUSE',tag,flush=True)
                continue
        frames=header['frames'];parameters=ParameterRuntime(assets.program);clock=LayerClock()
        named,named_proof=native_named_channels(data,frames,decoder.native)
        parsed_names=[f'{int(key):08X}'for key in named['named_source_hashes']]
        action_constants=assets.action_output_constants(tag)
        values=[];full=[];audits=[];missing={}
        for frame in range(frames):
            phase=phase_at_source_frame(float(frame),data)
            actual_named={key:value.tolist()for key,value in zip(parsed_names,named['named_source_values_xyzw'][frame])}
            parameters.begin(0 if frame==0 else 1/30,engine={1:[phase]*4},
                properties={key:proof['value']for key,proof in action_constants.items()},
                actions={tag:actual_named})
            source_layers=[dict(layer_id=0,weight=1.,sources=[dict(clip=data,frame=float(frame),weight=1.)])]
            clock.begin();trace=[]
            def query(key,kind,layer):
                try:return parameters.read(key,tag)
                except UnavailableInput:
                    missing[(key,kind,layer)]=dict(parameter=key,use=kind,layer_id=layer,
                        consumer_behavior=('original failed weight query returns zero'if kind=='weight'else
                            'original missing vector keeps new/retained zero buffer'if kind=='vector'else
                            'original missing clock query keeps new/retained clock'),
                        parameter_record=assets.program['parameters'][key])
                    return None
            for layer in sorted(selection['plan']['layers'],key=lambda row:row['layer_id']):
                node=layer['selected']
                if node is None:continue
                weight=node['literal_weight']
                if node['weight_mode']!=1:
                    queried=query(node['weight_parameter'],'weight',layer['layer_id'])
                    weight=0. if queried is None else min(1.,max(0.,queried[0]))
                entry=dict(layer_id=layer['layer_id'],family=layer['family'],weight=weight)
                trace.append(entry)
                if weight==0:continue
                if layer['family']=='primary':
                    raw=decoder.read_raw(node['source_clip'])
                    if node['clock']['mode']!=1:query(node['clock']['parameter'],'clock',layer['layer_id'])
                    seconds=clock.sample((tag,layer['layer_id'],node['node_offset']),node['clock'],
                        clip_duration(raw),0 if frame==0 else 1/30,parameters,tag)
                    layer_frame=seconds*30
                    source_layers.append(dict(layer_id=layer['layer_id'],weight=weight,
                        sources=[dict(clip=raw,frame=layer_frame,weight=1.)]))
                    entry.update(source_clip=node['source_clip'],source_frame=layer_frame)
                else:
                    if len(node['pool'])!=1:raise ValueError('Golden source secondary multi-pool requires its actual accumulator')
                    pool=node['pool'][0];raw=decoder.read_raw(pool['clip'])
                    if authored_mode(raw)==-1:
                        entry.update(source_clip=pool['clip'],skipped_by_original_consumer='0174FB95')
                        continue
                    vector=query(node['vector_parameter'],'vector',layer['layer_id'])
                    coordinates=assets.coordinates(node,[0.]*4 if vector is None else vector)
                    sampled=sample_pose_space(vm,raw,coordinates['coordinates'])
                    source_layers.append(dict(layer_id=layer['layer_id'],weight=min(1.,weight*pool['choice_weight']),
                        sources=[dict(clip=raw,frame=s['frame'],weight=s['weight'])for s in sampled['samples']]))
                    entry.update(source_clip=pool['clip'],coordinates=coordinates,sampler=sampled)
            controls,composition=vm.sample_stack(decoder.rig,source_layers)
            primary,primary_proof=decoder.vm.solve(controls)
            targets={};preserve=-1
            for row in vm.build_stack(source_layers):
                parent,space,flags,key=struct.unpack_from('<hBBI',row,16)
                candidates=sockets.get((space,key),[])
                if len(candidates)!=1:raise ValueError(f'Golden actual owned physical socket absent/ambiguous {space}:{key:08X}')
                local,bone=candidates[0]
                targets[(space,key)]=(vm.compose_target(primary[bone],local),-1)
                endpoint=struct.unpack_from('<h',row,2)[0];ancestor=bone
                while ancestor>=0 and ancestor!=endpoint:ancestor=bones[ancestor]['parent']
                if ancestor==endpoint:
                    if preserve not in(-1,bone):raise ValueError('Golden conflicting physical owner roots')
                    preserve=bone
            completed,aux=vm.solve_stack(source_layers,primary,targets,preserve_bone=preserve,first_person=True)
            full.append(completed)
            root_inverse=inverse_matrix(completed[72]);relative=[root_inverse@matrix(completed[index])for index in indices]
            srt=[];palette=[]
            for index,value in enumerate(relative):
                scale=float(np.linalg.norm(value[:3,0]))
                srt.append([*Rotation.from_matrix(value[:3,:3]/scale).as_quat(),*value[:3,3],scale])
                palette.append((value@matrix(inverse_bind[index]))[:3].reshape(-1).tolist())
            values.append(dict(time_ticks=frame*20/30,source_frame=frame,
                relative_object_srt=srt,palette_rows3x4=palette,fp_weapon_root_srt=completed[72].tolist()))
            if frame in(0,frames//2,frames-1):audits.append(dict(frame=frame,layers=trace,
                composition=composition,primary=primary_proof,auxiliary=aux,named_action_inputs=actual_named))
        poses=np.array(full)
        np.savez_compressed(out/(tag+'.npz'),object_poses=poses,source_frame_times=np.arange(frames),
            source_bind=np.array([[*row['rotation'],*row['position'],row['scale']]for row in bones]),
            name_hashes=np.array([int(row['hash'],16)for row in bones],dtype='<u4'))
        path=out/'palettes'/(tag.lower()+'.json')
        end=(frames-1)*20/30;loop=data[0x180];closure=20/30 if loop else 0.
        value=dict(schema=1,source_actor='80C3C21E',model_actor='80C2E045',source_clip=tag,
            source_sha256=hashlib.sha256(data).hexdigest(),source_version='245114.26.10.13.2000.v500_live.main',
            frozen_backend_version='245048.26.10.05.2202.v500_live.main',source_image_sha256=decoder.native.sha256,
            source_end_ticks=end,source_loop_raw=loop,loop_closure_ticks=closure,period_ticks=end+closure,
            loop_closure_origin='existing MC one-source-frame loop seam adapter; native actor scheduler not asserted',
            bone_hashes=[row['hash']for row in suffix_bones],fp_suffix_indices=indices,
            own_inverse_bind_srt=[row.tolist()for row in inverse_bind],frames=values,
            space='actual completed FP gun root inverse times completed original object bone; then own inverse bind',
            matrix_layout='per bone 3 row-major float4 rows, source units',
            composition_complete=True,runtime_inputs_bound=not missing,native_complete_source_route=not missing,
            source_missing_inputs=list(missing.values()),source_plan=selection['plan'],
            named_action_inputs=named_proof,checks=audits,
            composition_scope='All selected original FP layers and actual query-miss branches, original compositor/rig/auxiliary/IK; changing exposed property producers remain explicit')
        write(path,value)
        row=dict(action=selection['action'],choice=selection['choice'],source_clip=tag,
            source_end_ticks=end,source_loop_raw=loop,loop_closure_ticks=closure,period_ticks=end+closure,
            path=str(path),sha256=digest(path),frames=frames,model_bone_count=8,
            composition_complete=True,runtime_inputs_bound=not missing,
            native_complete_source_route=not missing,source_missing_inputs=list(missing.values()))
        rows.append(row)
        write(out/'golden-native-palettes.json',dict(schema=1,model_actor='80C2E045',skeleton='80A5BFCC',
            actual_FP_actor='80C3C21E',rig='80C3C216',FP_skeleton='80C3C215',bone_count=8,
            source_bone_palette=True,composition_complete=True,rows=rows,
            native_complete_source_route=all(r['native_complete_source_route']for r in rows),
            integrated=False,client_verified=False))
        print('GOLDEN_FP_COMPOSED',tag,frames,'missing_inputs',len(missing),flush=True)


def native_named_channels(data,frames,native):
    """Execute the original variable vec4 codec, retaining exact output bounds.

    The existing shared helper admits one exact two-key vec4 fixture. Golden
    put-away owns a different valid key encoding, so this reader validates the
    typed ownership arrays and lets the unchanged current native decoder consume
    that encoding, with complete write and dual-poison checks on every sample.
    """
    names=np.array([u32(data,at)for at in typed(data,0x90,4,0x80800070)],dtype='<u4')
    if not 1<=len(names)<=16 or len(set(names.tolist()))!=len(names):
        raise ValueError('Golden named source namespace invalid')
    masks=struct.unpack_from('<II',data,0x118)
    if masks[0]&masks[1]or(masks[0]|masks[1])!=(1<<len(names))-1:
        raise ValueError('Golden named masks are not a complete disjoint namespace')
    bindings=[[i for i in range(len(names))if mask>>i&1]for mask in masks]
    streams=[];proof=[]
    for pointer,kind,indices in((0x20,0x80808B4C,bindings[0]),(0x28,0x80808B48,bindings[1])):
        target=resource(data,pointer)
        if not indices:
            if target is not None:raise ValueError('Unselected Golden named stream exists')
            streams.append(None);continue
        if target is None or target[0]!=kind:raise ValueError('Golden named source schema differs')
        origin=target[1];version,count=struct.unpack_from('<HH',data,origin)
        if count!=len(indices)or version!=(2 if pointer==0x20 else 1):
            raise ValueError('Golden named codec version/compact count differs')
        specs=(((16,2,0x80808B52),(32,2,0x8080000A),(48,4,0x8080000F),(64,4,0x8080000F))if pointer==0x20 else
            ((16,2,0x80800006),(32,2,0x80800006),(48,1,0x80800009),(64,1,0x80800009),
             (80,4,0x8080000F),(96,4,0x8080000F),(112,2,0x80800006)))
        arrays=[]
        for displacement,stride,schema in specs:
            offsets=typed(data,origin+displacement,stride,schema)
            arrays.append(dict(field=displacement,stride=stride,schema=f'{schema:08X}',count=len(offsets),
                               data_offset=None if not offsets else offsets[0]))
        streams.append(dict(payload=origin,pointer=pointer))
        proof.append(dict(pointer=pointer,payload=origin,version=version,count=count,arrays=arrays))
    parsed=dict(frames=frames,names=names,masks=masks,bindings=bindings,streams=streams)
    vm=CurrentNamedChannelsVM(native);vm.bind(data,parsed);values=[]
    for frame in range(frames):
        left=vm.sample_named(parsed,float(frame),0x7FC0A5A5)
        right=vm.sample_named(parsed,float(frame),0xFFC05A5A,True)
        if left.tobytes()!=right.tobytes():raise ValueError('Golden named original output depends on poison')
        values.append(left)
    return dict(named_source_hashes=names,named_source_values_xyzw=np.array(values)),dict(
        schema='current_original_named_source_variable_vec4',source_sha256=hashlib.sha256(data).hexdigest(),
        current_image_sha256=native.sha256,named_hashes=[f'{int(key):08X}'for key in names],
        typed_streams=proof,samples=frames,original_request_binding=True,
        original_source_consumers_executed=['0060F270','0060DD60','0060F770'],
        output_exactly_written=True,dual_poison_independent=True,source_codec_unmodified=True)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--discover-only',action='store_true')
    parser.add_argument('--compose-only',action='store_true')
    args=parser.parse_args()
    assets,selected,wanted=discover()
    if not args.discover_only:
        if args.compose_only:compose_selected(WORK/'fp-composed',assets,selected,wanted)
        else:decode_palettes(WORK/'fp-converted',assets,selected,wanted)
