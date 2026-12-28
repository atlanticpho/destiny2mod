package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntityCrawl 一致（1.21.1 适配）。
 */
public class LivingEntityCrawl {
    private final LivingEntity shooter;
    private final ShooterDataHolder data;

    public LivingEntityCrawl(LivingEntity shooter, ShooterDataHolder data) {
        this.shooter = shooter;
        this.data = data;
    }

    public void crawl(boolean isCrawl) {
        this.data.isCrawling = isCrawl;
    }

    public void tickCrawling() {
        if (this.data.currentGunItem != null) {
            ItemStack gunItemStack = this.data.currentGunItem.get();
            if (gunItemStack.getItem() instanceof IGun iGun) {
                if (TimelessAPI.getCommonGunIndex(iGun.getGunId(gunItemStack)).isEmpty()) {
                    this.data.isCrawling = false;
                    this.setCrawlPose();
                    return;
                }
            } else {
                this.data.isCrawling = false;
                this.setCrawlPose();
                return;
            }
        } else {
            this.data.isCrawling = false;
            this.setCrawlPose();
            return;
        }
        // TACZ 1.20.1 用 LivingEntity.sneaking 字段；1.21.1 该字段已移除（MC API 变化），isShiftKeyDown() 已覆盖相同潜行语义
        if (this.shooter.isShiftKeyDown() || this.shooter.isPassenger() || this.shooter.isSleeping() || this.shooter.isUnderWater()) {
            this.data.isCrawling = false;
            this.setCrawlPose();
            return;
        }
        this.setCrawlPose();
    }

    private boolean ownsPose;
    private Pose previous;

    private void setCrawlPose() {
        if (shooter instanceof Player player) {
            if (com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(player)) {
                ownsPose = false;
                return;
            }
            if (data.isCrawling && player.getForcedPose() == null) {
                player.setForcedPose(Pose.SWIMMING);
                ownsPose = true;
            } else if (!data.isCrawling && ownsPose) {
                if (player.getForcedPose() == Pose.SWIMMING) player.setForcedPose(null);
                ownsPose = false;
            } else if (player.getForcedPose() != Pose.SWIMMING) ownsPose = false;
        } else if (data.isCrawling && !ownsPose) {
            previous = shooter.getPose();
            shooter.setPose(Pose.SWIMMING);
            ownsPose = true;
        } else if (!data.isCrawling && ownsPose) {
            if (shooter.getPose() == Pose.SWIMMING) shooter.setPose(previous);
            ownsPose = false;
        }
    }
}
