package com.atlanticpho.destiny2mod.armor;

/** Short powered ascent followed by a limited coast; not an instantaneous double jump. */
public final class RocketLiftRules {
    public static final int THRUST=16,COAST=18,POWERED_TICKS=THRUST+COAST,ANIMATION_TICKS=60;
    public static double velocity(int elapsed,double current) {
        if(elapsed<0||elapsed>=POWERED_TICKS)return current;
        // Deterministic velocity targets: ServerPlayer does not integrate gravity in
        // the same way as LocalPlayer, so accumulating the previous velocity diverges.
        if(elapsed<THRUST)return .28+.04*Math.min(1,elapsed/3.0);
        return Math.max(-.10,.24-.02*(elapsed-THRUST));
    }
    private RocketLiftRules(){}
}
