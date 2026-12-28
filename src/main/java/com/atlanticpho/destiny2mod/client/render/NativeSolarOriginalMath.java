package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;

/** Shared source math instance; no fallback implementation and no automatic loading. */
final class NativeSolarOriginalMath implements NativeSolarWork39Query.SourceMath,
        NativeSolarSourceTfx.OriginalMath {
    private final NativeSolarFloatMath source;

    NativeSolarOriginalMath(NativeSolarFloatMath source) {
        if (source == null) throw new IllegalArgumentException("Whole-skill source math library required");
        this.source = source;
    }

    @Override public float reciprocalSqrtEstimate(float x) { return source.reciprocalSqrtEstimate(x); }
    @Override public float roundIntegerToFloat(float x) { return source.roundIntegerToFloat(x); }
    @Override public float tangent(float x) { return source.tangent(x); }
    @Override public float arcCosine(float x) { return source.arcCosine(x); }
    @Override public float power(float x, float exponent) { return source.power(x, exponent); }
    @Override public float arcTangent2(float y, float x) { return source.arcTangent2(y, x); }
    @Override public float sine(float x) { return source.sine(x); }
    @Override public float cosine(float x) { return source.cosine(x); }
    @Override public float squareRoot(float x) { return source.squareRoot(x); }
}
