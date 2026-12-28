package com.atlanticpho.destiny2mod.ability;

import java.util.List;
import java.util.Objects;
import java.util.function.IntPredicate;

/** C304C9 contact controller, in original reverse terminal order. Unregistered.
 * Scene methods represent actor queries/publication, never a guessed provider.
 * Target creation and owner-frame scheduling use the separate 2DCC lifecycle. */
public final class NativeSolarChildController {
    public interface SourceMath extends NativeSolarChildContactMotion.SourceMath,
            NativeSolarChildTerminal10.SourceMath, NativeSolarChildSteering.SourceMath {}

    public static final class Target {
        public final NativeSolarTargetClock.Target clock;
        public NativeSolarChildContactMotion.Vector velocity1F0, motion200, displacement210;
        public float scaleA4, factor13C, remaining140;
        public int count124, count128, max138;
        public byte consecutive12C, contactMode115;
        public long contactTimestamp118;
        public boolean flag358Bit1;

        /** All fields come from the actual initialized target record. */
        public Target(NativeSolarTargetClock.Target clock,
                      NativeSolarChildContactMotion.Vector velocity1F0,
                      NativeSolarChildContactMotion.Vector motion200,
                      NativeSolarChildContactMotion.Vector displacement210,
                      float scaleA4, float factor13C, float remaining140,
                      int count124, int count128, int max138, byte consecutive12C,
                      byte contactMode115, long contactTimestamp118, boolean flag358Bit1) {
            this.clock = Objects.requireNonNull(clock);
            this.velocity1F0 = Objects.requireNonNull(velocity1F0);
            this.motion200 = Objects.requireNonNull(motion200);
            this.displacement210 = Objects.requireNonNull(displacement210);
            this.scaleA4 = scaleA4; this.factor13C = factor13C; this.remaining140 = remaining140;
            this.count124 = count124; this.count128 = count128; this.max138 = max138;
            this.consecutive12C = consecutive12C; this.contactMode115 = contactMode115;
            this.contactTimestamp118 = contactTimestamp118; this.flag358Bit1 = flag358Bit1;
        }
    }

    public record Contact(int dispatchFlags, boolean contact14, int colliderKind,
                          NativeSolarChildContactMotion.Vector normal,
                          NativeSolarChildContactMotion.Vector originalForwardX,
                          float angle20, float contact28, long original181B60Timestamp,
                          boolean sameOriginalOwnerPosition,
                          float underlyingContact18, boolean original1814CF0,
                          int ownerCap1B8, int ownerCap1BC) {}

    public interface Scene {
        /** BD3950 receives every actual terminal9 before kind2/10/0. Its
         * original resource/receiver/aggregation route must be retained. */
        void terminal9(Target target, Contact contact, int actionOffset, int componentTag);
        void publishDefinition(Target target, int definitionOffset);
        void bindContact(Target target, Contact contact);
        /** BDA4A0 with original contact geometry and explicit source mode. */
        void dispatchContact(Target target, Contact contact, int mode, int payload18);
        /** BE57DE resolves material/geometry and calls BDA4A0 with mode4. */
        void dispatchKind2Contact(Target target, Contact contact);
        /** BC000(2) for the active original dispatch context. */
        void requestDispatchTermination(Target target);
        /** Actual BDE040 owner lifecycle request. */
        void requestOwnerTermination();
        /** BE583F..BE592D: query the original owner interface before publication. */
        void publishOriginalMotionInterface(Target target);
    }

    /** The original random stream is shared with the enclosing skill. */
    public interface RandomStream { int state(); void state(int value); }

    private final List<Target> targets;
    private final NativeSolarChildContactMotion.SourceCurve curves;
    private final NativeSolarChildContactMotion.Directions directions;
    private final SourceMath math;
    private final RandomStream random;
    private final Scene scene;

    public NativeSolarChildController(List<Target> actualOwnerTargets,
                                     NativeSolarChildContactMotion.SourceCurve curves,
                                     NativeSolarChildContactMotion.Directions directions,
                                     SourceMath math, RandomStream random, Scene scene) {
        targets = Objects.requireNonNull(actualOwnerTargets);
        this.curves = Objects.requireNonNull(curves);
        this.directions = Objects.requireNonNull(directions);
        this.math = Objects.requireNonNull(math);
        this.random = Objects.requireNonNull(random);
        this.scene = Objects.requireNonNull(scene);
    }

    /** BDF300 default branch after actual modifier/override groups declined.
     * completeActionPredicate includes all BD6290 gates, not just word28. */
    public boolean contact(Target target, Contact contact, IntPredicate actualTypeAncestry,
                           IntPredicate completeActionPredicate) {
        Objects.requireNonNull(target); Objects.requireNonNull(contact);
        NativeSolarChildTargetSource.Action action = NativeSolarChildTargetSource.select(
                Objects.requireNonNull(actualTypeAncestry), Objects.requireNonNull(completeActionPredicate));
        if (action == null) return false;
        int group = group(action.sourceOffset());
        for (int kind : action.reverseTerminalKinds()) {
            switch (kind) {
                case 9 -> scene.terminal9(target, contact, action.sourceOffset(),
                        NativeSolarChildTargetSource.TERMINAL_9_FALLBACK);
                case 2 -> {
                    if (NativeSolarChildTargetSource.terminal2Admitted(contact.dispatchFlags, contact.contact14))
                        terminal2(target, contact, payload2(action.sourceOffset()));
                }
                case 10 -> terminal10(target, contact, group);
                case 0 -> {
                    Float limit = NativeSolarChildTargetSource.terminal0EveryTarget108(group);
                    if (limit != null) {
                        for (Target other : targets) other.clock.limit108 = limit;
                        target.clock.age104 = 0.0f;
                    }
                    scene.requestOwnerTermination();
                }
                default -> throw new IllegalStateException("Unbound original child terminal kind");
            }
        }
        return true;
    }

    private void terminal2(Target target, Contact c, int payload) {
        NativeSolarTargetClock.Target t = target.clock;
        t.flags160 &= ~(1 << 24);
        // BE5031: cap rejection precedes all counters, timestamps and movement.
        if (c.ownerCap1BC != 0 && t.count120 >= c.ownerCap1BC) return;
        int previous = t.count120;
        target.contactTimestamp118 = c.original181B60Timestamp;
        target.consecutive12C++;
        target.count128 = 0;
        if (target.consecutive12C == 1 || !c.sameOriginalOwnerPosition) {
            int incremented = t.count120 + 1; // all six payload0=1
            t.count120 = incremented > 255 ? 255 : incremented;
            scene.publishDefinition(target, 0x470);
        }
        // BE5152 literal218E8F0=.3; BE576B literal2192028=.75 below.
        if (c.underlyingContact18 > 0.3f && c.original1814CF0) {
            int incremented = target.count124 + 1;
            target.count124 = incremented > 255 ? 255 : incremented;
        }
        scene.publishDefinition(target, 0x510);
        scene.publishDefinition(target, 0x538);
        if (previous == 0 && t.count120 > 0) scene.publishDefinition(target, 0x498);
        if (c.ownerCap1BC != 0 && t.count120 >= c.ownerCap1BC) {
            scene.requestDispatchTermination(target);
            terminate(target);
            return;
        }
        NativeSolarChildContactMotion.Result result = NativeSolarChildContactMotion.contact(payload,
                new NativeSolarChildContactMotion.State(target.velocity1F0, target.motion200, target.scaleA4),
                c.normal, c.angle20, random.state(), curves, directions, math);
        target.velocity1F0 = result.state().target1F0();
        target.motion200 = result.state().target200();
        target.scaleA4 = result.state().targetA4();
        random.state(result.originalRandomState());
        if (c.contact28 > 0.75f) scene.dispatchKind2Contact(target, c);
        scene.publishOriginalMotionInterface(target);
    }

    private void terminal10(Target target, Contact c, int group) {
        NativeSolarTargetClock.Target t = target.clock;
        var state = new NativeSolarChildTerminal10.State(t.count134, target.max138,
                target.factor13C, target.remaining140, vector10(target.motion200), vector10(target.displacement210),
                target.contactMode115, t.pendingC0, t.pendingC1, t.overrideC2, target.flag358Bit1);
        NativeSolarChildTerminal10.contact(state, group, c.colliderKind, c.ownerCap1B8,
                vector10(c.originalForwardX), c.contact28, math, new NativeSolarChildTerminal10.Scene() {
                    public void publishCount() {
                        t.count134 = state.count134;
                        scene.publishDefinition(target, 0x4e8);
                    }
                    public void bindOriginalContact(int kind) { scene.bindContact(target, c); }
                    public void dispatchOriginalContact(int mode, int payload18) {
                        copyTerminal10State(target, state);
                        scene.dispatchContact(target, c, mode, payload18);
                    }
                    public void requestOriginalTermination() { scene.requestDispatchTermination(target); }
                });
        copyTerminal10State(target, state);
    }

    private static void copyTerminal10State(Target target, NativeSolarChildTerminal10.State state) {
        NativeSolarTargetClock.Target t = target.clock;
        t.count134 = state.count134; target.max138 = state.max138;
        target.remaining140 = state.remaining140;
        target.motion200 = vector2(state.motion200); target.displacement210 = vector2(state.displacement210);
        t.pendingC0 = state.terminalC0; t.pendingC1 = state.terminalC1; t.overrideC2 = state.terminalC2;
        if (state.clearTerminalD0E0) clearPayload(t);
    }

    private static void terminate(Target target) {
        byte requested = (byte) (target.flag358Bit1 ? 2 : 1);
        if (target.clock.pendingC0 < requested) {
            target.clock.pendingC0 = requested; target.clock.pendingC1 = 3; target.clock.overrideC2 = 0;
            clearPayload(target.clock);
        }
    }
    private static void clearPayload(NativeSolarTargetClock.Target t) {
        t.payloadD0 = t.payloadD8 = t.payloadE0 = t.payloadE8 = 0L;
    }
    private static int group(int action) {
        return switch (action) {
            case 6512, 7064, 7616 -> 6144;
            case 10256, 10808, 11360 -> 6240;
            case 14000, 14552, 15104 -> 6336;
            default -> throw new IllegalArgumentException("Unknown original child action");
        };
    }
    private static int payload2(int action) {
        return switch (action) {
            case 6512 -> 8344; case 7064 -> 9296;
            case 10256 -> 12088; case 10808 -> 13040;
            case 14000 -> 15832; case 14552 -> 16784;
            default -> throw new IllegalArgumentException("Child action has no kind2 payload");
        };
    }
    private static NativeSolarChildTerminal10.Vector vector10(NativeSolarChildContactMotion.Vector v) {
        return new NativeSolarChildTerminal10.Vector(v.x(), v.y(), v.z());
    }
    private static NativeSolarChildContactMotion.Vector vector2(NativeSolarChildTerminal10.Vector v) {
        return new NativeSolarChildContactMotion.Vector(v.x(), v.y(), v.z());
    }
}
