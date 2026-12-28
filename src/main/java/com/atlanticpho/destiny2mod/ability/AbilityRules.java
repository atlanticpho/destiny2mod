package com.atlanticpho.destiny2mod.ability;

/** Prototype balance, independent of client state. All times are server ticks. */
public final class AbilityRules {
    public static final int CAST=30, DEPLOY_TICK=14, UNFOLD_TICKS=5, COOLDOWN=600, LIFETIME=200;
    public static final float HEALTH=200;
    public static boolean canCast(boolean eligible,int cooldown,int casting) {
        return eligible&&cooldown==0&&casting==0;
    }
    public static float charge(int remaining){return Math.clamp(1f-remaining/(float)COOLDOWN,0,1);}
    private AbilityRules(){}
}
