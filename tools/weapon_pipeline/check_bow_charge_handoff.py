"""Run real charge programs/channel snapshots without launching Minecraft."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
import subprocess

HARNESS = r'''
package com.atlanticpho.destiny2mod.client.animation.statemachine;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.animation.interpolator.Linear;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
public class BowChargeHandoffCheck {
 static JsonObject read(Path p){try{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}catch(Exception e){throw new RuntimeException(e);}}
 static final class Fixture extends ObjectAnimation {
  Fixture(JsonObject rig,String name){super(name);var names=new TreeSet<String>();
   for(var e:rig.getAsJsonObject("bone_names").entrySet())names.add(e.getValue().getAsString());
   names.add("lefthand");names.add("righthand");
   for(String bone:names)for(var type:ObjectAnimationChannel.ChannelType.values()){
    var c=new ObjectAnimationChannel(type);c.node=bone;c.content.keyframeTimeS=new float[]{0,3.2f};
    float[] value=switch(type){case TRANSLATION->new float[]{0,0,0};case ROTATION->new float[]{0,0,0,1};case SCALE->new float[]{1,1,1};};
    c.content.values=new float[][]{value.clone(),value.clone()};c.interpolator=new Linear();c.interpolator.compile(c.content);addChannel(c);
   }
  }
 }
 static Object frozen(ObjectAnimationChannel c,float t)throws Exception {var m=ObjectAnimationChannel.class.getDeclaredMethod("freezePose",float.class);m.setAccessible(true);return m.invoke(c,t);}
 static float[] readFrozen(Object p)throws Exception {var m=p.getClass().getDeclaredMethod("read");m.setAccessible(true);return (float[])m.invoke(p);}
 static double error(float[] a,float[] b){double max=0;for(int i=0;i<a.length;i++)max=Math.max(max,Math.abs(a[i]-b[i]));return max;}
 public static void main(String[] args)throws Exception {
  Path assets=Path.of(args[0]);int checks=0,snapshots=0;double maximum=0,liveChange=0;
  for(String id:List.of("814876685","3260753130","720351794")){
   var bundle=read(assets.resolve("destiny2_gunpack/native/weapon_"+id+"_runtime.json")).getAsJsonObject("source_charge_controls");
   var controls=new NativeChargeControls(bundle,k->{String[] p=k.split(":",2);return read(assets.resolve(p[0]).resolve(p[1]));});
   for(var p:bundle.getAsJsonArray("plans")){
    var plan=p.getAsJsonObject();var animation=new Fixture(bundle.getAsJsonObject("weapon_rig"),plan.get("base_clip").getAsString());
    controls.bind(animation,plan.get("action").getAsString(),plan.get("base_clip").getAsString());
    for(float phase:new float[]{.25f,.5f,1})for(float time:new float[]{.17f,.81f}){
     controls.begin(phase);var snapshotsByChannel=new LinkedHashMap<ObjectAnimationChannel,Object>();var expected=new LinkedHashMap<ObjectAnimationChannel,float[]>();
     for(var list:animation.getChannels().values())for(var c:list){expected.put(c,c.getResult(time));snapshotsByChannel.put(c,frozen(c,time));}
     for(float next:new float[]{0,.3f,.9f}){
      controls.begin(next);
      for(var e:snapshotsByChannel.entrySet()){
       double difference=error(readFrozen(e.getValue()),expected.get(e.getKey()));maximum=Math.max(maximum,difference);
       if(difference>2e-6)throw new AssertionError("Retired charge pose changed with next request "+id+" "+e.getKey().node+" "+difference);
       liveChange=Math.max(liveChange,error(e.getKey().getResult(time),expected.get(e.getKey())));checks++;
      }
     }
     snapshots++;
    }
   }
  }
  // Progressive/ADS samplers keep the default live-input contract.
  var rig=read(assets.resolve("destiny2_gunpack/native/weapon_814876685_runtime.json")).getAsJsonObject("source_charge_controls").getAsJsonObject("weapon_rig");
  var a=new Fixture(rig,"live");float[] live={1};a.bindPoseSampler((node,type,t,base)->{base[0]+=live[0];return base;});
  var c=a.getChannels().get("righthand").getFirst();var f=frozen(c,.3f);float before=readFrozen(f)[0];live[0]=2;
  if(Math.abs(readFrozen(f)[0]-before-1)>1e-6)throw new AssertionError("Default live sampler was frozen");
  if(liveChange<.1)throw new AssertionError("Test never exercised distinct source charge poses");
  System.out.println(new Gson().toJson(Map.of("passed",true,"native_charge_snapshot_cases",snapshots,"channel_checks",checks,
   "maximum_snapshot_error",maximum,"maximum_live_pose_change",liveChange,"default_live_sampler_preserved",true)));
 }
}
'''

def main():
    repo = _project_path(Path(__file__)).resolve().parents[2]
    out = _project_path(repo/'build/weapon-visual-repair-20261008/bow-handoff')
    out.mkdir(exist_ok=True, parents=True)
    src = out/'BowChargeHandoffCheck.java'; src.write_text(HARNESS)
    classes = out/'classes'; classes.mkdir(exist_ok=True)
    cp = (_project_path(repo/'build/animation-system-checks/classpath.txt')).read_text().strip()
    java = _project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    package = _project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client')
    files = [package/'animation/ObjectAnimation.java',package/'animation/ObjectAnimationChannel.java',
             package/'animation/statemachine/NativeChargeControls.java',package/'animation/statemachine/NativeControlPosePlayer.java',
             package/'animation/statemachine/NativeObjectPoseMapper.java',package/'input/WeaponChargeInput.java',package/'gameplay/LocalPlayerShoot.java']
    subprocess.run([str(java/'javac.exe'),'-proc:none','-cp',cp,'-d',str(classes),str(src),*map(str,files)],check=True)
    run = subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,
        'com.atlanticpho.destiny2mod.client.animation.statemachine.BowChargeHandoffCheck',str(_project_path(repo/'src/main/resources/assets'))],
        check=True,capture_output=True,text=True)
    result=json.loads(run.stdout.strip());(out/'report.json').write_text(json.dumps(result,indent=2)+'\n')
    print(json.dumps(result))

if __name__ == '__main__': main()
