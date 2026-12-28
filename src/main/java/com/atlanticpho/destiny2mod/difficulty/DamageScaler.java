package com.atlanticpho.destiny2mod.difficulty;

/** Approved asymptotic power curves. Full activity-adjusted difference enters the curve. */
public final class DamageScaler {
    public static final float MAX_OVERPOWER_OUTPUT = 2.5f;
    public static final float MIN_OVERPOWER_INCOMING = .5f;
    public static final float MIN_UNDERPOWER_OUTPUT = .1f;
    public static final float MAX_UNDERPOWER_INCOMING = 3f;

    private DamageScaler() {}

    /** diff = effective character power minus enemy power. */
    public static float dealMultiplier(int diff) {
        return diff < 0 ? underpoweredDeal(-(double) diff, DifficultyConfig.underpowerHalfDistance())
            : overpoweredDeal(diff, DifficultyConfig.overpowerHalfDistance());
    }

    public static float takeMultiplier(int diff) {
        return diff < 0 ? underpoweredTake(-(double) diff, DifficultyConfig.underpowerHalfDistance())
            : overpoweredTake(diff, DifficultyConfig.overpowerHalfDistance());
    }

    public static float overpoweredDeal(int surplus, double halfDistance) {
        return (float) (1 + (MAX_OVERPOWER_OUTPUT - 1) * progress(surplus, halfDistance));
    }

    public static float overpoweredTake(int surplus, double halfDistance) {
        return (float) (1 - (1 - MIN_OVERPOWER_INCOMING) * progress(surplus, halfDistance));
    }

    public static float underpoweredDeal(double deficit, double halfDistance) {
        return (float) (1 - (1.0 - MIN_UNDERPOWER_OUTPUT) * progress(deficit, halfDistance));
    }

    public static float underpoweredTake(double deficit, double halfDistance) {
        return (float) (1 + (MAX_UNDERPOWER_INCOMING - 1) * progress(deficit, halfDistance));
    }

    private static double progress(double distance, double halfDistance) {
        if (!Double.isFinite(halfDistance) || halfDistance <= 0) throw new IllegalArgumentException("Invalid curve rate");
        if (!Double.isFinite(distance)) throw new IllegalArgumentException("Invalid power difference");
        return -Math.expm1(-Math.log(2) * Math.max(0, distance) / halfDistance);
    }

    /** -1 means no activity cap; 0 explicitly caps power at the enemy's power. */
    public static int effectiveLight(int actual, int enemy, int activityDeficit) {
        return activityDeficit < 0 ? Math.max(0, actual) : Math.min(Math.max(0, actual), enemy - activityDeficit);
    }
}
