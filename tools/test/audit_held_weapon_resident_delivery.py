#!/usr/bin/env python3
"""Audit actual held-item delivery receipts without starting Minecraft or changing input.

Failed/partial baseline receipts stay failed and cannot become a full-run comparison.
GPU timestamp intervals are reported in milliseconds, never inverted into FPS.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
from pathlib import Path


LABELS = (
    "vanilla-resident-delivery", "vanilla-resident-third-delivery",
    "photon-resident-delivery", "photon-resident-third-delivery",
)
FACTORY_GUNS = {"weapon_4230965989", "weapon_1594120904"}
MATRIX_ERRORS = ("missing_source_bones", "unmatched_draws", "unconsumed_captures",
                 "nonfinite_matrices", "matrix_mismatches")
MATRIX_DELTAS = ("maximum_local_pose_absolute_error",
                 "maximum_captured_model_view_absolute_error",
                 "maximum_captured_projection_absolute_error")


def key(case):
    return case["weapon"], case["input"], case.get("shader")


def metric(case, group, scope, field="sum_per_displayed_frame"):
    # Missing observer scopes are unavailable, not a measured zero.
    return (case.get(group) or {}).get(scope, {}).get(field)


def case_metrics(case):
    return {
        "weapon": case["weapon"], "input": case["input"], "shader": case.get("shader"),
        "actual_camera": case["actual_camera"],
        "whole_cpu_ms": metric(case, "actual_cpu_ms", "full_frame"),
        "whole_cpu_p50_ms": metric(case, "actual_cpu_ms", "full_frame", "p50"),
        "whole_cpu_p99_ms": metric(case, "actual_cpu_ms", "full_frame", "p99"),
        "whole_cpu_maximum_ms": metric(case, "actual_cpu_ms", "full_frame", "maximum"),
        "first_person_main_cpu_ms": metric(case, "actual_cpu_ms", "source_hand_main"),
        "third_person_main_cpu_ms": metric(case, "actual_cpu_ms", "source_third_person_main"),
        "third_person_shadow_cpu_ms": metric(case, "actual_cpu_ms", "source_third_person_shadow"),
        "whole_gpu_ms": metric(case, "actual_gpu_timestamp_ms", "full_frame"),
        "first_person_main_gpu_ms": metric(case, "actual_gpu_timestamp_ms", "source_hand_main"),
        "third_person_main_gpu_ms": metric(case, "actual_gpu_timestamp_ms", "source_third_person_main"),
        "whole_allocated_bytes": metric(case, "actual_thread_allocated_bytes", "full_frame"),
        "first_person_main_allocated_bytes": metric(case, "actual_thread_allocated_bytes", "source_hand_main"),
        "third_person_main_allocated_bytes": metric(case, "actual_thread_allocated_bytes", "source_third_person_main"),
        "actual_vbo_draws_per_displayed_frame": case["actual_vertex_buffer_draws_per_frame"]["mean"],
        "resident_cache_delta": (case.get("actual_resident_vbo_counters") or {}).get("delta"),
        "third_person_streamed_vertices": (case.get("actual_resident_bone_matrix_contract") or {}).get("actual_third_person_streamed_vertex_submissions"),
        "third_person_scope_actual_draws": case.get("actual_vbo_draws_inside_third_person_item_scopes"),
        "outside_third_person_scope_actual_draws": case.get("actual_vbo_draws_outside_third_person_item_scopes"),
    }


def audit(path, final=False, photon=None, third=None):
    data = json.loads(path.read_text(encoding="utf-8"))
    assert data["schema"] == "actual_held_weapon_performance_v1", path
    assert data["status"] == "PASS", (path, data.get("failure"))
    assert len(data["cases"]) == 12, path
    assert len({key(case) for case in data["cases"]}) == 12, path
    for field in ("disposable_configuration_restored_exactly", "screenshots_outside_measured_segment",
                  "gpu_results_asynchronous_only"):
        assert data[field] is True, (path, field)
    for field in ("user_configuration_modified", "TAA_disabled_to_hide_defect", "old_export_used"):
        assert data[field] is False, (path, field)
    assert data["gl_errors"] == 0 and data["fixed_measured_frames_per_scene"] == 120, path
    if photon is not None:
        assert data["actual_shaderpack_enabled"] is photon, path
    if third is not None:
        assert data.get("ordinary_gun_third_person_cases", False) is third, path
    if final:
        assert data["resident_cache_required"] is True, path
        assert data["test_only_temporal_feature_bypassed"] is False, path
        assert data["test_only_late_stage_diagnostic"] is False, path
        assert data["warmup_requires_actual_selected_item_and_material"] is True, path
    if data["actual_shaderpack_enabled"]:
        assert data["actual_shaderpack_options"]["TAA"] == "true", path

    summaries = []
    for case in data["cases"]:
        assert case["displayed_frames"] == 120, (path, key(case))
        assert case["gpu_queries_dropped"] == case["pending_gpu_queries"] == 0, (path, key(case))
        assert case["gpu_query_results_read_only_after_available"] is True, (path, key(case))
        assert case["actual_cpu_ms"]["full_frame"]["samples"] == 120, (path, key(case))
        if case["gpu_timestamp_supported"]:
            assert case["actual_gpu_timestamp_ms"]["full_frame"]["samples"] == 120, (path, key(case))
        else:
            assert case["actual_gpu_timestamp_ms"] is None, (path, key(case))
        if case["input"] == "ads_still":
            assert case["actual_aim_progress"] > .99, (path, key(case))
        if final:
            expected_third = third or case["weapon"] == "weapon_3487253372"
            assert case["first_person"] is (not expected_third), (path, key(case))
            assert case["actual_camera"] == ("THIRD_PERSON_BACK" if expected_third else "FIRST_PERSON"), (path, key(case))
            if data["actual_shaderpack_enabled"] and case["first_person"] and case["weapon"] != "empty":
                assert case["actual_temporal_valid_uniform_reads"] > 0, (path, key(case))
            counters = case["actual_resident_vbo_counters"]
            assert counters["counter_owner"] == "SourceSwordMeshRender", (path, key(case))
            assert counters["actual_measured_frames_only"] is True, (path, key(case))
            for name, delta in counters["delta"].items():
                per_frame = counters["per_displayed_frame"][name]
                assert per_frame["samples"] == 120 and per_frame["sum"] == delta, (path, key(case), name)
            contract = case["actual_resident_bone_matrix_contract"]
            assert contract["valid"] is True and not contract["errors"], (path, key(case))
            assert contract["enqueued"] == contract["actual_draws"] == contract["captured_records_validated"], (path, key(case))
            assert all(contract[name] == 0 for name in MATRIX_ERRORS + MATRIX_DELTAS), (path, key(case))
            assert counters["delta"]["drawn_meshes"] == contract["actual_draws"], (path, key(case))
            assert contract["native_space_records"] + contract["iris_local_space_records"] == contract["actual_draws"], (path, key(case))
            if case["weapon"] == "weapon_4230965989" and case.get("shader") is None:
                assert counters["delta"]["cache_hits"] > 0 and contract["actual_draws"] > 0, (path, key(case))
                assert counters["delta"]["uploaded_meshes"] == counters["delta"]["uploaded_vertices"] == 0, (path, key(case))
                if data["actual_shaderpack_enabled"]:
                    assert contract["native_space_records"] == 0 and contract["iris_local_space_records"] > 0, (path, key(case))
                else:
                    assert contract["native_space_records"] > 0 and contract["iris_local_space_records"] == 0, (path, key(case))
            if case["weapon"] != "empty":
                assert case["actual_draws_inside_observed_scopes"] > 0 or case.get("actual_deferred_third_person_mesh_submission") is True, (path, key(case))
                if case.get("actual_deferred_third_person_mesh_submission"):
                    assert contract["actual_streamed_vertex_submissions"] > 0, (path, key(case))
            screenshot = _project_path(Path(case["actual_screenshot"]))
            raw = screenshot.read_bytes()
            assert raw[:8] == b"\x89PNG\r\n\x1a\n", screenshot
            width, height = struct.unpack(">II", raw[16:24])
            assert width > 0 and height > 0, screenshot
            row = case_metrics(case)
            row["actual_screenshot"] = {"path": str(screenshot), "width": width, "height": height,
                                         "sha256": hashlib.sha256(raw).hexdigest()}
            row["matrix_contract"] = {name: contract[name] for name in (
                "enqueued", "actual_draws", "captured_records_validated", "local_pose_changes_for_same_vbo",
                "native_space_records", "iris_local_space_records", "actual_streamed_vertex_submissions",
                *(("actual_model_draws", "actual_model_stream_uploads", "actual_model_stream_vertices")
                  if "actual_model_draws" in contract else
                  ("actual_legacy_vbo_path_calls", "actual_legacy_vbo_uploads", "actual_legacy_uploaded_vertices")),
                *MATRIX_ERRORS, *MATRIX_DELTAS)}
            summaries.append(row)
        else:
            summaries.append(case_metrics(case))
    return data, summaries


def comparison(before_label, before, after_label, after):
    old = {key(case): case for case in before["cases"]}
    new = {key(case): case for case in after["cases"]}
    assert set(old) == set(new)
    rows = []
    for case_key in old:
        b, a = case_metrics(old[case_key]), case_metrics(new[case_key])
        changes = {}
        for field in ("whole_cpu_ms", "first_person_main_cpu_ms", "third_person_main_cpu_ms",
                      "whole_gpu_ms", "whole_allocated_bytes", "first_person_main_allocated_bytes"):
            changes[field] = {"before": b[field], "after": a[field],
                              "reduction_percent": None if b[field] in (None, 0) or a[field] is None
                              else 100 * (1 - a[field] / b[field])}
        rows.append({"weapon": case_key[0], "input": case_key[1], "shader": case_key[2],
                     "metrics": changes, "before_whole_cpu_p50_ms": b["whole_cpu_p50_ms"],
                     "after_whole_cpu_p50_ms": a["whole_cpu_p50_ms"],
                     "before_whole_cpu_maximum_ms": b["whole_cpu_maximum_ms"],
                     "after_whole_cpu_maximum_ms": a["whole_cpu_maximum_ms"]})
    return {"before": before_label, "after": after_label, "complete_pass_receipts": True, "cases": rows}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--runtime", type=Path, default=_project_path(Path("build/fallen-client-smoke/held-weapon-perf-runtime")))
    parser.add_argument("--output", type=Path, default=_project_path(Path("build/held-weapon-perf-20261009/delivery-receipt-audit.json")))
    args = parser.parse_args()
    final = {}
    runs = []
    for label in LABELS:
        path = args.runtime / label / "acceptance.json"
        data, rows = audit(path, final=True, photon=label.startswith("photon"), third="-third-" in label)
        final[label] = data
        runs.append({"label": label, "receipt": str(path.resolve()), "status": data["status"], "cases": rows})
    assert len({json.dumps(data["actual_gpu_device"]) for data in final.values()}) == 1
    photon_hashes = {data["actual_shaderpack_sha256"] for data in final.values() if data["actual_shaderpack_enabled"]}
    assert len(photon_hashes) == 1

    photon_before, _ = audit(args.runtime / "photon-on" / "acceptance.json")
    native_before, _ = audit(args.runtime / "vanilla-resident-final" / "acceptance.json")
    assert photon_before["actual_gpu_device"] == native_before["actual_gpu_device"] == next(iter(final.values()))["actual_gpu_device"]
    assert photon_before["actual_shaderpack_sha256"] in photon_hashes
    full_comparisons = [
        comparison("photon-on", photon_before, "photon-resident-delivery", final["photon-resident-delivery"]),
        comparison("vanilla-resident-final", native_before, "vanilla-resident-delivery", final["vanilla-resident-delivery"]),
    ]

    partial_path = args.runtime / "vanilla-before" / "acceptance.json"
    partial = json.loads(partial_path.read_text(encoding="utf-8"))
    assert partial["status"] == "FAIL" and len(partial["cases"]) == 9
    partial_cases = [case for case in partial["cases"]
                     if case["weapon"] in FACTORY_GUNS and case.get("shader") is None]
    assert len(partial_cases) == 6
    assert all(case["displayed_frames"] == 120 and case["gpu_queries_dropped"] == 0
               and case["pending_gpu_queries"] == 0 and case["actual_draws_inside_observed_scopes"] > 0
               for case in partial_cases)
    result = {
        "schema": "actual_held_resident_delivery_receipt_audit_v1", "status": "PASS",
        "final_actual_runs": runs, "complete_pass_baseline_comparisons": full_comparisons,
        "partial_baseline": {"receipt": str(partial_path.resolve()), "original_status": "FAIL",
                             "original_case_count": 9, "original_failure": partial.get("failure"),
                             "eligible_factory_first_person_cases": [case_metrics(case) for case in partial_cases],
                             "promoted_to_full_pass": False, "included_in_complete_comparison": False},
        "gpu_metrics_are_actual_timestamp_ms_not_fps": True,
        "missing_old_observer_fields_are_not_forged_zero": True,
        "final_pixel_equivalence_automatically_proven": False,
        "boundary": "Actual fixed-frame CPU/allocation/draw/async GPU receipts. Matrix arguments, cache residency, actual submissions and screenshots verified; screenshots require visual review for appearance. Idle/turn/ADS cases do not exercise firing or reload. Additional third-person observations are not synthetic zero baselines. Cold outlier maximums and medians are retained.",
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    for run in runs:
        print(run["label"], "PASS", len(run["cases"]), "cases")
        for case in run["cases"]:
            if case["weapon"] == "weapon_4230965989" and case["shader"] is None:
                print(" ", case["input"], "CPU", round(case["whole_cpu_ms"], 4),
                      "hand", case["first_person_main_cpu_ms"], "3P", case["third_person_main_cpu_ms"],
                      "GPU", round(case["whole_gpu_ms"], 4) if case["whole_gpu_ms"] is not None else None,
                      "cache", case["resident_cache_delta"])
    print("audit", args.output.resolve())


if __name__ == "__main__":
    main()
