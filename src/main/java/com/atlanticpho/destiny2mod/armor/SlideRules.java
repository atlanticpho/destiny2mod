package com.atlanticpho.destiny2mod.armor;

/** Shared fixed-tick tuning; no client-supplied speed or duration. */
public final class SlideRules {
    public static final int DURATION=28,COOLDOWN=28;
    public static final double MIN_ENTRY_SPEED=.06;
    public static double speed(int elapsed){
        double progress=Math.clamp(elapsed/(double)(DURATION-1),0,1);
        return .68*(1-progress*progress);
    }
    public static boolean mayStart(long now,long lastStart,long lastSprint,double speed,boolean eligible,boolean active) {
        return eligible&&!active&&now-lastStart>=COOLDOWN&&now-lastSprint<=3&&now>=lastSprint
            &&Double.isFinite(speed)&&speed>=MIN_ENTRY_SPEED;
    }
    private SlideRules(){}
}
