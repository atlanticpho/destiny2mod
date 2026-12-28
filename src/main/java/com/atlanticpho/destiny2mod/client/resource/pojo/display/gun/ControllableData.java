package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.google.gson.annotations.SerializedName;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.gun.ControllableData 逐字一致。 */
public class ControllableData {
    @SerializedName("low_frequency")
    private float lowFrequency = 0.25f;
    @SerializedName("high_frequency")
    private float highFrequency = 0.5f;
    @SerializedName("time")
    private int timeInMs = 80;

    public float getLowFrequency() {
        return this.lowFrequency;
    }

    public float getHighFrequency() {
        return this.highFrequency;
    }

    public int getTimeInMs() {
        return this.timeInMs;
    }
}
