package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.google.gson.annotations.SerializedName;
import org.jetbrains.annotations.NotNull;

/** 与 TACZ com.tacz.guns.resource.pojo.data.gun.GunRecoilKeyFrame 逐字一致。 */
public class GunRecoilKeyFrame implements Comparable<GunRecoilKeyFrame> {
    @SerializedName("time")
    private float time;
    @SerializedName("value")
    private float[] value = new float[]{0.0f, 0.0f};

    public float getTime() {
        return this.time;
    }

    public void setTime(float time) {
        this.time = time;
    }

    public float[] getValue() {
        return this.value;
    }

    public void setValue(float[] value) {
        this.value = value;
    }

    @Override
    public int compareTo(@NotNull GunRecoilKeyFrame o) {
        return Double.compare(this.time, o.time);
    }
}
