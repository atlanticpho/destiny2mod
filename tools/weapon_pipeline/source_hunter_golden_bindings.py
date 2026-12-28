"""Export Golden FP arms and source-owned FP/TP held socket candidates.

All writes stay in this run. Mesh/material resource pins are supplied by the
parent integration step; no rigid substitute or global registry is installed.
"""
import hashlib
import math
from pathlib import Path
import sys

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),
             str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from scipy.spatial.transform import Rotation
from source_hunter_golden_fp import WORK,source
from catalog_body_actions import read,write,digest
from source_fp_camera import socket
from retarget_native_melee_fp import E,constrain_arm,hand_bind_basis,limb_geometry_bind
from retarget_current_marksman_tp_candidate import ROLE_HASHES,align,angles
from decode_action_selectors import fnv

C=np.array([[0,1,0],[0,0,-1],[-1,0,0]],float)


def ref(path):return dict(path=str(path),sha256=digest(path),bytes=path.stat().st_size)


def sign_continuous(values):
    for i in range(1,len(values)):
        if np.dot(values[i-1],values[i])<0:values[i]*=-1
    return values


def constrain_source_arm(upper,lower,bind,indexes,source_upper_rotations):
    """MC two-bone lengths, including a straight original elbow's own plane."""
    lengths=np.array([np.linalg.norm(bind[b,4:7]-bind[a,4:7])*16 for a,b in zip(indexes,indexes[1:])])
    target=upper+lower;distance=np.linalg.norm(target,axis=1)
    if distance.min()<1e-6:raise ValueError('Golden source wrist target is degenerate')
    direction=target/distance[:,None];pole=upper-direction*np.sum(upper*direction,axis=1)[:,None]
    straight=np.flatnonzero(np.linalg.norm(pole,axis=1)<1e-6)
    # A straight source elbow has no positional pole. The original shoulder's
    # orientation still owns its bend plane; retain that authored orientation
    # as the explicit MC fixed-length retarget input.
    for index in straight:
        axes=E@source_upper_rotations[index]
        candidates=[axes[:,axis]-direction[index]*np.dot(axes[:,axis],direction[index])for axis in(2,0)]
        pole[index]=max(candidates,key=lambda value:np.linalg.norm(value))
    pole/=np.linalg.norm(pole,axis=1)[:,None]
    reach=np.clip(distance,abs(lengths[0]-lengths[1])+1e-6,lengths.sum()-1e-6)
    along=(lengths[0]**2-lengths[1]**2+reach**2)/(2*reach)
    height=np.sqrt(np.maximum(0,lengths[0]**2-along**2))
    elbow=direction*along[:,None]+pole*height[:,None];wrist=direction*reach[:,None]
    return elbow,wrist-elbow,dict(policy='MC two-bone bind lengths; source wrist and elbow plane',
        native_IK_recovered=False,bind_lengths_pixels=lengths.tolist(),
        straight_source_samples=straight.tolist(),straight_plane='actual original upper-bone rotation axes',
        max_wrist_target_residual_pixels=float(np.abs(distance-reach).max()))


def run():
    out=WORK/'bindings-candidate';assets=out/'assets/destiny2mod'
    from source_hunter_golden_camera import export as export_camera
    camera_resource=export_camera(assets)
    poses_root=WORK/'fp-composed';manifest=read(poses_root/'golden-native-palettes.json')
    camera=socket(source('80C3ACBF'),'fp_camera')
    origin=np.array(camera['local_matrix'])[:3,3]
    camera_runtime=read(ROOT/'src/main/resources/assets/destiny2mod/guardian_fp_camera.json')
    rows=[];profiles=[];states=[]
    action_ids={'ready':186,'fire':187,'put_away':188}
    family=375052468
    for phase in manifest['rows']:
        tag=phase['source_clip'];z=np.load(poses_root/(tag+'.npz'))
        poses=z['object_poses'].astype(float);bind=z['source_bind'].astype(float)
        names=z['name_hashes'];times=z['source_frame_times']*20/30
        ids={role:np.flatnonzero(names==int(key,16)).item()for role,key in ROLE_HASHES.items()}
        tracks={};segments={};arm_source={};lower_frames={}
        shoulder_ids=[ids['leftArm'],ids['rightArm']]
        for side in('left','right'):
            arm=side+'Arm';indexes=[ids[key]for key in(arm,side+'Forearm',side+'Hand')]
            shoulder=(poses[:,indexes[0],4:7]-origin)@E.T*16
            upper=(poses[:,indexes[1],4:7]-poses[:,indexes[0],4:7])@E.T*16
            lower=(poses[:,indexes[2],4:7]-poses[:,indexes[1],4:7])@E.T*16
            upper,lower,constraint=constrain_source_arm(upper,lower,bind,indexes,
                Rotation.from_quat(poses[:,indexes[0],:4]).as_matrix())
            def mapped(index):
                return E@Rotation.from_quat(poses[:,index,:4]).as_matrix()@Rotation.from_quat(bind[index,:4]).as_matrix().T@E.T
            upper_bind=limb_geometry_bind(bind,indexes[:2],shoulder_ids)
            lower_bind=limb_geometry_bind(bind,indexes[1:],shoulder_ids)
            ru,_=align(mapped(indexes[0])@upper_bind,upper)
            rl,_=align(mapped(indexes[1])@lower_bind,lower)
            # Golden owns independent camera-space arms, without an MC torso.
            # Preserve its source shoulder/wrist/gunroot; do not translate the
            # whole chain to the optional common 12px body proportion adapter.
            shoulder_offset=np.zeros_like(shoulder)
            relative=ru.transpose(0,2,1)@rl
            ul=np.linalg.norm(upper,axis=1);ll=np.linalg.norm(lower,axis=1)
            q=sign_continuous(Rotation.from_matrix(ru).as_quat())
            joint=sign_continuous(Rotation.from_matrix(relative).as_quat())
            hand_basis,hand_evidence=hand_bind_basis(bind,names,side,indexes[2])
            hand_world=mapped(indexes[2])@hand_basis
            wrist_relative=rl.transpose(0,2,1)@hand_world
            wrist=sign_continuous(Rotation.from_matrix(wrist_relative).as_quat())
            segments[arm]=np.column_stack((times,shoulder,q,joint,ul,ll,wrist)).tolist()
            tracks[arm+'.position']=np.column_stack((times,shoulder)).tolist()
            tracks[arm+'.rotation']=np.column_stack((times,angles(ru)[0])).tolist()
            tracks[arm+'.joint_rotation']=np.column_stack((times,angles(relative)[0])).tolist()
            lower_frames[side]=dict(rotation=rl,shoulder_offset=shoulder_offset,
                wrist=shoulder+ru[:,:,1]*ul[:,None]+rl[:,:,1]*ll[:,None])
            arm_source[side]=dict(source_nodes=indexes,retarget_constraint=constraint,
                hand_basis=hand_evidence,anatomical_upper_bind=upper_bind.tolist(),
                anatomical_forearm_bind=lower_bind.tolist(),
                shoulder_policy='source_camera_space_native_shoulders')
        clip='fp/native_245114_golden_'+tag.lower()
        runtime=dict(schema=1,length_ticks=max(1,math.ceil(times[-1])),rig='blockbench_local_v2',
            interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,tracks=tracks,
            native_fp_schema=2,source_end_ticks=float(times[-1]),source_clip=tag,
            source_loop_raw=phase['source_loop_raw'],loop_closure_ticks=phase['loop_closure_ticks'],
            period_ticks=phase['period_ticks'],
            source_version='245114.26.10.13.2000.v500_live.main',target_view='fp',
            source_FP_actor='80C3C21E',source_fp_actor='80C3C21E',
            source_actor='80C3C21E',composition_complete=True,
            source_view='inventory_owned_first_person',all_arm_owner_lanes_accepted=True,
            segment_frame_layout='tick,shoulder_xyz_pixels,upper_xyzw,elbow_relative_xyzw,upper_length_pixels,lower_length_pixels,wrist_relative_xyzw',
            segment_frames=segments,retarget_arm_constraint='mc_two_bone',
            anatomical_limb_geometry_bind=True,MC_shoulder_policy='source_camera_space_native_shoulders',
            target_geometry=dict(policy='MC_centered_4_4_2_v1',upper_pixels=4,forearm_pixels=4,hand_pixels=2),
            source_primary_sha256=digest(poses_root/(tag+'.npz')),
            source_pose_composition='actual selected Golden FP layers -> original rig -> same stack own socket auxiliary/IK',
            complete_native_composition=True,native_complete_source_route=phase['native_complete_source_route'],
            source_missing_inputs=phase['source_missing_inputs'],source_palette=ref(Path(phase['path'])),
            camera_policy='Owned common Guardian fp_camera default is an explicit MC origin; existing runtime depth parent is applied once',
            MC_proportion_adapter=arm_source,source_body_source_hash='80C3C215')
        path=assets/'guardian_animations'/(clip+'.json');write(path,runtime)
        # This owns the model root itself. Both source limb and gun are from
        # the same completed FP object pose, with the same MC shoulder shift.
        lower=lower_frames['right'];r=lower['rotation']
        root_rotation=Rotation.from_quat(poses[:,72,:4]).as_matrix()
        relative_rotation=r.transpose(0,2,1)@E@root_rotation@C.T
        root_position=(poses[:,72,4:7]-origin)@E.T*16+lower['shoulder_offset']
        relative_position=(r.transpose(0,2,1)@((root_position-lower['wrist'])/16)[...,None])[...,0]
        q=sign_continuous(Rotation.from_matrix(relative_rotation).as_quat())
        curve_path=assets/'guardian_skill_sockets'/('native_245114_golden_fp_'+tag.lower()+'.json')
        curve=dict(schema=1,space='MC_wrist_relative_blocks',target_view='fp',locator='primary_weapon',hand='right',
            source_end_ticks=float(times[-1]),source_loop_raw=phase['source_loop_raw'],
            loop_closure_ticks=phase['loop_closure_ticks'],period_ticks=phase['period_ticks'],
            frames=np.column_stack((times,relative_position,q)).tolist(),
            source_version='245114.26.10.13.2000.v500_live.main',body_clip=clip,body_resource=ref(path),
            source_anchor_kind='actual_FP_weapon_root_to_MC_wrist_adapter',
            runtime_length_contract=dict(storage='actual_MC_palm_offset_blocks',source_geometry_metric_applied_separately=True),
            source_FP_actor='80C3C21E',source_gun_root_hash='C410084A',source_gun_root_index=72,
            source_wrist_hash=f'{int(names[ids["rightHand"]]):08X}',source_to_FP_camera_basis=E.tolist(),
            source_to_mesh_basis=C.tolist(),same_completed_source_frame=True,
            MC_adapter='same actual completed FP weapon root and wrist; MC4+4+2 wrist/shoulder adapter, geometry metric remains separate')
        write(curve_path,curve)
        row=dict(body_clip=clip,body_sha256=digest(path),view='fp',inventory_hash=family,
            source_clip=tag,golden_phase=phase['action'],
            socket_curve='destiny2mod:guardian_skill_sockets/'+curve_path.name,socket_sha256=digest(curve_path),
            hand='right',locator='primary_weapon',mesh_to_locator=np.eye(4).reshape(-1,order='F').tolist(),
            source_frame_kind='actual_FP_weapon_root',source_mesh_grip_present=True,source_binding_confirmed=True,
            hide_held=True,visible_start_ticks=0,visible_end_ticks=float(times[-1]),
            source_role='actual_same_actor_FP_weapon_root_8bone_palette',
            native_locator_selection_verified=False,native_held_prop_selection_verified=False,
            source_evidence=dict(palette=ref(Path(phase['path'])),socket=ref(curve_path),
                                 current_hash64=ref(WORK/'current-owner-hash64.json')))
        state=dict(action=phase['action'],phase=phase['action'],source_clip=tag,clip=clip,source_end_ticks=float(times[-1]),
            source_loop_raw=phase['source_loop_raw'],loop_closure_ticks=phase['loop_closure_ticks'],
            period_ticks=phase['period_ticks'],cumulative_choice_weight=phase['choice']['weight'],
            palette=ref(Path(phase['path'])),body_resource=ref(path),binding=row)
        states.append(state)
        rows.append(row)
        if phase['action']in action_ids:
            action=action_ids[phase['action']];row['action']=action
            profiles.append(dict(action=action,clip=clip,source_clip=tag,source_end_ticks=float(times[-1]),
                source_version=runtime['source_version'],all_arm_owner_lanes_accepted=True,
                complete_native_composition=True,native_complete_source_route=phase['native_complete_source_route']))
    # Same-frame source TP weapon tracks already use MC lower-arm axes.
    action_paths=[(144,WORK/'activation-converted/assets/destiny2mod/guardian_animations/native_245048_priority_action_afa95a4a_ad8c.json')]
    action_paths += [(row['action_id'],Path(row['path']))for row in read(WORK/'converted/golden-action-candidates.json')['actions']]
    source_contact=read(action_paths[0][1])['source_socket'];grip=np.array(source_contact['grip_object_matrix'])
    basis=np.eye(4);basis[:3,:3]=C;affine=basis@np.linalg.inv(grip)@basis.T
    for action,path in action_paths:
        body=read(path);clip=path.stem;positions=np.array(body['tracks']['weapon.position']);rotations=np.array(body['tracks']['weapon.rotation'])
        if not np.array_equal(positions[:,0],rotations[:,0]):raise ValueError('Golden TP source socket channels have different clocks')
        quaternions=sign_continuous(Rotation.from_euler('xyz',rotations[:,1:],degrees=True).as_quat())
        curve_path=assets/'guardian_skill_sockets'/('native_245114_golden_tp_'+str(action)+'.json')
        write(curve_path,dict(schema=1,space='MC_wrist_relative_blocks',target_view='tp',locator='primary_weapon',hand='right',
            source_end_ticks=float(positions[-1,0]),frames=np.column_stack((positions[:,0],positions[:,1:]/16,quaternions)).tolist(),
            body_clip=clip,body_resource=ref(path),source_anchor_kind='same_completed_Golden_body_primary_weapon_locator',
            runtime_length_contract=dict(storage='source_wrist_relative_lengths'),
            source_frame_kind='original_grip',source_contacts=source_contact,same_completed_source_frame=True))
        rows.append(dict(action=action,inventory_hash=family,body_clip=clip,body_sha256=digest(path),view='tp',
            socket_curve='destiny2mod:guardian_skill_sockets/'+curve_path.name,socket_sha256=digest(curve_path),
            hand='right',locator='primary_weapon',mesh_to_locator=affine.reshape(-1,order='F').tolist(),
            source_binding_confirmed=True,hide_held=True,source_frame_kind='original_grip',source_mesh_grip_present=True,
            visible_start_ticks=0,visible_end_ticks=float(positions[-1,0]),
            source_role='actual_Golden_8bone_model_at_same_completed_native_body_locator',
            native_locator_selection_verified=False,native_held_prop_selection_verified=False,
            native_visibility_timing_verified=False,source_evidence=dict(socket=ref(curve_path),
                current_hash64=ref(WORK/'current-owner-hash64.json'))))
    write(out/'guardian_fp_profiles.additions.json',dict(profiles=profiles))
    write(out/'guardian_fp_source_profiles.json',dict(schema=1,
        profiles=[dict(phase=state['phase'],source_clip=state['source_clip'],clip=state['clip'],
            source_end_ticks=state['source_end_ticks'],source_loop_raw=state['source_loop_raw'],
            loop_closure_ticks=state['loop_closure_ticks'],period_ticks=state['period_ticks'],
            cumulative_choice_weight=state['cumulative_choice_weight'],
            resource='destiny2mod:guardian_animations/'+state['clip']+'.json',
            sha256=state['body_resource']['sha256'])for state in states]))
    write(out/'golden_fp_states.json',dict(schema=1,states=states,first_person_camera=camera_resource,
        source_choice_weights_are_cumulative_thresholds=True,
        native_runtime_inputs_verified=False,integrated=False,client_verified=False))
    write(out/'guardian_skill_meshes.additions.json',dict(schema=1,bindings=rows,
        family_inventory_hash=family,second_branch_family_alias_required=375052469,
        required_parent_fields=['mesh','mesh_sha256','texture','texture_sha256'],
        proposed_mesh_resource='destiny2mod:skill_meshes/hunter_golden_native_skin.json',
        required_source_socket_compatibility=dict(anchor='actual_FP_weapon_root_to_MC_wrist_adapter',storage='actual_MC_palm_offset_blocks'),
        activation_FP_binding_absent=True,
        activation_FP_boundary='Golden dedicated FP selector has no AFA95A4A/282B4A57/A46F8CDF action; ready is not silently relabeled activation'))
    print('GOLDEN_BINDINGS',len(rows),'FP action profiles',len(profiles),'FP states',len(states),flush=True)


if __name__=='__main__':run()
