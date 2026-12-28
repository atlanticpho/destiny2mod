package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import net.minecraft.world.item.ItemStack;

/** Optional MC trigger adapter. Does not infer native volley count or author charge poses. */
public final class WeaponChargeProfile {
    public int schema = 1;
    @SerializedName("duration_ms") public int durationMillis;
    public boolean repeat;
    @SerializedName("fire_on_release") public boolean fireOnRelease;
    @SerializedName("aim_only") public boolean aimOnly;
    public long duration(ItemStack stack) {
        // Only explicit time multipliers. Investment points require their native curve,
        // and must not be interpreted as milliseconds or percentages here.
        double scale = com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(stack,"charge_time");
        scale *= com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.chargeScale(stack);
        scale *= com.atlanticpho.destiny2mod.perk.MasterworkBonus.multiplier(stack,
            com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.CHARGE_TIME);
        return Math.clamp(Math.round((durationMillis + com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.chargeOffsetMillis(stack)) * scale), 1, 60000);
    }
    public static WeaponChargeProfile of(ItemStack stack) {
        var gun = IGun.getIGunOrNull(stack);
        return gun == null ? null : TimelessAPI.getCommonGunIndex(gun.getGunId(stack))
            .map(i -> i.getGunData().getChargeTrigger()).orElse(null);
    }
    public static WeaponChargeProfile active(ItemStack stack,net.minecraft.world.entity.LivingEntity owner) {
        var profile=of(stack);
        return profile!=null&&(!profile.aimOnly||owner!=null&&com.atlanticpho.destiny2mod.api.entity.IGunOperator
            .fromLivingEntity(owner).getSynAimingProgress()>.5f)?profile:null;
    }
    /** Per-tick aiming, perk expiry and stack counters are not another weapon.
     * Duration is checked separately, so charge-time changes still cancel. */
    public static boolean sameWeapon(ItemStack first,ItemStack second) {
        if(first==second)return true;
        if(!ItemStack.isSameItem(first,second))return false;
        if(first.isEmpty()||second.isEmpty())return first.isEmpty()&&second.isEmpty();
        var a=first.getComponents();var b=second.getComponents();
        var active=com.atlanticpho.destiny2mod.component.ModDataComponents.PERK_ACTIVE.get();
        var heat=com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_HEAT.get();
        for(var key:a.keySet()){
            if(key==active||java.util.Objects.equals(a.get(key),b.get(key)))continue;
            if(key!=heat||!HeatWeapons.isHeat(first)||!HeatWeapons.isHeat(second))return false;
        }
        for(var key:b.keySet()){
            if(key==active||a.has(key))continue;
            if(key!=heat||!HeatWeapons.isHeat(first)||!HeatWeapons.isHeat(second))return false;
        }
        return true;
    }
}
