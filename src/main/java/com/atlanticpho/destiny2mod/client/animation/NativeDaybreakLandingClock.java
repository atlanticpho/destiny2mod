package com.atlanticpho.destiny2mod.client.animation;

/** Presentation admission from actual MC ground edges. The native hard-land
 * action has no recovered D2 dispatch threshold; the host's safe fall distance
 * is an explicit MC adapter. No action channel, super or input is created. */
final class NativeDaybreakLandingClock {
    private long parent,observed=Long.MIN_VALUE,landed=Long.MIN_VALUE;
    private boolean initialized,grounded;
    private float fallingDistance;

    void observe(long tick,long actualParent,boolean onGround,float fallDistance,float safeDistance){
        if(actualParent<=0){clear();return;}
        if(parent!=actualParent){clear();parent=actualParent;}
        if(observed==tick)return;
        observed=tick;
        if(!Float.isFinite(fallDistance)||!Float.isFinite(safeDistance)||safeDistance<0){clear();return;}
        if(initialized&&!grounded&&onGround&&Math.max(fallingDistance,fallDistance)>safeDistance)landed=tick;
        if(!onGround){
            fallingDistance=fallDistance;
            // Taking off again ends the previous landing response immediately.
            landed=Long.MIN_VALUE;
        }else fallingDistance=0;
        grounded=onGround;initialized=true;
    }
    float time(long actualParent,double now,float originalEnd){
        if(parent!=actualParent||!grounded||landed==Long.MIN_VALUE||!Double.isFinite(now))return Float.NaN;
        double age=now-landed;
        return age>=0&&age<originalEnd?(float)age:Float.NaN;
    }
    long parent(){return parent;}
    long landed(){return landed;}
    void clear(){parent=0;observed=landed=Long.MIN_VALUE;initialized=grounded=false;fallingDistance=0;}
}
