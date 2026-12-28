package com.atlanticpho.destiny2mod.ability;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
/** The current MC first-landed pulse owns creation. Source resources do not replace MC damage/fuse values. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeArcLightningEvents {
    private record Key(UUID owner,long cast){}
    private record Live(ServerPlayer owner,ServerLevel level,ArcLightningImpactPacket birth){}
    private static final Map<Key,Live> LIVE=new LinkedHashMap<>();
    // Work3: .0001s source emission plus 4.05000019s original maximum particle tail.
    private static final int TRACKING_TAIL_TICKS=82;
    public static void detonated(ServerPlayer owner,long cast,int projectile,UUID projectileUuid,Vec3 point){
        if(cast<=0||!GuardianPlayerInstances.canPublish(owner)||!GuardianLoadouts.isArc(owner))return;
        var key=new Key(owner.getUUID(),cast);if(LIVE.containsKey(key))return;
        long now=owner.level().getGameTime();var birth=new ArcLightningImpactPacket(owner.getId(),owner.getUUID(),cast,now,now,projectile,projectileUuid,point,false);
        var value=new Live(owner,owner.serverLevel(),birth);LIVE.put(key,value);publish(value,birth);
    }
    private static ArcLightningImpactPacket publication(Live c,boolean stop){var b=c.birth();return new ArcLightningImpactPacket(b.ownerId(),b.ownerUuid(),b.castIdentity(),b.serverTick(),c.level().getGameTime(),b.projectileId(),b.projectileUuid(),b.position(),stop);}
    private static void send(ServerPlayer viewer,ArcLightningImpactPacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(ArcLightningImpactPacket.TYPE))NetworkHandler.sendToClientPlayer(p,viewer);}
    private static void publish(Live c,ArcLightningImpactPacket p){for(var viewer:c.level().players())if(viewer==c.owner()||viewer.distanceToSqr(p.position())<96*96)send(viewer,p);}
    public static void cancel(ServerPlayer owner){
        for(var it=LIVE.values().iterator();it.hasNext();){
            var c=it.next();
            if(c.owner()!=owner)continue;
            publish(c,publication(c,true));
            it.remove();
        }
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){
        for(var it=LIVE.values().iterator();it.hasNext();){
            var c=it.next();var p=c.owner();
            if(!p.isAlive()||p.isRemoved()||p.hasDisconnected()||p.serverLevel()!=c.level()||!GuardianLoadouts.isArc(p)||!GuardianPlayerInstances.canPublish(p)){
                publish(c,publication(c,true));
                it.remove();
            }
            else if(c.level().getGameTime()-c.birth().serverTick()>TRACKING_TAIL_TICKS)it.remove();
            // Natural retirement does not truncate the receiver's independent source clock.
        }
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){if(!(e.getEntity()instanceof ServerPlayer viewer))return;for(var c:LIVE.values())if(c.owner()==e.getTarget()&&c.level()==viewer.serverLevel())send(viewer,publication(c,false));}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){LIVE.clear();}
    private NativeArcLightningEvents(){}
}
