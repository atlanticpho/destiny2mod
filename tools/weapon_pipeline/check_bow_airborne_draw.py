"""Exercise real bow channels, including a held jump runner; no MC launch."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
import subprocess

HARNESS=r'''
package com.atlanticpho.destiny2mod.client.animation.statemachine;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
public final class BowAirborneDrawCheck {
 static JsonObject read(Path p)throws Exception{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}
 static ObjectAnimation animation(JsonObject all,String clip){
  var selected=all.getAsJsonObject("animations").getAsJsonObject(clip).deepCopy();selected.remove("sound_effects");
  var a=new JsonObject();a.add(clip,selected);var f=new JsonObject();f.add("animations",a);
  return BedrockAnimationReader.read(new java.io.StringReader(f.toString())).getFirst();
 }
 static double distance(float[] a,float[] b){double sum=0;for(int i=0;i<3;i++)sum+=(a[i]-b[i])*(a[i]-b[i]);return Math.sqrt(sum);}
 static float[] position(ObjectAnimation a,String bone,float time){return a.getChannels().get(bone).stream()
  .filter(c->c.type==ObjectAnimationChannel.ChannelType.TRANSLATION).findFirst().orElseThrow().getResult(time);}
 public static void main(String[] args)throws Exception {
  Path assets=Path.of(args[0]);var rows=new JsonArray();int cases=0;double minHeldDraw=Double.MAX_VALUE,maxOldHeldDraw=0;
  for(String id:List.of("814876685","3260753130","720351794")){
   var runtime=read(assets.resolve("destiny2_gunpack/native/weapon_"+id+"_runtime.json"));
   var profile=new NativeSourceProfile(new java.io.StringReader(runtime.toString()));
   var choices=profile.selectors.choices("jump",profile.inputs("jump"));
   if(choices.size()!=1)throw new AssertionError("Ambiguous jump source");String clip=choices.getFirst().animation();
   var bundle=runtime.getAsJsonObject("source_charge_controls");
   var oldBundle=bundle.deepCopy();
   for(var p:oldBundle.getAsJsonArray("plans"))if(p.getAsJsonObject().get("action").getAsString().equals("jump")){
    var layers=new JsonArray();for(var l:p.getAsJsonObject().getAsJsonArray("layers"))if(l.getAsJsonObject().get("id").getAsInt()==25)layers.add(l);
    p.getAsJsonObject().add("layers",layers);
   }
   var resources=(java.util.function.Function<String,JsonObject>)(k->{try{String[] p=k.split(":",2);return read(assets.resolve(p[0]).resolve(p[1]));}catch(Exception e){throw new RuntimeException(e);}});
   var fixed=new NativeChargeControls(bundle,resources);var old=new NativeChargeControls(oldBundle,resources);
   var all=read(assets.resolve("destiny2_gunpack/animations/weapon_"+id+"_native.animation.json"));
   var current=animation(all,clip);var previous=animation(all,clip);
   fixed.bind(current,"jump",clip);old.bind(previous,"jump",clip);
   double heldDraw=0,oldHeldDraw=0;var row=new JsonObject();row.addProperty("weapon",id);row.addProperty("selected_original_jump",clip);
   var timeRows=new JsonArray();
   for(float actionPhase:new float[]{0,.25f,.5f,.75f,1}){
    float time=current.getMaxEndTimeS()*actionPhase;fixed.begin(0,false,0);old.begin(0,false,0);
    var before=position(current,"righthand",time);var oldBefore=position(previous,"righthand",time);
    var samples=new JsonArray();
    for(float charge:new float[]{.25f,.5f,1}){
     fixed.begin(charge,false,0);old.begin(charge,false,0);
     double delta=distance(before,position(current,"righthand",time));double previousDelta=distance(oldBefore,position(previous,"righthand",time));
     if(delta<.15)throw new AssertionError("Airborne draw missing at phase "+actionPhase+" charge "+charge+" weapon "+id+": "+delta);
     var sample=new JsonObject();sample.addProperty("charge",charge);sample.addProperty("right_hand_draw_blocks",delta);sample.addProperty("previous_jump_only_blocks",previousDelta);samples.add(sample);cases++;
     if(actionPhase==1&&charge==1){heldDraw=delta;oldHeldDraw=previousDelta;}
    }
    var times=new JsonObject();times.addProperty("jump_phase",actionPhase);times.add("samples",samples);timeRows.add(times);
   }
   // Real held runners continue sampling live draw/hold input after the jump
   // clip has ended. No fixture-only pose/time replaces the production runner.
   var runner=new ObjectAnimationRunner(current);runner.hold();
   var c=current.getChannels().get("righthand").stream().filter(x->x.type==ObjectAnimationChannel.ChannelType.TRANSLATION).findFirst().orElseThrow();
   var delivered=new float[1][];c.addListener(new AnimationListener(){public void update(float[] v,boolean blend){delivered[0]=v.clone();}public float[] initialValue(){return new float[]{0,0,0};}public ObjectAnimationChannel.ChannelType getType(){return c.type;}});
   fixed.begin(0,false,1/60f);runner.update(false);var holdStart=delivered[0];
   fixed.begin(1,true,1/60f);runner.update(false);double liveHeldDelta=distance(holdStart,delivered[0]);
   if(!runner.isHolding()||liveHeldDelta<.4||fixed.samplingWitness().holdWeight()<.99f)throw new AssertionError("Held airborne runner dropped draw or full-draw layer "+id);
   minHeldDraw=Math.min(minHeldDraw,liveHeldDelta);maxOldHeldDraw=Math.max(maxOldHeldDraw,oldHeldDraw);
   row.addProperty("held_runner_draw_blocks",liveHeldDelta);row.addProperty("source_hold_weight",fixed.samplingWitness().holdWeight());row.add("action_phases",timeRows);rows.add(row);
  }
  var report=new JsonObject();report.addProperty("passed",true);report.addProperty("real_animation_charge_cases",cases);report.addProperty("minimum_held_runner_draw_blocks",minHeldDraw);report.addProperty("previous_maximum_settled_jump_only_draw_blocks",maxOldHeldDraw);report.add("weapons",rows);
  System.out.println(new Gson().toJson(report));
 }
}
'''


def main():
    repo=_project_path(Path(__file__)).resolve().parents[2]
    out=_project_path(repo/'build/bow-air-draw-reopen-20261009/java');out.mkdir(parents=True,exist_ok=True)
    src=out/'BowAirborneDrawCheck.java';src.write_text(HARNESS)
    cp=(_project_path(repo/'build/animation-system-checks/classpath.txt')).read_text().strip()
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    root=_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client')
    files=[_project_path(root/'animation/ObjectAnimation.java'),_project_path(root/'animation/ObjectAnimationChannel.java'),_project_path(root/'animation/ObjectAnimationRunner.java'),
           *[_project_path(root/'animation/statemachine'/(n+'.java')) for n in ('NativeChargeControls','NativeControlPosePlayer','NativeObjectPoseMapper','NativeSourceProfile','NativeActionSelector')]]
    classes=out/'classes';classes.mkdir(exist_ok=True)
    subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-proc:none','-cp',cp,'-d',str(classes),str(src),*map(str,files)],check=True)
    run=subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,
        'com.atlanticpho.destiny2mod.client.animation.statemachine.BowAirborneDrawCheck',str(_project_path(repo/'src/main/resources/assets'))],capture_output=True,text=True)
    if run.returncode:raise SystemExit(run.stdout+'\n'+run.stderr)
    result=json.loads(run.stdout.strip());(out/'report.json').write_text(json.dumps(result,indent=2)+'\n')
    print(json.dumps({k:v for k,v in result.items() if k!='weapons'}))


if __name__=='__main__':main()
