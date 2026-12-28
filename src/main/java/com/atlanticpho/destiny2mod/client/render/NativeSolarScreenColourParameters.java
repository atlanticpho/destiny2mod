package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.Arrays;
import java.util.List;

/** Pure Work23 colour/shape aggregation, independent of a framebuffer or skill.
 * 779FB0 retains weighted affine matrices over the unused identity weight;
 * 18F74F0 retains shape sentinels and the original max/min/secondary gates.
 * The original world profile is absent: shape/threshold defaults are explicit
 * MC settings, and Rec709 is MC's luminance policy, not the native RIP values.
 */
final class NativeSolarScreenColourParameters {
    private static final float[] MC_LUMINANCE={0.2126f,0.7152f,0.0722f};
    record Result(float[] colourMatrix,boolean colourActive,float[] shape,
                  float vignetteLow,float vignetteHigh,float[] sourceRow5,
                  float[] sourceRow7,float[] sourceRows8to11) {
    }
    static Result collect(List<NativeSolarMcScreenFrame.Effect> effects,float contrastResponse,
                          float vignetteLow,float vignetteHigh,NativeSolarFloatMath math) {
        float[] matrix={1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1};boolean colour=false;
        float[] shape={0,0,1,1,0,0,0,0};
        float[] row5=new float[4],row6={vignetteLow,vignetteHigh,0,0},row7=new float[4];
        float[] thresholdBaseline=row6.clone();
        float[] secondary={0,0,0,0,0,0,0,0,0,0,0,0,1,1,0,0};
        float[] diagonal=new float[3],offset=new float[3],own=new float[16];
        own[15]=1;
        for(var effect:effects) {
            float[] p=effect.sourceParameters();float weight=effect.weight();
            if(p.length!=52)throw new IllegalArgumentException("Complete Work23 thirteen-row source required");
            // 77A211..24A: hue=p9-p8; saturation=clamp(1+p10-p11).
            // All 32 current Fists definitions have hue zero. Its separate
            // 773D70 rotation remains outside this adapter's admitted inputs.
            if(p[9]-p[8]!=0)throw new IllegalArgumentException("Native hue rotation has no MC source adapter");
            float saturation=Math.min(1,Math.max(0,(1+p[10])-p[11]));
            float contrast=p[7]*p[7],scale=1+contrastResponse*contrast;
            for(int lane=0;lane<3;lane++){diagonal[lane]=math.squareRoot(p[lane])*scale;offset[lane]=p[lane+4]-contrast;}
            // Native order: gain/contrast/offset, then saturation, then hue.
            // Column-major affine result feeds the existing MC RGB consumer.
            for(int column=0;column<3;column++)for(int row=0;row<3;row++)
                own[column*4+row]=diagonal[column]*((1-saturation)*MC_LUMINANCE[column]+(column==row?saturation:0));
            for(int row=0;row<3;row++) {
                float value=0;
                for(int column=0;column<3;column++)value+=offset[column]*((1-saturation)*MC_LUMINANCE[column]+(column==row?saturation:0));
                own[12+row]=value;
            }
            for(int column=0;column<4;column++)for(int row=0;row<4;row++) {
                int index=column*4+row;float identity=column==row?1:0;
                matrix[index]+=(own[index]-identity)*weight;
                if(row<3&&own[index]!=identity&&weight!=0)colour=true;
            }
            // 18F7593/75A8: complete original row5 and row7 weighted maxima.
            for(int lane=0;lane<4;lane++) {
                row5[lane]=Math.max(row5[lane],p[20+lane]*weight);
                row7[lane]=Math.max(row7[lane],p[28+lane]*weight);
                if(p[30]!=0)row6[lane]=Math.min(row6[lane],(p[24+lane]-thresholdBaseline[lane])*weight+thresholdBaseline[lane]);
            }
            for(int lane=0;lane<8;lane++)if(p[12+lane]!=-1)shape[lane]+=(p[12+lane]-shape[lane])*weight;
            // 18F7632..76F9: these rows are not independently active colours.
            // Negative p40 clears rows8..10; nonzero p35 AND p40 are required
            // for maxima and row11 interpolation. Current Fists p40 is zero.
            if(p[40]<0)Arrays.fill(secondary,0,12,0);
            else if(p[35]!=0&&p[40]!=0) {
                for(int lane=0;lane<12;lane++)secondary[lane]=Math.max(secondary[lane],p[32+lane]*weight);
                for(int lane=0;lane<4;lane++)secondary[12+lane]=(secondary[12+lane]-p[44+lane])*weight+p[44+lane];
            }
        }
        return new Result(matrix,colour,shape,row6[0],row6[1],row5,row7,secondary);
    }
    private NativeSolarScreenColourParameters(){}
}
