package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.mobility.EmotePose;
import java.util.HashMap;
import java.util.Map;

/** Runs the real connected-pose and upper-body stages without a game world.
 * Source/geometry ownership must survive pivot rebuilding, but a new action
 * without a fitted grip must not inherit the preceding action's MC grip. */
public final class GoldenPoseContractCheck {
    private static final String LOOK="weapon.golden_look_contract";
    private static final String GRIP="weapon.mc_source_grip_in_locator_blocks";
    private static int checks;
    private static void same(GuardianMotionClips.Clip clip,String key,float[] expected){
        var actual=clip.sample(key,0);checks++;
        if(actual==null||!java.util.Arrays.equals(actual,expected))throw new AssertionError("Lost or blended "+key);
    }
    public static void main(String[] args){
        var values=new HashMap<String,float[]>();
        values.put("torso.rotation",new float[]{8,29,-1});
        values.put("rightArm.rotation",new float[]{-68,8,30});
        values.put("rightArm.joint_rotation",new float[]{-37,8,-19});
        values.put("weapon.position",new float[]{.5f,1.49f,.86f});
        values.put("weapon.rotation",new float[]{105,13,11});
        var look=new float[]{1,36,1};var grip=new float[]{.002f,.035f,-.012f};
        var palm=new float[]{4,16,9};
        values.put(LOOK,look);values.put(GRIP,grip);values.put("weapon.mc_hand_anchor_contract",palm);
        values.put("weapon.mc_right_hand_anchor_pixels",new float[]{-1,9,0});
        values.put("weapon.mc_left_hand_anchor_pixels",new float[]{1,9,0});
        var source=GuardianPoseComposition.frozen(values);
        for(float weight:new float[]{0,.35f,1}){
            var connected=EmotePose.sample(source,0,weight);
            same(connected,LOOK,look);same(connected,GRIP,grip);same(connected,"weapon.mc_hand_anchor_contract",palm);
        }
        var rebuilt=GuardianPoseComposition.connected(values);
        same(rebuilt,LOOK,look);same(rebuilt,GRIP,grip);
        if(NativeHunterGoldenMotion.aim(null,rebuilt,0)!=rebuilt)throw new AssertionError("Already aimed pose was composed again");checks++;
        var action=GuardianPoseComposition.frozen(Map.of("weapon.position",new float[3],"weapon.rotation",new float[3]));
        var replaced=GuardianPoseComposition.upperBody(rebuilt,action,0,.5f);
        same(replaced,LOOK,look);
        for(String key:new String[]{GRIP,"weapon.mc_hand_anchor_contract","weapon.mc_right_hand_anchor_pixels","weapon.mc_left_hand_anchor_pixels"}){
            if(replaced.tracks().containsKey(key))throw new AssertionError("Inherited stale geometry "+key);checks++;
        }
        System.out.println("{\"checks\":"+checks+",\"real_connected_and_upper_body_stages\":true,\"MC_run\":false}");
    }
}
