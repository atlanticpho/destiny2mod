package com.atlanticpho.destiny2mod.client.animation;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Replays completed native fixtures through the real transition/overlay boundary. */
public final class GoldenActionContractCheck {
    private static int checks;
    private static final String ACTION="weapon.golden_action_contract",LOOK="weapon.golden_look_contract";
    public static void main(String[] args)throws Exception {
        var assets=Path.of(args[0]);var cases=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject().getAsJsonArray("cases");
        var catalog=new HashMap<String,GuardianMotionClips.Clip>();
        for(String suffix:List.of("dca2827a_adb5","425966ed_ad56","f38df485_ada9"))
            for(String tail:List.of("","_reference")){
                String name="native_245114_priority_action_"+suffix+tail;
                catalog.put(name,GuardianMotionClips.parse(JsonParser.parseString(Files.readString(assets.resolve("guardian_animations/"+name+".json"))).getAsJsonObject()));
            }
        var field=GuardianMotionClips.class.getDeclaredField("clips");field.setAccessible(true);field.set(null,Map.copyOf(catalog));
        int fixtures=0;
        for(var item:cases){
            var input=item.getAsJsonObject();String name=input.get("action").getAsString();
            if(name.isEmpty()||input.get("action_weight").getAsFloat()<=0)continue;
            int id=name.contains("dca2827a")?186:name.contains("425966ed")?187:188;
            float time=input.get("action_time").getAsFloat(),weight=input.get("action_weight").getAsFloat();
            var pose=new HashMap<String,float[]>();
            for(var entry:input.getAsJsonObject("tracks").entrySet()){
                var values=entry.getValue().getAsJsonArray();pose.put(entry.getKey(),new float[]{values.get(0).getAsFloat(),values.get(1).getAsFloat(),values.get(2).getAsFloat()});
            }
            pose.put(LOOK,new float[]{1,input.get("bank").getAsFloat(),1});pose.put(ACTION,new float[]{id,time,weight});
            var completed=GuardianPoseComposition.frozen(pose);var action=catalog.get(name);
            require(NativeHunterGoldenMotion.actionDelta(completed,action,time,weight)==completed,"same native action was applied twice");
            require(NativeHunterGoldenMotion.actionDelta(completed,action,Math.nextUp(time),weight)!=completed,"different source time incorrectly reused contract");
            require(NativeHunterGoldenMotion.actionDelta(completed,action,time,Math.nextDown(weight))!=completed,"different source weight incorrectly reused contract");
            var old=new HashMap<String,float[]>(pose);old.put(ACTION,new float[]{id==186?188:186,time-1,weight*.5f});old.put(LOOK,new float[]{1,64,1});
            // Numeric geometry must keep its original interpolation while the
            // actual current source consumer owns the discrete action marker.
            old.put("weapon.position",new float[]{0,0,0});
            for(float alpha:new float[]{0,.001f,.25f,.75f,1}){
                var mixed=SourceSwordPose.mix(old,pose,alpha);var expected=alpha>0?pose:old;
                require(Arrays.equals(mixed.get(ACTION),expected.get(ACTION)),"action identity/time/weight was interpolated");
                require(Arrays.equals(mixed.get(LOOK),expected.get(LOOK)),"look consumer ownership was interpolated");
                if(alpha>0){var blended=GuardianPoseComposition.frozen(mixed);require(NativeHunterGoldenMotion.actionDelta(blended,action,time,weight)==blended,"transition re-entered legacy MC delta");}
                var point=mixed.get("weapon.position");for(int k=0;k<3;k++)require(Math.abs(point[k]-pose.get("weapon.position")[k]*alpha)<1e-5,"discrete fix changed geometry interpolation");
            }
            var noAction=new HashMap<String,float[]>(pose);noAction.remove(ACTION);noAction.remove(LOOK);
            for(float alpha:new float[]{.001f,.5f,1}){
                var mixed=SourceSwordPose.mix(pose,noAction,alpha);
                require(!mixed.containsKey(ACTION)&&!mixed.containsKey(LOOK),"previous source consumer survived actual retirement");
            }
            fixtures++;
        }
        if(fixtures<12)throw new AssertionError("Missing real complete native action fixtures");
        System.out.println("{\"native_completed_fixtures\":"+fixtures+",\"checks\":"+checks+",\"passed\":true,\"MC_launched\":false}");
    }
    private static void require(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
}
