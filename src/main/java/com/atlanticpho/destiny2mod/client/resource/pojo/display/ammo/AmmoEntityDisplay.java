package com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo;

import com.google.gson.annotations.SerializedName;
import net.minecraft.resources.ResourceLocation;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.ammo.AmmoEntityDisplay 逐字一致。 */
public class AmmoEntityDisplay {
    @SerializedName("model")
    private ResourceLocation modelLocation;
    @SerializedName("texture")
    protected ResourceLocation modelTexture;

    public ResourceLocation getModelLocation() {
        return this.modelLocation;
    }

    public ResourceLocation getModelTexture() {
        return this.modelTexture;
    }
}
