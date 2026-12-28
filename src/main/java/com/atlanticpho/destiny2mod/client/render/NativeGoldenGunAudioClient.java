package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSuperAnimations;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Golden's own activation, held-fire and companion exit banks. Actual MC
 * accepted cast/shot and roaming lifetime admit the events; source media and
 * event actions remain unchanged. No ordinary weapon/dry-fire bank is used. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeGoldenGunAudioClient {
    /** Read-only witness after successful source-event dispatch, not audible acceptance. */
    public record SourceEvent(AbstractClientPlayer owner,long parent,long actionIdentity,String phase) {}

    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/hunter/golden_gun/audio.json");
    private static final NativeSolarWork6.Definition ACTIVATE=new NativeSolarWork6.Definition(
        0x80C38C62,0,17408,0x80D4B2D1,0x32305ABD,NativeSolarWork6.EMPTY_NAME,java.util.List.of(),java.util.List.of());
    private static final NativeSolarWork6.Definition HOLD=new NativeSolarWork6.Definition(
        0x80C38C62,46,45352,0x80D4B2D4,0x4BC75DD6,0x654CA9D6,java.util.List.of(),java.util.List.of());
    private static final NativeSolarWork6.Definition FIRE=new NativeSolarWork6.Definition(
        0x80C45538,0,5824,0x80A6121A,0x0CAD96E8,NativeSolarWork6.EMPTY_NAME,java.util.List.of(),java.util.List.of());
    private record Key(AbstractClientPlayer owner,long parent) {}
    private static final class Ledger {
        final AbstractClientPlayer owner;
        long activation,shot;
        Ledger(AbstractClientPlayer owner){this.owner=owner;}
    }
    private static final class Cast {
        final AbstractClientPlayer owner;
        final long parent;
        final NativeSolarMcAudioPlayback audio;
        long inventory;
        int hold=-1;
        boolean released,ended;
        double last;
        Cast(AbstractClientPlayer owner,long parent,long inventory,double now){
            this.owner=owner;this.parent=parent;this.inventory=inventory;last=now;
            audio=new NativeSolarMcAudioPlayback(owner,parent,PROFILE);
        }
    }
    public record Diagnostics(long activationEvents,long releasedHoldEvents,long shotEvents,long exitEvents,long interrupted,int active) {}
    private static final Map<Key,Cast> CASTS=new HashMap<>();
    private static final Map<Integer,Ledger> LEDGERS=new HashMap<>();
    private static ClientLevel world;
    private static long activationEvents,releasedHoldEvents,shotEvents,exitEvents,interrupted;
    private static boolean golden(long hash){return hash==375052468L||hash==375052469L;}
    public static Diagnostics diagnostics(){return new Diagnostics(activationEvents,releasedHoldEvents,shotEvents,exitEvents,interrupted,CASTS.size());}
    private static boolean present(AbstractClientPlayer owner,ClientLevel level){
        return owner.level()==level&&level.getEntity(owner.getId())==owner&&owner.isAlive()&&!owner.isRemoved();
    }
    private static void reset(){CASTS.values().forEach(c->c.audio.close());CASTS.clear();LEDGERS.clear();world=null;}
    private static Cast cast(AbstractClientPlayer owner,long parent,long inventory,double now){
        var key=new Key(owner,parent);var existing=CASTS.get(key);if(existing!=null)return existing;
        try {
            var created=new Cast(owner,parent,inventory,now);CASTS.put(key,created);return created;
        }catch(RuntimeException error){Destiny2Mod.LOGGER.error("Golden Gun own source audio failed for cast {}",parent,error);return null;}
    }
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        if(event.getEntity() instanceof AbstractClientPlayer player && player.level()==Minecraft.getInstance().level){
            var state=NativeRoamingSuperClient.state(player);
            if(state!=null && golden(state.inventoryHash()))accepted(player);
        }
    }
    // Either half can arrive first. Read only this owner's current pair of packets.
    public static void accepted(AbstractClientPlayer player){
        var mc=Minecraft.getInstance();
        if(world!=mc.level){reset();world=mc.level;}
        if(mc.level==null||player.level()!=mc.level||!player.isAlive()||player.isRemoved())return;
        double now=mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false);
        var state=NativeRoamingSuperClient.state(player);
        int action=GuardianActionClient.actionKind(player);
        if(action!=144&&(state==null||!golden(state.inventoryHash())))return;
        var ledger=LEDGERS.get(player.getId());
        if(ledger==null||ledger.owner!=player){ledger=new Ledger(player);LEDGERS.put(player.getId(),ledger);}
        long identity=GuardianActionClient.actionInstance(player);
        var entry=action==144?NativeSuperAnimations.action(action):null;
        if(entry!=null&&golden(entry.inventoryHash())&&GuardianActionIdentity.valid(identity)
                &&GuardianActionIdentity.cast(identity)>ledger.activation){
            ledger.activation=GuardianActionIdentity.cast(identity);
            var cast=cast(player,identity,0,now);
            if(cast!=null){cast.audio.playMcOneShot(ACTIVATE);activationEvents++;
                }
        }
        if(state==null||!golden(state.inventoryHash())||!GuardianActionIdentity.valid(state.castId()))return;
        var cast=cast(player,state.castId(),state.inventoryHash(),now);if(cast==null)return;
        cast.inventory=state.inventoryHash();
        if(!cast.released&&!cast.ended){cast.released=true;cast.hold=cast.audio.startMcControlled(HOLD);releasedHoldEvents++;
            }
        if(action==187&&!cast.ended&&GuardianActionIdentity.valid(identity)&&GuardianActionIdentity.cast(identity)>ledger.shot){
            ledger.shot=GuardianActionIdentity.cast(identity);cast.audio.playMcOneShot(FIRE);shotEvents++;

        }
    }
    private static void frame(boolean tick){
        var mc=Minecraft.getInstance();if(world!=mc.level){reset();world=mc.level;}
        if(mc.level==null||mc.isPaused())return;
        if(tick&&!LEDGERS.isEmpty())LEDGERS.entrySet().removeIf(e->!present(e.getValue().owner,mc.level));
        if(CASTS.isEmpty())return;
        double now=mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false);
        for(Iterator<Cast> iterator=CASTS.values().iterator();iterator.hasNext();){
            var cast=iterator.next();
            if(!present(cast.owner,mc.level)){cast.audio.close();iterator.remove();interrupted++;continue;}
            var state=NativeRoamingSuperClient.state(cast.owner);
            boolean live=state!=null&&golden(state.inventoryHash())&&state.castId()==cast.parent;
            boolean casting=GuardianActionClient.actionKind(cast.owner)==144&&GuardianActionClient.actionInstance(cast.owner)==cast.parent;
            if(!cast.ended&&!live){
                if(cast.released){cast.ended=true;cast.audio.stop(cast.hold,-1,4);exitEvents++;
                    }
                else if(!casting){cast.audio.close();iterator.remove();interrupted++;continue;}
            }
            cast.audio.frame((float)(Math.max(0,now-cast.last)/20));cast.last=now;
            if(cast.ended&&cast.audio.idle()){cast.audio.close();iterator.remove();}
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event){frame(true);}
    @SubscribeEvent public static void render(RenderFrameEvent.Pre event){if(!CASTS.isEmpty())frame(false);}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){reset();}
    private NativeGoldenGunAudioClient(){}
}
