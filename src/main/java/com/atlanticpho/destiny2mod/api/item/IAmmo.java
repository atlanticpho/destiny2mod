package com.atlanticpho.destiny2mod.api.item;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.api.item.IAmmo 逐字一致（1.21.1 适配 getItem）。 */
public interface IAmmo {
    @Nullable
    static IAmmo getIAmmoOrNull(@Nullable ItemStack stack) {
        if (stack == null) {
            return null;
        }
        Item item = stack.getItem();
        if (item instanceof IAmmo) {
            return (IAmmo) item;
        }
        return null;
    }

    ResourceLocation getAmmoId(ItemStack var1);

    void setAmmoId(ItemStack var1, @Nullable ResourceLocation var2);

    boolean isAmmoOfGun(ItemStack var1, ItemStack var2);
}
