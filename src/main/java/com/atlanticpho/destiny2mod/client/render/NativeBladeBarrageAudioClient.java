package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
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

/** Source-owned Blade event/media on the actual accepted MC cast. The native
 * sequence's branch admission and Wwise buses/DSP remain separate boundaries. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeBladeBarrageAudioClient {
    /** Read-only witness after successful source-event dispatch, not audible acceptance. */
    public record SourceEvent(AbstractClientPlayer owner,long parent,long actionIdentity,String phase) {}

    private static final long INVENTORY=375052471L;
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/hunter/blade_barrage/audio.json");
    private static final NativeSolarWork6.Definition SOURCE=new NativeSolarWork6.Definition(
        0x80C38B1A,1,12440,0x80D4B2C0,0x6C0F502A,NativeSolarWork6.EMPTY_NAME,java.util.List.of(),java.util.List.of());
    private static final double PARENT_DELAY=0.0333000011742115*20;
    private record Key(AbstractClientPlayer owner,long identity) {}
    private record Seen(AbstractClientPlayer owner,long identity) {}
    private static final class Cast {
        final AbstractClientPlayer owner;
        final long identity;
        final int action,duration;
        final double start;
        NativeSolarMcAudioPlayback playback;
        double last;
        boolean started,natural;
        Cast(AbstractClientPlayer owner,long identity,int action,int duration,double now,double elapsed){
            this.owner=owner;this.identity=identity;this.action=action;this.duration=duration;start=now-elapsed;last=now;
        }
        void close(){if(playback!=null)playback.close();}
    }
    public record Diagnostics(long accepted,long sourceEvents,long cancelled,long completed,int active) {}
    private static final Map<Key,Cast> CASTS=new HashMap<>();
    private static final Map<Integer,Seen> SEEN=new HashMap<>();
    private static ClientLevel world;
    private static long accepted,sourceEvents,cancelled,completed;
    public static Diagnostics diagnostics(){return new Diagnostics(accepted,sourceEvents,cancelled,completed,CASTS.size());}
    private static void reset(){CASTS.values().forEach(Cast::close);CASTS.clear();SEEN.clear();world=null;}
    private static boolean present(AbstractClientPlayer p,ClientLevel level){
        return p.level()==level&&level.getEntity(p.getId())==p&&p.isAlive()&&!p.isRemoved();
    }
    public static void accepted(AbstractClientPlayer player,long identity){
        var mc=Minecraft.getInstance();
        if(world!=mc.level){reset();world=mc.level;}
        if(mc.level==null||!present(player,mc.level))return;
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        double now=mc.level.getGameTime()+partial;
        var entry=com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.action(141);
        if(entry==null||entry.inventoryHash()!=INVENTORY)return;
            var seen=SEEN.get(player.getId());
        if(seen!=null&&seen.owner()==player&&GuardianActionIdentity.cast(identity)<=GuardianActionIdentity.cast(seen.identity()))return;
            double elapsed=GuardianActionClient.actionTime(player,partial);
        if(!Double.isFinite(elapsed)||elapsed>=entry.duration())return;
            SEEN.put(player.getId(),new Seen(player,identity));
            CASTS.put(new Key(player,identity),new Cast(player,identity,141,entry.duration(),now,elapsed));accepted++;
    }
    private static void frame(boolean tick){
        var mc=Minecraft.getInstance();
        if(world!=mc.level){reset();world=mc.level;}
        if(mc.level==null||mc.isPaused())return;
        if(tick&&!SEEN.isEmpty())SEEN.entrySet().removeIf(e->!present(e.getValue().owner(),mc.level));
        if(CASTS.isEmpty())return;
        double now=mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false);
        for(Iterator<Cast> it=CASTS.values().iterator();it.hasNext();){
            var cast=it.next();
            if(!present(cast.owner,mc.level)){cast.close();it.remove();cancelled++;continue;}
            double elapsed=now-cast.start;
            boolean same=GuardianActionClient.actionInstance(cast.owner)==cast.identity
                &&GuardianActionClient.actionKind(cast.owner)==cast.action;
            if(!same&&!cast.natural){
                // A naturally expired source cast may finish its original
                // delayed/long media tails. An interrupted action closes them.
                if(elapsed+1<cast.duration){cast.close();it.remove();cancelled++;continue;}
                cast.natural=true;
            }
            if(!cast.started&&elapsed>=PARENT_DELAY){
                cast.started=true;
                try {
                    cast.playback=new NativeSolarMcAudioPlayback(cast.owner,cast.identity,PROFILE);
                    cast.playback.playMcOneShot(SOURCE);sourceEvents++;
                }catch(RuntimeException error){
                    cast.close();it.remove();Destiny2Mod.LOGGER.error("Blade Barrage source audio failed for accepted cast {}",cast.identity,error);continue;
                }

            }
            if(cast.playback!=null){
                double delta=Math.max(0,now-cast.last);cast.playback.frame((float)(delta/20));
                if(cast.playback.idle()){cast.close();it.remove();completed++;continue;}
            }
            cast.last=now;
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event){frame(true);}
    @SubscribeEvent public static void render(RenderFrameEvent.Pre event){if(!CASTS.isEmpty())frame(false);}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){reset();}
    private NativeBladeBarrageAudioClient(){}
}
