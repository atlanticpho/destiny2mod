"""Compile current source predicates against typed, finite host inputs.

This does not construct an MC Player or world. The exact source method bodies
and tickFlight retirement condition are retained in the generated subject.
"""
import argparse
import hashlib
import json
import re
import subprocess
from pathlib import Path


def method(text, marker):
    start = text.index(marker)
    opening = text.index("{", start)
    depth = 1
    end = opening + 1
    while depth:
        depth += (text[end] == "{") - (text[end] == "}")
        end += 1
    return text[start:end]


def run(repo, output):
    movement = repo / "src/main/java/com/atlanticpho/destiny2mod/armor/GuardianMovementEvents.java"
    mobility = repo / "src/main/java/com/atlanticpho/destiny2mod/ability/GuardianMobility.java"
    move = movement.read_text(encoding="utf-8")
    flight = mobility.read_text(encoding="utf-8")
    start = method(move, "public static boolean canAirJump(Player p)")
    maintain = method(move, "public static boolean canMaintainAirAction(Player p)")
    eligible = method(flight, "private static boolean eligible(ServerPlayer p)") + "\n" + method(flight, "private static boolean eligible(ServerPlayer p,boolean acceptedHunterBlink)")
    tick = method(flight, "private static void tickFlight(ServerPlayer p)")
    admission = re.search(r"boolean acceptedHunterBlink=[^;]+;", tick).group()
    cancel = re.search(r"if\((!eligible\(p,acceptedHunterBlink\).+?)\)\{cancel\(p\);return;\}", tick).group(1)
    deadline = "if(age>=HunterActionRules.BLINK_TICKS)"
    assert deadline in tick and "completeHunterBlink(p,f.packet)" in tick
    java = r'''
import java.util.*;
public final class HunterBlinkMaintainBoundaryCheck {
    enum GuardianClass { HUNTER, WARLOCK, TITAN }
    enum Mode { BLINK, HIGH_JUMP, BALANCED_GLIDE }
    record Option(long inventoryHash,Mode mode){}
    record Loadout(GuardianClass guardianClass,int element){}
    static final class Key<T> { Key<T> get(){return this;} }
    static final class ModAttachmentTypes {
        static final Key<Boolean> CLASS_CHOSEN=new Key<>();
        static final Key<GuardianClass> GUARDIAN_CLASS=new Key<>();
    }
    static class Player {
        boolean grounded,alive=true,chosen=true,spectator,flying,water,lava,climb,passenger,fallFlying;
        boolean publish=true,suppressed,sleeping;Object inventoryMenu=new Object(),containerMenu=inventoryMenu,level=new Object();
        GuardianClass kind=GuardianClass.HUNTER;Loadout loadout=new Loadout(kind,1);Option selected=new Option(95544329L,Mode.BLINK);
        boolean onGround(){return grounded;}boolean isAlive(){return alive;}boolean isSpectator(){return spectator;}
        Player getAbilities(){return this;}boolean isInWaterOrBubble(){return water;}boolean isInLava(){return lava;}
        boolean onClimbable(){return climb;}boolean isPassenger(){return passenger;}boolean isFallFlying(){return fallFlying;}
        boolean isSleeping(){return sleeping;}Object serverLevel(){return level;}
        @SuppressWarnings("unchecked") <T>T getData(Key<T> key){return (T)(key==ModAttachmentTypes.CLASS_CHOSEN?Boolean.valueOf(chosen):kind);}
    }
    static final class ServerPlayer extends Player {}
    static final class GuardianPlayerInstances {static boolean canPublish(ServerPlayer p){return p.publish;}}
    static final class SourcePerkBridge {static boolean suppressed(ServerPlayer p){return p.suppressed;}}
    static final class GuardianLoadouts {static Loadout current(ServerPlayer p){return p.loadout;}}
    static final class GuardianMovementEvents {
        __START__
        __MAINTAIN__
    }
    __ELIGIBLE__
    static final class Flight {GuardianClass kind;Option option;Object level;int element=1;}
    static boolean cancelled(ServerPlayer p,Flight f){var loadout=p.loadout;var option=p.selected;
        __ADMISSION__
        return __CANCEL__;
    }
    static int checks;
    static void check(boolean actual,boolean expected,String label){checks++;if(actual!=expected)throw new AssertionError(label);}
    static ServerPlayer base(int mask){var p=new ServerPlayer();p.grounded=(mask&1)!=0;p.alive=(mask&2)==0;p.chosen=(mask&4)==0;
        p.spectator=(mask&8)!=0;p.flying=(mask&16)!=0;p.water=(mask&32)!=0;p.lava=(mask&64)!=0;p.climb=(mask&128)!=0;
        p.passenger=(mask&256)!=0;p.fallFlying=(mask&512)!=0;return p;}
    public static void main(String[] args){
        for(int mask=0;mask<1024;mask++){
            var p=base(mask);check(GuardianMovementEvents.canMaintainAirAction(p),(mask&~1)==0,"maintain_mask_"+mask);
            check(GuardianMovementEvents.canAirJump(p),mask==0,"start_mask_"+mask);
        }
        for(int mask=0;mask<32;mask++)for(boolean ground:new boolean[]{false,true})for(boolean accepted:new boolean[]{false,true}){
            var p=base(ground?1:0);p.publish=(mask&1)==0;p.suppressed=(mask&2)!=0;p.sleeping=(mask&4)!=0;
            if((mask&8)!=0)p.containerMenu=new Object();if((mask&16)!=0)p.loadout=new Loadout(GuardianClass.WARLOCK,1);
            check(eligible(p,accepted),mask==0&&(!ground||accepted),"owner_guard_"+mask+"_"+ground+"_"+accepted);
        }
        for(var kind:GuardianClass.values())for(var mode:Mode.values())for(boolean ground:new boolean[]{false,true})for(int fault=0;fault<=19;fault++){
            var p=base(ground?1:0);p.kind=kind;p.loadout=new Loadout(kind,1);p.selected=new Option(95544329L,mode);
            var f=new Flight();f.kind=kind;f.option=p.selected;f.level=p.level;
            switch(fault){case 1->p.alive=false;case 2->p.chosen=false;case 3->p.spectator=true;case 4->p.flying=true;
                case 5->p.water=true;case 6->p.lava=true;case 7->p.climb=true;case 8->p.passenger=true;case 9->p.fallFlying=true;
                case 10->p.publish=false;case 11->p.suppressed=true;case 12->p.sleeping=true;case 13->p.containerMenu=new Object();
                case 14->p.level=new Object();case 15->p.loadout=new Loadout(kind,2);
                case 16->p.loadout=new Loadout(kind==GuardianClass.HUNTER?GuardianClass.TITAN:GuardianClass.HUNTER,1);
                case 17->p.selected=null;case 18->p.selected=new Option(7,mode);case 19->p.kind=kind==GuardianClass.HUNTER?GuardianClass.TITAN:GuardianClass.HUNTER;}
            boolean continued=kind==GuardianClass.HUNTER&&mode==Mode.BLINK;
            check(cancelled(p,f),fault!=0||ground&&!continued,"flight_"+kind+"_"+mode+"_"+ground+"_"+fault);
        }
        System.out.println("HunterBlinkMaintainBoundaryCheck passed: "+checks+" exact-source predicate/retirement cases; typed host inputs, MC player/world=false.");
    }
}
'''
    for key, value in {"__START__": start, "__MAINTAIN__": maintain, "__ELIGIBLE__": eligible, "__ADMISSION__": admission, "__CANCEL__": cancel}.items():
        java = java.replace(key, value)
    output.mkdir(parents=True, exist_ok=True)
    source = output / "HunterBlinkMaintainBoundaryCheck.java"
    source.write_text(java, encoding="utf-8")
    jdk = Path("C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin")
    compile = subprocess.run([str(jdk / "javac.exe"), "--release", "21", "-encoding", "UTF-8", "-d", str(output), str(source)], capture_output=True, text=True, encoding="utf-8", errors="replace")
    (output / "compile.log").write_text(compile.stdout + compile.stderr, encoding="utf-8")
    if compile.returncode:
        raise RuntimeError(compile.stderr)
    result = subprocess.run([str(jdk / "java.exe"), "-cp", str(output), "HunterBlinkMaintainBoundaryCheck"], capture_output=True, text=True, encoding="utf-8", errors="replace")
    (output / "run.log").write_text(result.stdout + result.stderr, encoding="utf-8")
    receipt = {"compiled": True, "passed": result.returncode == 0, "source_methods_executed_verbatim_in_typed_stub_host": True,
        "actual_MC_Player_constructed": False, "actual_client_started": False,
        "sources": [{"path": str(p), "sha256": hashlib.sha256(p.read_bytes()).hexdigest()} for p in (movement, mobility)],
        "accepted_admission": admission, "retirement_condition": cancel, "deadline_14tick_unchanged": True, "stdout": result.stdout}
    (output / "result.json").write_text(json.dumps(receipt, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(result.stdout + result.stderr)
    if result.returncode:
        raise RuntimeError("Exact-source boundary check failed")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()
    run(Path(__file__).resolve().parents[3], args.output)
