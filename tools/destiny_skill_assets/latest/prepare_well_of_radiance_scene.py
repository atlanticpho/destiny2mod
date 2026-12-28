"""Publish Well's own placed sword model, reusing Daybreak's exact material.

The paid MC field lifetime supplies placement and retirement. The original
field actor sequence is retained separately; this does not turn one of its
short source Works into a repeated or indefinitely stretched particle.
"""
from __future__ import annotations
import argparse
import copy
import hashlib
import json
from pathlib import Path
import struct

from publish_solar_mrt_layers import ROOT, raw, read, reference, save
from prepare_thermite_continuation import timeline, emitters
from source_fire_effects import sequence_nodes

ITEM = 2274196887
MODEL = "80C3BDCF"
PREFIX = "native_skills/well/field_source/"
ASSETS = ROOT / "src/main/resources/assets/destiny2mod"


def encode(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + "\n").encode("utf-8")


def build(source, out, install=False):
    if out.exists():
        raise ValueError("Choose a fresh Well source publication directory")
    exported = read(source / "well-model-buffers/complete_model_buffers.json")
    if len(exported["models"]) != 1 or exported["models"][0]["model"] != MODEL:
        raise ValueError("Well source model differs")
    daybreak = read(ASSETS / "native_skills/daybreak/held_source/catalog.json")
    daybreak_sha = hashlib.sha256(raw(ASSETS / "native_skills/daybreak/held_source/catalog.json")).hexdigest()
    if not any(r["material"] == "80C34CDD" and r["stage"] == "Pixel" for r in daybreak["stages"]):
        raise ValueError("Shared original Well/Daybreak material is absent")
    files = {}

    def store(name, data):
        if not isinstance(data, bytes):
            data = encode(data)
        name = name.lower()
        files[name] = data
        return dict(resource="destiny2mod:" + PREFIX + name, bytes=len(data),
            sha256=hashlib.sha256(data).hexdigest())

    model = copy.deepcopy(exported["models"][0])
    model_bytes = raw(model["original_model"])
    if hashlib.sha256(model_bytes).hexdigest() != model["model_sha256"]:
        raise ValueError("Well original model bytes differ")
    model.update(source=store("model/80c3bdcf_source.bin", model_bytes),
        source_model_scale=list(struct.unpack_from("<4f", model_bytes, 80)),
        source_model_translation=list(struct.unpack_from("<4f", model_bytes, 96)),
        source_UV_transform=list(struct.unpack_from("<4f", model_bytes, 112)))
    buffers, payloads = {}, {}
    for row in exported["buffers"]:
        header, payload = raw(row["header"]), raw(row["payload"])
        if hashlib.sha256(header).hexdigest() != row["header_sha256"] \
                or hashlib.sha256(payload).hexdigest() != row["payload_sha256"]:
            raise ValueError("Well original model buffer bytes differ")
        payloads[row["tag"]] = payload
        if row["tag"] == "80C3A649":
            if payload != b"\xff" * 4:
                raise ValueError("Well source single-pass skin buffer differs")
            continue  # Existing Daybreak dependency owns the identical source FF buffer.
        buffers[row["tag"]] = dict(stride=row["stride"] or 0,
            header=store("buffer/" + row["tag"] + "_header.bin", header),
            payload=store("buffer/" + row["tag"] + "_payload.bin", payload))
    selected = [p for mesh in model["meshes"] for p in mesh["parts"]
        if p["lod"] == "MainGeom0" and p["render_stage"] == 0]
    if len(selected) != 1 or (selected[0]["part"], selected[0]["material"],
            selected[0]["index_offset"], selected[0]["index_count"]) != (0, "80C34CDD", 0, 13904):
        raise ValueError("Well main-view surface differs")
    vertices, indices = payloads["80C2F62D"], payloads["80C2F630"]
    if len(vertices) != 8341 * 24:
        raise ValueError("Well source vertex extent differs")
    used = {struct.unpack_from("<H", indices, index * 2)[0] for index in range(13904)} - {65535}
    if len(used) != 6290 or any(i >= 8341 or struct.unpack_from("<h", vertices, i * 24 + 6)[0] for i in used):
        raise ValueError("Well surface requires an unprovided source palette")
    sequence_path = source / "actors/components/raw/80C3BE47.bin"
    seq = raw(sequence_path)
    nodes = sequence_nodes(seq)
    for node in nodes:
        if node["group"] == "work":
            node["kind"] = seq[node["offset"] + 28]
    save(out / "original_scene/source.json", dict(item=ITEM, format=1, phases=[dict(
        mc_phase="WELL_FIELD", wrapper="80C2F688", sequences=[dict(sequence="80C3BE47",
            source=reference(sequence_path), nodes=nodes)])]))
    timeline(out / "original_scene", "source.json", ITEM)
    emitters(out / "original_scene", "source.json", ITEM)
    proof = dict(item=ITEM, entity="80C2F688", model=MODEL, selected_part=0,
        material="80C34CDD", stage=0, vertex_buffer="80C2F62D", vertex_stride=24,
        vertex_count=8341, selected_unique_vertices=6290, index_buffer="80C2F630",
        index_offset=0, index_count=13904, all_selected_position_w_zero=True,
        source_bone=0, source_bone_rows=[8, 9, 10],
        source_lock=exported["source_lock"], source_lock_sha256=exported["source_lock_sha256"],
        original_scene=store("parameter/original_scene.json", read(out / "original_scene/source.json")),
        original_timeline=store("parameter/original_timeline.json", read(out / "original_scene/native_timeline_v2.json")),
        original_emitters=store("parameter/original_emitters.json", read(out / "original_scene/native_emitters.json")),
        MC_policy="Actual paid field origin and existing server field lifetime; fixed upright source actor; stop removes this owner/event",
        native_field_phase_or_emitter_selection_restored=False,
        unresolved_named_input="A98CE5CA", unknown_named_input_substituted=False)
    catalog = dict(item=ITEM, format=1, family="well_placed_source_model", stages=[], CPU={},
        particles=[], parameters={"well_placed_model": store("parameter/placed_model.json", proof)},
        textures={}, scene={}, models={MODEL: store("model/80c3bdcf.json", model)},
        model_buffers=buffers, skeletons={}, source_only=True, runtime_admitted=True,
        whole_skill_test_allowed=False,
        dependencies={"NativeDaybreakHeldSourceAssetPins": daybreak_sha})
    catalog_data = encode(catalog)
    store("catalog.json", catalog_data)
    digest = hashlib.sha256(catalog_data).hexdigest()
    pin = """package com.atlanticpho.destiny2mod.client.render;
/** Well's original placed sword; material and source skin are shared exactly. */
final class NativeWellOfRadianceSourceAssetPins {
    static final String CATALOG="destiny2mod:%scatalog.json";
    static final String SHA256="%s";
    static final boolean RUNTIME_ADMITTED=true;
    private NativeWellOfRadianceSourceAssetPins(){}
}
""" % (PREFIX, digest)
    for name, data in files.items():
        target = out / "resources/assets/destiny2mod" / PREFIX / name
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(data)
        if install:
            target = ASSETS / PREFIX / name
            # Source buffers stay immutable. These two derived documents may
            # be regenerated when their reviewed consumer metadata changes.
            if target.exists() and target.read_bytes() != data and name not in {
                    "catalog.json", "parameter/placed_model.json"}:
                raise ValueError("Installed immutable Well source differs: " + str(target))
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)
    (out / "NativeWellOfRadianceSourceAssetPins.java").write_text(pin, encoding="utf-8")
    if install:
        (ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeWellOfRadianceSourceAssetPins.java").write_text(pin, encoding="utf-8")
    save(out / "receipt.json", dict(item=ITEM, model=MODEL, catalog_sha256=digest,
        files=len(files), installed=install, proof=proof, shader_or_geometry_changed=False,
        original_field_particles_consumed=False, visual_acceptance=False))
    print(json.dumps(dict(files=len(files), catalog_sha256=digest, installed=install)))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--install", action="store_true")
    args = parser.parse_args()
    build(args.source, args.out, args.install)
