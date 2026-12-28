"""Convert the fitted, individually wearable Blockbench projects to the MOD's reload format."""
import argparse
import base64
from collections import defaultdict
from io import BytesIO
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image
from wearable_cloth import cloth_panel

ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/destiny2mod"
# Actual ModelPart origins in MC pixels relative to the top of the torso.
PIVOT = {"body": (0, 0, 0), "head": (0, 0, 0), "left_arm": (5, 2, 0),
         "right_arm": (-5, 2, 0), "left_leg": (1.9, 12, 0), "right_leg": (-1.9, 12, 0)}
AXES = np.array([-1, -1, 1])
# Blockbench top left, top right, bottom right, bottom left in UV space.
CORNERS = {
    "north": [(1,1,0),(0,1,0),(0,0,0),(1,0,0)], "south": [(0,1,1),(1,1,1),(1,0,1),(0,0,1)],
    "east": [(1,1,1),(1,1,0),(1,0,0),(1,0,1)], "west": [(0,1,0),(0,1,1),(0,0,1),(0,0,0)],
    "up": [(0,1,0),(1,1,0),(1,1,1),(0,1,1)], "down": [(0,0,1),(1,0,1),(1,0,0),(0,0,0)]}
NORMAL = {"north": (0,0,-1), "south": (0,0,1), "east": (1,0,0), "west": (-1,0,0),
          "up": (0,1,0), "down": (0,-1,0)}
SLOTS = {"helmet":"helmet", "chest":"chest", "gauntlets":"gauntlets", "legs":"legs",
         "class_item":"class_item", "mark":"class_item", "cloak":"class_item", "bond":"class_item"}


def image(texture):
    return Image.open(BytesIO(base64.b64decode(texture["source"].split(",", 1)[1]))).convert("RGBA")


def materials(doc, directory, name):
    """Repack referenced UV islands losslessly with a shared color, PBR and emission layout."""
    textures = doc["textures"]
    used = sorted({f["texture"] for e in doc["elements"] for f in e["faces"].values()
                   if f.get("texture") is not None})
    configs = {g["uuid"]: g["material_config"] for g in doc["texture_groups"]}
    tiles = {}
    placements = {}
    for i in used:
        t = textures[i]
        assert t["pbr_channel"] == "color"
        sheet = image(t)
        assert sheet.size == (t["width"],t["height"])
        scale = np.array([sheet.width/t["uv_width"],sheet.height/t["uv_height"]])
        partner = next((p for p in textures if p["group"] == t["group"] and p["pbr_channel"] == "mer"), None)
        mer = image(partner) if partner else Image.new("RGB",sheet.size,tuple(configs[t["group"]]["mer_value"]))
        rectangles={tuple(f["uv"]) for e in doc["elements"] for f in e["faces"].values() if f.get("texture")==i}
        for rect in sorted(rectangles):
            endpoints=np.array(rect).reshape(2,2)*scale
            start=np.floor(endpoints.min(axis=0)).astype(int)
            end=np.maximum(start+1,np.ceil(endpoints.max(axis=0)).astype(int))
            bounds=(*start,*end)
            if min(start)<0 or end[0]>sheet.width or end[1]>sheet.height:
                raise ValueError((t["name"],rect))
            albedo=np.asarray(sheet.crop(bounds))
            values=np.asarray(mer.crop(bounds))
            glow=(values[:,:,1].astype(np.uint16)*albedo[:,:,3]//255).astype(np.uint8)
            lab=np.zeros_like(albedo)
            lab[:,:,0]=255-values[:,:,2]
            lab[:,:,1]=np.where(values[:,:,0]>=128,255,10)
            lab[:,:,3]=np.where(glow==0,255,np.minimum(glow,254))
            lit=albedo.copy()
            lit[:,:,3]=glow
            channels=np.concatenate((albedo,lab,lit),axis=2)
            # Constant rows/columns need only one texel, including material channels.
            compact=channels
            if np.all(compact==compact[:,:1]):compact=compact[:,:1]
            if np.all(compact==compact[:1]):compact=compact[:1]
            h,w=compact.shape[:2]
            key=(w,h,compact.tobytes())
            tiles.setdefault(key,compact)
            ratio=np.array([w,h])/(end-start)
            placements[i,rect]=(key,scale*ratio,start*ratio)
    area=sum((w+2)*(h+2) for w,h,_ in tiles)
    width=max(max(w+2 for w,_,_ in tiles),2**math.ceil(math.log2(math.sqrt(area))))
    x=y=row=0
    positions={}
    for key in sorted(tiles,key=lambda k:(-k[1],-k[0])):
        w,h,_=key
        if x+w+2>width:
            x=0
            y+=row
            row=0
        positions[key]=np.array([x+1,y+1])
        x+=w+2
        row=max(row,h+2)
    size=(width,y+row)
    color,spec,emission=[Image.new("RGBA",size) for _ in range(3)]
    for key,tile in tiles.items():
        pos=tuple(positions[key]-1)
        padded=np.pad(tile,((1,1),(1,1),(0,0)),mode="edge")
        for n,out in enumerate((color,spec,emission)):
            out.paste(Image.fromarray(padded[:,:,4*n:4*n+4]),pos)
    uv={face:(scale,positions[key]-start) for face,(key,scale,start) in placements.items()}
    directory.mkdir(parents=True,exist_ok=True)
    color.save(directory/(name+".png"))
    spec.save(directory/(name+"_s.png"))
    glowing = emission.getchannel("A").getbbox() is not None
    if glowing:
        emission.save(directory/(name+"_e.png"))
    return uv,np.array(size),glowing


def hierarchy(doc):
    groups = {g["uuid"]:g for g in doc["groups"]}
    def walk(nodes, ancestors):
        for node in nodes:
            if isinstance(node,str):
                yield node,ancestors
            else:
                group=groups[node["uuid"]]
                if any(group.get("rotation",[])):
                    raise ValueError("Unbaked group rotation: "+group["name"])
                yield from walk(node["children"],ancestors+[group["name"]])
    return dict(walk(doc["outliner"],[]))


def binding(path, height):
    root = path[0]
    if root == "neck":
        return "body","cowl",""
    if root not in PIVOT:
        raise ValueError(path)
    if ("robe" in path or "mark_titan_mark" in path or
            ("cape" in path and path[-1] != "cloak_mount")):
        return "body","cloth","cape" if "cape" in path else path[-1]
    if root.endswith("_arm"):
        lower = root.replace("_arm","_forearm") in path
    elif root.endswith("_leg"):
        lower = height <= 6
    else:
        lower = root == "body" and height <= 18
    return root,"lower" if lower else "upper",""


def rotation(angles):
    x,y,z=np.radians(angles)
    cx,cy,cz=np.cos([x,y,z])
    sx,sy,sz=np.sin([x,y,z])
    return np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]]) @ np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]]) @ np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])


def local(point,bone):
    return (point*AXES+[0,24,0]-PIVOT[bone])/16


def export(project, asset_root, style, sex, slot):
    doc=json.loads(project.read_bytes())
    groups=hierarchy(doc)
    texture_name=sex if slot=="gauntlets" else sex+"_"+slot
    directory=asset_root/"textures/armor"/style
    mappings,size,glow=materials(doc,directory,texture_name)
    batches=defaultdict(list)
    arms={}
    for e in doc["elements"]:
        assert e["type"]=="cube" and not e.get("inflate") and not e.get("rescale")
        lo,hi,pivot=map(np.array,(e["from"],e["to"],e["origin"]))
        rot=rotation(e.get("rotation",(0,0,0)))
        midpoint=((hi+lo)/2-pivot)@rot.T+pivot
        bone,segment,cloth=binding(groups[e["uuid"]],midpoint[1])
        if cloth=="mark_titan_mark":
            # The authored front and rear tabards share a group but hang from separate seams.
            cloth=e["name"].rsplit("_",2)[0]
        if slot=="gauntlets" and segment=="lower" and e["name"] in (
                "lower_arm_liner",bone.split("_")[0]+"_hand_core",bone.split("_")[0]+"_glove_liner",bone.split("_")[0]+"_glove"):
            center=(lo+hi)/2
            shoulder=local([center[0],22.,center[2]],bone)
            elbow=local([center[0],hi[1],center[2]],bone)
            wrist=local([center[0],lo[1]+2.,center[2]],bone)
            arms[bone]=[p.round(7).tolist() for p in (shoulder,elbow,wrist)]
        if slot=="chest" and bone.endswith("_arm") and e["name"]==bone.split("_")[0]+"_sleeve":
            center=(lo+hi)/2
            arms[bone]=[local([center[0],y,center[2]],bone).round(7).tolist() for y in (22.,lo[1],14.)]
        for face,f in e["faces"].items():
            if f.get("texture") is None:
                continue
            pts=(lo+(hi-lo)*np.array(CORNERS[face])-pivot)@rot.T+pivot
            pts=local(pts,bone)
            normal=(rot@NORMAL[face])*AXES
            u,v,U,V=f["uv"]
            uv=np.roll([[u,v],[U,v],[U,V],[u,V]],int(f.get("rotation",0))//90,axis=0)
            scale,offset=mappings[f["texture"],tuple(f["uv"])]
            uv=(uv*scale+offset)/size
            if uv.min() < -1e-7 or uv.max()>1.0000001:raise ValueError((project,face,uv))
            quad=np.column_stack((pts,uv,np.tile(normal,(4,1))))
            if np.dot(np.cross(pts[1]-pts[0],pts[2]-pts[0]),normal)<0:
                quad=quad[[0,3,2,1]]
            batches[bone,segment,cloth].append(quad)
    prefix="destiny2mod:textures/armor/"+style+"/"+texture_name
    result=dict(schema=1,texture=prefix+".png",batches=[])
    if glow:result["emissive_texture"]=prefix+"_e.png"
    if arms or slot=="gauntlets":
        assert set(arms)=={"left_arm","right_arm"},(project,arms)
        result["fp_bind"]=arms
    for (bone,segment,cloth),quads in batches.items():
        verts=np.concatenate(quads)
        batch=dict(bone=bone,segment=segment,vertices=verts.round(7).ravel().tolist())
        if cloth:
            cage,skin=cloth_panel(cloth,verts)
            result.setdefault("cloth",[]).append(cage)
            batch.update(skin)
        result["batches"].append(batch)
    out=asset_root/"armor_models"/style/sex/(slot+".json")
    out.parent.mkdir(parents=True,exist_ok=True)
    out.write_text(json.dumps(result,separators=(",",":"),allow_nan=False),encoding="utf8")


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("projects",type=Path)
    parser.add_argument("--assets",type=Path,default=ASSETS)
    args=parser.parse_args()
    for folder in sorted(args.projects.glob("*/*")):
        if folder.name not in {"male","female"}:continue
        style=folder.parent.name
        slots={}
        for p in sorted(folder.glob("*_color.bbmodel")):
            name=p.stem.removeprefix(style+"_"+folder.name+"_").removesuffix("_color").removesuffix("_fit").removesuffix("_neck")
            if name in SLOTS:
                assert SLOTS[name] not in slots
                slots[SLOTS[name]]=p
        assert set(slots)==set(SLOTS.values()),folder
        for slot,p in slots.items():
            export(p,args.assets,"techsec" if style=="techsec_titan" else style,folder.name,slot)
        print(style, folder.name, len(slots),flush=True)


if __name__=="__main__":
    main()
