"""Bind already baked collection colour atlases, keeping the entity mesh and actor."""
from scipy.spatial import cKDTree
import json, hashlib
from collections import defaultdict
import numpy as np

def load(p):
    return json.loads(p.read_text("utf-8-sig"))

def apply_atlas(converted, slug, parts, keys, texture):
    if not (converted/"material_report.json").is_file():
        return None
    report=load(converted/"material_report.json")
    plan=load(converted/"material_plan.json")
    atlas=converted/"textures/gun/uv"/(slug+".png")
    with atlas.open("rb") as f:
        identity=hashlib.file_digest(f,"sha256").hexdigest()
    if report["weapon"]!=slug or plan["weapon"]!=slug or report["files"][atlas.name]!=identity:
        raise ValueError(f"Stale colour atlas for {slug}")
    charts={row["key"]:row for row in plan["charts"] if row["part"]["render_stage"]=="GenerateGbuffer"}
    geom=load(converted/"geo_models/gun"/(slug+"_geo.json"))["minecraft:geometry"][0]
    width,height=plan["width"],plan["height"]
    if (geom["description"]["texture_width"],geom["description"]["texture_height"])!=(width,height):
        raise ValueError(f"Atlas size mismatch {slug}")
    references=defaultdict(set)
    for bone in geom["bones"]:
        if "poly_mesh" not in bone:continue
        key=bone["name"][5:].rsplit("_",1)[0].upper()
        references[key].update((u,1-v) for u,v in bone["poly_mesh"]["uvs"])
    if set(keys)!=charts.keys() or len(keys)!=len(charts):
        raise ValueError(f"Atlas coverage mismatch {slug}")
    checked=0;split=[]
    for part,key in zip(parts,keys,strict=True):
        row=charts[key]
        mesh=row["part"]
        # The bake already clipped tiled triangles at UV boundaries. Bind that
        # exact topology, preserving area and the area-weighted mesh centroid.
        if len(mesh["positions"])!=len(part["vertices"]) or not np.allclose(mesh["uv"],[[v[6],1-v[7]] for v in part["vertices"]],rtol=0,atol=1e-10):
            def moments(data):
                tri=np.array(data["vertices"])[:,:3][np.array(data["triangles"])]
                area=np.linalg.norm(np.cross(tri[:,1]-tri[:,0],tri[:,2]-tri[:,0]),axis=1)
                return np.r_[area.sum(),area@tri.mean(axis=1)]
            before=moments(part)
            lookup={n:i for i,n in enumerate(mesh["vertex_indices"])}
            part["vertices"]=[[p[1],p[2],p[0],n[1],n[2],n[0],u,1-v,-1] for p,n,(u,v) in
                              zip(mesh["positions"],mesh["normals"],mesh["uv"],strict=True)]
            part["triangles"]=[[lookup[i] for i in tri] for tri in mesh["triangles"]]
            if not np.allclose(before,moments(part),rtol=1e-6,atol=1e-7):raise ValueError((key,before,moments(part)))
            split.append(key)
        cx,cy,cw,ch=row["crop"]
        pw,ph=row["plate_size"]
        x,y,w,h=row["rect"]
        # Source model uses the top-left UV convention after MC conversion.
        # Charts are packed from bottom-left crops into top-left PNG rectangles.
        uv=np.array([v[6:8] for v in part["vertices"]])
        uv=((uv*[pw,ph]-[cx,ph-cy-ch])*[w/cw,h/ch]+[x,y])/[width,height]
        if not np.isfinite(uv).all():raise ValueError(key)
        used={i for tri in part["triangles"] for i in tri}
        actual=uv[list(used)]
        reference=np.array(list(references[key]))
        error=max(cKDTree(reference).query(actual)[0].max(),cKDTree(actual).query(reference)[0].max())
        if error>1e-7:raise ValueError((key,error))
        for v,pair in zip(part["vertices"],uv.tolist(),strict=True):
            v[6:8]=pair
        checked+=len(used)
    dest=texture(atlas)
    for part in parts:part["texture"]=dest
    return dict(sha256=identity,texture=dest,charts=keys,remapped=split,vertex_uvs=checked,size=[width,height],method=report["method"])
