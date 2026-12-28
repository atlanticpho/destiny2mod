"""Preserve the actual pre-repair glide overlay experiment, including production bytecode."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import shutil
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]


def sha(p):
    h = hashlib.sha256()
    with p.open("rb") as f:
        for b in iter(lambda: f.read(1024 * 1024), b""):
            h.update(b)
    return h.hexdigest()


def main():
    a = argparse.ArgumentParser(description=__doc__)
    a.add_argument("--run", required=True)
    a.add_argument("--logs", type=Path, required=True)
    a.add_argument("--launcher", type=Path, required=True)
    a.add_argument("--out", type=Path, required=True)
    x = a.parse_args()
    if x.out.exists():
        raise SystemExit("Refusing to overwrite frozen evidence")
    logs = x.logs.resolve()
    checks = []

    def require(ok, label):
        checks.append({"passed": bool(ok), "check": label})

    validation = json.loads((logs / "before-validation.json").read_text())
    before = json.loads((logs / "source-before.json").read_text(encoding="utf-8-sig"))
    after = json.loads((logs / "source-after.json").read_text(encoding="utf-8-sig"))
    proof = _project_path(ROOT / "build/guardian-action-instance-build-freeze-20261010/current41_build_evidence.json")
    current41 = json.loads(proof.read_text())
    require(validation["reproduction_confirmed"] and not validation["behavior_correct"], "actual 26 before checks confirm the defect, not correct behavior")
    require(before["sources"] == after["sources"] and after["unchanged"] and after["host_exit_code"] == after["observer_exit_code"] == 0, "exact before/after files and real child exit codes")
    paths = {_project_path(Path(e["path"])).resolve(): e["sha256"] for e in before["sources"]}
    for e in current41["compiled_production_classes"]:
        p = _project_path(Path(e["path"]))
        require(sha(p) == e["sha256"] == e["jar_entry_sha256"], "production bytecode matches prior41 build and JAR: " + p.name)
        for c in p.parent.glob(p.stem + "*.class"):
            if c.stem == p.stem or c.stem.startswith(p.stem + "$"):
                paths[c.resolve()] = sha(c)
    for e in current41["game_test_sources"]:
        p = _project_path(Path(e["path"]))
        require(sha(p) == e["sha256"], "old required GameTest source unchanged: " + p.name)
        paths[p.resolve()] = e["sha256"]
    for role in ("host", "observer"):
        p = _project_path(ROOT / f"build/guardian-glide-overlay-{role}/overlay-evidence/{x.run}-{role}.json")
        d = json.loads(p.read_text())
        paths[p] = sha(p)
        for picture in d["captures"]:
            picture = _project_path(Path(picture))
            if not picture.is_absolute():
                picture = _project_path(ROOT / f"build/guardian-glide-overlay-{role}" / picture)
            paths[picture.resolve()] = sha(picture)
    for c in (_project_path(ROOT / "build/classes/java/gameTest/com/atlanticpho/destiny2mod/gametest")).glob("GuardianGlideOverlayClientProbe*.class"):
        paths[c] = sha(c)
    for p in [logs / "source-before.json", logs / "source-after.json", logs / "before-validation.json", logs / "validator.log", logs / "host.log", logs / "observer.log", x.launcher.resolve(), proof,
              _project_path(ROOT / "tools/tests/verify_guardian_glide_overlay_before.py"), _project_path(Path(__file__)).resolve()]:
        paths[p.resolve()] = sha(p)
    frozen = logs / "frozen-before-closure"
    if frozen.exists():
        raise SystemExit("Refusing to replace an existing closure")
    copies = []
    for p, expected in sorted(paths.items()):
        require(p.is_file() and sha(p) == expected, "input still equals original hash: " + str(p.relative_to(ROOT)))
        dest = _project_path(frozen / p.relative_to(ROOT))
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(p, dest)
        copies.append({"original_path": str(p), "frozen_path": str(dest), "sha256": expected, "size": p.stat().st_size})
        require(sha(dest) == expected, "frozen byte copy: " + str(p.relative_to(ROOT)))
    out = {"frozen": all(c["passed"] for c in checks), "reproduction_confirmed": validation["reproduction_confirmed"], "behavior_correct": False,
           "run_id": x.run, "checks": checks, "files": copies, "current41_compiled_main_classes_match": True,
           "prior_7_test_class_preflight_available_for_this_run": True, "native_accepted_skill_samples": 0,
           "boundary": "Frozen before proof. Original current41 JSON used only for the explicit 15 main class/JAR byte hashes and 7 test source hashes; this closure does not claim to clone its entire recursive build/JAR dependency graph. First two before runs retain their remote framing/render-readiness failures."}
    x.out.write_text(json.dumps(out, indent=2), encoding="utf-8")
    print("FROZEN" if out["frozen"] else "FREEZE FAILED", len(copies), x.out, sha(x.out))
    raise SystemExit(0 if out["frozen"] else 1)


if __name__ == "__main__":
    main()
