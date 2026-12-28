"""Audit live held meshes against actual MC palm geometry, and stage explicit MC adapters.

Reads only existing decoded mesh/marker/body evidence. No native extractor or
gameplay event is run, and no live asset, renderer, animation or BB is written.
Contact checks are geometric necessary conditions, never native IK proof.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import zipfile
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0, str(_project_path(ROOT / "build/weapon-tools/python")))

import numpy as np
from scipy.spatial.transform import Rotation

ASSETS = _project_path(ROOT / "src/main/resources/assets/destiny2mod")
C = np.array([[0., 1., 0.], [0., 0., -1.], [-1., 0., 0.]])


def ref(path):
    path = _project_path(Path(path))
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def save(path, data):
    _project_path(Path(path)).write_text(json.dumps(data, ensure_ascii=False, indent=2, allow_nan=False) + "\n", encoding="utf8")


def resource(name):
    namespace, path = name.split(":", 1)
    if namespace != "destiny2mod":
        raise ValueError("Unowned resource")
    return ASSETS / path


def mesh(path):
    root = json.loads(_project_path(Path(path)).read_bytes())
    geo = root["minecraft:geometry"][0]
    bones = {b["name"]: b for b in geo["bones"]}
    transforms = {}

    def transform(name):
        if name in transforms:
            return transforms[name]
        b = bones[name]
        pivot = np.array(b.get("pivot", [0., 0., 0.]), dtype=float)
        offset = pivot.copy()
        if "parent" in b:
            offset -= np.array(bones[b["parent"]].get("pivot", [0., 0., 0.]))
        offset *= [1/16, -1/16, 1/16]
        own = np.eye(4)
        own[:3, 3] = offset
        own[:3, :3] = Rotation.from_euler("xyz", b.get("rotation", [0., 0., 0.]), degrees=True).as_matrix()
        result = transform(b["parent"]) @ own if "parent" in b else own
        transforms[name] = result
        return result

    positions, triangles, groups = [], [], []
    for name, b in bones.items():
        if "poly_mesh" not in b:
            continue
        source = b["poly_mesh"]
        pivot = np.array(b.get("pivot", [0., 0., 0.]))
        p = (np.array(source["positions"]) - pivot) * [1/16, -1/16, 1/16]
        matrix = transform(name)
        p = p @ matrix[:3, :3].T + matrix[:3, 3]
        offset = sum(len(x) for x in positions)
        faces = []
        for poly in source["polys"]:
            for i in range(1, len(poly)-1):
                faces.append([poly[k][0] + offset for k in [0, i, i+1]])
        groups.append(dict(bone=name, vertices=len(p), triangles=len(faces), first_vertex=offset))
        positions.append(p)
        triangles.extend(faces)
    return np.concatenate(positions), np.array(triangles), groups


def closest_point(point, tri):
    """Exact closest point to every triangle (interior projection + 3 segments)."""
    a, b, c = tri[:, 0], tri[:, 1], tri[:, 2]
    ab, ac, ap = b-a, c-a, point-a
    d00, d01, d11 = np.sum(ab*ab, 1), np.sum(ab*ac, 1), np.sum(ac*ac, 1)
    d20, d21 = np.sum(ap*ab, 1), np.sum(ap*ac, 1)
    denominator = d00*d11-d01*d01
    safe = np.where(np.abs(denominator) > 1e-20, denominator, 1)
    v, w = (d11*d20-d01*d21)/safe, (d00*d21-d01*d20)/safe
    q = a+v[:, None]*ab+w[:, None]*ac
    valid = (v >= 0) & (w >= 0) & (v+w <= 1) & (np.abs(denominator) > 1e-20)
    distance = np.where(valid, np.sum((q-point)**2, 1), np.inf)
    best = q.copy()
    for start, end in [(a, b), (b, c), (c, a)]:
        direction = end-start
        t = np.clip(np.sum((point-start)*direction, 1) / np.maximum(np.sum(direction*direction, 1), 1e-20), 0, 1)
        p = start+t[:, None]*direction
        d = np.sum((p-point)**2, 1)
        mask = d < distance
        best[mask], distance[mask] = p[mask], d[mask]
    index = int(np.argmin(distance))
    return float(np.sqrt(distance[index])), best[index], index


def intersect_box(tri, center, half):
    """Triangle/AABB separating-axis test, including edge/box-axis axes."""
    p = tri-center
    keep = np.all(p.min(1) <= half+1e-12, 1) & np.all(p.max(1) >= -half-1e-12, 1)
    edges = [p[:, 1]-p[:, 0], p[:, 2]-p[:, 1], p[:, 0]-p[:, 2]]
    axes = [np.cross(edges[0], edges[1])]
    axes.extend(np.cross(edge, axis) for edge in edges for axis in np.eye(3))
    for axis in axes:
        projection = np.einsum("tvi,ti->tv", p, axis)
        radius = np.sum(np.abs(axis)*half, 1)
        keep &= (projection.min(1) <= radius+1e-12) & (projection.max(1) >= -radius-1e-12)
    return int(np.sum(keep))


def stats(values):
    a = np.asarray(values)
    return dict(min=float(a.min()), mean=float(a.mean()), max=float(a.max()))


def palm(view, hand, lower_length=8., armor=False, slim=False):
    side = -1 if hand == "right" else 1
    if view == "tp":
        width = 3 if slim and not armor else 4
        x = side*(.5 if width == 3 else 1)/16
        return np.array([x, 9/16, 0.]), np.array([width/32, 1/16, 2/16]), np.array([0., 12/16, 0.])
    # Independent FP armor uses source TP vertices, T(0,-4px,0),
    # then scaleY(lowerLength/8). FP skin is a newly centered 8px segment.
    x = side/16 if armor else 0.
    y = (5 if armor else 7)*lower_length/(8*16)
    width = 4 if armor or not slim else 3
    return np.array([x, y, 0.]), np.array([width/32, lower_length/(8*16), 2/16]), np.array([0., lower_length/16, 0.])


def sample_lengths(body, hand, times):
    if body.get("target_view") != "fp":
        return np.full(len(times), 8.)
    frames = np.array(body["segment_frames"][hand+"Arm"])
    return np.interp(times, frames[:, 0], frames[:, 13])


def metrics(positions, triangles, matrix, frames, view, hand, lengths, grip, armor=False, slim=False):
    surface = positions[triangles]
    center_distances, contact_counts, grip_palm, grip_outside, axis_angles = [], [], [], [], []
    patched_center, patched_contact = [], []
    worst = None
    for frame, length in zip(frames, lengths):
        time, source_p = float(frame[0]), np.array(frame[1:4])
        socket_r = Rotation.from_quat(frame[4:8]).as_matrix()
        rotation = socket_r @ matrix[:3, :3]
        center, half, wrist = palm(view, hand, length, armor, slim)
        translation = wrist + source_p + socket_r @ matrix[:3, 3]
        # Compute point/surface distance in the untouched rigid model frame.
        local_center = rotation.T @ (center-translation)
        distance, point, triangle = closest_point(local_center, surface)
        transformed = surface @ rotation.T + translation
        count = intersect_box(transformed, center, half)
        center_distances.append(distance)
        contact_counts.append(count)
        anchor = rotation @ grip + translation
        offset = anchor-center
        grip_palm.append(float(np.linalg.norm(offset)))
        grip_outside.append(float(np.linalg.norm(np.maximum(np.abs(offset)-half, 0))))
        # Only target geometry anchoring is changed. No Euler/axis correction.
        corrected_translation = center-rotation @ grip
        corrected = surface @ rotation.T + corrected_translation
        patched_center.append(closest_point(grip, surface)[0])
        patched_contact.append(intersect_box(corrected, center, half))
        axis_cosine = abs((rotation @ np.array([0., 1., 0.]))[1])
        axis_angles.append(float(np.degrees(np.arccos(np.clip(axis_cosine, 0, 1)))))
        if worst is None or distance > worst["palm_center_to_surface_blocks"]:
            worst = dict(time=time, palm_center_to_surface_blocks=distance, closest_original_triangle=triangle,
                         closest_surface_point_in_mesh=point.tolist(), palm_center_lower_frame=center.tolist(),
                         old_grip_point_lower_frame=anchor.tolist(), old_mesh_translation_lower_frame=translation.tolist())
    return dict(palm_center_to_surface_blocks=stats(center_distances), original_grip_to_palm_blocks=stats(grip_palm),
                original_grip_to_palm_box_blocks=stats(grip_outside), surface_intersects_palm_frames=int(np.count_nonzero(contact_counts)),
                total_frames=len(frames), surface_intersect_triangle_count=stats(contact_counts), worst_separation=worst,
                corrected_palm_center_to_surface_blocks=stats(patched_center),
                corrected_surface_intersects_palm_frames=int(np.count_nonzero(patched_contact)),
                corrected_surface_intersect_triangle_count=stats(patched_contact),
                model_Y_axis_acute_angle_to_forearm_Y_degrees=stats(axis_angles),
                limits="Palm-box intersection is necessary geometric contact only; it cannot prove correct finger closure, chosen handle, native wrist IK, or original live visibility.")


def hammer_grip(positions, triangles, out):
    # This exact shaft has 32 long side triangles and two circular rings. The
    # primitive is identified from original surface topology, not another skill.
    selected = np.flatnonzero(np.ptp(positions[triangles], axis=1)[:, 1] > .2)
    vertices = np.unique(triangles[selected])
    p = positions[vertices]
    rings = np.unique(p[:, 1])
    if len(selected) != 32 or len(vertices) != 36 or len(rings) != 2:
        raise ValueError("Throwing Hammer original uninterrupted shaft changed")
    center = np.array([float((p[:, 0].min()+p[:, 0].max())/2), float(rings.mean()), float((p[:, 2].min()+p[:, 2].max())/2)])
    radial = np.linalg.norm((p-center)[:, [0, 2]], axis=1)
    # Native packed export quantization perturbs the nominal cylinder by about
    # 4e-6 blocks; it is retained, not projected onto an ideal circle.
    if np.ptp(radial) > 1e-5:
        raise ValueError("Expected cylindrical shaft rings differ")
    record = dict(provenance="MC_handle_center_from_same_skill_original_vertices_not_native_grip",
                  source_mesh=ref(ASSETS/"skill_meshes/throwing_hammer_shared_default.json"),
                  selected_runtime_triangle_ordinals=selected.tolist(), selected_runtime_vertex_indices=vertices.tolist(),
                  selected_original_runtime_positions=p.tolist(), shaft_ring_Y_blocks=rings.tolist(),
                  shaft_axis_runtime_mesh=[0, 1, 0], shaft_radius_blocks=stats(radial),
                  shaft_center_blocks=center.tolist(), selected_segment_length_blocks=float(np.ptp(rings)),
                  grip_rule="Midpoint of the two original uninterrupted cylindrical shaft endpoint rings; preserve source socket/mesh rotations, no mirroring or geometry editing.",
                  native_grip_recovered=False, native_prop_visibility_recovered=False,
                  limits=["MC block palm has no articulated fingers.", "Original projectile mesh has no grip marker; selected midpoint is explicit MC adaptation, not original Guardian grip.", "Unported transparent/material layers remain omitted as in original converted mesh."])
    save(out/"throwing_hammer_same_mesh_shaft_evidence.json", record)
    return center, record


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--out", type=Path, required=True)
    ap.add_argument("--preview", action="store_true")
    args = ap.parse_args()
    out = args.out.resolve()
    if out == _project_path(ROOT/"src") or _project_path(ROOT/"src") in out.parents:
        raise ValueError("Audit must not write live src")
    out.mkdir(parents=True, exist_ok=True)
    registry_path, rest_path = ASSETS/"guardian_skill_meshes.json", ASSETS/"guardian_skill_mesh_adapters.json"
    rows = json.loads(registry_path.read_bytes())["bindings"]
    rests = json.loads(rest_path.read_bytes())["bindings"]
    if len(rows) != 31 or len(rests) != 1:
        raise ValueError("Expected 31 held registrations + 1 sustained adaptation")
    cached = {}
    def load_mesh(binding):
        path = resource(binding["mesh"])
        if path not in cached:
            cached[path] = mesh(path)
        if ref(path)["sha256"] != binding["mesh_sha256"]:
            raise ValueError("Live pinned mesh mismatch")
        return cached[path]
    hammer_pos, hammer_tri, _ = load_mesh(next(b for b in rows if "throwing_hammer" in b["mesh"]))
    hammer_center, hammer_record = hammer_grip(hammer_pos, hammer_tri, out)
    audit, adapters = [], []
    for index, binding in enumerate(rows+rests):
        sustained = index == 31
        record_path = _project_path(Path(binding["source_evidence"]["mesh"]["path"]))
        source = json.loads(record_path.read_bytes())
        if ref(record_path)["sha256"] != binding["source_evidence"]["mesh"]["sha256"]:
            raise ValueError("Mesh evidence fingerprint mismatch")
        view, hand = binding["view"], binding["hand"]
        matrix = np.array(binding["mesh_to_locator"]).reshape(4, 4, order="F")
        positions, triangles, groups = load_mesh(binding)
        source_grip = source.get("grip")
        grip = C @ np.array(source_grip["xyzw_xyz_scale"][4:7]) if source_grip else np.zeros(3)
        grip_kind = "native_original_grip" if source_grip else "unresolved_source_root_is_not_confirmed_grip"
        if "throwing_hammer" in binding["mesh"]:
            grip, grip_kind = hammer_center, hammer_record["provenance"]
        closure = None
        if source_grip:
            original_rotation = C @ Rotation.from_quat(source_grip["xyzw_xyz_scale"][:4]).as_matrix() @ C.T
            closure = dict(position_blocks=(matrix[:3, :3] @ grip+matrix[:3, 3]).tolist(),
                           position_error_blocks=float(np.linalg.norm(matrix[:3, :3] @ grip+matrix[:3, 3])),
                           rotation_max_abs_error=float(np.max(np.abs(matrix[:3, :3] @ original_rotation-np.eye(3)))))
            if closure["position_error_blocks"] > 1e-7 or closure["rotation_max_abs_error"] > 1e-7:
                raise ValueError("Original inverse-grip closure changed")
        if sustained:
            socket_path = resource(binding["static_socket"])
            sock = json.loads(socket_path.read_bytes())
            frames = np.array([[0.]+sock["position"]+sock["rotation_xyzw"]])
            body, inventory, clip = {}, 3769507633, "sustained_arc_staff_rig_rest"
        else:
            socket_path = resource(binding["socket_curve"])
            sock = json.loads(socket_path.read_bytes())
            frames = np.array(sock["frames"])
            clip = binding["body_clip"]
            body = json.loads((ASSETS/"guardian_animations"/(clip+".json")).read_bytes())
            if view == "tp":
                inventory = int(body["inventory_hash"])
            else:
                prop = json.loads(_project_path(Path(binding["source_evidence"]["item_prop"]["path"])).read_bytes())
                inventory = int(prop["inventory_hash"])
        if ref(socket_path)["sha256"] != binding["socket_sha256"]:
            raise ValueError("Socket pin mismatch")
        lengths = sample_lengths(body, hand, frames[:, 0])
        cases = {"armor": metrics(positions, triangles, matrix, frames, view, hand, lengths, grip, armor=True),
                 "classic_skin": metrics(positions, triangles, matrix, frames, view, hand, lengths, grip),
                 "slim_skin": metrics(positions, triangles, matrix, frames, view, hand, lengths, grip, slim=True)}
        key = dict(view=view, body_clip=clip, inventory_hash=inventory, hand=hand)
        row = dict(index=index, sustained=sustained, key=key, mesh=binding["mesh"], mesh_evidence=ref(record_path),
                   socket=ref(socket_path), source_entity=source["entity"], source_model=source["model"],
                   source_model_parent=source["model_parent"], source_frame_kind=source["source_frame_kind"],
                   source_mesh_grip_present=bool(source_grip), grip_basis=grip_kind, grip_mesh_blocks=grip.tolist(),
                   grip_after_mesh_to_locator_blocks=(matrix[:3, :3] @ grip+matrix[:3, 3]).tolist(),
                   original_inverse_grip_closure=closure, mesh_matrix_determinant=float(np.linalg.det(matrix[:3, :3])),
                   mesh_matrix_orthonormal_max_error=float(np.max(np.abs(matrix[:3, :3].T@matrix[:3, :3]-np.eye(3)))),
                   source_socket_position_blocks=dict(x=stats(frames[:, 1]), y=stats(frames[:, 2]), z=stats(frames[:, 3]), length=stats(np.linalg.norm(frames[:, 1:4], axis=1))),
                   mesh_bounds_blocks=[positions.min(0).tolist(), positions.max(0).tolist()], mesh_groups=groups,
                   arm_lower_length_pixels=stats(lengths), cases=cases,
                   known_gaps=["Native exact hand locator selection/visibility dispatch is unresolved.",
                               "Target wrist/hand has no independently rendered wrist roll or articulated fingers.",
                               "Geometric contact alone does not prove semantic handle correctness or full source fidelity."])
        if not source_grip and "throwing_hammer" not in binding["mesh"]:
            row["known_gaps"].append("No admitted native grip and no independently fitted same-mesh MC grip; model root contact cannot be called verified holding.")
        audit.append(row)
        adapters.append(dict(key=key, sustained=sustained, enabled=bool(source_grip) or "throwing_hammer" in binding["mesh"],
                             target_policy="MC_actual_palm_center_v1", grip_basis=grip_kind, mesh_grip_basis="runtime_parsed_mesh",
                             mesh_grip_point_blocks=grip.tolist(), mesh_grip_after_mesh_to_locator_blocks=row["grip_after_mesh_to_locator_blocks"],
                             mesh=binding["mesh"], mesh_sha256=binding["mesh_sha256"], socket_sha256=binding["socket_sha256"],
                             body_sha256=binding.get("body_sha256"), native_grip_recovered=bool(source_grip), native_grip_adaptation_verified=False,
                             native_IK_recovered=False, native_visibility_recovered=False,
                             original_socket_translation_consumed=False, socket_rotation_unchanged=True, original_mesh_matrix_unchanged=True,
                             confidence="original inverse-grip closure plus explicit MC palm proportion adaptation" if source_grip else
                             "explicit same-mesh geometric MC shaft midpoint adaptation" if "throwing_hammer" in binding["mesh"] else "unresolved_root_not_grip",
                             geometry_evidence="throwing_hammer_same_mesh_shaft_evidence.json" if "throwing_hammer" in binding["mesh"] else None))
        print(index, clip, "grip", grip_kind, "contact", cases["armor"]["surface_intersects_palm_frames"], "/", len(frames), flush=True)
    save(out/"held_grip_audit.json", dict(schema=1, registry=ref(registry_path), sustained_registry=ref(rest_path), rows=audit))
    contract = dict(schema=1, policy="MC_actual_palm_center_v1", source_version="245048.26.10.05.2202.v500_live.main",
                    source_registry=ref(registry_path), source_sustained_registry=ref(rest_path),
                    matrix_formula="T(palmLowerFrame) * R(sourceSocket) * T(-meshToLocator(meshGripPoint)) * meshToLocator",
                    previous_formula="T(wristLowerFrame) * T(sourceSocketPosition) * R(sourceSocket) * meshToLocator",
                    palm_formula=dict(tp_classic_or_armor_pixels=dict(right=[-1,9,0], left=[1,9,0]),
                                      tp_slim_skin_pixels=dict(right=[-.5,9,0], left=[.5,9,0]),
                                      fp_skin_elbow_frame="[0, 7*lowerLength/(8*16), 0] blocks",
                                      fp_armor_elbow_frame="[handSide/16, 5*lowerLength/(8*16), 0] blocks; handSide right=-1 left=+1"),
                    render_instruction="TP: keep existing body/shoulder rotations and elbow bend at4px, but replace T(0,.75,0)+socket position by T(palm). FP: attach from elbow frame after upper segment rotation, before old T(0,lowerLength/16,0). Preserve source socket rotation and full original meshToLocator.",
                    boundaries=["This corrects MC proportion/mesh origin, not native hand IK or live prop dispatch.",
                                "Disabled no-grip entries need per-mesh fitting; do not claim model root is a handle.",
                                "Independent FP camera parent belongs to a separate renderer adaptation and is not corrected by palm anchoring.",
                                "No source mesh vertex, original body clip, source socket curve or editable user BB was modified."],
                    bindings=[a for a in adapters if a["enabled"] and not a["sustained"]],
                    excluded_bindings=[a for a in adapters if not a["enabled"]],
                    sustained_audit_only=[a for a in adapters if a["sustained"]])
    save(out/"guardian_skill_grip_adapters.candidate.json", contract)
    source_evidence(out)
    make_report(out, audit)
    if args.preview:
        preview(out, audit, cached)


def source_evidence(out):
    source_zip = _project_path(Path("C:/Users/Administrator/.gradle/caches/neoformruntime/intermediate_results/sourcesWithNeoForge_e6746e037ecd738919aed92ab21382ded5c4a784_output.zip"))
    files = [_project_path(ROOT/"src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSkillMeshRenderer.java"),
             _project_path(ROOT/"src/main/java/com/atlanticpho/destiny2mod/client/render/armor/NativeGuardianFirstPersonRenderer.java"),
             _project_path(ROOT/"src/main/java/com/atlanticpho/destiny2mod/client/render/armor/GuardianSocketLayer.java")]
    armor = []
    for path in sorted((ASSETS/"armor_models").glob("*/*/gauntlets.json")):
        j = json.loads(path.read_bytes())
        bounds = {}
        for hand in ["right_arm", "left_arm"]:
            p = np.concatenate([np.array(b["vertices"]).reshape(-1,8)[:,:3] for b in j["batches"] if b["bone"] == hand and b["segment"] == "lower"])
            bounds[hand] = [p.min(0).tolist(), p.max(0).tolist()]
        armor.append(dict(source=ref(path), lower_bounds_blocks=bounds))
    z = zipfile.ZipFile(source_zip)
    vanilla = []
    for name in ["net/minecraft/client/model/HumanoidModel.java", "net/minecraft/client/model/PlayerModel.java"]:
        data = z.read(name)
        text = data.decode()
        excerpts = []
        lines = text.splitlines()
        for i, line in enumerate(lines):
            if '"right_arm"' in line or '"left_arm"' in line:
                if "this." not in line:
                    excerpts.append(dict(line=i+1, text="\n".join(lines[max(0,i-1):i+4])))
        vanilla.append(dict(zip_member=name, member_sha256=hashlib.sha256(data).hexdigest(), excerpts=excerpts))
    save(out/"actual_MC_hand_geometry_evidence.json", dict(runtime_source=[ref(f) for f in files], vanilla_source_zip=ref(source_zip), vanilla=vanilla,
         armor=armor, palm_selection="Distal original 2px palm block, centered between y8..10px TP; FP bare skin distal2 of8, FP armor uses existing TP geometry with renderer -.25 and lowerLength/8 scaleY.",
         limits="TP PlayerAnimator Bendy skin is a continuous deformation while props/armor use exact rigid lower hinge; compare posed in game before claiming vertex equivalent native hand."))


def make_report(out, audit):
    lines = ["# Held grip geometry audit — 31 bindings + 1 sustained adapter", "",
             "Current source and geometry only; no Gradle, gameplay test, production render or user BB edits were performed.", "",
             "Root causes: source wrist at12px was treated as MC hand end, but vanilla/armor hands end at10px and palm center is9px; source native wrist-to-contact translation further offsets the native inverse-grip beyond the MC palm. Throwing Hammer additionally has no grip marker: its projectile root is at the head, not the fitted shaft midpoint.", "",
             "Preserve original socket and mesh rotations. New formula: `T(MC palm) R(socket) T(-meshToLocator(gripPoint)) meshToLocator`. Original curves remain untouched. Original-grip entries pass independent position/rotation inverse closure; no-grip entries need separate geometric MC anchors.", "",
             "| Index | View | Clip | Mesh | Native grip | Old palm intersection frames (armor) | Corrected intersection | Max old grip/palm distance blocks |", "|---:|---|---|---|---|---:|---:|---:|"]
    for row in audit:
        m = row["cases"]["armor"]
        lines.append(f"| {row['index']} | {row['key']['view']} | {row['key']['body_clip']} | {row['mesh'].split('/')[-1]} | {row['source_mesh_grip_present']} | {m['surface_intersects_palm_frames']}/{m['total_frames']} | {m['corrected_surface_intersects_palm_frames']}/{m['total_frames']} | {m['original_grip_to_palm_blocks']['max']:.6f} |")
    lines += ["", "Intersection checks include all original triangles and all source socket keys against actual distal palm box geometry, including classic/slim skin and equipped armor cases in JSON. A triangle touching the palm is only a necessary contact condition: a head/blade/broad shield touching the block does not prove handle selection or finger closure.", "", "Disabled candidate entries: original Sentinel Shield, Shield Throw, Daybreak have no admitted original grip and no same-mesh shaft/palm fit in this pass. Common palm mapping alone does not resolve those per-mesh origin/forearm mount semantics. Native hand IK, prop visibility, full material layers and actual in-game grip remain explicitly unverified.", "", "All enabled adapters are MC adaptations. Source version remains245048; exact original geometry and source hashes are recorded separately. No original action is claimed newly decoded or game verified."]
    (out/"README.md").write_text("\n".join(lines)+"\n", encoding="utf8")


def preview(out, audit, cached):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from mpl_toolkits.mplot3d.art3d import Poly3DCollection
    row = next(r for r in audit if r["index"] == 29)
    b = json.loads((ASSETS/"guardian_skill_meshes.json").read_bytes())["bindings"][29]
    positions, triangles, _ = cached[resource(b["mesh"])]
    matrix = np.array(b["mesh_to_locator"]).reshape(4,4,order="F")
    frames = np.array(json.loads(resource(b["socket_curve"]).read_bytes())["frames"])
    grip = np.array(row["grip_mesh_blocks"])
    fig = plt.figure(figsize=(13,9))
    for number, time in enumerate([0,3,6]):
        frame = frames[np.argmin(abs(frames[:,0]-time))]
        rot = Rotation.from_quat(frame[4:8]).as_matrix() @ matrix[:3,:3]
        palm_c, half, wrist = palm("tp","right",armor=True)
        for corrected in [False,True]:
            ax = fig.add_subplot(2,3,number+1+(3 if corrected else 0),projection="3d")
            trans = palm_c-rot@grip if corrected else wrist+frame[1:4]
            p = positions@rot.T+trans
            ax.add_collection3d(Poly3DCollection(p[triangles],facecolor="#e3ad42",edgecolor="none",alpha=.8))
            lo,hi=palm_c-half,palm_c+half
            corners=np.array([[x,y,z] for x in [lo[0],hi[0]] for y in [lo[1],hi[1]] for z in [lo[2],hi[2]]])
            faces=[[0,1,3,2],[4,5,7,6],[0,1,5,4],[2,3,7,6],[0,2,6,4],[1,3,7,5]]
            ax.add_collection3d(Poly3DCollection(corners[faces],facecolor="#4cbad6",edgecolor="#16869e",alpha=.25))
            anchor=rot@grip+trans
            ax.scatter(*anchor,c="red",s=20);ax.scatter(*palm_c,c="blue",s=20)
            all_p=np.concatenate([p,corners]);center=(all_p.min(0)+all_p.max(0))/2;radius=max(np.ptp(all_p,axis=0))/2+.02
            for setlim,c in zip([ax.set_xlim,ax.set_ylim,ax.set_zlim],center):setlim(c-radius,c+radius)
            ax.set_box_aspect([1,1,1]);ax.view_init(elev=15,azim=-60)
            ax.set_xlabel("lower X blocks");ax.set_ylabel("lower Y blocks");ax.set_zlabel("lower Z blocks")
            ax.set_title(("MC palm + same-mesh shaft" if corrected else "Old 12px wrist + native contact")+f" | t={frame[0]:g}")
    fig.suptitle("Throwing Hammer geometric audit only — red=shaft center, blue=MC palm; not a game render")
    fig.tight_layout();fig.savefig(out/"throwing_hammer_palm_before_after.png",dpi=160);plt.close(fig)


if __name__ == "__main__":
    main()
