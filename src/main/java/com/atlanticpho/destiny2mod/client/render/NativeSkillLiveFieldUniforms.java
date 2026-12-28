package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.*;

/** Closed original CPU expressions, evaluated with two explicit MC clocks.
 * Birth/random are already source-VM constants, field time never resets when
 * the per-particle age cycles. Unwritten lanes cannot become TFX providers. */
final class NativeSkillLiveFieldUniforms {
    static final class Row {public int register;public NativeParticleUniforms.Expression expression;public int[] valid_lanes;}
    static float[] evaluate(Row[] render,Row[] generic,float fieldSeconds,float normalizedAge,
                            int[] masks,Map<Integer,Map<Integer,Float>> overrides,Map<String,float[]> providers){
        var inputs=Map.of("clock_seconds",fieldSeconds,"normalized_age",normalizedAge);
        for(var row:generic){
            var vector=NativeParticleUniforms.evaluate(row.expression,fieldSeconds,inputs);
            for(int i=0;i<4;i++)if(row.valid_lanes[i]==0)vector[i]=Float.NaN;
            providers.put("26:"+row.register+":vec4",vector);
        }
        if(overrides!=null)for(var row:overrides.entrySet()){
            String key="26:"+row.getKey()+":vec4";var vector=providers.get(key);
            if(vector==null){vector=new float[]{Float.NaN,Float.NaN,Float.NaN,Float.NaN};providers.put(key,vector);}
            for(var lane:row.getValue().entrySet())vector[lane.getKey()]=lane.getValue();
        }
        if(masks==null)return null;
        var result=new float[masks.length*4];
        for(var row:render){
            if(row.register>=masks.length)continue;
            int mask=masks[row.register];if(mask==0)continue;
            var vector=NativeParticleUniforms.evaluate(row.expression,fieldSeconds,inputs);
            for(int i=0;i<4;i++)if((mask&(1<<i))!=0)result[4*row.register+i]=vector[i];
        }
        return result;
    }
    private NativeSkillLiveFieldUniforms(){}
}
