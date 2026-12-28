package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.animation.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Finite identity/input predicates only; never constructs a client or actor. */
public final class GoldenObservationBoundaryCheck {
    private static int checks;
    public static void main(String[] args)throws Exception{
        var sourceMatch=NativeGoldenPoseSourceObserver.class.getDeclaredMethod("sourceMatches",GuardianMotionClips.Clip.class,Map.class,long.class,long.class,Object.class);sourceMatch.setAccessible(true);
        var sameSource=NativeGoldenPoseSourceObserver.class.getDeclaredMethod("sameCommittedSource",Map.class,Map.class);sameSource.setAccessible(true);
        var posture=GuardianMotionFeedbackSegment.class.getDeclaredMethod("hunterGoldenSecondShotPosture",double.class,int.class);posture.setAccessible(true);
        var rows=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject().getAsJsonArray("cases");Object level=new Object();int fixtures=0;
        for(var row:rows){
            var input=row.getAsJsonObject();String name=input.get("action").getAsString();if(name.isEmpty())continue;
            float time=input.get("action_time").getAsFloat(),weight=input.get("action_weight").getAsFloat();int id=name.contains("dca2827a")?186:name.contains("425966ed")?187:188;
            int bank=input.get("bank").getAsInt();var values=new HashMap<String,float[]>();
            for(var entry:input.getAsJsonObject("tracks").entrySet()){var v=entry.getValue().getAsJsonArray();values.put(entry.getKey(),new float[]{v.get(0).getAsFloat(),v.get(1).getAsFloat(),v.get(2).getAsFloat()});}
            values.put("weapon.golden_look_contract",new float[]{1,bank,1});values.put("weapon.golden_action_contract",new float[]{id,time,weight});var clip=GuardianPoseComposition.frozen(values);
            var action=new HashMap<String,Object>();action.put("action",id);action.put("instance",123L);action.put("time_ticks",time);action.put("weight",weight);action.put("clip",name);
            var source=new HashMap<String,Object>();source.put("consumed",true);source.put("frame",47L);source.put("cast_id",12L);source.put("level_identity",System.identityHashCode(level));source.put("bank",bank);
            source.put("clip","super_layered/solar_375052468_row_"+bank);source.put("time_ticks",input.get("elapsed_ticks").getAsFloat());source.put("source_frame",input.get("elapsed_ticks").getAsFloat()*1.5f);
            source.put("source_layers",List.of(0,5,10));source.put("input_clock",777.25);source.put("independent_action",Map.copyOf(action));
            require((boolean)sourceMatch.invoke(null,clip,source,47L,12L,level),"same committed source rejected");
            require(!(boolean)sourceMatch.invoke(null,clip,source,48L,12L,level),"old frame admitted");
            require(!(boolean)sourceMatch.invoke(null,clip,source,47L,13L,level),"other paid parent admitted");
            require(!(boolean)sourceMatch.invoke(null,clip,source,47L,12L,new Object()),"other level admitted");
            require((boolean)sameSource.invoke(null,source,new HashMap<>(source)),"same upper/base source rejected");
            for(String key:List.of("input_clock","source_frame","bank","frame","cast_id")){
                var wrong=new HashMap<>(source);wrong.put(key,((Number)source.get(key)).doubleValue()+1);
                require(!(boolean)sameSource.invoke(null,source,wrong),"different upper/base "+key+" admitted");
            }
            for(String key:List.of("instance","time_ticks","weight","action")){
                var wrongAction=new HashMap<String,Object>(action);wrongAction.put(key,((Number)action.get(key)).doubleValue()+1);
                var wrong=new HashMap<>(source);wrong.put("independent_action",wrongAction);
                require(!(boolean)sameSource.invoke(null,source,wrong),"different accepted action "+key+" admitted");
                if(!key.equals("instance"))require(!(boolean)sourceMatch.invoke(null,clip,wrong,47L,12L,level),"frozen source contract mismatch admitted");
            }
            fixtures++;
        }
        int crouch=0,moving=0;for(int age=0;age<12;age++){int v=(int)posture.invoke(null,(double)age,12);if(v==1)crouch++;if(v==2)moving++;}
        require(crouch==6&&moving==6,"second actual187 has no crouch/moving split inside its duration");
        for(double age:new double[]{-1,12,16,Double.NaN})require((int)posture.invoke(null,age,12)==0,"inactive accepted shot drives posture");
        require((int)posture.invoke(null,1.,0)==0,"zero-duration packet drives posture");
        System.out.println("{\"native_action_fixtures\":"+fixtures+",\"predicate_checks\":"+checks+",\"actual_skin_or_render_replayed\":false,\"MC_launched\":false,\"passed\":true}");
    }
    private static void require(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
}
