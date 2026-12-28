package com.atlanticpho.destiny2mod.client.sound;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Immutable, source-bound two-stage FutzBox coefficients and bypass graph. */
public final class NativeFutzBoxProfile {
    public static final class Format {
        private final float[] filters,shaper;private final int tailFrames;
        private Format(float[] filters,float[] shaper,int tailFrames){
            this.filters=filters;this.shaper=shaper;this.tailFrames=tailFrames;
        }
        float[] copyFilters(){return filters.clone();}
        float[] copyShaper(){return shaper.clone();}
        public int tailFrames(){return tailFrames;}
        public NativeFutzBoxKernel kernel(){return new NativeFutzBoxKernel(this);}
    }
    private final Map<Integer,Format> formats=new HashMap<>();
    private final Set<String> events=new HashSet<>();
    private final double[] distance;
    private final boolean[] bypass;

    public NativeFutzBoxProfile(JsonObject data){
        for(var value:data.getAsJsonArray("bindings")){
            var binding=value.getAsJsonObject();
            events.add(binding.get("event").getAsString());
        }
        for(var value:data.getAsJsonArray("formats")){
            var format=value.getAsJsonObject();int rate=format.get("sample_rate").getAsInt();
            int tail=format.get("tail_frames").getAsInt();
            var decoded=new Format(bits(format.getAsJsonArray("filter_state_bits"),48),
                bits(format.getAsJsonArray("shaper_state_bits"),558),tail);
            formats.put(rate,decoded);
        }
        var curve=data.getAsJsonObject("bypass");
        var points=curve.getAsJsonArray("points");
        distance=new double[points.size()];bypass=new boolean[points.size()];
        for(int i=0;i<points.size();i++){
            var point=points.get(i).getAsJsonObject();double x=point.get("x").getAsDouble(),y=point.get("y").getAsDouble();
            distance[i]=x;bypass[i]=y==1;
        }
    }
    private static float[] bits(JsonArray values,int count){
        var result=new float[count];
        for(int i=0;i<count;i++){
            long value=values.get(i).getAsLong();
            result[i]=Float.intBitsToFloat((int)value);
        }
        return result;
    }
    public boolean supports(String event){return events.contains(event);}
    public Format format(int sampleRate){
        var format=formats.get(sampleRate);
        if(format==null)throw new IllegalArgumentException("No original DSP coefficients for PCM rate "+sampleRate);
        return format;
    }
    /** Original constant interpolation; no smoothstep or invented distance fade. */
    public boolean bypass(double listenerDistance){
        if(!Double.isFinite(listenerDistance)||listenerDistance<0)
            throw new IllegalArgumentException("Invalid actual listener distance");
        int i=0;while(i+1<distance.length&&listenerDistance>=distance[i+1])i++;
        return bypass[i];
    }
}
