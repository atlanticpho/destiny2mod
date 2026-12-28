package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.network.GoldenGunAimPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** MC input events publish the Golden actor's own selected source action.
 * The parent remains the paid roaming super. A shot action owns a separate
 * instance and clock, and never spends energy or deals damage itself. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeHunterGoldenActions {
    public static final int READY=186,FIRE=187,PUT_AWAY=188;
    // Own FP80A8A577: (25-1) source frames at30fps =16 MC ticks.
    // TP80A8AD56 is12 ticks; neither clock is stretched to the other.
    public static final int FP_FIRE_RECOVERY_TICKS=16;
    private record Shot(long parent,GuardianActionPacket packet) {}
    private record Waiting(ServerLevel level,long inventory,long parent,GuardianActionPacket initial) {}
    private record Stage(ServerLevel level,long inventory,long parent,GuardianActionPacket packet) {}
    private record Aim(ServerLevel level,long parent,boolean aiming) {}
    private static final GuardianActionAuthority.Channel CHANNEL=GuardianActionAuthority.Channel.HUNTER_THROW;
    private static final WeakIdentityMap<ServerPlayer,Shot> SHOTS=new WeakIdentityMap<>();
    private static final WeakIdentityMap<ServerPlayer,Waiting> WAITING=new WeakIdentityMap<>();
    private static final WeakIdentityMap<ServerPlayer,Stage> STAGES=new WeakIdentityMap<>();
    private static final WeakIdentityMap<ServerPlayer,Aim> AIMS=new WeakIdentityMap<>();
    public static boolean owns(long inventory){return inventory==375052468L||inventory==375052469L;}
    private static boolean eligible(ServerPlayer owner,ServerLevel level,long inventory){
        var selected=NativeSuperAnimations.selected(owner);var loadout=GuardianLoadouts.current(owner);
        return owns(inventory)&&GuardianPlayerInstances.canPublish(owner)&&owner.isAlive()&&!owner.isRemoved()
            &&!owner.hasDisconnected()&&!owner.isSpectator()&&owner.serverLevel()==level&&!SourcePerkBridge.suppressed(owner)
            &&loadout.guardianClass()==GuardianClass.HUNTER&&loadout.element()==GuardianElement.SOLAR
            &&selected!=null&&selected.inventoryHash()==inventory;
    }

    /** The paid cast retains the earliest fire tick if its draw presentation ends early. */
    static long firstShotTick(GuardianActionPacket activation){
        return activation.start()+activation.duration()+NativeSequenceAnimations.action(READY).duration();
    }
    /** Release does not cut the still-running activation short. Ready starts
     * at that accepted action's end and uses the remaining paid super budget. */
    public static void released(ServerPlayer owner,long inventory,long parent){
        clear(owner);
        var initial=GuardianActionAuthority.tracking(owner,CHANNEL);
        if(!eligible(owner,owner.serverLevel(),inventory)
            ||!NativeRoamingSupers.ownsReleasedMovementPhase(owner,inventory,parent)
            ||initial==null||initial.action()!=144||initial.instance()!=parent)return;
        WAITING.put(owner,new Waiting(owner.serverLevel(),inventory,parent,initial));
        AIMS.put(owner,new Aim(owner.serverLevel(),parent,false));publishAim(owner,AIMS.get(owner));
    }
    private static void publishAim(ServerPlayer owner,Aim aim){
        if(GuardianPlayerInstances.canPublish(owner))NetworkHandler.sendToTrackingEntityAndSelf(
            new GoldenGunAimPacket(owner.getId(),aim.parent(),aim.aiming(),owner.level().getGameTime()),owner);
    }
    public static void aim(ServerPlayer owner,long parent,boolean aiming){
        var active=NativeRoamingSupers.trackingState(owner);
        if(active==null||!owns(active.inventoryHash())||active.castIdentity()!=parent
            ||!NativeRoamingSupers.ownsReleasedMovementPhase(owner,active.inventoryHash(),parent))return;
        var old=AIMS.get(owner);
        if(old!=null&&old.level()==owner.serverLevel()&&old.parent()==parent&&old.aiming()==aiming)return;
        var next=new Aim(owner.serverLevel(),parent,aiming);AIMS.put(owner,next);publishAim(owner,next);
    }
    /** Read-only current paid ADS for the shared client/server camera framing.
     * An old cast, world or put-away stage cannot keep its camera selection. */
    public static boolean aiming(ServerPlayer owner){
        var aim=AIMS.get(owner);var paid=NativeRoamingSupers.trackingState(owner);
        return aim!=null&&aim.aiming()&&aim.level()==owner.serverLevel()&&paid!=null
            &&owns(paid.inventoryHash())&&paid.castIdentity()==aim.parent()
            &&NativeRoamingSupers.ownsReleasedMovementPhase(owner,paid.inventoryHash(),aim.parent());
    }
    private static void begin(ServerPlayer owner,long inventory,long parent,NativeSequenceAnimations.Action source){
        if(source==null)return;
        int action=source.id();
        var packet=GuardianActionAuthority.begin(owner,CHANNEL,action,owner.level().getGameTime(),source.duration(),0,0,owner.getYRot());
        if(packet==null)return;
        STAGES.put(owner,new Stage(owner.serverLevel(),inventory,parent,packet));GuardianActionAuthority.send(owner,packet);
    }
    /** Normal exit is visual only; the paid cast and mobility have ended. */
    static void putAway(ServerPlayer owner,long inventory,long parent){
        clear(owner);
        if(parent<=0||!eligible(owner,owner.serverLevel(),inventory)||NativeRoamingSupers.owns(owner)
            ||GuardianActionAuthority.tracking(owner,CHANNEL)!=null)return;
        begin(owner,inventory,parent,NativeSequenceAnimations.action(PUT_AWAY));
    }
    public static GuardianActionPacket shot(ServerPlayer owner,long inventory,long parent){
        var state=NativeRoamingSupers.trackingState(owner);
        if(!owns(inventory)||state==null||state.inventoryHash()!=inventory||state.castIdentity()!=parent||WAITING.get(owner)!=null)return null;
        var stage=STAGES.get(owner);
        if(stage!=null&&stage.packet().action()==READY&&owner.level().getGameTime()<stage.packet().start()+stage.packet().duration())return null;
        var source=NativeSequenceAnimations.action(FIRE);
        var packet=GuardianActionAuthority.begin(owner,CHANNEL,FIRE,
            owner.level().getGameTime(),source.duration(),0,0,owner.getYRot());
        if(packet==null)return null;
        SHOTS.put(owner,new Shot(parent,packet));GuardianActionAuthority.send(owner,packet);return packet;
    }
    /** The final paid shot must retain its own authored recoil tail. */
    public static long shotEnd(ServerPlayer owner,long parent){
        var shot=SHOTS.get(owner);return shot!=null&&shot.parent()==parent
            ?shot.packet().start()+Math.max(shot.packet().duration(),FP_FIRE_RECOVERY_TICKS):0;
    }
    public static void ended(ServerPlayer owner,long parent){
        var shot=SHOTS.get(owner);if(shot==null||shot.parent()!=parent)return;
        SHOTS.remove(owner);GuardianActionAuthority.stop(owner,CHANNEL,shot.packet());
    }
    /** Hard cleanup stops only this Golden stage/shot, never another action. */
    public static void clear(ServerPlayer owner){
        var aim=AIMS.remove(owner);if(aim!=null)publishAim(owner,new Aim(aim.level(),aim.parent(),false));
        var waiting=WAITING.remove(owner);if(waiting!=null)GuardianActionAuthority.stop(owner,CHANNEL,waiting.initial());
        var stage=STAGES.remove(owner);
        if(stage!=null)GuardianActionAuthority.stop(owner,CHANNEL,stage.packet());
        var shot=SHOTS.remove(owner);if(shot!=null)GuardianActionAuthority.stop(owner,CHANNEL,shot.packet());
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer owner))return;
        var waiting=WAITING.get(owner);
        if(waiting!=null){
            long now=owner.level().getGameTime(),end=waiting.initial().start()+waiting.initial().duration();
            var current=GuardianActionAuthority.tracking(owner,CHANNEL);
            if(!eligible(owner,waiting.level(),waiting.inventory())
                ||!NativeRoamingSupers.ownsReleasedMovementPhase(owner,waiting.inventory(),waiting.parent())
                ||current!=null&&current!=waiting.initial()||current==null&&now<end)clear(owner);
            else if(now>=end){
                if(current==waiting.initial())NativeMeleeAnimations.cancel(owner);
                WAITING.remove(owner);var state=NativeRoamingSupers.trackingState(owner);
                var ready=NativeSequenceAnimations.action(READY);
                if(GuardianActionAuthority.tracking(owner,CHANNEL)==null&&state!=null&&state.castIdentity()==waiting.parent()
                        &&ready!=null&&state.remainingTicks()>=ready.duration())begin(owner,waiting.inventory(),waiting.parent(),ready);
            }
        }
        var stage=STAGES.get(owner);if(stage==null)return;
        long age=owner.level().getGameTime()-stage.packet().start();
        if(!eligible(owner,stage.level(),stage.inventory())||GuardianActionAuthority.tracking(owner,CHANNEL)!=stage.packet()
            ||age<0||age>=stage.packet().duration()
            ||stage.packet().action()==READY&&!NativeRoamingSupers.ownsReleasedMovementPhase(owner,stage.inventory(),stage.parent())
            ||stage.packet().action()==PUT_AWAY&&NativeRoamingSupers.owns(owner)){
            STAGES.remove(owner);GuardianActionAuthority.stop(owner,CHANNEL,stage.packet());
        }
    }
    @SubscribeEvent public static void death(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer owner)clear(owner);}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer owner)clear(owner);}
    @SubscribeEvent public static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer owner)clear(owner);}
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof ServerPlayer owner){
            var aim=AIMS.get(owner);if(aim!=null&&aim.level()==owner.serverLevel())NetworkHandler.sendToClientPlayer(
                new GoldenGunAimPacket(owner.getId(),aim.parent(),aim.aiming(),owner.level().getGameTime()),viewer);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){WAITING.clear();STAGES.clear();SHOTS.clear();AIMS.clear();}
    private NativeHunterGoldenActions(){}
}
