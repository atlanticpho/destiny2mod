package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Preserve the already paid Well reservation until its caster actually lands.
 * Descent is an explicit MC adapter, not a recovered native motion/event. The
 * normal roaming release still owns field creation, damage and the field clock. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeWellOfRadianceLanding {
    public static final long WELL=2274196887L;
    private record Descent(long identity,long firstTick,long deadline,GuardianActionPacket action) {}
    record Tuning(int maximumTicks,double downSpeed,double horizontalRetention) {}
    private static final WeakIdentityMap<ServerPlayer,Descent> PENDING=new WeakIdentityMap<>();
    static Tuning loadDefinitions(com.google.gson.JsonObject root){
        return new Tuning(root.get("maximum_descent_ticks").getAsInt(),root.get("descent_blocks_per_tick").getAsDouble(),root.get("horizontal_retention").getAsDouble());
    }
    /** Called only after the normal release validates the paid reservation. */
    public static boolean defer(ServerPlayer player,long inventory,long identity){
        if(inventory!=WELL||grounded(player))return false;
        if(!NativeRoamingSupers.ownsMovementPhase(player,WELL,identity))return true;
        var old=PENDING.get(player);
        if(old!=null)return true;
        var action=GuardianActionAuthority.tracking(player,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(action==null||action.instance()!=identity){NativeRoamingSupers.cancelPending(player);return true;}
        PENDING.put(player,new Descent(identity,player.level().getGameTime(),player.level().getGameTime()+GuardianSkillDefinitions.additionalComponents().wellLanding().get(WELL).maximumTicks(),action));
        GuardianMobility.cancel(player);drive(player);return true;
    }
    public static boolean pending(ServerPlayer player){return PENDING.get(player)!=null;}
    private static boolean grounded(ServerPlayer player){
        if(player.onGround())return true;
        // Teleported casters and server fixtures may have physical floor
        // contact before the entity flag is refreshed. Never accept the old
        // six-block projection as a landing.
        var feet=player.position();
        var hit=player.level().clip(new net.minecraft.world.level.ClipContext(feet.add(0,.01,0),feet.add(0,-.03,0),
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,player));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK&&hit.getDirection()==net.minecraft.core.Direction.UP;
    }
    public static void forget(ServerPlayer player){PENDING.remove(player);}
    public static void cancel(ServerPlayer player){
        var descent=PENDING.remove(player);if(descent==null)return;
        if(NativeRoamingSupers.ownsMovementPhase(player,WELL,descent.identity()))NativeRoamingSupers.cancelPending(player);
        if(GuardianActionAuthority.tracking(player,GuardianActionAuthority.Channel.HUNTER_THROW)==descent.action())NativeMeleeAnimations.cancel(player);
    }
    private static void drive(ServerPlayer player){
        var tuning=GuardianSkillDefinitions.additionalComponents().wellLanding().get(WELL);var current=player.getDeltaMovement();
        player.setDeltaMovement(new Vec3(current.x*tuning.horizontalRetention(),-tuning.downSpeed(),current.z*tuning.horizontalRetention()));
        player.fallDistance=0;player.hurtMarked=true;player.connection.send(new ClientboundSetEntityMotionPacket(player));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        var descent=PENDING.get(player);if(descent==null)return;
        var current=GuardianActionAuthority.tracking(player,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(!NativeRoamingSupers.ownsMovementPhase(player,WELL,descent.identity())
            ||player.level().getGameTime()>descent.deadline()||player.isInWaterOrBubble()||player.isInLava()
            ||current!=null&&current!=descent.action()) {cancel(player);return;}
        if(grounded(player)){
            PENDING.remove(player);player.fallDistance=0;
            NativeRoamingSupers.release(player,WELL,descent.identity());return;
        }
        if(player.level().getGameTime()!=descent.firstTick()){GuardianMobility.cancel(player);drive(player);}
    }
    @SubscribeEvent public static void fall(LivingFallEvent event){
        if(event.getEntity() instanceof ServerPlayer player){var descent=PENDING.get(player);
            if(descent!=null&&NativeRoamingSupers.ownsMovementPhase(player,WELL,descent.identity()))event.setDamageMultiplier(0);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){PENDING.clear();}
    private NativeWellOfRadianceLanding(){}
}
