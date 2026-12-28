package com.atlanticpho.destiny2mod.client.animation.statemachine;

import java.util.HashMap;
import java.util.Map;
import com.google.gson.JsonObject;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Blade-only MC proportion adapter. The six-pixel lower torso represents the
 * whole source pelvis-to-spine_3 chain, rather than stretching its first short
 * pelvis-to-spine_1 link to half the MC torso. This does not alter the native
 * rig, the source chest/limb rotations, or the actor's physical root motion. */
public final class NativeBladeBarrageBodyPose {
    private static final String PELVIS="body.blade_pelvis_rotation";
    private static final float RAD=(float)(Math.PI/180);
    private record Part(String position,String rotation,String joint,String bend,float x,float y){}
    private static final Part[] PARTS={
        new Part("torso.position","torso.rotation","torso.joint_rotation","torso.bend",0,0),
        new Part("head.position","head.rotation","head.joint_rotation","head.bend",0,0),
        new Part("leftArm.position","leftArm.rotation","leftArm.joint_rotation","leftArm.bend",5,2),
        new Part("rightArm.position","rightArm.rotation","rightArm.joint_rotation","rightArm.bend",-5,2),
        new Part("leftLeg.position","leftLeg.rotation","leftLeg.joint_rotation","leftLeg.bend",1.9f,12),
        new Part("rightLeg.position","rightLeg.rotation","rightLeg.joint_rotation","rightLeg.bend",-1.9f,12)
    };
    private static final String[] LOCATORS={"weapon.rotation","leftHand.rotation","rightHand.rotation"};
    private final int pelvisBone,chestBone;

    public NativeBladeBarrageBodyPose(JsonObject rig){
        pelvisBone=bone(rig,"b_pelvis");chestBone=bone(rig,"b_spine_3");
    }

    Map<String,float[]> retarget(double[][] completed,Map<String,float[]> result){
        // sample transfers its own mutable channel map and receives the frozen result.
        var pelvis=rotation(result,"torso.rotation");
        var chest=rotation(result,"torso.joint_rotation");pelvis.mul(chest,chest);
        double[] a=completed[pelvisBone],b=completed[chestBone];
        // Native +X forward/+Y left/+Z up -> MC +X left/+Y down/-Z forward.
        var y=new Vector3f((float)(a[5]-b[5]),(float)(b[6]-a[6]),(float)(b[4]-a[4]));
        put(result,PELVIS,angles(pelvis));
        if(!y.isFinite()||y.lengthSquared()<=1e-12f)return Map.copyOf(result);
        y.normalize();
        var x=pelvis.transform(new Vector3f(1,0,0));float projection=x.dot(y);
        x.sub(y.x*projection,y.y*projection,y.z*projection);
        if(!x.isFinite()||x.lengthSquared()<=1e-12f)return Map.copyOf(result);
        x.normalize();
        var z=new Vector3f(x).cross(y);
        var lower=new Quaternionf().setFromNormalized(new Matrix3f().setColumn(0,x).setColumn(1,y).setColumn(2,z)).normalize();
        put(result,"torso.rotation",angles(lower));
        var joint=new Quaternionf(lower).invert().mul(chest);
        put(result,"torso.joint_rotation",angles(joint));
        var hip=pelvis.transform(0,12,0,x).add(vector(result,"torso.position"));
        var origin=hip.sub(lower.transform(0,12,0,y),y);
        var waist=hip.sub(lower.transform(0,6,0,z),z);
        put(result,"torso.position",origin);
        var point=origin;
        for(int i=1;i<=3;i++){
            var part=PARTS[i];
            put(result,part.position,chest.transform(point.set(part.x,part.y,0).sub(0,6,0)).add(waist).sub(part.x,part.y,0));
        }
        putBend(result,"torso.bend",joint);
        return Map.copyOf(result);
    }

    /** Facts captured from this actual completed sample, without resampling. */
    public Map<String,Object> evidence(double[][] completed,Map<String,float[]> actual){
        double[] a=completed[pelvisBone],b=completed[chestBone];
        var chord=new Vector3f((float)(a[5]-b[5]),(float)(b[6]-a[6]),(float)(b[4]-a[4]));
        if(chord.lengthSquared()>1e-12f)chord.normalize();
        var lower=rotation(actual,"torso.rotation");var axis=lower.transform(new Vector3f(0,1,0));
        var hip=lower.transform(new Vector3f(0,12,0)).add(vector(actual,"torso.position"));
        return Map.of("MC_adapter","source_pelvis_to_spine3_chord_for_six_pixel_lower_torso",
            "source_pelvis_bone",pelvisBone,"source_chest_bone",chestBone,
            "source_lower_torso_axis_MC",new float[]{chord.x,chord.y,chord.z},
            "actual_lower_torso_axis_MC",new float[]{axis.x,axis.y,axis.z},
            "actual_hip_pixels",new float[]{hip.x,hip.y,hip.z},
            "actual_pelvis_basis_rotation_MC_degrees",actual.containsKey(PELVIS)?actual.get(PELVIS).clone():new float[0],
            "hip_pivots_keep_original_pelvis_basis",actual.containsKey(PELVIS));
    }

    /** Fade this completed pose once, retaining a distinct original pelvis
     * basis for the sibling hip pivots. A generic torso-based reconstruction
     * would rotate the hips again when only the lumbar adapter changed. */
    public static Map<String,float[]> fade(Map<String,float[]> source,float weight){
        if(!Float.isFinite(weight)||weight<0||weight>1)throw new IllegalArgumentException("Blade lifetime weight required");
        if(weight==1)return source;
        var result=new HashMap<>(source);
        var pelvis=new Quaternionf().slerp(rotation(source,PELVIS),weight);
        var sourceLower=rotation(source,"torso.rotation");
        var hip=sourceLower.transform(new Vector3f(0,12,0)).add(vector(source,"torso.position"));
        hip=new Vector3f(0,12,0).lerp(hip,weight);
        var lower=new Quaternionf().slerp(sourceLower,weight);
        var torsoJoint=new Quaternionf().slerp(rotation(source,"torso.joint_rotation"),weight);
        var origin=new Vector3f(hip).sub(lower.transform(new Vector3f(0,12,0)));
        var waist=new Vector3f(hip).sub(lower.transform(new Vector3f(0,6,0)));
        var chest=new Quaternionf(lower).mul(torsoJoint);
        var point=new Vector3f();
        var current=new Quaternionf();
        for(int i=0;i<PARTS.length;i++){
            var part=PARTS[i];
            if(i==0)point.set(origin);
            else if(i<4)chest.transform(point.set(part.x,part.y,0).sub(0,6,0)).add(waist);
            else pelvis.transform(point.set(part.x,part.y,0).sub(0,12,0)).add(hip);
            put(result,part.position,point.sub(part.x,part.y,0));
            put(result,part.rotation,angles(i==0?lower:current.identity().slerp(rotation(source,part.rotation),weight)));
            if(i!=1){
                var joint=i==0?torsoJoint:current.identity().slerp(rotation(source,part.joint),weight);
                put(result,part.joint,angles(joint));
                putBend(result,part.bend,joint);
            }
        }
        put(result,PELVIS,angles(pelvis));put(result,"body.bend",new Vector3f());
        if(source.containsKey("weapon.position"))put(result,"weapon.position",vector(source,"weapon.position").mul(weight));
        for(String key:LOCATORS)
            if(source.containsKey(key))put(result,key,angles(current.identity().slerp(rotation(source,key),weight)));
        return Map.copyOf(result);
    }
    private static Vector3f vector(Map<String,float[]> values,String key){var v=values.get(key);return v==null?new Vector3f():new Vector3f(v);}
    private static Quaternionf rotation(Map<String,float[]> values,String key){var v=vector(values,key).mul(RAD);return new Quaternionf().rotationZYX(v.z,v.y,v.x);}
    private static Vector3f angles(Quaternionf q){return new Vector3f((float)Math.atan2(2*(q.w*q.x+q.y*q.z),1-2*(q.x*q.x+q.y*q.y)),(float)Math.asin(Math.clamp(2*(q.w*q.y-q.z*q.x),-1,1)),(float)Math.atan2(2*(q.w*q.z+q.x*q.y),1-2*(q.y*q.y+q.z*q.z))).div(RAD);}
    private static void put(Map<String,float[]> values,String key,Vector3f value){values.put(key,new float[]{value.x,value.y,value.z});}
    private static void putBend(Map<String,float[]> values,String part,Quaternionf joint){var d=joint.transform(new Vector3f(0,1,0));put(values,part,new Vector3f((float)Math.toDegrees(Math.atan2(d.x,d.z)),(float)Math.toDegrees(Math.acos(Math.clamp(d.y,-1,1))),0));}
    private static int bone(JsonObject rig,String name){int hash=0x811c9dc5;for(int i=0;i<name.length();i++)hash=hash*16777619^name.charAt(i);String expected=String.format(java.util.Locale.ROOT,"%08X",hash);var rows=rig.getAsJsonArray("hierarchy");for(int i=0;i<rows.size();i++)if(rows.get(i).getAsJsonObject().get("hash").getAsString().equals(expected))return i;throw new IllegalArgumentException("Missing Blade torso bone "+name);}
}
