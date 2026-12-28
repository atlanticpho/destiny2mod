package com.atlanticpho.destiny2mod.client.animation;

import java.util.HashMap;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Explicit MC composition of original samples, not recovered D2 layer weights.
 * Locomotion owns pelvis/legs. Original guard head/arms remain chest-relative;
 * replacing limbs without this frame change would disconnect the shoulders. */
public final class SourceSwordGuardPose {
    private static final float RAD=(float)(Math.PI/180);
    public static Map<String,float[]> compose(Map<String,float[]> walking,Map<String,float[]> guarding) {
        var result=new HashMap<>(walking);
        var from=chest(guarding);var to=chest(walking);
        var delta=to.rotation.mul(from.rotation.invert());
        overlayPart(guarding,result,delta,from.position,to.position,0,0,"head.position","head.rotation","head.joint_rotation","head.bend");
        overlayPart(guarding,result,delta,from.position,to.position,5,2,"leftArm.position","leftArm.rotation","leftArm.joint_rotation","leftArm.bend");
        overlayPart(guarding,result,delta,from.position,to.position,-5,2,"rightArm.position","rightArm.rotation","rightArm.joint_rotation","rightArm.bend");
        for(var entry:guarding.entrySet())if(entry.getKey().startsWith("weapon."))result.put(entry.getKey(),entry.getValue());
        return result;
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
    private record Chest(Vector3f position,Quaternionf rotation){}
    private static Chest chest(Map<String,float[]> pose) {
        var pelvis=rotation(pose.get("torso.rotation"));
        return new Chest(pelvis.transform(new Vector3f(0,6,0)).add(vector(pose.get("torso.position"))),
            pelvis.mul(rotation(pose.get("torso.joint_rotation"))));
    }
    private static Vector3f vector(float[] v){return v==null?new Vector3f():new Vector3f(v[0],v[1],v[2]);}
    private static Quaternionf rotation(float[] v){return v==null?new Quaternionf():new Quaternionf().rotationZYX(v[2]*RAD,v[1]*RAD,v[0]*RAD);}
    private static float[] angles(Quaternionf q){
        double norm=Math.sqrt((double)q.x*q.x+(double)q.y*q.y+(double)q.z*q.z+(double)q.w*q.w);
        double x=q.x/norm,y=q.y/norm,z=q.z/norm,w=q.w/norm;
        double sinX=2*(w*x+y*z),cosX=1-2*(x*x+y*y),cosY=Math.hypot(sinX,cosX);
        return new float[]{(float)((cosY>1e-8?Math.atan2(sinX,cosX):0)/RAD),
            (float)(Math.atan2(2*(w*y-z*x),cosY)/RAD),
            (float)((cosY>1e-8?Math.atan2(2*(w*z+x*y),1-2*(y*y+z*z)):Math.atan2(2*(w*z-x*y),1-2*(x*x+z*z)))/RAD)};
    }
    private SourceSwordGuardPose(){}
}
