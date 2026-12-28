package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.BladeBarrageFxPacket;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.network.GuardianDamageReceipt;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Visual transport only. Payment, spawn, damage and cooldown remain in their
 * existing authority. Normal END preserves deployed carriers and source tails. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBladeBarrageEvents {
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final long INVENTORY=375052471L;
    private static final class Cast {
        final ServerPlayer owner;final ServerLevel level;final GuardianActionPacket action;final long deadline;
        final List<BladeBarrageFxPacket> history=new ArrayList<>();
        final Map<Integer,Integer> projectiles=new LinkedHashMap<>();final Set<Integer> contacts=new HashSet<>(),removed=new HashSet<>();
        final Map<Integer,List<GuardianDamageReceipt>> recipients=new HashMap<>();
        int ordinal;boolean ended;
        Cast(ServerPlayer owner,GuardianActionPacket action){this.owner=owner;level=owner.serverLevel();this.action=action;
            var profile=Objects.requireNonNull(NativeSuperGameplay.profile(INVENTORY));
            deadline=action.start()+action.duration()+profile.flightTicks()+profile.durationTicks()+profile.salvos()*profile.salvoDelayTicks();}
    }
    private static final WeakIdentityMap<ServerPlayer,Cast> CASTS=new WeakIdentityMap<>();
    /** Called immediately after the real one-time payment. */
    public static void started(ServerPlayer owner,long inventory){
        if(inventory!=INVENTORY)return;
        var action=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(action==null||action.action()!=141)return;
        var old=CASTS.get(owner);if(old!=null&&old.action.instance()==action.instance())return;
        if(old!=null)stop(owner,old.action.instance());
        var cast=new Cast(owner,action);CASTS.put(owner,cast);
        var anchor=owner.position();NativeBladeRootMotionServer.started(owner,action,anchor);
        publish(cast,BladeBarrageFxPacket.CAST,action.start(),-1,-1,anchor,owner.getLookAngle(),UP);
    }
    private static Cast cast(GuardianSkillProjectileEntity p){if(p.inventoryHash()!=INVENTORY||!(p.getOwner() instanceof ServerPlayer owner))return null;var c=CASTS.get(owner);return c!=null&&c.action.instance()==p.castIdentity()&&c.level==p.level()?c:null;}
    /** The entity calls this after addFreshEntity and before its eye sweep. */
    public static void released(GuardianSkillProjectileEntity p){var c=cast(p);if(c==null||c.projectiles.containsKey(p.getId()))return;int ordinal=c.ordinal++;c.projectiles.put(p.getId(),ordinal);publish(c,BladeBarrageFxPacket.RELEASE,c.level.getGameTime(),ordinal,p.getId(),p.position(),p.launchDirection(),UP);}
    /** Only NativeSuperGameplay's already accepted once-only impact calls here. */
    public static void contact(GuardianSkillProjectileEntity p,Vec3 point){var c=cast(p);if(c==null||!c.projectiles.containsKey(p.getId())||!c.contacts.add(p.getId()))return;publish(c,BladeBarrageFxPacket.CONTACT,c.level.getGameTime(),c.projectiles.get(p.getId()),p.getId(),point,p.launchDirection(),p.surfaceNormal());}
    static void damaged(ServerPlayer owner,long identity,int projectile,GuardianDamageTransaction before){
        var c=CASTS.get(owner);
        if(c==null||c.action.instance()!=identity||!c.contacts.contains(projectile)||c.removed.contains(projectile))return;
        var receipt=before.finish();
        if(receipt!=null)c.recipients.computeIfAbsent(projectile,key->new ArrayList<>()).add(receipt);
    }
    public static void removed(GuardianSkillProjectileEntity p){var c=cast(p);if(c==null||!c.projectiles.containsKey(p.getId())||!c.removed.add(p.getId()))return;publish(c,BladeBarrageFxPacket.REMOVED,c.level.getGameTime(),c.projectiles.get(p.getId()),p.getId(),p.position(),p.launchDirection(),p.surfaceNormal());}
    public static void end(ServerPlayer owner,long identity){var c=CASTS.get(owner);if(c==null||c.action.instance()!=identity||c.ended)return;c.ended=true;NativeBladeRootMotionServer.stop(owner,identity,"paid_END");publish(c,BladeBarrageFxPacket.END,c.level.getGameTime(),-1,-1,owner.position(),owner.getLookAngle(),UP);}
    public static void stop(ServerPlayer owner,long identity){var c=CASTS.get(owner);if(c==null||c.action.instance()!=identity)return;NativeBladeRootMotionServer.stop(owner,identity,"paid_STOP");publish(c,BladeBarrageFxPacket.STOP,c.level.getGameTime(),-1,-1,owner.position(),owner.getLookAngle(),UP);CASTS.remove(owner);}
    public static void stop(ServerPlayer owner){var c=CASTS.get(owner);if(c!=null)stop(owner,c.action.instance());}
    private static void publish(Cast c,int phase,long tick,int ordinal,int projectile,Vec3 point,Vec3 direction,Vec3 normal){
        var recipients=phase==BladeBarrageFxPacket.REMOVED?c.recipients.remove(projectile):null;
        var p=new BladeBarrageFxPacket(phase,c.owner.getId(),c.action.instance(),tick,c.level.getGameTime(),c.deadline,ordinal,projectile,point,direction,normal,recipients==null?List.of():recipients);c.history.add(p);NetworkHandler.sendToTrackingEntityAndSelf(p,c.owner);}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){if(!(event.getEntity() instanceof ServerPlayer owner))return;var c=CASTS.get(owner);if(c==null)return;
        if(owner.serverLevel()!=c.level||!owner.isAlive()||owner.isRemoved()){stop(owner,c.action.instance());return;}
        long now=c.level.getGameTime();
        if(!c.ended&&c.projectiles.isEmpty()&&now<c.action.start()+c.action.duration()&&GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW)!=c.action){stop(owner,c.action.instance());return;}
        if(!c.ended&&now>=c.action.start()+c.action.duration())end(owner,c.action.instance());
        if(c.ended&&now>c.deadline&&c.removed.containsAll(c.projectiles.keySet()))CASTS.remove(owner);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof ServerPlayer owner){var c=CASTS.get(owner);if(c!=null&&c.level==owner.serverLevel())for(var p:c.history)NetworkHandler.sendToClientPlayer(p.publishedAt(c.level.getGameTime()),viewer);}}
    @SubscribeEvent public static void death(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer owner)stop(owner);}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer owner)stop(owner);}
    @SubscribeEvent public static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer owner)stop(owner);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){CASTS.clear();}
    private NativeBladeBarrageEvents(){}
}
