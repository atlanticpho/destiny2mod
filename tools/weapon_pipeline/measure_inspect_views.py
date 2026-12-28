"""Measure MC mesh extents in the renderer's FIXED display space at asset build time."""
from pathlib import Path
import argparse
import json
import numpy as np
from scipy.spatial.transform import Rotation

ASSETS = Path(__file__).resolve().parents[2] / "src/main/resources/assets"


def read(path):
    return json.loads(path.read_text("utf8"))


def measure(display):
    namespace, key = display["model"].split(":")
    model = ASSETS / namespace / "geo_models" / (key + ".json")
    bones = {b["name"]: b for b in read(model)["minecraft:geometry"][0]["bones"]}
    fixed = bones.get("fixed")
    scales = display["transform"]["scale"]["fixed"]
    if not np.allclose(scales,scales[0]):
        raise ValueError("nonuniform display scale")
    centre = np.zeros(3)
    yaw = 0
    if fixed:
        pitch,yaw,roll = fixed.get("rotation",[0,0,0])
        if pitch or roll:
            raise ValueError("non-yaw locator")
        centre = np.array(fixed["pivot"])
        parent = bones.get(fixed.get("parent"))
        while parent:
            if any(parent.get("rotation",())):
                raise ValueError("rotated locator parent")
            parent = bones.get(parent.get("parent"))
    angle = np.deg2rad(yaw)
    c,s = np.cos(angle),np.sin(angle)
    # Inverse positioning node, centred item origin, XY flip and model units.
    transform = np.array([[-c,0,s],[0,1,0],[s,0,c]]) * (scales[0]/16.)
    lo,hi = np.full(3,np.inf),np.full(3,-np.inf)
    for bone in bones.values():
        mesh = bone.get("poly_mesh")
        if not mesh or not (bone.get("source_part_flags",1)&1):
            continue
        used = list({v[0] for face in mesh["polys"] for v in face})
        if not used:
            continue
        points = np.asarray(mesh["positions"])[used]
        parent = bone
        while parent:
            if any(parent.get("rotation",())):
                # PreparedPolyMesh inverts local Y; BedrockPart applies ZYX.
                pivot = np.array(parent["pivot"])
                angles = np.array(parent["rotation"]) * [-1,1,-1]
                points = Rotation.from_euler('xyz',angles,degrees=True).apply(points-pivot)+pivot
            parent = bones.get(parent.get("parent"))
        points = (points-centre) @ transform
        lo,hi = np.minimum(lo,points.min(0)),np.maximum(hi,points.max(0))
    if not np.all(np.isfinite(hi-lo)) or np.any(hi<=lo):
        raise ValueError("no volumetric body mesh")
    return np.concatenate([lo,hi]).tolist()


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apply',action='store_true')
    target=ASSETS/'destiny2mod/inspect_views.json'
    views=read(target)
    added=0
    failures=[]
    for path in sorted(ASSETS.glob('*/display/guns/*_display.json')):
        key=path.parents[2].name+':'+path.stem.removesuffix('_display')
        # Explicit composite extents include geometry outside the body mesh.
        if 'fitBounds' in views.get(key,{}) and 'meshBounds' not in views[key]:
            continue
        try:
            bounds=measure(read(path))
        except (KeyError,ValueError,FileNotFoundError) as exc:
            failures.append((key,str(exc)))
            continue
        views.setdefault(key,{})['fitBounds']=bounds
        views[key]['meshBounds']=True
        added+=1
    if failures:
        raise ValueError(failures)
    print('computed',added,'total',sum('fitBounds' in row for row in views.values()))
    if parser.parse_args().apply:
        target.write_bytes((json.dumps(views,indent=2,ensure_ascii=False)+'\n').encode('utf8'))

if __name__=='__main__':
    main()
