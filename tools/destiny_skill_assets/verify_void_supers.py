"""Verify source ownership and compare a real D2_VOID_SUPER_QA run to the staged files."""
from pathlib import Path
import sys, json, hashlib, struct, re

def read(path):
    return json.loads(path.read_text("utf-8-sig"))

def check(folder, log):
    assets=Path("src/main/resources/assets/destiny2mod")
    base=assets/"native_skills/void_supers"
    phases=read(base/"phase_sequences.json")["rows"]
    catalog=read(base/"catalog.json")
    emitters=read(base/"emitters.json")["works"]
    audio=read(base/"phase_audio.json")
    sounds=read(assets/"sounds.json")
    def verify_file(record,field="sha256"):
        file=assets/record["resource"].split(":")[1]
        assert hashlib.sha256(file.read_bytes()).hexdigest()==record[field],file
    def verify_catalog(node):
        if isinstance(node,list):
            for value in node:verify_catalog(value)
        elif isinstance(node,dict):
            if "resource" in node and "sha256" in node:verify_file(node)
            for value in node.values():verify_catalog(value)
    verify_catalog(catalog)
    for clip in audio["media"]:
        verify_file(clip,"ogg_sha256")
        assert audio["sound_event_prefix"]+clip["id"].lower() in sounds
    items=read(folder.parent/"void-native-field-export-20261212/conditional-key-joins.json")
    roots={x["inventory_hash"]:x["wrapper"]for x in items}
    links=read(folder.parent/"void-appearance-missing-20261212/typed-links.json")
    direct={(x["owner"],x["target"])for x in links if x["field"]=="Components"}
    admitted={(x["sequence"],x["work_index"])for x in emitters}
    source_audio={(x["sequence"],x["work"])for x in audio["works"]}
    assert len(admitted)==len(emitters) and len(source_audio)==len(audio["works"])
    from collections import Counter
    surface=read(base/"surfaces.json")["works"]
    aux=read(base/"auxiliary.json")["works"]
    visual={(w["sequence"],w["work"]):w for w in surface+aux}
    assert len(visual)==59 and len(surface)==16 and Counter(w["kind"]for w in aux)=={23:19,33:20,39:4}
    assert read(base/"emitters.json")["body_materials"]=="void_super_body_materials"
    assert {"void_super_body_materials","void_super_auxiliary"}<=catalog["parameters"].keys()
    observed=set()
    for stage in catalog["stages"]:
        samplers={row["index"] for row in stage["material_stage"]["samplers"]}
        for binding in stage["TFX"]["bindings"]:
            expr=binding["expression"]
            if expr["op"]=="sampler":
                assert expr["index"] in samplers,(stage["material"],stage["stage"],expr)
    # Work23's LUT dependencies live directly on the effect, outside material stage tables.
    luts={"%08X"%struct.unpack_from("<I",bytes.fromhex(work["original_resource"]),off)[0]
          for work in aux if work["kind"]==23 for off in (44,48)}-{"FFFFFFFF"}
    java=Path("src/main/java/com/atlanticpho/destiny2mod/client/render")
    pins=(java/"NativeSolarSourceAssets.java").read_text("utf8")+"".join(f.read_text("utf8")for f in java.glob("*Pins.java"))
    shared=dict(catalog["textures"])
    for name in sorted(set(re.findall(r"native_skills/[\w/]+/catalog.json",pins))):
        if luts<=shared.keys():break
        if not (assets/name).is_file():continue
        other=read(assets/name)
        if "CPU" in other and "stages" in other:shared.update(other["textures"])
    for tag in luts:
        texture=shared.get(tag)
        assert texture and texture["all_original_mips_preserved"],tag
        head=folder.parent/"void-appearance-missing-20261212/encoded-textures"/(tag+".header.bin")
        assert len(texture["mips"])==head.read_bytes()[45]
        assert sum(mip["upload_bytes"] for mip in texture["mips"])==texture["upload_payload"]["bytes"]
        verify_file(texture["upload_payload"])
    print("Verified screen LUTs",sorted(luts))
    supplement=folder.parent/"void-projectile-lifecycle-20261213/super-work5-surface-assets"
    for stage in catalog["stages"]:
        original=stage["source_DXBC"]
        assert hashlib.sha256(Path(original["path"]).read_bytes()).hexdigest()==original["sha256"]
    owners={}
    for row in phases:
        info=row["sequence"]
        tag=info["sequence"]
        raw=Path(info["source"]["path"]).read_bytes()
        assert hashlib.sha256(raw).hexdigest()==info["source"]["sha256"]
        for h in row["inventories"]:
            assert h not in owners and (roots[h],tag) in direct
            owners[h]=tag
        for w in info["works"]:
            key=tag,w["index"]
            assert raw[w["offset"]+28]==w["kind"]
            writer=row.get("channel_writes",{}).get(str(w["index"]))
            if writer:
                assert w["kind"]==3 and writer["group"]==w["parent"]
                assert raw[w["offset"]+104:w["offset"]+108]==bytes.fromhex(writer["key"])[::-1]
                assert struct.unpack_from("<4f",raw,writer["constant"])==(writer["value"],)*4
            child=tag=="80C3B6E8" and w["index"] in (74,77)
            assert (w["index"] not in row["timing_only"])==(key in admitted or key in source_audio or key in visual or writer is not None or child)
            assert (w["index"] in row["auxiliary_works"])==(w["kind"] in (23,33,39))
            if key in visual:
                observed.add(key)
                work=visual[key]
                assert w["kind"]==work.get("kind",5)
                data=bytes.fromhex(work["original_work"])
                assert raw[w["offset"]:w["offset"]+len(data)]==data
                resource=work.get("tag") or work["source_resource"]
                assert int(resource,16)==struct.unpack_from("<I",data,40 if w["kind"]==23 else 36)[0]
                origin=next(d/"raw"/(resource+".bin") for d in
                    [folder.parent/"void-appearance-missing-20261212",folder.parent/"void-native-field-export-20261212",supplement,supplement.parent]
                    if (d/"raw"/(resource+".bin")).exists())
                assert origin.read_bytes().hex()==(work.get("original_resource") or work["original_definition"])
                if w["kind"]==5:
                    assert row["caster_surface"] and data[32]==255
                    assert hashlib.sha256(data).hexdigest()==work["work_source"]["sha256"]
            if key in admitted:assert w["kind"]==4
            if key in source_audio:assert w["kind"]==6
    assert len(owners)==9 and len(set(owners.values()))==7
    variants={h:row["flight_inputs"]["8136C08E"] for row in phases for h in row["inventories"] if row["sequence"]["sequence"]=="80C39E81"}
    assert variants=={2722573681:[2.]*4,2722573683:[0.]*4}
    assert observed==visual.keys()
    print("Verified visual sources",Counter(w.get("kind",5)for w in visual.values()))
    previous=folder.parent/"void-super-routing-20261213"
    keys=read(previous/"extra/keys.json")
    assert {x["tag"]for x in keys["hits"]}=={"80DE108E","80DE18FD"}
    for hit in keys["hits"]:
        data=(previous/("extra/raw/"+hit["tag"]+".bin")).read_bytes()
        at=data.index(struct.pack("<I",0x80807385))
        entries=[struct.unpack_from("<10I",data,at+8+i*40) for i in range(struct.unpack_from("<I",data,at-8)[0])]
        assert [e[1]for e in entries]==[0xAF27EE11,0x8457AEC4,0x2748AA34]
    flight,=[row for row in read(assets/"native_skills/void_grenades/phase_sequences.json")["rows"]
            if row["inventory"]==1139822081 and row["phase"]=="flight"]
    from bind_void_class_and_snare import bind_snare_flight
    copy=dict(flight)
    bind_snare_flight([copy],folder.parent)
    assert flight["snare_flight"]==copy["snare_flight"]==dict(count=1,reference=-1,firstFlags=0)
    print("items",keys["count"],"inventories",len(owners),"emitters",len(admitted),"sound works",len(source_audio),"media",len(audio["media"]))
    actors=base.parent/"void_actors"
    verify_catalog(read(actors/"catalog.json"))
    actor_audio=read(actors/"phase_audio.json")
    actor_keys={(w["sequence"],w["work"]) for w in actor_audio["works"]}
    assert len(actor_keys)==len(actor_audio["works"])==13 and len(actor_audio["media"])==55
    assert not actor_audio["unresolved"] and len(actor_audio["sound_definitions"])==12
    for clip in actor_audio["media"]:
        verify_file(clip,"ogg_sha256")
        assert actor_audio["sound_event_prefix"]+clip["id"].lower() in sounds
    effects=read(actors/"phase_sequences.json")["rows"]
    particle={(w["sequence"],w["work_index"])for w in read(actors/"emitters.json")["works"]}
    auxiliary={(w["sequence"],w["work"])for w in read(actors/"auxiliary.json")["works"]}
    assert len(source_audio)==16 and len(particle)==145 and len(auxiliary)==38
    media_banks={bank['sound']:bank for bank in audio['sound_definitions']}
    ward=media_banks['80D4B30D']['nodes']['250ED230']
    assert ward['switches']=={'FCE565B9':['17942E14'],'8D366FCB':['2631255B','3E94EBD6']}
    assert ward['unresolved_switch_children']=={'8D366FCB':['3A2A3200']}
    layers=media_banks['80D4B2E4']['nodes']
    scoped={k:{c["curve"] for c in node.get("voice_curves",[]) if c.get("parameter") in ("BBE0B10F","5033FF29")}
            for k,node in layers.items()}
    assert {k:v for k,v in scoped.items() if v}=={"059B9BF7":{318713783,411054502},"06BD382E":{820168088,904340103}}
    reset=media_banks['80D4B2E4']['nodes']['11C72CD5']
    assert (reset['target'],reset['absolute_value'],reset['action_properties'])==('BBE0B10F',0,{'59':100})
    timers=[curve['time_modulator']for node in media_banks['80D4B233']['nodes'].values()
            for curve in node.get('voice_curves',[])if 'time_modulator'in curve]
    assert len(timers)==4 and all(abs(t['properties']['17']-5.32)<1e-6 for t in timers)
    for model,joint in [('80c3599e',1),('80c37d84',0)]:
        mesh,=read(actors/f'model/{model}.json')['meshes']
        vertex,=[v['tag'].lower()for v in mesh['buffers']if v['role']=='vertex0']
        vertices=(actors/f'model_buffer/{vertex}_payload.bin').read_bytes()
        assert mesh['rigid_joint']==joint and len(vertices)%24==0
        assert {r[0]for r in struct.iter_unpack('<6xh16x',vertices)}=={joint}
    assert {row['phase']for row in effects if row['inventory']==4260353953}=={'void_field','ward_base'}
    consumers={}
    for row in effects:
        tag=row["sequence"]["sequence"]
        for item in [row["inventory"]]+row["inventories"]:
            assert (item,row["phase"]) not in consumers
            consumers[item,row["phase"]]=tag
        for w in row["sequence"]["works"]:
            key=tag,w["index"]
            assert (key in particle)==(w["kind"]==4)
            assert (key in auxiliary)==(w["kind"] in (23,33,39))
            assert (key in actor_keys)==(w["kind"]==6)
            if key in actor_keys:
                binding,=(w6 for w6 in actor_audio["works"] if (w6["sequence"],w6["work"])==key)
                assert row["audio_selector"]==bytes.fromhex(binding["original112"])[104]
            if tag=="80C3A08A":assert row["contact_writes"]=={"80C3A08A":0,"80C3A1C6":1}
            writer=("local_progress"in row or "contact_writes"in row) and w["kind"]==2
            assert (w["index"] not in row["timing_only"])==(key in particle|auxiliary|actor_keys or writer),key
    assert consumers[1656118681,"flight"]=="80C369A6" and consumers[1656118682,"flight"]=="80C36B09"
    assert consumers[1656118682,"child"]=="80C36B77" and (1656118681,"child")not in consumers
    print("Actor sequences",len(effects),"bindings",len(consumers),"emitters",len(particle),"aux",len(auxiliary))
    # Verify entity references against the selected hash64 links, independently
    # of the MC route names. Both 386A entries use the same item condition.
    raw_dir=folder.parent/"void-appearance-missing-20261212/raw"
    refs={(r["owner"],r["at"]):r["target"] for r in read(folder/"links.json") if r["field"]=="hash64"}
    assert refs["80C368D4",17104]=="80A5B6E5"
    modifier=(raw_dir/"80C36992.bin").read_bytes()
    def word(data,i):return struct.unpack_from("<I",data,i)[0]
    def relative(data,i):return i+struct.unpack_from("<q",data,i)[0]
    for entry,action,target in [(6048,10128,"80A5B7BB"),(6104,10784,"80C36B8C")]:
        assert word(modifier,entry+16)==0xBD285946 and relative(modifier,entry+48)==action
        assert word(modifier,action-4)==0x80803685 and refs["80C36992",action+40]==target
    assert relative(modifier,6104+40)==10772 and word(modifier,10772)==0x9ACB8DD7
    # Named modifier, explicit namespace and actual 3849 write span.
    # Bulwark (6D699CFD) is the next entry. It is not the contact write.
    config=(folder.parents[2]/"art/abilities/d2_skills_245048_20261010/raw/80C0D76F.bin").read_bytes()
    assert hashlib.sha256(config).hexdigest()=="a99cc58fda739f69c2da22db77951a23426d7e812289e5b161469fb8cdc63b3e"
    row=relative(config,0xe8+8)+16+69*24
    assert row==1928 and struct.unpack_from("<IIQ",config,row)==(0xD8EA6377,0xB0EF8BA2,2)
    assert struct.unpack_from("<II",config,relative(config,row+16)+16)==(0xE668EB4C,0x7F4BA6E0)
    shield=(raw_dir/"80A5BB04.bin").read_bytes()
    assert (word(shield,1880),word(shield,1884))==(0x7F4BA6E0,0x142BFCE9)
    action=relative(shield,1864+48)
    assert word(shield,action-4)==0x80803849 and struct.unpack_from("<II",shield,action+32)==(1,1)
    assert struct.unpack_from("<IIf",shield,2464)==(0x7417499F,0,1.)
    assert word(shield,1936)==word(shield,2480)==0x6D699CFD
    contact,=(r for r in effects if r["sequence"]["sequence"]=="80C37DC2")
    gate=contact["sequence"]["groups"][2]["start_predicate"]
    assert gate["source_channel_index"]==2 and abs(gate["minimum"]-.0999)<1e-7
    assert contact["flight_inputs"]["7417499F"]==[0]*4
    works=contact["sequence"]["works"]
    assert works[2]["configured_duration_range"]==[.25,.25] and abs(works[5]["start"]-.033)<1e-7
    assert all(works[n]["parent"]==3 for n in (3,4,5))
    warp=(raw_dir/"80C3B5E2.bin").read_bytes()
    for at,expr in [(3584,21720),(3632,21816)]:
        assert word(warp,at+4)==0x80808630 and word(warp,at+8)==expr
        assert word(warp,relative(warp,expr+24)+16)==0x004C0042
        assert struct.unpack_from("<4f",warp,relative(warp,expr+40)+16)==(1.,)*4
        assert word(warp,relative(warp,expr+72)+48)==0x6CDEE74E
    if log is None:return
    data=log.read_text("utf8",errors="replace")
    output=Path(re.search(r"\[VoidFx\] output=([^\r\n]+)",data)[1])
    actual={(seq.upper(),int(w))for seq,w in re.findall(r"phase_work=\d+ seq=(\w+) work=(\d+)",data)}
    assert actor_keys<=actual,actor_keys-actual
    for seq,w in sorted(actor_keys):
        assert any(any(f.read_bytes()) for f in output.glob(f"{seq.lower()}-{w}-*.pcm")),(seq,w)
    print("Recorded non-silent actor Work6 samples",len(actor_keys))
    for h,tag in owners.items():
        line=next(s for s in data.splitlines()if "super="+str(h)+" paid="in s)
        assert "ok=true" in line and tag.lower()+"=[" in line,line
        files=list(output.glob(f"{h}-tick-*.png"))
        sounds=re.findall(rf"phase_work={h} seq=(\w+) work=(\d+)",data)
        # The paid body alone does not establish that the flight, recipients or child actors ran.
        sequences={s.lower() for (inv,phase),s in consumers.items() if inv==h}
        active=set(re.findall(rf"VoidSuperWork\] item={h} sequence=(\w+)",data))
        assert sequences<=active,(h,"actor not started",sequences-active)
        drawn=set(re.findall(r"(\w{8})=\[",line))
        expected=sequences-{"80c37dc2"}
        if h==4260353952:
            started=set(map(int,re.findall(r"sequence=80c37dc2 work=(\d+) kind=4",data)))
            if started:
                assert started=={3,4,5} and "80c37dc2" in drawn,started
                assert all(tag in line for tag in ("80C32E5F","80C3051E","80C30521"))
            else:assert "80c37dc2" not in drawn
        if h==1656118682:
            # One-tick Cataclysm contact ends before the source's serial 0.1s
            # wait. Assert the hit on the actual recipient and the independent
            # seeker actors, plus *absence* of the sustained Vortex field.
            profile,=[p for p in read(Path("src/main/resources/data/destiny2mod/guardian_native_super_gameplay.json"))["entries"]
                       if p["inventory_hash"]==h]
            contact,=[r["sequence"] for r in effects if r["sequence"]["sequence"]=="80C356CE"]
            wait=contact["works"][1]
            assert wait["kind"]==0 and profile["duration_ticks"]/20<wait["configured_duration_range"][0]
            assert "80c356ce" not in drawn and "80a5b9a5" in drawn
            assert re.search(r"guided nova tick=\d+ child=true actor=\d+ target=\d+",data)
            expected.remove("80c356ce")
        assert expected<=drawn,(h,"actor not drawn",expected-drawn)
        if h==1656118680:
            warp=[int(k) for k in re.findall(r"sequence=80c3b6e8 work=(\d+)",data)]
            transitions=[i for i in warp if i in (10,30,35,60,72,74,75,77,79)]
            assert transitions==[10,30,60,35,75,77,79,30,60,72,74,79],transitions
        if h in (1656118681,1656118682):
            assert ("80c3692a","39") not in sounds and ("80c3692a","24") in sounds
            assert not ({"80c36b09","80c36b77"} if h==1656118681 else {"80c369a6"})&active
        if h==4260353952:
            assert len(re.findall(r"sequence=80c37dc2 work=7 ",data))<=1,"lingering shield hit query"
        for seq,work in {2722573682:[("80c391cc","9")],4260353953:[("80c39ca1","31")],
                         4260353955:[("80c34620","47")]}.get(h,[]):
            assert sounds.count((seq,work))==1,(h,sounds)
        assert len(files)>=3 and all((s.upper(),int(w))in source_audio|actor_keys or s=="80a5b9a5" for s,w in sounds)
        sounds=[(s,w)for s,w in sounds if (s.upper(),int(w)) in source_audio]
        if h in variants:assert sounds==[("80c39e81","37" if h==2722573681 else "39")]
        events=re.findall(rf"shared_action=.*?castId=(\d+), inventoryHash={h}, phase=(\d+)",data)
        assert len(events)==2 and events[0][0]==events[1][0] and events[0][1]=="0" and events[1][1] in ("1","2"),events
        for sequence,index in sounds:
            assert any(any(f.read_bytes()) for f in output.glob(f"{sequence}-{index}-*.pcm"))
        print(h,tag,len(files),sounds)
    assert "BUILD SUCCESSFUL" in data and "[VoidFx] PASS" in data and "/ERROR]" not in data and "GL errors=0" in data
    snare=folder/"snare.log"
    if snare.exists():
        data=snare.read_text("utf8",errors="replace")
        output=Path(re.search(r"\[VoidFx\] output=([^\r\n]+)",data)[1])
        works=re.findall(r"phase_work=1139822081 seq=(\w+) work=(\d+)",data)
        assert works==[("80c3dd33","4"),("80c3dd43","5"),("80c3dd74","2")],works
        for seq,work in works:
            assert any(any(f.read_bytes())for f in output.glob(f"{seq}-{work}-*.pcm"))
        assert "BUILD SUCCESSFUL" in data and "[VoidFx] PASS" in data and "/ERROR]" not in data and "GL errors=0" in data
        print("Unparented Snare",works)

if __name__=="__main__":
    check(Path(sys.argv[1]),Path(sys.argv[2]) if len(sys.argv)>2 else None)
