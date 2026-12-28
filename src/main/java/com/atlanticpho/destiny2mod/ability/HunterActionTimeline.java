package com.atlanticpho.destiny2mod.ability;

/** A one-shot release with bounded recovery. Cancellation can never emit a delayed projectile. */
public final class HunterActionTimeline {
    public record Step(boolean release,boolean ended,int remaining){}
    private final long start;
    private final int duration,release;
    private boolean released,ended;
    public HunterActionTimeline(long start,int duration,int release){
        if(duration<1||release<0||release>=duration)throw new IllegalArgumentException("Action timing");
        this.start=start;this.duration=duration;this.release=release;
    }
    public Step advance(long now){
        long age=now-start;
        if(ended||age<0||age>=duration){ended=true;return new Step(false,true,0);}
        boolean emit=!released&&age>=release;
        if(emit)released=true;
        return new Step(emit,false,duration-(int)age);
    }
    public void cancel(){ended=true;}
}
