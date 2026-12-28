package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;

/** Current CUI float4 curve arithmetic. No gameplay inputs or native scheduler. */
public final class NativeHudCurve {
    private final String op;
    private final NativeHudCurve[] args;
    private float[] constant;
    private float[][] constants;
    private int[] components;
    private int scratchOffset, scratchFloats;
    public NativeHudCurve(JsonObject json){this(json,0);scratchFloats=assignScratch(0);}
    private NativeHudCurve(JsonObject json,int depth){
        if(json==null||depth>64)throw new IllegalArgumentException("HUD curve depth");
        op=json.get("op").getAsString();
        int arity=switch(op){case "constant","input"->0;case "swizzle","saturate","floor","spline4_const","spline8_const"->1;case "cubic"->2;
            default->throw new IllegalArgumentException("Unsupported current HUD curve "+op);};
        args=new NativeHudCurve[arity];
        if(arity>0){var rows=json.getAsJsonArray("args");if(rows.size()!=arity)throw new IllegalArgumentException("HUD curve arity");
            for(int i=0;i<arity;i++)args[i]=new NativeHudCurve(rows.get(i).getAsJsonObject(),depth+1);}
        if(op.equals("input")&&!"segment_fraction".equals(json.get("hash").getAsString()))
            throw new IllegalArgumentException("Unbound HUD curve input");
        if(op.equals("constant"))constant=vector(json.getAsJsonArray("value"));
        if(op.equals("swizzle")){var v=json.getAsJsonArray("components");if(v.size()!=4)throw new IllegalArgumentException("HUD swizzle");
            components=new int[4];for(int i=0;i<4;i++){components[i]=v.get(i).getAsInt();if(components[i]<0||components[i]>3)throw new IllegalArgumentException("HUD swizzle index");}}
        if(op.equals("spline8_const")||op.equals("spline4_const")){var rows=json.getAsJsonArray("constants");int count=op.equals("spline8_const")?10:5;
            if(rows.size()!=count)throw new IllegalArgumentException("HUD spline");
            constants=new float[count][];for(int i=0;i<count;i++)constants[i]=vector(rows.get(i).getAsJsonArray());}
    }
    private static float[] vector(JsonArray rows){
        if(rows==null||rows.size()!=4)throw new IllegalArgumentException("HUD float4");
        float[] v=new float[4];for(int i=0;i<4;i++){v[i]=rows.get(i).getAsFloat();if(!Float.isFinite(v[i]))throw new IllegalArgumentException("HUD nonfinite curve");}return v;
    }
    /** Scratch belongs to the UI instance, while this parsed curve belongs to its resource generation. */
    public int scratchFloats(){return scratchFloats;}
    private int assignScratch(int offset){
        scratchOffset=offset;offset+=4;
        for(var arg:args)offset=arg.assignScratch(offset);
        return offset;
    }
    /** Scalar CUI property curve, with the same float4 arithmetic and no per-frame arrays. */
    public float evaluateScalar(float fraction,float[] scratch){
        write(fraction,scratch);
        return scratch[scratchOffset];
    }
    private void write(float fraction,float[] scratch){
        int out=scratchOffset;
        if(op.equals("constant")){System.arraycopy(constant,0,scratch,out,4);return;}
        if(op.equals("input")){scratch[out]=fraction;scratch[out+1]=scratch[out+2]=scratch[out+3]=0;return;}
        for(var arg:args)arg.write(fraction,scratch);
        int a=args[0].scratchOffset;
        switch(op){
            case "swizzle"->{for(int i=0;i<4;i++)scratch[out+i]=scratch[a+components[i]];}
            case "saturate"->{for(int i=0;i<4;i++)scratch[out+i]=Math.min(Math.max(scratch[a+i],0),1);}
            case "floor"->{for(int i=0;i<4;i++)scratch[out+i]=(float)Math.floor(scratch[a+i]);}
            case "cubic"->{int c=args[1].scratchOffset;for(int i=0;i<4;i++){
                float x=scratch[a+i];scratch[out+i]=(x*scratch[c]+scratch[c+1])*(x*x)+(x*scratch[c+2]+scratch[c+3]);}}
            case "spline4_const","spline8_const"->{boolean eight=constants.length==10;int bank=eight&&constants[9][0]<=scratch[a]?4:0,bits=0;float[] knots=constants[eight?(bank==0?8:9):4];
                for(int i=0;i<4;i++)if((knots[i]<=scratch[a+i])!=(i<3&&knots[i+1]<=scratch[a+i+1])){
                    float x=scratch[a+i];float cubic=(x*constants[bank][i]+constants[bank+1][i])*(x*x);
                    float linear=x*constants[bank+2][i]+constants[bank+3][i];bits^=Float.floatToRawIntBits(cubic+linear);}
                float value=Float.intBitsToFloat(bits);for(int i=0;i<4;i++)scratch[out+i]=value;}
            default->throw new IllegalStateException(op);
        }
    }
    public float evaluateScalar(float fraction){
        if(!Float.isFinite(fraction))throw new IllegalArgumentException("HUD nonfinite input");
        return evaluateScalar(fraction,new float[scratchFloats]);
    }
    public float[] evaluate(float fraction){
        if(!Float.isFinite(fraction))throw new IllegalArgumentException("HUD nonfinite input");
        var scratch=new float[scratchFloats];
        write(fraction,scratch);
        return java.util.Arrays.copyOf(scratch,4);
    }
}
