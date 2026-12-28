package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.event.common.GunReloadEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerCancelReload;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerReloadGun;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.MagazineLockType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerReload 一致（1.21.1 适配）。
 * 裁剪：AbstractGunItem 改为项目 GunItem（canReload/useInventoryAmmo/getMagazineLockType 在 GunItem 实现）。
 */
public class LocalPlayerReload {
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;

    public LocalPlayerReload(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public void cancelReload() {
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem)) {
            return;
        }
        TimelessAPI.getGunDisplay(gunItemStack).ifPresent(this::cancelReload);
    }

    public void reload() {
        ItemStack gunItemStack = this.player.getMainHandItem();
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gunItemStack)){
            // Vent has its own authoritative state; ordinary reload prediction would lock firing and refill a magazine.
            NetworkHandler.sendToServer(new ClientMessagePlayerReloadGun(
                com.atlanticpho.destiny2mod.combat.WeaponActionIdentity.of(gunItemStack,this.player.getInventory().selected),com.atlanticpho.destiny2mod.combat.ReloadIntent.create(this.data.reloadIntent.equipment())));
            return;
        }
        if (!(gunItemStack.getItem() instanceof com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem gunItem)) {
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[Reload] not gun item");
            return;
        }
        ResourceLocation gunId = gunItem.getGunId(gunItemStack);
        GunData gunData = TimelessAPI.getClientGunIndex(gunId).map(index -> index.getGunData()).orElse(null);
        if (gunData == null) {
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[Reload] no client gun index for {}", gunId);
            return;
        }
        TimelessAPI.getGunDisplay(gunItemStack).ifPresentOrElse(
            display -> this.doReload(gunItem, gunItemStack, gunData, display),
            () -> com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[Reload] no gun display for {}", gunId));
    }

    private void doReload(com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem gunItem, ItemStack gunItemStack, GunData gunData, GunDisplayInstance display) {
        // Server starts this weapon's empty reload after the native fire clip.
        // Do not locally pre-empt that recoil while waiting for its reload packet.
        int sourceFireRecovery = gunData.getNativeFireRecoveryTicks();
        if (sourceFireRecovery > 0 && gunItem.getCurrentAmmoCount(gunItemStack) == 0
                && data.clientShootTimestamp > 0
                && System.currentTimeMillis() - data.clientShootTimestamp < sourceFireRecovery * 50L) return;
        boolean useInventoryAmmo = gunItem.useInventoryAmmo(gunItemStack);
        if (useInventoryAmmo && gunItem.getMagazineLockType(gunItemStack) == MagazineLockType.DISABLED) {
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[Reload] magazine lock disabled");
            return;
        }
        if (this.data.clientStateLock) {
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[Reload] client state locked");
            return;
        }
        // 满弹不可换弹（无论创造模式，needCheckAmmo 创造模式为 false 会短路 canReload）
        int currentAmmo = gunItem.getCurrentAmmoCount(gunItemStack);
        int maxAmmo = com.atlanticpho.destiny2mod.util.AttachmentDataUtils.getAmmoCountWithAttachment(gunItemStack, gunData);
        boolean hone=com.atlanticpho.destiny2mod.perk.RollEffects.honeRequested(this.player,gunItemStack,currentAmmo);
        if (com.atlanticpho.destiny2mod.perk.RollEffects.honedLoaded(gunItemStack))return;
        if (!hone && currentAmmo >= maxAmmo) {
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[Reload] mag full, skip reload ({} >= {})", currentAmmo, maxAmmo);
            return;
        }
        boolean canReload = gunItem.canReload(this.player, gunItemStack);
        IGunOperator operator = IGunOperator.fromLivingEntity(this.player);
        if (this.data.clientReloading || operator.getSynReloadState().getStateType().isReloading()) return;
        if (!hone && operator.needCheckAmmo() && !canReload) {
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[Reload] cannot reload (ammoCount={}, needCheckAmmo={})",
                currentAmmo, operator.needCheckAmmo());
            return;
        }
        if (NeoForge.EVENT_BUS.post(new GunReloadEvent(this.player, gunItemStack, LogicalSide.CLIENT)).isCanceled()) {
            return;
        }
        this.data.lockState(op -> op.getSynReloadState().getStateType().isReloading());
        this.data.clientReloading = true;
        this.data.clientReloadingSinceMs = System.currentTimeMillis();
        var bodyStages=gunData.getSegmentedReload();
        double bodyLoop=bodyStages==null?0:bodyStages.withClock(gunItemStack,this.player).loopSeconds;
        int reloadTicks=com.atlanticpho.destiny2mod.item.GunDataAccess.reloadTicks(gunItemStack,this.player);
        com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.reload(this.player,gunItemStack,
                50*reloadTicks,false,bodyLoop,0);
        this.data.clientReloadReadyTimestamp = com.atlanticpho.destiny2mod.item.GunDataAccess.hasNativeMagazineCompletion(gunItemStack)
            ? this.data.clientReloadingSinceMs + 50L * com.atlanticpho.destiny2mod.item.GunDataAccess.magazineReadyTicks(
                gunItemStack,reloadTicks) : 0L;
        NetworkHandler.sendToServer(new ClientMessagePlayerReloadGun(
            com.atlanticpho.destiny2mod.combat.WeaponActionIdentity.of(gunItemStack, this.player.getInventory().selected),this.data.reloadIntent.predict()));
        this.doReloadAnimation(gunItem, display, gunData, gunItemStack, useInventoryAmmo);
    }

    private void doReloadAnimation(IGun iGun, GunDisplayInstance display, GunData gunData, ItemStack gunItemStack, boolean useInventoryAmmo) {
        AnimationStateMachine stateMachine = display.getAnimationStateMachine();
        if (stateMachine == null) {
            return;
        }
        Bolt boltType = gunData.getBolt();
        boolean isEmpty = (boltType == Bolt.OPEN_BOLT && iGun.getCurrentAmmoCount(gunItemStack) <= 0)
                || (boltType != Bolt.OPEN_BOLT && !iGun.hasBulletInBarrel(gunItemStack));
        SoundPlayManager.stopPlayGunSound();
        SoundPlayManager.playReloadSound(this.player, display, isEmpty && !useInventoryAmmo);
        stateMachine.trigger("reload");
    }

    private void cancelReload(GunDisplayInstance display) {
        IGunOperator operator = IGunOperator.fromLivingEntity(this.player);
        if (!operator.getSynReloadState().getStateType().isReloading()) {
            return;
        }
        NetworkHandler.sendToServer(new ClientMessagePlayerCancelReload(
            com.atlanticpho.destiny2mod.combat.WeaponActionIdentity.of(this.player.getMainHandItem(), this.player.getInventory().selected),this.data.reloadIntent.cancel()));
        com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.reload(this.player,this.player.getMainHandItem(),0,true,0,0);
        AnimationStateMachine stateMachine = display.getAnimationStateMachine();
        if (stateMachine != null) {
            stateMachine.trigger("cancel_reload");
        }
    }
}
