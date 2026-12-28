package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.config.common.GunConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntityAmmoCheck 一致（1.21.1 适配）。
 */
public class LivingEntityAmmoCheck {
    private final LivingEntity shooter;

    public LivingEntityAmmoCheck(LivingEntity shooter) {
        this.shooter = shooter;
    }

    public boolean needCheckAmmo() {
        if (this.shooter instanceof Player player) {
            return !player.isCreative();
        }
        return true;
    }

    public boolean consumesAmmoOrNot() {
        if (this.shooter instanceof Player player) {
            if (player.isCreative()) {
                return GunConfig.CREATIVE_PLAYER_CONSUME_AMMO.get();
            }
            return true;
        }
        return true;
    }
}
