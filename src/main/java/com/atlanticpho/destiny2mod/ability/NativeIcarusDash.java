package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianMovementEvents;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.IcarusDashStatePacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Server-authoritative selected Icarus core. Its movement profile is an explicit
 * MC adapter; the recovered item identity does not establish native physics/animation. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeIcarusDash {
    private record Cast(ServerLevel level,IcarusDashStatePacket start) {}
    private static final WeakIdentityMap<ServerPlayer,Cast> ACTIVE=new WeakIdentityMap<>();
    private static final Map<UUID,Long> READY=new HashMap<>();
    private static long nextInstance;
    public static boolean selected(ServerPlayer p){return NativeIcarusDashProfile.equipped(GuardianLoadouts.current(p))
        &&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK;}
    private static boolean eligible(ServerPlayer p){return !p.isRemoved()&&GuardianPlayerInstances.canPublish(p)&&selected(p)
        &&GuardianMovementEvents.canAirJump(p)&&!p.isSleeping()&&p.containerMenu==p.inventoryMenu&&!SourcePerkBridge.suppressed(p)
        &&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0&&p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0
        // The initial core adapter does not replace a paid super's movement command/grants.
        &&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0;}
    public static void request(ServerPlayer p,int forward,int left){
        if(!NativeIcarusDashProfile.directionValid(forward,left)||!GuardianPlayerInstances.claim(p)||!eligible(p)||ACTIVE.get(p)!=null)return;
        long now=p.level().getGameTime();long previous=READY.getOrDefault(p.getUUID(),0L);
        if(now<previous&&!SolarPassives.extraDash(p,now,previous))return;
        var profile=NativeIcarusDashProfile.profile();var axis=NativeIcarusDashProfile.axis(forward,left,p.getYRot());
        GuardianMobility.cancel(p);
        long ready=now<previous?previous:now+profile.cooldownTicks();READY.put(p.getUUID(),ready);
        var packet=new IcarusDashStatePacket(IcarusDashStatePacket.START,p.getId(),p.getUUID(),nextInstance=Math.incrementExact(nextInstance),
            now,profile.durationTicks(),ready,now,(float)(axis.x()*profile.blocksPerTick()),(float)(axis.z()*profile.blocksPerTick()));
        ACTIVE.put(p,new Cast(p.serverLevel(),packet));NetworkHandler.sendToTrackingEntityAndSelf(packet,p);velocity(p,packet);
    }
    private static void velocity(ServerPlayer p,IcarusDashStatePacket packet){
        // The accepted custom packet commands XY on the client. Do not send a
        // full vanilla velocity packet each tick: knownMovement.y is a previous
        // displacement, not a replacement for the client's integrated gravity.
        // Player trackers have trackDeltas=false; do not set hurtMarked/hasImpulse.
        var actual=p.getDeltaMovement();p.setDeltaMovement(new Vec3(packet.vx(),actual.y,packet.vz()));
    }
    public static void cancel(ServerPlayer p,long actualInstance){var c=ACTIVE.get(p);if(c!=null&&c.start().instance()==actualInstance)clear(p);}
    /** Retire only this exact player's accepted dash; cooldown survives loadout changes. */
    public static void clear(ServerPlayer p){
        var c=ACTIVE.remove(p);if(c==null)return;
        var a=c.start();var stop=new IcarusDashStatePacket(IcarusDashStatePacket.STOP,a.entityId(),a.owner(),a.instance(),
            a.start(),a.duration(),a.readyTick(),Math.max(a.start(),p.level().getGameTime()),a.vx(),a.vz());
        if(GuardianPlayerInstances.canPublish(p))NetworkHandler.sendToTrackingEntityAndSelf(stop,p);
    }
    public static Map<String,Object> snapshot(ServerPlayer p){
        var c=ACTIVE.get(p);long now=p.level().getGameTime();
        return c==null?Map.of("active",false,"ready_tick",READY.getOrDefault(p.getUUID(),0L),"actual_tick",now)
            :Map.of("active",true,"instance",c.start().instance(),"start_tick",c.start().start(),"deadline_tick",c.start().start()+c.start().duration(),
                "ready_tick",c.start().readyTick(),"actual_tick",now,"runtime_scope",NativeIcarusDashProfile.RUNTIME_SCOPE,"native_timing_confirmed",false);
    }
    @SubscribeEvent public static void expireCooldowns(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        long now=event.getServer().overworld().getGameTime();
        READY.values().removeIf(until->until<=now);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;var c=ACTIVE.get(p);if(c==null)return;
        long now=p.level().getGameTime();
        if(c.level()!=p.serverLevel()||!eligible(p)||now>=c.start().start()+c.start().duration())clear(p);
        else velocity(p,c.start());
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof ServerPlayer owner){
            var c=ACTIVE.get(owner);if(c!=null&&c.level()==owner.serverLevel())NetworkHandler.sendToClientPlayer(c.start().publishedAt(owner.level().getGameTime()),viewer);
        }
    }
    @SubscribeEvent public static void death(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){ACTIVE.clear();READY.clear();}
    private NativeIcarusDash(){}
}
