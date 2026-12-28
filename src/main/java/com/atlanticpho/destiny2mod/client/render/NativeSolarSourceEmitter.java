package com.atlanticpho.destiny2mod.client.render;

import java.util.List;

/**
 * Source emission arithmetic recovered from the locked 245048 executable.
 *
 * <p>3906D0 writes the stage 7/0 burst descriptor into runtime +220.
 * 777C60 consumes and clears it, accumulates descriptor +14 times the caller's
 * delta at +20C, and limits per-record births using descriptor +22. Its LOD
 * rounding uses floorf/modff with ties to even. This class supplies neither
 * source phase selection nor unknown live inputs and is not registered with
 * the renderer. Full Solar Grenade resource/phase closure is required before
 * integrating or executing it as an effect.</p>
 */
public final class NativeSolarSourceEmitter {
    public static final String SOURCE_VERSION = "245048.26.10.05.2202.v500_live.main";
    public static final String NATIVE_IMAGE_SHA256 =
            "351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031";

    private int pendingBurst;
    private float rateFraction;

    /** Values must come from the original descriptors after source stages 7/0. */
    public NativeSolarSourceEmitter(float sourceBurst) {
        originalRearmBurst(sourceBurst);
    }

    /**3906D0 restart publication writes only +220. The fractional rate at
     * +20C and already live records remain independent and are not reset. */
    void originalRearmBurst(float sourceBurst) {
        requireNonnegativeFinite(sourceBurst, "source burst");
        if (sourceBurst > 65535.0f) {
            throw new IllegalArgumentException("Source burst exceeds the recovered uint16 domain");
        }
        pendingBurst = (int) sourceBurst;
    }

    /** All gates and values are required caller inputs, never neutral defaults. */
    public record Frame(boolean emissionEnabled, boolean sourceBlocked,
                        float deltaSeconds, float sourceRate, float sourceCapacity,
                        float lodReduction, boolean visibilityRequired,
                        boolean visibilityProviderPresent, int sourceRecordLimit,
                        List<RecordState> records) {
        public Frame {
            requireNonnegativeFinite(deltaSeconds, "source delta");
            requireNonnegativeFinite(sourceRate, "source rate");
            requireNonnegativeFinite(sourceCapacity, "source capacity");
            if (sourceCapacity > 65535.0f || !Float.isFinite(lodReduction)
                    || sourceRecordLimit < 0 || records == null) {
                throw new IllegalArgumentException("Unclosed source emitter frame");
            }
            records = List.copyOf(records);
        }
    }

    /** Distance births must be computed by 7781A0, or be absent in the source descriptor. */
    public record RecordState(boolean active, int liveCount, int distanceBirths) {
        public RecordState {
            if (liveCount < 0 || distanceBirths < 0) {
                throw new IllegalArgumentException("Negative source record count");
            }
        }
    }

    /** A blocked frame preserves the native per-record BC fields; callers must honor this flag. */
    public record Result(boolean preserveRecordBirthCounts, int[] births,
                         float retainedRateFraction, int consumedBurst) {
        public Result {
            births = births.clone();
        }

        @Override
        public int[] births() {
            return births.clone();
        }
        int count(int index){return births[index];}

    }

    public Result advance(Frame frame) { return advance(frame,false); }

    /** Explicit MC event handoff after an authored short Work has stopped.
     * Consume its real pending one-shot without inventing a frame-long active
     * rate/distance window. The authored sourceRate itself is not replaced. */
    Result advanceMcPendingBurstOnly(Frame frame) { return advance(frame,true); }

    private Result advance(Frame frame,boolean mcEventOnly) {
        int burst = frame.emissionEnabled() || mcEventOnly ? pendingBurst : 0;
        pendingBurst = 0; // 777CA3 clears even when the source block gate wins.
        if (frame.sourceBlocked()) {
            return new Result(true, new int[0], rateFraction, burst);
        }

        int requested = burst;
        if (frame.emissionEnabled() && !mcEventOnly) {
            // Keep the two float operations separate, matching mulss/addss.
            float accumulated = frame.deltaSeconds() * frame.sourceRate();
            accumulated = accumulated + rateFraction;
            if (!Float.isFinite(accumulated) || accumulated > Integer.MAX_VALUE - 65535.0f) {
                throw new IllegalArgumentException("Source rate accumulation exceeds the recovered domain");
            }
            int integral = (int) accumulated;
            requested += integral;
            rateFraction = accumulated - (float) integral;
        }

        int capacity = (int) frame.sourceCapacity();
        if (capacity == 0) {
            capacity = 65535; // 777D4F..777D57.
        }
        int limit = Math.min(frame.sourceRecordLimit(), frame.records().size());
        int[] births = new int[limit];
        float weight = Math.max(1.0f - frame.lodReduction(), 0.0f);
        weight = Math.min(weight, 1.0f);
        for (int i = 0; i < limit; i++) {
            RecordState record = frame.records().get(i);
            if (!record.active()) {
                continue;
            }
            long combined = (long) requested
                    + (frame.emissionEnabled() && !mcEventOnly ? record.distanceBirths() : 0);
            float scaled = (float) Math.min(combined, 32767L) * weight;
            // The original floorf/modff branch rounds exactly halfway to even.
            int count = (int) Math.rint((double) scaled);
            if (frame.visibilityRequired() && !frame.visibilityProviderPresent()) {
                count = 0;
            }
            births[i] = Math.min(count, Math.max(0, capacity - record.liveCount()));
        }
        return new Result(false, births, rateFraction, burst);
    }

    public float retainedRateFraction() {
        return rateFraction;
    }

    private static void requireNonnegativeFinite(float value, String label) {
        if (!Float.isFinite(value) || value < 0.0f) {
            throw new IllegalArgumentException(label + " requires its finite source value");
        }
    }
}
