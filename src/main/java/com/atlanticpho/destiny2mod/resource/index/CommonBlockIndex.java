package com.atlanticpho.destiny2mod.resource.index;

import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import com.atlanticpho.destiny2mod.resource.pojo.BlockIndexPOJO;
import com.atlanticpho.destiny2mod.resource.pojo.data.block.BlockData;
import com.google.common.base.Preconditions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;

/**
 * 与 TACZ com.tacz.guns.resource.index.CommonBlockIndex 一致。
 * 裁剪：recipeFilter（RecipeFilter 系统未移植），getFilter 返回 null。
 * 1.21.1 适配：ForgeRegistries.ITEMS → BuiltInRegistries.ITEM。
 */
public class CommonBlockIndex {
    private BlockIndexPOJO pojo;
    private BlockItem block;
    private BlockData data;

    public static CommonBlockIndex getInstance(BlockIndexPOJO gunIndexPOJO) throws IllegalArgumentException {
        return getInstance(gunIndexPOJO, CommonAssetsManager.get());
    }

    public static CommonBlockIndex getInstance(BlockIndexPOJO gunIndexPOJO, ICommonResourceProvider provider) throws IllegalArgumentException {
        CommonBlockIndex index = new CommonBlockIndex();
        index.pojo = gunIndexPOJO;
        CommonBlockIndex.checkIndex(gunIndexPOJO, index);
        CommonBlockIndex.checkData(gunIndexPOJO, index, provider);
        return index;
    }

    private static void checkIndex(BlockIndexPOJO block, CommonBlockIndex index) {
        Preconditions.checkArgument(block != null, "index object file is empty");
        ResourceLocation id = block.getId();
        Object object = id == null ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id);
        if (!(object instanceof BlockItem)) {
            throw new IllegalArgumentException("BlockItem not found for " + block.getName());
        }
        index.block = (BlockItem) object;
    }

    private static void checkData(BlockIndexPOJO block, CommonBlockIndex index, ICommonResourceProvider provider) {
        ResourceLocation pojoData = block.getData();
        Preconditions.checkArgument(pojoData != null, "index object missing pojoData field");
        BlockData data = provider.getBlockData(pojoData);
        Preconditions.checkArgument(data != null, "there is no corresponding data file");
        index.data = data;
    }

    public BlockIndexPOJO getPojo() {
        return this.pojo;
    }

    public BlockItem getBlock() {
        return this.block;
    }

    public BlockData getData() {
        return this.data;
    }
}
