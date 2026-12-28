package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Transport for one paid Hammer of Sol. No packet creates damage or selects a source branch. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeHammerOfSolEvents {
    private record Key(UUID owner,long cast){}
    private static final class Cast {
        final CastDelivery delivery=new CastDelivery();
        final ServerPlayer owner;final ServerLevel level;final long id,start,deadline;final int maximum;
        final Map<Long,HammerOfSolLifecyclePacket> events=new LinkedHashMap<>();final Map<Integer,Integer> projectiles=new LinkedHashMap<>();final Map<Integer,Long> actionIdentities=new LinkedHashMap<>();
        int ordinal,remaining;boolean ended;
        Cast(ServerPlayer p,long id,long start,int maximum){owner=p;level=p.serverLevel();this.id=id;this.start=start;this.maximum=maximum;remaining=maximum;deadline=start+maximum+400L;}
    }
    private static final Map<Key,Cast> CASTS=new LinkedHashMap<>();

    public static void accepted(ServerPlayer owner,GuardianActionPacket action,int maximum){
        if(action==null||action.action()!=86||action.instance()<=0||maximum<=0)return;var key=new Key(owner.getUUID(),action.instance());if(CASTS.containsKey(key))return;
        if(CASTS.size()>=256){var first=CASTS.entrySet().iterator().next();stop(first.getKey(),first.getValue());}
        var c=new Cast(owner,action.instance(),action.start(),maximum);CASTS.put(key,c);publish(c,0,-1,-1,-1,c.start,owner.getEyePosition(),owner.getLookAngle(),new Vec3(0,1,0));
    }
    private static Cast find(ServerPlayer owner,long cast){var c=CASTS.get(new Key(owner.getUUID(),cast));return c!=null&&c.level==owner.serverLevel()?c:null;}
    private static Cast find(GuardianSkillProjectileEntity p){return p.inventoryHash()==HammerOfSolLifecyclePacket.INVENTORY_HASH&&p.getOwner()instanceof ServerPlayer owner?find(owner,p.castIdentity()):null;}
    public static void held(ServerPlayer owner,long cast,int remaining){var c=find(owner,cast);if(c!=null&&!c.ended){c.remaining=remaining;publish(c,1,-1,-1,-1,c.level.getGameTime(),owner.getEyePosition(),owner.getLookAngle(),new Vec3(0,1,0));}}
    public static int attack(ServerPlayer owner,long cast,int remaining){return attack(owner,cast,remaining,0);}
    public static int attack(ServerPlayer owner,long cast,int remaining,long actionIdentity){var c=find(owner,cast);if(c==null||c.ended)return -1;c.remaining=remaining;int ordinal=c.ordinal++;c.actionIdentities.put(ordinal,actionIdentity);publish(c,2,ordinal,-1,-1,c.level.getGameTime(),owner.getEyePosition(),owner.getLookAngle(),new Vec3(0,1,0));return ordinal;}
    public static void released(GuardianSkillProjectileEntity p,int ordinal){var c=find(p);if(c==null||c.ended||ordinal<0||c.projectiles.putIfAbsent(p.getId(),ordinal)!=null)return;publish(c,3,ordinal,p.getId(),-1,c.level.getGameTime(),p.position(),p.launchDirection(),new Vec3(0,1,0));}
    public static void contact(GuardianSkillProjectileEntity p,int target,Vec3 point,Vec3 normal){var c=find(p);if(c==null)return;var ordinal=c.projectiles.get(p.getId());if(ordinal==null)return;publish(c,4,ordinal,p.getId(),target,c.level.getGameTime(),point,p.getDeltaMovement().lengthSqr()>1e-8?p.getDeltaMovement().normalize():p.launchDirection(),normal);var release=c.events.get(Integer.toUnsignedLong(HammerOfSolLifecyclePacket.RELEASE)<<32|Integer.toUnsignedLong(ordinal));if(release==null||release.projectileId()!=p.getId())throw new IllegalStateException("Actual same-parent release required for basic fragment elapsed");NativeHammerOfSolFragmentEvents.contact(c.owner,c.id,ordinal,p.getId(),release.serverTick(),c.level.getGameTime(),point,p.getDeltaMovement().lengthSqr()>1e-8?p.getDeltaMovement().normalize():p.launchDirection(),normal);}
    /** Sent only after the authority's own region operation returned normally, including zero recipients. */
    public static void regionCompleted(GuardianSkillProjectileEntity p){var c=find(p);if(c==null)return;var ordinal=c.projectiles.get(p.getId());if(ordinal==null)return;var contact=c.events.get(Integer.toUnsignedLong(HammerOfSolLifecyclePacket.CONTACT)<<32|Integer.toUnsignedLong(ordinal));if(contact==null||contact.projectileId()!=p.getId())throw new IllegalStateException("Own HOS contact required before region completion");publish(c,HammerOfSolLifecyclePacket.REGION_COMPLETED,ordinal,p.getId(),contact.targetId(),c.level.getGameTime(),contact.position(),contact.direction(),contact.normal());}
    public static void removed(GuardianSkillProjectileEntity p){var c=find(p);if(c==null)return;var ordinal=c.projectiles.remove(p.getId());if(ordinal!=null)publish(c,5,ordinal,p.getId(),-1,c.level.getGameTime(),p.position(),p.launchDirection(),new Vec3(0,1,0));}
    public static void castEnded(ServerPlayer owner,long cast,boolean released){var c=find(owner,cast);if(c==null)return;if(!released){stop(new Key(owner.getUUID(),cast),c);return;}publish(c,8,-1,-1,-1,c.level.getGameTime(),owner.getEyePosition(),owner.getLookAngle(),new Vec3(0,1,0));}
    public static void ended(ServerPlayer owner,long cast,boolean invalid){var c=find(owner,cast);if(c==null||c.ended)return;if(invalid){stop(new Key(owner.getUUID(),cast),c);return;}c.ended=true;c.remaining=0;publish(c,6,-1,-1,-1,c.level.getGameTime(),owner.getEyePosition(),owner.getLookAngle(),new Vec3(0,1,0));}
    private static void publish(Cast c,int phase,int ordinal,int entity,int target,long tick,Vec3 point,Vec3 direction,Vec3 normal){
        long key=Integer.toUnsignedLong(phase)<<32|Integer.toUnsignedLong(ordinal);if(c.events.containsKey(key))return;
        var p=new HammerOfSolLifecyclePacket(c.owner.getId(),c.id,phase,ordinal,entity,target,tick,Math.max(tick,c.deadline),point,direction,normal,c.remaining,c.maximum,ordinal<0?c.id:c.actionIdentities.getOrDefault(ordinal,0L),c.level.getGameTime());c.events.put(key,p);

        for(var viewer:c.level.players())if(viewer==c.owner||viewer.distanceToSqr(point)<96*96)c.delivery.publish(viewer,c.events.values(),p,NativeHammerOfSolEvents::send);
    }
    private static void send(ServerPlayer viewer,HammerOfSolLifecyclePacket p){if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(HammerOfSolLifecyclePacket.TYPE))NetworkHandler.sendToClientPlayer(p.publishedAt(viewer.serverLevel().getGameTime()),viewer);}
    private static void stop(Key key,Cast c){NativeHammerOfSolFragmentEvents.ownerEnded(c.owner,c.id);c.remaining=0;publish(c,7,-1,-1,-1,c.level.getGameTime(),c.owner.getEyePosition(),c.owner.getLookAngle(),new Vec3(0,1,0));CASTS.remove(key,c);}
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){if(e.getEntity()instanceof ServerPlayer viewer)for(var c:CASTS.values())if(c.level==viewer.serverLevel()&&(e.getTarget()==c.owner||c.projectiles.containsKey(e.getTarget().getId())))c.delivery.catchUp(viewer,c.events.values(),NativeHammerOfSolEvents::send);}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){for(var row:List.copyOf(CASTS.entrySet())){var c=row.getValue();if(c.ended&&c.projectiles.isEmpty()&&!NativeHammerOfSolFragmentEvents.active(c.owner,c.id)){CASTS.remove(row.getKey(),c);continue;}if(c.level.getGameTime()>c.deadline||!c.owner.isAlive()||c.owner.isRemoved()||c.owner.hasDisconnected()||c.owner.serverLevel()!=c.level||!GuardianPlayerInstances.canPublish(c.owner))stop(row.getKey(),c);}}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){CASTS.clear();}
    private NativeHammerOfSolEvents(){}
}
