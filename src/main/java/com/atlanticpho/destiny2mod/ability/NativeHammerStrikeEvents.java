package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** One accepted cast owns its actual dash/contact, without generated projectiles. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeHammerStrikeEvents {
    private record Key(UUID owner,long cast){}
    private static final class Cast {
        final CastDelivery delivery=new CastDelivery();
        final ServerPlayer owner;final ServerLevel level;final long id,start,deadline;
        final LinkedHashMap<Integer,HammerStrikeLifecyclePacket> phases=new LinkedHashMap<>();boolean released,hitAccepted;
        Cast(ServerPlayer owner,long id,long start,int duration){this.owner=owner;level=owner.serverLevel();this.id=id;this.start=start;deadline=start+duration+140;}
    }
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();

    public static void accepted(ServerPlayer owner,long id,long start,int duration){if(id<=0)return;var key=new Key(owner.getUUID(),id);if(ACTIVE.containsKey(key))return;var c=new Cast(owner,id,start,duration);ACTIVE.put(key,c);publish(c,HammerStrikeLifecyclePacket.CAST,start,start+duration,-1,owner.position(),owner.getLookAngle());}
    private static Cast find(ServerPlayer owner,long id){var c=ACTIVE.get(new Key(owner.getUUID(),id));return c!=null&&c.owner==owner&&c.level==owner.serverLevel()?c:null;}
    public static void released(ServerPlayer owner,long id,Vec3 from,Vec3 direction){var c=find(owner,id);if(c==null||c.released)return;c.released=true;publish(c,HammerStrikeLifecyclePacket.RELEASE,c.level.getGameTime(),c.deadline,-1,from,direction);}
    /** Called at real swept contact before generic hit/element FX. */
    public static boolean contact(ServerPlayer owner,long id,LivingEntity target,Vec3 from,Vec3 direction){var c=find(owner,id);if(c==null||!c.released||c.phases.containsKey(HammerStrikeLifecyclePacket.DASH_END)||c.phases.containsKey(HammerStrikeLifecyclePacket.CONTACT))return false;c.hitAccepted=NativeHammerStrikeDamage.contact(owner,id,target,from,direction);publish(c,HammerStrikeLifecyclePacket.CONTACT,c.level.getGameTime(),c.deadline,target.getId(),target.getBoundingBox().getCenter(),direction);return c.hitAccepted;}
    public static void dashEnded(ServerPlayer owner,long id,boolean cancelled){var c=find(owner,id);if(c==null)return;publish(c,cancelled?HammerStrikeLifecyclePacket.STOP:HammerStrikeLifecyclePacket.DASH_END,c.level.getGameTime(),c.deadline,-1,owner.position(),owner.getLookAngle());if(cancelled)ACTIVE.remove(new Key(owner.getUUID(),id),c);}
    public static void castEnded(ServerPlayer owner,long id,boolean released){var c=find(owner,id);if(c==null)return;publish(c,HammerStrikeLifecyclePacket.CAST_END,c.level.getGameTime(),c.deadline,-1,owner.position(),owner.getLookAngle());if(!released&&!c.released)dashEnded(owner,id,true);}
    private static void publish(Cast c,int phase,long tick,long deadline,int target,Vec3 point,Vec3 direction){if(c.phases.containsKey(phase))return;var packet=new HammerStrikeLifecyclePacket(c.owner.getId(),c.id,phase,tick,deadline,target,point,direction,c.released,c.hitAccepted);c.phases.put(phase,packet);for(var viewer:c.level.players())if(viewer==c.owner||viewer.distanceToSqr(point)<96*96)c.delivery.publish(viewer,c.phases.values(),packet,NativeHammerStrikeEvents::send);}
    private static void send(ServerPlayer viewer,HammerStrikeLifecyclePacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(HammerStrikeLifecyclePacket.TYPE))NetworkHandler.sendToClientPlayer(p,viewer);}
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){if(e.getEntity() instanceof ServerPlayer viewer)for(var c:ACTIVE.values())if(c.owner==e.getTarget()&&c.level==viewer.serverLevel())c.delivery.catchUp(viewer,c.phases.values(),NativeHammerStrikeEvents::send);}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){
        for(var it=ACTIVE.values().iterator();it.hasNext();){
            var c=it.next();
            if(!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner)){// The old scene still owns observers after a dimension move.
                // Publish through the held cast, using its last real old-world
                // point rather than the owner's new dimension coordinates.
                var last=c.phases.sequencedValues().getLast();
                long tick=c.level.getGameTime();
                publish(c,HammerStrikeLifecyclePacket.STOP,tick,Math.max(tick,c.deadline),-1,last.position(),last.direction());
                it.remove();
            }else if(c.level.getGameTime()>c.deadline)it.remove();
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();}
    private NativeHammerStrikeEvents(){}
}
