package com.atlanticpho.destiny2mod.api.item.nbt;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IAttachment;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.builder.AttachmentItemBuilder;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.ZoomData;
import java.util.Objects;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 与 TACZ com.tacz.guns.api.item.nbt.GunItemDataAccessor 一致（1.21.1 适配）。
 * 抽象方法 getLevel(int)/getMaxLevel()/getExp(int) 为枪械经验/等级系统接口，由 GunItem 实现。
 */
public interface GunItemDataAccessor extends IGun {
    String GUN_ID_TAG = "GunId";
    String GUN_FIRE_MODE_TAG = "GunFireMode";
    String GUN_HAS_BULLET_IN_BARREL = "HasBulletInBarrel";
    String GUN_CURRENT_AMMO_COUNT_TAG = "GunCurrentAmmoCount";
    String GUN_ATTACHMENT_BASE = "Attachment";
    String GUN_EXP_TAG = "GunLevelExp";
    String GUN_DUMMY_AMMO = "DummyAmmo";
    String GUN_MAX_DUMMY_AMMO = "MaxDummyAmmo";
    String GUN_ATTACHMENT_LOCK = "AttachmentLock";
    String GUN_DISPLAY_ID_TAG = "GunDisplayId";
    String GUN_HEAT_COUNT = "GunHeatCount";

    /** 枪械经验/等级系统：经验换算等级 / 最大等级 / 等级所需经验。 */
    int getLevel(int exp);

    int getMaxLevel();

    int getExp(int level);

    // Borrow for reads only. CustomData.update publishes writes on the owning stack.
    private static CompoundTag readTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
    }

    /** 获取当前可用的 RegistryAccess（服务端优先，客户端其次），用于 ItemStack NBT 序列化。 */
    private static RegistryAccess getRegistryAccess() {
        if (net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() != null) {
            return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().registryAccess();
        }
        if (net.minecraft.client.Minecraft.getInstance().level != null) {
            return net.minecraft.client.Minecraft.getInstance().level.registryAccess();
        }
        return RegistryAccess.EMPTY;
    }

    // ===== 假弹药（dummy ammo） =====

    default boolean useDummyAmmo(ItemStack stack) {
        return readTag(stack).contains(GUN_DUMMY_AMMO);
    }

    default int getDummyAmmoAmount(ItemStack stack) {
        return Math.max(0, readTag(stack).getInt(GUN_DUMMY_AMMO));
    }

    default void setDummyAmmoAmount(ItemStack stack, int count) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(GUN_DUMMY_AMMO, Math.max(0, count)));
    }

    default void addDummyAmmoAmount(ItemStack stack, int count) {
        if (!useDummyAmmo(stack)) {
            return;
        }
        int max = hasMaxDummyAmmo(stack) ? getMaxDummyAmmoAmount(stack) : Integer.MAX_VALUE;
        int result = Math.min(getDummyAmmoAmount(stack) + count, max);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(GUN_DUMMY_AMMO, Math.max(0, result)));
    }

    default boolean hasMaxDummyAmmo(ItemStack stack) {
        return readTag(stack).contains(GUN_MAX_DUMMY_AMMO);
    }

    default int getMaxDummyAmmoAmount(ItemStack stack) {
        return Math.max(0, readTag(stack).getInt(GUN_MAX_DUMMY_AMMO));
    }

    default void setMaxDummyAmmoAmount(ItemStack stack, int count) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(GUN_MAX_DUMMY_AMMO, Math.max(0, count)));
    }

    // ===== 附件锁定 =====

    default boolean hasAttachmentLock(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        return tag.contains(GUN_ATTACHMENT_LOCK) && tag.getBoolean(GUN_ATTACHMENT_LOCK);
    }

    default void setAttachmentLock(ItemStack stack, boolean isLock) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(GUN_ATTACHMENT_LOCK, isLock));
    }

    // ===== 枪械 ID / 显示 ID =====

    @Override
    default ResourceLocation getGunId(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(GUN_ID_TAG)) {
            return Objects.requireNonNullElse(ResourceLocation.tryParse(tag.getString(GUN_ID_TAG)), DefaultAssets.EMPTY_GUN_ID);
        }
        return DefaultAssets.EMPTY_GUN_ID;
    }

    @Override
    default void setGunId(ItemStack stack, ResourceLocation gunId) {
        if (gunId != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(GUN_ID_TAG, gunId.toString()));
        }
    }

    default ResourceLocation getGunDisplayId(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(GUN_DISPLAY_ID_TAG)) {
            return Objects.requireNonNullElse(ResourceLocation.tryParse(tag.getString(GUN_DISPLAY_ID_TAG)), DefaultAssets.DEFAULT_GUN_DISPLAY_ID);
        }
        return DefaultAssets.DEFAULT_GUN_DISPLAY_ID;
    }

    default void setGunDisplayId(ItemStack stack, ResourceLocation gunDisplayId) {
        if (gunDisplayId != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(GUN_DISPLAY_ID_TAG, gunDisplayId.toString()));
        }
    }

    // ===== 经验 / 等级 =====

    default int getLevel(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(GUN_EXP_TAG)) {
            return getLevel(tag.getInt(GUN_EXP_TAG));
        }
        return 0;
    }

    default int getExp(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(GUN_EXP_TAG)) {
            return tag.getInt(GUN_EXP_TAG);
        }
        return 0;
    }

    default int getExpToNextLevel(ItemStack stack) {
        int exp = getExp(stack);
        int level = getLevel(exp);
        if (level >= getMaxLevel()) {
            return 0;
        }
        return getExp(level + 1) - exp;
    }

    default int getExpCurrentLevel(ItemStack stack) {
        int exp = getExp(stack);
        int level = getLevel(exp);
        if (level <= 0) {
            return exp;
        }
        return exp - getExp(level - 1);
    }

    // ===== 射击模式 =====

    @Override
    default FireMode getFireMode(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(GUN_FIRE_MODE_TAG)) {
            return FireMode.valueOf(tag.getString(GUN_FIRE_MODE_TAG));
        }
        return FireMode.UNKNOWN;
    }

    @Override
    default void setFireMode(ItemStack stack, FireMode fireMode) {
        if (fireMode != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(GUN_FIRE_MODE_TAG, fireMode.name()));
        }
    }

    // ===== 弹药 =====

    @Override
    default int getCurrentAmmoCount(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(GUN_CURRENT_AMMO_COUNT_TAG)) {
            return tag.getInt(GUN_CURRENT_AMMO_COUNT_TAG);
        }
        return 0;
    }

    @Override
    default void setCurrentAmmoCount(ItemStack stack, int count) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(GUN_CURRENT_AMMO_COUNT_TAG, Math.max(0, count)));
    }

    @Override
    default void reduceCurrentAmmoCount(ItemStack stack) {
        if (useInventoryAmmo(stack) || isInfiniteAmmo(stack)) {
            return;
        }
        setCurrentAmmoCount(stack, getCurrentAmmoCount(stack) - 1);
    }

    // ===== 附件 =====

    default CompoundTag getAttachmentTag(ItemStack stack, AttachmentType attachmentType) {
        if (!allowAttachmentType(stack, attachmentType)) {
            return null;
        }
        CompoundTag tag = readTag(stack);
        String name = GUN_ATTACHMENT_BASE + "." + attachmentType.name();
        if (tag.contains(name)) {
            CompoundTag attachment = tag.getCompound(name);
            if (attachment.contains("tag")) {
                return attachment.getCompound("tag");
            }
        }
        return null;
    }

    default ItemStack getBuiltinAttachment(ItemStack stack, AttachmentType type) {
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) {
            return ItemStack.EMPTY;
        }
        var gunIndex = TimelessAPI.getCommonGunIndex(iGun.getGunId(stack)).orElse(null);
        if (gunIndex != null) {
            var builtInAttachments = gunIndex.getGunData().getBuiltInAttachments();
            if (builtInAttachments.containsKey(type)) {
                return AttachmentItemBuilder.create().setId(builtInAttachments.get(type)).build();
            }
        }
        return ItemStack.EMPTY;
    }

    default ItemStack getAttachment(ItemStack stack, AttachmentType type) {
        if (!allowAttachmentType(stack, type)) {
            return ItemStack.EMPTY;
        }
        CompoundTag tag = readTag(stack);
        String name = GUN_ATTACHMENT_BASE + "." + type.name();
        if (tag.contains(name)) {
            return ItemStack.parse(getRegistryAccess(), tag.getCompound(name)).orElse(ItemStack.EMPTY);
        }
        return ItemStack.EMPTY;
    }

    default ResourceLocation getBuiltInAttachmentId(ItemStack stack, AttachmentType type) {
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) {
            return DefaultAssets.EMPTY_ATTACHMENT_ID;
        }
        var gunIndex = TimelessAPI.getCommonGunIndex(iGun.getGunId(stack)).orElse(null);
        if (gunIndex != null) {
            var builtInAttachments = gunIndex.getGunData().getBuiltInAttachments();
            if (builtInAttachments.containsKey(type)) {
                return builtInAttachments.get(type);
            }
        }
        return DefaultAssets.EMPTY_ATTACHMENT_ID;
    }

    @Override
    default ResourceLocation getAttachmentId(ItemStack stack, AttachmentType type) {
        CompoundTag tag = getAttachmentTag(stack, type);
        if (tag != null) {
            return AttachmentItemDataAccessor.getAttachmentIdFromTag(tag);
        }
        return DefaultAssets.EMPTY_ATTACHMENT_ID;
    }

    @Override
    default void installAttachment(ItemStack stack, ItemStack attachmentStack) {
        if (!allowAttachment(stack, attachmentStack)) {
            return;
        }
        IAttachment attachment = IAttachment.getIAttachmentOrNull(attachmentStack);
        if (attachment == null) {
            return;
        }
        String name = GUN_ATTACHMENT_BASE + "." + attachment.getType(attachmentStack).name();
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(name, attachmentStack.save(getRegistryAccess())));
    }

    @Override
    default void unloadAttachment(ItemStack stack, AttachmentType type) {
        if (!allowAttachmentType(stack, type)) {
            return;
        }
        String name = GUN_ATTACHMENT_BASE + "." + type.name();
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(name));
    }

    default float getAimingZoom(ItemStack stack) {
        float zoom = 1.0f;
        ResourceLocation scopeId = getAttachmentId(stack, AttachmentType.SCOPE);
        int zoomNumber = 0;
        if (scopeId.equals(DefaultAssets.EMPTY_ATTACHMENT_ID)) {
            scopeId = getBuiltInAttachmentId(stack, AttachmentType.SCOPE);
            zoomNumber = 1;
        }
        if (!DefaultAssets.isEmptyAttachmentId(scopeId)) {
            CompoundTag tag = getAttachmentTag(stack, AttachmentType.SCOPE);
            if (zoomNumber == 0) {
                zoomNumber = AttachmentItemDataAccessor.getZoomNumberFromTag(tag);
            }
            var zoomData = TimelessAPI.getClientAttachmentIndex(scopeId)
                    .map(index -> index.getData().getZoomData()).orElse(null);
            if(zoomData!=null)zoom=zoomData.at(zoomNumber);
        } else {
            zoom = TimelessAPI.getGunDisplay(stack).map(display -> {
                ZoomData zoomData = display.getZoomData();
                if (zoomData != null && zoomData.getZoom() != null && zoomData.getZoom().length > 0) {
                    return zoomData.getZoom()[0];
                }
                return 1.0f;
            }).orElse(1.0f);
        }
        return zoom;
    }

    // ===== 枪膛子弹 =====

    @Override
    default boolean hasBulletInBarrel(ItemStack stack) {
        // 组件存储优先（可靠且自动同步）；旧 NBT tag 作为兼容回退
        Boolean component = stack.get(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_BARREL_BULLET.get());
        if (component != null) {
            return component;
        }
        CompoundTag tag = readTag(stack);
        return tag.contains(GUN_HAS_BULLET_IN_BARREL) && tag.getBoolean(GUN_HAS_BULLET_IN_BARREL);
    }

    @Override
    default void setBulletInBarrel(ItemStack stack, boolean hasBullet) {
        // 用独立 DataComponent：CUSTOM_DATA 内部 tag 写入在 1.21.1 上不可靠（写后即读为 false）
        stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_BARREL_BULLET.get(), hasBullet);
    }

    // ===== 过热 =====

    @Override
    default int getHeatCount(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(GUN_HEAT_COUNT)) {
            return Mth.clamp(tag.getInt(GUN_HEAT_COUNT), 0, getUpperLimit(stack));
        }
        return 0;
    }

    @Override
    default void setHeatCount(ItemStack stack, int heatCount) {
        if (isUseHeat(stack)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(GUN_HEAT_COUNT, heatCount));
        }
    }
}
