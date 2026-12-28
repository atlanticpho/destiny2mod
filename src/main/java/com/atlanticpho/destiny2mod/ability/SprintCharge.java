package com.atlanticpho.destiny2mod.ability;

/** Server-position sampling; packet gaps retain progress but never charge while stationary. */
public final class SprintCharge {
    public static final int PACKET_GRACE=6;
    private double x,z;
    private boolean sampled;
    private int ticks,idle;
    public int sample(boolean allowed,boolean sprinting,double nextX,double nextZ) {
        double distance=sampled?Math.hypot(nextX-x,nextZ-z):0;
        boolean first=!sampled;
        x=nextX;z=nextZ;sampled=true;
        if(!allowed||!sprinting||!Double.isFinite(distance)||distance>Math.max(1.5,(idle+1)*.8)){ticks=0;idle=0;return 0;}
        if(first)return 0;
        if(distance>=.001){
            ticks=Math.min(ArcAbilityRules.SPRINT_TICKS,ticks+1);idle=0;
        }else if(++idle>PACKET_GRACE){ticks=0;idle=0;}
        return ticks;
    }
    public void reset(){ticks=0;idle=0;sampled=false;}
}
