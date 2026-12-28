package com.atlanticpho.destiny2mod.ability;

/** C304C1's authored 2960 steering state and actual B7CA0/BA7B0 paths.
 * No registration, engine execution, or fabricated target/clock provider. */
public final class NativeSolarChildSteering {
    private static final float TURN_RATE = Float.intBitsToFloat(0x3f32b8c2);
    private static final float EPSILON = Float.intBitsToFloat(0x38d1b717);
    private static final float SQUARED_EPSILON = Float.intBitsToFloat(0x322bcc76);
    private static final float AXIS_GATE = Float.intBitsToFloat(0x3c23d70a);
    private static final float RECENT_CONTACT = Float.intBitsToFloat(0x3dcd013b);
    private static final Vector ZERO = new Vector(0, 0, 0);

    private NativeSolarChildSteering() {}

    /** 446FE0, with 32AF458 initialized from28800seconds by3DB40/10D22E0. */
    public static float periodicSeconds(long original141B2A0Ticks) {
        long remainder = Long.remainderUnsigned(original141B2A0Ticks, 19_388_160_000L);
        return (float) remainder / 673200.0f;
    }

    public record Vector(float x, float y, float z) {}

    public interface SourceMath {
        float reciprocalSqrtEstimate(float value);
        float arcCosine(float value);
        float sine(float value);
        float cosine(float value);
    }

    public interface Publication {
        void clearOriginalTarget();
        void selectOriginalTarget(int actor);
        void markOwnerChanged();
    }

    public static final class State {
        private int mode16E = 3;
        private int mode100;
        private Vector point110 = ZERO, previous120 = ZERO;
        private boolean remembered16C, seen16D;
        private float multiplier158 = 1.0f, age15C, active160, distance164, strength168;

        public int mode() { return mode16E; }
        public float age() { return age15C; }
        public float activeAge() { return active160; }
        public float distance() { return distance164; }
        public float strength() { return strength168; }
        public Vector aimPoint() { return point110; }

        /** B9930 optional creation metadata. A null metadata row leaves the
         * serialized mode3 and source zero position. The original target
         * identity itself is provided by the actor bridge. */
        public State(Creation metadata) {
            if (metadata != null) {
                multiplier158 *= metadata.scale10;
                remembered16C = metadata.remembered50;
                previous120 = metadata.point40;
                if (metadata.disable14) { mode16E = 0; mode100 = 0; }
            }
        }

        public void target(int actor, boolean authority, boolean ownerValid, Publication publication) {
            if (!authority) return;
            mode16E = 5;
            mode100 = 0;
            publication.clearOriginalTarget();
            if (ownerValid) publication.markOwnerChanged();
            publication.selectOriginalTarget(actor);
            if (ownerValid) publication.markOwnerChanged();
        }

        public void release(boolean authority, boolean ownerValid, Publication publication) {
            if (!authority || mode16E != 4 && mode16E != 5) return;
            if (mode16E == 5) {
                publication.clearOriginalTarget();
                if (ownerValid) publication.markOwnerChanged();
            }
            mode16E = 3;
            mode100 = 0;
            if (ownerValid) publication.markOwnerChanged();
        }

        public void clear(boolean authority, boolean ownerValid, Publication publication) {
            if (!authority) return;
            mode16E = 0;
            mode100 = 0;
            publication.clearOriginalTarget();
            if (ownerValid) publication.markOwnerChanged();
        }
    }

    public record Creation(float scale10, boolean disable14, Vector point40, boolean remembered50) {}

    /** Actual per-step actor/scene inputs. Forward is the original transform's
     * X axis. clock446FE0 is the original periodic clock converted to seconds;
     * it is not elapsed lifetime or an assumed Minecraft frame delta. */
    public record Frame(float delta, float clock446FE0, Vector position, Vector forward,
                        Vector velocity, Vector resolvedTargetPoint,
                        boolean targetB7BC0, boolean target1743860,
                        boolean authority, boolean ownerValid, boolean ownerBDB2F0,
                        boolean ownerBE3ED0, Float recentContactElapsed,
                        Vector recentContactNormal) {}

    /** BA7B0's owner-coupled update. Original def49/4A are both1; def48,
     * optional158/160, lead1D0 and near1D4 are all authored zero. */
    public static Vector ownerStep(State s, Frame f, SourceMath math, Publication publication) {
        require(s, f, math, publication);
        boolean valid = f.targetB7BC0;
        if (f.authority) {
            boolean clear = s.mode16E != 0 && (f.ownerBDB2F0 || valid && f.target1743860);
            if (valid) s.seen16D = true;
            if (clear) { s.clear(true, f.ownerValid, publication); valid = false; }
            else if (!valid) {
                if (s.mode16E == 3 && !s.seen16D && s.remembered16C) {
                    s.point110 = s.previous120;
                    s.mode100 = 1;
                    s.mode16E = 1; // BA9BC B8BA0 first writes2; caller then writes1.
                    if (f.ownerValid) publication.markOwnerChanged();
                }
            } else if (s.mode16E < 3) {
                s.mode16E = 3;
                s.mode100 = 0;
                if (f.ownerValid) publication.markOwnerChanged();
            }
        }
        updatePoint(s, f, valid);
        if (valid) { s.previous120 = s.point110; s.remembered16C = true; }
        return finish(s, f, valid, true, math);
    }

    /** B7CA0's external-motion update has no BA7B0 target-memory promotion. */
    public static Vector externalStep(State s, Frame f, SourceMath math, Publication publication) {
        require(s, f, math, publication);
        boolean valid = f.targetB7BC0;
        if (f.authority && s.mode16E != 0 && valid && f.target1743860) {
            s.clear(true, f.ownerValid, publication);
            valid = false;
        }
        updatePoint(s, f, valid);
        return finish(s, f, valid, false, math);
    }

    private static void updatePoint(State s, Frame f, boolean valid) {
        if (valid) s.point110 = f.resolvedTargetPoint;
        else if (!holdsPoint(s.mode16E)) s.point110 = add(f.position, multiply(f.forward, 10.0f));
    }

    private static Vector finish(State s, Frame f, boolean valid, boolean ownerPath, SourceMath math) {
        s.distance164 = valid || holdsPoint(s.mode16E)
                ? length(subtract(s.point110, f.position), math) : 0.0f;
        // Three actual curves are const1; the fourth is saturate(input0), and
        // B7F9E/BAC3A writes original446FE0 to that caller's input0.
        s.strength168 = 1.0f * 1.0f * saturate(f.clock446FE0);
        if (s.mode16E == 0) return f.velocity;
        if (valid || s.active160 > 0.0f || holdsPoint(s.mode16E)) s.active160 += f.delta;
        s.age15C += f.delta;
        if (!(valid || holdsPoint(s.mode16E)) || ownerPath && f.ownerBE3ED0) return f.velocity;
        return steer(s, f, ownerPath, math);
    }

    private static Vector steer(State s, Frame f, boolean ownerPath, SourceMath math) {
        Vector desired = normalize(subtract(s.point110, f.position), math);
        Vector unitVelocity = normalize(f.velocity, math);
        // B9B40 normalizes the already-normalized desired input once again.
        Vector normalizedDesired = normalize(desired, math);
        float dot = dot(unitVelocity, normalizedDesired);
        // Actual def48 bit1=0: steering requires a strictly positive dot.
        if (!(dot > 0.0f)) return f.velocity;
        float absoluteDot = max(dot, dot * -1.0f);
        float delta = absoluteDot == 1.0f ? 0.0f : absoluteDot - 1.0f;
        Vector axis;
        if (max(0.0f - delta, delta) <= EPSILON || dot < -0.99f) {
            Vector tangent = new Vector(0.0f - desired.y, desired.x, 0.0f);
            if (dot(tangent, tangent) <= SQUARED_EPSILON) tangent = new Vector(1, 0, 0);
            axis = normalize(cross(desired, tangent), math); // 22CA90/22BBA0
        } else axis = normalize(cross(f.velocity, desired), math);
        if (!(dot(axis, axis) > AXIS_GATE)) return f.velocity;
        if (dot(f.velocity, f.velocity) <= SQUARED_EPSILON
                || dot(desired, desired) <= SQUARED_EPSILON) return f.velocity;
        float maxAngle = TURN_RATE * s.multiplier158;
        maxAngle *= s.strength168;
        maxAngle *= 1.0f; // actual +60 curve is const1 when its source gate is nonzero
        maxAngle *= f.delta;
        float cosineInput = dot(normalize(f.velocity, math), normalize(desired, math));
        if (!(cosineInput - (-1.0f) >= 0.0f)) cosineInput = -1.0f;
        if (cosineInput - 1.0f >= 0.0f) cosineInput = 1.0f;
        float angle = min(math.arcCosine(cosineInput), maxAngle);
        float cosine = math.cosine(angle), sine = math.sine(angle);
        float projection = dot(axis, f.velocity);
        // 1042620 multiplies (1-cos) by axis before the projection multiply.
        Vector along = multiply(multiply(axis, 1.0f - cosine), projection);
        Vector out = subtract(add(along, multiply(f.velocity, cosine)),
                              multiply(cross(f.velocity, axis), sine));
        // External B7CA0 passes an invalid timestamp; owner BA7B0 passes its
        // actual last-contact timestamp and normal. Reflection lasts .1001s.
        if (ownerPath && f.recentContactElapsed != null && RECENT_CONTACT > f.recentContactElapsed) {
            if (f.recentContactNormal == null)
                throw new IllegalArgumentException("Original recent contact normal required");
            float inward = min(dot(out, f.recentContactNormal), 0.0f);
            out = subtract(out, multiply(multiply(f.recentContactNormal, inward), 2.0f));
        }
        return out;
    }

    private static boolean holdsPoint(int mode) { return mode == 1 || mode == 2 || mode == 4; }
    private static float saturate(float x) { return min(max(x, 0.0f), 1.0f); }
    private static float min(float a, float b) { return a < b ? a : b; }
    private static float max(float a, float b) { return a > b ? a : b; }
    private static float reciprocal(float square, SourceMath math) {
        float estimate = math.reciprocalSqrtEstimate(square);
        float halfSquare = 0.5f * square;
        float result = (0.5f - (estimate * estimate) * halfSquare) * estimate + estimate;
        return Float.isNaN(result) ? estimate : result;
    }
    private static Vector normalize(Vector value, SourceMath math) {
        float reciprocal = reciprocal(dot(value, value), math);
        return reciprocal == Float.POSITIVE_INFINITY ? ZERO : multiply(value, reciprocal);
    }
    private static float length(Vector value, SourceMath math) {
        float square = dot(value, value), reciprocal = reciprocal(square, math);
        return reciprocal == Float.POSITIVE_INFINITY ? 0.0f : reciprocal * square;
    }
    private static float dot(Vector a, Vector b) { return (a.y * b.y + a.x * b.x) + a.z * b.z; }
    private static Vector cross(Vector a, Vector b) {
        return new Vector(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x);
    }
    private static Vector add(Vector a, Vector b) { return new Vector(a.x + b.x, a.y + b.y, a.z + b.z); }
    private static Vector subtract(Vector a, Vector b) { return new Vector(a.x - b.x, a.y - b.y, a.z - b.z); }
    private static Vector multiply(Vector a, float k) { return new Vector(a.x * k, a.y * k, a.z * k); }
    private static void require(State s, Frame f, SourceMath math, Publication publication) {
        if (s == null || f == null || math == null || publication == null || f.position == null
                || f.forward == null || f.velocity == null || f.targetB7BC0 && f.resolvedTargetPoint == null)
            throw new IllegalArgumentException("Complete original steering state and actor inputs required");
    }
}
