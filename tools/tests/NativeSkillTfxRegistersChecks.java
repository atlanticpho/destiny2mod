package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Compares the Java material adapter with frozen source-expression outputs.
 * This checks uniform execution only, not native dispatch or GPU appearance. */
public final class NativeSkillTfxRegistersChecks {
    private static float[] vector(JsonElement value) {
        if(value.isJsonPrimitive()){float v=value.getAsFloat();return new float[]{v,v,v,v};}
        var result=new ArrayList<Float>();
        for(var item:value.getAsJsonArray()) {
            if(item.isJsonArray())for(var lane:item.getAsJsonArray())result.add(lane.getAsFloat());
            else result.add(item.getAsFloat());
        }
        var out=new float[result.size()];for(int i=0;i<out.length;i++)out[i]=result.get(i);return out;
    }
    public static void main(String[] args)throws Exception {
        var fixtures=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray();
        int stages=0,lanes=0,missing=0;
        for(var item:fixtures) {
            var fixture=item.getAsJsonObject();
            var profile=JsonParser.parseString(Files.readString(Path.of(fixture.getAsJsonObject("adapter_profile").get("path").getAsString()))).getAsJsonObject();
            var providers=new HashMap<String,float[]>();
            for(var input:fixture.getAsJsonObject("explicit_inputs").entrySet())providers.put(input.getKey(),vector(input.getValue()));
            for(var stageValue:profile.getAsJsonObject("stages").entrySet()) {
                var stage=stageValue.getValue().getAsJsonObject();String uniform=stage.get("material_uniform").getAsString();
                var expectedValue=fixture.getAsJsonObject("expected_complete_material_uniform_arrays").get(uniform);
                if(expectedValue==null)continue;
                var expected=vector(expectedValue);var actual=NativeSkillTfxRegisters.bind(stage,expected.length/4,providers);
                if(actual.length!=expected.length)throw new AssertionError("Register count differs");
                for(int i=0;i<actual.length;i++) {
                    if(!Float.isFinite(actual[i])||Math.abs(actual[i]-expected[i])>2e-6f*Math.max(1,Math.abs(expected[i])))
                        throw new AssertionError(fixture.get("material")+" "+uniform+" lane"+i+": "+actual[i]+" != "+expected[i]);
                    lanes++;
                }
                stages++;
                for(var key:stage.getAsJsonObject("required_inputs").keySet()) {
                    var incomplete=new HashMap<>(providers);incomplete.remove(key);boolean rejected=false;
                    try{NativeSkillTfxRegisters.bind(stage,expected.length/4,incomplete);}catch(IllegalArgumentException error){rejected=true;}
                    if(!rejected)throw new AssertionError("Missing provider accepted: "+key);missing++;
                }
            }
        }
        System.out.println("TFX Java/Python source expressions PASS: fixtures="+fixtures.size()+", stages="+stages+", lanes="+lanes+", missing_inputs_rejected="+missing);
    }
}
