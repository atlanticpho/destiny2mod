package com.atlanticpho.destiny2mod.client.resource.pojo.display.block;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.IDisplay;
import com.google.gson.annotations.SerializedName;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.resources.ResourceLocation;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.block.BlockDisplay 逐字一致。 */
public class BlockDisplay implements IDisplay {
    @SerializedName("model")
    private ResourceLocation modelLocation;
    @SerializedName("texture")
    private ResourceLocation modelTexture;
    @SerializedName("transforms")
    private ItemTransforms transforms;

    public ResourceLocation getModelLocation() {
        return this.modelLocation;
    }

    public ResourceLocation getModelTexture() {
        return this.modelTexture;
    }

    public ItemTransforms getTransforms() {
        return this.transforms;
    }

    @Override
    public void init() {
        if (this.modelTexture != null) {
            this.modelTexture = converter.fileToId(this.modelTexture);
        }
    }
}
