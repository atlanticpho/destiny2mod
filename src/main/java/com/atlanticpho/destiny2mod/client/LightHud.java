package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** 左上角 HUD：显示当前光等 / 光等上限（整合设计方案 3.1.5）。 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class LightHud {
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if(com.atlanticpho.destiny2mod.client.ghost.GhostOverlay.visible())return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        var g = event.getGuiGraphics();
        String text = "✦ " + ClientLightData.currentLight + " / " + ClientLightData.lightCap;
        g.drawString(mc.font, text, 6, 6, 0xFFD700, false);
    }
}
