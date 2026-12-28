package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
public class BeamOuterUniformCheck {
    public static void main(String[] args)throws Exception {
        var cases=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray();float maximum=0;int lanes=0;
        for(var entry:cases){var row=entry.getAsJsonObject();var input=new HashMap<String,Float>();
            row.getAsJsonObject("inputs").entrySet().forEach(e->input.put(e.getKey(),e.getValue().getAsFloat()));
            var expression=row.getAsJsonObject("expression");NativeParticleUniforms.validate(expression);
            float[] actual=NativeParticleUniforms.evaluate(expression,input.get("clock"),input);var expected=row.getAsJsonArray("expected");
            for(int i=0;i<expected.size();i++){float error=Math.abs(actual[i]-expected.get(i).getAsFloat());if(!Float.isFinite(error)||error>0.002)throw new AssertionError(row.get("name")+" error="+error+" actual="+Arrays.toString(actual));maximum=Math.max(maximum,error);lanes++;}
        }
        System.out.println("PASS cases="+cases.size()+" lanes="+lanes+" max_error="+maximum);
    }
}
