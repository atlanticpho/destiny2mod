"""Focused read-only knife review using two real batch draw witnesses.

No full audit rerun, native decode, live edits, original geometry changes or
client launch. Occlusion samples are a geometric diagnostic, not GPU proof.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
from pathlib import Path
import sys

import audit_skill_held_grips as audit
import numpy as np
from scipy.spatial.transform import Rotation, Slerp
from PIL import Image
from check_skill_grip_camera_receipt import arm_triangles, matrix
from measure_native_fp_camera import geometry
from stage_mc_geometric_skill_grips import section


def transform(m, points):
    return points @ m[:3, :3].T + m[:3, 3]


def blocked(points, triangles):
    # Moller-Trumbore with camera origin0, segment t in(0,1).
    a, b, c = triangles[:, 0], triangles[:, 1], triangles[:, 2]
    e1, e2 = b-a, c-a
    h = np.cross(points[:, None, :], e2[None])
    determinant = np.einsum("ti,sti->st", e1, h)
    safe = np.where(np.abs(determinant) > 1e-12, determinant, 1.)
    s = -a
    u = np.einsum("ti,sti->st", s, h)/safe
    q = np.cross(s, e1)
    v = np.einsum("si,ti->st", points, q)/safe
    t = np.sum(e2*q, 1)[None]/safe
    hit = (np.abs(determinant) > 1e-12) & (u >= 0) & (v >= 0) & (u+v <= 1) & (t > 1e-7) & (t < 1-1e-7)
    return hit.any(1)


def main():
    out = _project_path(audit.ROOT/"art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012/grip_audit_run1")
    receipt = _project_path(audit.ROOT/"build/guardian-grip-camera-client/grip-camera-evidence-1791790240771/receipt.json")
    data = json.loads(receipt.read_bytes())
    mesh_path = audit.ASSETS/"skill_meshes/hunter_knife_current.json"
    p, tris, _ = audit.mesh(mesh_path)
    mesh_json = json.loads(mesh_path.read_bytes())
    poly = mesh_json["minecraft:geometry"][0]["bones"][0]["poly_mesh"]
    blade_triangles = np.flatnonzero(p[tris].mean(1)[:, 1] < -.14)
    blade_samples = np.concatenate([p[np.unique(tris[blade_triangles])], p[tris[blade_triangles]].mean(1)])
    texture = np.array(Image.open(audit.ASSETS/"textures/skill_meshes/hunter_knife_current.png").convert("RGBA"))
    uvs = np.array(poly["uvs"])
    blade_uvs = []
    for i in blade_triangles:
        uv = uvs[[v[2] for v in poly["polys"][int(i)]]]
        blade_uvs.extend([*uv, uv.mean(0)])
    uv = np.array(blade_uvs)
    # NativeSkillMeshRenderer applies current INVERT_MESH_V=true.
    pixel = texture[np.clip(((1-uv[:, 1])*texture.shape[0]).astype(int), 0, texture.shape[0]-1),
                    np.clip((uv[:, 0]*texture.shape[1]).astype(int), 0, texture.shape[1]-1)]
    registry = json.loads((audit.ASSETS/"guardian_skill_meshes.json").read_bytes())["bindings"]
    grips = json.loads((audit.ASSETS/"guardian_skill_grip_adapters.json").read_bytes())["bindings"]
    models, _ = geometry()
    parts = models[str(_project_path(Path("daring_hunter"))/"male"/"gauntlets.json")]
    results = []
    for case_index, phase in [(14, 1), (15, 0), (15, 1), (15, 2)]:
        capture = next(c for c in data["captures"] if c["caseIndex"] == case_index and c["phase"] == phase)
        b = next(b for b in registry if b["body_clip"] == capture["item"]["clip"])
        anchor = np.array(next(g for g in grips if g["key"]["body_clip"] == b["body_clip"])["mesh_grip_point_blocks"])
        curve = json.loads(audit.resource(b["socket_curve"]).read_bytes())
        frames = np.array(curve["frames"])
        time = capture["normalizedTime"]*curve["source_end_ticks"]
        rotation = Slerp(frames[:, 0], Rotation.from_quat(frames[:, 4:8]))([time]).as_matrix()[0]
        rotation = rotation@matrix(b["mesh_to_locator"])[:3, :3]
        length = capture["arms"][1]["lowerLength"] if capture["arms"] else 8.
        palm = audit.palm(b["view"], "right", length, True)[0]
        local = (p-anchor)@rotation.T+palm
        draw = matrix(capture["draws"][0]["modelView"])
        row = dict(case_index=case_index, phase=phase, clip=b["body_clip"], source_tick=time,
                   image=audit.ref(receipt.parent/_project_path(Path(capture["png"])).name),
                   mesh_grip_point_blocks=anchor.tolist(), palm_forearm_blocks=palm.tolist(),
                   blade_axis_forearm=(rotation@np.array([0, -1, 0])).tolist(),
                   tip_forearm_blocks=local[np.argmin(p[:, 1])].tolist(),
                   mesh_forearm_bounds=[local.min(0).tolist(), local.max(0).tolist()],
                   blade_axis_camera=(draw[:3, :3]@np.array([0, -1, 0])/np.linalg.norm(draw[:3, 1])).tolist(),
                   blade_face_normal_camera=(draw[:3, 0]/np.linalg.norm(draw[:3, 0])).tolist())
        if capture["arms"]:
            arm = next(a for a in capture["arms"] if not a["left"])
            upper = Rotation.from_quat(arm["upper"]).as_matrix()
            forearm = np.eye(4)
            forearm[:3, :3] = upper@Rotation.from_quat(arm["elbow"]).as_matrix()
            forearm[:3, 3] = np.array(arm["shoulder"])/16+upper@np.array([0, arm["upperLength"]/16, 0])
            forearm = matrix(arm["parentToCamera"])@forearm
            captured = np.linalg.inv(forearm)@draw
            row["actual_capture_formula_max_error"] = float(np.max(abs(captured[:3, :3]-rotation)))
            armor = np.concatenate([arm_triangles(a, parts) for a in capture["arms"]])
            source = transform(draw, blade_samples)
            projection = matrix(arm["projection"])
            width, height = Image.open(receipt.parent/_project_path(Path(capture["png"])).name).size
            def projected(points):
                homogeneous = np.c_[points, np.ones(len(points))]@projection.T
                ndc = homogeneous[:, :2]/homogeneous[:, 3:4]
                return (ndc*np.array([1, -1])+1)*[width/2, height/2]
            projected_blade = projected(source)
            tip_camera = transform(draw, p[[np.argmin(p[:, 1])]])
            row["projected_blade_pixels_bounds"] = [projected_blade.min(0).tolist(), projected_blade.max(0).tolist()]
            row["projected_tip_pixels"] = projected(tip_camera)[0].tolist()
            row["blade_sample_count"] = len(source)
            hidden = blocked(source, armor)
            row["armor_ray_blocked_samples"] = int(hidden.sum())
            row["tip_armor_ray_blocked"] = bool(blocked(tip_camera, armor)[0])
            row["unblocked_projected_blade_pixels_bounds"] = (
                [projected_blade[~hidden].min(0).tolist(), projected_blade[~hidden].max(0).tolist()] if (~hidden).any() else None)
            row["occluding_arm_segments"] = []
            for witness in capture["arms"]:
                side = "left" if witness["left"] else "right"
                posed = arm_triangles(witness, parts)
                count = len(parts[side, False])//2
                for segment, segment_geometry in [("upper", posed[:count]), ("lower", posed[count:])]:
                    row["occluding_arm_segments"].append(dict(side=side, segment=segment,
                        armor_ray_blocked_samples=int(blocked(source, segment_geometry).sum())))
            row["shoulder_outward_MC_candidate_comparison"] = []
            for delta in [.15, .20, .25]:
                shifted_source = source+np.array([delta, 0, 0])
                shifted_arms = []
                individual = {}
                for witness in capture["arms"]:
                    side = "left" if witness["left"] else "right"
                    shifted_arm = arm_triangles(witness, parts)+np.array([-delta if witness["left"] else delta, 0, 0])
                    shifted_arms.append(shifted_arm)
                    individual[side+"_blocked_blade_samples"] = int(blocked(shifted_source, shifted_arm).sum())
                row["shoulder_outward_MC_candidate_comparison"].append(dict(each_shoulder_camera_X_offset_blocks=delta,
                    policy="left-=delta;right+=delta;right-hand knife follows right shoulder; unchanged original R/scale/depth",
                    total_blocked_blade_samples=int(blocked(shifted_source, np.concatenate(shifted_arms)).sum()), **individual))
            row["blade_anchor_handle_range_candidates"] = []
            for y in ([-.06, -.04, -.02, float(anchor[1]), .01, .03] if phase == 1 else []):
                selected = np.array(section(p, tris, y)["center_blocks"])
                shifted = source+draw[:3, :3]@(anchor-selected)
                row["blade_anchor_handle_range_candidates"].append(dict(anchor=selected.tolist(),
                    axial_change_blocks=float(y-anchor[1]), armor_ray_blocked_samples=int(blocked(shifted, armor).sum()),
                    tip_forearm_blocks=((p[np.argmin(p[:, 1])]-selected)@rotation.T+palm).tolist()))
            row["MC_palm_offset_candidates"] = []
            for offset in ([[0, 0, 0], [-1/16, 0, 0], [-1.5/16, 0, 0], [0, 0, -1/16], [-1/16, 0, -1/16]] if phase == 1 else []):
                shifted = source+forearm[:3, :3]@np.array(offset)
                row["MC_palm_offset_candidates"].append(dict(offset_forearm_blocks=offset,
                    armor_ray_blocked_samples=int(blocked(shifted, armor).sum()),
                    palm_center_stays_inside_original_palm_AABB=abs(offset[0])<=2/16 and abs(offset[1])<=length/(8*16) and abs(offset[2])<=2/16))
        results.append(row)
    original = json.loads((_project_path(audit.ROOT/"art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh/props_run3/skill_meshes.json")).read_bytes())
    original = next(e for e in original if e["entity"] == "80CEC971")["parts"][0]
    result = dict(schema=1, receipt=audit.ref(receipt), mesh=audit.ref(mesh_path),
                  runtime_part_flags=[b.get("source_part_flags") for b in mesh_json["minecraft:geometry"][0]["bones"]],
                  source_export_part_keys=list(original), source_part_flags_recovered=False,
                  current_missing_flag_policy="null flags visible in both TP and FP; receipt records a draw for each",
                  blade_definition="Diagnostic original triangle centroid meshY<-.14; not native part semantics",
                  blade_triangles=len(blade_triangles), blade_texture_alpha_min=int(pixel[:, 3].min()),
                  blade_texture_alpha_max=int(pixel[:, 3].max()), blade_alpha_cutoff_samples=int((pixel[:, 3] < 26).sum()),
                  blade_texture_sample_count=len(pixel), cases=results,
                  limits=["Exact real captured matrices; ray samples are geometric diagnostics and not GPU occlusion acceptance.",
                          "TP lacks arm/projection witnesses; report direction and original extent, no fabricated screenshot projection.",
                          "No original partFlags are exported for this source part; absent flags do not explain current visibility.",
                          "No live asset, source clip/socket, mesh vertices or BB changed."])
    audit.save(out/"weighted_knife_actual_batch_review.json", result)
    print(json.dumps(result, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
