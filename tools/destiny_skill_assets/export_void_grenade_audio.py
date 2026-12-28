"""Follow only the selected inventory wrappers into exported Work6 banks and WEMs."""
import argparse
import hashlib
import json
from pathlib import Path
import struct
import subprocess
import sys
import tempfile

sys.path.insert(0, str(Path(__file__).resolve().parent / "latest"))
from prepare_super_work6_audio import (ASSETS, array, component_body, parse_bank, selected_nodes,
                                       register_profile_events, write_vorbis)
import soundfile as sf

PREFIX = "native_skills.void.grenade."
DECODER = Path("E:/destiny2mod-workspace/toolchains/charm/v3.3.8/runtime/ThirdParty/vgmstream/vgmstream-cli.exe")


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def build(src, check):
    raw = {r["tag"]: r for r in read(src / "raw-assets.json")}
    def original(tag):
        p = src / raw[tag]["file"]
        assert sha(p) == raw[tag]["sha256"]
        return p

    grenades = {r["inventory_hash"] for r in read(ASSETS.parents[1] / "data/destiny2mod/guardian_native_grenade_gameplay.json")["entries"]
                if r["element"] == "void"}
    items = {r["inventory_hash"]: r["wrappers"] for r in read(src / "coverage/void-skills.json") if r["inventory_hash"] in grenades}
    nodes = {r["component"]: r["nodes"] for r in read(src / "sequence-nodes.json")}
    audio = read(src / "audio-routes.json")
    works, banks, media, inputs = [], [], {}, set()
    for item, wrappers in sorted(items.items()):
        route, = [r for r in audio if r["entity"] in wrappers and r["source_event_type"] == "SSequenceAudioEvent"]
        seq = route["component"]
        w, = [r for r in nodes[seq] if r["group"] == "work" and r["schema"] == "80806640"]
        at = w["offset"]
        blob = original(seq).read_bytes()
        assert w["start"] == 0 and w["index"] == 0 and blob[at+28] == 6
        assert not any(blob[at+96:at+104]) and not array(blob, at+40, 8)
        body, _ = component_body(blob)
        routing = body+0x248+struct.unpack_from("<q",blob,body+0x238)[0]+blob[at+104]*6
        assert blob[routing+3] == 1
        pos = body+0x258+struct.unpack_from("<q",blob,body+0x248)[0]+blob[routing+2]*16
        assert blob[pos] == 0 and blob[pos+8:pos+12].hex() == "c59d1c81"
        p, = array(blob, at+56, 72)
        off, = array(blob, p+56, 4)
        key = struct.unpack_from("<I",blob,off)[0]
        names = [f"{struct.unpack_from('<I',blob,i+8)[0]:08X}" for i in range(0,len(blob)-12,4)
                 if blob[i:i+4] == bytes.fromhex("ce958080")]
        assert names[key] == "E729F6E8" and blob[p+48:p+52].hex() == "e8f629e7"
        sound = route["sound"]
        desc = original(sound).read_bytes()
        entry, end = struct.unpack_from("<II",desc,8)
        bank = f"{struct.unpack_from('<I',desc,24)[0]:08X}"
        assert end == 0x811C9DC5
        with tempfile.TemporaryDirectory() as tmp:
            data, params, leaves = selected_nodes(parse_bank(original(bank), Path(tmp)/"bank.xml"),entry,end)
        assert data[f"{entry:08X}"]["kind"] == "CAkEvent"
        inputs.update(params)
        banks.append(dict(sound=sound,bank_version=150,binding=dict(entry_event=f"{entry:08X}",companion_event=None,bank=bank),
                          bank_sha256=sha(original(bank)),nodes=data))
        tags = {raw[m["tag"]]["source_class"]: m["tag"] for m in route["media"]}
        assert set(tags) == leaves
        for ident in leaves:
            assert media.setdefault(ident,tags[ident]) == tags[ident]
        works.append(dict(inventory_hash=item,wrapper=route["entity"],sequence=seq,work=w["index"],offset=at,
                          original112=blob[at:at+112].hex(),sound=sound,entry_event=f"{entry:08X}",companion_event="811C9DC5",
                          bound_keys=names,routes=[dict(offset=pos,kind=0,socket_name="811C9DC5")],
                          parameters=[dict(offset=p,name=names[key],bound_input=key)]))
    assert len(works) == len(grenades) == 7
    # The four common Init values are already decoded in the project's bank catalog.
    defaults = {}
    for path in (ASSETS / "native_skills").rglob("*audio*.json"):
        if path.name == "void_grenade_audio.json":
            continue
        root = read(path)
        if not isinstance(root,dict):
            continue
        for name, row in root.get("original_parameter_defaults",{}).items():
            if name in inputs:
                row = {k: row[k] for k in ("value","builtin","ramp")}
                assert defaults.setdefault(name,row) == row
    assert set(defaults) == inputs
    files = []
    for ident, tag in sorted(media.items()):
        wem = src/f"audio/{tag}.wem"
        assert sha(wem) == sha(original(tag))
        dst = ASSETS / "sounds/native_skills/void/grenade" / (ident.lower()+".ogg")
        if not check:
            dst.parent.mkdir(parents=True,exist_ok=True)
            with tempfile.TemporaryDirectory() as tmp:
                wav = Path(tmp)/"stereo.wav"
                subprocess.run([str(DECODER),"-i","-D","2","-o",str(wav),str(wem)],check=True,capture_output=True)
                samples, rate = sf.read(wav,always_2d=True)
                assert rate == 48000 and samples.shape[1] in (1,2)
                write_vorbis(dst,samples,rate)
        info = sf.info(dst)
        assert info.samplerate == 48000 and info.channels in (1,2) and info.frames == sf.info(src/f"audio/wav/{tag}.wav").frames
        files.append(dict(id=ident,resource="destiny2mod:"+dst.relative_to(ASSETS).as_posix(),
                          original_tag=tag,source_sha256=sha(wem),ogg_sha256=sha(dst)))
    profile = dict(schema=1,source_version=read(src/"manifest.json")["game_version"],work_count=len(works),
                   sound_event_prefix=PREFIX,output_channels=2,native_DSP_complete=False,
                   host_policy=dict(prepare_media=True,void_grenade_release=True,clock="MC real release, local caster"),
                   works=works,sound_definitions=banks,media=files,original_parameter_defaults=defaults)
    path = ASSETS/"native_skills/void_mesh/void_grenade_audio.json"
    if check:
        assert read(path) == profile
        registry=read(ASSETS/"sounds.json")
        for f in files:
            assert registry[PREFIX+f["id"].lower()]["sounds"] == [
                dict(name=f["resource"].replace(":sounds/",":")[:-4],stream=True)]
    else:
        path.write_bytes((json.dumps(profile,sort_keys=True,separators=(",",":"))+"\n").encode())
        register_profile_events(ASSETS,[profile])
    print(len(works),"works,",len(media),"media",sha(path))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("appearance",type=Path)
    parser.add_argument("--check",action="store_true")
    args = parser.parse_args()
    build(args.appearance,args.check)
