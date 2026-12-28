"""Read-only actual LAN lift replacement verification, not native animation equivalence."""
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


def verify(root: Path, run: str) -> dict:
    checks, pictures, receipts, evidence = [], [], {}, {}

    def require(condition: bool, description: str) -> None:
        checks.append({"passed": bool(condition), "check": description})

    by_role = {}
    for role in ("host", "observer"):
        path = _project_path(root / f"build/guardian-lift-throw-{role}/lift-throw-evidence/{run}-{role}.json")
        data = json.loads(path.read_text(encoding="utf-8"))
        receipts[role] = data
        evidence[role] = {"path": str(path), "sha256": sha(path)}
        require(data["run_id"] == run and data["passed"] and data["stage"] == 3,
                f"{role}: both actual LAN cases finished")
        require(data["player_animator_installed"] and data["player_animator_version"] != "absent",
                f"{role}: optional PlayerAnimator really loaded")
        require(data["weapon"] == "destiny2mod:weapon_1946491241_gun"
                and data["new_weapon_export_performed"] is False,
                f"{role}: existing MOD weapon without export")
        require(data["native_skill_animation_verified"] is False
                and data["synthetic_ground_or_stop_used"] is False,
                f"{role}: manual action and natural collision boundaries")
        require(len(data["captures"]) == len(data["capture_views"])
                == len(data["capture_rendered_poses"]) == len(data["capture_hand_evidence"]) == 6,
                f"{role}: six complete actual render captures")
        cases = {}
        for filename, v, pose, hand in zip(data["captures"], data["capture_views"],
                                           data["capture_rendered_poses"], data["capture_hand_evidence"]):
            image = _project_path(Path(filename))
            if not image.is_absolute():
                image = _project_path(root / f"build/guardian-lift-throw-{role}" / image)
            require(image.is_file() and image.read_bytes()[:8] == b"\x89PNG\r\n\x1a\n",
                    f"{role}: real PNG {image.name}")
            label = hand["label"]
            require(image.name == f"{run}-{role}-{label}.png" and hand["stage"] == v["stage"],
                    f"{role}: screenshot label matches actual frame metadata")
            require(label not in cases, f"{role}: capture label is unique {label}")
            cases[label] = v
            pictures.append({"role": role, "path": str(image), "sha256": sha(image),
                             "view": v, "rendered_pose": pose, "hand_evidence": hand})
            if "active" in label:
                elapsed = v["time"] - v["start"]
                minimum, maximum = (5, 10) if "early" in label else (12, 21)
                require(v["action"] == 6 and v["clip"] == "pulse_throw" and v["duration"] == 26
                        and v["motionActive"] and v["layerActive"] and minimum <= elapsed < maximum,
                        f"{role}: mid-action authored throw remains active {label}")
                if "landed" in label:
                    require(v["grounded"], f"{role}: naturally landed while throw still active {label}")
                if role == "host" and v["stage"] == 1:
                    require(v["camera"] == "FIRST_PERSON" and abs(hand["hand_fov"] - 70) < .001
                            and len(hand.get("actual_hand_camera", [])) == 3,
                            "host: actual post-fix FP hand lens and socket recorded")
            else:
                require(v["action"] == 0 and not v["motionActive"] and not v["layerActive"]
                        and v["grounded"] and not v["reloading"] and not v["stateLock"],
                        f"{role}: natural final action/layer state clean {label}")
                if role == "host":
                    require(v["sourceAction"] == "idle", f"host: gun source state restored {label}")
            if role == "observer" or v["stage"] == 2:
                require(pose is not None and pose["stage"] == v["stage"]
                        and 0 <= v["time"] - pose["time"] <= 2,
                        f"{role}: actual current RenderPlayer pose {label}")
            require(v["weapon"] != "", f"{role}: actual owner weapon instance present {label}")
            require(v["camera"] == ("THIRD_PERSON_BACK" if role == "host" and v["stage"] == 2
                                    else "FIRST_PERSON"), f"{role}: intended real camera {label}")
        require(set(cases) == {f"case{s}-{phase}" for s in (1, 2)
                              for phase in ("early-active", "landed-active", "clean")},
                f"{role}: exact two-case early/landed/clean coverage")
        by_role[role] = cases
        for s in (1, 2):
            a, b, c = (cases[f"case{s}-{p}"] for p in ("early-active", "landed-active", "clean"))
            require(a["start"] == b["start"] and a["time"] < b["time"] < c["time"]
                    and a["weapon"] == b["weapon"] == c["weapon"],
                    f"{role} case {s}: same throw/weapon through landing and final cleanup")

    host, observer = receipts["host"], receipts["observer"]
    packet_records = {}
    for s in (1, 2):
        packets = {}
        for role, d in receipts.items():
            actual = [w["action"] for w in d["wire"] if w["stage"] == s and w["direction"] == "S2C"
                      and w.get("action") is not None]
            selected = {}
            for kind in (5, 6, 50):
                candidates = [(i, p) for i, p in enumerate(actual) if p["action"] == kind]
                require(len(candidates) == 1, f"{role} case {s}: exactly one real action wire {kind}")
                selected[kind] = candidates[0] if candidates else (-1, {})
            require(selected[5][0] < selected[6][0] < selected[50][0],
                    f"{role} case {s}: normal ordered START5 -> START6 -> STOP50")
            require(selected[50][1].get("start") == selected[5][1].get("start")
                    and selected[50][1].get("duration") == 0,
                    f"{role} case {s}: lift STOP targets original lift instance")
            require(all(p["action"] != 0 for p in actual),
                    f"{role} case {s}: natural landing emitted no generic STOP0")
            require(by_role[role][f"case{s}-landed-active"]["start"] == selected[6][1].get("start"),
                    f"{role} case {s}: landing capture retains original throw instance")
            packets[role] = {str(k): v[1] for k, v in selected.items()}
        require(packets["host"] == packets["observer"],
                f"case {s}: owner and observer receive identical six-field action payloads")
        packet_records[str(s)] = packets
        inputs = [w for w in host["wire"] if w["stage"] == s and w["direction"] == "C2S"]
        require(sum(w["kind"] == "jump_request" for w in inputs) == 1
                and sum(w["kind"] == "ability_request" for w in inputs) == 1,
                f"case {s}: actual one jump and one grenade C2S request")
        states = [v for v in host["server_snapshots"] if v["stage"] == s]
        landing_time = by_role["host"][f"case{s}-landed-active"]["time"]
        clean_time = by_role["host"][f"case{s}-clean"]["time"]
        require(any(v["players"] == 2 and v["busy"] > 0 and v["lift"] == 0 and v["grounded"]
                    and v["time"] <= landing_time for v in states),
                f"case {s}: authoritative lift ended while grounded throw remains busy")
        require(any(v["grenades"] > 0 and v["cooldown"] > 0 for v in states),
                f"case {s}: actual server grenade release and energy spend")
        require(states[0]["targetHealth"] == 200 and min(v["targetHealth"] for v in states) < 200,
                f"case {s}: real server target loses health after natural release")
        last_grenade = max((v["time"] for v in states if v["grenades"] > 0), default=clean_time)
        after_cleanup = [v for v in states if v["time"] > last_grenade]
        require(len(after_cleanup) >= 5 and len({v["targetHealth"] for v in after_cleanup}) == 1,
                f"case {s}: no further target damage after projectile entity cleanup")
        require(any(v["busy"] == v["lift"] == v["grenades"] == 0 and v["players"] == 2
                    and 0 < v["cooldown"] < 900 and landing_time < v["time"] <= clean_time for v in states),
                f"case {s}: server cleanup with spent cooldown precedes final capture")

    sources = []
    for file in (
        "src/main/java/com/atlanticpho/destiny2mod/network/GuardianActionPacket.java",
        "src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianActionSequence.java",
        "src/main/java/com/atlanticpho/destiny2mod/client/GuardianActionClient.java",
        "src/main/java/com/atlanticpho/destiny2mod/armor/RocketLiftEvents.java",
        "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeGunFov.java",
        "src/main/java/com/atlanticpho/destiny2mod/client/render/armor/ArcFirstPersonRenderer.java",
        "src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianLiftThrowClientSmoke.java",
        "tools/tests/run_guardian_lift_throw_clients.ps1",
        "tools/tests/verify_guardian_lift_throw_clients.py",
    ):
        p = _project_path(root / file)
        sources.append({"path": str(p), "sha256": sha(p)})
    return {"run_id": run, "passed": all(c["passed"] for c in checks),
            "checks": checks, "receipts": evidence, "action_packets": packet_records,
            "pictures": pictures, "sources": sources,
            "visual_review_automated": False, "native_skill_animation_verified": False,
            "generic_STOP0_protocol_gap_resolved": False,
            "scope": "Existing manual Arc lift replacement, actual ordered LAN packets and natural landing, two camera cases only"}


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=_project_path(Path(__file__)).resolve().parents[2])
    parser.add_argument("--run", required=True)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    result = verify(args.root, args.run)
    output = args.output or _project_path(args.root / f"build/guardian-lift-throw-client-smoke/{args.run}-verification.json")
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, indent=2, ensure_ascii=False), encoding="utf-8")
    failures = [c["check"] for c in result["checks"] if not c["passed"]]
    print(json.dumps({"passed": result["passed"], "checks": len(result["checks"]),
                      "failures": failures, "output": str(output)}, ensure_ascii=False))
    raise SystemExit(0 if result["passed"] else 1)
