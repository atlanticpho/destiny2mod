package com.atlanticpho.destiny2mod.combat;

/** Exact source contact deadlines, sampled by MC's server clock. A late tick
 * drains each contact once; it never restarts a swing or repeats a hit window. */
public final class SourceSwordTimeline {
    private final double started, duration;
    private final java.util.List<? extends SourceSwordProfile.Sample> events;
    private final double scale;
    private int consumed;

    // Event data stays in the definition. Only the cursor and clock are per swing.
    SourceSwordTimeline(double started, double duration, java.util.List<? extends SourceSwordProfile.Sample> events, double scale) {
        this.started = started;
        this.duration = duration * scale;
        this.events = events;
        this.scale = scale;
    }

    public SourceSwordTimeline(double startedSeconds, double durationSeconds, double[] contactSeconds) {
        if (!Double.isFinite(startedSeconds) || !Double.isFinite(durationSeconds) || durationSeconds <= 0)
            throw new IllegalArgumentException("Invalid sword clock");
        started = startedSeconds; duration = durationSeconds; scale=1;
        var samples = new java.util.ArrayList<SourceSwordProfile.Sample>(contactSeconds.length);
        events = samples;
        double previous = -1;
        for (double time : contactSeconds) {
            if (!Double.isFinite(time) || time < 0 || time < previous || time > duration)
                throw new IllegalArgumentException("Invalid sword contact deadline");
            var sample = new SourceSwordProfile.Sample();
            sample.timeSeconds = time;
            samples.add(sample);
            previous = time;
        }
    }

    /** Indices [previous consumed, returned consumed) are newly due. */
    public int drain(double nowSeconds) {
        if (!Double.isFinite(nowSeconds)) throw new IllegalArgumentException("Invalid sword clock sample");
        if (nowSeconds < started) return consumed;
        double elapsed = Math.max(0, nowSeconds - started);
        while (consumed < events.size() && elapsed + 1e-9 >= events.get(consumed).timeSeconds*scale) consumed++;
        return consumed;
    }
    public int consumed() { return consumed; }
    public boolean finished(double nowSeconds) { return nowSeconds + 1e-9 >= started + duration; }
}
