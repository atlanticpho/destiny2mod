package com.atlanticpho.destiny2mod.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 与 TACZ com.tacz.guns.item.GunTooltipPart 一致（1.21.1 适配：getOrCreateTag → CUSTOM_DATA）。
 */
public enum GunTooltipPart {
    DESCRIPTION,
    AMMO_INFO,
    BASE_INFO,
    EXTRA_DAMAGE_INFO,
    UPGRADES_TIP,
    PACK_INFO;

    private final int mask;

    GunTooltipPart() {
        this.mask = 1 << this.ordinal();
    }

    public int getMask() {
        return this.mask;
    }

    public static int getHideFlags(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe().getInt("HideFlags");
    }

    public static void setHideFlags(ItemStack stack, int flags) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("HideFlags", flags));
    }
}
