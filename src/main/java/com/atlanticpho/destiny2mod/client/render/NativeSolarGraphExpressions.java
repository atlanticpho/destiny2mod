package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/** Current443750 owned object programs. Source conversion only; no program is registered. */
final class NativeSolarGraphExpressions {
    private NativeSolarGraphExpressions() {}

    static float[] evaluate(NativeSolarNamedGraph graph, NativeSolarNamedGraph.Channel source) {
        int[] inputs = source.inputIndices();
        return evaluate(source.bytecode(),source.constants(),index -> vector(graph.current(inputs[index])));
    }

    /** The same current443750 consumer over actual9205 caller/bound inputs. */
    static float[] evaluate(byte[] code,List<NativeSolarNamedGraph.Vec4> constants,
                            IntFunction<float[]> actualInputs) {
        List<float[]> stack = new ArrayList<>();
        for (int pos = 0; pos < code.length;) {
            int op = code[pos++] & 255;
            if (op == 0x42 || op == 0x4A || op == 0x4C || op == 0x29
                    || op == 0x43 || op == 0x45 || op == 0x46 || op == 0x47 || op == 0x48) {
                if (pos == code.length) throw new IllegalArgumentException("Truncated original object operand");
                int operand = code[pos++] & 255;
                if (op == 0x42) stack.add(vector(constants.get(operand)));
                else if (op == 0x4A) {
                    float[] value=actualInputs.apply(operand);
                    if(value==null||value.length!=4)throw new IllegalArgumentException("Actual original input float4 required");
                    stack.add(value.clone());
                }
                else if (op == 0x4C) {
                    float[] value = pop(stack);
                    if (operand != 0 || !stack.isEmpty() || pos != code.length)
                        throw new IllegalArgumentException("Original object output layout changed");
                    return value;
                } else if (op == 0x29) {
                    float[] value = pop(stack), result = new float[4];
                    for (int lane = 0; lane < 4; lane++) result[lane] = value[(operand >> (6 - lane * 2)) & 3];
                    stack.add(result);
                } else if (op == 0x48) {
                    float[] w=pop(stack),base=vector(constants.get(operand)),knots=vector(constants.get(operand+5));
                    for(int i=0;i<4;i++){
                        float delta=w[i]-knots[i],width=(i==3?1:knots[i+1])-knots[i];
                        w[i]=Math.clamp(Math.abs(width)>Float.intBitsToFloat(0x38D1B717)?delta/width:delta>=0?1f:0f,0f,1f);
                    }
                    for(int i=0;i<4;i++){
                        var row=vector(constants.get(operand+1+i));
                        float even=row[2]*w[2]+row[0]*w[0],odd=row[3]*w[3]+row[1]*w[1];
                        base[i]+=even+odd;
                    }
                    stack.add(base);
                } else if (op == 0x43) {
                    float[] value = pop(stack), a = vector(constants.get(operand));
                    float[] b = vector(constants.get(operand + 1));
                    for (int lane = 0; lane < 4; lane++) a[lane] += (b[lane] - a[lane]) * value[lane];
                    stack.add(a);
                } else {
                    float[] curve = pop(stack);
                    float[] fallback = op == 0x47 ? pop(stack) : null;
                    if (fallback != null && !(curve[0] >= Float.intBitsToFloat(constants.get(operand+8).xBits()))) {
                        stack.add(fallback);
                    } else {
                        int coefficients = operand, knots = operand + 4;
                        if (op != 0x45) {
                            boolean upper = curve[0] >= Float.intBitsToFloat(constants.get(operand+9).xBits());
                            coefficients += upper ? 4 : 0; knots = operand + (upper ? 9 : 8);
                        }
                        stack.add(spline(curve, constants, coefficients, knots));
                    }
                }
                continue;
            }
            float[] c=pop(stack),result=c;
            if (op == 0x22) {
                for(int lane=0;lane<4;lane++)result[lane]=NativeParticleUniforms.cosCycle(c[lane]+.25f);
            } else if (op == 0x2F) {
                // 56F979 reduces the four frequencies of input X to one jitter sample.
                java.util.Arrays.fill(result, NativeMaterialTime.jitter(c[0]));
            } else if (op == 0x2A || op == 0x28 || op == 0x1A) {
                for (int lane = 0; lane < 4; lane++) result[lane] = op == 0x28 ? c[0]
                        : op == 0x1A ? floor(c[lane]) : min(max(c[lane], 0.0f), 1.0f);
            } else {
                float[] b=pop(stack);result=b;
                float[] a = op == 0x13 || op == 0x15 || op == 0x16 ? pop(stack) : null;
                for (int lane = 0; lane < 4; lane++) result[lane] = switch (op) {
                    case 1, 6 -> c[lane] + b[lane]; // Both dispatch entries target443963.
                    case 2 -> b[lane] - c[lane];
                    case 3, 5 -> c[lane] * b[lane];
                    case 4 -> divide(b[lane], c[lane]);
                    case 0x08 -> min(b[lane], c[lane]); // Current56E8C2 MINPS: previous, top.
                    case 0x0A -> !(c[lane] < b[lane]) ? 1.0f : 0.0f;
                    case 0x0F -> (c[0] * b[lane] + c[1]) * (b[lane] * b[lane])
                            + (c[2] * b[lane] + c[3]);
                    case 0x13 -> a[lane] + (b[lane] - a[lane]) * c[lane];
                    case 0x15 -> a[lane] * b[lane] + c[lane];
                    case 0x16 -> min(max(a[lane], b[lane]), c[lane]);
                    default -> throw new IllegalArgumentException("Unclosed original object opcode: " + op);
                };
            }
            stack.add(result);
        }
        throw new IllegalArgumentException("Original object program has no output");
    }

    private static float[] pop(List<float[]> stack) {
        if (stack.isEmpty()) throw new IllegalArgumentException("Original object stack underflow");
        return stack.remove(stack.size() - 1);
    }

    static float[] vector(NativeSolarNamedGraph.Vec4 value) {
        return new float[]{Float.intBitsToFloat(value.xBits()), Float.intBitsToFloat(value.yBits()),
                Float.intBitsToFloat(value.zBits()), Float.intBitsToFloat(value.wBits())};
    }

    static NativeSolarNamedGraph.Vec4 raw(float[] value) {
        return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),
                Float.floatToRawIntBits(value[1]), Float.floatToRawIntBits(value[2]),
                Float.floatToRawIntBits(value[3]));
    }

    private static float lane(NativeSolarNamedGraph.Vec4 value,int i){
        return Float.intBitsToFloat(switch(i){case 0->value.xBits();case 1->value.yBits();case 2->value.zBits();default->value.wBits();});
    }
    private static float[] spline(float[] x, List<NativeSolarNamedGraph.Vec4> constants,
                                   int coefficients, int knots) {
        var a=constants.get(coefficients);var b=constants.get(coefficients+1);
        var c=constants.get(coefficients+2);var d=constants.get(coefficients+3);
        var threshold=constants.get(knots);
        int result = 0;
        for (int lane = 0; lane < 4; lane++) {
            boolean first = x[lane] >= lane(threshold,lane);
            boolean second = lane < 3 && x[lane + 1] >= lane(threshold,lane + 1);
            float polynomial = (lane(a,lane) * x[lane] + lane(b,lane)) * (x[lane] * x[lane])
                    + (lane(c,lane) * x[lane] + lane(d,lane));
            if (first != second) result ^= Float.floatToRawIntBits(polynomial);
        }
        float value = Float.intBitsToFloat(result);
        return new float[]{value, value, value, value};
    }

    private static float divide(float numerator, float denominator) {
        if (Float.intBitsToFloat(0x1FEC1E4A) < max(0.0f - denominator, denominator))
            return numerator / denominator;
        float sign = numerator < 0.0f ? -1.0f : numerator;
        if (0.0f < numerator) sign = 1.0f;
        return sign * Float.POSITIVE_INFINITY;
    }

    private static float floor(float value) {
        if ((Float.floatToRawIntBits(value) & 0x7FFFFFFF) >= 0x4B000000) return value;
        float truncated = (float) (int) value;
        return truncated - (value < truncated ? 1.0f : 0.0f);
    }
    static float min(float a, float b) { return a < b ? a : b; }
    static float max(float a, float b) { return a > b ? a : b; }
}
