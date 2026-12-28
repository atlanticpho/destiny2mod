package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Scope inheritance used by the owned materials. Stage/register bindings are
 * applied before material TFX and static textures, matching native ordering.
 * This class never treats reflected all-zero CBs as live scene values.
 */
final class NativeSolarMcSharedBindings {
    record Frame(NativeSolarMcFrameBindings.Frame values,Map<String,Object> resources,
                 Map<String,float[]> worldGridValues,Map<String,float[]> worldGridBuffers,float[] originToWorld) {
        Frame { resources=NativeRenderBindings.snapshot(resources); }
        Frame withValues(NativeSolarMcFrameBindings.Frame current){
            return new Frame(current,resources,worldGridValues,worldGridBuffers,originToWorld);
        }
    }
    private final NativeSolarSourceAssets assets;
    private static final java.util.List<String> GRID_TEXTURES=java.util.List.of("40:5:texture","40:6:texture","40:7:texture");
    private static final java.util.List<String> SCOPES=java.util.List.of("frame","transparent");
    private record TextureBinding(String target,String source) {}
    private final Map<String,NativeSolarOwnedMaterialBindings.SamplerDescriptor> samplers;
    private final java.util.List<TextureBinding> textures;
    private final NativeSolarOriginalMath math;
    NativeSolarMcSharedBindings(NativeSolarSourceAssets assets,NativeSolarOriginalMath math) throws IOException {
        this.assets=assets;this.math=math;
        var scopes=assets.sceneData("frameScopes");
        var samplers=new HashMap<String,NativeSolarOwnedMaterialBindings.SamplerDescriptor>();
        var textures=new java.util.ArrayList<TextureBinding>();
        for(String stage:java.util.List.of("Vertex","Pixel")){
            for(String scope:SCOPES) {
                var definition=scopes.getAsJsonObject(scope);
                var source=definition.getAsJsonObject("source").getAsJsonObject("stages").getAsJsonObject(stage);
                for(var item:definition.getAsJsonObject("AST").getAsJsonObject(stage).getAsJsonArray("bindings")) {
                    var binding=item.getAsJsonObject();var expression=binding.getAsJsonObject("expression");
                    int slot=binding.get("encoded_target").getAsInt()&31;
                    if(binding.get("kind").getAsString().equals("sampler")) {
                        int index=expression.get("index").getAsInt();JsonObject descriptor=null;
                        var sourceSamplers=source.getAsJsonArray("samplers");
                        if(sourceSamplers!=null)for(var sampler:sourceSamplers)if(sampler.getAsJsonObject().get("index").getAsInt()==index)descriptor=sampler.getAsJsonObject();
                        //The scope declares global sampler0 but does not carry
                        //its device descriptor. MC owns the shared scene/depth
                        //textures: use an explicit linear/clamp host policy.
                        //Authored material sampler bindings still override it.
                        if(descriptor==null)descriptor=mcSceneSampler(index);
                        samplers.put("frame:"+stage+":s"+slot,NativeSolarOwnedMaterialBindings.SamplerDescriptor.prepare(descriptor));
                    } else {
                        String key=expression.get("extern").getAsInt()+":"+expression.get("index").getAsInt()+":"+expression.get("kind").getAsString();
                        textures.add(new TextureBinding("frame:"+stage+":t"+slot,key));
                    }
                }
            }
        }
        this.samplers=Map.copyOf(samplers);this.textures=java.util.List.copyOf(textures);
    }

    @NativeRenderLayout.FrameEntry
    Frame bind(NativeSolarMcFrameBindings.Frame frame,Map<String,Object> actualScene,
               NativeSolarMcLightRenderer.GridView lights,float[] castOffsetToCommon,
               float[] mcTransparentAdvanced,Map<String,float[]> mcTransparentScalars) {
        return bind(frame,actualScene,lights,castOffsetToCommon,mcTransparentAdvanced,mcTransparentScalars,1);
    }
    @NativeRenderLayout.FrameEntry
    Frame bind(NativeSolarMcFrameBindings.Frame frame,Map<String,Object> actualScene,
               NativeSolarMcLightRenderer.GridView lights,float[] castOffsetToCommon,
               float[] mcTransparentAdvanced,Map<String,float[]> mcTransparentScalars,float scaleToCommon) {
        if(castOffsetToCommon.length!=3||mcTransparentAdvanced.length!=32)
            throw new IllegalArgumentException("Concrete cast origin and consumed transparent rows required");
        Map<String,float[]> values=new HashMap<>();
        values.putAll(mcTransparentScalars);
        var sourceProbe=lights.probe96();
        // Keep the producer's lattice for raster consumers. Merely translating
        // its unsnapped origin is insufficient: the native shader floors it
        // separately at every cascade. Raster object/view transforms move into
        // this world basis; particle simulation retains its local frame.
        var worldGridValues=NativeSolarLightGridFrame.probeRows(sourceProbe,scaleToCommon);
        var worldGridBuffers=Map.of("Vertex",bindScope("player_centered_cascaded_grid","Vertex",worldGridValues),
                "Pixel",bindScope("player_centered_cascaded_grid","Pixel",worldGridValues));
        float[] originToWorld=new float[3];
        for(int i=0;i<3;i++)originToWorld[i]=castOffsetToCommon[i]/scaleToCommon;
        // Cast-local origins use the original unscaled probe. Keep snapshots
        // independent, including untouched lanes and the two scalar offsets.
        values.putAll(worldGridValues);
        for(int row=0;row<2;row++){
            var key=row==0?"96:0:vec4":"96:1:vec4";var lanes=values.get(key).clone();values.put(key,lanes);
            for(int i=0;i<3;i++)lanes[i]=(sourceProbe.getFloat(row*16+i*4)-castOffsetToCommon[i])/scaleToCommon;
        }
        Map<String,Object> resources=new HashMap<>();
        resources.put("mc:source_to_common_scale",scaleToCommon);
        for(int i=0;i<3;i++) {
            var grid=lights.grids().get(i);
            resources.put(GRID_TEXTURES.get(i),new NativeSolarOwnedMaterialBindings.SourceResourceView(grid.dimension(),grid.scalarKind(),grid));
        }
        var inputs=NativeRenderBindings.overlay(frame.scalarProviders(),values);
        var vertex=castBuffers("Vertex",inputs,mcTransparentAdvanced);
        var pixel=castBuffers("Pixel",inputs,mcTransparentAdvanced);
        resources.putAll(samplers);
        for(var binding:textures){
            Object view=resources.getOrDefault(binding.source(),actualScene.get(binding.source()));
            if(view!=null)resources.put(binding.target(),view);
        }
        //Owned particle CS reads the first ten rows of the same cast-local
        //probe layout. Only the binding register changes between source stages.
        var compute=Map.of("C_cb3",pixel.get("C_cb3"));
        var result=frame.extend(inputs,vertex,pixel,compute);
        return new Frame(result,NativeRenderBindings.overlay(actualScene,resources),Map.copyOf(worldGridValues),worldGridBuffers,originToWorld);
    }
    private Map<String,float[]> castBuffers(String stage,Map<String,float[]> inputs,float[] advanced){
        return Map.of("C_cb2",bindScope("transparent",stage,inputs),
                "C_cb3",bindScope("player_centered_cascaded_grid",stage,inputs),"C_cb8",advanced);
    }
    private float[] bindScope(String name,String stage,Map<String,float[]> values) {
        return NativeSolarSourceTfx.bind(assets.framePrograms(name).get(stage),values,math);
    }
    private static JsonObject mcSceneSampler(int index) {
        if(index!=0)throw new IllegalArgumentException("Unprovided shared scene sampler policy: "+index);
        var result=new JsonObject();result.addProperty("index",index);result.addProperty("filter",21);
        result.addProperty("address_u",3);result.addProperty("address_v",3);result.addProperty("address_w",3);
        result.addProperty("mip_bias",0);result.addProperty("min_lod",0);result.addProperty("max_lod",Float.MAX_VALUE);
        result.addProperty("max_anisotropy",1);var border=new com.google.gson.JsonArray();for(int i=0;i<4;i++)border.add(0);
        result.add("border_color",border);result.addProperty("origin","MC shared-scene linear/clamp policy; original global descriptor unconfirmed");
        return result;
    }
}
