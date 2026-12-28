package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.google.gson.annotations.SerializedName;
import net.minecraft.resources.ResourceLocation;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.gun.MuzzleFlash 逐字一致。 */
public class MuzzleFlash {
    @SerializedName("texture")
    protected ResourceLocation texture = null;
    @SerializedName("scale")
    private float scale = 1.0f;

    public ResourceLocation getTexture() {
        if (texture==null)return null;
        String path=texture.getPath();
        return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(),
            (path.startsWith("textures/")?path:"textures/"+path)+(path.endsWith(".png")?"":".png"));
    }

    public float getScale() {
        return this.scale;
    }
}
