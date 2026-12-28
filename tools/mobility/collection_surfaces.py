"""Join verified surface channels to collection geometry. Never substitute another shell's eye mesh."""
from pathlib import Path
import hashlib,json
import numpy as np
from PIL import Image
from scipy.spatial.transform import Rotation

def load(path):
    return json.loads(path.read_text("utf-8-sig"))

def light_map(converted, slug, texture):
    report=load(converted/"material_report.json")
    path=converted/"textures/gun/uv"/(slug+"_emission.png")
    if report["weapon"]!=slug or hashlib.sha256(path.read_bytes()).hexdigest()!=report["files"][path.name]:
        raise ValueError("Invalid emission atlas "+slug)
    with Image.open(path) as image:
        if not any(high for low,high in image.getextrema()[:3]):return None
    return texture(path)

def ghost_surfaces(source,parts,assets):
    catalogue=load(source/'catalog.json')['items'][0]
    manifest=load(Path(__file__).resolve().parents[2]/'docs/ghost/native_asset_manifest.json')
    directory="destiny2mod:textures/entity/ghost/"
    def layer(mesh,tex,**kwargs):
        return dict(texture=directory+tex+".png",vertices=mesh["vertices"],triangles=mesh["triangles"],**kwargs)
    if source.parent.name==str(manifest["inventory_hash"]):
        if not set(manifest["mesh_entities"]).issubset(catalogue["entities"]):raise ValueError("Unexpected generalist mesh")
        m=load(assets/'models/ghost/generalist.json')
        def compact(surface):
            indices=sorted({i for tri in surface["triangles"] for i in tri})
            lookup={n:i for i,n in enumerate(indices)}
            return dict(vertices=[m["vertices"][i] for i in indices],triangles=[[lookup[n] for n in tri] for tri in surface["triangles"]])
        parts[:]=[layer(compact(m),"generalist",emission=directory+"generalist_glow.png")]
        for row in m["layers"]:
            parts.append(layer(compact(row),row["texture"],eye=row["texture"]=="generalist_eye"))
        return
    inverse={}
    for b in load(source/'skeleton.json'):
        mat=np.eye(4);mat[:3,:3]=Rotation.from_quat(b["rotation"]).as_matrix()*b["scale"];mat[:3,3]=b["position"]
        inverse[b["index"]]=np.linalg.inv(mat)
    for entity in catalogue["entities"]:
        for p in load(source/'models'/f'{entity}.json'):
            if not p['triangles']:continue
            surface={("80CF64DF","Transparents"):"generalist_eye",("80CF64DE","Decals"):"generalist_decals"}.get((p["material"],p["render_stage"]))
            if not surface:continue
            eye=surface=="generalist_eye"
            vertices=[]
            def direction(v):
                n=inv[:3,:3]@v
                return n/np.linalg.norm(n)
            for k,(xyz,n,uv,weights) in enumerate(zip(p["positions"],p["normals"],p["uv"],p["weights"],strict=True)):
                bone,=[i for i,w in zip(weights["indices"],weights["values"]) if w]
                inv=inverse[bone]
                v=[*(inv@np.r_[xyz,1])[:3],*direction(n),uv[0],1-uv[1],bone]
                if eye:
                    tan=p['tangents'][k];v.extend([*direction(tan[:3]),tan[3]])
                if not np.isfinite(v).all():raise ValueError(entity)
                vertices.append(v)
            lookup={n:i for i,n in enumerate(p['vertex_indices'])}
            parts.append(layer(dict(vertices=vertices,triangles=[[lookup[n] for n in tri] for tri in p['triangles']]),surface,eye=eye))
