"""Build and validate current Arc sources on the existing R10 client.

Keep one current test package. Previous failures are immutable evidence, not
special build modes; temporary previous-package links last only until exit.
"""
import argparse
import datetime
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
from artifact_store import ArtifactStore, atomic_json, identity
import package_frozen_client as package

WORKSPACE = ROOT.parent / "destiny2mod-workspace"
RUN = WORKSPACE / "research/runs/arc-integration-20261028"
FISTS = RUN / "client-check/native-next-20261029/fists-complete-20261030"
OUT = FISTS / "model-linked-native-sources-20261101/client-batch-current"
CLIENT = WORKSPACE / "validation/runs/renegades-client-feedback-batch-20261021-r10"
JAR = ROOT / "build/libs/destiny2mod-1.0.0.jar"
JAVA = Path("C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot")
POLICY = RUN / "integration/test-jar-retention.json"


def sha(path):
    with Path(path).open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def pin(path):
    path = Path(path).resolve()
    return dict(path=str(path), sha256=sha(path), bytes=path.stat().st_size)


def read(path):
    return json.loads(Path(path).read_text("utf-8"))


def require(value, message):
    if not value:
        raise ValueError(message)


def idle():
    result = subprocess.run(["powershell", "-NoProfile", "-Command",
                             "@(Get-Process java,javaw -ErrorAction SilentlyContinue).Count"],
                            capture_output=True, text=True, check=True)
    require(result.stdout.strip() == "0", "A Java process still owns the shared execution window")


def check_pins(pins):
    for path, digest in pins.items():
        require(sha(path) == digest, f"Frozen input changed: {path}")


def current_inputs():
    paths = {p for p in (ROOT / "src/main").rglob("*") if p.is_file()}
    paths.update(package.feedback_sources(True))
    paths.update(package.feedback_resources(True))
    paths.update((ROOT / "build.gradle", ROOT / "tools/weapon_pipeline/package_frozen_client.py",
                  Path(__file__).resolve(), POLICY))
    return {str(p.resolve()): sha(p) for p in sorted(paths)}


def check_current_inputs(pins):
    actual = current_inputs()
    require(actual == pins, "Current production/input inventory differs from the frozen build")


def policy():
    value = read(POLICY)
    require(value["research_run_full_or_fixture_jars_retained"] == 0
            and value["historical_test_versions_retained"] == 0, "Single-current-package policy changed")
    require(not list(CLIENT.glob(".package-transition-*")), "Finish the previous package transition first")


def build(attempt, evidence):
    idle()
    policy()
    require(not OUT.exists(), "Reuse the current batch metadata; do not accumulate batch directories")
    prior = read(CLIENT / "packaged-launch-receipt.json")
    require(prior["continuation_attempt"] + 1 == attempt, "Attempt must follow the actual installed package")
    require(sha(CLIENT / "mods/destiny2mod-1.0.0.jar") == prior["sha256"], "Installed candidate changed")
    raw = read(evidence)
    require(raw.get("frozen_candidate_sha256", raw.get("candidate_sha256")) == prior["sha256"],
            "Previous evidence must bind the actual previous candidate")
    store = ArtifactStore()
    store.depend_on([CLIENT, evidence, POLICY, FISTS])
    OUT.mkdir()
    inputs = current_inputs()
    if JAR.exists():
        # Gradle must never rewrite an alias of an installed immutable object.
        require(sha(JAR) == prior["sha256"], "An unreviewed build JAR already exists")
        JAR.unlink()
    atomic_json(OUT / "inputs.json", dict(attempt=attempt, previous=prior,
                previous_evidence=pin(evidence), source_pins=inputs, policy=pin(POLICY)))
    env = os.environ.copy()
    env.update(JAVA_HOME=str(JAVA), PATH=str(JAVA / "bin") + os.pathsep + env["PATH"],
               JAVA_TOOL_OPTIONS=f"-Djdk.net.unixdomain.tmpdir={RUN.as_posix()}/disabled-uds")
    with (OUT / "build.log").open("wb") as log:
        result = subprocess.run(["cmd.exe", "/d", "/c", str(ROOT / "gradlew.bat"), "jar",
                                 "writeGuardianCheckClasspath", "--offline", "--no-daemon", "--console=plain"],
                                cwd=ROOT, env=env, stdout=log, stderr=subprocess.STDOUT)
    require(result.returncode == 0, "Current build failed; see build.log")
    check_current_inputs(inputs)
    # Verify the candidate contains the exact current compiled classes/resources.
    counts = {}
    with zipfile.ZipFile(JAR) as candidate:
        for folder in ("classes/java/main", "resources/main"):
            base = ROOT / "build" / folder
            count = 0
            for path in base.rglob("*"):
                if not path.is_file():
                    continue
                entry = path.relative_to(base).as_posix()
                require(hashlib.sha256(candidate.read(entry)).hexdigest() == sha(path),
                        f"Candidate payload differs from current output: {entry}")
                count += 1
            counts[folder] = count
    atomic_json(OUT / "build-result.json", dict(exit_code=0, candidate=pin(JAR),
                source_pins=inputs, verified_output_entries=counts, client_started=False))
    print(json.dumps(dict(candidate=pin(JAR), verified_output_entries=counts)), flush=True)


def prepare():
    idle()
    policy()
    inputs, built = read(OUT / "inputs.json"), read(OUT / "build-result.json")
    check_current_inputs(inputs["source_pins"])
    require(pin(JAR) == built["candidate"], "Built package changed")
    prior = inputs["previous"]
    require(read(CLIENT / "packaged-launch-receipt.json") == prior, "R10 package changed during build")
    attempt = inputs["attempt"]
    require(sha(prior["feedback_plan"]) == prior["feedback_plan_sha256"], "Previous frozen plan changed")
    old_plan = read(prior["feedback_plan"])
    plan = {key: old_plan[key] for key in (
        "schema", "arc_integration", "arc_lifecycle", "arc_native_visual_checks", "arc_native_asset_checks",
        "arc_native_pixel_checks", "arc_native_far_observer", "solar_six_vfx", "arc_staff_source_pictures",
        "selected", "selected_current_cases", "native_additional_features")}
    plan.update(status="frozen_ready_to_launch", candidate_sha256=built["candidate"]["sha256"], references=[],
                goals=["All current Fists particle/body/screen/light/surface/audio branches in one paid-lifetime batch",
                       "Actual ground and airborne requests plus END, element STOP, death/respawn and world cleanup",
                       "Retain the five Arc integration cases and current native regression features"],
                source_pins={str(p): sha(p) for p in [*package.feedback_sources(True), *package.feedback_resources(True),
                            ROOT / "tools/weapon_pipeline/package_frozen_client.py"]},
                production_pins=[dict(path=p, sha256=h) for p, h in inputs["source_pins"].items()],
                previous_actual_evidence=inputs["previous_evidence"], visual_acceptance=False, audible_acceptance=False,
                created_at=datetime.datetime.now(datetime.timezone.utc).isoformat())
    plan_path = OUT / "plan.json"
    atomic_json(plan_path, plan)
    package.preflight_feedback_addon(JAR, CLIENT, OUT / "preflight", plan_path, sha(plan_path))
    preflight = read(OUT / "preflight/receipt.json")
    require(preflight["exit_code"] == 0 and not preflight["source_drift"]
            and preflight["candidate_sha256"] == built["candidate"]["sha256"]
            and preflight["feedback_plan_sha256"] == sha(plan_path), "Addon preflight failed or binds another package")
    addon = Path(preflight["addon"])
    require(addon == OUT / "preflight/feedback-validation-only.jar"
            and sha(addon) == preflight["addon_sha256"], "Preflight addon changed")
    check_current_inputs(inputs["source_pins"])
    local_plan = CLIENT / f"feedback-continuation-plan-{attempt}.json"
    output = CLIENT / f"guardian-feedback-continuation-{attempt}"
    require(not output.exists() and not local_plan.exists(), "Do not overwrite prior client evidence")
    previous_args = (CLIENT / "launch.args").read_text("utf-8")
    (OUT / "previous-launch.args").write_text(previous_args, encoding="utf-8")
    atomic_json(OUT / "previous-packaged.json", prior)
    require(sha(CLIENT / "mods/destiny2mod-1.0.0.jar") == prior["sha256"], "Installed previous candidate changed during preflight")
    store = ArtifactStore()
    store.depend_on([JAR, addon, plan_path, CLIENT, OUT])
    # Retain only two old immutable links until this client has exited.
    hold = store.safe(CLIENT / f".package-transition-{attempt}")
    hold.mkdir()
    held = []
    try:
        for name in ("destiny2mod-1.0.0.jar", "feedback-validation-only.jar"):
            installed = CLIENT / "mods" / name
            dest = hold / name
            row = dict(**pin(installed), identity=identity(installed), held=str(dest))
            os.link(installed, dest)
            held.append(row)
        atomic_json(hold / "receipt.json", dict(files=held, attempt=attempt))
    except BaseException:
        for row in held:
            Path(row["held"]).unlink()
        if (hold / "receipt.json").exists():
            (hold / "receipt.json").unlink()
        hold.rmdir()
        raise
    prefixes = ("-Ddestiny2mod.guardianFeedbackCandidate=", "-Ddestiny2mod.guardianFeedbackPlan=",
                "-Ddestiny2mod.guardianFeedbackPlanSha256=", "-Ddestiny2mod.guardianFeedbackOutput=",
                "-Ddestiny2mod.arcIntegrationEvidence=")
    lines = [line for line in previous_args.splitlines() if not line.strip('"').startswith(prefixes)]
    lines[:0] = [prefixes[0] + sha(JAR), prefixes[1] + local_plan.as_posix(),
                 prefixes[2] + sha(plan_path), prefixes[3] + output.as_posix(), prefixes[4] + output.as_posix()]
    try:
        store.shared_copy(JAR, CLIENT / "mods/destiny2mod-1.0.0.jar")
        store.shared_copy(addon, CLIENT / "mods/feedback-validation-only.jar")
        store.shared_copy(plan_path, local_plan)
        (CLIENT / "launch.args").write_text("\n".join(lines) + "\n", encoding="utf-8")
        current = dict(prior, jar=str(JAR), sha256=sha(JAR), installed_copy_sha256=sha(JAR),
                       feedback_plan=str(plan_path), feedback_plan_sha256=sha(plan_path), feedback_output=str(output),
                       continuation_attempt=attempt, continued_from_candidate=prior["sha256"],
                       test_sources={str(p): sha(p) for p in package.feedback_sources(True)},
                       test_resources={str(p): sha(p) for p in package.feedback_resources(True)},
                       addon_compile_preflight=str(OUT / "preflight/receipt.json"), new_client_allocated=False,
                       previous_results=inputs["previous_evidence"]["path"], temporary_package_hold=str(hold))
        atomic_json(CLIENT / "packaged-launch-receipt.json", current)
        # These are aliases of immutable installed objects. Include their
        # replacement and the ready receipt in the same rollback boundary.
        for source, installed in ((JAR, CLIENT / "mods/destiny2mod-1.0.0.jar"),
                                  (addon, CLIENT / "mods/feedback-validation-only.jar")):
            require(sha(source) == sha(installed), "Generated and installed packages differ")
            temp = source.with_name(source.name + ".current-link")
            require(not temp.exists(), "An earlier generated-package link transition remains")
            try:
                os.link(installed, temp)
                os.replace(temp, source)
            finally:
                if temp.exists():
                    temp.unlink()
        atomic_json(OUT / "ready.json", dict(candidate=pin(CLIENT / "mods/destiny2mod-1.0.0.jar"),
                    addon=pin(CLIENT / "mods/feedback-validation-only.jar"), plan=pin(plan_path), hold=str(hold),
                    launch_args=pin(CLIENT / "launch.args"), output=str(output), client_started=False,
                    full_binary_copies_retained=0))
    except BaseException:
        for row in held:
            store.shared_copy(row["held"], Path(row["path"]))
        (CLIENT / "launch.args").write_text(previous_args, encoding="utf-8")
        atomic_json(CLIENT / "packaged-launch-receipt.json", prior)
        if local_plan.exists():
            require(sha(local_plan) == sha(plan_path), "Rollback local plan was replaced externally")
            local_plan.unlink()
        # Only remove the temporary links after both old installed packages
        # were restored. Interrupted rollback retains its recovery inputs.
        for row in held:
            require(sha(row["path"]) == row["sha256"], "Rollback package restore failed")
        for row in held:
            Path(row["held"]).unlink()
        (hold / "receipt.json").unlink()
        hold.rmdir()
        raise
    print(json.dumps(read(OUT / "ready.json")), flush=True)


def finish(process_exit):
    idle()
    ready = read(OUT / "ready.json")
    exit_record = read(process_exit)
    require(exit_record.get("candidate_sha256") == ready["candidate"]["sha256"]
            and exit_record.get("feedback_plan_sha256") == ready["plan"]["sha256"]
            and exit_record.get("launch_args_sha256") == ready["launch_args"]["sha256"]
            and exit_record.get("has_exited") is True
            and type(exit_record.get("process_exit_code")) is int
            and type(exit_record.get("process_id")) is int and exit_record["process_id"] > 0,
            "Actual exit record must bind this candidate, plan, launch args and process")
    started = datetime.datetime.fromisoformat(exit_record["started_at"])
    exited = datetime.datetime.fromisoformat(exit_record["exited_at"])
    require(started.tzinfo is not None and exited.tzinfo is not None and exited >= started,
            "Actual process start/exit timestamps are missing or reversed")
    require(pin(CLIENT / "mods/destiny2mod-1.0.0.jar") == ready["candidate"]
            and pin(CLIENT / "mods/feedback-validation-only.jar") == ready["addon"],
            "Current installed package changed before exit cleanup")
    store = ArtifactStore()
    hold = store.safe(ready["hold"], False)
    require(hold.parent == CLIENT and hold.name.startswith(".package-transition-"), "Unexpected transition path")
    rows = read(hold / "receipt.json")["files"]
    generated = [JAR, OUT / "preflight/feedback-validation-only.jar"]
    # Exact leaves only, each checked against the actual held/current package.
    cleanup = [(Path(row["held"]), row["sha256"]) for row in rows] + list(zip(
            generated, (ready["candidate"]["sha256"], ready["addon"]["sha256"])))
    for path, expected in cleanup:
        require(path.parent in (hold, JAR.parent, OUT / "preflight"), "Unexpected generated package path")
        require(sha(path) == expected, "Cleanup input changed")
    removed = []
    with store.lock("objects"):
        for path, expected in cleanup:
            require(sha(path) == expected, "Cleanup input changed while acquiring the object lock")
            path.unlink()
        for row in rows:
            obj = store.safe(store.objects / row["sha256"][:2] / row["sha256"])
            if obj.is_file() and obj.stat().st_nlink == 1:
                require(sha(obj) == row["sha256"], "Old object changed")
                obj.unlink()
                removed.append(str(obj))
    (hold / "receipt.json").unlink()
    hold.rmdir()
    atomic_json(OUT / "cleanup.json", dict(previous_package_objects_removed=removed,
                process_exit=pin(process_exit), research_JARs_retained=0,
                historical_test_JARs_retained=0, current_installed_packages=2))
    print(json.dumps(read(OUT / "cleanup.json")), flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=("build", "prepare", "finish"))
    parser.add_argument("--attempt", type=int)
    parser.add_argument("--previous-evidence", type=Path)
    parser.add_argument("--process-exit", type=Path)
    args = parser.parse_args()
    if args.action == "build":
        require(args.attempt is not None and args.previous_evidence is not None, "Build needs attempt and actual previous evidence")
        build(args.attempt, args.previous_evidence)
    elif args.action == "prepare":
        prepare()
    else:
        require(args.process_exit is not None, "Finish needs the actual bound process-exit record")
        finish(args.process_exit)


if __name__ == "__main__":
    main()
