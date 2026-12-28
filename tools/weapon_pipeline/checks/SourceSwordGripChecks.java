package com.atlanticpho.destiny2mod.client.animation;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import org.joml.*;

/** Source-track geometry invariant checks; no old decoder/exporter is invoked. */
public final class SourceSwordGripChecks {
    private static final float RAD=(float)(java.lang.Math.PI/180);
    private static Quaternionf r(float[] v){return new Quaternionf().rotationZYX(v[2]*RAD,v[1]*RAD,v[0]*RAD);}
    private record Mount(Vector3f palm,Vector3f grip,Quaternionf rotation){}
    private static Mount mount(Map<String,float[]> p){
        var upper=r(p.get("rightArm.rotation"));var lower=new Quaternionf(upper).mul(r(p.get("rightArm.joint_rotation")));
        var pos=p.get("rightArm.position");var shoulder=new Vector3f(pos[0]-5,pos[1]+2,pos[2]);
        var elbow=upper.transform(new Vector3f(0,4,0)).add(shoulder);
        var palm=lower.transform(new Vector3f(0,6,0)).add(elbow);var v=p.get("weapon.position");
        var grip=lower.transform(new Vector3f(v[0],v[1],v[2])).add(palm);
        return new Mount(palm,grip,new Quaternionf(lower).mul(r(p.get("weapon.rotation"))));
    }
    private static Vector3f chestPosition(Map<String,float[]> p){var v=p.get("torso.position");return r(p.get("torso.rotation")).transform(new Vector3f(0,6,0)).add(v[0],v[1],v[2]);}
    private static Quaternionf chestRotation(Map<String,float[]> p){return r(p.get("torso.rotation")).mul(r(p.get("torso.joint_rotation")));}
    private static Vector3f relative(Map<String,float[]> p,String part){
        var v=p.get(part+".position");return chestRotation(p).invert().transform(new Vector3f(v[0]+(part.equals("leftArm")?5:part.equals("rightArm")?-5:0),v[1]+(part.endsWith("Arm")?2:0),v[2]).sub(chestPosition(p)));
    }
    public static void main(String[] args)throws Exception{
        int clips=0,samples=0;double maxPalm=0,maxGrip=0,maxBlade=0,maxOldGap=0;
        var folder=Path.of(args[0],"src/main/resources/assets/destiny2mod/guardian_animations/swords");
        var poses=new ArrayList<Map<String,float[]>>();var guards=new ArrayList<Map<String,float[]>>();
        try(var paths=Files.list(folder)){
            for(var file:paths.filter(p->p.toString().endsWith(".json")).sorted().toList()){
                var json=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                var tracks=json.getAsJsonObject("tracks");var times=tracks.getAsJsonArray("weapon.position");clips++;
                for(int i=0;i<times.size();i++){
                    var p=new HashMap<String,float[]>();
                    for(var e:tracks.entrySet()) {var row=e.getValue().getAsJsonArray().get(i).getAsJsonArray();p.put(e.getKey(),new float[]{row.get(1).getAsFloat(),row.get(2).getAsFloat(),row.get(3).getAsFloat()});}
                    poses.add(new HashMap<>(p));if(i==0&&Set.of("80a8a7b1.json","80a8ab83.json").contains(file.getFileName().toString()))guards.add(new HashMap<>(p));
                    var old=mount(p);maxOldGap=java.lang.Math.max(maxOldGap,old.palm.distance(old.grip));
                    var untouched=new HashMap<>(p);SourceSwordGrip.fit(p);var fitted=mount(p);
                    maxPalm=java.lang.Math.max(maxPalm,fitted.palm.distance(fitted.grip));
                    maxGrip=java.lang.Math.max(maxGrip,old.palm.distance(fitted.grip));
                    // A blade point beyond the longest installed sword catches
                    // orientation errors that an origin-only check would miss.
                    var point=new Vector3f(0,-50,15);
                    var oldTip=old.rotation.transform(new Vector3f(point)).add(old.palm);
                    var newTip=fitted.rotation.transform(new Vector3f(point)).add(fitted.grip);
                    maxBlade=java.lang.Math.max(maxBlade,oldTip.distance(newTip));
                    for(var e:untouched.entrySet())if(!e.getKey().equals("weapon.position")&&!Arrays.equals(p.get(e.getKey()),e.getValue()))throw new AssertionError("Original rotation/arm track changed");
                    samples++;
                }
            }
        }
        if(maxPalm>1e-5||maxGrip>.0001||maxBlade>.001)throw new AssertionError("Geometry invariant: palm="+maxPalm+" grip="+maxGrip+" blade="+maxBlade);
        double guardError=0,axisError=0;int composed=0;
        for(var walk:poses)for(var guard:guards){
            var result=SourceSwordGuardPose.compose(walk,guard);
            for(String part:new String[]{"head","leftArm","rightArm"}){
                guardError=java.lang.Math.max(guardError,relative(result,part).distance(relative(guard,part)));
                var a=chestRotation(guard).invert().mul(r(guard.get(part+".rotation"))).transform(new Vector3f(1,0,0));
                var b=chestRotation(result).invert().mul(r(result.get(part+".rotation"))).transform(new Vector3f(1,0,0));
                axisError=java.lang.Math.max(axisError,a.distance(b));
            }
            for(var e:walk.entrySet())if(e.getKey().startsWith("torso.")||e.getKey().startsWith("leftLeg.")||e.getKey().startsWith("rightLeg."))if(!Arrays.equals(e.getValue(),result.get(e.getKey())))throw new AssertionError("Original gait changed");
            if(!Arrays.equals(guard.get("weapon.rotation"),result.get("weapon.rotation")))throw new AssertionError("Guard sword rotation changed");
            SourceSwordGrip.fit(result);if(mount(result).palm.distance(mount(result).grip)>1e-5)throw new AssertionError("Composed palm detached");composed++;
        }
        if(guards.size()!=2||guardError>.0001||axisError>.0001)throw new AssertionError("Chest-relative guard: "+guardError+", "+axisError+" guards="+guards.size());
        var result=new JsonObject();result.addProperty("status","PASS");result.addProperty("clips",clips);result.addProperty("original_samples",samples);
        result.addProperty("old_maximum_palm_gap_pixels",maxOldGap);result.addProperty("new_maximum_palm_gap_pixels",maxPalm);
        result.addProperty("maximum_palm_mount_error_pixels",maxGrip);result.addProperty("maximum_preserved_blade_orientation_error_pixels",maxBlade);
        result.addProperty("original_ik_recovered",false);result.addProperty("source_animation_files_modified",false);result.addProperty("old_decoder_or_exporter_used",false);
        result.addProperty("guard_gait_compositions",composed);result.addProperty("maximum_guard_chest_relative_error_pixels",guardError);result.addProperty("maximum_guard_chest_relative_axis_error",axisError);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
    }
}
