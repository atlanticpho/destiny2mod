package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import java.util.Map;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Solar-only MC proportion adapter. Its two targets are the current original
 * completed pose's wrists, not a permanent grip/support lock. Native source
 * auxiliary weights and hand movement have already been evaluated upstream.
 * The skin arm pivots at0, bends at4, and its hand occupies8..10 MC pixels;
 * the mapped source Hand reference is the actual palm center. Original source
 * wrist tracks stay v1; successful MC fitting adds a distinct v2 palm contract.
 * This does not claim native live attachment scheduling. */
final class NativeSuperWristConstraint {
    private static final float RAD=(float)Math.PI/180,UPPER=4,REACH_MARGIN=1e-4f;
    private static final String[] REQUIRED={"weapon.rotation","weapon.position","weapon.left_wrist_position","weapon.wrist_source_contract",
            "rightArm.position","leftArm.position","rightArm.rotation","leftArm.rotation","rightArm.joint_rotation","leftArm.joint_rotation"};
    private static Vector3f value(Map<String,float[]> p,String key){return new Vector3f(p.get(key));}
    private static Quaternionf rotation(Map<String,float[]> p,String key){
        var v=p.get(key);
        return new Quaternionf().rotationZYX(v[2]*RAD,v[1]*RAD,v[0]*RAD);
    }
    private static Vector3f shoulder(Map<String,float[]> p,boolean right){
        return value(p,right?"rightArm.position":"leftArm.position").add(right?-5:5,2,0);
    }
    private static Quaternionf forearm(Map<String,float[]> p,boolean right){
        return rotation(p,right?"rightArm.rotation":"leftArm.rotation")
                .mul(rotation(p,right?"rightArm.joint_rotation":"leftArm.joint_rotation"));
    }
    static Vector3f palm(Vector3f shoulder,Quaternionf upper,Quaternionf lower,Vector3f localPalm){
        var hand=upper.transform(0,UPPER,0,new Vector3f()).add(shoulder);
        return hand.add(lower.transform(localPalm,new Vector3f()));
    }
    private static void put(Map<String,float[]> p,String key,Vector3f v){p.put(key,new float[]{v.x,v.y,v.z});}
    private static void angles(Map<String,float[]> p,String key,Quaternionf q){
        q.normalize();double x=q.x,y=q.y,z=q.z,w=q.w,sx=2*(w*x+y*z),cx=1-2*(x*x+y*y),cy=Math.hypot(sx,cx);
        p.put(key,new float[]{(float)((cy>1e-8?Math.atan2(sx,cx):0)/RAD),(float)(Math.atan2(2*(w*y-z*x),cy)/RAD),
            (float)((cy>1e-8?Math.atan2(2*(w*z+x*y),1-2*(y*y+z*z)):Math.atan2(2*(w*z-x*y),1-2*(x*x+z*z)))/RAD)});
    }
    private static Vector3f tangent(Vector3f axis,Vector3f reference){
        var v=reference.fma(-reference.dot(axis),axis);
        if(v.lengthSquared()<1e-10f){v.set(1,0,0).fma(-axis.x,axis);if(v.lengthSquared()<1e-10f)v.set(0,0,1).fma(-axis.z,axis);}
        // Re-orthogonalize after cancellation near a straight/folded limb;
        // normalizing that residual alone can amplify float reach error.
        return axis.cross(v,v).normalize().cross(axis).normalize();
    }
    private static Vector3f nearer(Vector3f best,Vector3f point,Vector3f a,Vector3f b,float minA,float maxA,float minB,float maxB){
        float da=point.distance(a),db=point.distance(b);
        if(!point.isFinite()||da<minA-REACH_MARGIN||da>maxA+REACH_MARGIN||db<minB-REACH_MARGIN||db>maxB+REACH_MARGIN)return best;
        if(best==null)return new Vector3f(point);
        if(point.lengthSquared()<best.lengthSquared())best.set(point);
        return best;
    }
    /** Nearest shared translation in the two limbs' reachable shells. A palm
     * is farther from its elbow than the wrist, so its inner radius is nonzero.
     * A minimum lies at zero, one spherical boundary, or their intersection. */
    private static Vector3f commonReach(Vector3f a,Vector3f b,float lowerA,float lowerB){
        float minA=Math.abs(UPPER-lowerA)+REACH_MARGIN,maxA=UPPER+lowerA-REACH_MARGIN;
        float minB=Math.abs(UPPER-lowerB)+REACH_MARGIN,maxB=UPPER+lowerB-REACH_MARGIN;
        var point=new Vector3f();
        float da=point.distance(a),db=point.distance(b);
        if(!(da<minA-REACH_MARGIN||da>maxA+REACH_MARGIN||db<minB-REACH_MARGIN||db>maxB+REACH_MARGIN))return point;
        Vector3f best=null;
        var direction=new Vector3f();
        for(int side=0;side<2;side++){
            var center=side==0?a:b;
            direction.set(center).negate();
            if(direction.lengthSquared()<1e-10f)direction.set(1,0,0);else direction.normalize();
            for(int edge=0;edge<2;edge++){
                float radius=side==0?(edge==0?minA:maxA):(edge==0?minB:maxB);
                best=nearer(best,point.set(center).fma(radius,direction),a,b,minA,maxA,minB,maxB);
            }
        }
        var axis=new Vector3f(b).sub(a);float distance=axis.length();
        if(distance<1e-6f)return best;
        axis.div(distance);
        for(int i=0;i<2;i++)for(int j=0;j<2;j++){
            float ra=i==0?minA:maxA,rb=j==0?minB:maxB;
            if(distance>ra+rb||distance<Math.abs(ra-rb))continue;
            float along=(ra*ra-rb*rb+distance*distance)/(2*distance);
            var center=point.set(a).fma(along,axis);
            float radius=(float)Math.sqrt(Math.max(0,ra*ra-along*along));
            best=nearer(best,center.fma(radius,tangent(axis,direction.set(center).negate())),a,b,minA,maxA,minB,maxB);
        }
        return best;
    }
    private static Quaternionf align(Quaternionf source,Vector3f y,Vector3f x,Vector3f z,Matrix3f basis){
        y.normalize();
        source.transform(0,0,1,z);z.fma(-z.dot(y),y);
        if(z.lengthSquared()<1e-8f){source.transform(1,0,0,z);z.fma(-z.dot(y),y);}
        z.normalize();x.set(y).cross(z).normalize();z.set(x).cross(y).normalize();
        return source.setFromNormalized(basis.set(x,y,z));
    }
    /** The solver owns target, shoulder, localPalm and both input rotations. */
    private static void limb(Map<String,float[]> p,boolean right,Vector3f target,Vector3f shoulder,
                             Vector3f localPalm,Quaternionf upper,Quaternionf lower,Matrix3f basis){
        var direction=target.sub(shoulder);float distance=direction.length();direction.div(distance);
        var pole=tangent(direction,upper.transform(0,1,0,shoulder));
        float lowerLength=localPalm.length();
        float reach=Math.clamp(distance,Math.abs(UPPER-lowerLength)+REACH_MARGIN,UPPER+lowerLength-REACH_MARGIN);
        float along=(UPPER*UPPER-lowerLength*lowerLength+reach*reach)/(2*reach);
        float height=(float)Math.sqrt(Math.max(0,UPPER*UPPER-along*along));
        var u=new Vector3f(direction).mul(along).fma(height,pole);
        var l=direction.mul(reach).sub(u);
        // The local second rod ends at (+/-side,5,0), not the forearm Y axis.
        // Align that rod while carrying the original forearm twist with it.
        localPalm.normalize();
        var palmAxis=new Quaternionf().rotationTo(0,1,0,localPalm.x,localPalm.y,localPalm.z);
        var ru=align(upper,u,pole,localPalm,basis);
        var rl=align(lower.mul(palmAxis),l,pole,localPalm,basis).mul(palmAxis.invert());
        var joint=ru.invert(palmAxis).mul(rl);
        angles(p,right?"rightArm.rotation":"leftArm.rotation",ru);
        angles(p,right?"rightArm.joint_rotation":"leftArm.joint_rotation",joint);
        var d=joint.transform(0,1,0,pole);
        p.put(right?"rightArm.bend":"leftArm.bend",new float[]{(float)(Math.atan2(d.x,d.z)/RAD),
                (float)(Math.acos(Math.clamp(d.y,-1,1))/RAD),0});
    }
    static boolean fit(Map<String,float[]> pose,Vector3f rightAnchor,Vector3f leftAnchor){
        return solve(pose,rightAnchor,leftAnchor,null);
    }
    static boolean fitGoldenContinuous(Map<String,float[]> pose,Vector3f rightAnchor,Vector3f leftAnchor,Vector3f gripInLocator){
        return gripInLocator!=null&&gripInLocator.isFinite()&&solve(pose,rightAnchor,leftAnchor,gripInLocator);
    }
    private static Vector3f converted(Vector3f source){
        return new Vector3f(NativeSkillMetric.blocks(source.x/16)*16,NativeSkillMetric.blocks(source.y/16)*16,
                NativeSkillMetric.blocks(source.z/16)*16);
    }
    private static boolean solve(Map<String,float[]> pose,Vector3f rightAnchor,Vector3f leftAnchor,Vector3f grip){
        if(rightAnchor==null||leftAnchor==null)return false;
        for(String key:REQUIRED){
            var v=pose.get(key);
            if(v==null||v.length!=3||!Float.isFinite(v[0])||!Float.isFinite(v[1])||!Float.isFinite(v[2]))return false;
        }
        var contract=pose.get("weapon.wrist_source_contract");
        if(contract[0]!=1||contract[1]!=16||contract[2]!=8)return false;
        var upper=rotation(pose,"rightArm.rotation");
        var lower=upper.mul(rotation(pose,"rightArm.joint_rotation"),new Quaternionf());
        var rawDelta=value(pose,"weapon.left_wrist_position");
        var delta=lower.transform(converted(rawDelta));
        var rightShoulder=shoulder(pose,true);var leftShoulder=shoulder(pose,false);
        var localRight=new Vector3f(rightAnchor).sub(0,UPPER,0);
        var localLeft=new Vector3f(leftAnchor).sub(0,UPPER,0);
        var right=palm(rightShoulder,upper,lower,grip==null?localRight:new Vector3f(0,4,0));
        // The left wrist follows its source trajectory, including during Golden Gun contact.
        var left=delta.add(right);
        var weapon=rotation(pose,"weapon.rotation");
        var offset=value(pose,"weapon.position");
        if(grip!=null){
            var contact=converted(offset).add(weapon.transform(new Vector3f(grip).mul(16)));
            right.add(lower.transform(contact));
        }
        var shift=commonReach(new Vector3f(rightShoulder).sub(right),new Vector3f(leftShoulder).sub(left),
                localRight.length(),localLeft.length());
        if(shift==null)return false;
        right.add(shift);left.add(shift);
        commit(pose,right,left,rightShoulder,leftShoulder,localRight,localLeft,upper,lower,weapon,offset,rawDelta);
        pose.put("weapon.mc_hand_anchor_contract",new float[]{grip==null?2:4,16,9});
        if(grip!=null)put(pose,"weapon.mc_source_grip_in_locator_blocks",grip);
        put(pose,"weapon.mc_right_hand_anchor_pixels",rightAnchor);
        put(pose,"weapon.mc_left_hand_anchor_pixels",leftAnchor);
        return true;
    }
    private static void commit(Map<String,float[]> pose,Vector3f right,Vector3f left,Vector3f rightShoulder,
                               Vector3f leftShoulder,Vector3f localRight,Vector3f localLeft,Quaternionf upper,
                               Quaternionf lower,Quaternionf weapon,Vector3f offset,Vector3f rawDelta){
        var leftUpper=rotation(pose,"leftArm.rotation");
        var leftLower=leftUpper.mul(rotation(pose,"leftArm.joint_rotation"),new Quaternionf());
        var weaponWorld=lower.mul(weapon,weapon);
        var weaponOffset=lower.transform(offset);
        var wristOffset=lower.transform(rawDelta);
        // Display deltas retain the completed world orientation after the arm fit.
        Quaternionf rightHand=pose.containsKey("rightHand.rotation")?rotation(pose,"rightHand.rotation"):null;
        Quaternionf leftHand=pose.containsKey("leftHand.rotation")?rotation(pose,"leftHand.rotation"):null;
        if(rightHand!=null)lower.mul(rightHand,rightHand);
        if(leftHand!=null)leftLower.mul(leftHand,leftHand);
        var basis=new Matrix3f();
        limb(pose,true,right,rightShoulder,localRight,upper,lower,basis);
        limb(pose,false,left,leftShoulder,localLeft,leftUpper,leftLower,basis);
        // Read the emitted Euler channels so all attachments use the same displayed frame.
        var inverse=forearm(pose,true).invert();
        if(rightHand!=null)angles(pose,"rightHand.rotation",inverse.mul(rightHand,rightHand));
        if(leftHand!=null)angles(pose,"leftHand.rotation",forearm(pose,false).invert().mul(leftHand));
        angles(pose,"weapon.rotation",inverse.mul(weaponWorld,weaponWorld));
        put(pose,"weapon.position",inverse.transform(weaponOffset));
        put(pose,"weapon.left_wrist_position",inverse.transform(wristOffset));
    }
    /** Golden-only MC head clearance, after the ordinary continuous P9 fit.
     * Both palms and the gun move together; only unreachable residual moves
     * the shoulder pivots. All world-space source orientations are retained. */
    static Vector3f goldenContactShoulderShift(Vector3f rightShoulder,Vector3f leftShoulder,
            Vector3f rightPalm,Vector3f leftPalm,float rightLength,float leftLength,Vector3f delta,
            Vector3f a,Vector3f b){
        if(!delta.isFinite())return null;
        if(delta.lengthSquared()==0)return new Vector3f();
        a.set(rightPalm).add(delta);b.set(leftPalm).add(delta);
        rightShoulder.sub(a,a);leftShoulder.sub(b,b);
        var shift=commonReach(a,b,rightLength,leftLength);
        return shift==null?null:shift.negate();
    }
    static boolean translateGoldenContact(Map<String,float[]> pose,Vector3f rightAnchor,Vector3f leftAnchor,Vector3f delta,Vector3f shoulderShift){
        if(rightAnchor==null||leftAnchor==null||delta==null||!delta.isFinite())return false;
        var contract=pose.get("weapon.mc_hand_anchor_contract");
        if(contract==null||contract.length!=3||contract[0]!=4||contract[1]!=16||contract[2]!=9)return false;
        if(delta.lengthSquared()==0){
            pose.put("weapon.mc_golden_contact_translation_pixels",new float[3]);
            pose.put("weapon.mc_golden_contact_shoulder_shift_pixels",new float[3]);return true;
        }
        if(shoulderShift==null)return false;
        var upper=rotation(pose,"rightArm.rotation");
        var lower=upper.mul(rotation(pose,"rightArm.joint_rotation"),new Quaternionf());
        var rightShoulder=shoulder(pose,true);var leftShoulder=shoulder(pose,false);
        var localRight=new Vector3f(rightAnchor).sub(0,UPPER,0);var localLeft=new Vector3f(leftAnchor).sub(0,UPPER,0);
        var right=palm(rightShoulder,upper,lower,localRight).add(delta);
        var leftUpper=rotation(pose,"leftArm.rotation");
        var left=palm(leftShoulder,leftUpper,leftUpper.mul(rotation(pose,"leftArm.joint_rotation"),new Quaternionf()),localLeft).add(delta);
        pose.put("weapon.mc_golden_contact_original_right_upper_rotation",pose.get("rightArm.rotation"));
        pose.put("weapon.mc_golden_contact_original_left_upper_rotation",pose.get("leftArm.rotation"));
        put(pose,"rightArm.position",rightShoulder.set(pose.get("rightArm.position")).add(shoulderShift));
        put(pose,"leftArm.position",leftShoulder.set(pose.get("leftArm.position")).add(shoulderShift));
        rightShoulder.add(-5,2,0);leftShoulder.add(5,2,0);
        commit(pose,right,left,rightShoulder,leftShoulder,localRight,localLeft,upper,lower,rotation(pose,"weapon.rotation"),
                value(pose,"weapon.position"),value(pose,"weapon.left_wrist_position"));
        put(pose,"weapon.mc_golden_contact_translation_pixels",delta);
        put(pose,"weapon.mc_golden_contact_shoulder_shift_pixels",shoulderShift);
        return true;
    }
    private NativeSuperWristConstraint(){}
}
