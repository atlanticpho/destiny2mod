"""Compare the isolated Chaos candidate with six frozen-245048 native outputs.

This is deliberately not current-245114 reader validation or client admission.
"""
import argparse,json,subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]

JAVA=r'''package com.atlanticpho.destiny2mod.client.animation;
import com.google.gson.*;import java.nio.file.*;import java.util.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationLayerClock;
public class ArcChaosControlCheck {
 public static void main(String[] args)throws Exception {
  var profile=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
  var oracle=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
  var sampler=new NativeChaosReachControlSampler(profile);double control=0,primary=0,position=0,angle=0;int cases=0,channels=0;
  for(var entry:oracle.getAsJsonArray("cases")){
   var c=entry.getAsJsonObject();float[][] directions=new float[3][2];
   for(int i=0;i<3;i++)for(int k=0;k<2;k++)directions[i][k]=c.getAsJsonArray("directions").get(i).getAsJsonArray().get(k).getAsFloat();
   var actual=sampler.sampleInput(c.get("sustain").getAsBoolean(),c.get("primary_seconds").getAsFloat(),c.get("overlay_seconds").getAsFloat(),directions);
   for(int i=0;i<actual.controls().length;i++){
    var a=c.getAsJsonArray("controls").get(i).getAsJsonArray();var b=c.getAsJsonArray("primary").get(i).getAsJsonArray();double dot=0;
    for(int k=0;k<4;k++)dot+=actual.primary()[i][k]*b.get(k).getAsDouble();
    for(int k=0;k<8;k++){
     control=Math.max(control,Math.abs(actual.controls()[i][k]-a.get(k).getAsDouble()));
     double expected=b.get(k).getAsDouble();if(k<4&&dot<0)expected=-expected;
     primary=Math.max(primary,Math.abs(actual.primary()[i][k]-expected));
    }
   }
   var tracks=c.getAsJsonObject("tracks");if(!actual.values().keySet().equals(tracks.keySet()))throw new AssertionError("Missing source channels");
   for(var v:actual.values().entrySet())for(int k=0;k<3;k++){
    double error=Math.abs(v.getValue()[k]-tracks.getAsJsonArray(v.getKey()).get(k).getAsDouble());
    if(v.getKey().endsWith("rotation")||v.getKey().endsWith("bend")){error=Math.min(error,Math.abs(error-360));angle=Math.max(angle,error);}
    else position=Math.max(position,error);channels++;
   }
   cases++;
  }
  var parameters=sampler.newParameters();parameters.begin(0,Map.of(),Map.of(4,new float[4]),Map.of());parameters.read("1:1");parameters.read("1:5");
  float[] fast=null,slow=null;for(int i=0;i<10;i++){
   parameters.begin(1f/60,Map.of(),Map.of(4,new float[]{1,0,0,0}),Map.of());fast=parameters.read("1:1");slow=parameters.read("1:5");
  }
  if(!(fast[0]>slow[0]&&slow[0]>0))throw new AssertionError("Original independent filters collapsed");
  var clocks=new NativeAnimationLayerClock();clocks.begin();
  if(clocks.sample("main",sampler.overlayClock(),sampler.primaryDuration(true),0,parameters,null)!=0
     ||clocks.sample("overlay",sampler.overlayClock(),sampler.overlayDuration(),0,parameters,null)!=0)throw new AssertionError("New source clocks must start0");
  clocks.begin();float main=clocks.sample("main",sampler.overlayClock(),sampler.primaryDuration(true),.125f,parameters,null);
  float over=clocks.sample("overlay",sampler.overlayClock(),sampler.overlayDuration(),.125f,parameters,null);
  if(!(main<sampler.primaryDuration(true)&&over==.125f&&over>main))throw new AssertionError("Independent original clocks collapsed");
  boolean passed=cases==6&&channels==486&&control<.0002&&primary<.0003&&position<.002&&angle<.03;
  var report=new JsonObject();report.addProperty("all_frozen_native_comparisons_passed",passed);report.addProperty("frozen_native_version","245048.26.10.05.2202.v500_live.main");
  report.addProperty("original_cases",cases);report.addProperty("original_output_values",channels);report.addProperty("maximum_control_error",control);
  report.addProperty("maximum_primary_error",primary);report.addProperty("maximum_position_pixels_error",position);report.addProperty("maximum_angle_degrees_error",angle);
  report.addProperty("existing_MC_clock_adapter_keeps_clocks_independent",true);report.addProperty("source_direction_filters_distinct",true);
  report.addProperty("current_245114_clock_consumer_verified",false);report.addProperty("current_245114_reader_verified",false);report.addProperty("production_admitted",false);
  report.addProperty("MC_launched",false);report.addProperty("visual_acceptance",false);
  Files.writeString(Path.of(args[2]),new GsonBuilder().setPrettyPrinting().create().toJson(report)+"\n");System.out.println(report);
  if(!passed)throw new AssertionError("Frozen native oracle comparison failed");
 }
}'''

def run(root):
    out=root/'finite';out.mkdir(exist_ok=True);source=out/'ArcChaosControlCheck.java';source.write_text(JAVA,encoding='utf8')
    allcp=(ROOT/'build/animation-system-checks/classpath.txt').read_text('utf8').strip().split(';')
    cp=next(p for p in allcp if Path(p).name.startswith('gson-') and Path(p).exists())
    names=['NativeCurrentBodyRig','NativeCurrentBodyAuxiliary','NativeCurrentBodyRetarget','NativeCurrentBodyPoseSpace','NativeControlClip',
        'NativeControlCompositor','NativeAnimationParameters','NativeParameterInterpolation','NativeAnimationLayerClock']
    sources=[ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine'/(n+'.java')for n in names]
    sources+=[root/'candidate/NativeChaosReachControlSampler.java',source]
    classes=out/'classes';classes.mkdir(exist_ok=True);jdk=Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin')
    args=['-encoding','UTF-8','-proc:none','-sourcepath','','-classpath',cp,'-d',str(classes),*[str(p)for p in sources]]
    argfile=out/'compile.args';argfile.write_text('\n'.join(json.dumps(a)for a in args),encoding='utf8')
    p=subprocess.run([str(jdk/'javac.exe'),'@'+str(argfile)],capture_output=True,text=True,encoding='utf8')
    (out/'compile.log').write_text(p.stdout+p.stderr,encoding='utf8')
    if p.returncode:raise ValueError(p.stdout+p.stderr)
    p=subprocess.run([str(jdk/'java.exe'),'-cp',str(classes)+';'+cp,'com.atlanticpho.destiny2mod.client.animation.ArcChaosControlCheck',
        str(root/'controls/chaos_reach_controls.json'),str(root/'controls/oracles.json'),str(out/'comparison.json')],capture_output=True,text=True,encoding='utf8')
    (out/'comparison.log').write_text(p.stdout+p.stderr,encoding='utf8');print(p.stdout+p.stderr)
    if p.returncode:raise ValueError('Frozen native oracle comparison failed')

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--root',type=Path,required=True);run(p.parse_args().root)
