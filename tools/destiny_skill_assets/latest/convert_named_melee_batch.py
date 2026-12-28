"""Convert every new, bound 34B1 melee clip in one batch; preserve the supplied BB.

Original selected codec and original primary skeleton math are reused from the
Ball Lightning pipeline. Absent controls retain actual C8 bytes; selected
upper-body owners and their derived target FK/reference tracks are exported.
Reference tracks do not add animated source coverage. Source FP/TP and event
time are not assigned by this conversion.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import importlib.util
import json
import math
import struct
import sys
from pathlib import Path

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.path[:0] = [str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
import numpy as np
from trace_player import resource, u32
from trace_action_graph import typed
from divinity_current_native_index import CurrentNativeIndex
import current_control_codec as decoder
import solve_current_primary_controls as primary
import retarget_current_marksman_tp_candidate as body
import upper_body_target
from collect_named_melee_actions import ref, save

SKILLS = {
    2543177538: 'penumbral_blast', 4220332374: 'shield_throw',
    2299867342: 'pocket_singularity', 4016776975: 'weighted_knife',
    4016776972: 'knife_trick', 852252789: 'throwing_hammer',
    1470370539: 'celestial_fire', 1470370538: 'incinerator_snap',
}
OWNERS = {'torso.joint_rotation':'chest','torso.bend':'chest','head.rotation':'head',
    'leftArm.rotation':'leftArm','rightArm.rotation':'rightArm',
    'leftArm.joint_rotation':'leftForearm','leftArm.bend':'leftForearm',
    'rightArm.joint_rotation':'rightForearm','rightArm.bend':'rightForearm'}


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--routes',type=Path,required=True)
    ap.add_argument('--base',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--specs',type=Path,help='Optional inventory -> slug/scope table for other bound action batches')
    ap.add_argument('--native-image',type=Path,help='Explicit current-version offline image when the historical snapshot has been retired')
    ap.add_argument('--native-image-sha256',help='Pinned SHA256 of that offline image')
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    specs={k:dict(slug=v,scope='upper_body') for k,v in SKILLS.items()} if a.specs is None else {int(k):v for k,v in json.loads(a.specs.read_bytes()).items()}
    (out/'runtime').mkdir();(out/'source').mkdir()
    route_doc=json.loads(a.routes.read_bytes());base=json.loads(a.base.read_bytes());model=copy.deepcopy(base)
    groups_target=body.target_groups(base,allow_weapon_socket=True)
    rig=(EV/'raw/80C3AC72.bin').read_bytes();skel=(EV/'raw/80C3ABDE.bin').read_bytes()
    rp=resource(rig,24)[1];sp=resource(skel,24)[1]
    desc=typed(rig,rp+0xB8,52,0x80808C56);defs=typed(rig,rp+0xC8,32,0x80809F4F);groups=typed(rig,rp+0xA8,8,0x80808C5F)
    nodes=typed(skel,sp+0x90,16,0x80808642);binds=typed(skel,sp+0xA0,32,0x80809F4F);inverses=typed(skel,sp+0xB0,32,0x80809F4F)
    targets=np.array([struct.unpack_from('<h',rig,o+0x2C)[0] for o in desc],dtype='<i2')
    parents=np.array([struct.unpack_from('<i',skel,o+4)[0] for o in nodes],dtype='<i4');names=np.array([u32(skel,o) for o in nodes],dtype='<u4')
    body.require(sorted(targets.tolist())==list(range(72)),'Source output permutation changed')
    skeleton,=json.loads((EV/'player_structure.json').read_bytes())['skeletons'];bones=skeleton['bones']
    body.require(np.array_equal(names,np.array([int(z['name_hash'],16) for z in bones],dtype='<u4')),'Skeleton names differ')
    bind=np.array([z['object_rotation_xyzw']+z['object_translation_scale'] for z in bones],float)
    ids={role:{z['name_hash']:z['index'] for z in bones}[h] for role,h in body.ROLE_HASHES.items()};inverse={int(t):i for i,t in enumerate(targets)}
    defaults=b''.join(rig[o:o+32] for o in defs)
    prefix_path=_project_path(ROOT/('tools/destiny_skill_assets/latest/current_full_weight_prefix.py' if a.specs else 'build/current-snare-shared-prefix-20261011/probe_shared_prefix_consumer.py'))
    spec=importlib.util.spec_from_file_location('batch_original_prefix',prefix_path)
    prefix=importlib.util.module_from_spec(spec);spec.loader.exec_module(prefix)
    if bool(a.native_image)!=bool(a.native_image_sha256):ap.error('--native-image and --native-image-sha256 must be supplied together')
    native=CurrentNativeIndex(a.native_image,a.native_image_sha256) if a.native_image else CurrentNativeIndex(prefix.IMAGE)
    index=dict(status='started',tool=ref(__file__),routes=ref(a.routes),base=ref(a.base),rig=ref(EV/'raw/80C3AC72.bin'),skeleton=ref(EV/'raw/80C3ABDE.bin'),
        codec=ref(_project_path(ROOT/'tools/destiny_skill_assets/latest/current_control_codec.py')),prefix=ref(prefix_path),native_image=ref(native.path),
        upper_body_reference_adapter=ref(_project_path(Path(upper_body_target.__file__))),clips=[],failures=[],
        Blockbench_executed=False,game_executed=False,compiled=False,packaged=False)
    for route in route_doc['routes']:
        inv=route['inventory_hash']
        if inv not in specs: continue
        scope=specs[inv]['scope']
        tag=route['clip_hash'];slug=route.get('runtime_slug',specs[inv]['slug'])
        body.require(slug.replace('_','').isalnum(),'Invalid runtime action slug')
        name='native_245048_'+slug+'_'+tag[-4:].lower()
        try:
            raw=_project_path(Path(route['clip_source']['path'])).read_bytes()
            body.require(ref(route['clip_source']['path'])==route['clip_source'],'Route source changed')
            clip=decoder.parse_clip(raw);cg=typed(raw,0x170,8,0x80808C5F)
            groups_match=len(cg)==len(groups)==4 and all(raw[c:c+8]==rig[g:g+8] for c,g in zip(cg,groups))
            body.require(groups_match or specs[inv].get('group_policy')=='original_shared_prefix','Ordered source groups differ')
            body.require(clip['channel_span']==72 and raw[0x181:0x183] in (bytes([2,0]),bytes([0,0])),'Unhandled current source domain')
            cvm=prefix.PrefixVM(native,rig,groups);cvm.load_source(raw,72)
            bounds=cvm.source_bounds_and_prefix();selection,views=cvm.build_original_views(bounds,raw)
            selected=np.zeros((3,72),bool)
            for view in selection['views']:
                for lane,row in zip(selected,view): lane[row['selected_source_channels']]=True
            selected_owners={k:v for k,v in OWNERS.items() if selected[:,inverse[ids[v]]].all()}
            core_present=all(selected[:,inverse[ids[role]]].all() for role in ('pelvis','leftLeg','rightLeg'))
            if scope=='auto':
                scope='body' if selected.all() else 'body_partial' if core_present else 'upper_body'
            body.require(scope in ('body','body_partial') or len(selected_owners)>=5,'Too few admitted upper-body owners')
            if a.specs is None:body.require(len(selected_owners)==len(OWNERS),'Requested track owner absent')
            if scope=='body':body.require(selected.all(),'Full body batch requires all source primary channels present')
            if scope=='body_partial':body.require(core_present,'Partial body requires selected pelvis and both upper legs')
            untouched=np.flatnonzero(~selected.any(axis=0))
            svm=primary.PrimarySolver(native,rig,skel,desc,defs,nodes,binds,inverses);ctx=svm.initialize_root_pair();svm.initialize_masks()
            times=np.arange((clip['frames']-1)*2+1,dtype=np.float32)*.5;controls=[];poses=[]
            for time in times:
                output=cvm.sample_selected(clip,float(time),defaults,views)
                for ch in untouched: body.require(output[ch*32:ch*32+32]==defaults[ch*32:ch*32+32],'Absent C8 overwritten')
                pose,_=svm.solve_primary(output);p=np.frombuffer(pose,'<f4').reshape(72,8).copy()
                body.require(np.isfinite(p).all(),'Nonfinite native primary pose')
                controls.append(np.frombuffer(output,'<f4').reshape(72,8).copy());poses.append(p)
            poses=np.stack(poses);npz=out/'source'/(tag+'.conditional_primary.npz')
            np.savez_compressed(npz,times_source_frames=times,primary_controls=np.stack(controls),conditional_object_poses=poses,
                selected_primary_presence_scale_rotation_translation=selected,unchanged_C8_source_controls=np.frombuffer(defaults,'<f4').reshape(72,8),
                unselected_control_indices=untouched.astype('<i2'),parents=parents,name_hashes=names,descriptor_output_targets=targets,source_bind=bind)
            events=[]
            for o in typed(raw,0x160,8,0x80808C08):
                cls,t=resource(raw,o)
                events.append(dict(pointer_offset=o,schema=f'{cls:08X}',offset=t,raw_first8=raw[t:t+8].hex(),source_frame=struct.unpack_from('<h',raw,t)[0],
                    marker=u32(raw,t+4) if cls==0x80808C1A else None,meaning='unassigned'))
            contract=dict(status='named_static_conditional_action_and_primary_pose',source_version=route_doc['source_version'],route=route,primary=ref(npz),
                original_selection=selection,source_bounds=bounds,ordered_source_groups_match=groups_match,
                original_group_raw8_hex=[raw[o:o+8].hex() for o in cg],target_group_raw8_hex=[rig[o:o+8].hex() for o in groups],
                source_frames=clip['frames'],source_channels=72,events=events,primary_counts=selected.sum(axis=1).tolist(),
                absent_indices=untouched.tolist(),source_rig='80C3AC72',source_skeleton='80C3ABDE',default_context_hex=ctx.hex(),
                binding_scope=route.get('binding_scope','exact_named_item_static_modifier'),
                confirmed=dict(named_static_binding=True,conditional_primary=True,actual_activation=False,source_view=False,source_phase=False,native_event_semantics=False,complete_composition=False),
                limitations=['Absent channels retain raw C8; retained defaults are not additional animation coverage.','Original shared-prefix selection and original primary solver only; independent auxiliary and complete live mixing omitted.'])
            cp=out/'source'/(tag+'.source_contract.json');save(cp,contract)
            ticks=times.astype(float)*20/30;alltracks,metrics=body.retarget_body(poses.astype(float),bind,ids,ticks)
            tracks=alltracks if scope in ('body','body_partial') else upper_body_target.compose(alltracks,selected_owners)
            body.require(float(np.abs(poses[:,:,7]-1).max())<2e-5,'Animated scale unsupported')
            context=route['catalog_contexts'][0]
            target=dict(length_ticks=int(math.ceil(ticks[-1])),rig='blockbench_local_v2',interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,tracks=tracks,
                source_clip=tag,source_version=route_doc['source_version'],inventory_hash=inv,character_class=context['character_class'],element=context['element'],skill=context['name'],
                view=None,phase=None,target_view='tp',target_scope=scope,condition='conditional_primary_body' if scope=='body' else 'conditional_partial_primary_body' if scope=='body_partial' else 'conditional_sparse_primary_overlay',source_contract=ref(cp),source_pose_sha256=ref(npz)['sha256'],
                time_policy=dict(formula='MC tick = source frame *20/30',meaning='MC/editor adapter; native clock unknown'),
                source_coverage=dict(primary_counts=selected.sum(axis=1).tolist(),absent_control_indices=untouched.tolist(),tracks=list(tracks)),
                family_inventory_hashes=route.get('family_inventory_hashes',[inv]),binding_scope=route.get('binding_scope','exact_named_item_static_modifier'),
                complete_clip_decoded=False,source_FP_TP_verified=False,original_event_semantics_verified=False,auxiliary_streams_included=False)
            if scope=='upper_body':
                target['upper_body_reference_adapter']=upper_body_target.contract(selected_owners)
                target['upper_body_geometry']=upper_body_target.geometry_report(tracks)
            elif scope=='body_partial':
                target['partial_body_reference_policy']='Selected pelvis/upper-leg controls require a body mask. All target tracks represent the retained conditional pose, including unselected C8 reference dependencies; source primary coverage remains partial.'
                target['source_scope_warning']='Accepted shared prefix is incomplete decoding, not evidence of an upper-body-only source action.'
            body.validate_runtime_shape(target);rpout=out/'runtime'/(name+'.json');save(rpout,target)
            model['animations'].append(body.blockbench_animation(name,target,groups_target))
            index['clips'].append(dict(name=name,inventory_hash=inv,skill=context['name'],runtime=ref(rpout),source_contract=ref(cp),primary=ref(npz),samples=len(times),tracks=len(tracks),metrics=metrics))
            print(json.dumps(dict(converted=name,samples=len(times))),flush=True)
            del svm,cvm
        except Exception as e:
            index['failures'].append(dict(inventory_hash=inv,clip=tag,error=repr(e)))
            print(json.dumps(dict(failed=name,error=repr(e))),flush=True)
    body.require(model['animations'][:len(base['animations'])]==base['animations'] and all(model[k]==base[k] for k in base if k!='animations'),'Base edited')
    bb=out/'guardian_skill_release_batch.bbmodel';save(bb,model)
    index.update(status='batch_converted_with_explicit_gaps' if index['failures'] else 'batch_converted',blockbench=ref(bb),preserved_animations=len(base['animations']),total_animations=len(model['animations']),
        limits=dict(source_FP_clips=0,source_view_assignments=0,native_event_times=0,MC_first_person='Existing player-body/cast-arm adapter; separate native FP not recovered',
            exported_scopes={r['name']:json.loads(_project_path(Path(r['runtime']['path'])).read_bytes())['target_scope'] for r in index['clips']},
            omitted=['global root displacement','wrist/finger/twist target detail','weapon attachment/FP grip','unselected C8 as animation coverage']
                +([] if a.specs else ['pelvis/legs position'])))
    save(out/'output_index.json',index)
    print(json.dumps(dict(converted=len(index['clips']),failures=len(index['failures']),blockbench=str(bb))))


if __name__=='__main__': main()
