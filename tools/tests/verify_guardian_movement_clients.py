"""Read-only verification of the independent empty-hand movement/control receipts.

This validates actual wire, movement and rendered model numbers. PNGs are hashed;
their appearance still requires inspection and is not inferred from those numbers.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path


def sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def verify(root: Path, run_id: str) -> dict:
    checks: list[dict] = []
    def require(condition: bool, message: str) -> None:
        checks.append({"passed": bool(condition), "check": message})
    receipts = {}
    pictures = []
    for role in ("host", "observer"):
        path = _project_path(root / f"build/guardian-movement-{role}/movement-evidence/{run_id}-{role}.json")
        data = json.loads(path.read_text(encoding="utf-8"))
        receipts[role] = data
        require(data["passed"] and data["run_id"] == run_id and data["stage"] == 7, f"{role}: fixture completed all six stages")
        require(data["player_animator_installed"] and data["player_animator_version"] != "absent", f"{role}: actual optional PlayerAnimator installed")
        require(data["native_skill_animation_verified"] is False and data["held_mod_weapon_verified"] is False, f"{role}: native and held-gun boundaries retained")
        require(len(data["captures"]) == 12, f"{role}: six active and six clean screenshots")
        active = {}
        clean = {}
        for picture, view, pose in zip(data["captures"], data["capture_views"], data["capture_rendered_poses"]):
            image = _project_path(Path(picture))
            if not image.is_absolute():
                image = _project_path(root / f"build/guardian-movement-{role}" / image)
            require(image.is_file() and image.read_bytes()[:8] == b"\x89PNG\r\n\x1a\n", f"{role}: actual PNG {image.name}")
            pictures.append({"role": role, "path": str(image), "sha256": sha(image), "view": view, "rendered_pose": pose})
            if image.name.endswith("-active.png"):
                active[view["stage"]] = (view, pose)
            elif image.name.endswith("-clean.png"):
                clean[view["stage"]] = view
        require(set(active) == set(range(1, 7)) and set(clean) == set(range(1, 7)), f"{role}: exact stage/capture coverage")
        for stage in range(1, 7):
            view, pose = active[stage]
            casting = stage in (2, 4, 6)
            require(view["action"] == (6 if casting else 0), f"{role} stage {stage}: actual action/control")
            require(clean[stage]["action"] == 0 and not clean[stage]["motionActive"], f"{role} stage {stage}: no residual action after release")
            if casting:
                require(view["motionActive"] and view["actionLayerActive"] and view["clip"] == "pulse_throw" and view["time"] - view["start"] >= 5, f"{role} stage {stage}: active rendered cast at a non-start frame")
            if stage in (3, 4):
                require(not view["grounded"] and view["y"] > 80.2, f"{role} stage {stage}: actual airborne screenshot")
            if stage in (5, 6):
                require(view["crouching"], f"{role} stage {stage}: actual crouch screenshot")
            if role == "host" and stage == 2:
                require(view["camera"] == "FIRST_PERSON", "host stage 2: actual first-person camera; hand appearance requires PNG review")
                continue
            require(pose is not None and pose["stage"] == stage and 0 <= view["time"] - pose["time"] <= 2, f"{role} stage {stage}: current RenderPlayer model witness")
            if pose is None:
                continue
            require(max(abs(pose["leftLegX"]), abs(pose["rightLegX"])) > .02, f"{role} stage {stage}: real lower-body rotation survives")
            if casting:
                require(abs(pose["leftArmX"]) > .5, f"{role} stage {stage}: authored upper-body cast remains")
            if stage in (5, 6):
                require(abs(pose.get("bodyPY", -100) - 3.2) < .01 and abs(pose.get("headPY", -100) - 4.2) < .01, f"{role} stage {stage}: real crouch chest/head pivots survive")
                require(all(abs(pose.get(leg + "PY", -100) - 12.2) < .01 and abs(pose.get(leg + "PZ", -100) - 4) < .01 for leg in ("leftLeg", "rightLeg")), f"{role} stage {stage}: real crouch lower pivots survive")
                require(pose["bodyX"] >= .49, f"{role} stage {stage}: real crouch inclination survives")
        receipts[role + "_evidence"] = {"path": str(path), "sha256": sha(path)}
    for stage in range(1, 7):
        samples = [s for s in receipts["host"]["server_snapshots"] if s["stage"] == stage]
        require(any(abs(s["z"] - 3.5) > .5 for s in samples), f"server stage {stage}: actual forward input changed authoritative position")
        if stage in (3, 4):
            require(any(not s["grounded"] and s["y"] > 80.5 for s in samples), f"server stage {stage}: actual airborne movement")
        if stage in (5, 6):
            require(any(s["crouching"] for s in samples), f"server stage {stage}: actual crouch input")
        if stage in (2, 4, 6):
            require(any(s["busy"] > 0 and s["grenadeCooldown"] > 0 for s in samples), f"server stage {stage}: actual ability budget/state")
            require(any(s["grenades"] > 0 for s in samples), f"server stage {stage}: actual grenade release entity")
    def packets(role: str) -> set:
        return {(p["packet"]["entityId"], p["packet"]["action"], p["packet"]["start"], p["packet"]["duration"]) for p in receipts[role]["inbound_packets"]}
    require(len(packets("host")) == 3 and packets("host") == packets("observer") and all(p[1] == 6 for p in packets("host")), "three exact action/start/duration packets reached both actual clients")
    sources = [
        "src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianActionDefinitions.java",
        "src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback.java",
        "src/main/java/com/atlanticpho/destiny2mod/client/GuardianActionClient.java",
        "src/main/java/com/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianActionComposition.java",
        "src/main/java/com/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianLocomotionAnimation.java",
        "src/main/java/com/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianGaitAnimation.java",
        "src/main/resources/assets/destiny2mod/guardian_animations/pulse_throw.json",
        "src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianMovementClientSmoke.java",
        "tools/tests/GuardianActionCompositionChecks.java", "tools/tests/run_guardian_movement_clients.ps1",
    ]
    return {"run_id": run_id, "passed": all(c["passed"] for c in checks), "checks": checks,
            "scope": "six empty-hand walk/jump/crouch control-and-manual-Arc-throw cases on actual LAN clients",
            "native_skill_animation_verified": False, "held_mod_weapon_verified": False,
            "numeric_composition_checks_passed": all(c["passed"] for c in checks), "manual_png_review_required": True,
            "receipts": {role: receipts[role + "_evidence"] for role in ("host", "observer")}, "pictures": pictures,
            "current_source_fingerprints_not_retroactive_build_proof": [{"path": str(_project_path(root / p)), "sha256": sha(_project_path(root / p))} for p in sources]}


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--run-id", required=True)
    parser.add_argument("--root", type=Path, default=_project_path(Path(__file__)).resolve().parents[2])
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    result = verify(args.root.resolve(), args.run_id)
    output = args.output or _project_path(args.root / f"build/guardian-movement-client-smoke/{args.run_id}-verification.json")
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    failures = [c["check"] for c in result["checks"] if not c["passed"]]
    print(json.dumps({"passed": result["passed"], "checks": len(result["checks"]), "failures": failures, "output": str(output)}, ensure_ascii=False))
    return 0 if result["passed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
