package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.resource.pojo.data.gun.GunMeleeData 逐字一致。 */
public class GunMeleeData {
    @SerializedName("distance")
    private float distance = 1.0f;
    @SerializedName("cooldown")
    private float cooldown = 1.0f;
    @SerializedName("default")
    @Nullable
    private GunDefaultMeleeData defaultMeleeData = null;

    public float getDistance() {
        return this.distance;
    }

    public float getCooldown() {
        return this.cooldown;
    }

    @Nullable
    public GunDefaultMeleeData getDefaultMeleeData() {
        return this.defaultMeleeData;
    }
}
