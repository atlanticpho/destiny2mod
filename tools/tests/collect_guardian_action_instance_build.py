"""Freeze before/after build inputs and verify the actual v19 41-test build; no game launch."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import re
import zipfile
from datetime import datetime, timezone
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
BASE = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod")
PRODUCTION = ["network/GuardianActionIdentity.java", "network/GuardianActionPacket.java",
              "network/NetworkHandler.java", "client/animation/GuardianActionSequence.java",
              "client/GuardianActionClient.java", "ability/GuardianActionAuthority.java",
              "ability/GuardianAbilities.java", "ability/ArcAbilities.java", "ability/ArcMobility.java",
              "ability/FistsAbilities.java", "ability/ArcClassAbilities.java", "ability/HunterSkills.java",
              "armor/GuardianMovementEvents.java", "armor/GuardianSlideEvents.java", "armor/RocketLiftEvents.java"]
TESTS = ["GuardianSkillRegressionTests", "GuardianActionSyncGameTests", "GuardianOwnershipGameTests",
         "GuardianRespawnTrackingGameTests", "GuardianLoadoutGameTests", "GuardianStopOwnershipGameTests",
         "GuardianActionInstanceGameTests"]


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def record(path):
    return {"path": str(path.resolve()), "sha256": sha(path), "size": path.stat().st_size}


def inputs():
    paths = [_project_path(BASE / p) for p in PRODUCTION]
    paths += [_project_path(ROOT / "src/gameTest/java/com/atlanticpho/destiny2mod/gametest" / (name + ".java")) for name in TESTS]
    paths += [_project_path(ROOT / "build.gradle"), _project_path(ROOT / "tools/tests/GuardianActionInstanceChecks.java"), _project_path(Path(__file__)).resolve()]
    return [record(p) for p in paths]


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("phase", choices=["before", "after"])
    ap.add_argument("--out", type=Path, required=True)
    ap.add_argument("--log", type=Path, default=_project_path(ROOT / "build/guardian-action-instance-final-build.log"))
    ap.add_argument("--exit-code", type=int)
    args = ap.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    pre = args.out / "build_inputs_before.json"
    if args.phase == "before":
        if pre.exists():
            raise SystemExit("Refusing to overwrite build preflight")
        data = {"time_utc": datetime.now(timezone.utc).isoformat(), "inputs": inputs(), "protocol": "19"}
        pre.write_text(json.dumps(data, indent=2), encoding="utf-8")
        print("Frozen build preflight", pre, sha(pre))
        return
    result_path = args.out / "current41_build_evidence.json"
    if result_path.exists():
        raise SystemExit("Refusing to overwrite frozen build evidence")
    before = json.loads(pre.read_text(encoding="utf-8"))
    current = inputs()
    checks = []

    def require(ok, name):
        checks.append({"passed": bool(ok), "check": name})

    require(before["inputs"] == current, "all 15 production, 7 GameTest, Gradle, offline and collector sources identical before/after")
    log = args.log.read_text(encoding="utf-8", errors="replace")
    require(args.exit_code == 0 and "BUILD SUCCESSFUL" in log and "BUILD FAILED" not in log, "actual Gradle exit0 and build successful")
    for task in ("classes", "compileGameTestJava", "check", "jar", "runGuardianActionInstanceRegressionGameTest"):
        require("> Task :" + task in log, "actual task recorded: " + task)
    require("All 41 required tests passed" in log and "41 GAME TESTS COMPLETE" in log, "all 41 required real server tests passed")
    require("No test functions were given" not in log, "server actually executed tests")
    counts = []
    for name in TESTS:
        path = _project_path(ROOT / "src/gameTest/java/com/atlanticpho/destiny2mod/gametest" / (name + ".java"))
        counts.append({"name": name, "count": len(re.findall(r"@GameTest\s*\(", path.read_text(encoding="utf-8"))), **record(path)})
    require(sum(p["count"] for p in counts) == 41, "7 current GameTest sources contain exactly 41 tests")
    offline = _project_path(ROOT / "build/guardian-action-instance-offline/checks.log")
    require("PASS GuardianActionInstanceChecks: 45 production state-machine assertions" in offline.read_text(encoding="utf-8"), "45 independent production receiver assertions passed")
    jars = sorted((_project_path(ROOT / "build/libs")).glob("*.jar"), key=lambda p: p.stat().st_mtime)
    jar = next(p for p in reversed(jars) if "sources" not in p.name and "javadoc" not in p.name)
    compiled = []
    with zipfile.ZipFile(jar) as z:
        require(not any("/gametest/" in name for name in z.namelist()), "release JAR contains no gameTest fixtures")
        for rel in PRODUCTION:
            name = "com/atlanticpho/destiny2mod/" + rel[:-5] + ".class"
            path = _project_path(ROOT / "build/classes/java/main" / name)
            actual = hashlib.sha256(z.read(name)).hexdigest()
            require(actual == sha(path), "JAR matches actual compiled class: " + rel)
            compiled.append({"entry": name, "jar_entry_sha256": actual, **record(path)})
    result = {"passed": all(c["passed"] for c in checks), "time_utc": datetime.now(timezone.utc).isoformat(),
              "checks": checks, "preflight": record(pre), "build_log": record(args.log), "gradle_exit_code": args.exit_code,
              "production_sources": current[:15], "all_inputs_after": current, "game_test_sources": counts,
              "jar": record(jar), "compiled_production_classes": compiled, "offline_log": record(offline),
              "offline_javac_log": record(offline.with_name("javac.log")), "offline_classpath_copy": record(offline.with_name("classpath-before-copy.txt")),
              "protocol": "19", "required_game_tests": 41, "offline_assertions": 45,
              "real_multiplayer_verified": False, "native_accepted_skill_samples": 0}
    result_path.write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(("PASS" if result["passed"] else "FAIL"), len(checks), result_path, sha(result_path))
    raise SystemExit(0 if result["passed"] else 1)


if __name__ == "__main__":
    main()
