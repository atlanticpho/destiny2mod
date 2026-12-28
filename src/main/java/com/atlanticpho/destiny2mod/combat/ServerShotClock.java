package com.atlanticpho.destiny2mod.combat;

import java.util.function.LongSupplier;

/** Monotonic server-only cooldown. Rejected requests and weapon swaps cannot reset it. */
public final class ServerShotClock {
    /** One server tick of bounded arrival jitter; accepting early advances the virtual deadline. */
    public static final long ARRIVAL_TOLERANCE_NANOS = 50_000_000L;
    private final LongSupplier clock;
    private long acceptedAt;
    private boolean hasShot;
    private long acceptedIntervalMillis;

    public ServerShotClock() { this(System::nanoTime); }
    public ServerShotClock(LongSupplier clock) { this.clock = clock; }

    public long remainingMillis(long intervalMillis) {
        return remainingAt(intervalMillis,clock.getAsLong());
    }

    public long remainingAt(long intervalMillis,long receivedAt) {
        if (!hasShot) return 0;
        long remaining = Math.max(0, acceptedAt - receivedAt
            + Math.max(Math.max(1, intervalMillis), acceptedIntervalMillis) * 1_000_000L - ARRIVAL_TOLERANCE_NANOS);
        return (remaining + 999_999L) / 1_000_000L;
    }

    public void accept(long intervalMillis) {
        acceptAt(intervalMillis,clock.getAsLong());
    }

    public void acceptAt(long intervalMillis,long now) {
        acceptedAt = hasShot ? Math.max(now, acceptedAt + Math.max(1, acceptedIntervalMillis) * 1_000_000L) : now;
        acceptedIntervalMillis = intervalMillis;
        hasShot = true;
    }
}
