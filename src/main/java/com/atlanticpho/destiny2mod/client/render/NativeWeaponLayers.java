package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeWeaponLayerPlayer;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.google.gson.JsonParser;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Quaternionf;

/** Native weapon-owner controls scoped around every held-model consumer.
 * MC accepted shots produce weapon_firing; no shot restarts the source clock.
 * Profile and state are per weapon/holder, never shared mutable model poses. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeWeaponLayers implements AutoCloseable {
    public static final Definitions DEFINITIONS=new Definitions();
    private static volatile Map<ResourceLocation,NativeWeaponLayerPlayer.Definition> definitions=Map.of();
    private static final Map<LivingEntity,Session> SESSIONS=new WeakHashMap<>();
    private static Object world;
    private static long nextSession;
    public static long appliedFrames,confirmedShots;
    private static final class Session {
        ResourceLocation gun;String identity;ItemStack stack;int slot;
        NativeWeaponLayerPlayer player;double updated=Double.NaN,lastShot=Double.NEGATIVE_INFINITY,interval;
        Map<String,Quaternionf> rotations=Map.of();long serial,frames,shots;
    }
    public record Snapshot(long serial,long frames,long shots,float phase,float speed,Map<String,Quaternionf> rotations) {}
    private final Map<BedrockPart,Quaternionf> previous=new LinkedHashMap<>();
    private NativeThermalWeaponParts thermal;
    private NativeWeaponLayers(){}
    /** Shader/world changes retire mutable owners, not valid static streams. */
    public static void reload(){SESSIONS.clear();world=null;}
    private static void changed(){var mc=Minecraft.getInstance();if(world!=mc.level){SESSIONS.clear();world=mc.level;}}
    static NativeWeaponLayerPlayer.Definition profile(ResourceLocation gun){return definitions.get(gun);}
    public static final class Definitions extends net.minecraft.server.packs.resources.SimplePreparableReloadListener<Map<ResourceLocation,NativeWeaponLayerPlayer.Definition>> {
        private static final String DIRECTORY="native/",SUFFIX="_weapon_layers.json";
        private Definitions(){}
        @Override protected Map<ResourceLocation,NativeWeaponLayerPlayer.Definition> prepare(net.minecraft.server.packs.resources.ResourceManager resources,net.minecraft.util.profiling.ProfilerFiller profiler){
            var profiles=new LinkedHashMap<ResourceLocation,NativeWeaponLayerPlayer.Definition>();
            for(var entry:NativeResourceIndex.json(resources,id->id.getPath().endsWith(SUFFIX)).entrySet()){
                var source=entry.getKey();String path=source.getPath();
                var gun=ResourceLocation.fromNamespaceAndPath(source.getNamespace(),path.substring(DIRECTORY.length(),path.length()-SUFFIX.length()));
                NativeWeaponLayerPlayer.Definition definition;
                try(var reader=entry.getValue().openAsReader()){
                    definition=new NativeWeaponLayerPlayer.Definition(JsonParser.parseReader(reader).getAsJsonObject());
                }catch(Exception error){Destiny2Mod.LOGGER.error("Invalid original owned weapon layer {}",gun,error);continue;}
                profiles.put(gun,definition);
            }
            return Map.copyOf(profiles);
        }
        @Override protected void apply(Map<ResourceLocation,NativeWeaponLayerPlayer.Definition> loaded,net.minecraft.server.packs.resources.ResourceManager resources,net.minecraft.util.profiling.ProfilerFiller profiler){
            NativeWeaponLayers.reload();definitions=loaded;
        }
    }
    private static int slot(LivingEntity owner){return owner instanceof net.minecraft.world.entity.player.Player p?p.getInventory().selected:-1;}
    private static boolean matches(Session s,LivingEntity owner,ItemStack stack){
        var gun=IGun.getIGunOrNull(stack);String identity=ShotContext.weaponId(stack);
        return gun!=null&&s.gun.equals(gun.getGunId(stack))&&s.slot==slot(owner)
            &&(!identity.isEmpty()?identity.equals(s.identity):s.stack==stack);
    }
    private static Session session(LivingEntity owner,ItemStack stack){
        changed();var gun=IGun.getIGunOrNull(stack);if(gun==null||owner==null||owner.level()!=Minecraft.getInstance().level)return null;
        var id=gun.getGunId(stack);var document=profile(id);if(document==null)return null;
        var old=SESSIONS.get(owner);if(old!=null&&matches(old,owner,stack))return old;
        var s=new Session();s.gun=id;s.identity=ShotContext.weaponId(stack);s.stack=stack;s.slot=slot(owner);
        s.serial=++nextSession;s.player=document.newPlayer();SESSIONS.put(owner,s);return s;
    }
    /** Duplicate local/server notifications merely refresh a timestamp. */
    public static void confirmedShot(LivingEntity owner,ItemStack notifiedStack){
        var held=owner.getMainHandItem();var a=IGun.getIGunOrNull(held);var b=IGun.getIGunOrNull(notifiedStack);
        if(a==null||b==null||!a.getGunId(held).equals(b.getGunId(notifiedStack)))return;
        String notifiedIdentity=ShotContext.weaponId(notifiedStack);
        if(!notifiedIdentity.isEmpty()&&!notifiedIdentity.equals(ShotContext.weaponId(held)))return;
        var s=session(owner,held);if(s==null)return;
        var data=GunDataAccess.gunData(held).orElse(null);if(data==null)return;
        // A successful projectile remains a firing input for its actual cadence
        // interval. One MC tick accounts for packet/tick quantization; it is not
        // a recovered Destiny barrel-property producer.
        long acceptedInterval=NativeMaterialFiringInput.acceptedInterval(owner,notifiedStack);
        s.interval=Math.max(.05,(acceptedInterval>0?acceptedInterval:data.getShootInterval(owner,a.getFireMode(held)))/1000.0)+.05;
        s.lastShot=NativeWeaponEffects.effectElapsedSeconds();s.shots++;confirmedShots++;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post ignored){changed();SESSIONS.entrySet().removeIf(e->!e.getKey().isAlive()||!matches(e.getValue(),e.getKey(),e.getKey().getMainHandItem()));}
    /** The owner clock keeps running while a model is culled, hidden by a GUI,
     * or rendered in a different perspective. Rendering only consumes its pose. */
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre ignored){
        changed();if(Minecraft.getInstance().isPaused())return;
        for(var entry:SESSIONS.entrySet())if(matches(entry.getValue(),entry.getKey(),entry.getKey().getMainHandItem()))
            advance(entry.getValue(),entry.getKey(),entry.getKey().getMainHandItem());
    }
    private static void advance(Session s,LivingEntity owner,ItemStack stack){
        double now=NativeWeaponEffects.effectElapsedSeconds();if(now==s.updated)return;
        float dt=Double.isNaN(s.updated)?0:(float)Math.max(0,now-s.updated);s.updated=now;
        var mc=Minecraft.getInstance();
        boolean firing=Double.isFinite(s.lastShot)&&now>=s.lastShot&&now-s.lastShot<=s.interval&&owner.isAlive();
        if(owner instanceof IGunOperator operator)firing&=!operator.getSynReloadState().getStateType().isReloading();
        var heat=com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack);
        firing&=!heat.overheated()&&!heat.venting();
        if(owner==mc.player)firing&=mc.screen==null&&mc.options.keyAttack.isDown()
            &&!IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading;
        // Ammo was already consumed by the accepted shot. Testing the remaining
        // magazine here incorrectly stopped the rotor on the final round.
        float previous=s.player.phase();
        if(dt==0)s.player.advanceClock(0,firing);
        else while(dt>0){float step=Math.min(dt,1f/60f);s.player.advanceClock(step,firing);dt-=step;}
        if(s.frames==0||previous!=s.player.phase())s.rotations=s.player.sample(s.player.phase());
        s.frames++;
    }
    public static NativeWeaponLayers begin(BedrockGunModel model,ItemStack stack,LivingEntity owner){
        var scope=new NativeWeaponLayers();
        try{
        scope.thermal=NativeThermalWeaponParts.begin(model,stack,owner);if(owner==null)return scope;
        var s=session(owner,stack);if(s==null)return scope;advance(s,owner,stack);
        for(var e:s.rotations.entrySet()){
            var part=model.getNode(e.getKey());if(part==null)throw new IllegalStateException("Source weapon layer bone missing: "+e.getKey());
            scope.previous.put(part,new Quaternionf(part.additionalQuaternion));part.additionalQuaternion.mul(e.getValue());
        }
        appliedFrames++;return scope;
        }catch(Throwable failure){scope.close();throw failure;}
    }
    public static Snapshot snapshot(LivingEntity owner){var s=SESSIONS.get(owner);if(s==null)return null;return new Snapshot(s.serial,s.frames,s.shots,s.player.phase(),s.player.speed(),Map.copyOf(s.rotations));}
    @Override public void close(){try{previous.forEach((part,rotation)->part.additionalQuaternion.set(rotation));previous.clear();}finally{if(thermal!=null)thermal.close();}}
}
