"""Compare the actual Java charge compositor against original native calls."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
import subprocess
import numpy as np
from source_motion import read, write


HARNESS = r'''
import java.nio.file.*;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
public class ChargeControlOracleCheck {
 static JsonObject read(Path p){try{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}catch(Exception e){throw new RuntimeException(e);}}
 public static void main(String[] args)throws Exception {
  Path stage=Path.of(args[0]);var proof=read(Path.of(args[1]));double max=0;int cases=0,bones=0;
  for(var weapon:proof.getAsJsonArray("weapons")) {
   var row=weapon.getAsJsonObject();Path folder=stage.resolve(row.get("weapon").getAsString());
   var runtime=read(folder.resolve("native/"+row.get("weapon").getAsString()+"_runtime.json"));
   var bundle=runtime.getAsJsonObject("source_charge_controls");
   var player=new NativeControlPosePlayer(bundle,id->read(folder.resolve(id.split(":",2)[1])));
   String key=bundle.getAsJsonObject("mc_adapter").get("phase_parameter").getAsString();
   for(var item:row.getAsJsonArray("cases")) {
    var c=item.getAsJsonObject();float phase=c.get("charge_phase").getAsFloat();
    var result=player.sample(c.get("action").getAsString(),c.get("base").getAsString(),c.get("base_phase").getAsFloat(),null,0,
      k->{if(!k.equals(key))throw new AssertionError("Foreign input "+k);return phase;});
    for(var entry:c.getAsJsonObject("deltas").entrySet()) {
     var expected=entry.getValue().getAsJsonArray();var actual=result.get(entry.getKey()).delta();
     if(!actual.isFinite())throw new AssertionError("Nonfinite actual source pose");
     for(int r=0;r<4;r++)for(int col=0;col<4;col++)max=Math.max(max,Math.abs(actual.get(col,r)-expected.get(r).getAsJsonArray().get(col).getAsDouble()));
     bones++;
    }
    cases++;
   }
   if(player.supports("reload_full","80A8A207"))throw new AssertionError("Charge leaks into nocking action");
  }
  if(max>.006)throw new AssertionError("Native composition error "+max);
  System.out.println(new Gson().toJson(java.util.Map.of("passed",true,"cases",cases,"bone_poses",bones,"maximum_matrix_error",max)));
 }
}
'''


def check(stage, export_report, oracle, output):
    from source_activity_layers import ActivityAssets, ActivityComposer
    from decode_latest import LatestRuntime
    from check_source_pose_layers_native import create
    from check_source_progressive_composition_native import matrix_channels
    from inspect_clips import inspect
    stage, output = _project_path(Path(stage)), _project_path(Path(output)); output.mkdir(parents=True, exist_ok=True)
    weapons=[]
    for source in read(export_report)['weapons']:
        root=_project_path(Path(source['root']));slug=source['weapon'];bundle=read(stage/slug/'native'/f'{slug}_runtime.json')['source_charge_controls']
        a=ActivityAssets(root);d=a.discovery;tags={c['tag'] for c in bundle['clips']}
        raw={tag:a.load(tag) for tag in tags};frames={t:inspect(b,t)['frames'] for t,b in raw.items()}
        rt=LatestRuntime(_project_path(root/'source/player_motion'),d['control']['tag'],d['skeleton']['tag'],_project_path(Path(oracle)))
        stack=create(rt,a.load(d['control']['tag']),raw);ActivityComposer(a,stack,None,None,{})
        rig=bundle['weapon_rig'];cases=[]
        def sample(base, base_phase, layer=None, phase=0):
            stack.begin();stack.append(0,1,[(base,base_phase*(frames[base]-1),1)])
            if layer:stack.append(layer['id'],1,[(layer['clip'],phase*(frames[layer['clip']]-1),1)])
            stack.finalize();return matrix_channels(rt.evaluate(stack.evaluate()),rt,rig)
        for plan in bundle['plans']:
            base=plan['base_clip'];layer=plan['layers'][0]
            for base_phase in (0,.37,.83):
                before=sample(base,base_phase)
                for phase in (0,.25,.5,.75,1):
                    after=sample(base,base_phase,layer,phase)
                    cases.append(dict(action=plan['action'],base=base,base_phase=base_phase,charge_phase=phase,
                        deltas={name:(np.linalg.inv(before[name])@m).tolist() for name,m in after.items()}))
        weapons.append(dict(weapon=slug,source_rig_sha256=source['rig']['sha256'],cases=cases))
    fixture=output/'original-native-fixture.json';write(fixture,dict(weapons=weapons,original_native_compositor_and_fk=True))
    harness=output/'ChargeControlOracleCheck.java';harness.write_text(HARNESS)
    repo=_project_path(Path(__file__)).resolve().parents[2];java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    cp=(_project_path(repo/'build/animation-system-checks/classpath.txt')).read_text().strip()+';'+str(_project_path(repo/'build/classes/java/main'))
    classes=output/'classes';classes.mkdir(exist_ok=True)
    source=_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine')
    subprocess.run([str(java/'javac.exe'),'-proc:none','-cp',cp,'-d',str(classes),str(harness),
        *[str(source/(n+'.java')) for n in ('NativeControlPosePlayer','NativeControlClip','NativeControlCompositor','NativeControlRig','NativeObjectPoseMapper')]],check=True)
    result=subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,'ChargeControlOracleCheck',str(stage),str(fixture)],text=True,capture_output=True,check=True)
    report=json.loads(result.stdout.strip());report.update(fixture=str(fixture),native_producer_recovered=False,
        minecraft_phase_adapter='accepted local charge request fraction at original absolute-clock consumer')
    write(output/'report.json',report);return report


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('--stage',required=True);p.add_argument('--source',required=True)
    p.add_argument('--oracle',required=True);p.add_argument('--output',required=True);a=p.parse_args()
    print(check(a.stage,a.source,a.oracle,a.output))
