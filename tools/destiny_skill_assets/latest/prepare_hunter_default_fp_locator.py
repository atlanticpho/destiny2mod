"""Exact selected knife post-create FP locator, with an explicit MC controller host.

The engine's dynamic 2D9A property-record registration is not reconstructed.
The MC host implements only the proved 2D99:18 operation for this same local
owner/A5A3 factory. Original arm profiles, clocks, source geometry and U stay.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys,json,hashlib,struct,copy,importlib.util
ROOT=_project_path(Path(__file__)).resolve().parents[3]
if not (_project_path(ROOT/'art')).exists():ROOT=_project_path(Path('E:/destiny2mod-template-1.21.10'))
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p))for p in ('tools/weapon_pipeline','tools/destiny_skill_assets/latest','build/weapon-tools/python')]
import numpy as np
from scipy.spatial.transform import Rotation
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from source_named_fields import decode_interface_accessor
from trace_player import resource,array

BASE_SHA='e751dd7002b2ac7a339a6c07b4c6ea14c70eadf795ab968f18a7a69c2dc41165'
POLICY='SELECTED_FACTORY_INDEX23_ORIGINAL_FP_FRAME_WITH_EXPLICIT_MC_LOCAL_VIEW_CONTROLLER'
SCOPE='native_skills/hunter_default_held_factory/source_run2'
RESEARCH=_project_path(Path('E:/A2/solar_hunter_knife_20261018_fp_run1/factory_followup_20261018_run2'))
C=np.array([[0.,1.,0.],[0.,0.,-1.],[-1.,0.,0.]])
E=np.array([[0.,-1.,0.],[0.,0.,1.],[-1.,0.,0.]])
def enc(d):return(json.dumps(d,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def sha(b):return hashlib.sha256(b).hexdigest()
def desc(name,b):return dict(resource='destiny2mod:'+name,bytes=len(b),sha256=sha(b))
def need(ok,text):
    if not ok:raise ValueError(text)
def pin(p):p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=sha(b))

def native_proof(base_files):
    n=CurrentNativeIndex();rows=[]
    guards=[
      (0x17bf5d1,'mov esi, dword ptr [rdx + 0x2c]'),
      (0x17bf6be,'lea rax, [rsp + 0x4c]'),(0x17bf6c3,'mov ecx, esi'),
      (0x17bf6c5,'mov qword ptr [rsp + 0x30], rax'),(0x17bf6e0,'call 0x140665800'),
      (0x66586f,'test r8b, r8b'),(0x66587b,'call 0x140fa4290'),
      (0x665884,'mov rax, qword ptr [rsp + 0x70]'),(0x665893,'mov ecx, dword ptr [rax + 0x24]'),
      (0x665896,'mov dword ptr [rdi], ecx'),
      (0x17bf9e5,'mov rcx, rbx'),(0x17bf9ea,'call 0x140643220'),
      (0x17bfa2a,'call 0x140643220'),(0x17bfac0,'mov r8d, dword ptr [rsp + 0x4c]'),
      (0x17bfad6,'mov edx, dword ptr [rsp + 0x44]'),(0x17bfae6,'call 0x1406d2280'),
      (0x6d2290,'add rax, 0x120'),
      (0xd8253b,'mov ebx, dword ptr [rcx + 0x2c]'),(0xd82545,'mov rdi, rcx'),
      (0xd8255f,'mov r8d, dword ptr [rdi + 0x118]'),(0xd825b9,'call 0x1400c4100'),
      (0xd82642,'mov rcx, rdi'),(0xd82645,'call 0x140d7e1b0'),
      (0xd82657,'mov edx, ebx'),(0xd82659,'mov rcx, rdi'),(0xd8265c,'call 0x140d83ad0'),
      (0xd7e289,'mov dword ptr [rdi + 0x110], r8d'),
      (0xd81deb,'mov r15d, dword ptr [rax + 0x2c]'),
      (0xd81e5c,'mov edx, dword ptr [r14 + 0x110]'),
      (0xd82064,'mov r9b, 1'),(0xd8206e,'mov r8d, esi'),(0xd82075,'call 0x1416caee0'),
      (0x16caef0,'add rax, 0x228'),
      (0x16490cc,'mov byte ptr [rdi + 0xf0], cl'),
      (0x16491ea,'sub esi, r9d'),(0x16491f9,'mov dword ptr [rdi + 0xa4], esi'),
      (0x8820b,'xor edx, edx'),(0x88222,'call 0x14008a900'),
      (0x88227,'lea edx, [r12 + r15]'),(0x88239,'call 0x1406d1f40'),
      (0x88245,'mov edx, r14d'),(0x8824b,'call 0x14008a900'),
    ]
    for at,text in guards:
        i=next(n.md.disasm(n.image[at:at+16],BASE+at));actual=i.mnemonic+' '+i.op_str
        need(actual==text,f'Native reader changed {at:X}: {actual} != {text}')
        rows.append(dict(rva=f'{at:08X}',bytes=i.bytes.hex(),instruction=text))
    reg=next(r for r in registrations(n,0xfa4421,0xfa6168)if r['descriptor']=='0x143ed1430')
    iface=next(r for r in registrations(n,0xfa4421,0xfa6168)if r['descriptor']=='0x143ed14d0')
    need(reg['methods'][7]['callback']=='0x140d82510'and reg['methods'][18]['callback']=='0x140d81d50','Different FP controller methods')
    need(iface['methods'][10]['signature']==reg['methods'][18]['signature']=='C5919FC4','Different exact post-create interface signature')
    sk=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/raw/80C3A7D0.bin');a=decode_interface_accessor(sk.read_bytes())
    need(a['entries'][21]==dict(offset=568,owner_schema='808081DD',selector=19),'Different redirect callback')
    sr=next(r for r in registrations(n,0xeb9a8c,0xebac66)if r['descriptor']=='0x1432d3c90')
    need(sr['methods'][19]['callback']=='0x141649060','Different81DD redirect writer')
    # Original single root0, not merely the model's index length.
    source_name='native_skills/hunter_default_held_factory/source_run1/original/80c37824.bin'
    sb=base_files[source_name];rt=resource(sb,16);df=resource(sb,24)
    need(rt[0]==0x808081dd and df[0]==0x808081de,'Different own skeleton')
    bones=array(sb,df[1]+0x90,16);bind=array(sb,df[1]+0xa0,32)
    need(len(bones)==len(bind)==1 and struct.unpack_from('<Iiii',sb,bones[0])==(0xc410084a,-1,-1,-1),'Different own single root')
    need(struct.unpack_from('<8I',sb,bind[0])==(0,0,0,0x3f800000,0,0,0,0x3f800000),'Different own identity bind')
    replay=RESEARCH/'fp_pose_followup_20261018_run4/replay_88070_redirect.py'
    need(sha(replay.read_bytes())=='f2ca1c827e03ab91c873e36076f6a769f786abb965c0189b6b3ef4bc6db67b35','Original SSE replay source changed')
    spec=importlib.util.spec_from_file_location('knife_redirect_SSE',replay);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);sse=m.build()
    return dict(native_image_sha256=n.sha256,instructions=rows,post_create_interface=dict(schema='80802D9A',method=10,signature='C5919FC4'),
       MC_local_view_controller=dict(runtime='80802D99',create_method=7,attach_method=18,created_FP_actor_field=0x110,
         registration_record_source_recovered=False,policy='MC_INSTANTIATES_THE_SAME_LOCAL_OWNER_FP_CONTROLLER_OPERATION_ONLY'),
       source_owner_readers='D82510 reads self+2C;17BF410 resolves selected parent component+2C and queries that actual actor after creating its child.',
       MC_same_owner_join='The MC local-view controller is explicitly the current paid captured owner. No source dynamic property-record identity is invented.',
       original_parent_pose_index=23,FP_actor='80C34923',own_skeleton='80C37824',own_bone=0,
       redirect_option=True,root0_redirect_SSE=sse,root0_redirect_SSE_tool=pin(replay),
       grip_policy='FP bone0 is the actual selected FP23 output; no C37833 inverse is added. TP keeps accepted own-grip/palm adaptation.',
       original_engine_dynamic_2D9A_record_registration_recovered=False)

def build(base_result):
    base_files,base_manifest,base_pin=base_result
    old=base_files['native_skills/hunter_default_held_factory/source_run1/catalog.json'];need(sha(old)==BASE_SHA,'Frozen source1 catalog differs')
    proof=native_proof(base_files);ev=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
    index=ev/'held_grip_camera_20261012/legacy_fp_routes_run1/combo_converted_run1/output_index.json'
    row,=[r for r in json.loads(index.read_bytes())['clips']if r['tag']=='80A8A5A3'];primary=_project_path(Path(row['primary']['path']));raw=primary.read_bytes()
    need(sha(raw)=='05ed46296560a1ba1311566bb077689191c0c2d835b08bee084ab2584468b2d5','Original primary differs')
    z=np.load(primary);poses=z['conditional_object_poses'].astype(float);names=z['name_hashes'];parents=z['parents'];targets=z['descriptor_output_targets']
    need(int(names[23])==0xcaa7bcc3 and int(parents[23])==21 and int(names[22])==0xea6b9dde and int(parents[22])==20,'Actual FP source hierarchy differs')
    have={int(t):i for i,t in enumerate(targets)}
    need(z['selected_primary_presence_scale_rotation_translation'][:,[have[22],have[23]]].all(),'Actual source frame lanes not selected')
    actor=ev/'upper_body_audit_20261011/raw/80C34923.bin';sk=ev/'upper_body_audit_20261011/raw/80C3491B.bin';sb=sk.read_bytes();db=resource(sb,24)[1];bones=array(sb,db+0x90,16)
    need(sha(actor.read_bytes())=='ddfc04155d81238578fe21ed9e39cb6ba192ee8f74e5bfbb4d0771ba39e18cea'and sha(sb)=='cc60a8031a0304230b2436762401b1dcee62ae322cb9bb8cfe5e55325d0ac682','Original FP actor/skeleton changed')
    need(len(bones)==len(names)==76,'Actual FP skeleton count differs')
    need(all(struct.unpack_from('<Ii',sb,bones[i])==(int(names[i]),int(parents[i]))for i in range(76)),'Animation does not match actual FP skeleton')
    fp=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations/fp/native_245048_fp_80a8a5a3.json');f=json.loads(fp.read_bytes());seg=np.array(f['segment_frames']['rightArm'],float)
    need(sha(fp.read_bytes())=='0d78063239cd925b11da0930be8f3ce69497d6df83db5da805dede42e50f844f','Accepted FP profile changed')
    times=z['times_source_frames'].astype(float)*20/30
    need(np.allclose(seg[:,0],times,atol=1e-9)and f['source_primary_sha256']==sha(raw),'Accepted FP profile/source clock differs')
    lower=Rotation.from_quat(seg[:,4:8]).as_matrix()@Rotation.from_quat(seg[:,8:12]).as_matrix()
    target_r=E@Rotation.from_quat(poses[:,23,:4]).as_matrix()@C.T
    delta_view=(poses[:,23,4:7]-poses[:,22,4:7])@E.T
    relative_r=lower.transpose(0,2,1)@target_r
    relative_p=(lower.transpose(0,2,1)@delta_view[...,None])[...,0]
    # Store source target and delta, not a precomposed lower-relative curve.
    # The actual interpolated accepted lower rotation is cancelled at runtime.
    q=Rotation.from_matrix(target_r).as_quat()
    for i in range(1,len(q)):
        if np.dot(q[i-1],q[i])<0:q[i]*=-1
    scale=poses[:,23,7];need(np.isfinite(scale).all()and(scale>0).all(),'Invalid original source scale')
    err_r=float(np.max(np.abs(lower@relative_r-E@Rotation.from_quat(poses[:,23,:4]).as_matrix()@C.T)))
    err_p=float(np.max(np.abs((lower@relative_p[...,None])[...,0]-(poses[:,23,4:7]-poses[:,22,4:7])@E.T)))
    need(max(err_r,err_p)<1e-6,'Source FP23 reconstruction differs')
    data=dict(schema=1,policy=POLICY,items=[4016776973,4016776974],actions=[179,180],FP_clip='80A8A5A3',FP_actor='80C34923',
       selected_held_actor='80C37834',selected_model='80C33BD4',selected_material='80C33BD1',
       native_FP_locator_argument_recovered=True,native_engine_property_record_registration_recovered=False,
       native_FP_held_factory_context_recovered=False,MC_local_view_controller_host=True,
       source_actions_changed=False,source_clocks_changed=False,source_geometry_resized=False,
       original_grip_inverse_consumed_in_FP=False,TP_unchanged=True,
       target=dict(index=23,name='CAA7BCC3',parent=21),actual_capture_source_wrist=dict(index=22,name='EA6B9DDE',parent=20,MC_binding_hand='RIGHT'),
       frame_layout='tick,source_delta_in_view_xyz,target_model_to_view_xyzw,source_scale',
       origin='Actual accepted MC right wrist end; preserve original FP23-minus-original-wrist22 displacement using NativeSkillMetric.blocks. This is an explicit MC retarget host, not the engine view root.',
       basis=dict(source_to_view_E=E.tolist(),source_to_loaded_mesh_C=C.tolist()),
       source_primary=pin(primary),accepted_FP_profile=pin(fp),FP_actor_source=pin(actor),FP_skeleton_source=pin(sk),
       source_end_ticks=float(times[-1]),frames=np.column_stack([times,delta_view,q,scale]).tolist(),
       interpolation='MC_LINEAR_POSITION_SLERP_ROTATION_AND_LINEAR_SCALE_AT_UNCHANGED_SOURCE_TIME',
       reconstruction=dict(samples=len(times),max_rotation_lane_error=err_r,max_translation_source_lane_error=err_p,
         target_to_actual_source_wrist_distance_source_min=float(np.linalg.norm(relative_p,axis=1).min()),
         target_to_actual_source_wrist_distance_source_max=float(np.linalg.norm(relative_p,axis=1).max())),
       source_readers=proof,
       MC_boundary='Map the same local paid owner to the already selected C34923/A5A3 FP controller host. The original engine dynamic 2D9A registration and full native FP camera/IK context remain unported. No Guardian23 pose is substituted for the independently decoded C34923 FP23.')
    files=dict(base_files);name=SCOPE+'/parameters/fp_locator_bridge.json';b=enc(data);files[name]=b
    cat=json.loads(old);cat['parameters']['hunter_default_fp_locator']=desc(name,b)
    cat['scope']='Basic held source1 bytes unchanged; only selected post-create FP23 locator data and an explicit same-owner MC local-view controller bridge are added. TP/accepted arms/actions/clocks/geometry remain unchanged.'
    cat['source_run2']=dict(frozen_source1_catalog_sha256=BASE_SHA,
       frozen_source1_catalog=desc('native_skills/hunter_default_held_factory/source_run1/catalog.json',old),
       visual_payloads_unchanged=True,native_engine_property_record_registration_recovered=False)
    cname=SCOPE+'/catalog.json';cb=enc(cat);files[cname]=cb
    manifest=dict(current_catalog=desc(cname,cb),new_physical_files=[name,cname],preserved_source1_files=len(base_files),
       source1_catalog_sha256=BASE_SHA,source1_bytes_unchanged=all(files[k]==v for k,v in base_files.items()),
       root0_redirect_SSE=proof['root0_redirect_SSE'],reconstruction=data['reconstruction'])
    return files,manifest,base_pin
