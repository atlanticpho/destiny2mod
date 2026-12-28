"""Exercise real source firing/ADS/random inputs through Java parameters."""
import argparse
from pathlib import Path
import subprocess


def check(root,java_home,gson,output):
    root=Path(root);output=Path(output);output.mkdir(parents=True,exist_ok=True)
    harness=output/'CheckAnimationInputSession.java'
    harness.write_text('''import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
public class CheckAnimationInputSession {
 static JsonObject read(Path p)throws Exception { return JsonParser.parseString(Files.readString(p)).getAsJsonObject(); }
 static void same(float a,float b) { if(Math.abs(a-b)>1e-6f)throw new AssertionError(a+" != "+b); }
 public static void main(String[] args)throws Exception {
  Path root=Path.of(args[0]);var program=read(root.resolve("source_animation_parameters.json"));
  var inputs=read(root.resolve("source_animation_inputs.json"));var random=read(root.resolve("source_animation_random.json"));
  AtomicInteger calls=new AtomicInteger();
  var x=new NativeAnimationInputSession(program,inputs,random,()->{calls.incrementAndGet();return .5;});
  NativeAnimationFiringInput.SourceProviders slots=index->0;
  x.update(0,0,true,false,slots,10,Map.of(),Map.of(),Map.of());same(x.parameters().read("1:28")[0],0);
  String clip=random.getAsJsonArray("bindings").get(0).getAsJsonObject().get("clip").getAsString();
  List<String> views=new ArrayList<>();random.getAsJsonArray("bindings").forEach(r->views.add(r.getAsJsonObject().get("clip").getAsString()));
  x.confirmedShot(views,0,false,slots,10);
  var p=x.update(1/60f,0,true,false,slots,10,Map.of(),Map.of(),Map.of());
  same(p.read("1:28")[0],1);same(p.read("1:50")[0],9);same(p.read("1:51")[0],9/19f);same(p.read("1:53")[0],9/19f);
  same(p.read("1:53")[0],9/19f);if(calls.get()!=1||p.evaluations("1:53",null)!=1)throw new AssertionError("Repeated sampling changed a source input");
  p=x.update(1,1,true,false,slots,10,Map.of(),Map.of(),Map.of());same(p.read("1:28")[0],1);same(p.read("1:50")[0],9);
  for(var row:program.getAsJsonObject("parameters").entrySet()) {
   var r=row.getValue().getAsJsonObject();if(!r.has("property_hash"))continue;
   String h=r.get("property_hash").getAsString();
   if(h.equals("43A361CE"))same(p.read(row.getKey())[0],1);
   if(h.equals("779901A3"))same(p.read(row.getKey())[0],0);
  }
  if(calls.get()!=1)throw new AssertionError("Frame update resampled random sequence");
  p=x.update(1/60f,1,false,false,slots,10,Map.of(),Map.of(),Map.of());same(p.read("1:28")[0],0);
  float recovery=p.read("1:53")[0];if(!(recovery>=0&&recovery<9/19f))throw new AssertionError("Source interpolation did not recover");
  x.confirmedShot(clip,0,false,slots,10);x.reset();
  p=x.update(0,0,false,false,slots,10,Map.of(),Map.of(),Map.of());same(p.read("1:28")[0],0);
  try{p.read("1:50");throw new AssertionError("Reset leaked previous weapon random channel");}catch(NativeAnimationParameters.UnavailableInput expected){}
  System.out.println("PASS source clip event -> weighted output -> firing/ADS properties -> shared parameter graph; reset and repeat sampling");
 }
}
''')
    source=Path(__file__).resolve().parents[2]/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine'
    files=[source/(n+'.java') for n in ('NativeAnimationInputSession','NativeAnimationFiringInput','NativeAnimationRandomInput','NativeAnimationParameters','NativeParameterInterpolation')]
    subprocess.run([str(Path(java_home)/'bin/javac.exe'),'-cp',str(gson),'-d',str(output),*map(str,files),str(harness)],check=True)
    subprocess.run([str(Path(java_home)/'bin/java.exe'),'-cp',str(output)+';'+str(gson),'CheckAnimationInputSession',str(root/'converted')],check=True)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--root',required=True);p.add_argument('--java-home',required=True);p.add_argument('--gson',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();check(a.root,a.java_home,a.gson,a.output)
