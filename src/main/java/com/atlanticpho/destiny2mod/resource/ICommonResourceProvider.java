package com.atlanticpho.destiny2mod.resource;

import com.atlanticpho.destiny2mod.resource.index.CommonAmmoIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonAttachmentIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonBlockIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData;
import com.atlanticpho.destiny2mod.resource.pojo.data.block.BlockData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

/**
 * 与 TACZ com.tacz.guns.resource.ICommonResourceProvider 一致。
 * 裁剪：getRecipeFilter（RecipeFilter 系统未移植）、getScript（Lua 系统按用户决定转 Java 实现）。
 */
public interface ICommonResourceProvider {
    @Nullable
    GunData getGunData(ResourceLocation var1);

    @Nullable
    AttachmentData getAttachmentData(ResourceLocation var1);

    @Nullable
    BlockData getBlockData(ResourceLocation var1);

    @Nullable
    CommonGunIndex getGunIndex(ResourceLocation var1);

    @Nullable
    CommonAmmoIndex getAmmoIndex(ResourceLocation var1);

    @Nullable
    CommonAttachmentIndex getAttachmentIndex(ResourceLocation var1);

    @Nullable
    CommonBlockIndex getBlockIndex(ResourceLocation var1);

    Set<Map.Entry<ResourceLocation, CommonGunIndex>> getAllGuns();

    Set<Map.Entry<ResourceLocation, CommonAmmoIndex>> getAllAmmos();

    Set<Map.Entry<ResourceLocation, CommonAttachmentIndex>> getAllAttachments();

    Set<Map.Entry<ResourceLocation, CommonBlockIndex>> getAllBlocks();

    @Nullable
    Set<String> getAllowAttachmentTags(ResourceLocation gunId);

    @Nullable
    Set<String> getAttachmentTags(ResourceLocation tagId);
}
