"""Batch current actor-owned ground/air resources into conditional body poses.

Uses the admitted current original prefix/primary solver. A different source
group is not renamed to the target group. Unaccepted channels retain exact C8
and remain explicit gaps. Root trajectories are decoded separately, never sent
to the MC actor. Staging and runtime state binding are separate operations.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import math
import shutil
import struct
import sys
from pathlib import Path

sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
import numpy as np
from scipy.spatial.transform import Rotation
from trace_player import resource,u32
from trace_action_graph import typed
from collect_named_melee_actions import ref,save
from divinity_current_native_index import CurrentNativeIndex
import current_control_codec as decoder
import current_full_weight_prefix as prefix
import solve_current_primary_controls as primary
import retarget_current_marksman_tp_candidate as body
from decode_current_auxiliary_motion import parse_independent_type2


def trajectory(raw,frames,times):
    target=resource(raw,0x60)
    if target is None:
        return dict(present=False),{}
    body.require(target[0]==0x80808B42,'Unadmitted independent trajectory codec')
    source=parse_independent_type2(raw,target[1],frames)
    q=np.stack([decoder.evaluate(source['tracks'][0],float(t),frames) for t in times])
    p=np.stack([decoder.evaluate(source['tracks'][1],float(t),frames) for t in times])
    body.require(np.isfinite(q).all() and np.isfinite(p).all(),'Nonfinite independent trajectory')
    delta=p[-1]-p[0];distance=float(np.linalg.norm(delta[:2]))
    yaw=Rotation.from_quat(q).as_euler('xyz')[:,2]
    direction=None if distance<1e-6 else (delta[:2]/distance).tolist()
    return dict(present=True,pointer_offset=0x60,payload_offset=target[1],codec_class='80808B42',
        translation_delta_source_xyz=delta.tolist(),horizontal_cycle_distance_source_units=distance,
        direction_source_forward_left=direction,max_root_yaw_radians=float(np.abs(yaw).max()),
        measurement='Current serialized independent codec sampled in [0,frames-1]; source +X forward, +Y left, +Z up.',
        native_loop_consumer_executed=False,physical_seconds_or_metres_assigned=False,MC_world_displacement_applied=False),dict(independent_rotation_xyzw=q,independent_translation_xyz=p)


def export_profiles(references,report,report_path,out):
    clips={x['tag']:x for x in report['clips']};profiles=[]
    for group in references['groups']:
        sets=[]
        for motion in group['motion_sets']:
            samples=[]
            for row in motion['samples']:
                if row['clip'] not in clips:continue
                clip=clips[row['clip']];path=clip['trajectory']
                samples.append(dict(tag=clip['tag'],runtime=clip['runtime'],primary_counts=clip['primary_counts'],
                    direction_source_forward_left=path.get('direction_source_forward_left'),
                    cycle_distance_source_units=path.get('horizontal_cycle_distance_source_units'),
                    average_source_units_per_frame=path.get('horizontal_cycle_distance_source_units',0)/(clip['source_frames']-1),source_frames=clip['source_frames']))
            directions=[s['direction_source_forward_left'] for s in samples]
            common=bool(samples and all(d is not None for d in directions))
            if common:common=all(math.dist(directions[0],d)<1e-5 for d in directions)
            sets.append(dict(source_offset=motion['offset'],direction_source_forward_left=directions[0] if common else None,
                direction_measured_from_each_clip=common,missing_clip_tags=[z['clip'] for z in motion['samples'] if z['clip'] not in clips],
                samples_sorted_by_source_units_per_frame=sorted(samples,key=lambda x:x['average_source_units_per_frame'])))
        profiles.append(dict(group=group['group_index'],static_contexts=[z['labels'] for z in references['profile_context_probes'] if group['group_index'] in z['selection']['choices']],
            standing=[dict(tag=z['clip'],runtime=clips[z['clip']]['runtime'],primary_counts=clips[z['clip']]['primary_counts']) for z in group['standing'] if z['clip'] in clips],
            motion_sets=sets,turn_candidates=[z['clip'] for z in group['turn_candidates']]))
    save(out/'ground_profiles.json',dict(status='conditional_ground_profile_research',tool=ref(__file__),conversion=ref(report_path),profiles=profiles,
        direction_basis='Source anatomical +X forward, +Y left; each independent translation delta. No table-order inference.',
        speed_order_is_physical_seconds=False,native_phase_scheduler_recovered=False,
        full_primary_clips=report['full_primary_clips'],partial_primary_clips=report['converted']-report['full_primary_clips'],production_integrated=0,game_verified=0))


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--index',type=Path,required=True)
    ap.add_argument('--base',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--domain',choices=('ground','airborne','equipment','pose'),default='ground',help='Source association only; does not infer individual action phase')
    ap.add_argument('--reuse-primary',type=Path,help='Reuse a matching prior batch; never rerun native decoding for a target-export repair')
    ap.add_argument('--profiles-only',action='store_true',help='Export source profiles from an existing completed conversion, without pose decoding or retargeting')
    ap.add_argument('--matching-groups-only',action='store_true',help='Do not newly sample clips whose ordered groups differ from the current rig')
    ap.add_argument('--skip-tags-from',type=Path,nargs='+',help='Preserve these previously converted batches already in --base, checking source content by tag/SHA/size')
    a=ap.parse_args();out=a.out.resolve()
    if a.profiles_only:
        report=json.loads((out/'output_index.json').read_bytes());inputs=json.loads(a.index.read_bytes())
        body.require(report['input_index']==ref(a.index),'Completed batch source differs')
        references=json.loads(_project_path(Path(inputs['references']['path'])).read_bytes())
        export_profiles(references,report,out/'output_index.json',out)
        print(json.dumps(dict(profiles=str(out/'ground_profiles.json'),native_executed=False)));return
    out.mkdir(parents=True,exist_ok=False)
    (out/'source').mkdir();(out/'runtime').mkdir()
    executed_tool=out/'convert_native_locomotion.executed.py';shutil.copy2(__file__,executed_tool)
    inputs=json.loads(a.index.read_bytes());references=json.loads(_project_path(Path(inputs['references']['path'])).read_bytes())
    body.require((a.domain=='ground' and inputs['status']=='native_ground_base_resources_extracted') or
        (a.domain=='airborne' and inputs['status']=='native_airborne_action_resources_extracted') or
        (a.domain=='equipment' and inputs['status']=='native_equipment_action_resources_extracted') or
        (a.domain=='pose' and inputs['status']=='native_body_pose_bank_resources_extracted'),'Source index domain differs')
    base=json.loads(a.base.read_bytes());model=copy.deepcopy(base);target_groups=body.target_groups(base)
    rig_path=_project_path(Path(references['inputs']['80C3AC72']['path']));skel_path=_project_path(Path(references['inputs']['80C3ABDE']['path']))
    for p,tag in ((rig_path,'80C3AC72'),(skel_path,'80C3ABDE')):
        body.require(ref(p)['sha256']==references['inputs'][tag]['sha256'],'Fresh source rig changed')
    rig=rig_path.read_bytes();skel=skel_path.read_bytes();rp=resource(rig,24)[1];sp=resource(skel,24)[1]
    desc=typed(rig,rp+0xB8,52,0x80808C56);defs=typed(rig,rp+0xC8,32,0x80809F4F);groups=typed(rig,rp+0xA8,8,0x80808C5F)
    nodes=typed(skel,sp+0x90,16,0x80808642);binds=typed(skel,sp+0xA0,32,0x80809F4F);inverses=typed(skel,sp+0xB0,32,0x80809F4F)
    targets=np.array([struct.unpack_from('<h',rig,o+0x2C)[0] for o in desc],dtype='<i2')
    parents=np.array([struct.unpack_from('<i',skel,o+4)[0] for o in nodes],dtype='<i4');names=np.array([u32(skel,o) for o in nodes],dtype='<u4')
    body.require(sorted(targets.tolist())==list(range(72)),'Source output permutation changed')
    skeleton,=json.loads((EV/'player_structure.json').read_bytes())['skeletons'];bones=skeleton['bones']
    body.require(np.array_equal(names,np.array([int(z['name_hash'],16) for z in bones],dtype='<u4')),'Source names differ')
    bind=np.array([z['object_rotation_xyzw']+z['object_translation_scale'] for z in bones],float)
    ids={role:{z['name_hash']:z['index'] for z in bones}[h] for role,h in body.ROLE_HASHES.items()}
    inverse={int(t):i for i,t in enumerate(targets)};defaults=b''.join(rig[o:o+32] for o in defs)
    already={};already_sources={}
    for prior_path in a.skip_tags_from or []:
        prior=json.loads(prior_path.read_bytes())
        body.require(not set(already)&{x['tag'] for x in prior['clips']},'Preserved batches overlap')
        already.update({x['tag']:x for x in prior['clips']});already_sources.update({x['tag']:prior_path for x in prior['clips']})
        body.require(prior['rig']==ref(rig_path) and prior['skeleton']==ref(skel_path),'Prior rig/skeleton differs')
        base_names={z['name'] for z in base['animations']}
        body.require(all(x['name'] in base_names for x in already.values()),'Prior animations not present in preserved base')
    previous=None;cached={};failed={}
    if a.reuse_primary:
        previous=json.loads((a.reuse_primary/'output_index.json').read_bytes())
        body.require(previous['input_index']==ref(a.index) and previous['rig']==ref(rig_path) and previous['skeleton']==ref(skel_path),'Cached source batch differs')
        cached={x['tag']:x for x in previous['clips']};failed={x['tag']:x for x in previous['failures']}
    native=None if previous else CurrentNativeIndex(prefix.IMAGE)
    report=dict(status='started',tool=ref(__file__),input_index=ref(a.index),base=ref(a.base),rig=ref(rig_path),skeleton=ref(skel_path),
        codec=ref(_project_path(Path(decoder.__file__))),prefix=ref(_project_path(Path(prefix.__file__))),solver=ref(_project_path(Path(primary.__file__))),
        source_version=inputs['source_version'],native_image=ref(prefix.IMAGE),executed_tool=ref(executed_tool),clips=[],failures=[],skipped=[],
        source_domain=a.domain,
        production_integrated=0,compiled=False,packaged=False,Blockbench_executed=False,game_executed=False)
    if previous:report['reused_primary_batch']=ref(a.reuse_primary/'output_index.json')
    for row in inputs['clips']:
        tag=row['tag'];name='native_245048_'+a.domain+'_'+tag.lower()
        try:
            path=_project_path(Path(row['source']['path']));body.require(ref(path)==row['source'],'Clip fingerprint differs')
            raw=path.read_bytes();clip=decoder.parse_clip(raw);cg=typed(raw,0x170,8,0x80808C5F)
            if tag in already:
                old=already[tag]
                body.require(all(old['source'][k]==row['source'][k] for k in ('bytes','sha256')),'Previously converted source bytes changed')
                report['skipped'].append(dict(tag=tag,reason='unchanged_prior_animation_preserved_in_base',prior=already_sources[tag].as_posix(),source=row['source']));continue
            if a.matching_groups_only and [raw[o:o+8] for o in cg]!=[rig[o:o+8] for o in groups]:
                report['skipped'].append(dict(tag=tag,reason='ordered_source_groups_do_not_match_current_rig',source=row['source']));continue
            body.require(clip['channel_span']==72 and raw[0x181:0x183]==bytes([0,0]) and raw[0x180] in (0,1),'Unsupported ground clip domain')
            times=np.arange((clip['frames']-1)*2+1,dtype=np.float32)*.5
            if previous:
                cache_path=a.reuse_primary/'source'/(tag+'.conditional_primary.npz');old=cached.get(tag)
                if old:
                    body.require(old['source']==row['source'] and old['primary']==ref(cache_path),'Cached recorded primary fingerprint differs')
                else:
                    body.require(failed.get(tag,{}).get('error')=="ValueError('Unsupported target clip length')" and (clip['frames']-1)*20/30>100,'Only the prior reader-duration failure can reuse an unindexed export')
                with np.load(cache_path) as data:
                    body.require(np.array_equal(data['times_source_frames'],times) and np.array_equal(data['name_hashes'],names) and np.array_equal(data['descriptor_output_targets'],targets) and np.array_equal(data['source_bind'],bind),'Cached primary domain differs')
                    selected=data['selected_primary_presence_scale_rotation_translation'].copy();poses=data['conditional_object_poses'].copy()
                    body.require(np.array_equal(data['unchanged_C8_source_controls'],np.frombuffer(defaults,'<f4').reshape(72,8)),'Cached C8 differs')
                body.require(selected.shape==(3,72) and poses.shape==(len(times),72,8) and np.isfinite(poses).all(),'Malformed cached primary')
                untouched=np.flatnonzero(~selected.any(axis=0));bounds=old['source_bounds'] if old else None
                selection=old['original_selection'] if old else None;context_hex=old['default_context_hex'] if old else None
            else:
                cvm=prefix.PrefixVM(native,rig,groups);cvm.load_source(raw,72)
                bounds=cvm.source_bounds_and_prefix();selection,views=cvm.build_original_views(bounds,raw)
                selected=np.zeros((3,72),bool)
                for view in selection['views']:
                    for lane,part in zip(selected,view):lane[part['selected_source_channels']]=True
                untouched=np.flatnonzero(~selected.any(axis=0))
                svm=primary.PrimarySolver(native,rig,skel,desc,defs,nodes,binds,inverses)
                context_hex=svm.initialize_root_pair().hex();svm.initialize_masks();controls=[];poses=[]
                for time in times:
                    output=cvm.sample_selected(clip,float(time),defaults,views)
                    for ch in untouched:body.require(output[ch*32:ch*32+32]==defaults[ch*32:ch*32+32],'Absent C8 overwritten')
                    pose,_=svm.solve_primary(output);p=np.frombuffer(pose,'<f4').reshape(72,8).copy()
                    body.require(np.isfinite(p).all(),'Nonfinite native primary pose')
                    controls.append(np.frombuffer(output,'<f4').reshape(72,8).copy());poses.append(p)
                poses=np.stack(poses)
            body.require(all(selected[:,inverse[ids[r]]].all() for r in ('pelvis','leftLeg','rightLeg')),'No admitted core body controls')
            motion,motion_arrays=trajectory(raw,clip['frames'],times)
            npz=out/'source'/(tag+'.conditional_primary.npz')
            if previous:shutil.copy2(cache_path,npz)
            else:
                np.savez_compressed(npz,times_source_frames=times,primary_controls=np.stack(controls),conditional_object_poses=poses,
                    selected_primary_presence_scale_rotation_translation=selected,unchanged_C8_source_controls=np.frombuffer(defaults,'<f4').reshape(72,8),
                    unselected_control_indices=untouched.astype('<i2'),parents=parents,name_hashes=names,descriptor_output_targets=targets,source_bind=bind,**motion_arrays)
            ticks=times.astype(float)*20/30;tracks,metrics=body.retarget_body(poses.astype(float),bind,ids,ticks)
            body.require(float(np.abs(poses[:,:,7]-1).max())<2e-5,'Animated scale unsupported')
            role_presence={r:dict(control=inverse[ids[r]],lanes=selected[:,inverse[ids[r]]].tolist()) for r in ids}
            runtime=dict(length_ticks=int(math.ceil(ticks[-1])),source_period_ticks=float(ticks[-1]),rig='blockbench_local_v2',interpolation='linear',
                blend_in_ticks=0,blend_out_ticks=0,tracks=tracks,source_clip=tag,source_version=inputs['source_version'],
                target_view='tp',target_scope='body' if selected.all() else 'body_partial',view=None,phase=None,
                source_pose_sha256=ref(npz)['sha256'],condition='conditional_primary_'+a.domain+'_pose',
                source_loop_raw=int(raw[0x180]),
                time_policy='MC/editor adapter: source frames *20/30. Native clock and complete cyclic consumer not recovered.',
                reference_policy='All target tracks represent conditional primary output. Missing source controls retain actual C8; no source group hash is relabeled.',
                source_coverage=dict(primary_counts=selected.sum(axis=1).tolist(),absent_control_indices=untouched.tolist(),source_roles=role_presence),
                source_trajectory=motion,complete_native_composition=False,production_integrated=False)
            body.validate_runtime_shape(runtime,max_length_ticks=20*60);runtime_path=out/'runtime'/(name+'.json');save(runtime_path,runtime)
            animation=body.blockbench_animation(name,runtime,target_groups);animation['loop']='loop' if raw[0x180] else 'once';animation['length']=float(ticks[-1]/20)
            model['animations'].append(animation)
            report['clips'].append(dict(name=name,tag=tag,source=row['source'],source_bank_references=row['source_bank_references'],primary=ref(npz),runtime=ref(runtime_path),
                source_frames=clip['frames'],source_header_mode_raw=struct.unpack_from('<H',raw,0x146)[0],source_composition_mode_raw=raw[0x181],source_loop_raw=raw[0x180],
                original_selection=selection,source_bounds=bounds,source_group_raw8_hex=[raw[o:o+8].hex() for o in cg],target_group_raw8_hex=[rig[o:o+8].hex() for o in groups],
                primary_counts=selected.sum(axis=1).tolist(),source_roles=role_presence,default_context_hex=context_hex,samples=len(times),metrics=metrics,trajectory=motion,
                primary_reused_without_native_execution=bool(previous),cache_source=ref(cache_path) if previous else None,
                previous_target_failure=failed.get(tag) if previous else None,
                missing_original_selection_receipt=bool(previous and not old)))
            print(json.dumps(dict(converted=tag,primary_counts=selected.sum(axis=1).tolist(),direction=motion.get('direction_source_forward_left'))),flush=True)
            if not previous:del svm,cvm
        except Exception as e:
            report['failures'].append(dict(tag=tag,error=repr(e)));print(json.dumps(dict(failed=tag,error=repr(e))),flush=True)
    body.require(model['animations'][:len(base['animations'])]==base['animations'] and all(model[k]==base[k] for k in base if k!='animations'),'User base modified')
    bb=out/('guardian_native_'+a.domain+'_research.bbmodel');save(bb,model)
    report.update(status='conditional_'+a.domain+'_batch_converted_with_explicit_gaps',converted=len(report['clips']),blockbench=ref(bb),
        original_animations_preserved=len(base['animations']),total_animations=len(model['animations']),
        full_primary_clips=sum(all(c==72 for c in x['primary_counts']) for x in report['clips']),
        limitations=['Full primary coverage is not complete native runtime composition.',
            'Unaccepted group tails, auxiliary controls, weapon pose, live graph and loop/phase mixing remain unresolved.',
            'Static context probes do not establish current native live input assignments.',
            'Source trajectory is evidence only; actor position remains server-owned.',
            'Jump/fall/landing and independent FP remain separate source work; no production gait replacement in this tool.'])
    save(out/'output_index.json',report)
    if a.domain=='ground':export_profiles(references,report,out/'output_index.json',out)
    print(json.dumps(dict(converted=report['converted'],full_primary_clips=report['full_primary_clips'],failures=len(report['failures']),blockbench=str(bb))))


if __name__=='__main__':main()
