package com.atlanticpho.destiny2mod.ability;
public final class ArcExpansionRules {
    public static final int FLASH_FUSE=32,FLASH_BLIND=80,THUNDER_CHARGE=40,THUNDER_RELEASE=14;
    // 34 keys at 30 Hz include both t=0 and t=22 MC ticks.
    public static final int THUNDER_RELEASE_BODY=23;
    // 80C3D7E6 selected 20E3 + 0x100. B337D0 dispatches the attack and its F0 actor
    // on the first update at or past the source time.
    public static final float THUNDER_HIT_SECONDS=Float.intBitsToFloat(0x3E570A3D);
    public static final int THUNDER_HIT_TICK=(int)Math.ceil(THUNDER_HIT_SECONDS*20);
    public static float thunderCharge(long ticks){return Math.clamp(ticks,0L,THUNDER_CHARGE)/(float)THUNDER_CHARGE;}
    public static float thunderDamage(int ticks){return 10+22*thunderCharge(ticks);}
    public static double thunderRange(int ticks){return 3+4.0*thunderCharge(ticks);}
    public static boolean inCone(double distance,double dot,double range){return distance<=range&&(distance<.25||dot>=.70710678);}
    public static boolean slideChargeWindow(long now,long until){return until>=0&&now<until;}
    private ArcExpansionRules(){}
}
