package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeBurningMaulRegionSource;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.util.Set;

/** Public server-safe bridge to the existing pure source interpreter. No MC client classes.
 * Only selected Work29 start performs combat. Other source Works retain clocks but their
 * business callbacks are unported; this never creates their actors/audio/particles. */
public final class NativeBurningMaulCombatTimeline {
    @FunctionalInterface public interface Host {void pulse(NativeBurningMaulRegionSource.Region region,double actualSourceAge);}
    private final NativeThermiteSourceTimeline timeline;
    private final int sequence;
    private long elapsed;
    private boolean started;
    public NativeBurningMaulCombatTimeline(int actualAction,int actualSeed,Host host){
        if(host==null)throw new IllegalArgumentException("Actual server combat host required");
        sequence=NativeBurningMaulRegionSource.sequence(actualAction);
        timeline=new NativeThermiteSourceTimeline(NativeBurningMaulRegionSource.timeline(sequence),actualSeed,new NativeThermiteSourceTimeline.Host(){
            @Override public float scalar(int key){throw new NativeBurningMaulRegionSource.RequiredUnavailable("Maul scalar "+Integer.toUnsignedString(key,16));}
            @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
            @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,float elapsedInWork){
                if(work.kind()==29){
                    host.pulse(NativeBurningMaulRegionSource.region(sequence,work.index()),age());
                    // MC query completion is synchronous. Original4CA completes this SAME clock.
                    // No completion is published if the host throws; no source flag/duration changes.
                    state.remainingTicks=0;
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
