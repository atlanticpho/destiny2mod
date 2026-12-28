"""Cross-check vendor action fields against raw package rows. Publish only proven UI inputs."""
import argparse, hashlib, json, struct, sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]/"weapon_pipeline"))
from hud_cui_links import decode_layout
from hud_cui_node_tree import decode_node_tree

parser=argparse.ArgumentParser()
parser.add_argument("--package",type=Path,required=True)
parser.add_argument("--research",type=Path,required=True)
args=parser.parse_args()
raw=args.package/"raw"
assets=Path(__file__).resolve().parents[2]/"src/main/resources/assets/destiny2mod/sanctuary"
sources={}
def data(tag):
    buf=(raw/(tag+".bin")).read_bytes()
    sources[tag]=hashlib.sha256(buf).hexdigest()
    return buf
def read(path):return json.loads(path.read_bytes())
def u32(b,n):return struct.unpack_from("<I",b,n)[0]
def relative(b,n):return n+struct.unpack_from("<q",b,n)[0]
def start(b,n):return relative(b,n+8)+16
def publish(path,obj):
    path.write_text(json.dumps(obj,ensure_ascii=False,separators=(",",":"))+"\n",encoding="utf8",newline="\n")

vendors=read(args.research/"vendor-api-20261210/zh-chs-DestinyVendorDefinition.json")
index=data("80AA2000")
table={u32(index,n):f"{u32(index,n+16):08X}" for n in range(start(index,8),start(index,8)+32*u32(index,8),32)}
report={"sources":sources,"vendors":{}}
for vendor in (69482069,439609089,3756955867):
    tag=table[vendor]
    b=data(tag)
    base=start(b,48)
    rows=vendors[str(vendor)]["itemList"]
    assert u32(b,8)==vendor and u32(b,48)==len(rows) and u32(b,base-8)==0x80804EB9
    timed=[]
    for idx,row in enumerate(rows):
        pos=base+idx*184
        positive,seconds=struct.unpack_from("<If",b,pos+148)
        assert idx==row["vendorItemIndex"] and u32(b,pos+96)==row["displayCategoryIndex"]
        assert (positive,seconds)==(int(row["action"]["isPositive"]),row["action"]["executeSeconds"])
        if seconds:timed.append([idx,seconds])
    report["vendors"][vendor]=dict(tag=tag,count=len(rows),timed=timed)
    if vendor==439609089:
        tech=[r for r in rows if r["displayCategoryIndex"]==3]
        assert len(tech)==75 and all(u32(b,base+r["vendorItemIndex"]*184+32)==2 for r in tech)
        report["techsec"]=dict(rows=len(tech),ids=sorted({r["itemHash"] for r in tech}),
            cached_currency_ids=sorted({c["itemHash"] for r in tech for c in r["currencies"]}),
            cached_currency_pairs=sorted({tuple((c["itemHash"],c["quantity"]) for c in r["currencies"]) for r in tech}),
            failure_indexes=sorted({i for r in tech for i in r["failureIndexes"]}),
            license_hashes=sorted({r["licenseUnlockHash"] for r in tech}),
            level_bounds=sorted({(r["minimumLevel"],r["maximumLevel"]) for r in tech}),
            verified_default_purchase_gesture=False,verified_live_price=False)
        costs={b[start(b,base+r["vendorItemIndex"]*184+32):start(b,base+r["vendorItemIndex"]*184+32)+8] for r in tech}
        report["techsec"]["currency_slots"]=[pair.hex()for pair in sorted(costs)]
graph=read(args.research/"native-dispatch/composed-selected-child-80C0E3C1.json")
links={(c["source"]["node"],c["source"]["port"],c["target"]["node"],c["target"]["port"])for c in graph["connections"]}
assert {(4736,517,4737,513),(4737,515,4733,1030),(4739,520,4737,517),(4738,520,4737,66053)}<=links
layout=decode_layout(data("80A9F6A4"))
hashes={a["port"]:a["value"]["hash"] for a in layout["assignments"] if a["node"]==16 and a["port"] in (515,516)}
assert hashes=={515:"407978BA",516:"8589BCEC"},hashes
bank=data("80A5E005")
strings=data(f"{u32(bank,24):08X}")
def parts(key):
    idx=next(i for i in range(u32(bank,8))if u32(bank,start(bank,8)+4*i)==int(key,16))
    entry=start(strings,56)+16*idx
    return [relative(strings,entry)+32*i for i in range(u32(strings,entry+8))]
colors={}
for port,key in hashes.items():
    first,separator,last=parts(key)
    assert u32(strings,first+24)==256 and u32(strings,last+24)==257
    ptr=relative(strings,separator+8)
    assert strings[ptr:ptr+3]==b" / "
    style=relative(strings,first)
    assert u32(strings,style+48)==1
    colors[str(port)]=list(struct.unpack_from("<4f",strings,style+64))
report["balance_colors"]=colors
report["string_input_tokens"]={key:f"{u32(strings,parts(key)[0]+16):08X}" for key in ("1FB27DE9","20FE7ED9","90E8E163")}
tree=decode_node_tree(data("80C0E4AA"))
assert tree["layout"]=="80C0E4A9"
parents={e["node"]:e["parent"] for e in tree["edges"]}
assert [parents[i]for i in (4217,4222,4197,4221)]==[4197,4221,4196,4196]
preview=decode_layout(data(tree["layout"]))
widgets=read(assets/"native_widgets.json")
events={}
initial=[]
for group in preview["animation_tracks"]["groups"]:
    event=group["name_hash"]
    if event not in ("869E4B9F","B5FE16A5"):continue
    tracks=[]
    for n in group["nodes"]:
        if n["node"] not in (4197,4221):continue
        t,=n["tracks"]
        assert t["property_key"]=="00000000E8D34C93" and not t["flags_raw"]
        keys=[dict(duration=x["time_word"],target=x["value"]["value"],curve=x["reference"])for x in t["keys"]]
        assert all(x["curve"] in widgets["transitions"]["curves"] for x in keys)
        tracks.append(dict(node=n["node"],property=t["property_key"],value_kind="float",flags=0,keys=keys))
        if event=="869E4B9F":initial.append(dict(node=n["node"],property=t["property_key"],value=keys[-1]["target"]))
    events[event]=tracks
assert len(events)==len(initial)==2
widgets["transitions"]["layouts"]["focus_header"]=dict(events=events,initial_values=initial)
report["header_tracks"]=events
# 80A9F799 imports the main stack and its action row separately. Do not use
# item_progress_bar_widget in the card, or the alpha loop as the action clock.
for tag in ("80C0E3C1","80A9F583","80A9F799","80A9F72A","80A9F72B","80A9F4F4"):
    data(tag)
    assert {i["source_sha256"] for i in graph["instances"] if i["source_layout"]==tag}=={sources[tag]}
assert {(3386,2053,5125,2053),(5125,18,5131,1537),(5125,17,5131,1538),
        (5125,19,5133,513),(5125,16,5134,513),(5133,2560,5134,524),(5133,2561,5135,524)}<=links
tree=decode_node_tree(data("80C0E3C2"))
parents={e["node"]:e["parent"] for e in tree["edges"]}
assert tree["layout"]=="80C0E3C1" and [parents[i] for i in (4725,5125,5131,5134,5135)]==[4829,4829,4979,5131,5131]
row=data("80A9F72B")
actions=decode_layout(row)
assert [i["layout"] for i in decode_layout(data("80A9F799"))["imports"]][2:]==["80A9F72A","80A9F72B"]
names={a["node"]:h["hash"] for a,h in zip(actions["nodes"],actions["source_name_table"])}
assert names[160]=="6DBF5809"
table=next(a["value"]["index"] for a in actions["assignments"] if a["node"]==161 and a["port"]==514)
inline=actions["inline_resources"][table]
assert inline["schema"]=="80803C7F"
palette=inline["payload_offset"]+16
assert u32(row,palette)==2 and u32(row,start(row,palette)-8)==0x80803D1F
swatches=[]
for i in range(2):
    field=start(row,palette)+112*i+48
    assert u32(row,field)==2 and u32(row,start(row,field)-8)==0x80803D27
    swatches.append([list(struct.unpack_from("<4f",row,start(row,field)+48*j+32)) for j in range(2)])
def number(node,port):
    return next(a["value"]["value"] for a in graph["assignments"] if a["node"]==node and not a["path"] and a["port"]==port)
assert number(5131,520)==number(4977,520) and number(5131,521)==number(4977,521)
events={};initial=[]
for group in actions["animation_tracks"]["groups"]:
    event=group["name_hash"]
    tracks=events[event]=[]
    for node in group["nodes"]:
        t,=node["tracks"]
        target=node["node"]+4971
        keys=[dict(duration=x["time_word"],target=x["value"]["value"],curve=x["reference"])for x in t["keys"]]
        assert all(k["curve"] in widgets["transitions"]["curves"] for k in keys)
        assert sum(k["duration"] for k in keys)==node["duration_word"]>0
        assert not keys[0]["duration"]
        tracks.append(dict(node=target,property=t["property_key"],value_kind="float",flags=t["flags_raw"],keys=keys))
        initial.append(dict(node=target,property=t["property_key"],value=keys[0]["target"]))
fill,=events["5EC663C9"]
assert fill["node"]==5135 and fill["property"]=="00000000B4AD3452" and fill["flags"]==0
assert fill["keys"][0]["target"]==0 and fill["keys"][-1]["target"]==number(5131,520)
assert {t["node"] for t in events["F463098E"]}=={5134,5135}
widgets["transitions"]["layouts"]["vendor_action"]=dict(events=events,initial_values=initial)
widgets["vendor_action"]=dict(width=number(5131,520),height=number(5131,521),
        backdrop=number(4977,524),opacity=number(4977,517),palettes=swatches)
report["vendor_action"]=dict(tracks=events,properties=widgets["vendor_action"],
        live_timing_verified=False,live_palette_selection_verified=False)
tooltip=read(assets/"vendor_learning_tooltip.json")
tooltip["properties"]["4736"]=colors
publish(assets/"native_widgets.json",widgets)
publish(assets/"vendor_learning_tooltip.json",tooltip)
(args.package/"verified.json").write_text(json.dumps(report,indent=2),encoding="utf8")
print(report["vendors"],colors)
