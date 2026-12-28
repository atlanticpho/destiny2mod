package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IAttachment;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.nbt.AttachmentItemDataAccessor;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAttachmentIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonAttachmentIndex;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.item.AttachmentItem 一致（1.21.1 适配，裁剪 AttachmentIdFix/AttachmentItemTooltip）。
 */
public class AttachmentItem extends Item implements AttachmentItemDataAccessor {
    public AttachmentItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation attachmentId = this.getAttachmentId(stack);
        Optional<ClientAttachmentIndex> attachmentIndex = TimelessAPI.getClientAttachmentIndex(attachmentId);
        if (attachmentIndex.isPresent()) {
            return Component.translatable(attachmentIndex.get().getName());
        }
        return super.getName(stack);
    }

    @Override
    public AttachmentType getType(ItemStack stack) {
        IAttachment attachment = IAttachment.getIAttachmentOrNull(stack);
        if (attachment != null) {
            ResourceLocation attachmentId = attachment.getAttachmentId(stack);
            return TimelessAPI.getCommonAttachmentIndex(attachmentId)
                    .map(CommonAttachmentIndex::getType)
                    .orElse(AttachmentType.NONE);
        }
        return AttachmentType.NONE;
    }
}
