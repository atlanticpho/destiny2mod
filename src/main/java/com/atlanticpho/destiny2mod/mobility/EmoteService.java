package com.atlanticpho.destiny2mod.mobility;

import java.util.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.ghost.GhostService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid="destiny2mod")
public final class EmoteService {
    public static final int STOP=-1, WAVE=0, SIT=1, EXIT=2, TOAST=3, TOAST_EXIT=4;
    public static final int TOAST_ENTER_TICKS=EmoteTimings.ticks("toast_enter"),
            TOAST_LOOP_TICKS=EmoteTimings.ticks("toast_loop"),
            TOAST_EXIT_TICKS=EmoteTimings.ticks("toast_exit");
    private record State(EmotePacket packet, Vec3 origin, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,int duration){}
    private static final Map<UUID,State> ACTIVE=new HashMap<>();
    private static final Map<UUID,Long> LAST=new HashMap<>();
    public static boolean active(ServerPlayer p){return ACTIVE.containsKey(p.getUUID());}
    public static void request(ServerPlayer p,int kind){
        if(kind==-2){cancel(p);return;}
        if(kind==STOP){finish(p);return;}
        if(!EmoteDefinitions.requestable(kind))return;
        var current=ACTIVE.get(p.getUUID());
        String variant=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).getSerializedName();
        if(current!=null&&current.packet.kind()==kind&&current.packet.variant().equals(variant)){finish(p);return;}
        // A different action replaces the session only after admission. Late
        // trackers see the new start time and never an intermediate stop.
        var definition=EmoteDefinitions.variant(kind,variant);if(definition==null)return;
        if(!p.isAlive()||p.isSpectator()||p.isPassenger()||!p.onGround()||p.isInWater()||p.isInLava()||p.isSleeping()||p.isFallFlying()||p.isUsingItem()||p.containerMenu!=p.inventoryMenu)return;
        if(p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return;
        var op=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);
        if(op.getSynShootCoolDown()>0||op.getSynDrawCoolDown()>0||op.getSynIsBolting()||op.getSynReloadState().getStateType()!=com.atlanticpho.destiny2mod.api.entity.ReloadState.StateType.NOT_RELOADING)return;
        long now=p.server.overworld().getGameTime();if(now-LAST.getOrDefault(p.getUUID(),-100L)<5)return;
        LAST.put(p.getUUID(),now);GhostService.clear(p);
        set(p,new EmotePacket(p.getUUID(),kind,variant,p.level().getGameTime(),p.getYRot()),definition.loop()==null?EmoteTimings.ticks(definition.enter()):0);
    }
    private static void set(ServerPlayer p,EmotePacket packet,int duration){
        ACTIVE.put(p.getUUID(),new State(packet,p.position(),p.level().dimension(),duration));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,packet);
    }
    /** Duration is captured by the active instance. Loops finish on input. */
    public static int duration(int action,String variant){
        var definition=EmoteDefinitions.variant(action,variant);
        if(definition==null)throw new IllegalArgumentException("Invalid active emote "+action);
        return definition.loop()==null?EmoteTimings.ticks(definition.enter()):0;
    }
    /** Explicit stop gets the original stand-up clip; combat/movement cancels immediately. */
    private static void finish(ServerPlayer p){
        var state=ACTIVE.get(p.getUUID());
        if(state==null)return;
        var active=state.packet;
        long now=p.level().getGameTime();
        int next=releaseAction(active.kind(),active.variant(),now-active.start());
        if(next==STOP)cancel(p);
        else set(p,new EmotePacket(p.getUUID(),next,active.variant(),now,active.facingYaw()),duration(next,active.variant()));
    }
    public static int releaseAction(int action,String variant,long elapsedTicks){
        var definition=EmoteDefinitions.variant(action,variant);
        if(definition!=null&&elapsedTicks>=EmoteTimings.ticks(definition.enter()))return definition.exitAction();
        return STOP;
    }
    public record ClipPhase(String clip,float time){}
    public static ClipPhase phase(int action,String variant,float age){
        if(!Float.isFinite(age)||age<0)return null;
        var definition=EmoteDefinitions.variant(action,variant);if(definition==null)return null;
        int enter=EmoteTimings.ticks(definition.enter());
        if(age<enter)return new ClipPhase(definition.enter(),age);
        if(definition.loop()==null)return null;
        return new ClipPhase(definition.loop(),(age-enter)%EmoteTimings.ticks(definition.loop()));
    }
    public static int enterTicks(String v){return EmoteTimings.ticks(v+"_sit_enter");}
    public static int sitLoopTicks(String v){return EmoteTimings.ticks(v+"_sit_loop");}
    public static void cancel(ServerPlayer p){if(ACTIVE.remove(p.getUUID())!=null)PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new EmotePacket(p.getUUID(),STOP,"",0,0));}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){for(var it=ACTIVE.entrySet().iterator();it.hasNext();){
        var entry=it.next();var id=entry.getKey();
        var p=event.getServer().getPlayerList().getPlayer(id);if(p==null){it.remove();LAST.remove(id);continue;}
        var s=entry.getValue();long age=p.level().getGameTime()-s.packet.start();
        if(!p.isAlive()||p.isSpectator()||p.isPassenger()||!p.onGround()||p.isInWater()||p.isInLava()||p.isUsingItem()||p.isShiftKeyDown()||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0||p.containerMenu!=p.inventoryMenu||p.level().dimension()!=s.dimension||p.position().distanceToSqr(s.origin)>.0025||age<0
            ||s.duration>0&&age>=s.duration){it.remove();PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new EmotePacket(id,STOP,"",0,0));}
    }}
    @SubscribeEvent public static void attack(AttackEntityEvent e){if(e.getEntity() instanceof ServerPlayer p)cancel(p);}
    @SubscribeEvent public static void damage(LivingDamageEvent.Post e){if(e.getEntity() instanceof ServerPlayer p)cancel(p);}
    @SubscribeEvent public static void death(LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p)cancel(p);}
    @SubscribeEvent public static void changed(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)cancel(p);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){cancel(p);LAST.remove(p.getUUID());}}
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking e){if(e.getEntity() instanceof ServerPlayer watcher&&e.getTarget() instanceof ServerPlayer p){var s=ACTIVE.get(p.getUUID());if(s!=null)PacketDistributor.sendToPlayer(watcher,s.packet);}}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){ACTIVE.clear();LAST.clear();}
}
