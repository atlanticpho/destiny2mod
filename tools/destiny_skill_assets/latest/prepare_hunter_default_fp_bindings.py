"""Bind the two selected default Hunter actions to their own FP selector route.

The A561 route is shared at source, not borrowed from the MC Combination Blow
profile. The accepted A80A body bytes are immutable. The exact two model-owner
named grips are recovered separately and their inverses meet the explicit MC
palm slot. Native held-factory and FP locator selection remain unverified.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy,hashlib,json,os,sqlite3,struct,sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p))for p in ('tools/destiny_skill_assets/latest','tools/weapon_pipeline','build/weapon-tools/python')]
import numpy as np
from scipy.spatial.transform import Rotation
import collect_inherited_melee_fp as inherited
from collect_named_melee_actions import EV,ref
from retarget_native_melee_fp import E
from retarget_current_marksman_tp_candidate import C
from trace_action_graph import typed
from trace_player import resource,u32
from decode_action_selectors import decode
from source_hunter_default_grip import produce as selected_grips

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
OUT=_project_path(Path('E:/A2/solar_hunter_knife_20261018_fp_run1'))
BODY='native_245048_snare_a80a'
FP='fp/native_245048_fp_80a8a5a3'
ITEMS={4016776974:(180,'80C33F25','hunter_solar_knives_full/source_run1'),
       4016776973:(179,'80C3E523','proximity_knife_full/source_run4')}
POLICY='EXACT_SELECTED_ITEM_DEFAULT_ACTION_TO_SEPARATE_FP_AND_ACCEPTED_TP'

def need(value,message):
    if not value:raise ValueError(message)
def read(p):return json.loads(_project_path(Path(p)).read_bytes())
def encoded(value):return (json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def atomic(p,data):
    p=_project_path(Path(p));p.parent.mkdir(parents=True,exist_ok=True);tmp=p.with_name(p.name+'.hunter-fp.tmp');tmp.write_bytes(data);os.replace(tmp,p)
def descriptor(p):
    b=_project_path(Path(p)).read_bytes();return dict(resource='destiny2mod:'+_project_path(Path(p)).relative_to(ASSETS).as_posix(),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def checked(r):
    p=_project_path(Path(r['path']));need(ref(p)==r,'Fingerprint differs '+str(p));return p

def selected_routes():
    inherited.TARGETS={item:('80C31036','80C33B64','A561CF51','80A8A5A3',action)for item,(action,_,_)in ITEMS.items()}
    old=read(EV/'native_melee_fp_20261012/reference_index.json')
    join=read(_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json'))
    cache={}
    for folder in (EV/'native_melee_fp_20261012/raw',EV/'upper_body_audit_20261011/raw',EV/'raw',
                   _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw'))):
        for p in folder.glob('8???????.bin'):cache[p.stem]=p
    cache['80C36AC1']=_project_path(ROOT/'build/current_ability_bind_followup/pulse_native_getter_accessors_raw/80C36AC1.bin')
    cache['80AA2145']=_project_path(ROOT/'build/current_ability_bind_followup/selector_table_raw/80AA2145.bin')
    sources={}
    def load(tag):
        p=cache[tag];sources[tag]=ref(p);return p.read_bytes()
    owner,rows=inherited.routes(load,old,join)
    proof=_project_path(Path('E:/A2/solar_hunter_knife_20261017_run1/action_callback_review/hunter_action_callback_closure.json'))
    need(ref(proof)['sha256']=='28041eac7e22047ba2ef0e67d19d1b0fe68b8328c86b166a3647d2b28f9bc01f','Actual callback closure changed')
    callback=read(proof)
    need(callback['modifier']==sources['80C31034'] and callback['main']==sources['80C33B64'],'Callback proof and route sources differ')
    # Positive same-instance initializer, writer switch and getter evidence is
    # required in addition to absence of an exact local367D record.
    need(callback['initialized_default']==['A561CF51','A561CF51'],'Default action pair differs')
    # Check the distinct body owner, rather than infer view from the accepted
    # body filename or the source inventory label in that converted resource.
    base=EV/'upper_body_audit_20261011/raw'
    actor=(base/'80C304B0.bin').read_bytes();need(0x80C2FFB0 in {u32(actor,o)for o in typed(actor,8,12,0x80809ACD)},'Body action component owner changed')
    action=(base/'80C2FFB0.bin').read_bytes();r=resource(action,24)[1]
    need((u32(action,r+0xa8),u32(action,r+0xb4))==(0x80C2FF98,0x80C2FF9C),'Body bank/selector changed')
    bank=(base/'80C2FF98.bin').read_bytes();ds=typed(bank,0x58,48,0x80808BDE)
    descriptors=[dict(row=i,bank_offset=o,name=f'{u32(bank,o+16):08X}',hash64=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}')for i,o in enumerate(ds)]
    body,=[r for r in decode((base/'80C2FF9C.bin').read_bytes(),descriptors,{})if r['action_hash']=='A561CF51']
    need(body['type']==1 and len(body['choices'])==len(body['choices'][0])==1 and not body['conditions'] and not body['links'],'Body default requires a runtime selector')
    with sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        physical=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(body['choices'][0][0]['hash64'],))))
    need(physical==[(0x80A8A80A,0x80808BE0)],'Default body physical source differs')
    for tag in ('80C304B0','80C2FFB0','80C2FF98','80C2FF9C'):sources[tag]=ref(base/(tag+'.bin'))
    return owner,rows,sources,ref(proof),body

def source_geometry(model,family):
    catalog=read(ASSETS/'native_skills'/family/'catalog.json')
    mref=catalog['models'][model];mp=ASSETS/mref['resource'].split(':',1)[1]
    need(descriptor(mp)==mref,'Source model descriptor differs');m=read(mp);mesh=m['meshes'][0]
    part,=[p for p in mesh['parts']if p['render_stage']==0 and p['lod']=='GripStock0']
    need(part['material']=='80C33F24' and part['primitive_type']==3 and part['index_count']==5886,'Selected LOD0 base changed')
    buffers={r['role']:r['tag']for r in mesh['buffers']};raw={};proof={}
    for role,tag in buffers.items():
        entry=catalog['model_buffers'][tag];p=ASSETS/entry['payload']['resource'].split(':',1)[1]
        need(descriptor(p)==entry['payload'],'Actual buffer differs');raw[role]=p.read_bytes();proof[role]=entry
    vb=np.frombuffer(raw['vertex0'],dtype='<i2').reshape(-1,12).astype(float)
    uv=np.frombuffer(raw['vertex1'],dtype='<i2').reshape(-1,2).astype(float)
    norm=lambda a:np.maximum(a/32767.,-1.)
    pos=norm(vb[:,:3])*np.array(m['source_model_scale'][:3])+np.array(m['source_model_translation'][:3])
    ns=norm(vb[:,4:7]);ns/=np.linalg.norm(ns,axis=1)[:,None]
    st=np.array(m['source_UV_transform']);uv=norm(uv)*st[:2]+st[2:]
    idx=np.frombuffer(raw['indices'],dtype='<u2')[part['index_offset']:part['index_offset']+part['index_count']].reshape(-1,3)
    need(int(idx.max())<len(pos),'Indices exceed source vertices')
    # NativeSkillMeshAssets reflects Bedrock Y during load. Therefore this
    # stored basis becomes C(source)=(Y,-Z,-X) after its actual reader.
    stored=np.array([[0,1,0],[0,0,1],[-1,0,0]],float)
    v=pos@stored.T*16;n=ns@stored.T
    geo={'format_version':'1.12.0','runtime_length_contract':{'storage':'source_lengths_times_16_Bedrock_pixels'},
         'minecraft:geometry':[{'description':{'identifier':'geometry.hunter_selected_'+model.lower(),'texture_width':1024,'texture_height':256},
          'bones':[{'name':'selected_world_lod0_base','pivot':[0,0,0],'source_part_flags':part['flags'],
          'poly_mesh':{'normalized_uvs':True,'positions':v.tolist(),'normals':n.tolist(),'uvs':uv.tolist(),
                       'polys':[[[int(i),int(i),int(i)]for i in tri]for tri in idx]}}]}]}
    return geo,dict(model=model,model_descriptor=mref,part=part,buffers=proof,source_to_loaded_mesh_rows=C.tolist(),
       native_grip_recovered=False,MC_frame='source_rig_root_at_actual_MC_palm; root is not called a native handle/grip')

def curves():
    markers_path=EV/'remaining_actions_mesh_20261012/sockets/run1/locator_source_evidence.json'
    marker=read(markers_path)['markers']['primary_weapon'];local=np.array(marker['local_xyzw_xyz_scale'])
    body_path=ASSETS/'guardian_animations'/(BODY+'.json');body=read(body_path)
    primary=body['repair_inputs']['native_primary'];z=np.load(checked(primary))
    poses=z['conditional_object_poses'].astype(float);times=z['times_source_frames'].astype(float)*20/30
    names={f'{int(v):08X}':i for i,v in enumerate(z['name_hashes'])};wrist=names[marker['wrist_hash']];contact=names[marker['parent_hash']]
    inv={int(t):i for i,t in enumerate(z['descriptor_output_targets'])}
    need(z['selected_primary_presence_scale_rotation_translation'][:,[inv[wrist],inv[contact]]].all(),'Body Hand/contact unadmitted')
    need('rightArm.joint_rotation' not in body['tracks'],'A80A changed: re-evaluate actual articulated lower reader')
    lower=Rotation.from_euler('xyz',np.array(body['tracks']['rightArm.rotation'])[:,1:],degrees=True).as_matrix()
    nr=Rotation.from_quat(poses[:,contact,:4]).as_matrix();desired=C@nr@Rotation.from_quat(local[:4]).as_matrix()@C.T
    rel=lower.transpose(0,2,1)@desired
    p=poses[:,contact,4:7]+(nr@local[4:7,None])[...,0]
    rp=(lower.transpose(0,2,1)@((p-poses[:,wrist,4:7])@C.T)[...,None])[...,0]
    need(np.max(np.abs(lower@rel-desired))<1e-6,'Body socket reconstruction differs')
    result={}
    def make(view,clip,bp,times,position,relative,primary,evidence):
        q=Rotation.from_matrix(relative).as_quat()
        for i in range(1,len(q)):
            if np.dot(q[i-1],q[i])<0:q[i]*=-1
        return dict(schema=1,space='MC_wrist_relative_blocks',source_end_ticks=float(times[-1]),
          source_version=body['source_version'],target_view=view,body_clip=clip,body_resource=ref(bp),hand='right',locator='primary_weapon',
          frames=np.column_stack((times,position,q)).tolist(),source_primary=primary,
          source_anchor_kind='source_Hand_bind_common_marker_MC_slot',native_FP_actor_locator_owner_verified=False,
          native_mesh_attachment_confirmed=False,native_held_prop_selection_verified=False,game_verified=False,**evidence)
    result['tp']=make('tp',BODY,body_path,times,rp,rel,primary,dict(
      runtime_length_contract=dict(storage='source_wrist_relative_lengths',reader='NativeSkillMeshAssets.curve',conversion='NativeSkillMetric.blocks'),
      actual_accepted_body_has_elbow_joint_rotation=False,lower_rotation_reader='rightArm.rotation only; no missing source lane synthesized',
      common_marker=ref(markers_path),MC_adapter='Actual accepted A80A lower frame and its own source contact. Item identity comes from the separate selected-item contract, not body inventory1139822081.'))
    converted=read(EV/'held_grip_camera_20261012/legacy_fp_routes_run1/combo_converted_run1/output_index.json')
    row,=[r for r in converted['clips']if r['tag']=='80A8A5A3'];fp_path=ASSETS/'guardian_animations'/(FP+'.json');fp=read(fp_path)
    need(fp_path.read_bytes()==checked(row['runtime']).read_bytes(),'Existing A5A3 retarget bytes changed')
    primary=row['primary'];z=np.load(checked(primary));bind=z['source_bind'].astype(float);poses=z['conditional_object_poses'].astype(float)
    names={f'{int(v):08X}':i for i,v in enumerate(z['name_hashes'])};wrist=names[marker['wrist_hash']];contact=names[marker['parent_hash']]
    inv={int(t):i for i,t in enumerate(z['descriptor_output_targets'])};need(z['selected_primary_presence_scale_rotation_translation'][:,[inv[wrist],inv[contact]]].all(),'FP Hand/contact not admitted')
    need(int(z['parents'][contact])==wrist and fp['source_primary_sha256']==primary['sha256'],'Independent FP bind differs')
    times=z['times_source_frames'].astype(float)*20/30;segments=np.array(fp['segment_frames']['rightArm'])
    need(np.allclose(segments[:,0],times,atol=1e-8),'FP source clocks differ')
    lower=Rotation.from_quat(segments[:,4:8]).as_matrix()@Rotation.from_quat(segments[:,8:12]).as_matrix()
    local_bind=Rotation.from_quat(bind[wrist,:4]).as_matrix().T@Rotation.from_quat(bind[contact,:4]).as_matrix()@Rotation.from_quat(local[:4]).as_matrix()
    desired=E@Rotation.from_quat(poses[:,wrist,:4]).as_matrix()@local_bind@C.T
    relative=lower.transpose(0,2,1)@desired;wr=Rotation.from_quat(segments[:,14:18]).as_matrix()
    hand_relative=(lower@wr).transpose(0,2,1)@desired
    residual=float(np.max(np.abs(hand_relative-hand_relative[0])));need(residual<1e-6,'Grip is not static in original FP Hand frame')
    palm=(wr@np.column_stack((times*0,segments[:,13]/64,times*0))[...,None])[...,0]
    result['fp']=make('fp',FP,fp_path,times,palm,relative,primary,dict(
      rotation_driver='source_hand_bind_grip_MC_adapter',runtime_length_contract=dict(storage='actual_MC_palm_offset_blocks',reader='NativeSkillMeshAssets.curve',conversion='none_MC_palm_is_not_source_geometry',original_mesh_and_grip_use_NativeSkillMetric=True),
      original_generic_contact_animation_consumed=False,native_prop_rotation_recovered=False,source_hand_rotation_admitted=True,
      source_hand_to_common_contact_bind=local_bind.tolist(),hand_relative_static_max_error=residual,
      MC_adapter='The separately selected A5A3 original FP Hand rotation with its static source-bind contact/common-marker frame; actual MC palm offset. No Weighted/Trick pose or native held factory is substituted.'))
    return result,ref(markers_path),row['primary']

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--install',action='store_true');ap.add_argument('--verify',action='store_true');args=ap.parse_args()
    OUT.mkdir(parents=True,exist_ok=True);owner,routes,sources,callbacks,body_selector=selected_routes();socket,marker,primary=curves();grip_proof=selected_grips()
    payload={};rows=[];admissions=[]
    profiles=read(ASSETS/'guardian_fp_profiles.json');registry=read(ASSETS/'guardian_skill_meshes.json');grips=read(ASSETS/'guardian_skill_grip_adapters.json')
    texture=_project_path(Path('E:/A2/solar_hunter_knife_20261017_run1/materials/textures/80CEC972_977f3a787dd043afa5be038a36e0262d29446df84b70f834530ee83697d3b7ca_native2_m0.png'))
    tp=ASSETS/'textures/skill_meshes/hunter_default_c33f24_native.png';payload[tp]=texture.read_bytes()
    def desc(p):
        b=payload.get(p,p.read_bytes()if p.exists()else b'');return dict(resource='destiny2mod:'+p.relative_to(ASSETS).as_posix(),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
    gp=ASSETS/'guardian_hunter_selected_grips.json';payload[gp]=encoded(grip_proof)
    for item,(action,model,family)in ITEMS.items():
        geo,geometry=source_geometry(model,family);mp=ASSETS/'skill_meshes'/('hunter_selected_'+model.lower()+'.json');payload[mp]=encoded(geo)
        grip=grip_proof['models'][str(item)];need(grip['model']==model,'Own source grip/model differs')
        geometry.update(native_grip_recovered=True,source_grip=desc(gp),source_grip_item=item,
            MC_frame='Exact own authored named grip inverse at actual MC palm; native held factory/FP locator selection remains unknown')
        for view in ('tp','fp'):
            curve=copy.deepcopy(socket[view]);cp=ASSETS/'skill_meshes/sockets'/('hunter_default_'+view+'_'+str(item)+'.json');payload[cp]=encoded(curve)
            bp=ASSETS/'guardian_animations'/(curve['body_clip']+'.json')
            identity=dict(inventory_hash=item,action=action,view=view,body_clip=curve['body_clip'],body_sha256=ref(bp)['sha256'],source_action_key='A561CF51',
              fp_source_clip='80A8A5A3',fp_actor='80C34923',fp_selector='80C3E653',fp_selector_index=34,fp_bank='80C3E647',fp_bank_row=48,
              model=model,mesh=desc(mp)['resource'],mesh_sha256=desc(mp)['sha256'],socket_curve=desc(cp)['resource'],socket_sha256=desc(cp)['sha256'])
            admissions.append(identity)
            binding=dict(**{k:identity[k]for k in ('inventory_hash','action','view','body_clip','body_sha256','mesh','mesh_sha256','socket_curve','socket_sha256')},
              texture=desc(tp)['resource'],texture_sha256=desc(tp)['sha256'],hand='right',locator='primary_weapon',mesh_to_locator=grip['inverse_grip_mesh_to_locator_column_major'],
              source_binding_confirmed=True,hide_held=True,attachment_policy='MC_slot_using_native_locator_and_source_mesh_frame',
              source_frame_kind='original_grip',source_mesh_grip_present=True,source_grip_recovered=True,native_locator_selection_verified=False,native_held_prop_selection_verified=False,
              visible_start_ticks=0,visible_end_ticks=curve['source_end_ticks'],source_role='actual_selected_skill_world_model_MC_hand_display',
              MC_assignment='The exact same-skill authored named grip inverse is assigned to the actual MC palm. Source model bytes/size and accepted A5A3/A80A actions are unchanged; original held factory and native FP locator selection remain unknown.',
              source_evidence=dict(item_prop=dict(sha256=next(r for r in routes if r['inventory_hash']==item)['properties'][0]['lookup_source']['reference16_hex']),
                selected_item_route=next(r for r in routes if r['inventory_hash']==item),actual_geometry=geometry),
              source_item_action_binding=dict(contract='destiny2mod:guardian_hunter_default_fp_bindings.json',inventory_hash=item,action=action))
            rows.append(binding)
            # The actual model-owner819D marker supplies its own full R/T/scale.
            # The existing palm adapter point maps to zero through that inverse;
            # it does not cancel or replace the source grip's rotation.
            grips['bindings']=[g for g in grips['bindings']if g['key']!={'view':view,'body_clip':curve['body_clip'],'inventory_hash':item,'hand':'right'}]
            grips['bindings'].append(dict(key=dict(view=view,body_clip=curve['body_clip'],inventory_hash=item,hand='right'),target_policy='MC_actual_palm_center_v1',mesh_grip_basis='runtime_parsed_mesh',native_grip_adaptation_verified=False,
              **{k:binding[k]for k in ('mesh','mesh_sha256','body_sha256','socket_sha256')},mesh_grip_point_blocks=grip['mesh_grip_point_source_lengths'],native_grip_recovered=True,
              grip_basis='EXACT_OWN_819D_NAMED_GRIP_INVERSE_TO_MC_PALM',source_grip=desc(gp),source_grip_item=item,
              runtime_length_contract='Historical point_blocks stores source lengths; existing NativeSkillMetric conversion applies once. Actual MC palm is not scaled.',
              original_socket_translation_consumed=False,socket_rotation_unchanged=True,original_mesh_matrix_unchanged=False,original_source_model_bytes_unchanged=True))
        p=dict(action=action,clip=FP,source_clip='80A8A5A3',source_end_ticks=18.,all_arm_owner_lanes_accepted=True,source_item_action_binding='destiny2mod:guardian_hunter_default_fp_bindings.json')
        existing=[r for r in profiles['profiles']if r['action']==action];need(not existing or existing==[p],'Existing FP profile changed');profiles['profiles']=[r for r in profiles['profiles']if r['action']!=action]+[p]
    contract=dict(schema=1,policy=POLICY,source_version=profiles['source_version'],bindings=admissions,selected_item_routes=routes,actual_sources=sources,actual_callback_closure=callbacks,
       separate_FP_owner=owner,separate_body_selector=body_selector,accepted_body=ref(ASSETS/'guardian_animations'/(BODY+'.json')),independent_FP_primary=primary,common_marker=marker,
       source_grips=desc(gp),source_grip_recovered=True,native_held_factory_recovered=False,native_held_locator_selection_recovered=False,native_FP_locator_selection_recovered=False,source_actions_changed=False,
       limits=['Exact per-item static current selector and positive callback inheritance; native live scheduler is not executed.',
        'The independent FP actor is owned by source inventory2990047042 WeaponSkeletonEntityD2. Other native weapon rigs/stances remain unverified.',
        'Accepted A80A inventory1139822081 is a shared body source header, never used as these skills identities.',
        'The two exact projectile owners expose authored named grip rows. Their full inverses replace the former root-at-palm display; the MC palm slot does not prove the original held factory, material choice, FP locator selection or visibility.'])
    cp=ASSETS/'guardian_hunter_default_fp_bindings.json';payload[cp]=encoded(contract);sha=desc(cp)['sha256']
    for row in rows:
        row['source_item_action_binding']['sha256']=sha
        row['source_evidence']['item_prop']={'path':str(cp),'bytes':len(payload[cp]),'sha256':sha}
    registry['bindings']=[r for r in registry['bindings']if r.get('action')not in (179,180)]+rows
    payload[ASSETS/'guardian_fp_profiles.json']=encoded(profiles);payload[ASSETS/'guardian_skill_meshes.json']=encoded(registry);payload[ASSETS/'guardian_skill_grip_adapters.json']=encoded(grips)
    display_path=_project_path(ROOT/'src/main/resources/data/destiny2mod/native_hunter_solar_knife_held_display.json');display=read(display_path)
    display['new_default_bindings']['sha256']=sha
    display['new_default_bindings']['slot']='Exact own819D named grip inverse to actual MC palm; native held factory/FP locator selection remains unknown.'
    display['named_source_grips']=dict(contract=desc(gp),inventory_hashes=list(ITEMS),source_grip_recovered=True,
        native_held_factory_recovered=False,native_FP_locator_selection_recovered=False,
        applied_by='NativeSkillMeshAssets actual mesh_to_locator inverse; NativeSkillGripAdapters actual MC palm; NativeHunterSolarKnifeHeldSource retains the captured final affine without another grip transform')
    display['retained_attachment']='Accepted action and actual same-frame final affine. Light/Proximity replace only the explicit source-root slot with the full own authored named grip inverse. Weighted/Trick bindings are unchanged.'
    display['boundaries']=[x.replace('original held model/factory/grip selection is not established by it.','original held model/factory selection is not established by it; only Light/Proximity own authored named grip rows are now recovered.')for x in display['boundaries']]
    payload[display_path]=encoded(display)
    for p,b in payload.items():
        stage=OUT/'runtime'/p.relative_to(ASSETS) if ASSETS in p.parents else _project_path(OUT/'runtime_data'/p.relative_to(ROOT/'src/main/resources/data'));atomic(stage,b)
        if args.verify:need(p.read_bytes()==b,'Installed payload differs '+str(p))
        elif args.install:atomic(p,b)
    atomic(OUT/'publication.json',encoded(dict(contract=desc(cp),resources=[dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())for p,b in payload.items()],source_actions_changed=False,development_validation_only=True)))
    print(json.dumps(dict(items=list(ITEMS),admitted_rows=len(rows),source_FP='80A8A5A3',accepted_TP_unchanged='80A8A80A',contract_sha256=sha,installed=args.install,verified=args.verify)))

if __name__=='__main__':main()
