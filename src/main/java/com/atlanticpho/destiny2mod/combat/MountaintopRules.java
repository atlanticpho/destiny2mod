package com.atlanticpho.destiny2mod.combat;

/** Minecraft balance policy; not claimed to be extracted Destiny damage constants. */
public final class MountaintopRules {
    private MountaintopRules() {}
    public static double falloff(double distance, double radius) {
        if(!Double.isFinite(distance)||!Double.isFinite(radius)||radius<=0)return 0;
        return Math.clamp(1-distance/radius,0,1);
    }
    public static float damage(float direct, float blast, boolean directHit, boolean self, boolean player,
                               double distance, double radius) {
        float splash=blast*(float)falloff(distance,radius);
        if(self)return splash*.1f;
        return (directHit?direct*(player?.6f:1):0)+splash;
    }
}
