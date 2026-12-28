package com.atlanticpho.destiny2mod.ability;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
/** MC lifecycle adapter for the actual paid Arcbolt primary; no synthetic link/target event. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeArcboltEvents {
    private record Key(UUID owner,long cast){}
    private static final class Cast {
        final ServerPlayer owner;final ServerLevel level;final long identity,acceptedTick;final int castDuration;
        GuardianSkillProjectileEntity carrier;ArcboltLifecyclePacket birth,terminal;
        Cast(ServerPlayer p,long id,long tick,int duration){owner=p;level=p.serverLevel();identity=id;acceptedTick=tick;castDuration=duration;}
    }
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();
    // Original W5 CPU128 = 5.05000019 seconds, an upper bound for stopped records.
    public static final int TRACKING_TAIL=102;
    public static void accepted(ServerPlayer p,long hash,long identity,long start,int duration){
        if(hash!=ArcboltLifecyclePacket.INVENTORY_HASH||identity<=0||!GuardianPlayerInstances.canPublish(p)||!GuardianLoadouts.isArc(p))return;
        ACTIVE.putIfAbsent(new Key(p.getUUID(),identity),new Cast(p,identity,start,duration));
    }
    public static void released(GuardianSkillProjectileEntity projectile){
        if(projectile.inventoryHash()!=ArcboltLifecyclePacket.INVENTORY_HASH||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var cast=ACTIVE.get(new Key(owner.getUUID(),projectile.castIdentity()));
        if(cast==null||cast.owner!=owner||cast.level!=projectile.level()||cast.birth!=null)return;
        cast.carrier=projectile;cast.birth=packet(cast,ArcboltLifecyclePacket.RELEASE);publish(cast,cast.birth);
    }
    public static void castEnded(ServerPlayer owner,long hash,long identity,boolean released){
        if(hash!=ArcboltLifecyclePacket.INVENTORY_HASH||released)return;var key=new Key(owner.getUUID(),identity);var cast=ACTIVE.get(key);
        if(cast!=null&&cast.owner==owner&&cast.birth==null)ACTIVE.remove(key,cast);
    }
    public static void projectileRemoved(GuardianSkillProjectileEntity projectile){
        if(projectile.inventoryHash()!=ArcboltLifecyclePacket.INVENTORY_HASH||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var key=new Key(owner.getUUID(),projectile.castIdentity());var cast=ACTIVE.get(key);
        if(cast==null||cast.carrier!=projectile||cast.terminal!=null)return;
        if(!eligible(cast)){publishStop(cast);ACTIVE.remove(key,cast);return;}
        cast.terminal=packet(cast,ArcboltLifecyclePacket.END);publish(cast,cast.terminal);
    }
    private static ArcboltLifecyclePacket packet(Cast c,int phase){var e=c.carrier;return new ArcboltLifecyclePacket(c.owner.getId(),c.owner.getUUID(),c.identity,e.birthGameTime(),c.level.getGameTime(),e.getId(),e.getUUID(),e.position(),e.getDeltaMovement(),phase);}
    private static boolean eligible(Cast c){return c.owner.isAlive()&&!c.owner.isRemoved()&&!c.owner.hasDisconnected()&&c.owner.serverLevel()==c.level&&GuardianPlayerInstances.canPublish(c.owner)&&GuardianLoadouts.isArc(c.owner);}
    private static void send(ServerPlayer viewer,ArcboltLifecyclePacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(ArcboltLifecyclePacket.TYPE))NetworkHandler.sendToClientPlayer(p,viewer);}
    private static void publish(Cast c,ArcboltLifecyclePacket p){for(var viewer:c.level.players())if(viewer==c.owner||viewer.distanceToSqr(p.position())<96*96)send(viewer,p);}
    private static void publishStop(Cast c){if(c.birth!=null)publish(c,packet(c,ArcboltLifecyclePacket.STOP));}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var it=ACTIVE.values().iterator();it.hasNext();){
            var c=it.next();long now=c.level.getGameTime();
            if(!eligible(c)){publishStop(c);it.remove();continue;}
            if(c.birth==null){if(now>c.acceptedTick+c.castDuration+2)it.remove();}
            else if(c.terminal!=null&&now-c.terminal.publicationTick()>TRACKING_TAIL)it.remove();
        }
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){if(!(event.getEntity() instanceof ServerPlayer viewer))return;for(var c:ACTIVE.values())if(c.owner==event.getTarget()&&c.level==viewer.serverLevel()&&c.birth!=null){send(viewer,c.birth);if(c.terminal!=null)send(viewer,c.terminal);}}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){ACTIVE.clear();}
    private NativeArcboltEvents(){}
}
