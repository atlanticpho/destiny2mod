package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.List;

/** Original848E methods21E370/142E210 ->8A1090. Source only; no runtime registration. */
final class NativeSolarSpawnDistribution {
    record Row(float minimumScale, float maximumScale, float angleOffset, int count, float jitter) {}
    record Definition(float angle58, float otherAngle5c, int count60, List<Row> rows) {
        Definition {
            rows=List.copyOf(rows);
            long total=0;
            for(var row:rows)total+=row.count();
            count60=(int)Math.min(Integer.MAX_VALUE,total);
        }
    }

    private NativeSolarSpawnDistribution() {}

    /** The authored rows define both the creation count and the selectable intervals. */
    static int count(Definition definition) { return definition.count60(); }

    /**142E210 receives the original frame directions and shared cast RNG. */
    static float[] direction(Definition source, int ordinal, float[] forward, float[] perpendicular,
                             float scale, float angleOffset, NativeSolarWorkClock.SharedRandom random,
                             NativeSolarFloatMath math) {
        if (source.count60() <= 0 || source.rows().isEmpty()
                || forward.length != 4 || perpendicular.length != 4 || random == null || math == null)
            throw new IllegalArgumentException("Complete original848E distribution inputs required");
        int selected = ordinal % source.count60();
        long first=0;
        int local=0;
        Row row = source.rows().getFirst();
        for (Row candidate : source.rows()) {
            if (selected < first + candidate.count()) { row = candidate; local = (int)(selected-first); break; }
            first += candidate.count();
        }
        float upper = scale * row.maximumScale();
        upper *= source.angle58();
        float lower = scale * row.minimumScale();
        lower *= source.angle58();
        return sample(forward, perpendicular, 0, 1, local, row.count(), lower, upper,
                0.5f, row.jitter(), 1.0f, angleOffset + row.angleOffset(), random, math);
    }

    /**8A1090: two RNG draws are retained even when the source row has zero jitter. */
    static float[] sample(float[] forward, float[] perpendicular,
                                  int radialIndex, int radialCount, int angularIndex, int angularCount,
                                  float minimum, float maximum, float exponent, float angularJitter,
                                  float radialJitter, float offset,
                                  NativeSolarWorkClock.SharedRandom random, NativeSolarFloatMath math) {
        if (!(maximum - 0.0f >= 0.0f)) maximum = 0.0f;
        float upper = Float.intBitsToFloat(0x3FC90FDB);
        if (maximum - upper < 0.0f) upper = maximum;
        if (!(minimum - 0.0f >= 0.0f)) minimum = 0.0f;
        if (!(minimum - upper < 0.0f)) minimum = upper;
        float epsilon = Float.intBitsToFloat(0x38D1B717);
        float exponentReciprocal = 1.0f;
        if (!belowOrUnordered(absolute(exponent) - epsilon, 0.0f)) exponentReciprocal /= exponent;
        float ratio = belowOrUnordered(absolute(upper) - epsilon, 0.0f) ? 0.0f : minimum / upper;
        float inner = math.power(ratio, exponentReciprocal);
        float radialRandom = (random.range(0.0f, 1.0f) - 0.5f) * radialJitter + 0.5f;
        float radiusFraction = stratified(radialIndex, radialCount, radialRandom);
        float angularRandom = (random.range(0.0f, 1.0f) - 0.5f) * angularJitter + 0.5f;
        float angleFraction = stratified(angularIndex, angularCount, angularRandom);
        float radialBase = (1.0f - inner) * radiusFraction + inner;
        float radius = math.power(radialBase, exponent) * upper;
        float angle = angleFraction * Float.intBitsToFloat(0x40C90FDB);
        angle -= Float.intBitsToFloat(0x40490FDB);
        angle += offset;
        float angleCosine = math.cosine(angle), angleSine = math.sine(angle);
        float[] rotatedPerpendicular = rotate(perpendicular, forward, angleSine, angleCosine);
        float radiusCosine = math.cosine(radius), radiusSine = math.sine(radius);
        float[] direction = rotate(forward, rotatedPerpendicular, radiusSine, radiusCosine);
        float sum = (direction[1] * direction[1] + direction[0] * direction[0])
                + direction[2] * direction[2];
        float estimate = math.reciprocalSqrtEstimate(sum);
        float halfSum = 0.5f * sum;
        float product = estimate * estimate;
        product *= halfSum;
        float reciprocal = (0.5f - product) * estimate + estimate;
        if (Float.isNaN(reciprocal)) reciprocal = estimate;
        float length = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : 1.0f / reciprocal;
        float negative = 0.0f - length;
        float magnitude = negative > negative * -1.0f ? negative : negative * -1.0f;
        for (int i = 0; i < 4; i++)
            direction[i] = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : direction[i] * reciprocal;
        // Original302F920=.0001, initialized39670; source fallback is the input direction.
        return magnitude <= epsilon ? forward.clone() : direction;
    }

    /**1042620: source float operation grouping and xyz mask. */
    private static float[] rotate(float[] value, float[] axis, float sine, float cosine) {
        float dot = (axis[1] * value[1] + axis[0] * value[0]) + axis[2] * value[2];
        float[] result = new float[4];
        for (int i = 0; i < 3; i++) {
            int next = (i + 1) % 3, last = (i + 2) % 3;
            float parallel = (1.0f - cosine) * axis[i];
            parallel = dot * parallel;
            float base = parallel + cosine * value[i];
            float reverseCross = axis[last] * value[next] - axis[next] * value[last];
            result[i] = base - reverseCross * sine;
        }
        return result;
    }

    private static float stratified(int index, int count, float sample) {
        return count == 0 ? 0.0f : ((float) index + sample) / (float) count;
    }

    private static float absolute(float value) {
        return Float.intBitsToFloat(Float.floatToRawIntBits(value) & 0x7fffffff);
    }

    private static boolean belowOrUnordered(float a, float b) {
        return a < b || Float.isNaN(a) || Float.isNaN(b);
    }
}
