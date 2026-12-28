package com.atlanticpho.destiny2mod.armor;

import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid="destiny2mod")
public final class RocketLiftEvents {
    @SubscribeEvent public static void pre(PlayerTickEvent.Pre event) {
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        int remaining=p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get());if(remaining<=0)return;
        if(!com.atlanticpho.destiny2mod.ability.GuardianLoadouts.isArc(p)||!GuardianMovementEvents.canAirJump(p)||p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=GuardianClass.TITAN) {
            cancel(p);return;
        }
        int elapsed=RocketLiftRules.POWERED_TICKS-remaining;
        var v=p.getDeltaMovement();p.setDeltaMovement(v.x,RocketLiftRules.velocity(elapsed,v.y),v.z);
        p.setData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get(),remaining-1);
        if(p.getDeltaMovement().y>=0)p.fallDistance=0;
        // The accepted action drives local vertical thrust. ServerPlayer horizontal
        // delta is not client movement input; sending it would erase air steering.

    }
    private static void cancel(ServerPlayer p) {
        if(p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get())<=0)return;
        p.setData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get(),0);
        com.atlanticpho.destiny2mod.ability.GuardianActionAuthority.stop(p,
            com.atlanticpho.destiny2mod.ability.GuardianActionAuthority.Channel.LIFT,
            com.atlanticpho.destiny2mod.network.GuardianActionPacket.STOP_LIFT);
    }
    @SubscribeEvent public static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent e) {
        if(e.getEntity() instanceof ServerPlayer p&&e.getTo()==p.serverLevel().dimension())cancel(p);
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) {
        if(e.getEntity() instanceof ServerPlayer p)cancel(p);
    }
}
