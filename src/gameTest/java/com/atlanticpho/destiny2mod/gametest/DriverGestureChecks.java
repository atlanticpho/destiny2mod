package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.mobility.SparrowEntity;
import org.joml.*;

/** Check all interpolated runtime poses, not just the author's keyframes. */
final class DriverGestureChecks {
    private static Vector3f position(GuardianMotionClips.Clip clip,String part,float t){
        var v=clip.sample(part+".position",t);
        return new Vector3f(v[0],v[1],v[2]).add(switch(part){
            case "leftArm"->new Vector3f(5,2,0);case "rightArm"->new Vector3f(-5,2,0);
            case "leftLeg"->new Vector3f(1.9f,12,0);case "rightLeg"->new Vector3f(-1.9f,12,0);default->new Vector3f();});
    }
    private static Quaternionf rotation(GuardianMotionClips.Clip clip,String part,float t){
        var v=clip.sample(part+".rotation",t);float r=(float)java.lang.Math.PI/180;
        return new Quaternionf().rotationZYX(v[2]*r,v[1]*r,v[0]*r);
    }
    private static void check(boolean ok,String why){if(!ok)throw new IllegalStateException(why);}
    static void all(){
        var held=GuardianMotionClips.get("sparrow/rider");
        var baseR=rotation(held,"torso",0);
        var baseUpper=new Quaternionf(baseR).mul(EmoteClient.joint(new EmoteClient.Sample(held,0,1),"torso"));
        var hip=position(held,"torso",0).add(baseR.transform(new Vector3f(0,12,0)));
        var waist=position(held,"torso",0).add(baseR.transform(new Vector3f(0,6,0)));
        for(int kind=0;kind<4;kind++){
            var clip=GuardianMotionClips.get("sparrow/"+SparrowEntity.gestureClip(kind));
            check(clip!=null&&clip.length()==SparrowEntity.gestureTicks(kind),"gesture clock/resource mismatch "+kind);
            for(float t=0;t<=clip.length();t+=.125f){
                var r=rotation(clip,"torso",t);var upper=new Quaternionf(r).mul(EmoteClient.joint(new EmoteClient.Sample(clip,t,1),"torso"));
                for(String part:new String[]{"head","leftArm","rightArm","leftLeg","rightLeg"}){
                    boolean top=!part.endsWith("Leg");
                    var offset=position(held,part,0).sub(top?waist:hip);
                    (top?baseUpper:baseR).transformInverse(offset);
                    var expected=position(clip,"torso",t).add(r.transform(new Vector3f(0,top?6:12,0)))
                        .add((top?upper:r).transform(offset));
                    check(expected.distance(position(clip,part,t))<.04f,"interpolated detached "+part+" gesture="+kind+" time="+t);
                }
            }
            for(String part:new String[]{"torso","head","leftArm","rightArm","leftLeg","rightLeg"}){
                check(position(clip,part,0).distance(position(held,part,0))<.001f,"gesture entry changes artist pose");
                check(position(clip,part,clip.length()).distance(position(held,part,0))<.01f,"gesture exit changes artist pose");
                check(java.lang.Math.abs(rotation(clip,part,clip.length()).dot(rotation(held,part,0)))>.99999f,"gesture fails to restore rotation");
            }
        }
    }
}
