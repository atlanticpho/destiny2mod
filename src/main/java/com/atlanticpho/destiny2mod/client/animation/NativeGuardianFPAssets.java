package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Independent inventory-owned FP primary, with explicitly adapted MC arm constraints. */
public final class NativeGuardianFPAssets extends SimplePreparableReloadListener<Map<Integer,NativeGuardianFPAssets.Clip>> {
    // Native action hashes live in a separate namespace from MC action IDs.
    public static final int PULL_INITIAL=0xB4C403C5, PULL_CONSUME=0xEFD62965;
    public static final int CHARGE_LOOP=0xBC48B30D, CONSUME_LOOP=0x7F8BBC58, CHARGE_EXIT=0xB8A94EC3, CHARGE_CANCEL=0x5BE3C8ED;
    public record Pose(Vector3f shoulder,Quaternionf upper,Quaternionf elbow,float upperLength,float lowerLength,Quaternionf wrist) {}
    private record Key(float tick,Pose pose) {}
    private record Arm(List<Key> keys) {
        Pose sample(float time) {
            Key a=keys.getFirst(),b=keys.getLast();
            if(time<=a.tick())b=a;
            else if(time>=b.tick())a=b;
            else {
                int low=1,high=keys.size()-1;
                while(low<high){
                    int mid=(low+high)>>>1;
                    if(time<=keys.get(mid).tick())high=mid;
                    else low=mid+1;
                }
                a=keys.get(low-1);b=keys.get(low);
            }
            float f=a==b?0:Math.clamp((time-a.tick())/(b.tick()-a.tick()),0,1);
            return new Pose(new Vector3f(a.pose().shoulder()).lerp(b.pose().shoulder(),f),
                new Quaternionf(a.pose().upper()).slerp(b.pose().upper(),f),
                new Quaternionf(a.pose().elbow()).slerp(b.pose().elbow(),f),
                a.pose().upperLength()+(b.pose().upperLength()-a.pose().upperLength())*f,
                a.pose().lowerLength()+(b.pose().lowerLength()-a.pose().lowerLength())*f,
                new Quaternionf(a.pose().wrist()).slerp(b.pose().wrist(),f));
        }
    }
    public static final class Clip {
        private final float end;
        private final float cameraDepth;
        private final String sourceClip;
        private final Arm left,right;
        private final boolean loop;private final float closure;
        private Clip(float end,Arm left,Arm right,float cameraDepth,String sourceClip){this(end,left,right,cameraDepth,sourceClip,false,0);}
        private Clip(float end,Arm left,Arm right,float cameraDepth,String sourceClip,boolean loop,float closure){this.end=end;this.left=left;this.right=right;this.cameraDepth=cameraDepth;this.sourceClip=sourceClip;this.loop=loop;this.closure=closure;}
        public float end(){return end;}
        public String sourceClip(){return sourceClip;}
        /** Explicit MC camera adapter; zero while the rejected depth trial is withdrawn. */
        public float cameraDepth(){return cameraDepth;}
        public Pose sample(boolean isLeft,float tick){
            var arm=isLeft?left:right;float time=loop?Math.max(0,tick)%(end+closure):Math.clamp(tick,0,end);
            if(time<=end)return arm.sample(time);
            var a=arm.keys().getLast().pose();var b=arm.keys().getFirst().pose();float f=(time-end)/closure;
            return new Pose(new Vector3f(a.shoulder()).lerp(b.shoulder(),f),new Quaternionf(a.upper()).slerp(b.upper(),f),
                new Quaternionf(a.elbow()).slerp(b.elbow(),f),a.upperLength()+(b.upperLength()-a.upperLength())*f,
                a.lowerLength()+(b.lowerLength()-a.lowerLength())*f,new Quaternionf(a.wrist()).slerp(b.wrist(),f));
        }
    }
    public static final NativeGuardianFPAssets INSTANCE=new NativeGuardianFPAssets();
    private static volatile Map<Integer,Clip> clips=Map.of();
    public static Clip get(int action){return clips.get(action);}
    private static Arm arm(JsonArray source,int schema) {
        var keys=new ArrayList<Key>(source.size());
        float[] v=new float[schema==2?18:14];
        for(var element:source) {
            var row=element.getAsJsonArray();
            for(int i=0;i<v.length;i++)v[i]=row.get(i).getAsFloat();
            var upper=new Quaternionf(v[4],v[5],v[6],v[7]);var elbow=new Quaternionf(v[8],v[9],v[10],v[11]);
            var wrist=schema==2?new Quaternionf(v[14],v[15],v[16],v[17]):new Quaternionf();
            keys.add(new Key(v[0],new Pose(new Vector3f(v[1],v[2],v[3]),upper.normalize(),elbow.normalize(),v[12],v[13],wrist.normalize())));
        }
        return new Arm(keys);
    }
    @Override protected Map<Integer,Clip> prepare(ResourceManager manager,ProfilerFiller profiler) {
        var contract=manager.getResource(ResourceLocation.parse("destiny2mod:guardian_fp_profiles.json"));
        if(contract.isEmpty())return Map.of();
        var result=new HashMap<Integer,Clip>();
        try(var reader=contract.get().openAsReader()) {
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            float cameraDepth;
            try(var cameraReader=manager.openAsReader(ResourceLocation.parse("destiny2mod:guardian_fp_camera.json"))){
                var camera=JsonParser.parseReader(cameraReader).getAsJsonObject();
                cameraDepth=camera.get("depth_blocks").getAsFloat();
            }
            for(String section:List.of("grenade_actions","aspect_actions")){
                boolean aspect=section.equals("aspect_actions");
                var actions=root.getAsJsonObject(section);
                if(actions!=null)for(var entry:actions.entrySet()){
                    int key=Integer.parseUnsignedInt(entry.getKey(),16);
                    var profile=entry.getValue().getAsJsonObject();
                    String path=profile.get("clip").getAsString(),source=profile.get("source_clip").getAsString();
                    try(var input=manager.openAsReader(ResourceLocation.parse("destiny2mod:native_skills/"+(aspect?"void_actors/":"void_grenades/")+path+".json"))){
                        var data=JsonParser.parseReader(input).getAsJsonObject();
                        float end=data.get("source_end_ticks").getAsFloat();
                        var frames=data.getAsJsonObject("segment_frames");
                        result.put(key,new Clip(end,arm(frames.getAsJsonArray("leftArm"),2),
                                arm(frames.getAsJsonArray("rightArm"),2),cameraDepth,source));
                    }
                }
            }
            for(var value:root.getAsJsonArray("profiles")) {
                var profile=value.getAsJsonObject();int action=profile.get("action").getAsInt();String clip=profile.get("clip").getAsString();
                var resource=manager.getResource(ResourceLocation.parse("destiny2mod:guardian_animations/"+clip+".json"));
                if(resource.isEmpty())continue;
                var arms=GuardianMotionClips.motion(manager,clip,resource.get()).firstPerson();
                result.put(action,new Clip(arms.end,arms.left,arms.right,cameraDepth,arms.sourceClip));
            }
            return result;
        }catch(Exception e){Destiny2Mod.LOGGER.error("Could not load independent native FP actions",e);return Map.of();}
    }
    static Clip decodeArms(JsonObject data){
        float end=data.get("source_end_ticks").getAsFloat();
        int schema=data.get("native_fp_schema").getAsInt();
        var frames=data.getAsJsonObject("segment_frames");
        return new Clip(end,arm(frames.getAsJsonArray("leftArm"),schema),arm(frames.getAsJsonArray("rightArm"),schema),
                0,data.get("source_clip").getAsString());
    }
    @Override protected void apply(Map<Integer,Clip> loaded,ResourceManager manager,ProfilerFiller profiler){clips=loaded;}
    /** Separate Golden owner route. It uses the same MC arm geometry contract,
     * while retaining its own source clock and complete selected layer stack. */
    public static Clip readOwnedHunterGolden(JsonObject data,float cameraDepth) {
        float end=data.get("source_end_ticks").getAsFloat();
        boolean loop=data.get("source_loop_raw").getAsInt()==1;float closure=data.get("loop_closure_ticks").getAsFloat();
        var frames=data.getAsJsonObject("segment_frames");
        return new Clip(end,arm(frames.getAsJsonArray("leftArm"),2),arm(frames.getAsJsonArray("rightArm"),2),
            cameraDepth,data.get("source_clip").getAsString(),loop,closure);
    }
    private NativeGuardianFPAssets(){}
}
