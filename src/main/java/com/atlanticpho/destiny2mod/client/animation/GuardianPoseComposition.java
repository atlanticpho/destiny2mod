package com.atlanticpho.destiny2mod.client.animation;

import java.util.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** MC layer adapter. Original native layer weights/IK are not claimed here. */
public final class GuardianPoseComposition {
    private static final String[] HAND_ROTATIONS={"leftHand.rotation","rightHand.rotation"};
    private static final String[] WEAPON={"weapon.position","weapon.rotation","weapon.left_wrist_position","weapon.wrist_source_contract"};
    private static final String[] HAND_ANCHORS={"weapon.mc_hand_anchor_contract","weapon.mc_right_hand_anchor_pixels",
            "weapon.mc_left_hand_anchor_pixels","weapon.mc_source_grip_in_locator_blocks"};
    private static final float RAD=(float)(Math.PI/180);
    public static Map<String,float[]> snapshot(GuardianMotionClips.Clip clip,float time) {
        var pose=HashMap.<String,float[]>newHashMap(clip.tracks().size());
        for(String key:clip.tracks().keySet())pose.put(key,clip.sample(key,time));
        return pose;
    }
    public static GuardianMotionClips.Clip frozen(Map<String,float[]> pose) {
        var tracks=HashMap.<String,List<GuardianMotionClips.Frame>>newHashMap(pose.size());
        for(var e:pose.entrySet()){
            var v=e.getValue();tracks.put(e.getKey(),List.of(new GuardianMotionClips.Frame(0,v[0],v[1],v[2])));
        }
        return new GuardianMotionClips.Clip(1,Map.copyOf(tracks),true,0,0,GuardianMotionClips.Interpolation.LINEAR);
    }
    /** Retain the base pelvis/legs; place the authored upper pose in that pelvis frame. */
    public static GuardianMotionClips.Clip upperBody(GuardianMotionClips.Clip base,
            GuardianMotionClips.Clip action,float time,float weight) {
        var walking=snapshot(base,0);var casting=snapshot(action,time);
        var from=rotation(casting.get("torso.rotation"));var to=rotation(walking.get("torso.rotation"));
        var fromHip=from.transform(new Vector3f(0,12,0)).add(vector(casting.get("torso.position")));
        var toHip=to.transform(new Vector3f(0,12,0)).add(vector(walking.get("torso.position")));
        var delta=to.mul(from.invert());
        var overlay=new HashMap<>(walking);
        overlayPart(casting,overlay,delta,fromHip,toHip,0,0,"head.position","head.rotation","head.joint_rotation","head.bend");
        overlayPart(casting,overlay,delta,fromHip,toHip,5,2,"leftArm.position","leftArm.rotation","leftArm.joint_rotation","leftArm.bend");
        overlayPart(casting,overlay,delta,fromHip,toHip,-5,2,"rightArm.position","rightArm.rotation","rightArm.joint_rotation","rightArm.bend");
        // This is chest relative to pelvis, rather than replacing the base pelvis.
        var waist=casting.get("torso.joint_rotation");if(waist!=null)overlay.put("torso.joint_rotation",waist);
        if(casting.containsKey("weapon.position")&&casting.containsKey("weapon.rotation")) {
            // These channels are relative to this action's forearm. Moving
            // its arms into the base pelvis leaves that local relation intact.
            // Retaining the walk locator/wrist pair here attached the thrown
            // hammer to an unrelated pose after the arms had already changed.
            for(String key:WEAPON){
                var value=casting.get(key);
                if(value!=null)overlay.put(key,value);else overlay.remove(key);
            }
        }
        for(String key:HAND_ROTATIONS){
            var value=casting.get(key);if(value!=null)overlay.put(key,value);else overlay.remove(key);
        }
        // Geometry contracts cannot be interpolated, nor inherited from the
        // walking pose when an unfitted original action replaced its arms.
        var mixed=mixHandTransitions(walking,overlay,weight);
        for(String key:HAND_ANCHORS){
            var value=casting.get(key);if(value!=null)mixed.put(key,value);else mixed.remove(key);
        }
        // Rebuild sibling pivots after quaternion interpolation, keeping shoulders/hips connected.
        return connected(mixed);
    }
    private static void overlayPart(Map<String,float[]> casting,Map<String,float[]> overlay,Quaternionf delta,
            Vector3f fromHip,Vector3f toHip,float x,float y,String position,String rotation,String joint,String bend) {
        var point=vector(casting.get(position)).add(x,y,0).sub(fromHip);
        delta.transform(point).add(toHip).sub(x,y,0);
        overlay.put(position,new float[]{point.x,point.y,point.z});
        var orientation=rotation(casting.get(rotation));
        overlay.put(rotation,angles(delta.mul(orientation,orientation)));
        var value=casting.get(joint);if(value!=null)overlay.put(joint,value);
        value=casting.get(bend);if(value!=null)overlay.put(bend,value);
    }
    public static GuardianMotionClips.Clip connected(Map<String,float[]> pose) {
        return com.atlanticpho.destiny2mod.client.mobility.EmotePose.connected(pose);
    }
    /** Apply original action deltas to the current native hold, including its
     * wrist locator. Keep locomotion pelvis/legs and do not re-pin the left hand. */
    public static GuardianMotionClips.Clip weaponDelta(GuardianMotionClips.Clip base,
            GuardianMotionClips.Clip action,GuardianMotionClips.Clip reference,float time,float weight,boolean shot) {
        var mixed=HashMap.<String,float[]>newHashMap(base.tracks().size()+2);
        var before=new float[3];var value=new float[3];var origin=new float[3];
        var ref=shot?action:reference;
        for(String key:base.tracks().keySet()){
            if(key.equals("leftHand.rotation")||key.equals("rightHand.rotation"))continue;
            base.sample(key,0,before);
            var target=before;
            if((key.startsWith("leftArm.")||key.startsWith("rightArm.")||key.startsWith("weapon.")
                    ||key.equals("torso.joint_rotation")||key.startsWith("head."))
                    &&(key.endsWith("rotation")||key.endsWith(".position"))
                    &&action.sample(key,time,value)!=null&&ref.sample(key,0,origin)!=null){
                if(key.endsWith("rotation")){
                    target=angles(rotation(value).mul(rotation(origin).invert()).mul(rotation(before)));
                }else{
                    for(int i=0;i<3;i++)value[i]=before[i]+value[i]-origin[i];
                    target=value;
                }
            }
            var channel=SourceSwordPose.mixChannel(key,before,target,weight);
            if(channel!=null)mixed.put(key,channel);
        }
        for(String key:HAND_ROTATIONS){
            var original=base.sample(key,0,before);
            var hand=action.sample(key,time,value)!=null&&ref.sample(key,0,origin)!=null
                    ?angles(rotation(value).mul(rotation(origin).invert()).mul(rotation(original))):null;
            var channel=mixHand(original,hand,weight);
            if(channel!=null)mixed.put(key,channel);
        }
        return connected(mixed);
    }
    /** Native body transitions retain the original shared mix for every other
     * channel. Missing Hand endpoints fade through MC identity, never clone H. */
    public static Map<String,float[]> mixHandTransitions(Map<String,float[]> from,Map<String,float[]> to,float weight){
        var mixed=HashMap.<String,float[]>newHashMap(Math.max(from.size(),to.size()));
        for(var e:from.entrySet()){
            var key=e.getKey();var value=transition(key,e.getValue(),to.get(key),weight);
            if(value!=null)mixed.put(key,value);
        }
        for(var e:to.entrySet()){
            var key=e.getKey();
            if(from.containsKey(key))continue;
            var value=transition(key,null,e.getValue(),weight);
            if(value!=null)mixed.put(key,value);
        }
        return mixed;
    }
    private static float[] mixHand(float[] first,float[] second,float weight){
        if(weight<=0||weight>=1){var value=weight<=0?first:second;return value==null?null:value.clone();}
        return first==null&&second==null?null:angles(rotation(first).slerp(rotation(second),weight));
    }
    private static float[] transition(String key,float[] first,float[] second,float weight){
        return key.equals("leftHand.rotation")||key.equals("rightHand.rotation")
            ?mixHand(first,second,weight):SourceSwordPose.mixChannel(key,first,second,weight);
    }
    /** Blend only the contributing channels. The two direction clips are sampled
     * at their entry times without constructing intermediate snapshot maps. */
    static GuardianMotionClips.Clip drift(GuardianMotionClips.Clip idle,float time,
            GuardianMotionClips.Clip primary,GuardianMotionClips.Clip secondary,float blend,float weight){
        var keys=new HashSet<>(idle.tracks().keySet());
        keys.addAll(primary.tracks().keySet());
        if(secondary!=null)keys.addAll(secondary.tracks().keySet());
        var pose=HashMap.<String,float[]>newHashMap(keys.size());
        var base=new float[3];var a=new float[3];var b=new float[3];
        for(String key:keys){
            var direction=primary.sample(key,0,a);
            if(secondary!=null){
                var other=secondary.sample(key,0,b);
                if(direction!=null||other!=null)direction=transition(key,direction,other,blend);
            }
            var walking=idle.sample(key,time,base);
            if(walking==null&&direction==null)continue;
            var value=transition(key,walking,direction,weight);
            if(value!=null)pose.put(key,value);
        }
        return connected(pose);
    }
    private static Vector3f vector(float[] v){return v==null?new Vector3f():new Vector3f(v);}
    private static Quaternionf rotation(float[] v){return v==null?new Quaternionf():new Quaternionf().rotationZYX(v[2]*RAD,v[1]*RAD,v[0]*RAD);}
    private static float[] angles(Quaternionf q) {
        q.normalize();double x=q.x,y=q.y,z=q.z,w=q.w;
        double sx=2*(w*x+y*z),cx=1-2*(x*x+y*y),cy=Math.hypot(sx,cx);
        return new float[]{(float)((cy>1e-8?Math.atan2(sx,cx):0)/RAD),(float)(Math.atan2(2*(w*y-z*x),cy)/RAD),
            (float)((cy>1e-8?Math.atan2(2*(w*z+x*y),1-2*(y*y+z*z)):Math.atan2(2*(w*z-x*y),1-2*(x*x+z*z)))/RAD)};
    }
    private GuardianPoseComposition(){}
}
