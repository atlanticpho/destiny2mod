"""Run the production sustained/packet consumers against minimal Minecraft ports.

The ports replace clock, held inventory, sound engine and transport only. The
actual Java session, grain selection, dynamic interval and self-echo guard run.
This is an isolated regression fixture, not a client playback acceptance test.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import subprocess
from pathlib import Path


STUBS = {
'net/minecraft/resources/ResourceLocation.java': '''package net.minecraft.resources;
public record ResourceLocation(String text){public static ResourceLocation parse(String s){return new ResourceLocation(s);}
public static ResourceLocation fromNamespaceAndPath(String n,String p){return parse(n+":"+p);}public String toString(){return text;}}''',
'net/minecraft/world/level/Level.java': '''package net.minecraft.world.level;
public class Level{public long time;public long getGameTime(){return time;}}''',
'net/minecraft/world/entity/Entity.java': '''package net.minecraft.world.entity;
public class Entity{public int id;}''',
'net/minecraft/world/entity/LivingEntity.java': '''package net.minecraft.world.entity;
import java.util.*;import net.minecraft.world.item.ItemStack;import net.minecraft.world.level.Level;
public class LivingEntity extends Entity{public final Level world;public ItemStack held;public boolean alive=true,removed;
public LivingEntity(Level l,int id,ItemStack s){world=l;this.id=id;held=s;}
public UUID getUUID(){return new UUID(0,id);}public Random getRandom(){return new Random(id);}
public Level level(){return world;}public ItemStack getMainHandItem(){return held;}
public boolean isAlive(){return alive;}public boolean isRemoved(){return removed;}}''',
'net/minecraft/world/entity/player/Player.java': '''package net.minecraft.world.entity.player;
import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.ItemStack;import net.minecraft.world.level.Level;
public class Player extends LivingEntity{public static class Inventory{public int selected;}public final Inventory inventory=new Inventory();
public Player(Level l,int id,ItemStack s){super(l,id,s);}public Inventory getInventory(){return inventory;}}''',
'net/minecraft/world/item/ItemStack.java': '''package net.minecraft.world.item;
import net.minecraft.network.*;import net.minecraft.network.codec.*;
public class ItemStack{public String instance,gun="test:gun";public long interval;public boolean valid=true;
public ItemStack(String id,long rate){instance=id;interval=rate;}
public static final StreamCodec<RegistryFriendlyByteBuf,ItemStack> OPTIONAL_STREAM_CODEC=new StreamCodec<>();}''',
'net/minecraft/client/multiplayer/ClientLevel.java': '''package net.minecraft.client.multiplayer;
import java.util.*;import net.minecraft.world.entity.Entity;import net.minecraft.world.level.Level;
public class ClientLevel extends Level{public final Map<Integer,Entity> entities=new HashMap<>();public Entity getEntity(int id){return entities.get(id);}}''',
'net/minecraft/client/Minecraft.java': '''package net.minecraft.client;
import net.minecraft.client.multiplayer.ClientLevel;import net.minecraft.world.entity.player.Player;
import com.atlanticpho.destiny2mod.client.sound.GunSoundInstance;
public class Minecraft{private static final Minecraft INSTANCE=new Minecraft();public static Minecraft getInstance(){return INSTANCE;}
public Player player;public ClientLevel level;public Object screen;public final Options options=new Options();
public static class Options{public final Key keyAttack=new Key();}public static class Key{public boolean down;public boolean isDown(){return down;}}
public static class Sounds{public boolean isActive(GunSoundInstance s){return !s.stopped;}}
public Sounds getSoundManager(){return new Sounds();}public boolean isPaused(){return false;}}''',
'net/neoforged/api/distmarker/Dist.java':'package net.neoforged.api.distmarker;public enum Dist{CLIENT}',
'net/neoforged/bus/api/SubscribeEvent.java':'package net.neoforged.bus.api;public @interface SubscribeEvent{}',
'net/neoforged/fml/common/EventBusSubscriber.java':'''package net.neoforged.fml.common;
import net.neoforged.api.distmarker.Dist;public @interface EventBusSubscriber{String modid();Dist value();}''',
'net/neoforged/neoforge/client/event/ClientTickEvent.java':'package net.neoforged.neoforge.client.event;public class ClientTickEvent{public static class Post{}}',
'com/atlanticpho/destiny2mod/api/item/gun/FireMode.java':'package com.atlanticpho.destiny2mod.api.item.gun;public enum FireMode{AUTO,BURST}',
'com/atlanticpho/destiny2mod/api/item/IGun.java':'''package com.atlanticpho.destiny2mod.api.item;
import net.minecraft.world.item.ItemStack;import net.minecraft.resources.ResourceLocation;import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
public class IGun{public static IGun getIGunOrNull(ItemStack s){return s.valid?new IGun():null;}
public ResourceLocation getGunId(ItemStack s){return ResourceLocation.parse(s.gun);}public FireMode getFireMode(ItemStack s){return FireMode.AUTO;}}''',
'com/atlanticpho/destiny2mod/combat/ShotContext.java':'''package com.atlanticpho.destiny2mod.combat;
import net.minecraft.world.item.ItemStack;public class ShotContext{public static String weaponId(ItemStack s){return s.instance;}}''',
'com/atlanticpho/destiny2mod/item/GunDataAccess.java':'''package com.atlanticpho.destiny2mod.item;
import java.util.*;import net.minecraft.world.item.ItemStack;import net.minecraft.world.entity.LivingEntity;import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
public class GunDataAccess{public record Data(ItemStack stack){public long getBurstShootInterval(){return stack.interval;}
public long getShootInterval(LivingEntity e,FireMode mode){return stack.interval;}}
public static Optional<Data> gunData(ItemStack s){return Optional.of(new Data(s));}}''',
'com/atlanticpho/destiny2mod/client/sound/GunSoundInstance.java':'''package com.atlanticpho.destiny2mod.client.sound;
public class GunSoundInstance{public boolean stopped,loop;public void setStop(){stopped=true;}}''',
'com/atlanticpho/destiny2mod/client/sound/NativeWeaponAudio.java':'''package com.atlanticpho.destiny2mod.client.sound;
import net.minecraft.world.entity.LivingEntity;public class NativeWeaponAudio{public static boolean enclosed(LivingEntity e){return false;}}''',
'com/atlanticpho/destiny2mod/client/sound/NativeFutzBoxProfile.java':'''package com.atlanticpho.destiny2mod.client.sound;
public record NativeFutzBoxProfile(String gun){}''',
'com/atlanticpho/destiny2mod/client/sound/NativeWeaponAudioResources.java':'''package com.atlanticpho.destiny2mod.client.sound;
import net.minecraft.resources.ResourceLocation;import net.minecraft.world.item.ItemStack;
import com.google.gson.JsonObject;import java.util.*;
public class NativeWeaponAudioResources{public static int loads;
public record Definition(Map<String,List<NativeSoundGrainSelector.Definition>> sustainedGrains){}
private static Definition current;
public static void install(JsonObject profile){var views=new HashMap<String,List<NativeSoundGrainSelector.Definition>>();
 for(String view:List.of("local","remote")){var plans=new ArrayList<NativeSoundGrainSelector.Definition>();
  for(var row:profile.getAsJsonObject("sustained").getAsJsonObject(view).getAsJsonArray("grains"))plans.add(NativeSoundGrainSelector.prepare(row.getAsJsonObject()));views.put(view,List.copyOf(plans));}
 current=new Definition(Map.copyOf(views));}
public static Definition definition(ItemStack stack){return current;}
public static NativeFutzBoxProfile tail(ResourceLocation gun){loads++;return new NativeFutzBoxProfile(gun.toString());}}''',
'com/atlanticpho/destiny2mod/combat/SourceRocketTrackingProfile.java':'''package com.atlanticpho.destiny2mod.combat;
public class SourceRocketTrackingProfile{public static Object of(net.minecraft.world.item.ItemStack stack){return null;}}''',
'com/atlanticpho/destiny2mod/client/sound/SoundPlayManager.java':'''package com.atlanticpho.destiny2mod.client.sound;
import java.util.*;import com.google.gson.JsonObject;import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
public class SoundPlayManager{public static JsonObject profile;public static int packetPlays,tailDspCalls;public static final List<String> emitted=new ArrayList<>();
public static GunSoundInstance playClientSound(LivingEntity e,ResourceLocation id,float v,float pitch,int distance,boolean... flags){
if(pitch!=1)throw new AssertionError("Original grain pitch changed");emitted.add(id.toString());var s=new GunSoundInstance();s.loop=flags.length>0&&flags[0];
if(id.toString().contains("grain")&&s.loop)throw new AssertionError("Grain became media-duration loop");return s;}
public static GunSoundInstance playNativeTailSound(LivingEntity e,ResourceLocation id,float v,float pitch,int distance,NativeFutzBoxProfile dsp){
if(dsp==null||!e.getMainHandItem().gun.equals(dsp.gun()))throw new AssertionError("Tail DSP borrowed another weapon profile");
tailDspCalls++;return playClientSound(e,id,v,pitch,distance);}
public static void playShootSound(LivingEntity e,GunDisplayInstance d,ItemStack s){packetPlays++;NativeSustainedAudio.shoot(e,s,profile);}}''',
'com/atlanticpho/destiny2mod/client/resource/GunDisplayInstance.java':'package com.atlanticpho.destiny2mod.client.resource;public class GunDisplayInstance{}',
'com/atlanticpho/destiny2mod/api/TimelessAPI.java':'''package com.atlanticpho.destiny2mod.api;
import java.util.*;import net.minecraft.world.item.ItemStack;import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
public class TimelessAPI{public static Optional<GunDisplayInstance> getGunDisplay(ItemStack s){return Optional.of(new GunDisplayInstance());}}''',
'com/atlanticpho/destiny2mod/client/render/NativeWeaponEffects.java':'''package com.atlanticpho.destiny2mod.client.render;
import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.ItemStack;
public class NativeWeaponEffects{public static int shots;public static void onShot(LivingEntity e,ItemStack s){shots++;}}''',
'com/atlanticpho/destiny2mod/client/render/NativeMaterialFiringInput.java':'''package com.atlanticpho.destiny2mod.client.render;
import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.ItemStack;
public class NativeMaterialFiringInput{public static int shots;public static long interval;
public static void acceptedShot(LivingEntity e,ItemStack s,long rate){shots++;interval=rate;}}''',
'com/atlanticpho/destiny2mod/client/render/GunSurfaceProfiles.java':'''package com.atlanticpho.destiny2mod.client.render;
import net.minecraft.world.item.ItemStack;public class GunSurfaceProfiles{public static int shots;public static void fired(ItemStack s){shots++;}}''',
'net/minecraft/network/FriendlyByteBuf.java':'package net.minecraft.network;public class FriendlyByteBuf{}',
'net/minecraft/network/RegistryFriendlyByteBuf.java':'package net.minecraft.network;public class RegistryFriendlyByteBuf extends FriendlyByteBuf{}',
'net/minecraft/network/codec/StreamCodec.java':'''package net.minecraft.network.codec;
import java.util.function.*;public class StreamCodec<B,T>{public interface Three<X,Y,Z,T>{T build(X x,Y y,Z z);}
public static <B,T,X,Y,Z> StreamCodec<B,T> composite(StreamCodec<B,X> a,Function<T,X> fa,StreamCodec<B,Y> b,Function<T,Y> fb,
StreamCodec<B,Z> c,Function<T,Z> fc,Three<X,Y,Z,T> build){return new StreamCodec<>();}}''',
'net/minecraft/network/codec/ByteBufCodecs.java':'''package net.minecraft.network.codec;
import net.minecraft.network.RegistryFriendlyByteBuf;public class ByteBufCodecs{public static final StreamCodec<RegistryFriendlyByteBuf,Integer> VAR_INT=new StreamCodec<>();
public static final StreamCodec<RegistryFriendlyByteBuf,Long> VAR_LONG=new StreamCodec<>();}''',
'net/minecraft/network/protocol/common/custom/CustomPacketPayload.java':'''package net.minecraft.network.protocol.common.custom;
import net.minecraft.resources.ResourceLocation;public interface CustomPacketPayload{record Type<T extends CustomPacketPayload>(ResourceLocation id){}
Type<? extends CustomPacketPayload> type();}''',
'net/neoforged/neoforge/network/handling/IPayloadContext.java':'''package net.neoforged.neoforge.network.handling;
public class IPayloadContext{public void enqueueWork(Runnable r){r.run();}public Flow flow(){return new Flow();}
public static class Flow{public boolean isClientbound(){return true;}}}'''
}

HARNESS = '''import com.google.gson.*;import java.nio.file.*;
import com.atlanticpho.destiny2mod.client.sound.*;import com.atlanticpho.destiny2mod.network.message.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationFiringInput;
import net.minecraft.client.*;import net.minecraft.client.multiplayer.*;import net.minecraft.world.entity.player.*;import net.minecraft.world.item.*;
import net.neoforged.neoforge.client.event.*;import net.neoforged.neoforge.network.handling.*;
public class SustainedDispatchCheck{
static void require(boolean b,String s){if(!b)throw new AssertionError(s);}
static void tick(Minecraft mc,int time){mc.level.time=time;NativeSustainedAudio.tick(new ClientTickEvent.Post());}
public static void main(String[] args)throws Exception{
var mc=Minecraft.getInstance();mc.level=new ClientLevel();var stack=new ItemStack("held-instance",167);mc.player=new Player(mc.level,1,stack);
mc.level.entities.put(1,mc.player);mc.options.keyAttack.down=true;
var profile=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();SoundPlayManager.profile=profile;NativeWeaponAudioResources.install(profile);
int accepted=0,last=0;int[] moments={0,4,7,9,11,21};long[] intervals={167,140,100,67,500,500};
var firing=new NativeAnimationFiringInput();var usedSlots=new java.util.HashSet<Integer>();
NativeAnimationFiringInput.SourceProviders source=slot->{usedSlots.add(slot);return switch(slot){case 22,23,24,25->0;case 4,5->.2f;case 28,29->.5f;default->throw new AssertionError("Unknown source slot "+slot);};};
NativeAnimationFiringInput.Providers providers=null;
int groups=profile.getAsJsonObject("sustained").getAsJsonObject("local").getAsJsonArray("grains").size();
for(int i=0;i<moments.length;i++){
 for(int t=last+1;t<=moments[i];t++)tick(mc,t);last=moments[i];mc.level.time=last;stack.interval=intervals[i];
 providers=NativeAnimationFiringInput.providers(source,i<3?0:1,1000f/intervals[i]);
 firing.beginUpdate(i==0?0:(moments[i]-moments[i-1])*.05f,true,false,providers);firing.confirmedShot(0,false,providers);
 NativeSustainedAudio.shoot(mc.player,stack,profile);accepted++;
 require(firing.successfulShots()==accepted&&Math.abs(firing.remainingSeconds()-intervals[i]/1000f)<1e-6,"Native firing input lost actual cadence or continuous count");
 firing.endUpdate();
 require(NativeSustainedAudio.grainCount()==(long)accepted*groups,"Cadence not one grain per accepted round");
 require(NativeSustainedAudio.counters()[0]==1,"Acceleration/perk slowdown restarted source onset");
 ServerMessageGunShoot.handle(new ServerMessageGunShoot(1,stack,intervals[i]),new IPayloadContext());
 require(NativeSustainedAudio.grainCount()==(long)accepted*groups&&SoundPlayManager.packetPlays==0,"Self echo replayed grain");
 require(stack.interval==intervals[i],"Audio wrote actual weapon rate");
}
require(com.atlanticpho.destiny2mod.client.render.NativeMaterialFiringInput.shots==0,"Self echo wrote accepted interval");
require(usedSlots.equals(java.util.Set.of(4,5,22,23,24,25,28,29)),"HIP/ADS source providers not selected separately");
firing.beginUpdate(.05f,false,false,providers);require(firing.value()==0,"Native firing gate stayed held after release");firing.endUpdate();firing.reset();require(firing.successfulShots()==0,"Native firing reset retained prior instance count");
var remoteStack=new ItemStack("remote-instance",100);var remote=new Player(mc.level,2,remoteStack);mc.level.entities.put(2,remote);
long before=NativeSustainedAudio.grainCount();ServerMessageGunShoot.handle(new ServerMessageGunShoot(2,remoteStack,remoteStack.interval),new IPayloadContext());
int remoteGroups=profile.getAsJsonObject("sustained").getAsJsonObject("remote").getAsJsonArray("grains").size();
require(NativeSustainedAudio.grainCount()==before+remoteGroups&&SoundPlayManager.packetPlays==1,"Remote source groups changed");
require(com.atlanticpho.destiny2mod.client.render.NativeMaterialFiringInput.shots==1&&com.atlanticpho.destiny2mod.client.render.NativeMaterialFiringInput.interval==remoteStack.interval,"Remote confirmed interval was dropped");
require(com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.shots==1&&com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.shots==1,"Remote surface/effect dispatch lost");
NativeSustainedAudio.stop(remote);mc.options.keyAttack.down=false;tick(mc,last+1);require(NativeSustainedAudio.counters()[3]==0,"Release retained source voice");
require(SoundPlayManager.tailDspCalls==profile.getAsJsonObject("sustained").getAsJsonObject("local").getAsJsonObject("end").getAsJsonArray("outside").size(),"Owned release tail bypassed source DSP dispatch");
before=NativeSustainedAudio.grainCount();tick(mc,last+2);require(NativeSustainedAudio.grainCount()==before,"Release generated rounds");
mc.options.keyAttack.down=true;NativeSustainedAudio.shoot(mc.player,stack,profile);require(NativeSustainedAudio.counters()[0]==3,"Restart did not create new onset");
mc.player.held=new ItemStack("different-held-instance",500);mc.player.inventory.selected=1;tick(mc,last+3);
require(NativeSustainedAudio.counters()[3]==0,"Switch retained old source voice");
NativeSustainedAudio.shoot(mc.player,mc.player.held,profile);NativeSustainedAudio.stop(mc.player);require(NativeSustainedAudio.counters()[3]==0,"Reload retained source voice");
NativeSustainedAudio.shoot(mc.player,mc.player.held,profile);
long startsBeforeReload=NativeSustainedAudio.counters()[0];int profilesBeforeReload=NativeWeaponAudioResources.loads;
int tailsBeforeReload=SoundPlayManager.tailDspCalls;long clearsBefore=NativeSustainedAudio.clearCounters()[0];
require(NativeSustainedAudio.counters()[3]==1,"Resource reload fixture has no live source session");
NativeSustainedAudio.clear();
require(NativeSustainedAudio.counters()[3]==0&&NativeSustainedAudio.clearCounters()[0]==clearsBefore+1
 &&NativeSustainedAudio.clearCounters()[1]==1&&NativeSustainedAudio.clearCounters()[2]>0,"Resource reload retained old bank session");
require(SoundPlayManager.tailDspCalls==tailsBeforeReload,"Resource reload emitted an old bank stop tail");
NativeSustainedAudio.shoot(mc.player,mc.player.held,profile);
require(NativeSustainedAudio.counters()[0]==startsBeforeReload+1&&NativeWeaponAudioResources.loads==profilesBeforeReload+1,
 "Post reload firing reused old session or its DSP profile");
long totalCleared=NativeSustainedAudio.clearCounters()[2];NativeSustainedAudio.clear();NativeSustainedAudio.clear();
require(NativeSustainedAudio.clearCounters()[1]==0&&NativeSustainedAudio.clearCounters()[2]==totalCleared+1,
 "Repeated reload lost cumulative live session cleanup evidence");
var result=new JsonObject();result.addProperty("passed",true);result.addProperty("accepted_variable_rate_rounds",accepted);
result.addProperty("self_echoes_ignored",accepted);result.addProperty("original_local_groups",groups);result.addProperty("original_remote_groups",remoteGroups);
result.addProperty("acceleration_and_perk_slowdown_no_restart",true);result.addProperty("release_switch_reload_clear",true);
result.addProperty("native_firing_gate_current_rate",true);result.addProperty("hip_ads_provider_switch",true);
result.addProperty("original_sample_pitch",true);result.addProperty("actual_client_test",false);
result.addProperty("tail_dsp_owned_profile_dispatch",true);result.addProperty("tail_dsp_profile_lookups",NativeWeaponAudioResources.loads);
result.addProperty("confirmed_remote_interval_forwarded",true);
result.addProperty("resource_reload_clears_live_session_without_tail",true);
result.addProperty("post_reload_firing_loads_new_session_profile",true);
Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
}}
'''


def check(repo, output, java_home, gson, profile):
    output.mkdir(parents=True, exist_ok=True)
    sources = output/'ports'
    for name, value in STUBS.items():
        target=sources/name;target.parent.mkdir(parents=True,exist_ok=True);target.write_text(value,encoding='utf-8')
    harness=sources/'SustainedDispatchCheck.java';harness.write_text(HARNESS,encoding='utf-8')
    actual=_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod')
    java_sources=[*sources.rglob('*.java'),actual/'client/sound/NativeSustainedAudio.java',
        actual/'client/sound/NativeSoundGrainSelector.java',actual/'network/message/ServerMessageGunShoot.java',
        actual/'client/animation/statemachine/NativeAnimationFiringInput.java']
    subprocess.run([str(java_home/'bin/javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(output),*[str(p) for p in java_sources]],check=True)
    subprocess.run([str(java_home/'bin/java.exe'),'-cp',str(output)+';'+str(gson),'SustainedDispatchCheck',str(profile),str(output/'result.json')],check=True)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    for name in ['repo','output','java-home','gson','profile']:parser.add_argument('--'+name,required=True,type=Path)
    args=parser.parse_args();check(args.repo,args.output,args.java_home,args.gson,args.profile)
