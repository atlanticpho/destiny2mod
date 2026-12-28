package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonElement;
import java.lang.reflect.Type;

/** Caller-owned scalar VM (SK2999 3B9FE0). Keeps SIMD lanes until the final
 * scalar result: cubic coefficients and spline XOR masks cannot be flattened. */
public final class NativeRecoilProvider {
    /** Compile the four source branches while the document tree is live.
     * Keep compact text only for Gson round trips, never a second graph of
     * JSON objects alongside the executable operators. */
    static final class Branches {
        private final NativeRecoilProvider[] lanes = new NativeRecoilProvider[4];
        private final String source;

        private Branches(com.google.gson.JsonArray array, String input) {
            if (array.size() != lanes.length) throw new JsonParseException("Expected four provider branches");
            for (int i = 0; i < lanes.length; i++) {
                lanes[i] = new NativeRecoilProvider(array.get(i).getAsJsonObject(), input);
            }
            source = array.toString();
        }

        float evaluate(int branch, float previous) { return lanes[branch].evaluate(previous); }
    }

    abstract static class BranchAdapter implements JsonDeserializer<Branches>, JsonSerializer<Branches> {
        private final String input;
        BranchAdapter(String input) { this.input = input; }

        @Override public Branches deserialize(JsonElement value, Type type, com.google.gson.JsonDeserializationContext context) {
            try {
                return new Branches(value.getAsJsonArray(), input);
            } catch (RuntimeException error) {
                throw new JsonParseException("Invalid provider branches for " + input, error);
            }
        }

        @Override public JsonElement serialize(Branches value, Type type, com.google.gson.JsonSerializationContext context) {
            return JsonParser.parseString(value.source);
        }
    }

    static final class RecoilAdapter extends BranchAdapter {
        RecoilAdapter() { super("previous_recoil_fraction"); }
    }

    static final class AccuracyAdapter extends BranchAdapter {
        AccuracyAdapter() { super("previous_accuracy_fraction"); }
    }

    private final String op;
    private final int workspace;
    private final NativeRecoilProvider[] args;
    private float[] value;
    private float[][] constants;
    private int[] components;

    public NativeRecoilProvider(JsonObject json) { this(json,"previous_recoil_fraction",0); }
    /** Same source scalar VM with an explicitly selected caller-owned input. */
    public NativeRecoilProvider(JsonObject json,String input) { this(json,input,0); }
    private NativeRecoilProvider(JsonObject json,String input,int depth) {
        if(json==null||depth>64)throw new IllegalArgumentException("Invalid recoil provider tree");
        op=json.get("op").getAsString();
        int count=switch(op) {
            case "constant","input" -> 0;
            case "saturate","swizzle","lerp_const","spline4_const","spline8_const","is_zero" -> 1;
            case "add","subtract","multiply","divide","min","max","step","cubic" -> 2;
            case "multiply_add","clamp" -> 3;
            default -> throw new IllegalArgumentException("Unsupported recoil provider "+op);
        };
        args=new NativeRecoilProvider[count];
        if(count>0) {
            var a=json.getAsJsonArray("args");
            if(a==null||a.size()!=count)throw new IllegalArgumentException("Provider arity");
            for(int i=0;i<count;i++)args[i]=new NativeRecoilProvider(a.get(i).getAsJsonObject(),input,depth+1);
        }
        int required=4;
        for(int i=0;i<count;i++)required=Math.max(required,4*(i+1)+args[i].workspace);
        workspace=required;
        if(op.equals("constant"))value=vector(json.getAsJsonArray("value"));
        if(op.equals("input")&&!input.equals(json.get("hash").getAsString()))
            throw new IllegalArgumentException("Unbound recoil provider input");
        if(op.equals("swizzle")) {
            var c=json.getAsJsonArray("components");
            if(c==null||c.size()!=4)throw new IllegalArgumentException("Provider swizzle");
            components=new int[4];
            for(int i=0;i<4;i++){components[i]=c.get(i).getAsInt();if(components[i]<0||components[i]>3)throw new IllegalArgumentException("Provider lane");}
        }
        int rows=switch(op){case "lerp_const"->2;case "spline4_const"->5;case "spline8_const"->10;default->0;};
        if(rows>0){var c=json.getAsJsonArray("constants");if(c==null||c.size()!=rows)throw new IllegalArgumentException("Provider constants");
            constants=new float[rows][];for(int i=0;i<rows;i++)constants[i]=vector(c.get(i).getAsJsonArray());}
    }
    private static float[] vector(com.google.gson.JsonArray a){
        if(a==null||a.size()!=4)throw new IllegalArgumentException("Provider vector");
        float[] result=new float[4];for(int i=0;i<4;i++){result[i]=a.get(i).getAsFloat();if(!Float.isFinite(result[i]))throw new IllegalArgumentException("Provider nonfinite constant");}return result;
    }
    public float evaluate(float previous){
        if(!Float.isFinite(previous))throw new IllegalArgumentException("Provider nonfinite input");
        float[] values=new float[workspace];
        lanes(previous,values,0);
        for(int i=0;i<4;i++)if(!Float.isFinite(values[i]))return 0;
        return values[0];
    }
    private void lanes(float previous,float[] values,int out){
        if(op.equals("constant")){System.arraycopy(value,0,values,out,4);return;}
        if(op.equals("input")){java.util.Arrays.fill(values,out,out+4,previous);return;}
        // Descendants reuse the space following completed sibling results.
        int a=out+4,b=out+8,c=out+12;
        for(int i=0;i<args.length;i++)args[i].lanes(previous,values,a+4*i);
        if(op.equals("spline4_const")||op.equals("spline8_const")){
            int bank=op.equals("spline8_const")&&constants[9][0]<=values[a+0]?4:0;
            float[] knots=constants[op.equals("spline8_const")?(bank==4?9:8):4];int bits=0;
            for(int i=0;i<4;i++)if((knots[i]<=values[a+i])!=(i<3&&knots[i+1]<=values[a+i+1])){
                float x=values[a+i];float cubic=(x*constants[bank][i]+constants[bank+1][i])*(x*x);
                float linear=x*constants[bank+2][i]+constants[bank+3][i];
                bits^=Float.floatToRawIntBits(cubic+linear);
            }
            java.util.Arrays.fill(values,out,out+4,Float.intBitsToFloat(bits));return;
        }
        
        for(int i=0;i<4;i++){
            float x=values[a+i],y=args.length>1?values[b+i]:0;
            values[out+i]=switch(op){
                case "swizzle"->values[a+components[i]];
                case "lerp_const"->constants[0][i]+x*(constants[1][i]-constants[0][i]);
                case "cubic"->(x*values[b+0]+values[b+1])*(x*x)+(x*values[b+2]+values[b+3]);
                case "saturate"->Math.min(x>0?x:0,1);
                case "add"->x+y;case "subtract"->x-y;case "multiply"->x*y;case "divide"->x/y;
                case "min"->x<y?x:y;case "max"->x>y?x:y;case "is_zero"->x==0?1:0;
                case "step"->!(y<x)?1:0;case "multiply_add"->x*y+values[c+i];
                case "clamp"->Math.min(Math.max(x,y),values[c+i]);
                default->throw new IllegalStateException("Uncompiled recoil provider");
            };
        }
    }
}
