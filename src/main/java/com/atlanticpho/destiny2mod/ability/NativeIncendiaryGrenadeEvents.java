package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.IncendiaryGrenadeLifecyclePacket;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Publishes only already accepted MC callbacks for the Incendiary MC presentation. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeIncendiaryGrenadeEvents {
    /** No source Work0 wait exists in C378C2. MC emits at its timed fuse. */
    public static final int SOURCE_PRESENTATION_LEAD_TICKS=0;
    private record Key(UUID owner,long cast) {}
    private static final class Cast {
        final CastDelivery delivery=new CastDelivery();
        final ServerPlayer owner;final ServerLevel level;final long identity;
        final Map<Integer,IncendiaryGrenadeLifecyclePacket> phases=new LinkedHashMap<>();
        final long scopeDeadline;
        int projectile=-1,fuseTicks;long field;boolean released;
        Cast(ServerPlayer p,long identity,long deadline) { owner=p;level=p.serverLevel();this.identity=identity;scopeDeadline=deadline; }
    }
    private static final int LIMIT=256;
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();
    public static void accepted(ServerPlayer owner,long hash,long identity,long start,int duration) {
        if(hash!=IncendiaryGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var profile=NativeGrenadeGameplay.profile(hash);
        if(profile==null||identity<=0)return;
        var key=new Key(owner.getUUID(),identity);
        if(ACTIVE.containsKey(key))return;
        if(ACTIVE.size()>=LIMIT) {
            var oldest=ACTIVE.entrySet().iterator().next();stop(oldest.getKey(),oldest.getValue());
        }
        //Explicit MC maximum scope: accepted animation + current projectile lifetime + configured field.
        var cast=new Cast(owner,identity,start+duration+60L+profile.durationTicks()+profile.delayTicks()+20L);
        ACTIVE.put(key,cast);
        publish(cast,IncendiaryGrenadeLifecyclePacket.CAST,start,start+duration,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO,0);
    }
    public static void released(GuardianSkillProjectileEntity projectile) {
        if(projectile.inventoryHash()!=IncendiaryGrenadeLifecyclePacket.INVENTORY_HASH||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var cast=ACTIVE.get(new Key(owner.getUUID(),projectile.castIdentity()));
        if(cast==null||cast.owner!=owner||cast.level!=projectile.level()||cast.released)return;
        cast.released=true;cast.projectile=projectile.getId();cast.fuseTicks=projectile.payload().fuseTicks();
        publish(cast,IncendiaryGrenadeLifecyclePacket.RELEASE,projectile.level().getGameTime(),
                projectile.birthGameTime()+projectile.payload().lifetimeTicks(),projectile.position(),projectile.launchDirection(),Vec3.ZERO,0);
    }
    public static void fieldStarted(ServerPlayer owner,GuardianSkillProjectileEntity projectile,long fieldIdentity,
                                    Vec3 point,Vec3 direction,Vec3 normal,float radius,int fieldDuration) {
        if(projectile.inventoryHash()!=IncendiaryGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var cast=ACTIVE.get(new Key(owner.getUUID(),projectile.castIdentity()));
        if(cast==null||cast.owner!=owner||cast.level!=owner.serverLevel())return;
        cast.field=fieldIdentity;
        publish(cast,IncendiaryGrenadeLifecyclePacket.FIELD,owner.level().getGameTime(),owner.level().getGameTime()+fieldDuration,
                point,direction,normal,radius);
    }
    /** Actual MC fuse event; C378C2 has no Fusion wait to pre-roll. */
    public static void detonating(ServerPlayer owner,long identity,Vec3 point,Vec3 direction,Vec3 normal,float radius) {
        var cast=ACTIVE.get(new Key(owner.getUUID(),identity));if(cast==null||cast.owner!=owner||cast.field==0)return;
        publish(cast,IncendiaryGrenadeLifecyclePacket.DETONATE,owner.level().getGameTime(),owner.level().getGameTime()+SOURCE_PRESENTATION_LEAD_TICKS,
                point,direction,normal,radius);
    }
    public static void detonated(ServerPlayer owner,long identity,Vec3 point,Vec3 direction,Vec3 normal,float radius) {
        var cast=ACTIVE.get(new Key(owner.getUUID(),identity));if(cast==null||cast.owner!=owner||cast.field==0)return;
        long now=owner.level().getGameTime();publish(cast,IncendiaryGrenadeLifecyclePacket.BURST,now,now,point,direction,normal,radius);
    }
    /**Normal animation completion retires only cast presentation after a real release. */
    public static void castEnded(ServerPlayer owner,long hash,long identity,boolean released) {
        if(hash!=IncendiaryGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var key=new Key(owner.getUUID(),identity);var cast=ACTIVE.get(key);
        if(cast==null||cast.owner!=owner)return;
        long now=cast.level.getGameTime();
        publish(cast,IncendiaryGrenadeLifecyclePacket.CAST_END,now,now,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO,0);
        if(!released&&!cast.released)stop(key,cast);
    }
    public static void fieldStopped(ServerPlayer owner,long hash,long identity,long fieldIdentity,boolean natural) {
        if(hash!=IncendiaryGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var key=new Key(owner.getUUID(),identity);var cast=ACTIVE.get(key);
        if(cast!=null&&cast.owner==owner&&cast.field==fieldIdentity)stop(key,cast,natural);
    }
    /**A projectile removed before impact has no field to retain. Impact removal follows fieldStarted. */
    public static void projectileRemoved(GuardianSkillProjectileEntity projectile) {
        if(projectile.inventoryHash()!=IncendiaryGrenadeLifecyclePacket.INVENTORY_HASH||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var key=new Key(owner.getUUID(),projectile.castIdentity());var cast=ACTIVE.get(key);
        if(cast!=null&&cast.owner==owner&&cast.projectile==projectile.getId()&&cast.field==0)stop(key,cast);
    }
    private static void publish(Cast c,int phase,long tick,long deadline,Vec3 point,Vec3 direction,Vec3 normal,float radius) {
        var p=new IncendiaryGrenadeLifecyclePacket(c.owner.getId(),c.identity,phase,tick,deadline,c.projectile,c.field,point,direction,normal,radius,c.released,c.fuseTicks);
        if(c.phases.putIfAbsent(phase,p)!=null)return;
        boolean stopping=phase==IncendiaryGrenadeLifecyclePacket.STOP||phase==IncendiaryGrenadeLifecyclePacket.NATURAL_STOP;
        for(var viewer:c.level.players()){
            if(stopping){
                if(c.delivery.includes(viewer))send(viewer,p);
            }else if(viewer==c.owner||viewer.distanceToSqr(point)<96*96)
                c.delivery.publish(viewer,c.phases.values(),p,NativeIncendiaryGrenadeEvents::send);
        }
    }
    private static void send(ServerPlayer viewer,IncendiaryGrenadeLifecyclePacket p) {
        if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(IncendiaryGrenadeLifecyclePacket.TYPE))
            NetworkHandler.sendToClientPlayer(p,viewer);
    }
    private static void stop(Key key,Cast c) {
        stop(key,c,false);
    }
    private static void stop(Key key,Cast c,boolean natural) {
        var last=c.phases.get(IncendiaryGrenadeLifecyclePacket.FIELD);if(last==null)last=c.phases.get(IncendiaryGrenadeLifecyclePacket.CAST);long now=c.level.getGameTime();
        publish(c,natural?IncendiaryGrenadeLifecyclePacket.NATURAL_STOP:IncendiaryGrenadeLifecyclePacket.STOP,now,now,last.position(),last.direction(),last.normal(),last.radius());ACTIVE.remove(key,c);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e) {
        if(!(e.getEntity() instanceof ServerPlayer viewer)||!(e.getTarget() instanceof ServerPlayer owner))return;
        for(var c:ACTIVE.values())if(c.owner==owner&&c.level==viewer.serverLevel())
            c.delivery.catchUp(viewer,c.phases.values(),NativeIncendiaryGrenadeEvents::send);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        for(var row:List.copyOf(ACTIVE.entrySet())) {
            var c=row.getValue();
            if(c.level.getGameTime()>=c.scopeDeadline||!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()
                    ||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner))stop(row.getKey(),c);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();}
    private NativeIncendiaryGrenadeEvents(){}
}
