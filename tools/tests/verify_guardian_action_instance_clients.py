"""Read-only v19 actual LAN receipts and exact seven-field packet/render evidence."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def cast(p):
    return p["instance"] >> 32


def publication(p):
    return p["instance"] & 0xffffffff


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--run", required=True)
    ap.add_argument("--out", type=Path, required=True)
    args = ap.parse_args()
    if args.out.exists():
        raise SystemExit("Refusing to overwrite validation")
    checks, pictures, receipts, packet_evidence = [], [], {}, []

    def require(ok, name):
        checks.append({"passed": bool(ok), "check": name})

    for role in ("host", "observer"):
        path = _project_path(ROOT / f"build/guardian-action-instance-{role}/instance-evidence/{args.run}-{role}.json")
        d = json.loads(path.read_text(encoding="utf-8"))
        receipts[role] = {"path": str(path), "sha256": sha(path), "data": d}
        require(d["passed"] and d["run_id"] == args.run and d["stage"] == 3, f"{role}: actual two-case LAN completed")
        require(d["protocol"] == "19" and d["player_animator_installed"] and d["player_animator_version"] != "absent", f"{role}: v19 and real PlayerAnimator loaded")
        require(d["native_skill_animation_verified"] is False and d["new_weapon_export_performed"] is False, f"{role}: existing manual action/weapon scope")
        require(d["actual_packet_delivery_reordered_for_test"] is True and d["fixture_budget_replenished_between_canceled_and_fresh_cast"] is True, f"{role}: explicit packet-delay and charge-fixture boundaries")
        require(d["weapon"] == "destiny2mod:weapon_1946491241_gun", f"{role}: existing actual MOD gun")
        require(len(d["captures"]) == len(d["capture_views"]) == len(d["capture_hand_evidence"]) == 5, f"{role}: five real rendered frames")
        labels = set()
        for filename, view, pose, hand in zip(d["captures"], d["capture_views"], d["capture_rendered_poses"], d["capture_hand_evidence"]):
            picture = _project_path(Path(filename))
            if not picture.is_absolute():
                picture = _project_path(ROOT / f"build/guardian-action-instance-{role}" / picture)
            label = hand["label"]
            labels.add(label)
            require(picture.is_file() and picture.read_bytes()[:8] == b"\x89PNG\r\n\x1a\n", f"{role}: actual PNG {label}")
            require(picture.name == f"{args.run}-{role}-{label}.png" and hand["stage"] == view["stage"], f"{role}: frame/label association {label}")
            active = "fresh-active" in label
            require(view["action"] == (6 if active else 0) and view["motionActive"] == active and view["layerActive"] == active, f"{role}: actual current action/layer {label}")
            if active:
                require(view["clip"] == "pulse_throw" and view["duration"] == 26 and 5 <= view["time"] - view["start"] < 16, f"{role}: real mid-action fresh throw {label}")
            else:
                require(not view["reloading"] and not view["stateLock"], f"{role}: weapon state clean {label}")
            require(view["weapon"] != "", f"{role}: real weapon instance {label}")
            expected = "THIRD_PERSON_BACK" if role == "host" and view["stage"] == 2 else "FIRST_PERSON"
            require(view["camera"] == expected, f"{role}: intended real view {label}")
            if role == "observer" or view["stage"] == 2:
                require(pose is not None and pose["stage"] == view["stage"] and 0 <= view["time"] - pose["time"] <= 2, f"{role}: actual RenderPlayer pose {label}")
            if role == "host" and view["stage"] == 1 and active:
                require(abs(hand["hand_fov"] - 70) < .001 and len(hand.get("actual_hand_camera", [])) == 3, "host: actual FP lens/socket while fresh throw survives stale controls")
            pictures.append({"role": role, "label": label, "path": str(picture), "sha256": sha(picture), "view": view, "pose": pose, "hand": hand})
        require(labels == {"case1-fresh-active", "case1-clean", "case2-cancel-clean", "case2-fresh-active", "case2-clean"}, f"{role}: exact active/canceled/final frame coverage")
        for stage in (1, 2):
            ws = [w for w in d["wire"] if w["stage"] == stage and w.get("action")]
            observed = [w["action"] for w in ws if w["disposition"] == "observed_original"]
            delivered = [w["action"] for w in ws if w["disposition"] == "delivered"]
            starts = [p for p in observed if p["action"] == 6]
            require(len(starts) == 2, f"{role}/{stage}: two actual server throw packets")
            if len(starts) != 2:
                continue
            old, fresh = starts
            stops = [p for p in observed if p["action"] == 0 and p["instance"] == old["instance"]]
            clears = [p for p in observed if p["action"] == 51 and cast(old) < cast(p) < cast(fresh)]
            require(len(stops) == 1 and len(clears) == 2, f"{role}/{stage}: exact original STOP plus Solar-cancel and Arc-return lifecycle barriers")
            require(cast(old) != cast(fresh) and publication(old) < publication(fresh), f"{role}/{stage}: distinct cast and increasing publication")
            require(all(p in observed for p in delivered) and len(observed) == len(delivered), f"{role}/{stage}: delay only, actual packet fields unchanged and delivered once")
            require(all(p["instance"] > 0 and publication(p) > 0 for p in observed), f"{role}/{stage}: all production actions have valid seventh field")
            if stops and clears:
                stop, clear = stops[0], clears[0]
                require(stop["start"] == old["start"] and stop["duration"] == 0, f"{role}/{stage}: original target STOP retains start and wire control shape")
                if stage == 1:
                    require(delivered.index(fresh) < delivered.index(stop) < min(delivered.index(c) for c in clears), f"{role}/{stage}: actual fresh START then stale STOP/both CLEARs")
                else:
                    require(delivered.index(stop) < delivered.index(clear) < delivered.index(old) < delivered.index(fresh), f"{role}/{stage}: actual STOP/CLEAR before delayed old START")
            active_view = next(v for v, hand in zip(d["capture_views"], d["capture_hand_evidence"]) if hand["label"] == f"case{stage}-fresh-active")
            require(active_view["start"] == fresh["start"] and active_view["duration"] == fresh["duration"], f"{role}/{stage}: rendered fresh action retains original start/duration")
            # Tick-local fixture stage labels can change at different instants on each client.
            # Compare actual packet identities inside the old/fresh cast interval, not prepare/cleanup edges.
            interval = [p for p in observed if p in [old, *stops, *clears, fresh]]
            packet_evidence.append({"role": role, "stage": stage, "observed_original": observed, "delivered": delivered, "cast_interval_originals": interval})
    host = receipts["host"]["data"]
    require(len(host["canceled_snapshots"]) == 2 and all(s["grenades"] == 0 and s["targetHealth"] == 200 and s["cooldown"] > 0 for s in host["canceled_snapshots"]), "server: both canceled casts produce no grenade or late damage and do not refund")
    for stage in (1, 2):
        last = [s for s in host["server_snapshots"] if s["stage"] == stage][-1]
        require(last["busy"] == last["grenades"] == 0 and 0 < last["cooldown"] < 900 and last["targetHealth"] < 200, f"server/{stage}: fresh cast damage positive and final state clean")
        a = next(p for p in packet_evidence if p["role"] == "host" and p["stage"] == stage)
        b = next(p for p in packet_evidence if p["role"] == "observer" and p["stage"] == stage)
        require(a["cast_interval_originals"] == b["cast_interval_originals"], f"LAN/{stage}: owner/remote exact seven-field originals agree inside real cast interval")
    result = {"passed": all(c["passed"] for c in checks), "run_id": args.run, "checks": checks,
              "receipts": {k: {a: b for a, b in v.items() if a != "data"} for k, v in receipts.items()},
              "packets": packet_evidence, "pictures": pictures, "validator": {"path": str(_project_path(Path(__file__)).resolve()), "sha256": sha(_project_path(Path(__file__)))},
              "native_accepted_skill_samples": 0, "all_skill_multiplayer_accepted": False,
              "scope": "Existing authored Arc v19 ownership, test-only reordering of actual decoded production packets on real LAN; test replenishes charge between canceled/fresh casts."}
    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(("PASS" if result["passed"] else "FAIL"), len(checks), args.out, sha(args.out))
    if not result["passed"]:
        print(json.dumps([c for c in checks if not c["passed"]], indent=2))
    raise SystemExit(0 if result["passed"] else 1)


if __name__ == "__main__":
    main()
