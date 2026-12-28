package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.HunterSolarKnifeLifecyclePacket;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** One paid action. Existing MC three/five attacks do not become native counts. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeHunterSolarKnifeEvents {
    // Selected Trick cast C33BCE Work1/8 -> C33B74 -> C33B67:
    // 77C837 converts CPU+128 to effect+78 = 6,765,660 source ticks;
    // 77CA80 writes stopNow+78 to effect+80. That is 201 MC ticks,
    // not an arbitrary maximum. The real paid drain probe observed both
    // heads already stopped, but still live after the old transport STOP.
    private static final int TRICK_SELECTED_SOURCE_TAIL_MC_TICKS=201;
    // MC delivery grace after the source tail; it changes transport retention,
    // never the authored emission, record lifetime or original stop deadline.
    private static final int MC_SOURCE_TAIL_TRANSPORT_GRACE_TICKS=20;
    private record Key(UUID owner,long cast){}
    private static final class Cast {
        final CastDelivery delivery=new CastDelivery();
        final ServerPlayer owner;final ServerLevel level;final long hash,id,start;final int duration;
        final LinkedHashMap<Long,HunterSolarKnifeLifecyclePacket> events=new LinkedHashMap<>();
        final Map<Integer,Integer> projectiles=new LinkedHashMap<>();long deadline;boolean released,ended;Vec3 lastPoint,lastDirection;
        Cast(ServerPlayer p,long hash,long id,long tick,int duration){owner=p;level=p.serverLevel();this.hash=hash;this.id=id;start=tick;this.duration=duration;deadline=tick+duration+140;lastPoint=p.getEyePosition();lastDirection=p.getLookAngle();}
    }
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();

    public static void accepted(ServerPlayer owner,long hash,long identity,long start,int duration){
        if(!HunterSolarKnifeLifecyclePacket.owns(hash)||identity<=0)return;var key=new Key(owner.getUUID(),identity);if(ACTIVE.containsKey(key))return;
        if(ACTIVE.size()>=256){var first=ACTIVE.entrySet().iterator().next();stop(first.getKey(),first.getValue());}
        var c=new Cast(owner,hash,identity,start,duration);ACTIVE.put(key,c);publish(c,0,-1,-1,start,start+duration,owner.getEyePosition(),owner.getLookAngle());
    }
    private static Cast find(GuardianSkillProjectileEntity p){if(!HunterSolarKnifeLifecyclePacket.owns(p.inventoryHash())||!(p.getOwner()instanceof ServerPlayer owner))return null;var c=ACTIVE.get(new Key(owner.getUUID(),p.castIdentity()));return c!=null&&c.hash==p.inventoryHash()&&c.level==p.level()?c:null;}
    public static void released(GuardianSkillProjectileEntity p,int ordinal){var c=find(p);if(c==null||ordinal<0||c.projectiles.containsKey(p.getId()))return;c.released=true;c.projectiles.put(p.getId(),ordinal);c.deadline=Math.max(c.deadline,p.birthGameTime()+p.payload().lifetimeTicks()+60L);publish(c,1,ordinal,p.getId(),p.level().getGameTime(),p.birthGameTime()+p.payload().lifetimeTicks(),p.position(),p.launchDirection());}
    public static void contact(GuardianSkillProjectileEntity p,Vec3 point){var c=find(p);if(c==null)return;var ordinal=c.projectiles.get(p.getId());if(ordinal==null)return;publish(c,3,ordinal,p.getId(),p.level().getGameTime(),c.deadline,point,p.launchDirection());}
    public static void removed(GuardianSkillProjectileEntity p,String reason){var c=find(p);if(c==null)return;var ordinal=c.projectiles.get(p.getId());if(ordinal==null)return;publish(c,4,ordinal,p.getId(),p.level().getGameTime(),c.deadline,p.position(),p.launchDirection());}
    public static void castEnded(ServerPlayer owner,long identity,boolean released){var key=new Key(owner.getUUID(),identity);var c=ACTIVE.get(key);if(c==null||c.ended)return;c.ended=true;long now=c.level.getGameTime();
        // The actual end stops any still-running cast head. Its already
        // stopped children may retain their earlier original tail deadlines.
        if(c.hash==4016776972L&&c.released)c.deadline=Math.max(c.deadline,now+TRICK_SELECTED_SOURCE_TAIL_MC_TICKS+MC_SOURCE_TAIL_TRANSPORT_GRACE_TICKS);
        publish(c,2,-1,-1,now,c.deadline,owner.getEyePosition(),owner.getLookAngle());if(!released&&!c.released)stop(key,c);}
    private static long eventKey(int phase,int ordinal){return Integer.toUnsignedLong(phase)<<32|Integer.toUnsignedLong(ordinal);}
    private static void publish(Cast c,int phase,int ordinal,int entity,long tick,long deadline,Vec3 point,Vec3 direction){long key=eventKey(phase,ordinal);if(c.events.containsKey(key))return;c.lastPoint=point;c.lastDirection=direction;var p=new HunterSolarKnifeLifecyclePacket(c.owner.getId(),c.hash,c.id,phase,ordinal,entity,tick,Math.max(tick,deadline),point,direction,c.released);c.events.put(key,p);

        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug("[HunterSolarKnifeLifecycle] hash={} cast={} phase={} ordinal={} entity={} tick={}",c.hash,c.id,phase,ordinal,entity,tick);
        for(var viewer:c.level.players())if(viewer==c.owner||viewer.distanceToSqr(point)<96*96)c.delivery.publish(viewer,c.events.values(),p,NativeHunterSolarKnifeEvents::send);}
    private static void send(ServerPlayer viewer,HunterSolarKnifeLifecyclePacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(HunterSolarKnifeLifecyclePacket.TYPE))NetworkHandler.sendToClientPlayer(p.publishedAt(viewer.serverLevel().getGameTime()),viewer);}
    private static void stop(Key key,Cast c){long now=c.level.getGameTime();publish(c,5,-1,-1,now,now,c.lastPoint,c.lastDirection);ACTIVE.remove(key,c);}
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){if(!(e.getEntity()instanceof ServerPlayer viewer))return;for(var c:ACTIVE.values())if(c.level==viewer.serverLevel()&&(e.getTarget()==c.owner||c.projectiles.containsKey(e.getTarget().getId())))c.delivery.catchUp(viewer,c.events.values(),NativeHunterSolarKnifeEvents::send);}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){for(var row:List.copyOf(ACTIVE.entrySet())){var c=row.getValue();if(c.level.getGameTime()>=c.deadline||!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner))stop(row.getKey(),c);}}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();}
    private NativeHunterSolarKnifeEvents(){}
}
