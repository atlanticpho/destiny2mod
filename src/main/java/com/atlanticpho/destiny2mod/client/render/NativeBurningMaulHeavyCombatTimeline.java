package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeBurningMaulHeavyRegionSource;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.util.Set;

/** Public server-safe bridge to the existing pure source interpreter. No MC client classes.
 * Only selected Work29 start performs combat. Other source Works retain clocks but their
 * business callbacks are unported; this never creates their actors/audio/particles. */
public final class NativeBurningMaulHeavyCombatTimeline {
    public static final class Plan {
        private final NativeThermiteSourceTimeline.Plan compiled;
        public Plan(com.google.gson.JsonObject source){compiled=NativeThermiteSourceTimeline.maulPlan(source);}
    }
    public interface Host {void pulse(double actualSourceAge);void creation(int work,double actualSourceAge);}
    private final NativeThermiteSourceTimeline timeline;
    private final int sequence;
    private long elapsed;
    private boolean started;
    public NativeBurningMaulHeavyCombatTimeline(int actualAction,int actualSeed,Host host){
        if(host==null)throw new IllegalArgumentException("Actual server combat host required");
        if(actualAction!=185)throw new IllegalArgumentException("Only the actual185 F0 related child selects this timeline");
        sequence=NativeBurningMaulHeavyRegionSource.SEQUENCE;
        timeline=new NativeThermiteSourceTimeline(NativeBurningMaulHeavyRegionSource.timeline().compiled,actualSeed,new NativeThermiteSourceTimeline.Host(){
            @Override public float scalar(int key){return NativeBurningMaulHeavyRegionSource.scalar(key);}
            @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
            @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,float elapsedInWork){
                if(work.kind()==29){
                    if(work.index()!=1)throw new IllegalStateException("Unselected heavy Work29");
                    host.pulse(age());
                    // MC query completion is synchronous. Original4CA completes this SAME clock.
                    // No completion is published if the host throws; no source flag/duration changes.
                    state.remainingTicks=0;
                }else if(work.kind()==16){
                    if(work.index()!=2)throw new NativeBurningMaulHeavyRegionSource.RequiredUnavailable("Unselected heavy creation branch");
                    host.creation(work.index(),age());
                }
            }
            @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){}
            @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){}
            @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,float delta){}
            @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,boolean hidden){}
            @Override public void completed(){}
        });
    }
    public void start(){if(started)throw new IllegalStateException("Duplicate Maul source start");started=true;timeline.start(0);}
    /** Exactly1/60 source second =11220 native ticks. Called three times per server tick. */
    public void substep(){if(!started)throw new IllegalStateException("Maul timeline not started");elapsed+=11220;timeline.advance(11220);}
    public double age(){return elapsed/(double)NativeSolarGrenadePhaseClock.SOURCE_UNITS_TO_TICKS;}
    public boolean active(){return started&&timeline.active();}
    public void stop(){if(started)timeline.stopAll();}
}
