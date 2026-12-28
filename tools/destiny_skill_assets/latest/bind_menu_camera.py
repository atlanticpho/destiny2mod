"""Bind the MC display to prepared camera samples and the expanded CUI tree."""
import argparse, json
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]/"src/main/resources/assets/destiny2mod/native_skills"
PLANES=("977EBE04","3FC9852D","08F4EAB0","EC337F4B")

def read(p):
    return json.loads(p.read_text("utf-8-sig"))

def bind(source, apply):
    graph=read(source/"subclass-page-expanded.json")
    conversion=read(source/"menu-prepared-scenes/conversion.json")
    node="8"
    while node!="2115":
        node=str(graph["parents"][node])
    assert graph["nodes"][node]["layout"]=="80C0E4A3"
    # 4 stretches over 2115, 5 recenters. The evaluated offset is zero.
    assert all(graph["props"]["4"][f"[529]:{axis}"]["raw_u32"]==4 for axis in range(2))
    jobs={}
    for path in sorted((ROOT/"subclass_scenes").glob("*/scene.json")):
        scene=read(path)
        camera=conversion["cameras"][path.parent.name]
        assert camera["source"]["sha256"]==scene["provenance"]["camera_clip"]["sha256"]
        assert camera["constant_pose_verified"] and camera["focal_length_mm"]==scene["camera"]["focal_length_mm"]
        values=[]
        for key in PLANES:
            rows=camera["named_channels"][key]
            assert len(rows)==3 and rows[0]==rows[1]==rows[2]
            values.append(rows[0][0])
        assert values==sorted(values) and values[0]>0 and values[2]<values[3]
        scene["camera"]["focus_planes"]=values
        scene["camera"]["focus_source"]={"channels":list(PLANES),"reader":"2A2DA0 +08/+0C/+10/+14",
              "MC_adapter":"Ordered depth ramps and GUI blur kernel. Original final filter unverified."}
        jobs[path]=scene
    for path,data in jobs.items():
        if apply:
            text=json.dumps(data,ensure_ascii=False,separators=(",",":"))
            path.write_bytes((text+"\n").encode())
        assert read(path)==data,path
    print(len(jobs),"camera definitions checked")

if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("source",type=Path)
    p.add_argument("--apply",action="store_true")
    args=p.parse_args()
    bind(args.source,args.apply)
