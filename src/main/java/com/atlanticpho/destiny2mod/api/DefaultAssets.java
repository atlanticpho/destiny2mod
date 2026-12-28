package com.atlanticpho.destiny2mod.api;

import net.minecraft.resources.ResourceLocation;

/** 与 TACZ com.tacz.guns.api.DefaultAssets 逐字一致（1.21.1 用 ResourceLocation.fromNamespaceAndPath）。 */
public final class DefaultAssets {
    public static ResourceLocation DEFAULT_GUN_DISPLAY_ID = ResourceLocation.fromNamespaceAndPath("tacz", "default");
    public static ResourceLocation EMPTY_GUN_ID = ResourceLocation.fromNamespaceAndPath("tacz", "empty");
    public static ResourceLocation DEFAULT_AMMO_ID = ResourceLocation.fromNamespaceAndPath("tacz", "762x39");
    public static ResourceLocation EMPTY_AMMO_ID = ResourceLocation.fromNamespaceAndPath("tacz", "empty");
    public static ResourceLocation DEFAULT_BLOCK_ID = ResourceLocation.fromNamespaceAndPath("tacz", "gun_smith_table");
    public static ResourceLocation EMPTY_BLOCK_ID = ResourceLocation.fromNamespaceAndPath("tacz", "empty");
    public static ResourceLocation DEFAULT_ATTACHMENT_ID = ResourceLocation.fromNamespaceAndPath("tacz", "sight_sro_dot");
    public static ResourceLocation EMPTY_ATTACHMENT_ID = ResourceLocation.fromNamespaceAndPath("tacz", "empty");
    public static ResourceLocation DEFAULT_ATTACHMENT_SKIN_ID = ResourceLocation.fromNamespaceAndPath("tacz", "sight_sro_dot_blue");
    public static ResourceLocation EMPTY_ATTACHMENT_SKIN_ID = ResourceLocation.fromNamespaceAndPath("tacz", "empty");

    public static boolean isEmptyAttachmentId(ResourceLocation attachmentId) {
        return EMPTY_ATTACHMENT_ID.equals(attachmentId);
    }
}
