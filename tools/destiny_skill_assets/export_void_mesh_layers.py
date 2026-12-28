"""Compile the supported Void mesh particle lanes from the supplied appearance export.
Usage: python tools/destiny_skill_assets/export_void_mesh_layers.py <export directory> [--check]
"""
import argparse
import hashlib
import json
from pathlib import Path
import re
import struct
import sys

import numpy as np
from dxbc_assembly import disassemble

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools/weapon_pipeline"))
# Extended CPU bytecode decoder implements 0x0E (merge31) used by 80C328E8.
# It supplies arithmetic only. Every program, constant and image comes from src.
sys.path.insert(0, str(ROOT / "tools/destiny_skill_assets/latest"))
from solar_cpu_opcode_decoder import Machine, decode

ASSETS = ROOT / "src/main/resources"
OUT = ASSETS / "assets/destiny2mod/native_skills/void_mesh"
# The translator supports precisely these DXBC input layouts and sampling equations.
SPRITES = {"haze", "flare"}
POCKET_SPRITES = {"vortex", "halo"}
LAYOUTS = {
    ("ce5e2550b589bf0d198b11f4fba175087b119d231db7facad2155dd471586917",
     "99aa584fb4e00c29a3e75dcd63fea3b9454e66fb9e4f7cdcbbe24ef5b8dc0801"): "vortex",
    ("4d7b465050b090380bd2242f2b7d7a0addba30475fc513a514300179998170fb",
     "577082a9cf35c07940b7d799a593d99c10d598baac11c4a4fc238313b5c828b9"): "halo",
    ("9aa0cc0bcd8acaf74aabb55df8ca014c35b9fe1b1769ffb92825828672d86bff",
     "89fc09a29c6f2c7f28b27592512a9cf594f477dea50cf19ebd510c30b5b900b2"): "ring",
    ("3c2b87a98450028a76a5ba27f08dc53342b0a93cb42678e3c33503d0fe26ad87",
     "5d7aa31246f3272c5c9dfa6adf36bae2e9b10ff7c531b9a653d4d37ec8c596a1"): "haze",
    ("81369fd2b14561852042ad35b83752aba4c74656f0e9aa6df0fa9e1506c3a9ec",
     "5daf8a9bc8ba524946fbb8876f1aafdef1c71bbbbfff7289662c483cd80e538d"): "flare",
    ("480dd2867f1cdfc7f2d7aede225bf28c65e577a83dae88e793b2088dd3743bb9",
     "8ae2e67cdf81b84694b1ebb514452e07558384bed5420983d997b457c3a41617"): "outer",
    ("8ceb591083f3aeabc777da7583cdaff50af5427f422283d86b85348d1091970f",
     "68f84585a6aca162ad2891c2d3f1349546e0268dcca14a06e41f366c8147e965"): "rgb",
    ("200d866f43545eac3dd216b50a5253b2bf9111e1f4ba6d92d3806278f88a9d08",
     "8b6fc88b3df663cfc8f79ee4e555fef93876656fbc82258d6956cdf3ba1915da"): "scalar",
}


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def sample(raw, layout):
    program = decode(raw)
    # Descriptor 5 is lifetime. The descriptor API takes byte offsets.
    vm = Machine(program, {"72AC5D68": 1.0}, 0, {0: 0.0},
                 {0: [[0, 0, 0, 1], [0, 0, 0, 1]]})
    life = vm.scalar(10)
    age_row = {"outer": 0, "haze": 0, "flare": 1, "ring": 0, "halo": 0, "vortex": 0}.get(layout, 2)
    assert life > 0 and program["descriptors"][0] == [1, 4 * age_row + 3]
    samples = []
    for i in range(257):
        t = i / 256
        vm.host_scalars[0] = t * life
        if layout == "ring" or layout in POCKET_SPRITES:
            vm.host_scalars[1] = t * life
        vm.stage(1)
        vm.banks[1, age_row] = np.array([0, 0, 0, t])
        vm.stage(4)
        # Live VS outputs consumed by the paired PS, in uniform order.
        if layout == "vortex":
            # cb0[13], cb0[12] are rows of the original UV matrix.
            uv, warp = vm.banks[5, 4], vm.banks[5, 3]
            v2, v3 = vm.banks[1, 2], vm.banks[1, 3]
            params = [v2[0], v2[1], v3[2], v3[1]]
            scroll = vm.banks[5, 0]
            assert list(scroll[:2]) == [1., 1.]
            rgb, scale = [scroll[2], scroll[3], 1], v3[0]
        elif layout == "halo":
            v4, v5 = vm.banks[1, 4], vm.banks[1, 5]
            uv, warp = v5, v4
            params = [v4[3], 0, 0, vm.banks[1, 6][0]]
            rgb, scale = [0] * 3, v5[3]
        elif layout == "ring":
            v2 = vm.banks[1, 2]
            uv, warp = vm.banks[5, 0], [0] * 4
            params = [v2[0], v2[1], 0, vm.banks[1, 3][0]]
            rgb, scale = [0] * 3, v2[3]
        elif layout in SPRITES:
            # Both PS stages consume t0.r * linear(t1.r). Bank 5 supplies
            # cb0[9]. Only the haze reads cb0[10], the flare reads VS o3.
            uv = vm.banks[5, 0]
            if layout == "haze":
                warp = vm.banks[5, 1]
                rgb, scale = vm.banks[1, 2][:3], vm.banks[1, 3][0]
                params = [.25, 0, 1, vm.banks[1, 3][1]]
            else:
                warp = vm.banks[1, 0]
                rgb, scale = vm.banks[1, 3][:3], vm.banks[1, 4][3]
                params = [.30, .003, 0, vm.banks[1, 5][0]]
        elif layout == "outer":
            # 80C3218C TFX binds bank5 registers 0, 1 and 6 to PS cb0[9,10,15].
            uv, warp = vm.banks[5, 0], vm.banks[5, 1]
            v2, v3, v4 = (vm.banks[1, j] for j in (2, 3, 4))
            params = [v3[0], v3[1], v3[2], v4[0]]
            rgb, scale = v2[:3] * vm.banks[5, 6][0], v3[3]
        else:
            uv, warp, color, aux, v6, v7 = (vm.banks[1, j] for j in (0, 1, 4, 5, 6, 7))
            if layout == "rgb":
                params = [v6[3], v7[0], v6[2], v7[2]]
                rgb, scale = color[:3] * vm.banks[5, 2][2], v7[1]
            else:
                params = [v6[0], v6[1], aux[3], v6[3]]
                rgb, scale = [v7[0]] * 3, v6[2]
        samples.append([*uv, *warp, *params, *rgb, scale])
    assert np.isfinite(samples).all()
    return life, np.asarray(samples, dtype="<f4").tobytes()


def build(src):
    links = {(x["owner"], x["target"]) for x in read(src / "asset-dependency-graph.json")["edges"]}
    nodes = {n["component"]: n["nodes"] for n in read(src / "sequence-nodes.json")}
    refs = {r["particle"]: r for r in read(src / "particle-program-references.json")}
    stages = {(s["material"], s["stage"]): s for s in read(src / "material-stages.json")}
    profiles = {e["inventory_hash"] for kind in ("grenade", "melee")
                for e in read(ASSETS / f"data/destiny2mod/guardian_native_{kind}_gameplay.json")["entries"]
                if e["element"] == "void"}
    output, layers, routes = {}, {}, []
    for item in read(src / "coverage/void-skills.json"):
        inv = item["inventory_hash"]
        if inv not in profiles:
            continue
        for wrapper in item["wrappers"]:
            for component, works in nodes.items():
                if (wrapper, component) not in links:
                    continue
                for work in works:
                    for tag in work.get("particles", []):
                        if tag not in refs:
                            continue
                        ref = refs[tag]
                        material, program = ref["material"], ref["program"]
                        vs, ps = (stages[material, k] for k in ("Vertex", "Pixel"))
                        hashes = tuple(sha((src / s["program"]).read_bytes()) for s in (vs, ps))
                        layout = LAYOUTS.get(hashes)
                        # Accept only reviewed programs. A second grenade work must
                        # share its exact parent group and local start with the core.
                        if not layout or program not in ("80C32185", "80C3218A", "80C328E4", "80C3466E", "80C34670", "80C328F0", "80C328E8", "80C328EB"):
                            continue
                        assert tag in item["particle_tags"] and (component, tag) in links
                        assert (tag, program) in links and (tag, material) in links
                        if layout in SPRITES or layout == "outer":
                            core, = [w for w in works if "80C32188" in w.get("particles", [])]
                            assert (core["parent"], core["start"]) == (work["parent"], work["start"])
                            if layout in SPRITES:
                                assert [75, 26, 0, 82, 9] == ps["tfx"][(12 if layout=="haze" else 16):][:5]
                                if layout == "haze":
                                    assert ps["tfx"][17:22] == [75, 26, 1, 82, 10]
                            else:
                                assert ps["tfx"][-15:] == [75, 26, 0, 82, 9, 75, 26, 1, 82, 10, 75, 26, 6, 82, 15]
                        if layout == "ring" or layout in POCKET_SPRITES:
                            body, = [w for w in works if "80C328E7" in w.get("particles", [])]
                            assert body["parent"] == work["parent"]
                            assert work["start"] == (0 if layout == "ring" else body["start"])
                            if layout != "halo":
                                assert ps["tfx"][12:17] == [75, 26, 0, 82, 9]
                        parent = work["parent"]
                        while parent >= 0:
                            assert works[parent]["group"] == "group" and works[parent]["start"] == 0
                            parent = works[parent]["parent"]
                        routes.append(dict(inventory=inv, wrapper=wrapper, sequence=component,
                                           work=work["index"], parent=work["parent"], start=work["start"], particle=tag))
                        if tag in layers:
                            continue
                        raw = (src / f"raw/{program}.bin").read_bytes()
                        life, curves = sample(raw, layout)
                        if layout in SPRITES or layout in POCKET_SPRITES:
                            # The source VS builds x0 (position) and x1 (UV) by vertex ID.
                            # Retain its corners and triangle strip winding in the common buffer.
                            code = disassemble((src / vs["program"]).read_bytes())
                            corners = []
                            for n in range(4):
                                values = []
                                for bank in (0, 1):
                                    line, = (l for l in code.splitlines() if f"mov x{bank}[{n}].xy," in l)
                                    values.extend(struct.unpack("<f", struct.pack("<I", int(h, 16)))[0]
                                                  for h in re.findall("0x[0-9a-fA-F]{8}", line)[:2])
                                x, y, u, v = values
                                corners.append(struct.pack("<8f", 0, x, -y, u, v, -1, 0, 0))
                            mesh = b"".join(corners[i] for i in (0, 1, 2, 2, 1, 3))
                            source, digest = vs["shader"], hashes[0]
                            tint = slope = None
                            textures = sorted(ps["textures"], key=lambda t: t["slot"])
                            if layout in POCKET_SPRITES:
                                tint = ps["constants"][97]
                                if layout == "vortex":
                                    assert ps["tfx"][17:27] == [75, 26, 3, 82, 12, 75, 26, 4, 82, 13]
                                    assert [ps["constants"][n][0] for n in (101,104,109,110,117)] == [4.,.1,2.,-100.,3.]
                                else:
                                    assert [ps["constants"][n][0] for n in (105,109)] == [4.,3.]
                            count = {"halo": 1, "vortex": 2}.get(layout, 3)
                            assert [(t["slot"], t["srgb"]) for t in textures] == [(0, False), (1, True), (2, False)][:count]
                        else:
                            index, = (src / "models-local-indices").glob(tag + "_*.json")
                            local = read(index)
                            path = src / local["source_file"]
                            assert sha(path.read_bytes()) == local["source_sha256"]
                            part, = read(path)["parts"]
                            triangles = local["parts"][0]["local_triangles"]
                            mesh = b"".join(struct.pack("<8f", *part["positions"][i], *part["uv"][i], *part["normals"][i])
                                            for tri in triangles for i in tri)
                            if layout == "ring":
                                assert len(mesh) == 2000 * 3 * 32
                                textures = ps["textures"]
                                assert [(t["slot"], t["srgb"]) for t in textures] == [(0, False)]
                                source, digest = path.stem, local["source_sha256"]
                                tint = ps["constants"][97]
                                assert ps["constants"][101][0] == 2
                                slope = None
                            else:
                                assert len(mesh) == 960 * 3 * 32
                                assembly = disassemble((src / ps["program"]).read_bytes())
                                color_row = 101 if layout == "outer" else 102
                                line, = [x for x in assembly.splitlines() if f"cb0[{color_row}]" in x]
                                slope = [struct.unpack("<f", struct.pack("<I", int(h, 16)))[0]
                                         for h in re.findall("0x[0-9a-fA-F]{8}", line)]
                                assert len(slope) == 4
                                textures = sorted(ps["textures"], key=lambda t: t["slot"])
                                assert [(t["slot"], t["srgb"]) for t in textures] == [(0, True), (1, True), (2, False)]
                                source, digest = path.stem, local["source_sha256"]
                                tint = ps["constants"][color_row]
                        names = []
                        for tex in textures:
                            name = tex["tag"].lower() + ".png"
                            output[name] = (src / "textures" / (tex["tag"] + ".png")).read_bytes()
                            names.append(name)
                        geometry = sha(mesh)[:24] + ".mesh"
                        table = program.lower() + ".f32"
                        output[geometry], output[table] = mesh, curves
                        layers[tag] = dict(program=program, material=material, vertices=geometry, curves=table,
                                           textures=names, lifetime=life, tint=tint, slope=slope,
                                           kind="SPRITE" if layout in SPRITES else layout.upper() if layout in POCKET_SPRITES or layout == "ring" else "MESH",
                                           sourceModel=source, modelSha=digest,
                                           programSha=sha(raw), dxbc=hashes)
    assert len({r["inventory"] for r in routes}) == 5 and len(layers) == 8
    assert len({(r["inventory"], r["particle"]) for r in routes}) == len(routes) == 20
    assert len({l["vertices"] for l in layers.values()}) == 3
    routes.sort(key=lambda r: (r["inventory"], r["work"]))
    index = dict(schema=3, routes=routes, layers=layers, sha256={k: sha(v) for k, v in output.items()},
                 adapter="MC primary projectile birth + work offset, one record per selected work, channel 72AC5D68.x=1, "
                         "host scalar 0 and pocket scalar 1=age seconds, MC camera and exposure. Native phase unverified.")
    output["index.json"] = (json.dumps(index, indent=2, allow_nan=False) + "\n").encode()
    return output


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=Path)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    files = build(args.source)
    for name, payload in files.items():
        if args.check:
            if (OUT / name).read_bytes() != payload:
                raise ValueError("Stale asset " + name)
        else:
            OUT.mkdir(parents=True, exist_ok=True)
            (OUT / name).write_bytes(payload)
        print(name, len(payload), sha(payload))
