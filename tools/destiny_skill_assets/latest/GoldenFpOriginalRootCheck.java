package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import org.joml.*;

/** Finite production-math replay against independent raw FP object poses. No MC. */
public final class GoldenFpOriginalRootCheck {
    private static float[] vector(JsonObject row,String key){var a=row.getAsJsonArray(key);float[] v=new float[a.size()];for(int i=0;i<v.length;i++)v[i]=a.get(i).getAsFloat();return v;}
    public static void main(String[] args)throws Exception{
        var data=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        float maxRoot=0,maxAngle=0,maxPalm=0,maxOldShift=0,minOldShift=Float.POSITIVE_INFINITY;
        int count=0,unreachable=0;var phases=new TreeSet<String>();
        var byPhase=new LinkedHashMap<String,float[]>();
        for(var v:data.getAsJsonArray("rows")){
            var row=v.getAsJsonObject();String phase=row.get("phase").getAsString();phases.add(phase);
            float[] a=vector(row,"arm"),s=vector(row,"socket"),g=vector(row,"grip"),p=vector(row,"raw_root"),q=vector(row,"raw_rotation");
            var source=new NativeGuardianFPAssets.Pose(new Vector3f(a[0],a[1],a[2]),new Quaternionf(a[3],a[4],a[5],a[6]),
                new Quaternionf(a[7],a[8],a[9],a[10]),a[11],a[12],new Quaternionf(a[13],a[14],a[15],a[16]));
            var placed=NativeHunterGoldenFpPose.place(source,new Vector3f(s[0],s[1],s[2]),new Quaternionf(s[3],s[4],s[5],s[6]),new Vector3f(g));
            float rootError=placed.root().distance(new Vector3f(p));
            var relative=new Quaternionf(q[0],q[1],q[2],q[3]).invert().mul(placed.rotation()).normalize();
            float angle=(float)(2*java.lang.Math.atan2(java.lang.Math.sqrt(relative.x*relative.x+relative.y*relative.y+relative.z*relative.z),java.lang.Math.abs(relative.w)));
            var oldRoot=NativeHunterGoldenFpPose.palm(source).sub(placed.rotation().transform(new Vector3f(g)));
            float oldShift=oldRoot.distance(new Vector3f(p));
            maxRoot=java.lang.Math.max(maxRoot,rootError);maxAngle=java.lang.Math.max(maxAngle,angle);
            maxOldShift=java.lang.Math.max(maxOldShift,oldShift);minOldShift=java.lang.Math.min(minOldShift,oldShift);
            var phaseValues=byPhase.computeIfAbsent(phase,k->new float[3]);phaseValues[0]=java.lang.Math.max(phaseValues[0],oldShift);
            phaseValues[1]=java.lang.Math.max(phaseValues[1],rootError);phaseValues[2]=java.lang.Math.max(phaseValues[2],placed.palmErrorBlocks());
            if(!placed.reachable())unreachable++;
            maxPalm=java.lang.Math.max(maxPalm,placed.palmErrorBlocks());
            if(!placed.root().isFinite()||!placed.rotation().isFinite()||!placed.arm().upper().isFinite()||!placed.arm().elbow().isFinite()
                    ||placed.arm().shoulder().distance(source.shoulder())>1e-7||placed.arm().upperLength()!=source.upperLength()||placed.arm().lowerLength()!=source.lowerLength())
                throw new AssertionError("Changed source shoulder/length or nonfinite output: "+phase);
            count++;
        }
        var result=new JsonObject();result.addProperty("native_source_rows",count);result.addProperty("original_FP_phases",phases.size());
        result.addProperty("maximum_source_root_error_blocks",maxRoot);result.addProperty("maximum_source_rotation_error_radians",maxAngle);
        result.addProperty("maximum_two_segment_palm_error_blocks",maxPalm);result.addProperty("unreachable_original_grips",unreachable);
        result.addProperty("previous_gun_translation_error_min_blocks",minOldShift);result.addProperty("previous_gun_translation_error_max_blocks",maxOldShift);
        var per=new JsonObject();byPhase.forEach((key,value)->{var r=new JsonObject();r.addProperty("previous_root_error_max_blocks",value[0]);r.addProperty("source_root_error_max_blocks",value[1]);r.addProperty("palm_error_max_blocks",value[2]);per.add(key,r);});result.add("per_phase",per);
        result.addProperty("camera_or_FOV_changed",false);result.addProperty("display_segments",2);result.addProperty("MC_launched",false);result.addProperty("visual_acceptance",false);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result)+"\n");
        if(phases.size()!=9||count!=434||maxRoot>2e-5||maxAngle>2e-5||maxPalm>2e-5||unreachable!=0)
            throw new AssertionError(result.toString());
        System.out.println(result);
    }
}
