package com.atlanticpho.destiny2mod.client.render;

/** Explicit MC adapter: one game tick is 1/20 second in the source 673200-Hz clock.
 * Integer conversion keeps long-running worlds from losing tick precision through float time. */
final class NativeSolarMcClock {
    static final long SOURCE_TICKS_PER_MC_TICK=33_660L;
    static long sourceTicks(long mcTicks) {
        if(mcTicks<0)throw new IllegalArgumentException("Negative MC game time");
        return Math.multiplyExact(mcTicks,SOURCE_TICKS_PER_MC_TICK);
    }
    static float seconds(long mcTicks) { return (float)((double)mcTicks/20.0); }
    private NativeSolarMcClock() {}
}
