package com.atlanticpho.destiny2mod.combat;

/** 245298 80C37C45 supplies the three-second period and zero initial count.
 * Beam buildup, grace, radius and converted damage remain MC tuning.
 * The observed first interval from beam start includes the buildup. */
public final class SourceDivinityProfile {
    private SourceDivinityProfile(){}
    public static final int PVE_HITS=10,PVP_HITS=5,BUILD_GAP_TICKS=3,
        LINGER_TICKS=25;
    // 80C37C46 channels 6 and 7 latch the initial time and compute
    // floor(time - start) / period - completed. 80C37C3E group 2 reads
    // the X lane in [.9999, FLT_MAX). Subtract ticks before float conversion.
    static boolean overloadDue(long ageTicks,int completed){
        if(ageTicks<0)return false;
        float value=(ageTicks/20L)/3f-completed;
        return value>=.9999f&&value<Float.MAX_VALUE;
    }
    public static final float WEAKEN=1.15f,DIVINITY_WEAKEN=1.30f,
        PENANCE_PVE=1060,PENANCE_PVP=520,CAGE_RADIUS=.7f;
}
