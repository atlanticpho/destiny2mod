"""Build an isolated development-only white-model control. Never write into production assets."""
import base64, json, hashlib
from pathlib import Path
import os
import shutil

repo = Path(__file__).resolve().parents[2]
workspace = Path(os.environ.get("DESTINY2_WORKSPACE", repo.parent / "destiny2mod-workspace"))
run = workspace / "validation/runs/captain-mesh-benchmark"
pack = run / "resourcepacks/captain-white-control"
src = repo / "src/main/resources"
model = workspace / "art/enemies/captain_white_20261217/v2/Captain_v2.bbmodel"
mapping = Path("E:/A1/fallen/blockbench_revision4/staging/captain/bone_mapping.json")
key = "captain_80a6dbf2"
path = Path("assets/destiny2mod/geo/fallen") / (key + ".geo.json")
d = json.loads(model.read_bytes())
geo = json.loads((src / path).read_bytes())
index = json.loads((src / "data/destiny2mod/fallen/variants.json").read_bytes())
# Use the fork rifle's private surface. Keep the cannon control unchanged.
texture = index[key]["textures"][4]
assert sum(texture in v["textures"] for v in index.values()) == 1
rig = geo["minecraft:geometry"][0]
bones = [b for b in rig["bones"] if not b["name"].startswith("mat_")]
assert len(bones)==77 and len(d["textures"])==1
by_name = {r["blockbench"]:"native_"+r["source"].lower() for r in json.loads(mapping.read_bytes())}
elements = {e["uuid"]:e for e in d["elements"]}
parts = {}
def visit(items,owner=None):
    for item in items:
        if isinstance(item,dict):
            assert not any(item.get("rotation",[]))
            visit(item["children"],by_name.get(item["name"],owner))
            continue
        e=elements.pop(item)
        assert e["type"]=="cube" and not e.get("inflate")
        x,y,z=e["origin"]
        a,b,c=e["rotation"]
        cube=dict(origin=[-e["to"][0],*e["from"][1:]],pivot=[-x,y,z],rotation=[-a,-b,c],
                  size=[hi-lo for hi,lo in zip(e["to"],e["from"])],uv={})
        for side,f in e["faces"].items():
            if f.get("texture") is None:continue
            assert f["texture"]==0 and not f.get("rotation")
            u,v,r,b=f["uv"]
            if side in ("up","down"):u,v,r,b=r,b,u,v
            cube["uv"][side]=dict(uv=[u,v],uv_size=[r-u,b-v])
        parts.setdefault(owner,[]).append(cube)
visit(d["outliner"])
assert not elements and set(parts)<={b["name"] for b in bones}
rig["bones"]=bones+[dict(name=f"mat_4_{i}",parent=b["name"],pivot=b["pivot"],cubes=parts[b["name"]])
                    for i,b in enumerate(bones) if b["name"] in parts]
rig["description"].update(texture_width=d["resolution"]["width"],texture_height=d["resolution"]["height"])
(pack/path).parent.mkdir(parents=True,exist_ok=True)
(pack/path).write_text(json.dumps(geo,separators=(",",":")),encoding="utf8")
png=pack/"assets/destiny2mod"/texture
png.parent.mkdir(parents=True,exist_ok=True)
png.write_bytes(base64.b64decode(d["textures"][0]["source"].split(",")[1]))
(pack/"pack.mcmeta").write_text(json.dumps({"pack":{"pack_format":34,"description":"Captain benchmark only"}}))
world = run / "saves/captain-bench"
if not (world / "level.dat").exists():
    seed = Path(os.environ.get("CAPTAIN_BENCH_LEVEL",workspace/"validation/runs/guardian-loadout-client-smoke/saves/ghost-preview/level.dat"))
    if not seed.is_file():
        raise FileNotFoundError("Set CAPTAIN_BENCH_LEVEL to a disposable 1.21.1 test world's level.dat")
    world.mkdir(parents=True,exist_ok=True)
    shutil.copyfile(seed,world/"level.dat")
(run/"options.txt").write_text('version:3955\nresourcePacks:["vanilla","mod_resources","file/captain-white-control"]\nonboardAccessibility:false\nenableVsync:false\nmaxFps:260\nrenderDistance:4\nsimulationDistance:5\npauseOnLostFocus:false\n')
print(key,len(parts),len(d["elements"]),hashlib.sha256(model.read_bytes()).hexdigest())
