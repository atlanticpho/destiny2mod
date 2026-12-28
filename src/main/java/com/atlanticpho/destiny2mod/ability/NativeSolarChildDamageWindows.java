package com.atlanticpho.destiny2mod.ability;

/** C31069/C31163 40E1 ->40E0 accumulators used by 848F90 and ECFA70.
 * These are original counters and clocks; this unregistered class does not
 * assign Minecraft damage, invent an actor provider, or run a source program. */
public final class NativeSolarChildDamageWindows {
    private static final float EPSILON = Float.intBitsToFloat(0x38D1B717);
    public record Definition(float hold, float decay) {}

    public static final class Window {
        public float accumulated, inverseDuration;
        public long holdTicks, decayTicks;
        public Window(float accumulated, float inverseDuration, long holdTicks, long decayTicks) {
            this.accumulated = accumulated; this.inverseDuration = inverseDuration;
            this.holdTicks = holdTicks; this.decayTicks = decayTicks;
        }
        /** 16EF1A0 first multiplies the two stored scalars, then remaining time. */
        public float value() {
            return NativeSolarFeedbackClock.sourceSeconds(decayTicks)*(inverseDuration*accumulated);
        }
    }

    private NativeSolarChildDamageWindows() {}

    /** Definition40E1+18/+20/+28/+30: each pair is hold then decay. */
    public static Definition sourceDefinition(int tag, int channel) {
        if (channel < 0 || channel > 3) throw new IllegalArgumentException("Original window index");
        if (tag == NativeSolarChildEntityLifecycle.C31069)
            return new Definition((channel & 1) == 0 ? Float.intBitsToFloat(0x3D088889)
                    : Float.intBitsToFloat(0x400CCCCD), 4.0f);
        if (tag == NativeSolarChildEntityLifecycle.C31163)
            return new Definition((channel & 1) == 0 ? Float.intBitsToFloat(0x3D088889) : 4.0f, 10.0f);
        throw new IllegalArgumentException("Unbound original component");
    }

    /** 16EF1A0. The incoming amount is supplied by the admitted original hit. */
    public static void add(Window state, Definition source, float originalAmount) {
        float amount = state.value()+originalAmount;
        if (amount-1.0f >= 0.0f) amount = 1.0f;
        state.accumulated = amount;
        float hold = source.hold > 0.0f ? source.hold : 0.0f;
        float decay = source.decay > 0.0f ? source.decay : 0.0f;
        state.holdTicks = NativeSolarGrenadePhaseClock.toSourceTicks(hold);
        state.decayTicks = NativeSolarGrenadePhaseClock.toSourceTicks(decay);
        state.inverseDuration = Math.abs(decay)-EPSILON >= 0.0f ? 1.0f/decay : 1.0f;
    }

    /** 16EF270. A frame consumes only one clock: surplus hold delta does not
     * spill into the decay clock. -1 retains the original sentinel semantics. */
    public static boolean tick(Window state, long originalDeltaTicks) {
        if (state.holdTicks != -1L && state.holdTicks != 0L) {
            state.holdTicks -= unsignedMinimum(originalDeltaTicks,state.holdTicks);
            return true;
        }
        if (state.decayTicks != -1L && state.decayTicks != 0L) {
            state.decayTicks -= unsignedMinimum(originalDeltaTicks,state.decayTicks);
            return true;
        }
        return false;
    }

    /** 849727..84976C: first two receive the original selected-value decrease;
     * the other two receive caller2F8/original855EC0 scale. */
    public static void recordHit(int tag, Window[] fourWindows, float originalSelectedDecrease,
                                 float originalCaller2F8, float original855EC0Scale) {
        if (fourWindows.length != 4) throw new IllegalArgumentException("Four original windows required");
        float secondAmount = originalCaller2F8/original855EC0Scale;
        if (!(originalSelectedDecrease > 0.0f) && !(secondAmount > 0.0f)) return;
        add(fourWindows[0],sourceDefinition(tag,0),originalSelectedDecrease);
        add(fourWindows[1],sourceDefinition(tag,1),originalSelectedDecrease);
        add(fourWindows[2],sourceDefinition(tag,2),secondAmount);
        add(fourWindows[3],sourceDefinition(tag,3),secondAmount);
    }

    private static long unsignedMinimum(long a,long b) { return Long.compareUnsigned(a,b)>0 ? b : a; }
}
