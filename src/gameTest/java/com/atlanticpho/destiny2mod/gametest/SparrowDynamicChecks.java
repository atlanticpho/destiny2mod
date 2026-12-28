package com.atlanticpho.destiny2mod.gametest;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.mobility.*;
import org.joml.*;
final class SparrowDynamicChecks {
    private static Vector3f pivot(String p){return switch(p){case "leftArm"->new Vector3f(5,2,0);case "rightArm"->new Vector3f(-5,2,0);case "leftLeg"->new Vector3f(1.9f,12,0);case "rightLeg"->new Vector3f(-1.9f,12,0);default->new Vector3f();};}
    private static Vector3f pos(GuardianMotionClips.Clip c,String p){return new Vector3f(c.sample(p+".position",0)).add(pivot(p));}
    private static Quaternionf rot(GuardianMotionClips.Clip c,String p){var v=c.sample(p+".rotation",0);float r=(float)java.lang.Math.PI/180;return new Quaternionf().rotationZYX(v[2]*r,v[1]*r,v[0]*r);}
    static void all(){
        var held=GuardianMotionClips.get("sparrow/driver_seated");var r=rot(held,"torso");var upper=new Quaternionf(r).mul(EmoteClient.joint(new EmoteClient.Sample(held,0,1),"torso"));
        for(int frame=0;frame<=100;frame++)for(float lean:new float[]{-.12f,0,.12f}){
            float blend=frame/100f,w=blend*blend*(3-2*blend);var c=SparrowRiderPose.sample(held,blend,lean,-lean);var cr=rot(c,"torso");var cu=new Quaternionf(cr).mul(EmoteClient.joint(new EmoteClient.Sample(c,0,1),"torso"));
            for(String part:new String[]{"head","leftArm","rightArm","leftLeg","rightLeg"}){
                boolean top=!part.endsWith("Leg");var hinge=new Vector3f(0,top?6:12,0);
                var offset=pos(held,part).sub(pos(held,"torso").add(r.transform(new Vector3f(hinge))));(top?upper:r).transformInverse(offset);
                var local=pivot(part).sub(hinge).lerp(offset,w);
                var expected=pos(c,"torso").add(cr.transform(new Vector3f(hinge))).add((top?cu:cr).transform(local));
                if(!expected.isFinite()||expected.distance(pos(c,part))>.001)throw new IllegalStateException("Detached dynamic rider "+part+" frame="+frame+" error="+expected.distance(pos(c,part)));
            }
        }
        if(SparrowRiderPose.sample(held,1,0,0)!=held)throw new IllegalStateException("Idle driver pose changed");
    }
}
