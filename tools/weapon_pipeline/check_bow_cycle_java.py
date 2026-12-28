"""Run owned bow lifecycle source samplers without claiming in-game acceptance."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
import subprocess
from check_bow_charge_handoff import HARNESS

EXTRA = r'''
  int holdFrames=0,nockPlans=0,jumpPlans=0;double clockError=0;float largestHoldPhase=0;
  for(String id:List.of("814876685","3260753130","720351794")){
   var runtime=read(assets.resolve("destiny2_gunpack/native/weapon_"+id+"_runtime.json"));
   var bundle=runtime.getAsJsonObject("source_charge_controls");
   var controls=new NativeChargeControls(bundle,k->{String[] p=k.split(":",2);return read(assets.resolve(p[0]).resolve(p[1]));});
   JsonObject idle=null,jump=null;
   for(var row:bundle.getAsJsonArray("plans")){
    var plan=row.getAsJsonObject();String action=plan.get("action").getAsString();
    if(action.equals("iron_sight_idle"))idle=plan;
    if(action.equals("jump"))jump=plan;
    if(action.equals("reload_full")||action.equals("reload_empty")){
     String clip=plan.get("base_clip").getAsString();
     String ads=runtime.getAsJsonObject("mc_ads_reload_clips").get("native."+clip.toLowerCase()).getAsString();
     if(!ads.equals("native.80a8a20b"))throw new AssertionError("Owned ADS nock missing "+id);
     var animation=new Fixture(bundle.getAsJsonObject("weapon_rig"),clip);
     controls.bind(animation,action,clip,ads,()->1);controls.begin(.6f);
     animation.getChannels().get("righthand").getFirst().getResult(.3f);
     var witness=controls.samplingWitness();
     if(!witness.action().equals(action)||!witness.adsClip().equals(ads)||witness.adsWeight()!=1)
      throw new AssertionError("Nock did not consume actual ADS plan "+id);
     nockPlans++;
    }
   }
   var holdLayer=idle.getAsJsonArray("layers").asList().stream().map(JsonElement::getAsJsonObject)
    .filter(row->row.getAsJsonObject("clock").get("mode").getAsInt()==3).findFirst().orElseThrow();
   var spec=NativeAnimationLayerClock.Spec.read(holdLayer.getAsJsonObject("clock"));
   String tag=holdLayer.get("clip").getAsString();
   float duration=bundle.getAsJsonArray("clips").asList().stream().map(JsonElement::getAsJsonObject)
    .filter(row->row.get("tag").getAsString().equals(tag)).findFirst().orElseThrow().get("duration_seconds").getAsFloat();
   var holdParameters=new NativeAnimationParameters(bundle.getAsJsonObject("hold_adapter").getAsJsonObject("parameters"));
   String property=bundle.getAsJsonObject("hold_adapter").get("property_hash").getAsString();
   var animation=new Fixture(bundle.getAsJsonObject("weapon_rig"),idle.get("base_clip").getAsString());
   controls.bind(animation,"iron_sight_idle",idle.get("base_clip").getAsString());controls.request("hold:"+id);
   float expected=0,dt=1/60f;long before=controls.holdSamples();
   for(int frame=0;frame<96;frame++){
    controls.begin(1,true,dt);
    holdParameters.begin(dt,Map.of(property,NativeAnimationParameters.scalar(1)),Map.of(),Map.of());
    expected=NativeAnimationLayerClock.advance(spec,expected,duration,dt,frame==0,holdParameters.read(spec.parameter())[0]);
    float[] pose=animation.getChannels().get("righthand").getFirst().getResult(.3f);
    for(float value:pose)if(!Float.isFinite(value))throw new AssertionError("Nonfinite hold pose");
    clockError=Math.max(clockError,Math.abs(controls.holdPhase()-expected/duration));
    largestHoldPhase=Math.max(largestHoldPhase,controls.holdPhase());holdFrames++;
    if(controls.holdWeight()<.99f||controls.samplingWitness().holdWeight()<.99f)throw new AssertionError("Source hold weight not consumed "+id);
   }
   if(controls.holdSamples()-before<96||clockError>2e-6)throw new AssertionError("Independent hold clock not consumed "+id);
   controls.begin(0,false,dt);if(controls.holdPhase()!=0||Math.abs(controls.holdWeight())>1e-4)throw new AssertionError("Released hold not reset");
   controls.request("next:"+id);if(controls.holdPhase()!=0)throw new AssertionError("New request retained old phase");
   var aerial=new Fixture(bundle.getAsJsonObject("weapon_rig"),jump.get("base_clip").getAsString());
   controls.bind(aerial,"jump",jump.get("base_clip").getAsString());controls.begin(.5f,false,dt);
   aerial.getChannels().get("righthand").getFirst().getResult(.3f);
   var witness=controls.samplingWitness();
   if(!witness.action().equals("jump")||witness.chargePhase()!=.5f||witness.holdWeight()!=0)throw new AssertionError("Owned aerial draw not consumed "+id);
   jumpPlans++;
  }
  if(largestHoldPhase<.9f)throw new AssertionError("Hold loop never exercised");
'''


def main():
    repo=_project_path(Path(__file__)).resolve().parents[2]
    out=_project_path(repo/'build/bow-state-repair-20261009/java');out.mkdir(parents=True,exist_ok=True)
    harness=HARNESS.replace('// Progressive/ADS samplers keep the default live-input contract.',EXTRA+'\n  // Progressive/ADS samplers keep the default live-input contract.')
    harness=harness.replace('"default_live_sampler_preserved",true)',
                            '"default_live_sampler_preserved",true,"independent_hold_frames",holdFrames,"ads_nock_plans",nockPlans,"aerial_draw_plans",jumpPlans,"maximum_hold_clock_error",clockError)')
    # Map.of supports only ten pairs; use the existing eight plus four results through Map.ofEntries.
    harness=harness.replace('new Gson().toJson(Map.of("passed",true,"native_charge_snapshot_cases",snapshots,"channel_checks",checks,\n   "maximum_snapshot_error",maximum,"maximum_live_pose_change",liveChange,"default_live_sampler_preserved",true,"independent_hold_frames",holdFrames,"ads_nock_plans",nockPlans,"aerial_draw_plans",jumpPlans,"maximum_hold_clock_error",clockError))',
      'new Gson().toJson(Map.ofEntries(Map.entry("passed",true),Map.entry("native_charge_snapshot_cases",snapshots),Map.entry("channel_checks",checks),Map.entry("maximum_snapshot_error",maximum),Map.entry("maximum_live_pose_change",liveChange),Map.entry("default_live_sampler_preserved",true),Map.entry("independent_hold_frames",holdFrames),Map.entry("ads_nock_plans",nockPlans),Map.entry("aerial_draw_plans",jumpPlans),Map.entry("maximum_hold_clock_error",clockError)))')
    src=out/'BowChargeHandoffCheck.java';src.write_text(harness)
    classes=out/'classes';classes.mkdir(exist_ok=True)
    cp=(_project_path(repo/'build/animation-system-checks/classpath.txt')).read_text().strip()
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    root=_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client')
    files=[_project_path(root/'animation/ObjectAnimation.java'),_project_path(root/'animation/ObjectAnimationChannel.java'),
           *[_project_path(root/'animation/statemachine'/(name+'.java')) for name in ('NativeChargeControls','NativeControlPosePlayer','NativeObjectPoseMapper','NativeSourceProfile','NativeSourceStateMachine')],
           _project_path(root/'input/WeaponChargeInput.java'),_project_path(root/'render/NativeObjectChannels.java'),
           _project_path(root/'render/NativeBowMaterialInputs.java'),_project_path(root/'sound/NativeChargeAudio.java')]
    compiled=subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-proc:none','-cp',cp,'-d',str(classes),str(src),*map(str,files)])
    if compiled.returncode:raise SystemExit('Bow source compilation failed')
    run=subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,
                        'com.atlanticpho.destiny2mod.client.animation.statemachine.BowChargeHandoffCheck',str(_project_path(repo/'src/main/resources/assets'))],
                       capture_output=True,text=True)
    if run.returncode:raise SystemExit(run.stdout+'\n'+run.stderr)
    result=json.loads(run.stdout.strip());(out/'report.json').write_text(json.dumps(result,indent=2)+'\n')
    print(json.dumps(result))


if __name__=='__main__':main()
