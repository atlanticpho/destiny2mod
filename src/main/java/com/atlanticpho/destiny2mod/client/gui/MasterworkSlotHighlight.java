package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.tooltip.ClientGunTooltip;
import com.atlanticpho.destiny2mod.perk.MasterworkBonus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 满阶（十阶）大师杰作武器在物品栏中的金边（W5.3）：
 * <ul>
 *   <li>容器类界面（背包/创造/箱子等）：遍历 menu 槽位，满阶物品图标外画 1px 金框。</li>
 *   <li>HUD 快捷栏：无容器界面打开时，为快捷栏内满阶物品画金框。</li>
 * </ul>
 * 绘制前把 pose 重置为单位矩阵，保证用绝对屏幕坐标（容器事件的 pose 已被平移到 GUI 原点）。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class MasterworkSlotHighlight {

    /** 物品图标尺寸（slot 为 18px，图标 16px，取 17 让描边紧贴图标外侧）。 */
    private static final int ICON = 17;

    private MasterworkSlotHighlight() {
    }

    /** 容器界面：槽位图标金边。 */
    @SubscribeEvent
    public static void onContainerForeground(ContainerScreenEvent.Render.Foreground event) {
        AbstractContainerScreen<?> screen = event.getContainerScreen();
        GuiGraphics g = event.getGuiGraphics();
        int left = screen.getGuiLeft();
        int top = screen.getGuiTop();
        g.pose().pushPose();
        try{g.pose().setIdentity();
        for (Slot slot : screen.getMenu().slots) {
            if (!slot.isActive()||left+slot.x+16<=0||top+slot.y+16<=0||left+slot.x>=g.guiWidth()||top+slot.y>=g.guiHeight()||!slot.hasItem()) {
                continue;
            }
            if (!isMaxed(slot.getItem())) {
                continue;
            }
            drawBorder(g, left + slot.x, top + slot.y);
        }
        }finally{g.pose().popPose();}
    }

    /** HUD 快捷栏：满阶物品金边（无容器界面打开时）。 */
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null||mc.options.hideGui||mc.player.isSpectator()) {
            return;
        }
        // 仅在这两类界面下 hotbar 会被渲染：无界面（游戏中）或容器界面（背包/箱子，HUD 仍画 hotbar）
        if (mc.screen != null && !(mc.screen instanceof AbstractContainerScreen<?>)) {
            return;
        }
        Inventory inv = mc.player.getInventory();
        GuiGraphics g = event.getGuiGraphics();
        int startX = mc.getWindow().getGuiScaledWidth() / 2 - 91;
        int y = mc.getWindow().getGuiScaledHeight() - 23;
        g.pose().pushPose();
        try{g.pose().setIdentity();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty() || !isMaxed(stack)) {
                continue;
            }
            drawBorder(g, startX + i * 20 + 1, y + 1);
        }
        }finally{g.pose().popPose();}
    }

    private static boolean isMaxed(ItemStack s){var a=s.get(com.atlanticpho.destiny2mod.component.ModDataComponents.ARMOR_DATA.get());return a!=null?a.masterworkLevel()==5:MasterworkBonus.isMaxed(s);}
    /** 在 (x, y) 处画 1px 金色描边（ICON×ICON 方框）。 */
    private static void drawBorder(GuiGraphics g, int x, int y) {
        int gold = ClientGunTooltip.MASTERWORK_GOLD;
        g.fill(x, y, x + ICON, y + 1, gold);
        g.fill(x, y + ICON - 1, x + ICON, y + ICON, gold);
        g.fill(x, y, x + 1, y + ICON, gold);
        g.fill(x + ICON - 1, y, x + ICON, y + ICON, gold);
    }
}
