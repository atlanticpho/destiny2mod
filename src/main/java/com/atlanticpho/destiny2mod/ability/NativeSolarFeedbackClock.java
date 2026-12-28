package com.atlanticpho.destiny2mod.ability;

import java.util.ArrayList;
import java.util.List;

/**
 * Unregistered A752 feedback clock/scale source conversion, current build245048.
 * Original scene routing, recipient/settings gains and geometry remain explicit
 * caller inputs. This class has no event hooks, render calls, or test admission.
 */
public final class NativeSolarFeedbackClock {
    private static final float CLOCK_RATE = 673200.0F;
    private static final float MIN_FIRST_TIME = Float.intBitsToFloat(0x3D086595);
    private static final float RAD_PER_DEGREE = Float.intBitsToFloat(0x3C8EFA35);
    private static final float GRID_STEP = Float.intBitsToFloat(0x3D088889);
    private static final float GRID_EPSILON = Float.intBitsToFloat(0x38D1B717);

    private NativeSolarFeedbackClock() { }

    public record TimeInput(boolean admitted, float normalized) { }
    public record GridSample(float sourceTime, float weight) { }

    /** A03060 initializes26/27 to0; A00DF0 updates them before the bank sampler. */
    public static final class BankClock {
        private final long start18;
        private final long duration8;
        private final boolean loop25;
        private boolean observed26;
        private boolean minimum27;

        public BankClock(long originalStart18, long originalDuration8, boolean originalLoop25) {
            start18 = originalStart18;
            duration8 = originalDuration8;
            loop25 = originalLoop25;
        }

        /** A00EE6..A00F2B/A00F7C..A00FDB followed by A059E0/A05530. */
        public TimeInput observe(long originalNow) {
            if(duration8==0)return new TimeInput(false,0.0F);
            long elapsed = originalNow-start18;
            if (!observed26 && elapsed != 0) {
                minimum27 = true;
            } else if (loop25 && Long.compareUnsigned(elapsed, duration8) > 0) {
                minimum27 = false;
            }
            observed26 = true;
            if (loop25) elapsed = Long.remainderUnsigned(elapsed, duration8);
            if (Long.compareUnsigned(elapsed, duration8) > 0) return new TimeInput(false, 0.0F);
            float seconds = sourceSeconds(elapsed);
            if (minimum27 && !(seconds-MIN_FIRST_TIME >= 0.0F)) seconds = MIN_FIRST_TIME;
            return new TimeInput(true, seconds/sourceSeconds(duration8));
        }
    }

    /** 10D2220 unsigned conversion preserves the original f32 rounding sequence. */
    public static float sourceSeconds(long ticks) {
        float result;
        if (ticks < 0) {
            result = (float) ((ticks >>> 1) | (ticks & 1));
            result += result;
        } else {
            result = (float) ticks;
        }
        return result/CLOCK_RATE;
    }

    /** Authored A447 banks at10/1F8. Call only for an admitted original enqueue. */
    public static long bankDurationTicks(int bank, float callerDuration) {
        float source = switch (bank) {
            case 0 -> Float.intBitsToFloat(0x3E4CCCCD);
            case 1 -> Float.intBitsToFloat(0x3E99999A);
            default -> throw new IllegalArgumentException("A447 bank");
        };
        return NativeSolarGrenadePhaseClock.toSourceTicks(source*callerDuration);
    }

    /** A059E0/A05530, before the original mode2 direction/axis-angle projection. */
    public static float bankValue(int bank, int channel, float normalizedTime, float seed,
            float callerStrength, float originalSign, float originalContextScale,
            float originalCategoryGain, float originalSettingGain0) {
        if (channel < 0 || channel >= 3 || bank < 0 || bank >= 2) {
            throw new IllegalArgumentException("A447 bank/channel");
        }
        int base = (bank == 0 ? 0x18 : 0x200)+channel*0xA0;
        float frequency = NativeSolarFeedbackCurves.sample(0x80C3A447,base+0x68,normalizedTime,seed).x();
        float phase = frequency*0.5F*normalizedTime;
        float floor = (float) Math.floor(phase+0.5F);
        phase -= floor;
        phase = Math.abs(phase+phase);
        float wave = NativeSolarFeedbackCurves.sample(0x80C3A447,base,phase,seed).x();
        float envelope = NativeSolarFeedbackCurves.sample(0x80C3A447,base+0x30,normalizedTime,seed).x();
        float amplitude = bank == 0 && channel == 0 ? Float.intBitsToFloat(0x3E3B645A)
                : bank == 1 && channel == 1 ? Float.intBitsToFloat(0x3E99999A) : 0.0F;
        float result = envelope*amplitude;
        result *= wave;
        result *= callerStrength;
        result *= originalSign;
        result *= originalContextScale;
        if (bank == 1) result *= RAD_PER_DEGREE;
        result *= originalCategoryGain;
        result *= originalSettingGain0;
        return result;
    }

    /** A00F5F..A00F78/A01012..A01033; equality retains the earlier slot. */
    public static float chooseBankSlot(float earlier, float later) {
        return Math.abs(later) > Math.abs(earlier) ? later : earlier;
    }

    /** A01A60 gates each of the31C2 durations separately; exact endpoint is excluded. */
    public static TimeInput vectorCurveTime(long originalElapsed, long originalDuration, boolean loop) {
        if (originalDuration == 0 || !loop && Long.compareUnsigned(originalElapsed, originalDuration) >= 0) {
            return new TimeInput(false, 0.0F);
        }
        return new TimeInput(true, sourceSeconds(Long.remainderUnsigned(originalElapsed, originalDuration))
                /sourceSeconds(originalDuration));
    }

    /** 1936AA0 admits positive duration and includes the final endpoint. */
    public static TimeInput fourChannelTime(float originalElapsed, float originalDuration, boolean loop) {
        float time = loop ? originalElapsed%originalDuration : originalElapsed;
        if (!(originalDuration > 0.0F) || !(originalDuration >= time)) return new TimeInput(false, 0.0F);
        return new TimeInput(true, clamp(time/originalDuration));
    }

    /** A449/A4E1 source: duration0/1=.136, duration2/3=0; evaluate before advancing elapsed. */
    public static float fourChannelValue(int resourceTag, int channel, float originalElapsed,
            float durationScale, float strengthScale, float seed, boolean loop,
            float originalCategoryGain, float originalSettingGain1) {
        if ((resourceTag != 0x80C3A449 && resourceTag != 0x80C3A4E1) || channel < 0 || channel >= 4) {
            throw new IllegalArgumentException("A752 four-channel source");
        }
        float duration = (channel < 2 ? Float.intBitsToFloat(0x3E0B4396) : 0.0F)*durationScale;
        TimeInput time = fourChannelTime(originalElapsed,duration,loop);
        if (!time.admitted) return 0.0F;
        float gain = originalSettingGain1*originalCategoryGain;
        gain *= strengthScale;
        float curve = NativeSolarFeedbackCurves.sample(resourceTag,0x10+channel*0x38,time.normalized,seed).x();
        return curve*gain;
    }

    /** 549C50 takes max of authored durations before multiplying state8. */
    public static float fourChannelLifetime(float originalState8) {
        return Float.intBitsToFloat(0x3E0B4396)*originalState8;
    }

    /** 191CC80: zero duration is admitted at time0; unordered division clamps to0. */
    public static TimeInput directionalCurveTime(float originalTime, float originalDuration, boolean loop) {
        float time = loop ? originalTime%originalDuration : originalTime;
        if (!(originalDuration >= 0.0F) || !(originalDuration >= time)) return new TimeInput(false, 0.0F);
        return new TimeInput(true,clamp(time/originalDuration));
    }

    /** 191C5A5..191C5DF; both actual31DE rows author bytes18/19 as1/0. */
    public static boolean directionalRowAdmitted(boolean originalOrigin8A0HandleValid) {
        return !originalOrigin8A0HandleValid;
    }

    /** E892B0's original30Hz weighted grid, independent of any Minecraft tick rate. */
    public static List<GridSample> directionalSamples(float originalElapsed, float originalDelta) {
        float previous = originalElapsed-originalDelta;
        int grid = (int) (float) Math.ceil((originalElapsed-GRID_EPSILON)*30.0F);
        int oldGrid = (int) (float) Math.ceil((previous-GRID_EPSILON)*30.0F);
        float current = originalElapsed;
        float remaining = originalDelta;
        List<GridSample> result = new ArrayList<>(10);
        for (int i=0; remaining > 0.0F && i<10; i++) {
            float sampleTime = (float)grid*GRID_STEP;
            float weight;
            if (grid > 1 && grid > oldGrid) {
                float portion = current-(float)(grid-1)*GRID_STEP;
                weight = portion*30.0F;
                remaining -= portion;
                current -= portion;
                grid--;
            } else {
                weight = remaining*30.0F;
                remaining = 0.0F;
            }
            result.add(new GridSample(sampleTime,weight));
        }
        return List.copyOf(result);
    }

    private static float clamp(float value) {
        value = value >= 0.0F ? value : 0.0F;
        return value-1.0F < 0.0F ? value : 1.0F;
    }
}
