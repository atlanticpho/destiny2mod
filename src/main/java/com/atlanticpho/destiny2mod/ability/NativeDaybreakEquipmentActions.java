package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Configured-context ready/put_away selector candidates with MC assignment.
 * The selection contains ancestor/fallback branches, not D2 live dispatch proof.
 * Ready follows the actually paid initial cast and fits inside its remaining
 * budget. Put-away follows normal cleanup as a four-tick visual only; neither
 * stage adds super energy, damage, movement grants or an unknown native event. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeDaybreakEquipmentActions {
    // Tentatively reserved for the next coordinated batch, not live admission.
    public static final int READY=261,PUT_AWAY=262;
    public static final String READY_CLIP="native_245048_priority_action_dca2827a_a703";
    public static final String PUT_AWAY_CLIP="native_245048_priority_action_f38df485_ada7";
    private static final GuardianActionAuthority.Channel CHANNEL=GuardianActionAuthority.Channel.HUNTER_THROW;
    private record Waiting(ServerLevel level,long parent,GuardianActionPacket initial) {}
    private record Stage(ServerLevel level,long parent,GuardianActionPacket packet) {}
    private static final WeakIdentityMap<ServerPlayer,Waiting> WAITING=new WeakIdentityMap<>();
    private static final WeakIdentityMap<ServerPlayer,Stage> ACTIVE=new WeakIdentityMap<>();

    public static boolean action(int action){return action==READY||action==PUT_AWAY;}
    private static boolean eligible(ServerPlayer player,ServerLevel level){
        var selected=NativeSuperAnimations.selected(player);var loadout=GuardianLoadouts.current(player);
        return GuardianPlayerInstances.canPublish(player)&&player.isAlive()&&!player.isRemoved()&&!player.hasDisconnected()
            &&player.serverLevel()==level&&!player.isSpectator()&&!player.isSleeping()&&!player.isPassenger()
            &&!SourcePerkBridge.suppressed(player)&&player.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
            &&player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.WARLOCK
            &&loadout.guardianClass()==GuardianClass.WARLOCK&&loadout.element()==GuardianElement.SOLAR
            &&selected!=null&&selected.inventoryHash()==NativeWarlockSuperMovement.DAYBREAK;
    }

    /** Called only after NativeRoamingSupers created the paid released cast. */
    public static void released(ServerPlayer player,long parent){
        clear(player);
        if(!NativeRoamingSupers.ownsReleasedMovementPhase(player,NativeWarlockSuperMovement.DAYBREAK,parent))return;
        var initial=GuardianActionAuthority.tracking(player,CHANNEL);
        if(initial==null||initial.instance()!=parent||(initial.action()!=87&&initial.action()!=98))return;
        WAITING.put(player,new Waiting(player.serverLevel(),parent,initial));
    }
    /** The normal-exit caller already removed the paid cast and its movement grant. */
    static void putAway(ServerPlayer player,long parent){
        clear(player);
        if(parent<=0||!eligible(player,player.serverLevel())||NativeRoamingSupers.owns(player)
                ||GuardianActionAuthority.tracking(player,CHANNEL)!=null)return;
        begin(player,parent,NativeSequenceAnimations.action(PUT_AWAY));
    }
    private static void begin(ServerPlayer player,long parent,NativeSequenceAnimations.Action source){
        if(source==null)return;
        int action=source.id();
        var packet=GuardianActionAuthority.begin(player,CHANNEL,action,player.level().getGameTime(),source.duration(),0,0,player.getYRot());
        if(packet==null)return;
        ACTIVE.put(player,new Stage(player.serverLevel(),parent,packet));
        GuardianActionAuthority.send(player,packet);
        if(action==PUT_AWAY)com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntityAndSelf(
            com.atlanticpho.destiny2mod.network.DaybreakHeldStagePacket.accepted(player,parent,packet),player);
    }
    /** Ability or ordinary weapon input may replace the post-super visual. */
    public static boolean beforeInput(ServerPlayer player){
        var stage=ACTIVE.get(player);
        if(stage==null||stage.packet().action()!=PUT_AWAY)return false;
        clear(player);return true;
    }
    public static boolean busy(ServerPlayer player){
        var stage=ACTIVE.get(player);
        return stage!=null&&stage.packet().action()==READY
            &&GuardianActionAuthority.tracking(player,CHANNEL)==stage.packet()
            &&player.level().getGameTime()<stage.packet().start()+stage.packet().duration();
    }
    private static void ready(ServerPlayer player,Waiting waiting){
        if(!eligible(player,waiting.level())
                ||!NativeRoamingSupers.ownsReleasedMovementPhase(player,NativeWarlockSuperMovement.DAYBREAK,waiting.parent())){
            clear(player);return;
        }
        long now=player.level().getGameTime(),end=waiting.initial().start()+waiting.initial().duration();
        var current=GuardianActionAuthority.tracking(player,CHANNEL);
        if(current!=null&&current!=waiting.initial()||current==null&&now<end){clear(player);return;}
        if(now<end)return;
        // The original owner's ordinary Post handler normally already did this.
        // Only the exact expired initial packet may be retired here.
        if(current==waiting.initial())NativeMeleeAnimations.cancel(player);
        WAITING.remove(player);
        var state=NativeRoamingSupers.trackingState(player);
        if(GuardianActionAuthority.tracking(player,CHANNEL)!=null||state==null||state.castIdentity()!=waiting.parent())return;
        var ready=NativeSequenceAnimations.action(READY);
        if(ready!=null&&state.remainingTicks()>=ready.duration())begin(player,waiting.parent(),ready);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        var waiting=WAITING.get(player);if(waiting!=null)ready(player,waiting);
        var stage=ACTIVE.get(player);if(stage==null)return;
        long age=player.level().getGameTime()-stage.packet().start();
        if(!eligible(player,stage.level())||GuardianActionAuthority.tracking(player,CHANNEL)!=stage.packet()
                ||age<0||age>=stage.packet().duration()
                ||stage.packet().action()==READY&&!NativeRoamingSupers.ownsReleasedMovementPhase(player,NativeWarlockSuperMovement.DAYBREAK,stage.parent())
                ||stage.packet().action()==PUT_AWAY&&NativeRoamingSupers.owns(player))clear(player);
    }
    /** Hard lifecycle cleanup never starts put-away and stops only this exact stage. */
    public static void clear(ServerPlayer player){
        WAITING.remove(player);var stage=ACTIVE.remove(player);
        if(stage!=null)GuardianActionAuthority.stop(player,CHANNEL,stage.packet());
    }
    @SubscribeEvent public static void death(LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer player)clear(player);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer player)clear(player);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer player)clear(player);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event){if(event.getEntity() instanceof ServerPlayer player)clear(player);}
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event){
        if(!(event.getEntity() instanceof ServerPlayer viewer)||!(event.getTarget() instanceof ServerPlayer owner))return;
        var stage=ACTIVE.get(owner);if(stage==null||stage.packet().action()!=PUT_AWAY||viewer.serverLevel()!=stage.level()
            ||!eligible(owner,stage.level())||GuardianActionAuthority.tracking(owner,CHANNEL)!=stage.packet())return;
        long now=owner.level().getGameTime();
        if(now>=stage.packet().start()&&now<stage.packet().start()+stage.packet().duration())
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(
                com.atlanticpho.destiny2mod.network.DaybreakHeldStagePacket.accepted(owner,stage.parent(),stage.packet()),viewer);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){WAITING.clear();ACTIVE.clear();}
    private NativeDaybreakEquipmentActions(){}
}
