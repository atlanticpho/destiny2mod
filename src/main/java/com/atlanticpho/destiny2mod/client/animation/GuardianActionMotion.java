package com.atlanticpho.destiny2mod.client.animation;

/** Shared action instance, retained briefly during cancellation so armor and skin fade together. */
public final class GuardianActionMotion {
    private final GuardianActionDefinitions.Definition definition;
    private final GuardianMotionClips.Clip clip;
    private final long start;
    private final int duration;
    private final float sourceStartTicks;
    private long stoppedAt = Long.MAX_VALUE;
    private boolean immediate;
    private final java.util.function.DoubleUnaryOperator elapsedProvider;
    private double stoppedElapsedTicks=Double.NaN;

    public GuardianActionMotion(GuardianActionDefinitions.Definition definition, GuardianMotionClips.Clip clip,
                                long start, int duration) {
        this(definition,clip,start,duration,null);
    }
    /** Optional explicit MC cast clock. Original server start/duration and
     * asset selection remain unchanged; ordinary actions retain world time. */
    public GuardianActionMotion(GuardianActionDefinitions.Definition definition,GuardianMotionClips.Clip clip,
                                long start,int duration,java.util.function.DoubleUnaryOperator elapsedProvider) {
        this(definition,clip,start,duration,elapsedProvider,0);
    }
    private GuardianActionMotion(GuardianActionDefinitions.Definition definition,GuardianMotionClips.Clip clip,
                                long start,int duration,java.util.function.DoubleUnaryOperator elapsedProvider,float sourceStartTicks) {
        this.elapsedProvider=elapsedProvider;
        this.sourceStartTicks=sourceStartTicks;
        this.definition = definition;
        this.clip = clip;
        this.start = start;
        this.duration = duration;
    }

    public GuardianActionDefinitions.Definition definition() { return definition; }
    public GuardianMotionClips.Clip clip() { return clip; }
    /** The source request starts inside the existing authority episode. Its
     * local playback starts here; input/lifetime/cancellation keep that episode's clock. */
    public GuardianActionMotion withSource(GuardianActionDefinitions.Definition source,GuardianMotionClips.Clip sourceClip,float sourceStartTicks){
        return new GuardianActionMotion(source,sourceClip,start,duration,elapsedProvider,sourceStartTicks);
    }
    public long start() { return start; }
    public int duration() { return duration; }

    public float elapsedTicks(long now,float partial){return elapsedProvider==null?(float)((double)now-start)+partial:(float)elapsedProvider.applyAsDouble(partial);}
    public GuardianActionPlayback.Sample sample(long now, float partial, boolean superActive) {
        if(!Float.isFinite(partial))return new GuardianActionPlayback.Sample(0,0,false);
        var sample = GuardianActionPlayback.sample(definition.mode(), clip, elapsedTicks(now,partial)-sourceStartTicks,
                duration-sourceStartTicks, superActive);
        if (stoppedAt == Long.MAX_VALUE) return sample;
        float fadeTime = elapsedProvider==null?Math.max(0,(float)((double)now-stoppedAt)+partial):(float)Math.max(0,elapsedTicks(now,partial)-stoppedElapsedTicks);
        if (immediate || fadeTime >= 3) return new GuardianActionPlayback.Sample(sample.time(), 0, false);
        // Equivalent to PlayerAnimator's three-tick INOUTSINE fade, shared with rigid joints.
        float fade = .5f + .5f * (float)Math.cos(Math.PI * fadeTime / 3);
        return new GuardianActionPlayback.Sample(sample.time(), sample.weight() * fade, sample.active());
    }

    public void stop(long now, boolean immediately) {
        if (stoppedAt == Long.MAX_VALUE){stoppedAt=now;if(elapsedProvider!=null)stoppedElapsedTicks=elapsedProvider.applyAsDouble(0);}
        immediate |= immediately;
    }
}
