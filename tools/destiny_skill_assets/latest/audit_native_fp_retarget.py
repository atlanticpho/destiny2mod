"""Compare cached native conditional FP endpoints with current MC two-bone FK.

Does not execute a decoder, change a curve/camera/model or launch Minecraft.
Interpolated endpoint comparisons use the cached samples' linear position
envelope only; they are not a new original-game interpolation oracle.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ("tools/destiny_skill_assets/latest","tools/weapon_pipeline","build/weapon-tools/python")]
import numpy as np
from scipy.spatial.transform import Rotation, Slerp
from check_skill_grip_camera_receipt import fingerprint
from retarget_native_melee_fp import E, constrain_arm
from retarget_current_marksman_tp_candidate import ROLE_HASHES, align
from decode_action_selectors import fnv

BASE=_project_path(ROOT/"art/abilities/d2_skills_245048_20261010")
ASSETS=_project_path(ROOT/"src/main/resources/assets/destiny2mod")


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def stats(values):
    values=np.array(values,dtype=float)
    return dict(min=float(values.min()),median=float(np.median(values)),p95=float(np.quantile(values,.95)),max=float(values.max()))


def angular(a,b):
    return np.rad2deg((Rotation.from_matrix(a).inv()*Rotation.from_matrix(b)).magnitude())


def transported_twist(reference,current):
    """Remove minimal Y-axis swing; compare X roll around the current Y."""
    result=[]
    for a,b in zip(reference,current):
        y0,y1=a[:,1],b[:,1]; c=float(np.clip(y0@y1,-1,1)); cross=np.cross(y0,y1)
        if c < -1+1e-8:
            swing=2*np.outer(a[:,0],a[:,0])-np.eye(3)
        else:
            x,y,z=cross; k=np.array([[0,-z,y],[z,0,-x],[-y,x,0]])
            swing=np.eye(3)+k+k@k/(1+c)
        x0=swing@a[:,0]; x1=b[:,0]
        result.append(np.degrees(np.arctan2(y1@np.cross(x0,x1),x0@x1)))
    return np.array(result)


def bind_hand_basis(bind,names,side,wrist):
    short='l' if side=='left' else 'r'
    ids={key:int(np.flatnonzero(names==int(fnv(f'b_{short}_{key}_1'),16)).item()) for key in ('middle','index','pinky')}
    y=E@(bind[ids['middle'],4:7]-bind[wrist,4:7]); length=float(np.linalg.norm(y)); y/=length
    across=E@(bind[ids['index'],4:7]-bind[ids['pinky'],4:7])
    x=across-y*(across@y); x/=np.linalg.norm(x)
    # Fixed bind-time sign matches MC local positive X for the unchanged hand mesh.
    assert abs(x[0])>1e-4,'Bind across-palm X sign is ambiguous'
    x_sign=1 if x[0]>0 else -1
    x*=x_sign
    basis=np.column_stack((x,y,np.cross(x,y)))
    assert abs(np.linalg.det(basis)-1)<1e-6
    return basis,dict(name_hash_queries={key:dict(label=f'b_{short}_{key}_1',hash=fnv(f'b_{short}_{key}_1'),node=index) for key,index in ids.items()},
                      wrist_to_middle1_source=(bind[ids['middle'],4:7]-bind[wrist,4:7]).tolist(),
                      wrist_to_middle1_length_source=length,
                      basis_columns_camera_XYZ=basis.tolist(),basis_quaternion_xyzw=Rotation.from_matrix(basis).as_quat().tolist(),
                      X_policy='project index1-pinky1 across-palm vector, fixed sign toward MC camera +X at bind',
                      index_minus_pinky_fixed_bind_sign=x_sign,
                      positive_X_camera_dot=float(x[0]),
                      positive_Z_declared_block_normal_camera=basis[:,2].tolist(),
                      Y_policy='normalized bind wrist-to-middle1; source Hand delta rotates this constant basis',
                      determinant=float(np.linalg.det(basis)))


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out",type=Path,required=True)
    args=parser.parse_args(); args.out.mkdir(parents=True,exist_ok=True)
    indexes=[_project_path(BASE/"native_melee_fp_20261012/decoded_run2/output_index.json"),
             _project_path(BASE/"grenade_action_batch_20261012/independent_fp_run1/decoded_run1/output_index.json")]
    source={row["tag"]:row for path in indexes for row in read(path)["clips"]}
    camera=read(_project_path(BASE/"native_melee_fp_20261012/converted_mc_run1/output_index.json"))["camera_provider"]
    origin=np.array(camera["local_matrix"])[:3,3]
    clips=[]
    for runtime_path in sorted((ASSETS/"guardian_animations/fp").glob("*.json")):
        runtime=read(runtime_path); tag=runtime["source_clip"]; record=source[tag]; npz_path=_project_path(Path(record["primary"]["path"]))
        assert fingerprint(npz_path)["sha256"]==runtime["source_primary_sha256"]
        with np.load(npz_path) as archive:
            poses=archive["conditional_object_poses"].astype(float)
            bind=archive["source_bind"].astype(float); names=archive["name_hashes"]
            source_times=archive["times_source_frames"].astype(float)
            targets=archive["descriptor_output_targets"].astype(int)
            admitted=archive["selected_primary_presence_scale_rotation_translation"].astype(bool)
        ids={role:int(np.flatnonzero(names==int(value,16)).item()) for role,value in ROLE_HASHES.items() if np.any(names==int(value,16))}
        source_integer=np.isclose(source_times,np.round(source_times),atol=1e-7)
        source_positions=(poses[:,:,4:7]-origin)@E.T*16
        arms={}
        for side in ("left","right"):
            indexes_arm=[ids[side+suffix] for suffix in ("Arm","Forearm","Hand")]
            rows=np.array(runtime["segment_frames"][side+"Arm"])
            assert np.max(np.abs(rows[:,0]-source_times*20/30))<1e-5
            raw_shoulder,raw_elbow,raw_wrist=(source_positions[:,i] for i in indexes_arm)
            raw_upper=raw_elbow-raw_shoulder; raw_lower=raw_wrist-raw_elbow
            mc_upper_rotation=Rotation.from_quat(rows[:,4:8]); mc_lower_rotation=mc_upper_rotation*Rotation.from_quat(rows[:,8:12])
            mc_shoulder=rows[:,1:4]
            mc_elbow=mc_shoulder+mc_upper_rotation.apply(np.c_[np.zeros(len(rows)),rows[:,12],np.zeros(len(rows))])
            mc_wrist=mc_elbow+mc_lower_rotation.apply(np.c_[np.zeros(len(rows)),rows[:,13],np.zeros(len(rows))])
            constrained_upper,constrained_lower,constraint=constrain_arm(raw_upper,raw_lower,bind,indexes_arm)
            # Independent runtime FK and converter's direct geometry constraint agree.
            fk_constraint_error=float(max(np.abs(mc_elbow-(raw_shoulder+constrained_upper)).max(),
                                          np.abs(mc_wrist-(raw_shoulder+constrained_upper+constrained_lower)).max()))
            native_length=np.c_[np.linalg.norm(raw_upper,axis=1),np.linalg.norm(raw_lower,axis=1)]
            target=raw_upper+raw_lower; direction=target/np.linalg.norm(target,axis=1)[:,None]
            pole=raw_upper-direction*np.sum(raw_upper*direction,axis=1)[:,None]
            pole_norm=np.linalg.norm(pole,axis=1)
            mapped=lambda i:E@Rotation.from_quat(poses[:,i,:4]).as_matrix()@Rotation.from_quat(bind[i,:4]).as_matrix().T@E.T
            raw_upper_rotation,fallback_u=align(mapped(indexes_arm[0]),raw_upper)
            raw_lower_rotation,fallback_l=align(mapped(indexes_arm[1]),raw_lower)
            bind_upper_vector=E@(bind[indexes_arm[1],4:7]-bind[indexes_arm[0],4:7])
            bind_lower_vector=E@(bind[indexes_arm[2],4:7]-bind[indexes_arm[1],4:7])
            bind_upper_basis=align(np.eye(3)[None],bind_upper_vector[None])[0][0]
            bind_lower_basis=align(np.eye(3)[None],bind_lower_vector[None])[0][0]
            native_upper=mapped(indexes_arm[0])@bind_upper_basis
            native_lower=mapped(indexes_arm[1])@bind_lower_basis
            upper_roll=transported_twist(native_upper,mc_upper_rotation.as_matrix())
            lower_roll=transported_twist(native_lower,mc_lower_rotation.as_matrix())
            hand_basis,hand_basis_evidence=bind_hand_basis(bind,names,side,indexes_arm[2])
            hand_world=mapped(indexes_arm[2])@hand_basis
            hand_relative=mc_lower_rotation.as_matrix().transpose(0,2,1)@hand_world
            hand_relative_q=Rotation.from_matrix(hand_relative).as_quat()
            for i in range(1,len(hand_relative_q)):
                if hand_relative_q[i-1]@hand_relative_q[i]<0:hand_relative_q[i]*=-1
            source_forearm_rotation=Rotation.from_quat(poses[:,indexes_arm[1],:4])
            source_wrist_rotation=Rotation.from_quat(poses[:,indexes_arm[2],:4])
            relative=source_forearm_rotation.inv()*source_wrist_rotation
            bind_relative=Rotation.from_quat(bind[indexes_arm[1],:4]).inv()*Rotation.from_quat(bind[indexes_arm[2],:4])
            wrist_articulation=np.rad2deg((relative*bind_relative.inv()).magnitude())
            endpoint_errors={name:np.linalg.norm(mc-raw,axis=1) for name,mc,raw in
                             (("shoulder",mc_shoulder,raw_shoulder),("elbow",mc_elbow,raw_elbow),("wrist",mc_wrist,raw_wrist))}
            midpoint=(rows[:-1,0]+rows[1:,0])/2
            midpoint_shoulder=(mc_shoulder[:-1]+mc_shoulder[1:])/2
            midpoint_ru=Slerp(rows[:,0],mc_upper_rotation)(midpoint)
            midpoint_relative=Slerp(rows[:,0],Rotation.from_quat(rows[:,8:12]))(midpoint)
            midpoint_lengths=(rows[:-1,12:14]+rows[1:,12:14])/2
            midpoint_elbow=midpoint_shoulder+midpoint_ru.apply(np.c_[np.zeros(len(midpoint)),midpoint_lengths[:,0],np.zeros(len(midpoint))])
            midpoint_wrist=midpoint_elbow+(midpoint_ru*midpoint_relative).apply(np.c_[np.zeros(len(midpoint)),midpoint_lengths[:,1],np.zeros(len(midpoint))])
            midpoint_wrist_reference=(raw_wrist[:-1]+raw_wrist[1:])/2
            wrist_back_raw=raw_wrist[:,2]>=0; wrist_back_mc=mc_wrist[:,2]>=0
            upper_rot_error=angular(raw_upper_rotation,mc_upper_rotation.as_matrix())
            lower_rot_error=angular(raw_lower_rotation,mc_lower_rotation.as_matrix())
            detailed=[]
            for i,time in enumerate(source_times):
                detailed.append(dict(source_frame=float(time),runtime_tick=float(rows[i,0]),integer_source_frame=bool(source_integer[i]),
                    raw_pixels=dict(shoulder=raw_shoulder[i].tolist(),elbow=raw_elbow[i].tolist(),wrist=raw_wrist[i].tolist()),
                    mc_pixels=dict(shoulder=mc_shoulder[i].tolist(),elbow=mc_elbow[i].tolist(),wrist=mc_wrist[i].tolist()),
                    raw_lengths_pixels=native_length[i].tolist(),mc_lengths_pixels=rows[i,12:14].tolist(),
                    errors_pixels={name:float(error[i]) for name,error in endpoint_errors.items()},
                    pole_length_pixels=float(pole_norm[i]),upper_frame_change_deg=float(upper_rot_error[i]),
                    lower_frame_change_deg=float(lower_rot_error[i]),unrendered_native_wrist_articulation_deg=float(wrist_articulation[i]),
                    upper_bind_roll_preservation_error_deg=float(upper_roll[i]),lower_bind_roll_preservation_error_deg=float(lower_roll[i]),
                    MC_hand_world_quaternion_xyzw=Rotation.from_matrix(hand_world[i]).as_quat().tolist(),
                    MC_hand_relative_to_current_lower_quaternion_xyzw=hand_relative_q[i].tolist()))
            controls=[int(np.flatnonzero(targets==node).item()) for node in indexes_arm]
            finger_controls={role: int(np.flatnonzero(targets==item['node']).item())
                             for role,item in hand_basis_evidence['name_hash_queries'].items()}
            finger_admission={role:bool(admitted[:,[control]].all()) for role,control in finger_controls.items()}
            hand_basis_evidence.update(finger_controls=finger_controls,finger_all_lanes_admitted=finger_admission,
                                       bind_frame_only=True,finger_animation_used_to_drive_palm=False)
            arms[side]=dict(nodes=dict(zip(("shoulder","elbow","wrist"),indexes_arm)),controls=controls,
                all_three_owners_all_lanes_admitted=bool(admitted[:,controls].all()),
                samples=len(rows),source_bind_lengths_pixels=constraint["bind_lengths_pixels"],
                source_bind_lengths_blocks=(np.array(constraint["bind_lengths_pixels"])/16).tolist(),
                shoulder_error_pixels=stats(endpoint_errors["shoulder"]),elbow_error_pixels=stats(endpoint_errors["elbow"]),
                wrist_error_pixels=stats(endpoint_errors["wrist"]),clamp_samples_over_001px=len(constraint["clamped_samples_over_001_pixel"]),
                clamp_residual_pixels=stats(np.abs(constraint["wrist_target_residual_pixels"])),fk_constraint_max_abs_error_pixels=fk_constraint_error,
                source_lengths_pixels=dict(upper=stats(native_length[:,0]),lower=stats(native_length[:,1])),
                source_lengths_by_frame_parity={label:dict(upper=stats(native_length[mask,0]),lower=stats(native_length[mask,1]),
                    elbow_retarget_error_pixels=stats(endpoint_errors["elbow"][mask])) for label,mask in
                    (("integer",source_integer),("half",~source_integer))},
                source_wrist_back_default_camera_samples=int(wrist_back_raw.sum()),mc_wrist_back_default_camera_samples=int(wrist_back_mc.sum()),
                wrist_front_back_class_changes=int((wrist_back_raw!=wrist_back_mc).sum()),
                pole_length_pixels=stats(pole_norm),twist_reference_fallbacks=fallback_u+fallback_l,
                upper_frame_change_deg=stats(upper_rot_error),lower_frame_change_deg=stats(lower_rot_error),
                upper_bind_roll_preservation_abs_error_deg=stats(np.abs(upper_roll)),
                lower_bind_roll_preservation_abs_error_deg=stats(np.abs(lower_roll)),
                unrendered_native_wrist_articulation_deg=stats(wrist_articulation),
                hand_frame_bind_basis=hand_basis_evidence,
                hand_target_adapter=dict(parameter_origin='MC_adapter',canonical_forearm_pixels=4,canonical_hand_pixels=2,
                    native_hand_all_lanes_admitted=bool(admitted[:,[controls[2]]].all()),
                    world_equation='E Rhand(t) Rhand(bind)^-1 E^T * Bhand(bind)',
                    relative_equation='currentLower(t)^T * worldHand(t)',
                    prop_equation_unchanged='lower(t) * existingSocket(t); HandR already folded into socket',
                    frames_tick_quaternion_xyzw=np.column_stack((rows[:,0],hand_relative_q)).tolist()),
                runtime_midpoint_vs_linear_cached_wrist_pixels=stats(np.linalg.norm(midpoint_wrist-midpoint_wrist_reference,axis=1)),
                detailed_samples=detailed)
        clips.append(dict(source_clip=tag,runtime=fingerprint(runtime_path),primary=fingerprint(npz_path),
                          source_frames=len(source_times),arms=arms))
    report=dict(schema=1,tool=fingerprint(_project_path(Path(__file__))),decoded_indexes=[fingerprint(path) for path in indexes],
                conditional_poses_already_original_rig_solved=True,native_full_composition_verified=False,
                reference_camera_origin=origin.tolist(),new_camera_parameters=False,runtime_changed=False,
                expanded_clips=["80A8A5B3","80A8A5B6"],clips=clips,
                limitations=["Cached conditional primary is not full native live composition/IK/camera.",
                             "Endpoint errors compare equal cached source times; midpoint reference is only linear cached positions.",
                             "Native wrist articulation is measured but not expressible in the current two-rigid-segment FP hand mesh."])
    (args.out/"result.json").write_text(json.dumps(report,indent=2),encoding="utf-8")
    basis_contract=dict(schema=1,parameter_origin='MC_adapter_from_native_bind',tool=fingerprint(_project_path(Path(__file__))),
        source_curves_changed=False,runtime_changed=False,
        frame_equation='handWorld(t)=E Rhand(t) Rhand(bind)^-1 E^T Bhand; handRelative(t)=lower(t)^T handWorld(t)',
        palm_point_equation='wristSourceFK(t)+handWorld(t)*targetPalmLocal; existing prop world R remains lower*socketR',
        source_hand_lanes_all_admitted=all(arm['hand_target_adapter']['native_hand_all_lanes_admitted'] for clip in clips for arm in clip['arms'].values()),
        source_finger_lanes_all_admitted=all(all(arm['hand_frame_bind_basis']['finger_all_lanes_admitted'].values()) for clip in clips for arm in clip['arms'].values()),
        basis={side:clips[0]['arms'][side]['hand_frame_bind_basis'] for side in ('left','right')},
        clip_basis_max_abs_difference={side:float(max(np.abs(np.array(clip['arms'][side]['hand_frame_bind_basis']['basis_columns_camera_XYZ'])-
            np.array(clips[0]['arms'][side]['hand_frame_bind_basis']['basis_columns_camera_XYZ'])).max() for clip in clips)) for side in ('left','right')},
        limitations=['The hand basis is a declared MC rigid-palm adapter from source bind anatomy; native finger articulation/mesh skinning is not restored.',
                     'Bind sign is chosen once, left+1/right-1 for current data, never per animation frame or current camera look.',
                     'Finger nodes define the constant bind basis only. Animated orientation uses accepted Hand quaternion, not finger curls.'])
    (args.out/'source_hand_frame_basis.json').write_text(json.dumps(basis_contract,indent=2),encoding='utf-8')
    hand_curves=dict(schema=1,tool=fingerprint(_project_path(Path(__file__))),source_version=runtime['source_version'],
        frame_layout='runtime_tick,relative_to_current_lower_xyzw',runtime_changed=False,
        clips=[dict(source_clip=clip['source_clip'],runtime=clip['runtime'],primary=clip['primary'],
            arms={side:arm['hand_target_adapter']['frames_tick_quaternion_xyzw'] for side,arm in clip['arms'].items()}) for clip in clips])
    (args.out/'source_hand_relative_frames.json').write_text(json.dumps(hand_curves,indent=2),encoding='utf-8')
    for clip in clips:
        for side,arm in clip["arms"].items():
            print(json.dumps(dict(clip=clip["source_clip"],side=side,shoulder_error_px=arm["shoulder_error_pixels"]["max"],
                elbow_error_px=arm["elbow_error_pixels"]["max"],wrist_error_px=arm["wrist_error_pixels"]["max"],
                clamped=arm["clamp_samples_over_001px"],back_raw=arm["source_wrist_back_default_camera_samples"],
                back_mc=arm["mc_wrist_back_default_camera_samples"],wrist_articulation_deg=arm["unrendered_native_wrist_articulation_deg"]["max"],
                midpoint_linear_wrist_error_px=arm["runtime_midpoint_vs_linear_cached_wrist_pixels"]["max"])))


if __name__=="__main__":
    main()
