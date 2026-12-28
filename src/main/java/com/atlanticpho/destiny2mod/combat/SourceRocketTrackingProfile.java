package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import net.minecraft.world.item.ItemStack;

/** The source proves multitarget tracking; lock/guidance numbers are explicit MC policy. */
public final class SourceRocketTrackingProfile {
    public int schema;
    @SerializedName("parameter_source") public String parameterSource;
    @SerializedName("range_blocks") public double range;
    @SerializedName("cone_degrees") public double coneDegrees;
    @SerializedName("lock_ticks") public int lockTicks;
    @SerializedName("retain_ticks") public int retainTicks;
    @SerializedName("turn_degrees_per_tick") public double turnDegreesPerTick;
    @SerializedName("maximum_targets") public int maximumTargets;
    @SerializedName("requires_ads") public boolean requiresAds;
    @SerializedName("adaptive_kill_threshold") public int adaptiveKillThreshold;
    @SerializedName("adaptive_damage_multiplier") public float adaptiveDamageMultiplier = 1;
    @SerializedName("targeting_encoding") public TargetingEncoding targetingEncoding;
    @SerializedName("target_hud") public String targetHud;
    public static final class TargetingEncoding {
        public float inactive,acquiring,acquired;
    }
    public static SourceRocketTrackingProfile of(ItemStack stack) {
        return GunDataAccess.gunData(stack).map(d->d.getSourceRocketTracking()).orElse(null);
    }
}
