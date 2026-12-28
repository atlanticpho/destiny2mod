"""Offline consistency checks for equipped weapon art and the corresponding render graph."""
import argparse
from collections import Counter
import hashlib
import json
import math
from pathlib import Path
from zipfile import ZipFile


def check(names, fetch):
    def data(key):
        return json.loads(fetch(key))

    def require(ok, what):
        if not ok:
            raise ValueError(f"{name}: {what}")

    root = "assets/destiny2_gunpack/"
    totals = Counter()
    checked = set()
    for key in sorted(names):
        if not key.startswith(root + "native/") or not key.endswith("_art_switch.json"):
            continue
        name = Path(key).name.removesuffix("_art_switch.json")
        art = data(key)
        totals["profiles"] += 1
        bones = data(root + f"geo_models/gun/{name}_geo.json")["minecraft:geometry"][0]["bones"]
        mesh = {b["name"]: b for b in bones if b.get("poly_mesh")}
        require(len(mesh) == sum(bool(b.get("poly_mesh")) for b in bones), "duplicate geometry")
        pool = data(f"data/destiny2_gunpack/weapon_perk_pools/{name}.json")
        plugs = pool["trait1"] + pool["trait2"] if art["bow"] else pool["barrels"]
        require(set(art["choices"]) <= set(plugs), "choice outside socket")
        require(art["schema"] == 1 and str(art["initial"]) in art["branches"], "invalid default")
        require(all(str(i) in art["branches"] for i in art["choices"].values()), "unbound selector")
        if len(art["branches"]) > 1:
            totals["switchable"] += 1
        parts = art["parts"]
        require(set(parts) <= set(mesh), "unbound mesh")
        require(not any(k.startswith("d2art_") and k not in parts for k in mesh), "orphan alternate")
        require({h for ids in art["branches"].values() for h in ids} ==
                {v["entity"] for v in parts.values()}, "missing or orphan region")
        lens = root + f"native/{name}_lens.json"
        materials = {(bone, layer["material"]) for layer in data(lens)["layers"]
                     for bone in layer["bones"]} if lens in names else set()
        for k, part in parts.items():
            if not k.startswith("d2art_"):
                continue
            totals["alternates"] += 1
            bone = mesh[k]
            flags = bone["source_part_flags"]
            require(flags == part["viewFlags"], "visibility differs from source")
            require(bone["source_part"]["entity"] == part["entity"], "wrong entity")
            require(bone["parent"] in {b["name"] for b in bones}, "missing parent")
            if part.get("optical"):
                require("texture" not in part, "optical mask drawn twice")
                if flags & 5:
                    require((k, bone["source_part"]["material"]) in materials, "missing optical program")
                    totals["optics"] += 1
            else:
                path = "assets/" + part["texture"].replace(":", "/")
                if path not in checked:
                    require(hashlib.sha256(fetch(path)).hexdigest() == Path(path).stem, "incorrect plate")
                    checked.add(path)
        for branch, view in art.get("views", {}).items():
            totals["eyes"] += 1
            require(branch in art["branches"] and int(branch) != art["initial"], "invalid view owner")
            v = view["view"]
            require(len(v) == 16 and v[3::4] == [0, 0, 0, 1] and all(map(math.isfinite, v)), "invalid eye")
            for i in range(3):
                for j in range(3):
                    dot = sum(v[i*4+k]*v[j*4+k] for k in range(3))
                    require(abs(dot - int(i == j)) < .0001, "non-orthogonal eye")
            dolly = view.get("camera", {}).get("dolly")
            if dolly:
                totals["dolly"] += 1
                require(dolly["focus_binding"]["bone"] in {b["name"] for b in bones}, "unbound focus")
                require(len(dolly["curve_samples"]) == 1001, "invalid dolly")
    if not totals:
        raise ValueError("No art profiles discovered")
    return dict(totals, plates=len(checked))


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--jar", type=Path)
    args = cli.parse_args()
    if args.jar:
        with ZipFile(args.jar) as jar:
            print(check(set(jar.namelist()), jar.read))
    else:
        base = Path(__file__).resolve().parents[2] / "src/main/resources"
        paths = (base / "assets/destiny2_gunpack/native").glob("*.json")
        print(check({p.relative_to(base).as_posix() for p in paths}, lambda k: (base / k).read_bytes()))
