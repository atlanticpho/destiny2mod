package com.atlanticpho.destiny2mod.ability;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** C304C0's six authored kind2 contacts, converted from BE4FA0. Unregistered. */
public final class NativeSolarChildContactMotion {
    private static final float RADIANS_TO_DEGREES = Float.intBitsToFloat(0x42652ee1);
    private static final float HIGH16_UNIT = Float.intBitsToFloat(0x37800080);
    private static final float AXIS_EPSILON = Float.intBitsToFloat(0x38d1b717);
    private static final float RANDOM_ANGLE = Float.intBitsToFloat(0x3d4ccccd);

    private NativeSolarChildContactMotion() {}

    public record Vector(float x, float y, float z) {}
    public record State(Vector target1F0, Vector target200, float targetA4) {}
    public record Result(State state, int originalRandomState, int directionIndex, float angle) {}

    /** Preserve the original float imports/instruction result at the engine bridge. */
    public interface SourceMath {
        float squareRoot(float value);
        float cosine(float value);
        float sine(float value);
    }

    /** Evaluate the frozen C304C0 9080 program at the actual caller's input. */
    @FunctionalInterface
    public interface SourceCurve {
        float scalar(int originalProgramFileOffset, float originalInput0);
    }

    /** The immutable 1026 x float3 table at current-image RVA 22B1FF0. */
    public static final class Directions {
        private final float[] xyz;

        public Directions(byte[] originalTable) {
            if (originalTable == null || originalTable.length != 1026 * 12)
                throw new IllegalArgumentException("Original 22B1FF0 direction table required");
            ByteBuffer data = ByteBuffer.wrap(originalTable).order(ByteOrder.LITTLE_ENDIAN);
            xyz = new float[1026 * 3];
            for (int i = 0; i < xyz.length; ++i) xyz[i] = data.getFloat();
        }

        private Vector get(int index) {
            return new Vector(xyz[index * 3], xyz[index * 3 + 1], xyz[index * 3 + 2]);
        }
    }

    /**
     * Call only after BDE660's dispatch/contact gates and BE4FA0's owner gates.
     * The actual six payloads have no +50/+58 overrides, +8/+C/+10 are zero,
     * and +20 is saturate(input0). The normal-remap comparison therefore keeps
     * the original contact normal. Curves +68/+A0 take contact+20 in degrees.
     * The original engine counters/events/contact continuation remain required.
     */
    public static Result contact(int payloadOffset, State state, Vector originalNormal,
                                 float originalContact20, int originalRandomState,
                                 SourceCurve curves, Directions directions, SourceMath math) {
        if (!isOwnedPayload(payloadOffset) || state == null || state.target1F0 == null
                || state.target200 == null || originalNormal == null || curves == null
                || directions == null || math == null)
            throw new IllegalArgumentException("Complete original child contact inputs required");
        float angleInput = originalContact20 * RADIANS_TO_DEGREES;
        float tangentLoss = curves.scalar(payloadOffset + 0x68, angleInput);
        float normalLoss = curves.scalar(payloadOffset + 0xa0, angleInput);
        Vector velocity = state.target1F0;
        // BE553F adds y*x first, then x*x, then z*x; no fused multiply/add.
        float projection = dotYxz(originalNormal, velocity);
        Vector normalPart = multiply(originalNormal, projection);
        Vector reflected = subtract(multiply(subtract(velocity, normalPart), 1.0f - tangentLoss),
                                    multiply(normalPart, 1.0f - normalLoss));
        float inward = dotYxz(reflected, originalNormal);
        if (inward < 0.0f) {
            // 302F9D0 is initialized to float4(2) by CRT leaf 398C0.
            reflected = subtract(reflected, multiply(originalNormal, inward * 2.0f));
        }
        Vector accumulated = add(subtract(reflected, velocity), state.target200);
        // C52590 consumes the original shared stream twice, even for a degenerate axis.
        int first = originalRandomState * 1664525 + 1013904223;
        int directionIndex = ((first >>> 16) * 1026) >>> 16;
        int second = first * 1664525 + 1013904223;
        float angle = (float) (second >>> 16) * HIGH16_UNIT;
        angle *= RANDOM_ANGLE - 0.0f;
        angle += 0.0f;
        Vector rotated = rotate(accumulated, directions.get(directionIndex), angle, math);
        // BE565D writes a float3 with w=0 to target200 only. target1F0 stays reflected.
        return new Result(new State(reflected, rotated, (1.0f - 0.0f) * state.targetA4),
                          second, directionIndex, angle);
    }

    private static boolean isOwnedPayload(int offset) {
        return offset == 8344 || offset == 9296 || offset == 12088
                || offset == 13040 || offset == 15832 || offset == 16784;
    }

    private static Vector rotate(Vector value, Vector tableDirection, float angle, SourceMath math) {
        Vector axis = cross(value, tableDirection);
        float squared = (axis.x * axis.x + axis.y * axis.y) + axis.z * axis.z;
        float length = math.squareRoot(squared);
        float absolute = Float.intBitsToFloat(Float.floatToRawIntBits(length - 0.0f) & 0x7fffffff);
        if (AXIS_EPSILON > absolute) length = 0.0f;
        else axis = multiply(axis, 1.0f / length);
        // C528DD jbe also rejects unordered/NaN after the original normalization.
        if (!(length > 0.0f)) return value;
        float cosine = math.cosine(angle);
        float sine = math.sine(angle);
        float projection = (axis.x * value.x + axis.y * value.y) + axis.z * value.z;
        projection *= 1.0f - cosine;
        Vector cross = cross(value, axis);
        return new Vector((axis.x * projection + value.x * cosine) - cross.x * sine,
                          (axis.y * projection + value.y * cosine) - cross.y * sine,
                          (axis.z * projection + value.z * cosine) - cross.z * sine);
    }

    private static float dotYxz(Vector a, Vector b) {
        return (a.y * b.y + a.x * b.x) + a.z * b.z;
    }

    private static Vector cross(Vector a, Vector b) {
        return new Vector(a.y * b.z - a.z * b.y,
                          a.z * b.x - a.x * b.z,
                          a.x * b.y - a.y * b.x);
    }

    private static Vector add(Vector a, Vector b) {
        return new Vector(a.x + b.x, a.y + b.y, a.z + b.z);
    }

    private static Vector subtract(Vector a, Vector b) {
        return new Vector(a.x - b.x, a.y - b.y, a.z - b.z);
    }

    private static Vector multiply(Vector a, float scale) {
        return new Vector(a.x * scale, a.y * scale, a.z * scale);
    }
}
