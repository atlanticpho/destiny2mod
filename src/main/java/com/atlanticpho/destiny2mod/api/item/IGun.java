package com.atlanticpho.destiny2mod.api.item;

import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.MagazineLockType;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.api.item.IGun 逐字一致。 */
public interface IGun {
    @Nullable
    static IGun getIGunOrNull(@Nullable ItemStack stack) {
        if (stack == null) {
            return null;
        }
        Item item = stack.getItem();
        if (item instanceof IGun iGun) {
            return iGun;
        }
        return null;
    }

    @Deprecated
    static boolean mainhandHoldGun(LivingEntity livingEntity) {
        return livingEntity.getMainHandItem().getItem() instanceof IGun;
    }

    static boolean mainHandHoldGun(LivingEntity livingEntity) {
        return livingEntity.getMainHandItem().getItem() instanceof IGun;
    }

    @Deprecated
    static FireMode getMainhandFireMode(LivingEntity livingEntity) {
        ItemStack mainHandItem = livingEntity.getMainHandItem();
        Item item = mainHandItem.getItem();
        if (item instanceof IGun iGun) {
            return iGun.getFireMode(mainHandItem);
        }
        return FireMode.UNKNOWN;
    }

    static FireMode getMainHandFireMode(LivingEntity livingEntity) {
        ItemStack mainHandItem = livingEntity.getMainHandItem();
        Item item = mainHandItem.getItem();
        if (item instanceof IGun iGun) {
            return iGun.getFireMode(mainHandItem);
        }
        return FireMode.UNKNOWN;
    }

    float getAimingZoom(ItemStack var1);

    boolean useDummyAmmo(ItemStack var1);

    int getDummyAmmoAmount(ItemStack var1);

    void setDummyAmmoAmount(ItemStack var1, int var2);

    void addDummyAmmoAmount(ItemStack var1, int var2);

    boolean hasMaxDummyAmmo(ItemStack var1);

    int getMaxDummyAmmoAmount(ItemStack var1);

    void setMaxDummyAmmoAmount(ItemStack var1, int var2);

    boolean hasAttachmentLock(ItemStack var1);

    void setAttachmentLock(ItemStack var1, boolean var2);

    @Nonnull
    ResourceLocation getGunId(ItemStack var1);

    void setGunId(ItemStack var1, @Nullable ResourceLocation var2);

    @Nonnull
    ResourceLocation getGunDisplayId(ItemStack var1);

    void setGunDisplayId(ItemStack var1, @Nullable ResourceLocation var2);

    int getLevel(int var1);

    int getExp(int var1);

    int getMaxLevel();

    int getLevel(ItemStack var1);

    int getExp(ItemStack var1);

    int getExpToNextLevel(ItemStack var1);

    int getExpCurrentLevel(ItemStack var1);

    FireMode getFireMode(ItemStack var1);

    void setFireMode(ItemStack var1, @Nullable FireMode var2);

    int getCurrentAmmoCount(ItemStack var1);

    void setCurrentAmmoCount(ItemStack var1, int var2);

    void reduceCurrentAmmoCount(ItemStack var1);

    void dropAllAmmo(Player var1, ItemStack var2);

    @Nonnull
    ItemStack getAttachment(ItemStack var1, AttachmentType var2);

    @Nonnull
    ItemStack getBuiltinAttachment(ItemStack var1, AttachmentType var2);

    @Nullable
    CompoundTag getAttachmentTag(ItemStack var1, AttachmentType var2);

    @Nonnull
    ResourceLocation getBuiltInAttachmentId(ItemStack var1, AttachmentType var2);

    @Nonnull
    ResourceLocation getAttachmentId(ItemStack var1, AttachmentType var2);

    void installAttachment(@Nonnull ItemStack var1, @Nonnull ItemStack var2);

    void unloadAttachment(@Nonnull ItemStack var1, AttachmentType var2);

    boolean allowAttachment(ItemStack var1, ItemStack var2);

    boolean allowAttachmentType(ItemStack var1, AttachmentType var2);

    boolean hasBulletInBarrel(ItemStack var1);

    void setBulletInBarrel(ItemStack var1, boolean var2);

    boolean useInventoryAmmo(ItemStack var1);

    boolean hasInventoryAmmo(LivingEntity var1, ItemStack var2, boolean var3);

    int getRPM(ItemStack var1);

    boolean isUseHeat(ItemStack var1);

    boolean isInfiniteAmmo(ItemStack var1);

    MagazineLockType getMagazineLockType(ItemStack var1);

    boolean isOverHeat(ItemStack var1);

    int getHeatCount(ItemStack var1);

    void setHeatCount(ItemStack var1, int var2);

    int getUpperLimit(ItemStack var1);

    int getHeatRate(ItemStack var1);

    int getCoolingRate(ItemStack var1);

    int getCoolingDelay(ItemStack var1);

    int getOverHeatTime(ItemStack var1);
}
