package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.Map;

/** Original443750 expressions used by owned91D1 work. Unregistered source conversion. */
final class NativeSolarObjectExpressions {
    private NativeSolarObjectExpressions() {}

    static float[] evaluate(JsonObject ast, Map<String, float[]> actualInputs) {
        return expression(ast, actualInputs, 0);
    }

    @FunctionalInterface
    interface Program { float[] evaluate(Map<String,float[]> inputs); }

    static Program prepare(JsonObject ast){return prepare(ast,0);}
    private static Program prepare(JsonObject ast,int depth){
        if(ast==null||depth>128)throw new IllegalArgumentException("Invalid original expression");
        String op=ast.get("op").getAsString();
        if(op.equals("input")){
            String key=ast.get("key").getAsString();
            return inputs->input(inputs,key);
        }
        if(op.equals("constant_bits")){
            float[] value=expression(ast,Map.of(),depth);
            return inputs->value.clone();
        }
        if(ast.has("arg")){
            var arg=prepare(ast.getAsJsonObject("arg"),depth+1);
            if(op.equals("swizzle")){
                var components=ast.getAsJsonArray("components");
                int x=components.get(0).getAsInt(),y=components.get(1).getAsInt(),z=components.get(2).getAsInt(),w=components.get(3).getAsInt();
                return inputs->{var a=arg.evaluate(inputs);return new float[]{a[x],a[y],a[z],a[w]};};
            }
            return inputs->unary(op,arg.evaluate(inputs));
        }
        var args=ast.getAsJsonArray("args");
        if(args==null||args.size()!=2)throw new IllegalArgumentException("Original binary inputs required");
        var left=prepare(args.get(0).getAsJsonObject(),depth+1);
        var right=prepare(args.get(1).getAsJsonObject(),depth+1);
        return inputs->binary(op,left.evaluate(inputs),right.evaluate(inputs));
    }

    private static float[] input(Map<String,float[]> inputs,String key){
        float[] value=inputs.get(key);
        if(value==null||value.length!=4)throw new IllegalArgumentException("Actual object-expression input is missing");
        return value.clone();
    }

    private static float[] expression(JsonObject ast, Map<String, float[]> inputs, int depth) {
        if (ast == null || depth > 128) throw new IllegalArgumentException("Invalid original expression");
        String op = ast.get("op").getAsString();
        if(op.equals("input"))return input(inputs,ast.get("key").getAsString());
        if (op.equals("constant_bits")) {
            var bits = ast.getAsJsonArray("words");
            if (bits.size() != 4) throw new IllegalArgumentException("Original constant float4 required");
            float[] value = new float[4];
            for (int i = 0; i < 4; i++) value[i] = Float.intBitsToFloat(bits.get(i).getAsInt());
            return value;
        }
        if (ast.has("arg")) {
            float[] a = expression(ast.getAsJsonObject("arg"), inputs, depth + 1);
            if(!op.equals("swizzle"))return unary(op,a);
            float[] result=new float[4];
            for(int i=0;i<4;i++)result[i]=a[ast.getAsJsonArray("components").get(i).getAsInt()];
            return result;
        }
        var args = ast.getAsJsonArray("args");
        if (args == null || args.size() != 2) throw new IllegalArgumentException("Original binary inputs required");
        float[] a = expression(args.get(0).getAsJsonObject(), inputs, depth + 1);
        float[] b = expression(args.get(1).getAsJsonObject(), inputs, depth + 1);
        return binary(op,a,b);
    }

    private static float[] unary(String op,float[] a){
        if(op.equals("noise31"))return noise(a[0]);
        for(int i=0;i<4;i++)a[i]=switch(op){
            case "floor" -> floor(a[i]);
            case "saturate" -> min(max(a[i],0.0f),1.0f);
            default -> throw new IllegalArgumentException("Unclosed original unary operation: "+op);
        };
        return a;
    }

    private static float[] binary(String op,float[] a,float[] b){
        for (int i = 0; i < 4; i++) a[i] = switch (op) {
            case "guarded_divide" -> divide(a[i], b[i]);
            case "cubic" -> (b[0] * a[i] + b[1]) * (a[i] * a[i]) + (b[2] * a[i] + b[3]);
            default -> throw new IllegalArgumentException("Unclosed original binary operation: " + op);
        };
        return a;
    }

    /**443A24. Runtime302F910/980 have explicit immutable initializers398B0/397E0. */
    private static float divide(float numerator, float denominator) {
        float magnitude = max(0.0f - denominator, denominator);
        if (Float.intBitsToFloat(0x1FEC1E4A) < magnitude) return numerator / denominator;
        float selected = numerator < 0.0f ? -1.0f : numerator;
        if (0.0f < numerator) selected = 1.0f;
        return selected * Float.POSITIVE_INFINITY;
    }

    /**444345 uses CVTTPS2DQ only where the magnitude is strictly below2^23. */
    private static float floor(float x) {
        if ((Float.floatToRawIntBits(x) & 0x7fffffff) >= 0x4b000000) return x;
        float truncated = (float) (int) x;
        return truncated - (x < truncated ? 1.0f : 0.0f);
    }

    /**444DAB: source scalar seed, floor, four weighted lanes, ordered sums, two fractional reductions. */
    private static float[] noise(float scalar) {
        float seed=floor(scalar);
        float a=seed*Float.intBitsToFloat(0x3F7553F7),b=seed*Float.intBitsToFloat(0x3FA11D0E);
        float c=seed*Float.intBitsToFloat(0x410CA03F),d=seed*Float.intBitsToFloat(0x4284710A);
        float[] sum={(b+d)+(c+a),(c+a)+(d+b),(d+b)+(a+c),(a+c)+(b+d)};
        for (int i = 0; i < 4; i++) {
            float fraction = sum[i] - floor(sum[i]);
            float square = fraction * fraction;
            float scaled = square * Float.intBitsToFloat(0x437B0000);
            sum[i] = scaled - floor(scaled);
        }
        return sum;
    }

    private static float min(float a, float b) { return a < b ? a : b; }
    private static float max(float a, float b) { return a > b ? a : b; }
}
