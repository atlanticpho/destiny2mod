package com.atlanticpho.destiny2mod.ability;

import java.util.Objects;

/** Source2136 recovery for the one compiled40E1 group in C31069/C31163.
 * ECFA70 ->853470 ->852DD0. Unregistered and caller driven. */
public final class NativeSolarChildRecovery {
    private static final float EPSILON = Float.intBitsToFloat(0x38D1B717);
    public static final int GROUP_NAME = 0x066031AE;
    public static final int RECOVERY_BEGAN_40D4 = 0x808040D4;
    public static final int RECOVERY_COMPLETED_40D3 = 0x808040D3;
    public static final int COOLDOWN_EXPIRED_40D2 = 0x808040D2;

    public static final class State {
        public float current, replicaValue98, ceiling90;
        public long start80, deadline88;
        public int flags94;
        public boolean waiting420, recovering424, suppressed428;
        public final NativeSolarChildDamageWindows.Window[] windows;

        public State(float current, float replicaValue98, float ceiling90,
                     long start80, long deadline88, int flags94, boolean waiting420,
                     boolean recovering424, boolean suppressed428,
                     NativeSolarChildDamageWindows.Window[] windows) {
            if (windows.length != 4) throw new IllegalArgumentException("Four original windows required");
            this.current = current; this.replicaValue98 = replicaValue98; this.ceiling90 = ceiling90;
            this.start80 = start80; this.deadline88 = deadline88; this.flags94 = flags94;
            this.waiting420 = waiting420; this.recovering424 = recovering424; this.suppressed428 = suppressed428;
            this.windows = windows.clone();
        }
    }

    public interface Scene {
        /** Source runtime2128[0] field0. Negative retains2136+90. */
        float recoveryOverride();
        /** 855460 factor44F540(actor920,component570+930,6), if actor920 exists.
         * Original source actor920=-1; absence must be represented explicitly. */
        Float actorModifier6();
        boolean canWriteCurrentEDA0E0();
        void publishCurrent84FCE0(float previous, float next);
        void currentWritten853320(float next);
        void armReplicaTimerED4190();
        /** Original 3BA780 ->144D550 ->144D900, payload byte0=kind4,
         * dword4=name066031AE. Began/completed use144D710(actor24) sender;
         * cooldown uses144D800 sender. Recipient is the original actor2C. */
        void groupMessage(int originalMessageSchema, int kind, int name);
    }

    private final int componentTag;
    private final Scene scene;
    public NativeSolarChildRecovery(int componentTag, Scene scene) {
        NativeSolarChildEntityLifecycle.sourceDefaultRule(componentTag);
        this.componentTag = componentTag; this.scene = Objects.requireNonNull(scene);
    }

    /** 855C30: both4091+78 arrays omit407C, leaving2136+4=1. */
    public static float sourceInitialScalar(int componentTag) {
        NativeSolarChildEntityLifecycle.sourceDefaultRule(componentTag);
        return 1.0f;
    }

    /** For the actual source groupkind4,855460 skips the mode0/1 global
     * player-setting multipliers. Source2136flags8=1 skips parameter14 fallback. */
    public float recoveryDuration() {
        float value = scene.recoveryOverride();
        if (!(value >= 0.0f)) value = componentTag == NativeSolarChildEntityLifecycle.C31069 ? 4.0f : 10.0f;
        Float modifier = scene.actorModifier6();
        return modifier == null ? value : value*modifier;
    }

    /** 853180's final timestamp write. The caller supplies8556A0's admitted
     * duration after actual live override and actor modifier5, if present. */
    public static boolean extendDeadline(State state, long actualNow, float admittedDelaySeconds) {
        long deadline = actualNow+NativeSolarGrenadePhaseClock.toSourceTicks(admittedDelaySeconds);
        if (deadline == -1L || state.deadline88 != -1L
                && Long.compareUnsigned(deadline,state.deadline88) <= 0) return false;
        state.start80 = actualNow; state.deadline88 = deadline;
        return true;
    }

    /** Source2136+18/+48 both evaluate the same constant; no caller input is
     * used by either program. This is before live2128 overrides/modifier5. */
    public float sourceDelay() {
        return componentTag == NativeSolarChildEntityLifecycle.C31069
                ? Float.intBitsToFloat(0x400CCCCD) : 4.0f;
    }

    public record DelayAdjustment(float multiplier4, float addition8) {}

    /** 8556A0 ->853180 for this source2136. The groupkind4 omits the mode0/1
     * settings branch; source clamp pairs78/80 are zero. The intermediate tick
     * conversion and conversion back to float are retained before adjustment. */
    public float prepareDelay(boolean originalValueAtMostEpsilon, float override4,
                              float override8, Float actualActorModifier5,
                              DelayAdjustment optionalOriginalArgument5) {
        float delay = originalValueAtMostEpsilon ? override8 : override4;
        if (!(delay >= 0.0f)) delay = sourceDelay();
        if (actualActorModifier5 != null) delay *= actualActorModifier5;
        long ticks = delay > EPSILON ? NativeSolarGrenadePhaseClock.toSourceTicks(delay) : 0L;
        delay = NativeSolarFeedbackClock.sourceSeconds(ticks);
        if (optionalOriginalArgument5 != null)
            delay = delay*optionalOriginalArgument5.multiplier4+optionalOriginalArgument5.addition8;
        return delay;
    }

    /** Returns original change bits (1=active work,2=state publication). */
    public int tick(State state, long actualNow, long originalDeltaTicks,
                    float originalDeltaSeconds, boolean componentFlags494Bit1) {
        int changed = 0;
        // The replica/disabled branch8537A0 still ticks all four windows.
        if (!componentFlags494Bit1 && !state.suppressed428) {
            long remaining = state.deadline88 == -1L ? 0L : unsignedDifference(state.deadline88,actualNow);
            if (remaining != 0L) {
                if (!state.waiting420) { state.waiting420 = true; changed |= 2; }
                if (state.recovering424) { state.recovering424 = false; changed |= 2; }
                if (Long.compareUnsigned(remaining,originalDeltaTicks) <= 0) {
                    state.waiting420 = false; changed |= 2;
                    scene.groupMessage(COOLDOWN_EXPIRED_40D2,4,GROUP_NAME);
                }
                changed |= 1;
            } else {
                boolean admitted = true;
                if (!state.recovering424 && (state.flags94 & 1) != 0) {
                    admitted = (state.flags94 & 2) != 0;
                    if (admitted) state.flags94 &= ~2;
                }
                if (admitted) changed |= recover(state,originalDeltaSeconds);
            }
        }
        for (NativeSolarChildDamageWindows.Window window : state.windows)
            if (NativeSolarChildDamageWindows.tick(window,originalDeltaTicks)) changed |= 1;
        return changed;
    }

    private int recover(State state, float delta) {
        //852E2A uses ED07F0, the separate40E0+98 value;855AE0 reads the430 array.
        float duration = recoveryDuration(), old = state.replicaValue98;
        if (!(state.ceiling90 > old) || !(duration > EPSILON)) return 0;
        float next = delta/duration+old;
        boolean complete = next >= state.ceiling90;
        if (!state.recovering424) {
            state.recovering424 = true;
            // ECDE10 searches4080 in4091+78; neither source contains it.
            // Source2136+98 optional late actor reference is absent in both.
            scene.groupMessage(RECOVERY_BEGAN_40D4,4,GROUP_NAME);
        }
        if (next-state.ceiling90 >= 0.0f) next = state.ceiling90;
        if (scene.canWriteCurrentEDA0E0()) {
            scene.publishCurrent84FCE0(old,next);
            state.current = next;
            scene.currentWritten853320(next);
        } else scene.armReplicaTimerED4190();
        state.replicaValue98 = next;
        int changed = 2;
        if (complete) {
            state.recovering424 = false;
            // ECE0B0's4081 and407E optional group actions are absent in both.
            scene.groupMessage(RECOVERY_COMPLETED_40D3,4,GROUP_NAME);
        } else changed |= 1;
        return changed;
    }

    private static long unsignedDifference(long a,long b) {
        return Long.compareUnsigned(a,b) < 0 ? 0L : a-b;
    }
}
