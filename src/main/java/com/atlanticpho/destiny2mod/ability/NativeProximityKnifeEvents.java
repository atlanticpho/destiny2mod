package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.ProximityKnifeLifecyclePacket;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Paid cast association through its real carrier and independent attached lifetime.
 * Callers provide actual event times; this transport invents no native timers. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeProximityKnifeEvents {
    private record Key(UUID owner,long cast){}
    private static final class Cast {
        final CastDelivery delivery=new CastDelivery();
        final ServerPlayer owner;final ServerLevel level;final long id;
        final Map<Long,ProximityKnifeLifecyclePacket> events=new LinkedHashMap<>();
        int projectile=-1,anchor=-1;long deadline;boolean released,attached,terminal;
        Vec3 position,direction,normal=Vec3.ZERO;
        Cast(ServerPlayer owner,long id,long deadline){this.owner=owner;level=owner.serverLevel();this.id=id;this.deadline=deadline;position=owner.getEyePosition();direction=owner.getLookAngle();}
    }
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();

    public static void accepted(ServerPlayer owner,long identity,long start,int duration){
        var p=NativeMeleeGameplay.profile(ProximityKnifeLifecyclePacket.INVENTORY_HASH);if(p==null||identity<=0)return;
        var key=new Key(owner.getUUID(),identity);if(ACTIVE.containsKey(key))return;
        if(ACTIVE.size()>=256){var row=ACTIVE.entrySet().iterator().next();stop(row.getKey(),row.getValue());}
        var c=new Cast(owner,identity,start+duration+p.payload().lifetimeTicks()+p.mechanics().trapTicks()+60L);
        ACTIVE.put(key,c);publish(c,ProximityKnifeLifecyclePacket.CAST,-1,start,start+duration);
    }
    private static Cast find(GuardianSkillProjectileEntity p){
        if(p.inventoryHash()!=ProximityKnifeLifecyclePacket.INVENTORY_HASH||!(p.getOwner()instanceof ServerPlayer owner))return null;
        var c=ACTIVE.get(new Key(owner.getUUID(),p.castIdentity()));return c!=null&&c.owner==owner&&c.level==p.level()?c:null;
    }
    private static Cast find(ServerPlayer owner,long id){var c=ACTIVE.get(new Key(owner.getUUID(),id));return c!=null&&c.owner==owner&&c.level==owner.serverLevel()?c:null;}
    public static void released(GuardianSkillProjectileEntity p){var c=find(p);if(c==null||c.released||c.terminal)return;
        c.released=true;c.projectile=p.getId();c.position=p.position();c.direction=p.launchDirection();
        publish(c,ProximityKnifeLifecyclePacket.RELEASE,-1,p.level().getGameTime(),p.birthGameTime()+p.payload().lifetimeTicks());
    }
    public static void attached(GuardianSkillProjectileEntity p,Entity anchor,Vec3 point,Vec3 normal,long actualDeadline){
        var c=find(p);if(c==null||c.attached||c.terminal)return;c.attached=true;c.anchor=anchor==null?-1:anchor.getId();
        c.position=point;c.direction=p.launchDirection();c.normal=normal;c.deadline=actualDeadline+100;
        publish(c,ProximityKnifeLifecyclePacket.ATTACHED,-1,p.level().getGameTime(),actualDeadline);
    }
    public static void armed(ServerPlayer owner,long id,Vec3 point){var c=find(owner,id);if(c==null||!c.attached||c.terminal)return;c.position=point;publish(c,ProximityKnifeLifecyclePacket.ARMED,-1,c.level.getGameTime(),c.deadline);}
    public static void triggered(ServerPlayer owner,long id,Entity target,Vec3 point,long actualDetonationTick){var c=find(owner,id);if(c==null||!c.attached||c.terminal)return;c.position=point;publish(c,ProximityKnifeLifecyclePacket.TRIGGERED,target==null?-1:target.getId(),c.level.getGameTime(),actualDetonationTick);}
    public static void detonated(ServerPlayer owner,long id,Vec3 point){var c=find(owner,id);if(c==null||c.terminal)return;c.position=point;c.terminal=true;c.deadline=c.level.getGameTime()+100;publish(c,ProximityKnifeLifecyclePacket.DETONATED,-1,c.level.getGameTime(),c.deadline);}
    /** One actual accepted Work29 recipient. It does not admit the native
     * child-selector144 automatically; presentation must keep that separate. */
    public static void regionTarget(ServerPlayer owner,long id,Entity target,Vec3 point){var c=find(owner,id);if(c==null||target==null)return;c.position=point;publish(c,ProximityKnifeLifecyclePacket.REGION_TARGET,target.getId(),c.level.getGameTime(),c.deadline);}
    /** Sent only after the synchronous MC region business operation returned
     * normally, including an empty recipient set. This is not its start cue. */
    public static void regionCompleted(ServerPlayer owner,long id,Vec3 point){var c=find(owner,id);if(c==null)return;var start=c.events.get(eventKey(ProximityKnifeLifecyclePacket.DETONATED,-1));if(start==null||start.serverTick()!=c.level.getGameTime())throw new IllegalStateException("Proximity region completion requires this cast's actual same-tick detonation");c.position=point;publish(c,ProximityKnifeLifecyclePacket.REGION_COMPLETED,-1,c.level.getGameTime(),c.deadline);}
    public static void castEnded(ServerPlayer owner,long id,boolean released){var c=find(owner,id);if(c==null)return;long now=c.level.getGameTime();publish(c,ProximityKnifeLifecyclePacket.CAST_END,-1,now,c.deadline);if(!released&&!c.released)stop(new Key(owner.getUUID(),id),c);}
    /** Carrier retirement after attach transfers its lifetime to the trap. */
    public static void removed(GuardianSkillProjectileEntity p){var c=find(p);if(c!=null&&!c.attached&&!c.terminal)stop(new Key(c.owner.getUUID(),c.id),c);}
    public static void stopped(ServerPlayer owner,long id){var key=new Key(owner.getUUID(),id);var c=ACTIVE.get(key);if(c!=null&&c.owner==owner)stop(key,c);}
    private static long eventKey(int phase,int target){return Integer.toUnsignedLong(phase)<<32|Integer.toUnsignedLong(phase==ProximityKnifeLifecyclePacket.REGION_TARGET?target:-1);}
    private static void publish(Cast c,int phase,int target,long tick,long deadline){
        long key=eventKey(phase,target);if(c.events.containsKey(key))return;
        var p=new ProximityKnifeLifecyclePacket(c.owner.getId(),c.id,phase,c.projectile,c.anchor,target,tick,Math.max(tick,deadline),c.position,c.direction,c.normal,c.released);c.events.put(key,p);

        for(var viewer:c.level.players())if(viewer==c.owner||viewer.distanceToSqr(p.position())<96*96)c.delivery.publish(viewer,c.events.values(),p,NativeProximityKnifeEvents::send);
    }
    private static void send(ServerPlayer viewer,ProximityKnifeLifecyclePacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(ProximityKnifeLifecyclePacket.TYPE))NetworkHandler.sendToClientPlayer(p.publishedAt(viewer.serverLevel().getGameTime()),viewer);}
    private static void stop(Key key,Cast c){c.terminal=true;long now=c.level.getGameTime();publish(c,ProximityKnifeLifecyclePacket.STOP,-1,now,now);ACTIVE.remove(key,c);}
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){if(!(e.getEntity()instanceof ServerPlayer viewer))return;for(var c:ACTIVE.values())if(c.level==viewer.serverLevel()&&(e.getTarget()==c.owner||e.getTarget().getId()==c.projectile||e.getTarget().getId()==c.anchor))c.delivery.catchUp(viewer,c.events.values(),NativeProximityKnifeEvents::send);}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){for(var row:List.copyOf(ACTIVE.entrySet())){var c=row.getValue();if(!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner)){stop(row.getKey(),c);continue;}if(c.level.getGameTime()>=c.deadline){if(c.terminal)ACTIVE.remove(row.getKey(),c);else stop(row.getKey(),c);}}}
    @SubscribeEvent public static void serverStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();}
    private NativeProximityKnifeEvents(){}
}
