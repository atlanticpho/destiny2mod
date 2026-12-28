package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.AmmoParticle;
import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.gun.GunAmmo 逐字一致。 */
public class GunAmmo {
    @Nullable
    @SerializedName("tracer_color")
    private String tracerColor = null;
    @Nullable
    @SerializedName("particle")
    private AmmoParticle particle = null;

    @Nullable
    public String getTracerColor() {
        return this.tracerColor;
    }

    @Nullable
    public AmmoParticle getParticle() {
        return this.particle;
    }
}
