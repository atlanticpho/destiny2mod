package com.atlanticpho.destiny2mod.ability;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
/** The current MC first-landed pulse owns creation. Source resources do not replace MC damage/fuse values. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeArcPulseEvents {
    private record Key(UUID owner,long cast){}
    private record Live(ServerPlayer owner,ServerLevel level,ArcPulseImpactPacket birth,Set<UUID> viewers){}
    private static final Map<Key,Live> LIVE=new LinkedHashMap<>();
    public static void detonated(ServerPlayer owner,long cast,int projectile,UUID projectileUuid,Vec3 point){
        if(cast<=0||!GuardianPlayerInstances.canPublish(owner)||!GuardianLoadouts.isArc(owner))return;
        var key=new Key(owner.getUUID(),cast);if(LIVE.containsKey(key))return;
        long now=owner.level().getGameTime();var birth=new ArcPulseImpactPacket(owner.getId(),owner.getUUID(),cast,now,now,projectile,projectileUuid,point,false);
        var value=new Live(owner,owner.serverLevel(),birth,new HashSet<>());LIVE.put(key,value);publish(value,birth);
    }
    private static ArcPulseImpactPacket publication(Live c,byte state){var b=c.birth();return new ArcPulseImpactPacket(b.ownerId(),b.ownerUuid(),b.castIdentity(),b.serverTick(),c.level().getGameTime(),b.projectileId(),b.projectileUuid(),b.position(),state);}
    private static void send(ServerPlayer viewer,ArcPulseImpactPacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(ArcPulseImpactPacket.TYPE))NetworkHandler.sendToClientPlayer(p,viewer);}
    private static void publish(Live c,ArcPulseImpactPacket p){for(var viewer:c.level().players())if(viewer==c.owner()||viewer.distanceToSqr(p.position())<96*96||c.viewers().contains(viewer.getUUID())){send(viewer,p);c.viewers().add(viewer.getUUID());}}
    public static void recipient(ArcGrenadeContactPacket hit) {
        var field=LIVE.get(new Key(hit.ownerUuid(),hit.paid()));
        if(field==null)return;
        for(var viewer:field.level().players()){
            if(viewer!=field.owner()&&viewer.distanceToSqr(hit.point())>=96*96)continue;
            if(!viewer.connection.hasChannel(ArcGrenadeContactPacket.TYPE))continue;
            if(field.viewers().add(viewer.getUUID()))send(viewer,publication(field,ArcPulseImpactPacket.CREATED));
            NetworkHandler.sendToClientPlayer(hit,viewer);
        }
    }
    public static void cancel(ServerPlayer owner){
        for(var it=LIVE.values().iterator();it.hasNext();){
            var c=it.next();
            if(c.owner()!=owner)continue;
            publish(c,publication(c,ArcPulseImpactPacket.CANCELLED));
            it.remove();
        }
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){
        for(var it=LIVE.values().iterator();it.hasNext();){
            var c=it.next();var p=c.owner();
            if(!p.isAlive()||p.isRemoved()||p.hasDisconnected()||p.serverLevel()!=c.level()||!GuardianLoadouts.isArc(p)||!GuardianPlayerInstances.canPublish(p)){
                publish(c,publication(c,ArcPulseImpactPacket.CANCELLED));
                it.remove();
            }
            else if(c.level().getEntity(c.birth().projectileUuid())==null){
                publish(c,publication(c,ArcPulseImpactPacket.FIELD_ENDED));
                it.remove();
            }
            // Natural retirement does not truncate the receiver's independent source clock.
        }
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){if(!(e.getEntity()instanceof ServerPlayer viewer))return;for(var c:LIVE.values())if((c.owner()==e.getTarget()||c.birth().projectileUuid().equals(e.getTarget().getUUID()))&&c.level()==viewer.serverLevel()){if(c.viewers().add(viewer.getUUID()))send(viewer,publication(c,ArcPulseImpactPacket.CREATED));}}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){LIVE.clear();}
    private NativeArcPulseEvents(){}
}
