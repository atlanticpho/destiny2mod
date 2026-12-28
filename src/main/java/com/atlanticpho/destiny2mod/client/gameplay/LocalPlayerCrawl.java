package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerCrawl;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerCrawl 一致（1.21.1 适配）。
 */
public class LocalPlayerCrawl {
    private static final int COOLDOWN_TICKS = 10;
    private final LocalPlayer player;
    private boolean isCrawling;
    private int crawCooldownTicks;

    public LocalPlayerCrawl(LocalPlayer player) {
        this.isCrawling = false;
        this.crawCooldownTicks = 0;
        this.player = player;
    }

    public void crawl(boolean isCrawl) {
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return;
        }
        if (this.crawCooldownTicks > 0) {
            return;
        }
        if (this.player.isShiftKeyDown() || this.player.isPassenger()) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        TimelessAPI.getClientGunIndex(gunId).ifPresent(gunIndex -> {
            this.isCrawling = isCrawl;
            this.crawCooldownTicks = COOLDOWN_TICKS;
            NetworkHandler.sendToServer(new ClientMessagePlayerCrawl(isCrawl));
        });
    }

    public void tickCrawl() {
        if (this.crawCooldownTicks > 0) {
            --this.crawCooldownTicks;
        }
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            this.isCrawling = false;
            this.setCrawlPose();
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        if (TimelessAPI.getCommonGunIndex(gunId).isEmpty()) {
            this.isCrawling = false;
            this.setCrawlPose();
            return;
        }
        if (this.player.isShiftKeyDown() || this.player.isPassenger() || this.player.input.shiftKeyDown || this.player.isSleeping() || this.player.isUnderWater()) {
            this.isCrawling = false;
            this.setCrawlPose();
            return;
        }
        this.setCrawlPose();
    }

    public boolean isCrawling() {
        return this.isCrawling;
    }

    private boolean ownsPose;

    private void setCrawlPose() {
        if(com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(this.player))return;
        if (this.player.getForcedPose() != Pose.SWIMMING) ownsPose = false;
        if (this.isCrawling && this.player.getForcedPose() == null) {
            this.player.setForcedPose(Pose.SWIMMING);
            ownsPose = true;
        } else if (!this.isCrawling && ownsPose) {
            this.player.setForcedPose(null);
            ownsPose = false;
        }
    }
}
