package com.atlanticpho.destiny2mod.client.animation;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import org.joml.Quaternionf;

/** Actual original-selector/clock/MC body-compositor checks; no player/world. */
public final class HunterBlinkRequestCheck {
    private static JsonObject read(Path p)throws Exception{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}
    private static Quaternionf q(float[] v){return v==null?new Quaternionf():new Quaternionf().rotationZYX((float)Math.toRadians(v[2]),(float)Math.toRadians(v[1]),(float)Math.toRadians(v[0]));}
    public static void main(String[] args)throws Exception{
        Path assets=Path.of(args[0]);var root=read(assets.resolve("hunter/blink_body_request.json"));
        var request=NativeHunterBlinkMotion.Request.parse(root);int choices=0,host=0,clock=0,composition=0;
        for(String family:request.families()){
            var definition=request.select(family);
            if(definition.action()!=42||!definition.clip().equals(NativeHunterBlinkMotion.CLIP)||!definition.upperBodyOnly()
                ||definition.mode()!=GuardianActionPlayback.Mode.SOURCE_ONCE)throw new AssertionError("Actual Hunter source definition differs: "+family);
            choices++;
        }
        for(float hint:new float[]{0,1,Float.NaN})for(boolean local:new boolean[]{false,true})for(boolean actual:new boolean[]{false,true}){
            if(NativeHunterBlinkMotion.acceptsHost(hint,local,actual)!=(hint==1&&(!local||actual)))throw new AssertionError("Hunter host scope differs");host++;
        }
        var source=GuardianMotionClips.parse(read(assets.resolve("guardian_animations/"+NativeHunterBlinkMotion.CLIP+".json")));
        var definition=request.select("unarmed");var motion=new GuardianActionMotion(definition,source,100,14);
        for(float elapsed:new float[]{0,3,6,7,13,13.999f}){
            var sample=motion.sample(100,elapsed,false);
            if(!sample.active()||Math.abs(sample.time()-elapsed/14*source.lastKeyTick())>1e-5)throw new AssertionError("Original source range changed accepted14tick clock");clock++;
        }
        if(motion.sample(114,0,false).active())throw new AssertionError("TP body escaped accepted14tick window");clock++;
        var profiles=read(assets.resolve("guardian_airborne_profiles.json")).getAsJsonArray("profiles");
        var baseClips=new LinkedHashMap<String,String>();
        for(var value:profiles){var row=value.getAsJsonObject();String family=row.get("context").getAsString();
            if(Set.of("unarmed","rifle","sword").contains(family))baseClips.put(family,row.getAsJsonObject("actions").getAsJsonObject("airborne").get("clip").getAsString());}
        for(var entry:baseClips.entrySet()){
            var baseSource=GuardianMotionClips.parse(read(assets.resolve("guardian_animations/"+entry.getValue()+".json")));
            for(float elapsed:new float[]{0,3,7,11,13.999f}){
                var base=GuardianPoseComposition.connected(GuardianPoseComposition.snapshot(baseSource,elapsed));
                var sample=motion.sample(100,elapsed,false);var actual=GuardianPoseComposition.upperBody(base,source,sample.time(),sample.weight());
                for(String part:List.of("torso","leftLeg","rightLeg")){
                    var a=actual.sample(part+".position",0);var b=base.sample(part+".position",0);
                    for(int i=0;i<3;i++)if(Math.abs(a[i]-b[i])>1e-4)throw new AssertionError("Blink replaced native airborne lower root: "+part);
                    if(1-Math.abs(q(actual.sample(part+".rotation",0)).dot(q(base.sample(part+".rotation",0))))>1e-6)
                        throw new AssertionError("Blink replaced native airborne lower orientation: "+part);
                }
                for(String part:List.of("leftArm","rightArm")){
                    if(!actual.tracks().containsKey(part+".joint_rotation")||!actual.tracks().containsKey(part+".bend"))throw new AssertionError("Two-segment arm completion missing");
                }
                for(String key:actual.tracks().keySet())for(float value:actual.sample(key,0))if(!Float.isFinite(value))throw new AssertionError("Nonfinite completed Blink body");
                composition++;
            }
        }
        if(baseClips.size()!=3)throw new AssertionError("Actual three held-family native air bases missing");
        System.out.println("HunterBlinkRequestCheck passed: "+choices+" own original selector families, "+host+" protocol scope cases, "+clock+" accepted14tick clock points, "+composition+" actual two-segment body compositions; no player/world/client.");
    }
}
