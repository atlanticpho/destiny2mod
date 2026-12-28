package com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo;

import com.atlanticpho.destiny2mod.client.resource.pojo.TransformScale;
import com.google.gson.annotations.SerializedName;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.ammo.AmmoTransform 逐字一致。 */
public class AmmoTransform {
    @SerializedName("scale")
    private TransformScale scale;

    public static AmmoTransform getDefault() {
        AmmoTransform ammoTransform = new AmmoTransform();
        ammoTransform.scale = TransformScale.getAmmoDefault();
        return ammoTransform;
    }

    public TransformScale getScale() {
        return this.scale;
    }
}
