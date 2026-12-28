"""Join the selected inventory item, details controller and resolved CUI measurements.
The offline layout probe provides final parent-relative bounds. No video input.
"""
import argparse,json,hashlib,struct
from pathlib import Path

SCENE=Path(__file__).resolve().parents[3]/"src/main/resources/assets/destiny2mod/native_skills/character_scene"

def read(p):
    return json.loads(p.read_text("utf-8-sig"))

def bind(source,extras,measurements,apply):
    graph=read(source/"character-child-screen-routes.json")
    route=graph["routes"]["0"]
    tree=(source/("character-child-screen-source-"+route["tree"]+".bin")).read_bytes()
    assert route["layout"]==f"{struct.unpack_from('<I',tree,28)[0]:08X}"
    extra={"weapon/"+i["requested_id"]:Path(i["itemstrings"]["file"]) for i in read(extras)}
    linked={}
    for name,row in read(SCENE/"item_tooltips.json")["items"].items():
        if not name.startswith(("weapon/","armor/")):continue
        data=extra.get(name,source/("character-item-content-"+row["source_strings"]+".bin")).read_bytes()
        assert hashlib.sha256(data).hexdigest()==row["source_strings_sha256"].lower(),name
        rel=struct.unpack_from("<q",data,0x48)[0]
        key=f"{struct.unpack_from('<I',data,0x48+rel)[0]:08X}" if rel else None
        if key==route["key"]:linked[name]=key
        elif name.startswith("weapon/"):raise ValueError((name,key))
    armor=read(measurements.with_name('armor-routes.json'))
    assert armor['route']==route and armor['reader']==graph['native_reader']
    defaults={}
    for k,v in read(SCENE/"item_tooltips.json")["items"].items():
        if not k.startswith('armor/'):continue
        r=armor['branches'][k]
        assert r['hash']==v['inventory_hash'] and r['ui']==v['source_strings'] and r['item']==v['source_item']
        assert r['sha256']==hashlib.sha256((source/('subclass-scene-'+r['item']+'.bin')).read_bytes()).hexdigest()
        if k in linked:assert r['selected']=='0x188'
        else:
            assert r['selected']=='0x148'
            defaults[k]=r['hash']
    a=read(source/"character-emote-details-source.json")
    assert a["root"]==route["layout"]
    parents=a["parents"]
    assert all(parents[str(node)]==owner for node,owner in [(26,25),(25,18),(527,5992),(497,5991),(5992,5991),(6023,580),(229,223)])
    props={(r["node"],tuple(r["path"]),r["port"]):r["value"] for r in a["props"]}
    def value(n,p,path=()):return props[n,path,p]["value"]
    def px(n,p,path=()):return round(value(n,p,path)*1080)
    assert props[26,(1024,),2]["hash"]=="341BF57B"
    b=read(measurements)
    assert b["tree_sha256"]==hashlib.sha256(tree).hexdigest()
    content=[px(5991,p) for p in (518,519,1536,1537)]
    sprites=read(SCENE.parents[1]/"sanctuary/page_sources.json")["sprites"]
    edge,=([k,v] for k,v in sprites.items() if v.get("bitmap")==props[503,(),1536]["tag"])
    assert props[504,(),1536]["tag"]==props[6025,(),1536]["tag"]=="80A9F497"
    assert value(502,524)==[0,0,0,1] and props[502,(),540]["raw_u32"]==2
    composed=read(source/'character-request-details-composed.json')
    links={(c['source']['node'],c['source']['port'],c['target']['node'],c['target']['port']) for c in composed['connections']}
    assert {(5937,3,26,0),(5937,3,26,1),(5941,3,5937,1),
            (6020,32,6027,513),(6027,516,6028,2053),(6028,0,3705,2569),(3705,2570,3699,515)}<=links
    assert px(3705,519)==px(6023,1537) and px(3711,1536)==px(604,1536)
    optics=read(measurements.with_name("inspection-lens.json"))
    overview=read(measurements.parent/"offline-inspection"/"overview-optics.json")
    assert overview["selector"]=="BDA1FA40" and overview["constant_samples"]==187
    assert optics["samples"]==193 and "80A5FC65" in optics["source"]
    result=dict(overviewOptics=overview["camera"],optics=optics["lens"],default_bindings=defaults,choiceWidth=px(3705,520),backdrop=b["backdrop"],fade=px(503,520),shade=value(502,517),
       edge="destiny2mod:sanctuary/"+edge[0],sectionTitle=b["sectionTitle"],sectionRule=b["sectionRule"],
       sectionAlpha=value(6023,517),ruleAlpha=value(6025,517),route=route,reader=graph["native_reader"],direct_bindings=linked,content=content,
       camera=b["camera"],resolution_scale=value(26,1042),title=b["title"],subtitle=b["subtitle"],
       icon=px(528,520),header=px(527,1537)+px(527,3,(529,2)),
       flavor=px(6006,521)+px(6006,3,(529,2)),left=px(5992,1536),
       group=px(6023,1537),
       socket=px(604,1536),glyph=px(605,520),inset=px(608,0,(529,2)),
       row=px(223,1537),stats=b["stats"],bar=b["bar"],number=b["number"][0],
       label=px(224,1536),power=px(522,0,(529,2)),powerHeight=px(522,1537),
       provenance={"overviewCamera":dict(path="80A9FE33 16.1026 EB9C2124 -> 80C224DC -> 80A5E789 -> 80A5E8BE -> 80A5E792 -> 80A5E8DD/80A5E78F -> 80A5E7A5",**{k:v for k,v in overview.items() if k!="camera"}),
                   "camera":"5968/16/17/18/25/26", "header":"5991/5992/527/528,529/530,531/532",
        "backdrop":"498/502/503,504; 80A9F636 left edge, 80A9F497 solid", "stat_table":"5991/497/498/505, 223/229/230/231/243/246, 223/257",
        "default":"513.0/513.2; selector 967B58..96802A; header 80DFC183+8",
        "choices":"6020:32 -> 6027:513; 6027:516 -> 6028:2053; 6028:0 -> 3705:2569; 3705:2570 -> 3699:515",
        "socket":"6022/578/579/580; 6023/6025; 603/604/605",
        "MC_adapter":"Visible slot count, grid and text flow, FIXED mesh fit, input drag and armor framing. Item-specific overrides and secondary sections unresolved.",
        "optics":"26:1026 44EE4598 -> 80C22508 -> 80A5FC5E -> 80A5FE91; default segment FFD9870A -> 80A5FE99 Work 19h -> D88F8578 -> 80A5FE92 -> 80A5FC65"})
    dst=SCENE/"inspection_layout.json"
    if apply:dst.write_bytes((json.dumps(result,ensure_ascii=False,indent=2)+"\n").encode())
    assert read(dst)==result
    print(route, len(linked), "direct bindings", len(defaults), "default bindings")
if __name__=="__main__":
    parser=argparse.ArgumentParser()
    for k in ["source","extras","measurements"]:parser.add_argument(k,type=Path)
    parser.add_argument("--apply",action="store_true")
    args=parser.parse_args()
    bind(args.source,args.extras,args.measurements,args.apply)
