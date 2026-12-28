package com.atlanticpho.destiny2mod.client.animation;

/** Camera-space fallback: steady low ready position, never a running oscillation. */
public final class GunSlidePose {
    private static Object owner;
    private static double lastTime;
    private static float smoothed;
    public static float smooth(Object player,double time,float target) {
        if(owner!=player||time<lastTime){owner=player;lastTime=time;smoothed=0;}
        double dt=Math.min(5,Math.max(0,time-lastTime));lastTime=time;
        smoothed+=(target-smoothed)*(float)(1-Math.exp(-dt/1.5));return smoothed;
    }
    public static float weight(float elapsed,float duration,float aiming) {
        float t=Math.clamp(Math.min(elapsed/3,(duration-elapsed)/3),0,1);
        return t*t*(3-2*t)*(1-Math.clamp(aiming,0,1));
    }
    private GunSlidePose(){}
    public static void releaseWorld(Object world){if(owner instanceof net.minecraft.world.entity.Entity actor&&actor.level()==world){owner=null;lastTime=0;smoothed=0;}}
}
