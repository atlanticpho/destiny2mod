"""Verify the bash object against the supplied field and appearance exports."""
import argparse
from pathlib import Path
import numpy as np
from export_void_mesh_layers import ASSETS, read, sha, json


def build(appearance, fields):
    assets = ASSETS / "assets/destiny2mod"
    item, = [r for r in read(appearance / "coverage/void-skills.json") if r["inventory_hash"] == 4220332375]
    assert "80C37AB7" in item["wrappers"]
    assert any(r["owner"] == "80C37AB7" and r["target"] == "80C37AB6"
               for r in read(appearance / "asset-dependency-graph.json")["edges"])
    record = (appearance / "raw/80C37AB6.bin").read_bytes()
    hashes = {r["hash64"]: r["target"] for r in read(fields / "resolved64.json")}
    offsets = []
    for r in read(fields / "opaque-reference-candidates.json"):
        if r["owner"] == "80C37AB6" and r["opaque_type"] == "808038E7" and hashes.get(r["hash64"]) == "80C3813B":
            i = r["offset"]
            assert record[i:i+16].hex() == r["raw16_hex"]
            assert record[i+8:i+16][::-1].hex().upper() == r["hash64"]
            offsets.append(i)
    assert sorted(offsets) == [25352, 26904, 28504, 29992]
    local = read(fields / "models-local-indices/80C3813B.json")
    model = fields / local["source"]
    assert sha(model.read_bytes()) == local["source_sha256"]
    part, = read(model)["parts"]
    mesh = "skill_meshes/sentinel_shield.json"
    bone, = read(assets / mesh)["minecraft:geometry"][0]["bones"]
    poly = bone["poly_mesh"]
    for name, scale in (("positions", 16), ("normals", 1)):
        data = np.array(part[name])[:, [1, 2, 0]] * [scale, scale, -scale]
        assert np.max(abs(data - poly[name])) < 1e-7
    assert part["uv"] == poly["uvs"]
    assert [[[i, i, i] for i in tri] for tri in local["parts"][0]["local_triangles"]] == poly["polys"]
    ps, = [s for s in read(fields / "material-stages.json")
           if s["stage"] == "Pixel" and s["material"] == part["material"]]
    assert part["material"] == "80C333C7"
    stages = {r["stage"]: sha((fields / r["program"]).read_bytes())
              for r in read(fields / "material-stages.json") if r["material"] == part["material"]}
    assert stages == {"Vertex": "b2125e3c0fa292771f6fef8ac943f58b973777828ee1ab7853de7a0375016482",
                      "Pixel": "273437a8d1baf02cd89e79070eb26aecc862126d131adb0befdf67f1b9f093c0"}
    assert ps["constants"][2:5] == [[2, 2, 2, 0], [.04000002, .22315773, .9925332, 0],
                                     [1.9921875, -1, .39999998, 0]]
    assert [(x["slot"], x["tag"], x["srgb"]) for x in ps["textures"]] == [
        (0, "80C38165", True), (1, "80C38162", False), (2, "80C38166", False)]
    images, maps = {}, {}
    for key, row in zip(("texture", "control", "normal"), ps["textures"], strict=True):
        image = (fields / ("textures/" + row["tag"] + ".png")).read_bytes()
        texture = "textures/skill_meshes/" + row["tag"].lower() + ".png"
        images[assets / texture] = image
        maps[key] = "destiny2mod:" + texture
        maps[key + "_sha256"] = sha(image)
    clip = "native_245048_shield_bash_a964"
    body = assets / f"guardian_animations/{clip}.json"
    assert read(body)["source_clip"] == "80A8A964" and read(body)["inventory_hash"] == item["inventory_hash"]
    result = dict(schema=2, inventory=item["inventory_hash"], clip=clip, body_sha256=sha(body.read_bytes()),
                  owner="80C37AB6", offsets=offsets, source_model=model.stem, source_sha256=local["source_sha256"],
                  material=part["material"], mesh="destiny2mod:" + mesh, mesh_sha256=sha((assets / mesh).read_bytes()),
                  program_sha256=stages, **maps,
                  adapter="MC left forearm during active third-person body clip. Native socket and visibility unverified.")
    return {**images, assets / "native_skills/void_mesh/bash.json":
            (json.dumps(result, indent=2) + "\n").encode()}


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("appearance", type=Path)
    parser.add_argument("fields", type=Path)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    for path, data in build(args.appearance, args.fields).items():
        if args.check:
            assert path.read_bytes() == data
        else:
            path.write_bytes(data)
        print(path.name, sha(data))
