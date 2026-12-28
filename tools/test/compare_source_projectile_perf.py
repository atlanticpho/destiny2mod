#!/usr/bin/env python3
"""Compare real same-workload client receipts; never manufacture FPS or visual parity."""
import argparse
import json
from pathlib import Path


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("baseline", type=Path)
    parser.add_argument("fixed", type=Path)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    before = json.loads(args.baseline.read_text(encoding="utf-8"))
    after = json.loads(args.fixed.read_text(encoding="utf-8"))
    for receipt in (before, after):
        assert receipt["schema"] == "actual_source_projectile_perf_v1"
        assert receipt["status"] == "PASS", receipt.get("failure")
        assert receipt["gl_errors"] == 0
        assert receipt["disposable_configuration_restored_exactly"] is True
        assert receipt["user_configuration_modified"] is False
        assert receipt["TAA_disabled_to_hide_defect"] is False
    assert before["shaderpack_enabled"] == after["shaderpack_enabled"]
    if before["shaderpack_enabled"]:
        assert before["actual_shaderpack_sha256"] == after["actual_shaderpack_sha256"]

    def key(row):
        return (row["weapon"], row["simultaneous_requested"], row["entire_source_path_behind_real_wall"])

    old = {key(row): row for row in before["cases"]}
    new = {key(row): row for row in after["cases"]}
    assert old.keys() == new.keys()
    assert len(old) == 21

    def average(row, metric, default=None):
        value = row["actual_render"].get(metric)
        return value.get("mean", default) if isinstance(value, dict) else default

    def ratio(a, b):
        return b / a if a is not None and b is not None and a > 0 else None

    cases = []
    for k, a in old.items():
        b = new[k]
        data = {"weapon": k[0], "simultaneous": k[1], "occluded": k[2]}
        for metric in ("effect_cpu_ms", "actual_vbo_draws_per_effect_frame", "effect_thread_allocated_bytes"):
            first, last = average(a, metric), average(b, metric)
            data[metric] = {"baseline": first, "fixed": last, "fixed_over_baseline": ratio(first, last)}
        for metric in ("body_quads", "hdr_quads", "beam_quads"):
            first = a[metric] / a["measured_frames"]
            last = b[metric] / b["measured_frames"]
            data[metric + "_per_frame"] = {"baseline": first, "fixed": last, "fixed_over_baseline": ratio(first, last)}
        data["frame_cpu_ms"] = {"baseline": a["frame_cpu_ms"].get("mean"), "fixed": b["frame_cpu_ms"].get("mean")}
        if k[0] != "idle":
            for row in (a, b):
                active = row["active_source_paths_per_frame"]
                assert active["mean"] == k[1], (k, active)
                assert active["maximum"] == k[1], (k, active)
                probes = row["actual_render"]["actual_fbo_pixel_probes"]
                assert probes, (k, "No actual before/after framebuffer probe")
                for probe in probes:
                    if k[2]:
                        assert probe["changed_pixels"] == 0, (k, "Source effect leaked through opaque wall", probe)
                    else:
                        assert probe["changed_pixels"] > 0, (k, "Source effect disappeared", probe)
            data["actual_fbo_pixel_probes"] = {
                "baseline": a["actual_render"]["actual_fbo_pixel_probes"],
                "fixed": b["actual_render"]["actual_fbo_pixel_probes"],
            }
        cases.append(data)
    result = {
        "schema": "same_workload_source_projectile_perf_comparison_v1",
        "shaderpack_enabled": after["shaderpack_enabled"],
        "actual_shaderpack": after.get("actual_shaderpack"),
        "baseline_receipt": str(args.baseline.resolve()),
        "fixed_receipt": str(args.fixed.resolve()),
        "same_controlled_packet_concurrency_confirmed": True,
        "all_visible_effects_confirmed_in_actual_framebuffer": True,
        "all_fully_occluded_effects_absent_in_actual_framebuffer": True,
        "cpu_timing_is_not_gpu_timestamp": True,
        "full_visual_parity_verified": False,
        "cases": cases,
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    for row in cases:
        cpu = row["effect_cpu_ms"]
        draw = row["actual_vbo_draws_per_effect_frame"]
        print(row["weapon"], row["simultaneous"], "wall" if row["occluded"] else "visible",
              f"CPU {cpu['baseline']:.3f}->{cpu['fixed']:.3f} ms" if cpu["baseline"] is not None else "CPU n/a",
              f"draw {draw['baseline']:.1f}->{draw['fixed']:.1f}" if draw["baseline"] is not None else "draw n/a")


if __name__ == "__main__":
    main()
