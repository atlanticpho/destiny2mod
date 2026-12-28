package com.atlanticpho.destiny2mod.client.animation.statemachine;

/**
 * Recovered barrel firing-channel gates with explicit Minecraft shot scheduling.
 *
 * The caller supplies evaluated native providers and confirmed successful shots.
 * This class does not fire projectiles, infer a fire mode from a weapon class,
 * use the animation duration as a cooldown, or invent an impulse duration.
 * beginUpdate / confirmedShot / value / endUpdate form one input-program update;
 * every parameter in that update must see the same event bits.
 *
 * Source evidence: SK2999 CBC8F0, CD064B..CD06D0, CB43E0, CB5E4D..CB5E83,
 * CCBA7B..CCBAA5 / CCBB0E..CCBB46 and CBF328..CBF359. The player input and
 * successful-shot scheduling remain Minecraft adapters. The latest Eyes source
 * 80CEA563 selector9 resolves to 006EB710; current 006EE6C0 independently verifies
 * the event/phase value formula, 006EE150 the dt subtraction and 006E5470 the
 * reciprocal authored cadence. This does not claim an initialized native game.
 */
public final class NativeAnimationFiringInput {
    @FunctionalInterface
    public interface SourceProviders { float value(int slot); }

    /** Only the known scope-paired slots are read; final rate stays explicit. */
    public static Providers providers(SourceProviders source, float scope, float evaluatedSourceRate) {
        finite(scope);
        int side = scope > .5f ? 1 : 0;
        return Providers.fromSlots(source.value(22 + side), source.value(24 + side), evaluatedSourceRate,
                source.value(4 + side), source.value(28 + side));
    }

    /** Values already evaluated from this weapon's owned barrel providers. */
    public record Providers(float minimumShots, float maximumShots, float ratePerSecond,
                            float recoverySeconds, float activeRecoverySeconds) {
        public Providers {
            finite(minimumShots); finite(maximumShots); finite(ratePerSecond);
            finite(recoverySeconds); finite(activeRecoverySeconds);
            if (recoverySeconds < 0 || activeRecoverySeconds < 0
                    || activeRecoverySeconds > recoverySeconds) {
                throw new IllegalArgumentException("Invalid source firing recovery interval");
            }
        }

        /** CB3BB0 derives active recovery from recovery * (1 - fraction). */
        public static Providers fromSlots(float minimum, float maximum, float rate,
                                          float recovery, float recoveryFraction) {
            finite(recoveryFraction);
            return new Providers(minimum, maximum, rate, recovery, recovery * (1 - recoveryFraction));
        }
    }

    public record Gate(boolean releaseAllowed, boolean stop) {}

    private int phase;
    private int successfulShots;
    private float remaining;
    private int events;
    private boolean held;
    private boolean consumedTrigger;
    private boolean updateOpen;

    public void reset() {
        phase = 0; successfulShots = 0; remaining = 0; events = 0;
        held = false; consumedTrigger = false; updateOpen = false;
    }

    /** Advance existing state before publishing this update's shot events. */
    public void beginUpdate(float elapsedSeconds, boolean triggerHeld, boolean forcedStop, Providers providers) {
        finite(elapsedSeconds);
        if (elapsedSeconds < 0 || updateOpen) {
            throw new IllegalStateException("Invalid or overlapping firing-input update");
        }
        updateOpen = true;
        events = 0;
        if (!held && triggerHeld) consumedTrigger = false;
        held = triggerHeld;

        if (phase == 1) {
            remaining = Math.max(remaining - elapsedSeconds, 0);
            Gate gate = gate(providers.minimumShots, providers.maximumShots, successfulShots, forcedStop);
            if (gate.stop || (gate.releaseAllowed && !effectiveTrigger())) exit(providers, forcedStop);
            return;
        }

        // The original loop carries unused update time into the next phase.
        // Here no projectile can be emitted by that loop: the caller owns it.
        float unused = elapsedSeconds;
        while (phase >= 2 && phase <= 4) {
            float consumed = Math.min(remaining, unused);
            remaining = Math.max(remaining - consumed, 0);
            unused -= consumed;
            if (remaining != 0) break;
            if (phase == 4) {
                phase = 0; successfulShots = 0;
                break;
            }
            phase = 4;
            remaining = providers.recoverySeconds - providers.activeRecoverySeconds;
            if (unused == 0 && remaining > 0) break;
        }
    }

    /**
     * Publish a real successful shot. Call once per native shot / volley bolt,
     * not once per simultaneous pellet and not merely on a trigger press.
     * sourceMode is the authored trigger mode selected for the current scope.
     */
    public void confirmedShot(int sourceMode, boolean forcedStop, Providers providers) {
        if (!updateOpen) throw new IllegalStateException("Shot outside firing-input update");
        if (sourceMode < 0 || sourceMode > 2) throw new IllegalArgumentException("Unknown native trigger mode");
        if (phase != 1) { phase = 1; successfulShots = 0; }
        if (successfulShots == Integer.MAX_VALUE) throw new IllegalStateException("Native shot counter overflow");
        ++successfulShots;
        events |= 1;
        if (sourceMode == 1) consumedTrigger = true;
        Gate gate = gate(providers.minimumShots, providers.maximumShots, successfulShots, forcedStop);
        if (gate.stop || (gate.releaseAllowed && !effectiveTrigger())) exit(providers, forcedStop);
        else remaining = interval(providers.ratePerSecond);
    }

    /** CBF328: shot event, or nonempty phase 1. Recovery phases do not count. */
    public float value() {
        return (events & 3) != 0 || (phase == 1 && (remaining != 0 || successfulShots != 0)) ? 1 : 0;
    }

    /** Clear successful-shot event bits only after every parameter consumed them. */
    public void endUpdate() {
        if (!updateOpen) throw new IllegalStateException("Firing-input update was not open");
        events = 0;
        updateOpen = false;
    }

    public int phase() { return phase; }
    public int successfulShots() { return successfulShots; }
    public float remainingSeconds() { return remaining; }
    public boolean effectiveTrigger() { return held && !consumedTrigger; }

    public static Gate gate(float minimum, float maximum, int count, boolean forcedStop) {
        finite(minimum); finite(maximum);
        int lo = (int) minimum, hi = (int) maximum;
        if (lo != 0 && count < lo) return new Gate(false, forcedStop);
        if (hi != 0 && count >= hi) return new Gate(false, true);
        return new Gate(true, forcedStop);
    }

    public static float interval(float sourceRate) {
        finite(sourceRate);
        return Math.abs(sourceRate) < .0001f ? 10000000f : 1f / sourceRate;
    }

    private void exit(Providers providers, boolean interrupted) {
        if (providers.activeRecoverySeconds > 0) {
            phase = interrupted ? 3 : 2;
            remaining = providers.activeRecoverySeconds;
        } else {
            phase = 4;
            remaining = providers.recoverySeconds;
        }
    }

    private static void finite(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Nonfinite native firing provider");
    }
}
