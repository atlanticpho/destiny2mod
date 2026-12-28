"""Exercise the live progressive input/sampler against the ten owned stage bundles.

This verifies input lifetime and dense original sample decoding, not an unproved
hip/ADS activity composition or complete source layer stack.
"""
import argparse
from pathlib import Path
import subprocess
from check_source_animation_providers_java import STUBS

HARNESS='''import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import net.minecraft.world.item.ItemStack;
public class CheckProgressive {
 static JsonObject read(Path p)throws Exception{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}
 static void same(double a,double b){if(Math.abs(a-b)>2e-6)throw new AssertionError(a+" != "+b);}
 public static void main(String[] a)throws Exception {
  int count=0,bones=0;var gson=new Gson();var stack=new ItemStack();
  try(var paths=Files.list(Path.of(a[0]))){for(var dir:paths.filter(Files::isDirectory).toList()){
   if(!Files.isRegularFile(dir.resolve("binding.json")))continue;
   var binding=read(dir.resolve("binding.json"));var slug=dir.getFileName().toString();
   var stats=read(Path.of(a[1],"assets/destiny2_gunpack/data/guns",slug+"_data.json")).getAsJsonObject("source_perk_stats");
   var controller=new NativeProgressiveController(binding,gson.fromJson(stats,NativePerkStats.class),()->.5);
   var first=binding.getAsJsonObject("overlays").getAsJsonArray("overlays").get(0).getAsJsonObject();
   var action=first.get("action").getAsString();var clip=first.get("base_clip").getAsString();
   var overlay=controller.find(action,"native."+clip.toLowerCase());if(overlay==null)throw new AssertionError("source clip missing");
   controller.begin(0,1,false,false,stack,100);controller.confirmedShot(List.of(clip),1,stack,100);
   controller.begin(1/60f,1,true,false,stack,100);same(controller.parameter("1:28"),1);
   var endpoint=NativeProgressiveController.sample(overlay,1,1);
   for(var item:first.getAsJsonArray("bones")){
    var bone=item.getAsJsonObject();var actual=endpoint.get(bone.get("bone").getAsString());
    var grid=bone.getAsJsonArray("translation");var row=grid.get(grid.size()-1).getAsJsonArray();var vector=row.get(row.size()-1).getAsJsonArray();
    same(actual.translation().x,vector.get(0).getAsDouble());same(actual.translation().y,vector.get(1).getAsDouble());same(actual.translation().z,vector.get(2).getAsDouble());bones++;
   }
   var live=controller.sample(overlay,.5f);if(live.size()!=endpoint.size())throw new AssertionError("partial bone output");
   for(var value:live.values())if(!value.matrixModelUnits().isFinite())throw new AssertionError("nonfinite original overlay");
   controller.begin(.5f,1,false,false,stack,100);same(controller.parameter("1:28"),0);
   if(controller.confirmedShots()!=1||controller.inputFrames()!=3)throw new AssertionError("shot resampled");count++;
  }}
  if(count!=10)throw new AssertionError("Expected ten provider-ready bundles: "+count);
  System.out.println("PASS "+count+" progressive source bundles and "+bones+" bone endpoints; one shot event, live parameter clock, release recovery; activity composition not claimed");
 }
}
'''


def check(stage,resources,java_home,gson,joml,output):
    output=Path(output);output.mkdir(parents=True,exist_ok=True);files=[]
    for relative,text in STUBS.items():
        path=output/'fixtures'/relative;path.parent.mkdir(parents=True,exist_ok=True);path.write_text(text);files.append(path)
    harness=output/'CheckProgressive.java';harness.write_text(HARNESS);files.append(harness)
    root=Path(__file__).resolve().parents[2]/'src/main/java/com/atlanticpho/destiny2mod';files.append(root/'perk/NativePerkStats.java')
    files.extend(root/'client/animation/statemachine'/(name+'.java') for name in ('NativeProgressiveController','SourceAnimationProviders','NativeAnimationInputSession','NativeAnimationFiringInput','NativeAnimationRandomInput','NativeAnimationParameters','NativeParameterInterpolation','NativeAnimationLayerClock'))
    dependencies=str(gson)+';'+str(joml)
    subprocess.run([str(Path(java_home)/'bin/javac.exe'),'-cp',dependencies,'-d',str(output),*map(str,files)],check=True)
    subprocess.run([str(Path(java_home)/'bin/java.exe'),'-cp',str(output)+';'+dependencies,'CheckProgressive',str(stage),str(resources)],check=True)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for field in ('stage','resources','java-home','gson','joml','output'):p.add_argument('--'+field,required=True)
    a=p.parse_args();check(a.stage,a.resources,a.java_home,a.gson,a.joml,a.output)
