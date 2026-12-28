package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.atlanticpho.destiny2mod.client.resource.pojo.TransformScale;
import com.google.gson.annotations.SerializedName;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.gun.GunTransform 逐字一致。 */
public class GunTransform {
    @SerializedName("scale")
    private TransformScale scale;

    public static GunTransform getDefault() {
        GunTransform gunTransform = new GunTransform();
        gunTransform.scale = TransformScale.getGunDefault();
        return gunTransform;
    }

    public TransformScale getScale() {
        return this.scale;
    }
}
