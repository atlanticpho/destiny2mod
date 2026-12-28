package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;

/** Source barrel count/cadence overrides. One accepted trigger consumes one round. */
public final class SourceRocketVolley {
    public int schema;
    @SerializedName("projectile_count") public int projectileCount;
    @SerializedName("interval_ms") public double intervalMillis;


    public WeaponVolleyProfile timing() {
        var result = new WeaponVolleyProfile();
        result.projectileCount = projectileCount;
        result.intervalMillis = intervalMillis;
        return result;
    }
}
