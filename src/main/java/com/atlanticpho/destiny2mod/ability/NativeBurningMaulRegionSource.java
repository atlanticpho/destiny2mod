package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.client.render.NativeThermiteSourceTimeline;

import java.util.*;

/** Exact selected F0 spin Work29 inputs. MC health/colliders/queue delivery remain explicit. */
public final class NativeBurningMaulRegionSource {
    public static final long INVENTORY_HASH=2747500760L;
    public static final int OWN_DAMAGE=0x80C2F2FF;
    public static final double MC_EPSILON_BLOCKS=1e-5;
    public record Region(int action,int actor,int sequence,int work,int sourceActionOffset,int sourceQueryOffset,
            float radius,float length,float split) {}
    record Loaded(Map<Integer,NativeThermiteSourceTimeline.Plan> timelines,List<Region> regions) {}
    private static Loaded data(){return GuardianSkillDefinitions.additionalComponents().maul().get(INVENTORY_HASH).regions();}
    public static boolean supports(int action){return action==182||action==184;}
    public static int sequence(int action){return switch(action){case 182->0x80C3B408;case 184->0x80C3B4A1;default->throw new RequiredUnavailable("Not an admitted spin action: "+action);};}
    public static NativeThermiteSourceTimeline.Plan timeline(int sequence){
        var value=data().timelines().get(sequence);
        if(value==null)throw new RequiredUnavailable("Unselected Maul source sequence");
        return value;
    }
    public static List<Region> regions(){return data().regions();}
    public static Region region(int sequence,int work){
        var regions=regions();
        for(int index=0;index<regions.size();index++){
            var r=regions.get(index);
            if(r.sequence()==sequence&&r.work()==work)return r;
        }
        throw new RequiredUnavailable("Unselected Maul source Work29");
    }
    /** 287F10 proximity ->17266D9 1-proximity -> original98 curve. */
    public static float weight(Region region,double radialDistanceSource){
        if(!Double.isFinite(radialDistanceSource)||radialDistanceSource<0)throw new IllegalArgumentException("Finite radial distance required");
        return NativeBurningMaulRegionCurves.sample(region.sequence(),region.work(),(float)(radialDistanceSource/region.radius()),0).x();
    }
    public static final class RequiredUnavailable extends IllegalStateException {
        public RequiredUnavailable(String message){super("REQUIRED_INPUT_UNAVAILABLE: "+message);}
    }
    private static int hex(String s){return (int)Long.parseUnsignedLong(s,16);}
    static Loaded loadDefinitions(GuardianAdditionalComponents.Inputs inputs){
        try{
            var root=inputs.json("/data/destiny2mod/native_burning_maul_regions.json");
            var timelines=new HashMap<Integer,NativeThermiteSourceTimeline.Plan>();
            for(var element:root.getAsJsonArray("sequences")){
                var t=element.getAsJsonObject();
                timelines.put(hex(t.get("sequence").getAsString()),NativeThermiteSourceTimeline.maulPlan(t));
            }
            var rows=root.getAsJsonArray("regions");
            var regions=new Region[rows.size()];
            for(int i=0;i<regions.length;i++){
                var r=rows.get(i).getAsJsonObject();
                regions[i]=new Region(r.get("action").getAsInt(),hex(r.get("actor").getAsString()),
                    hex(r.get("sequence").getAsString()),r.get("work").getAsInt(),
                    r.get("source_action_offset").getAsInt(),r.get("source_query_offset").getAsInt(),
                    r.get("radius_source").getAsFloat(),r.get("length_source").getAsFloat(),r.get("split").getAsFloat());
            }
            return new Loaded(Map.copyOf(timelines),List.of(regions));
        }catch(Exception error){throw new IllegalStateException("Cannot bind selected Burning Maul regions",error);}
    }
    private NativeBurningMaulRegionSource(){}
}
