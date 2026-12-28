package com.atlanticpho.destiny2mod.client.render;


/** Current524B50 handlers0B/1D/21/22/23/2B/2F/30/45. Source translation only, unregistered. */
final class NativeSolarTfxOperations {
    private NativeSolarTfxOperations() {}

    static boolean handles(String op) {
        return switch (op) {
            case "triangle_native", "fract", "sin_rotations", "cos_rotations", "sincos_rotations", "exp2_native", "log2_native", "length4_native", "jitter", "wander", "spline4", "indexed_random" -> true;
            default -> false;
        };
    }

    static float[] unary(String op, float[] a, float[][] table, NativeSolarSourceTfx.OriginalMath math) {
        if (a.length != 4) throw new IllegalArgumentException("Original float4 required");
        if(op.equals("spline4"))return spline(a,table);
        if (op.equals("indexed_random")) return indexedRandom(a);
        float[] out = new float[4];
        if (op.equals("fract")) {
            for (int i = 0; i < 4; i++) {
                //52537F: integral-large/NaN/Inf lanes retain input before subtraction.
                float floor = a[i];
                if (magnitudeBelow23(a[i])) {
                    float truncated = (float)(int)a[i];
                    floor = truncated - (a[i] < truncated ? 1.0f : 0.0f);
                }
                out[i] = a[i] - floor;
            }
            return out;
        }
        if(op.equals("log2_native")) {
            // Current5259A3, opcode decimal44. This is the original mantissa
            // polynomial and exponent extraction, including zero/Inf/NaN bit
            // patterns; Math.log would introduce different special cases.
            for(int i=0;i<4;i++) {
                int raw=Float.floatToRawIntBits(a[i]);
                float mantissa=(float)(raw&0x007fffff)*bits(0x34000000);
                float exponent=(float)(((raw&0x7f800000)>>>23)-127);
                float coefficient=bits(0x3e260f04)*mantissa;
                coefficient+=bits(0xbf15de28);
                float square=mantissa*mantissa;
                float value=coefficient*square;
                value+=bits(0x3fb62d34)*mantissa;
                out[i]=value+exponent;
            }
            return out;
        }
        if (math == null) throw new IllegalArgumentException("Original SIMD math provider required");
        if(op.equals("length4_native")) {
            // Current525A17, opcode decimal45. Preserve the two native SIMD
            // addition groups per lane, the RSQRTPS estimate and Newton step.
            // This returns length, not a normalized input vector.
            float[] square=new float[4];for(int i=0;i<4;i++)square[i]=a[i]*a[i];
            var sums=horizontalAdd(square);
            for(int i=0;i<4;i++) {
                float estimate=math.reciprocalSqrtEstimate(sums[i]);
                float product=estimate*estimate;
                product*=(.5f*sums[i]);
                float reciprocal=.5f-product;
                reciprocal*=estimate;
                reciprocal+=estimate;
                if(Float.isNaN(reciprocal))reciprocal=estimate;
                out[i]=reciprocal==Float.POSITIVE_INFINITY?0:reciprocal*sums[i];
            }
            return out;
        }

        if (op.equals("triangle_native")) {
            //245114 TFX46:009E35EE..009E3634. Exact source abs residual*2.
            for (int i = 0; i < 4; i++) {
                float rounded = magnitudeBelow23(a[i]) ? math.roundIntegerToFloat(a[i]) : a[i];
                float residual = a[i] - rounded;
                out[i] = sourceMax(0.0f - residual, residual) * 2.0f;
            }
            return out;
        }
        if (op.equals("exp2_native")) {
            //525949..52599E. CVTPS2DQ's invalid result is INT_MIN; its following
            //CVTDQ2PS remains representable, so the actual provider result retains n.
            for (int i = 0; i < 4; i++) {
                float rounded = math.roundIntegerToFloat(a[i]);
                int exponentBits = ((int) rounded + 127) << 23;
                float residual = a[i] - rounded;
                float first = bits(0x3F34B4B5) * residual;
                float square = residual * residual;
                first += 1.0f;
                float second = bits(0x3E70F0F1) * square;
                first += second;
                out[i] = first * bits(exponentBits);
            }
            return out;
        }
        if (op.equals("sin_rotations") || op.equals("cos_rotations") || op.equals("sincos_rotations")) {
            for (int i = 0; i < 4; i++) {
                // 525521: SHUFPS 0x50 selects x,x,y,y, then adds
                // the original float4(0,.25,0,.25) before the same wave.
                float value = op.equals("sincos_rotations") ? a[i>>>1]+((i&1)!=0?.25f:0)
                    : op.equals("cos_rotations") ? 0.25f + a[i] : a[i];
                float wave = wave(reduce(value, math));
                float correction = sourceMax(0.0f - wave, wave) * bits(0x3e666666);
                correction += bits(0x3f466666);
                out[i] = correction * wave;
            }
            return out;
        }
        if (op.equals("jitter")) {
            //2207900/22078D0: four independent source frequencies and offsets.
            int[] frequency = {0x409570a4, 0x403f5c29, 0x3f8a3d71, 0x3faccccd};
            int[] offset = {0x3f051eb8, 0x3ebd70a4, 0x3e23d70a, 0x3f4a3d71};
            for (int i = 0; i < 4; i++) {
                float value = a[0] * bits(frequency[i]);
                value += bits(offset[i]);
                value = reduce(value, math);
                float shape = sourceMax(0.0f - value, value) * -16.0f;
                shape += 8.0f;
                out[i] = shape * (0.25f * value);
            }
            out = horizontalAdd(out);
            for (int i = 0; i < 4; i++) {
                float value = out[i] + 0.5f;
                float coefficient = -2.0f * value;
                float square = value * value;
                coefficient += 3.0f;
                out[i] = coefficient * square;
            }
            return out;
        }
        if (op.equals("wander")) {
            int[] frequencyA = {0x40828f5c, 0x3f828f5c, 0x3f0f044b, 0x3e9ed77f};
            int[] frequencyB = {0x3fea3d71, 0x4045c28f, 0x3ec7ae14, 0x3f5eb852};
            int[] offsetA = {0x3f6b851f, 0x3ea8f5c3, 0x3e851eb8, 0x3f0a3d71};
            int[] offsetB = {0x3df5c28f, 0x3ebd70a4, 0x3e23d70a, 0x3f4a3d71};
            int[] weight = {0x3ca3d70a, 0x3ca3d70a, 0x3e8f5c29, 0x3e8f5c29};
            for (int i = 0; i < 4; i++) {
                float first = bits(frequencyA[i]) * a[0];
                float second = bits(frequencyB[i]) * a[0];
                first += bits(offsetA[i]);
                second += bits(offsetB[i]);
                first = wave(reduce(first, math));
                second = wave(reduce(second, math));
                second *= bits(weight[i]);
                out[i] = second * first;
            }
            out = horizontalAdd(out);
            for (int i = 0; i < 4; i++) out[i] += 0.5f;
            return out;
        }
        throw new IllegalArgumentException("Unsupported original operation: " + op);
    }

    /** Shared deterministic indexed curve used by particle CPU and TFX. This
     * is independent of the per-emitter LCG seed and consumes no RNG state. */
    static float[] indexedRandom(float[] a) {
        // Current245114 TFX31:9E37C2..9E38B4. Preserve its float SIMD order.
        float index=sourceFloor(a[0]);
        int[] coefficient={0x3F7553F7,0x3FA11D0E,0x410CA03F,0x4284710A};
        float[] product=new float[4];
        for(int lane=0;lane<4;lane++)product[lane]=index*bits(coefficient[lane]);
        float[] out=horizontalAdd(product);
        for(int lane=0;lane<4;lane++) {
            float fraction=out[lane]-sourceFloor(out[lane]);
            float squared=fraction*fraction;
            float scaled=squared*bits(0x437B0000);
            out[lane]=scaled-sourceFloor(scaled);
        }
        return out;
    }

    static float[] dot(float[] a, float[] b) {
        float[] product = new float[4];
        for (int i = 0; i < 4; i++) product[i] = a[i] * b[i];
        return horizontalAdd(product);
    }

    private static float[] horizontalAdd(float[] a) {
        //524DBB and525B32: preserve every SIMD lane and the two addition groups.
        float[] first = {a[2] + a[0], a[3] + a[1], a[0] + a[2], a[1] + a[3]};
        return new float[]{first[3] + first[0], first[0] + first[1],
                first[1] + first[2], first[2] + first[3]};
    }

    private static float[] spline(float[] value,float[][] c) {
        int[] step = new int[5]; //PSRLDQ introduces a zero fifth lane.
        for (int i = 0; i < 4; i++) step[i] = c[4][i] <= value[i] ? -1 : 0;
        int combined = 0;
        for (int i = 0; i < 4; i++) {
            float square = value[i] * value[i];
            float high = c[0][i] * value[i];
            high += c[1][i];
            high *= square;
            float low = c[2][i] * value[i];
            low += c[3][i];
            high += low;
            combined ^= Float.floatToRawIntBits(high) & (step[i] ^ step[i + 1]);
        }
        //526C10..526C1E is XOR reduction, not addition of selected polynomial lanes.
        float result = Float.intBitsToFloat(combined);
        return new float[]{result, result, result, result};
    }

    /** Source CVTTPS2DQ/CVTDQ2PS plus negative-fraction correction.
     * Abs>=2^23 and unordered lanes retain input, including NaN/Infinity. */
    private static float sourceFloor(float value) {
        if(!magnitudeBelow23(value))return value;
        float truncated=(float)(int)value;
        return truncated-(value<truncated?1.0f:0.0f);
    }
    private static boolean magnitudeBelow23(float value) {
        return (Float.floatToRawIntBits(value) & 0x7fffffff) < 0x4b000000;
    }
    private static float reduce(float value, NativeSolarSourceTfx.OriginalMath math) {
        float integral = magnitudeBelow23(value) ? math.roundIntegerToFloat(value) : value;
        return value - integral;
    }
    private static float wave(float value) {
        float shape = sourceMax(0.0f - value, value) * -16.0f;
        shape += 8.0f;
        return shape * value;
    }
    private static float sourceMax(float a, float b) { return a > b ? a : b; }
    private static float bits(int value) { return Float.intBitsToFloat(value); }
}
