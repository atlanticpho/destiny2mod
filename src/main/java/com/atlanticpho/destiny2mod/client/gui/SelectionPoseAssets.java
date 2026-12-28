package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.google.gson.JsonParser;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Matrix4f;
import java.util.*;

/** Additional world-space transforms authored in the supplied Blockbench pose. */
public final class SelectionPoseAssets extends SimplePreparableReloadListener<Map<GuardianClass,SelectionPoseAssets.Pose>> {
 public static final SelectionPoseAssets INSTANCE=new SelectionPoseAssets();
 record Pose(Map<String,Matrix4f> transforms,float[] bounds){}
 private static Map<GuardianClass,Pose> poses=Map.of();
 @Override protected Map<GuardianClass,Pose> prepare(ResourceManager manager,ProfilerFiller profiler){
  var result=new EnumMap<GuardianClass,Pose>(GuardianClass.class);
  manager.listResources("selection_poses",id->id.getNamespace().equals("destiny2mod")&&id.getPath().endsWith(".json")).forEach((id,resource)->{
   var file=id.getPath().substring("selection_poses/".length(),id.getPath().length()-5);
   GuardianClass kind;
   try{kind=GuardianClass.valueOf(file.toUpperCase(Locale.ROOT));}catch(IllegalArgumentException unrelated){return;}
   try(var reader=resource.openAsReader()){
    var root=JsonParser.parseReader(reader).getAsJsonObject();var matrices=new HashMap<String,Matrix4f>();float[] bounds=null;
    if(root.has("bounds")){
     var array=root.getAsJsonArray("bounds");bounds=new float[6];if(array.size()!=2)throw new IllegalArgumentException("Expected bounds pair");
     for(int i=0;i<6;i++){if(array.get(i/3).getAsJsonArray().size()!=3)throw new IllegalArgumentException("Expected bounds vector");bounds[i]=array.get(i/3).getAsJsonArray().get(i%3).getAsFloat();if(!Float.isFinite(bounds[i]))throw new IllegalArgumentException("Nonfinite bounds");}
    }
    for(var entry:root.getAsJsonObject("transforms").entrySet()){
     var array=entry.getValue().getAsJsonArray();
                var matrix=new Matrix4f();
                for(int i=0;i<16;i++)matrix.set(i/4,i%4,array.get(i).getAsFloat());
                matrices.put(entry.getKey(),matrix.determineProperties());
    }
    result.put(kind,new Pose(Map.copyOf(matrices),bounds));
   }catch(Exception error){throw new IllegalStateException("Cannot prepare selection pose "+id,error);}
  });
  return Map.copyOf(result);
 }
 @Override protected void apply(Map<GuardianClass,Pose> prepared,ResourceManager manager,ProfilerFiller profiler){poses=prepared;}
 static float[] bounds(GuardianClass kind){var pose=poses.get(kind);return pose==null?null:pose.bounds();}
 static Matrix4f get(GuardianClass kind,String bone){var pose=poses.get(kind);var matrix=pose==null?null:pose.transforms().get(bone);return matrix==null?new Matrix4f():matrix;}
 private SelectionPoseAssets(){}
}
