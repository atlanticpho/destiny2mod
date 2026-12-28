package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas;
import com.google.gson.*;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.*;
import java.util.*;
import org.lwjgl.opengl.*;

/** Actual MC producer entry/return GL + Mojang + Iris cache comparison.
 * Bounded to two successful draws/material after the separate hot timing window.
 * The first lazy source texture loads and reload are explicitly outside this audit. */
public final class SourceOpaquePbrStateWitness {
    private static boolean installed,active,entered;
    private static String pending;
    private static long beforeUpdates;
    private static Map<String,List<Integer>> before;
    private static final Map<String,Integer> COUNTS=new LinkedHashMap<>();
    private static final JsonArray SAMPLES=new JsonArray();
    private SourceOpaquePbrStateWitness(){}
    public static void start(){active=true;COUNTS.clear();while(!SAMPLES.isEmpty())SAMPLES.remove(SAMPLES.size()-1);}
    public static void before(String tag){
        installed=true;entered=false;if(!active||COUNTS.getOrDefault(tag,0)>=2)return;
        pending=tag;beforeUpdates=updates(tag);before=capture();entered=true;
    }
    public static void after(boolean success){
        if(!entered)return;entered=false;var after=capture();
        if(!before.equals(after))throw new AssertionError("Actual opaque PBR GL/Mojang/Iris state differs: before="+new Gson().toJson(before)+" after="+new Gson().toJson(after));
        if(!success||updates(pending)==beforeUpdates)return;
        var row=new JsonObject();row.addProperty("material",pending);row.addProperty("frame",com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq());
        row.addProperty("equal",true);row.add("before",new Gson().toJsonTree(before));row.add("after",new Gson().toJsonTree(after));SAMPLES.add(row);COUNTS.merge(pending,1,Integer::sum);
    }
    public static JsonObject finish(Set<String> required){
        active=false;require(installed,"actual producer mixin must be installed");
        for(String tag:required)require(COUNTS.getOrDefault(tag,0)>0,"actual restored source material "+tag);
        var out=new JsonObject();out.addProperty("actual_client",true);out.addProperty("mixin_installed",installed);out.addProperty("exact_state_comparisons",SAMPLES.size());
        out.addProperty("outside_hot_timing_window",true);out.addProperty("cold_lazy_texture_upload_and_reload_excluded",true);
        out.add("samples_by_material",new Gson().toJsonTree(COUNTS));out.add("actual_entry_return_states",SAMPLES.deepCopy());out.addProperty("status","PASS");return out;
    }
    private static void require(boolean yes,String why){if(!yes)throw new AssertionError("Opaque PBR state: "+why);}
    private static long updates(String tag){var materials=(Map<?,?>)SourceOpaquePbrAtlas.snapshotForTest().get("materials");var row=(Map<?,?>)materials.get(tag);return row==null?0:((Number)row.get("updates")).longValue();}
    private static Map<String,List<Integer>> capture(){
        var out=new LinkedHashMap<String,List<Integer>>();
        for(int kind:new int[]{GL30.GL_DRAW_FRAMEBUFFER_BINDING,GL30.GL_READ_FRAMEBUFFER_BINDING,GL20.GL_CURRENT_PROGRAM,
            GL30.GL_VERTEX_ARRAY_BINDING,GL15.GL_ARRAY_BUFFER_BINDING,GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING,GL13.GL_ACTIVE_TEXTURE,GL11.GL_DEPTH_WRITEMASK,GL11.GL_FRONT_FACE})out.put("gl"+kind,List.of(GL11.glGetInteger(kind)));
        for(var row:List.of(new int[]{GL11.GL_VIEWPORT,4},new int[]{GL11.GL_SCISSOR_BOX,4},new int[]{GL11.GL_POLYGON_MODE,2})){
            int[] v=new int[row[1]];GL11.glGetIntegerv(row[0],v);out.put("vector"+row[0],Arrays.stream(v).boxed().toList());
        }
        for(int kind:new int[]{GL11.GL_DEPTH_TEST,GL11.GL_CULL_FACE,GL11.GL_SCISSOR_TEST,GL30.GL_FRAMEBUFFER_SRGB,GL30.GL_RASTERIZER_DISCARD})out.put("cap"+kind,List.of(GL11.glIsEnabled(kind)?1:0));
        for(int i=0;i<3;i++){
            out.put("blend"+i,List.of(GL30.glIsEnabledi(GL11.GL_BLEND,i)?1:0));var mask=org.lwjgl.BufferUtils.createByteBuffer(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,i,mask);
            out.put("color_mask"+i,List.of((int)mask.get(0),(int)mask.get(1),(int)mask.get(2),(int)mask.get(3)));
        }
        int activeUnit=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        try{for(int i=0;i<16;i++){GL13.glActiveTexture(GL13.GL_TEXTURE0+i);out.put("unit"+i,List.of(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D),GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,i)));}}
        finally{GL13.glActiveTexture(activeUnit);}
        for(int i=0;i<12;i++)out.put("render_system_sampler"+i,List.of(RenderSystem.getShaderTexture(i)));
        out.put("render_system_program",List.of(RenderSystem.getShader()==null?-1:RenderSystem.getShader().getId()));
        out.put("render_system_mv_bits",bits(RenderSystem.getModelViewMatrix().get(new float[16])));out.put("render_system_projection_bits",bits(RenderSystem.getProjectionMatrix().get(new float[16])));
        out.put("mojang_active_unit",List.of(GlStateManager._getActiveTexture()));
        try{
            var cache=field(GlStateManager.class,"TEXTURES").get(null);var bindings=new ArrayList<Integer>();
            for(int i=0;i<Array.getLength(cache);i++){var texture=Array.get(cache,i);bindings.add(field(texture.getClass(),"binding").getInt(texture));}out.put("mojang_texture_cache",bindings);
            for(String name:new String[]{"iris$program","iris$drawFramebuffer","iris$readFramebuffer"})out.put(name,List.of(field(GlStateManager.class,name).getInt(null)));
            Object manager=Class.forName("net.irisshaders.iris.Iris").getMethod("getPipelineManager").invoke(null);
            Object pipeline=((Optional<?>)manager.getClass().getMethod("getPipeline").invoke(manager)).orElseThrow();
            out.put("iris_main_bound",List.of(field(pipeline.getClass(),"isMainBound").getBoolean(pipeline)?1:0));
        }catch(ReflectiveOperationException e){throw new AssertionError("Cannot inspect actual Mojang/Iris caches",e);}
        return out;
    }
    private static List<Integer> bits(float[] v){var out=new ArrayList<Integer>();for(float x:v)out.add(Float.floatToRawIntBits(x));return out;}
    private static Field field(Class<?> owner,String name)throws NoSuchFieldException{
        for(Class<?> type=owner;type!=null;type=type.getSuperclass())try{var f=type.getDeclaredField(name);if(f.trySetAccessible())return f;}catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(owner.getName()+"."+name);
    }
}
