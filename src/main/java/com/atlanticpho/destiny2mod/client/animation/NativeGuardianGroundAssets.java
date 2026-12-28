package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;

/** Reviewed native body-owner subset. Missing directions are never synthesized. */
public final class NativeGuardianGroundAssets extends SimplePreparableReloadListener<Map<String,NativeGuardianGroundAssets.Profile>> {
    public record Cycle(String clip,float period,float sourceEnd,float closure,double distance,boolean loop) {
        public double blocksPerTick(){return distance/period;}
    }
    public record Motion(double forward,double left,List<Cycle> cycles,Cycle sprint){
        public Motion(double forward,double left,List<Cycle> cycles){this(forward,left,cycles,null);}
        public double angle(){return Math.atan2(left,forward);}
    }
    public record Profile(Cycle standing,List<Motion> movements,List<NativeGuardianTurnClock.Turn> turns,
            double minimumDistance,double maximumLeft,float transitionTicks,float turnThreshold,float fastTurnRate,boolean compactMovement){}
    public static final NativeGuardianGroundAssets INSTANCE=new NativeGuardianGroundAssets();
    private static volatile Map<String,Profile> profiles=Map.of();
    public static Profile get(String context){return context==null?null:profiles.get(context);}
    public static Profile get(String context,String guardianClass) {
        if(context==null)return null;
        var classified=profiles.get(context+"_"+guardianClass);
        return classified==null?get(context):classified;
    }
    private static Cycle cycle(JsonObject row) {
        String clip=row.get("clip").getAsString();
        float period=row.get("period_ticks").getAsFloat();
        float end=row.get("source_end_ticks").getAsFloat(),closure=row.get("loop_closure_ticks").getAsFloat();
        double distance=row.get("cycle_distance_blocks").getAsDouble();
        int loop=row.has("source_loop_raw")?row.get("source_loop_raw").getAsInt():1;
        return new Cycle(clip,period,end,closure,distance,loop==1);
    }
    private static List<Cycle> cycles(JsonArray rows) {
        var result=new ArrayList<Cycle>(rows.size());
        for(var row:rows)result.add(cycle(row.getAsJsonObject()));
        result.sort(Comparator.comparingDouble(Cycle::blocksPerTick));
        return List.copyOf(result);
    }
    private static NativeGuardianTurnClock.Turn turn(JsonObject row) {
        String clip=row.get("clip").getAsString();
        float duration=row.get("duration_ticks").getAsFloat(),delta=row.get("facing_delta_degrees").getAsFloat();
        var points=row.getAsJsonArray("root_yaw_ticks_degrees");
        var keys=new ArrayList<NativeGuardianTurnClock.Key>(points.size());
        for(var value:points) {
            var key=value.getAsJsonArray();
            float tick=key.get(0).getAsFloat(),yaw=key.get(1).getAsFloat();
            keys.add(new NativeGuardianTurnClock.Key(tick,yaw));
        }
        return new NativeGuardianTurnClock.Turn(clip,duration,delta,List.copyOf(keys));
    }
    @Override protected Map<String,Profile> prepare(ResourceManager manager,ProfilerFiller profiler) {
        var resource=manager.getResource(ResourceLocation.parse("destiny2mod:guardian_ground_profiles.json"));
        if(resource.isEmpty())return Map.of();
        try(var reader=resource.get().openAsReader()) {
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var scheduler=root.getAsJsonObject("scheduler");
            boolean compactMovement=root.has("mc_selection");
            double minimum=scheduler.get("minimum_distance_blocks_per_tick").getAsDouble();
            double maximumLeft=scheduler.get("maximum_left_fraction").getAsDouble();
            float transition=scheduler.get("transition_ticks").getAsFloat();
            float threshold=scheduler.has("stationary_turn_threshold_degrees")?scheduler.get("stationary_turn_threshold_degrees").getAsFloat():30;
            float fastRate=scheduler.has("fast_turn_degrees_per_tick")?scheduler.get("fast_turn_degrees_per_tick").getAsFloat():9;
            var result=new HashMap<String,Profile>();
            var profileRows=root.getAsJsonArray("profiles");
            profileRows.addAll(NativeWarlockSuperMotion.profiles(manager,"ground"));
            for(var value:profileRows) {
                var row=value.getAsJsonObject();String context=row.get("context").getAsString();
                var moving=new ArrayList<Motion>();
                if(row.has("motion_sets"))for(var set:row.getAsJsonArray("motion_sets")) {
                    var motion=set.getAsJsonObject();var direction=motion.getAsJsonArray("direction_source_forward_left");
                    double forward=direction.get(0).getAsDouble(),left=direction.get(1).getAsDouble();
                    moving.add(new Motion(forward,left,cycles(motion.getAsJsonArray("cycles")),
                        motion.has("sprint_cycle")?cycle(motion.getAsJsonObject("sprint_cycle")):null));
                }else moving.add(new Motion(1,0,cycles(row.getAsJsonArray("forward"))));
                moving.sort(Comparator.comparingDouble(Motion::angle));
                var idle=row.get("standing").isJsonNull()?null:cycle(row.getAsJsonObject("standing"));
                var turns=new ArrayList<NativeGuardianTurnClock.Turn>();
                if(row.has("turns"))for(var turnValue:row.getAsJsonArray("turns"))turns.add(turn(turnValue.getAsJsonObject()));
                var profile=new Profile(idle,List.copyOf(moving),List.copyOf(turns),minimum,maximumLeft,transition,threshold,fastRate,
                    row.has("compact_movement")?row.get("compact_movement").getAsBoolean():compactMovement);
                result.put(context,profile);
                // Equivalent source choices share one MC profile, including its pose cache.
                if(row.has("aliases"))for(var alias:row.getAsJsonArray("aliases")) {
                    String name=alias.getAsString();
                    result.put(name,profile);
                }
            }
            return result;
        }catch(Exception e){throw new IllegalStateException("Could not load native ground profiles",e);}
    }
    @Override protected void apply(Map<String,Profile> loaded,ResourceManager manager,ProfilerFiller profiler) {
        profiles=loaded;NativeGuardianGroundPose.clear();NativeGuardianSuperMotion.clear();
    }
}
