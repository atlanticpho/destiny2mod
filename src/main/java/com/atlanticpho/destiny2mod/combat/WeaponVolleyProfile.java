package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;

/** One magazine round produces a timed volley; damage is the whole-volley budget. */
public final class WeaponVolleyProfile {
    public int schema=1;
    @SerializedName("projectile_count") public int projectileCount;
    @SerializedName("interval_ms") public double intervalMillis;
    // MC angular spacing. The frame supplies the horizontal pattern, not this angle.
    @SerializedName("horizontal_step_degrees") public float horizontalStep;
    public float yaw(int index){return horizontalStep*(index-(projectileCount-1)*.5f);}
}
