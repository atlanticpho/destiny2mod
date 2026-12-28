package com.atlanticpho.destiny2mod.client.render;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** Cache only source expressions proven independent of strip position. Every
 * result is still calculated by the unchanged original float4 interpreter. */
final class NativeBeamUniforms {
    static final int UV=0,WIDTH=1,COLOR=2,BIAS=3,GAIN=4,INTENSITY=5,MASK_UV=6,PHASE=7,VISIBILITY=8,DISTORTION=9,PRISM=10;
    static final String[] PRISM_KEYS={"prism2","prism3","prism4","prism5","prism7","prism10","prism11","prism12","prism13"};
    static final String[] PRISM_SLOTS={"Prism2","Prism3","Prism4","Prism5","Prism7","Prism10","Prism11","Prism12","Prism13"};
    private static final String[] NAMES={"uv","width","color","mask_bias","mask_gain","intensity","mask_uv","palette_phase","visibility","distortion","prism2","prism3","prism4","prism5","prism7","prism10","prism11","prism12","prism13"};
    static long evaluations,cacheHits;
    private final NativeParticleUniforms.Expression[] expressions=new NativeParticleUniforms.Expression[NAMES.length];
    private final boolean[] positional=new boolean[NAMES.length];
    private final float[][] invariant=new float[NAMES.length][];
    private final Map<String,Float> inputs=new HashMap<>(8);
    private float clock;

    NativeBeamUniforms(Map<String,NativeParticleUniforms.Expression> source){
        for(int i=0;i<NAMES.length;i++){
            expressions[i]=source.get(NAMES[i]);
            positional[i]=expressions[i]!=null&&expressions[i].reads("longitudinal");
        }
    }
    void begin(float time,float aim,float age,float length){
        clock=time;Arrays.fill(invariant,null);
        inputs.put("aim",Math.clamp(aim,0,1));inputs.put("age",age);inputs.put("beam_length",length);
    }
    void prism(float value){inputs.put("prism",value);}
    float[] value(int name,float longitudinal){
        if(!positional[name]&&invariant[name]!=null){cacheHits++;return invariant[name];}
        var result=NativeParticleUniforms.evaluate(expressions[name],clock,inputs,longitudinal);evaluations++;
        if(!positional[name])invariant[name]=result;
        return result;
    }
}
