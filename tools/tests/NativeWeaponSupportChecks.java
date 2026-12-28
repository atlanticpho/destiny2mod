import com.atlanticpho.destiny2mod.client.animation.NativeWeaponSupportConstraint;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import org.joml.*;

/** Tests the production MC constraint against the actual admitted body samples
 * and each weapon's independently resolved source support point. */
public final class NativeWeaponSupportChecks {
    static Vector3f v(Map<String,float[]> p,String k){return new Vector3f(p.get(k));}
    static Quaternionf q(Map<String,float[]> p,String k){var v=v(p,k).mul((float)java.lang.Math.PI/180);return new Quaternionf().rotationZYX(v.z,v.y,v.x);}
    static Vector3f palm(Map<String,float[]> p,String arm){var r=q(p,arm+".rotation");return v(p,arm+".position").add(arm.equals("rightArm")?-5:5,2,0).add(r.transform(new Vector3f(0,4,0))).add(r.mul(q(p,arm+".joint_rotation")).transform(new Vector3f(0,5,0)));}
    static Quaternionf weapon(Map<String,float[]> p){return q(p,"rightArm.rotation").mul(q(p,"rightArm.joint_rotation")).mul(q(p,"weapon.rotation"));}
    public static void main(String[] args)throws Exception{
        var cases=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray();var gson=new Gson();float maxContact=0,maxRotation=0,maxShift=0;int failed=0;var failures=new ArrayList<String>();
        for(var value:cases){var row=value.getAsJsonObject();var pose=new HashMap<String,float[]>();
            row.getAsJsonObject("pose").entrySet().forEach(e->pose.put(e.getKey(),gson.fromJson(e.getValue(),float[].class)));
            var original=new HashMap<>(pose);var world=weapon(pose);var delta=new Vector3f(gson.fromJson(row.get("support_delta"),float[].class));
            var result=NativeWeaponSupportConstraint.fit(pose,delta);if(!result.applied()){failed++;failures.add(row.get("weapon")+" "+row.get("clip")+" "+row.get("time"));continue;}
            float contact=palm(pose,"leftArm").distance(palm(pose,"rightArm").add(weapon(pose).transform(new Vector3f(delta))));
            var x=world.transform(new Vector3f(0,0,1));float rotation=x.distance(weapon(pose).transform(new Vector3f(0,0,1)));
            maxContact=java.lang.Math.max(contact,maxContact);maxRotation=java.lang.Math.max(rotation,maxRotation);maxShift=java.lang.Math.max(result.shift(),maxShift);
            if(!Float.isFinite(contact)||contact>0.01||rotation>0.0001){
                var right=palm(original,"rightArm");var left=new Vector3f(right).add(world.transform(new Vector3f(delta)));
                var a=v(original,"rightArm.position").add(-5,2,0).sub(right);var b=v(original,"leftArm.position").add(5,2,0).sub(left);
                var common=NativeWeaponSupportConstraint.class.getDeclaredMethod("commonReach",Vector3f.class,Vector3f.class);common.setAccessible(true);var shift=(Vector3f)common.invoke(null,a,b);
                var inner=NativeWeaponSupportConstraint.class.getDeclaredMethod("innerReach",Vector3f.class,Vector3f.class,Vector3f.class);inner.setAccessible(true);inner.invoke(null,shift,a,b);inner.invoke(null,shift,b,a);
                System.out.println("distances="+shift.distance(a)+","+shift.distance(b)+" right target="+new Vector3f(right).add(shift)+" actual="+palm(pose,"rightArm"));
                throw new AssertionError(row.get("weapon")+" "+row.get("clip")+" time="+row.get("time")+" contact="+contact+" rotation="+rotation+" result="+result);
            }
            for(var e:original.entrySet())if(!e.getKey().startsWith("leftArm.")&&!e.getKey().startsWith("rightArm.")&&!e.getKey().equals("weapon.rotation")&&!Arrays.equals(e.getValue(),pose.get(e.getKey())))throw new AssertionError("Changed native body track "+e.getKey());
        }
        var report=Map.of("cases",cases.size(),"unreachable",failed,"max_contact_error_pixels",maxContact,"max_weapon_direction_error",maxRotation,"max_common_shift_pixels",maxShift,"failures",failures);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(report));System.out.println("cases="+cases.size()+" failed="+failed+" contact="+maxContact);
        if(failed!=0)throw new AssertionError("Unreachable admitted samples: "+failed);
    }
}
