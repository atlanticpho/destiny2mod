package com.atlanticpho.destiny2mod.ability;

import java.util.Objects;

/** Original C31069/C31163 4020 timer and removal branches. Unregistered.
 * The caller runs the original component frame work before tickTimers, and
 * supplies the actual actor state and 5EA770 configuration rather than zeros. */
public final class NativeSolarChildEntityLifecycle {
    public static final int C31069 = 0x80C31069, C31163 = 0x80C31163;
    private static final float EPSILON = Float.intBitsToFloat(0x38D1B717);

    public record Configuration(float timer0, float timer4, float timer8) {}
    public record Rule(boolean byte40, boolean byte42, float value44) {}
    public record Position(float x, float y, float z) {}

    public static final class State {
        public final int componentTag;
        public float timer954, timer958, strength470;
        public int flags494, selectedRule928, mode4A6;
        public boolean linked950;
        /** Preserves the actual 68-byte 16EAAF0 context copied to 364..3A4. */
        public byte[] context364;

        public State(int componentTag, float timer954, float timer958,
                     float strength470, int flags494, int selectedRule928,
                     int mode4A6, boolean linked950, byte[] context364) {
            requireTag(componentTag);
            this.componentTag = componentTag;
            this.timer954 = timer954; this.timer958 = timer958;
            this.strength470 = strength470; this.flags494 = flags494;
            this.selectedRule928 = selectedRule928; this.mode4A6 = mode4A6;
            this.linked950 = linked950;
            if (context364.length != 68) throw new IllegalArgumentException("Original context is 68 bytes");
            this.context364 = context364.clone();
        }
    }

    public interface Scene {
        /** Original ED10A0: -1 selects definition+688, otherwise the selected
         * 3FEB rule in definition+678. Source selection is not actor authority. */
        Rule selectedRule(State state);
        /** Original 5EA770 at decoded scene configuration+1BF8. */
        Configuration configuration();
        boolean authorityBit(State state);
        boolean actor2CValid(State state);
        Position actorPosition63AE20(State state);
        /** Original 16EAAF0 result, not a reconstructed zero context. */
        byte[] copyContext16EAAF0(Object actualEvent);
        void dirtyActor79BBD0(State state);
        /** Original definition+300 typed accessor ->1440330->DF760(mode3,true). */
        void publishDefinition300(State state);
        /** Original 14110C0(actor, actual component definition+2E0, true). */
        void timer954Expired(State state);
        /** Original 1721460 context -> ECFDF0(context364,0,-1), when the
         * definition contains its required40B2 action. Neither frozen source
         * contains that action; NativeSolarChildAdmission closes this branch. */
        void timer958ExpiredAuthoritative(State state);
        /** Original 7A0970 /637680(actor2C)/79BE50 removal transaction. */
        void timer958ExpiredReplica(State state);
        boolean actor0D6990(State state);
        /** ED2220(actual parent8E0,actor24), then ED1A00(self). */
        void detachParentAndSelf(State state);
        /** Original entity-generation bit clearing in 32E4F40. */
        void clearRemovalBit(State state);
        void release7D5180(State state);
    }

    private final Scene scene;
    public NativeSolarChildEntityLifecycle(Scene scene) { this.scene = Objects.requireNonNull(scene); }

    public static Rule sourceDefaultRule(int tag) {
        requireTag(tag);
        return new Rule(false, false, 100.0f);
    }

    /** ED81A0: +208 is a multiplier. It is not either of the timers. */
    public static void initializeSelectedFields(State state, float actualCreationOverride20) {
        state.timer958 = 0.0f;
        state.linked950 = false;
        state.selectedRule928 = -1;
        state.strength470 = 100.0f;
        if (actualCreationOverride20 > 0.0f) {
            state.strength470 = actualCreationOverride20;
            state.flags494 |= 0x10;
        }
    }

    /** ED4190 keeps rule selection and publication in the original order. */
    public void arm954(State state) {
        Rule rule = scene.selectedRule(state);
        Configuration config = scene.configuration();
        state.timer954 = rule.byte42 && rule.value44 >= 100.0f && rule.byte40
                ? config.timer4 : config.timer0;
        scene.publishDefinition300(state);
    }

    /** ED7990. */
    public void arm958(State state) {
        state.timer958 = scene.configuration().timer8;
        scene.publishDefinition300(state);
    }

    /** ED2550: squared XYZ distance strictly less than the original 100. */
    public boolean arm958Nearby(State state, Position eventPosition, Object actualEvent) {
        if (!scene.authorityBit(state) || (state.flags494 & 9) != 0
                || scene.selectedRule(state).byte40) return false;
        Position actor = scene.actorPosition63AE20(state);
        float x = actor.x-eventPosition.x, y = actor.y-eventPosition.y, z = actor.z-eventPosition.z;
        float distance2 = (y*y+x*x)+z*z;
        if (!(distance2 < 100.0f)) return false;
        byte[] context = scene.copyContext16EAAF0(actualEvent);
        if (context.length != 68) throw new IllegalArgumentException("Original context is 68 bytes");
        state.context364 = context.clone();
        state.mode4A6 = 2;
        if (scene.actor2CValid(state)) scene.dirtyActor79BBD0(state);
        arm958(state);
        return true;
    }

    /** ED6337..ED642C, after actual ED5330 component-frame work.
     * COMISS unordered values take the same branch as the original instruction;
     * MAXSS selects positive zero for a NaN subtraction or either zero sign. */
    public boolean tickTimers(State state, float actualContextDelta8, boolean previousChanged) {
        boolean changed = previousChanged;
        if (!(EPSILON > state.timer954)) {
            state.timer954 = maxWithPositiveZero(state.timer954-actualContextDelta8);
            changed = true;
            if (state.timer954 < EPSILON) scene.timer954Expired(state);
        }
        if (EPSILON > state.timer958) return changed;
        state.timer958 = maxWithPositiveZero(state.timer958-actualContextDelta8);
        if (state.timer958 < EPSILON) {
            if (scene.authorityBit(state)) {
                if ((state.flags494 & 9) == 0
                        && NativeSolarChildAdmission.hasExpirySpawnAction(state.componentTag))
                    scene.timer958ExpiredAuthoritative(state);
            } else {
                scene.timer958ExpiredReplica(state);
                state.timer958 = 0.0f;
            }
        }
        return true;
    }

    /** ED5330 for these two frozen source definitions. Definition+230 contains
     * no optional payload (1722070 returns null); source runtime+8D8 is null,
     * so ED5393 proceeds directly to ED6337. This entry is for the original
     * source configuration, before any external component replacement. */
    public boolean tickSourceFrame(State state, float actualContextDelta8) {
        return tickTimers(state,actualContextDelta8,false);
    }

    /** ED7BF0 cleanup; validity, linkage and the optional release flag differ. */
    public void cleanup(State state) {
        if (scene.actor0D6990(state)) {
            if (state.linked950) scene.detachParentAndSelf(state);
        } else scene.clearRemovalBit(state);
        if ((state.flags494 & 0x20) != 0) scene.release7D5180(state);
    }

    private static float maxWithPositiveZero(float value) { return value > 0.0f ? value : 0.0f; }
    private static void requireTag(int tag) {
        if (tag != C31069 && tag != C31163) throw new IllegalArgumentException("Unbound original component");
    }
}
