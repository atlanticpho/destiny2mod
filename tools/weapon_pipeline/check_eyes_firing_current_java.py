"""Compare the production Java value predicate to current original instructions.

The native audit executes bounded original getter/writer instructions. Reflection
only seeds their matching Java state for parity checks; no Minecraft lifecycle or
material draw is simulated. The real client scope covers those separate paths.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import os
import subprocess
from source_motion import read,write,sha

ROOT=_project_path(Path(__file__)).resolve().parents[2]
JAVA=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot'))

def run():
    out=_project_path(ROOT/'build/eyes-lock-20261010/firing-current-java');out.mkdir(parents=True,exist_ok=True)
    native=_project_path(ROOT/'build/ntte-current-20261010/firing-getter/current-phase-execution.json')
    report=read(native);proof=read(_project_path(Path(__file__)).parent/'profiles/weapon_firing_current.json')
    if report['native_image_sha256']!=proof['native_image_sha256'] or report['actual_original_instruction_cases']!=864:
        raise AssertionError('Current original firing predicate proof changed')
    harness=out/'EyesFiringCurrent.java'
    harness.write_text('''import com.google.gson.*;import java.nio.file.*;import java.lang.reflect.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationFiringInput;
public class EyesFiringCurrent {
 static void put(Object object,String field,Object value)throws Exception{Field f=object.getClass().getDeclaredField(field);f.setAccessible(true);f.set(object,value);}
 public static void main(String[]args)throws Exception{
  var report=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();int checks=0;
  for(var element:report.getAsJsonArray("cases")){var row=element.getAsJsonObject();var input=new NativeAnimationFiringInput();
   put(input,"phase",row.get("phase").getAsInt());put(input,"remaining",row.get("remaining").getAsString().equals("NaN")?Float.NaN:row.get("remaining").getAsFloat());
   put(input,"successfulShots",row.get("shots").getAsInt());put(input,"events",row.get("events").getAsInt());
   if(input.value()!=row.getAsJsonArray("original_output").get(0).getAsFloat())throw new AssertionError(row.toString());checks++;
  }
  var profile=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();float lo=-1,hi=-1;
  for(var element:profile.getAsJsonObject("providers").getAsJsonArray("providers")){var row=element.getAsJsonObject();
   if(row.get("index").getAsInt()==22)lo=row.getAsJsonObject("expression").get("value").getAsFloat();
   if(row.get("index").getAsInt()==24)hi=row.getAsJsonObject("expression").get("value").getAsFloat();}
  var data=JsonParser.parseString(Files.readString(Path.of(args[2]))).getAsJsonObject();
  int count=data.getAsJsonObject("source_rocket_volley").get("projectile_count").getAsInt();float rate=1000f/data.getAsJsonObject("source_rocket_volley").get("interval_ms").getAsFloat();
  if(lo!=count||hi!=count)throw new AssertionError("owned volley/providers differ");
  // Recovery is not under test here. Zero omits it, never substitutes a gameplay value.
  var p=new NativeAnimationFiringInput.Providers(lo,hi,rate,0,0);var x=new NativeAnimationFiringInput();
  for(int shot=1;shot<=count;shot++){
   x.beginUpdate(1/rate,false,false,p);x.confirmedShot(profile.getAsJsonObject("trigger").get("hip_mode").getAsInt(),false,p);
   if(x.value()!=1)throw new AssertionError("real shot event");x.endUpdate();
   x.beginUpdate(1f/30,false,false,p);if(x.value()!=(shot<count?1:0))throw new AssertionError("original min/max phase at shot "+shot);x.endUpdate();checks++;
  }
  System.out.println("CURRENT_EYES_FIRING_JAVA_OK "+checks);
 }
}''',encoding='utf-8')
    source=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine/NativeAnimationFiringInput.java')
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    subprocess.run([str(JAVA/'bin/javac.exe'),'-cp',str(gson),'-d',str(out),str(source),str(harness)],check=True)
    profile=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native_material_firing/weapon_2399110176.json')
    data=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/data/guns/weapon_2399110176_data.json')
    completed=subprocess.run([str(JAVA/'bin/java.exe'),'-cp',str(out)+os.pathsep+str(gson),'EyesFiringCurrent',str(native),str(profile),str(data)],check=True,capture_output=True,text=True)
    write(out/'result.json',dict(status='PASS',stdout=completed.stdout,production_java_sha256=sha(source.read_bytes()),
        current_original_instruction_cases=864,owned_volley_gate_cases=6,actual_client=False,
        source_profile_sha256=sha(profile.read_bytes()),native_image_sha256=report['native_image_sha256']))
    print(completed.stdout.strip())

if __name__=='__main__':run()
