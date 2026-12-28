package com.atlanticpho.destiny2mod.client.mobility;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import com.google.gson.Gson;
import net.minecraft.server.packs.resources.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
public final class SparrowAssets extends SimplePreparableReloadListener<FixedMesh.Chart[]> {
 public record Mesh(float[][] vertices,int[][] triangles) implements FixedMesh.TriangleInput {}
 static final ResourceLocation COLOR=ResourceLocation.parse("destiny2mod:textures/entity/sparrow/wayfarer_zero.png");
 private static final ResourceLocation GLOW=ResourceLocation.parse("destiny2mod:textures/entity/sparrow/wayfarer_zero_emission.png");
 private static FixedMesh.Chart[] mesh;
 public static FixedMesh.Chart[] current(){return mesh;}
 @Override protected FixedMesh.Chart[] prepare(ResourceManager manager,ProfilerFiller profiler){
  try(var reader=manager.getResourceOrThrow(ResourceLocation.parse("destiny2mod:models/sparrow/wayfarer_zero.json")).openAsReader()){
   var m=new Gson().fromJson(reader,Mesh.class);for(var v:m.vertices()){if(v.length!=8)throw new IllegalStateException("vertex");for(float f:v)if(!Float.isFinite(f))throw new IllegalStateException("nonfinite");}
   return new FixedMesh.Chart[]{new FixedMesh.Chart(FixedMesh.triangles(new Mesh[]{m},0,1),COLOR,GLOW,0)};
  }catch(Exception e){throw new IllegalStateException("Original Sparrow asset load failed",e);}
 }
 @Override protected void apply(FixedMesh.Chart[] m,ResourceManager resources,ProfilerFiller profiler){
  if(mesh!=null)for(var chart:mesh)chart.close();
  mesh=m;
 }
}
