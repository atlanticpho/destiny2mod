"""Offline clip identity and real integrated-server observations for the Void roaming supers."""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/destiny2mod"


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def profiles(kind):
    rows = read(ASSETS/f"guardian_{kind}_profiles.json")["profiles"]
    return {row["context"]:row for row in rows}


def assets():
    ground = profiles("ground")
    air = profiles("airborne")
    folder = ASSETS / "guardian_animations"
    for name, token, group, crouched in (("sentinel_shield","4542380A",26,17),
                                         ("spectral_blades","05943777",37,38)):
        for key, index in ((name,group),(name+"_crouch",crouched)):
            profile = ground[key]
            src = profile["source_binding"]
            assert (src["category"],src["ground_group"]) == (token,index)
            assert src["standing"].lower() in profile["standing"]["clip"]
            assert len(profile["motion_sets"]) == len(src["motions"]) == 4
            for motion, origin in zip(profile["motion_sets"],src["motions"]):
                for cycle in motion["cycles"]:
                    assert cycle["cycle_distance_blocks"]>0 and cycle["period_ticks"]>0
                    assert any(p["tag"].lower() in cycle["clip"] for p in origin["samples"])
                    clip = read(folder/(cycle["clip"]+".json"))
                    assert clip["length_ticks"]+.001>=cycle["source_end_ticks"]
        for row in air[name]["actions"].values():
            assert read(folder/(row["clip"]+".json"))["source_sha256"]==row["source_sha256"]
    paths = list((folder/"void_roaming").glob("*.json"))
    for path in paths:
        clip = read(path)
        for bone in ("torso","leftArm","rightArm","leftLeg","rightLeg"):
            for channel in ("position","rotation","joint_rotation"):
                assert len(clip["tracks"][bone+"."+channel])>1
    idle = read(folder/"void_roaming/warp_idle.json")
    hold = read(folder/"void_roaming/warp_charge.json")
    weights = hold["source_weight"]
    assert weights["property"]=="1C64EE8B" and weights["parameter"]=="F346FFAF"
    assert weights["samples"][:1]==[0] and weights["samples"][5:]==[1]*17
    assert all(abs(v0-v1)<1e-5 for key,track in hold["tracks"].items()
               for v0,v1 in zip(track[0],idle["tracks"][key][0]))
    print("Ground, crouch, air and",len(paths),"action/hover clips verified.")


def client(log):
    text = log.read_text(encoding="utf8",errors="replace")
    assert "BUILD SUCCESSFUL" in text and "GL_INVALID" not in text
    events = re.findall(r"void state=(\d+) tick=(\d+) edge=(\w+) pose=(\S+) speed=([.\d]+) jump=([.\d]+)",text)
    folder = Path(re.search(r"\[VoidFx\] output=([^\r\n]+)",text)[1])
    for owner,actions in ((2722573682,{"SLASH","BACKHAND","UPPERCUT"}),
                          (4260353952,{"THROW","GUARD","BASH","SWEEP","FINISHER"}),
                          (1656118680,{"CHARGE","BURST"})):
        rows = [(int(t),a,p,float(s),float(j)) for h,t,a,p,s,j in events if int(h)==owner]
        assert rows
        seen = {a for _,a,p,_,_ in rows if p!="base"}
        assert actions<=seen,(owner,seen)
        if owner==1656118680:
            assert any(x.startswith("WARP_") for x in seen)
        assert rows[-1][1]=="end"
        bonuses = {2722573682:(.3,.1), 4260353952:(.36,.07), 1656118680:(.45,.06)}
        speed,jump = bonuses[owner]
        assert abs(max(x[3] for x in rows)-rows[-1][3]*(1+speed))<1e-5
        assert abs(max(x[4] for x in rows)-rows[-1][4]-jump)<1e-5
        for _,action,_,s,j in rows:
            if action in ("CHARGE","GUARD"):
                assert abs(s-rows[-1][3])<1e-5 and abs(j-rows[-1][4])<1e-5
        # Rendering may skip a game tick. Require an actual screenshot
        # at a logged, active sample of every action, not just an adjacent tick.
        evidence = {a for t,a,p,_,_ in rows if p!="base" and (folder/f"{owner}-tick-{t}.png").is_file()}
        gaps = [t for t,*_ in rows if not (folder/f"{owner}-tick-{t}.png").exists()]
        if gaps:
            print(owner,"ticks without an exact frame",gaps)
        assert actions<=evidence,(owner,actions-evidence)
        if owner==1656118680:
            assert {"WARP_LEFT","WARP_RIGHT","WARP_BACK","WARP_FORWARD"}<=evidence
        if owner==4260353952:
            assert "AIR_BASH" in evidence
        print(owner,sorted(seen),"speed",max(x[3] for x in rows),"jump",max(x[4] for x in rows),"reset",rows[-1][3:])


if __name__=="__main__":
    assets()
    for path in sys.argv[1:]:
        client(Path(path))
