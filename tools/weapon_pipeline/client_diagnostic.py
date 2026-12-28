"""Prepare and run a small independent diagnostic on an existing client.

The installed production JAR, client launch.args and old feedback evidence are
inputs. Only the existing validation addon is replaced; diagnostic args/logs
belong to a separately reserved research output. launch owns Popen until exit.
"""
import argparse
import datetime
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
from artifact_store import ArtifactStore, atomic_json
import package_frozen_client as package

PRODUCTION = "destiny2mod-1.0.0.jar"
ADDON = "feedback-validation-only.jar"
ADDON_METADATA = '''modLoader="javafml"
loaderVersion="[1,)"
license="All Rights Reserved"
[[mods]]
modId="feedback_validation"
version="1.0"
displayName="Independent Client Diagnostic"
'''


def require(value, message):
    if not value:
        raise ValueError(message)


def sha(path):
    with Path(path).open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def pin(path):
    path = Path(path).resolve()
    return dict(path=str(path), sha256=sha(path), bytes=path.stat().st_size)


def read(path):
    return json.loads(Path(path).read_text("utf-8-sig"))


def now():
    return datetime.datetime.now(datetime.timezone.utc).isoformat()


def quoted(value):
    return '"' + str(value).replace("\\", "\\\\").replace('"', '\\"') + '"'


def properties(path):
    values = read(path)
    require(isinstance(values, dict) and values, "Explicit nonempty property object required")
    result = {}
    for key, value in values.items():
        require(re.fullmatch(r"[A-Za-z0-9_.-]+", key), "Invalid JVM property name")
        require(type(value) in (str, bool, int, float), "Property values must be scalar")
        value = str(value).lower() if isinstance(value, bool) else str(value)
        require(not any(c in value for c in "\r\n\0"), "Property value leaves its argfile line")
        result[key] = value
    return result


def args_with_properties(seed, values):
    # Prefixing puts the JVM properties before bootstrap's main class. Every
    # launcher argument, including gameDir and quickPlay, stays byte-equivalent.
    prefixes = tuple("-D" + key + "=" for key in values)
    lines = [line for line in seed.splitlines() if not line.strip().strip('"').startswith(prefixes)]
    return "\n".join([*(quoted("-D" + key + "=" + value) for key, value in values.items()), *lines]) + "\n"


def addon_subscriber_owners(source):
    count=0
    def annotation(match):
        nonlocal count
        body=match.group(1)
        replacement,n=re.subn(r'\bmodid\s*=\s*(?:"destiny2mod"|(?:com\.atlanticpho\.destiny2mod\.)?Destiny2Mod\.MODID)(?=\s*(?:,|$))',
                              'modid="feedback_validation"',body)
        count+=n
        return match.group(0).replace(body,replacement,1) if n else match.group(0)
    result=re.sub(r'@(?:net\.neoforged\.fml\.common\.)?EventBusSubscriber\(([^)]*)\)',annotation,source,flags=re.S)
    return result,count


def runtime_classpath(seed):
    lines = seed.splitlines()
    positions = [i for i, line in enumerate(lines) if line.strip().strip('"') in ("-cp", "-classpath")]
    require(len(positions) == 1 and positions[0] + 1 < len(lines), "One explicit seed runtime classpath required")
    value = lines[positions[0] + 1].strip().strip('"').replace("\\\\", "\\")
    paths = [Path(part).resolve() for part in value.split(";")]
    require(all(p.is_file() for p in paths), "Seed classpath must contain existing frozen files")
    require(not any(p.is_relative_to(ROOT / "build/classes") or p.is_relative_to(ROOT / "build/resources") for p in paths),
            "Mutable production output on seed runtime classpath")
    return paths


def environment(client):
    # Hash shader packs in place. Do not duplicate their large payloads.
    result = {}
    for directory in (client / "mods", client / "shaderpacks"):
        for path in sorted(directory.rglob("*")):
            if path.is_file():
                result[str(path.resolve())] = sha(path)
    for path in sorted((client / "config").glob("iris*")):
        if path.is_file():
            result[str(path.resolve())] = sha(path)
    return result


def check_pins(pins):
    for path, digest in pins.items():
        require(Path(path).is_file() and sha(path) == digest, "Frozen diagnostic input changed: " + path)


def differences(expected, actual):
    return [dict(path=path, expected=expected.get(path), actual=actual.get(path))
            for path in sorted(expected.keys() | actual.keys()) if expected.get(path) != actual.get(path)]


def scope_paths(store, client):
    key = hashlib.sha256(str(client).casefold().encode()).hexdigest()[:24]
    return "client-diagnostic-" + key, store.state / ("client-diagnostic-" + key + ".json")


def java_processes():
    require(os.name == "nt", "Client diagnostic runner currently uses Windows process evidence")
    command = "Get-CimInstance Win32_Process -Filter \"Name='java.exe' OR Name='javaw.exe'\" | Select-Object ProcessId,ParentProcessId,CommandLine | ConvertTo-Json -Compress"
    result = subprocess.run(["powershell", "-NoProfile", "-Command", command], capture_output=True, text=True, check=True)
    value = json.loads(result.stdout) if result.stdout.strip() else []
    return value if isinstance(value, list) else [value]


def idle(client, active):
    markers = [str(client).casefold().replace("\\", "/")]
    if active.is_file():
        previous = read(active)
        require(previous["client"] == str(client), "Diagnostic process scope differs")
        markers.append(previous["args"].casefold().replace("\\", "/"))
    processes=java_processes()
    if active.is_file():
        output=Path(read(active)["output"])
        start=output/"process-start.json"
        if start.is_file() and not (output/"process-exit.json").is_file():
            record=read(start)
            require(not owned_running(record,processes),"The diagnostic launcher still owns this client's live Java process")
    for process in processes:
        command = (process.get("CommandLine") or "").casefold().replace("\\", "/")
        require(not any(marker in command for marker in markers), "An existing Java process owns this client")


def owned_running(start,processes):
    # Sodium can rewrite the Java command line after launch. The live Popen
    # child remains owned by this exact launcher until its exit is recorded.
    parent=start.get("launcher_process_id")
    return parent is not None and any(p["ProcessId"]==start["process_id"] and p.get("ParentProcessId")==parent for p in processes)


def prepare(options):
    store = ArtifactStore()
    client = store.safe(Path(options.client).resolve(), False)
    output = store.safe(Path(options.out).resolve())
    require(output.is_relative_to(store.root / "research") and not output.exists(), "Choose a fresh external research output")
    require(any(row["state"] != "retired" and any(output.is_relative_to(Path(p)) for p in row["paths"])
                for row in store.records()), "Output requires an existing research reservation")
    candidate, installed_addon = client / "mods" / PRODUCTION, client / "mods" / ADDON
    seed_path = client / "launch.args"
    sources = [Path(path).resolve() for path in options.sources]
    resources = [Path(path).resolve() for path in options.resources]
    resource_root = (ROOT / "src/gameTest/resources").resolve()
    require(len(resources) == len(set(resources)) and all(p.is_file() and p.is_relative_to(resource_root) for p in resources),
            "Diagnostic resources must be distinct existing gameTest resources")
    require(len(sources) == len(set(sources)) and all(p.is_file() and p.suffix == ".java" for p in sources), "Explicit distinct Java sources required")
    property_path = Path(options.properties).resolve()
    values = properties(property_path)
    java_home = Path(options.java_home).resolve()
    java, javac = java_home / "bin/javaw.exe", java_home / "bin/javac.exe"
    require(java.is_file() and javac.is_file(), "Explicit JDK javaw/javac binaries required")
    require(sha(candidate) == options.expected_candidate, "Installed production candidate differs")
    require(sha(installed_addon) == options.expected_current_addon, "Installed validation addon differs")
    seed = seed_path.read_text("utf-8-sig")
    runtime_cp = runtime_classpath(seed)
    dependencies = package.feedback_compile_dependencies()
    annotations = sorted((Path.home() / ".gradle/caches/modules-2/files-2.1/org.jetbrains/annotations").glob("*/*/*.jar"))
    require(annotations, "Existing javac annotation dependency unavailable")
    compile_cp = [candidate, *runtime_cp, *dependencies, annotations[-1]]
    ownership_check=ROOT/"tools/tests/DiagnosticSubscriberOwnershipChecks.java"
    require(ownership_check.is_file(),"Diagnostic subscriber ownership verifier unavailable")
    inputs = [candidate, seed_path, property_path, java, javac, Path(__file__).resolve(), ownership_check,
              ROOT / "tools/artifact_store.py", ROOT / "tools/artifact-policy.json", Path(package.__file__).resolve(),
               *sources, *resources, *compile_cp]
    pins = {str(p): sha(p) for p in dict.fromkeys(inputs)}
    before = environment(client)
    package.check_feedback_package_isolation(candidate, sources)
    lock, active = scope_paths(store, client)
    with store.lock(lock):
        idle(client, active)
        store.depend_on([client, output.parent, property_path, *sources])
        output.mkdir()
        text_inputs=output/"environment-text-inputs";text_inputs.mkdir()
        for path in sorted((client/"config").glob("iris*")):
            if path.is_file():
                (text_inputs/path.name).write_bytes(path.read_bytes())
        stage, classes = output / "source", output / "classes"
        stage.mkdir();classes.mkdir()
        staged = [];owner_rewrites=[]
        for original in sources:
            text = original.read_text("utf-8-sig")
            declaration = re.search(r"^\s*package\s+([\w.]+)\s*;", text, re.M)
            require(declaration, "Diagnostic sources need explicit non-production packages")
            path = stage.joinpath(*declaration[1].split("."), original.name)
            require(not path.exists(), "Diagnostic source package/name collision")
            derived,count=addon_subscriber_owners(text)
            path.parent.mkdir(parents=True, exist_ok=True);path.write_text(derived,encoding="utf-8");staged.append(path)
            if count:owner_rewrites.append(dict(source=str(original),staged=str(path),annotations=count,owner="feedback_validation"))
        entry = stage / "com/atlanticpho/destiny2mod/validation/diagnostic/DiagnosticAddon.java"
        require(not entry.exists(), "Diagnostic source collides with the addon entry point")
        entry.parent.mkdir(parents=True, exist_ok=True)
        entry.write_text('package com.atlanticpho.destiny2mod.validation.diagnostic;\n@net.neoforged.fml.common.Mod("feedback_validation") public final class DiagnosticAddon {}\n', encoding="utf-8")
        staged.append(entry)
        pins.update({str(path):sha(path) for path in staged})
        package.check_feedback_package_isolation(candidate, staged)
        arguments = ["-proc:none", "-implicit:none", "--release", "21", "-encoding", "UTF-8", "-sourcepath", str(stage),
                     "-classpath", ";".join(map(str, compile_cp)), "-d", str(classes), *map(str, staged)]
        argfile = output / "compile.args"
        argfile.write_text("\n".join(map(quoted, arguments)), encoding="utf-8")
        result = subprocess.run([str(javac), "-J-Duser.language=en", "@" + str(argfile)], capture_output=True, text=True, encoding="utf-8", errors="replace")
        (output / "compile.log").write_text(result.stdout + result.stderr, encoding="utf-8")
        receipt = dict(schema=1, scope="independent_client_diagnostic", client=str(client), production_candidate=pin(candidate),
                       previous_addon=pin(installed_addon), seed_args=pin(seed_path), source_pins=pins, environment_pins=before,
                       properties=values, java=str(java), compiler_exit_code=result.returncode, client_started=False,
                       old_arc_scope_continued=False, r126_evidence_modified=False,event_subscriber_owner_rewrites=owner_rewrites)
        atomic_json(output / "prepare.json", receipt)
        require(result.returncode == 0, "Diagnostic addon compilation failed; see compile.log")
        check_pins(pins)
        require(environment(client) == before, "Client mods/Iris/shaderpack inventory changed during preparation")
        addon, pending = output / ADDON, output / (ADDON + ".pending")
        with zipfile.ZipFile(pending, "x", zipfile.ZIP_DEFLATED) as archive:
            metadata = ADDON_METADATA
            for resource in resources:
                if resource.name.endswith(".mixins.json"):
                    metadata += '\n[[mixins]]\nconfig="' + resource.relative_to(resource_root).as_posix() + '"\n'
                archive.write(resource, resource.relative_to(resource_root).as_posix())
            archive.writestr("META-INF/neoforge.mods.toml", metadata)
            for path in sorted(classes.rglob("*.class")):
                archive.write("\\\\?\\" + str(path) if os.name == "nt" else path, path.relative_to(classes).as_posix())
        os.replace(pending, addon)
        verification=output/"verification-classes";verification.mkdir()
        proof_compile=subprocess.run([str(javac),"-proc:none","--release","21","-encoding","UTF-8","-cp",";".join(map(str,compile_cp)),"-d",str(verification),str(ownership_check)],capture_output=True,text=True,encoding="utf-8",errors="replace")
        proof_log=proof_compile.stdout+proof_compile.stderr
        if proof_compile.returncode==0:
            proof=subprocess.run([str(java_home/"bin/java.exe"),"-cp",str(verification)+";"+";".join(map(str,compile_cp)),"com.atlanticpho.destiny2mod.validation.DiagnosticSubscriberOwnershipChecks",str(addon),"feedback_validation"],capture_output=True,text=True,encoding="utf-8",errors="replace")
            proof_log+=proof.stdout+proof.stderr
        else:proof=proof_compile
        (output/"subscriber-ownership-check.log").write_text(proof_log,encoding="utf-8")
        require(proof.returncode==0,"Compiled diagnostic subscriber ownership differs; see subscriber-ownership-check.log")
        receipt["compiled_subscriber_ownership_check_passed"]=True
        args = output / "launch.args"
        args.write_text(args_with_properties(seed, values), encoding="utf-8")
        check_pins(pins);idle(client, active)
        require(environment(client) == before, "Client runtime inventory changed before addon publication")
        generated_addon = pin(addon)
        receipt.update(state="prepared", addon=dict(generated_addon, path=str(installed_addon)), external_args=pin(args),
                       generated_addon=generated_addon, new_client_allocated=False, previous_addon_copy_created=False)
        atomic_json(output / "ready.json", receipt)
        store.shared_copy(addon, installed_addon)
        require(sha(installed_addon) == generated_addon["sha256"], "Installed diagnostic addon differs")
        # The installed addon and managed object are enough. Retain source,
        # classes and receipts, rather than another research test-JAR alias.
        require(sha(addon) == generated_addon["sha256"], "Generated diagnostic addon changed")
        addon.unlink()
        after = dict(before);after[str(installed_addon.resolve())] = generated_addon["sha256"]
        receipt.update(state="ready", environment_pins=after, previous_addon_replaced=True, generated_addon_retained=False)
        atomic_json(output / "ready.json", receipt)
        print(json.dumps(dict(ready=str(output / "ready.json"), candidate=receipt["production_candidate"],
                              addon=receipt["addon"], args=receipt["external_args"], client_started=False)), flush=True)


def launch(output):
    output = Path(output).resolve();ready = read(output / "ready.json")
    require(ready["state"] == "ready", "Diagnostic addon publication did not finish")
    store = ArtifactStore();client = store.safe(Path(ready["client"]), False)
    lock, active = scope_paths(store, client)
    with store.lock(lock):
        idle(client, active)
        require(not (output / "process-start.json").exists(), "This diagnostic output already launched")
        # The old addon pin is expected to change; every other compile input,
        # source, candidate, seed argument and runtime environment must match.
        check_pins(ready["source_pins"])
        check_pins({ready["addon"]["path"]: ready["addon"]["sha256"], ready["external_args"]["path"]: ready["external_args"]["sha256"]})
        require(environment(client) == ready["environment_pins"], "Diagnostic runtime inventory changed")
        args = ready["external_args"]["path"]
        atomic_json(active, dict(client=str(client), args=args, output=str(output)))
        with (output / "java-stdout.log").open("wb") as stdout, (output / "java-stderr.log").open("wb") as stderr:
            started = now()
            process = subprocess.Popen([ready["java"], "@" + args], cwd=client, stdout=stdout, stderr=stderr,
                                       creationflags=subprocess.CREATE_NO_WINDOW)
            record = dict(schema=1, scope=ready["scope"], candidate_sha256=ready["production_candidate"]["sha256"],
                          addon_sha256=ready["addon"]["sha256"], args_sha256=ready["external_args"]["sha256"],
                          ready_sha256=sha(output / "ready.json"), process_id=process.pid, launcher_process_id=os.getpid(), started_at=started)
            atomic_json(output / "process-start.json", record);print(json.dumps(record), flush=True)
            code = process.wait()
        record.update(has_exited=True, exited_at=now(), process_exit_code=code, post_exit_verification_complete=False)
        atomic_json(output / "process-exit.json", record)
        try:
            expected = dict(ready["source_pins"])
            expected.update({ready["addon"]["path"]: ready["addon"]["sha256"],
                             ready["external_args"]["path"]: ready["external_args"]["sha256"],
                             str(output / "ready.json"): record["ready_sha256"]})
            actual = {path: sha(path) for path in expected if Path(path).is_file()}
            record.update(source_and_package_drift=differences(expected, actual),
                          runtime_environment_drift=differences(ready["environment_pins"], environment(client)),
                          post_exit_verification_complete=True)
        except OSError as error:
            record["post_exit_verification_error"] = str(error)
        atomic_json(output / "process-exit.json", record)
        print(json.dumps(record), flush=True)


def poll(output):
    output = Path(output).resolve()
    if (output / "process-exit.json").is_file():
        return dict(state="exited", actual_exit=read(output / "process-exit.json"), acceptance_inferred=False)
    if (output / "process-start.json").is_file():
        start = read(output / "process-start.json")
        args = read(output / "ready.json")["external_args"]["path"].casefold().replace("\\", "/")
        processes=java_processes()
        running = owned_running(start,processes) or any(p["ProcessId"] == start["process_id"] and args in (p.get("CommandLine") or "").casefold().replace("\\", "/")
                      for p in processes)
        return dict(state="running" if running else "exit_receipt_missing", start=start, acceptance_inferred=False)
    return dict(state="not_started", acceptance_inferred=False)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="action", required=True)
    prep = sub.add_parser("prepare")
    for name in ("client", "out", "properties", "expected-candidate", "expected-current-addon", "java-home"):
        prep.add_argument("--" + name, required=True)
    prep.add_argument("--sources", nargs="+", required=True)
    prep.add_argument("--resources", nargs="*", default=[])
    for name in ("launch", "poll"):
        sub.add_parser(name).add_argument("--out", required=True)
    options = parser.parse_args()
    if options.action == "prepare":prepare(options)
    elif options.action == "launch":launch(options.out)
    else:print(json.dumps(poll(options.out)), flush=True)
