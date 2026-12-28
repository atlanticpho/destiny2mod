package com.atlanticpho.destiny2mod.api.item.builder;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.api.item.gun.GunItemManager;
import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import java.util.EnumMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.api.item.builder.GunItemBuilder 一致（1.21.1 适配：RegistryObject → Holder）。
 */
public final class GunItemBuilder {
    private int count;
    private int ammoCount;
    private ResourceLocation gunId;
    private FireMode fireMode;
    private boolean bulletInBarrel;
    private EnumMap<AttachmentType, ResourceLocation> attachments;

    private GunItemBuilder() {
        this.count = 1;
        this.ammoCount = 0;
        this.fireMode = FireMode.UNKNOWN;
        this.bulletInBarrel = false;
        this.attachments = Maps.newEnumMap(AttachmentType.class);
    }

    public static GunItemBuilder create() {
        return new GunItemBuilder();
    }

    public GunItemBuilder setCount(int count) {
        this.count = Math.max(count, 1);
        return this;
    }

    public GunItemBuilder setAmmoCount(int ammoCount) {
        this.ammoCount = Math.max(ammoCount, 0);
        return this;
    }

    public GunItemBuilder setId(ResourceLocation gunId) {
        this.gunId = gunId;
        return this;
    }

    public GunItemBuilder setFireMode(FireMode fireMode) {
        this.fireMode = fireMode;
        return this;
    }

    public GunItemBuilder setAmmoInBarrel(boolean bulletInBarrel) {
        this.bulletInBarrel = bulletInBarrel;
        return this;
    }

    public GunItemBuilder putAttachment(AttachmentType type, ResourceLocation attachmentId) {
        this.attachments.put(type, attachmentId);
        return this;
    }

    public GunItemBuilder putAllAttachment(EnumMap<AttachmentType, ResourceLocation> attachments) {
        this.attachments.putAll(attachments);
        return this;
    }

    public ItemStack build() {
        String itemType = TimelessAPI.getCommonGunIndex(this.gunId).map(index -> index.getPojo().getItemType()).orElse(null);
        Preconditions.checkArgument(itemType != null, "Wrong gun id: %s", this.gunId);
        Holder<? extends Item> gunItem = GunItemManager.forGunId(this.gunId);
        Preconditions.checkArgument(gunItem != null, "No registered item for gun ID: %s", this.gunId);
        ItemStack gunItemStack = new ItemStack(gunItem.value(), this.count);
        if (gunItemStack.getItem() instanceof IGun iGun) {
            iGun.setGunId(gunItemStack, this.gunId);
            iGun.setFireMode(gunItemStack, this.fireMode);
            iGun.setCurrentAmmoCount(gunItemStack, this.ammoCount);
            iGun.setBulletInBarrel(gunItemStack, this.bulletInBarrel);
            this.attachments.forEach((type, attachmentId) -> {
                ItemStack attachmentStack = AttachmentItemBuilder.create().setId(attachmentId).build();
                var attachment = com.atlanticpho.destiny2mod.api.item.IAttachment.getIAttachmentOrNull(attachmentStack);
                if (attachment != null && attachment.getType(attachmentStack) == type) iGun.installAttachment(gunItemStack, attachmentStack);
            });
        }
        return gunItemStack;
    }
}
