package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;

/** Original TFX gradients, with separate six- and eleven-vector consumers.
 * Current245114 opcode49hex calls E038B0 and preserves its guarded SIMD order.
 * Epsilon is immutable021A4550 copied to03034920 by39670, not cold snapshot zero.
 */
final class NativeSolarTfxGradient {
    private NativeSolarTfxGradient() {}
    // Both material nodes and compiled CPU emitters own their immutable table.
    static float[][] prepare(JsonArray rows,int count){
        if(rows==null || rows.size()!=count)
            throw new IllegalArgumentException("Invalid gradient knot count");
        var table=new float[count][4];
        for(int i=0;i<count;i++){
            var vector=rows.get(i).getAsJsonArray();
            if(vector.size()!=4)throw new IllegalArgumentException("Original gradient float4 required");
            for(int lane=0;lane<4;lane++)table[i][lane]=vector.get(lane).getAsFloat();
        }
        return table;
    }
    static float[] original526c9c(float[] value,float[][] c) {
        if(value.length!=4)throw new IllegalArgumentException("Gradient input must be a float4");
        float[] weight=new float[4];
        for(int lane=0;lane<4;lane++) {
            float span=(lane<3?c[5][lane+1]:1.0f)-c[5][lane];
            float offset=value[lane]-c[5][lane];
            float magnitude=max(0.0f-span,span);
            float selected=Float.intBitsToFloat(0x38d1b717)<magnitude?offset/span:(0.0f<=offset?1.0f:0.0f);
            weight[lane]=min(max(selected,0.0f),1.0f);
        }
        float[] product=new float[4],out=new float[4];
        for(int row=0;row<4;row++){
            for(int lane=0;lane<4;lane++){product[lane]=weight[lane]*c[row+1][lane];product[lane]*=1.0f;}
            float sum=horizontalOriginal(product,row);
            float result=(row==0?sum:0.0f)+c[0][row];
            result+=row==1?sum:0.0f;result+=row==2?sum:0.0f;result+=row==3?sum:0.0f;
            out[row]=result;
        }
        return out;
    }
    /** Current245114 TFX49hex:9E4A26 ->E038B0. Eleven source float4s,
     * two guarded knot banks and exact SIMD reduction/add order. */
    static float[] originalE038b0(float[] value,float[][] c){
        if(value.length!=4)throw new IllegalArgumentException("Gradient input must be a float4");
        float[] first=new float[4],second=new float[4];
        for(int lane=0;lane<4;lane++) {
            // E0395D..74 masks then ADDs the cross-bank endpoint. Keep the
            // actual +0 addition; directly copying a signed-zero knot differs.
            float firstEnd=(lane==3?c[10][0]:0.0f)+(lane<3?c[9][lane+1]:0.0f);
            float secondEnd=lane<3?c[10][lane+1]:1.0f;
            first[lane]=gradientWeight(value[lane],c[9][lane],firstEnd);
            second[lane]=gradientWeight(value[lane],c[10][lane],secondEnd);
        }
        float[] out=c[0].clone(),product=new float[4];
        for(int row=0;row<4;row++){
            for(int lane=0;lane<4;lane++) {
                float a=c[row+1][lane]*first[lane];
                float b=c[row+5][lane]*second[lane];
                product[lane]=(a+b)*1.0f;
            }
            float reduced=horizontalOriginal(product,row);
            // AND isolates one destination lane. Native ADD uses this term
            // as the first operand and the preceding result as the second.
            for(int lane=0;lane<4;lane++)out[lane]=(lane==row?reduced:0.0f)+out[lane];
        }
        return out;
    }
    private static float gradientWeight(float value,float start,float end) {
        float span=end-start,offset=value-start;
        float magnitude=max(0.0f-span,span);
        float selected=Float.intBitsToFloat(0x38D1B717)<magnitude?offset/span:(0.0f<=offset?1.0f:0.0f);
        return min(max(selected,0.0f),1.0f);
    }
    private static float horizontalOriginal(float[] p,int row){
        int previous=(row+3)&3;
        return (p[(previous+2)&3]+p[previous])+(p[(row+2)&3]+p[row]);
    }
    private static float min(float a,float b){return a<b?a:b;}
    private static float max(float a,float b){return a>b?a:b;}
}
