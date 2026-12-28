package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.google.gson.annotations.SerializedName;

/** 与 TACZ com.tacz.guns.resource.pojo.data.gun.GunReloadTime 逐字一致。 */
public class GunReloadTime {
    @SerializedName("empty")
    private float emptyTime = 2.5f;
    @SerializedName("tactical")
    private float tacticalTime = 2.0f;

    public float getEmptyTime() {
        return this.emptyTime;
    }

    public float getTacticalTime() {
        return this.tacticalTime;
    }
}
