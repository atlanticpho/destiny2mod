"""Execute production reload methods with minimal inventory/clock/transport ports.

GunItem bodies are copied verbatim at run time, not reimplemented in the test.
The real client scope reload_completion remains required for packet/render timing.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import subprocess
from pathlib import Path

P='com/atlanticpho/destiny2mod/'
STUBS={
'net/minecraft/resources/ResourceLocation.java':'''package net.minecraft.resources;
public record ResourceLocation(String text){public static ResourceLocation parse(String s){return new ResourceLocation(s);}
public String getNamespace(){return text.split(":")[0];}public String getPath(){return text.split(":")[1];}}''',
P+'component/ModDataComponents.java':'''package com.atlanticpho.destiny2mod.component;
public class ModDataComponents{public static final class Key<T>{private final T fallback;public Key(T v){fallback=v;}public T fallback(){return fallback;}}public record Ref<T>(Key<T> value){public Key<T> get(){return value;}}
public static final Ref<Integer> GUN_AMMO=new Ref<>(new Key<>(0)),GUN_RELOAD_DURATION=new Ref<>(new Key<>(0));
public static final Ref<WeaponPerkData> WEAPON_PERK_DATA=new Ref<>(new Key<>(null));}''',
P+'component/WeaponPerkData.java':'''package com.atlanticpho.destiny2mod.component;
import net.minecraft.resources.ResourceLocation;public class WeaponPerkData{
public ResourceLocation archetype(){return null;}public ResourceLocation barrel(){return null;}public ResourceLocation magazine(){return null;}
public ResourceLocation selectedTrait1(){return null;}public ResourceLocation selectedTrait2(){return null;}public ResourceLocation selectedOrigin(){return null;}}''',
P+'component/AmmoType.java':'package com.atlanticpho.destiny2mod.component;public enum AmmoType{TEST}',
P+'light/ModAttachmentTypes.java':'''package com.atlanticpho.destiny2mod.light;
import com.atlanticpho.destiny2mod.component.ModDataComponents.*;public class ModAttachmentTypes{
public static final Ref<Long> GUN_RELOAD_UNTIL=new Ref<>(new Key<>(0L)),GUN_SHELL_START_TICK=new Ref<>(new Key<>(-1L));
public static final Ref<Integer> GUN_SHELL_START_AMMO=new Ref<>(new Key<>(0));}''',
P+'perk/WeaponPerkRegistry.java':'''package com.atlanticpho.destiny2mod.perk;
public class WeaponPerkRegistry{public record Perk(Long inventory_hash){}public static Perk getPerk(String p){return null;}}''',
P+'perk/SharedPerkEffects.java':'''package com.atlanticpho.destiny2mod.perk;
import net.minecraft.world.item.ItemStack;public class SharedPerkEffects{public static float stat(ItemStack s,String h){return 0;}}''',
'net/minecraft/world/item/ItemStack.java':'''package net.minecraft.world.item;
import java.util.*;import com.atlanticpho.destiny2mod.component.ModDataComponents.Key;
import com.atlanticpho.destiny2mod.item.GunItem;import com.atlanticpho.destiny2mod.perk.SourceReloadTiming;
public class ItemStack{public final Map<Key<?>,Object> data=new HashMap<>();public final GunItem item=new GunItem();
public String id=UUID.randomUUID().toString();public long hash;public int capacity,reserve,consumeCalls;public SourceReloadTiming timing;
public Object getItem(){return item;}@SuppressWarnings("unchecked")public <T>T get(Key<T> k){return (T)data.get(k);}
public <T>T getOrDefault(Key<T> k,T d){T x=get(k);return x==null?d:x;}public <T>void set(Key<T> k,T v){data.put(k,v);}}''',
'net/minecraft/nbt/CompoundTag.java':'''package net.minecraft.nbt;import java.util.*;
public class CompoundTag{private final Map<String,Object> m=new HashMap<>();public boolean contains(String s){return m.containsKey(s);}
public long getLong(String s){return ((Number)m.getOrDefault(s,0L)).longValue();}public int getInt(String s){return ((Number)m.getOrDefault(s,0)).intValue();}
public String getString(String s){return (String)m.getOrDefault(s,"");}public boolean getBoolean(String s){return (Boolean)m.getOrDefault(s,false);}
public CompoundTag getCompound(String s){return (CompoundTag)m.getOrDefault(s,new CompoundTag());}
public void put(String s,CompoundTag v){m.put(s,v);}public void putLong(String s,long v){m.put(s,v);}public void putInt(String s,int v){m.put(s,v);}
public void putString(String s,String v){m.put(s,v);}public void putBoolean(String s,boolean v){m.put(s,v);}public void remove(String s){m.remove(s);}}''',
'net/minecraft/world/level/Level.java':'''package net.minecraft.world.level;public class Level{public long time;public long getGameTime(){return time;}}''',
'net/minecraft/world/entity/LivingEntity.java':'''package net.minecraft.world.entity;public class LivingEntity{}''',
'net/minecraft/server/level/ServerPlayer.java':'''package net.minecraft.server.level;
import java.util.*;import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.ItemStack;import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;import net.minecraft.network.chat.Component;import com.atlanticpho.destiny2mod.component.ModDataComponents.Key;
public class ServerPlayer extends LivingEntity{public final Level world=new Level();public boolean alive=true;public ItemStack held;
public final CompoundTag tag=new CompoundTag();public final Map<Key<?>,Object> data=new HashMap<>();public int finished;
public final Abilities abilities=new Abilities();public final Inventory inventory=new Inventory();public final Menu inventoryMenu=new Menu();
public static class Abilities{public boolean instabuild;}public static class Inventory{public void setChanged(){}}public static class Menu{public void broadcastChanges(){}}
public boolean isAlive(){return alive;}public ItemStack getMainHandItem(){return held;}public Level level(){return world;}
public CompoundTag getPersistentData(){return tag;}public Abilities getAbilities(){return abilities;}public Inventory getInventory(){return inventory;}
@SuppressWarnings("unchecked")public <T>T getData(Key<T> k){return (T)data.getOrDefault(k,k.fallback());}public <T>void setData(Key<T> k,T v){data.put(k,v);}
public void sendSystemMessage(Component c){}}''',
'net/minecraft/network/chat/Component.java':'''package net.minecraft.network.chat;public class Component{public static Component literal(String s){return new Component();}public Component withStyle(Object o){return this;}}''',
'net/minecraft/ChatFormatting.java':'package net.minecraft;public enum ChatFormatting{GRAY}',
P+'entity/shooter/ShooterDataHolder.java':'package com.atlanticpho.destiny2mod.entity.shooter;public class ShooterDataHolder{}',
P+'combat/ShotContext.java':'''package com.atlanticpho.destiny2mod.combat;import net.minecraft.world.item.ItemStack;
public class ShotContext{public static String weaponId(ItemStack s){return s.id;}public static String ensureWeaponId(ItemStack s){return s.id;}}''',
P+'item/AmmoEconomy.java':'''package com.atlanticpho.destiny2mod.item;import net.minecraft.world.item.ItemStack;
public class AmmoEconomy{public static int count(ItemStack s){return s.reserve;}public static void consume(ItemStack s,int n){s.reserve-=n;s.consumeCalls++;}}''',
P+'item/GunDataAccess.java':'''package com.atlanticpho.destiny2mod.item;import net.minecraft.world.item.ItemStack;import com.atlanticpho.destiny2mod.component.AmmoType;
public class GunDataAccess{public static int magazineSize(ItemStack s){return s.capacity;}public static AmmoType ammoType(ItemStack s){return AmmoType.TEST;}
public static boolean hasNativeMagazineCompletion(ItemStack s){return s.timing.hasCompletion(s.hash);}
public static int magazineFeedTicks(ItemStack s,int full){return s.timing.feedTicks(s.hash,full);}
public static int magazineReadyTicks(ItemStack s,int full){return s.timing.readyTicks(s.hash,full);}}''',
P+'perk/WeaponPerkEvents.java':'''package com.atlanticpho.destiny2mod.perk;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;
public class WeaponPerkEvents{public static void onReloadFinished(ServerPlayer p,ItemStack s){p.finished++;}}''',
}

HARNESS='''import java.nio.file.*;import com.google.gson.*;
import net.minecraft.world.item.ItemStack;import net.minecraft.server.level.ServerPlayer;
import com.atlanticpho.destiny2mod.item.GunItem;import com.atlanticpho.destiny2mod.perk.SourceReloadTiming;
import com.atlanticpho.destiny2mod.component.ModDataComponents;import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
public class NativeReloadCompletionCheck{
static int checks;static void require(boolean v,String why){checks++;if(!v)throw new AssertionError(why);}
static ItemStack stack(SourceReloadTiming t,long id,int capacity,int ammo,int reserve){var s=new ItemStack();s.timing=t;s.hash=id;s.capacity=capacity;s.reserve=reserve;s.set(ModDataComponents.GUN_AMMO.get(),ammo);return s;}
static int ammo(ItemStack s){return s.item.getCurrentAmmoCount(s);}static long until(ServerPlayer p){return p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get());}
public static void main(String[] args)throws Exception{Path repo=Path.of(args[0]);int cases=0;
var rows=JsonParser.parseString(Files.readString(repo.resolve("build/reload-feed-next-20261009/native-completion-proof.json"))).getAsJsonObject().getAsJsonArray("weapons");
for(var entry:rows){var row=entry.getAsJsonObject();long id=row.get("inventory_hash").getAsLong();String gun=row.get("gun").getAsString();
var data=JsonParser.parseString(Files.readString(repo.resolve("src/main/resources/data/destiny2_gunpack/data/guns/"+gun+".json"))).getAsJsonObject();
var timing=new Gson().fromJson(data.get("source_reload_timing"),SourceReloadTiming.class);
timing.validate(id);
for(int initial:new int[]{0,1})for(int reserve:new int[]{2,40})for(boolean creative:new boolean[]{false,true})for(int full:new int[]{30,68,100}){
var s=stack(timing,id,20,initial,reserve);var p=new ServerPlayer();p.held=s;p.abilities.instabuild=creative;GunItem.begin(p,s,full);
long feed=timing.feedTicks(id,full),ready=timing.readyTicks(id,full);int fill=creative?20-initial:Math.min(20-initial,reserve);
p.world.time=feed-1;GunItem.tickReload(p,s);require(ammo(s)==initial&&s.reserve==reserve,"pre-feed transfer "+gun);
p.world.time=feed;GunItem.tickReload(p,s);GunItem.tickReload(p,s);
require(ammo(s)==initial+fill&&s.reserve==reserve-(creative?0:fill),"exact feed/once reserves "+gun);
require(s.consumeCalls==(creative?0:1),"repeated same-tick consume "+gun);
if(feed<ready){require(until(p)==ready&&p.finished==0,"native ready remains independent "+gun);p.world.time=ready-1;GunItem.tickReload(p,s);require(until(p)==ready,"not ready early "+gun);}
p.world.time=ready;GunItem.tickReload(p,s);require(until(p)==0&&p.finished==1,"ready fires completion once "+gun);
GunItem.tickReload(p,s);p.world.time=full;GunItem.tickReload(p,s);require(p.finished==1&&s.consumeCalls==(creative?0:1),"tail repeats gameplay completion "+gun);
// Actual interruption settles a due feed before clearing its lock.
s=stack(timing,id,20,initial,reserve);p=new ServerPlayer();p.held=s;p.abilities.instabuild=creative;GunItem.begin(p,s,full);
p.world.time=feed;s.item.interruptReload(null,s,p);require(ammo(s)==initial+fill&&until(p)==0,"same-tick interruption loses earned feed "+gun);
p.world.time=full;GunItem.tickReload(p,s);require(ammo(s)==initial+fill&&s.consumeCalls==(creative?0:1),"cancellation repeats transfer "+gun);
// Early cancel never feeds; switching identity cannot fill replacement.
s=stack(timing,id,20,initial,reserve);p=new ServerPlayer();p.held=s;GunItem.begin(p,s,full);p.world.time=feed-1;s.item.interruptReload(null,s,p);
require(ammo(s)==initial&&s.reserve==reserve&&until(p)==0,"early cancel transfer "+gun);
s=stack(timing,id,20,initial,reserve);p=new ServerPlayer();p.held=s;GunItem.begin(p,s,full);var b=stack(timing,id,20,0,40);p.held=b;p.world.time=full;GunItem.tickReload(p,b);
require(ammo(b)==0&&ammo(s)==initial&&b.reserve==40&&until(p)==0,"same item instance mismatch "+gun);
// After-feed switch preserves only old instance's ammo.
s=stack(timing,id,20,initial,reserve);p=new ServerPlayer();p.held=s;GunItem.begin(p,s,full);p.world.time=feed;GunItem.tickReload(p,s);p.held=b;p.world.time=full;GunItem.tickReload(p,b);
require(ammo(s)==initial+Math.min(20-initial,reserve)&&ammo(b)==0&&until(p)==0,"switch lost old earned feed "+gun);
cases++;
}}
var result=new JsonObject();result.addProperty("status","PASS");result.addProperty("production_method_cases",cases);result.addProperty("assertions",checks);
result.addProperty("current_owned_weapons",rows.size());result.addProperty("actual_client_test",false);result.addProperty("ports","clock, inventory, transport only; production GunItem method bodies extracted verbatim");
Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
}}'''


def method(source, signature):
    start=source.index(signature);brace=source.index('{',start);depth=1;end=brace+1
    while depth:
        depth += (source[end]=='{')-(source[end]=='}');end+=1
    return source[start:end]


def check(repo,output,java_home,gson):
    output.mkdir(parents=True,exist_ok=True);ports=output/'ports'
    for name,value in STUBS.items():
        target=ports/name;target.parent.mkdir(parents=True,exist_ok=True);target.write_text(value,encoding='utf-8')
    actual=_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod')
    source=(actual/'item/GunItem.java').read_text(encoding='utf-8')
    bodies=[method(source,s) for s in ('public int getCurrentAmmoCount(', 'public void interruptReload(',
        'public static void clearReloadSession(', 'public static void tickReload(ServerPlayer',
        'private static void finishReload(', 'private static void finishMagazineReload(', 'private static long[] readReloadSession(')]
    begin=source[source.index('boolean nativeMagazine ='):source.index('// 泵动枪：启动逐发装填会话')]
    head='''package com.atlanticpho.destiny2mod.item;
import net.minecraft.world.item.ItemStack;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.chat.Component;import net.minecraft.ChatFormatting;import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;import com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder;
public class GunItem{
static String ammoName(AmmoType t){return "test";}static void reload(ServerPlayer p,ItemStack s){throw new AssertionError("unexpected automatic reload");}
static void tickShellReload(ServerPlayer p,ItemStack s,long t,int a){throw new AssertionError("ordinary fixture entered shell path");}
public static void begin(ServerPlayer player,ItemStack stack,int duration){Object segmented=null;long now=player.level().getGameTime();
stack.set(ModDataComponents.GUN_RELOAD_DURATION.get(),duration);
'''
    generated=head+begin+'}\n'+'\n'.join(bodies)+'}\n'
    (ports/(P+'item/GunItem.java')).write_text(generated,encoding='utf-8')
    (ports/'NativeReloadCompletionCheck.java').write_text(HARNESS,encoding='utf-8')
    sources=[*ports.rglob('*.java'),actual/'perk/SourceReloadTiming.java',actual/'combat/SourceReloadClock.java',
        actual/'combat/SunshotRules.java',_project_path(repo/'tools/weapon_pipeline/tests/SourceReloadClockCheck.java')]
    subprocess.run([str(java_home/'bin/javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(output),*[str(p) for p in sources]],check=True)
    cp=str(output)+';'+str(gson)
    subprocess.run([str(java_home/'bin/java.exe'),'-cp',cp,'SourceReloadClockCheck',str(repo)],check=True)
    subprocess.run([str(java_home/'bin/java.exe'),'-cp',cp,'NativeReloadCompletionCheck',str(repo),str(output/'result.json')],check=True)
    result=json.loads((output/'result.json').read_text());result['production_method_sha256']=hashlib.sha256(('\n'.join(bodies)+begin).encode()).hexdigest()
    (output/'result.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8');return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('repo','output','java-home','gson'):p.add_argument('--'+key,type=Path,required=True)
    a=p.parse_args();check(a.repo,a.output,a.java_home,a.gson)
