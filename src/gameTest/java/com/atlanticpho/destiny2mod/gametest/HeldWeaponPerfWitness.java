package com.atlanticpho.destiny2mod.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

/** Fixed-frame, test-only CPU/allocation/draw observers and asynchronous GPU timestamps.
 * No shader/program/state queries, screenshots or waiting on an unavailable query in hot frames. */
public final class HeldWeaponPerfWitness {
    private static final int QUERY_SLOTS=512;
    private static final int[] QUERY_START=new int[QUERY_SLOTS],QUERY_END=new int[QUERY_SLOTS];
    private record Pending(int slot,String kind,long frame){}
    private record Scope(String name,long began,long allocated,int gpu){}
    private static final ArrayDeque<Pending> PENDING=new ArrayDeque<>();
    private static final ArrayDeque<Scope> SCOPES=new ArrayDeque<>();
    private static final ArrayDeque<Integer> FREE=new ArrayDeque<>();
    private static final LinkedHashMap<String,ArrayList<Long>> CPU=new LinkedHashMap<>(),ALLOC=new LinkedHashMap<>(),GPU=new LinkedHashMap<>();
    private static final ArrayList<Long> DRAWS=new ArrayList<>(),INTERVAL=new ArrayList<>();
    private static final ArrayList<Long> THIRD_PERSON_DRAWS=new ArrayList<>(),OUTSIDE_THIRD_PERSON_DRAWS=new ArrayList<>();
    private static final LinkedHashMap<String,ArrayList<Long>> RESIDENT=new LinkedHashMap<>();
    private static boolean initialized,timerSupported,measuring,armed,frameOpen;
    private static long frameBegan,frameAllocated,lastFrame,frameSequence,frameDraws,queryDropped,drawsInScopes;
    private static int frameGpu=-1,frames;
    private static int thirdPersonDepth;
    private static long frameThirdPersonDraws,frameOutsideThirdPersonDraws;
    private static long residentUploads,residentVertices,residentHits,residentDraws;
    public static long bypassedPatches,bypassedCaptures,bypassedUniforms;
    private HeldWeaponPerfWitness(){}
    public static boolean enabled(){return Boolean.getBoolean("destiny2mod.heldWeaponPerfClientSmoke");}
    public static boolean measuring(){return enabled()&&measuring;}
    public static boolean thirdPersonScopeActive(){return measuring()&&thirdPersonDepth>0;}
    public static boolean bypass(){return enabled()&&Boolean.getBoolean("destiny2mod.heldWeaponPerfTemporalDisabled");}
    private static void add(LinkedHashMap<String,ArrayList<Long>> map,String name,long value){map.computeIfAbsent(name,k->new ArrayList<>()).add(value);}
    private static void initialize(){
        if(initialized)return;initialized=true;timerSupported=GL.getCapabilities().OpenGL33||GL.getCapabilities().GL_ARB_timer_query;
        if(timerSupported)for(int i=0;i<QUERY_SLOTS;i++){QUERY_START[i]=GL15.glGenQueries();QUERY_END[i]=GL15.glGenQueries();FREE.add(i);}
    }
    private static int gpuBegin(){
        if(!timerSupported)return -1;
        if(FREE.isEmpty()){queryDropped++;return -1;}
        int slot=FREE.removeFirst();GL33.glQueryCounter(QUERY_START[slot],GL33.GL_TIMESTAMP);return slot;
    }
    private static void gpuEnd(int slot,String kind){if(slot>=0){GL33.glQueryCounter(QUERY_END[slot],GL33.GL_TIMESTAMP);PENDING.addLast(new Pending(slot,kind,frameSequence));}}
    public static void poll(){
        if(!initialized)return;
        while(!PENDING.isEmpty()){
            var pending=PENDING.getFirst();if(GL15.glGetQueryObjecti(QUERY_END[pending.slot],GL15.GL_QUERY_RESULT_AVAILABLE)==0)break;
            long end=GL33.glGetQueryObjectui64(QUERY_END[pending.slot],GL15.GL_QUERY_RESULT),begin=GL33.glGetQueryObjectui64(QUERY_START[pending.slot],GL15.GL_QUERY_RESULT);
            if(end>=begin)add(GPU,pending.kind,end-begin);else throw new IllegalStateException("GPU timestamp moved backwards");
            PENDING.removeFirst();FREE.addLast(pending.slot);
        }
    }
    public static void warm(){initialize();poll();}
    public static void begin(){
        initialize();if(!PENDING.isEmpty())throw new IllegalStateException("Prior scene GPU queries still pending");
        CPU.clear();ALLOC.clear();GPU.clear();RESIDENT.clear();DRAWS.clear();INTERVAL.clear();SCOPES.clear();frames=0;queryDropped=drawsInScopes=0;lastFrame=0;measuring=false;armed=true;frameOpen=false;
        THIRD_PERSON_DRAWS.clear();OUTSIDE_THIRD_PERSON_DRAWS.clear();thirdPersonDepth=0;
        HeldWeaponPerfResidentWitness.reset();
    }
    public static void frameStart(){
        if(!enabled()||!armed)return;poll();measuring=frameOpen=true;frameSequence++;frameDraws=0;
        frameThirdPersonDraws=frameOutsideThirdPersonDraws=0;
        residentUploads=SourceSwordMeshRender.uploadedMeshes;residentVertices=SourceSwordMeshRender.uploadedVertices;
        residentHits=SourceSwordMeshRender.cacheHits;residentDraws=SourceSwordMeshRender.drawnMeshes;
        frameAllocated=SourceProjectilePerfWitness.allocated();frameBegan=System.nanoTime();frameGpu=gpuBegin();
    }
    public static void frameEnd(){
        if(!enabled()||!frameOpen)return;gpuEnd(frameGpu,"full_frame");long now=System.nanoTime(),allocated=SourceProjectilePerfWitness.allocated();
        add(CPU,"full_frame",now-frameBegan);if(frameAllocated>=0&&allocated>=frameAllocated)add(ALLOC,"full_frame",allocated-frameAllocated);
        add(RESIDENT,"uploaded_meshes",SourceSwordMeshRender.uploadedMeshes-residentUploads);
        add(RESIDENT,"uploaded_vertices",SourceSwordMeshRender.uploadedVertices-residentVertices);
        add(RESIDENT,"cache_hits",SourceSwordMeshRender.cacheHits-residentHits);
        add(RESIDENT,"drawn_meshes",SourceSwordMeshRender.drawnMeshes-residentDraws);
        HeldWeaponPerfResidentWitness.frameEnd();
        if(lastFrame>0)INTERVAL.add(now-lastFrame);lastFrame=now;DRAWS.add(frameDraws);frames++;frameOpen=measuring=false;
        THIRD_PERSON_DRAWS.add(frameThirdPersonDraws);OUTSIDE_THIRD_PERSON_DRAWS.add(frameOutsideThirdPersonDraws);
    }
    public static void scopeBegin(String name,boolean gpu){
        if(enabled()&&measuring){if(name.startsWith("source_third_person_"))thirdPersonDepth++;SCOPES.push(new Scope(name,System.nanoTime(),SourceProjectilePerfWitness.allocated(),gpu?gpuBegin():-1));}
    }
    public static void scopeEnd(String name){
        if(!enabled()||!measuring)return;var scope=SCOPES.pop();if(!scope.name.equals(name))throw new IllegalStateException("Mismatched held render scope");
        if(name.startsWith("source_third_person_"))thirdPersonDepth--;
        long now=System.nanoTime(),allocated=SourceProjectilePerfWitness.allocated();gpuEnd(scope.gpu,name);add(CPU,name,now-scope.began);
        if(scope.allocated>=0&&allocated>=scope.allocated)add(ALLOC,name,allocated-scope.allocated);
    }
    public static void draw(){if(enabled()&&measuring){frameDraws++;if(!SCOPES.isEmpty())drawsInScopes++;if(thirdPersonDepth>0)frameThirdPersonDraws++;else frameOutsideThirdPersonDraws++;}}
    public static void stop(){measuring=armed=frameOpen=false;if(!SCOPES.isEmpty())throw new IllegalStateException("Unclosed held render scopes");}
    public static int frames(){return frames;}
    public static int pending(){return PENDING.size();}
    private static JsonObject scopeStats(ArrayList<Long> values,double divisor){
        var result=SourceProjectilePerfWitness.stats(values,divisor);double sum=0;for(long value:values)sum+=value;
        result.addProperty("sum",sum/divisor);result.addProperty("sum_per_displayed_frame",frames==0?0:sum/divisor/frames);return result;
    }
    public static JsonObject result(){
        var result=new JsonObject();result.addProperty("displayed_frames",frames);
        var cpu=new JsonObject();CPU.forEach((k,v)->cpu.add(k,scopeStats(v,1e6)));result.add("actual_cpu_ms",cpu);
        if(SourceProjectilePerfWitness.allocationSupported()){var alloc=new JsonObject();ALLOC.forEach((k,v)->alloc.add(k,scopeStats(v,1)));result.add("actual_thread_allocated_bytes",alloc);}else result.add("actual_thread_allocated_bytes",JsonNull.INSTANCE);
        if(timerSupported){var gpu=new JsonObject();GPU.forEach((k,v)->gpu.add(k,scopeStats(v,1e6)));result.add("actual_gpu_timestamp_ms",gpu);}else result.add("actual_gpu_timestamp_ms",JsonNull.INSTANCE);
        result.addProperty("gpu_timestamp_supported",timerSupported);result.addProperty("gpu_queries_dropped",queryDropped);result.addProperty("pending_gpu_queries",pending());result.addProperty("gpu_query_results_read_only_after_available",true);
        result.add("actual_vertex_buffer_draws_per_frame",SourceProjectilePerfWitness.stats(DRAWS,1));result.addProperty("actual_draws_inside_observed_scopes",drawsInScopes);
        result.add("actual_vbo_draws_inside_third_person_item_scopes",scopeStats(THIRD_PERSON_DRAWS,1));
        result.add("actual_vbo_draws_outside_third_person_item_scopes",scopeStats(OUTSIDE_THIRD_PERSON_DRAWS,1));
        result.addProperty("outside_third_person_draw_count_boundary","All actual frame VBO draws outside selected-item 3P scopes, including world flush; not attributed exclusively to the held weapon.");
        var resident=new JsonObject();var delta=new JsonObject();var perFrame=new JsonObject();
        RESIDENT.forEach((name,values)->{long sum=0;for(long value:values){if(value<0)throw new IllegalStateException("Resident counter reset during measured frame");sum+=value;}delta.addProperty(name,sum);perFrame.add(name,scopeStats(values,1));});
        resident.addProperty("counter_owner","SourceSwordMeshRender");resident.addProperty("actual_measured_frames_only",true);
        resident.add("delta",delta);resident.add("per_displayed_frame",perFrame);result.add("actual_resident_vbo_counters",resident);
        result.add("actual_resident_bone_matrix_contract",HeldWeaponPerfResidentWitness.result());
        result.add("displayed_frame_interval_ms",SourceProjectilePerfWitness.stats(INTERVAL,1e6));return result;
    }
    public static JsonArray gpuDevice(){var result=new JsonArray();result.add(org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_VENDOR));result.add(org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER));result.add(org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_VERSION));return result;}
    public static void close(){if(initialized&&timerSupported)for(int i=0;i<QUERY_SLOTS;i++){GL15.glDeleteQueries(QUERY_START[i]);GL15.glDeleteQueries(QUERY_END[i]);}initialized=false;}
}
