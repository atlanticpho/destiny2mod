"""Read-only checks for one existing MOD gun and manual Arc action on two clients.

Actual PNGs are hashed, never treated as visual or native-conversion equivalence.
The server's final handshake is required: a remote action ending before a later
positive-control shot/reload is not evidence of the final clean weapon pose.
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
    checks, pictures, receipts, sources = [], [], {}, []

    def require(condition: bool, message: str) -> None:
        checks.append({"passed": bool(condition), "check": message})

    for role in ("host", "observer"):
        path = _project_path(root / f"build/guardian-weapon-action-{role}/weapon-action-evidence/{run_id}-{role}.json")
        data = json.loads(path.read_text(encoding="utf-8"))
        receipts[role] = data
        receipts[role + "_evidence"] = {"path": str(path), "sha256": sha(path)}
        require(data["run_id"] == run_id and data["passed"] and data["stage"] == 5,
                f"{role}: four actual stages completed")
        require(data["weapon"] == "destiny2mod:weapon_1946491241_gun",
                f"{role}: existing MOD gun, no vanilla substitute")
        require(data["player_animator_installed"] and data["player_animator_version"] != "absent",
                f"{role}: optional PlayerAnimator really loaded")
        require(data["native_skill_animation_verified"] is False
                and data["current_native_pose_backend_verified"] is False
                and data["new_weapon_export_performed"] is False,
                f"{role}: source/backend/export boundaries preserved")
        require(data["ads_reload_concurrency_policy_approved"] is False
                and data["third_person_weapon_reload_clip_declared"] is False,
                f"{role}: observed concurrency and missing TP gun clip are explicit")
        require(len(data["captures"]) == len(data["capture_views"])
                == len(data["capture_rendered_poses"]) == 8,
                f"{role}: eight complete screenshot/view/pose records")
        active, clean = {}, {}
        for filename, view, pose in zip(data["captures"], data["capture_views"], data["capture_rendered_poses"]):
            image = _project_path(Path(filename))
            if not image.is_absolute():
                image = _project_path(root / f"build/guardian-weapon-action-{role}" / image)
            require(image.is_file() and image.read_bytes()[:8] == b"\x89PNG\r\n\x1a\n",
                    f"{role}: actual PNG {image.name}")
            pictures.append({"role": role, "path": str(image), "sha256": sha(image),
                             "view": view, "rendered_pose": pose})
            if image.name.endswith("-active.png"):
                active[view["stage"]] = (view, pose)
            elif image.name.endswith("-clean.png"):
                clean[view["stage"]] = view
        require(set(active) == set(clean) == {1, 2, 3, 4}, f"{role}: exact stage coverage")
        ready = {r["stage"]: r for r in data.get("host_final_ready", [])}
        require(set(ready) == {1, 2, 3, 4}, f"{role}: four server-authoritative final handshakes")
        for stage in range(1, 5):
            a, pose = active[stage]
            c = clean[stage]
            require(a["holdingGun"] and c["holdingGun"]
                    and a["weaponInstance"] == c["weaponInstance"] != "",
                    f"{role} stage {stage}: same real weapon instance through active/clean")
            require(a["action"] == (0 if stage == 1 else 6),
                    f"{role} stage {stage}: correct observed action")
            if stage == 1:
                require(a["aiming"] and a["aimingProgress"] > .95,
                        f"{role} stage 1: real ADS reached full progress")
            else:
                require(a["motionActive"] and a["actionLayerActive"] and a["clip"] == "pulse_throw"
                        and 5 <= a["time"] - a["start"] < a["duration"],
                        f"{role} stage {stage}: non-start active action frame")
            require(c["action"] == 0 and not c["motionActive"] and not c["actionLayerActive"]
                    and not c["aiming"] and c["aimingProgress"] < .01 and not c["reloading"]
                    and not c["clientReloading"] and not c["clientStateLock"],
                    f"{role} stage {stage}: final action/aim/reload/lock neutral")
            r = ready.get(stage)
            require(r is not None and r["runId"] == run_id and r["weapon"] == c["weaponInstance"]
                    and r["time"] <= c["time"] and r["ammo"] == 1 and r["reserve"] == 3
                    and r["shots"] == (1 if stage <= 2 else 0),
                    f"{role} stage {stage}: screenshot follows authoritative final ammo/shot state")
            if role == "host":
                require(a["camera"] == ("THIRD_PERSON_BACK" if stage == 3 else "FIRST_PERSON")
                        and c["camera"] == a["camera"], f"host stage {stage}: actual intended camera")
                require(c["sourceAction"] == "idle", f"host stage {stage}: existing gun source state returns idle")
            if role == "observer" or stage == 3:
                require(pose is not None and pose["stage"] == stage
                        and 0 <= a["time"] - pose["time"] <= 2,
                        f"{role} stage {stage}: current RenderPlayer model witness")
                if stage >= 2 and pose is not None:
                    require(abs(pose["leftArmX"]) > .5,
                            f"{role} stage {stage}: authored arm transform survives held gun")

    host, observer = receipts["host"], receipts["observer"]
    require(host.get("host_final_ready") == observer.get("host_final_ready")
            and len(host.get("host_final_ready", [])) == 4,
            "both clients witnessed the same four authoritative final states")

    def wires(role: str, stage: int, kind: str, direction="S2C") -> list:
        return [w for w in receipts[role]["wire"] if w["stage"] == stage
                and w["kind"] == kind and w["direction"] == direction]

    for stage in range(1, 5):
        samples = [s for s in host["server_snapshots"] if s["stage"] == stage]
        require(bool(samples) and all(s["consumesAmmo"] for s in samples),
                f"server stage {stage}: actual survival ammo budget")
        instances = {s["weaponInstance"] for s in samples}
        require(len(instances) == 1 and next(iter(instances), "") != "",
                f"server stage {stage}: stable actual gun identity")
        require(any(s["ammo"] == 0 for s in samples) and any(s["reloadUntil"] > s["time"] for s in samples)
                and any(s["ammo"] == 1 and s["reserve"] == 3 for s in samples),
                f"server stage {stage}: real depletion and reserve transfer")
        r = next((r for r in host.get("host_final_ready", []) if r["stage"] == stage), None)
        require(r is not None and any(s["time"] == r["time"] and s["busy"] == 0 and s["cast"] == 0
                and s["reloadUntil"] == 0 and not s["reloading"] and not s["aiming"]
                and s["aimingProgress"] < .01 and s["ammo"] == r["ammo"]
                and s["reserve"] == r["reserve"] and s["acceptedShots"] == r["shots"] for s in samples),
                f"server stage {stage}: final handshake is an actual neutral server snapshot")
        hreload, oreload = wires("host", stage, "reload_reply"), wires("observer", stage, "reload_reply")
        require(len(hreload) == len(oreload) == 1 and hreload == oreload
                and hreload[0]["duration"] > 0 and hreload[0]["start"] > 0
                and not hreload[0]["flag"] and hreload[0]["intent"] != ""
                and hreload[0]["weapon"] in instances,
                f"stage {stage}: both clients received identical real reload instance/session/intent")
        if stage >= 2:
            hp, op = wires("host", stage, "guardian_action"), wires("observer", stage, "guardian_action")
            require(len(hp) == len(op) == 1 and hp == op
                    and hp[0]["action"] == 6 and hp[0]["duration"] == 26,
                    f"stage {stage}: exact original action/start/duration tracking packet")
            require(any(s["busy"] > 0 and s["grenadeCooldown"] > 0 for s in samples)
                    and any(s["grenades"] > 0 for s in samples),
                    f"server stage {stage}: actual skill budget and released entity")
        if stage >= 3:
            requests = wires("host", stage, "reload_request", "C2S")
            require(len(requests) == 1 and bool(hreload)
                    and requests[0]["intent"] == hreload[0]["intent"]
                    and requests[0]["weapon"] == hreload[0]["weapon"],
                    f"stage {stage}: production reload C2S matched actual ACK, no fallback retry")
            require(any(s["busy"] > 0 and s["reloading"] and s["reloadUntil"] > s["time"] for s in samples),
                    f"server stage {stage}: currently accepted real reload overlaps real throw")
            if hreload and wires("host", stage, "guardian_action"):
                delta = hreload[0]["start"] - wires("host", stage, "guardian_action")[0]["start"]
                require(delta < 0 if stage == 3 else 0 < delta < 26,
                        f"stage {stage}: actual reload-before/during ordering")

    shots = wires("host", 2, "shoot", "C2S")
    require(len(shots) == 2 and shots[0]["weapon"] == shots[1]["weapon"] != "",
            "stage 2: explicit busy authority probe and fresh positive physical shot both crossed C2S")
    inputs = [i for i in host["inputs"] if i["stage"] == 2]
    busy = [i for i in inputs if "during" in i["input"]]
    positive = [i for i in inputs if "positive gate control" in i["input"]]
    require(len(busy) == 2 and all(i["serverBusy"] > 0 and i["serverAmmo"] == 1
            and i["serverShots"] == 0 for i in busy), "stage 2: physical and wire probes occurred during authoritative busy")
    require(len(positive) == 1 and positive[0]["serverBusy"] == 0
            and positive[0]["serverAmmo"] == 1 and positive[0]["serverShots"] == 0,
            "stage 2: positive control starts only after rejected shots and completed action")
    samples = [s for s in host["server_snapshots"] if s["stage"] == 2]
    if positive:
        pre = [s for s in samples if s["time"] <= positive[0]["time"]]
        post = [s for s in samples if s["time"] > positive[0]["time"]]
        require(all(s["ammo"] == 1 and s["acceptedShots"] == 0 for s in pre)
                and any(s["ammo"] == 0 and s["acceptedShots"] == 1 for s in post),
                "stage 2: busy caused no ammo consumption; positive new edge really consumed ammo")
    require(len(wires("host", 1, "shoot", "C2S")) == 1
            and not wires("host", 3, "shoot", "C2S") and not wires("host", 4, "shoot", "C2S"),
            "exact control shot coverage, reload-overlap cases do not accidentally shoot")

    for filename in (
        "src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianWeaponActionClientSmoke.java",
        "tools/tests/run_guardian_weapon_action_clients.ps1",
        "src/main/java/com/atlanticpho/destiny2mod/client/gameplay/LocalPlayerShoot.java",
        "src/main/java/com/atlanticpho/destiny2mod/entity/shooter/LivingEntityShoot.java",
        "src/main/java/com/atlanticpho/destiny2mod/client/event/FirstPersonRenderGunEvent.java",
        "src/main/resources/assets/destiny2_gunpack/display/guns/weapon_1946491241_display.json",
        "src/main/resources/assets/destiny2_gunpack/geo_models/gun/weapon_1946491241_geo.json",
        "src/main/resources/assets/destiny2_gunpack/animations/weapon_1946491241_native.animation.provenance.json",
        "src/main/resources/assets/destiny2mod/guardian_animations/pulse_throw.json",
    ):
        path = _project_path(root / filename)
        sources.append({"path": str(path), "sha256": sha(path)})
    return {"run_id": run_id, "passed": all(c["passed"] for c in checks), "checks": checks,
            "scope": "one existing MOD grenade launcher with manual Arc action on actual LAN; four finite cases",
            "native_skill_animation_verified": False, "current_native_pose_backend_verified": False,
            "ads_reload_concurrency_policy_approved": False, "manual_png_review_required": True,
            "first_person_grip_framing_verified": False, "third_person_weapon_reload_clip_verified": False,
            "receipts": {r: receipts[r + "_evidence"] for r in ("host", "observer")}, "pictures": pictures,
            "current_source_fingerprints_not_retroactive_build_proof": sources}


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--run-id", required=True)
    parser.add_argument("--root", type=Path, default=_project_path(Path(__file__)).resolve().parents[2])
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    result = verify(args.root.resolve(), args.run_id)
    output = args.output or _project_path(args.root / f"build/guardian-weapon-action-client-smoke/{args.run_id}-verification.json")
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    failures = [c["check"] for c in result["checks"] if not c["passed"]]
    print(json.dumps({"passed": result["passed"], "checks": len(result["checks"]),
                      "failures": failures, "output": str(output)}, ensure_ascii=False))
    return 0 if result["passed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
