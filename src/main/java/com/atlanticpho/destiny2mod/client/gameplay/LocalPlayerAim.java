package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerAim;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerAim 一致（1.21.1 适配）。
 */
public class LocalPlayerAim {
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;

    public LocalPlayerAim(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public void aim(boolean isAim) {
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        TimelessAPI.getClientGunIndex(gunId).ifPresent(gunIndex -> {
            this.data.clientIsAiming = isAim;
            NetworkHandler.sendToServer(new ClientMessagePlayerAim(isAim));
        });
    }

    public float getClientAimingProgress(float partialTicks) {
        return Mth.lerp(partialTicks, LocalPlayerDataHolder.oldAimingProgress, this.data.clientAimingProgress);
    }

    public boolean isAim() {
        return this.data.clientIsAiming;
    }

    public void tickAimingProgress() {
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            this.data.clientAimingProgress = 0.0f;
            LocalPlayerDataHolder.oldAimingProgress = 0.0f;
            this.data.clientAimingTimestamp = System.currentTimeMillis();
            return;
        }
        if (System.currentTimeMillis() < this.data.clientShootReadyTimestamp) {
            // Keep a held aim request, but start pose and zoom together after draw.
            this.data.clientAimingProgress = 0.0f;
            LocalPlayerDataHolder.oldAimingProgress = 0.0f;
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        // 客户端必须用 ClientGunIndex：common index 仅服务端加载，
        // 用 getCommonGunIndex 会导致 progress 恒 0（开镜定位失效）。
        TimelessAPI.getClientGunIndex(gunId).ifPresentOrElse(
                index -> this.aimProgressCalculate(gunItemStack),
                () -> {
                    this.data.clientAimingProgress = 0.0f;
                    LocalPlayerDataHolder.oldAimingProgress = 0.0f;
                });
    }

    private void aimProgressCalculate(ItemStack gunItemStack) {
        LocalPlayerDataHolder.oldAimingProgress = this.data.clientAimingProgress;
        if(this.data.clientAimingProgress==(this.data.clientIsAiming?1f:0f))return;
        float alpha=getAlphaProgress(gunItemStack);
        if (this.data.clientIsAiming) {
            this.data.clientAimingProgress += alpha;
            if (this.data.clientAimingProgress > 1.0f) {
                this.data.clientAimingProgress = 1.0f;
            }
        } else {
            this.data.clientAimingProgress -= alpha;
            if (this.data.clientAimingProgress < 0.0f) {
                this.data.clientAimingProgress = 0.0f;
            }
        }
        this.data.clientAimingTimestamp = System.currentTimeMillis();
    }

    private float getAlphaProgress(ItemStack gunItemStack) {
        // 附件系统未实现：ADS 缩减缓存（AdsModifier）暂不接入。
        // 注意 AttachmentCacheProperty.getCache 对缺失 id 会 NPE，接入附件系统时需补默认值处理。
        // W5.3：GunDataAccess.aimSeconds 已含大师杰作聚焦操控（-1%/阶）。
        float aimTime = com.atlanticpho.destiny2mod.item.GunDataAccess.aimSeconds(gunItemStack) * com.atlanticpho.destiny2mod.armor.ArmorStatRules.reload(com.atlanticpho.destiny2mod.armor.ArmorEffects.value(net.minecraft.client.Minecraft.getInstance().player,com.atlanticpho.destiny2mod.armor.ArmorStat.WEAPONS));
        if (aimTime <= 0.0f) {
            aimTime = 0.5f;
        }
        // This method is tick-driven. A stale wall-clock timestamp after a
        // weapon switch/pause must not complete FOV movement in one tick.
        return 0.05f / aimTime;
    }
}
