package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.SolarGrenadeLifecyclePacket;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Publishes only already accepted MC callbacks for the one complete Solar Grenade skill. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeSolarGrenadeEvents {
    private static final int[] REPLAY_ORDER={SolarGrenadeLifecyclePacket.CAST,SolarGrenadeLifecyclePacket.RELEASE,
        SolarGrenadeLifecyclePacket.FIELD,SolarGrenadeLifecyclePacket.CAST_END};
    private record Key(UUID owner,long cast) {}
    private static final class Cast {
        final ServerPlayer owner;final ServerLevel level;final long identity;
        final Map<Integer,SolarGrenadeLifecyclePacket> phases=new LinkedHashMap<>();
        final long scopeDeadline;final boolean touchOfFlame;
        int projectile=-1;long field;boolean released;
        Cast(ServerPlayer p,long identity,long deadline) { owner=p;level=p.serverLevel();this.identity=identity;touchOfFlame=SolarPassives.has(p,SolarPassives.TOUCH);scopeDeadline=deadline+(touchOfFlame?TOUCH_EXTENSION:0); }
    }
    // 80A5AD9E lifetime uses 2 * 42771EB3 seconds in addition to its base.
    static final int TOUCH_EXTENSION=2*20;
    static boolean touchOfFlame(ServerPlayer owner,long identity) {
        var cast=ACTIVE.get(new Key(owner.getUUID(),identity));
        return cast!=null && cast.level==owner.level() && cast.touchOfFlame;
    }
    private static final int LIMIT=256;
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();
    public static void accepted(ServerPlayer owner,long hash,long identity,long start,int duration) {
        NativeArcboltEvents.accepted(owner,hash,identity,start,duration);
        NativeThermiteGrenadeEvents.accepted(owner,hash,identity,start,duration);
        NativeFusionGrenadeEvents.accepted(owner,hash,identity,start,duration);
        NativeIncendiaryGrenadeEvents.accepted(owner,hash,identity,start,duration);
        NativeHealingGrenadeEvents.accepted(owner,hash,identity,start,duration);
        NativeTripmineGrenadeEvents.accepted(owner,hash,identity,start,duration);
        NativeSwarmGrenadeEvents.accepted(owner,hash,identity,start,duration);
        NativeFireboltGrenadeEvents.accepted(owner,hash,identity,start,duration);
        if(hash!=SolarGrenadeLifecyclePacket.INVENTORY_HASH)return;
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
        publish(cast,SolarGrenadeLifecyclePacket.CAST,start,start+duration,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO,0);
    }
    public static void released(GuardianSkillProjectileEntity projectile) {
        NativeArcboltEvents.released(projectile);
        NativeThermiteGrenadeEvents.released(projectile);
        NativeFusionGrenadeEvents.released(projectile);
        NativeIncendiaryGrenadeEvents.released(projectile);
        NativeHealingGrenadeEvents.released(projectile);
        NativeTripmineGrenadeEvents.released(projectile);
        NativeSwarmGrenadeEvents.released(projectile);
        NativeFireboltGrenadeEvents.released(projectile);
        if(projectile.inventoryHash()!=SolarGrenadeLifecyclePacket.INVENTORY_HASH||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var cast=ACTIVE.get(new Key(owner.getUUID(),projectile.castIdentity()));
        if(cast==null||cast.owner!=owner||cast.level!=projectile.level()||cast.released)return;
        cast.released=true;cast.projectile=projectile.getId();
        publish(cast,SolarGrenadeLifecyclePacket.RELEASE,projectile.level().getGameTime(),
                projectile.birthGameTime()+projectile.payload().lifetimeTicks(),projectile.position(),projectile.launchDirection(),Vec3.ZERO,0);
    }
    public static void fieldStarted(ServerPlayer owner,GuardianSkillProjectileEntity projectile,long fieldIdentity,
                                    Vec3 point,Vec3 direction,Vec3 normal,float radius,int fieldDuration) {
        NativeThermiteGrenadeEvents.fieldStarted(owner,projectile,fieldIdentity,point,direction,normal,radius,fieldDuration);
        NativeFusionGrenadeEvents.fieldStarted(owner,projectile,fieldIdentity,point,direction,normal,radius,fieldDuration);
        NativeIncendiaryGrenadeEvents.fieldStarted(owner,projectile,fieldIdentity,point,direction,normal,radius,fieldDuration);
        NativeHealingGrenadeEvents.fieldStarted(owner,projectile,fieldIdentity,point,direction,normal,radius,fieldDuration);
        NativeTripmineGrenadeEvents.fieldStarted(owner,projectile,fieldIdentity,point,direction,normal,radius,fieldDuration);
        NativeSwarmGrenadeEvents.fieldStarted(owner,projectile,fieldIdentity,point,direction,normal,radius,fieldDuration);
        NativeFireboltGrenadeEvents.fieldStarted(owner,projectile,fieldIdentity,point,direction,normal,radius,fieldDuration);
        if(projectile.inventoryHash()!=SolarGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var cast=ACTIVE.get(new Key(owner.getUUID(),projectile.castIdentity()));
        if(cast==null||cast.owner!=owner||cast.level!=owner.serverLevel())return;
        cast.field=fieldIdentity;
        publish(cast,SolarGrenadeLifecyclePacket.FIELD,owner.level().getGameTime(),owner.level().getGameTime()+fieldDuration,
                point,direction,normal,radius);
    }
    /**Normal animation completion retires only cast presentation after a real release. */
    public static void castEnded(ServerPlayer owner,long hash,long identity,boolean released) {
        NativeArcboltEvents.castEnded(owner,hash,identity,released);
        NativeThermiteGrenadeEvents.castEnded(owner,hash,identity,released);
        NativeFusionGrenadeEvents.castEnded(owner,hash,identity,released);
        NativeIncendiaryGrenadeEvents.castEnded(owner,hash,identity,released);
        NativeHealingGrenadeEvents.castEnded(owner,hash,identity,released);
        NativeTripmineGrenadeEvents.castEnded(owner,hash,identity,released);
        NativeSwarmGrenadeEvents.castEnded(owner,hash,identity,released);
        NativeFireboltGrenadeEvents.castEnded(owner,hash,identity,released);
        if(hash!=SolarGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var key=new Key(owner.getUUID(),identity);var cast=ACTIVE.get(key);
        if(cast==null||cast.owner!=owner)return;
        long now=cast.level.getGameTime();
        publish(cast,SolarGrenadeLifecyclePacket.CAST_END,now,now,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO,0);
        if(!released&&!cast.released)stop(key,cast);
    }
    public static void fieldStopped(ServerPlayer owner,long hash,long identity,long fieldIdentity) {
        fieldStopped(owner,hash,identity,fieldIdentity,false);
    }
    public static void fieldStopped(ServerPlayer owner,long hash,long identity,long fieldIdentity,boolean natural) {
        NativeThermiteGrenadeEvents.fieldStopped(owner,hash,identity,fieldIdentity,natural);
        NativeFusionGrenadeEvents.fieldStopped(owner,hash,identity,fieldIdentity,natural);
        NativeIncendiaryGrenadeEvents.fieldStopped(owner,hash,identity,fieldIdentity,natural);
        NativeHealingGrenadeEvents.fieldStopped(owner,hash,identity,fieldIdentity,natural);
        NativeTripmineGrenadeEvents.fieldStopped(owner,hash,identity,fieldIdentity,natural);
        NativeSwarmGrenadeEvents.fieldStopped(owner,hash,identity,fieldIdentity,natural);
        NativeFireboltGrenadeEvents.fieldStopped(owner,hash,identity,fieldIdentity,natural);
        if(hash!=SolarGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var key=new Key(owner.getUUID(),identity);var cast=ACTIVE.get(key);
        if(cast!=null&&cast.owner==owner&&cast.field==fieldIdentity)stop(key,cast);
    }
    /**A projectile removed before impact has no field to retain. Impact removal follows fieldStarted. */
    public static void projectileRemoved(GuardianSkillProjectileEntity projectile) {
        NativeArcboltEvents.projectileRemoved(projectile);
        NativeThermiteGrenadeEvents.projectileRemoved(projectile);
        NativeFusionGrenadeEvents.projectileRemoved(projectile);
        NativeIncendiaryGrenadeEvents.projectileRemoved(projectile);
        NativeHealingGrenadeEvents.projectileRemoved(projectile);
        NativeTripmineGrenadeEvents.projectileRemoved(projectile);
        NativeSwarmGrenadeEvents.projectileRemoved(projectile);
        NativeFireboltGrenadeEvents.projectileRemoved(projectile);
        if(projectile.inventoryHash()!=SolarGrenadeLifecyclePacket.INVENTORY_HASH||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var key=new Key(owner.getUUID(),projectile.castIdentity());var cast=ACTIVE.get(key);
        if(cast!=null&&cast.owner==owner&&cast.projectile==projectile.getId()&&cast.field==0)stop(key,cast);
    }
    private static void publish(Cast c,int phase,long tick,long deadline,Vec3 point,Vec3 direction,Vec3 normal,float radius) {
        var p=new SolarGrenadeLifecyclePacket(c.owner.getId(),c.identity,phase,tick,deadline,c.projectile,c.field,point,direction,normal,radius,c.released,c.touchOfFlame);
        c.phases.put(phase,p);
        for(var viewer:c.level.players())if(viewer==c.owner||viewer.distanceToSqr(point)<96*96) {
            //A viewer near an impact need not have tracked the thrower. Preserve the accepted
            //creation snapshot and release timestamp before publishing its later field phase.
            if(phase!=SolarGrenadeLifecyclePacket.CAST&&phase!=SolarGrenadeLifecyclePacket.STOP) {
                var start=c.phases.get(SolarGrenadeLifecyclePacket.CAST);if(start!=null)send(viewer,start);
                if(phase!=SolarGrenadeLifecyclePacket.RELEASE) {
                    var release=c.phases.get(SolarGrenadeLifecyclePacket.RELEASE);if(release!=null)send(viewer,release);
                }
            }
            send(viewer,p);
        }
    }
    private static void send(ServerPlayer viewer,SolarGrenadeLifecyclePacket p) {
        if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(SolarGrenadeLifecyclePacket.TYPE))
            NetworkHandler.sendToClientPlayer(p,viewer);
    }
    private static void stop(Key key,Cast c) {
        var last=c.phases.values().stream().reduce((a,b)->b).orElseThrow();long now=c.level.getGameTime();
        publish(c,SolarGrenadeLifecyclePacket.STOP,now,now,last.position(),last.direction(),last.normal(),last.radius());ACTIVE.remove(key,c);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e) {
        if(!(e.getEntity() instanceof ServerPlayer viewer)||!(e.getTarget() instanceof ServerPlayer owner))return;
        for(var c:ACTIVE.values())if(c.owner==owner&&c.level==viewer.serverLevel())
            //Original accepted timestamps/deadlines survive replay; replay does not restart a source clock.
            for(int phase:REPLAY_ORDER) {
                var p=c.phases.get(phase);if(p!=null)send(viewer,p);
            }
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        for(var row:List.copyOf(ACTIVE.entrySet())) {
            var c=row.getValue();
            if(c.level.getGameTime()>=c.scopeDeadline||!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()
                    ||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner))stop(row.getKey(),c);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();}
    private NativeSolarGrenadeEvents(){}
}
