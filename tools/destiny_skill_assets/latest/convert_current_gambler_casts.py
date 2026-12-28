"""Four source-bound Gambler primary clips, conditional source solve and MC export.

The current pure codec and frozen original DC9D80 ABI are reused, never the old
compatibility backend. Full primary lanes are required. Runtime view, direction,
complete composition and gameplay events are deliberately not inferred.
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
from pathlib import Path
import sqlite3
import struct
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
SOURCE = 'art/abilities/d2_skills_245048_20261010'
TEMPLATE = SOURCE+'/batch_casts_20261011/run2/conditional_skill_batch.bbmodel'
JOIN = 'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json'
MAIN = 'build/current-hunter-dodge-source-20261011/raw/80C3223D.bin'
MODIFIER = 'build/current-hunter-dodge-source-20261011/raw/80C36BB5.bin'
WRAPPER = 'build/current_ability_bind_followup/selector_ad8_raw/80C36BB8.bin'
MARKSMAN = 'build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json'
IMAGE = 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'
CODEC_EVIDENCE = SOURCE+'/marksman_tp_candidate/single_a9f9_20261011_run1/blockbench_legacy_codec_evidence.json'
PINS = {
    'tools/destiny_skill_assets/latest/solve_current_primary_controls.py':'ccfbc8ed28b93e3b63b9133faa17e5cd74ee749e074df2356f0258428e52f394',
    'tools/destiny_skill_assets/latest/current_control_codec.py':'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43',
    'tools/destiny_skill_assets/latest/current_codec_primitives.py':'31a5185f8f79c715afee112b21318bec0edabbef1b60d3f62412f9f733966c96',
    'tools/destiny_skill_assets/latest/probe_current_default_solver.py':'471b1c58e13a961f6e2f7bb10f7eec2335d1508217d4d71e0602ebcccb96e389',
    'tools/destiny_skill_assets/latest/trace_action_graph.py':'a33cbc1b33aa2c4bd1edf493e71398630b20b3c38c8629e22c056b0c04e34974',
    'tools/destiny_skill_assets/latest/trace_player.py':'3da2a6b8dc52f301f50feddc052fd945e52c8a92eeb1c25cd7e673e513455e96',
    'tools/weapon_pipeline/divinity_current_native_index.py':'5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'tools/destiny_skill_assets/latest/retarget_current_marksman_tp_candidate.py':'30847fcee811ff6e7d240b19cfe1b38bc4dcfa89f7623da4bea4ef6e39638d5d',
    SOURCE+'/source_lock_extended.json':'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
    SOURCE+'/raw/80C3AC72.bin':'16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048',
    SOURCE+'/raw/80C3ABDE.bin':'42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc',
    SOURCE+'/raw/80DE1229.bin':'a2b36b7dce46aaa9804832d8b576fbcaaaad3858b0afda4ceb565350e452caab',
    SOURCE+'/raw/80C2FF9C.bin':'671bddcea89011adbcf2052f14391bc371847f495ad867535a46f62d2e484651',
    SOURCE+'/raw/80C2FF98.bin':'4fc64c6bc3401d2f64e639010c2d2ca0d8b2e7835e41c5095cc325f02fe0ae45',
    SOURCE+'/raw/80C0C0E3.bin':'d126c2a490fc659d7a729ac472a69f4eb1a3d0eba37a22385eb294f49ce6301b',
    SOURCE+'/raw/80A8A8D5.bin':'6bbf67d48212b9d175bcfcc67eaade43047dce00af84b7aa74a9d32b73c24f46',
    SOURCE+'/raw/80A8A8CA.bin':'eb26eca6d3962cdbc4c8636038e294877aa6cb59747e44863daf6c803fc7545d',
    SOURCE+'/raw/80A8ADC4.bin':'1a3e532dec56e321bb027f7a418e7ee4115287465151eb3b4b44d0bae54b6442',
    SOURCE+'/raw/80A8ADC7.bin':'b8e053296deaebd788d7fdeddf83c50dc79a721520dbeeaf6019a1081282800f',
    SOURCE+'/action_lookup_probe.json':'a85fb08bfce7a45d6ec4b4dc664cedd9db4286f125bcc78ca42b7e28289e2576',
    SOURCE+'/player_structure.json':'dbb76f0f9b267fb29a0c95148466587fcb37268b3df9f56d6b87059a29c9579a',
    JOIN:'68dc7ddc1d1c270c257a1bab2e890baa9db36958cee7864e5ae0a0875ce1a1e4',
    MAIN:'00d8599658561115000b82ea94471f06d3a00a4f93ae265bc8a7332cf53e9dbc',
    MODIFIER:'2d43731d3c7c0e95d92ed93f80d86b44da08d8a1dc4629b5182f252bb9a23893',
    WRAPPER:'bd716a539802763dc5d57b62736768d2ac41df100540de1e117af72f27b16d97',
    MARKSMAN:'fcde7617447bfaa0d5bde28c0983242376749a87e934ee31e47a352475f518d9',
    IMAGE:'351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031',
    TEMPLATE:'57fe81619b08b41118eb1707a09c035d9cd67e9fc1dad431a3f648d1f6fbb8bb',
    CODEC_EVIDENCE:'7111105cd1c52f69f22b765ddb7a1ba125eb5fc2c63acab45f6dc78633f4410e',
}
SELECTIONS = [(0xC8,4,'D3244049','80A8A8D5'),(0xCC,3,'C6E7A28D','80A8A8CA'),
              (0xD0,1,'E753B31F','80A8ADC4'),(0xD4,2,'0DAEB222','80A8ADC7')]


def sha(data):
    return hashlib.sha256(data).hexdigest()


def ref(path):
    p=_project_path(Path(path))
    return dict(path=str(p.resolve()),bytes=p.stat().st_size,sha256=sha(p.read_bytes()))


def need(test,message):
    if not test:
        raise ValueError(message)


def save(path,value):
    with _project_path(Path(path)).open('x',encoding='utf-8') as stream:
        json.dump(value,stream,ensure_ascii=False,allow_nan=False,separators=(',',':'))
        stream.write('\n')


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',required=True,type=Path)
    a=ap.parse_args();out=a.out.resolve()
    need(not out.exists(),'Refuse to overwrite an output directory')
    out.mkdir(parents=True)
    report=dict(status='STARTED',tool=ref(__file__))
    try:
        for path,expected in PINS.items():
            need(sha((_project_path(ROOT/path)).read_bytes())==expected,'Pinned input differs: '+path)
        lock=json.loads((_project_path(ROOT/(SOURCE+'/source_lock_extended.json'))).read_bytes())
        exe=_project_path(Path(lock['game_path']))/'destiny2.exe'
        need(sha(exe.read_bytes())==lock['exe_sha256'],'Current executable differs')
        sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/destiny_skill_assets/latest','tools/weapon_pipeline')]
        import numpy as np
        import capstone
        import unicorn
        from current_control_codec import parse_clip,evaluate_clip
        import solve_current_primary_controls as solver
        import retarget_current_marksman_tp_candidate as body
        from trace_player import resource
        from trace_action_graph import typed
        from divinity_current_native_index import CurrentNativeIndex,BASE
        join=json.loads((_project_path(ROOT/JOIN)).read_bytes())
        item,=[x for x in join['records'] if x['inventory_hash']==426473317]
        prop,=item['property_rows']
        need((item['source_hash'],prop['source_selector_byte'],prop['conditional_source_slot'],prop['local_parameter_key'],prop['conditional_wrapper'])==
            ('80DE1229',44,9,'3192B8D4','80C36BB8'),'Named item selector contract differs')
        ib=(_project_path(ROOT/(SOURCE+'/raw/80DE1229.bin'))).read_bytes()
        need(struct.unpack_from('<I',ib,136)[0]==426473317 and ib[1136:1176].hex()==prop['raw40_hex'],'Current item ownhash/property differs')
        selector=(_project_path(ROOT/(SOURCE+'/raw/80C0C0E3.bin'))).read_bytes()
        need(selector[prop['lookup_source']['offset']:prop['lookup_source']['offset']+24].hex()==prop['lookup_source']['raw24_hex'],
            'Current selector source differs')
        d,m,w=((_project_path(ROOT/path)).read_bytes() for path in (MAIN,MODIFIER,WRAPPER))
        need(resource(d,16)==(0x8080340E,192) and resource(d,24)==(0x8080360B,5688),'Main source type differs')
        need(resource(m,16)==(0x8080343E,192) and resource(m,24)==(0x8080343F,4864),'Modifier source type differs')
        need(struct.unpack_from('<I',w,176)[0]==0x80C3223D and struct.unpack_from('<I',w,188)[0]==0x80C36BB5,'Source wrapper membership differs')
        modrows=typed(m,4864+0xA8,56,0x8080386B)
        exact=[(i,o,resource(m,o+0x30)) for i,o in enumerate(modrows) if struct.unpack_from('<I',m,o+0x10)[0]==0x3192B8D4]
        program_mods=[(i,o,t) for i,o,t in exact if t and t[0]==0x80803446]
        need(program_mods==[(19,6200,(0x80803446,7808))],'Gambler program modifier differs')
        selected=struct.unpack_from('<I',m,7808+0x10)[0]
        # The retained source contract pins this serialized array's data header,
        # not an ordinary relative-pointer array head. Reuse that exact header
        # and current declared248B element stride rather than reinterpret it.
        need(struct.unpack_from('<QI',d,8960)==(8,0x80803413),'Current program data header differs')
        programs=[8976+i*248 for i in range(8)]
        rows=[(i,o) for i,o in enumerate(programs) if struct.unpack_from('<I',d,o+16)[0]==selected]
        need(selected==0x967CE249 and rows==[(1,9224)],'Gambler program selector is not unique')
        program=rows[0][1]
        need([f'{k:08X}' for k in struct.unpack_from('<4I',d,program+0xC8)]==[z[2] for z in SELECTIONS],
            'Gambler four source request keys differ')
        old=json.loads((_project_path(ROOT/MARKSMAN)).read_bytes())
        need(old['source_binding_contract']['main_component']=='80C3223D','Reused request ABI is not this same source component')
        lookup=json.loads((_project_path(ROOT/(SOURCE+'/action_lookup_probe.json'))).read_bytes())
        ff9c=(_project_path(ROOT/(SOURCE+'/raw/80C2FF9C.bin'))).read_bytes()
        ff98=(_project_path(ROOT/(SOURCE+'/raw/80C2FF98.bin'))).read_bytes()
        dbpath=_project_path(ROOT/(SOURCE+'/package_index.sqlite3'))
        db=sqlite3.connect('file:'+str(dbpath)+'?mode=ro',uri=True);db.row_factory=sqlite3.Row
        bindings=[]
        for delta,state,key,tag in SELECTIONS:
            lr,=[x for x in lookup['lookup_rows'] if x['name_hash']==key]
            definition=lookup['definitions'][lr['definition_index']]
            need(definition['variant_word']==1 and definition['payload_class']=='808025E1' and len(definition['choices'])==1,
                'Expected typed single-choice action lookup')
            choice,=definition['choices'][0]
            physical,=[dict(x) for x in db.execute('select * from hash64 where hash64=?',(choice['hash64'],))]
            need(physical['hash32']==int(tag,16) and physical['class']==0x80808BE0,'Physical current clip identity differs')
            need(ff9c[lr['offset']:lr['offset']+8]==struct.pack('<II',int(key,16),definition['index']),'Source lookup row differs')
            need(struct.unpack_from('<Q',ff98,choice['bank_offset']+32)[0]==int(choice['hash64'],16),'Physical bank reference differs')
            bindings.append(dict(action_key=key,state160=state,source_program_field=f'+{delta:X}',source_offset=program+delta,
                source_raw_hex=d[program+delta:program+delta+4].hex(),lookup_row=lr,definition=definition,
                bank_choice=choice,bank_raw48_hex=ff98[choice['bank_offset']:choice['bank_offset']+48].hex(),
                physical_hash64_record=physical,source_clip=tag,source_clip_receipt=ref(_project_path(ROOT/(SOURCE+'/raw/'+tag+'.bin'))),
                original_direction=None,view=None,phase=None))
        db.close()
        contract=dict(inventory_hash=426473317,skill="Gambler's Dodge",character_class='hunter',element='arc',
            source_item=item,wrapper=WRAPPER,main_component=MAIN,modifier_component=MODIFIER,
            exact_item_modifier_rows=[dict(row=i,offset=o,payload_class=f'{t[0]:08X}',payload_offset=t[1],raw56_hex=m[o:o+56].hex()) for i,o,t in exact],
            program_modifier_row=19,program_modifier_offset=6200,program_modifier_payload_offset=7808,
            program_modifier_payload_raw24_hex=m[7808:7832].hex(),program_selector=f'{selected:08X}',program_index=1,
            program_offset=program,program_raw248_hex=d[program:program+248].hex(),action_fields=bindings,
            same_main_current_request_ABI=ref(_project_path(ROOT/MARKSMAN)),program_mask=2,
            current_source_binding_confirmed=True,actual_activation_or_clip_selection_observed=False,
            original_direction_or_FP_TP_verified=False,original_release_event_verified=False,
            scope='Item selector -> exact typed3446 modifier -> unique3413 program -> four own action keys -> typed25E1 single bank choices. Marksman clips are not reused.')
        save(out/'gambler_source_contract.json',contract)
        n=CurrentNativeIndex(_project_path(ROOT/IMAGE))
        rig,skel=((_project_path(ROOT/(SOURCE+'/raw/'+tag+'.bin'))).read_bytes() for tag in ('80C3AC72','80C3ABDE'))
        rp,sp=resource(rig,24)[1],resource(skel,24)[1]
        desc=typed(rig,rp+0xB8,52,0x80808C56);defaults=typed(rig,rp+0xC8,32,0x80809F4F)
        nodes=typed(skel,sp+0x90,16,0x80808642);binds=typed(skel,sp+0xA0,32,0x80809F4F);inverses=typed(skel,sp+0xB0,32,0x80809F4F)
        need({len(v) for v in (desc,defaults,nodes,binds,inverses)}=={72},'Source rig extents differ')
        rg=typed(rig,rp+0xA8,8,0x80808C5F)
        groups=[struct.unpack_from('<IhH',rig,o) for o in rg]
        names=np.array([struct.unpack_from('<I',skel,o)[0] for o in nodes],dtype='<u4')
        parents=np.array([struct.unpack_from('<i',skel,o+4)[0] for o in nodes],dtype='<i4')
        bind=np.stack([np.frombuffer(skel[o:o+32],'<f4') for o in binds])
        targets=np.array([struct.unpack_from('<h',rig,o+0x2C)[0] for o in desc],dtype='<i2')
        need(sorted(targets.tolist())==list(range(72)) and any(i!=v for i,v in enumerate(targets)),'Source descriptor permutation differs')
        need(all(struct.unpack_from('<h',rig,o+4)[0]==parents[targets[i]] for i,o in enumerate(desc)),
            'Descriptor/source parent correspondence differs')
        ids={role:int(np.flatnonzero(names==int(value,16))[0]) for role,value in body.ROLE_HASHES.items()}
        vm=solver.PrimarySolver(n,rig,skel,desc,defaults,nodes,binds,inverses)
        context=vm.initialize_root_pair();vm.initialize_masks()
        template=json.loads((_project_path(ROOT/TEMPLATE)).read_bytes());model=copy.deepcopy(template)
        need(len(template['animations'])==57,'Expected approved57-animation batch template')
        target_groups=body.target_groups(template)
        outputs=[];roots=[]
        (out/'primary').mkdir();(out/'runtime').mkdir()
        for binding in bindings:
            tag=binding['source_clip'];data=(_project_path(ROOT/(SOURCE+'/raw/'+tag+'.bin'))).read_bytes();clip=parse_clip(data)
            cg=typed(data,0x170,8,0x80808C5F)
            need([struct.unpack_from('<IhH',data,o) for o in cg]==groups and clip['frames']==31 and clip['channel_span']==72,
                'Full ordered source-group match is required')
            times=np.arange(0,clip['frames']-0.5,0.5,dtype=np.float32)
            controls=[];presence=[];poses=[];audits=[]
            for at,t in enumerate(times):
                control,mask=evaluate_clip(clip,float(t));need(mask.all(),'Missing primary lanes cannot be filled')
                raw=control.astype('<f4',copy=False).tobytes();pose,audit=vm.solve_primary(raw)
                if not outputs and at==0:
                    other,other_audit=vm.solve_primary(raw,solver.POISON_B)
                    need(other==pose,'Detection poison affects the solved pose')
                    report['one_poison_independence_case']=dict(source_clip=tag,time_source_frame=float(t),
                        poison_u32=[f'{solver.POISON_A:08X}',f'{solver.POISON_B:08X}'],output_sha256=[sha(pose),sha(other)],
                        exact_equal=True,second_audit=other_audit)
                controls.append(control);presence.append(mask);poses.append(np.frombuffer(pose,'<f4').reshape(72,8).copy())
                audits.append(dict(time_source_frame=float(t),output_sha256=sha(pose),**audit))
            controls=np.stack(controls);presence=np.stack(presence);poses=np.stack(poses)
            npz=out/'primary'/(tag+'.conditional_primary_source_poses.npz')
            np.savez_compressed(npz,source_frame_times=times,primary_controls_xyzw_xyzs=controls,
                primary_presence_scale_rotation_translation=presence,conditional_source_order_object_poses_xyzw_xyzs=poses,
                source_parent_indices_i32=parents,source_name_hashes_u32=names,source_object_bind_xyzw_xyzs=bind,
                descriptor_output_targets_i16=targets,caller_output_root_xyzw_xyzs=np.frombuffer(solver.ROOT_BYTES,'<f4'),
                original_default_context_root_pair=np.frombuffer(context,'<f4'))
            scale=float(np.abs(poses[:,:,7]-1).max());need(scale<2e-5,'Animated scale exceeds the existing MC adapter scope')
            ticks=times.astype(float)*20./30.
            tracks,metrics=body.retarget_body(poses.astype(float),bind.astype(float),ids,ticks)
            name='native_245048_gambler_'+tag[-4:].lower()
            runtime=dict(length_ticks=int(math.ceil(float(ticks[-1]))),rig='blockbench_local_v2',interpolation='linear',
                blend_in_ticks=0,blend_out_ticks=0,tracks=tracks,source_clip=tag,source_action_key=binding['action_key'],
                source_version=lock['exe_version'],inventory_hash=426473317,skill="Gambler's Dodge",character_class='hunter',element='arc',
                target_view='tp',target_scope='body',view=None,phase=None,variant=None,
                source_rig='80C3AC72',source_skeleton='80C3ABDE',actual_source_rig_selected=False,
                original_direction_verified=False,source_FP_TP_verified=False,complete_native_composition=False,
                original_event_semantics_verified=False,condition='configured_rig_full_primary_default_context_only',
                time_policy='MC/editor adaptation: tick=source_frame*20/30. Original live clock, seconds and release event are not asserted.',
                source_pose_sha256=sha(npz.read_bytes()))
            body.validate_runtime_shape(runtime)
            path=out/'runtime'/(name+'.json');save(path,runtime)
            need(name not in {x['name'] for x in model['animations']},'Animation name collision')
            model['animations'].append(body.blockbench_animation(name,runtime,target_groups))
            roots.append(dict(source_clip=tag,source_frame_times=times.tolist(),MC_key_ticks=ticks.tolist(),source_root_xyzw_xyzs=poses[:,0].tolist(),
                scope='Source solver result retained; not a server movement curve or original physical units.'))
            outputs.append(dict(source_clip=tag,action_key=binding['action_key'],state160=binding['state160'],
                source=ref(_project_path(ROOT/(SOURCE+'/raw/'+tag+'.bin'))),pose=ref(npz),runtime_name=name,runtime=ref(path),
                samples=len(times),source_frame_count=31,tracks=len(tracks),length_ticks=runtime['length_ticks'],
                ordered_group_records=[dict(hash=f'{h:08X}',count=c,flags=f,clip_offset=co,rig_offset=ro) for (h,c,f),co,ro in zip(groups,cg,rg)],
                full_ordered_group_match=True,full_primary_presence=True,source_mode_raw=clip['mode_raw'],
                source_codec_formats=[dict(version=x['version'],counts=x['counts']) for x in clip['codecs']],
                other_source_members=[dict(pointer_offset=ptr,typed_resource=None if resource(data,ptr) is None else
                    dict(schema=f'{resource(data,ptr)[0]:08X}',payload_offset=resource(data,ptr)[1])) for ptr in (0x28,0x30,0x38,0x40,0x48,0x60)],
                other_members_composed=False,original_native_codec_per_clip_parity=False,pose_sample_audits=audits,
                distinct_pose_hashes=len({x['output_sha256'] for x in audits}),
                max_abs_component_delta_from_first=float(np.abs(poses-poses[0]).max()),scale_max_deviation_omitted=scale,
                retarget_metrics=metrics,production_candidate=tag=='80A8A8D5',
                MC_direction_policy='grounded forward adaptation only' if tag=='80A8A8D5' else 'unassigned candidate; no selector invented',
                MOD_integrated=False,in_game_verified=False))
            print(json.dumps(dict(source_clip=tag,points=len(times),runtime=name,converted=True)),flush=True)
        need(len(model['animations'])==61 and model['animations'][:57]==template['animations'],'Prior animations changed')
        need(set(model)==set(template) and all(model[k]==template[k] for k in template if k!='animations'),'Target model/bind/wrapper changed')
        save(out/'gambler_conditional_target_tp.bbmodel',model)
        save(out/'source_root_and_time_sidecar.json',dict(clips=roots))
        save(out/'conversion_recipe.json',dict(inputs_sha256=PINS,source_version=lock['exe_version'],sample_grid='0..30 native source frames step0.5',
            source_codec='current_control_codec.parse_clip/evaluate_clip primary only; no old shared codec',
            solver='Pinned PrimarySolver actual current DC9D80 plus original mask/default-root initializers; nonroot poison audited',
            mapping='Original descriptor+2C nonidentity output permutation and matched source parent arrays',
            source_binding='gambler_source_contract.json',MC_timing='source_frame*20/30 ticks',
            source_axis_and_unit_policy='Unchanged source data. Existing MC C matrix and12/sourcebindpelvisZ proportional adaptation.',
            serialization_evidence=ref(_project_path(ROOT/CODEC_EVIDENCE)),template=ref(_project_path(ROOT/TEMPLATE)),
            limits=['Actual source rig/actor/view selection is not proved by ordered group compatibility.',
                'Default context direction/root branch retained; full51AD70 mixing and all auxiliary streams excluded.',
                'Root world movement, weapon/grip, fingers and gameplay events are not exported.',
                'Only A8D5 is nominated for MC grounded-forward; original direction and other variant selectors remain unknown.',
                'No Blockbench application, game, production code or old compatibility backend ran.']))
        functions=[dict(rva=f'{f:08X}',parts=[dict(start=f'{lo:08X}',end=f'{hi:08X}',unwind=f'{uw:08X}',sha256=sha(n.image[lo:hi])) for lo,hi,uw in n.groups[f]])
            for f in solver.source_solver.FUNCTIONS]
        need(all(sha((_project_path(ROOT/path)).read_bytes())==h for path,h in PINS.items()),'Pinned input changed during batch')
        report.update(status='four_source_bound_conditional_primary_clips_converted',source_version=lock['exe_version'],
            current_exe=ref(exe),current_image=ref(_project_path(ROOT/IMAGE)),inputs=[ref(_project_path(ROOT/path)) for path in PINS],
            derivative_package_index=ref(dbpath),functions=functions,
            original_caller_output_root_block=dict(start=f'{solver.ROOT_START:08X}',end=f'{solver.ROOT_END:08X}',sha256=sha(n.image[solver.ROOT_START:solver.ROOT_END])),
            runtime_versions=dict(python=sys.version,numpy=np.__version__,capstone=capstone.__version__,unicorn=unicorn.__version__),
            outputs=outputs,counts=dict(named_source_contracts=1,source_clips=4,source_pose_points=244,runtime_clips=4,
                previous_animations_preserved=57,appended_animations=4,total_editable_animations=61,MOD_integrated=0,in_game_verified=0),
            confirmed=dict(item_modifier_program_action_lookup_source_binding=True,full_primary_source_groups_and_presence=True,
                conditional_current_original_solver_executed=True,nonroot_poison_dependency_rejected=True,
                previous_template_content_preserved=True,actual_runtime_rig_view_direction=False,whole_clip_composition=False,
                original_release_or_melee_refund_timing=False,Blockbench_application_executed=False,game_executed=False,production_modified=False))
        report['artifacts']=[ref(path) for path in sorted(out.rglob('*')) if path.is_file()]
    except Exception as exc:
        report.update(status='REJECTED',error=type(exc).__name__+': '+str(exc))
        raise
    finally:
        save(out/'output_index.json',report)
    print(json.dumps(dict(index=str(out/'output_index.json'),index_sha256=sha((out/'output_index.json').read_bytes()),
        tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),counts=report['counts'])),flush=True)


if __name__=='__main__':
    main()
