"""Compare production Java control samples to original codecs at unseen phases.

The recovered executable decodes masks and component values independently at
each tested phase. Positional error is in the actual MC 38-unit model scale;
quaternion angular error excludes harmless sign and reciprocal-sqrt drift.
"""
import argparse
import gc
from pathlib import Path
import subprocess
import numpy as np
from source_motion import read, write, sha
from source_activity_layers import ActivityAssets
from source_progressive_controls import sample_components, instruction_limited_calls
from decode_latest import LatestRuntime
from inspect_clips import inspect


HARNESS='''import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
public class CheckControlClip {
 static JsonObject read(Path p)throws Exception{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}
 static JsonObject packed(JsonObject source){
  var copy=source.deepCopy();
  for(var e:copy.getAsJsonObject("components").entrySet()){
   var component=e.getValue().getAsJsonObject();var values=component.getAsJsonArray("values");int count=0;
   for(var row:values)for(var vector:row.getAsJsonArray())count+=vector.getAsJsonArray().size();
   var buffer=java.nio.ByteBuffer.allocate(count*4).order(java.nio.ByteOrder.LITTLE_ENDIAN);
   for(var row:values)for(var vector:row.getAsJsonArray())for(var lane:vector.getAsJsonArray())buffer.putFloat(lane.getAsFloat());
   component.remove("values");component.addProperty("values_f32_le_base64",Base64.getEncoder().encodeToString(buffer.array()));
  }return copy;
 }
 static void sameBits(float[][] a,float[][] b){for(int i=0;i<a.length;i++)for(int k=0;k<8;k++)
  if(Float.floatToIntBits(a[i][k])!=Float.floatToIntBits(b[i][k]))throw new AssertionError("Packed float32 changed sampled control bits");}
 static double angle(float[] a,JsonArray v){
  double la=0,lb=0,dot=0;for(int k=0;k<4;k++){double b=v.get(k).getAsDouble();la+=a[k]* (double)a[k];lb+=b*b;dot+=a[k]*b;}
  if(!(la>0&&lb>0))throw new AssertionError("degenerate quaternion");
  return Math.toDegrees(2*Math.acos(Math.clamp(Math.abs(dot)/Math.sqrt(la*lb),0d,1d)));
 }
 public static void main(String[] a)throws Exception {
  JsonArray results=new JsonArray();int cases=0,modeOne=0,failures=0,exactKeys=0;double maxPos=0,maxRot=0,maxScale=0;
  for(var e:read(Path.of(a[0])).getAsJsonArray("clips")){
   var item=e.getAsJsonObject();var source=read(Path.of(item.get("path").getAsString()));var clip=new NativeControlClip(source);
   var compact=new NativeControlClip(packed(source));
   var oracle=read(Path.of(item.get("oracle_path").getAsString()));var phases=oracle.getAsJsonArray("phase_axis");
   String[] names={"scale","rotation_xyzw","translation"};double pos=0,rot=0,scale=0;int worstPos=-1,worstRot=-1;
   var sourcePhases=source.getAsJsonArray("phase_axis");
   for(int f=0;f<sourcePhases.size();f++){
    var exact=clip.sample(sourcePhases.get(f).getAsFloat(),clip.controlCount());
    sameBits(exact.controls(),compact.sample(sourcePhases.get(f).getAsFloat(),clip.controlCount()).controls());
    for(int kind=0;kind<3;kind++){
     var component=source.getAsJsonObject("components").getAsJsonObject(names[kind]);var ids=component.getAsJsonArray("control_indices");
     var values=component.getAsJsonArray("values").get(f).getAsJsonArray();
     for(int c=0;c<ids.size();c++){var v=values.get(c).getAsJsonArray();var actual=exact.controls()[ids.get(c).getAsInt()];int offset=kind==0?7:kind==1?0:4;
      for(int k=0;k<v.size();k++){if(Float.floatToIntBits(actual[offset+k])!=Float.floatToIntBits(v.get(k).getAsFloat()))throw new AssertionError("Exact packed source sample was normalized or changed");exactKeys++;}
     }
    }
   }
   for(int f=0;f<phases.size();f++){
    var sample=clip.sample(phases.get(f).getAsFloat(),clip.controlCount());
    sameBits(sample.controls(),compact.sample(phases.get(f).getAsFloat(),clip.controlCount()).controls());
    for(int kind=0;kind<3;kind++){
     var component=oracle.getAsJsonObject("components").getAsJsonObject(names[kind]);var ids=component.getAsJsonArray("control_indices");
     if(ids.size()!=sample.masks()[kind].length)throw new AssertionError("mask size");
     var values=component.getAsJsonArray("values").get(f).getAsJsonArray();
     for(int c=0;c<ids.size();c++){
      int id=ids.get(c).getAsInt();if(id!=sample.masks()[kind][c])throw new AssertionError("mask index");
      float[] actual=sample.controls()[id];var expected=values.get(c).getAsJsonArray();double error=0;
      if(kind==1){error=angle(actual,expected);if(error>rot){rot=error;worstRot=f;}}
      else if(kind==0){error=Math.abs(actual[7]-expected.get(0).getAsDouble());scale=Math.max(scale,error);}
      else {for(int k=0;k<3;k++)error+=Math.pow(actual[k+4]-expected.get(k).getAsDouble(),2);error=Math.sqrt(error)*38;if(error>pos){pos=error;worstPos=f;}}
      cases++;
     }
    }
   }
   boolean pass=pos<=.005&&rot<=.02&&scale<=.00001;
   JsonObject row=new JsonObject();row.addProperty("tag",item.get("tag").getAsString());row.addProperty("path",item.get("path").getAsString());
   row.addProperty("mode",clip.compositionMode());row.addProperty("samples",phases.size());row.addProperty("max_position_mc38",pos);row.addProperty("max_rotation_degrees",rot);row.addProperty("max_scale",scale);
   row.addProperty("worst_position_phase",worstPos<0?0:phases.get(worstPos).getAsFloat());row.addProperty("worst_rotation_phase",worstRot<0?0:phases.get(worstRot).getAsFloat());row.addProperty("pass",pass);results.add(row);
   maxPos=Math.max(maxPos,pos);maxRot=Math.max(maxRot,rot);maxScale=Math.max(maxScale,scale);if(clip.compositionMode()==1)modeOne++;if(!pass)failures++;
  }
  JsonObject report=new JsonObject();report.add("clips",results);report.addProperty("cases",cases);report.addProperty("mode_one_clips",modeOne);report.addProperty("failures",failures);
  report.addProperty("max_position_mc38",maxPos);report.addProperty("max_rotation_degrees",maxRot);report.addProperty("max_scale",maxScale);report.addProperty("exact_key_float_bits",exactKeys);
  Files.writeString(Path.of(a[1]),new GsonBuilder().setPrettyPrinting().create().toJson(report));
  System.out.println("SOURCE CONTROL PARITY clips="+results.size()+" mode1="+modeOne+" components="+cases+" position="+maxPos+" rotation="+maxRot+" scale="+maxScale+" failures="+failures);
  if(results.size()!=Integer.parseInt(a[2])||results.isEmpty()||modeOne==0||failures!=0)throw new AssertionError("Original control sampling mismatch; inspect output report");
 }
}
'''


def prepare(summary,oracle,output):
    output=Path(output);output.mkdir(parents=True,exist_ok=True);result=[];seen=set()
    for weapon in read(Path(summary))['weapons']:
        if weapon['status']!='original_control_curves_exported':continue
        pending=[c for c in weapon['clips'] if c['source_sha256'] not in seen]
        if not pending:continue
        root=Path(weapon['root']);assets=ActivityAssets(root);discovery=assets.discovery
        runtime=LatestRuntime(root/'source/player_motion',discovery['control']['tag'],discovery['skeleton']['tag'],Path(oracle))
        # Check the optimized call boundary against the same recovered codecs
        # with the original watchdog caller before sampling the unseen phases.
        probe=assets.load(pending[0]['tag']);probe_header=inspect(probe,pending[0]['tag'])
        baseline=sample_components(runtime,probe,probe_header,phases=[0,.371,1])
        instruction_limited_calls(runtime)
        check=sample_components(runtime,probe,probe_header,phases=[0,.371,1])
        if baseline['components']!=check['components']:raise AssertionError('Instruction-limited oracle caller mismatch')
        for clip in pending:
            if clip['source_sha256'] in seen:continue
            seen.add(clip['source_sha256']);raw=assets.load(clip['tag']);header=inspect(raw,clip['tag'])
            path=output/(clip['source_sha256']+'.json')
            sampled=read(clip['path']);density=sampled['samples_per_source_frame']
            phase_policy='96 seeded random plus source-sample midpoints density='+str(density)
            cached=read(path) if path.exists() else {}
            if cached.get('test_phases')!=phase_policy:
                rng=np.random.default_rng(int(clip['source_sha256'][:8],16))
                # Include unseen midpoints even when adaptive source sampling
                # chose a finer grid, plus independently seeded random phases.
                dense=np.linspace(0,1,max(1,(header['frames']-1)*density*2+1))[1::2]
                phases=np.unique(np.asarray([0,1,*rng.uniform(0,1,96),*dense],dtype=np.float32))
                document=sample_components(runtime,raw,header,phases=phases)
                document.update(source_sha256=sha(raw),source_header=header,test_phases=phase_policy)
                write(path,document)
            document=read(path)
            if document['source_sha256']!=sha(raw) or document['sampler_backend_sha256']!=runtime.backend_sha256:raise ValueError('Stale original oracle samples')
            result.append(dict(**clip,oracle_path=str(path),oracle_sha256=sha(path.read_bytes())))
            print(clip['tag'],len(document['phase_axis']),'native phases',flush=True)
        del runtime;gc.collect()
    write(output/'inventory.json',dict(clips=result));return output/'inventory.json'


def check(inventory,java_home,gson,output):
    output=Path(output);output.mkdir(parents=True,exist_ok=True);harness=output/'CheckControlClip.java';harness.write_text(HARNESS)
    source=Path(__file__).resolve().parents[2]/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine'
    subprocess.run([str(Path(java_home)/'bin/javac.exe'),'-cp',str(gson),'-d',str(output),str(harness),str(source.parents[2]/'resource/manager/PreparedContent.java'),str(source/'NativeControlClip.java'),str(source/'NativeControlCompositor.java')],check=True)
    expected=len(read(Path(inventory))['clips'])
    subprocess.run([str(Path(java_home)/'bin/java.exe'),'-cp',str(output)+';'+str(gson),'CheckControlClip',str(inventory),str(output/'result.json'),str(expected)],check=True)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for field in ('summary','oracle','java-home','gson','output'):p.add_argument('--'+field,required=True)
    a=p.parse_args();folder=Path(a.output);inventory=prepare(a.summary,a.oracle,folder/'oracle')
    check(inventory,a.java_home,a.gson,folder/'java')
