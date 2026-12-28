package com.atlanticpho.destiny2mod.ability;

/**
 * Unregistered current245048 Work27/38/5 callback rules for Solar Grenade.
 * Source: 10F5C0,172AEA0,172ADD0,172B050,172A490,172BE70,3407E0.
 * The original group/work clock must admit and install each Work first.
 * Native actor queries, request construction and model providers are explicit
 * bridges. This class does not run a VM, create an actor, or render an effect.
 */
public final class NativeSolarOwnedWorkCallbacks {
    private static final float PERIOD_EPSILON = Float.intBitsToFloat(0x38D1B717);

    private NativeSolarOwnedWorkCallbacks() {}

    /** Distinct allocation and Work identities; never aggregate equal source tags. */
    public record Owner(long actorAllocation, int sequenceResource, int workIndex) {
        public Owner {
            if (workIndex < 0) throw new IllegalArgumentException("Original Work index required");
        }
    }

    /** Installed source runtime+4 and current runtime+8 after original clock conversion. */
    public record Clock(float selectedDuration, boolean indefinite, float remainingSeconds) {
        public Clock {
            finite(selectedDuration);
            finite(remainingSeconds);
        }
        boolean instant() { return !indefinite && selectedDuration == 0.0f; }
    }

    /** All33 owned Work27 have source189=0; retain the other authored controls. */
    public record Source27(int componentTag, boolean useParentActor, float period,
                           boolean floorOnEnd, boolean preloadPeriod,
                           boolean requestFlag196, int key18c) {
        public Source27 {
            finite(period);
            if (componentTag == -1 || period < 0.0f) {
                throw new IllegalArgumentException("Original admitted component and period required");
            }
        }
    }

    /** Original172A580 must still build and admit this request separately. */
    public record Request27(Owner owner, Source27 source, float weight,
                            float sourceConsumedSpan, boolean sourceRequestFlag,
                            boolean runtimeTarget30, NativeSolarNamedGraph.Vec4 runtimeTarget20) {}

    public interface Bridge27 {
        /**
         * Original selected actor/parent,1723270,component availability,EDAE80
         * and1743100/4099 decisions belong here. A failed query emits nothing.
         * Work expression108 multiplies weight later in172A580; it is not lost.
         */
        void original172A580(Request27 request);
    }

    public static final class State27 {
        private final Owner owner;
        private float remainder;
        private NativeSolarNamedGraph.Vec4 runtimeTarget20 = new NativeSolarNamedGraph.Vec4(0, 0, 0, 0);
        private boolean runtimeTarget30;

        public State27(Owner owner) {
            if (owner == null) throw new IllegalArgumentException("Work owner required");
            this.owner = owner;
        }
        /** Restore this exact original Work runtime, including a pre-existing Work29 target override. */
        public State27(Owner owner,float originalRemainder34,NativeSolarNamedGraph.Vec4 originalTarget20,
                       boolean originalTarget30) {
            this(owner);finite(originalRemainder34);remainder=originalRemainder34;
            runtimeTarget20=java.util.Objects.requireNonNull(originalTarget20);runtimeTarget30=originalTarget30;
        }
        public Owner owner() { return owner; }
        public float sourceRemainder34() { return remainder; }
        public boolean sourceRuntimeTarget30() { return runtimeTarget30; }
        public NativeSolarNamedGraph.Vec4 sourceRuntimeTarget20() { return runtimeTarget20; }
        /**172C532 from actual Work29 creation, after its selected-actor inverse-frame conversion. */
        public void storeOriginal172C532(NativeSolarNamedGraph.Vec4 actualLocalImpact) {
            runtimeTarget20 = java.util.Objects.requireNonNull(actualLocalImpact);
            runtimeTarget30 = true;
        }
    }

    /** Kind27 table+8, after selected duration and remaining ticks are installed. */
    public static void start27(State27 state, Source27 source, Clock clock, Bridge27 bridge) {
        require27(state, source, clock, bridge);
        state.remainder = 0.0f;
        if (!clock.instant() && source.preloadPeriod()) {
            state.remainder = source.period() + PERIOD_EPSILON;
        }
        if (clock.instant()) {
            bridge.original172A580(request27(state, source, 1.0f, -1.0f, false));
        }
    }

    /** Kind27 table+30; original work dispatcher invokes it before clock decrement. */
    public static void tick27(State27 state, Source27 source, Clock clock,
                              float sourceDeltaSeconds, Bridge27 bridge) {
        require27(state, source, clock, bridge);
        finite(sourceDeltaSeconds);
        if (clock.instant()) return;
        float delta = sourceDeltaSeconds;
        if (!clock.indefinite() && delta - clock.remainingSeconds() >= 0.0f) {
            delta = clock.remainingSeconds();
        }
        accumulate27(state, source, delta, true, bridge);
    }

    /** Kind27 shared table+10/+18, preserving a possible fractional final call. */
    public static void end27(State27 state, Source27 source, Clock clock, Bridge27 bridge) {
        require27(state, source, clock, bridge);
        if (!clock.instant() && state.remainder > 0.0f) {
            accumulate27(state, source, 0.0f, source.floorOnEnd(), bridge);
        }
    }

    private static void accumulate27(State27 state, Source27 source, float delta,
                                      boolean floor, Bridge27 bridge) {
        if (source.period() == 0.0f) {
            bridge.original172A580(request27(state, source, delta, -1.0f, false));
            return;
        }
        float accumulated = delta + state.remainder;
        float count = accumulated / source.period();
        if (floor) count = (float) Math.floor(count); // original imported floorf
        float consumed = count * source.period();
        state.remainder = accumulated - consumed;
        if (count > 0.0f) {
            bridge.original172A580(request27(state, source, count,
                    consumed, source.requestFlag196()));
        }
    }

    private static Request27 request27(State27 state, Source27 source, float weight, float span, boolean flag) {
        return new Request27(state.owner, source, weight, span, flag,
                state.runtimeTarget30, state.runtimeTarget20);
    }

    /** All8 original Work38 have bytes24..27=[0,0,0,1]; other profiles are not admitted. */
    public interface Bridge38 {
        int originalD6A30(int sequenceContext24);
        boolean original799720(int resolvedOwner);
        int originalSequenceEntity4c(int sequenceActor2c);
        void original63C100(int sequenceActor2c, int resolvedOwner);
        void original256F30(int sequenceActor2c);
    }

    /** Kind38 only has table+8; source duration does not defer this start callback. */
    public static void start38(int sequenceContext24, int sequenceActor2c, Bridge38 bridge) {
        if (bridge == null) throw new IllegalArgumentException("Original relation bridge required");
        int resolvedOwner = bridge.originalD6A30(sequenceContext24);
        if (!bridge.original799720(resolvedOwner)) return;
        if (bridge.originalSequenceEntity4c(sequenceActor2c) == resolvedOwner) {
            bridge.original256F30(sequenceActor2c);
        } else {
            bridge.original63C100(sequenceActor2c, resolvedOwner);
        }
    }

    /** The native registration is conditional; an uninitialized image zero is no answer. */
    public static boolean originalKind5Registration(boolean originalB1F3F0,
                                                     int actualCallerConfiguration8) {
        return originalB1F3F0 && actualCallerConfiguration8 != 0;
    }

    /** Per-instance original12byte pool entry plus explicitly queried9436 providers. */
    public interface Bridge5 {
        int allocateOriginalPoolEntry();
        void storeOriginalPoolEntry(int handle, int source24, int sequenceActor, int workIndex);
        void original344010(int handle, int selectedActor, boolean source49Attachments);
        void original3442D0(int handle, int selectedActor, boolean source49Attachments);
        void original294000(int handle);
    }

    public static final class State5 {
        private int handle = -1;
        private float remainingSeconds;
        public State5() {}
        public State5(int originalHandle18,float originalRemaining1C) {
            finite(originalRemaining1C);handle=originalHandle18;remainingSeconds=originalRemaining1C;
        }
        public int sourcePoolHandle18() { return handle; }
        public float sourceRemainingSeconds1c() { return remainingSeconds; }
    }

    /** Kind5 table+8: allocation precedes source reference validation and publication. */
    public static void start5(State5 state, Owner owner, int source24,
                              int sequenceActor, int selectedActor, boolean source49Attachments,
                              Clock clock, Bridge5 bridge) {
        start5(state,owner,source24,sequenceActor,()->selectedActor,source49Attachments,()->clock,bridge);
    }

    /** Native selected-actor lookup follows allocation/storage; the clock is read after provider publication. */
    public static void start5(State5 state, Owner owner, int source24,
                              int sequenceActor, java.util.function.IntSupplier selectedActor,
                              boolean source49Attachments, java.util.function.Supplier<Clock> actualClock,
                              Bridge5 bridge) {
        if (state == null || owner == null || selectedActor == null || actualClock == null || bridge == null) {
            throw new IllegalArgumentException("Original material Work context required");
        }
        int handle=bridge.allocateOriginalPoolEntry();
        int actor=-1;
        boolean attempted=false;
        try{
            if(handle!=-1&&source24!=-1)bridge.storeOriginalPoolEntry(handle,source24,sequenceActor,owner.workIndex());
            actor=selectedActor.getAsInt();
            attempted=true;
            bridge.original344010(handle,actor,source49Attachments);
            Clock clock=java.util.Objects.requireNonNull(actualClock.get());
            state.remainingSeconds=clock.indefinite()?-1.0f:clock.remainingSeconds();
            state.handle=handle;
        }catch(RuntimeException|Error failure){
            if(handle!=-1){
                if(attempted)try{bridge.original3442D0(handle,actor,source49Attachments);}catch(RuntimeException|Error cleanup){failure.addSuppressed(cleanup);}
                try{bridge.original294000(handle);}catch(RuntimeException|Error cleanup){failure.addSuppressed(cleanup);}
            }
            throw failure;
        }
    }

    /** Kind5 shared table+10/+18/+28: unlink only this handle, then release and invalidate. */
    public static void end5(State5 state, int selectedActor, boolean source49Attachments,
                            Bridge5 bridge) {
        if (state == null || bridge == null) {
            throw new IllegalArgumentException("Original material Work context required");
        }
        int handle=state.handle;
        if(handle==-1)return;
        state.handle=-1;
        try{bridge.original3442D0(handle,selectedActor,source49Attachments);}
        finally{bridge.original294000(handle);}
    }

    private static void require27(State27 state, Source27 source, Clock clock, Bridge27 bridge) {
        if (state == null || source == null || clock == null || bridge == null) {
            throw new IllegalArgumentException("Original admitted Work context required");
        }
    }
    private static void finite(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Finite original source input required");
    }
}
