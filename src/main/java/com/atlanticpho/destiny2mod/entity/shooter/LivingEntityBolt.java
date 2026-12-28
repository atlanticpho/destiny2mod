package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntityBolt 一致（1.21.1 适配）。
 */
public class LivingEntityBolt {
    private final ShooterDataHolder data;
    private final LivingEntityDrawGun draw;
    private final LivingEntityShoot shoot;
    private final LivingEntity shooter;

    public LivingEntityBolt(ShooterDataHolder data, LivingEntity shooter, LivingEntityDrawGun draw, LivingEntityShoot shoot) {
        this.data = data;
        this.draw = draw;
        this.shoot = shoot;
        this.shooter = shooter;
    }

    public void bolt() {
        if (this.data.currentGunItem == null) {
            return;
        }
        ItemStack gunItemStack = this.data.currentGunItem.get();
        if (!(gunItemStack.getItem() instanceof AbstractGunItem gunItem)) {
            return;
        }
        if (gunItem.isOverHeat(gunItemStack)) {
            return;
        }
        TimelessAPI.getCommonGunIndex(gunItem.getGunId(gunItemStack)).ifPresent(index -> this.bolt(gunItem, gunItemStack, index));
    }

    private void bolt(AbstractGunItem gunItem, ItemStack gunItemStack, CommonGunIndex gunIndex) {
        if (gunIndex.getGunData().getBolt() != Bolt.MANUAL_ACTION || this.data.isBolting
                || this.data.reloadStateType.isReloading() || this.draw.getDrawCoolDown() != 0
                || this.shoot.getShootCoolDown() != 0 || gunItem.hasBulletInBarrel(gunItemStack)) return;
        if (gunItem.useInventoryAmmo(gunItemStack)
                ? !gunItem.hasInventoryAmmo(this.shooter, gunItemStack, IGunOperator.fromLivingEntity(this.shooter).needCheckAmmo())
                : gunItem.getCurrentAmmoCount(gunItemStack) < 1) return;
        com.atlanticpho.destiny2mod.combat.WeaponChargeService.cancel(this.shooter);
        this.data.boltTimestamp = System.currentTimeMillis();
        this.data.isBolting = gunItem.startBolt(this.data, gunItemStack, this.shooter);
    }

    public void tickBolt() {
        if (!this.data.isBolting) {
            return;
        }
        if (this.data.currentGunItem == null) {
            this.data.isBolting = false;
            return;
        }
        ItemStack gunItemStack = this.data.currentGunItem.get();
        if (!(gunItemStack.getItem() instanceof AbstractGunItem gunItem)) {
            this.data.isBolting = false;
            return;
        }
        boolean isBolting = TimelessAPI.getCommonGunIndex(gunItem.getGunId(gunItemStack))
                .map(index -> gunItem.tickBolt(this.data, gunItemStack, this.shooter))
                .orElse(false);
        this.data.isBolting = isBolting;
    }
}
