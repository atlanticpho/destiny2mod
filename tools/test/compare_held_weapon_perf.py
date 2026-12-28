#!/usr/bin/env python3
"""Compare actual fixed-frame held-item receipts; no simulated/derived GPU timings."""
import argparse
import json
from pathlib import Path


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("receipts", type=Path, nargs="+")
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    assert len(args.receipts) >= 2, "Supply at least two actual runs"
    sources = []
    for path in args.receipts:
        data = json.loads(path.read_text(encoding="utf-8"))
        assert data["schema"] == "actual_held_weapon_performance_v1"
        assert data["status"] == "PASS", (path, data.get("failure"))
        assert data["gl_errors"] == 0
        assert data["disposable_configuration_restored_exactly"] is True
        assert data["user_configuration_modified"] is False
        assert data["TAA_disabled_to_hide_defect"] is False
        assert data["screenshots_outside_measured_segment"] is True
        assert data["gpu_results_asynchronous_only"] is True
        assert data["fixed_measured_frames_per_scene"] == 120
        assert len(data["cases"]) == 12
        for case in data["cases"]:
            assert case["displayed_frames"] == 120
            assert case["gpu_queries_dropped"] == 0
            assert case["pending_gpu_queries"] == 0
            if case["gpu_timestamp_supported"]:
                assert case["actual_gpu_timestamp_ms"]["full_frame"]["samples"] == 120
            else:
                assert case["actual_gpu_timestamp_ms"] is None
        sources.append((path.parent.name, path, data))
    assert len({name for name, _, _ in sources}) == len(sources), "Run labels must be unique"
    assert all(s[2]["actual_gpu_device"] == sources[0][2]["actual_gpu_device"] for s in sources)
    photon = [s for s in sources if s[2]["actual_shaderpack_enabled"]]
    assert all(s[2]["actual_shaderpack_sha256"] == photon[0][2]["actual_shaderpack_sha256"] for s in photon)

    def key(case):
        return (case["weapon"], case["input"], case.get("shader"))

    tables = {name: {key(c): c for c in data["cases"]} for name, _, data in sources}
    keys = list(next(iter(tables.values())))
    assert all(set(table) == set(keys) for table in tables.values())

    def scoped(case, group, scope):
        values = case.get(group)
        if values is None:
            return None
        return values.get(scope, {}).get("sum_per_displayed_frame", 0.0)

    output = []
    for k in keys:
        row = {"weapon": k[0], "input": k[1], "shader": k[2], "runs": {}}
        for name, _, data in sources:
            case = tables[name][k]
            values = {
                "whole_frame_cpu_ms": scoped(case, "actual_cpu_ms", "full_frame"),
                "main_hand_cpu_ms": scoped(case, "actual_cpu_ms", "source_hand_main"),
                "off_hand_cpu_ms": scoped(case, "actual_cpu_ms", "source_hand_off"),
                "third_person_held_cpu_ms": scoped(case, "actual_cpu_ms", "source_third_person_main"),
                "third_person_shadow_cpu_ms": scoped(case, "actual_cpu_ms", "source_third_person_shadow"),
                "temporal_capture_cpu_ms": scoped(case, "actual_cpu_ms", "temporal_capture"),
                "temporal_uniform_cpu_ms": scoped(case, "actual_cpu_ms", "temporal_uniform"),
                "whole_frame_gpu_ms": scoped(case, "actual_gpu_timestamp_ms", "full_frame"),
                "main_hand_gpu_ms": scoped(case, "actual_gpu_timestamp_ms", "source_hand_main"),
                "third_person_held_gpu_ms": scoped(case, "actual_gpu_timestamp_ms", "source_third_person_main"),
                "whole_frame_allocated_bytes": scoped(case, "actual_thread_allocated_bytes", "full_frame"),
                "main_hand_allocated_bytes": scoped(case, "actual_thread_allocated_bytes", "source_hand_main"),
                "actual_vbo_draws": case["actual_vertex_buffer_draws_per_frame"].get("mean"),
                "displayed_frame_interval_ms": case["displayed_frame_interval_ms"].get("mean"),
                "actual_camera": case["actual_camera"],
                "actual_first_person": case["first_person"],
                "actual_resident_vbo_counters": case.get("actual_resident_vbo_counters"),
                "actual_resident_bone_matrix_contract": case.get("actual_resident_bone_matrix_contract"),
            }
            for scope in case["actual_cpu_ms"]:
                if scope.startswith(("photon_", "iris_fullscreen_", "native_")):
                    values[scope + "_cpu_ms"] = scoped(case, "actual_cpu_ms", scope)
                    values[scope + "_gpu_ms"] = scoped(case, "actual_gpu_timestamp_ms", scope)
            # Keep the observed distribution alongside per-frame sums. A single
            # driver/resource stall must not silently become a steady-state cost.
            values["scope_sample_statistics"] = {
                group: {
                    scope: stats for scope, stats in (case.get(group) or {}).items()
                    if scope in {"full_frame", "source_hand_main", "source_hand_off",
                                 "source_third_person_main", "source_third_person_shadow"}
                    or scope.startswith(("iris_fullscreen_", "native_", "temporal_"))
                }
                for group in ("actual_cpu_ms", "actual_gpu_timestamp_ms",
                              "actual_thread_allocated_bytes")
            }
            cpu = case["actual_cpu_ms"]["full_frame"]
            values["whole_frame_single_maximum_fraction_of_sum"] = (
                cpu["maximum"] / cpu["sum"] if cpu["sum"] else 0.0
            )
            values["single_frame_dominates_cpu_mean"] = (
                values["whole_frame_single_maximum_fraction_of_sum"] > 0.25
            )
            row["runs"][name] = values
            print(name, k[0], k[1], "shader" if k[2] else "factory",
                  "CPU", round(values["whole_frame_cpu_ms"], 4),
                  "hand", round(values["main_hand_cpu_ms"], 4),
                  "GPU", round(values["whole_frame_gpu_ms"], 4) if values["whole_frame_gpu_ms"] is not None else None)
        output.append(row)
    result = {
        "schema": "actual_held_weapon_performance_comparison_v1",
        "status": "PASS",
        "runs": [{"label": name, "receipt": str(path.resolve()),
                  "photon": data["actual_shaderpack_enabled"],
                  "test_temporal_bypass": data["test_only_temporal_feature_bypassed"],
                  "test_late_stage_diagnostic": data.get("test_only_late_stage_diagnostic", False)}
                 for name, path, data in sources],
        "all_metrics_per_actual_displayed_frame": True,
        "gpu_times_are_actual_async_timestamp_intervals": True,
        "gpu_time_is_not_reported_as_fps": True,
        "cases": output,
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
