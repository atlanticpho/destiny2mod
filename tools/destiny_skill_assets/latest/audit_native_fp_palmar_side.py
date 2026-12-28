"""Infer source palmar/dorsal signs from admitted finger-chain geometry.

The bind palm normal is signed by middle/ring/pinky bending, never camera X.
For dynamic validation its sign is transported by the admitted Hand rotation,
not reselected from each frame's bends. No curve, model or renderer is edited.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT / p)) for p in (
    "tools/destiny_skill_assets/latest", "tools/weapon_pipeline", "build/weapon-tools/python")]
import numpy as np
from scipy.spatial.transform import Rotation
from audit_native_fp_retarget import bind_hand_basis
from check_skill_grip_camera_receipt import fingerprint
from decode_action_selectors import fnv
from retarget_native_melee_fp import E

BASE = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010")
DIGITS = ("middle", "ring", "pinky")


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def unit(vector):
    return vector / np.linalg.norm(vector, axis=-1, keepdims=True)


def fitted_plane(points):
    center = np.mean(points, axis=-2)
    _, singular, vt = np.linalg.svd(points - center[..., None, :], full_matrices=False)
    normal = vt[..., -1, :]
    residual = np.sum((points - center[..., None, :]) * normal[..., None, :], axis=-1)
    return center, normal, singular, np.sqrt(np.mean(residual**2, axis=-1))


def stats(array):
    a = np.asarray(array)
    return dict(min=float(a.min()),median=float(np.median(a)),max=float(a.max()))


def signs(values, threshold):
    a = np.asarray(values)
    return dict(palmar=int((a > threshold).sum()),dorsal=int((a < -threshold).sum()),
                near_planar=int((np.abs(a) <= threshold).sum()),total=int(a.size))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, required=True)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    indexes = [_project_path(BASE / "native_melee_fp_20261012/decoded_run2/output_index.json"),
               _project_path(BASE / "grenade_action_batch_20261012/independent_fp_run1/decoded_run1/output_index.json")]
    records = [clip for index in indexes for clip in read(index)["clips"]]
    threshold_px = .02
    clips = []
    binding = {}
    mirror_evidence = None
    for record in records:
        path = _project_path(Path(record["primary"]["path"]))
        with np.load(path) as z:
            bind = z["source_bind"].astype(float)
            poses = z["conditional_object_poses"].astype(float)
            names = z["name_hashes"]
            times = z["times_source_frames"].astype(float)
            parents = z["parents"]
            targets = z["descriptor_output_targets"].astype(int)
            admitted = z["selected_primary_presence_scale_rotation_translation"].astype(bool)
        arms = {}
        bind_points_by_side = {}
        bind_hand_rotation_by_side = {}
        for side,short in (("left","l"),("right","r")):
            roles = ["hand", "forearm"] + [f"{d}_{j}" for d in ("thumb","index","middle","ring","pinky") for j in (1,2,3)]
            ids = {role:int(np.flatnonzero(names == int(fnv(f"b_{short}_{role}"),16)).item()) for role in roles}
            controls = {role:int(np.flatnonzero(targets == node).item()) for role,node in ids.items()}
            assert admitted[:,list(controls.values())].all()
            for digit in ("thumb","index","middle","ring","pinky"):
                assert int(parents[ids[f"{digit}_1"]]) == ids["hand"]
                for j in (2,3):
                    assert int(parents[ids[f"{digit}_{j}"]]) == ids[f"{digit}_{j-1}"]
            palm_ids = [ids["hand"]] + [ids[f"{d}_1"] for d in ("index","middle","ring","pinky")]
            bind_p = bind[:,4:7]
            center,n0,singular,rms = fitted_plane(bind_p[palm_ids])
            bend_bind = np.array([bind_p[ids[f"{d}_3"]]-bind_p[ids[f"{d}_1"]] for d in DIGITS])
            vote = bend_bind @ n0
            assert np.all(np.abs(vote*16) > threshold_px)
            assert np.all(np.sign(vote) == np.sign(vote[0]))
            n_bind = n0 * np.sign(vote.sum())
            hand_bind = Rotation.from_quat(bind[ids["hand"],:4])
            bind_points_by_side[side] = bind_p[list(ids.values())]
            bind_hand_rotation_by_side[side] = hand_bind.as_matrix()
            n_hand_local = hand_bind.inv().apply(n_bind)
            n_transport = Rotation.from_quat(poses[:,ids["hand"],:4]).apply(n_hand_local)
            p = poses[:,:,4:7]
            dyn_center,n_fit,dyn_singular,dyn_rms = fitted_plane(p[:,palm_ids])
            n_fit *= np.where(np.sum(n_fit*n_transport,axis=1) < 0,-1,1)[:,None]
            plane_hand_angle = np.degrees(np.arccos(np.clip(np.sum(n_fit*n_transport,axis=1),-1,1)))
            vectors = {}
            bend_output = {}
            for digit in DIGITS:
                mcp,pip,dip = (p[:,ids[f"{digit}_{j}"]] for j in (1,2,3))
                for label,vector in (("MCP_to_PIP",pip-mcp),("PIP_to_DIP",dip-pip),("MCP_to_DIP",dip-mcp)):
                    vectors[digit+"_"+label] = vector
                    bind_vector = (bind_p[ids[f"{digit}_{2 if label=='MCP_to_PIP' else 3}"]]-
                                   bind_p[ids[f"{digit}_{2 if label=='PIP_to_DIP' else 1}"]])
                    fitted = np.sum(vector*n_fit,axis=1)*16
                    transported = np.sum(vector*n_transport,axis=1)*16
                    bend_output[digit+"_"+label] = dict(bind_signed_pixels=float(bind_vector@n_bind*16),
                        dynamic_fitted_signed_pixels=stats(fitted),dynamic_hand_transported_signed_pixels=stats(transported),
                        dynamic_fitted_signs=signs(fitted,threshold_px),dynamic_hand_transported_signs=signs(transported,threshold_px))
            # Cumulative MCP->DIP is the robust multi-joint bend witness. Segment
            # votes remain in the report to expose straight/extended fingers.
            total = np.column_stack([np.sum(vectors[d+"_MCP_to_DIP"]*n_fit,axis=1)*16 for d in DIGITS])
            palmar_majority = (total > threshold_px).sum(1) >= 2
            dorsal_majority = (total < -threshold_px).sum(1) >= 2
            hand_basis,basis_info = bind_hand_basis(bind,names,side,ids["hand"])
            n_target_bind = hand_basis.T @ (E @ n_bind)
            long_bind = unit(bind_p[ids["middle_1"]]-bind_p[ids["hand"]])
            radial = bind_p[ids["index_1"]]-bind_p[ids["pinky_1"]]
            radial -= long_bind*(radial@long_bind)
            radial = unit(radial)
            thumb_offset = bind_p[ids["thumb_1"]]-bind_p[ids["hand"]]
            chirality = float(np.dot(np.cross(radial,long_bind),n_bind))
            thumb_semantic = np.array([hand_basis.T @ E @ (bind_p[ids[f"thumb_{j}"]]-bind_p[ids["hand"]])*16
                                       for j in (1,2,3)])
            mcp_semantic = np.array([hand_basis.T @ E @ (bind_p[ids[f"{d}_1"]]-bind_p[ids["hand"]])*16
                                     for d in ("index","middle","ring","pinky")])
            # Root verified the existing target BB hand geometry/texture faces.
            # These are explicit target constraints, not source mesh discovery.
            model_palmar = np.array([1 if side=="right" else -1,0,0])
            model_thumb = np.array([0,0,-1])
            longitudinal = np.array([0,1,0])
            semantic_palmar = np.array([0,0,-1])
            semantic_thumb = np.array([-1 if side=="right" else 1,0,0])
            model_axes = np.column_stack((model_palmar,model_thumb,longitudinal))
            semantic_axes = np.column_stack((semantic_palmar,semantic_thumb,longitudinal))
            model_to_semantic = semantic_axes @ model_axes.T
            assert abs(np.linalg.det(model_to_semantic)-1)<1e-10
            assert np.max(np.abs(model_to_semantic @ model_axes-semantic_axes))<1e-10
            bind_record = dict(node_hashes={role:dict(label=f"b_{short}_{role}",hash=fnv(f"b_{short}_{role}"),
                    node=node,control=controls[role]) for role,node in ids.items()},
                plane_points="wrist + index/middle/ring/pinky MCP",plane_center_source=center.tolist(),
                plane_singular_values_source=singular.tolist(),plane_rms_pixels=float(rms*16),
                palmar_normal_source=n_bind.tolist(),dorsal_normal_source=(-n_bind).tolist(),
                palmar_normal_in_source_Hand_local=n_hand_local.tolist(),
                palmar_normal_in_declared_MC_bind_hand=n_target_bind.tolist(),
                fitted_palmar_vs_semantic_negative_Z_degrees=float(np.degrees(np.arccos(np.clip(-n_target_bind[2],-1,1)))),
                source_radial_axis_pinky_to_index=radial.tolist(),source_longitudinal_axis_wrist_to_middle_MCP=long_bind.tolist(),
                thumb_root_radial_signed_pixels=float(thumb_offset@radial*16),
                thumb_root_palmar_signed_pixels=float(thumb_offset@n_bind*16),
                anatomical_axes_chirality=chirality,
                thumb_1_2_3_in_declared_MC_bind_hand_pixels=thumb_semantic.tolist(),
                four_MCP_in_declared_MC_bind_hand_pixels=mcp_semantic.tolist(),
                root_verified_target_geometry_adapter=dict(
                    parameter_origin="MC geometry adapter, constraints from root-verified existing BB faces",
                    target_model_palmar_axis=model_palmar.tolist(),target_model_thumb_axis=model_thumb.tolist(),
                    semantic_palmar_axis=semantic_palmar.tolist(),semantic_thumb_axis=semantic_thumb.tolist(),
                    longitudinal_axis_unchanged=longitudinal.tolist(),
                    model_to_semantic_matrix_rows=model_to_semantic.tolist(),
                    model_to_semantic_quaternion_xyzw=Rotation.from_matrix(model_to_semantic).as_quat().tolist(),
                    active_right_handed_yaw_degrees=90 if side=="right" else -90,
                    determinant=float(np.linalg.det(model_to_semantic)),
                    all_three_axis_constraints_max_abs_error=float(np.max(np.abs(model_to_semantic@model_axes-semantic_axes))),
                    uniqueness="Mapping two orthogonal face axes and preserving longitudinal +Y uniquely fixes this proper rotation.",
                    scope="Apply to target hand geometry only. Source Hand curve, socket/prop R and camera unchanged."),
                sign_policy="Choose bind plane normal toward middle/ring/pinky MCP->DIP bend; transport by accepted Hand, never camera axis or per-frame bend sign.",
                all_listed_controls_all_srt_lanes_admitted=True)
            if side not in binding:
                binding[side] = bind_record
            else:
                assert np.max(np.abs(np.array(binding[side]["palmar_normal_source"])-n_bind)) < 1e-10
            arms[side] = dict(samples=len(times),hand_and_fingers_all_lanes_admitted=True,
                dynamic_plane_rms_pixels=stats(dyn_rms*16),dynamic_plane_singular_values_source={str(i):stats(dyn_singular[:,i]) for i in range(3)},
                dynamic_fitted_normal_vs_transported_Hand_normal_degrees=stats(plane_hand_angle),
                bend_evidence=bend_output,
                majority_cumulative_bend_counts=dict(palmar=int(palmar_majority.sum()),dorsal=int(dorsal_majority.sum()),
                    mixed_or_near_planar=int((~palmar_majority & ~dorsal_majority).sum()),total=len(times)),
                dorsal_majority_source_frames=times[dorsal_majority].tolist(),
                mixed_or_near_planar_source_frames=times[~palmar_majority & ~dorsal_majority].tolist(),
                frames=[dict(source_frame=float(time),palmar_normal_source=normal.tolist(),
                    fitted_palmar_normal_source=fit.tolist(),MCP_to_DIP_signed_pixels=values.tolist())
                    for time,normal,fit,values in zip(times,n_transport,n_fit,total)])
        if mirror_evidence is None:
            reflection = np.diag([1,-1,1])
            left_points,right_points = (bind_points_by_side[side] for side in ("left","right"))
            centered_left = left_points-left_points.mean(0)
            centered_right = right_points-right_points.mean(0)
            u,_,vt = np.linalg.svd(centered_left.T@centered_right)
            best_orthogonal = u@vt
            best_proper = u@np.diag([1,1,np.linalg.det(best_orthogonal)])@vt
            local_reflection = bind_hand_rotation_by_side["right"].T@reflection@bind_hand_rotation_by_side["left"]
            mirror_evidence = dict(paired_nodes=len(left_points),source_left_to_right_reflection_rows=reflection.tolist(),
                source_reflection_max_joint_distance=float(np.linalg.norm(left_points@reflection.T-right_points,axis=1).max()),
                best_centered_orthogonal_fit_determinant=float(np.linalg.det(best_orthogonal)),
                best_centered_orthogonal_fit_joint_rms=float(np.sqrt(np.mean(np.sum((centered_left@best_orthogonal-centered_right)**2,axis=1)))),
                best_centered_proper_fit_joint_rms=float(np.sqrt(np.mean(np.sum((centered_left@best_proper-centered_right)**2,axis=1)))),
                source_Hand_local_reflection_rows=local_reflection.tolist(),
                source_Hand_local_reflection_vs_negative_identity_max_abs_error=float(np.abs(local_reflection+np.eye(3)).max()),
                policy="Reflection proves paired handedness. Do not inject det=-1 matrices into source Hand quaternions.")
        clips.append(dict(source_clip=record["tag"],source=fingerprint(path),arms=arms))
    mirror = np.diag([1,-1,1])
    mirrored_left = mirror @ np.array(binding["left"]["palmar_normal_source"])
    right = np.array(binding["right"]["palmar_normal_source"])
    report = dict(schema=1,tool=fingerprint(_project_path(Path(__file__))),source_version=read(indexes[0])["source_version"],
        distance_threshold_pixels=threshold_px,bind=binding,clips=clips,
        source_bind_left_right_reflection=mirror_evidence,
        bind_normal_left_reflected_source_Y_to_right_max_abs_error=float(np.abs(mirrored_left-right).max()),
        source_curve_changed=False,runtime_changed=False,visual_review_required=True,full_skill_acceptance=False,
        conclusion="Palmar is the finger-flexion side; dorsal is its opposite. Fixed target MC hand basis approximates palmar by -Z, not +Z. Exact fitted/source-Hand-local normals are recorded.",
        limitations=["This is admitted conditional primary finger anatomy, not native mesh surface normals or full original live composition.",
                     "Dynamic open/extended/mixed fingers do not trigger normal sign reversal; such samples are reported explicitly.",
                     "No native hand texture/mesh is decoded here. Target palm/back UV assignment must be checked separately."])
    (args.out/"source_palmar_dorsal_audit.json").write_text(json.dumps(report,indent=2),encoding="utf-8")
    for side,contract in binding.items():
        totals={key:sum(clip["arms"][side]["majority_cumulative_bend_counts"][key] for clip in clips)
                for key in ("palmar","dorsal","mixed_or_near_planar","total")}
        print(json.dumps(dict(side=side,palmar_source=contract["palmar_normal_source"],
            palmar_Hand_local=contract["palmar_normal_in_source_Hand_local"],
            palmar_MC_bind_hand=contract["palmar_normal_in_declared_MC_bind_hand"],
            thumb_radial_px=contract["thumb_root_radial_signed_pixels"],chirality=contract["anatomical_axes_chirality"],
            counts=totals)))


if __name__ == "__main__":
    main()
