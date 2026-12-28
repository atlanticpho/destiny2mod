package com.atlanticpho.destiny2mod.api.item.builder;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.item.nbt.AttachmentItemDataAccessor;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.api.item.builder.AttachmentItemBuilder 一致（1.21.1 适配）。
 */
public final class AttachmentItemBuilder {
    private int count;
    private ResourceLocation attachmentId;

    private AttachmentItemBuilder() {
        this.count = 1;
        this.attachmentId = DefaultAssets.EMPTY_ATTACHMENT_ID;
    }

    public static AttachmentItemBuilder create() {
        return new AttachmentItemBuilder();
    }

    public AttachmentItemBuilder setCount(int count) {
        this.count = Math.max(count, 1);
        return this;
    }

    public AttachmentItemBuilder setId(ResourceLocation attachmentId) {
        this.attachmentId = attachmentId;
        return this;
    }

    public ItemStack build() {
        ItemStack stack = new ItemStack(ModRegistry.ATTACHMENT.get(), this.count);
        if (stack.getItem() instanceof AttachmentItemDataAccessor attachment) {
            attachment.setAttachmentId(stack, this.attachmentId);
        }
        return stack;
    }
}
