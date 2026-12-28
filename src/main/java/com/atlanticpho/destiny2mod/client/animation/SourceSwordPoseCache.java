package com.atlanticpho.destiny2mod.client.animation;

/** Lazy tick clock for sword render samples. Reading a partial tick never
 * commits phase; PlayerAnimator's activity queries may request zero between
 * two render queries. This is an MC scheduler, not a recovered native clock. */
public final class SourceSwordPoseCache<T> {
    private boolean initialized;
    private long tick;
    private double phase, cyclesPerTick;
    private T zero, rendered;
    private float renderedPartial;

    /** Returns true once for a new tick (including initial/world-clock reset). */
    public boolean begin(long gameTick) {
        if (initialized && tick == gameTick) return false;
        if (initialized && gameTick > tick)
            phase = wrap(phase + cyclesPerTick * Math.min(2, gameTick - tick));
        else phase = 0;
        tick = gameTick;
        initialized = true;
        invalidate();
        return true;
    }

    public void rate(double value) {
        cyclesPerTick = Double.isFinite(value) && value > 0 ? value : 0;
    }

    public double phase(float partial) {
        return wrap(phase + cyclesPerTick * partial(partial));
    }

    /** Keep the activity probe and latest render sample independently. */
    public T get(float partial) {
        partial = partial(partial);
        return partial == 0 ? zero : rendered != null && renderedPartial == partial ? rendered : null;
    }

    public void put(float partial, T sample) {
        partial = partial(partial);
        if (partial == 0) zero = sample;
        else { renderedPartial = partial; rendered = sample; }
    }

    public void invalidate() { zero = null; rendered = null; }

    public static float partial(float value) {
        return Float.isFinite(value) ? Math.clamp(value, 0, 1) : 0;
    }

    private static double wrap(double value) { return value - Math.floor(value); }
}
