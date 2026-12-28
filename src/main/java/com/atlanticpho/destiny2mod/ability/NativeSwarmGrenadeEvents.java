package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.SwarmGrenadeLifecyclePacket;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Actual MC main projectile and nine distinct child lifecycles, one paid cast. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeSwarmGrenadeEvents {
    public static final int MAX_DRONES=NativeSwarmSourceDeployment.COUNT;
    private record Key(UUID owner,long cast) {}
    private static final class Cast {
        final CastDelivery delivery=new CastDelivery();
        final ServerPlayer owner;final ServerLevel level;final long identity,deadline;
        final Map<Integer,SwarmGrenadeLifecyclePacket> phases=new LinkedHashMap<>();
        final Map<Integer,GuardianSkillProjectileEntity> children=new LinkedHashMap<>();
        int projectile=-1;long field;boolean released,fieldRetired;
        Cast(ServerPlayer owner,long identity,long deadline){this.owner=owner;level=owner.serverLevel();this.identity=identity;this.deadline=deadline;}
    }
    private static final Map<Key,Cast> ACTIVE=new LinkedHashMap<>();

    public static void accepted(ServerPlayer p,long hash,long id,long start,int duration){
        if(hash!=SwarmGrenadeLifecyclePacket.INVENTORY_HASH||id<=0)return;
        var key=new Key(p.getUUID(),id);if(ACTIVE.containsKey(key))return;
        if(ACTIVE.size()>=256){var old=ACTIVE.entrySet().iterator().next();stop(old.getKey(),old.getValue(),false);}
        var c=new Cast(p,id,start+duration+60+80+20);ACTIVE.put(key,c);
        publish(c,0,start,start+duration,-1,p.getEyePosition(),p.getLookAngle(),Vec3.ZERO,0);
    }
    private static Cast cast(GuardianSkillProjectileEntity p){
        if(p.inventoryHash()!=SwarmGrenadeLifecyclePacket.INVENTORY_HASH||!(p.getOwner()instanceof ServerPlayer owner))return null;
        var c=ACTIVE.get(new Key(owner.getUUID(),p.castIdentity()));return c!=null&&c.owner==owner&&c.level==p.level()?c:null;
    }
    public static void released(GuardianSkillProjectileEntity p){
        var c=cast(p);if(c==null||!p.payload().kind().equals("grenade")||c.released)return;
        c.released=true;c.projectile=p.getId();publish(c,1,c.level.getGameTime(),p.birthGameTime()+p.payload().lifetimeTicks(),p.getId(),p.position(),p.launchDirection(),Vec3.ZERO,0);
    }
    public static void fieldStarted(ServerPlayer owner,GuardianSkillProjectileEntity p,long identity,Vec3 point,Vec3 direction,Vec3 normal,float radius,int duration){
        var c=cast(p);if(c==null)return;c.field=identity;
        publish(c,2,c.level.getGameTime(),c.level.getGameTime()+duration,p.getId(),point,direction,normal,radius);
    }
    public static void castEnded(ServerPlayer owner,long hash,long id,boolean released){
        if(hash!=SwarmGrenadeLifecyclePacket.INVENTORY_HASH)return;var key=new Key(owner.getUUID(),id);var c=ACTIVE.get(key);if(c==null)return;
        long now=c.level.getGameTime();publish(c,3,now,now,c.projectile,owner.getEyePosition(),owner.getLookAngle(),Vec3.ZERO,0);
        if(!released&&!c.released)stop(key,c,false);
    }
    public static void fieldStopped(ServerPlayer owner,long hash,long id,long field,boolean natural){
        if(hash!=SwarmGrenadeLifecyclePacket.INVENTORY_HASH)return;var key=new Key(owner.getUUID(),id);var c=ACTIVE.get(key);if(c==null||c.field!=field)return;
        c.fieldRetired=true;if(!natural||c.children.isEmpty())stop(key,c,natural);
    }
    public static void droneLaunched(GuardianSkillProjectileEntity p,int ordinal){
        var c=cast(p);if(c==null||ordinal<0||ordinal>=MAX_DRONES||!p.payload().kind().equals("grenade_child"))return;
        c.children.put(ordinal,p);publish(c,8+ordinal,c.level.getGameTime(),p.birthGameTime()+p.payload().lifetimeTicks(),p.getId(),p.position(),p.launchDirection(),Vec3.ZERO,0);
    }
    /** Only a real swept collision creates this phase, never a lifespan removal. */
    public static void droneContact(GuardianSkillProjectileEntity p){
        var c=cast(p);if(c==null||!p.payload().kind().equals("grenade_child"))return;
        for(var row:c.children.entrySet())if(row.getValue()==p){long now=c.level.getGameTime();publish(c,32+row.getKey(),now,now,p.getId(),p.position(),p.getLookAngle(),p.surfaceNormal(),0);return;}
    }
    public static void projectileRemoved(GuardianSkillProjectileEntity p){
        var c=cast(p);if(c==null)return;var key=new Key(c.owner.getUUID(),c.identity);
        if(p.payload().kind().equals("grenade_child")){
            for(var row:List.copyOf(c.children.entrySet()))if(row.getValue()==p){
                long now=c.level.getGameTime();publish(c,48+row.getKey(),now,now,p.getId(),p.position(),p.getLookAngle(),p.surfaceNormal(),0);c.children.remove(row.getKey());
                if(c.fieldRetired&&c.children.isEmpty())stop(key,c,c.owner.isAlive()&&!c.owner.isRemoved()&&!c.owner.hasDisconnected()&&c.owner.serverLevel()==c.level&&GuardianPlayerInstances.canPublish(c.owner));return;
            }
        }else if(c.projectile==p.getId()&&c.field==0)stop(key,c,false);
    }
    public static void cancelled(ServerPlayer owner){for(var row:List.copyOf(ACTIVE.entrySet()))if(row.getValue().owner==owner)stop(row.getKey(),row.getValue(),false);}
    private static void publish(Cast c,int phase,long tick,long deadline,int projectile,Vec3 point,Vec3 direction,Vec3 normal,float radius){
        var p=new SwarmGrenadeLifecyclePacket(c.owner.getId(),c.identity,phase,tick,deadline,projectile,c.field,point,direction,normal,radius,c.released);if(c.phases.putIfAbsent(phase,p)!=null)return;
        boolean stopping=phase==4||phase==5;
        for(var viewer:c.level.players()){
            if(stopping){
                if(c.delivery.includes(viewer))send(viewer,p);
            }else if(viewer==c.owner||viewer.distanceToSqr(point)<96*96)
                c.delivery.publish(viewer,c.phases.values(),p,NativeSwarmGrenadeEvents::send);
        }
    }
    private static void send(ServerPlayer p,SwarmGrenadeLifecyclePacket packet){if(!(p instanceof net.neoforged.neoforge.common.util.FakePlayer)&&p.connection.hasChannel(SwarmGrenadeLifecyclePacket.TYPE))NetworkHandler.sendToClientPlayer(packet,p);}
    private static void stop(Key key,Cast c,boolean natural){
        if(!ACTIVE.containsKey(key))return;var last=c.phases.get(2);if(last==null)last=c.phases.get(0);long now=c.level.getGameTime();
        publish(c,natural?5:4,now,now,c.projectile,last.position(),last.direction(),last.normal(),last.radius());ACTIVE.remove(key,c);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){
        if(!(e.getEntity()instanceof ServerPlayer viewer)||!(e.getTarget()instanceof ServerPlayer owner))return;
        for(var c:ACTIVE.values())if(c.owner==owner&&c.level==viewer.serverLevel())
            c.delivery.catchUp(viewer,c.phases.values(),NativeSwarmGrenadeEvents::send);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){
        for(var row:List.copyOf(ACTIVE.entrySet())){var c=row.getValue();if(c.level.getGameTime()>=c.deadline||!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner))stop(row.getKey(),c,false);}
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();}
    private NativeSwarmGrenadeEvents(){}
}
