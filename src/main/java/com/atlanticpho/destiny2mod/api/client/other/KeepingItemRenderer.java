package com.atlanticpho.destiny2mod.api.client.other;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.api.client.other.KeepingItemRenderer 逐字一致（1.21.1 适配 getItemInHandRenderer）。 */
public interface KeepingItemRenderer {
    void keep(ItemStack var1, long var2);

    ItemStack getCurrentItem();

    static KeepingItemRenderer getRenderer() {
        return (KeepingItemRenderer) Minecraft.getInstance().gameRenderer.itemInHandRenderer;
    }
}
