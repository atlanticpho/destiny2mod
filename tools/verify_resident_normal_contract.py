"""Quantify the SNORM8 ordering boundary using exported geometry and real bone poses.

This is an offline lighting-contract fixture, not a final-image comparison. The
normal rotation is recovered only from admitted positive similarity transforms;
the light directions are the official overworld defaults, not queried GPU state.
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


def quantize(v):
    return [int(max(-1.0, min(1.0, x)) * 127.0) / 127.0 for x in v]


def unit(v):
    size = math.sqrt(sum(x * x for x in v))
    return [x / size for x in v] if size else list(v)


def transform(columns, v):
    return [sum(columns[c][r] * v[c] for c in range(3)) for r in range(3)]


def lighting(n, lights):
    return min(1.0, 0.4 + 0.6 * sum(max(0.0, sum(a * b for a, b in zip(n, light))) for light in lights))


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--geometry", type=Path, default=_project_path(Path("src/main/resources/assets/destiny2_gunpack/geo_models/gun/mountaintop_geo.json")))
    parser.add_argument("--poses", type=Path, default=_project_path(Path("build/fallen-client-smoke/held-weapon-perf-runtime/mountaintop-final-photon/acceptance.json")))
    parser.add_argument("--output", type=Path, default=_project_path(Path("build/held-weapon-perf-20261009/resident-normal-contract/receipt.json")))
    args = parser.parse_args()
    geometry = json.loads(args.geometry.read_text(encoding="utf-8"))
    poses = json.loads(args.poses.read_text(encoding="utf-8"))
    bones = {bone["name"]: bone for bone in geometry["minecraft:geometry"][0]["bones"]}
    lights = [unit([0.2, 1.0, -0.7]), unit([-0.2, 1.0, 0.7])]
    stats = {key: {"sum": 0.0, "maximum": 0.0, "count": 0, "worst": None} for key in ("resident_without_normalize", "resident_with_normalize")}
    samples = 0
    maximum_similarity_error = 0.0
    for case in poses["cases"]:
        if case["weapon"] != "mountaintop":
            continue
        for name, sample in case["actual_resident_bone_matrix_contract"]["bounded_bone_matrix_samples"].items():
            mesh = bones.get(name, {}).get("poly_mesh")
            if not mesh or mesh.get("skinning"):
                continue
            indices = {corner[1] for poly in mesh["polys"] for corner in poly}
            normals = [(index, [mesh["normals"][index][0], -mesh["normals"][index][1], mesh["normals"][index][2]]) for index in indices]
            for endpoint in ("first_local", "last_local"):
                matrix = sample[endpoint]
                columns = [matrix[c * 4:c * 4 + 3] for c in range(3)]
                lengths = [math.sqrt(sum(x * x for x in col)) for col in columns]
                rotation = [unit(col) for col in columns]
                similarity_error = max(abs(lengths[i] / lengths[0] - 1.0) for i in (1, 2))
                similarity_error = max(similarity_error, *(abs(sum(a * b for a, b in zip(rotation[i], rotation[j]))) for i, j in ((0, 1), (0, 2), (1, 2))))
                maximum_similarity_error = max(maximum_similarity_error, similarity_error)
                determinant = sum(rotation[0][i] * (rotation[1][(i+1) % 3] * rotation[2][(i+2) % 3] - rotation[1][(i+2) % 3] * rotation[2][(i+1) % 3]) for i in range(3))
                if similarity_error > 1e-5 or determinant <= 0:
                    raise AssertionError(f"Cannot recover normal rotation from non-similarity pose {name}: {similarity_error}")
                samples += 1
                for index, normal in normals:
                    cpu = quantize(transform(rotation, normal))
                    resident = transform(rotation, quantize(normal))
                    cpu_light = lighting(cpu, lights)
                    candidates = {"resident_without_normalize": resident, "resident_with_normalize": unit(resident)}
                    for key, candidate in candidates.items():
                        value = lighting(candidate, lights)
                        error = abs(value - cpu_light)
                        stat = stats[key]
                        stat["sum"] += error
                        stat["count"] += 1
                        if error > stat["maximum"]:
                            stat["maximum"] = error
                            stat["worst"] = {"bone": name, "source_normal_index": index, "input": case["input"], "pose_endpoint": endpoint, "source_normal": normal, "cpu_quantized_normal": cpu, "resident_shader_normal": candidate, "cpu_diffuse_multiplier": cpu_light, "resident_diffuse_multiplier": value}
    for stat in stats.values():
        stat["mean_absolute_diffuse_multiplier_error"] = stat.pop("sum") / max(1, stat["count"])
        stat["maximum_absolute_diffuse_multiplier_error"] = stat.pop("maximum")
    result = {"schema": 1, "status": "PASS" if samples and all(stat["maximum_absolute_diffuse_multiplier_error"] < 0.025 for stat in stats.values()) else "FAIL", "geometry": str(args.geometry), "geometry_sha256": sha(args.geometry), "actual_pose_receipt": str(args.poses), "actual_pose_receipt_sha256": sha(args.poses), "actual_sampled_pose_endpoints": samples, "maximum_positive_similarity_reconstruction_error": maximum_similarity_error, "official_overworld_light_directions": lights, "lighting_comparison": stats, "original_cpu_contract_normalizes": False, "production_modified": False, "boundary": "Real Mountaintop exported normals and captured local bone poses; official MC 1.21.1 overworld light directions. Similarity pose columns recover the normal rotation. This does not query the actual frame's GPU lights or prove fragment/final-image equivalence. Removing normalize restores the original length contract but does not remove the SNORM8 quantization ordering difference."}
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"status": result["status"], "pose_endpoints": samples, "lighting": stats, "receipt": str(args.output)}, ensure_ascii=False))


if __name__ == "__main__":
    main()
