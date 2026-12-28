package com.atlanticpho.destiny2mod.api.item.nbt;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.item.IAttachment;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 与 TACZ com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor 一致（1.21.1 适配）。
 */
public interface AttachmentItemDataAccessor extends IAttachment {
    String ATTACHMENT_ID_TAG = "AttachmentId";
    String SKIN_ID_TAG = "SkinId";
    String ZOOM_NUMBER_TAG = "ZoomNumber";

    // Borrow for reads only. CustomData.update publishes writes on the owning stack.
    private static CompoundTag readTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
    }

    @Override
    default ResourceLocation getAttachmentId(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(ATTACHMENT_ID_TAG)) {
            return Objects.requireNonNullElse(ResourceLocation.tryParse(tag.getString(ATTACHMENT_ID_TAG)), DefaultAssets.EMPTY_ATTACHMENT_ID);
        }
        return DefaultAssets.EMPTY_ATTACHMENT_ID;
    }

    @Override
    default void setAttachmentId(ItemStack stack, @Nullable ResourceLocation attachmentId) {
        if (attachmentId == null) {
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(ATTACHMENT_ID_TAG, attachmentId.toString()));
    }

    @Override
    @Deprecated
    default ResourceLocation getSkinId(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(SKIN_ID_TAG)) {
            return Objects.requireNonNullElse(ResourceLocation.tryParse(tag.getString(SKIN_ID_TAG)), DefaultAssets.EMPTY_ATTACHMENT_ID);
        }
        return DefaultAssets.EMPTY_ATTACHMENT_ID;
    }

    @Override
    @Deprecated
    default void setSkinId(ItemStack stack, @Nullable ResourceLocation skinId) {
        if (skinId == null) {
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(SKIN_ID_TAG, skinId.toString()));
    }

    @Override
    default int getZoomNumber(ItemStack stack) {
        CompoundTag tag = readTag(stack);
        if (tag.contains(ZOOM_NUMBER_TAG)) {
            return tag.getInt(ZOOM_NUMBER_TAG);
        }
        return 0;
    }

    @Override
    default void setZoomNumber(ItemStack stack, int zoomNumber) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(ZOOM_NUMBER_TAG, zoomNumber));
    }

    static boolean isAttachmentLike(@Nullable CompoundTag tag) {
        return tag != null && tag.contains(ATTACHMENT_ID_TAG);
    }

    static ResourceLocation getAttachmentIdFromTag(@Nullable CompoundTag tag) {
        if (!isAttachmentLike(tag)) {
            return DefaultAssets.EMPTY_ATTACHMENT_ID;
        }
        return Objects.requireNonNullElse(ResourceLocation.tryParse(tag.getString(ATTACHMENT_ID_TAG)), DefaultAssets.EMPTY_ATTACHMENT_ID);
    }

    static int getZoomNumberFromTag(@Nullable CompoundTag tag) {
        if (!isAttachmentLike(tag)) {
            return 0;
        }
        return tag.getInt(ZOOM_NUMBER_TAG);
    }

    static void setZoomNumberToTag(@Nullable CompoundTag tag, int zoomNumber) {
        if (!isAttachmentLike(tag)) {
            return;
        }
        tag.putInt(ZOOM_NUMBER_TAG, zoomNumber);
    }
}
