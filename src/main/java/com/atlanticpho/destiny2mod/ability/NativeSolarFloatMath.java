package com.atlanticpho.destiny2mod.ability;

import java.nio.file.Path;

/**
 * Explicit, unregistered Windows/x64 math binding for recovered Solar source.
 * The native source uses RSQRTPS, SQRTSS and the original float CRT entrypoints.
 * It is loaded only when the complete skill runtime supplies its built library.
 */
public final class NativeSolarFloatMath implements NativeSolarChildController.SourceMath,
        NativeSolarChildFeedbackClock.SourceMath {
    public NativeSolarFloatMath(Path verifiedLibrary) {
        if (verifiedLibrary == null || !verifiedLibrary.isAbsolute())
            throw new IllegalArgumentException("Absolute whole-skill native library path required");
        System.load(verifiedLibrary.toString());
        initializeNative();
    }

    @Override public float reciprocalSqrtEstimate(float value) { return unaryNative(0, value); }
    public float tangent(float value) { return unaryNative(1, value); }
    @Override public float arcCosine(float value) { return unaryNative(2, value); }
    public float arcSine(float value) { return unaryNative(7, value); }
    public float exponential(float value) { return unaryNative(8, value); }
    @Override public float sine(float value) { return unaryNative(3, value); }
    @Override public float cosine(float value) { return unaryNative(4, value); }
    @Override public float squareRoot(float value) { return unaryNative(5, value); }
    public float roundIntegerToFloat(float value) { return unaryNative(6, value); }
    public float arcTangent2(float y, float x) { return binaryNative(0, y, x); }
    public float power(float value, float exponent) { return binaryNative(1, value, exponent); }

    private static native void initializeNative();
    private static native float unaryNative(int operation, float value);
    private static native float binaryNative(int operation, float first, float second);
}
