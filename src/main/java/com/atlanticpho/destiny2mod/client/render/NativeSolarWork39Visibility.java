package com.atlanticpho.destiny2mod.client.render;

/** Original1FF8C0 state update, using actual asynchronous sample-query receipts. */
final class NativeSolarWork39Visibility {
    static final int CAPACITY = 1024;
    private final float[] visibility = new float[CAPACITY];
    private final int[] lastSamples = new int[CAPACITY];

    interface SourceSquareRoot {
        /** SSE sqrtss for ordered nonnegative input; original float CRT sqrtf otherwise. */
        float squareRoot(float value);
    }

    /** Ready is retained source flag2, including frames without a newly completed GPU query. */
    record QueryReceipt(boolean originalResultReady, int originalUnsignedSamples,
                        int originalUnsignedExpectedSamples) {}

    /**
     * Original1EFCF0 explicitly clears both arrays; new instances start at zero.
     * sourceIndex is the source resource-pool index fromE792E0, not an entity id.
     * threshold is source297A118; resource flagsC/D are both true in ownedAD20.
     */
    float update(int sourceIndex, QueryReceipt query, float sourceThreshold,
                 boolean scene40656, boolean resourceFlagC, boolean resourceFlagD,
                 SourceSquareRoot math) {
        requireIndex(sourceIndex);
        if (query == null || math == null) throw new IllegalArgumentException("Source query inputs required");
        int actualSamples = 0;
        if (query.originalResultReady) {
            actualSamples = query.originalUnsignedSamples;
            lastSamples[sourceIndex] = actualSamples;
        }
        float target = 0.0f;
        boolean unavailableBlendFlag = true;
        if (query.originalUnsignedExpectedSamples != 0) {
            float numerator = (float) Integer.toUnsignedLong(actualSamples);
            float denominator = (float) Integer.toUnsignedLong(query.originalUnsignedExpectedSamples);
            float fraction = numerator / denominator;
            fraction -= 1.0f - sourceThreshold;
            fraction /= sourceThreshold;
            fraction = clamp(fraction);
            if (!resourceFlagC) fraction = 1.0f;
            float lower = Float.intBitsToFloat(0xbc23d70a);
            float upper = Float.intBitsToFloat(0x3f8147ae);
            target = clamp((upper - lower) * fraction + lower);
            unavailableBlendFlag = resourceFlagD;
        }
        float previousComplement;
        if (query.originalResultReady) previousComplement = 1.0f - visibility[sourceIndex];
        else if (scene40656 && !unavailableBlendFlag) previousComplement = 0.0f;
        else previousComplement = 1.0f;
        float previous = math.squareRoot(previousComplement);
        float desired = math.squareRoot(1.0f - target);
        float lower = previous - Float.intBitsToFloat(0x3da3d70a);
        float upper = previous + Float.intBitsToFloat(0x3da3d70a);
        if (!(desired - lower >= 0.0f)) desired = lower;
        if (!(desired - upper >= 0.0f)) upper = desired;
        visibility[sourceIndex] = 1.0f - upper * upper;
        return visibility[sourceIndex];
    }

    float current(int sourceIndex) { requireIndex(sourceIndex); return visibility[sourceIndex]; }
    int lastOriginalUnsignedSamples(int sourceIndex) { requireIndex(sourceIndex); return lastSamples[sourceIndex]; }

    /** MC allocation reuse must not inherit another cast's occlusion history. */
    void retireMcEffect(int sourceIndex) {
        requireIndex(sourceIndex);visibility[sourceIndex]=0.0f;lastSamples[sourceIndex]=0;
    }

    private static void requireIndex(int index) {
        if (index < 0 || index >= CAPACITY) throw new IllegalArgumentException("Original type24 source index required");
    }

    private static float clamp(float value) {
        if (!(value - 0.0f >= 0.0f)) value = 0.0f;
        if (!(value - 1.0f < 0.0f)) value = 1.0f;
        return value;
    }
}
