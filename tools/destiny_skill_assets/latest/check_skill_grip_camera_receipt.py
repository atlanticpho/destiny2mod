"""Check a REAL GuardianGripCameraSmoke receipt and publish review contact sheets.

Does not launch MC, render substitute poses, invent a receipt or accept visuals.
Column-major JOML matrices and actual per-frame arm witnesses drive the near
plane checks. The 31 binding identities include hand, so dual sickles cannot
be collapsed into one clip-level receipt.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter, defaultdict
import hashlib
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
from measure_native_fp_camera import geometry, near_crossings, triangles

ASSETS = _project_path(ROOT / "src/main/resources/assets/destiny2mod")


def fingerprint(path):
    return dict(path=str(path.resolve()), bytes=path.stat().st_size,
                sha256=hashlib.sha256(path.read_bytes()).hexdigest())


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def screenshot_path(value, receipt_path):
    r"""Resolve either a receipt-relative path or Java game-directory path.

    The real harness writes .\grip-camera-evidence-<id>\image.png from its
    game directory; receipt.json sits one directory deeper. Never select a
    same-named screenshot from another run when the path is ambiguous.
    """
    path = _project_path(Path(value))
    if path.is_absolute():
        return path.resolve()
    candidates = {(base / path).resolve() for base in
                  (receipt_path.parent, receipt_path.parent.parent, ROOT, Path.cwd())}
    existing = [candidate for candidate in candidates if candidate.is_file()]
    if len(existing) > 1:
        raise ValueError("Ambiguous actual screenshot path: "+str(sorted(map(str, existing))))
    return existing[0] if existing else (receipt_path.parent / path).resolve()


def matrix(values):
    value = np.array(values, dtype=float)
    if value.size != 16 or not np.isfinite(value).all():
        raise ValueError("Expected16 finite JOML matrix values")
    return value.reshape(4, 4, order="F")


def resource(identifier):
    namespace, name = identifier.split(":", 1)
    if namespace != "destiny2mod" or ".." in _project_path(Path(name)).parts:
        raise ValueError("Unexpected source resource")
    return ASSETS / name


def identity(row):
    return row["view"].lower(), row["clip"], int(row["hash"]), row["hand"].lower()


def expected_bindings(registry):
    rows = registry["bindings"]
    proof_to_hash = {}
    for row in rows:
        if row["view"] != "tp":
            continue
        source = read(ASSETS / "guardian_animations" / (row["body_clip"]+".json"))
        proof = row["source_evidence"]["item_prop"]["sha256"]
        value = int(source["inventory_hash"])
        if proof in proof_to_hash and proof_to_hash[proof] != value:
            raise ValueError("Conflicting original item-prop identity")
        proof_to_hash[proof] = value
    result = {}
    for row in rows:
        source = read(ASSETS / "guardian_animations" / (row["body_clip"]+".json"))
        inventory = source.get("inventory_hash")
        if row["view"] == "fp":
            inventory = proof_to_hash[row["source_evidence"]["item_prop"]["sha256"]]
        key = row["view"], row["body_clip"], int(inventory), row["hand"]
        if key in result:
            raise ValueError("Receipt's Draw identity cannot distinguish two current bindings: "+str(key))
        result[key] = row
    return result


def source_pose(data, left, tick):
    rows = np.array(data["segment_frames"]["leftArm" if left else "rightArm"])
    if tick < -.001 or tick > rows[-1, 0]+.001:
        raise ValueError("Arm witness outside source clip")
    tick = float(np.clip(tick, rows[0, 0], rows[-1, 0]))
    shoulder = np.array([np.interp(tick, rows[:, 0], rows[:, i]) for i in (1, 2, 3)])
    upper = Slerp(rows[:, 0], Rotation.from_quat(rows[:, 4:8]))([tick])[0]
    elbow = Slerp(rows[:, 0], Rotation.from_quat(rows[:, 8:12]))([tick])[0]
    lengths = [np.interp(tick, rows[:, 0], rows[:, i]) for i in (12, 13)]
    return shoulder, upper, elbow, lengths


def quaternion_error(a, b):
    return float((Rotation.from_quat(a).inv()*b).magnitude())


def arm_triangles(arm, parts):
    upper = Rotation.from_quat(arm["upper"])
    lower = upper * Rotation.from_quat(arm["elbow"])
    shoulder = np.array(arm["shoulder"])/16
    elbow = shoulder+upper.apply([0, arm["upperLength"]/16, 0])
    side = "left" if arm["left"] else "right"
    result = []
    parent = matrix(arm["parentToCamera"])
    for is_lower, rotation, origin, length, bind_length in (
            (False, upper, shoulder, arm["upperLength"], .25),
            (True, lower, elbow, arm["lowerLength"], .5)):
        vertices = parts[side, is_lower].copy()
        vertices[:, 1] *= length/16/bind_length
        vertices = rotation.apply(vertices)+origin
        vertices = vertices@parent[:3, :3].T+parent[:3, 3]
        result.append(triangles(vertices))
    return np.concatenate(result)


def contact_sheet(captures, output, name, columns=3, width=480, per_page=9):
    if not captures:
        return []
    font_path = _project_path(Path("C:/Windows/Fonts/consola.ttf"))
    font = ImageFont.truetype(str(font_path), 15) if font_path.exists() else ImageFont.load_default()
    written = []
    for page, first in enumerate(range(0, len(captures), per_page), 1):
        batch = captures[first:first+per_page]
        height = round(width*9/16)
        label_height = 82
        image = Image.new("RGB", (columns*width, math.ceil(len(batch)/columns)*(height+label_height)), "#161a22")
        draw = ImageDraw.Draw(image)
        for index, capture in enumerate(batch):
            x = index % columns*width; y = index//columns*(height+label_height)
            path = _project_path(Path(capture["resolved_png"]))
            with Image.open(path) as source:
                thumbnail = source.convert("RGB")
                thumbnail.thumbnail((width, height), Image.Resampling.LANCZOS)
                image.paste(thumbnail, (x+(width-thumbnail.width)//2, y+(height-thumbnail.height)//2))
            item = capture["item"]
            clip = item["clip"].replace("native_245048_", "").replace("priority_action_", "")
            hand_fov = capture.get("actual_hand_fov")
            hand_label = f"actual hand FOV {hand_fov:.2f}\n" if hand_fov is not None else ""
            label = (f"case {capture['caseIndex']:02} | {item['view']} | world option {item['fov']} | phase {capture['phase']}\n"
                     f"{clip}\n{hand_label}frame {capture['frame']} | t={capture['normalizedTime']:.3f} | cast {capture['cast']}")
            draw.multiline_text((x+7, y+height+4), label, fill="#e8edf5", font=font, spacing=2)
        path = output / f"{name}-{page:02}.jpg"
        image.save(path, quality=92, subsampling=0)
        written.append(fingerprint(path))
    return written


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--receipt", type=Path, required=True)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--registry", type=Path, default=ASSETS / "guardian_skill_meshes.json")
    parser.add_argument("--camera-config", type=Path, default=ASSETS / "guardian_fp_camera.json")
    args = parser.parse_args()
    if not args.receipt.is_file():
        parser.error("Actual client receipt does not exist; no synthetic replacement will be generated")
    args.out.mkdir(parents=True, exist_ok=True)
    receipt = read(args.receipt)
    expected = expected_bindings(read(args.registry))
    camera = read(args.camera_config)
    errors = []; warnings = []; coverage = defaultdict(list); phase_coverage = defaultdict(set)
    image_rows = []; arm_rows = []; draws_total = 0
    def require(value, reason):
        if not value:
            errors.append(reason)
    require(receipt.get("execution_completed") is True, "Actual client batch did not complete")
    require(receipt.get("visual_review_required") is True, "Receipt omitted visual-review boundary")
    require(receipt.get("full_skill_acceptance") is False, "Preview receipt cannot claim full skill acceptance")
    require(receipt.get("binding_count") == len(expected) == 31, "Expected31 admitted binding identities")
    for key, binding in expected.items():
        for path, hash_field in ((ASSETS / "guardian_animations" / (binding["body_clip"]+".json"), "body_sha256"),
                                 (resource(binding["mesh"]), "mesh_sha256"),
                                 (resource(binding["texture"]), "texture_sha256"),
                                 (resource(binding["socket_curve"]), "socket_sha256")):
            require(path.is_file() and hashlib.sha256(path.read_bytes()).hexdigest() == binding[hash_field],
                    "Current pinned asset differs for "+str(key)+" "+hash_field)
    require(not receipt.get("gaps"), "Actual client reported gaps: "+str(receipt.get("gaps")))
    cases = receipt.get("cases", [])
    captures = receipt.get("captures", [])
    require(receipt.get("case_count") == len(cases), "Case count differs from actual case list")
    require(abs(camera["depth_blocks"]-.9) < 1e-6, "This review requires the frozen .90 camera candidate")
    expected_cases = {(view, clip, value, fov) for view, clip, value, hand in expected
                      for fov in ([70, 90] if view == "fp" else [50])}
    actual_cases = {(c["view"], c["clip"], int(c["hash"]), int(c["fov"])) for c in cases if not c.get("rest")}
    require(len(actual_cases) == sum(not c.get("rest") for c in cases), "Duplicate actual clip/hash/view/FOV case")
    require(actual_cases == expected_cases, "Actual cases do not exactly cover current clip/hash/view/FOV: "
            +str(dict(missing=sorted(expected_cases-actual_cases), extra=sorted(actual_cases-expected_cases))))
    models, geometry_evidence = geometry()
    texture_to_model = {}
    for row in geometry_evidence:
        path = _project_path(Path(row["path"]))
        texture_to_model[read(path)["texture"]] = str(path.relative_to(ASSETS / "armor_models"))
    fp_data = {}
    seen_capture_keys = set()
    for capture in captures:
        index = capture["caseIndex"]; phase = capture["phase"]; label = f"case{index}/phase{phase}"
        if not isinstance(index, int) or not 0 <= index < len(cases):
            errors.append(label+" invalid case index"); continue
        item = cases[index]
        require(capture["item"] == item, label+" embedded case differs from case list")
        require((index, phase) not in seen_capture_keys, label+" duplicate actual capture")
        seen_capture_keys.add((index, phase)); phase_coverage[index].add(phase)
        require(phase in (0, 1, 2), label+" invalid phase")
        require(capture["action"] == item["action"] and capture["cast"] > 0, label+" wrong actual action or no cast identity")
        t = float(capture["normalizedTime"])
        require(math.isfinite(t) and 0 <= t < 1.05, label+" invalid observed normalized clock")
        if not item.get("rest"):
            require((phase == 0 and .06 <= t < .28) or (phase == 1 and .28 <= t < .65)
                    or (phase == 2 and .65 <= t < 1.05), label+" phase does not match actual observed clock")
        try:
            path = screenshot_path(capture["png"], args.receipt)
        except ValueError as error:
            errors.append(label+" "+str(error)); continue
        if not path.is_file():
            errors.append(label+" missing screenshot "+str(path)); continue
        try:
            with Image.open(path) as image:
                image.verify()
            with Image.open(path) as image:
                dimensions = list(image.size)
            pinned = fingerprint(path)
            claimed = capture.get("png_sha256", capture.get("sha256"))
            require(claimed is None or claimed == pinned["sha256"], label+" screenshot claimed hash differs")
            require(dimensions[0] >= 640 and dimensions[1] >= 360, label+" unexpected tiny actual screenshot")
            pinned.update(case_index=index, phase=phase, dimensions=dimensions, receipt_hash_present=claimed is not None,
                          world_option_fov=item["fov"])
            image_rows.append(pinned)
            capture["resolved_png"] = str(path)
        except Exception as error:
            errors.append(label+" unreadable screenshot: "+str(error)); continue
        required_draws = {key for key in expected if key[:3] == (item["view"], item["clip"], int(item["hash"]))}
        observed = set()
        for draw in capture.get("draws", []):
            key = identity(draw); draws_total += 1; observed.add(key)
            require(key in expected or item.get("rest") and key == ("tp", "arc_staff_sustained", 3769507633, "right"),
                    label+" unexpected actual draw "+str(key))
            require(key[:3] == (item["view"], item["clip"], int(item["hash"])), label+" draw not owned by this case")
            try:
                require(abs(np.linalg.det(matrix(draw["modelView"]))) > 1e-8, label+" singular actual draw pose")
            except Exception as error:
                errors.append(label+" invalid draw matrix "+str(error))
            coverage[key].append(dict(case_index=index, phase=phase, frame=capture["frame"]))
        require(required_draws <= observed, label+" missing binding hand(s): "+str(sorted(required_draws-observed)))
        if item["view"] != "fp":
            continue
        arms = capture.get("arms", [])
        require({a["left"] for a in arms} == {False, True}, label+" actual hand pass did not witness both arms")
        for arm in arms:
            arm_label = label+("/left" if arm["left"] else "/right")
            try:
                require(arm["action"] == item["action"], arm_label+" arm from another actual action")
                require(arm["sourceClip"].upper() == item["clip"][-8:].upper(), arm_label+" unrelated source FP clip")
                parent = matrix(arm["parentToCamera"]); projection = matrix(arm["projection"])
                require(np.max(np.abs(parent[:3, :3]-np.eye(3))) < .002, arm_label+" hand parent unexpectedly scales or rotates after neutral host setup")
                require(np.max(np.abs(parent[:3, 3]-[0, 0, -.9])) < .002, arm_label+" actual camera separation is not the frozen -.90")
                require(np.max(np.abs(parent[3]-[0, 0, 0, 1])) < 1e-5, arm_label+" non-affine hand parent")
                require(abs(projection[3, 2]+1) < 1e-5 and abs(projection[3, 3]) < 1e-5,
                        arm_label+" nonstandard actual hand projection")
                near = float((projection[2, 3]+projection[3, 3])/(projection[2, 2]+projection[3, 2]))
                fov = math.degrees(2*math.atan(1/projection[1, 1]))
                require(abs(near-.05) < 1e-4, arm_label+" actual near plane differs from MC .05")
                # MC's hand pass calls getFov(...,false), so a90 world option
                # normally still uses a70 hand projection. Trust the actual
                # matrix and report both; changing the option is not a hand-FOV test.
                require(math.isfinite(fov) and 1 < fov < 179, arm_label+" invalid actual hand FOV")
                if "actual_hand_fov" in capture:
                    require(abs(capture["actual_hand_fov"]-fov) < .01, arm_label+" same-frame arm projection FOV differs")
                capture["actual_hand_fov"] = fov
                pinned["actual_hand_fov"] = fov
                require(projection[0, 0] > 0 and projection[1, 1] > 0, arm_label+" invalid projection scale")
                require(abs(projection[1, 1]/projection[0, 0]-dimensions[0]/dimensions[1]) < .002,
                        arm_label+" actual projection aspect differs from screenshot framebuffer")
                w = -near*projection[3, 2]+projection[3, 3]
                hx, hy = w/projection[0, 0], w/projection[1, 1]
                cx = (near*projection[0, 2]-projection[0, 3])/projection[0, 0]
                cy = (near*projection[1, 2]-projection[1, 3])/projection[1, 1]
                if item["clip"] not in fp_data:
                    fp_data[item["clip"]] = read(ASSETS / "guardian_animations" / (item["clip"]+".json"))
                source = fp_data[item["clip"]]
                shoulder, upper, elbow, lengths = source_pose(source, arm["left"], arm["sourceTick"])
                pose_error = dict(shoulder_pixels=float(np.max(np.abs(shoulder-arm["shoulder"]))),
                    upper_radians=quaternion_error(arm["upper"], upper), elbow_radians=quaternion_error(arm["elbow"], elbow),
                    lengths_pixels=float(np.max(np.abs(np.array(lengths)-[arm["upperLength"], arm["lowerLength"]]))))
                require(max(pose_error.values()) < .002, arm_label+" actual pose differs from the independently pinned source interpolation: "+str(pose_error))
                require(abs(arm["sourceTick"]-t*source["source_end_ticks"]) < .15, arm_label+" arm clock differs from captured production action phase")
                model = texture_to_model.get(arm["geometry"])
                if model is None and arm["geometry"].lower().startswith("skin_"):
                    style = "slim" if "slim" in arm["geometry"].lower() else "wide"
                    selected = [f"skin_{style}_base", f"skin_{style}_sleeve"]
                elif model is not None:
                    selected = [model]
                else:
                    raise ValueError("No exact geometry for actual arm witness: "+arm["geometry"])
                for name in selected:
                    tris = arm_triangles(arm, models[name]); shifted = tris.copy(); shifted[:, :, 0] -= cx; shifted[:, :, 1] -= cy
                    cuts = near_crossings(shifted, near, hx, hy)
                    central = near_crossings(shifted, near, hx*.25, hy*.25)
                    require(cuts == 0, arm_label+" actual geometry intersects visible hand near plane: "+str(cuts))
                    arm_rows.append(dict(case_index=index, phase=phase, left=arm["left"], source_tick=arm["sourceTick"], geometry=name,
                        actual_near=near, actual_hand_fov=fov, world_option_fov=item["fov"], camera_translation=parent[:3, 3].tolist(),
                        geometry_camera_xyz_min=tris.min(axis=(0, 1)).tolist(), geometry_camera_xyz_max=tris.max(axis=(0, 1)).tolist(),
                        visible_near_cut_triangles=cuts, central_near_cut_triangles=central, pose_error=pose_error))
            except Exception as error:
                errors.append(arm_label+" witness decode failed: "+str(error))
    for index, item in enumerate(cases):
        require(phase_coverage[index] == ({1} if item.get("rest") else {0, 1, 2}), f"case{index} missing real early/mid/late capture(s)")
        samples = sorted([c for c in captures if c["caseIndex"] == index], key=lambda c:c["phase"])
        if samples:
            require(len({c["cast"] for c in samples}) == 1, f"case{index} changed actual cast identity between phases")
        require(all(a["frame"] < b["frame"] and a["normalizedTime"] < b["normalizedTime"]
                    for a, b in zip(samples, samples[1:])), f"case{index} phases did not progress on actual distinct frames")
    require(set(expected) <= set(coverage), "Missing exact31 binding coverage: "+str(sorted(set(expected)-set(coverage))))
    duplicate_images = {sha:count for sha,count in Counter(r["sha256"] for r in image_rows).items() if count > 1}
    if duplicate_images:
        warnings.append("Some real screenshots have duplicate image hashes; review static/unchanged frames: "+str(duplicate_images))
    sheets = []
    valid_images = [c for c in captures if "resolved_png" in c]
    tp = sorted([c for c in valid_images if c["item"]["view"] == "tp" and c["phase"] == 1], key=lambda c:c["caseIndex"])
    sheets.extend(contact_sheet(tp, args.out, "tp-mid-all", 3))
    for fov in (70, 90):
        fp = sorted([c for c in valid_images if c["item"]["view"] == "fp" and c["item"]["fov"] == fov],
                    key=lambda c:(c["item"]["clip"], c["phase"]))
        sheets.extend(contact_sheet(fp, args.out, f"fp-world-option{fov}-early-mid-late", 3, per_page=12))
    for clip in sorted({c["item"]["clip"] for c in valid_images if c["item"]["view"] == "fp"}):
        fp = sorted([c for c in valid_images if c["item"]["clip"] == clip and c["item"]["view"] == "fp"],
                    key=lambda c:(c["item"]["fov"], c["phase"]))
        sheets.extend(contact_sheet(fp, args.out, clip.replace("/", "_")+"-world-option70-v90", 3))
    result = dict(schema=1, status="receipt_structure_and_geometry_checked" if not errors else "receipt_has_gaps",
        actual_receipt=fingerprint(args.receipt), tool=fingerprint(_project_path(Path(__file__))), registry=fingerprint(args.registry),
        camera_config=fingerprint(args.camera_config), visual_review_required=True, full_skill_acceptance=False,
        visual_pass=None, first_person_occlusion_visual_pass=None, visual_review_status="not_reviewed",
        scope="Real preview receipts and mathematical geometry only; gameplay, native fidelity and multiplayer visual acceptance remain open. Draw records prove actual binding draws but do not expose gripInLocator admission; inspect logs and pictures for fallback rendering.",
        errors=errors, warnings=warnings, expected_bindings=len(expected), covered_bindings=len(set(expected)&set(coverage)),
        case_count=len(cases), capture_count=len(captures), actual_draw_witnesses=draws_total,
        projection_scope="case.fov is the world option only; actual hand FOV is recovered from each Arm.projection. World70/90 with hand70 is expected MC behavior, not a source-pose error or two distinct hand projections.",
        images=image_rows, arm_geometry_checks=arm_rows, contact_sheets=sheets,
        binding_coverage=[dict(view=k[0], clip=k[1], inventory_hash=k[2], hand=k[3], observations=coverage[k]) for k in sorted(expected)])
    (args.out / "receipt_check.json").write_text(json.dumps(result, indent=2)+"\n", encoding="utf-8")
    links = "\n".join(f"- [{_project_path(Path(r['path'])).name}]({_project_path(Path(r['path'])).name})" for r in sheets)
    (args.out / "VISUAL_REVIEW_REQUIRED.md").write_text(
        "# Actual screenshot contact sheets — visual review required\n\n"
        f"Exact binding coverage {result['covered_bindings']}/{len(expected)}; errors {len(errors)}; mathematical checks do not accept the pictures.\n\n"
        +links+"\n\nInspect each hand/handle contact, arm/prop depth, shoulder/gauntlet clipping and early/mid/late continuity. "
        "Full skill acceptance remains false. Screenshots use real catalogue previews and do not establish gameplay, original native fidelity or multiplayer visual acceptance.\n",
        encoding="utf-8")
    print(json.dumps(dict(status=result["status"], errors=len(errors), covered_bindings=result["covered_bindings"],
                         expected_bindings=len(expected), contact_sheets=len(sheets), visual_review_required=True, full_skill_acceptance=False)))
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
