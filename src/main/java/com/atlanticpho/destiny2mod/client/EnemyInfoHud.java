package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 客户端：准星指向的敌人显示光等与光等差值（整合设计方案 Phase 5）。
 * 格式：[敌人名] 光等=[值] [±差值]
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class EnemyInfoHud {

    private EnemyInfoHud() {}

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        Entity target = mc.crosshairPickEntity;
        if (!(target instanceof LivingEntity living) || living instanceof net.minecraft.world.entity.player.Player) {
            return;
        }

        int enemyLight = EnemyAttachmentTypes.getLight(target);
        if (enemyLight <= 0) return;
        int playerLight = ClientLightData.currentLight;
        if (playerLight <= 0) return;
        int diff = playerLight - enemyLight;

        var diffColor=diff>=0?ChatFormatting.GREEN:ChatFormatting.RED;
        String text=target.getDisplayName().getString()+ChatFormatting.GOLD+" 光等="+enemyLight
                +diffColor+" ["+(diff>0?"+":"")+diff+"]";

        GuiGraphics gg = event.getGuiGraphics();
        int width = gg.guiWidth();
        int x = width / 2 - mc.font.width(text) / 2;
        gg.drawString(mc.font, text, x, 8, 0xFFFFFF, true);
    }
}
