"""Check the live client receipt and summarize interleaved 50-captain samples."""
import json
import math
import statistics
import sys
from pathlib import Path

root = Path(sys.argv[1])
data = json.loads((root / "frames.json").read_bytes())
print({k:v for k,v in data.items() if k != 'samples'})
rows = data["samples"]
assert data["status"] == "complete" and not data["glErrors"] and not data["shaderPack"]
assert len(rows) == 2880 and not data["missed"]
before, after = data["beforeReload"], data["resources"]
assert after["generation"] == before["generation"] + 1
assert not after["streaming"] and not before["streaming"]
assert after["mesh"] >= before["mesh"] + 40*50
assert before["resident"] == 1 and before["uploaded"] - before["released"] == 1
assert after["resident"] == 0 and after["uploaded"] == after["released"] == before["uploaded"] + 1

def summary(values):
    values = sorted(t/1e6 for t in values)
    return {k:round(v,4) for k,v in dict(mean=statistics.mean(values),p50=statistics.median(values),
        p95=values[math.ceil(.95*len(values))-1],p99=values[math.ceil(.99*len(values))-1]).items()}

results = {}
for scene,name in enumerate(data["models"]):
    results[name] = {}
    for mesh,label in enumerate(("gecko","mesh")):
        subset = [s for s in rows if s["scene"]==scene and s["mesh"]==bool(mesh)]
        blocks = sorted({r["block"] for r in subset})
        assert blocks == ([1,2,4,7] if mesh else [0,3,5,6])
        assert all(sum(r["block"]==b for r in subset)==180 for b in blocks)
        assert all(r['entities']==50 and r['uploads']==0 and r['draws']==mesh*(50 if scene else 250) for r in subset)
        result = {"frames":len(subset),"meshDraws":subset[0]["draws"]}
        for key in ("frameNs","renderNs","captainNs","gpuSpanNs"):
            # Last frame of a scene has no consecutive measured frame boundary.
            times = [r[key] for r in subset if r[key]>0]
            if key=="gpuSpanNs" and not data["timestamps"]: continue
            assert len(times)==len(subset)-int(key=="frameNs" and mesh==1)
            result[key.removesuffix('Ns')+"Ms"] = summary(times)
            if key=="frameNs":
                result["fps"] = round(1e9/statistics.mean(times),2)
                result["blockP50Ms"] = [round(statistics.median(r[key] for r in subset if r['block']==b and r[key])/1e6,3) for b in blocks]
        results[name][label] = result
        print(name,label,result)
    try:
        from PIL import Image
        import numpy as np
    except ImportError:
        continue
    a,b = [np.asarray(Image.open(root/f"{name}-{path}.png").convert("RGB"),dtype=np.int16) for path in ("gecko","mesh")]
    delta = abs(a-b).max(axis=2)
    assert a.shape==(data["height"],data["width"],3)
    results[name]["image"] = dict(meanAbsRGB=float(abs(a-b).mean()), pixelsChanged=int((delta>0).sum()),
                                  pixelsOver8=int((delta>8).sum()),pixelsOver32=int((delta>32).sum()))
    # A submitted root can still be off camera. Check for non-sky pixels in each
    # of the 10 x 5 projected cells, excluding the HUD and screen edges.
    for path,frame in (("gecko",a),("mesh",b)):
        mask = abs(frame-frame[:,0:1]).max(axis=2)>24
        cells = [cell.mean() for strip in np.array_split(mask[int(.11*len(a)):int(.90*len(a))],5)
                 for cell in np.array_split(strip[:,int(.09*a.shape[1]):int(.91*a.shape[1])],10,axis=1)]
        results[name]["image"][path+"VisibleCells"] = sum(float(v)>.01 for v in cells)
        assert min(cells)>.01, (path,"empty cell",min(cells))
    print(results[name]["image"])
(root/"summary.json").write_text(json.dumps(results,indent=2))
