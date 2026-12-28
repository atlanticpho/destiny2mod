"""Audit the saved 31 closed Solar color materials and stage four super hashes.

This bounded batch reads existing coverage, owner declarations and scene
adapters. It does not extract, scan consumers, alter Java, install resources,
compile, or start Minecraft. Each selected item receives one explicit MC birth
on its already-existing paid super_start; native phase/count remain unknown.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import json
import math
import os
from pathlib import Path
import struct
import subprocess
import sys

from publish_solar_mrt_layers import (ROOT, EV, VERSION, PinnedSources, longpath,
    raw, read, reference, save, sha, write, same_node, sequence_nodes)
from publish_solar_song_alpha_layer import line_evidence

PROFILE = _project_path(ROOT / "src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json")
TARGETS = [
    dict(inventory_hash=375052469, behaviour="golden_deadshot", particle="80C38BDC", program="80C38BD3", material="80C38BDB", wrapper="80A5BFC7"),
    dict(inventory_hash=375052468, behaviour="golden_marksman", particle="80C38BDC", program="80C38BD3", material="80C38BDB", wrapper="80A5BFC7"),
    dict(inventory_hash=2747500760, behaviour="burning_maul", particle="80C3B371", program="80C3B367", material="80C3B36E", wrapper="80C2F254"),
    dict(inventory_hash=2274196886, behaviour="daybreak", particle="80C34809", program="80C34808", material="80C346CD", wrapper="80A5A9D4")]


def audit_tables(coverage, inventory, scenes, profile):
    by_hash = {}
    for row in coverage["rows"]:
        record = by_hash.setdefault(row["inventory_hash"], dict(inventory_hash=row["inventory_hash"], name=row["name"],
            name_zh=row["name_zh"], classes=[], categories=[], original_item=row["source_item_hash"],
            current_profile_bindings=[], other_current_native_layers=[], closed_color_candidates=[],
            native_visual_acceptance=False))
        for key, value in (("classes", row["character_class"]), ("categories", row["category"])):
            if value not in record[key]:
                record[key].append(value)
    for binding in profile["bindings"]:
        if binding["inventory_hash"] in by_hash:
            by_hash[binding["inventory_hash"]]["current_profile_bindings"].append(binding)
    # A separate current production renderer admits this actual original GPU
    # layer, so absence from solar_cpu_layers must not erase Hammer coverage.
    hammer = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarHammerEffect.java")
    if 'private static final long HASH=2747500761L;' not in raw(hammer).decode():
        raise ValueError("Hammer renderer scope changed; refresh the bounded table")
    by_hash[2747500761]["other_current_native_layers"].append(dict(renderer=reference(hammer), particle="80C34244",
        scope="original projectile source layer admitted by this explicit hash; not whole skill/phase/visual acceptance"))
    material_rows = {s["material"]: dict(material=s["material"], source_scene_profile=s["profile"], particles=s["particles"],
        programs=s["programs"], needs_real_MC_depth=s["needs_real_MC_depth"], syntax_linked=s["syntax_linked"],
        currently_installed=any(m["tag"] == s["material"] for m in profile["materials"]), configured_inventory_hashes=[],
        skills_without_any_current_layer=[], native_phase_verified=False) for s in scenes}
    for item in inventory["items"]:
        record = by_hash[item["inventory_hash"]]
        seen = set()
        for prop in item["properties"]:
            for component in prop["components"]:
                for node in component.get("nodes", []):
                    for scene in scenes:
                        for particle in sorted(set(scene["particles"]) & set(node.get("particles", []))):
                            key = (scene["material"], particle, prop["wrapper"], component["tag"], node["index"])
                            if key in seen:
                                continue
                            seen.add(key)
                            record["closed_color_candidates"].append(dict(material=scene["material"], particle=particle,
                                material_program_candidates=scene["programs"], wrapper=prop["wrapper"], sequence=component["tag"],
                                work=node["index"], work_offset=node["offset"], parent=node["parent"], start=node["start"],
                                configured_duration=node["configured_duration"], native_phase_verified=False))
                            material = material_rows[scene["material"]]
                            if item["inventory_hash"] not in material["configured_inventory_hashes"]:
                                material["configured_inventory_hashes"].append(item["inventory_hash"])
        record["current_layer_state"] = "partial_original_layers_installed" if record["current_profile_bindings"] or record["other_current_native_layers"] else "no_current_admitted_original_particle_layer"
        record["candidate_materials"] = sorted({c["material"] for c in record["closed_color_candidates"]})
        record["uninstalled_candidate_materials"] = [m for m in record["candidate_materials"] if not material_rows[m]["currently_installed"]]
        record["selected_this_batch"] = any(t["inventory_hash"] == item["inventory_hash"] for t in TARGETS)
        record["boundary"] = "Existing declarations only. Candidate ownership does not establish phase, view, host, count or live native branch."
    for material in material_rows.values():
        material["configured_inventory_hashes"].sort()
        material["skills_without_any_current_layer"] = [h for h in material["configured_inventory_hashes"] if by_hash[h]["current_layer_state"] == "no_current_admitted_original_particle_layer"]
    return sorted(by_hash.values(), key=lambda v: (v["classes"], v["categories"], v["inventory_hash"])), list(material_rows.values())


def owned_routes(inventory, direct, pins):
    wanted = {(t["inventory_hash"], t["particle"]): t for t in TARGETS}
    declaration = {d["particle"]: d for d in direct["particles"] if d["particle"] in {t["particle"] for t in TARGETS}}
    for particle, d in declaration.items():
        t = next(t for t in TARGETS if t["particle"] == particle)
        _, data = pins.check(d["source"])
        if d["metadata"]["schema"] != "80806920" or len(data) != 72 or d["program"] != t["program"] or d["raster_material"] != t["material"]:
            raise ValueError("Direct source particle edge differs")
        if struct.unpack_from("<I", data, 0)[0] != int(t["program"], 16) or struct.unpack_from("<I", data, 24)[0] != int(t["material"], 16):
            raise ValueError("Raw program/material slots differ")
    if len(declaration) != 3:
        raise ValueError("Three exact direct particles required")
    routes = {}
    for item in inventory["items"]:
        for prop in item["properties"]:
            for component in prop["components"]:
                selected = [(n, particle) for n in component.get("nodes", []) for particle in n.get("particles", [])
                    if (item["inventory_hash"], particle) in wanted]
                if not selected:
                    continue
                _, item_bytes = pins.check(item["source_item"])
                selector = prop["selector_property"]
                at = selector["source_offset"]
                if item_bytes[at:at+40].hex() != selector["raw40_hex"]:
                    raise ValueError("Selected item property raw bytes changed")
                _, wrapper_bytes = pins.check(prop["wrapper_source"])
                at = component["offset"]
                if wrapper_bytes[at:at+12].hex() != component["raw12"] or struct.unpack_from("<I", wrapper_bytes, at)[0] != int(component["tag"], 16):
                    raise ValueError("Selected wrapper ownership row changed")
                _, data = pins.check(component["source"])
                if component["body_schema"] != "80808179":
                    raise ValueError("Selected direct component is not the typed sequence")
                parsed = {(n["group"], n["index"]): n for n in sequence_nodes(data)}
                for n in component["nodes"]:
                    same_node(n, parsed[(n["group"], n["index"])])
                    if struct.unpack_from("<f", data, n["offset"]+24)[0] != n["configured_duration"]:
                        raise ValueError("Configured node duration changed")
                groups = {n["index"]: n for n in component["nodes"] if n["group"] == "group"}
                for n, particle in selected:
                    target = wanted[(item["inventory_hash"], particle)]
                    if prop["wrapper"] != target["wrapper"]:
                        raise ValueError("Selected exact wrapper differs")
                    parents, parent, seen = [], n["parent"], set()
                    while parent >= 0:
                        if parent in seen or parent not in groups:
                            raise ValueError("Invalid finite parent chain")
                        seen.add(parent)
                        g = groups[parent]
                        parents.append(g)
                        parent = g["parent"]
                    key = (item["inventory_hash"], prop["wrapper"], component["tag"], n["index"], particle)
                    if key not in routes:
                        routes[key] = dict(inventory_hash=item["inventory_hash"], item_tag=item["item_tag"], source_item=item["source_item"],
                            catalog_contexts=item["catalog_contexts"], wrapper=prop["wrapper"], wrapper_source=prop["wrapper_source"],
                            wrapper_owner_offset=component["offset"], wrapper_owner_raw12=component["raw12"], sequence=component["tag"],
                            sequence_source=component["source"], sequence_metadata=component["metadata"], body_schema=component["body_schema"],
                            work=dict(**n, raw36_hex=data[n["offset"]:n["offset"]+36].hex()), parents_nearest_first=parents,
                            particle=particle, program=target["program"], material=target["material"], selector_properties=[],
                            configured_reference_confirmed=True, native_phase_verified=False, source_live_dispatch_verified=False,
                            source_view_gate_verified=False, source_emitter_count_verified=False, source_attachment_verified=False)
                    routes[key]["selector_properties"].append(selector)
    result = sorted(routes.values(), key=lambda v: (v["inventory_hash"], v["sequence"], v["work"]["index"]))
    if {(v["inventory_hash"], v["particle"]) for v in result} != set(wanted):
        raise ValueError("A selected skill has no exact owned configuration")
    return dict(schema=1, source_version=VERSION, configured_paths=result, direct_particles=list(declaration.values()),
        native_phase_verified=False, source_live_dispatch_verified=False)


def check_stream(data, target, lanes):
    stream = json.loads(data)
    if stream["source_version"] != VERSION or stream["program"] != target["program"] or stream["source_geometry_mode"] != 0 or len(stream["variants"]) != 8:
        raise ValueError("Wrong selected source stream")
    particles = {p["particle"] for p in stream["particles"]}
    if target["particle"] not in particles:
        raise ValueError("Selected stream lacks the declared particle")
    for variant in stream["variants"]:
        if not 0 < variant["lifetime_seconds"] <= 10 or len(variant["samples"]) != 64:
            raise ValueError("Invalid source lifetime/sample count")
        previous = -1
        for sample in variant["samples"]:
            if not math.isfinite(sample["age_seconds"]) or sample["age_seconds"] <= previous:
                raise ValueError("Invalid source sample clock")
            previous = sample["age_seconds"]
            registers = {str(reg): i for i, reg in enumerate(sample["bank1_registers"])}
            for register, live_lanes in lanes.items():
                i = registers[register]
                for lane in live_lanes:
                    if sample["valid_lanes"][i][lane] != 1 or not math.isfinite(sample["render_vectors"][i][lane]):
                        raise ValueError("Shader-consumed CPU register lane is unwritten")
    return stream


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, default=EV / "solar_skill_color_bindings_run1")
    args = parser.parse_args()
    out = args.out.resolve()
    if out == _project_path(ROOT / "src") or _project_path(ROOT / "src") in out.parents or os.path.exists(longpath(out)):
        raise ValueError("Fresh staging output outside production required")
    pins = PinnedSources()
    paths = dict(coverage=EV / "solar_element_coverage_run1/coverage.json",
        inventory=EV / "solar_element_sources_run1/item_owned_inventory.json",
        direct=EV / "solar_element_sources_run1/direct_particle_inputs.json",
        scene_index=EV / "solar_mc_scene_adapters_run4/index.json",
        event_evidence=EV / "solar_scene_event_bindings_run1/source_to_MC_event_bindings.json")
    for path in list(paths.values()) + [PROFILE]:
        pins.pin(path)
    coverage, inventory, direct, scenes = [read(paths[k]) for k in ("coverage", "inventory", "direct", "scene_index")]
    profile_before = raw(PROFILE)
    profile = json.loads(profile_before)
    if profile["source_version"] != VERSION or len(scenes) != 31 or len(inventory["items"]) != 41:
        raise ValueError("Current bounded inventory differs")
    pins.check(inventory["source_lock"])
    skill_rows, material_rows = audit_tables(coverage, inventory, scenes, profile)
    ownership = owned_routes(inventory, direct, pins)
    save(out / "skill_gap_table.json", dict(schema=1, source_version=VERSION, unique_skills=41, rows=skill_rows,
        current_runtime_profile=reference(PROFILE), previous_coverage_is_historical_not_live_count=True,
        noncovered_mesh_or_shader_paths_not_exhaustively_scanned=True))
    save(out / "material_reuse_table.json", dict(schema=1, source_version=VERSION, materials=material_rows,
        installed_materials=sum(m["currently_installed"] for m in material_rows), remaining_materials=sum(not m["currently_installed"] for m in material_rows)))
    save(out / "source_ownership.json", ownership)
    checks = []
    for target in {t["material"]: t for t in TARGETS}.values():
        scene_row = next(s for s in scenes if s["material"] == target["material"])
        scene_path, _ = pins.check(scene_row["profile"])
        scene = read(scene_path)
        pins.nested(scene)
        adapter = read(scene["source_adapter"]["path"])
        publication = read(scene["source_publication_profile"]["path"])
        if scene["output_domain"] != "native RGB with zero alpha; ONE/INV_SRC_ALPHA produces source additive RGB" or not scene["syntax_linked"] or scene["source_native_arithmetic_changed"]:
            raise ValueError("Selected material is not a closed original color layer")
        if set(adapter["MC_adapter_inputs"]) != {"26:0:vec4", "27:77:float"}:
            raise ValueError("Additional Fog/Rigid/etc provider not admitted by this batch")
        native_blend = scene["native_render_states"]
        desc = native_blend["blend"]["BlendDesc"][0]
        if not native_blend["blend_enabled"] or [desc[k] for k in ("SourceBlend", "DestinationBlend", "BlendOperation", "SourceAlphaBlend", "DestinationAlphaBlend", "AlphaBlendOperation", "RenderTargetWriteMask")] != [2, 6, 1, 2, 6, 1, 15]:
            raise ValueError("Selected original blend differs")
        pixel = raw(scene["files"]["Pixel"]["path"]).decode()
        if "o0.w = 0;" not in pixel or "layout(location=1)" in pixel:
            raise ValueError("Selected pixel output is not the admitted alpha0 single color target")
        lanes = {str(slot["register"]): slot.get("GPU_consumed_lanes", slot["source_read_lanes"])
            for slot in publication["bank1_interface"]["slots"] if slot.get("GPU_consumed_lanes", slot["source_read_lanes"])}
        closed = [c for c in scene["closed_cpu_programs"] if c["program"] == target["program"] and target["particle"] in c["particles"]]
        if len(closed) != 1:
            raise ValueError("Selected CPU/material/particle pairing is not exact")
        _, stream_data = pins.check(closed[0]["stream"])
        stream = check_stream(stream_data, target, lanes)
        pins.nested(stream)
        old_programs = [p for p in profile["programs"] if p["tag"] == target["program"]]
        if old_programs and old_programs[0]["sha256"] != sha(stream_data):
            raise ValueError("Existing CPU tag has different source bytes")
        textures = []
        for pair in scene["native_source_texture_pairs"]:
            texture = pair["texture"]
            if len(texture["mips"]) != texture["native_mip_count"]:
                raise ValueError("Incomplete original mips")
            for mip in texture["mips"]:
                _, data = pins.check(mip["source"])
                if data[:8] != b"\x89PNG\r\n\x1a\n" or struct.unpack_from(">II", data, 16) != (mip["width"], mip["height"]) or sha(data) != mip["sha256"]:
                    raise ValueError("Native mip bytes/dimensions differ")
            textures.append(dict(texture=texture["tag"], native_full_byte_sha256=texture["native_full_byte_sha256"],
                mips=texture["native_mip_count"], srgb=texture["srgb"], native_sampler=pair["native_sampler"]))
        checks.append(dict(material=target["material"], particle=target["particle"], program=target["program"], scene_profile=reference(scene_path),
            closed_stream=closed[0]["stream"], reused_existing_CPU=bool(old_programs), source_lifetimes=[v["lifetime_seconds"] for v in stream["variants"]],
            original_single_target_color_alpha_zero=True, source_original_blend=native_blend, source_bank1_read_lanes=lanes,
            textures=textures, MC_scene_providers=scene["MC_adapters"], disabled_optional_visibility=scene["disabled_optional_visibility"],
            source_shader_arithmetic_changed=False, original_mips_preserved=True, syntax_link_reused=True, new_GPU_check_run=False))
    roaming_path = _project_path(ROOT / "src/main/resources/data/destiny2mod/guardian_native_roaming_supers.json")
    roaming = read(roaming_path)
    pins.pin(roaming_path)
    def profiles(value):
        if isinstance(value, dict):
            if "inventory_hash" in value and "behaviour" in value:
                yield value
            for child in value.values():
                yield from profiles(child)
        elif isinstance(value, list):
            for child in value:
                yield from profiles(child)
    server_profiles = list(profiles(roaming))
    for target in TARGETS:
        if len([p for p in server_profiles if p["inventory_hash"] == target["inventory_hash"] and p["behaviour"] == target["behaviour"]]) != 1:
            raise ValueError("Selected actual server profile differs")
    lifecycle = line_evidence(_project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/ability/NativeRoamingSupers.java"), [
        ("actual charge spend", "owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.spend("),
        ("paid selected reservation checked", "if(reserved==null||p==null||reserved.profile()!=p"),
        ("one successful release", "PENDING.remove(owner);LAST_RELEASE.put(owner,castIdentity);"),
        ("existing actual successful super_start", 'fx(c,c.field()?"field_start":"super_start",origin,owner.getLookAngle()')])
    pins.check(lifecycle["source"])
    event_map = dict(schema=1, source_version=VERSION, element="solar", bindings=[dict(inventory_hash=t["inventory_hash"],
        particle=t["particle"], program=t["program"], material=t["material"], event="super_start", mc_birth_count=1, mc_delay_seconds=0.0,
        original_phase_verified=False, native_emitter_schedule_verified=False, native_attachment_verified=False, visual_acceptance=False,
        reason="This exact item owns the source particle; one explicit MC birth at existing paid server super_start. Source work phase/view/scheduling remains unknown.") for t in TARGETS],
        MC_adaptations=dict(event="Existing paid server super_start for four selected hashes only", birth_count=1, delay_seconds=0,
            geometry_scale="unchanged source CPU/VS geometry; no visibility scaling", scene="existing actual scene depth/exposure/source-frame adapters",
            original_phase_verified=False, native_emitter_schedule_verified=False, native_attachment_verified=False, visual_acceptance=False))
    save(out / "MC_bindings.json", event_map)
    save(out / "selected_source_contracts.json", dict(schema=1, source_version=VERSION, materials=checks, paid_event_evidence=lifecycle,
        no_new_events=True, main_modified=False, native_phase_verified=False, visual_acceptance=False))
    publisher = _project_path(ROOT / "tools/destiny_skill_assets/latest/publish_solar_cpu_layers.py")
    pins.pin(publisher)
    result = subprocess.run([sys.executable, "-X", "utf8", "-B", str(publisher), "--bindings", str(out / "MC_bindings.json"),
        "--scene-adapters", str(EV / "solar_mc_scene_adapters_run4"), "--merge-existing", str(PROFILE),
        "--out", str(out / "publication_run1")], cwd=ROOT, capture_output=True, text=True, encoding="utf-8")
    write(out / "publication.log", (result.stdout + result.stderr).encode("utf-8"))
    if result.returncode:
        raise ValueError("Staging publisher rejected; inspect publication.log")
    publication_receipt = read(out / "publication_run1/receipt.json")
    if raw(PROFILE) != profile_before:
        raise ValueError("Main profile changed during staging; this candidate requires refresh")
    staged_profile = read(out / "publication_run1/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json")
    for key in ("materials", "programs", "bindings"):
        if staged_profile[key][:len(profile[key])] != profile[key]:
            raise ValueError("Publisher changed existing profile objects")
    pins.pin(__file__)
    pins.pin(_project_path(ROOT / "tools/weapon_pipeline/source_fire_effects.py"))
    receipt = dict(schema=1, source_version=VERSION, tool=reference(__file__), sources=list(pins.files.values()),
        publication_receipt=reference(out / "publication_run1/receipt.json"), original_source_materials=3, selected_hashes=[t["inventory_hash"] for t in TARGETS],
        selected_pair_programs=3, new_unique_programs=len(staged_profile["programs"])-len(profile["programs"]), reused_unique_programs=1,
        existing_counts={k:len(profile[k]) for k in ("materials", "programs", "bindings")},
        staged_counts={k:len(staged_profile[k]) for k in ("materials", "programs", "bindings")},
        current_profile_baseline=reference(PROFILE), unique_skill_rows=len(skill_rows), source_color_material_rows=len(material_rows),
        configured_selected_paths=len(ownership["configured_paths"]), installed=False, main_modified=False, Gradle_run=False, MC_run=False,
        new_GPU_check_run=False, native_phase_verified=False, visual_acceptance=False)
    save(out / "receipt.json", receipt)
    lines = ["# Solar next color batch: four hashes, staged only", "",
        "Version `" + VERSION + "`. Current production profile is authoritative; the older 57-row coverage document is only a source/context input. No re-extraction, broad scan, Java/resource installation, build or Minecraft run occurred.", "",
        "| Skill | Hash | Source particle | CPU | Material | MC event |", "|---|---:|---|---|---|---|"]
    for t in TARGETS:
        name = next(r["name_zh"] for r in skill_rows if r["inventory_hash"] == t["inventory_hash"])
        lines.append(f"| {name} | {t['inventory_hash']} | {t['particle']} | {t['program']} | {t['material']} | paid super_start, one MC birth |")
    lines += ["", "These three source materials are actual single-target RGB/alpha-zero outputs, with original ONE/INV_SRC_ALPHA/ADD. They are not signed RG or MRT distortion. Original source gamma/UV/size/VS equations, native texture mips, closed CPU clocks and actual scene depth are retained by the already-linked scene adapters. Existing explicit MC visibility/exposure/scene/frame providers remain documented; no Fog/Rigid or authored texture/emitter is added.", "",
        "Daybreak particle 80C34809 uses CPU 80C34808, already present for Well with the same pinned stream bytes. Thus this batch has three particle/CPU pairs but adds two unique program objects: current 15/15/14 becomes staged 18/17/18, not a duplicated CPU tag. `publication_run1` is an uninstalled merged resource bundle.", "",
        "`source_ownership.json` contains each exact item/property/wrapper/direct typed sequence/work/parent/raw SHA route. `selected_source_contracts.json` pins the source blend, source output, actual stream-consumed lanes, full mip sets, provider policy and existing paid server event code. Phase/view/attachment/count/rate/native dispatch and visual matching remain false. One MC birth at successful cast release is an explicit adaptation, not a recovered native scheduling claim.", "",
        "The other Hunter knives and Titan charged melees have no exact item-owned match in this retained 31-color subset, so this batch does not borrow a shared grenade layer. The eight grenades share candidates; they are not each assigned all 11 particles. Blade Barrage has eligible color candidates but is outside this four-hash batch; its one-shot release/impact event must be selected explicitly when staged next.", "",
        "## Skill gap table", "", "| Skill / hash | Class/category | Current admitted original layers | Retained closed color candidates | This batch |", "|---|---|---|---|---|"]
    for r in skill_rows:
        current = ", ".join(sorted({b["material"] for b in r["current_profile_bindings"]}))
        if r["other_current_native_layers"]:
            current += (", " if current else "") + "80C34244 (separate projectile renderer)"
        lines.append(f"| {r['name_zh']} / {r['inventory_hash']} | {','.join(r['classes'])}/{','.join(r['categories'])} | {current or 'none'} | {', '.join(r['candidate_materials']) or 'none in this subset'} | {'selected' if r['selected_this_batch'] else ''} |")
    lines += ["", "## Retained 31-material reuse table", "", "| Material | Installed | Configured skills without current layer | Closed program candidates |", "|---|---|---|---|"]
    for m in material_rows:
        lines.append(f"| {m['material']} | {m['currently_installed']} | {', '.join(map(str,m['skills_without_any_current_layer'])) or '-'} | {', '.join(m['programs'])} |")
    lines += ["", "For a fresh preparation, rerun `python -X utf8 -B tools/destiny_skill_assets/latest/stage_solar_missing_skill_color_bindings.py --out <fresh-directory>`. Root can review this frozen resource bundle, then use the existing publisher's explicit installation/backup mode against the unchanged baseline; this tool has no install flag."]
    write(out / "README.md", ("\n".join(lines)+"\n").encode("utf-8"))
    print(json.dumps(dict(stage=str(out), receipt_sha256=sha(raw(out / "receipt.json")), publication_resources=len(publication_receipt["resources"]),
        staged_counts=receipt["staged_counts"], installed=False, main_modified=False)))


if __name__ == "__main__":
    main()
