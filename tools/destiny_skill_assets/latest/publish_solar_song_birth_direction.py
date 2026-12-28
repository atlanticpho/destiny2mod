"""Stage or explicitly install one MC Song birth-direction revision.

Only a new stream resource and the existing bundle profile may be published.
The old zero-direction resource, source shaders, textures and bindings stay
byte-exact. Preparation never writes production; installation requires a fresh
backup directory and rechecks every current/staged SHA before any live write.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
from copy import deepcopy
import hashlib
import json
import os
from pathlib import Path
import struct

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012")
VERSION = "245048.26.10.05.2202.v500_live.main"
PROFILE = _project_path(Path("src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json"))
OLD = _project_path(Path("src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu/80c3470d_stream.json"))
NEW = OLD.with_name("80c3470d_owner_forward_stream.json")
OLD_RESOURCE = "destiny2mod:native_skills/vfx/solar_cpu/80c3470d_stream.json"
NEW_RESOURCE = "destiny2mod:native_skills/vfx/solar_cpu/80c3470d_owner_forward_stream.json"
OLD_SHA = "f95d3c1c862115265f2f9168a1bade2d09677f4df4f2516901f063b61d3fffc6"
NEW_SHA = "49cf1c6dc69ac7f01de31990e453d66d16ae3493ad4b607113b28f8019848c49"


def native(path):
    value = str(_project_path(Path(path)).resolve())
    return "\\\\?\\" + value if os.name == "nt" and not value.startswith("\\\\?\\") else value


def exists(path):
    return os.path.exists(native(path))


def raw(path):
    with open(native(path), "rb") as handle:
        return handle.read()


def sha(data):
    return hashlib.sha256(data).hexdigest()


def reference(path):
    data = raw(path)
    return dict(path=str(_project_path(Path(path)).resolve()), bytes=len(data), sha256=sha(data))


def read(path):
    return json.loads(raw(path).decode("utf-8-sig"))


def write(path, data):
    os.makedirs(native(_project_path(Path(path)).parent), exist_ok=True)
    with open(native(path), "wb") as handle:
        handle.write(data)


def serialized(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + "\n").encode("utf-8")


def save(path, value):
    write(path, serialized(value))


def fresh(path):
    path = path.resolve()
    path.relative_to(ROOT)
    if path == ROOT or _project_path(ROOT / "src") == path or _project_path(ROOT / "src") in path.parents or exists(path):
        raise ValueError("A fresh repository output outside src is required")
    return path


def same_float32(a, b):
    if isinstance(a, float) or isinstance(b, float):
        return isinstance(a, (int, float)) and isinstance(b, (int, float)) and struct.pack("<f", a) == struct.pack("<f", b)
    if isinstance(a, dict) and isinstance(b, dict):
        return a.keys() == b.keys() and all(same_float32(a[k], b[k]) for k in a)
    if isinstance(a, list) and isinstance(b, list):
        return len(a) == len(b) and all(same_float32(x, y) for x, y in zip(a, b))
    return a == b


def validate_stream(before, after):
    for key in ("source_version", "program", "source_program", "decoded_program"):
        if before[key] != after[key]:
            raise ValueError("Source reference changed: " + key)
    if after["program"] != "80C3470D" or after["source_version"] != VERSION:
        raise ValueError("Wrong source Song stream")
    for key in ("source_program", "decoded_program"):
        if reference(after[key]["path"]) != after[key]:
            raise ValueError("Pinned source bytes changed: " + key)
    if after["input_adaptation"]["local_birth_direction"] != [1, 0, 0]:
        raise ValueError("Wrong explicit MC birth direction")
    if len(before["variants"]) != len(after["variants"]) or len(after["variants"]) != 8:
        raise ValueError("Changed source seeds/variant count")
    changed = 0
    for old, new in zip(before["variants"], after["variants"]):
        for key in ("mc_birth_seed", "lifetime_seconds", "bank1_lane_writers"):
            if not same_float32(old[key], new[key]):
                raise ValueError("Source seed/life/writer changed: " + key)
        if len(old["samples"]) != len(new["samples"]) or len(new["samples"]) != 64:
            raise ValueError("Source sample count changed")
        for a, b in zip(old["samples"], new["samples"]):
            expected = deepcopy(a)
            if expected["render_vectors"][1][:3] != [0, 0, 0] or b["render_vectors"][1][:3] != [1, 0, 0]:
                raise ValueError("The only admitted change is zero-to-owner-facing bank1:1.xyz")
            if b["valid_lanes"][1][:3] != [1, 1, 1]:
                raise ValueError("Direction lanes are not valid source writes")
            expected["render_vectors"][1][0] = 1.0
            if not same_float32(expected, b):
                raise ValueError("Another source sample value/lane changed")
            changed += 1
    if changed != 512:
        raise ValueError("Incomplete single-program revision")
    return dict(samples=changed, only_float32_change="bank1:1.x 0 -> 1", source_refs_exact=True,
        valid_lanes_seeds_lifetime_age_bank5_and_other_render_lanes_bitwise_preserved=True)


def prepare(source_stage, out):
    out = fresh(out)
    source_stage = source_stage.resolve()
    source_stage.relative_to(EV)
    candidate_path = source_stage / "streams/80C3470D_runtime_stream.json"
    fixture_path = source_stage / "direction_fixture_receipt.json"
    fixture = read(fixture_path)
    if not fixture["passed"] or fixture["checked_finite_nonzero_directions"] != 512 or fixture["fresh_stream"] != reference(candidate_path):
        raise ValueError("Finite geometry fixture does not pin this exact candidate")
    before_profile, before_stream, next_stream = raw(_project_path(ROOT / PROFILE)), raw(_project_path(ROOT / OLD)), raw(candidate_path)
    if sha(before_stream) != OLD_SHA or sha(next_stream) != NEW_SHA:
        raise ValueError("Expected old/fresh single-program stream SHA differs")
    if exists(_project_path(ROOT / NEW)):
        raise ValueError("New owner-facing resource already exists; do not overwrite it")
    old, new = json.loads(before_stream), json.loads(next_stream)
    proof = validate_stream(old, new)
    profile = json.loads(before_profile)
    if profile["source_version"] != VERSION or [len(profile[k]) for k in ("materials", "programs", "bindings")] != [18, 17, 18]:
        raise ValueError("Current production union differs; prepare against reviewed baseline")
    matching = [row for row in profile["programs"] if row["tag"] == "80C3470D"]
    if matching != [dict(tag="80C3470D", resource=OLD_RESOURCE, sha256=OLD_SHA)]:
        raise ValueError("Current Song program is not the pinned zero-direction baseline")
    baseline = deepcopy(profile)
    matching[0].update(resource=NEW_RESOURCE, sha256=NEW_SHA)
    previous_sha = sha(before_profile)
    profile["previous_sha256"] = previous_sha
    profile["mc_song_birth_direction_revision"] = dict(program="80C3470D", resource=NEW_RESOURCE,
        original_zero_resource=OLD_RESOURCE, original_zero_sha256=OLD_SHA,
        local_birth_direction=[1, 0, 0], meaning="Explicit MC source-local +X follows owner horizontal facing; not a recovered native engine input ABI",
        producer="stage3@12 bank2:2.xyz -> bank2:4.xyz; stage3@28 -> bank1:1.xyz",
        source_shader_modified=False, source_lifetime_size_color_random_modified=False,
        source_input_ABI_recovered=False, native_phase_verified=False, visual_acceptance=False,
        direction_fixture=reference(fixture_path))
    compare = deepcopy(profile)
    compare.pop("previous_sha256")
    compare.pop("mc_song_birth_direction_revision")
    next(row for row in compare["programs"] if row["tag"] == "80C3470D").update(resource=OLD_RESOURCE, sha256=OLD_SHA)
    if compare != baseline:
        raise ValueError("Profile candidate alters another program/material/binding")
    pending = [(NEW, next_stream, None), (PROFILE, serialized(profile), previous_sha)]
    files = []
    for relative, data, prior in pending:
        if prior is not None:
            write(out / "before" / relative, raw(_project_path(ROOT / relative)))
        write(out / "staged" / relative, data)
        files.append(dict(path=relative.as_posix(), bytes=len(data), sha256=sha(data), previous_sha256=prior))
    if raw(_project_path(ROOT / PROFILE)) != before_profile or raw(_project_path(ROOT / OLD)) != before_stream or exists(_project_path(ROOT / NEW)):
        raise ValueError("Live production changed during preparation")
    receipt = dict(schema=1, source_version=VERSION, prepared=True, installed=False, resources=2,
        files=files, tool=reference(__file__), source_stage=str(source_stage),
        direction_fixture=reference(fixture_path), previous_sha256=previous_sha,
        retained_zero_stream=reference(_project_path(ROOT / OLD)), proof=proof,
        profile_counts=dict(materials=18, programs=17, bindings=18), duplicate_program_added=False,
        original_sources_shaders_textures_unchanged=True, MC_adaptation_only=True,
        original_direction_ABI_recovered=False, visual_acceptance=False,
        Gradle_run=False, MC_run=False, GPU_run=False, production_modified=False)
    save(out / "receipt.json", receipt)
    print(json.dumps(dict(prepared=True, installed=False, resources=2, stage=str(out), previous_sha256=previous_sha,
                         receipt=reference(out / "receipt.json"))))


def install(stage, out):
    stage = stage.resolve()
    stage.relative_to(EV)
    out = fresh(out)
    receipt = read(stage / "receipt.json")
    if not receipt["prepared"] or receipt["installed"] or receipt["resources"] != 2 or receipt["tool"] != reference(__file__):
        raise ValueError("Wrong or changed prepared single-program candidate")
    if reference(_project_path(ROOT / OLD)) != receipt["retained_zero_stream"]:
        raise ValueError("Retained zero-direction stream changed")
    if reference(receipt["direction_fixture"]["path"]) != receipt["direction_fixture"]:
        raise ValueError("Pinned direction fixture changed")
    if {row["path"] for row in receipt["files"]} != {NEW.as_posix(), PROFILE.as_posix()}:
        raise ValueError("Only the new stream and existing profile may be installed")
    pending = []
    for row in receipt["files"]:
        relative = _project_path(Path(row["path"]))
        target = (_project_path(ROOT / relative)).resolve()
        target.relative_to(_project_path(ROOT / "src/main/resources"))
        data = raw(stage / "staged" / relative)
        if len(data) != row["bytes"] or sha(data) != row["sha256"]:
            raise ValueError("Staged resource SHA changed")
        old = raw(target) if exists(target) else None
        if (sha(old) if old is not None else None) != row["previous_sha256"]:
            raise ValueError("Live baseline changed; no install: " + relative.as_posix())
        pending.append((relative, data, old))
    candidate = json.loads(next(data for relative, data, _ in pending if relative == NEW))
    proof = validate_stream(read(_project_path(ROOT / OLD)), candidate)
    # Back up the overwritten profile and preserved zero stream, and pin the
    # complete plan before the first live write. New resource must be absent.
    write(out / "before" / OLD, raw(_project_path(ROOT / OLD)))
    for relative, _, old in pending:
        if old is not None:
            write(out / "before" / relative, old)
    save(out / "installation_plan.json", dict(backups_complete=True, files=receipt["files"], prepared_receipt=reference(stage / "receipt.json")))
    installed = []
    try:
        for relative, data, _ in pending:
            write(_project_path(ROOT / relative), data)
            if raw(_project_path(ROOT / relative)) != data:
                raise ValueError("Installed resource bytes differ")
            installed.append(relative.as_posix())
            save(out / "progress.json", dict(installed=installed))
    except Exception as error:
        save(out / "installation_failure.json", dict(error=repr(error), installed=installed,
            restore="Restore backed-up profile; remove only the new owner-forward resource whose pinned baseline was absent"))
        raise
    if sha(raw(_project_path(ROOT / OLD))) != OLD_SHA:
        raise ValueError("Retained zero-direction stream changed during installation")
    save(out / "installation_receipt.json", dict(schema=1, installed=True, resources=2, files=receipt["files"],
        previous_sha256=receipt["previous_sha256"], prepared_receipt=reference(stage / "receipt.json"), backups_complete=True,
        retained_zero_stream=reference(_project_path(ROOT / OLD)), proof=proof, MC_adaptation_only=True,
        duplicate_program_added=False, original_direction_ABI_recovered=False, visual_acceptance=False,
        Gradle_run=False, MC_run=False, GPU_run=False, packaged=False))
    print(json.dumps(dict(installed=True, resources=2, receipt=str(out / "installation_receipt.json"))))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source-stage", type=Path, default=EV / "solar_song_birth_direction_run1")
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--install", type=Path, metavar="PREPARED_STAGE", help="Explicitly install an already prepared, unchanged two-resource stage")
    args = parser.parse_args()
    if args.install:
        install(args.install, args.out)
    else:
        prepare(args.source_stage, args.out)


if __name__ == "__main__":
    main()
