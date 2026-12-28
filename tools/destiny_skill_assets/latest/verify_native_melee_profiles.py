"""Validate MC melee adapters against independent source catalogue/clip facts.

This is a configuration regression check, not a server/collision/visual test.
Run the isolated destiny2mod_native_melee GameTests for real MC state boundaries.
"""
from __future__ import annotations
import argparse
import hashlib
import json
import math
import re
from pathlib import Path


def verify(project: Path) -> dict:
    profile_path = project / "src/main/resources/data/destiny2mod/guardian_native_melee_gameplay.json"
    catalogue_path = project / "src/main/resources/data/destiny2mod/guardian_skill_definitions.json"
    animation_path = project / "src/main/java/com/atlanticpho/destiny2mod/ability/NativeMeleeAnimations.java"
    profiles = json.loads(profile_path.read_text(encoding="utf-8"))
    catalogue = json.loads(catalogue_path.read_text(encoding="utf-8"))
    rows = profiles["entries"]
    expected = {2543177538, 4220332374, 2299867342, 4016776975, 4016776972, 852252789, 1470370539, 1470370538, 2028772231}
    assert profiles["parameter_origin"] == "MC_adapter" and profiles["native_release_timing_confirmed"] is False
    assert profiles["semantic_manifest_version"] == catalogue["manifest_version"]
    assert len(rows) == len(expected) and {row["inventory_hash"] for row in rows} == expected
    source_rows = {(row["character_class"], row["element"], row["inventory_hash"]): row for row in catalogue["entries"] if row["category"] == "melee"}
    # Durations belong to already-bound animation entries, not the new gameplay
    # data. A release after recovery would never fire through the actual server gate.
    duration = {int(h): int(ticks) for h, ticks in re.findall(r"new Entry\((\d+)L,[^\n]+?,(\d+)\)", animation_path.read_text(encoding="utf-8"))}
    checks = []
    for row in rows:
        source = source_rows[(row["character_class"], row["element"], row["inventory_hash"])]
        assert row["name_zh"] == source["name_zh"] and row["description_zh"] == source["description_zh"]
        assert 0 <= row["release_tick"] < duration[row["inventory_hash"]]
        assert 20 <= row["cooldown_ticks"] <= 2400 and 0 < row["speed"] <= 3.8
        assert 1 <= row["projectiles"] <= 8 and 0 <= row["spread_degrees"] <= 45
        for value in row["payload"].values():
            if isinstance(value, (int, float)):
                assert math.isfinite(value)
        checks.append({"inventory_hash": row["inventory_hash"], "name_zh": row["name_zh"], "release_tick_MC": row["release_tick"], "bound_animation_ticks": duration[row["inventory_hash"]], "source_semantics_exact": True})
    by_hash = {row["inventory_hash"]: row for row in rows}
    assert by_hash[2543177538]["payload"]["freeze_ticks"] > 0
    assert by_hash[4220332374]["payload"]["bounces"] >= 1
    assert by_hash[2299867342]["payload"]["volatile_ticks"] > 0 and by_hash[2299867342]["payload"]["knockback"] > 0
    assert by_hash[4016776975]["payload"]["ignite_scorched"] is True
    assert by_hash[4016776972]["projectiles"] == 3 and by_hash[4016776972]["payload"]["scorch_stacks"] > 0
    assert by_hash[852252789]["payload"]["recoverable"] is True and 0 < by_hash[852252789]["pickup_energy_fraction"] <= 1
    assert by_hash[1470370539]["projectiles"] == 3 and by_hash[1470370539]["payload"]["splash_damage"] > 0
    assert by_hash[1470370538]["projectiles"] >= 3 and by_hash[1470370538]["payload"]["scorch_stacks"] > 0
    assert by_hash[2028772231]["dash_ticks"] > 0 and by_hash[2028772231]["delayed_ticks"] > 0
    assert "remaining_boundaries" in profiles and len(profiles["remaining_boundaries"]) >= 3
    return {"schema": 1, "passed": True, "scope": "Bundled MC profile semantic and reachable-timeline regression only", "profiles": len(rows), "checks": checks,
            "files": {str(path.relative_to(project)): hashlib.sha256(path.read_bytes()).hexdigest() for path in (profile_path, catalogue_path, animation_path)},
            "server_physics_verified": False, "native_event_timing_verified": False, "visual_verified": False, "multiplayer_verified": False,
            "server_boundary_tests": "src/gameTest/java/com/atlanticpho/destiny2mod/gametest/NativeMeleeGameplayTests.java; namespace destiny2mod_native_melee"}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--project", type=Path, default=Path(__file__).resolve().parents[3])
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    result = verify(args.project.resolve())
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(result, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
