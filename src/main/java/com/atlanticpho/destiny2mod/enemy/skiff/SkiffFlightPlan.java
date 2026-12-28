package com.atlanticpho.destiny2mod.enemy.skiff;

/** Deterministic flight schedule, in server ticks. No forced chunks or client-owned events. */
public final class SkiffFlightPlan {
    public static final int APPROACH_TICKS = 100;
    // MC detach boundary: 80A8AF66 seat parameter drops at F56 (30 Hz).
    public static final int HOLD_TICKS = (56*20+29)/30;
    public static final int DOORS_OPEN = APPROACH_TICKS-28;
    public static final int LAST_EXIT = APPROACH_TICKS+64+9; // F96 and four staggered pairs
    public static final int DEPART_TICKS = 120;
    public static final int RELEASE_TICK = APPROACH_TICKS + HOLD_TICKS;
    public static final int END_TICK = RELEASE_TICK + DEPART_TICKS;
    public enum Phase { APPROACH, HOLD, DEPART, FINISHED }
    public static Phase phase(int ticks) {
        if (ticks < APPROACH_TICKS) return Phase.APPROACH;
        if (ticks < RELEASE_TICK) return Phase.HOLD;
        if (ticks < END_TICK) return Phase.DEPART;
        return Phase.FINISHED;
    }
    public static double approachProgress(int tick) { return smooth((double)tick / APPROACH_TICKS); }
    public static double departProgress(int tick) { return smooth((double)(tick-RELEASE_TICK) / DEPART_TICKS); }
    private static double smooth(double t) { t = Math.max(0, Math.min(1, t)); return t*t*(3-2*t); }
    private SkiffFlightPlan() {}
}
