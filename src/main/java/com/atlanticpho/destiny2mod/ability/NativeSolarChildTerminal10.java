package com.atlanticpho.destiny2mod.ability;

/** C304C0's three authored kind10 payloads and BD6D80 continuation. Unregistered. */
public final class NativeSolarChildTerminal10 {
    private static final float EPSILON = Float.intBitsToFloat(0x38d1b717);
    private static final float NUDGE = (0.1f * 0.25f) + 0.01f;
    public record Vector(float x, float y, float z) {}

    public interface SourceMath { float reciprocalSqrtEstimate(float square); }

    public interface Scene {
        /** Publish original definition4E8 with true after the count write. */
        void publishCount();
        /** Native 0/8 call BF47A0; 1/10 at target115=2 write the contact IDs.
         * The bridge supplies those actual collider/actor identities. */
        void bindOriginalContact(int nativeColliderKind);
        void dispatchOriginalContact(int mode, int sourcePayload18);
        /** BC000(2), followed by original target lifecycle processing. */
        void requestOriginalTermination();
    }

    public static final class State {
        public int count134, max138;
        public float factor13C, remaining140;
        public Vector motion200, displacement210;
        public byte contactMode115, terminalC0, terminalC1, terminalC2;
        public boolean flag358Bit1;
        public boolean clearTerminalD0E0;

        /** Values are the actual target record, not a new source default. */
        public State(int count134, int max138, float factor13C, float remaining140,
                     Vector motion200, Vector displacement210, byte contactMode115,
                     byte terminalC0, byte terminalC1, byte terminalC2, boolean flag358Bit1) {
            this.count134 = count134; this.max138 = max138;
            this.factor13C = factor13C; this.remaining140 = remaining140;
            this.motion200 = motion200; this.displacement210 = displacement210;
            this.contactMode115 = contactMode115; this.terminalC0 = terminalC0;
            this.terminalC1 = terminalC1; this.terminalC2 = terminalC2;
            this.flag358Bit1 = flag358Bit1;
        }
    }

    private NativeSolarChildTerminal10() {}

    public static void contact(State state, int sourceGroupOffset, int actualColliderKind,
                               int actualOwnerCountCap1B8, Vector originalForwardX,
                               float contact28, SourceMath math, Scene scene) {
        if (state == null || math == null || scene == null || originalForwardX == null
                || state.motion200 == null || state.displacement210 == null)
            throw new IllegalArgumentException("Complete original kind10 state required");
        int increment = switch (sourceGroupOffset) {
            case 6144 -> 0;
            case 6240, 6336 -> 1;
            default -> throw new IllegalArgumentException("Unknown original kind10 source group");
        };
        int count = state.count134 + increment;
        state.count134 = count > 31 ? 31 : count;
        scene.publishCount();
        if (!(actualColliderKind == 0 || actualColliderKind == 1 || actualColliderKind == 8
                || actualColliderKind == 10)
                || actualOwnerCountCap1B8 != 0 && state.count134 > actualOwnerCountCap1B8) {
            scene.requestOriginalTermination();
            byte requested = (byte) (state.flag358Bit1 ? 2 : 1);
            if (state.terminalC0 < requested) {
                state.terminalC0 = requested;
                state.terminalC1 = 3;
                state.terminalC2 = 0;
                state.clearTerminalD0E0 = true;
            }
            return;
        }
        if (state.max138 <= 0) state.max138 = 0; // all actual payload+C=0
        if (actualColliderKind == 0 || actualColliderKind == 8 || state.contactMode115 == 2)
            scene.bindOriginalContact(actualColliderKind);
        float reciprocal = reciprocal(state.motion200, math);
        float length = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : 1.0f / reciprocal;
        Vector direction = reciprocal == Float.POSITIVE_INFINITY ? new Vector(0, 0, 0)
                : multiply(state.motion200, reciprocal);
        if (!(EPSILON < length)) direction = originalForwardX;
        else state.remaining140 -= NUDGE / (length * state.factor13C);
        state.displacement210 = add(state.displacement210, multiply(direction, NUDGE));
        // 13EB0B0's decomposed outputs are scratch-only here. BD73A8 copies the
        // original target1F0 back unchanged (XYZ, w=0); it does not reflect it.
        // Payload4/8=0 skip both random branches, but native renormalizes 200.
        reciprocal = reciprocal(state.motion200, math);
        length = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : 1.0f / reciprocal;
        direction = reciprocal == Float.POSITIVE_INFINITY ? new Vector(0, 0, 0)
                : multiply(state.motion200, reciprocal);
        state.motion200 = multiply(direction, length);
        // BD756F compares immutable 2192028=.75, not a zero-filled global.
        if (contact28 > 0.75f) scene.dispatchOriginalContact(2, -1);
    }

    private static float reciprocal(Vector v, SourceMath math) {
        float square = (v.y * v.y + v.x * v.x) + v.z * v.z;
        float estimate = math.reciprocalSqrtEstimate(square);
        float corrected = (0.5f - (estimate * estimate) * (0.5f * square)) * estimate + estimate;
        return Float.isNaN(corrected) ? estimate : corrected;
    }
    private static Vector add(Vector a, Vector b) { return new Vector(a.x + b.x, a.y + b.y, a.z + b.z); }
    private static Vector multiply(Vector v, float n) { return new Vector(v.x * n, v.y * n, v.z * n); }
}
