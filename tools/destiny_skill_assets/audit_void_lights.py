"""Check static light dependencies across exports, independent of runtime dispatch."""
import argparse
import csv
import hashlib
import json
from pathlib import Path


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def tag(blob, offset):
    return blob[offset:offset+4][::-1].hex().upper()


def audit(src, patch):
    links = read(patch / "light-compute-references.json")
    lights = {x["light"]: x for x in links["lights"]}
    nodes = {(s["component"], w["index"]): w for s in read(src / "sequence-nodes.json")
             for w in s["nodes"] if w["group"] == "work" and w["schema"] == "80806A52"}
    stages = {(m["material"], m["stage"]): (root, m)
              for root in (src, patch) for m in read(root / "material-stages.json")}
    checked = {}
    for key, row in lights.items():
        data = (src / f"raw/{key}.bin").read_bytes()
        assert hashlib.sha256(data).hexdigest() == row["source_sha256"]
        raster, compute, p0, p1 = (tag(data, i) for i in (208, 224, 232, 236))
        assert compute == row["compute_material"]
        for param in (p0, p1):
            assert (src / f"raw/{param}.bin").stat().st_size > 0
        textures, hashes = set(), []
        for mat, stage in ((raster, "Vertex"), (raster, "Pixel"), (compute, "Compute")):
            root, m = stages[mat, stage]
            program = (root / m["program"]).read_bytes()
            assert program.startswith(b"DXBC")
            hashes.append(hashlib.sha256(program).hexdigest())
            for t in m["textures"]:
                tex = t["tag"]
                path = (src / (f"encoded-textures/{tex}.dds" if t["dimension"] == "D3"
                               else f"textures/{tex}.png"))
                assert path.stat().st_size > 0, path
                textures.add(tex)
        checked[key] = [raster, compute, p0, p1, ",".join(sorted(textures)), *hashes]
    seen = set()
    for r in links["sequence_works"]:
        seq, key, i = r["sequence"], r["light"], r["work"]
        w = nodes[seq, i]
        assert w["offset"] + 36 == r["light_reference_offset"] and w["parent"] == r["parent"]
        assert tag((src / f"raw/{seq}.bin").read_bytes(), w["offset"] + 36) == key
        assert checked[key][1] == r["compute_material"]
        seen.add((seq, i))
        yield [",".join(map(str, lights[key]["inventory_hashes"])), seq, w["parent"], i,
               w["offset"] + 36, key, *checked[key], "静态依赖已核对，未接入场景光照"]
    assert len(seen) == len(links["sequence_works"])


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("appearance", type=Path)
    parser.add_argument("patch", type=Path)
    parser.add_argument("out", type=Path)
    args = parser.parse_args()
    rows = list(audit(args.appearance, args.patch))
    with args.out.open("w", encoding="utf-8-sig", newline="") as f:
        writer = csv.writer(f)
        writer.writerow("关联物品编号 序列 父组 工作项 引用偏移 灯光 光栅材质 计算材质 参数0 参数1 贴图 VS_SHA256 PS_SHA256 CS_SHA256 状态".split())
        writer.writerows(rows)
    print(len(rows), "works", len({x[5] for x in rows}), "lights", len({x[7] for x in rows}), "compute materials")
