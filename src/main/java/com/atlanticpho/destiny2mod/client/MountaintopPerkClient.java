package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.perk.WeaponStats;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;

/** Rangefinder zoom follows the same aim progress as the native weapon animation. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class MountaintopPerkClient {
    @SubscribeEvent public static void fov(ComputeFovModifierEvent event) {
        var mc=net.minecraft.client.Minecraft.getInstance();
        var player=mc.player;
        if(player==null || event.getPlayer()!=player)return;
        float bonus=WeaponStats.sum(player.getMainHandItem(),"aim_zoom");
        if(bonus<=0)return;
        float progress=IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(false));
        event.setNewFovModifier(event.getNewFovModifier()/(1+bonus*progress));
    }
}
