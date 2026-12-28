package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.mobility.SparrowEntity;
import java.util.*;
import org.joml.*;
import java.lang.Math;

/** MC transition/dynamics adapter around the unmodified artist pose.
 * Compose the waist first, then place its children; never blend sibling pivots independently.
 */
public final class SparrowRiderPose {
    private record Part(String position,String rotation,String joint,String bend,float x,float y,boolean upper){
        Part(String name,float x,float y,boolean upper){
            this(name+".position",name+".rotation",name+".joint_rotation",name+".bend",x,y,upper);
        }
    }
    private static final Part[] PARTS={
        new Part("torso",0,0,false),new Part("head",0,0,true),
        new Part("leftArm",5,2,true),new Part("rightArm",-5,2,true),
        new Part("leftLeg",1.9f,12,false),new Part("rightLeg",-1.9f,12,false)
    };
    private static Vector3f value(GuardianMotionClips.Clip c,String key){float[] v=c.sample(key,0);return v==null?new Vector3f():new Vector3f(v);}
    private static Quaternionf rotation(GuardianMotionClips.Clip c,String key){var v=value(c,key).mul((float)Math.PI/180);return new Quaternionf().rotationZYX(v.z,v.y,v.x);}
    private static void put(Map<String,List<GuardianMotionClips.Frame>> tracks,String key,float x,float y,float z){tracks.put(key,List.of(new GuardianMotionClips.Frame(0,x,y,z)));}
    private static void angles(Map<String,List<GuardianMotionClips.Frame>> tracks,String key,Quaternionf q){
        // JOML 1.10.5 getEulerAnglesZYX uses +y*y in the X denominator.
        // That loses the composed pitch/roll and disconnects attached hips.
        double x=Math.atan2(2*(q.w*q.x+q.y*q.z),1-2*(q.x*q.x+q.y*q.y));
        double y=Math.asin(Math.clamp(2*(q.w*q.y-q.z*q.x),-1,1));
        double z=Math.atan2(2*(q.w*q.z+q.x*q.y),1-2*(q.y*q.y+q.z*q.z));
        put(tracks,key,(float)Math.toDegrees(x),(float)Math.toDegrees(y),(float)Math.toDegrees(z));
    }
    public record Base(GuardianMotionClips.Clip clip,Quaternionf[] rotations,Quaternionf[] joints,Vector3f[] local,Vector3f hip){}
    public static Base prepare(GuardianMotionClips.Clip held){
        var rotations=new Quaternionf[PARTS.length];var joints=new Quaternionf[PARTS.length];var local=new Vector3f[PARTS.length];
        for(int i=0;i<PARTS.length;i++){
            rotations[i]=rotation(held,PARTS[i].rotation);
            joints[i]=rotation(held,PARTS[i].joint);
        }
        var torso=value(held,"torso.position");
        var hip=rotations[0].transform(new Vector3f(0,12,0)).add(torso);
        var waist=rotations[0].transform(new Vector3f(0,6,0)).add(torso);
        var upper=new Quaternionf(rotations[0]).mul(joints[0]).invert();
        var lower=new Quaternionf(rotations[0]).invert();
        for(int i=1;i<PARTS.length;i++){
            Part part=PARTS[i];
            local[i]=(part.upper?upper:lower).transform(value(held,part.position).add(part.x,part.y,0).sub(part.upper?waist:hip));
        }
        return new Base(held,rotations,joints,local,hip);
    }
    public static GuardianMotionClips.Clip sample(GuardianMotionClips.Clip held,float seated,float pitch,float roll){
        if(seated>=1&&Math.abs(pitch)+Math.abs(roll)<.0001f)return held;
        return sample(prepare(held),seated,pitch,roll);
    }
    public static GuardianMotionClips.Clip sample(Base base,float seated,float pitch,float roll){
        var held=base.clip;
        if(seated>=1&&Math.abs(pitch)+Math.abs(roll)<.0001f)return held;
        seated=Math.clamp(seated,0,1);seated=seated*seated*(3-2*seated);
        var delta=new Quaternionf().rotationZYX(roll,0,pitch);
        var rotation=new Quaternionf();
        var torsoRotation=new Quaternionf(delta).mul(rotation.slerp(base.rotations[0],seated)).normalize();
        var torsoJoint=new Quaternionf().slerp(base.joints[0],seated).normalize();
        var baseHip=base.hip;
        var hip=new Vector3f(0,12,0).lerp(baseHip,seated);
        var work=new Vector3f(0,12,0);
        var torso=new Vector3f(hip).sub(torsoRotation.transform(work));
        var waist=torsoRotation.transform(new Vector3f(0,6,0)).add(torso);
        var upper=new Quaternionf(torsoRotation).mul(torsoJoint);
        var tracks=new HashMap<String,List<GuardianMotionClips.Frame>>(held.tracks());
        var joint=new Quaternionf();
        for(int i=0;i<PARTS.length;i++){
            Part part=PARTS[i];
            var position=torso;
            if(i!=0){
                work.set(part.x,part.y,0).sub(0,part.upper?6:12,0).lerp(base.local[i],seated);
                position=(part.upper?upper:torsoRotation).transform(work).add(part.upper?waist:hip);
            }
            put(tracks,part.position,position.x-part.x,position.y-part.y,position.z);
            if(i!=0)rotation.set(delta).mul(joint.identity().slerp(base.rotations[i],seated)).normalize();
            angles(tracks,part.rotation,i==0?torsoRotation:rotation);
            if(i!=1){
                var bend=i==0?torsoJoint:joint.identity().slerp(base.joints[i],seated).normalize();
                angles(tracks,part.joint,bend);
                var d=bend.transform(work.set(0,1,0));
                put(tracks,part.bend,(float)Math.toDegrees(Math.atan2(d.x,d.z)),(float)Math.toDegrees(Math.acos(Math.clamp(d.y,-1,1))),0);
            }
        }
        return new GuardianMotionClips.Clip(held.length(),Collections.unmodifiableMap(tracks),true,0,0);
    }
    public static float seated(SparrowEntity s,float partial){float t=Math.clamp(s.rideAge(partial)/SparrowEntity.TRANSITION_TICKS,0,1);return s.ridePhase()==SparrowEntity.MOUNTING?t:s.ridePhase()==SparrowEntity.DISMOUNTING?1-t:1;}
}
