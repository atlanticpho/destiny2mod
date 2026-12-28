package com.atlanticpho.destiny2mod.client.animation;

/** MC presentation timeline for the source slot13 AAE2 -> AAD8 pair.
 * The two source durations and the independent AAE3 period are retained.
 * Allocating a new overlay at the stage boundary is an explicit MC policy;
 * it does not claim the original actor/scheduler or cross-stage inheritance. */
public final class NativeChaosReachTimeline {
    public record Sample(boolean sustain,float primarySeconds,float overlaySeconds,
                         double stageSeconds) {}
    private final float entryDuration,sustainDuration,overlayDuration;

    public NativeChaosReachTimeline(float entryDuration,float sustainDuration,float overlayDuration){
        if(!Float.isFinite(entryDuration)||entryDuration<=0
                ||!Float.isFinite(sustainDuration)||sustainDuration<=0
                ||!Float.isFinite(overlayDuration)||overlayDuration<=0)
            throw new IllegalArgumentException("Finite source stage durations required");
        this.entryDuration=entryDuration;this.sustainDuration=sustainDuration;this.overlayDuration=overlayDuration;
    }

    public Sample sample(double elapsedSeconds){
        if(!Double.isFinite(elapsedSeconds)||elapsedSeconds<0)
            throw new IllegalArgumentException("Actual elapsed presentation time required");
        boolean sustain=elapsedSeconds>=entryDuration;
        double stage=sustain?elapsedSeconds-entryDuration:elapsedSeconds;
        return new Sample(sustain,(float)(sustain?stage%sustainDuration:stage),
            (float)(stage%overlayDuration),stage);
    }
}
