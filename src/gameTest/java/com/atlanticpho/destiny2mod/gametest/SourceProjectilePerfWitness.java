package com.atlanticpho.destiny2mod.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import org.lwjgl.opengl.GL11;

/** Test-only timing around the real production render methods and actual VBO draws.
 * No per-frame screenshots, blocking GPU queries or production debug switches. */
public final class SourceProjectilePerfWitness {
    private static final com.sun.management.ThreadMXBean ALLOC;
    static {
        var bean=ManagementFactory.getThreadMXBean();
        com.sun.management.ThreadMXBean usable=null;
        if(bean instanceof com.sun.management.ThreadMXBean candidate&&candidate.isThreadAllocatedMemorySupported()) {
            try {if(!candidate.isThreadAllocatedMemoryEnabled())candidate.setThreadAllocatedMemoryEnabled(true);usable=candidate;}catch(Throwable ignored){}
        }
        ALLOC=usable;
    }
    private static final ArrayList<Long> CPU=new ArrayList<>(),BYTES=new ArrayList<>(),DRAWS=new ArrayList<>();
    private static final LinkedHashMap<String,JsonObject> CONTRACTS=new LinkedHashMap<>();
    private static long began,allocated,draws;
    private static boolean scoped,measuring;
    private static String expected,probe;
    private static java.nio.file.Path directory;
    private static com.mojang.blaze3d.platform.NativeImage before;
    private static final JsonArray PIXELS=new JsonArray();
    private SourceProjectilePerfWitness(){}
    public static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceProjectilePerfClientSmoke");}
    public static long allocated(){return ALLOC==null?-1:ALLOC.getThreadAllocatedBytes(Thread.currentThread().threadId());}
    public static boolean allocationSupported(){return ALLOC!=null;}
    public static void begin(String kind){
        if(!enabled()||!kind.equals(expected))return;
        scoped=true;draws=0;
        if(probe!=null)before=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());
        allocated=allocated();began=System.nanoTime();
    }
    public static void end(String kind){
        if(!enabled()||!kind.equals(expected)||!scoped)return;
        long elapsed=System.nanoTime()-began,bytes=allocated();scoped=false;
        if(measuring){CPU.add(elapsed);DRAWS.add(draws);if(allocated>=0&&bytes>=allocated)BYTES.add(bytes-allocated);}
        if(before!=null){var prior=before;
            try(prior;var after=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())){
                int changed=0;for(int y=0;y<after.getHeight();y++)for(int x=0;x<after.getWidth();x++)if(before.getPixelRGBA(x,y)!=after.getPixelRGBA(x,y))changed++;
                java.nio.file.Files.createDirectories(directory);before.writeToFile(directory.resolve(probe+"-before.png"));after.writeToFile(directory.resolve(probe+"-after.png"));
                var row=new JsonObject();row.addProperty("probe",probe);row.addProperty("changed_pixels",changed);row.addProperty("actual_draws",draws);PIXELS.add(row);
            }catch(Exception error){throw new IllegalStateException(error);}finally{before=null;probe=null;}
        }
    }
    public static void draw(){
        if(!enabled()||!scoped)return;draws++;
        var shader=RenderSystem.getShader();if(shader==null)return;String name=shader.getName();
        if(CONTRACTS.containsKey(name))return;
        var row=new JsonObject();row.addProperty("shader",name);row.addProperty("depth_test",GL11.glIsEnabled(GL11.GL_DEPTH_TEST));
        row.addProperty("depth_write",GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK));row.addProperty("blend",GL11.glIsEnabled(GL11.GL_BLEND));CONTRACTS.put(name,row);
    }
    public static void scene(String kind,java.nio.file.Path out){expected=kind;directory=out;measuring=false;CPU.clear();BYTES.clear();DRAWS.clear();CONTRACTS.clear();PIXELS.asList().clear();}
    public static void measure(){measuring=true;CPU.clear();BYTES.clear();DRAWS.clear();}
    public static void stop(){measuring=false;expected=null;}
    public static void probe(String name){probe=name;}
    public static JsonObject result(){
        var row=new JsonObject();row.add("effect_cpu_ms",stats(CPU,1e6));row.add("actual_vbo_draws_per_effect_frame",stats(DRAWS,1));
        row.add("effect_thread_allocated_bytes",ALLOC==null?JsonNull.INSTANCE:stats(BYTES,1));row.addProperty("thread_allocation_supported",ALLOC!=null);
        row.add("actual_shader_contracts",new com.google.gson.Gson().toJsonTree(CONTRACTS.values()));row.add("actual_fbo_pixel_probes",PIXELS.deepCopy());return row;
    }
    public static JsonObject stats(List<Long> values,double divisor){
        var row=new JsonObject();row.addProperty("samples",values.size());if(values.isEmpty())return row;
        var sorted=new ArrayList<>(values);sorted.sort(Long::compareTo);double sum=0;for(long v:values)sum+=v;
        row.addProperty("mean",sum/values.size()/divisor);row.addProperty("p50",sorted.get(sorted.size()/2)/divisor);
        row.addProperty("p95",sorted.get(Math.min(sorted.size()-1,(int)(sorted.size()*.95)))/divisor);
        row.addProperty("p99",sorted.get(Math.min(sorted.size()-1,(int)(sorted.size()*.99)))/divisor);row.addProperty("maximum",sorted.getLast()/divisor);return row;
    }
}
