package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.DaybreakFxPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Presentation transport; never changes payment, collision, damage or flight. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeDaybreakFxEvents {
    private static final Vec3 UP=new Vec3(0,1,0);
    private record Key(UUID owner,long cast){}
    private static final class Cast {
        final ServerPlayer owner;final ServerLevel level;final long identity;
        final Map<Long,DaybreakFxPacket> history=new LinkedHashMap<>();
        final Map<Integer,java.lang.ref.WeakReference<LivingEntity>> actualTrackingTargets=new HashMap<>();
        long deadline;boolean ended;int flying;
        Cast(ServerPlayer owner,long id){this.owner=owner;level=owner.serverLevel();identity=id;}
    }
    private static final Map<Key,Cast> CASTS=new LinkedHashMap<>();
    private static long key(int phase,int entity){return Integer.toUnsignedLong(phase)<<32|Integer.toUnsignedLong(entity);}
    private static Cast cast(GuardianSkillProjectileEntity p){return p.inventoryHash()==DaybreakFxPacket.INVENTORY&&p.getOwner()instanceof ServerPlayer owner?CASTS.get(new Key(owner.getUUID(),p.castIdentity())):null;}
    public static void activation(ServerPlayer owner,com.atlanticpho.destiny2mod.network.GuardianActionPacket action){
        var c=CASTS.computeIfAbsent(new Key(owner.getUUID(),action.instance()),unused->new Cast(owner,action.instance()));
        publish(c,DaybreakFxPacket.ACTIVATION,-1,action.start(),owner.position(),owner.getLookAngle(),UP);
    }
    public static void cancelActivation(ServerPlayer owner,long identity){
        var key=new Key(owner.getUUID(),identity);var c=CASTS.get(key);
        if(c!=null)stop(key,c);
    }
    /** After real entity admission, before the initial eye sweep. */
    public static void released(GuardianSkillProjectileEntity p){
        if(p.inventoryHash()!=DaybreakFxPacket.INVENTORY||!p.payload().kind().equals("super_child")||!(p.getOwner()instanceof ServerPlayer owner))return;
        var paid=NativeRoamingSupers.trackingState(owner);
        if(paid==null||paid.inventoryHash()!=DaybreakFxPacket.INVENTORY||paid.castIdentity()!=p.castIdentity())return;
        var c=CASTS.computeIfAbsent(new Key(owner.getUUID(),p.castIdentity()),k->new Cast(owner,p.castIdentity()));
        if(c.level!=p.level())return;
        c.deadline=Math.max(c.deadline,p.birthGameTime()+p.payload().lifetimeTicks());
        publish(c,DaybreakFxPacket.RELEASE,p.getId(),c.level.getGameTime(),p.position(),p.launchDirection(),p.surfaceNormal());
    }
    public static void contact(GuardianSkillProjectileEntity p){var c=cast(p);if(c==null||!c.history.containsKey(key(DaybreakFxPacket.RELEASE,p.getId())))return;publish(c,DaybreakFxPacket.CONTACT,p.getId(),c.level.getGameTime(),p.position(),direction(p),p.surfaceNormal());}
    /** Observe the existing server steering result, including target loss.
     * This does not perform a second target query or change projectile steering. */
    public static void trackingTarget(GuardianSkillProjectileEntity p,LivingEntity selected){
        var c=cast(p);if(c==null)return;
        if(selected==null)c.actualTrackingTargets.remove(p.getId());
        else if(selected.level()==c.level)c.actualTrackingTargets.put(p.getId(),new java.lang.ref.WeakReference<>(selected));
    }
    /** Called only after this real carrier's direct and splash processing returned. */
    public static void regionCompleted(GuardianSkillProjectileEntity p){
        var c=cast(p);if(c==null)return;var contact=c.history.get(key(DaybreakFxPacket.CONTACT,p.getId()));if(contact==null)throw new IllegalStateException("Own Daybreak contact required before returned MC region");
        publish(c,DaybreakFxPacket.REGION_COMPLETED,p.getId(),c.level.getGameTime(),contact.point(),contact.direction(),contact.normal());
    }
    public static void removed(GuardianSkillProjectileEntity p){var c=cast(p);if(c!=null&&c.history.containsKey(key(DaybreakFxPacket.RELEASE,p.getId()))){publish(c,DaybreakFxPacket.REMOVED,p.getId(),c.level.getGameTime(),p.position(),direction(p),p.surfaceNormal());c.actualTrackingTargets.remove(p.getId());}}
    private static Vec3 direction(GuardianSkillProjectileEntity p){return p.getDeltaMovement().lengthSqr()>1e-10?p.getDeltaMovement().normalize():p.launchDirection();}
    private static void publish(Cast c,int phase,int projectile,long tick,Vec3 point,Vec3 direction,Vec3 normal){
        var target=c.actualTrackingTargets.get(projectile);var actual=target==null?null:target.get();
        float parentDistance=phase==DaybreakFxPacket.CONTACT&&actual!=null&&actual.isAlive()&&!actual.isRemoved()&&actual.level()==c.level
            ?(float)(actual.getBoundingBox().getCenter().distanceTo(point)*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK):0;
        var packet=new DaybreakFxPacket(phase,c.owner.getId(),c.identity,projectile,tick,c.level.getGameTime(),Math.max(tick,c.deadline),point,direction,normal,parentDistance);
        if(c.history.putIfAbsent(key(phase,projectile),packet)!=null)return;
        if(phase==DaybreakFxPacket.RELEASE)c.flying++;
        if(phase==DaybreakFxPacket.REMOVED)c.flying--;
        NetworkHandler.sendToTrackingEntityAndSelf(packet,c.owner);
    }
    private static void stop(Key key,Cast c){publish(c,DaybreakFxPacket.STOP,-1,c.level.getGameTime(),c.owner.position(),c.owner.getLookAngle(),UP);CASTS.remove(key);}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var it=CASTS.entrySet().iterator();it.hasNext();){
            var c=it.next().getValue();var owner=c.owner;
            if(owner.getServer()!=event.getServer())continue;
            if(owner.serverLevel()!=c.level||!owner.isAlive()||owner.isRemoved()){
                it.remove();
                publish(c,DaybreakFxPacket.STOP,-1,c.level.getGameTime(),owner.position(),owner.getLookAngle(),UP);
                continue;
            }
            if(!c.ended&&!NativeRoamingSupers.ownsMovementPhase(owner,DaybreakFxPacket.INVENTORY,c.identity)){c.ended=true;publish(c,DaybreakFxPacket.END,-1,c.level.getGameTime(),owner.position(),owner.getLookAngle(),UP);}
            // Preserve deployed carriers and original tails after the super ends.
            if(c.ended&&(c.flying==0||c.level.getGameTime()>c.deadline+200))it.remove();
        }
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){if(event.getEntity()instanceof ServerPlayer viewer&&event.getTarget()instanceof ServerPlayer owner)for(var c:CASTS.values())if(c.owner==owner&&c.level==viewer.serverLevel())for(var packet:c.history.values()){
            if(c.ended&&(packet.phase()==DaybreakFxPacket.ACTIVATION||packet.projectile()>=0&&c.history.containsKey(key(DaybreakFxPacket.REMOVED,packet.projectile()))))continue;
            NetworkHandler.sendToClientPlayer(packet.publishedAt(c.level.getGameTime()),viewer);
        }}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity()instanceof ServerPlayer owner)for(var entry:List.copyOf(CASTS.entrySet()))if(entry.getValue().owner==owner)stop(entry.getKey(),entry.getValue());}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){CASTS.clear();}
    private NativeDaybreakFxEvents(){}
}
