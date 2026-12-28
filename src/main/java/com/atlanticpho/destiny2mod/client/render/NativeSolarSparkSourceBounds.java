package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/** Three selected spark definitions' one-location branch of original 77C010.
 *
 * <p>77C238..244 copies the actual birth location and clears its scale lane
 * with the mask initialized by 396E0. Its effect-bound radius is zero; the
 * separately authored CPU+12C padding is added only to the spatial cull shape
 * by 77C8E0. The resulting surface distance drives the original spark curves.
 * Other CPU programs and unimplemented branches keep their explicit MC bounds
 * policy. This class does not change source width or supply unknown state.</p>
 */
final class NativeSolarSparkSourceBounds {
    private record Selection(String sourceSha256,int[] selectors,int[] spans){}
    private static Selection selected(String tag){return switch(tag){
        case "80C32085" -> new Selection("bcd7f192f150fba9160b91c5c7a9318b5107d579e9f0edd77db2160720dba068",new int[]{0,1},new int[]{0,1,1,1});
        case "80C394D2" -> new Selection("0cc7be05e7a2560fd611913931994216fe90e560591dde37163f46f00390597d",new int[]{1,0,0,2},new int[]{0,3,3,1});
        case "80C33974" -> new Selection("8a7081126855263dd55642493fb44d5efbe8fe0d9537a740f9690fe3e42d7cc2",new int[]{1,0,0,0,2},new int[]{0,4,4,1});
        default -> null;
    };}

    static NativeSolarSourceInputs.Bounds apply(String particleTag,NativeSolarSourceAssets.Cpu cpu,
            NativeSolarSourceInputs.Bounds mcPolicy,List<NativeSolarWork33.Pose> birthPoses,int actualFlags) {
        Objects.requireNonNull(mcPolicy);Objects.requireNonNull(birthPoses);
        if(!cpu.sparkBounds(particleTag))return mcPolicy;
        // Only this actual one-pose, geometry0, non-merging source branch is
        // closed. Multiple locations need original B61D70 sphere union.
        if(birthPoses.size()!=1||(actualFlags&(1<<9))!=0
                ||(actualFlags&0x20002)==0x20002)return mcPolicy;
        // 77C3C2..3E3 can override the bound with a separate caller vector.
        // That selected input has not been provided by this MC bridge.
        if((actualFlags&(1<<13))!=0&&(actualFlags&(1<<12))==0)return mcPolicy;
        float[] actual=birthPoses.getFirst().positionScale();
        return new NativeSolarSourceInputs.Bounds(actual[0],actual[1],actual[2],0f);
    }

    static void prepare(String particleTag,NativeSolarSourceAssets.Cpu cpu) {
        Selection selected=selected(particleTag);if(selected==null)return;
        var raw=cpu.sourceView();
        int first=Math.toIntExact(0x30+raw.getLong(0x20));
        if(raw.getInt(0x18)!=selected.selectors().length||first<0||first+selected.selectors().length>raw.limit())
            throw new IllegalArgumentException("Selected original spark location selectors changed");
        for(int i=0;i<selected.selectors().length;i++)if(Byte.toUnsignedInt(raw.get(first+i))!=selected.selectors()[i])
            throw new IllegalArgumentException("Selected original spark location selector changed");
        for(int i=0;i<selected.spans().length;i++)if(Byte.toUnsignedInt(raw.get(0x38+i))!=selected.spans()[i])
            throw new IllegalArgumentException("Selected original spark location span changed");
        if(raw.get(0x154)==0)cpu.sparkBoundsTag=particleTag;
    }
    private NativeSolarSparkSourceBounds(){}
}
