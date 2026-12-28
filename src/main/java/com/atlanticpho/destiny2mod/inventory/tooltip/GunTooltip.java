package com.atlanticpho.destiny2mod.inventory.tooltip;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.inventory.tooltip.GunTooltip 一致。
 */
public class GunTooltip implements TooltipComponent {
    private final ItemStack gun;
    private final IGun iGun;
    private final ResourceLocation ammoId;
    private final CommonGunIndex gunIndex;

    public GunTooltip(ItemStack gun, IGun iGun, ResourceLocation ammoId, CommonGunIndex gunIndex) {
        this.gun = gun;
        this.iGun = iGun;
        this.ammoId = ammoId;
        this.gunIndex = gunIndex;
    }

    public ItemStack getGun() {
        return this.gun;
    }

    public IGun getIGun() {
        return this.iGun;
    }

    public ResourceLocation getAmmoId() {
        return this.ammoId;
    }

    public CommonGunIndex getGunIndex() {
        return this.gunIndex;
    }
}
