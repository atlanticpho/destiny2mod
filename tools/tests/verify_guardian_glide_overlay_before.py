"""Read-only proof of the normal-glide overlay defect, not fixed behavior acceptance."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]


def digest(path):
    h = hashlib.sha256()
    with path.open("rb") as f:
        for block in iter(lambda: f.read(1024 * 1024), b""):
            h.update(block)
    return h.hexdigest()


def reference(path):
    return {"path": str(path.resolve()), "sha256": digest(path)}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--run", required=True)
    p.add_argument("--logs", type=Path, required=True)
    p.add_argument("--out", type=Path, required=True)
    a = p.parse_args()
    if a.out.exists():
        raise SystemExit("Refusing to overwrite before evidence")
    checks, receipts, pictures = [], {}, []

    def need(ok, label):
        checks.append({"passed": bool(ok), "check": label})

    for role in ("host", "observer"):
        path = _project_path(ROOT / f"build/guardian-glide-overlay-{role}/overlay-evidence/{a.run}-{role}.json")
        d = json.loads(path.read_text(encoding="utf-8"))
        receipts[role] = {"data": d, **reference(path)}
        need(d["experiment_completed"] and d["stage"] == 5 and not d["behavior_correct"], f"{role}: before experiment completed, behavior explicitly incorrect")
        need(d["protocol"] == "19" and d["player_animator_installed"] and d["native_accepted_skill_samples"] == 0, f"{role}: actual v19/PlayerAnimator, zero native accepted skills")
        need(len(d["captures"]) == (4 if role == "host" else 2), f"{role}: expected real rendered frame count")
        for path, view, pose in zip(d["captures"], d["capture_views"], d["capture_poses"]):
            path = _project_path(Path(path))
            if not path.is_absolute():
                path = _project_path(ROOT / f"build/guardian-glide-overlay-{role}" / path)
            need(path.exists() and path.read_bytes()[:8] == b"\x89PNG\r\n\x1a\n" and pose is not None, f"{role}: actual PNG and rendered player pose {path.name}")
            pictures.append({**reference(path), "view": view, "render_pose": pose})
    h, o = receipts["host"]["data"], receipts["observer"]["data"]
    hs, os = [w["packet"] for w in h["wire"] if w.get("packet")], [w["packet"] for w in o["wire"] if w.get("packet")]
    g = next((w for w in hs if w["action"] == 38), None)
    t = next((w for w in hs if w["action"] == 6), None)
    need(g is not None and t is not None and g["start"] < t["start"] and g["instance"] != t["instance"], "server emitted separate actual glide and throw instances in order")
    if g and t:
        owner, remote, s = h["owner_after"], h["observer_after"], h["server_restore_state"]
        need(h["max_real_grenades"] > 0 and s["cooldown"] > 0 and s["busy"] == 0, "real server grenade released and spent cooldown before comparison")
        need(s["glide"] == g and g in s["tracking"], "server still caches and will replay the identical original live glide")
        need(owner["action"] == 0 and not owner["motion"] and not owner["grounded"], "existing owner lost all action motion while still airborne after throw")
        need(remote["action"] == 38 and remote["motion"] and not remote["grounded"], "fresh tracking viewer renders live glide at comparison")
        need(remote["start"] == g["start"] and remote["duration"] == g["duration"] and g in os, "remote preserved exact seven-field glide packet and original start/duration")
        need(all(w["action"] != 6 for w in os), "fresh viewer never accepted or received throw START")
        need(t["start"] + t["duration"] <= owner["time"] <= remote["time"] < g["start"] + g["duration"], "both compared after real throw expiry and before original glide expiry")
        before = [e for e in h["tracking_events"] if e["event"] == "stop" and e["entity"] == g["entityId"] and e["time"] < g["start"]]
        after = [e for e in h["tracking_events"] if e["event"] == "start" and e["entity"] == g["entityId"] and e["time"] >= t["start"] + t["duration"]]
        need(bool(before and after), "real StopTracking before glide and StartTracking after throw expiry")
        need(any(w["input"] == "GuardianJumpPacket" for w in h["wire"]) and any(w["input"] == "AbilityRequestPacket" for w in h["wire"]), "both actions entered through actual production C2S packets")
    for role, d in (("host", h), ("observer", o)):
        last = d["capture_views"][-1]
        need(last["action"] == 0 and not last["motion"], f"{role}: natural final motion cleanup")
    before = json.loads((a.logs / "source-before.json").read_text(encoding="utf-8-sig"))
    after = json.loads((a.logs / "source-after.json").read_text(encoding="utf-8-sig"))
    need(after["unchanged"] and after["host_exit_code"] == after["observer_exit_code"] == 0, "actual child exit codes zero and pre/post sources unchanged")
    need(before["sources"] == after["sources"] and all(digest(_project_path(Path(s["path"]))) == s["sha256"] for s in after["sources"]), "all original production, build.gradle and probe sources still match preflight bytes")
    out = {"reproduction_confirmed": all(c["passed"] for c in checks), "behavior_correct": False, "native_accepted_skill_samples": 0, "run_id": a.run, "checks": checks,
           "receipts": {k: {p: q for p, q in v.items() if p != "data"} for k, v in receipts.items()}, "pictures": pictures,
           "source_audits": [reference(a.logs / name) for name in ("source-before.json", "source-after.json")],
           "logs": [reference(a.logs / name) for name in ("host.log", "observer.log")], "validator": reference(_project_path(Path(__file__))),
           "scope": "Before defect proof only: real normal Warlock glide and throw, owner versus a viewer who entered tracking after throw expiry. No sustained super, single-action cancellation, or native animation acceptance."}
    a.out.parent.mkdir(parents=True, exist_ok=True)
    a.out.write_text(json.dumps(out, indent=2), encoding="utf-8")
    print("BEFORE CONFIRMED" if out["reproduction_confirmed"] else "BEFORE INCOMPLETE", len(checks), a.out, digest(a.out))
    if not out["reproduction_confirmed"]:
        print(json.dumps([c for c in checks if not c["passed"]], indent=2))
    raise SystemExit(0 if out["reproduction_confirmed"] else 1)


if __name__ == "__main__":
    main()
