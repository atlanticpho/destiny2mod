package com.atlanticpho.destiny2mod.client.render;

/** Original TFX opcode47hex: 526C61 -> C2EBB0. Unregistered source translation.
 * Two inputs are consumed: preceding fallback float4 and top polynomial input.
 * Mask selection and reduction are raw bit operations, including NaN payloads.
 */
final class NativeSolarTfxSplineFallback {
    private NativeSolarTfxSplineFallback() {}
    static float[] originalC2efe0(float[] value,float[][] c) {
        int first=threshold(c[8],value),second=threshold(c[9],value);
        int a=polynomialXor(c,0,value,first),b=polynomialXor(c,4,value,second);
        int mask=-(second&1);
        float selected=Float.intBitsToFloat((a&~mask)|(b&mask));
        return new float[]{selected,selected,selected,selected};
    }
    static float[] originalC2ebb0(float[] fallback,float[] value,float[][] c) {
        if(fallback.length!=4||value.length!=4)throw new IllegalArgumentException("Original binary spline8 float4 inputs required");
        int first=threshold(c[8],value),second=threshold(c[9],value);
        int firstValue=polynomialXor(c,0,value,first);
        int secondValue=polynomialXor(c,4,value,second);
        int firstMask=-(first&1),secondMask=-(second&1);
        float[] out=new float[4];
        for(int lane=0;lane<4;lane++) {
            int initial=(firstValue&firstMask)|(Float.floatToRawIntBits(fallback[lane])&~firstMask);
            out[lane]=Float.intBitsToFloat((initial&~secondMask)|(secondValue&secondMask));
        }
        return out;
    }
    private static int threshold(float[] at,float[] value) {
        int out=0; //PSRLDQ inserts the zero final lane.
        for(int lane=0;lane<4;lane++)out|=at[lane]<=value[lane]?1<<lane:0;
        return out;
    }
    private static int polynomialXor(float[][] c,int base,float[] value,int step) {
        int reduced=0,transitions=step^(step>>>1);
        for(int lane=0;lane<4;lane++) {
            float square=value[lane]*value[lane];
            float high=c[base][lane]*value[lane];high+=c[base+1][lane];high*=square;
            float low=c[base+2][lane]*value[lane];low+=c[base+3][lane];high+=low;
            reduced^=Float.floatToRawIntBits(high)&-((transitions>>>lane)&1);
        }
        return reduced;
    }
}
