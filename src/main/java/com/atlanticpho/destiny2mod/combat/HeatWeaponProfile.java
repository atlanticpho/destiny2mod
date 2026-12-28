package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;

/** Explicit heat gameplay contract. API stat ratings are not native seconds or percentages. */
public final class HeatWeaponProfile {
    public int schema;
    public String archetype;
    @SerializedName("parameter_source") public String parameterSource;
    @SerializedName("heat_per_shot") public float heatPerShot;
    @SerializedName("passive_per_tick") public float passivePerTick;
    @SerializedName("vent_per_tick") public float ventPerTick;
    @SerializedName("cooling_delay_ticks") public int coolingDelayTicks;
    @SerializedName("perfect_vent_threshold") public float perfectVentThreshold;
    @SerializedName("perfect_vent_multiplier") public float perfectVentMultiplier;
    @SerializedName("limiter_threshold") public float limiterThreshold;
    @SerializedName("limiter_ticks") public int limiterTicks;
    @SerializedName("limiter_heat_multiplier") public float limiterHeatMultiplier;
    @SerializedName("use_source_heat_curves") public boolean useSourceHeatCurves;
    @SerializedName("use_source_vent_curve") public boolean useSourceVentCurve;
    @SerializedName("vent_enter_ticks") public int ventEnterTicks;
    @SerializedName("vent_exit_ticks") public int ventExitTicks;
    @SerializedName("overheat_release_threshold") public float overheatReleaseThreshold;
    /** Resolve per-stack native investment curves without mutating shared gun data.
     * Vent windows/timing retain the explicit MC adapter contract above. */
    public HeatWeaponProfile withSourceRates(double heatPerShot,double coolingPerSecond){
        if(!Double.isFinite(heatPerShot)||!Double.isFinite(coolingPerSecond)
            ||heatPerShot<=0||heatPerShot>1||coolingPerSecond<=0||coolingPerSecond>20
            ||!range((float)heatPerShot,.0001f,1)||!range((float)(coolingPerSecond/20d),.00001f,1))
            throw new IllegalArgumentException("Invalid native heat curve result");
        var p=copy();
        p.heatPerShot=(float)heatPerShot;p.passivePerTick=(float)(coolingPerSecond/20d);
        return p;
    }
    private HeatWeaponProfile copy(){
        var p=new HeatWeaponProfile();p.schema=schema;p.archetype=archetype;p.parameterSource=parameterSource;
        p.heatPerShot=heatPerShot;p.passivePerTick=passivePerTick;p.ventPerTick=ventPerTick;p.coolingDelayTicks=coolingDelayTicks;
        p.perfectVentThreshold=perfectVentThreshold;p.perfectVentMultiplier=perfectVentMultiplier;
        p.limiterThreshold=limiterThreshold;p.limiterTicks=limiterTicks;p.limiterHeatMultiplier=limiterHeatMultiplier;
        p.useSourceHeatCurves=useSourceHeatCurves;p.useSourceVentCurve=useSourceVentCurve;
        p.ventEnterTicks=ventEnterTicks;p.ventExitTicks=ventExitTicks;p.overheatReleaseThreshold=overheatReleaseThreshold;
        return p;
    }
    /** Zero-target active vent only. Source entry/exit scheduling is a separate
     * contract; this does not relabel the complete MC state machine as native. */
    public HeatWeaponProfile withSourceVentSeconds(double seconds){
        validateVentSeconds(seconds);
        var p=copy();p.ventPerTick=(float)(1d/(seconds*20d));return p;
    }
    /** Resolve all changing curve outputs into one private profile. */
    public HeatWeaponProfile withSourceRatesAndVent(double heatPerShot,double coolingPerSecond,double seconds){
        validateVentSeconds(seconds);
        var p=withSourceRates(heatPerShot,coolingPerSecond);p.ventPerTick=(float)(1d/(seconds*20d));return p;
    }
    private static void validateVentSeconds(double seconds){
        if(!Double.isFinite(seconds)||seconds<.05||seconds>30)
            throw new IllegalArgumentException("Invalid native active vent duration");
    }
    public boolean dynamic(){return "dynamic".equals(archetype);}
    private static boolean range(float x,float a,float b){return Float.isFinite(x)&&x>=a&&x<=b;}
}
