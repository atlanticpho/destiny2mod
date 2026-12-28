package com.atlanticpho.destiny2mod.api.item.builder;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.item.IAmmo;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.api.item.builder.AmmoItemBuilder 一致（1.21.1 适配）。
 * 架构适配：TACZ 用 ModItems.AMMO 单一弹药物品，项目用 ModRegistry.WHITE_AMMO（弹药物品后续实现 IAmmo）。
 */
public final class AmmoItemBuilder {
    private int count;
    private ResourceLocation ammoId;

    private AmmoItemBuilder() {
        this.count = 1;
        this.ammoId = DefaultAssets.DEFAULT_AMMO_ID;
    }

    public static AmmoItemBuilder create() {
        return new AmmoItemBuilder();
    }

    public AmmoItemBuilder setCount(int count) {
        this.count = Math.max(count, 1);
        return this;
    }

    public AmmoItemBuilder setId(ResourceLocation ammoId) {
        this.ammoId = ammoId;
        return this;
    }

    public ItemStack build() {
        ItemStack stack = new ItemStack(ModRegistry.WHITE_AMMO.get(), this.count);
        if (stack.getItem() instanceof IAmmo ammo) {
            ammo.setAmmoId(stack, this.ammoId);
        }
        return stack;
    }
}
