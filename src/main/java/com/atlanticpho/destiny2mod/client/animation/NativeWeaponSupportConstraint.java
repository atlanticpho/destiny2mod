package com.atlanticpho.destiny2mod.client.animation;

import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Matrix3f;

/** MC limb-length adapter for owned grip/support points. The sampled native
 * torso, legs, weapon orientation and elbow poles remain the animation source.
 * This is a proportion constraint, not a recovered original D2 IK scheduler. */
public final class NativeWeaponSupportConstraint {
    private static final float RAD=(float)Math.PI/180;
    private static final float UPPER=4,LOWER=5,REACH=UPPER+LOWER-1e-4f;
    public record Result(boolean applied,float leftError,float shift){}

    private static Quaternionf rotation(Map<String,float[]> p,String key){
        var v=p.get(key);
        var q=new Quaternionf();
        return v==null?q:q.rotationZYX(v[2]*RAD,v[1]*RAD,v[0]*RAD);
    }
    private static Vector3f shoulder(Map<String,float[]> p,boolean right){
        var v=p.get(right?"rightArm.position":"leftArm.position");
        return (v==null?new Vector3f():new Vector3f(v)).add(right?-5:5,2,0);
    }
    private static Vector3f palm(Vector3f shoulder,Quaternionf upper,Quaternionf lower,Vector3f dest,Vector3f segment){
        upper.transform(0,UPPER,0,segment);
        dest.set(shoulder).add(segment);
        return dest.add(lower.transform(0,LOWER,0,segment));
    }
    private static void projectOrigin(Vector3f center,Vector3f dest){
        dest.zero().sub(center);
        float n=dest.length();
        if(n>REACH)dest.mul(REACH/n).add(center);
        else dest.zero();
    }
    private static Vector3f commonReach(Vector3f a,Vector3f b){
        var shift=new Vector3f();
        projectOrigin(a,shift);if(shift.distanceSquared(b)<=REACH*REACH)return shift;
        projectOrigin(b,shift);if(shift.distanceSquared(a)<=REACH*REACH)return shift;
        // Both outer constraints are active: their equal-radius intersection
        // is a circle. Project the origin into its plane and select its rim.
        var axis=shift.set(b).sub(a);float distance=axis.length();axis.div(distance);
        var center=new Vector3f(a).add(b).mul(.5f);var radial=new Vector3f(center).negate();radial.fma(-radial.dot(axis),axis);
        if(radial.lengthSquared()<1e-10f){radial.set(1,0,0).fma(-axis.x,axis);if(radial.lengthSquared()<1e-10f)radial.set(0,0,1).fma(-axis.z,axis);}
        return center.fma((float)Math.sqrt(Math.max(0,REACH*REACH-distance*distance*.25f)),radial.normalize());
    }
    private static void innerReach(Vector3f shift,Vector3f center,Vector3f other){
        float minimum=Math.abs(UPPER-LOWER)+1e-3f;
        float distanceSquared=shift.distanceSquared(center);
        if(distanceSquared>=minimum*minimum)return;
        var u=new Vector3f(shift).sub(center);
        var axis=new Vector3f(other).sub(center);float separation=axis.length();axis.div(separation);
        if(distanceSquared<1e-10f)u.set(axis);else u.normalize();
        // Nearest point on the inner reach sphere that also stays in the other
        // arm's outer reach sphere. Avoid an impossible fully folded MC limb.
        float cosine=(separation*separation+minimum*minimum-REACH*REACH)/(2*separation*minimum);
        if(u.dot(axis)<cosine){
            var tangent=shift.set(u).fma(-u.dot(axis),axis);
            if(tangent.lengthSquared()<1e-10f){tangent.set(1,0,0).fma(-axis.x,axis);if(tangent.lengthSquared()<1e-10f)tangent.set(0,0,1).fma(-axis.z,axis);}
            cosine=Math.clamp(cosine,-1,1);u.set(axis).mul(cosine).fma((float)Math.sqrt(1-cosine*cosine),tangent.normalize());
        }
        shift.set(center).fma(minimum,u);
    }
    private static Quaternionf align(Quaternionf source,Vector3f direction,Vector3f x,Vector3f z){
        var y=direction.normalize();
        source.transform(0,0,1,z);z.fma(-z.dot(y),y);
        if(z.lengthSquared()<1e-8f){source.transform(1,0,0,z);z.fma(-z.dot(y),y);}
        z.normalize();y.cross(z,x).normalize();z.set(x).cross(y).normalize();
        return source.setFromNormalized(new Matrix3f(x,y,z));
    }
    private static void angles(Map<String,float[]> p,String key,Quaternionf q){
        q.normalize();double x=q.x,y=q.y,z=q.z,w=q.w,sx=2*(w*x+y*z),cx=1-2*(x*x+y*y),cy=Math.hypot(sx,cx);
        p.put(key,new float[]{(float)((cy>1e-8?Math.atan2(sx,cx):0)/RAD),(float)(Math.atan2(2*(w*y-z*x),cy)/RAD),
            (float)((cy>1e-8?Math.atan2(2*(w*z+x*y),1-2*(y*y+z*z)):Math.atan2(2*(w*z-x*y),1-2*(x*x+z*z)))/RAD)});
    }
    private static void limb(Map<String,float[]> p,boolean right,Vector3f target,Vector3f shoulder,
                             Quaternionf upper,Quaternionf lower,Vector3f direction){
        target.sub(shoulder,direction);
        float distance=direction.length();direction.div(distance);
        var pole=upper.transform(0,1,0,new Vector3f());pole.fma(-pole.dot(direction),direction);
        if(pole.lengthSquared()<1e-8f){upper.transform(1,0,0,pole);pole.fma(-pole.dot(direction),direction);}
        // Re-orthogonalize after cancellation near a folded/straight limb.
        // Normalizing the residual alone magnifies float roundoff into reach error.
        direction.cross(pole,pole).normalize().cross(direction).normalize();
        float reach=Math.clamp(distance,Math.abs(UPPER-LOWER)+1e-4f,REACH);
        float along=(UPPER*UPPER-LOWER*LOWER+reach*reach)/(2*reach),height=(float)Math.sqrt(Math.max(0,UPPER*UPPER-along*along));
        var u=new Vector3f(direction).mul(along).fma(height,pole);
        var l=direction.mul(reach).sub(u);
        var x=shoulder; // The shoulder has already been subtracted from the target.
        var ru=align(upper,u,x,pole);
        var rl=align(lower,l,x,pole);
        // The relative rotation uses the unnormalized upper orientation.
        var joint=new Quaternionf(ru).invert().mul(rl);
        angles(p,right?"rightArm.rotation":"leftArm.rotation",ru);
        angles(p,right?"rightArm.joint_rotation":"leftArm.joint_rotation",joint);
        var d=joint.transform(0,1,0,pole);
        p.put(right?"rightArm.bend":"leftArm.bend",new float[]{
            (float)(Math.atan2(d.x,d.z)/RAD),(float)(Math.acos(Math.clamp(d.y,-1,1))/RAD),0});
    }
    public static Result fit(Map<String,float[]> pose,Vector3f supportFromGrip){
        // The mount owns supportFromGrip. Only the local contact may be changed.
        var left=new Vector3f(supportFromGrip);
        var shift=solve(pose,left,false);
        if(shift==null)return new Result(false,0,0);
        float length=shift.length();
        var upper=rotation(pose,"leftArm.rotation");
        var lower=rotation(pose,"leftArm.joint_rotation");
        upper.mul(lower,lower);
        var support=shoulder(pose,false);
        return new Result(true,palm(support,upper,lower,support,shift).distance(left),length);
    }
    /** The bow caller supplies its own mutable grip delta. */
    static boolean fitBow(Map<String,float[]> pose,Vector3f gripFromSupport){
        return solve(pose,gripFromSupport,true)!=null;
    }
    // left starts as the contact delta and ends as the corrected support point.
    private static Vector3f solve(Map<String,float[]> pose,Vector3f left,boolean bow){
        if(!pose.containsKey("weapon.rotation")||!pose.containsKey("leftArm.joint_rotation")||!pose.containsKey("rightArm.joint_rotation"))return null;
        var rightShoulder=shoulder(pose,true);
        var leftShoulder=shoulder(pose,false);
        var rightUpper=rotation(pose,"rightArm.rotation");
        var rightLower=rotation(pose,"rightArm.joint_rotation");
        rightUpper.mul(rightLower,rightLower);
        var leftUpper=rotation(pose,"leftArm.rotation");
        var leftLower=rotation(pose,"leftArm.joint_rotation");
        leftUpper.mul(leftLower,leftLower);
        var world=rotation(pose,"weapon.rotation");
        rightLower.mul(world,world);
        world.transform(left);
        var right=new Vector3f();
        var a=new Vector3f();
        if(bow){
            palm(leftShoulder,leftUpper,leftLower,right,a).add(left);
            right.sub(left,left);
        }else{
            palm(rightShoulder,rightUpper,rightLower,right,a);
            right.add(left,left);
        }
        rightShoulder.sub(right,a);
        var b=new Vector3f(leftShoulder).sub(left);
        if(!a.isFinite()||!b.isFinite()||a.distance(b)>2*REACH)return null;
        var shift=commonReach(a,b);
        innerReach(shift,a,b);innerReach(shift,b,a);
        right.add(shift);left.add(shift);
        if(!right.isFinite()||!left.isFinite()||!shift.isFinite()||right.distance(rightShoulder)<1.0001f||left.distance(leftShoulder)<1.0001f)return null;
        limb(pose,true,right,rightShoulder,rightUpper,rightLower,a);
        limb(pose,false,left,leftShoulder,leftUpper,leftLower,b);
        var newForearm=rotation(pose,"rightArm.rotation").mul(rotation(pose,"rightArm.joint_rotation"));
        angles(pose,"weapon.rotation",newForearm.invert().mul(world));
        return shift;
    }
    private NativeWeaponSupportConstraint(){}
}
