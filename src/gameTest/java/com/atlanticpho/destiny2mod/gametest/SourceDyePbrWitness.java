package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.*;
import java.lang.reflect.*;
import java.util.*;

/** No texture readback in the timing window. Timestamp results are polled later;
 * state/cache snapshots and their allocations are outside the measured method. */
public final class SourceDyePbrWitness {
    private static final int COUNT=120;
    private record Pending(int start,int end){}
    private static final List<Double> CPU=new ArrayList<>(),GPU=new ArrayList<>();
    private static final Deque<Pending> PENDING=new ArrayDeque<>();
    private static ResourceLocation selected;
    private static long startNs,startUpdates;
    private static int queryStart,queryEnd,restored;
    private static Map<String,List<Integer>> state;
    private static boolean entered,installed;
    public static void begin(ResourceLocation color){
        if(!installed)throw new AssertionError("Load destiny2mod.source-dye-pbr-smoke.mixins.json for actual producer profiling");
        end();CPU.clear();GPU.clear();restored=0;selected=color;
    }
    public static void end(){
        selected=null;entered=false;
        for(var p:PENDING){GL15.glDeleteQueries(p.start);GL15.glDeleteQueries(p.end);}PENDING.clear();
    }
    public static void before(ResourceLocation color){
        installed=true;entered=false;poll();
        if(selected==null||!selected.equals(color)||CPU.size()>=COUNT)return;
        state=capture();startUpdates=NativeDynamicDyePbr.updates();
        queryStart=GL15.glGenQueries();queryEnd=GL15.glGenQueries();GL33.glQueryCounter(queryStart,GL33.GL_TIMESTAMP);
        entered=true;startNs=System.nanoTime();
    }
    public static void after(ResourceLocation color){
        if(!entered)return;long elapsed=System.nanoTime()-startNs;entered=false;
        GL33.glQueryCounter(queryEnd,GL33.GL_TIMESTAMP);
        var after=capture();
        if(!state.equals(after))throw new AssertionError("Dynamic PBR raw GL/Mojang/Iris state was not restored. Before="+new Gson().toJson(state)+" after="+new Gson().toJson(after));
        if(NativeDynamicDyePbr.updates()>startUpdates){CPU.add(elapsed/1e6);PENDING.addLast(new Pending(queryStart,queryEnd));restored++;}
        else{GL15.glDeleteQueries(queryStart);GL15.glDeleteQueries(queryEnd);}
        poll();
    }
    private static void poll(){
        while(!PENDING.isEmpty()){
            var p=PENDING.peekFirst();if(GL15.glGetQueryObjecti(p.end,GL15.GL_QUERY_RESULT_AVAILABLE)==0)return;
            long a=GL33.glGetQueryObjectui64(p.start,GL15.GL_QUERY_RESULT),b=GL33.glGetQueryObjectui64(p.end,GL15.GL_QUERY_RESULT);
            GPU.add((b-a)/1e6);GL15.glDeleteQueries(p.start);GL15.glDeleteQueries(p.end);PENDING.removeFirst();
        }
    }
    public static boolean complete(){poll();return CPU.size()>=COUNT&&GPU.size()>=COUNT;}
    public static JsonObject report(){
        if(!complete())throw new AssertionError("Insufficient real producer samples");
        var row=new JsonObject();row.addProperty("actual_update_frames",CPU.size());row.addProperty("exact_state_restore_samples",restored);
        row.add("cpu_submit_ms",statistics(CPU));row.add("gpu_elapsed_ms",statistics(GPU));
        row.addProperty("no_texture_readback_in_timing",true);row.addProperty("state_snapshots_outside_cpu_gpu_timing",true);
        row.addProperty("gpu_result_polling_nonblocking",true);return row;
    }
    private static JsonObject statistics(List<Double> input){
        var values=new ArrayList<>(input);Collections.sort(values);var row=new JsonObject();
        row.addProperty("mean",values.stream().mapToDouble(Double::doubleValue).average().orElseThrow());
        row.addProperty("p50",values.get((values.size()-1)/2));row.addProperty("p95",values.get((int)Math.ceil(values.size()*.95)-1));row.addProperty("max",values.getLast());return row;
    }
    private static Map<String,List<Integer>> capture(){
        var state=new LinkedHashMap<String,List<Integer>>();
        for(int kind:new int[]{GL30.GL_DRAW_FRAMEBUFFER_BINDING,GL30.GL_READ_FRAMEBUFFER_BINDING,GL20.GL_CURRENT_PROGRAM,GL30.GL_VERTEX_ARRAY_BINDING,GL13.GL_ACTIVE_TEXTURE,GL11.GL_DEPTH_WRITEMASK})state.put("gl"+kind,List.of(GL11.glGetInteger(kind)));
        int[] view=new int[4],poly=new int[2];GL11.glGetIntegerv(GL11.GL_VIEWPORT,view);GL11.glGetIntegerv(GL11.GL_POLYGON_MODE,poly);state.put("viewport",ints(view));state.put("polygon",ints(poly));
        for(int kind:new int[]{GL11.GL_DEPTH_TEST,GL11.GL_CULL_FACE,GL11.GL_SCISSOR_TEST,GL30.GL_FRAMEBUFFER_SRGB,GL30.GL_RASTERIZER_DISCARD})state.put("cap"+kind,List.of(GL11.glIsEnabled(kind)?1:0));
        for(int i=0;i<3;i++){
            state.put("blend"+i,List.of(GL30.glIsEnabledi(GL11.GL_BLEND,i)?1:0));var mask=org.lwjgl.BufferUtils.createByteBuffer(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,i,mask);
            state.put("mask"+i,List.of((int)mask.get(0),(int)mask.get(1),(int)mask.get(2),(int)mask.get(3)));
        }
        int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        try{for(int i=0;i<16;i++){GL13.glActiveTexture(GL13.GL_TEXTURE0+i);state.put("unit"+i,List.of(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D),GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,i)));}}
        finally{GL13.glActiveTexture(active);}
        for(int i=0;i<12;i++)state.put("renderSystemSampler"+i,List.of(RenderSystem.getShaderTexture(i)));
        state.put("mojangActiveTexture",List.of(GlStateManager._getActiveTexture()));
        try{
            var textures=field(GlStateManager.class,"TEXTURES").get(null);var bindings=new ArrayList<Integer>();
            for(int i=0;i<Array.getLength(textures);i++){Object texture=Array.get(textures,i);bindings.add(field(texture.getClass(),"binding").getInt(texture));}state.put("mojangTextureCache",bindings);
            for(String name:new String[]{"iris$program","iris$drawFramebuffer","iris$readFramebuffer"})state.put(name,List.of(field(GlStateManager.class,name).getInt(null)));
            Object manager=Class.forName("net.irisshaders.iris.Iris").getMethod("getPipelineManager").invoke(null);
            Object pipeline=((Optional<?>)manager.getClass().getMethod("getPipeline").invoke(manager)).orElseThrow();
            state.put("irisMainBound",List.of(field(pipeline.getClass(),"isMainBound").getBoolean(pipeline)?1:0));
        }catch(ReflectiveOperationException error){throw new AssertionError("Cannot verify actual Mojang/Iris cached state",error);}
        return state;
    }
    private static Field field(Class<?> type,String name)throws NoSuchFieldException{
        for(Class<?> candidate=type;candidate!=null;candidate=candidate.getSuperclass())try{var f=candidate.getDeclaredField(name);if(!f.trySetAccessible())throw new NoSuchFieldException(name);return f;}catch(NoSuchFieldException missing){}
        throw new NoSuchFieldException(type.getName()+"."+name);
    }
    private static List<Integer> ints(int[] values){return Arrays.stream(values).boxed().toList();}
    private SourceDyePbrWitness(){}
}
