"""Compile real provider + NativePerkStats evaluators, with MC services as fixtures.

The fixture supplies socket selection / live effect inputs, not curve arithmetic.
Original op1 machine-code outputs and all owned 37-gun initial samples are checked.
"""
import argparse
from pathlib import Path
import subprocess


STUBS={
'net/minecraft/world/item/ItemStack.java':'''package net.minecraft.world.item;
import com.atlanticpho.destiny2mod.component.ModDataComponents.PerkData;
public class ItemStack {public PerkData data;public PerkData get(Object x){return data;}}
''',
'com/atlanticpho/destiny2mod/component/ModDataComponents.java':'''package com.atlanticpho.destiny2mod.component;
public class ModDataComponents {
 public static final java.util.function.Supplier<Object> WEAPON_PERK_DATA=Object::new;
 public record Id(String getNamespace,String getPath){}
 public record PerkData(Id selected){ public Id archetype(){return null;}public Id barrel(){return selected;}
 public Id magazine(){return null;}public Id selectedTrait1(){return null;}public Id selectedTrait2(){return null;}public Id selectedOrigin(){return null;} }
}
''',
'com/atlanticpho/destiny2mod/perk/WeaponPerkRegistry.java':'''package com.atlanticpho.destiny2mod.perk;
public class WeaponPerkRegistry {public record Definition(Long inventory_hash){}
public static Definition getPerk(String id){return new Definition(Long.parseLong(id));}}
''',
'com/atlanticpho/destiny2mod/perk/SharedPerkEffects.java':'''package com.atlanticpho.destiny2mod.perk;
public class SharedPerkEffects {public static double value;public static double stat(net.minecraft.world.item.ItemStack s,String k){return value;}}
''',
'com/atlanticpho/destiny2mod/item/GunDataAccess.java':'''package com.atlanticpho.destiny2mod.item;
public class GunDataAccess {public record Data(com.atlanticpho.destiny2mod.perk.NativePerkStats getNativePerkStats){}
public static java.util.Optional<Data> gunData(net.minecraft.world.item.ItemStack s){return java.util.Optional.empty();}}
'''}

HARNESS='''import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents.*;
import net.minecraft.world.item.ItemStack;
public class CheckAnimationProviders {
 static final Gson gson=new Gson();static int checks;
 static JsonObject read(Path p)throws Exception{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}
 static void same(double a,double b){if(Math.abs(a-b)>Math.max(1e-6,Math.abs(b)*2e-6))throw new AssertionError(a+" != "+b);checks++;}
 static void bits(float a,float b){if(Float.floatToIntBits(a)!=Float.floatToIntBits(b))throw new AssertionError(a+" != "+b);checks++;}
 static void rejects(Runnable action){try{action.run();}catch(IllegalArgumentException|IllegalStateException e){checks++;return;}throw new AssertionError("missing input accepted");}
 static JsonObject literal(double v){JsonObject x=new JsonObject();x.addProperty("op","constant");x.addProperty("value",v);return x;}
 static JsonObject program(JsonObject source,JsonObject expression){var p=new JsonObject();p.addProperty("schema",1);p.addProperty("kind","native_barrel_animation_providers");p.add("source",source.deepCopy());
  var rows=new JsonArray();for(int slot:new int[]{4,5,22,23,24,25,28,29}){var r=new JsonObject();r.addProperty("index",slot);r.addProperty("status","expression");r.add("expression",expression.deepCopy());rows.add(r);}p.add("providers",rows);return p;}
 public static void main(String[] a)throws Exception {
  ItemStack stack=new ItemStack();int weapons=0,unresolved=0,chargeInputs=0;
  try(var paths=Files.list(Path.of(a[0]))){for(Path p:paths.filter(x->x.toString().endsWith(".json")&&!x.getFileName().toString().equals("audit.json")).toList()){
   var definition=read(p);String slug=p.getFileName().toString().replace(".json","");
   var data=read(Path.of(a[1],"assets/destiny2_gunpack/data/guns",slug+"_data.json"));
   var owner=gson.fromJson(data.get("source_perk_stats"),NativePerkStats.class);var providers=new SourceAnimationProviders(definition,owner);
   for(var e:definition.getAsJsonArray("providers")){var row=e.getAsJsonObject();int slot=row.get("index").getAsInt();
    if(row.has("initial_audit_sample"))same(providers.value(slot,stack,Map.of()),row.get("initial_audit_sample").getAsDouble());
    else if(row.get("status").getAsString().equals("blocked")){rejects(()->providers.value(slot,stack,Map.of()));unresolved++;}
   }
   if(owner.base.containsKey("2961396640")){
    // Source fusion bolt-count curves have plateaus: +10 can correctly give
    // the same result. Exercise both raw-domain ends through the live path.
    SharedPerkEffects.value=-1000;float before=providers.value(4,stack,Map.of());
    SharedPerkEffects.value=1000;float after=providers.value(4,stack,Map.of());SharedPerkEffects.value=0;
    if(before==after)throw new AssertionError("Owned charge-time provider ignored live raw investment");
    chargeInputs++;checks++;
   }
   weapons++;
  }}
  var source=JsonParser.parseString("{\\"inventory_hash\\":7,\\"component\\":\\"owned\\",\\"sha256\\":\\"digest\\",\\"group\\":\\"one\\"}").getAsJsonObject();
  var owner=gson.fromJson("{\\"schema\\":1,\\"base\\":{\\"rate\\":20},\\"slots\\":[{\\"column\\":\\"barrels\\",\\"initial\\":\\"101\\",\\"values\\":{\\"101\\":{\\"rate\\":10},\\"202\\":{\\"rate\\":40}}}]}",NativePerkStats.class);
  owner.source=gson.fromJson(source,NativePerkStats.Source.class);
  var curve=JsonParser.parseString("{\\"op\\":\\"curve\\",\\"stat\\":\\"rate\\",\\"minimum\\":0,\\"maximum\\":100,\\"values\\":[2,4]}").getAsJsonObject();
  var providers=new SourceAnimationProviders(program(source,curve),owner);var dynamic=providers.sourceProviders(stack,Map.of());
  same(dynamic.value(4),2.6);stack.data=new PerkData(new Id("destiny2mod","202"));same(dynamic.value(4),3.2);
  SharedPerkEffects.value=20;same(dynamic.value(4),3.6);curve.addProperty("fixed_input",25);
  same(new SourceAnimationProviders(program(source,curve),owner).value(4,stack,Map.of()),2.5);
  SharedPerkEffects.value=0;stack.data=null;
  var conditional=new JsonObject();conditional.addProperty("op","conditional");conditional.addProperty("condition","native_owner_entity_flag_38c");
  conditional.add("if_true",literal(.7));conditional.add("if_false",literal(.2));var gated=new SourceAnimationProviders(program(source,conditional),owner);
  rejects(()->gated.value(4,stack,Map.of()));same(gated.value(4,stack,Map.of("native_owner_entity_flag_38c",false)),.2);same(gated.value(4,stack,Map.of("native_owner_entity_flag_38c",true)),.7);
  var bad=source.deepCopy();bad.addProperty("component","other");rejects(()->new SourceAnimationProviders(program(bad,literal(1)),owner));
  var oracle=read(Path.of(a[2]));int nativeCases=0;
  for(var e:oracle.getAsJsonArray("cases")){var c=e.getAsJsonObject();if(!c.get("kind").getAsString().equals("multi")||c.get("operation").getAsInt()!=1||c.get("count").getAsInt()==0)continue;
   var expr=new JsonObject();expr.addProperty("op","bounded_complement");var args=new JsonArray();args.add(literal(c.getAsJsonArray("args").get(0).getAsDouble()));expr.add("args",args);
   bits(new SourceAnimationProviders(program(source,expr),owner).value(4,stack,Map.of()),c.getAsJsonArray("outputs").get(0).getAsFloat());nativeCases++;
  }
  same(SourceAnimationProviders.scheduledRate(100),10);same(SourceAnimationProviders.scheduledRate(50),20);rejects(()->SourceAnimationProviders.scheduledRate(0));
  if(weapons!=37||unresolved!=0||nativeCases!=20||chargeInputs!=3)throw new AssertionError("Unexpected fixture coverage "+weapons+"/"+unresolved+"/"+nativeCases+"/"+chargeInputs);
  System.out.println("PASS "+checks+" checks; 37 owned guns, zero blocked slots, 3 live charge-time inputs, dynamic socket/live perk/fixed curve, explicit conditions, 20 native op1 bit comparisons");
 }
}
'''


def check(exports,resources,oracle,java_home,gson,output):
    output=Path(output);output.mkdir(parents=True,exist_ok=True);files=[]
    for relative,text in STUBS.items():
        path=output/'fixtures'/relative;path.parent.mkdir(parents=True,exist_ok=True);path.write_text(text);files.append(path)
    harness=output/'CheckAnimationProviders.java';harness.write_text(HARNESS);files.append(harness)
    source=Path(__file__).resolve().parents[2]/'src/main/java/com/atlanticpho/destiny2mod'
    files.extend(source/path for path in ('perk/NativePerkStats.java','client/animation/statemachine/SourceAnimationProviders.java','client/animation/statemachine/NativeAnimationFiringInput.java'))
    subprocess.run([str(Path(java_home)/'bin/javac.exe'),'-cp',str(gson),'-d',str(output),*map(str,files)],check=True)
    subprocess.run([str(Path(java_home)/'bin/java.exe'),'-cp',str(output)+';'+str(gson),'CheckAnimationProviders',str(exports),str(resources),str(oracle)],check=True)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('exports','resources','oracle','java-home','gson','output'):p.add_argument('--'+name,required=True)
    a=p.parse_args();check(a.exports,a.resources,a.oracle,a.java_home,a.gson,a.output)
