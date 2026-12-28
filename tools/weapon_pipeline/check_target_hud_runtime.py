"""Execute production HUD curves/keys against current native curve receipts, no MC ports."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import os
from pathlib import Path
import subprocess

from source_motion import read,write,sha

ROOT=_project_path(Path(__file__)).resolve().parents[2]
JAVA=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot'))


def run(out):
    out=_project_path(Path(out));out.mkdir(parents=True,exist_ok=True)
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    probe=out/'TargetHudProbe.java'
    probe.write_text('''import java.nio.file.*;import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.render.*;
public class TargetHudProbe {
 static int checks;static void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
 static SourceTargetHudProgram load(JsonObject source){var p=new Gson().fromJson(source,SourceTargetHudProgram.class);p.validate();return p;}
 static void reject(JsonObject source){boolean rejected=false;try{load(source);}catch(IllegalArgumentException ex){rejected=true;}check(rejected,"malformed HUD rejected");}
 public static void main(String[] args)throws Exception{
  var source=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();var p=load(source);
  var proof=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
  for(var item:proof.getAsJsonArray("original_curve_comparisons")){var row=item.getAsJsonObject();
   var curve=new NativeHudCurve(p.curves.get(row.get("tag").getAsString()));
   for(var sample:row.getAsJsonArray("samples")){var s=sample.getAsJsonObject();var actual=curve.evaluate(s.get("input").getAsFloat());
    for(int i=0;i<4;i++)check(Float.floatToRawIntBits(actual[i])==Float.floatToRawIntBits(s.getAsJsonArray("output").get(i).getAsFloat()),"current original VM curve lane");}}
  for(var track:p.animations){var first=track.keys.getFirst().value;var last=track.keys.getLast().value;
   if(!track.name.equals("5EC663C9"))continue;
   var a=p.sample(0,0).get(track.node);var b=p.sample(1,0).get(track.node);
   float[] av=switch(track.property){case "color"->a.color();case "width"->new float[]{a.width()};case "height"->new float[]{a.height()};default->new float[]{a.opacity()};};
   float[] bv=switch(track.property){case "color"->b.color();case "width"->new float[]{b.width()};case "height"->new float[]{b.height()};default->new float[]{b.opacity()};};
   for(int i=0;i<first.length;i++){check(Math.abs(av[i]-first[i])<1e-7,"authored start key");check(Math.abs(bv[i]-last[i])<1e-7,"authored end key");}}
  check(p.sample(.25f,0).get(8).opacity()==1,"short opacity track clamps to its authored end before group end");
  check(p.sample(.75f,0).get(8).color()[0]==1,"750+250 source words remain ordered segment durations in MC clock adapter");
  check(p.sample(.9f,0).get(8).color()[1]<1,"late source color segment interpolates");
  check(p.sample(1,.2f).get(9).opacity()<p.sample(1,0).get(9).opacity(),"authored free-running pulse varies");
  check(Math.abs(p.sample(1,.4f).get(9).opacity()-p.sample(1,0).get(9).opacity())<1e-7,"MC clock wraps source duration");
  var wrong=source.deepCopy();wrong.getAsJsonArray("nodes").get(1).getAsJsonObject().addProperty("parent",999);reject(wrong);
  wrong=source.deepCopy();wrong.getAsJsonArray("animations").get(0).getAsJsonObject().addProperty("duration",999);reject(wrong);
  wrong=source.deepCopy();wrong.getAsJsonArray("animations").get(0).getAsJsonObject().getAsJsonArray("keys").get(0).getAsJsonObject().addProperty("curve","UNKNOWN");reject(wrong);
  boolean bad=false;try{p.sample(Float.NaN,0);}catch(IllegalArgumentException ex){bad=true;}check(bad,"nonfinite progress rejected");
  System.out.println("TARGET_HUD_RUNTIME_OK "+checks);
 }}''',encoding='utf8')
    production=[_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/name) for name in ('NativeHudCurve.java','SourceTargetHudProgram.java')]
    classes=out/'classes';classes.mkdir(exist_ok=True)
    subprocess.run([str(JAVA/'bin/javac.exe'),'-proc:none','-cp',str(gson),'-d',str(classes),*map(str,production),str(probe)],check=True)
    profile=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_hud/77e00439.json')
    proof=_project_path(ROOT/'build/weapon-delivery-20261010-followup/hud/current-hud-layout.json')
    report=read(proof)
    if read(profile)['source_sha256']!=report['layout']['sha256']:raise ValueError('Source HUD oracle ownership differs')
    result=subprocess.run([str(JAVA/'bin/java.exe'),'-cp',str(classes)+os.pathsep+str(gson),'TargetHudProbe',str(profile),str(proof)],check=True,capture_output=True,text=True)
    write(out/'receipt.json',dict(status='PASS',stdout=result.stdout,actual_client=False,
        production_sha256={p.name:sha(p.read_bytes()) for p in production},profile_sha256=sha(profile.read_bytes()),
        native_curve_receipt_sha256=sha(proof.read_bytes()),native_scheduler_verified=False))
    print(result.stdout.strip())


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out',type=Path,default=_project_path(ROOT/'build/weapon-delivery-20261010-followup/hud/runtime'));a=p.parse_args();run(a.out)
