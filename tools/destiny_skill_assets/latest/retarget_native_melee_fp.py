"""Export cached independent FP primary as editable two-arm MC segments.

Never reruns the decoder. Camera origin uses the current body actor's owned
fp_camera provider default as an explicit MC adapter; live provider selection,
native hand projection, weapon tail, wrists/fingers and IK remain open.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import math
from pathlib import Path
import shutil
import sys
import uuid

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/p)) for p in ('tools/destiny_skill_assets/latest','tools/weapon_pipeline','build/weapon-tools/python')]
import numpy as np
from scipy.spatial.transform import Rotation
from collect_named_melee_actions import ref, save
from trace_action_graph import typed
from trace_player import u32, resource
from source_fp_camera import socket
from retarget_current_marksman_tp_candidate import ROLE_HASHES, align, angles, blockbench_number
from decode_action_selectors import fnv

E = np.array([[0.,-1.,0.],[0.,0.,1.],[-1.,0.,0.]])
D = np.diag([1.,-1.,-1.])
ACTIONS = {'80A8A606':58,'80A8A5A6':49,'80A8A5B8':59,'80A8A602':60,
    '80A8A5B6':61,'80A8A5C3':62,'80A8A5B3':63,'80A8A600':64,'80A8A5BC':65,'80A8A5A4':26}


def need(x, msg):
    if not x: raise ValueError(msg)


def uid(name): return str(uuid.uuid5(uuid.NAMESPACE_URL,'destiny2/245048/independent-fp/'+name))


def constrain_arm(upper, lower, bind, indexes):
    """MC retarget constraint, not a recovered native IK implementation.

    Keep the native shoulder and wrist target, use the native elbow as pole,
    and preserve this FP skeleton's two bind lengths. Unreachable wrist targets
    are clamped with an explicit per-frame residual, never stretched silently.
    """
    lengths = np.array([np.linalg.norm(bind[b,4:7]-bind[a,4:7])*16 for a,b in zip(indexes,indexes[1:])])
    target = upper+lower; distance = np.linalg.norm(target,axis=1)
    need(distance.min()>1e-6,'Degenerate wrist target')
    direction = target/distance[:,None]
    pole = upper-direction*np.sum(upper*direction,axis=1)[:,None]
    need(np.linalg.norm(pole,axis=1).min()>1e-6,'Native elbow does not define a retarget pole')
    pole /= np.linalg.norm(pole,axis=1)[:,None]
    reach = np.clip(distance,abs(lengths[0]-lengths[1])+1e-6,lengths.sum()-1e-6)
    along = (lengths[0]**2-lengths[1]**2+reach**2)/(2*reach)
    height = np.sqrt(np.maximum(0,lengths[0]**2-along**2))
    elbow = direction*along[:,None]+pole*height[:,None]
    wrist = direction*reach[:,None]
    residual = distance-reach
    return elbow,wrist-elbow,dict(policy='MC two-bone retarget; source shoulder/wrist target and source elbow pole; FP bind lengths.',
        native_IK_recovered=False,bind_lengths_pixels=lengths.tolist(),source_elbow_adjustment_pixels=np.linalg.norm(elbow-upper,axis=1).tolist(),
        wrist_target_residual_pixels=residual.tolist(),max_wrist_target_residual_pixels=float(np.abs(residual).max()),
        clamped_samples_over_001_pixel=np.flatnonzero(np.abs(residual)>.01).tolist())


def hand_bind_basis(bind, names, side, wrist):
    """Bind-only palm axes; finger animation is not used as a wrist driver."""
    short = 'l' if side == 'left' else 'r'
    nodes = {key: np.flatnonzero(names == int(fnv(f'b_{short}_{key}_1'), 16)).item()
             for key in ('middle', 'index', 'pinky')}
    y = E @ (bind[nodes['middle'], 4:7] - bind[wrist, 4:7])
    need(np.linalg.norm(y) > 1e-6, 'Degenerate source hand bind')
    y /= np.linalg.norm(y)
    across = E @ (bind[nodes['index'], 4:7] - bind[nodes['pinky'], 4:7])
    x = across - y * np.dot(across, y)
    need(np.linalg.norm(x) > 1e-6, 'Degenerate source palm width')
    x /= np.linalg.norm(x)
    if x[0] < 0: x = -x
    basis = np.column_stack((x, y, np.cross(x, y)))
    need(abs(np.linalg.det(basis) - 1) < 1e-6, 'Reflected hand basis')
    return basis, dict(nodes=nodes, hashes={key: fnv(f'b_{short}_{key}_1') for key in nodes},
        bind_basis_camera=basis.tolist(), determinant=float(np.linalg.det(basis)),
        Y_policy='Bind wrist to middle1; independent source Hand delta drives this constant basis.',
        X_policy='Bind index1 minus pinky1 projected across Y, fixed sign toward camera +X.')


def limb_geometry_bind(bind, indexes, shoulder_ids):
    """Map original MC arm outer/front axes to this source anatomical bind.

    Original MC left outer is +X, right outer is -X. Source body-left is
    camera -X. Bone motion is a bind DELTA, not a target geometry frame.
    """
    across=E@(bind[shoulder_ids[1],4:7]-bind[shoulder_ids[0],4:7])
    across/=np.linalg.norm(across)
    y=E@(bind[indexes[1],4:7]-bind[indexes[0],4:7]);y/=np.linalg.norm(y)
    x=-across-y*np.dot(-across,y);x/=np.linalg.norm(x)
    basis=np.column_stack((x,y,np.cross(x,y)))
    need(abs(np.linalg.det(basis)-1)<1e-6,'Invalid anatomical limb geometry bind')
    return basis


def make_model(hand_articulation=False):
    root = dict(name='camera_origin',uuid=uid('root'),origin=[0,0,0],children=[],visibility=True,export=True)
    groups = {}; elements = []
    for side in ('left','right'):
        upper = dict(name=side+'Arm',uuid=uid(side+'Arm'),origin=[0,0,0],children=[],visibility=True,export=True)
        lower = dict(name=side+'Forearm',uuid=uid(side+'Forearm'),origin=[0,-4,0],children=[],visibility=True,export=True)
        root['children'].append(upper); upper['children'].append(lower)
        shapes = [(upper,'UpperGeometry',-4,0,0,3),(lower,'LowerGeometry',-8 if hand_articulation else -12,-4,-4,5)]
        if hand_articulation:
            hand = dict(name=side+'Hand',uuid=uid(side+'Hand'),origin=[0,-8,0],children=[],visibility=True,export=True)
            lower['children'].append(hand); groups[side+'Hand']=hand
            shapes.append((hand,'HandGeometry',-10,-8,-8,7))
        for parent,suffix,start,end,pivot,color in shapes:
            name=side+suffix; group=dict(name=name,uuid=uid(name),origin=[0,pivot,0],children=[uid(name+'/cube')],visibility=True,export=True)
            if suffix=='HandGeometry':
                # D * Rmodel * D: the editor's local Y/Z basis is inverted.
                # Model palmar inner-X -> semantic -Z; thumbs -> left+X/right-X.
                group['rotation']=[0,90 if side=='left'else -90,0]
            parent['children'].append(group); groups[name]=group
            elements.append(dict(name=name,uuid=uid(name+'/cube'),type='cube',origin=[0,pivot,0],rotation=[0,0,0],
                **{'from':[-2,start,-2],'to':[2,end,2]},box_uv=False,color=color,visibility=True,export=True,
                faces={face:dict(uv=[0,0,4,end-start],texture=False) for face in ('north','east','south','west','up','down')}))
        groups[side+'Arm']=upper; groups[side+'Forearm']=lower
    return dict(meta=dict(format_version='5.0',model_format='free',box_uv=False),name='guardian_native_independent_fp_melee',
        model_identifier='guardian_native_independent_fp_melee',resolution=dict(width=64,height=64),
        elements=elements,outliner=[root],animations=[],textures=[]),groups


def keys(animators,group,channel,times,values,name):
    animator=animators.setdefault(group['uuid'],dict(name=group['name'],type='bone',keyframes=[]))
    for i,(time,value) in enumerate(zip(times,values)):
        animator['keyframes'].append(dict(uuid=uid(f'{name}/{group["name"]}/{channel}/{i}'),channel=channel,
            time=float(time/20),interpolation='linear',data_points=[dict(zip('xyz',map(blockbench_number,value)))]))


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--decoded',type=Path,required=True)
    ap.add_argument('--camera-raw',type=Path,required=True);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--arm-constraint',choices=('raw_primary','mc_two_bone'),default='raw_primary')
    ap.add_argument('--hand-articulation',action='store_true',help='Add source Hand rotation and canonical 4px forearm plus 2px hand; fresh output only')
    ap.add_argument('--anatomical-limb-bind',action='store_true',help='Transport explicit source anatomical upper/forearm bind frames, not an identity geometry bind')
    ap.add_argument('--mc-shoulder-width',type=float,help='MC centered arm spacing in pixels (classic4px arms around8px torso:12); transport bind offsets with accepted source chest')
    ap.add_argument('--action-map',type=Path,help='Explicit source clip -> MC action ID list for another owned skill batch')
    ap.add_argument('--runtime-camera-adapter',type=Path,default=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_fp_camera.json'),
        help='Separate measured MC view configuration; never bake its separation into source curves or sockets')
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);(out/'runtime').mkdir()
    executed=out/'retarget_native_melee_fp.executed.py';shutil.copy2(__file__,executed)
    decoded=json.loads(a.decoded.read_bytes());base_domain=decoded['status']=='conditional_independent_fp_base_primary_batch'
    runtime_camera=json.loads(a.runtime_camera_adapter.read_bytes())
    need(runtime_camera['schema']==1 and runtime_camera['parameter_origin']=='MC_adapter'
        and runtime_camera['source_version']==decoded['source_version']
        and runtime_camera['mode']=='camera_space_depth' and runtime_camera['native_camera_dispatch_verified']is False
        and math.isfinite(runtime_camera['depth_blocks']) and 0<=runtime_camera['depth_blocks']<=2,'Invalid independent runtime camera adapter')
    action_map=json.loads(a.action_map.read_bytes()) if a.action_map else {k:[v]for k,v in ACTIONS.items()}
    need(base_domain or decoded['status']=='conditional_independent_fp_primary_batch','Wrong cached pose domain')
    logs=list(a.camera_raw.glob('extraction_*.json'));need(len(logs)==1,'One current camera extraction required')
    receipt=json.loads(logs[0].read_text(encoding='utf-8-sig'));camera_sources={}
    for row in receipt:
        path=a.camera_raw/(row['hash']+'.bin')
        need(row['status']=='extracted' and row['source_version']==decoded['source_version'] and row['sha256']==ref(path)['sha256'],'Camera source differs')
        camera_sources[row['hash']]=dict(**ref(path),package=row['package'],schema=row['class'])
    need(set(camera_sources)=={'80C304B0','80C3ACBF','80C3ABDE'},'Unexpected body camera scope')
    actor=(a.camera_raw/'80C304B0.bin').read_bytes();owned={u32(actor,o):o for o in typed(actor,8,12,0x80809ACD)}
    need(0x80C3ACBF in owned and 0x80C3ABDE in owned,'Camera is not owned by body actor')
    camera=socket((a.camera_raw/'80C3ACBF.bin').read_bytes(),'fp_camera');need(camera['parent_index']==0,'Camera provider no longer root-local')
    origin=np.array(camera['local_matrix'])[:3,3]
    need(np.allclose(np.array(camera['local_matrix'])[:3,:3],np.eye(3),atol=2e-6),'Camera source rotation changed')
    model,groups=make_model(a.hand_articulation);report=dict(status='started',tool=ref(__file__),executed_tool=ref(executed),decoded=ref(a.decoded),
        source_version=decoded['source_version'],camera_extraction=ref(logs[0]),camera_sources=camera_sources,
        camera_provider=dict(actor='80C304B0',component='80C3ACBF',component_owner_offset=owned[0x80C3ACBF],**camera),
        camera_policy='MC adapter anchored at the owned current fp_camera default; live provider selection and native projection not recovered.',
        coordinate_basis=dict(source='X forward, Y left, Z up',camera='X right, Y up, Z back',matrix=E.tolist(),determinant=float(np.linalg.det(E)),
            pixels_per_source_unit=16,editor_local_geometry_basis=D.tolist(),whole_model_180_degree_correction=False),
        arm_constraint=a.arm_constraint,clips=[],converted=0,integrated=0,game_verified=0,
        hand_articulation=a.hand_articulation,
        runtime_camera_adapter=dict(**ref(a.runtime_camera_adapter),depth_blocks=runtime_camera['depth_blocks'],
            applied_to='One shared runtime parent for skin/armor, FP props and sockets; not baked into editable source poses.'),
        limitations=['Primary-only conditional native FP. Four/six weapon-tail controls, auxiliary mixing and IK remain open.',
            'Raw-primary research retains source endpoints. MC two-bone mode preserves FP bind lengths and source wrist targets where reachable; it is not native IK.',
            'Wrists/fingers and the native hand mesh are not represented.',
            'Independent FP poses are never used for third-person bodies.',
            'Source frames *20/30 is an explicit MC/editor clock; native event times are not inferred.',
            'Owned socket default is a source-backed MC origin, not proof of native camera dispatch/FOV.'])
    if base_domain:
        model['name']=model['model_identifier']='guardian_native_independent_fp_base'
        report['limitations'][0]='Conditional original FP primary: this base batch admits all76 controls. Native auxiliary layers, composition1 constituents and external IK remain open.'
    if a.hand_articulation:
        report['limitations'][2]='Independent source Hand rotation is retained; the rigid MC hand has no articulated fingers or native hand surface.'
        report['target_hand_geometry_bind']=dict(parameter_origin='MC_adapter',
            authored_hand_back=dict(right='-X',left='+X'),authored_thumb_side='-Z on both hands',
            semantic_palmar='approximately -Z, source palm-plane discrepancy about2.02 degrees',
            semantic_thumb=dict(right='-X',left='+X'),
            model_to_semantic_y_degrees=dict(right=90,left=-90),
            editor_conjugation='D Rmodel D; right -90 / left +90 around editor Y',
            applies_to='Hand geometry only; source Hand quaternion and prop socket R unchanged')
    if a.mc_shoulder_width is not None:
        need(a.arm_constraint=='mc_two_bone' and 8<=a.mc_shoulder_width<=16,'Invalid MC shoulder width')
    report['anatomical_limb_bind']=a.anatomical_limb_bind
    report['MC_shoulder_width_pixels']=a.mc_shoulder_width
    profiles=[]
    for row in decoded['clips']:
        need(ref(row['primary']['path'])==row['primary'],'Cached native primary changed')
        with np.load(row['primary']['path']) as z:
            poses=z['conditional_object_poses'].astype(float);bind=z['source_bind'].astype(float)
            names=z['name_hashes'];targets=z['descriptor_output_targets'];selected=z['selected_primary_presence_scale_rotation_translation'];times=z['times_source_frames'].astype(float)*20/30
        ids={role:np.flatnonzero(names==int(hash_,16)).item() for role,hash_ in ROLE_HASHES.items()}
        inverse={int(target):i for i,target in enumerate(targets)}
        tag=row['tag'];name=('native_245048_fp_base_' if base_domain else 'native_245048_fp_')+tag.lower();tracks={};segments={};animators={};metrics={}
        for side in ('left','right'):
            part=side+'Arm';child=side+'Forearm';end=side+'Hand';indexes=[ids[x] for x in (part,child,end)]
            need(all(selected[:,inverse[i]].all() for i in indexes),'FP arm owner is not fully admitted')
            shoulder=(poses[:,indexes[0],4:7]-origin)@E.T*16
            source_shoulder=shoulder.copy()
            upper=(poses[:,indexes[1],4:7]-poses[:,indexes[0],4:7])@E.T*16
            lower=(poses[:,indexes[2],4:7]-poses[:,indexes[1],4:7])@E.T*16
            constraint=None
            if a.arm_constraint=='mc_two_bone':upper,lower,constraint=constrain_arm(upper,lower,bind,indexes)
            def mapped(i):return E@Rotation.from_quat(poses[:,i,:4]).as_matrix()@Rotation.from_quat(bind[i,:4]).as_matrix().T@E.T
            shoulder_ids=[ids['leftArm'],ids['rightArm']]
            upper_bind=limb_geometry_bind(bind,indexes[:2],shoulder_ids) if a.anatomical_limb_bind else np.eye(3)
            lower_bind=limb_geometry_bind(bind,indexes[1:],shoulder_ids) if a.anatomical_limb_bind else np.eye(3)
            ru,fu=align(mapped(indexes[0])@upper_bind,upper);rl,fl=align(mapped(indexes[1])@lower_bind,lower)
            shoulder_adaptation=None
            if a.mc_shoulder_width is not None:
                chest=ids['chest'];need(selected[:,inverse[chest]].all(),'Source chest lanes not accepted for MC shoulder transport')
                bind_shoulders=(bind[shoulder_ids,4:7]-origin)@E.T*16
                center=bind_shoulders.mean(axis=0)
                target=bind_shoulders[0 if side=='left' else 1].copy()
                target[0]=center[0]+(-1 if side=='left'else 1)*a.mc_shoulder_width/2
                offset=target-bind_shoulders[0 if side=='left'else 1]
                shoulder+=mapped(chest)@offset
                shoulder_adaptation=dict(parameter_origin='MC_proportion_adapter',
                    source_bind=bind_shoulders[0 if side=='left'else 1].tolist(),target_bind=target.tolist(),
                    bind_offset_pixels=offset.tolist(),chest_node=chest,source_chest_lanes_accepted=True,
                    equation='sourceShoulder(t) + chestDelta(t) * (MCBindShoulder - sourceBindShoulder)',
                    affects='Whole arm and palm translation; native relative movement and handedness preserved')
            relative=ru.transpose(0,2,1)@rl;ul=np.linalg.norm(upper,axis=1);ll=np.linalg.norm(lower,axis=1)
            need(np.isfinite(ul).all() and np.isfinite(ll).all() and min(ul.min(),ll.min())>1e-5,'Degenerate FP segment')
            q=Rotation.from_matrix(ru).as_quat();j=Rotation.from_matrix(relative).as_quat()
            segments[part]=np.column_stack((times,shoulder,q,j,ul,ll)).tolist()
            hand_evidence=None
            if a.hand_articulation:
                hand_basis,hand_evidence=hand_bind_basis(bind,names,side,indexes[2])
                hand_world=mapped(indexes[2])@hand_basis
                wrist_relative=rl.transpose(0,2,1)@hand_world
                w=Rotation.from_matrix(wrist_relative).as_quat()
                for i in range(1,len(w)):
                    if np.dot(w[i-1],w[i])<0:w[i]*=-1
                segments[part]=np.column_stack((times,shoulder,q,j,ul,ll,w)).tolist()
                hand_evidence.update(source_hand_hash=f'{int(names[indexes[2]]):08X}',all_source_hand_lanes_accepted=True,
                    world_equation='E Rhand(t) inverse(Rhand(bind)) E^T Bhand(bind)',
                    relative_equation='inverse(currentLower(t)) worldHand(t)',
                    hand_world_reconstruction_max_error=float(np.abs(rl@wrist_relative-hand_world).max()),
                    target_geometry='MC centered 4px upper, 4px elbow-to-wrist, 2px rigid hand; source segment lengths unchanged.')
            tracks[part+'.position']=np.column_stack((times,shoulder)).tolist()
            tracks[part+'.rotation']=np.column_stack((times,angles(ru)[0])).tolist()
            tracks[part+'.joint_rotation']=np.column_stack((times,angles(relative)[0])).tolist()
            keys(animators,groups[part],'position',times,shoulder,name)
            keys(animators,groups[part],'rotation',times,angles(ru@D)[0],name)
            keys(animators,groups[child],'position',times,np.column_stack((np.zeros(len(times)),4-ul,np.zeros(len(times)))),name)
            keys(animators,groups[child],'rotation',times,angles(D@relative@D)[0],name)
            keys(animators,groups[side+'UpperGeometry'],'scale',times,np.column_stack((np.ones(len(times)),ul/4,np.ones(len(times)))),name)
            keys(animators,groups[side+'LowerGeometry'],'scale',times,np.column_stack((np.ones(len(times)),ll/(4 if a.hand_articulation else 8),np.ones(len(times)))),name)
            if a.hand_articulation:
                keys(animators,groups[end],'position',times,np.column_stack((np.zeros(len(times)),4-ll,np.zeros(len(times)))),name)
                keys(animators,groups[end],'rotation',times,angles(D@wrist_relative@D)[0],name)
                keys(animators,groups[side+'HandGeometry'],'scale',times,np.column_stack((np.ones(len(times)),ll/4,np.ones(len(times)))),name)
            elbow=shoulder+ru[:,:,1]*ul[:,None];wrist=elbow+rl[:,:,1]*ll[:,None]
            native_elbow=(poses[:,indexes[1],4:7]-origin)@E.T*16+(shoulder-source_shoulder)
            native_wrist=(poses[:,indexes[2],4:7]-origin)@E.T*16+(shoulder-source_shoulder)
            error=float(max(np.abs(elbow-native_elbow).max(),np.abs(wrist-native_wrist).max()))
            if a.arm_constraint=='raw_primary':need(error<1e-5,'Raw FP endpoint changed during conversion')
            need(np.abs(elbow-(shoulder+upper)).max()<1e-5 and np.abs(wrist-(shoulder+upper+lower)).max()<1e-5,'MC retarget segment FK differs')
            metrics[part]=dict(source_endpoint_max_abs_difference_pixels=error,retarget_constraint=constraint,upper_length_pixels_minmax=[float(ul.min()),float(ul.max())],
                lower_length_pixels_minmax=[float(ll.min()),float(ll.max())],twist_reference_fallbacks=fu+fl,
                anatomical_upper_geometry_bind=upper_bind.tolist(),anatomical_forearm_geometry_bind=lower_bind.tolist(),
                MC_shoulder_adaptation=shoulder_adaptation,
                source_nodes=dict(zip(('shoulder','elbow','wrist'),indexes)),wrist_orientation_not_rendered=not a.hand_articulation,
                hand_articulation=hand_evidence)
        runtime=dict(length_ticks=math.ceil(times[-1]),rig='blockbench_local_v2',interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
            tracks=tracks,native_fp_schema=2 if a.hand_articulation else 1,source_end_ticks=float(times[-1]),source_clip=tag,source_version=decoded['source_version'],
            target_view='fp',source_view='inventory_owned_first_person',segment_frame_layout='tick,shoulder_xyz_pixels,upper_xyzw,elbow_relative_xyzw,upper_length_pixels,lower_length_pixels',
            segment_frames=segments,all_arm_owner_lanes_accepted=True,source_primary_sha256=row['primary']['sha256'],
            retarget_arm_constraint=a.arm_constraint,complete_native_composition=False,camera_policy=report['camera_policy'])
        runtime['anatomical_limb_geometry_bind']=a.anatomical_limb_bind
        runtime['MC_shoulder_width_pixels']=a.mc_shoulder_width
        if a.hand_articulation:
            runtime.update(segment_frame_layout=runtime['segment_frame_layout']+',wrist_relative_xyzw',
                hand_basis_evidence={side:metrics[side+'Arm']['hand_articulation'] for side in ('left','right')},
                target_geometry=dict(policy='MC_centered_4_4_2_v1',upper_pixels=4,forearm_pixels=4,hand_pixels=2,
                    scale_policy='upper_length/4, lower_length/4 for forearm and rigid hand',
                    geometry_origin='Current MC geometry recentered on source segment axes; original models preserved.'))
        path=out/'runtime'/(name+'.json');save(path,runtime)
        model['animations'].append(dict(name=name,uuid=uid(name),loop='loop' if base_domain and row['source_loop_raw'] else 'once',override=False,length=float(times[-1]/20),snapping=60,animators=animators))
        profile=dict(clip=('fp_base/' if base_domain else 'fp/')+name,source_clip=tag,source_end_ticks=float(times[-1]),all_arm_owner_lanes_accepted=True)
        if base_domain:profile.update(source_action_names=row['route']['source_action_names'],runtime_state_bound=False)
        else:
            need(tag in action_map and action_map[tag],'Missing explicit FP action mapping')
            profile['action']=action_map[tag][0]
        if base_domain:profiles.append(profile)
        else:profiles.extend(dict(profile,action=action)for action in action_map[tag])
        report['clips'].append(dict(tag=tag,name=name,route=row['route'],runtime=ref(path),primary=row['primary'],
            metrics=metrics,action=profile.get('action'),source_nodes=row['source_nodes'],accepted_primary_counts=row['accepted_primary_counts'],
            unaccepted_source_controls=row['source_unaccepted_tail'],source_frames=row['source_frames']))
    bb=out/('guardian_native_independent_fp_base.bbmodel' if base_domain else 'guardian_native_independent_fp_melee.bbmodel');save(bb,model)
    contract=out/('guardian_fp_base_candidates.json' if base_domain else 'guardian_fp_profiles.json');save(contract,dict(schema=1,source_version=decoded['source_version'],profiles=profiles,
        clock='MC action elapsed/duration -> independent FP source range; source event scheduling is unchanged.',
        camera_policy=report['camera_policy'],retarget_arm_constraint=a.arm_constraint,complete_native_composition=False))
    shutil.copy2(a.runtime_camera_adapter,out/'guardian_fp_camera.json')
    report.update(status='conditional_independent_fp_mc_segments_converted',converted=len(report['clips']),blockbench=ref(bb),contract=ref(contract),action_map=ref(a.action_map) if a.action_map else None,
        original_artist_files_modified=False,native_decoder_rerun=False)
    if base_domain:report.update(source_domain='independent_FP_base',runtime_state_bound=False,unconverted_constituents=decoded['failures'])
    save(out/'output_index.json',report);print(json.dumps(dict(converted=len(report['clips']),blockbench=str(bb))))


if __name__=='__main__':main()
