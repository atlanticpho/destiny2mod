"""Finite original-control/rig/auxiliary comparison for the real Java consumer.

No game client or animation observer is launched. The four reference outputs
come from unmodified current source composition/rig/auxiliary instructions.
"""
import argparse,json,subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]

JAVA=r'''package com.atlanticpho.destiny2mod.client.animation;
import com.google.gson.*;import java.nio.file.*;import java.util.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
public class DaybreakActivationRuntimeCheck {
 static double[] vector(JsonArray a){double[] v=new double[a.size()];for(int i=0;i<v.length;i++)v[i]=a.get(i).getAsDouble();return v;}
 public static void main(String[] args)throws Exception{
  var manifest=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
  var oracle=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
  var sampler=new NativeDaybreakActivationMotion(manifest);double maxControl=0,maxPrimary=0,maxPosition=0,maxAngle=0,maxCurve=0;int cases=0,channels=0;
  for(var entry:oracle.getAsJsonArray("cases")){
   var c=entry.getAsJsonObject();float[][] directions=new float[3][2];
   for(int i=0;i<3;i++)for(int k=0;k<2;k++)directions[i][k]=c.getAsJsonArray("directions").get(i).getAsJsonArray().get(k).getAsFloat();
   float time=c.get("frame").getAsFloat()*20/30;var actual=sampler.sampleInput(directions,time);
   maxCurve=Math.max(maxCurve,Math.abs(actual.actionWeight()-c.get("action_curve").getAsDouble()));
   var reference=c.getAsJsonArray("controls");var primary=c.getAsJsonArray("primary");
   for(int i=0;i<actual.controls().length;i++){
    double dot=0;for(int k=0;k<4;k++)dot+=actual.primary()[i][k]*primary.get(i).getAsJsonArray().get(k).getAsDouble();
    for(int k=0;k<8;k++){
     maxControl=Math.max(maxControl,Math.abs(actual.controls()[i][k]-reference.get(i).getAsJsonArray().get(k).getAsDouble()));
     double expected=primary.get(i).getAsJsonArray().get(k).getAsDouble();
     // q and -q are the same source orientation. Compare one hemisphere,
     // retaining every actual source position and scale lane unchanged.
     if(k<4&&dot<0)expected=-expected;
     maxPrimary=Math.max(maxPrimary,Math.abs(actual.primary()[i][k]-expected));
    }
   }
   var tracks=c.getAsJsonObject("tracks");if(!actual.values().keySet().equals(tracks.keySet()))throw new AssertionError("missing source channels");
   for(var v:actual.values().entrySet()){
    double[] expected=vector(tracks.getAsJsonArray(v.getKey()));
    for(int k=0;k<3;k++){double error=Math.abs(v.getValue()[k]-expected[k]);
     if(v.getKey().endsWith("rotation")||v.getKey().endsWith("bend")){error=Math.min(error,Math.abs(error-360));maxAngle=Math.max(maxAngle,error);}
     else maxPosition=Math.max(maxPosition,error);channels++;
    }
   }cases++;
  }
  var parameters=new NativeAnimationParameters(manifest.getAsJsonObject("parameter_program"));
  parameters.begin(0,Map.of(),Map.of(4,new float[4]),Map.of());for(String p:List.of("1:1","1:3","1:4"))parameters.read(p);
  float[][] values=new float[3][];for(int tick=0;tick<10;tick++){
   parameters.begin(1f/60,Map.of(),Map.of(4,new float[]{1,0,0,0}),Map.of());int i=0;
   for(String p:List.of("1:1","1:3","1:4"))values[i++]=parameters.read(p);
  }
  if(!(values[0][0]>values[2][0]&&values[2][0]>values[1][0]))throw new AssertionError("original independent direction filters collapsed");
  boolean passed=cases==4&&channels==324&&maxCurve<1e-6&&maxControl<0.0002&&maxPrimary<0.0003&&maxPosition<0.002&&maxAngle<0.03;
  var result=new JsonObject();result.addProperty("all_original_comparison_passed",passed);result.addProperty("original_cases",cases);result.addProperty("original_output_values",channels);
  result.addProperty("maximum_curve_error",maxCurve);result.addProperty("maximum_control_component_error",maxControl);result.addProperty("maximum_primary_component_error",maxPrimary);
  result.addProperty("maximum_output_position_pixels_error",maxPosition);result.addProperty("maximum_output_angle_degrees_error",maxAngle);
  result.addProperty("independent_original_filters_verified",true);result.addProperty("MC_launched",false);result.addProperty("visual_acceptance",false);
  Files.writeString(Path.of(args[2]),new GsonBuilder().setPrettyPrinting().create().toJson(result)+"\n");System.out.println(result);
  if(!passed)throw new AssertionError("current full source comparison outside finite budget");
 }
}'''

def run(out,classpath_file):
    out.mkdir(parents=True,exist_ok=True);source=out/'DaybreakActivationRuntimeCheck.java';source.write_text(JAVA,encoding='utf8')
    entries=[json.loads(line) for line in classpath_file.read_text(encoding='utf8').splitlines() if line.strip()]
    classpath=entries[entries.index('-classpath')+1]
    classes=out/'classes';classes.mkdir(exist_ok=True)
    names=['NativeCurrentBodyRig','NativeCurrentBodyAuxiliary','NativeCurrentBodyRetarget','NativeCurrentBodyPoseSpace','NativeControlClip','NativeControlCompositor']
    java_sources=[ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine'/(n+'.java') for n in names]
    java_sources.extend([ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/animation/NativeDaybreakActivationMotion.java',source])
    jdk=Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin')
    args=['-encoding','UTF-8','-proc:none','-sourcepath','','-classpath',classpath,'-d',str(classes),*[str(p) for p in java_sources]]
    argfile=out/'activation-runtime-compile.args';argfile.write_text('\n'.join(json.dumps(a) for a in args),encoding='utf8')
    result=subprocess.run([str(jdk/'javac.exe'),'@'+str(argfile)],capture_output=True,text=True,encoding='utf8')
    (out/'activation-runtime-compile.log').write_text(result.stdout+result.stderr,encoding='utf8')
    if result.returncode:raise ValueError('Finite Java activation compilation failed: '+result.stdout+result.stderr)
    receipt=out/'activation-runtime-check.json'
    result=subprocess.run([str(jdk/'java.exe'),'-cp',str(classes)+';'+classpath,'com.atlanticpho.destiny2mod.client.animation.DaybreakActivationRuntimeCheck',
        str(out.parent/'activation/daybreak_activation_controls.json'),str(out.parent/'activation/original-control-auxiliary-oracles.json'),str(receipt)],capture_output=True,text=True,encoding='utf8')
    (out/'activation-runtime-check.log').write_text(result.stdout+result.stderr,encoding='utf8');print(result.stdout+result.stderr)
    if result.returncode:raise ValueError('Finite original Java activation comparison failed')

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--classpath-args',type=Path,required=True);a=p.parse_args();run(a.out,a.classpath_args)
