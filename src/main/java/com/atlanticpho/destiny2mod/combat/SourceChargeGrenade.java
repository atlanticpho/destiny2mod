package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import net.minecraft.world.item.ItemStack;

/** API-proven two-mode behavior, with explicitly labelled Minecraft adaptation numbers.
 * These parameters are not decoded native charge timing, crystal geometry or damage. */
public final class SourceChargeGrenade {
    public int schema=1;
    @SerializedName("parameter_source") public String parameterSource;
    @SerializedName("crystal_count") public int crystalCount;
    @SerializedName("crystal_spacing") public double crystalSpacing;
    @SerializedName("crystal_lifetime_ticks") public int crystalLifetimeTicks;
    @SerializedName("crystal_health") public float crystalHealth;
    @SerializedName("freeze_ticks") public int freezeTicks;
    @SerializedName("freeze_radius") public double freezeRadius;
    @SerializedName("shatter_radius") public double shatterRadius;
    @SerializedName("shatter_damage") public float shatterDamage;
    @SerializedName("uncharged_crystal_multiplier") public float unchargedCrystalMultiplier;
    @SerializedName("rapid_shatter_count") public int rapidShatterCount;
    @SerializedName("rapid_shatter_window_ticks") public int rapidShatterWindowTicks;
    @SerializedName("refill_rounds") public int refillRounds;
    public static SourceChargeGrenade of(ItemStack stack) {
        return GunDataAccess.gunData(stack).map(d->d.getSourceChargeGrenade()).orElse(null);
    }
    public static boolean charged(double serverFraction){return Double.isFinite(serverFraction)&&serverFraction>=1;}
}
