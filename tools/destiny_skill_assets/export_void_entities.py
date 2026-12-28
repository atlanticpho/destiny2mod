"""Trace inline entities, not the item wrapper's cast particles, to each mesh."""
import argparse
import csv
from collections import defaultdict
from io import StringIO
import json
from pathlib import Path
import re
import numpy as np
from PIL import Image
from export_void_mesh_layers import ASSETS, read, sha


def generate(src, patch):
    assets = ASSETS / "assets/destiny2mod"
    catalogue = assets / "guardian_grenade_projectiles.json"
    data = read(catalogue)
    original = [r for r in data["bindings"] if "void_reference" not in r]
    data["bindings"] = original.copy()
    surfaces = {r["model"]: r for r in original if not r["derived"]}
    edges = defaultdict(list)
    for x in read(patch / "typed-links.json"):
        edges[x["owner"]].append((x["target"], x["field"]))

    def single(owner, field):
        result, = [x for x, f in edges[owner] if f == field]
        return result

    sequences = {s["component"]: {(n["group"], n["index"]): n for n in s["nodes"]}
                 for s in read(patch / "actor-owned-sequences.json")}
    rows = StringIO(newline="")
    writer = csv.writer(rows)
    writer.writerow("技能 物品编号 封装 组件 引用偏移 引用64 实体 模型 主材质 弹体绑定 序列 工作项 偏移 粒子 程序 粒子材质 父组 父组名哈希 开始秒 时长范围秒 粒子状态".split())
    plan = read(patch / "grenade-inline-entity-plan.json")["rows"]
    references = read(patch / "grenade-inline-entity-references.json")
    trace = StringIO(newline="")
    calls = defaultdict(list)
    for call in read(patch / "actor-continuation-references.json"):
        calls[call["owner"]].append(call)
    walk = csv.writer(trace)
    walk.writerow("技能 物品编号 引用链 来源组件 引用类型 工作项 偏移 引用64 后续实体 粒子序列 粒子 程序 材质 阶段".split())
    visited = set()
    phases = defaultdict(list)
    for binding in read(assets / "native_skills/void_grenades/phase_sequences.json")["rows"]:
        phases[binding["inventory"], binding["sequence"]["sequence"]].append(binding["phase"])

    def status_for(item, seq):
        roles = phases.get((item, seq))
        if roles:
            return "MC 序列已绑定 " + "/".join(roles) + "，原版选支未验证"
        return "实体引用已核对，未确认触发条件"

    def follow(skill, chain):
        for component, kind in edges[chain[-1]]:
            if kind != "Components":
                continue
            for call in calls[component]:
                offset = call["reference_offset"]
                visited.add((component, offset))
                raw = (patch / f"raw/{component}.bin").read_bytes()
                assert sha(raw) == call["owner_sha256"]
                assert raw[offset:offset+16].hex() == call["raw16_hex"]
                child = call["entity"]
                assert any(k == child and f.endswith(f"reference16@{offset}") for k, f in edges[component])
                base = [skill["name"], skill["inventory_hash"], " → ".join(chain), component,
                        call["schema"], call.get("work_index", ""), offset, call["hash64"], child]
                entries = []
                for seq, f in edges[child]:
                    if f == "Components":
                        for tag, ref in edges[seq]:
                            if ref.endswith("ParticleSystem.Hash"):
                                entries.append([seq, tag, single(tag, "particle.emitter_program@0"),
                                                single(tag, "80806920.UnkMat.Hash")])
                for row in entries or [[""]*4]:
                    walk.writerow(base + row + [status_for(skill["inventory_hash"], row[0])])
                if child not in chain:
                    follow(skill, chain + [child])

    for skill in plan:
        item = skill["inventory_hash"]
        owner, = skill["owners"]
        source = (src / ("raw/" + owner["component"] + ".bin")).read_bytes()
        assert sha(source) == owner["sha256"]
        for ref in owner["references"]:
            offset = ref["reference_offset"]
            link, = [x for x in references if x["inventory_hash"] == item and x["reference_offset"] == offset]
            assert link["owner"] == owner["component"] and link["wrapper"] == skill["wrapper"]
            assert link["hash64"] == ref["hash64"] == source[offset+8:offset+16][::-1].hex().upper()
            assert source[offset:offset+16].hex() == link["raw16_hex"]
            entity = link["entity"]
            assert entity == single(link["owner"], f'80803647.03127261.reference16@{offset}')
            follow(skill, [entity])
            model = single(entity, "Model")
            assert any((model, "component.body.Model.Hash") in edges[c] for c, f in edges[entity] if f == "Components")
            mat = single(model, "80806F07.Meshes[0].Parts[0].Material.Hash")
            status = "第二引用未定阶段"
            # MC attaches the first entity to its primary projectile only. The
            # transparent procedural model is not a rigid sampled surface.
            if offset == ref["field_root"] + 104:
                if model == "80C308CB":
                    status = "透明程序材质未接"
                else:
                    surface = surfaces[model]
                    texture = single(mat, "80806DAA.Pixel.Value.Textures[0].Texture.Hash")
                    assert mat == surface["material"]
                    assert Path(surface["texture"]).stem.upper() == texture
                    assert Path(surface["mesh"]).stem.upper() == model
                    model_path = patch / f"models/{entity}.json"
                    obj = read(model_path)
                    assert obj["model"] == model
                    part = obj["parts"][0]
                    assert part["material"] == mat
                    geom, = read(assets / surface["mesh"].split(":")[1])["minecraft:geometry"]
                    bone, = geom["bones"]
                    poly = bone["poly_mesh"]
                    for key, scale in (("positions", 16), ("normals", 1)):
                        converted = np.asarray(part[key])[:, [1, 2, 0]] * [scale, scale, -scale]
                        assert np.array_equal(converted, poly[key])
                    assert part["uv"] == poly["uvs"]
                    lookup = {v: i for i, v in enumerate(part["vertex_indices"])}
                    assert [[[lookup[i]] * 3 for i in t] for t in part["triangles"]] == poly["polys"]
                    png = patch / f"textures/{texture}.png"
                    with Image.open(png) as raw, Image.open(assets / surface["texture"].split(":")[1]) as packed:
                        assert np.array_equal(np.asarray(raw.convert("RGB")), np.asarray(packed.convert("RGB")))
                        assert packed.convert("RGBA").getchannel("A").getextrema() == (255, 255)
                    # Re-export can change JSON key order. Fingerprint the actual
                    # model part used here, independent of file formatting.
                    payload = {k: part[k] for k in ("positions", "normals", "uv", "vertex_indices", "triangles", "material")}
                    canonical = json.dumps(payload, sort_keys=True, separators=(",", ":")).encode()
                    proof = dict(source_part_sha256=sha(canonical), source_png_sha256=sha(png.read_bytes()),
                                 surface="part 0, RGB opaque", owner=link["owner"], offset=offset, hash64=link["hash64"], wrapper=skill["wrapper"],
                                 owner_sha256=owner["sha256"], phase="MC primary flight", native_phase_verified=False)
                    for key in ("mesh", "texture"):
                        proof[key+"_sha256"] = sha((assets / surface[key].split(":")[1]).read_bytes())
                    data["bindings"].append(dict(inventory_hash=item, derived=False, entity=entity, model=model,
                                                 material=mat, mesh=surface["mesh"], texture=surface["texture"],
                                                 void_reference=proof))
                    status = "MC 主弹体，阶段未验证"
            base = [skill["name"], item, skill["wrapper"], link["owner"], offset, link["hash64"], entity, model, mat, status]
            particles = []
            for seq, kind in edges[entity]:
                if kind != "Components":
                    continue
                for tag, field in edges[seq]:
                    if not field.endswith("ParticleSystem.Hash"):
                        continue
                    work, loc = re.search(r"Array2\[(\d+)\].Unk10@(\d+)", field).groups()
                    nodes = sequences[seq]
                    w = nodes["work", int(work)]
                    assert w["offset"] == int(loc) and tag in w["particle_references"]
                    group = nodes["group", w["parent"]]
                    particles.append([seq, work, loc, tag, single(tag, "particle.emitter_program@0"),
                                      single(tag, "80806920.UnkMat.Hash"), w["parent"], group["name_hash"],
                                      round(w["start"], 6), ",".join(str(round(t, 6)) for t in w["configured_duration_range"]),
                                      status_for(item, seq)])
            for entry in particles or [[""]*11]:
                writer.writerow(base + entry)
    assert len(data["bindings"]) - len(original) == 5
    assert len(visited) == sum(map(len, calls.values()))
    # Cross-check both paths against the particle header. An absent compute
    # stage has the actual FFFFFFFF sentinel, not a missing decoded program.
    particles = StringIO(newline="")
    header = csv.writer(particles)
    header.writerow("粒子 CPU程序 出生计算 更新计算 准备计算 光栅材质 静态引用来源 原始定义SHA256".split())
    direct = {row[13] for row in list(csv.reader(StringIO(rows.getvalue())))[1:] if row[13]}
    indirect = {row[10] for row in list(csv.reader(StringIO(trace.getvalue())))[1:] if row[10]}
    inputs = read(patch / "particle-inputs.json")
    assert direct | indirect == {x["particle"] for x in inputs}
    programs = {(x["material"], x["stage"]): x for x in read(patch / "material-stages.json")}
    for x in sorted(inputs, key=lambda x: x["particle"]):
        tag = x["particle"]
        blob = Path(x["source"]["file"]).read_bytes()
        assert sha(blob) == x["source"]["sha256"]
        assert [d["offset"] for d in x["dependencies"]] == [0, 8, 12, 20, 24]
        values = [blob[i:i+4][::-1].hex().upper() for i in (0, 8, 12, 20, 24)]
        assert values == [d["tag"] for d in x["dependencies"]]
        assert values[0] == single(tag, "particle.emitter_program@0")
        assert values[4] == single(tag, "80806920.UnkMat.Hash")
        for material, kind in [*((m, "Compute") for m in values[1:4] if m != "FFFFFFFF"),
                               (values[4], "Pixel"), (values[4], "Vertex")]:
            assert (patch / programs[material, kind]["program"]).stat().st_size > 0
        role = "两者共用" if tag in direct & indirect else "直接实体" if tag in direct else "后续实体"
        header.writerow([tag, *values, role, sha(blob)])
    # The normal maps are linear BC7 slot 1, distinct from slot 0 sRGB.
    normals = {}
    child, = [r for r in original if r["derived"] and r["model"] == "80C3671C"]
    part = read(patch / "models/80C30498.json")["parts"][0]
    poly = read(assets / child["mesh"].split(":")[1])["minecraft:geometry"][0]["bones"][0]["poly_mesh"]
    assert part["material"] == child["material"] and part["uv"] == poly["uvs"]
    assert np.array_equal(np.asarray(part["positions"])[:, [1, 2, 0]] * [16, 16, -16], poly["positions"])
    proof = dict(phase="MC scatter child", native_phase_verified=False, entities=["80C30498", "80C3049A"])
    for key in ("mesh", "texture"):
        proof[key+"_sha256"] = sha((assets / child[key].split(":")[1]).read_bytes())
    data["bindings"].append(dict(child, inventory_hash=1514173218, entity="80C30498", void_reference=proof))
    for row in data["bindings"]:
        if "void_reference" not in row:
            continue
        stage = programs[row["material"], "Pixel"]
        assert stage["shader"] == "80C3A1A2"
        normal, = [x["tag"] for x in stage["textures"] if x["slot"] == 1 and not x["srgb"]]
        path = f"native_skills/void_grenades/normal/{normal.lower()}.png"
        blob = (patch / f"textures/{normal}.png").read_bytes()
        normals[assets / path] = blob
        row["normal"] = "destiny2mod:" + path
        row["void_reference"]["normal_sha256"] = sha(blob)
    return {**normals, ASSETS.parents[2] / "docs/VOID_PARTICLE_INPUTS.csv": particles.getvalue().encode("utf-8-sig"),
            ASSETS.parents[2] / "docs/VOID_ENTITY_CONTINUATIONS.csv": trace.getvalue().encode("utf-8-sig"),
            catalogue: (json.dumps(data, indent=2)+"\n").encode(),
            ASSETS.parents[2] / "docs/VOID_ENTITY_WORK.csv": rows.getvalue().encode("utf-8-sig")}


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("appearance", type=Path)
    parser.add_argument("patch", type=Path)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    for path, data in generate(args.appearance, args.patch).items():
        if args.check:
            assert path.read_bytes() == data
        else:
            path.parent.mkdir(exist_ok=True, parents=True)
            path.write_bytes(data)
        print(path, sha(data))
