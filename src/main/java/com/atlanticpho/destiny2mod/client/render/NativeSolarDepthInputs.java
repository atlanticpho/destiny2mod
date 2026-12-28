package com.atlanticpho.destiny2mod.client.render;

import java.util.Objects;

/** Original 18E8380/18E84A0/F6B570 arithmetic; unregistered source port. */
final class NativeSolarDepthInputs {
    private static final float SOURCE_ZERO_REPLACEMENT = Float.intBitsToFloat(0x38d1b717);

    private NativeSolarDepthInputs() {}

    /** Original import 01AAFF34 -> IAT04B0481C -> CRT tanf, with float input/output. */
    @FunctionalInterface
    interface SourceTangent {
        float tanf(float radians);
    }

    record Projection(float x, float y, float z, float w) {
        float[] vector() { return new float[] {x, y, z, w}; }
    }

    record Dimensions(float width, float height, float reciprocalWidth, float reciprocalHeight) {
        float[] vector() { return new float[] {width, height, reciprocalWidth, reciprocalHeight}; }
    }

    record Dispatch(int x, int y, int z) {}

    /** All six source inputs are supplied by the camera bridge; no setting is inferred. */
    static Projection projection(float view110, float view114, float view12c,
                                 boolean view663, int sourceSetting3a75858,
                                 SourceTangent sourceTangent) {
        float tangent = Objects.requireNonNull(sourceTangent).tanf(view12c * 0.5f);
        float first = view663 ? view114 : view110;
        float second = view663 ? view110 : view114;
        // Original ucomiss handles only either sign of zero here, not negatives or NaNs.
        if (first == 0.0f) first = SOURCE_ZERO_REPLACEMENT;
        if (second == 0.0f) second = SOURCE_ZERO_REPLACEMENT;
        if (tangent == 0.0f) tangent = SOURCE_ZERO_REPLACEMENT;
        float difference = first - second;
        float product = second * first;
        return new Projection(1.0f / first, difference / product,
                1.0f / tangent, sourceSetting3a75858 == 0 ? 1.0f : 0.0f);
    }

    /** Original u16 dimensions are retained; epsilon affects reciprocal divisors only. */
    static Dimensions dimensions(int originalWidth, int originalHeight) {
        requireUnsignedShort(originalWidth);
        requireUnsignedShort(originalHeight);
        float width = (float) originalWidth;
        float height = (float) originalHeight;
        float widthDivisor = width < SOURCE_ZERO_REPLACEMENT ? SOURCE_ZERO_REPLACEMENT : width;
        float heightDivisor = height < SOURCE_ZERO_REPLACEMENT ? SOURCE_ZERO_REPLACEMENT : height;
        return new Dimensions(width, height, 1.0f / widthDivisor, 1.0f / heightDivisor);
    }

    /** Scope87 row7, written explicitly at F6B834..F6B854. */
    static float[] computeExtent(int originalWidth, int originalHeight) {
        requireUnsignedShort(originalWidth);
        requireUnsignedShort(originalHeight);
        return new float[] {0.0f, 0.0f, (float) originalWidth, (float) originalHeight};
    }

    /** Original 8x8 kernels cover 2x2 input texels per thread. */
    static Dispatch depthDispatch(int originalWidth, int originalHeight) {
        requireUnsignedShort(originalWidth);
        requireUnsignedShort(originalHeight);
        return new Dispatch((originalWidth + 15) >>> 4, (originalHeight + 15) >>> 4, 1);
    }

    private static void requireUnsignedShort(int value) {
        if (value < 0 || value > 0xffff) throw new IllegalArgumentException("Original u16 dimension required");
    }
}
