"""Stage four source two-MRT Solar layers; optionally install an explicit MC map.

Copies pinned original wrappers, all nine original normal mips, four closed CPU
streams and TFX adapter profiles. A bounded item/sequence audit and an explicit
MC event proposal stay separate from the mergeable, unbound resource bundle.
--install-from-stage installs pinned resources and the explicitly authorized
Well MC field_start adapter, backing up every previous production resource.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import hashlib
import json
import math
import os
from pathlib import Path
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012")
VERSION = "245048.26.10.05.2202.v500_live.main"
PS_SHA = "8a509411e228d5dd504d20964187772faf9fc81f7ab575dd21652e878cd3a788"
PAIRS = {"80A5B505": ("80A5B510", "80A5B504"),
         "80A5B518": ("80A5B519", "80A5B517"),
         "80A5B6A5": ("80A5B6AA", "80A5B6A2"),
         "80A5B6AC": ("80A5B6AF", "80A5B6AB")}
ARRAYS = {"P_cb12": 8, "P_cb0": 3, "V_cb1": 4, "V_cb12": 8, "V_cb0": 105, "V_inputs": 3}
LANES = {"0": [3], "1": [0, 1, 2, 3], "2": [1]}
sys.path[:0] = [str(_project_path(ROOT / "tools/weapon_pipeline")), str(_project_path(Path(__file__)).parent)]
from source_fire_effects import sequence_nodes


def longpath(path):
    value = str(_project_path(Path(path)).resolve())
    return "\\\\?\\" + value if os.name == "nt" and not value.startswith("\\\\?\\") else value


def raw(path):
    with open(longpath(path), "rb") as handle:
        return handle.read()


def read(path):
    return json.loads(raw(path).decode("utf-8-sig"))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def reference(path):
    data = raw(path)
    return dict(path=str(_project_path(Path(path)).resolve()), bytes=len(data), sha256=sha(data))


def write(path, data):
    os.makedirs(longpath(_project_path(Path(path)).parent), exist_ok=True)
    with open(longpath(path), "xb") as handle:
        handle.write(data)


def save(path, obj):
    write(path, (json.dumps(obj, ensure_ascii=False, indent=2, allow_nan=False) + "\n").encode("utf-8"))


class PinnedSources:
    def __init__(self):
        self.files = {}

    def check(self, ref):
        path = _project_path(Path(ref["path"])).resolve()
        data = raw(path)
        if sha(data) != ref["sha256"] or ("bytes" in ref and len(data) != ref["bytes"]):
            raise ValueError("Changed source: " + str(path))
        self.files[str(path)] = dict(path=str(path), bytes=len(data), sha256=sha(data))
        return path, data

    def pin(self, path):
        ref = reference(path)
        self.check(ref)
        return ref

    def nested(self, value):
        if isinstance(value, dict):
            if {"path", "sha256"} <= value.keys():
                self.check(value)
            for child in value.values():
                self.nested(child)
        elif isinstance(value, list):
            for child in value:
                self.nested(child)


def same_node(recorded, decoded):
    for key in ("group", "index", "offset", "schema", "name_hash", "parent", "start", "particles", "particle_references"):
        if recorded.get(key) != decoded.get(key):
            raise ValueError("Sequence field changed: " + key)


def ownership(pins):
    path = EV / "solar_element_sources_run1/item_owned_inventory.json"
    inventory = read(path)
    if inventory["source_version"] != VERSION:
        raise ValueError("Wrong item source version")
    pins.pin(path)
    pins.check(inventory["source_lock"])
    direct_path = EV / "solar_element_sources_run1/direct_particle_inputs.json"
    direct = read(direct_path)
    if direct["source_version"] != VERSION:
        raise ValueError("Wrong particle source version")
    pins.pin(direct_path)
    labels_path = EV / "solar_scene_event_bindings_run1/dictionary_labels.json"
    dictionary = read(labels_path)
    pins.pin(labels_path)
    labels = dictionary["matches"]
    wanted = {p for p, _ in PAIRS.values()}
    direct_records = {p["particle"]: p for p in direct["particles"] if p["particle"] in wanted}
    if set(direct_records) != wanted:
        raise ValueError("Missing directly typed particle")
    for material, (particle, program) in PAIRS.items():
        declaration = direct_records[particle]
        _, data = pins.check(declaration["source"])
        if declaration["metadata"]["schema"] != "80806920" or len(data) != 72:
            raise ValueError("Wrong particle schema")
        if declaration["program"] != program or declaration["raster_material"] != material:
            raise ValueError("Particle/material/program edge differs")
        if struct.unpack_from("<I", data, 0)[0] != int(program, 16) or struct.unpack_from("<I", data, 24)[0] != int(material, 16):
            raise ValueError("Particle raw direct slots differ")
    rows = {}
    parsed = {}
    for item in inventory["items"]:
        for prop in item["properties"]:
            for component in prop["components"]:
                if not any(wanted.intersection(n.get("particles", [])) for n in component.get("nodes", [])):
                    continue
                _, item_bytes = pins.check(item["source_item"])
                selector = prop["selector_property"]
                offset = selector["source_offset"]
                if item_bytes[offset:offset+40].hex() != selector["raw40_hex"]:
                    raise ValueError("Item selector property bytes changed")
                _, wrapper_bytes = pins.check(prop["wrapper_source"])
                offset = component["offset"]
                if wrapper_bytes[offset:offset+12].hex() != component["raw12"]:
                    raise ValueError("Wrapper direct owner row changed")
                if struct.unpack_from("<I", wrapper_bytes, offset)[0] != int(component["tag"], 16):
                    raise ValueError("Wrapper no longer owns sequence")
                tag = component["tag"]
                if tag not in parsed:
                    _, data = pins.check(component["source"])
                    if component["body_schema"] != "80808179":
                        raise ValueError("Wrong sequence body")
                    actual = sequence_nodes(data)
                    by_key = {(n["group"], n["index"]): n for n in actual}
                    for n in component["nodes"]:
                        same_node(n, by_key[(n["group"], n["index"])])
                        if struct.unpack_from("<f", data, n["offset"]+24)[0] != n["configured_duration"]:
                            raise ValueError("Configured node duration differs")
                    parsed[tag] = data
                data = parsed[tag]
                groups = {n["index"]: n for n in component["nodes"] if n["group"] == "group"}
                for node in component["nodes"]:
                    for particle in wanted.intersection(node.get("particles", [])):
                        ancestry, parent, seen = [], node["parent"], set()
                        while parent >= 0:
                            if parent in seen or parent not in groups:
                                raise ValueError("Invalid bounded group ancestry")
                            seen.add(parent)
                            ancestor = groups[parent]
                            ancestry.append(dict(**ancestor, dictionary_labels=labels.get(ancestor["name_hash"], []),
                                                 raw36_hex=data[ancestor["offset"]:ancestor["offset"]+36].hex()))
                            parent = ancestor["parent"]
                        key = (item["inventory_hash"], prop["wrapper"], tag, node["offset"], particle)
                        if key not in rows:
                            rows[key] = dict(inventory_hash=item["inventory_hash"], item_tag=item["item_tag"],
                                catalog_contexts=item["catalog_contexts"], source_item=item["source_item"],
                                wrapper=prop["wrapper"], wrapper_source=prop["wrapper_source"],
                                wrapper_owner_offset=component["offset"], wrapper_owner_raw12_hex=component["raw12"],
                                sequence=tag, sequence_source=component["source"], sequence_metadata=component["metadata"],
                                body_schema=component["body_schema"], work=dict(**node,
                                    dictionary_labels=labels.get(node["name_hash"], []),
                                    raw36_hex=data[node["offset"]:node["offset"]+36].hex()),
                                particle=particle, parents_nearest_first=ancestry, selector_properties=[],
                                configured_reference_confirmed=True, native_live_dispatch_verified=False,
                                source_phase_verified=False, emitter_birth_count_verified=False,
                                source_view_gate_verified=False, source_host_attachment_verified=False)
                        rows[key]["selector_properties"].append(selector)
    values = sorted(rows.values(), key=lambda r: (r["inventory_hash"], r["sequence"], r["work"]["index"], r["particle"]))
    summaries = []
    for material, (particle, program) in PAIRS.items():
        owned = [r for r in values if r["particle"] == particle]
        summaries.append(dict(particle=particle, program=program, material=material, paths=len(owned),
            inventories=sorted({r["inventory_hash"] for r in owned}), sequences=sorted({r["sequence"] for r in owned}),
            existing_dictionary_ancestor_labels=sorted({v for r in owned for p in r["parents_nearest_first"] for v in p["dictionary_labels"]}),
            native_phase_or_view_confirmed=False))
    return dict(schema=1, source_version=VERSION, inventory=pins.pin(path), direct_particles=pins.pin(direct_path),
                dictionary=pins.pin(labels_path), configured_paths=values, summary=summaries,
                direct_particle_records=list(direct_records.values()),
                source_literal_labels_recovered=False, native_phase_or_view_confirmed=False)


def validate_stream(data, tag, particle):
    stream = json.loads(data)
    particles = {row["particle"] if isinstance(row, dict) else row for row in stream["particles"]}
    if stream["schema"] != 1 or stream["source_version"] != VERSION or stream["program"] != tag or particle not in particles:
        raise ValueError("Wrong closed CPU stream")
    if len(stream["variants"]) != 8:
        raise ValueError("CPU seed set changed")
    for variant in stream["variants"]:
        if len(variant["samples"]) != 64 or not 0 < variant["lifetime_seconds"] <= 10:
            raise ValueError("Invalid source sample count/lifetime")
        previous = -1
        for sample in variant["samples"]:
            if sample["age_seconds"] <= previous:
                raise ValueError("CPU sample clock is not increasing")
            previous = sample["age_seconds"]
            rows = {str(reg): index for index, reg in enumerate(sample["bank1_registers"])}
            for register, lanes in LANES.items():
                index = rows[register]
                for lane in lanes:
                    if sample["valid_lanes"][index][lane] != 1 or not math.isfinite(sample["render_vectors"][index][lane]):
                        raise ValueError("CPU stream lacks a shader-consumed lane")


def install_stage(stage_path, out):
    """Install source bytes, preserving all existing color objects/bindings.

    This is a separate explicit mode, not an implicit side effect of staging.
    No Java, shader arithmetic, particle stream, lifecycle or size is changed.
    """
    stage_path, out = stage_path.resolve(), out.resolve()
    if out == _project_path(ROOT / "src") or _project_path(ROOT / "src") in out.parents or os.path.exists(longpath(out)):
        raise ValueError("Choose a fresh external installation receipt directory")
    receipt = read(stage_path / "receipt.json")
    if receipt["source_version"] != VERSION or receipt["materials"] != 4 or receipt["programs"] != 4 or receipt["resources"] != 30 or receipt["runtime_bindings"] != 0:
        raise ValueError("Wrong source stage")
    pins = PinnedSources()
    pending = []
    for record in receipt["resource_files"]:
        relative = _project_path(Path(record["path"]))
        if relative.is_absolute() or ".." in relative.parts or relative.parts[:2] != ("assets", "destiny2mod"):
            raise ValueError("Resource outside the authorized namespace")
        path = stage_path / "resources" / relative
        data = raw(path)
        if sha(data) != record["sha256"] or len(data) != record["bytes"]:
            raise ValueError("Changed staged resource: " + str(path))
        if "source" in record:
            _, original = pins.check(record["source"])
            if data != original:
                raise ValueError("Original source bytes differ from staging")
        pending.append((relative, data, record))
    materials = read(stage_path / "merge_materials.json")
    programs = read(stage_path / "merge_programs.json")
    staged_bundle = read(stage_path / "resources/assets/destiny2mod/native_skills/vfx/solar_mrt_layers_stage.json")
    if materials != staged_bundle["materials"] or programs != staged_bundle["programs"] or staged_bundle["bindings"]:
        raise ValueError("Merge objects differ from the pinned unbound stage bundle")
    if {r["tag"] for r in materials} != set(PAIRS) or {r["tag"] for r in programs} != {v[1] for v in PAIRS.values()}:
        raise ValueError("Unexpected merge set")
    candidates = read(stage_path / "candidate_bindings.json")["candidates"]
    if len(candidates) != 1:
        raise ValueError("Expected one explicitly selected MC adapter")
    proposal = candidates[0]
    expected = dict(inventory_hash=2274196887, particle="80A5B6AA", program="80A5B6A2", material="80A5B6A5", event="field_start", mc_delay_seconds=0.0, mc_birth_count=1)
    if any(proposal[k] != v for k, v in expected.items()) or proposal["native_phase_verified"] or proposal["native_emitter_verified"]:
        raise ValueError("Changed authorized Well MC event adapter")
    source = proposal["configured_source_path"]
    if source["sequence"] != "80C3BDCA" or source["work"]["index"] != 20 or source["work"]["offset"] != 28840:
        raise ValueError("Well source configuration edge differs")
    binding = dict(**expected, source_sequence=source["sequence"], source_work_index=20,
        source_work_offset=28840, source_parent=source["work"]["parent"],
        source_configured_start_seconds=source["work"]["start"],
        source_configured_duration_seconds=source["work"]["configured_duration"],
        native_phase_verified=False, original_phase_verified=False, visual_acceptance=False,
        native_emitter_verified=False, mc_only_event_mapping=True,
        parameter_origin="MC_field_start_single_birth_adapter",
        source_ownership_evidence=reference(stage_path / "source_ownership.json"))
    profile_relative = _project_path(Path("assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json"))
    profile_path = _project_path(ROOT / "src/main/resources" / profile_relative)
    before = raw(profile_path)
    profile = json.loads(before)
    if profile["schema"] != 1 or profile["source_version"] != VERSION or profile["element"] != "solar":
        raise ValueError("Wrong existing production Solar bundle")
    old_colors = [row for row in profile["materials"] if row["output"] == "source_color_additive"]
    if len(old_colors) != 7:
        raise ValueError("The reviewed seven-color baseline changed; merge needs review")
    old_programs, old_bindings = list(profile["programs"]), list(profile["bindings"])
    for key, additions in (("materials", materials), ("programs", programs)):
        existing = {row["tag"]: row for row in profile[key]}
        for row in additions:
            if row["tag"] in existing:
                if existing[row["tag"]] != row:
                    raise ValueError("Conflicting existing source object: " + row["tag"])
            else:
                profile[key].append(row)
    identity = (binding["inventory_hash"], binding["particle"], binding["event"])
    duplicates = [row for row in profile["bindings"] if (row["inventory_hash"], row["particle"], row["event"]) == identity]
    if duplicates and duplicates != [binding]:
        raise ValueError("Conflicting existing Well adapter")
    if not duplicates:
        profile["bindings"].append(binding)
    profile["mc_mrt_adaptations"] = dict(original_phase_verified=False, visual_acceptance=False,
        native_metadata_consumer_verified=False, metadata_mode="PRESERVE_ONLY",
        source_output="source_distortion_two_mrt", source_pixel_dxbc_sha256=PS_SHA,
        event="Only Well field_start: one MC birth. Three other source programs are installed but unbound.",
        strength="Explicit staged MC host parameter; not a recovered native value",
        stage_receipt=reference(stage_path / "receipt.json"))
    if [r for r in profile["materials"] if r["output"] == "source_color_additive"] != old_colors:
        raise ValueError("Original color objects changed")
    for row in old_programs:
        if row not in profile["programs"]:
            raise ValueError("Original color program changed")
    for row in old_bindings:
        if row not in profile["bindings"]:
            raise ValueError("Original color event binding changed")
    merged = (json.dumps(profile, ensure_ascii=False, indent=2, allow_nan=False) + "\n").encode("utf-8")
    save(out / "before_profile_manifest.json", dict(source=reference(profile_path), source_stage=reference(stage_path / "receipt.json"),
        old_color_materials=len(old_colors), old_programs=len(old_programs), old_bindings=len(old_bindings)))
    installed = []
    for relative, data, original in pending + [(profile_relative, merged, {"generated": "append four source objects and explicit Well MC adapter; preserve seven original colors"})]:
        target = _project_path(ROOT / "src/main/resources" / relative)
        target.resolve().relative_to((_project_path(ROOT / "src/main/resources")).resolve())
        record = dict(path=relative.as_posix(), bytes=len(data), sha256=sha(data))
        if os.path.exists(longpath(target)):
            previous = raw(target)
            write(out / "before" / relative, previous)
            record["before_sha256"] = sha(previous)
            record["changed"] = previous != data
        else:
            record["before_sha256"] = None
            record["changed"] = True
        os.makedirs(longpath(target.parent), exist_ok=True)
        with open(longpath(target), "wb") as handle:
            handle.write(data)
        if raw(target) != data:
            raise ValueError("Installed resource byte mismatch")
        record["source_stage_record"] = original
        installed.append(record)
    save(out / "installation_receipt.json", dict(schema=1, source_version=VERSION, tool=reference(__file__),
        source_stage=reference(stage_path / "receipt.json"), installed=True, files=installed,
        byte_exact_source_resources=30, production_profile_before_sha256=sha(before), production_profile_sha256=sha(merged),
        preserved_color_materials=len(old_colors), preserved_existing_bindings=len(old_bindings),
        published_materials=len(profile["materials"]), published_programs=len(profile["programs"]),
        published_bindings=len(profile["bindings"]), new_mrt_bindings=1,
        original_phase_verified=False, visual_acceptance=False, metadata_semantics_bound=False,
        shaders_modified=False, generated_textures=0, source_lifecycle_modified=False, Java_modified=False,
        Gradle_run=False, MC_run=False))
    print(json.dumps(dict(installed=True, source_resources=30, materials=len(profile["materials"]), bindings=len(profile["bindings"]), receipt=str(out / "installation_receipt.json"))))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--handoff", type=Path, default=EV / "solar_mrt_compositor_stage_run1/runtime_provider_handoff_run1.json")
    parser.add_argument("--out", type=Path, default=EV / "solar_mrt_publish_run1")
    parser.add_argument("--install-from-stage", type=Path, help="Explicit authorized install with backups; only Well MC field_start is added")
    parser.add_argument("--mc-viewport-height-scale", type=float,
                        help="Explicit proposed MC displacement strength; no source-native value is claimed")
    parser.add_argument("--mc-depth-edge-guard-blocks", type=float, default=0.0,
                        help="Independent MC scene-depth guard; zero disables, never reads source metadata")
    args = parser.parse_args()
    if args.install_from_stage is not None:
        install_stage(args.install_from_stage, args.out)
        return
    if args.mc_viewport_height_scale is None or not math.isfinite(args.mc_viewport_height_scale) or not 0 < args.mc_viewport_height_scale <= 1:
        raise ValueError("Choose an explicit finite MC strength in (0,1]")
    if not math.isfinite(args.mc_depth_edge_guard_blocks) or args.mc_depth_edge_guard_blocks < 0:
        raise ValueError("Invalid MC depth edge guard")
    out = args.out.resolve()
    if out == _project_path(ROOT / "src") or _project_path(ROOT / "src") in out.parents:
        raise ValueError("This publisher may not write production")
    if os.path.exists(longpath(out)):
        raise ValueError("Choose a fresh staging output; no evidence is overwritten")
    pins = PinnedSources()
    handoff = read(args.handoff)
    pins.pin(args.handoff)
    if handoff["source_version"] != VERSION or {r["material"] for r in handoff["materials"]} != set(PAIRS):
        raise ValueError("Wrong four-layer handoff")
    # References nested in these four rows include every profile, wrapper, mip,
    # CPU stream and bank interface source. All are validated before copying.
    pins.nested(handoff["materials"])
    for row in handoff["materials"]:
        particle, program = PAIRS[row["material"]]
        closed = [r for r in row["closed_cpu_programs"] if r["program"] == program and particle in r["particles"]]
        if len(closed) != 1:
            raise ValueError("Missing exact closed source program")
        _, data = pins.check(closed[0]["stream"])
        validate_stream(data, program, particle)
        pins.nested(json.loads(data))
    owner = ownership(pins)
    encoding_path = EV / "solar_mrt_compositor_stage_run1/source_encoding_contract.json"
    encoding = read(encoding_path)["encoding_group"]
    pins.pin(encoding_path)
    pins.check(encoding["source_dxbc"])
    if encoding["source_dxbc"]["sha256"] != PS_SHA or set(encoding["materials"]) != set(PAIRS) or encoding["targets"] != [0, 1]:
        raise ValueError("Wrong source two-MRT encoding")
    materials, programs, resources = [], [], {}
    stage = out / "resources"

    def copy(ref, relative):
        _, data = pins.check(ref)
        if relative in resources:
            if resources[relative]["sha256"] != sha(data):
                raise ValueError("Conflicting staged resource " + relative)
            return
        write(stage / relative, data)
        if raw(stage / relative) != data:
            raise ValueError("Staging byte-copy mismatch")
        resources[relative] = dict(path=relative, bytes=len(data), sha256=sha(data), source=ref, byte_exact=True)

    for row in handoff["materials"]:
        tag = row["material"]
        particle, program = PAIRS[tag]
        publication = read(row["publication_profile"]["path"])
        adapter = read(row["adapter_profile"]["path"])
        if row["register_arrays"] != ARRAYS or row["bank1_read_lanes"] != LANES or publication["single_target"]:
            raise ValueError("Original material ABI differs")
        source_material_path, _ = pins.check(publication["bank1_interface"]["material_manifest"])
        source_material = read(source_material_path)
        for source_stage in ("Pixel", "Vertex"):
            pins.check(source_material["stages"][source_stage]["original_dxbc"])
            pins.check(source_material["stages"][source_stage]["original_hlsl"])
        if source_material["stages"]["Pixel"]["original_dxbc"]["sha256"] != PS_SHA:
            raise ValueError("Different original PS cannot enter this encoding group")
        state = row["original_render_states"]
        if not state["blend_enabled"] or not state["blend"]["IndependentBlendEnable"]:
            raise ValueError("Original blend state differs")
        for desc in state["blend"]["BlendDesc"][:2]:
            if [desc[k] for k in ("SourceBlend", "DestinationBlend", "BlendOperation", "SourceAlphaBlend", "DestinationAlphaBlend", "AlphaBlendOperation", "RenderTargetWriteMask")] != [2, 6, 1, 2, 6, 1, 15]:
                raise ValueError("Unadmitted original MRT blend")
        shader_json = None
        for ref in row["shader_files"]:
            name = _project_path(Path(ref["path"])).name
            copy(ref, "assets/destiny2mod/shaders/core/" + name)
            if name.endswith(".json"):
                shader_json = read(ref["path"])
        if shader_json is None or shader_json["samplers"] != [{"name": "P_t0_s1_s"}]:
            raise ValueError("Unexpected source shader samplers")
        adapter_resource = "native_skills/vfx/solar_mrt/" + tag.lower() + "_adapter_profile.json"
        copy(row["adapter_profile"], "assets/destiny2mod/" + adapter_resource)
        textures = []
        if len(row["source_texture_bindings"]) != 1:
            raise ValueError("Source texture set differs")
        for pair in row["source_texture_bindings"]:
            texture, sampler = pair["texture"], pair["native_sampler"]
            if pair["uniform"] != "P_t0_s1_s" or pair["dimension"] != "Texture2D" or texture["tag"] != "80D8A041" or texture["srgb"]:
                raise ValueError("Not the original normal texture")
            if texture["native_mip_count"] != 9 or len(texture["mips"]) != 9 or [sampler[k] for k in ("filter", "address_u", "address_v", "address_w", "max_anisotropy", "mip_bias", "min_lod")] != [21, 1, 1, 1, 1, -0.5, 0.0]:
                raise ValueError("Native mip/sampler contract changed")
            mips = []
            for index, mip in enumerate(texture["mips"]):
                _, png = pins.check(mip["source"])
                dimension = max(1, 256 >> index)
                if png[:8] != b"\x89PNG\r\n\x1a\n" or struct.unpack_from(">II", png, 16) != (dimension, dimension) or mip["mip"] != index or mip["sha256"] != sha(png):
                    raise ValueError("Native mip image differs")
                name = "native_skills/vfx/solar_cpu/" + texture["tag"].lower() + "_" + texture["native_full_byte_sha256"][:12] + "_m" + str(index)
                copy(mip["source"], "assets/destiny2mod/textures/" + name + ".png")
                mips.append(dict(texture="destiny2mod:" + name, width=dimension, height=dimension, source_png_sha256=sha(png)))
            textures.append(dict(uniform=pair["uniform"], filter=21, anisotropy=1, source=dict(texture=mips[0]["texture"],
                mips=mips, srgb=False, wrap=[True, True], lod=[-0.5, 0.0, 8, 1])))
        closed = [r for r in row["closed_cpu_programs"] if r["program"] == program and particle in r["particles"]]
        if len(closed) != 1:
            raise ValueError("Missing exact closed source program")
        _, stream = pins.check(closed[0]["stream"])
        validate_stream(stream, program, particle)
        stream_resource = "native_skills/vfx/solar_cpu/" + program.lower() + "_stream.json"
        copy(closed[0]["stream"], "assets/destiny2mod/" + stream_resource)
        programs.append(dict(tag=program, resource="destiny2mod:" + stream_resource, sha256=sha(stream)))
        materials.append(dict(tag=tag, shader=row["shader"], output="source_distortion_two_mrt", register_arrays=ARRAYS,
            adapter_profile=adapter, adapter_profile_resource="destiny2mod:" + adapter_resource, textures=textures,
            requires_scene_depth=False, compositor_requires_scene_depth=True, sampler_count=1, bank1_read_lanes=LANES,
            original_pixel_dxbc_sha256=PS_SHA, original_render_states=state,
            compositor=dict(source_encoding="rgba_positive_negative_split", targets=[0, 1],
                metadata_mode="PRESERVE_ONLY", metadata_first_component="P_cb12[7].z - Native_TEXCOORD2.z",
                source_metadata_consumer_verified=False,
                mc_viewport_height_scale=args.mc_viewport_height_scale,
                mc_depth_edge_guard_blocks=args.mc_depth_edge_guard_blocks,
                mc_normal_basis="view_rotation_times_source_frame_rotation; float[16] provider 8:0:mat4; original P_cb0 upload remains three rows",
                native_normal_provider_semantics_verified=False),
            source_publication_profile=row["publication_profile"], native_dispatch_verified=False))
    # This bundle is mergeable but deliberately unbound; staging is not runtime
    # admission and cannot silently activate a speculative effect event.
    bundle = dict(schema=1, source_version=VERSION, element="solar", materials=materials, programs=programs, bindings=[],
        native_dispatch_verified=False, full_native_element=False, production_admitted=False,
        mc_adaptations=dict(normal_basis="explicit MC viewRotation*sourceFrameRotation", viewport_height_scale=args.mc_viewport_height_scale,
            source_metadata="preserve original output values only; no depth interpretation", emitter_birth_count="unbound", source_phase="unbound"))
    relative = "assets/destiny2mod/native_skills/vfx/solar_mrt_layers_stage.json"
    save(stage / relative, bundle)
    resources[relative] = dict(path=relative, bytes=len(raw(stage / relative)), sha256=sha(raw(stage / relative)), generated="bundle of pinned assets; no bindings")
    save(out / "merge_materials.json", materials)
    save(out / "merge_programs.json", programs)
    save(out / "source_ownership.json", owner)
    well = [r for r in owner["configured_paths"] if r["inventory_hash"] == 2274196887 and r["sequence"] == "80C3BDCA" and r["particle"] == "80A5B6AA"]
    if len(well) != 1:
        raise ValueError("Well candidate reference not unique")
    proposal = dict(schema=1, source_version=VERSION, production_admitted=False, bindings=[],
        candidates=[dict(inventory_hash=2274196887, particle="80A5B6AA", program="80A5B6A2", material="80A5B6A5",
            event="field_start", mc_delay_seconds=0.0, mc_birth_count=1, configured_source_path=well[0],
            mc_only_event_mapping=True, native_phase_verified=False, native_emitter_verified=False,
            reason="Well-exclusive owned sequence context plus existing successful paid MC field_start at actual field origin; particle also shared by other skills",
            sibling_not_automatically_bound="80A5B6AF", requires_root_event_binding_decision=True)],
        rejected_automatic_bindings=["B510/B519 Lift family has no existing corresponding GuardianElementFx event",
            "No four-particle ancestor has an already-decoded flash/impact label",
            "Shared particle or normal texture cannot establish native phase, view gate, birth count, emitter host or live selection"])
    save(out / "candidate_bindings.json", proposal)
    source = handoff["materials"][0]
    vs = next(f for f in source["shader_files"] if f["path"].endswith(".vsh"))
    ps = next(f for f in source["shader_files"] if f["path"].endswith(".fsh"))
    space = dict(schema=1, source_version=VERSION, vertex_wrapper=vs, pixel_wrapper=ps,
        vertex_center="V_cb1[0].xyz*v1.x + V_cb1[1].xyz*v1.y + V_cb1[2].xyz*v1.z + V_cb1[3].xyz",
        vertex_quad="transformed center plus original fixed XY corner offsets (5 source units); original VS rotation/gates preserved",
        varying="Native_TEXCOORD2 = V_cb12[7].xyz - quadPosition.xyz",
        pixel_metadata_first_component="P_cb12[7].z - Native_TEXCOORD2.z",
        algebra_when_same_eye="eye.z - (eye.z - quadPosition.z) = quadPosition.z",
        current_mc_space="With current V_cb1 local -> camera-relative MC world, metadata x is camera-relative MC world Z, not view-space depth",
        native_coordinate_semantics_verified=False, native_metadata_consumer_verified=False,
        compositor_interpretation="PRESERVE_ONLY; independently copied scene depth is used for raster occlusion and optional explicit MC edge guard",
        normal_basis="Original P_cb0 R/G/B->XY projection requires explicit MC 8:0:mat4 provider, no identity fallback or native provider claim",
        source_quad_geometry_altered=False)
    save(out / "metadata_space_evidence.json", space)
    for relative, record in resources.items():
        if sha(raw(stage / relative)) != record["sha256"]:
            raise ValueError("Final staged byte mismatch")
    pins.pin(__file__)
    for path in (_project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/ability/NativeRoamingSupers.java"),
                 _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/ability/GuardianMobility.java"),
                 _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarLayerRuntime.java")):
        pins.pin(path)
    save(out / "receipt.json", dict(schema=1, source_version=VERSION, tool=reference(__file__),
        materials=4, programs=4, native_mips=9, resources=len(resources), resource_files=list(resources.values()),
        source_files=list(pins.files.values()), configured_ownership_paths=len(owner["configured_paths"]),
        unique_owning_items=len({r["inventory_hash"] for r in owner["configured_paths"]}),
        original_pixel_dxbc_sha256=PS_SHA, mc_viewport_height_scale=args.mc_viewport_height_scale,
        installed=False, production_modified=False, runtime_bindings=0, candidate_bindings=1,
        generated_textures=0, shaders_modified=False, CPU_streams_resampled=False,
        new_GPU_check_run=False, Gradle_run=False, MC_run=False, native_dispatch_verified=False))
    lines = ["# Four original Solar MRT layers: staged, unbound", "",
        "Version: `" + VERSION + "`. This output does not install resources or select a runtime event.", "",
        "Four original VS/PS/ShaderInstance wrappers, nine original normal mips, four closed CPU streams and four original TFX adapter profiles are byte-exact copies. All pinned source SHA references and consumed CPU lanes were checked. No texture, source shader arithmetic or CPU curve was synthesized. The resource bundle has `bindings: []`.", "",
        "| Particle | CPU | Material | Items | Paths |", "|---|---|---|---:|---:|"]
    for row in owner["summary"]:
        lines.append(f"| {row['particle']} | {row['program']} | {row['material']} | {len(row['inventories'])} | {row['paths']} |")
    lines += ["", "`source_ownership.json` contains every inventory hash/context, selector property, wrapper owner row, sequence/work/parent chain and source SHA. These are configured references; live branch, emitter host, original view and phase remain unbound. No existing decoded flash/impact ancestor label was found for these four particles.", "",
        "B510/B519 are confined to the three Titan Lift options; the current mobility code emits no matching FX event. B6AA/B6AF are shared by thirteen Solar items. Candidate only: Well of Radiance 2274196887 -> wrapper80C2F62B -> unique sequence80C3BDCA -> work20@28840 -> B6AA. Use existing successful paid MC `field_start` at field origin, one MC birth, zero MC delay. Original node duration0.2 is configuration, not a proven native emission period; source CPU lifetime stays unchanged. Do not automatically bind sibling B6AF.", "",
        "`merge_materials.json`/`merge_programs.json` are ready for root to merge after extending the existing renderer output admission to `source_distortion_two_mrt`. Keep the existing native event/expiry/stop/owner/world cleanup; no new event system is supplied. The original quads use fixed source-space XY offsets in the VS; no camera-billboard rewrite is hidden in this publication.", "",
        "MC providers: V_inputs from source bank1 validated lanes; V_cb1 local-to-camera-relative world; V/P_cb12 matching current VP/camera with eye0; decoded TFX static rows plus explicit 8:0:mat4 normal basis (viewRotation*sourceFrameRotation), 26:0:vec4.y=1 and 27:77:float=1. P_cb0 declares3 rows while TFX original buffer has4: bind original4 rows then upload3. Do not call a columns(matrix,3) helper that writes4 columns.", "",
        "The original o0 is positive/negative XY separation, not color/opacity. o1 is metadata, not a depth attachment. Native_TEXCOORD2=eye-quadPosition; matching VS/PS eye gives o1.x=quadPosition.z. In current MC V_cb1 space this is camera-relative world Z, not view depth. Preserve the original o1 formula and values. The compositor records PRESERVE_ONLY; its independent real-scene depth occlusion does not reinterpret o1.", "",
        f"Proposed explicit MC viewport-height scale: {args.mc_viewport_height_scale}; independent MC depth-edge guard: {args.mc_depth_edge_guard_blocks}. These are MC host parameters, not recovered Destiny compositor values. Root must supply the normal matrix; no identity fallback. Source metadata consumer, native host/dispatch, storage formats and exact strength remain unresolved.", "",
        "No MC, Gradle, new GPU proof, runtime install or gameplay acceptance was performed. Existing original shader/CPU proofs are retained. The stage cannot establish final skill visibility or native visual equivalence.", ""]
    write(out / "README.md", "\n".join(lines).encode("utf-8"))
    print(json.dumps(dict(out=str(out), materials=4, programs=4, resources=len(resources), ownership_paths=len(owner["configured_paths"]), installed=False)))


if __name__ == "__main__":
    main()
