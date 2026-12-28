package com.atlanticpho.destiny2mod.api.client.gameplay;

import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerDataHolder;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator 逐字一致（1.21.1 无 @OnlyIn）。 */
public interface IClientPlayerGunOperator {
    static IClientPlayerGunOperator fromLocalPlayer(LocalPlayer player) {
        return (IClientPlayerGunOperator) player;
    }

    ShootResult shoot();

    void draw(ItemStack var1);

    void bolt();

    void reload();

    void inspect();

    void fireSelect();

    void aim(boolean var1);

    void crawl(boolean var1);

    void melee();

    boolean isAim();

    boolean isCrawl();

    LocalPlayerDataHolder getDataHolder();

    float getClientAimingProgress(float var1);

    long getClientShootCoolDown();

    void tickAimingProgress();
}
