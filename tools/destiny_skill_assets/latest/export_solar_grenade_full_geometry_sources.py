"""Export original whole-Solar-Grenade geometry contracts without executing FX.

Preserve source mesh attributes/weights/buffers and all source shader statements.
The three dynamic t2 segment streams remain producer contracts, never invented
zero buffers, generated ribbons, default transforms or a runtime admission.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import re
import sqlite3
import struct

import prepare_solar_grenade_field_owner as base
from export_solar_batch_materials import translate
from export_solar_mc_adapters import live_outputs
import solar_tfx_bindings as tfx

FULL = base.EV / "solar_grenade_full_source_closure_run1"
ENTITIES = _project_path(Path("E:/A2/solar_grenade_full_entities_20261013_run1"))
MODEL_HEADERS = _project_path(Path("E:/A2/solar_grenade_full_model_headers_20261013_run1/raw"))
SEGMENTS = {
    "80C356FB": dict(program="80C356F8", material="80A5BA95", rows=6, center=1, next_position=2, uv_row=0),
    "80C35709": dict(program="80C35705", material="80C35707", rows=9, center=3, next_position=4, uv_row=2),
    "80C3571B": dict(program="80C35711", material="80C3571A", rows=8, center=2, next_position=3, uv_row=1)}


def write_bytes(path, content):
    path = _project_path(Path(base.wp(path)))
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("xb") as stream:
        stream.write(content)


def source_cb_reads(code, abi):
    """Conservative full-array liveness for original dynamic skinning indices."""
    body = code[code.index("void d2Native"):]
    result, dynamic = {}, []
    for uniform, row, lanes in re.findall(r"([VP]_cb\d+)\[(\d+)\](?:\.([xyzw]+))?", body):
        result.setdefault(uniform, {}).setdefault(row, set()).update("xyzw".index(x) for x in lanes or "xyzw")
    for uniform in sorted(set(re.findall(r"([VP]_cb\d+)\[(?!\d+\])", body))):
        count = next(c["rows"] for c in abi["cbuffers"] if c["uniform"] == uniform)
        result[uniform] = {str(i): set(range(4)) for i in range(count)}
        dynamic.append(dict(uniform=uniform, full_declared_rows=count,
                            policy="All native declared rows remain live; no guessed bone index or zero row"))
    return {u: {r: sorted(v) for r, v in rows.items()} for u, rows in result.items()}, dynamic


def entity_sources(out):
    entities = base.read(ENTITIES / "skill_meshes.json")
    materials = {m["material"]: m for m in base.read(ENTITIES / "materials/materials.json")}
    result = []
    for entity in entities:
        parts, shaders = [], {}
        for part in entity["parts"]:
            lookup = {v: i for i, v in enumerate(part["vertex_indices"])}
            triangles = [[lookup[v] for v in t] for t in part["triangles"]]
            path = out / "entities" / entity["entity"] / f"part_{part['index']}.json"
            base.save(path, dict(source_part=part, triangles_local=triangles,
                loader_pretransformed_positions=True, loader_display_UV_flip=True,
                original_normals_tangents_colours_weights_preserved=True,
                source_shader_model_transform_must_not_apply_twice=True))
            parts.append(dict(index=part["index"], source_stage=part["stage"], material=part["material"],
                              vertices=len(part["positions"]), triangles=len(triangles), attributes=base.ref(path)))
        for tag in {p["material"] for p in entity["parts"]}:
            material = materials[tag]
            stages = {}
            for stage, original in material["stages"].items():
                hlsl = ENTITIES / f"materials/{tag}_{stage}.hlsl"
                code, abi = translate(base.raw(hlsl).decode(), stage)
                path = out / "entities" / entity["entity"] / f"{tag}_{stage}.glsl"
                write_bytes(path, code.encode())
                reads, dynamic = source_cb_reads(code, abi)
                tf = tfx.decode(original)
                writes, required = live_outputs(dict(original, stage_name=stage), tf, reads)
                stages[stage] = dict(original_HLSL=base.ref(hlsl),
                    original_DXBC=base.ref(ENTITIES / f"materials/{tag}_{stage}.bin"),
                    mechanical_translation=base.ref(path), abi=abi, TFX=tf, live_outputs=writes,
                    required_inputs=required, shader_CB_reads=reads, dynamic_CB_contract=dynamic)
            shaders[tag] = dict(stages=stages, original_render_states=material["render_states"],
                                original_shader_outputs_preserved=True)
        result.append(dict(entity=entity["entity"], model=entity["model"], parent=entity["model_parent"],
            skeleton=entity["skeleton"], bones=entity["bones"], parts=parts, materials=shaders,
            native_phase_verified=False, attachment_producer_closed=False))
    return result


def segment_sources(out):
    results = []
    native = FULL / "native/functions/0076F220.asm"
    asm = base.raw(native).decode()
    for instruction in ("movzx eax, byte ptr [rdi + 0x14c]", "movzx r8d, word ptr [rdi + 0x94]",
                        "movzx r9d, word ptr [r9 + 0x38]", "movzx r8d, word ptr [rax + 0x3a]"):
        assert instruction in asm
    for particle, contract in SEGMENTS.items():
        program = base.read(base.OUT / f"cpu/{contract['program']}/decoded.json")
        raw = base.raw(base.RAW / (contract["program"] + ".bin"))
        assert raw[0x14c] == contract["rows"]
        assert program["descriptors"][6] == [1, contract["center"] * 4]
        assert program["descriptors"][28] == [1, contract["next_position"] * 4]
        assert program["descriptors"][29] == [1, contract["uv_row"] * 4 + 3]
        material = base.read(base.OUT / f"material_stage_run1/materials/{contract['material']}/material.json")
        vertex = material["stages"]["Vertex"]
        hlsl = base.raw(vertex["original_hlsl"]["path"]).decode()
        assert "Buffer<float4> t2 : register(t2);" in hlsl
        tf = tfx.decode(vertex["original_material_stage"])
        for row, index in (("37", 76), ("38", 75)):
            assert tf["outputs"][row]["expression"] == dict(op="input", kind="float", extern=27, name="Particle", index=index)
        assert tf["bindings"] == [dict(kind="opaque_0x57", encoded_target=66,
            expression=dict(op="input", kind="texture", extern=27, name="Particle", index=0), purpose_confirmed=False)]
        writes = [dict(stage=i, instruction=n) for i, stage in enumerate(program["stages"])
                  for n in stage if n.get("target", [0])[0] == 1]
        result = dict(particle=particle, **contract, geometry_mode=program["geometry_mode"],
            segment_stride_bytes=16 * contract["rows"], original_program=base.ref(base.RAW / (contract["program"] + ".bin")),
            source_VS=vertex["original_hlsl"], source_VS_DXBC=vertex["original_dxbc"], TFX=tf,
            source_bank1_stores=writes, unbound_source_inputs=base.cpu.source_unbound_table(program),
            native_host_geometry_producer=base.ref(native),
            native_host_operations=dict(record_stride="program+14c <<4",
                next_position="descriptor6.xyz of next record copied to descriptor28.xyz of current record",
                terminal_position="last descriptor28.xyz extrapolated as2*current descriptor6.xyz-previous descriptor6.xyz",
                distance_UV="descriptor29 scalar accumulates source chain segment distance under original source branch",
                applicability="Original runtime flags/counts control these operations; not assumed unconditionally"),
            unresolved=["Particle0 typed SRV creation/upload and opcode57 native handler",
                        "Particle75/76 source values and actual source draw start/count",
                        "Original emission/segment history order and selection flags",
                        "All named/Generic/shape inputs listed in unbound_source_inputs"],
            fake_segment_buffer_generated=False, native_GPU_buffer_bytes_captured=False)
        base.save(out / f"segments/{particle}.json", result)
        results.append(result)
    return results


def particle_mesh_sources(out):
    inventory = base.read(FULL / "known_full_particle_CPU_inventory.json")
    db = sqlite3.connect((base.SK / "package_index.sqlite3").as_uri() + "?mode=ro", uri=True)
    rows = []
    geometry = {"80D8A118": _project_path(Path("E:/A2/solar_grenade_native_geometry_20261013_run2/native_geometry_inputs.json")),
                "80D8A367": _project_path(Path("E:/A2/solar_grenade_a7bd_geometry_20261013_run1/native_geometry_inputs.json"))}
    for particle in inventory["rows"]:
        if particle["geometry_mode"] != 1:
            continue
        raw = base.raw(particle["particle_source"]["path"])
        h64 = f"{struct.unpack_from('<Q', raw, 40)[0]:016X}"
        pairs = sorted(set(db.execute("select hash32,class from hash64 where hash64=?", (h64,)).fetchall()))
        assert len(pairs) == 1 and pairs[0][1] == 0x80806929
        container = f"{pairs[0][0]:08X}"
        source = MODEL_HEADERS / (container + ".bin")
        body = base.raw(source)
        model, = [f"{base.u32(body, a):08X}" for a in base.array(body, 16, 4)]
        g = base.read(geometry[container])
        assert {p["source_model"] for p in g["parts"]} == {model}
        buffers = []
        for buf in g["buffers"]:
            for role in ("header", "payload"):
                reference = base.ref(buf[role + "_file"])
                assert reference["sha256"] == buf[role + "_sha256"]
                buffers.append(dict(role=buf["role"] + "_" + role, source=reference))
        rows.append(dict(particle=particle["particle"], material=particle["material"],
            particle_source=particle["particle_source"], model_hash64_offset=40, model_hash64=h64,
            container=container, container_source=base.ref(source), model=model,
            model_source=base.ref(MODEL_HEADERS / (model + ".bin")), original_geometry=base.ref(geometry[container]),
            original_buffers=buffers, source_layout_preserved=True, source_pretransform_not_applied=True,
            attachment_and_phase_verified=False))
    assert len(rows) == 5
    base.save(out / "five_particle_native_meshes.json", dict(rows=rows))
    return rows


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError("Fresh source-only evidence directory required")
    args.out.mkdir(parents=True)
    entities = entity_sources(args.out)
    segments = segment_sources(args.out)
    meshes = particle_mesh_sources(args.out)
    base.save(args.out / "receipt.json", dict(schema=1, source_version=base.cpu.SOURCE_VERSION,
        tool=base.ref(__file__), entities=entities, segment_contracts=3, geometry1_particles=5,
        unique_geometry1_models=len({r["model"] for r in meshes}), original_entity_shader_stages=4,
        known_whole_particle_inventory=base.ref(FULL / "known_full_particle_CPU_inventory.json"),
        model_raw_extraction_freeze=base.ref(MODEL_HEADERS.parent / "source_freeze_tags.json"),
        source_only=True, native_phase_and_dispatch_complete=False, original_all_geometry_complete=False,
        VM_run=False, GL_run=False, MC_run=False, production_modified=False))
    print(dict(out=str(args.out), entity_models=2, original_entity_stages=4,
               t2_segment_contracts=len(segments), geometry1_particles=len(meshes), GL_run=False, MC_run=False))


if __name__ == "__main__":
    main()
