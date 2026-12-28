"""Prepare the six Work4 definitions owned by Golden's actual held actor.

Inputs come from the selected current source lock. This retains source work
clocks, object expressions and socket selectors; it never loops the unrelated
short super-start flash or substitutes values for missing native input ports.
"""
from __future__ import annotations
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "tools/weapon_pipeline"))
from source_fire_effects import sequence_nodes
from source_object_channels import component
from prepare_thermite_continuation import timeline, emitters
from trace_player import resource, array

PARTICLES = ("80C38C9C", "80C38CA1", "80C38CAA", "80C38CBF", "80C38CC6", "80C38CCB")


def save(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def declarations(root):
    root = Path(root)
    source = root / "golden-held-declarations/raw/80C38CCC.bin"
    raw = source.read_bytes()
    nodes = sequence_nodes(raw)
    found = {p for node in nodes for p in node.get("particles", [])}
    if found != set(PARTICLES):
        raise ValueError("Golden held Work4 ownership changed")
    for node in nodes:
        if node["group"] != "work":
            continue
        at = node["offset"]
        node.update(kind=raw[at + 28], flags="%08X" % struct.unpack_from("<I", raw, at + 8)[0],
                    configured_delay_range=list(struct.unpack_from("<2f", raw, at + 12)),
                    configured_duration_range=list(struct.unpack_from("<2f", raw, at + 20)))
    ref = dict(path=str(source), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())
    save(root / "golden_held_source.json", dict(phases=[dict(mc_phase="held", sequences=[
        dict(sequence="80C38CCC", source=ref, nodes=nodes)])]))
    timeline(root, "golden_held_source.json", 375052468)
    emitters(root, "golden_held_source.json", 375052468)
    graphraw = (root / "golden-held-declarations/raw/80C38CD2.bin").read_bytes()
    graph = component(graphraw, "80C38CD2")
    grt = resource(graphraw, 16)[1]
    values = array(graphraw, grt + 0x50, 16)
    for row in graph["channels"].values():
        row["original_value_initial_bits"] = list(struct.unpack_from("<4I", graphraw, values[row["index"]]))
    save(root / "golden_object_graph.json", graph)
    result = json.loads((root / "native_timeline_v2.json").read_text(encoding="utf-8"))["sequences"][0]
    print("GROUPS", [(g["index"], g["kind"], g["start_predicate"], g["finish_predicate"], g["channel_gate"])
                     for g in result["groups"]])
    print("WORKS", [(w["index"], w["kind"], w["parent"], w["configured_delay_range"], w["configured_duration_range"])
                    for w in result["works"]])
    print("BOUND", result["bound_keys"])


def stage(root):
    """Install the bounded original held-source closure, without touching meshes."""
    from stage_solar_grenade_light_inputs import parameters
    from close_solar_work2 import decode
    import copy
    root = Path(root)
    prefix = "native_skills/hunter_golden_held_fx/source_run1/"
    out = ROOT / "src/main/resources/assets/destiny2mod" / prefix
    files = {}
    def enc(value):
        return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + "\n").encode()
    def store(name, data):
        name = name.lower()
        files[name] = data
        return dict(resource="destiny2mod:" + prefix + name, bytes=len(data), sha256=hashlib.sha256(data).hexdigest())
    d = (root / "golden-held-declarations/raw/80C38CCC.bin").read_bytes()
    rt, de = resource(d, 16)[1], resource(d, 24)[1]
    cpus, particles, stages, textures, params = {}, [], [], {}, {}
    import re
    existing, existing_pins = [], []
    for name in ("NativeSolarSourceAssetPins", "NativeHammerOfSolCastHeldSourceAssetPins", "NativeHunterGoldenSourceAssetPins"):
        text = (ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render" / (name + ".java")).read_text(encoding="utf-8")
        location = re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"', text).group(1)
        sha = re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"', text).group(1)
        raw = (ROOT / "src/main/resources/assets/destiny2mod" / location).read_bytes()
        assert hashlib.sha256(raw).hexdigest() == sha
        existing.append(json.loads(raw))
        existing_pins.append(dict(owner=name, resource="destiny2mod:" + location, sha256=sha, bytes=len(raw)))
    shared = []
    known_stages = {(r["material"], r["stage"]) for c in existing for r in c.get("stages", [])}
    known_textures = {t for c in existing for t in c.get("textures", {})}
    for folder in ("golden-held-converted", "golden-held-light-converted"):
        receipt = json.loads((root / folder / "stages.json").read_text())
        assert not receipt["errors"]
        for row in receipt["rows"]:
            # Existing shared materials are consumed from their already pinned catalog.
            if (row["material"], row["stage"]) in known_stages:
                i, old = next((i, r) for i, c in enumerate(existing) for r in c.get("stages", []) if (r["material"], r["stage"]) == (row["material"], row["stage"]))
                assert row["source_DXBC"]["sha256"] == old["source_DXBC"]["sha256"] and row["TFX"] == old["TFX"]
                left, right = copy.deepcopy(row["material_stage"]), copy.deepcopy(old["material_stage"])
                texkeys = ("slot", "tag", "width", "height", "dimension", "srgb")
                for value in (left, right):
                    value["textures"] = [{k: t[k] for k in texkeys} for t in value.get("textures", [])]
                assert left == right
                shared.append(dict(kind="shader", material=row["material"], stage=row["stage"], source_DXBC_sha256=row["source_DXBC"]["sha256"],
                                   catalog=existing_pins[i], runtime_wrapper=old["wrapper"], TFX_exact=True, material_static_inputs_exact=True))
                continue
            stage = {k: row[k] for k in ("material", "stage", "material_stage", "TFX", "ABI", "original_metadata", "source_DXBC")}
            stage.update(body_sha256=row["translated_body"]["sha256"], exact_material_bits_present=True,
                         wrapper=store(f'shader/{row["material"]}_{row["stage"]}.glsl', Path(row["wrapper"]["path"]).read_bytes()))
            stages.append(stage)
    for tag in PARTICLES:
        raw = (root / "golden-held-particles/raw" / (tag + ".bin")).read_bytes()
        slots = {str(i): "%08X" % struct.unpack_from("<I", raw, i)[0] for i in (0, 8, 12, 20, 24)}
        particles.append(dict(tag=tag, source=store("particle/" + tag + ".bin", raw), slots=slots))
        cpu = slots["0"]
        data = (root / "golden-held-inputs/raw" / (cpu + ".bin")).read_bytes()
        ast = (root / "golden-held-cpu" / (cpu + ".json")).read_bytes()
        assert json.loads(ast)["source_sha256"] == hashlib.sha256(data).hexdigest()
        cpus[cpu] = dict(source=store("cpu/" + cpu + ".bin", data), AST=store("cpu/" + cpu + ".json", ast))
    texture_rows = json.loads((root / "golden-held-texture-upload/report.json").read_text())["rows"]
    for row in texture_rows:
        if row["tag"] in known_textures:
            i, old = next((i, c["textures"][row["tag"]]) for i, c in enumerate(existing) if row["tag"] in c.get("textures", {}))
            assert row["upload_payload"]["sha256"] == old["upload_payload"]["sha256"]
            shared.append(dict(kind="texture", tag=row["tag"], catalog=existing_pins[i], runtime_payload=old["upload_payload"],
                               current_original_payload_sha256=row["upload_payload"]["sha256"], all_original_mips_exact=True))
            continue
        row = copy.deepcopy(row)
        row["upload_payload"] = store("texture/" + row["tag"] + ".bin", Path(row["upload_payload"]["path"]).read_bytes())
        textures[row["tag"]] = row
    aux = []
    timeline_data = json.loads((root / "native_timeline_v2.json").read_text())
    for work in timeline_data["sequences"][0]["works"]:
        if work["kind"] != 33:
            continue
        at = work["offset"]
        tag = "%08X" % struct.unpack_from("<I", d, at + 0x24)[0]
        light = (root / "golden-held-visual-inputs/raw" / (tag + ".bin")).read_bytes()
        aux.append(dict(sequence="80C38CCC", work=work["index"], offset=at, tag=tag, kind=33,
                        original_work=d[at:at + 304].hex(), original_resource=light.hex()))
        for offset in (0xe8, 0xec):
            parameter = "%08X" % struct.unpack_from("<I", light, offset)[0]
            if not any(parameter in c.get("parameters", {}) for c in existing):
                value = parameters(parameter, root / "golden-held-light-inputs/raw")
                value["tag"] = parameter
                params[parameter] = store("parameter/" + parameter + ".json", enc(value))
    params["hunter_golden_fx_auxiliary"] = store("parameter/auxiliary.json", enc(dict(works=aux)))
    for name, filename in (("timeline", "native_timeline_v2.json"), ("emitters", "native_emitters.json"), ("graph", "golden_object_graph.json")):
        params["hunter_golden_fx_" + name] = store("parameter/" + name + ".json", (root / filename).read_bytes())
    # The single Work2 reads the original bound ADS key, not progress.
    works = []
    bound = []
    for a in array(d, rt + 0x100, 48):
        target = struct.unpack_from("<Q", d, a + 8)[0]
        bound.append("%08X" % struct.unpack_from("<I", d, target + 32)[0])
    for work in timeline_data["sequences"][0]["works"]:
        if work["kind"] == 2:
            at = work["offset"]
            code = bytes(d[a] for a in array(d, at + 48, 1))
            constants = [list(struct.unpack_from("<4I", d, a)) for a in array(d, at + 64, 16)]
            refs = [struct.unpack_from("<I", d, a)[0] for a in array(d, at + 96, 4)]
            expression, _ = decode(code, constants, ["original_progress_input0"] + [bound[i] for i in refs])
            works.append(dict(work=work["index"], target=struct.unpack_from("<i", d, at + 40)[0],
                              raw112=d[at:at + 112].hex(), expression=expression))
    channels = []
    for index, (a, s) in enumerate(zip(array(d, de + 0x1f8, 56), array(d, rt + 0xf0, 64))):
        channels.append(dict(index=index, key="%08X" % struct.unpack_from("<I", d, a + 48)[0],
                             initial_value_bits=list(struct.unpack_from("<4I", d, s + 32)), initial_active_references=struct.unpack_from("<I", d, s + 48)[0]))
    params["hunter_golden_fx_work2"] = store("parameter/work2.json", enc(dict(works=works, channels=channels)))
    # Generate exact route caches/socket rows. Bone selector remains the original index.
    def pose(data, at):
        return "pose(" + ",".join("0x%08X" % v for v in struct.unpack_from("<8I", data, at)) + ")"
    cache = rt + 0x260
    vals = [",".join("new NativeSolarRoutes.Group(" + ",".join(map(str, [a, *struct.unpack_from("<4BH", d, a)])) + ")" for a in array(d, de + 0x230, 6)),
            ",".join("new NativeSolarRoutes.Route(" + ",".join(map(str, [a, *struct.unpack_from("<4BH", d, a)[:3], struct.unpack_from("<H", d, a + 4)[0]])) + ",0x%08X,%d)" % (struct.unpack_from("<I", d, a + 8)[0], d[a + 12]) for a in array(d, de + 0x240, 16)),
            ",".join(pose(d, a) for a in array(d, cache + 0x30, 32)),
            ",".join(str(struct.unpack_from("<H", d, a)[0]) for a in array(d, cache + 0x40, 2)),
            ",".join(pose(d, a) for a in array(d, cache + 0x20, 32))]
    socket = (root / "golden-held-declarations/raw/80C2E042.bin").read_bytes()
    at = resource(socket, 24)[1] + 0x68
    schema, name = struct.unpack_from("<II", socket, at + 0x40)
    count, fmt, flags = struct.unpack_from("<iiB", socket, at + 0x30)
    rows = []
    for a in array(socket, at + 0x50, 48):
        condition, selector, key = struct.unpack_from("<3I", socket, a + 32)
        assert condition == selector == 0
        rows.append("new NativeSolarSockets.Row(%d,%d,%d,0x%08X,%s)" % (a, condition, selector, key, pose(socket, a)))
    java = '''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Exact current Golden held sequence80C38CCC and model socket80C2E042. */
final class NativeHunterGoldenFxRouteSources {
 private static NativeSolarWork33.Pose pose(int...b){float[]q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}return new NativeSolarWork33.Pose(q,p);}
 static final NativeSolarRoutes.Definition ROUTES=new NativeSolarRoutes.Definition(0x80C38CCC,%s);
 static final NativeSolarSockets.Definition SOCKETS=new NativeSolarSockets.Definition(0x80C2E042,0x%08X,0x%08X,new NativeSolarSockets.PoseRequirement(%d,%d,%d),List.of(%s));
 private NativeHunterGoldenFxRouteSources(){}
}
''' % (",".join("List.of(" + v + ")" for v in vals), schema, name, count, fmt, flags, ",".join(rows))
    j = ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render"
    (j / "NativeHunterGoldenFxRouteSources.java").write_text(java, encoding="utf-8")
    catalog = dict(item=375052468, items=[375052468, 375052469], format=1, stages=stages, CPU=cpus, particles=particles,
                   parameters=params, textures=textures, models={}, model_buffers={}, skeletons={}, scene={}, dependencies={},
                   source_only=True, runtime_admitted=False, whole_skill_test_allowed=False, shared_resource_pins=shared,
                   scope="Original held80C38CCC six Work4 and two Work33 only. Missing parent channels gate their individual particles; shot/contact are separate unresolved source owners.")
    catalog_bytes = enc(catalog)
    store("catalog.json", catalog_bytes)
    for name, data in files.items():
        path = out / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    sha = hashlib.sha256(catalog_bytes).hexdigest()
    (j / "NativeHunterGoldenFxSourceAssetPins.java").write_text('''package com.atlanticpho.destiny2mod.client.render;
/** Source closure admission; no claim of visual acceptance. */
final class NativeHunterGoldenFxSourceAssetPins {
 static final String CATALOG="destiny2mod:%scatalog.json";
 static final String SHA256="%s";
 static final boolean RUNTIME_ADMITTED=true;
 private NativeHunterGoldenFxSourceAssetPins(){}
}
''' % (prefix, sha), encoding="utf-8")
    print(dict(files=len(files), stages=len(stages), CPU=len(cpus), particles=len(particles), textures=len(textures), lights=len(aux), SHA256=sha))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, required=True)
    parser.add_argument("--stage", action="store_true")
    args = parser.parse_args()
    if args.stage:
        stage(args.root)
    else:
        declarations(args.root)
