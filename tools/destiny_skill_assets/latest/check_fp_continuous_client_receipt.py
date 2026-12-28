"""Review the real19-case continuous-forearm supplemental client receipt.

No client launch, substitute receipt, camera acceptance or gameplay acceptance.
Checks semantic schema2 wrists, two visible parts, exact case/phase coverage and
actual prop draw matrices. All source files and screenshots are fingerprinted.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter, defaultdict
import json
import math
from pathlib import Path
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT / "build/weapon-tools/python")), str(_project_path(Path(__file__)).parent)]
import numpy as np
from scipy.spatial.transform import Rotation, Slerp
from PIL import Image, ImageDraw, ImageFont
from check_skill_grip_camera_receipt import (read, fingerprint, screenshot_path,
    matrix, expected_bindings, resource, quaternion_error)
from measure_native_fp_camera import cuboid, triangles, near_crossings

ASSETS = _project_path(ROOT / "src/main/resources/assets/destiny2mod")
HARNESS = _project_path(ROOT / ("art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012/"
    "client_stage_continuous_run1/java/com/atlanticpho/destiny2mod/gametest/grip/GuardianGripCameraSmoke.java"))
CAMERA_ACTIONS = (58, 49, 60, 64, 65, 26, 70, 72, 42, 40, 25)
GEOMETRY_POLICY = "MC_continuous_upper4_lower6_v1"
EPS = 1e-6


def source_pose(data, left, tick):
    if data.get("native_fp_schema") != 2 or data.get("target_geometry", {}).get("policy") != "MC_centered_4_4_2_v1":
        raise ValueError("This review requires schema2 semantic Hand, independent of continuous display geometry")
    rows = np.asarray(data["segment_frames"]["leftArm" if left else "rightArm"], dtype=float)
    if rows.ndim != 2 or rows.shape[1] != 18 or not np.isfinite(rows).all() or not np.all(np.diff(rows[:, 0]) > 0):
        raise ValueError("Expected strictly ordered finite 18-column FP frames")
    if tick < -.001 or tick > rows[-1, 0]+.001:
        raise ValueError("Actual arm witness is outside source clip")
    tick = float(np.clip(tick, rows[0, 0], rows[-1, 0]))
    position = np.array([np.interp(tick, rows[:, 0], rows[:, i]) for i in (1, 2, 3)])
    rotations = [Slerp(rows[:, 0], Rotation.from_quat(rows[:, first:first+4]))([tick])[0]
                 for first in (4, 8, 14)]
    lengths = np.array([np.interp(tick, rows[:, 0], rows[:, i]) for i in (12, 13)])
    return position, *rotations, lengths


def arm_frames(arm):
    upper = Rotation.from_quat(arm["upper"])
    lower = upper * Rotation.from_quat(arm["elbow"])
    hand = lower * Rotation.from_quat(arm["wrist"])
    shoulder = np.asarray(arm["shoulder"])/16
    elbow = shoulder + upper.apply([0, arm["upperLength"]/16, 0])
    wrist = elbow + lower.apply([0, arm["lowerLength"]/16, 0])
    # The visible glove follows lower R, while source Hand R remains a semantic
    # prop frame. Do not rotate the palm position about the wrist again.
    palm = elbow + lower.apply([0, 1.25*arm["lowerLength"]/16, 0])
    return ((shoulder, upper), (elbow, lower)), palm


def transform(points, value):
    return np.asarray(points) @ value[:3, :3].T + value[:3, 3]


def frame(origin, rotation):
    result = np.eye(4)
    result[:3, :3] = rotation.as_matrix()
    result[:3, 3] = origin
    return result


def translate(position):
    result = np.eye(4)
    result[:3, 3] = position
    return result


def clip_polygon(points, plane, below):
    # Same surface clipping as NativeGuardianFPGeometry. Source-owned palm
    # components are removed from this generic clipping path before here.
    output = []
    a = points[-1]
    inside = lambda p: p[1] <= plane+EPS if below else p[1] >= plane-EPS
    a_inside = inside(a)
    for b in points:
        b_inside = inside(b)
        if a_inside != b_inside:
            t = float(np.clip((plane-a[1])/(b[1]-a[1]), 0, 1))
            point = a+(b-a)*t
            point[1] = plane
            output.append(point)
        if b_inside:
            output.append(b.copy())
        a, a_inside = b, b_inside
    for i in range(len(output)-1, 0, -1):
        if np.max(abs(output[i]-output[i-1])) < EPS:
            output.pop(i)
    if len(output) > 1 and np.max(abs(output[0]-output[-1])) < EPS:
        output.pop()
    return output


def quad_vertices(polygon):
    if len(polygon) < 3:
        return []
    if len(polygon) == 4:
        return polygon
    return [p for i in range(1, len(polygon)-1)
            for p in (polygon[0], polygon[i], polygon[i+1], polygon[i+1])]


def palm_face(points, center_x):
    lo = np.array([center_x-2.04/16, 7.94/16, -2.04/16])
    hi = np.array([center_x+2.04/16, 10/16, 2.04/16])
    corners = set()
    for p in points:
        corner = 0
        for axis in range(3):
            if abs(p[axis]-lo[axis]) <= EPS:
                continue
            if abs(p[axis]-hi[axis]) <= EPS:
                corner |= 1 << axis
            else:
                return -1
        if corner in corners:
            return -1
        corners.add(corner)
    for axis in range(3):
        for side in range(2):
            if corners == {i for i in range(8) if ((i >> axis) & 1) == side}:
                return axis*2+side
    return -1


def armor_geometry(data, left):
    bone = "left_arm" if left else "right_arm"
    center_x = (1 if left else -1)/16
    origins = np.array([[center_x, 0, 0], [center_x, 4/16, 0]])
    upper = []; lower = []
    for batch in data["batches"]:
        if batch["bone"] != bone or batch["segment"] not in ("upper", "lower"):
            continue
        values = np.array(batch["vertices"], dtype=float).reshape(-1, 4, 8)[:, :, :3]
        (upper if batch["segment"] == "upper" else lower).extend(values)
    owned = Counter(palm_face(q, center_x) for q in lower)
    source_owned = data["texture"].startswith(("destiny2mod:textures/armor/brave_titan/",
                                             "destiny2mod:textures/armor/techsec/"))
    whole_palm = source_owned and all(owned[i] == 1 for i in range(6))
    # The mount helper still measures the old forearm-only part. Derive that
    # X extent separately; visible geometry uses every original lower face.
    mount_forearm = []; owned_count = 0
    for quad in lower:
        if whole_palm and palm_face(quad, center_x) >= 0:
            owned_count += 1
        else:
            mount_forearm.extend(quad_vertices(clip_polygon(quad, 8/16, True)))
    parts = [np.asarray(upper).reshape(-1, 3), np.asarray(lower).reshape(-1, 3)]
    if not all(len(part) for part in parts):
        raise ValueError("Incomplete canonical upper/continuousForearm geometry")
    if not mount_forearm:
        raise ValueError("Missing separately measured forearm mount support")
    return [part-origin for part, origin in zip(parts, origins)], dict(
        original_upper_quads=len(upper), original_lower_quads=len(lower),
        original_owned_hand_quads=owned_count, canonical_part_quads=[len(p)//4 for p in parts],
        source_origins_blocks=origins.tolist(), original_lower_faces_preserved_once=True,
        forearm_mount_outer_x_blocks=float(np.asarray(mount_forearm)[:, 0].max()-center_x),
        geometry_policy=GEOMETRY_POLICY, independent_wrist_geometry=False)


def rendered_geometry(arm, armor_by_texture):
    name = arm["geometry"]
    frames, palm = arm_frames(arm)
    parent = matrix(arm["parentToCamera"])
    variants = []
    if name.lower().startswith("skin_"):
        width = (3 if "slim" in name.lower() else 4)/16
        for sleeve in (False, True):
            expansion = .25/16 if sleeve else 0
            vertices = [cuboid([-width/2-expansion, -expansion, -2/16-expansion],
                              [width/2+expansion, height/16+expansion, 2/16+expansion]) for height in (4, 8)]
            # Actual continuous lower texture retains8 rows, mapped to6px.
            vertices[1][:, 1] *= 6/8
            variants.append((name+("_sleeve_if_enabled" if sleeve else "_base"), vertices,
                             dict(policy=GEOMETRY_POLICY, independent_wrist_geometry=False,
                                  skin_sleeve_visibility_witnessed=False)))
    else:
        path, data = armor_by_texture[name]
        vertices, diagnostics = armor_geometry(data, arm["left"])
        variants.append((name, vertices, dict(asset=fingerprint(path), **diagnostics)))
    results = []
    for label, vertices, diagnostics in variants:
        parts = []
        for index, (points, (origin, rotation)) in enumerate(zip(vertices, frames)):
            local = points.copy()
            local[:, 1] *= arm["upperLength" if index == 0 else "lowerLength"]/4
            camera = transform(rotation.apply(local)+origin, parent)
            parts.append(triangles(camera))
        results.append((label, parts, diagnostics))
    return results, transform(palm, parent)


def case_key(item):
    return item["view"], item["clip"], int(item["hash"]), int(item["fov"]), item["category"]


def binding_key(row):
    key = row["key"]
    return key["view"], key["body_clip"], int(key["inventory_hash"]), key["hand"]


def socket_rotation(data, tick):
    rows = np.asarray(data["frames"], dtype=float)
    if rows.ndim != 2 or rows.shape[1] != 8 or not np.isfinite(rows).all():
        raise ValueError("Expected pinned finite8-column socket frames")
    tick = float(np.clip(tick, rows[0, 0], rows[-1, 0]))
    return Slerp(rows[:, 0], Rotation.from_quat(rows[:, 4:8]))([tick])[0]


def projected_part_evidence(tris, projection, near):
    # Frustum geometry is a potential-visibility finding. It does not observe
    # depth buffering, pixel coverage, material culling or mutual occlusion.
    points = tris.reshape(-1, 3)
    clip = np.column_stack((points, np.ones(len(points)))) @ projection.T
    forward = (clip[:, 3] > 1e-8) & (points[:, 2] <= -near)
    ndc = clip[forward, :3]/clip[forward, 3:4]
    candidate = np.all(np.abs(ndc[:, :2]) <= 1, axis=1) & (np.abs(ndc[:, 2]) <= 1)
    return dict(vertices=len(points), vertices_beyond_near=int(forward.sum()),
        vertices_in_frustum=int(candidate.sum()),
        projected_ndc_min=ndc.min(axis=0).tolist() if len(ndc) else None,
        projected_ndc_max=ndc.max(axis=0).tolist() if len(ndc) else None,
        actual_pixel_visibility_verified=False, actual_mutual_arm_occlusion_verified=False)


def contact_sheets(captures, output):
    font_path = _project_path(Path("C:/Windows/Fonts/consola.ttf"))
    font = ImageFont.truetype(str(font_path), 14) if font_path.exists() else ImageFont.load_default()
    sheets = []
    # One row per case, early/mid/late columns. Never mix armor and skin cases.
    for first in range(0, len(captures), 9):
        batch = captures[first:first+9]
        image = Image.new("RGB", (1440, math.ceil(len(batch)/3)*364), "#161a22")
        draw = ImageDraw.Draw(image)
        for i, capture in enumerate(batch):
            x, y = i % 3*480, i//3*364
            with Image.open(capture["resolved_png"]) as original:
                original = original.convert("RGB")
                original.thumbnail((480, 270), Image.Resampling.LANCZOS)
                image.paste(original, (x+(480-original.width)//2, y+(270-original.height)//2))
            item = capture["item"]
            clip = item["clip"].replace("fp/native_245048_fp_", "FP ").replace("native_245048_", "")
            fov = capture.get("actual_hand_fov")
            label = (f"case {capture['caseIndex']:02} | {item['category']} | phase {capture['phase']}\n"
                     f"{clip}\nframe {capture['frame']} | t={capture['normalizedTime']:.3f} | cast {capture['cast']}\n"
                     f"hand FOV {fov:.2f}" if fov is not None else
                     f"case {capture['caseIndex']:02} | {item['category']} | phase {capture['phase']}\n{clip}\nframe {capture['frame']}")
            draw.multiline_text((x+7, y+274), label, fill="#e8edf5", font=font, spacing=2)
        target = output/f"actual-supplemental-{first//9+1:02}.jpg"
        image.save(target, quality=92, subsampling=0)
        sheets.append(fingerprint(target))
    return sheets


def check(args):
    receipt = read(args.receipt)
    freeze = read(args.freeze_manifest)
    registry = read(args.registry)
    all_bindings = expected_bindings(registry)
    profiles = read(args.profiles)
    by_action = {int(p["action"]):p for p in profiles["profiles"]}
    adapters = {binding_key(row):row for row in read(args.grips)["bindings"]}
    mounts = {binding_key(row):row for row in read(args.shields)["bindings"]}
    camera = read(args.camera_config)
    armor_by_texture = {read(path)["texture"]:(path, read(path))
                        for path in sorted((ASSETS/"armor_models").glob("*/*/gauntlets.json"))}
    cases = receipt.get("cases", [])
    captures = receipt.get("captures", [])
    errors = []; warnings = []; image_rows = []; arm_rows = []; grip_rows = []
    phases = defaultdict(set); coverage = defaultdict(list); seen = set(); fp_data = {}
    require = lambda condition, reason: None if condition else errors.append(reason)
    require(freeze.get("schema") == 1 and freeze.get("root_freeze_authorization"), "Missing explicit root freeze authorization")
    for entry in freeze.get("files", []):
        path = _project_path(Path(entry["path"]))
        require(path.is_file() and fingerprint(path)["sha256"] == entry["sha256"], "Frozen source changed: "+str(path))
    require(receipt.get("freeze_manifest_sha256") == fingerprint(args.freeze_manifest)["sha256"], "Actual run freeze differs from checker freeze")
    fp_bindings = {key:row for key, row in all_bindings.items() if key[0] == "fp"}
    required_bindings = fp_bindings
    expected = {(key[0], key[1], key[2], 70 if key[0] == "fp" else 50,
                 "melee" if key[0] == "fp" else "super") for key in required_bindings}
    expected |= {(key[0], key[1], key[2], 70, "fp_skin") for key in fp_bindings}
    camera_cases = [case for case in cases if case.get("category") == "camera_only"]
    for action in CAMERA_ACTIONS:
        profile = by_action[action]
        matching = [case for case in camera_cases if case.get("action") == action]
        require(len(matching) == 1, f"Expected one supplemental camera-only action{action}")
        for case in matching:
            require(case["clip"] == profile["clip"] and case["view"] == "fp" and case["fov"] == 70,
                    f"Camera-only action{action} differs from admitted source profile")
            expected.add(case_key(case))
    actual = [case_key(case) for case in cases]
    require(len(cases) == receipt.get("case_count") == 19, "Expected19 actual continuous FP supplemental cases")
    require(len(set(actual)) == len(actual), "Duplicate view/clip/hash/FOV/category case")
    require(set(actual) == expected, "Supplemental cases differ: "+str(dict(missing=sorted(expected-set(actual)), extra=sorted(set(actual)-expected))))
    require(len(fp_bindings) == 4 and all(c["view"] == "fp" for c in cases), "Expected4 FP props and only FP cases in this batch")
    require(receipt.get("binding_count") == len(all_bindings) == 31, "Current registry count differs from31")
    require(receipt.get("adapted_binding_count") == len(adapters) == 27, "Current palm-adapter count differs from27")
    require(receipt.get("execution_completed") is True, "Actual batch did not complete")
    require(receipt.get("geometry_policy") == GEOMETRY_POLICY and receipt.get("visible_arm_parts") == 2,
            "Actual receipt is not from the continuous2-part stage")
    require(receipt.get("semantic_source_hand_preserved") is True, "Source Hand semantic rotation was removed")
    require(receipt.get("visual_review_required") is True and receipt.get("full_skill_acceptance") is False,
            "Actual preview receipt lost its explicit acceptance boundary")
    require(not receipt.get("gaps"), "Actual client gaps: "+str(receipt.get("gaps")))
    require(len(mounts) == 4, "Current shield mount count differs from4")
    require(len({case["clip"] for case in cases if case["view"] == "fp"}) == 14, "Expected14 unique FP source clips")
    for key, row in required_bindings.items():
        for path, field in ((ASSETS/"guardian_animations"/(row["body_clip"]+".json"), "body_sha256"),
                            (resource(row["mesh"]), "mesh_sha256"), (resource(row["texture"]), "texture_sha256"),
                            (resource(row["socket_curve"]), "socket_sha256")):
            require(path.is_file() and fingerprint(path)["sha256"] == row[field], f"Pinned source mismatch {key} {field}")
    for capture in captures:
        index = capture.get("caseIndex"); phase = capture.get("phase"); label = f"case{index}/phase{phase}"
        if not isinstance(index, int) or not 0 <= index < len(cases):
            errors.append(label+" invalid case index"); continue
        item = cases[index]
        require(capture.get("item") == item, label+" embedded case differs")
        require((index, phase) not in seen, label+" duplicate actual phase")
        seen.add((index, phase)); phases[index].add(phase)
        require(phase in (0, 1, 2), label+" unknown phase")
        require(capture.get("action") == item["action"] and capture.get("cast", 0) > 0, label+" wrong action/cast")
        t = float(capture.get("normalizedTime", -1))
        require(math.isfinite(t) and ((phase == 0 and .06 <= t < .28) or (phase == 1 and .28 <= t < .65) or (phase == 2 and .65 <= t < 1.05)),
                label+" phase does not match actual production clock")
        try:
            path = screenshot_path(capture["png"], args.receipt)
            with Image.open(path) as image:
                image.verify()
            with Image.open(path) as image:
                dimensions = list(image.size)
            require(dimensions[0] >= 640 and dimensions[1] >= 360, label+" tiny screenshot")
            pinned = fingerprint(path)
            claimed = capture.get("png_sha256", capture.get("sha256"))
            require(claimed is None or claimed == pinned["sha256"], label+" screenshot hash mismatch")
            pinned.update(case_index=index, phase=phase, dimensions=dimensions)
            image_rows.append(pinned); capture["resolved_png"] = str(path)
        except Exception as error:
            errors.append(label+" actual screenshot unavailable: "+str(error)); dimensions = None
        required = {key for key in required_bindings if key[:3] == (item["view"], item["clip"], int(item["hash"]))}
        observed = set()
        for draw in capture.get("draws", []):
            key = draw["view"], draw["clip"], int(draw["hash"]), draw["hand"].lower()
            observed.add(key); coverage[key].append(dict(case_index=index, phase=phase, frame=capture["frame"], category=item["category"]))
            require(key in required, label+" unrelated actual prop draw "+str(key))
            try:
                require(abs(np.linalg.det(matrix(draw["modelView"]))) > 1e-8, label+" singular prop matrix")
            except Exception as error:
                errors.append(label+" invalid prop matrix: "+str(error))
        require(required <= observed, label+" missing actual prop hand(s): "+str(sorted(required-observed)))
        if item["view"] != "fp":
            continue
        arms = capture.get("arms", [])
        require(len(arms) == 2 and {arm.get("left") for arm in arms} == {False, True}, label+" missing/duplicate actual pair of arms")
        actual_arm = {arm.get("left"):arm for arm in arms}
        for arm in arms:
            arm_label = label+("/left" if arm["left"] else "/right")
            try:
                require(arm["action"] == item["action"] and arm["sourceClip"].lower() == item["clip"][-8:], arm_label+" unrelated actual source pose")
                require(len(arm["wrist"]) == 4 and abs(np.linalg.norm(arm["wrist"])-1) < .001, arm_label+" missing/nonunit explicit wrist quaternion")
                parent = matrix(arm["parentToCamera"]); projection = matrix(arm["projection"])
                require(np.max(abs(parent[3]-[0, 0, 0, 1])) < 1e-5, arm_label+" nonaffine parent")
                require(np.max(abs(parent[:3, :3]-np.eye(3))) < .002, arm_label+" neutral actual hand parent scales/rotates")
                require(np.max(abs(parent[:3, 3]-[0, 0, -float(camera["depth_blocks"])])) < .002, arm_label+" actual camera parent differs from current MC config")
                near = float((projection[2, 3]+projection[3, 3])/(projection[2, 2]+projection[3, 2]))
                fov = math.degrees(2*math.atan(1/projection[1, 1]))
                require(math.isfinite(near) and near > 0 and math.isfinite(fov) and 1 < fov < 179, arm_label+" invalid actual hand projection")
                if dimensions is not None:
                    require(abs(projection[1, 1]/projection[0, 0]-dimensions[0]/dimensions[1]) < .002, arm_label+" projection aspect mismatch")
                if "actual_hand_fov" in capture:
                    require(abs(capture["actual_hand_fov"]-fov) < .01, arm_label+" pair projection differs")
                capture["actual_hand_fov"] = fov
                path = ASSETS/"guardian_animations"/(item["clip"]+".json")
                if item["clip"] not in fp_data:
                    fp_data[item["clip"]] = read(path)
                source = fp_data[item["clip"]]
                shoulder, upper, elbow, wrist, lengths = source_pose(source, arm["left"], arm["sourceTick"])
                pose_error = dict(shoulder_pixels=float(np.max(abs(shoulder-arm["shoulder"]))),
                    upper_radians=quaternion_error(arm["upper"], upper), elbow_radians=quaternion_error(arm["elbow"], elbow),
                    wrist_radians=quaternion_error(arm["wrist"], wrist),
                    lengths_pixels=float(np.max(abs(lengths-[arm["upperLength"], arm["lowerLength"]]))))
                require(max(pose_error.values()) < .002, arm_label+" actual pose differs from pinned schema2 interpolation "+str(pose_error))
                require(abs(arm["sourceTick"]-t*source["source_end_ticks"]) < .15, arm_label+" source clock mismatch")
                is_skin = arm["geometry"].lower().startswith("skin_")
                require(item["category"] != "fp_skin" or is_skin, arm_label+" skin case still renders equipped armor")
                variants, palm = rendered_geometry(arm, armor_by_texture)
                w = -near*projection[3, 2]+projection[3, 3]
                hx, hy = w/projection[0, 0], w/projection[1, 1]
                cx = (near*projection[0, 2]-projection[0, 3])/projection[0, 0]
                cy = (near*projection[1, 2]-projection[1, 3])/projection[1, 1]
                for name, parts, diagnostics in variants:
                    tris = np.concatenate(parts); shifted = tris.copy(); shifted[:, :, 0] -= cx; shifted[:, :, 1] -= cy
                    cuts = near_crossings(shifted, near, hx, hy)
                    # A known near cut is a geometry finding, not a parser or
                    # coverage failure and never silently becomes camera pass.
                    if cuts:
                        warnings.append(arm_label+f" {name}: visible near-plane cuts {cuts}")
                    arm_rows.append(dict(case_index=index, phase=phase, left=arm["left"], source_tick=arm["sourceTick"],
                        source_schema=2, geometry=name, actual_near=near, actual_hand_fov=fov,
                        actual_camera_parent=parent.tolist(), pose_error=pose_error, actual_target_palm_camera=palm.tolist(),
                        part_camera_bounds=[dict(part=part_name, xyz_min=part.min(axis=(0, 1)).tolist(), xyz_max=part.max(axis=(0, 1)).tolist())
                                            for part_name, part in zip(("upper", "continuous_forearm"), parts)],
                        projected_part_evidence=[dict(part=name, **projected_part_evidence(part, projection, near))
                                                 for name, part in zip(("upper", "continuous_forearm"), parts)],
                        visible_near_cut_triangles=cuts, central_near_cut_triangles=near_crossings(shifted, near, hx*.25, hy*.25),
                        derived_geometry_evidence=diagnostics))
            except Exception as error:
                errors.append(arm_label+" source/geometry witness failure: "+str(error))
        for draw in capture.get("draws", []):
            key = draw["view"], draw["clip"], int(draw["hash"]), draw["hand"].lower()
            if key not in required_bindings:
                continue
            try:
                arm = actual_arm[key[3] == "left"]
                frames, palm = arm_frames(arm)
                parent = matrix(arm["parentToCamera"])
                actual = matrix(draw["modelView"])
                row = dict(case_index=index, phase=phase, hand=key[3], clip=key[1], category=item["category"])
                if key in adapters:
                    anchor = np.array(adapters[key]["mesh_grip_point_blocks"])
                    measured = transform(anchor, actual)
                    target = transform(palm, parent)
                    error = float(np.linalg.norm(measured-target))
                    require(error < .002, label+" actual mesh grip does not close on continuous-forearm palm "+str(error))
                    origin, lower = frames[1]
                    mesh_to_locator = matrix(required_bindings[key]["mesh_to_locator"])
                    locator_grip = transform(anchor, mesh_to_locator)
                    socket = read(resource(required_bindings[key]["socket_curve"]))
                    rotation = socket_rotation(socket, arm["sourceTick"])
                    palm_local = [0, 1.25*arm["lowerLength"]/16, 0]
                    expected_matrix = (parent @ frame(origin, lower) @ translate(palm_local)
                        @ frame([0, 0, 0], rotation) @ translate(-locator_grip) @ mesh_to_locator)
                    matrix_error = float(np.max(np.abs(actual-expected_matrix)))
                    expected_rotation = Rotation.from_matrix(expected_matrix[:3, :3])
                    actual_rotation = Rotation.from_matrix(actual[:3, :3])
                    rotation_error = float((expected_rotation.inv()*actual_rotation).magnitude())
                    require(matrix_error < .003 and rotation_error < .003,
                            label+" actual prop transform lost/repeated source Hand socket R "+str((matrix_error, rotation_error)))
                    row.update(kind="continuous_forearm_palm", mesh_grip_camera=measured.tolist(), actual_target_palm_camera=target.tolist(),
                        closure_error_blocks=error, matrix_error=matrix_error, rotation_error_radians=rotation_error,
                        actual_prop_matrix=actual.tolist(), expected_prop_matrix=expected_matrix.tolist(),
                        source_semantic_hand_world_xyzw=(lower*Rotation.from_quat(arm["wrist"])).as_quat().tolist(),
                        prop_rotation_driver=socket.get("rotation_driver"), independent_native_spin_verified=False)
                elif key in mounts:
                    mount = mounts[key]
                    if arm["geometry"].lower().startswith("skin_"):
                        outer = (1.5 if "slim" in arm["geometry"].lower() else 2)/16
                    else:
                        parts, diagnostics = armor_geometry(armor_by_texture[arm["geometry"]][1], True)
                        outer = diagnostics["forearm_mount_outer_x_blocks"]
                    origin, rotation = frames[1]
                    target_local = np.array([outer+mount["clearance_blocks"]-mount["min_support_x_blocks"], arm["lowerLength"]/32, 0])
                    target = transform(rotation.apply(target_local)+origin, parent)
                    measured = transform(mount["disk_center_blocks"], actual)
                    error = float(np.linalg.norm(measured-target))
                    require(error < .002, label+" actual shield center does not close on source elbow mount "+str(error))
                    expected_matrix = (parent @ frame(origin, rotation) @ translate(target_local)
                        @ frame([0, 0, 0], Rotation.from_quat(mount["mesh_to_forearm_rotation_xyzw"]))
                        @ translate(-np.asarray(mount["disk_center_blocks"])))
                    matrix_error = float(np.max(np.abs(actual-expected_matrix)))
                    require(matrix_error < .003, label+" actual shield mount rotation/matrix differs "+str(matrix_error))
                    row.update(kind="forearm_shield", actual_disk_center_camera=measured.tolist(), expected_disk_center_camera=target.tolist(),
                               closure_error_blocks=error, matrix_error=matrix_error,
                               actual_prop_matrix=actual.tolist(), expected_prop_matrix=expected_matrix.tolist(),
                               actual_forearm_outer_x_blocks=outer, physical_grip_claim=False)
                else:
                    raise ValueError("Binding has neither explicit palm adapter nor shield mount")
                grip_rows.append(row)
            except Exception as error:
                errors.append(label+" actual prop closure failure: "+str(error))
    for index, item in enumerate(cases):
        require(phases[index] == {0, 1, 2}, f"case{index} missing actual early/mid/late phase")
        samples = sorted([c for c in captures if c.get("caseIndex") == index], key=lambda c:c["phase"])
        require(not samples or len({c["cast"] for c in samples}) == 1, f"case{index} changed cast between phases")
        require(all(a["frame"] < b["frame"] and a["normalizedTime"] < b["normalizedTime"] for a, b in zip(samples, samples[1:])),
                f"case{index} phases did not progress on distinct actual frames")
    duplicate_images = {sha:count for sha, count in Counter(row["sha256"] for row in image_rows).items() if count > 1}
    if duplicate_images:
        warnings.append("Repeated screenshot hashes require visual review: "+str(duplicate_images))
    valid = sorted([c for c in captures if "resolved_png" in c], key=lambda c:(c["caseIndex"], c["phase"]))
    args.out.mkdir(parents=True, exist_ok=True)
    sheets = contact_sheets(valid, args.out)
    result = dict(schema=1, status="actual_receipt_checked_visual_review_required" if not errors else "actual_receipt_has_gaps",
        execution_is_actual_client=True, actual_receipt=fingerprint(args.receipt), tool=fingerprint(_project_path(Path(__file__))),
        frozen_old_checker=fingerprint(_project_path(Path(__file__)).with_name("check_fp_hand_client_receipt.py")),
        source_freeze=fingerprint(args.freeze_manifest), geometry_policy=GEOMETRY_POLICY,
        inputs=[fingerprint(path) for path in (args.registry, args.profiles, args.grips, args.shields, args.camera_config, HARNESS,
            _project_path(ROOT/"src/main/java/com/atlanticpho/destiny2mod/client/render/armor/NativeGuardianFPGeometry.java"),
            _project_path(ROOT/"src/main/java/com/atlanticpho/destiny2mod/client/render/armor/NativeGuardianFirstPersonRenderer.java"),
            _project_path(ROOT/"src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSkillMeshRenderer.java"))],
        source_clips=[fingerprint(ASSETS/"guardian_animations"/(clip+".json")) for clip in sorted(fp_data)],
        errors=errors, warnings=warnings, actual_case_count=len(cases), actual_capture_count=len(captures),
        unique_FP_clips=len(fp_data), skin_cases=sum(c["category"] == "fp_skin" for c in cases),
        actual_palm_and_mount_checks=grip_rows, actual_arm_checks=arm_rows, actual_images=image_rows, contact_sheets=sheets,
        case_phase_coverage=[dict(case_index=i, item=item, captured_phases=sorted(phases[i])) for i, item in enumerate(cases)],
        visual_review_required=True, visual_pass=None, camera_pass=None, full_skill_acceptance=False,
        scope="Only actual FP draw coverage, semantic schema2 Hand, conditional mathematical2-part geometry and prop transform closure. No source camera fidelity, visual acceptance, gameplay, damage, event timing or multiplayer acceptance.",
        matrix_boundary="Draw.modelView excludes separate RenderSystem modelView while Arm.parentToCamera includes it. Neutral harness expects that global factor identity; any unexpected factor is an explicit mismatch, never silently inferred away.",
        sleeve_boundary="Skin base is rendered; sleeve variant is a conditional conservative reconstruction because the receipt does not record sleeve toggle.",
        closure_boundary="Point/prop-matrix closure checks the explicit MC continuous-forearm palm attachment. It does not prove handle surface contact, native ownership, independent original prop spin or mesh visibility.")
    (args.out/"receipt_check.json").write_text(json.dumps(result, indent=2)+"\n", encoding="utf-8")
    links = "\n".join(f"- [{_project_path(Path(sheet['path'])).name}]({_project_path(Path(sheet['path'])).name})" for sheet in sheets)
    (args.out/"VISUAL_REVIEW_REQUIRED.md").write_text(
        "# Actual continuous-forearm FP review\n\n"
        f"Actual cases {len(cases)}/19; captures {len(captures)}/57; unique FP clips {len(fp_data)}/14; errors {len(errors)}.\n\n"
        "Rows follow individual cases; columns are early/mid/late. Armor and skin remain separate. Visible geometry has2 parts; source Hand remains a semantic prop frame. Source interpolation and attachment matrices are mathematical checks; visual/camera and full skill acceptance remain open.\n\n"
        +links+"\n\nReview arm separation, continuous forearm/glove silhouette, palm/handle contact, source Hand-driven prop rotation, shield placement, near clipping and each stage's visibility. Projected bounds are potential frustum coverage, not pixel occlusion measurements. No camera-offset experiment is included.\n", encoding="utf-8")
    print(json.dumps(dict(status=result["status"], errors=len(errors), warnings=len(warnings), cases=len(cases), captures=len(captures),
                         FP_clips=len(fp_data), prop_closure_checks=len(grip_rows), contact_sheets=len(sheets), visual_review_required=True)))
    return 1 if errors else 0


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--receipt", type=Path, required=True)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--freeze-manifest", type=Path, required=True)
    parser.add_argument("--registry", type=Path, default=ASSETS/"guardian_skill_meshes.json")
    parser.add_argument("--profiles", type=Path, default=ASSETS/"guardian_fp_profiles.json")
    parser.add_argument("--grips", type=Path, default=ASSETS/"guardian_skill_grip_adapters.json")
    parser.add_argument("--shields", type=Path, default=ASSETS/"guardian_skill_shield_mounts.json")
    parser.add_argument("--camera-config", type=Path, default=ASSETS/"guardian_fp_camera.json")
    args = parser.parse_args()
    if not args.receipt.is_file():
        parser.error("Actual client receipt missing; a substitute receipt will not be generated")
    if not args.freeze_manifest.is_file():
        parser.error("Root-authorized source freeze manifest missing")
    return check(args)


if __name__ == "__main__":
    raise SystemExit(main())
