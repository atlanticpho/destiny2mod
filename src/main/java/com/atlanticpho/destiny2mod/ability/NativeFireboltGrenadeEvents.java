package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.FireboltGrenadeLifecyclePacket;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Publishes only already accepted MC callbacks for the Firebolt MC presentation. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeFireboltGrenadeEvents {
    /** MC uses the selected contact timeline directly; no Fusion lead. */
    public static final int SOURCE_PRESENTATION_LEAD_TICKS=0;
    private record Key(UUID owner,long cast) {}
    private static final class Cast {
        final CastDelivery delivery=new CastDelivery();
        final ServerPlayer owner;final ServerLevel level;final long identity;
        final Map<Integer,FireboltGrenadeLifecyclePacket> phases=new LinkedHashMap<>();
        final long scopeDeadline;
        int projectile=-1;long field;boolean released;
        Cast(ServerPlayer p,long identity,long deadline) { owner=p;level=p.serverLevel();this.identity=identity;scopeDeadline=deadline; }
    }
    private static final int LIMIT=256;
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();
    public static void accepted(ServerPlayer owner,long hash,long identity,long start,int duration) {
        if(hash!=FireboltGrenadeLifecyclePacket.INVENTORY_HASH)return;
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
        publish(cast,FireboltGrenadeLifecyclePacket.CAST,start,start+duration,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO,0);
    }
    public static void released(GuardianSkillProjectileEntity projectile) {
        if(projectile.inventoryHash()!=FireboltGrenadeLifecyclePacket.INVENTORY_HASH||!projectile.payload().kind().equals("grenade")||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var cast=ACTIVE.get(new Key(owner.getUUID(),projectile.castIdentity()));
        if(cast==null||cast.owner!=owner||cast.level!=projectile.level()||cast.released)return;
        cast.released=true;cast.projectile=projectile.getId();
        publish(cast,FireboltGrenadeLifecyclePacket.RELEASE,projectile.level().getGameTime(),
                projectile.birthGameTime()+projectile.payload().lifetimeTicks(),projectile.position(),projectile.launchDirection(),Vec3.ZERO,0);
    }
    public static void fieldStarted(ServerPlayer owner,GuardianSkillProjectileEntity projectile,long fieldIdentity,
                                    Vec3 point,Vec3 direction,Vec3 normal,float radius,int fieldDuration) {
        if(projectile.inventoryHash()!=FireboltGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var cast=ACTIVE.get(new Key(owner.getUUID(),projectile.castIdentity()));
        if(cast==null||cast.owner!=owner||cast.level!=owner.serverLevel())return;
        cast.field=fieldIdentity;
        publish(cast,FireboltGrenadeLifecyclePacket.FIELD,owner.level().getGameTime(),owner.level().getGameTime()+fieldDuration,
                point,direction,normal,radius);
    }
    /** Actual MC scan event. Contact source clock was already started by FIELD. */
    public static void detonating(ServerPlayer owner,long identity,Vec3 point,Vec3 direction,Vec3 normal,float radius) {
        var cast=ACTIVE.get(new Key(owner.getUUID(),identity));if(cast==null||cast.owner!=owner||cast.field==0)return;
        publish(cast,FireboltGrenadeLifecyclePacket.DETONATE,owner.level().getGameTime(),owner.level().getGameTime()+SOURCE_PRESENTATION_LEAD_TICKS,
                point,direction,normal,radius);
    }
    public static void detonated(ServerPlayer owner,long identity,Vec3 point,Vec3 direction,Vec3 normal,float radius) {
        var cast=ACTIVE.get(new Key(owner.getUUID(),identity));if(cast==null||cast.owner!=owner||cast.field==0)return;
        long now=owner.level().getGameTime();publish(cast,FireboltGrenadeLifecyclePacket.BURST,now,now,point,direction,normal,radius);
    }
    /**Normal animation completion retires only cast presentation after a real release. */
    public static void castEnded(ServerPlayer owner,long hash,long identity,boolean released) {
        if(hash!=FireboltGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var key=new Key(owner.getUUID(),identity);var cast=ACTIVE.get(key);
        if(cast==null||cast.owner!=owner)return;
        long now=cast.level.getGameTime();
        publish(cast,FireboltGrenadeLifecyclePacket.CAST_END,now,now,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO,0);
        if(!released&&!cast.released)stop(key,cast);
    }
    public static void fieldStopped(ServerPlayer owner,long hash,long identity,long fieldIdentity,boolean natural) {
        if(hash!=FireboltGrenadeLifecyclePacket.INVENTORY_HASH)return;
        var key=new Key(owner.getUUID(),identity);var cast=ACTIVE.get(key);
        if(cast!=null&&cast.owner==owner&&cast.field==fieldIdentity)stop(key,cast,natural);
    }
    /**A projectile removed before impact has no field to retain. Impact removal follows fieldStarted. */
    public static void projectileRemoved(GuardianSkillProjectileEntity projectile) {
        if(projectile.inventoryHash()!=FireboltGrenadeLifecyclePacket.INVENTORY_HASH||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var key=new Key(owner.getUUID(),projectile.castIdentity());var cast=ACTIVE.get(key);
        if(cast!=null&&cast.owner==owner&&cast.projectile==projectile.getId()&&cast.field==0)stop(key,cast);
    }
    /** Actual selected target and swept child association, retained for late tracking. */
    public static void boltLaunched(GuardianSkillProjectileEntity bolt,int ordinal,LivingEntity target) {
        if(!(bolt.getOwner() instanceof ServerPlayer owner)||ordinal<0||ordinal>=FireboltGrenadeLifecyclePacket.BOLTS)return;
        if(target==null||!target.isAlive()||target.isRemoved()||target.level()!=bolt.level())
            throw new IllegalArgumentException("Actual Firebolt child creation requires its real selected target");
        var c=ACTIVE.get(new Key(owner.getUUID(),bolt.castIdentity()));if(c==null)return;
        var p=new FireboltGrenadeLifecyclePacket(owner.getId(),c.identity,FireboltGrenadeLifecyclePacket.launchPhase(ordinal),c.level.getGameTime(),
            bolt.birthGameTime()+bolt.payload().lifetimeTicks(),bolt.getId(),c.field,bolt.position(),bolt.launchDirection(),Vec3.ZERO,0,true,
            target.getId(),target.getBoundingBox().getCenter());

        if(c.phases.putIfAbsent(FireboltGrenadeLifecyclePacket.launchPhase(ordinal),p)!=null)return;
        for(var viewer:c.level.players())if(viewer==owner||viewer.distanceToSqr(bolt)<96*96)c.delivery.publish(viewer,c.phases.values(),p,NativeFireboltGrenadeEvents::send);
    }
    public static void boltRemoved(GuardianSkillProjectileEntity bolt) {
        if(bolt.inventoryHash()!=FireboltGrenadeLifecyclePacket.INVENTORY_HASH||bolt.payload()==null
            ||!bolt.payload().kind().equals("grenade_child")||!(bolt.getOwner() instanceof ServerPlayer owner))return;
        var c=ACTIVE.get(new Key(owner.getUUID(),bolt.castIdentity()));if(c==null)return;
        for(int i=0;i<FireboltGrenadeLifecyclePacket.BOLTS;i++) {var launch=c.phases.get(FireboltGrenadeLifecyclePacket.launchPhase(i));if(launch==null||launch.projectileId()!=bolt.getId())continue;
            var p=new FireboltGrenadeLifecyclePacket(owner.getId(),c.identity,FireboltGrenadeLifecyclePacket.removalPhase(i),c.level.getGameTime(),c.level.getGameTime(),
                bolt.getId(),c.field,bolt.position(),bolt.getLookAngle(),bolt.surfaceNormal(),0,true);
        if(c.phases.putIfAbsent(FireboltGrenadeLifecyclePacket.removalPhase(i),p)!=null)return;
        for(var viewer:c.level.players())if(viewer==owner||viewer.distanceToSqr(bolt)<96*96)c.delivery.publish(viewer,c.phases.values(),p,NativeFireboltGrenadeEvents::send);
        }
    }
    private static void publish(Cast c,int phase,long tick,long deadline,Vec3 point,Vec3 direction,Vec3 normal,float radius) {
        var p=new FireboltGrenadeLifecyclePacket(c.owner.getId(),c.identity,phase,tick,deadline,c.projectile,c.field,point,direction,normal,radius,c.released);
        if(c.phases.putIfAbsent(phase,p)!=null)return;
        boolean stopping=phase==FireboltGrenadeLifecyclePacket.STOP||phase==FireboltGrenadeLifecyclePacket.NATURAL_STOP;
        for(var viewer:c.level.players()){
            if(stopping){
                if(c.delivery.includes(viewer))send(viewer,p);
            }else if(viewer==c.owner||viewer.distanceToSqr(point)<96*96)
                c.delivery.publish(viewer,c.phases.values(),p,NativeFireboltGrenadeEvents::send);
        }
    }
    private static void send(ServerPlayer viewer,FireboltGrenadeLifecyclePacket p) {
        if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(FireboltGrenadeLifecyclePacket.TYPE))
            NetworkHandler.sendToClientPlayer(p,viewer);
    }
    private static void stop(Key key,Cast c) {
        stop(key,c,false);
    }
    private static void stop(Key key,Cast c,boolean natural) {
        var last=c.phases.get(FireboltGrenadeLifecyclePacket.FIELD);if(last==null)last=c.phases.get(FireboltGrenadeLifecyclePacket.CAST);long now=c.level.getGameTime();
        publish(c,natural?FireboltGrenadeLifecyclePacket.NATURAL_STOP:FireboltGrenadeLifecyclePacket.STOP,now,now,last.position(),last.direction(),last.normal(),last.radius());ACTIVE.remove(key,c);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e) {
        if(!(e.getEntity() instanceof ServerPlayer viewer)||!(e.getTarget() instanceof ServerPlayer owner))return;
        for(var c:ACTIVE.values())if(c.owner==owner&&c.level==viewer.serverLevel())
            c.delivery.catchUp(viewer,c.phases.values(),NativeFireboltGrenadeEvents::send);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        for(var row:List.copyOf(ACTIVE.entrySet())) {
            var c=row.getValue();
            if(c.level.getGameTime()>=c.scopeDeadline||!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()
                    ||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner))stop(row.getKey(),c);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();}
    private NativeFireboltGrenadeEvents(){}
}
