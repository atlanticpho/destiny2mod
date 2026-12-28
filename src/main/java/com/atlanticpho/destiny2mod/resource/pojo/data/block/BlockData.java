package com.atlanticpho.destiny2mod.resource.pojo.data.block;

import com.google.gson.annotations.SerializedName;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** 与 TACZ com.tacz.guns.resource.pojo.data.block.BlockData 逐字一致。 */
public class BlockData {
    @SerializedName("filter")
    @NotNull
    private ResourceLocation filter = ResourceLocation.fromNamespaceAndPath("tacz", "default");

    @NotNull
    public ResourceLocation getFilter() {
        return this.filter;
    }
}
