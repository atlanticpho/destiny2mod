package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.nbt.AttachmentItemDataAccessor;
import com.atlanticpho.destiny2mod.api.item.nbt.GunItemDataAccessor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.modifier.custom.AdsModifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntityAim 一致（1.21.1 适配）。
 */
public class LivingEntityAim {
    private final LivingEntity shooter;
    private final ShooterDataHolder data;

    public LivingEntityAim(LivingEntity shooter, ShooterDataHolder data) {
        this.shooter = shooter;
        this.data = data;
    }

    public void aim(boolean isAim) {
        this.data.isAiming = isAim
            && !com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.replacesHeldGun(this.shooter);
    }

    public void zoom() {
        if (this.data.currentGunItem == null) {
            return;
        }
        ItemStack gunItemStack = this.data.currentGunItem.get();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return;
        }
        ResourceLocation scopeId = iGun.getAttachmentId(gunItemStack, AttachmentType.SCOPE);
        CompoundTag tag = iGun.getAttachmentTag(gunItemStack, AttachmentType.SCOPE);
        if (DefaultAssets.isEmptyAttachmentId(scopeId)) {
            return;
        }
        if (tag == null) {
            return;
        }
        TimelessAPI.getCommonAttachmentIndex(scopeId).ifPresent(index -> {
            int next = (AttachmentItemDataAccessor.getZoomNumberFromTag(tag) + 1) % Integer.MAX_VALUE;
            CustomData.update(DataComponents.CUSTOM_DATA, gunItemStack, data ->
                    AttachmentItemDataAccessor.setZoomNumberToTag(
                            data.getCompound(GunItemDataAccessor.GUN_ATTACHMENT_BASE + "." + AttachmentType.SCOPE.name()).getCompound("tag"), next));
        });
    }

    public void tickAimingProgress() {
        ItemStack gunItemStack = data.currentGunItem == null ? ItemStack.EMPTY : data.currentGunItem.get();
        var gun = IGun.getIGunOrNull(gunItemStack);
        var index = gun == null ? null : TimelessAPI.getCommonGunIndex(gun.getGunId(gunItemStack)).orElse(null);
        if (index == null || com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.replacesHeldGun(shooter)) {
            data.isAiming = false;
            data.aimingProgress = 0.0f;
            data.aimingTimestamp = System.currentTimeMillis();
            return;
        }
        GunData gunData = index.getGunData();
        float cachedTime = Math.max(0.0f, this.data.cacheProperty != null
            ? this.data.cacheProperty.getCache(AdsModifier.ID)
            : gunData.getAimTime());
        float aimTime = gunData.getNativePerkStats() == null
            ? cachedTime * com.atlanticpho.destiny2mod.perk.WeaponStats.actionTime(gunItemStack,"aim")
            : com.atlanticpho.destiny2mod.item.GunDataAccess.aimSeconds(gunItemStack)
                + cachedTime - gunData.getAimTime();
        aimTime *= com.atlanticpho.destiny2mod.armor.ArmorStatRules.reload(
            com.atlanticpho.destiny2mod.armor.ArmorEffects.value(this.shooter,
                com.atlanticpho.destiny2mod.armor.ArmorStat.WEAPONS));
        // The server and local predictor advance in game ticks. Wall time after
        // switching weapons or a stalled tick must not skip the ADS transition.
        float alpha = 0.05f / Math.max(0.05f, aimTime);
        if (this.data.isAiming) {
            this.data.aimingProgress += alpha;
            if (this.data.aimingProgress > 1.0f) {
                this.data.aimingProgress = 1.0f;
            }
        } else {
            this.data.aimingProgress -= alpha;
            if (this.data.aimingProgress < 0.0f) {
                this.data.aimingProgress = 0.0f;
            }
        }
        this.data.aimingTimestamp = System.currentTimeMillis();
    }

    public void tickSprint() {
        if (com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.replacesHeldGun(this.shooter)) {
            this.data.sprintTimeS = 0.0f;
            this.data.sprintTimestamp = System.currentTimeMillis();
            return;
        }
        ItemStack stack = data.currentGunItem == null ? ItemStack.EMPTY : data.currentGunItem.get();
        var gun = IGun.getIGunOrNull(stack);
        var index = gun == null ? null : TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElse(null);
        if (index == null) {
            data.sprintTimeS = 0;
            data.sprintTimestamp = System.currentTimeMillis();
            return;
        }
        var reload = IGunOperator.fromLivingEntity(shooter).getSynReloadState().getStateType();
        if (data.isAiming || reload.isReloading() && !reload.isReloadFinishing()) shooter.setSprinting(false);
        if (data.sprintTimestamp == -1) data.sprintTimestamp = System.currentTimeMillis();
        float sprintTime = index.getGunData().getSprintTime();
            if (this.shooter.isSprinting() && !this.shooter.isPassenger()) {
                this.data.sprintTimeS += (float) (System.currentTimeMillis() - this.data.sprintTimestamp) / 1000.0f;
                if (this.data.sprintTimeS > sprintTime) {
                    this.data.sprintTimeS = sprintTime;
                }
            } else {
                this.data.sprintTimeS -= (float) (System.currentTimeMillis() - this.data.sprintTimestamp) / 1000.0f;
                if (this.data.sprintTimeS < 0.0f) {
                    this.data.sprintTimeS = 0.0f;
                }
            }
        this.data.sprintTimestamp = System.currentTimeMillis();
    }
}
