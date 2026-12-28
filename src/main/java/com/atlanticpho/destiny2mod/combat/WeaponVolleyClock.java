package com.atlanticpho.destiny2mod.combat;

import java.util.function.LongSupplier;

/** Absolute deadlines retain fractional-millisecond cadence across server ticks. */
public final class WeaponVolleyClock {
    private final LongSupplier clock;
    private final long started;
    private final double intervalNanos;
    private final int count;
    private int emitted;
    public WeaponVolleyClock(int count, double intervalMillis) {
        this(count, intervalMillis, System::nanoTime);
    }
    public WeaponVolleyClock(int count, double intervalMillis, LongSupplier clock) {
        validate(count,intervalMillis);
        this.count=count; this.intervalNanos=intervalMillis*1_000_000; this.clock=clock;
        this.started=clock.getAsLong();
    }
    public static void validate(int count,double intervalMillis) {
        if (count < 2 || count > 128 || !Double.isFinite(intervalMillis) || intervalMillis < 1
                || intervalMillis * (count - 1) > 60000)
            throw new IllegalArgumentException("Invalid timed volley");
    }
    /** Returns only newly due projectiles; the first is due at acceptance. */
    public int drain() {
        long elapsed=Math.max(0,clock.getAsLong()-started);
        int due=0;
        while(emitted<count && elapsed>=Math.round(emitted*intervalNanos)) { emitted++; due++; }
        return due;
    }
    public boolean complete() { return emitted==count; }
}
