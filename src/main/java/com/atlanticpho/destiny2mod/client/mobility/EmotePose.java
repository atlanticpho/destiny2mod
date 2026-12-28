package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import java.util.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Rebuild sibling pivots after interpolation/blending so shoulders and hips cannot detach. */
public final class EmotePose {
    private record Part(String position,String rotation,String joint,String bend,float x,float y){}
    private static final Part[] PARTS={
        new Part("torso.position","torso.rotation","torso.joint_rotation","torso.bend",0,0),
        new Part("head.position","head.rotation","head.joint_rotation","head.bend",0,0),
        new Part("leftArm.position","leftArm.rotation","leftArm.joint_rotation","leftArm.bend",5,2),
        new Part("rightArm.position","rightArm.rotation","rightArm.joint_rotation","rightArm.bend",-5,2),
        new Part("leftLeg.position","leftLeg.rotation","leftLeg.joint_rotation","leftLeg.bend",1.9f,12),
        new Part("rightLeg.position","rightLeg.rotation","rightLeg.joint_rotation","rightLeg.bend",-1.9f,12)
    };
    private static final String[] HANDS={"leftHand.rotation","rightHand.rotation"};
    private static GuardianMotionClips.Clip previous,result;
    private static float previousTime,previousWeight;
    private static Vector3f value(java.util.function.Function<String,float[]> c,String key){var v=c.apply(key);return v==null?new Vector3f():new Vector3f(v);}
    private static Quaternionf rotation(java.util.function.Function<String,float[]> c,String key){var v=value(c,key).mul((float)Math.PI/180);return new Quaternionf().rotationZYX(v.z,v.y,v.x);}
    private static void put(Map<String,List<GuardianMotionClips.Frame>> tracks,String key,Vector3f v){tracks.put(key,List.of(new GuardianMotionClips.Frame(0,v.x,v.y,v.z)));}
    private static Vector3f angles(Quaternionf q){return new Vector3f(
        (float)Math.atan2(2*(q.w*q.x+q.y*q.z),1-2*(q.x*q.x+q.y*q.y)),
        (float)Math.asin(Math.clamp(2*(q.w*q.y-q.z*q.x),-1,1)),
        (float)Math.atan2(2*(q.w*q.z+q.x*q.y),1-2*(q.y*q.y+q.z*q.z))).mul(180/(float)Math.PI);}
    public static GuardianMotionClips.Clip sample(GuardianMotionClips.Clip source,float time,float weight){
        if(source==previous&&time==previousTime&&weight==previousWeight)return result;
        var ready=compose(key->source.sample(key,time),source.tracks().keySet(),source.length(),weight);
        previous=source;previousTime=time;previousWeight=weight;
        return result=ready;
    }
    public static GuardianMotionClips.Clip connected(Map<String,float[]> pose){
        return compose(pose::get,pose.keySet(),1,1);
    }
    private static GuardianMotionClips.Clip compose(java.util.function.Function<String,float[]> source,java.util.Set<String> keys,int length,float weight){
        var sourceTorso=rotation(source,"torso.rotation");
        var hip=sourceTorso.transform(new Vector3f(0,12,0)).add(value(source,"torso.position"));
        hip=new Vector3f(0,12,0).lerp(hip,weight);
        var torso=new Quaternionf().slerp(sourceTorso,weight);
        var waistJoint=new Quaternionf().slerp(rotation(source,"torso.joint_rotation"),weight);
        var origin=new Vector3f(hip).sub(torso.transform(new Vector3f(0,12,0)));
        var waist=torso.transform(new Vector3f(0,6,0)).add(origin);
        var upper=new Quaternionf(torso).mul(waistJoint);
        var tracks=new HashMap<String,List<GuardianMotionClips.Frame>>();
        var point=new Vector3f();
        var partRotation=new Quaternionf();
        for(int i=0;i<PARTS.length;i++){
            var part=PARTS[i];
            if(i==0)point.set(origin);
            else if(i<4)upper.transform(point.set(part.x,part.y,0).sub(0,6,0)).add(waist);
            else torso.transform(point.set(part.x,part.y,0).sub(0,12,0)).add(hip);
            put(tracks,part.position,point.sub(part.x,part.y,0));
            put(tracks,part.rotation,angles(i==0?torso:partRotation.identity().slerp(rotation(source,part.rotation),weight)));
            if(i!=1){
                var joint=i==0?waistJoint:partRotation.identity().slerp(rotation(source,part.joint),weight);
                put(tracks,part.joint,angles(joint));
                var d=joint.transform(point.set(0,1,0));
                put(tracks,part.bend,point.set((float)Math.toDegrees(Math.atan2(d.x,d.z)),(float)Math.toDegrees(Math.acos(Math.clamp(d.y,-1,1))),0));
            }
        }
        put(tracks,"body.bend",new Vector3f());
        // Named native weapon locator is forearm-relative, so rebuilding sibling
        // shoulder/hip pivots must retain it for the same pre-sampled held frame.
        if(keys.contains("weapon.position")&&keys.contains("weapon.rotation")) {
            put(tracks,"weapon.position",value(source,"weapon.position").mul(weight));
            put(tracks,"weapon.rotation",angles(new Quaternionf().slerp(rotation(source,"weapon.rotation"),weight)));
        }
        // Parsed Hand channels are MC display deltas G (source R*geometry H),
        // so fading the complete delta leaves no constant H at zero weight.
        for(String key:HANDS)if(weight>0&&keys.contains(key))
            put(tracks,key,angles(partRotation.identity().slerp(rotation(source,key),weight)));
        // The Solar proportion adapter needs the same completed original wrist
        // pair as its locator. Missing/blended legacy inputs stay inadmissible.
        for(String key:new String[]{"weapon.left_wrist_position","weapon.wrist_source_contract"})
            if(keys.contains(key))put(tracks,key,value(source,key).mul(weight));
        // Computed MC geometry is neither a source length nor a blendable pose
        // delta. Keep its exact contract while fading the visible body.
        for(String key:new String[]{"weapon.mc_hand_anchor_contract","weapon.mc_right_hand_anchor_pixels","weapon.mc_left_hand_anchor_pixels",
                "weapon.mc_source_grip_in_locator_blocks","weapon.golden_look_contract",
                "weapon.golden_action_contract","weapon.blade_current_body_contract"})
            if(keys.contains(key))put(tracks,key,value(source,key));
        return new GuardianMotionClips.Clip(length,Map.copyOf(tracks),true,0,0);
    }
}
