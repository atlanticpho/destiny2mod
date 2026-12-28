package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.google.gson.annotations.SerializedName;

/** 与 TACZ com.tacz.guns.resource.pojo.data.gun.HeatData 逐字一致。 */
public class HeatData {
    @SerializedName("use_heat")
    private boolean useHeat = false;
    @SerializedName("infinite_ammo")
    private boolean infiniteAmmo = false;
    @SerializedName("magazine_lock_type")
    private MagazineLockType magazineLockType = MagazineLockType.DISABLED;
    @SerializedName("upper_limit")
    private int upperLimit = 100;
    @SerializedName("heat_rate")
    private int heatRate = 2;
    @SerializedName("cooling_rate")
    private int coolingRate = 1;
    @SerializedName("cooling_delay")
    private float coolingDelay = 0.05f;
    @SerializedName("over_heat_time")
    private float overHeatTime = 2.0f;

    public boolean isUseHeat() {
        return this.useHeat;
    }

    public boolean isInfiniteAmmo() {
        return this.useHeat && this.infiniteAmmo;
    }

    public MagazineLockType getMagazineLockType() {
        return this.useHeat ? this.magazineLockType : MagazineLockType.DISABLED;
    }

    public int getUpperLimit() {
        return this.useHeat ? this.upperLimit : 0;
    }

    public int getHeatRate() {
        return this.useHeat ? this.heatRate : 0;
    }

    public int getCoolingRate() {
        return this.useHeat ? this.coolingRate : 0;
    }

    public float getCoolingDelay() {
        return this.useHeat ? this.coolingDelay : 0.0f;
    }

    public float getOverHeatTime() {
        return this.useHeat ? this.overHeatTime : 0.0f;
    }
}
