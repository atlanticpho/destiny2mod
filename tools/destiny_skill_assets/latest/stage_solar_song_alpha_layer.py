"""Stage one owned Song of Flame source color/alpha layer, without installation.

The original PS alpha and ONE/INV_SRC_ALPHA source blend are retained. This is
not signed offset data and is not admitted as an alpha-zero additive layer.
Only existing, pinned 245048 declarations, wrappers, native mips and the closed
CPU stream are read. A proposed MC event is kept outside the unbound bundle.
"""
from __future__ import annotations

import argparse
import json
import math
import os
from pathlib import Path
import struct

from publish_solar_mrt_layers import (ROOT, EV, VERSION, PinnedSources, longpath,
    raw, read, reference, save, sha, write, same_node, sequence_nodes)

MATERIAL = "80C3470E"
PARTICLE = "80C3470F"
PROGRAM = "80C3470D"
ITEM = 2274196884
WRAPPER = "80A5B127"
SEQUENCE = "80C3473A"
ARRAYS = {"P_cb8": 8, "P_cb2": 1, "P_cb12": 13, "P_cb13": 2,
    "P_cb0": 98, "V_cb1": 4, "V_cb12": 8, "V_cb0": 118, "V_inputs": 6}
LANES = {"0": [0, 1, 2, 3], "1": [0, 1, 2, 3], "2": [0, 1, 2, 3],
    "3": [0, 1, 2], "4": [0, 1, 2, 3], "5": [0, 1]}
TEXTURES = {
    "80D8A42A": (512, 10, True, "113571fe3a69c96a5f5629d19cf3aca83f095a732203a1c729acb62835c73a30"),
    "80D8A2EE": (512, 10, False, "8d6d0748ad047cb72a24eb86b52f15ae671934312b80cec9b2509fd0420633f9"),
    "80D8A360": (256, 9, False, "af0bfe5621812a206b9c39b4f995decad310907ba250b22c6cb34c29f3a52ce4")}


def owned_path(pins):
    inventory_path = EV / "solar_element_sources_run1/item_owned_inventory.json"
    direct_path = EV / "solar_element_sources_run1/direct_particle_inputs.json"
    labels_path = EV / "solar_scene_event_bindings_run1/dictionary_labels.json"
    inventory, direct, labels = read(inventory_path), read(direct_path), read(labels_path)["matches"]
    for path in (inventory_path, direct_path, labels_path):
        pins.pin(path)
    if inventory["source_version"] != VERSION or direct["source_version"] != VERSION:
        raise ValueError("Wrong locked source version")
    pins.check(inventory["source_lock"])
    declarations = [d for d in direct["particles"] if d["particle"] == PARTICLE]
    if len(declarations) != 1:
        raise ValueError("Direct particle declaration is not unique")
    declaration = declarations[0]
    _, particle_bytes = pins.check(declaration["source"])
    if declaration["metadata"]["schema"] != "80806920" or len(particle_bytes) != 72:
        raise ValueError("Wrong direct particle body")
    if declaration["program"] != PROGRAM or declaration["raster_material"] != MATERIAL:
        raise ValueError("Direct program/material edge differs")
    if struct.unpack_from("<I", particle_bytes, 0)[0] != int(PROGRAM, 16) or struct.unpack_from("<I", particle_bytes, 24)[0] != int(MATERIAL, 16):
        raise ValueError("Raw direct particle slots differ")
    rows = {}
    for item in inventory["items"]:
        for prop in item["properties"]:
            for component in prop["components"]:
                wanted = [n for n in component.get("nodes", []) if PARTICLE in n.get("particles", [])]
                if not wanted:
                    continue
                _, item_bytes = pins.check(item["source_item"])
                selector = prop["selector_property"]
                at = selector["source_offset"]
                if item_bytes[at:at+40].hex() != selector["raw40_hex"]:
                    raise ValueError("Item selector bytes changed")
                _, wrapper_bytes = pins.check(prop["wrapper_source"])
                at = component["offset"]
                if wrapper_bytes[at:at+12].hex() != component["raw12"] or struct.unpack_from("<I", wrapper_bytes, at)[0] != int(component["tag"], 16):
                    raise ValueError("Wrapper direct typed owner changed")
                _, seq_bytes = pins.check(component["source"])
                if component["body_schema"] != "80808179":
                    raise ValueError("Wrong sequence schema")
                decoded = {(n["group"], n["index"]): n for n in sequence_nodes(seq_bytes)}
                for node in component["nodes"]:
                    same_node(node, decoded[(node["group"], node["index"])])
                    if struct.unpack_from("<f", seq_bytes, node["offset"]+24)[0] != node["configured_duration"]:
                        raise ValueError("Sequence duration differs")
                groups = {n["index"]: n for n in component["nodes"] if n["group"] == "group"}
                for node in wanted:
                    parents, seen, parent = [], set(), node["parent"]
                    while parent >= 0:
                        if parent in seen or parent not in groups:
                            raise ValueError("Invalid bounded parent ancestry")
                        seen.add(parent)
                        ancestor = groups[parent]
                        parents.append(dict(**ancestor, dictionary_labels=labels.get(ancestor["name_hash"], [])))
                        parent = ancestor["parent"]
                    key = (item["inventory_hash"], prop["wrapper"], component["tag"], node["offset"])
                    if key not in rows:
                        rows[key] = dict(inventory_hash=item["inventory_hash"], item_tag=item["item_tag"],
                            catalog_contexts=item["catalog_contexts"], source_item=item["source_item"],
                            wrapper=prop["wrapper"], wrapper_source=prop["wrapper_source"],
                            wrapper_owner_offset=component["offset"], wrapper_owner_raw12_hex=component["raw12"],
                            sequence=component["tag"], sequence_source=component["source"],
                            sequence_metadata=component["metadata"], body_schema=component["body_schema"],
                            work=dict(**node, dictionary_labels=labels.get(node["name_hash"], []),
                                raw36_hex=seq_bytes[node["offset"]:node["offset"]+36].hex()),
                            parents_nearest_first=parents, selector_properties=[])
                    rows[key]["selector_properties"].append(selector)
    if len(rows) != 1:
        raise ValueError("Song particle is no longer unique in the item-owned inventory")
    row = next(iter(rows.values()))
    if (row["inventory_hash"], row["wrapper"], row["sequence"], row["work"]["index"], row["work"]["offset"],
        row["work"]["parent"], row["work"]["start"], row["work"]["configured_duration"]) != (ITEM, WRAPPER, SEQUENCE, 1, 11624, 3, 0.0, 1.0):
        raise ValueError("Exact owned source route differs")
    return dict(schema=1, source_version=VERSION, source_inventory=pins.pin(inventory_path),
        direct_particle_inventory=pins.pin(direct_path), configured_reference_confirmed=True,
        unique_item_owned_reference_count=len(rows), route=row, particle=declaration,
        native_live_dispatch_verified=False, native_phase_verified=False,
        native_emitter_schedule_verified=False, source_view_gate_verified=False,
        source_host_attachment_verified=False)


def validate_stream(data):
    stream = json.loads(data)
    particles = {p["particle"] if isinstance(p, dict) else p for p in stream["particles"]}
    if stream["schema"] != 1 or stream["source_version"] != VERSION or stream["program"] != PROGRAM or PARTICLE not in particles or stream["source_geometry_mode"] != 0:
        raise ValueError("Wrong source CPU stream")
    if len(stream["variants"]) != 8:
        raise ValueError("Wrong source seed variant count")
    for variant in stream["variants"]:
        if variant["lifetime_seconds"] != 1.0 or len(variant["samples"]) != 64:
            raise ValueError("Wrong source clock/lifetime")
        previous = -1.0
        for sample in variant["samples"]:
            age = sample["age_seconds"]
            if not math.isfinite(age) or age <= previous:
                raise ValueError("Invalid source sample clock")
            previous = age
            positions = {str(register): i for i, register in enumerate(sample["bank1_registers"])}
            for register, lanes in LANES.items():
                i = positions[register]
                for lane in lanes:
                    if sample["valid_lanes"][i][lane] != 1 or not math.isfinite(sample["render_vectors"][i][lane]):
                        raise ValueError("Shader-consumed CPU lane is uninitialized")
    return stream


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, default=EV / "solar_song_alpha_stage_run1")
    args = parser.parse_args()
    out = args.out.resolve()
    if ROOT / "src" == out or ROOT / "src" in out.parents or os.path.exists(longpath(out)):
        raise ValueError("Choose a fresh staging directory outside production")
    pins, resources = PinnedSources(), {}
    adapter_path = EV / "solar_mc_adapters_prop_run3/materials" / MATERIAL / "adapter_profile.json"
    adapter = read(adapter_path)
    pins.pin(adapter_path)
    pins.nested(adapter)
    publication_path, _ = pins.check(adapter["source_publication_profile"])
    publication = read(publication_path)
    pins.nested(publication)
    if adapter["material"] != MATERIAL or publication["material"] != MATERIAL or adapter["registerArrays"] != ARRAYS or publication["registerArrays"] != ARRAYS:
        raise ValueError("Source uniform ABI changed")
    if not publication["single_target"] or not publication["syntax_linked"] or adapter["output_domain"]["MRT_targets"] != [0] or adapter["output_domain"]["candidate_signed_RG_encoding"]:
        raise ValueError("Unexpected source render domain/link status")
    if adapter["stages"]["Pixel"]["source_static_rows"][97] != [0.5, 0.0, 0.0, 0.0] or adapter["stages"]["Pixel"]["live_tfx_outputs"]:
        raise ValueError("Original alpha constant/TFX differs")
    if set(adapter["MC_adapter_inputs"]) != {"26:0:vec4", "27:77:float"} or any(v["value"] != 1.0 for v in adapter["MC_adapter_inputs"].values()):
        raise ValueError("Unexpected MC external provider")
    if adapter["stages"]["Pixel"]["required_inputs"] or adapter["stages"]["Vertex"]["required_inputs"] != {"26:0:vec4": [1], "27:77:float": [0]}:
        raise ValueError("Additional source external inputs require an explicit adapter")
    state = publication["render_states"]
    desc = state["blend"]["BlendDesc"][0]
    if not state["blend_enabled"] or state["blend_index"] != 8 or [desc[k] for k in ("SourceBlend", "DestinationBlend", "BlendOperation", "SourceAlphaBlend", "DestinationAlphaBlend", "AlphaBlendOperation", "RenderTargetWriteMask")] != [2, 6, 1, 2, 6, 1, 15]:
        raise ValueError("Different original color/alpha blend")
    original_path, _ = pins.check(publication["bank1_interface"]["material_manifest"])
    original = read(original_path)
    pins.nested(original["stages"])
    source_ps_sha = original["stages"]["Pixel"]["original_dxbc"]["sha256"]
    ps = raw(publication["stages"]["Pixel"]["file"]["path"]).decode("utf-8")
    for statement in ("o0.xyz = r1.xyz * r0.xxx;", "r0.y = sourceSat(P_cb0[97].x);", "o0.w = r0.x * r0.y;"):
        if statement not in ps:
            raise ValueError("Original color/alpha formula changed")
    if "layout(location=1)" in ps or "P_t20" in ps or "P_t21" in ps:
        raise ValueError("Unexpected output or unbound visibility texture")
    if publication["stages"]["Pixel"]["texture_loads"] != [{"source_texture": "t10", "uniform": "P_t10_load", "input": "r2.xyz", "interpretation": "integer texel x/y and native mip z"}]:
        raise ValueError("Source depth load contract changed")
    slots = {str(s["register"]): s["source_read_lanes"] for s in publication["bank1_interface"]["slots"]}
    if slots != LANES:
        raise ValueError("Source bank1 lane ABI changed")
    owned = owned_path(pins)
    stage = out / "resources"

    def copy(ref, relative):
        _, data = pins.check(ref)
        if relative in resources:
            raise ValueError("Duplicate staged destination " + relative)
        write(stage / relative, data)
        if raw(stage / relative) != data:
            raise ValueError("Staged byte copy differs")
        resources[relative] = dict(path=relative, bytes=len(data), sha256=sha(data), source=ref, byte_exact=True)

    wrapper_dir = publication_path.parent
    wrapper_json = pins.pin(wrapper_dir / "native_solar_80c3470e.json")
    shader = read(wrapper_json["path"])
    expected_samplers = ["P_t0_s1_s", "P_t1_s1_s", "P_t2_s1_s", "P_t10_load"]
    if shader["samplers"] != [{"name": name} for name in expected_samplers]:
        raise ValueError("ShaderInstance source sampler order changed")
    for ref in [publication["stages"][s]["file"] for s in ("Vertex", "Pixel")] + [wrapper_json]:
        copy(ref, "assets/destiny2mod/shaders/core/" + Path(ref["path"]).name)
    textures, mip_count = [], 0
    pairs = publication["stages"]["Pixel"]["native_samplers_and_textures"]
    if len(pairs) != 3 or publication["stages"]["Vertex"]["native_samplers_and_textures"]:
        raise ValueError("Unexpected source texture set")
    for index, pair in enumerate(pairs):
        texture, sampler = pair["texture"], pair["native_sampler"]
        size, count, srgb, full_sha = TEXTURES[texture["tag"]]
        if pair["uniform"] != expected_samplers[index] or pair["dimension"] != "Texture2D" or texture["native_full_byte_sha256"] != full_sha or texture["srgb"] != srgb or texture["native_mip_count"] != count or len(texture["mips"]) != count:
            raise ValueError("Original texture/mip contract changed")
        if sampler["tag"] != "80C3A804" or [sampler[k] for k in ("filter", "address_u", "address_v", "address_w", "max_anisotropy", "mip_bias", "min_lod")] != [21, 1, 1, 1, 1, -0.5, 0.0]:
            raise ValueError("Native sampler differs")
        mips = []
        for level, mip in enumerate(texture["mips"]):
            _, data = pins.check(mip["source"])
            dimension = max(1, size >> level)
            if data[:8] != b"\x89PNG\r\n\x1a\n" or struct.unpack_from(">II", data, 16) != (dimension, dimension) or mip["mip"] != level or mip["sha256"] != sha(data):
                raise ValueError("Original mip image differs")
            name = "native_skills/vfx/solar_cpu/" + texture["tag"].lower() + "_" + full_sha[:12] + "_m" + str(level)
            copy(mip["source"], "assets/destiny2mod/textures/" + name + ".png")
            mips.append(dict(texture="destiny2mod:" + name, width=dimension, height=dimension, source_png_sha256=sha(data)))
        textures.append(dict(uniform=pair["uniform"], filter=21, anisotropy=1, source=dict(texture=mips[0]["texture"],
            mips=mips, srgb=srgb, wrap=[True, True], lod=[-0.5, 0.0, count-1, 1])))
        mip_count += count
    closed = publication["closed_cpu_programs"]
    if len(closed) != 1 or closed[0]["program"] != PROGRAM or closed[0]["particles"] != [PARTICLE]:
        raise ValueError("Wrong exact closed CPU/material pair")
    _, stream_bytes = pins.check(closed[0]["stream"])
    stream = validate_stream(stream_bytes)
    pins.nested(stream)
    stream_name = "native_skills/vfx/solar_cpu/" + PROGRAM.lower() + "_stream.json"
    copy(closed[0]["stream"], "assets/destiny2mod/" + stream_name)
    adapter_name = "native_skills/vfx/solar_song_alpha/" + MATERIAL.lower() + "_adapter_profile.json"
    copy(reference(adapter_path), "assets/destiny2mod/" + adapter_name)
    material = dict(tag=MATERIAL, shader=publication["shader"], output="source_color_native_alpha", register_arrays=ARRAYS,
        adapter_profile=adapter, adapter_profile_resource="destiny2mod:" + adapter_name, textures=textures,
        requires_scene_depth=True, sampler_count=4, bank1_read_lanes=LANES,
        original_pixel_dxbc_sha256=source_ps_sha, original_render_states=state,
        source_publication_profile=adapter["source_publication_profile"], native_dispatch_verified=False,
        original_phase_verified=False, visual_acceptance=False)
    program = dict(tag=PROGRAM, resource="destiny2mod:" + stream_name, sha256=sha(stream_bytes))
    bundle = dict(schema=1, source_version=VERSION, element="solar", materials=[material], programs=[program], bindings=[],
        production_admitted=False, native_dispatch_verified=False, full_native_element=False,
        mc_adaptations=dict(visibility="two explicit MC visibility inputs = 1; source gates retained",
            scene_depth="actual copied MC scene depth and matching projection-derived inverse depth constants",
            scene_color_multiplier="MC P_cb8[7].rgb = 1", exposure="MC P_cb13[1].x/w = 1",
            source_frame="existing local-to-camera-relative MC host frame; not a recovered source attachment",
            source_phase="unbound", emitter_birth_count="unbound"))
    bundle_relative = "assets/destiny2mod/native_skills/vfx/solar_song_alpha_stage.json"
    save(stage / bundle_relative, bundle)
    bundle_bytes = raw(stage / bundle_relative)
    resources[bundle_relative] = dict(path=bundle_relative, bytes=len(bundle_bytes), sha256=sha(bundle_bytes), generated="unbound candidate bundle")
    candidate = dict(schema=1, source_version=VERSION, production_admitted=False, bindings=[],
        candidates=[dict(inventory_hash=ITEM, event="super_start", particle=PARTICLE, program=PROGRAM, material=MATERIAL,
            mc_delay_seconds=0.0, mc_birth_count=1, source_lifetime_seconds=1.0, mc_only_event_mapping=True,
            source_reference=owned["route"], native_phase_verified=False, native_emitter_verified=False,
            reason="Unique Song of Flame item-owned configuration plus existing successful paid MC super_start; native work start 0 does not establish native event semantics")],
        required_runtime_change="Explicit admission of source_color_native_alpha and original ONE/INV_SRC_ALPHA/ADD; never force original alpha to zero or route as signed distortion")
    inputs = dict(schema=1, source_version=VERSION, material=MATERIAL, output="source_color_native_alpha",
        targets=[0], original_pixel_dxbc_sha256=source_ps_sha,
        native_outputs=["o0.rgb = r1.rgb * r0.x", "o0.a = r0.x * saturate(P_cb0[97].x)"],
        source_static_alpha=dict(uniform="P_cb0", row=97, value=[0.5, 0, 0, 0], Pixel_TFX_writes=[]),
        native_blend=dict(RGB="ONE / INV_SRC_ALPHA / ADD", alpha="ONE / INV_SRC_ALPHA / ADD", write_mask=15),
        MC_TFX_providers=adapter["MC_adapter_inputs"], source_bank1_read_lanes=LANES,
        external_arrays=adapter["external_uniform_arrays"], real_depth=dict(sampler="P_t10_load", source_slot="t10",
            inverse_depth_formula="1 / (depthSample * P_cb2[0].y + P_cb2[0].x)",
            screen_address_formula="int(P_cb12[12].xy * P_cb12[12].zw * gl_FragCoord.xy)"),
        MC_source_frame="V_cb1 local to camera-relative world; V_cb12[0..3] = projection * view; V_cb12[7].xyz = eye0",
        MC_scene_defaults={"P_cb8[7].rgb": [1, 1, 1], "P_cb13[1].x": 1, "P_cb13[1].w": 1},
        no_Rigid_or_Fog_provider=True, shader_arithmetic_modified=False, original_native_attachment_verified=False)
    save(out / "source_ownership.json", owned)
    save(out / "candidate_bindings.json", candidate)
    save(out / "runtime_inputs.json", inputs)
    save(out / "merge_materials.json", [material])
    save(out / "merge_programs.json", [program])
    # These four bounded raw files make the configured item->wrapper->sequence
    # and particle edges independently inspectable without re-extraction.
    evidence_raw = []
    for ref in (owned["route"]["source_item"], owned["route"]["wrapper_source"], owned["route"]["sequence_source"], owned["particle"]["source"]):
        _, data = pins.check(ref)
        relative = "source_raw/" + Path(ref["path"]).name
        write(out / relative, data)
        evidence_raw.append(dict(path=relative, source=ref, sha256=sha(data), bytes=len(data), byte_exact=True))
    for relative, record in resources.items():
        if sha(raw(stage / relative)) != record["sha256"]:
            raise ValueError("Final resource SHA differs")
    pins.pin(__file__)
    pins.pin(Path(__file__).parent / "publish_solar_mrt_layers.py")
    pins.pin(ROOT / "tools/weapon_pipeline/source_fire_effects.py")
    if mip_count != 29 or len(resources) != 35:
        raise ValueError("Unexpected staged resource count")
    receipt = dict(schema=1, source_version=VERSION, tool=reference(__file__), materials=1, programs=1,
        native_mips=mip_count, resources=len(resources), resource_files=list(resources.values()), source_files=list(pins.files.values()),
        source_raw_copies=evidence_raw, configured_ownership_paths=1, unique_owning_items=[ITEM],
        source_pixel_dxbc_sha256=source_ps_sha, output="source_color_native_alpha", source_alpha_preserved=True,
        old_syntax_link_evidence=publication["link_reused_from"], old_syntax_linked=publication["syntax_linked"],
        installed=False, production_modified=False, runtime_bindings=0, candidate_bindings=1, generated_textures=0,
        shader_arithmetic_modified=False, wrappers_byte_exact=True, CPU_streams_resampled=False,
        new_GPU_check_run=False, Gradle_run=False, MC_run=False, native_dispatch_verified=False,
        original_phase_verified=False, visual_acceptance=False)
    save(out / "receipt.json", receipt)
    write(out / "README.md", ("# Song of Flame: one original color/alpha layer, staged only\n\n"
        + "Source version: `" + VERSION + "`. Exact configured route: `2274196884 -> 80A5B127 -> 80C3473A/work1@11624 -> 80C3470F -> 80C3470D -> 80C3470E`. This particle has one item-owned occurrence in the retained Solar inventory. The wrapper/sequence/particle raw bytes are copied under `source_raw`; original package/version/SHA evidence remains in `source_ownership.json`.\n\n"
        + "The original single target is color with nonzero alpha: `o0.rgb=r1.rgb*r0.x`, `o0.a=r0.x*saturate(cb0[97].x)`. Source cb97.x is 0.5 and Pixel TFX has no writes. Source RGB and alpha both use ONE/INV_SRC_ALPHA/ADD. This layer is neither signed distortion nor alpha-zero color. No gamma, alpha, source distance gate, original VS geometry, or source blend was changed.\n\n"
        + "35 staged resources: byte-exact VS/PS/ShaderInstance wrappers, 29 original native mip PNGs, one original closed CPU stream, one original adapter profile, and one generated unbound bundle. The source CPU stream retains 8 seeds x 64 samples and its one-second lifetime. Shader-consumed bank1 lanes are checked against actual initialized lanes. Existing syntax-link evidence is pinned; no old GPU proof was rerun.\n\n"
        + "`runtime_inputs.json` lists the explicit MC host requirements: actual scene depth plus matching inverse-depth and viewport constants, source frame/VP/eye arrays, MC exposure and scene multiplier 1, and the two explicit visibility inputs 1. There is no additional Rigid/Fog provider. Three original texture/sampler bindings retain original sRGB flags, source sampling, source log/exp gamma operations, and all 29 mips; no mip was generated.\n\n"
        + "`merge_materials.json` and `merge_programs.json` are candidate objects, not an install. Current runtime must explicitly admit `source_color_native_alpha` with the original blend; do not relabel this as an alpha-zero additive layer. The resource bundle has `bindings: []`. `candidate_bindings.json` proposes one MC birth on the existing successful paid Song `super_start`, separately from source ownership. Native phase, view, attachment, emitter count/rate, live dispatch and visual match remain unverified. This is one layer, not the complete Song of Flame or Solar element. Production files, Gradle and Minecraft were not touched.\n\n"
        + "Re-run with `python -X utf8 -B tools/destiny_skill_assets/latest/stage_solar_song_alpha_layer.py --out <fresh-directory>`. Existing output is never overwritten.\n").encode("utf-8"))
    print(json.dumps(dict(stage=str(out), resources=len(resources), native_mips=mip_count,
        receipt_sha256=sha(raw(out / "receipt.json")), installed=False, runtime_bindings=0)))


if __name__ == "__main__":
    main()
