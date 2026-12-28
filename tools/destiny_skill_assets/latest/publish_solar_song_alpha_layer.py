"""Prepare (default) or explicitly install the original Song color/alpha layer.

Preparation never changes production. Installation rejects changed live Java or
profile baselines, verifies every staged SHA before any write, and backs up each
overwritten file. Original shader/mip/CPU bytes and all existing profile objects
are retained. This tool does not run Gradle, Minecraft, GPU tests or packaging.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import difflib
import json
import os
from pathlib import Path

from publish_solar_mrt_layers import (ROOT, EV, VERSION, PinnedSources, longpath,
    raw, read, reference, save, sha, write)
from stage_solar_song_alpha_layer import MATERIAL, PARTICLE, PROGRAM, ITEM, ARRAYS, LANES

JAVA = _project_path(Path("src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarLayerRuntime.java"))
PROFILE = _project_path(Path("src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json"))
PS_SHA = "b0c52ca50eca6039c2898177aa73deb6ab633d58acd1450c57a373d6b048dd81"


def outside_production(path):
    path = path.resolve()
    if path == _project_path(ROOT / "src") or _project_path(ROOT / "src") in path.parents or os.path.exists(longpath(path)):
        raise ValueError("Choose a fresh output outside production; evidence is never overwritten")
    return path


def patch_java(before):
    source = before.decode("utf-8")
    newline = "\r\n" if "\r\n" in source else "\n"
    old = 'Set.of("source_color_additive","source_distortion_two_mrt").contains(material.output)'
    new = 'Set.of("source_color_additive","source_color_native_alpha","source_distortion_two_mrt").contains(material.output)'
    if source.count(old) != 1:
        raise ValueError("Current output admission anchor differs; review the new baseline")
    source = source.replace(old, new)
    old = "            if(distortion(material))validateDistortion(material);"
    if source.count(old) != 1:
        raise ValueError("Material validation anchor differs")
    source = source.replace(old, old + newline + "            else if(nativeAlpha(material))validateNativeAlpha(material);")
    anchor = '    private static boolean distortion(Material material){return "source_distortion_two_mrt".equals(material.output);}'
    if source.count(anchor) != 1:
        raise ValueError("Source domain helper anchor differs")
    method = '''    private static boolean nativeAlpha(Material material){return "source_color_native_alpha".equals(material.output);}
    /** This one source PS writes color plus nonzero alpha. Keep its original
     * ONE/INV_SRC_ALPHA/ADD blend, including alpha; never force alpha to zero or
     * reinterpret it as signed distortion. Shader bytes are pinned at install. */
    private static void validateNativeAlpha(Material material) {
        if(!"80C3470E".equals(material.tag)
            ||!"b0c52ca50eca6039c2898177aa73deb6ab633d58acd1450c57a373d6b048dd81".equals(material.original_pixel_dxbc_sha256)
            ||!material.requires_scene_depth||material.sampler_count!=4||material.textures.length!=3
            ||!"P_t0_s1_s".equals(material.textures[0].uniform)||!"P_t1_s1_s".equals(material.textures[1].uniform)
            ||!"P_t2_s1_s".equals(material.textures[2].uniform)
            ||!Map.of("P_cb8",8,"P_cb2",1,"P_cb12",13,"P_cb13",2,"P_cb0",98,
                "V_cb1",4,"V_cb12",8,"V_cb0",118,"V_inputs",6).equals(material.register_arrays)
            ||material.bank1_read_lanes.size()!=6)
            throw new IllegalArgumentException("Unadmitted original color/alpha ABI");
        int[][] expectedLanes={{0,1,2,3},{0,1,2,3},{0,1,2,3},{0,1,2},{0,1,2,3},{0,1}};
        for(int row=0;row<expectedLanes.length;row++)if(!Arrays.equals(material.bank1_read_lanes.get(row),expectedLanes[row]))
            throw new IllegalArgumentException("Changed original color/alpha bank1 lanes");
        var pixel=material.adapter_profile.getAsJsonObject("stages").getAsJsonObject("Pixel");
        if(!"P_cb0".equals(pixel.get("material_uniform").getAsString())
            ||!pixel.getAsJsonArray("live_tfx_outputs").isEmpty()||pixel.getAsJsonObject("required_inputs").size()!=0)
            throw new IllegalArgumentException("Changed original alpha material parameters");
        var alpha=pixel.getAsJsonArray("source_static_rows").get(97).getAsJsonArray();
        if(alpha.size()!=4||alpha.get(0).getAsFloat()!=.5f||alpha.get(1).getAsFloat()!=0
            ||alpha.get(2).getAsFloat()!=0||alpha.get(3).getAsFloat()!=0)
            throw new IllegalArgumentException("Changed original cb97 alpha row");
        var state=material.original_render_states;
        if(state==null||!state.get("blend_enabled").getAsBoolean()||state.get("blend_index").getAsInt()!=8
            ||!state.getAsJsonObject("blend").get("IndependentBlendEnable").getAsBoolean())
            throw new IllegalArgumentException("Missing original color/alpha blend");
        var desc=state.getAsJsonObject("blend").getAsJsonArray("BlendDesc").get(0).getAsJsonObject();
        String[] fields={"SourceBlend","DestinationBlend","BlendOperation","SourceAlphaBlend","DestinationAlphaBlend","AlphaBlendOperation","RenderTargetWriteMask"};
        int[] expected={2,6,1,2,6,1,15};
        for(int i=0;i<fields.length;i++)if(desc.get(fields[i]).getAsInt()!=expected[i])
            throw new IllegalArgumentException("Changed original color/alpha blend");
    }
'''.replace("\n", newline)
    source = source.replace(anchor, method + anchor)
    return source.encode("utf-8")


def line_evidence(path, snippets):
    data = raw(path)
    lines = data.decode("utf-8").splitlines()
    matches = []
    for label, snippet in snippets:
        found = [i+1 for i, line in enumerate(lines) if snippet in line]
        if len(found) != 1:
            raise ValueError("Lifecycle proof anchor differs: " + label)
        number = found[0]
        matches.append(dict(label=label, line=number, source_line=lines[number-1]))
    return dict(source=reference(path), anchors=matches)


def lifecycle_evidence():
    roaming = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/ability/NativeRoamingSupers.java")
    kernel = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/ability/NativeMeleeAnimations.java")
    fx = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/ability/GuardianElementFx.java")
    client = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/effects/GuardianElementEffects.java")
    runtime = _project_path(ROOT / JAVA)
    catalog = _project_path(ROOT / "src/main/resources/assets/destiny2mod/native_skills/guardian_native_roaming_supers.json")
    if not os.path.exists(longpath(catalog)):
        # The current resource is data-owned; resolve the exact known basename.
        matches = list((_project_path(ROOT / "src/main/resources")).rglob("guardian_native_roaming_supers.json"))
        if len(matches) != 1:
            raise ValueError("Roaming profile source is not unique")
        catalog = matches[0]
    profile = read(catalog)
    def find_song(value):
        if isinstance(value, dict):
            if value.get("inventory_hash") == ITEM and "behaviour" in value:
                yield value
            for child in value.values():
                yield from find_song(child)
        elif isinstance(value, list):
            for child in value:
                yield from find_song(child)
    song = list(find_song(profile))
    if len(song) != 1 or song[0].get("behaviour") != "song_of_flame":
        raise ValueError("Actual Song server profile differs")
    evidence = [
        line_evidence(roaming, [("normal spend consumes actual super charge", "owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.spend("),
            ("paid reservation before release", "PENDING.put(owner,new Reservation("),
            ("release requires reservation and paid selected profile", "if(reserved==null||p==null||reserved.profile()!=p"),
            ("cast identity prevents duplicate successful release", "PENDING.remove(owner);LAST_RELEASE.put(owner,castIdentity);"),
            ("successful real cast installed before event", "var c=new Cast(owner,p,castIdentity,origin);CASTS.put(owner,c);publishBudget(c);"),
            ("Song is non-field and emits actual super_start", 'fx(c,c.field()?"field_start":"super_start",origin,owner.getLookAngle()'),
            ("unique FX lifecycle identity", "start=level.getGameTime();until=start+p.durationTicks();eventId=GuardianElementFx.nextId();"),
            ("field classification excludes Song", 'boolean field(){return p.behaviour().equals("ward_of_dawn")||p.behaviour().equals("well_of_radiance");}')]),
        line_evidence(kernel, [("normal kernel spends roaming reservation", "case ROAMING->NativeRoamingSupers.spend("),
            ("normal timed release calls roaming", "case ROAMING->NativeRoamingSupers.release("),
            ("cancel before release cancels reservation", "if(!cast.released&&cast.release.kind()==Gameplay.ROAMING)NativeRoamingSupers.cancelPending(p);")]),
        line_evidence(fx, [("actual S2C carries server original start", "var packet=new GuardianElementEffectPacket("),
            ("start retained for observer replay", 'if(phase.equals("field_start")||phase.equals("super_start"))ACTIVE.put(')]),
        line_evidence(client, [("accepted events deduplicate original identity", "if(old!=null&&(old.terminal()||"),
            ("late replay keeps original server deadline", "long remaining=durationTicks-(now-serverTick);"),
            ("immutable accepted source event view", "public static List<NativeEvent> nativeEvents(){")]),
        line_evidence(runtime, [("source birth deduplicated by owner/event/binding", "var key=new Key(event.ownerId(),event.eventId(),index);live.add(key);if(SEEN.containsKey(key))continue;"),
            ("source birth uses original event start", "BIRTHS.add(new Birth(key,binding,event.position(),event.direction(),event.serverStart()+binding.mc_delay_seconds*20.,variant));"),
            ("one-second source lifetime remains authoritative", "return now-birth.started>=birth.variant.lifetime_seconds*20."),
            ("source stop removes non-impact births", 'BIRTHS.removeIf(birth->!birth.binding.event.equals("impact")&&!live.contains(birth.key));')])]
    return dict(schema=1, source_version=VERSION, source_catalog=reference(catalog), actual_song_profile=song[0],
        code_paths=evidence, static_paid_event_path_confirmed=True, binding_event="super_start", mc_birth_count=1,
        no_new_server_event=True, preview_effects_added=False, native_phase_verified=False, MC_run=False,
        conclusion="The existing normal server release requires a paid reservation, consumes it once, emits one unique super_start after installing Song state; existing client owner/event/binding dedup prevents replay rebirth. This is current-code evidence, not a new actual-client or native dispatch validation.")


def prepare(source_stage, out):
    out = outside_production(out)
    source_stage = source_stage.resolve()
    pins = PinnedSources()
    receipt = read(source_stage / "receipt.json")
    pins.pin(source_stage / "receipt.json")
    if receipt["source_version"] != VERSION or receipt["resources"] != 35 or receipt["native_mips"] != 29 or receipt["runtime_bindings"] != 0 or receipt["source_pixel_dxbc_sha256"] != PS_SHA:
        raise ValueError("Wrong source Song alpha stage")
    pins.nested(receipt["source_files"])
    pending = []
    for row in receipt["resource_files"]:
        relative = _project_path(Path(row["path"]))
        if relative.is_absolute() or ".." in relative.parts or relative.parts[:2] != ("assets", "destiny2mod"):
            raise ValueError("Resource escapes the pinned namespace")
        staged = source_stage / "resources" / relative
        data = raw(staged)
        if len(data) != row["bytes"] or sha(data) != row["sha256"]:
            raise ValueError("Changed source stage resource")
        pending.append((_project_path(Path("src/main/resources")) / relative, data, dict(source_stage_resource=reference(staged), byte_exact_source=row.get("byte_exact", False))))
    material = read(source_stage / "merge_materials.json")
    program = read(source_stage / "merge_programs.json")
    if len(material) != 1 or len(program) != 1 or material[0]["tag"] != MATERIAL or program[0]["tag"] != PROGRAM or material[0]["output"] != "source_color_native_alpha" or material[0]["register_arrays"] != ARRAYS or material[0]["bank1_read_lanes"] != LANES:
        raise ValueError("Source merge object differs")
    pins.pin(source_stage / "merge_materials.json")
    pins.pin(source_stage / "merge_programs.json")
    before_java, before_profile = raw(_project_path(ROOT / JAVA)), raw(_project_path(ROOT / PROFILE))
    profile = json.loads(before_profile)
    if profile["schema"] != 1 or profile["source_version"] != VERSION or profile["element"] != "solar":
        raise ValueError("Wrong production profile baseline")
    old_materials = list(profile["materials"])
    old_programs = list(profile["programs"])
    old_bindings = list(profile["bindings"])
    if any(v["tag"] == MATERIAL for v in old_materials) or any(v["tag"] == PROGRAM for v in old_programs):
        raise ValueError("Song alpha is already present; review rather than duplicate")
    proof = lifecycle_evidence()
    profile["materials"] += material
    profile["programs"] += program
    binding = dict(inventory_hash=ITEM, particle=PARTICLE, program=PROGRAM, material=MATERIAL, event="super_start",
        mc_delay_seconds=0.0, mc_birth_count=1, mc_only_event_mapping=True, original_phase_verified=False,
        native_emitter_schedule_verified=False, source_host_attachment_verified=False, visual_acceptance=False,
        reason="Unique item-owned Song sequence; one explicit MC birth on existing paid server super_start, not recovered native timing/count")
    if any(v["inventory_hash"] == ITEM and v["material"] == MATERIAL and v["event"] == "super_start" for v in old_bindings):
        raise ValueError("Duplicate Song binding")
    profile["bindings"].append(binding)
    profile["mc_song_alpha_adaptations"] = dict(material=MATERIAL, particle=PARTICLE, program=PROGRAM,
        output="source_color_native_alpha", original_alpha_preserved=True, original_source_blend="ONE/INV_SRC_ALPHA/ADD for RGB and alpha",
        source_pixel_dxbc_sha256=PS_SHA, source_stage=reference(source_stage / "receipt.json"),
        event="Existing actual paid server Song super_start; one MC birth", source_lifetime_seconds=1,
        original_phase_verified=False, native_emitter_schedule_verified=False, source_host_attachment_verified=False,
        native_dispatch_verified=False, visual_acceptance=False)
    if profile["materials"][:-1] != old_materials or profile["programs"][:-1] != old_programs or profile["bindings"][:-1] != old_bindings:
        raise ValueError("Existing profile entries changed")
    patched_java = patch_java(before_java)
    merged_profile = (json.dumps(profile, ensure_ascii=False, indent=2, allow_nan=False) + "\n").encode("utf-8")
    pending += [(JAVA, patched_java, dict(generated="explicit source alpha admission and exact original blend/ABI checks")),
        (PROFILE, merged_profile, dict(generated="append one source material/program and explicit MC paid-start binding"))]
    baseline = []
    files = []
    for relative, data, description in pending:
        target = (_project_path(ROOT / relative)).resolve()
        target.relative_to((_project_path(ROOT / "src/main")).resolve())
        current = raw(target) if os.path.exists(longpath(target)) else None
        before_sha = sha(current) if current is not None else None
        if current is not None:
            write(out / "before" / relative, current)
        write(out / "staged" / relative, data)
        baseline.append(dict(path=relative.as_posix(), before_sha256=before_sha, before_bytes=None if current is None else len(current)))
        files.append(dict(path=relative.as_posix(), bytes=len(data), sha256=sha(data), before_sha256=before_sha,
            changed=current != data, **description))
    diff = "".join(difflib.unified_diff(before_java.decode().splitlines(keepends=True), patched_java.decode().splitlines(keepends=True),
        fromfile="a/"+JAVA.as_posix(), tofile="b/"+JAVA.as_posix()))
    write(out / "NativeSolarLayerRuntime.patch", diff.encode("utf-8"))
    save(out / "lifecycle_evidence.json", proof)
    save(out / "profile_merge_summary.json", dict(old_materials=len(old_materials), old_programs=len(old_programs), old_bindings=len(old_bindings),
        new_materials=len(profile["materials"]), new_programs=len(profile["programs"]), new_bindings=len(profile["bindings"]),
        existing_objects_unchanged=True, added_binding=binding))
    # Fail if an integration owner changed either baseline while we prepared.
    if raw(_project_path(ROOT / JAVA)) != before_java or raw(_project_path(ROOT / PROFILE)) != before_profile:
        raise ValueError("Production baseline changed during preparation; discard this candidate, not production")
    save(out / "receipt.json", dict(schema=1, source_version=VERSION, tool=reference(__file__), source_stage=reference(source_stage / "receipt.json"),
        prepared=True, installed=False, production_modified=False, files=files, baselines=baseline,
        Java_baseline_sha256=sha(before_java), Java_staged_sha256=sha(patched_java),
        profile_baseline_sha256=sha(before_profile), profile_staged_sha256=sha(merged_profile),
        original_source_resources=35, original_wrappers_byte_exact=True, original_source_mips=29,
        added_materials=1, added_programs=1, added_bindings=1, existing_objects_unchanged=True,
        paid_event_static_path_confirmed=True, native_phase_verified=False, visual_acceptance=False,
        Gradle_run=False, MC_run=False, new_GPU_check_run=False))
    write(out / "README.md", ("# Song alpha production candidate: prepared, not installed\n\n"
        + "This is a reviewable staged patch based on exact current production Java/profile SHA. Main is unchanged. `NativeSolarLayerRuntime.patch` adds explicit `source_color_native_alpha` admission and rejects changed source PS identity, ABI, cb97 alpha row and original ONE/INV_SRC_ALPHA/ADD blend. Existing drawQuad/scene-depth/TFX/source CPU clocks and alpha expressions remain unchanged.\n\n"
        + "`staged/src/main` contains 35 pinned source-stage resources plus the merged profile and Java candidate (37 destinations). `before` stores the current bytes for every existing destination. The profile appends one material, one program and one Song super_start binding; all previous objects remain identical. Source alpha remains nonzero, not rewritten to an alpha-zero substitute.\n\n"
        + "`lifecycle_evidence.json` records actual code lines: normal server spend creates a paid reservation; release consumes it idempotently and sends Song's unique super_start; client accepted-event and per-binding identity dedup retains the original server time. The source stream expires after its actual one-second lifetime. No new event system or server behavior is added. This is static current-code evidence, not new runtime acceptance. Native phase, count/rate, attachment, live dispatch and visual match remain unverified.\n\n"
        + "Prepare against a fresh baseline: `python -X utf8 -B tools/destiny_skill_assets/latest/publish_solar_song_alpha_layer.py --source-stage <solar_song_alpha_stage_run1> --out <fresh-stage>`.\n\n"
        + "Only after current QA ends and root accepts the patch: `python -X utf8 -B tools/destiny_skill_assets/latest/publish_solar_song_alpha_layer.py --install-from-stage <this-stage> --out <fresh-installation-receipt>`. Every staged SHA and every production baseline (including absent paths) must still match; otherwise installation stops before mutation and a fresh preparation/review is required. Installation first backs up all existing destinations, then copies only these 37 files, verifies bytes and writes a receipt; it performs no build, test, package or installation to a Minecraft game directory.\n").encode("utf-8"))
    print(json.dumps(dict(prepared=True, installed=False, production_modified=False, stage=str(out), files=len(files),
        Java_baseline_sha256=sha(before_java), profile_baseline_sha256=sha(before_profile), receipt_sha256=sha(raw(out / "receipt.json")))))


def install(stage, out):
    stage, out = stage.resolve(), outside_production(out)
    receipt = read(stage / "receipt.json")
    if receipt["source_version"] != VERSION or not receipt["prepared"] or receipt["installed"] or receipt["original_source_resources"] != 35 or len(receipt["files"]) != 37:
        raise ValueError("Wrong prepared Song candidate")
    if receipt["tool"]["sha256"] != sha(raw(__file__)):
        raise ValueError("Publisher changed since preparation; prepare again")
    pending = []
    for record in receipt["files"]:
        relative = _project_path(Path(record["path"]))
        if relative.is_absolute() or ".." in relative.parts or not relative.as_posix().startswith("src/main/"):
            raise ValueError("Candidate destination escapes production main")
        if relative.suffix == ".java" and relative != JAVA:
            raise ValueError("Candidate attempts to alter another Java owner")
        data = raw(stage / "staged" / relative)
        if len(data) != record["bytes"] or sha(data) != record["sha256"]:
            raise ValueError("Staged candidate SHA differs")
        target = (_project_path(ROOT / relative)).resolve()
        target.relative_to((_project_path(ROOT / "src/main")).resolve())
        current = raw(target) if os.path.exists(longpath(target)) else None
        if (sha(current) if current is not None else None) != record["before_sha256"]:
            raise ValueError("Production baseline changed; no install: " + relative.as_posix())
        pending.append((relative, data, current, record))
    # All preflights complete before any live write. Back up every overwritten
    # destination before the first mutation, including source resources shared
    # byte-exactly with older layers.
    for relative, _, current, _ in pending:
        if current is not None:
            write(out / "before" / relative, current)
    save(out / "installation_plan.json", dict(schema=1, source_stage=reference(stage / "receipt.json"),
        backups_complete=True, destinations=[r[3] for r in pending]))
    installed = []
    try:
        for relative, data, _, record in pending:
            target = _project_path(ROOT / relative)
            os.makedirs(longpath(target.parent), exist_ok=True)
            with open(longpath(target), "wb") as handle:
                handle.write(data)
            if raw(target) != data:
                raise ValueError("Installed bytes differ: " + relative.as_posix())
            installed.append(record)
            save(out / ("progress_" + str(len(installed)).zfill(2) + ".json"), dict(installed=installed))
    except Exception as error:
        save(out / "installation_failure.json", dict(error=repr(error), installed=installed,
            restore="Restore saved before files and remove only destinations explicitly absent in the pinned baseline; no automatic rollback attempted"))
        raise
    save(out / "installation_receipt.json", dict(schema=1, source_version=VERSION, tool=reference(__file__), source_stage=reference(stage / "receipt.json"),
        installed=True, files=installed, backups_complete=True, original_wrappers_byte_exact=True, original_source_mips=29,
        original_alpha_preserved=True, existing_profile_objects_unchanged=True, added_materials=1, added_programs=1, added_bindings=1,
        native_phase_verified=False, native_dispatch_verified=False, visual_acceptance=False,
        Gradle_run=False, MC_run=False, new_GPU_check_run=False, packaged=False, game_directory_modified=False))
    print(json.dumps(dict(installed=True, files=len(installed), receipt=str(out / "installation_receipt.json"))))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source-stage", type=Path, default=EV / "solar_song_alpha_stage_run1")
    parser.add_argument("--out", type=Path, default=EV / "solar_song_alpha_runtime_stage_run1")
    parser.add_argument("--install-from-stage", type=Path)
    args = parser.parse_args()
    if args.install_from_stage:
        install(args.install_from_stage, args.out)
    else:
        prepare(args.source_stage, args.out)


if __name__ == "__main__":
    main()
