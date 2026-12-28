package com.atlanticpho.destiny2mod.client.sound;

/** The two enabled McDSP FutzBox stages in the current source tail.
 * Coefficients and the shaping table come from the original initializer.
 * Arithmetic order follows current 01F03A50 and 01F040F0; this class does not
 * substitute a generic low-pass, compressor, or distortion approximation.
 * One instance owns one PCM channel and survives consecutive stream blocks. */
public final class NativeFutzBoxKernel {
    private final float[] filters;
    private final float[] shaper;

    public NativeFutzBoxKernel(float[] filterState,float[] shaperState) {
        filters=filterState.clone();shaper=shaperState.clone();
    }
    NativeFutzBoxKernel(NativeFutzBoxProfile.Format definition){
        filters=definition.copyFilters();shaper=definition.copyShaper();
    }

    /** Original plugin Reset (01F02D10 -> 01F04510) preserves the filter,
     * envelope and output history; it only copies 0x58 into 0x8B4. */
    public void resetOnBypass(){shaper[557]=shaper[22];}

    /** In-place mono/interleaved-channel processing. No allocation per block. */
    public void process(float[] samples,int offset,int count,int stride) {
        if(offset<0||count<0||stride<1||(count>0&&(long)offset+(long)(count-1)*stride>=samples.length))
            throw new IllegalArgumentException("Invalid PCM block");
        for(int frame=0,at=offset;frame<count;frame++,at+=stride) {
            float value=samples[at];
            for(int stage=0;stage<4;stage++) {
                int c=stage*5,s=24+stage*6;
                float result=filters[c]*value;
                result=result+filters[s]*filters[c+1];
                result=result+filters[s+1]*filters[c+2];
                result=result-filters[s+2]*filters[c+3];
                result=result-filters[s+3]*filters[c+4];
                filters[s+1]=filters[s];filters[s]=value;
                filters[s+3]=filters[s+2];filters[s+2]=result;
                value=result;
            }

            // Original envelope filter and its source-authored lookup table.
            float envelope=Math.max(Math.abs(value)-shaper[2],0);
            float filtered=shaper[4]*envelope;
            filtered=filtered+shaper[5]*shaper[26];
            filtered=filtered+shaper[6]*shaper[27];
            filtered=filtered-shaper[7]*shaper[28];
            filtered=filtered-shaper[8]*shaper[29];
            shaper[27]=shaper[26];shaper[26]=envelope;
            shaper[29]=shaper[28];shaper[28]=filtered;
            envelope=shaper[6]!=0?Math.abs(filtered):Math.max(filtered,0);
            envelope=Math.min(envelope,1)*.5f;
            float tablePosition=Math.min(envelope*255,255);
            int index=(int)tablePosition;
            float tableValue=shaper[44+index];
            tableValue=tableValue+(shaper[45+index]-tableValue)*(tablePosition-index);
            float change=tableValue-shaper[31];
            float response=change>=0?shaper[9]:shaper[10];
            response=response+Math.abs(envelope)*shaper[11];
            shaper[31]=shaper[31]+response*change;

            // This original block begins from the authored gain, not its
            // written 8B4 diagnostic. Preserve that behavior between blocks.
            float driven=value*shaper[31];
            driven=driven*shaper[22];
            float polarity=shaper[13]>driven?shaper[34]:0;
            driven=(float)((double)(polarity+1)*(double)driven);
            float result=shaper[14]*driven;
            result=result+shaper[15]*shaper[35];
            result=result+shaper[16]*shaper[36];
            result=result-shaper[17]*shaper[37];
            result=result-shaper[18]*shaper[38];
            shaper[36]=shaper[35];shaper[35]=driven;
            shaper[38]=shaper[37];shaper[37]=result;
            shaper[557]=shaper[22];
            samples[at]=result;
        }
    }
}
