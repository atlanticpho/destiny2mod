package com.atlanticpho.destiny2mod.client.animation;

import org.joml.Quaternionf;

/** Local BB shoulder rig projected into the first-person camera, without a game/render context. */
public record HunterFirstPersonPose(float x,float y,float z,Quaternionf rotation,Quaternionf elbow) {
    public static HunterFirstPersonPose sample(GuardianMotionClips.Clip clip,float tick) {
        if(clip==null)return null;
        float t=Math.clamp(tick,0,clip.length());
        float[] p=clip.sample("leftArm.position",t);
        if(p==null)return null;
        float x=-.48f+p[0]/16,y=-.30f-p[1]/16,z=-.40f-p[2]/16;
        var r=clip.sample("leftArm.rotation",t,p);
        if(r==null)return null;
        var shoulder=rotation(r);
        var j=clip.sample("leftArm.joint_rotation",t,p);
        return j==null?null:new HunterFirstPersonPose(x,y,z,shoulder,rotation(j));
    }
    private static Quaternionf rotation(float[] r){
        float unit=(float)(Math.PI/180);
        return new Quaternionf().rotationZYX(r[2]*unit,r[1]*unit,r[0]*unit);
    }
}
