package com.atlanticpho.destiny2mod.ability;

/**
 * Unregistered source clock for Solar Grenade 2216698406, current build 245048.
 *
 * <p>Evidence: solar_phase_clock_20261013_run8/static_clock_trace.json and
 * solar_grenade_phase_contract_20261013_run2/phase_dispatch_contract.json.
 * This class has no event hooks, actor creation, rendering, or lifecycle fallback.
 * Pattern resolution, modifier selection, guard285 and the original dispatch
 * continuation must be supplied by their source owners before registration.</p>
 */
public final class NativeSolarGrenadePhaseClock {
    // Original 10D22E0/10D2220 reciprocal scale at image RVA 21DDF04.
    public static final float SOURCE_UNITS_TO_TICKS = 673200.0F;
    // Original 17BCD37 marker divisor at image RVA 21FAF28.
    public static final float MARKER_UNITS_PER_SOURCE_UNIT = 30.0F;
    public static final float RATE_EPSILON = Float.intBitsToFloat(0x38D1B717);
    public static final float DEFAULT_SECONDARY_DURATION = Float.intBitsToFloat(0x3D886595);
    public static final float DEFAULT_PRIMARY_DURATION = Float.intBitsToFloat(0x3E851EB8);

    public enum DueCall {
        NONE,
        SECONDARY_17BF360,
        PRIMARY_17BFEC0
    }

    private long elapsed288;
    private final long secondary290;
    private long primary298;

    public NativeSolarGrenadePhaseClock(long secondary290, long primary298) {
        // 17BC5AB -> 340E10 zeroes elapsed288; deadlines are relative to this zero.
        this.secondary290 = secondary290;
        this.primary298 = primary298;
    }

    /** Exact default365C source curve is constant [1,1,1,1], code42 00 4C 00. */
    public static NativeSolarGrenadePhaseClock default365C() {
        return fromResolvedSource(DEFAULT_SECONDARY_DURATION, DEFAULT_PRIMARY_DURATION, 1.0F);
    }

    /** Call only after the original selected definition and rate expression are resolved. */
    public static NativeSolarGrenadePhaseClock fromResolvedSource(
            float secondaryDuration, float primaryDuration, float resolvedRate) {
        if (!Float.isFinite(secondaryDuration) || secondaryDuration < 0.0F
                || !Float.isFinite(primaryDuration) || primaryDuration < 0.0F) {
            // 17BCFE6/17BD003 skip their writes for negative or unordered values.
            // Their retained deadlines must come from the complete original initializer.
            throw new IllegalArgumentException("Source durations require retained original deadlines");
        }
        float inverseRate = resolvedRate > RATE_EPSILON ? 1.0F / resolvedRate : 1.0F;
        return new NativeSolarGrenadePhaseClock(
                toSourceTicks(secondaryDuration * inverseRate),
                toSourceTicks(primaryDuration * inverseRate));
    }

    /** 6DAB70 reads callerContext+48; BFDE76 adds that uint64 value to elapsed288. */
    public void addOriginalDeltaTicks(long callerDelta48) {
        elapsed288 += callerDelta48;
    }

    /**
     * Read-only decision for BFDE30's state274==0 branch. A returned call is not
     * a spawned pattern. 17BF410 controls the secondary continuation; 17BFEC0
     * can retain phase2 while advancing its marker, so no next phase is invented here.
     */
    public DueCall dueCall(int state274, int phase278, boolean interfaceGuard233140) {
        if (state274 != 0 || interfaceGuard233140) {
            return DueCall.NONE;
        }
        if (phase278 == 1 && Long.compareUnsigned(elapsed288, secondary290) >= 0) {
            return DueCall.SECONDARY_17BF360;
        }
        if (phase278 == 2 && Long.compareUnsigned(elapsed288, primary298) >= 0) {
            return DueCall.PRIMARY_17BFEC0;
        }
        return DueCall.NONE;
    }

    /** Source17C0220 may replace298 for a later original marker. */
    public void replacePrimary298(long nextOriginalDeadline) {
        primary298 = nextOriginalDeadline;
    }

    public long elapsed288() {
        return elapsed288;
    }

    public long secondary290() {
        return secondary290;
    }

    public long primary298() {
        return primary298;
    }

    /** Preserve the original f32 operation order; no Minecraft tick conversion is assumed. */
    public static long markerToSourceTicks(int marker, float inverseRate) {
        return toSourceTicks(((float) marker / MARKER_UNITS_PER_SOURCE_UNIT) * inverseRate);
    }

    /** Static port of10D22E0, including SSE maxss and uint64 conversion behavior. */
    public static long toSourceTicks(float duration) {
        float scaled = (duration > 0.0F ? duration : 0.0F) * SOURCE_UNITS_TO_TICKS;
        float two63 = 0x1.0p63F;
        long highBit = 0L;
        if (scaled >= two63) {
            scaled -= two63;
            if (scaled < two63) {
                highBit = Long.MIN_VALUE;
            }
        }
        // CVTTSS2SI's indefinite result differs from Java's saturating float cast.
        long low = !Float.isFinite(scaled) || scaled >= two63 || scaled < -two63
                ? Long.MIN_VALUE : (long) scaled;
        return low + highBit;
    }
}
