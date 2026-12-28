"""Inventory the supplied sequence works separately from MC transport and QA."""
from pathlib import Path
from collections import defaultdict
import argparse
import csv
import json


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def inventory(src, assets):
    index = read(assets / "native_skills/void_mesh/index.json")
    routes = {(r["inventory"], r["sequence"], r["work"], r["particle"]) for r in index["routes"]}
    bound = set()
    sequences = {s["component"]: s["nodes"] for s in read(src / "sequence-nodes.json")}
    refs = {r["particle"]: r for r in read(src / "particle-program-references.json")}
    actors = defaultdict(set)
    for e in read(src / "asset-dependency-graph.json")["edges"]:
        if e["target"] in sequences:
            actors[e["owner"]].add(e["target"])
    for skill in read(src / "coverage/void-skills.json"):
        item = skill["inventory_hash"]
        common = [skill["name"], item, skill["item"], ",".join(r["parameter_key"] for r in skill["rows"])]
        seen = set()
        for wrapper in skill["wrappers"]:
            for seq in sorted(actors[wrapper]):
                for work in sequences[seq]:
                    for tag in work.get("particles", []):
                        k = (item, seq, work["index"], tag)
                        ref = refs[tag]
                        assert tag in skill["particle_tags"]
                        seen.add(tag)
                        if k in routes:
                            bound.add(k)
                            status = "已接 MC 主投射物，原生阶段未验证"
                        elif seq == "80C33BCE" and item in (1139822080, 1139822081):
                            status = "飞刀条件，排除"
                        else:
                            status = "有导出，未绑定到虚空投射物"
                        yield common + [wrapper, seq, work["parent"], work["index"], round(work["start"], 6),
                                        tag, ref["program"], ref["material"], status]
        for tag in sorted(set(skill["particle_tags"]) - seen):
            ref = refs[tag]
            yield common + [",".join(skill["wrappers"]), "", "", "", "", tag, ref["program"], ref["material"],
                            "间接引用，未定位直接工作项"]
        if not skill["particle_tags"]:
            yield common + [",".join(skill["wrappers"]), "", "", "", "", "", "", "",
                            "当前封装未列出粒子，另查场地、模型及共享资源"]
    assert routes == bound


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("appearance", type=Path)
    parser.add_argument("out", type=Path)
    args = parser.parse_args()
    rows = list(inventory(args.appearance, Path(__file__).resolve().parents[2] / "src/main/resources/assets/destiny2mod"))
    with args.out.open("w", encoding="utf-8-sig", newline="") as f:
        writer = csv.writer(f)
        writer.writerow("技能 物品编号 物品标签 选择键 封装 序列 父组 工作项 组内秒数 粒子 程序 材质 投射物绑定核对".split())
        writer.writerows(rows)
    print(len({r[1] for r in rows}), "items,", len(rows), "rows")
