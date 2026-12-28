package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.item.ItemStack;

/** Owned bow timing plus explicitly labelled MC projectile geometry adapters. */
public final class SourceBowProfile {
    public int schema;
    @SerializedName("draw_time_ms") public int drawTimeMillis;
    @SerializedName("nock_time_seconds") public float nockTimeSeconds;
    @SerializedName("mc_fan_degrees") public float fanDegrees=2.5f;
    @SerializedName("mc_tracking_cone_degrees") public float trackingConeDegrees=12;
    @SerializedName("mc_tracking_range") public float trackingRange=50;
    @SerializedName("mc_tracking_turn_degrees_per_tick") public float turnDegrees=8;
    public static SourceBowProfile of(ItemStack stack) {
        return com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).map(d->d.getSourceBow()).orElse(null);
    }
}
