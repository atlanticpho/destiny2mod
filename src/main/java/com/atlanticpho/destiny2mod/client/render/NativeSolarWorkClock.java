package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;

/**
 * Source work timing for the complete Solar Grenade port; not registered.
 * Current source: 10E7C10,10E7D40,10F0E20,774200 and10D2220.
 * Parent group selection, callback dispatch and finish/restart remain owners'
 * responsibilities. This clock cannot admit an incomplete effect for testing.
 */
final class NativeSolarWorkClock {
    static final long INDEFINITE = -1L;
    private static final float RANDOM_SCALE = Float.intBitsToFloat(0x37800080);

    /** Source160E8E0 supplies shared state. The caller must supply the cast's actual seed. */
    static final class SharedRandom {
        private int state;

        SharedRandom(int originalInitialState) {
            state = originalInitialState;
        }

        float range(float minimum, float maximum) {
            finite(minimum); finite(maximum);
            float sample = (float) originalNextUpper16() * RANDOM_SCALE;
            float span = maximum - minimum;
            return sample * span + minimum;
        }

        /**10EE680 consumes the same160E8E0 state without a floating range conversion. */
        int originalNextUpper16() {
            state = state * 0x19660d + 0x3c6ef35f;
            return state >>> 16;
        }

        int state() { return state; }
    }

    record SourceDefinition(int kind, int flags, float delayMinimum, float delayMaximum,
                            float durationMinimum, float durationMaximum) {
        SourceDefinition {
            finite(delayMinimum); finite(delayMaximum);
            finite(durationMinimum); finite(durationMaximum);
        }
    }

    record Start(float sourceDuration, long remainingTicks, int state,
                 float consumedSeconds, float particleEffectDuration) {}
    record Seek(long remainingTicks, int state, boolean pending) {}
    record Delay(float selectedSeconds, long remainingTicks, boolean pending,
                 float consumedSeconds) {}

    /** The callback at source kind table+0, or an explicitly closed null slot. */
    interface DurationOverride {
        float apply(float selectedSourceDuration);
    }

    static final class State {
        float selectedDelay;
        float selectedDuration;
        long remainingTicks;
        int clockState;

        State(float retainedSourceDuration) {
            finite(retainedSourceDuration);
            selectedDuration = retainedSourceDuration;
        }

        void started(Start start) {
            selectedDuration = start.sourceDuration();
            remainingTicks = start.remainingTicks();
            clockState = start.state();
        }

        void delayed(Delay delay) {
            selectedDelay = delay.selectedSeconds();
            remainingTicks = delay.remainingTicks();
            // 10EE070 only writes state2 on the pending branch.
            if (delay.pending()) clockState = 2;
        }
    }

    enum ClockAction { NONE, START_DELAYED, FINISH }

    interface TickCallback {
        /** Original kind table+30; it runs before the remaining clock is read. */
        void tick(float originalDeltaSeconds);
    }

    private NativeSolarWorkClock() {}

    /**
     * The source kind4 table has a null duration override. Particle work
     * declarations use it; other kinds require their registered callback first.
     * The retained duration input is needed by original flags18's no-write path.
     */
    static Start startParticle(SourceDefinition source, SharedRandom sharedRandom,
                               float alreadyElapsed, float retainedDuration) {
        if (source == null || source.kind() != 4 || sharedRandom == null) {
            throw new IllegalArgumentException("Original particle work definition is required");
        }
        return start(source, sharedRandom, alreadyElapsed, retainedDuration, value -> value);
    }

    /**
     * 10E7D40 for all admitted work kinds. The caller supplies the actual kind's
     * duration callback, including an explicit identity for a proven null slot.
     * Its start callback and visibility callback must run after this result is
     * installed in the source state and active list.
     */
    static Start start(SourceDefinition source, SharedRandom sharedRandom,
                       float alreadyElapsed, float retainedDuration,
                       DurationOverride originalOverride) {
        if (source == null || sharedRandom == null || originalOverride == null) {
            throw new IllegalArgumentException("Original work duration dispatch is required");
        }
        finite(alreadyElapsed); finite(retainedDuration);
        if ((source.flags() & 0x18) != 0) {
            return new Start(retainedDuration, INDEFINITE, 1, alreadyElapsed, 1.0f);
        }
        float duration = sharedRandom.range(source.durationMinimum(), source.durationMaximum());
        duration = originalOverride.apply(duration);
        finite(duration);
        long ticks;
        float consumed;
        if (duration > alreadyElapsed || alreadyElapsed == 0.0f) {
            ticks = NativeSolarGrenadePhaseClock.toSourceTicks(duration - alreadyElapsed);
            consumed = alreadyElapsed;
        } else {
            ticks = 0L;
            consumed = duration;
        }
        return new Start(duration, ticks, 1, consumed, ticksToSeconds(ticks));
    }

    /** Original10EEC40 decides whether10EE070 consumes a delay RNG draw. */
    static boolean hasDelay(SourceDefinition source) {
        if (source == null) throw new IllegalArgumentException("Missing original work definition");
        return source.delayMinimum() > 0.0f
            || ((source.flags() & 2) != 0 && source.delayMaximum() > 0.0f);
    }

    /** Original10EE070; caller invokes it only when the source hasDelay gate passes. */
    static Delay selectDelay(SourceDefinition source, SharedRandom sharedRandom,
                             float alreadyElapsed) {
        if (!hasDelay(source) || sharedRandom == null) {
            throw new IllegalArgumentException("Original delay branch is not selected");
        }
        finite(alreadyElapsed);
        float selected = sharedRandom.range(source.delayMinimum(), source.delayMaximum());
        boolean pending = selected > alreadyElapsed;
        long remaining = pending
            ? NativeSolarGrenadePhaseClock.toSourceTicks(selected - alreadyElapsed) : 0L;
        return new Delay(selected, remaining, pending, pending ? alreadyElapsed : selected);
    }

    /**
     * Work half of10EA430. Finishing a clock does not restart it in this method;
     * the source owner must dispatch+10, remove the active index, then notify
     * the parent. A pending work starts with elapsed0 on START_DELAYED.
     */
    static ClockAction advanceClock(State state, long originalDeltaTicks,
                                    TickCallback originalTickCallback) {
        if (state == null) throw new IllegalArgumentException("Missing original work state");
        if (state.clockState == 1 && originalTickCallback != null) {
            originalTickCallback.tick(ticksToSeconds(originalDeltaTicks));
        }
        if (state.remainingTicks == INDEFINITE) return ClockAction.NONE;
        if (state.remainingTicks != 0L) {
            long step = Long.compareUnsigned(originalDeltaTicks, state.remainingTicks) > 0
                ? state.remainingTicks : originalDeltaTicks;
            state.remainingTicks -= step;
            return ClockAction.NONE;
        }
        return state.clockState == 2 ? ClockAction.START_DELAYED : ClockAction.FINISH;
    }

    /** 10F0E20 deliberately tests flags8 here, distinct from flags18 in start. */
    static Seek seek(int sourceFlags, float selectedStart, float selectedDuration, float seekSeconds) {
        finite(selectedStart); finite(selectedDuration); finite(seekSeconds);
        if (selectedStart > seekSeconds) {
            return new Seek(NativeSolarGrenadePhaseClock.toSourceTicks(selectedStart - seekSeconds), 2, true);
        }
        if ((sourceFlags & 8) != 0) return new Seek(INDEFINITE, 1, true);
        float elapsed = seekSeconds - selectedStart;
        if (selectedDuration > elapsed) {
            return new Seek(NativeSolarGrenadePhaseClock.toSourceTicks(selectedDuration - elapsed), 1, true);
        }
        return new Seek(0L, 0, false);
    }

    /** Original10D2220 uint64-to-float conversion followed by division. */
    static float ticksToSeconds(long ticks) {
        float value;
        if (ticks >= 0) {
            value = (float) ticks;
        } else {
            value = (float) ((ticks >>> 1) | (ticks & 1L));
            value = value + value;
        }
        return value / NativeSolarGrenadePhaseClock.SOURCE_UNITS_TO_TICKS;
    }

    private static void finite(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Nonfinite source work clock input");
    }
}
