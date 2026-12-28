"""Prepare or explicitly install one source Blade Barrage layer and impact hook.

Default preparation is outside main. Installation fails before writes on any
SHA/baseline/path/count mismatch and backs up every existing destination first.
No Gradle, Minecraft, package build, game-directory install or source shader edit.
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
import uuid

from publish_solar_mrt_layers import ROOT, EV, VERSION, PinnedSources, longpath, raw, read, reference, save, sha, write

JAVA=_project_path(Path("src/main/java/com/atlanticpho/destiny2mod/ability/NativeSuperGameplay.java"))
PROFILE=_project_path(Path("src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json"))
BASELINE_SHA="82fd3d8f68e37835c7dfcfd6ce5cd1a6c77f56829beeeffcf148e03dc024d680"
HASH,PARTICLE,PROGRAM,MATERIAL=375052471,"80C38B19","80C31589","80C38B18"
GATE="        if(cast==null||!ownerValid(owner,cast.level,cast.profile)||!cast.level.hasChunkAt(BlockPos.containing(point))||!cast.impacts.add(projectile))return;"


def fresh(path):
    path=path.resolve();path.relative_to(EV.resolve())
    if os.path.exists(longpath(path)):raise ValueError("Fresh output required; evidence is never overwritten")
    return path


def patch_java(before):
    source=before.decode("utf-8");nl="\r\n" if "\r\n" in source else "\n"
    if source.count(GATE)!=1 or "GuardianElementFx.send" in source:
        raise ValueError("Impact baseline differs; review before preparing this hook")
    hook=[
        "        // MC transport: one original source-life birth per validated Blade Barrage collision.",
        "        // Twelve ticks is the packet window, not native timing or the source particle lifetime.",
        "        if(cast.profile.inventoryHash()==375052471L)",
        '            GuardianElementFx.send(owner,375052471L,cast.profile.element(),"impact",point,projectile.launchDirection(),0,12,GuardianElementFx.nextId());']
    result=source.replace(GATE,GATE+nl+nl.join(hook)).encode("utf-8")
    assert result.count(b"GuardianElementFx.send")==1
    assert result.replace((nl+nl.join(hook)).encode(),b"",1)==before
    return result


def destination(relative):
    p=_project_path(Path(relative))
    if p.is_absolute() or ".." in p.parts or not p.as_posix().startswith("src/main/"):
        raise ValueError("Candidate path escapes main")
    target=(_project_path(ROOT/p)).resolve();target.relative_to((_project_path(ROOT/"src/main")).resolve())
    if p.suffix==".java" and p!=JAVA:raise ValueError("Another Java owner is outside this installation")
    if p!=JAVA and not p.as_posix().startswith("src/main/resources/assets/destiny2mod/"):
        raise ValueError("Candidate escapes the exact source namespace")
    return p,target


def controlled_copy(target,data,expected_sha):
    """Only replace a still-matching baseline; new evidence keeps using xb."""
    target=target.resolve()
    exists=os.path.exists(longpath(target))
    current=raw(target) if exists else None
    if (sha(current) if current is not None else None)!=expected_sha:
        raise ValueError("Baseline changed immediately before write: "+str(target))
    if current==data:return "unchanged_verified"
    if current is None:
        # Exclusive create rejects a concurrent new destination.
        write(target,data)
        if raw(target)!=data:raise ValueError("New destination bytes differ")
        return "created"
    # Existing Java/profile are replaced only after all installer backups and
    # preflights. A complete temporary sibling avoids truncating their live
    # bytes if writing the new payload itself fails.
    temporary=target.with_name(target.name+".blade-install-"+uuid.uuid4().hex+".tmp").resolve()
    if temporary.parent!=target.parent:raise ValueError("Temporary path escapes destination parent")
    write(temporary,data)
    if raw(temporary)!=data:raise ValueError("Temporary replacement bytes differ")
    if sha(raw(target))!=expected_sha:raise ValueError("Baseline changed before atomic replacement")
    os.replace(longpath(temporary),longpath(target))
    if raw(target)!=data:raise ValueError("Replaced destination bytes differ")
    return "replaced_after_SHA_and_backup"


def verify_profile(before,after):
    assert before["source_version"]==after["source_version"]==VERSION
    assert {k:len(before[k]) for k in ("materials","programs","bindings")}==dict(materials=18,programs=17,bindings=18)
    assert {k:len(after[k]) for k in ("materials","programs","bindings")}==dict(materials=19,programs=18,bindings=19)
    for k in ("materials","programs","bindings"):assert after[k][:-1]==before[k]
    assert after["materials"][-1]["tag"]==MATERIAL
    assert after["programs"][-1]["tag"]==PROGRAM
    b=after["bindings"][-1]
    assert (b["inventory_hash"],b["particle"],b["program"],b["material"],b["event"],b["mc_birth_count"],b["mc_delay_seconds"])==(HASH,PARTICLE,PROGRAM,MATERIAL,"impact",1,0)
    assert b["event_connected"] and not b["original_phase_verified"] and not b["visual_acceptance"]


def prepare(source_stage,out):
    source_stage=source_stage.resolve();out=fresh(out);pins=PinnedSources()
    source_receipt=read(source_stage/"receipt.json");pins.pin(source_stage/"receipt.json")
    if source_receipt["source_version"]!=VERSION or source_receipt["current_profile_baseline"]["sha256"]!=BASELINE_SHA:
        raise ValueError("Use the fresh Blade stage merged after Song direction correction")
    pins.nested(source_receipt["source_inputs"])
    preflight=EV/"solar_blade_barrage_geometry_preflight_run1/receipt.json"
    pins.pin(preflight);geometry=read(preflight)
    if geometry["material"]!=MATERIAL or geometry["program"]!=PROGRAM or geometry["nonzero_birth_direction_required"]:
        raise ValueError("Wrong source geometry preflight")
    scene=read(EV/"solar_mc_scene_adapters_run4/materials"/MATERIAL/"scene_adapter_profile.json")
    pins.nested(scene)
    before_profile,before_java=raw(_project_path(ROOT/PROFILE)),raw(_project_path(ROOT/JAVA))
    if sha(before_profile)!=BASELINE_SHA:raise ValueError("Live profile changed; fresh reviewed baseline required")
    baseline=json.loads(before_profile)
    publication_path=source_stage/"publication_run1/receipt.json";pins.pin(publication_path)
    publication=read(publication_path)
    if publication["source_version"]!=VERSION or publication["installed"] or len(publication["resources"])!=27:
        raise ValueError("Wrong uninstalled 27-resource source publication")
    if [publication[k] for k in ("materials","programs","bindings","combined_materials","combined_programs","combined_bindings")]!=[1,1,1,19,18,19]:
        raise ValueError("Publication counts differ")
    pending=[];profile_node=None
    for r in publication["resources"]:
        rel=_project_path(Path(r["path"]))
        if rel.is_absolute() or ".." in rel.parts or rel.parts[:2]!=("assets","destiny2mod"):
            raise ValueError("Source resource escapes namespace")
        staged=source_stage/"publication_run1/resources"/rel;data=raw(staged)
        if len(data)!=r["bytes"] or sha(data)!=r["sha256"]:raise ValueError("Source publication SHA changed")
        production=_project_path(Path("src/main/resources"))/rel
        if production==PROFILE:
            profile_node=json.loads(data);continue
        pending.append((production,data,dict(source_stage_resource=reference(staged),original_resource_bytes_preserved=True)))
    if profile_node is None:raise ValueError("Merged profile absent")
    b=profile_node["bindings"][-1]
    if b["inventory_hash"]!=HASH or b["event_connected"] is not False:raise ValueError("Wrong disconnected candidate")
    b.update(event_connected=True,mc_only_event_mapping=True,MC_transport_window_ticks=12,
        event_connection="Paired installation adds exact-hash event after real owner/cast/chunk/impacts.add success",
        MC_schedule_adaptation="One original source-life birth per validated MC main Blade Barrage projectile collision, delay0; native branch/phase/count remain unresolved")
    last=profile_node["mc_adaptations"]["additional_MC_batches"][-1]["adaptations"]
    last["event"]="Exact hash375052471 impact emitted after real NativeSuperGameplay cast/owner/chunk/once-only impact validation"
    last["transport_window_ticks"]=12
    profile_node["mc_blade_barrage_impact_adapter"]=dict(inventory_hash=HASH,particle=PARTICLE,program=PROGRAM,material=MATERIAL,
        event="impact",mc_birth_count=1,mc_delay_seconds=0,MC_transport_window_ticks=12,
        source_lifetime_seconds=.7580000162124634,source_geometry_preflight=reference(preflight),
        source_shader_math_changed=False,source_distance_gate_changed=False,source_size_changed=False,
        native_phase_verified=False,native_emitter_schedule_verified=False,visual_acceptance=False)
    verify_profile(baseline,profile_node)
    after_profile=(json.dumps(profile_node,ensure_ascii=False,indent=2,allow_nan=False)+"\n").encode("utf-8")
    after_java=patch_java(before_java)
    pending += [(PROFILE,after_profile,dict(generated="append one source material/program/impact binding; preserve all18/17/18 previous objects")),
        (JAVA,after_java,dict(generated="four-line exact-hash impact transport hook after existing real once-only validation"))]
    assert len(pending)==28 and len({p[0].as_posix() for p in pending})==28
    files=[]
    for relative,data,description in pending:
        _,target=destination(relative)
        old=raw(target) if os.path.exists(longpath(target)) else None
        if old is not None:write(out/"before"/relative,old)
        write(out/"staged"/relative,data)
        files.append(dict(path=relative.as_posix(),bytes=len(data),sha256=sha(data),
            before_sha256=sha(old) if old is not None else None,before_bytes=len(old) if old is not None else None,
            changed=old!=data,**description))
    mip_paths=[]
    for t in profile_node["materials"][-1]["textures"]:
        for mip in t["source"]["mips"]:
            ns,name=mip["texture"].split(":",1);rel=_project_path(Path("src/main/resources/assets"))/ns/"textures"/(name+".png")
            if sha(raw(out/"staged"/rel))!=mip["source_png_sha256"]:raise ValueError("Original mip SHA differs")
            mip_paths.append(rel.as_posix())
    assert len(set(mip_paths))==22
    write(out/"NativeSuperGameplay.patch","".join(difflib.unified_diff(before_java.decode().splitlines(keepends=True),after_java.decode().splitlines(keepends=True),
        fromfile="a/"+JAVA.as_posix(),tofile="b/"+JAVA.as_posix())).encode())
    if raw(_project_path(ROOT/PROFILE))!=before_profile or raw(_project_path(ROOT/JAVA))!=before_java:raise ValueError("Live baseline changed during preparation")
    pins.pin(__file__)
    receipt=dict(schema=1,source_version=VERSION,prepared=True,installed=False,production_modified=False,
        tool=reference(__file__),source_stage=reference(source_stage/"receipt.json"),source_publication=reference(publication_path),
        inputs=list(pins.files.values()),files=files,profile_baseline_sha256=sha(before_profile),profile_staged_sha256=sha(after_profile),
        Java_baseline_sha256=sha(before_java),Java_staged_sha256=sha(after_java),
        source_resource_files=26,source_mip_files=22,original_VS_PS_mips_CPU_byte_preserved=True,
        old_counts=dict(materials=18,programs=17,bindings=18),new_counts=dict(materials=19,programs=18,bindings=19),
        existing_profile_objects_unchanged=True,MC_transport_window_ticks=12,mc_birth_count=1,
        source_shader_changed=False,source_distance_gate_changed=False,source_size_changed=False,source_lifetime_changed=False,
        native_phase_verified=False,visual_acceptance=False,Gradle_run=False,MC_run=False,packaged=False,game_directory_modified=False)
    save(out/"receipt.json",receipt)
    write(out/"README.md",("# Blade Barrage source layer and minimal real-impact hook: prepared only\n\n"
        "Baseline profile SHA `"+BASELINE_SHA+"` includes Song's direction fix. Existing18 materials/17CPU/18bindings remain identical; candidate is19/18/19. `staged` contains26 original source resources, the appended profile and NativeSuperGameplay.java (28 destinations). `before` preserves bytes of every existing destination.\n\n"
        "The Java diff adds only an exact375052471 collision event after existing cast lookup, finite point, owner/world/chunk validity and impacts.add once-only success. It sends GuardianElementFx impact using actual point and launchDirection, unique ID, radius0, transport window12ticks. The existing client/runtime chooses one MC birth per accepted owner/event/binding. This window is not native timing or particle lifetime. Other super hashes and gameplay damage paths are unchanged.\n\n"
        "Original shader/22mips/CPU bytes, source size, lifetime0.758000016seconds, age/sum gate and source distance gate remain unchanged. Natural interpolated visibility0.39358..0.72696seconds; distance<=4source units correctly suppresses. No +X direction rewrite is needed by this VS. Native original phase, branch, view, attachment, count/rate and visual matching remain unverified.\n\n"
        "No installation/build/client run occurred. `--check-stage <this-stage>` is a read-only full preflight. Only root after pending QA may run `--install-from-stage <this-stage> --out <fresh-install-receipt>`. The installer rejects any changed tool, source input, candidate SHA, live baseline, missing/extra file or counts before any live write; backs up all existing destinations first; checks bytes after each copy and records full SHA receipts. Any changed production baseline requires fresh preparation/review. No Minecraft game directory is touched.\n").encode())
    check(out)
    print(json.dumps(dict(prepared=True,installed=False,stage=str(out),files=28,receipt=reference(out/"receipt.json"))))


def check(stage):
    stage=stage.resolve();r=read(stage/"receipt.json")
    if r["source_version"]!=VERSION or not r["prepared"] or r["installed"] or len(r["files"])!=28 or r["source_mip_files"]!=22:
        raise ValueError("Wrong prepared Blade candidate")
    if r["profile_baseline_sha256"]!=BASELINE_SHA or r["tool"]["sha256"]!=sha(raw(__file__)):
        raise ValueError("Prepared baseline/tool differs")
    pins=PinnedSources();pins.check(r["source_stage"]);pins.check(r["source_publication"]);pins.nested(r["inputs"])
    publication=read(r["source_publication"]["path"])
    original_rows={"src/main/resources/"+f["path"]:f for f in publication["resources"]}
    expected_names=set(original_rows)|{JAVA.as_posix()}
    if len(expected_names)!=28 or len(original_rows)!=27:
        raise ValueError("Original publication destination count changed")
    names=set();pending=[]
    for f in r["files"]:
        relative,target=destination(f["path"])
        if relative.as_posix() in names:raise ValueError("Duplicate destination")
        names.add(relative.as_posix());data=raw(stage/"staged"/relative)
        if len(data)!=f["bytes"] or sha(data)!=f["sha256"]:raise ValueError("Candidate SHA differs")
        original=original_rows.get(relative.as_posix())
        if relative!=PROFILE and relative!=JAVA and (original is None or len(data)!=original["bytes"] or sha(data)!=original["sha256"]):
            raise ValueError("Original resource bytes differ from source publication")
        old=raw(target) if os.path.exists(longpath(target)) else None
        if (sha(old) if old is not None else None)!=f["before_sha256"]:raise ValueError("Live baseline changed: "+f["path"])
        if old is not None:
            backup=raw(stage/"before"/relative)
            if backup!=old:raise ValueError("Prepared baseline backup differs")
        pending.append((relative,data,old,f))
    if names!=expected_names:raise ValueError("Candidate destination set differs from source publication")
    before=raw(_project_path(ROOT/PROFILE));after=raw(stage/"staged"/PROFILE)
    verify_profile(json.loads(before),json.loads(after))
    original_profile_path=_project_path(Path(r["source_publication"]["path"])).parent/"resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json"
    original_profile_bytes=raw(original_profile_path)
    original_profile_record=original_rows[PROFILE.as_posix()]
    if len(original_profile_bytes)!=original_profile_record["bytes"] or sha(original_profile_bytes)!=original_profile_record["sha256"]:
        raise ValueError("Source publication profile bytes changed")
    original_profile=json.loads(original_profile_bytes)
    candidate_profile=json.loads(after)
    if candidate_profile["materials"]!=original_profile["materials"] or candidate_profile["programs"]!=original_profile["programs"]:
        raise ValueError("Source material/CPU objects differ from exact publication")
    if raw(stage/"staged"/JAVA)!=patch_java(raw(_project_path(ROOT/JAVA))):raise ValueError("Java patch is not the exact bounded hook")
    return r,pending


def install(stage,out):
    out=fresh(out);receipt,pending=check(stage)
    for relative,_,old,_ in pending:
        if old is not None:write(out/"before"/relative,old)
    save(out/"installation_plan.json",dict(schema=1,source_stage=reference(stage/"receipt.json"),backups_complete=True,
        files=[p[3] for p in pending],absent_before=[p[0].as_posix() for p in pending if p[2] is None]))
    # Recheck the entire candidate and every baseline after backups and before
    # the first mutation, rather than discovering a late mismatch mid-copy.
    check(stage)
    done=[]
    try:
        for step,(relative,data,_,record) in enumerate(pending,1):
            action=controlled_copy(_project_path(ROOT/relative),data,record["before_sha256"])
            if raw(_project_path(ROOT/relative))!=data:raise ValueError("Installed bytes differ: "+relative.as_posix())
            done.append(dict(record,write_action=action))
            save(out/("step_"+str(step).zfill(2)+".json"),dict(files=done))
    except Exception as error:
        save(out/"installation_failure.json",dict(error=repr(error),files_written=done,
            rollback="Restore only before files in this plan; remove only files explicitly absent_before. No automatic deletion or rollback was attempted."))
        raise
    save(out/"installation_receipt.json",dict(schema=1,source_version=VERSION,tool=reference(__file__),
        source_stage=reference(stage/"receipt.json"),installed=True,backups_complete=True,files=done,
        old_counts=receipt["old_counts"],new_counts=receipt["new_counts"],source_mip_files=22,
        source_shader_changed=False,source_size_changed=False,source_distance_gate_changed=False,source_lifetime_changed=False,
        MC_transport_window_ticks=12,mc_birth_count=1,native_phase_verified=False,visual_acceptance=False,
        Gradle_run=False,MC_run=False,packaged=False,game_directory_modified=False))
    print(json.dumps(dict(installed=True,files=len(done),receipt=reference(out/"installation_receipt.json"))))


def recover_failed_first_install(failed,out):
    """Root-authorized recovery of the two exact run1 exclusive-create files."""
    failed=failed.resolve()
    if failed!=(EV/"solar_blade_barrage_install_run1").resolve():
        raise ValueError("Recovery is restricted to the explicitly authorized first failure")
    out=fresh(out)
    plan=read(failed/"installation_plan.json");failure=read(failed/"installation_failure.json")
    pins=PinnedSources();pins.pin(failed/"installation_plan.json");pins.pin(failed/"installation_failure.json")
    pins.check(plan["source_stage"]);old=read(plan["source_stage"]["path"])
    allowed={"src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu/80c31589_stream.json",
        "src/main/resources/assets/destiny2mod/shaders/core/native_solar_80c38b18.fsh"}
    written={f["path"]:f for f in failure["files_written"]}
    if set(written)!=allowed or plan["files"]!=old["files"] or len(plan["files"])!=28:
        raise ValueError("Failure plan/written items differ; no recovery mutation")
    observations=[];candidates=[]
    for f in plan["files"]:
        relative,target=destination(f["path"])
        data=raw(target) if os.path.exists(longpath(target)) else None
        expected=f["sha256"] if f["path"] in written else f["before_sha256"]
        if (sha(data) if data is not None else None)!=expected:
            raise ValueError("Actual failure state differs; stop: "+f["path"])
        observations.append(dict(path=f["path"],expected_sha256=expected,actual_sha256=sha(data) if data is not None else None))
        if f["before_sha256"] is not None:
            if sha(raw(failed/"before"/relative))!=f["before_sha256"]:
                raise ValueError("Failure baseline backup differs")
        if f["path"] in written:
            if f["path"] not in plan["absent_before"] or f["before_sha256"] is not None or written[f["path"]]!=f or len(data)!=f["bytes"]:
                raise ValueError("Written file is not an exact authorized absent-before candidate")
            candidates.append((relative,target,data,f))
    # Full plan validated before either removal; archive actual candidate bytes
    # and a finite two-file plan before touching production.
    for relative,_,data,_ in candidates:write(out/"removed_candidate_bytes"/relative,data)
    save(out/"recovery_plan.json",dict(schema=1,failed_plan=reference(failed/"installation_plan.json"),
        failure=reference(failed/"installation_failure.json"),observations=observations,
        only_remove_absent_before=[c[0].as_posix() for c in candidates],candidate_bytes_archived=True,
        existing_files_to_restore=[],recursive_operations=False))
    for step,(relative,target,data,f) in enumerate(candidates,1):
        # Re-verify resolved absolute path and bytes just before each exact unlink.
        _,resolved=destination(relative)
        if resolved!=target or raw(target)!=data or sha(raw(target))!=f["sha256"]:
            raise ValueError("Candidate changed before exact removal; stop")
        os.unlink(longpath(target))
        if os.path.exists(longpath(target)):raise ValueError("Exact candidate removal failed")
        save(out/("recovery_step_"+str(step).zfill(2)+".json"),dict(removed_path=relative.as_posix(),removed_sha256=f["sha256"]))
    for f in plan["files"]:
        _,target=destination(f["path"])
        current=raw(target) if os.path.exists(longpath(target)) else None
        if (sha(current) if current is not None else None)!=f["before_sha256"]:
            raise ValueError("Baseline not restored; stop: "+f["path"])
    save(out/"recovery_receipt.json",dict(schema=1,source_version=VERSION,tool=reference(__file__),
        failed_installation_inputs=list(pins.files.values()),removed_exact_files=[c[0].as_posix() for c in candidates],
        candidate_bytes_archived=True,all28_baselines_restored=True,existing_main_files_modified=False,
        original_failure_evidence_modified=False,profile_baseline_sha256=sha(raw(_project_path(ROOT/PROFILE))),
        Java_baseline_sha256=sha(raw(_project_path(ROOT/JAVA))),recursive_delete=False,Gradle_run=False,MC_run=False))
    print(json.dumps(dict(recovery_complete=True,removed_files=2,receipt=reference(out/"recovery_receipt.json"))))


def io_regression(out):
    """Exercise create/skip/overwrite and unique progress in isolated evidence."""
    out=fresh(out);probe=out/"scratch/profile.json"
    save(out/"test_plan.json",dict(scope="Isolated tool IO regression only; no main files",production_modified=False))
    assert controlled_copy(probe,b"old",None)=="created"
    save(out/"step_01.json",dict(step=1))
    write(out/"before/profile.json",raw(probe))
    assert controlled_copy(probe,b"new",sha(b"old"))=="replaced_after_SHA_and_backup"
    save(out/"step_02.json",dict(step=2))
    assert controlled_copy(probe,b"new",sha(b"new"))=="unchanged_verified"
    rejected=[]
    for expected in (None,sha(b"wrong")):
        try:controlled_copy(probe,b"must_not_write",expected)
        except ValueError:rejected.append(expected)
        else:raise AssertionError("Mismatched expected SHA was not rejected")
    assert raw(probe)==b"new" and raw(out/"before/profile.json")==b"old"
    save(out/"receipt.json",dict(schema=1,tool=reference(__file__),new_file_create=True,
        existing_file_SHA_guarded_replace=True,unchanged_file_verified_skip=True,two_unique_progress_files=True,
        absent_and_mismatch_baselines_rejected=len(rejected),backup_bytes_preserved=True,
        production_modified=False,Gradle_run=False,MC_run=False))
    print(json.dumps(dict(io_regression_passed=True,receipt=reference(out/"receipt.json"))))


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    mode=ap.add_mutually_exclusive_group()
    mode.add_argument("--install-from-stage",type=Path)
    mode.add_argument("--check-stage",type=Path)
    mode.add_argument("--recover-failed-install",type=Path)
    mode.add_argument("--self-test-io",action="store_true")
    ap.add_argument("--source-stage",type=Path,default=EV/"solar_blade_barrage_color_stage_run2")
    ap.add_argument("--out",type=Path,default=EV/"solar_blade_barrage_runtime_stage_run1")
    args=ap.parse_args()
    if args.check_stage:
        _,pending=check(args.check_stage);print(json.dumps(dict(preflight_passed=True,files=len(pending),production_modified=False)))
    elif args.recover_failed_install:recover_failed_first_install(args.recover_failed_install,args.out)
    elif args.self_test_io:io_regression(args.out)
    elif args.install_from_stage:install(args.install_from_stage,args.out)
    else:prepare(args.source_stage,args.out)


if __name__=="__main__":main()
