package com.atlanticpho.destiny2mod.resource.pojo.data.attachment;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.resource.pojo.data.attachment.Modifier 逐字一致。 */
public class Modifier {
    @SerializedName("addend")
    private double addend = 0.0;
    @SerializedName("percent")
    private double percent = 0.0;
    @SerializedName("multiplier")
    private double multiplier = 1.0;
    @Nullable
    @SerializedName("function")
    private String function = null;

    public double getAddend() {
        return this.addend;
    }

    public double getPercent() {
        return this.percent;
    }

    public double getMultiplier() {
        return this.multiplier;
    }

    @Nullable
    public String getFunction() {
        return this.function;
    }

    @Deprecated
    public void setAddend(double addend) {
        this.addend = addend;
    }

    @Deprecated
    public void setPercent(double percent) {
        this.percent = percent;
    }
}
