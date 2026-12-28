package com.atlanticpho.destiny2mod.api.item;

import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.api.item.IAttachment 逐字一致。 */
public interface IAttachment {
    @Nullable
    static IAttachment getIAttachmentOrNull(@Nullable ItemStack stack) {
        if (stack == null) {
            return null;
        }
        Item item = stack.getItem();
        if (item instanceof IAttachment iAttachment) {
            return iAttachment;
        }
        return null;
    }

    @Nonnull
    ResourceLocation getAttachmentId(ItemStack var1);

    void setAttachmentId(ItemStack var1, @Nullable ResourceLocation var2);

    @Deprecated
    @Nullable
    ResourceLocation getSkinId(ItemStack var1);

    @Deprecated
    void setSkinId(ItemStack var1, @Nullable ResourceLocation var2);

    int getZoomNumber(ItemStack var1);

    void setZoomNumber(ItemStack var1, int var2);

    @Nonnull
    AttachmentType getType(ItemStack var1);
}
