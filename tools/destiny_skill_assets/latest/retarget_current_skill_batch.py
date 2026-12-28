"""Convert three retained current primary pose streams to MC body runtime clips.

Only pure, fingerprint-locked retarget/serialization functions are reused. No
native decoder, Blockbench application, Minecraft client, or gameplay code runs.
The approved 53+A9F9 target project is copied and three animations are appended.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
import math
import struct
from pathlib import Path
import sys
from datetime import datetime, timezone

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
SOURCE = 'art/abilities/d2_skills_245048_20261010'
MODULE = 'tools/destiny_skill_assets/latest/retarget_current_marksman_tp_candidate.py'
MODULE_SHA = '30847fcee811ff6e7d240b19cfe1b38bc4dcfa89f7623da4bea4ef6e39638d5d'
TEMPLATE = SOURCE+'/marksman_tp_candidate/single_a9f9_20261011_run1/marksman_conditional_target_tp.bbmodel'
TEMPLATE_SHA = '225b7e750e60af5fa26d0774f31ae4c525490da09230576710ea9d2fc7ee666f'
CODEC_EVIDENCE = SOURCE+'/marksman_tp_candidate/single_a9f9_20261011_run1/blockbench_legacy_codec_evidence.json'
STRUCTURE = SOURCE+'/player_structure.json'
SKELETON = SOURCE+'/raw/80C3ABDE.bin'
RIG = SOURCE+'/raw/80C3AC72.bin'
SNARE = SOURCE+'/source_authoring/snare_conditional_primary_20261011'
THUNDER = SOURCE+'/source_authoring/thunderclap_work6_conditional_primary_20261011'
PINS = {
    MODULE: MODULE_SHA,
    TEMPLATE: TEMPLATE_SHA,
    CODEC_EVIDENCE: '7111105cd1c52f69f22b765ddb7a1ba125eb5fc2c63acab45f6dc78633f4410e',
    STRUCTURE: 'dbb76f0f9b267fb29a0c95148466587fcb37268b3df9f56d6b87059a29c9579a',
    SKELETON: '42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc',
    RIG: '16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048',
    SNARE+'/pipeline_index.json': '5d7651adf016d47fae868483dc62ca012241725f7f2519b629d2734fb9a45746',
    SNARE+'/primary/snare_shared_prefix_consumer.json': '1537d08ccbbaa48e621a77b5eede1547774c9de1721782bd2bc933230cfb6166',
    SNARE+'/primary/80A8A80A.shared_prefix_primary_conditional.npz': '7be8be9fbe6af73e071874b9021fd0b984eb0de120fe9cbca67ab5a7ebe90926',
    SNARE+'/primary/80A8A8D8.shared_prefix_primary_conditional.npz': '38efb9506ce7f46026ffdc723b8fbdc90bfaa26a35df8f45eb6294dc3755e331',
    SNARE+'/raw_strict_reader/80A8A80A.bin': 'ac03900fe302ecb6cdaf09374b08adf8cba466b7176cde1ebef3fb142481bcee',
    SNARE+'/raw_strict_reader/80A8A8D8.bin': 'd195b37f48cb8aece2b47b4794fc06d149161a864244dc9d46922ea43569a05a',
    'build/current-snare-source-evidence-20261011/run1/conditional_clip_index.json': '2f4eb56c74a21fce0d23080e4bbdce59389729a14dfbf182e1f887ed3a7f9bf3',
    THUNDER+'/pipeline_index.json': '6102b5f437382b03613aea5dfabd7522db688cda8e7b93a472a43fccf665eb62',
    THUNDER+'/primary/thunderclap_primary_source_contract.json': '6d896832b3dcf5ac98429147249f1afa597894ae87f7c5a3fdbace7c02637e87',
    THUNDER+'/action_reference/thunderclap_action_clip_contract.json': '81db3c6698d3e3856eadd11d39dc21ba0d132d9a4b4368f06d39abefce127351',
    THUNDER+'/primary/80A8ABF6.conditional_primary_source_poses.npz': '96d0ff171669719bd4d6547f2364f37d24ff5bcbf2f8db26b23cbb8b4a7da780',
}

# Owners are mapped through the original descriptor+2C permutation. The
# retained C8 pelvis and forearm records are explicit reference inputs only;
# they do not authorize pelvis/leg/forearm tracks in a partial-source overlay.
SPARSE_TRACKS = {
    'torso.joint_rotation': ('chest', ['pelvis', 'chest']),
    'torso.bend': ('chest', ['pelvis', 'chest']),
    'head.rotation': ('head', ['head']),
    'leftArm.rotation': ('leftArm', ['leftArm', 'leftForearm']),
    'rightArm.rotation': ('rightArm', ['rightArm', 'rightForearm']),
}


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def ref(path):
    p=_project_path(Path(path)).resolve()
    return dict(path=str(p),bytes=p.stat().st_size,sha256=sha(p))


def require(test, message):
    if not test:
        raise ValueError(message)


def save(path, value):
    with _project_path(Path(path)).open('x',encoding='utf-8') as stream:
        json.dump(value,stream,ensure_ascii=False,allow_nan=False,separators=(',',':'))
        stream.write('\n')


def recipe():
    common=dict(source_skeleton='80C3ABDE',source_rig='80C3AC72',source_view=None,
        source_phase=None,source_variant=None,target_view='tp',target_scope='body',
        actual_skill_rig_selected=False,complete_native_composition=False)
    return dict(source_version='245048.26.10.05.2202.v500_live.main',
        input_sha256=PINS,template=TEMPLATE,
        reuse_functions=['retarget_body','validate_runtime_shape','target_groups','blockbench_animation'],
        serialization_evidence=dict(path=CODEC_EVIDENCE,scope='Frozen approved A9F9 4.10 serialization contract. Current Blockbench application is neither required nor executed.'),
        time_policy=dict(formula='mc_tick = float64(source_frame) * 20 / 30',
            source_frames_per_editor_second=30,mc_ticks_per_second=20,
            scope='Explicit MC/editor timing adaptation; original live playback clock and physical source seconds are not asserted.',
            length_policy='ceil(last_key_tick); hold last supplied pose to integral end; no extra pose samples'),
        root_policy='Existing body retarget removes source root horizontal X/Y from the visual pelvis. Raw source root retained in sidecar; no server motion curve is emitted.',
        partial_overlay_policy=dict(track_keys=list(SPARSE_TRACKS),
            rule='Export only selected chest/head/upper-arm owners, using descriptor+2C source-node mapping. Retained C8 pelvis and forearm geometry are conditional reference inputs, not extra animated coverage.',
            excluded='All position, pelvis rotation, legs, elbow joint/bend and body zero tracks are omitted for Snare. No bind/default-filled full-body animation is emitted.'),
        clips=[dict(**common,source_clip='80A8ABF6',runtime_name='native_245048_thunderclap_abf6',
            character_class='titan',element='arc',skill='Thunderclap',inventory_hash=2708585279,
            pose=THUNDER+'/primary/80A8ABF6.conditional_primary_source_poses.npz',
            pose_key='conditional_source_order_object_poses_xyzw_xyzs',time_key='source_frame_times',
            names_key='source_name_hashes_u32',parents_key='source_parent_indices_i32',
            source_bind_key='source_object_bind_xyzw_xyzs',expected_samples=47,source_frame_count=24,
            source_pipeline=THUNDER+'/pipeline_index.json',primary_receipt=THUNDER+'/primary/thunderclap_primary_source_contract.json',
            primary_scope='Ordered source groups match configuredAC72; full primary control lanes, original default context/root conditions; auxiliary streams excluded.'),
        dict(**common,source_clip='80A8A80A',runtime_name='native_245048_snare_a80a',
            character_class='hunter',element='void',skill='Snare Bomb',inventory_hash=1139822081,
            pose=SNARE+'/primary/80A8A80A.shared_prefix_primary_conditional.npz',
            pose_key='conditional_object_poses',time_key='times_source_frames',names_key='name_hashes',parents_key='parents',
            source_bind_key=None,expected_samples=55,source_frame_count=28,
            primary_channels=list(range(7,19)),conversion_status='conditional_sparse_overlay_candidate',
            source_pipeline=SNARE+'/pipeline_index.json',primary_receipt=SNARE+'/primary/snare_shared_prefix_consumer.json',
            primary_scope='Original shared-prefix consumer under configuredAC72; unselected lanes retain sourceC8; actualprofile/view and auxiliary composition unresolved.'),
        dict(**common,source_clip='80A8A8D8',runtime_name='native_245048_snare_a8d8',
            character_class='hunter',element='void',skill='Snare Bomb',inventory_hash=1139822081,
            pose=SNARE+'/primary/80A8A8D8.shared_prefix_primary_conditional.npz',
            pose_key='conditional_object_poses',time_key='times_source_frames',names_key='name_hashes',parents_key='parents',
            source_bind_key=None,expected_samples=57,source_frame_count=29,
            primary_channels=list(range(7,49)),conversion_status='conditional_sparse_overlay',
            source_pipeline=SNARE+'/pipeline_index.json',primary_receipt=SNARE+'/primary/snare_shared_prefix_consumer.json',
            primary_scope='Original shared-prefix consumer under configuredAC72; unselected lanes retain sourceC8; actualprofile/view and auxiliary composition unresolved.')])


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',required=True,type=Path)
    ap.add_argument('--recipe',type=Path,help='Replay an identical emitted conversion_recipe.json; different inputs are refused.')
    args=ap.parse_args(); out=args.out.resolve()
    if out.exists():
        raise FileExistsError('Refuse to overwrite existing output directory: '+str(out))
    out.mkdir(parents=True)
    index_path=out/'output_index.json'
    index=dict(status='STARTED',started_utc=datetime.now(timezone.utc).isoformat(),tool=ref(__file__))
    try:
        config=recipe()
        if args.recipe:
            require(json.loads(args.recipe.read_text(encoding='utf-8'))==config,'Recipe differs from the three locked source inputs')
            index['replayed_recipe']=ref(args.recipe)
        inputs=[]
        for p,h in PINS.items():
            z=ref(_project_path(ROOT/p)); require(z['sha256']==h,'Frozen dependency changed: '+p); inputs.append(z)
        sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/destiny_skill_assets/latest'))]
        import numpy as np
        import scipy
        import retarget_current_marksman_tp_candidate as body
        require(_project_path(Path(body.__file__)).resolve()==(_project_path(ROOT/MODULE)).resolve(),'Wrong body-retarget module imported')
        skeleton,=json.loads((_project_path(ROOT/STRUCTURE)).read_bytes())['skeletons']
        require(skeleton['component']=='80C3ABDE' and skeleton['source_sha256']==PINS[SKELETON],'Source skeleton differs')
        bones=skeleton['bones']
        require(len(bones)==72 and [b['index'] for b in bones]==list(range(72)),'Source node domain differs')
        hashes=np.array([int(b['name_hash'],16) for b in bones],dtype=np.uint32)
        parents=np.array([b['parent'] for b in bones],dtype=np.int32)
        lookup={b['name_hash']:b['index'] for b in bones}
        require(len(lookup)==72,'Duplicate source node hash')
        ids={role:lookup[value] for role,value in body.ROLE_HASHES.items()}
        driver=json.loads((_project_path(ROOT/(SNARE+'/primary/snare_shared_prefix_consumer.json'))).read_bytes())['conditional_source_driver_mapping']
        driver_rows=driver['rows']
        require(driver['nonidentity_target_permutation'] and driver['parent_matches']==72 and len(driver_rows)==72,
            'Expected original descriptor output mapping evidence')
        target_from_control=np.array([z['output_source_node_index'] for z in driver_rows],dtype=np.int32)
        require(sorted(target_from_control.tolist())==list(range(72)),'Descriptor outputs are not a full permutation')
        control_from_target={int(target):i for i,target in enumerate(target_from_control)}
        rig_raw=(_project_path(ROOT/RIG)).read_bytes()
        for i,z in enumerate(driver_rows):
            require(z['control_buffer_ordinal']==i and struct.unpack_from('<h',rig_raw,z['descriptor_offset']+0x2C)[0]==z['output_source_node_index'],
                'Original descriptor+2C differs from frozen mapping')
            require(struct.unpack_from('<h',rig_raw,z['descriptor_offset']+4)[0]==parents[z['output_source_node_index']],
                'Descriptor parent/source hierarchy differs')
        bind=np.array([b['object_rotation_xyzw']+b['object_translation_scale'] for b in bones],dtype=float)
        template=json.loads((_project_path(ROOT/TEMPLATE)).read_bytes())
        require(template['meta']['format_version']=='4.10','Target serialization format differs')
        require(len(template['animations'])==54 and sum(a['name']=='native_80a8a9f9_conditional_tp_primary' for a in template['animations'])==1,
            'Expected unchanged original53 plus approvedA9F9 target')
        groups=body.target_groups(template); model=copy.deepcopy(template)
        codec=dict(frozen_approved_project_evidence=ref(_project_path(ROOT/CODEC_EVIDENCE)),
            evidence=json.loads((_project_path(ROOT/CODEC_EVIDENCE)).read_bytes()),
            current_installed_Blockbench_checked=False,Blockbench_application_executed=False,
            scope='Reuse the approved A9F9 project serialization, not a new claim about the currently installed application.')
        outputs=[]; evidence=[]; roots=[]; coverage=[]
        for row in config['clips']:
            path=_project_path(ROOT/row['pose'])
            with np.load(path,allow_pickle=False) as data:
                poses=data[row['pose_key']].astype(float); frames=data[row['time_key']].astype(float)
                require(poses.shape==(row['expected_samples'],72,8) and frames.shape==(row['expected_samples'],),'Source pose/time dimensions differ')
                require(np.array_equal(data[row['names_key']],hashes) and np.array_equal(data[row['parents_key']],parents),'Source node hash/order/hierarchy differs fromABDE')
                require(np.isfinite(poses).all() and np.isfinite(frames).all() and frames[0]==0 and np.all(np.diff(frames)>0),'Malformed source pose/time')
                require(frames[-1]==row['source_frame_count']-1,'Source last frame differs')
                if row['source_bind_key']:
                    require(np.array_equal(data[row['source_bind_key']].astype(float),bind),'Explicit source object bind differs')
                unselected=data['unselected_control_indices'].tolist() if 'unselected_control_indices' in data else []
                require(np.array_equal(data['descriptor_output_targets' if row['skill']=='Snare Bomb' else 'descriptor_output_targets_i16'],target_from_control),
                    'Pose descriptor permutation differs from source rig')
                presence=data['selected_primary_presence_scale_rotation_translation' if row['skill']=='Snare Bomb' else 'primary_presence_scale_rotation_translation']
                if row['skill']=='Snare Bomb':
                    require(presence.shape==(3,72) and all(np.flatnonzero(lane).tolist()==row['primary_channels'] for lane in presence),
                        'Sparse source coverage differs')
                else:
                    require(presence.shape==(len(frames),3,72) and presence.all(),'Thunderclap primary is not full-lane')
            scale_error=float(np.max(np.abs(poses[:,:,7]-1)))
            require(scale_error<2e-5,'Significant animated scale unsupported by this target subset')
            ticks=frames*20.0/30.0
            tracks,metrics=body.retarget_body(poses,bind,ids,ticks)
            complete_track_keys=list(tracks)
            selected=row.get('primary_channels',list(range(72)))
            selected_set=set(selected)
            track_coverage=[]
            if row['skill']=='Snare Bomb':
                for key,(owner,read_roles) in SPARSE_TRACKS.items():
                    require(control_from_target[ids[owner]] in selected_set,'Requested sparse target owner has no selected source control: '+owner)
                    dependencies=[dict(host_role=role,source_node=ids[role],control_ordinal=control_from_target[ids[role]],
                        source_control_selected=control_from_target[ids[role]] in selected_set,
                        scope='selected source owner' if role==owner else 'conditional retained C8/anatomical reference input') for role in read_roles]
                    track_coverage.append(dict(track=key,selected_owner=owner,source_read_dependencies=dependencies))
                tracks={key:tracks[key] for key in SPARSE_TRACKS}
                require(not any(key.endswith('.position') or key.startswith(('leftLeg.','rightLeg.','body.')) for key in tracks),
                    'Sparse overlay contains an uncovered target track')
            else:
                track_coverage=[dict(track=key,scope='Full primary source controls under configured rig/default-context conditions') for key in tracks]
            clip_coverage=dict(source_clip=row['source_clip'],source_control_domain=72,
                selected_primary_control_indices=selected,unselected_C8_control_indices=unselected,
                selected_source_node_indices=[int(target_from_control[i]) for i in selected],
                descriptor_mapping='control ordinal -> original descriptor+2C -> source node; identity indexing is not assumed',
                target_track_keys=list(tracks),excluded_target_track_keys=[key for key in complete_track_keys if key not in tracks],
                track_dependencies=track_coverage,complete_body_coverage=row['skill']!='Snare Bomb',
                retained_C8_inputs_are_extra_animation_coverage=False,
                omitted_source_detail='MC body subset has no independent spine/scapula/wrist/finger slots; selected detail not represented by these tracks remains omitted.',
                actual_runtime_profile_view_or_source_rig_verified=False)
            coverage.append(clip_coverage)
            clip=dict(length_ticks=int(math.ceil(float(ticks[-1]))),rig='blockbench_local_v2',interpolation='linear',
                blend_in_ticks=0,blend_out_ticks=0,tracks=tracks,source_clip=row['source_clip'],
                source_pose_sha256=PINS[row['pose']],source_version=config['source_version'],
                character_class=row['character_class'],element=row['element'],skill=row['skill'],inventory_hash=row['inventory_hash'],
                view=None,phase=None,variant=None,target_view='tp',target_scope='body',
                condition='conditional_source_primary_only' if row['skill']!='Snare Bomb' else row['conversion_status'],
                overlay_scope='full_primary_body' if row['skill']!='Snare Bomb' else 'sparse_chest_head_upper_arms',
                source_coverage=clip_coverage,source_skeleton='80C3ABDE',source_rig='80C3AC72',
                actual_skill_rig_selected=False,actual_branch_activation_verified=False,
                native_playback_clock_verified=False,source_FP_TP_verified=False,complete_clip_decoded=False,
                auxiliary_streams_included=False,original_event_semantics_verified=False,
                time_policy=config['time_policy'],source_primary_scope=row['primary_scope'],
                description='Current named source primary pose -> conditional MC body target; native view, phase and complete composition remain unresolved.')
            body.validate_runtime_shape(clip)
            name=row['runtime_name']
            require(name not in {a['name'] for a in model['animations']},'Animation name collision: '+name)
            model['animations'].append(body.blockbench_animation(name,clip,groups))
            (out/'runtime').mkdir(exist_ok=True)
            target=out/'runtime'/(name+'.json'); save(target,clip)
            pipeline=json.loads((_project_path(ROOT/row['source_pipeline'])).read_bytes())
            require(pipeline['source_version']==config['source_version'],'Source pipeline version differs')
            if row['skill']=='Snare Bomb':
                source,=[z for z in pipeline['clips'] if z['source_hash']==row['source_clip']]
                require(source['primary_pose_artifact']['sha256']==PINS[row['pose']],'Snare pipeline pose identity differs')
                binding=source['source_reference_evidence']
                evidence.append(dict(source_clip=row['source_clip'],pipeline=ref(_project_path(ROOT/row['source_pipeline'])),
                    primary_receipt=ref(_project_path(ROOT/row['primary_receipt'])),source_binding_receipt=binding,
                    source_reference_record=source['source_reference_record'],current_package_entry=source['current_package_entry'],
                    original_duration_getter=source['original_duration_getter'],duration_unit='unknown'))
            else:
                require(pipeline['clip']['source_hash']==row['source_clip'] and pipeline['clip']['source_original_primary_pose']['sha256']==PINS[row['pose']],
                    'Thunderclap pipeline pose identity differs')
                evidence.append(dict(source_clip=row['source_clip'],pipeline=ref(_project_path(ROOT/row['source_pipeline'])),
                    primary_receipt=ref(_project_path(ROOT/row['primary_receipt'])),source_binding_receipt=pipeline['source_reference'],
                    source_clip_record=pipeline['clip'],boundaries=pipeline['boundaries']))
            roots.append(dict(source_clip=row['source_clip'],times_source_frames=frames.tolist(),mc_key_ticks=ticks.tolist(),
                source_root_xyzw_xyzs=poses[:,0].tolist(),unselected_C8_control_indices=unselected,
                scope='Preserved source math input/output only; not a server displacement, gameplay event clock or actual live root transform.'))
            outputs.append(dict(source_clip=row['source_clip'],runtime_name=name,runtime=ref(target),
                samples=len(frames),tracks=len(tracks),first_source_frame=float(frames[0]),last_source_frame=float(frames[-1]),
                last_MC_key_tick=float(ticks[-1]),length_ticks=clip['length_ticks'],
                scale_max_deviation_omitted=scale_error,metrics=metrics,
                source_primary_control_count=len(selected),target_track_keys=list(tracks),
                conversion_status=row.get('conversion_status','conditional_full_primary_body'),
                source_view=None,source_phase=None,target_view='tp',target_scope='body',
                actual_source_rig_selected=False,MOD_integrated=False,in_game_verified=False))
        require(len(model['animations'])==57 and model['animations'][:54]==template['animations'],'Approved prior animations changed')
        require(all(model[k]==template[k] for k in template if k!='animations') and set(model)==set(template),'Target geometry/binds/wrapper/metadata changed')
        save(out/'conditional_skill_batch.bbmodel',model)
        save(out/'conversion_recipe.json',config)
        save(out/'source_evidence_index.json',dict(source_version=config['source_version'],clips=evidence))
        save(out/'source_root_and_time_sidecar.json',dict(clips=roots,root_policy=config['root_policy']))
        save(out/'coverage_index.json',dict(clips=coverage,partial_policy=config['partial_overlay_policy'],
            source_driver_evidence=ref(_project_path(ROOT/(SNARE+'/primary/snare_shared_prefix_consumer.json'))),source_rig=ref(_project_path(ROOT/RIG))))
        save(out/'mapping.json',dict(source_skeleton='80C3ABDE',source_skeleton_sha256=PINS[SKELETON],
            source_rig='80C3AC72',basis=body.C.tolist(),basis_determinant=float(np.linalg.det(body.C)),
            unit_policy='Existing12/sourcebindpelvisZ MC proportion adapter; physical source units unverified.',
            roles=[dict(host_role=k,source_hash=body.ROLE_HASHES[k],source_index=v,source_parent=bones[v]['parent']) for k,v in ids.items()],
            target_groups=[dict(name=k,uuid=v['node']['uuid'],origin=v['node']['origin'],rotation=v['node'].get('rotation',[0,0,0]),parent=v['parent']) for k,v in groups.items()],
            source_human_readable_anatomical_names_verified=False))
        save(out/'blockbench_legacy_codec_evidence.json',codec)
        save(out/'losses_and_limits.json',dict(scope='Three conditional MC body targets, not completed original FP/TP or skills.',
            preserved='All54 approved template animations and all original model content retained. Only three animations appended.',
            omitted=['Auxiliary/named streams and native composition', 'Weapon/grip/socket transforms',
                'Independent spine/scapula/twist/wrist/finger/toe/facial/accessory motion not representable by MC body slots',
                'Uniform scale deviations below2e-5; larger deviations rejected', 'Root/world displacement and gameplay events'],
            source_conditions=['ConfiguredAC72/ABDE does not establish actual skill/view/actor selection.',
                'Snare emits five sparse tracks only. Retained C8 pelvis/forearm inputs are conditional references; no position/leg/elbow/body zero tracks are exported.',
                'Native stage, release timing, view and actual live playback clock remain unresolved.'],
            serialization='Existing4.10 template wrapper retained. Inverse pre5 migration applied only to new numeric keys; no new whole-model180 transform or mirror.',
            not_run=['Blockbench application', 'Minecraft', 'native decoder', 'production integration', 'additional action validation']))
        require(all(sha(_project_path(ROOT/p))==h for p,h in PINS.items()),'Read-only input changed during conversion')
        index.update(status='three_conditional_MC_body_clips_converted',source_version=config['source_version'],inputs=inputs,
            runtime_versions=dict(python=sys.version,numpy=np.__version__,scipy=scipy.__version__),
            reused_math_module=ref(_project_path(ROOT/MODULE)),template=ref(_project_path(ROOT/TEMPLATE)),outputs=outputs,
            counts=dict(runtime_clips=3,source_pose_samples=sum(z['samples'] for z in outputs),source_bones=72,
                previous_animations_preserved=54,appended_animations=3,total_editable_animations=57,
                native_FP_conversions=0,MOD_integrated=0,in_game_verified=0),
            confirmed=dict(source_pose_hash_order_and_hierarchy_compatibility=True,pure_body_conversion_completed=True,
                all_original_target_content_preserved=True,actual_source_rig_or_view_selected=False,
                original_release_phase_verified=False,complete_native_composition=False,
                Blockbench_application_executed=False,MC_executed=False,production_files_modified=False),
            ended_utc=datetime.now(timezone.utc).isoformat())
        index['artifacts']=[dict(path=str(p.relative_to(out)),bytes=p.stat().st_size,sha256=sha(p))
            for p in sorted(out.rglob('*')) if p.is_file() and p!=index_path]
    except Exception as exc:
        index.update(status='REJECTED',error=type(exc).__name__+': '+str(exc),ended_utc=datetime.now(timezone.utc).isoformat())
        raise
    finally:
        index_path.write_text(json.dumps(index,ensure_ascii=False,allow_nan=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(index=str(index_path),index_sha256=sha(index_path),tool_sha256=sha(__file__),counts=index['counts'])))


if __name__=='__main__':
    main()
