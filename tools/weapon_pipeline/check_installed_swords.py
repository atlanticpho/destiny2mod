"""Cross-check all registered swords against the installed common and client resources."""
import json
import sys
from pathlib import Path


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def audit(base):
    assets = base / "assets/destiny2_gunpack"
    data = base / "data/destiny2_gunpack"
    mod = base / "assets/destiny2mod"
    registry = {r["id"] for r in read(mod/"generated_weapons.json") if r.get("type")=="sword"}
    indexed = {p.stem for p in (data/"index/guns").glob("*.json") if read(p)["type"]=="sword"}
    if not indexed or indexed!=registry:
        raise ValueError(f"Missing or misclassified swords {indexed^registry}")
    results=[]
    for slug in sorted(registry):
        failures=[]
        def check(ok, message):
            if not ok: failures.append(message)
        for rel in (f"index/guns/{slug}.json",f"data/guns/{slug}_data.json"):
            check(read(data/rel)==read(assets/rel), "client/server mismatch "+rel)
        display=read(assets/f"display/guns/{slug}_display.json")
        check(display.get("state_machine")=="destiny2_gunpack:source_sword_state_machine","wrong controller")
        for key,directory,suffix in [("model","geo_models",".json"),("texture","textures",".png"),("slot","textures",".png")]:
            ns,path=display[key].split(":")
            check((base/"assets"/ns/directory/(path+suffix)).exists(),key+" missing")
        gun=read(data/f"data/guns/{slug}_data.json")
        profile=gun["source_sword"]
        check(profile["runtime_enabled"] and profile["third_person"],"inactive profile")
        check(profile["grip_policy"]=="mc_palm_grip_v1","palm policy")
        check(gun["ammo_amount"]>0 and gun["bullet"]["speed"]==0,"melee contract")
        guard=profile["guard"]
        clips={profile["idle_clip"],guard["clip"],guard["enter_clip"],guard["exit_clip"]}
        for group in profile.get("locomotion",{}).get("motion_sets",[]):
            for sample in group["samples"]:clips.add(sample["clip"])
        windows=0
        late=[]
        for key,action in profile["actions"].items():
            clips.add(action["clip"])
            if not action.get("projectile_action"):
                contacts=action["contacts"]
                check(contacts and all(len(x["sweep"])==4 and 0<=x["time_seconds"]<=action["duration_seconds"] and x["damage"]>0 for x in contacts),key+" contacts")
            for follow in action.get("follow_ups",[]):
                windows+=1
                check(follow["next_action"] in profile["chains"][follow["next_chain"]],key+" window")
                check(0<=follow["accept_start_seconds"]<=follow["accept_end_seconds"],key+" invalid input interval")
                if follow["accept_end_seconds"]>action["duration_seconds"]:
                    late.append(dict(action=key,window=follow["source_window"],end=follow["accept_end_seconds"],duration=action["duration_seconds"]))
                    check(follow["transition_seconds"]<=action["duration_seconds"],key+" transition after playback")
        for clip in clips:
            file=mod/"guardian_animations/swords"/(clip.removeprefix("native.")+".json")
            if not file.exists():
                failures.append("missing "+clip)
                continue
            obj=read(file)
            check({"rightArm.rotation","weapon.rotation","rightArm.joint_rotation"}<=obj["tracks"].keys(),clip+" missing grip tracks")
            check(obj.get("source_clip","").lower()==file.stem,clip+" source tag")
        results.append(dict(id=slug,actions=len(profile["actions"]),clips=len(clips),follow_ups=windows,windows_after_playback=late,failures=failures))
    return results


if __name__=="__main__":
    results=audit(Path(sys.argv[1]))
    print(json.dumps(results,indent=2))
    sys.exit(int(any(r["failures"] for r in results)))
