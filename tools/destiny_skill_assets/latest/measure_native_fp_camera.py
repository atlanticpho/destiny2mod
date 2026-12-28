"""Measure native FP joints and rendered arm geometry against the MC eye.

Uses the actual runtime two-bone FK and all bundled gauntlet geometry. Camera
translation candidates are declared MC view adapters, never native dispatch.
Does not rewrite a clip, socket, original model, or animation curve.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import math
from pathlib import Path
import shutil
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path.insert(0, str(_project_path(ROOT / "build/weapon-tools/python")))
import numpy as np
from scipy.spatial.transform import Rotation, Slerp

ASSETS = _project_path(ROOT / "src/main/resources/assets/destiny2mod")


def ref(path):
    return dict(path=str(path.resolve()), sha256=hashlib.sha256(path.read_bytes()).hexdigest())


def cuboid(lo, hi):
    p = np.array([[lo[0], lo[1], lo[2]], [hi[0], lo[1], lo[2]],
                  [hi[0], hi[1], lo[2]], [lo[0], hi[1], lo[2]],
                  [lo[0], lo[1], hi[2]], [hi[0], lo[1], hi[2]],
                  [hi[0], hi[1], hi[2]], [lo[0], hi[1], hi[2]]])
    faces = np.array([[0, 1, 2, 3], [4, 7, 6, 5], [0, 4, 5, 1],
                      [3, 2, 6, 7], [0, 3, 7, 4], [1, 5, 6, 2]])
    return p[faces].reshape(-1, 3)


def geometry():
    models = {}
    evidence = []
    for slim in (False, True):
        for sleeve in (False, True):
            width = (3 if slim else 4) / 16
            expand = .25 / 16 if sleeve else 0
            parts = {}
            for side in ("left", "right"):
                for lower in (False, True):
                    parts[side, lower] = cuboid([-width/2-expand, -expand, -.125-expand],
                        [width/2+expand, (.5 if lower else .25)+expand, .125+expand])
            models[f"skin_{'slim' if slim else 'wide'}_{'sleeve' if sleeve else 'base'}"] = parts
    for path in sorted((ASSETS / "armor_models").glob("*/*/gauntlets.json")):
        data = json.loads(path.read_bytes())
        parts = {}
        for batch in data["batches"]:
            if batch["bone"] not in ("left_arm", "right_arm") or batch["segment"] not in ("upper", "lower"):
                continue
            lower = batch["segment"] == "lower"
            vertices = np.array(batch["vertices"]).reshape(-1, 8)[:, :3].copy()
            if lower:
                vertices[:, 1] -= .25  # renderer's elbow-local translation
            parts[batch["bone"].split("_")[0], lower] = vertices
        models[str(path.relative_to(ASSETS / "armor_models"))] = parts
        evidence.append(ref(path))
    return models, evidence


def sample(rows, subdivisions):
    rows = np.array(rows)
    times = np.concatenate([np.linspace(a, b, subdivisions, endpoint=False)
                            for a, b in zip(rows[:-1, 0], rows[1:, 0])] + [rows[-1:, 0]])
    shoulder = np.array([np.interp(times, rows[:, 0], rows[:, i]) for i in range(1, 4)]).T / 16
    upper = Slerp(rows[:, 0], Rotation.from_quat(rows[:, 4:8]))(times)
    lower = upper * Slerp(rows[:, 0], Rotation.from_quat(rows[:, 8:12]))(times)
    lengths = np.array([np.interp(times, rows[:, 0], rows[:, i]) for i in (12, 13)]).T / 16
    elbow = shoulder + upper.apply(np.c_[np.zeros(len(times)), lengths[:, 0], np.zeros(len(times))])
    wrist = elbow + lower.apply(np.c_[np.zeros(len(times)), lengths[:, 1], np.zeros(len(times))])
    return times, shoulder, elbow, wrist, upper.as_matrix(), lower.as_matrix(), lengths


def near_crossings(triangles, near, half_x, half_y):
    """Count triangles whose near-plane cut actually intersects the view rect.

    Camera-space z >= -near alone is not a visible error: normal shoulders may
    be behind the eye and off-screen. This clips the intersection line in XY.
    """
    a = triangles[:, [0, 1, 2]]
    b = triangles[:, [1, 2, 0]]
    za, zb = a[:, :, 2]+near, b[:, :, 2]+near
    crossing = (za*zb <= 0) & (np.abs(za-zb) > 1e-12)
    keep = crossing.sum(axis=1) >= 2
    if not keep.any():
        return 0
    a, b, crossing = a[keep], b[keep], crossing[keep]
    fraction = np.divide(-near-a[:, :, 2], b[:, :, 2]-a[:, :, 2],
                         out=np.zeros(a.shape[:2]), where=np.abs(b[:, :, 2]-a[:, :, 2]) > 1e-12)
    cuts = a + (b-a)*fraction[:, :, None]
    indexes = np.argsort(~crossing, axis=1, kind="stable")[:, :2]
    line = np.take_along_axis(cuts, indexes[:, :, None], axis=1)
    low = np.zeros(len(line)); high = np.ones(len(line)); valid = np.ones(len(line), dtype=bool)
    delta = line[:, 1]-line[:, 0]
    for axis, half in ((0, half_x), (1, half_y)):
        start = line[:, 0, axis]; d = delta[:, axis]
        parallel = np.abs(d) <= 1e-12
        valid &= ~(parallel & (np.abs(start) > half))
        t0 = np.divide(-half-start, d, out=np.full(len(line), -np.inf), where=~parallel)
        t1 = np.divide(half-start, d, out=np.full(len(line), np.inf), where=~parallel)
        low = np.maximum(low, np.minimum(t0, t1)); high = np.minimum(high, np.maximum(t0, t1))
    return int((valid & (low <= high)).sum())


def triangles(vertices):
    quads = vertices.reshape(-1, 4, 3)
    return quads[:, [[0, 1, 2], [0, 2, 3]]].reshape(-1, 3, 3)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--subdivisions", type=int, default=4)
    parser.add_argument("--depth-candidates", default="0,.15,.25,.35,.45,.55,.65,.75,.85,1")
    parser.add_argument("--fov", type=float, default=70)
    parser.add_argument("--aspect", type=float, default=16/9)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    executed = args.out / "measure_native_fp_camera.executed.py"
    shutil.copy2(_project_path(Path(__file__)), executed)
    models, model_evidence = geometry()
    depths = [float(v) for v in args.depth_candidates.split(",")]
    near = .05
    hy = near*math.tan(math.radians(args.fov/2)); hx = hy*args.aspect
    summary = dict(schema=1, tool=ref(_project_path(Path(__file__))), executed_tool=ref(executed), camera_space="X right, Y up, Z back; visible -Z",
        camera_origin_source=[0, 0, 1.6600000858306885], pixels_per_source_unit=16,
        mc_near_plane=near, diagnostic_vertical_fov=args.fov, diagnostic_aspect=args.aspect,
        sample_subdivisions=args.subdivisions, geometry=model_evidence, clips=[],
        limitations=["Current source camera provider default is shared body actor, not proved FP actor dispatch.",
            "Projection/bob matrices must also be captured in the actual MC hand pass.",
            "Perpendicular joint/geometry ranges are mathematical checks, not in-game visual validation.",
            "Depth candidates are MC camera adapters, not recovered native projection."])
    frames = []
    for path in sorted((ASSETS / "guardian_animations/fp").glob("*.json")):
        data = json.loads(path.read_bytes())
        clip = dict(source_clip=data["source_clip"], runtime=ref(path), arms={}, depth_candidates={})
        cache = []
        for arm, rows in data["segment_frames"].items():
            side = arm[:-3]
            times, shoulder, elbow, wrist, upper, lower, lengths = sample(rows, args.subdivisions)
            clip["arms"][side] = dict(samples=len(times), joints={name:dict(
                xyz_min=points.min(axis=0).tolist(), xyz_max=points.max(axis=0).tolist(),
                behind_eye_samples=int((points[:, 2] >= 0).sum()), near_or_behind_samples=int((points[:, 2] >= -near).sum()))
                for name, points in (("shoulder", shoulder), ("elbow", elbow), ("wrist", wrist))})
            for model, parts in models.items():
                all_triangles = []
                for is_lower, rotations, origins in ((False, upper, shoulder), (True, lower, elbow)):
                    vertices = parts[side, is_lower].copy()
                    scale = lengths[:, int(is_lower)] / (.5 if is_lower else .25)
                    local = np.broadcast_to(vertices, (len(times),)+vertices.shape).copy()
                    local[:, :, 1] *= scale[:, None]
                    camera = np.einsum("fij,fvj->fvi", rotations, local)+origins[:, None, :]
                    quads = camera.reshape(len(times), -1, 4, 3)
                    all_triangles.append(quads[:, :, [[0, 1, 2], [0, 2, 3]]].reshape(len(times), -1, 3, 3))
                cache.append((side, model, times, np.concatenate(all_triangles, axis=1)))
        for depth in depths:
            worst = dict(visible_near_cut_triangles=0, central_near_cut_triangles=0)
            affected = set(); central_affected = set(); max_z = -math.inf
            for side, model, times, source in cache:
                vertices = source.copy(); vertices[:, :, :, 2] -= depth
                max_z = max(max_z, float(vertices[:, :, :, 2].max()))
                for tick, tris in zip(times, vertices):
                    visible = near_crossings(tris, near, hx, hy)
                    central = near_crossings(tris, near, hx*.25, hy*.25)
                    if visible: affected.add((side, float(tick)))
                    if central: central_affected.add((side, float(tick)))
                    if visible > worst["visible_near_cut_triangles"]:
                        worst.update(visible_near_cut_triangles=visible, side=side, model=model, tick=float(tick))
                    worst["central_near_cut_triangles"] = max(worst["central_near_cut_triangles"], central)
            worst.update(affected_arm_samples=len(affected), central_affected_arm_samples=len(central_affected), max_geometry_z=max_z)
            clip["depth_candidates"][str(depth)] = worst
        original_max = clip["depth_candidates"][str(depths[0])]["max_geometry_z"]+depths[0]
        clip["strict_near_clearance_depth"] = max(0, original_max+near)
        frames.append(dict(source_clip=data["source_clip"], frames=data["segment_frames"]))
        summary["clips"].append(clip)
        print(data["source_clip"], json.dumps({k:[v["affected_arm_samples"],v["central_affected_arm_samples"]]
            for k,v in clip["depth_candidates"].items()}), flush=True)
    summary["aggregate"] = {str(d):dict(
        visible_near_cut_arm_samples=sum(c["depth_candidates"][str(d)]["affected_arm_samples"] for c in summary["clips"]),
        central_near_cut_arm_samples=sum(c["depth_candidates"][str(d)]["central_affected_arm_samples"] for c in summary["clips"])) for d in depths}
    summary["strict_near_clearance_depth"] = max(c["strict_near_clearance_depth"] for c in summary["clips"])
    summary["strict_depth_rounded_up_to_centimetre"] = math.ceil(summary["strict_near_clearance_depth"]*100)/100
    (args.out / "fp_camera_measurement.json").write_text(json.dumps(summary, indent=2)+"\n", encoding="utf-8")
    (args.out / "raw_segment_frames.json").write_text(json.dumps(frames)+"\n", encoding="utf-8")


if __name__ == "__main__":
    main()
