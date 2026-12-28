package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** Opt-in first-two-frame snapshot of actual buffer storage AFTER its real
 * C34220 draw. GPU copy + fence, then only signalled timeout-zero polling.
 * No source writes, raster replay, glFlush/glFinish or pre-draw readback. */
final class NativeHammerOfSolAsyncBuffers {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerOfSolAsyncBuffers")
        &&Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");
    private static final int MAX_FRAMES=2,MAX_PENDING=4;
    private static final long MAX_BUFFER_BYTES=4L*1024*1024,MAX_JOB_BYTES=8L*1024*1024;
    private static final Map<String,Set<Long>> FRAMES=new LinkedHashMap<>();
    private static final ArrayDeque<Job> PENDING=new ArrayDeque<>();
    private record Copy(int original,int privateCopy,long bytes,List<String> roles){}
    private record Job(long fence,JsonObject row,List<Copy> copies){}
    private NativeHammerOfSolAsyncBuffers(){}

    static void afterDraw(JsonObject actualDraw) {
        if(!ENABLED||!"80C34226".equals(actualDraw.get("model").getAsString())
                ||!"80C34220".equals(actualDraw.get("material").getAsString()))return;
        long frame=actualDraw.get("actual_pose_frame").getAsLong();
        String cast=actualDraw.get("owner")+"/"+actualDraw.get("cast");
        var frames=FRAMES.computeIfAbsent(cast,x->new LinkedHashSet<>());
        if(frames.contains(frame)||frames.size()>=MAX_FRAMES)return;
        if(FRAMES.size()>64||PENDING.size()>=MAX_PENDING)
            throw new IllegalStateException("Bounded HOS post-draw buffer capture queue exceeded");
        var roles=new LinkedHashMap<Integer,List<String>>();
        add(roles,actualDraw.get("actual_EBO").getAsInt(),"EBO");
        for(JsonElement e:actualDraw.getAsJsonArray("actual_driver_vertex_attributes")){
            var a=e.getAsJsonObject();add(roles,a.get("0x889f").getAsInt(),a.get("name").getAsString());
        }
        var t1=actualDraw.getAsJsonObject("actual_driver_Vertex_t1");
        if(t1.has("actual_view_backing_buffer"))add(roles,t1.get("actual_view_backing_buffer").getAsInt(),"Vertex_t1_backing");
        int oldRead=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER),oldWrite=GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER);
        int vao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING),ebo=GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING);
        var copies=new ArrayList<Copy>();long fence=0,total=0;boolean committed=false;
        try {
            for(var e:roles.entrySet()){
                int source=e.getKey();if(source==0)continue;
                if(!GL15.glIsBuffer(source))throw new IllegalStateException("Actual HOS source buffer object disappeared");
                GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,source);
                long bytes=GL32.glGetBufferParameteri64(GL31.GL_COPY_READ_BUFFER,GL15.GL_BUFFER_SIZE);
                if(bytes<1||bytes>MAX_BUFFER_BYTES||(total+=bytes)>MAX_JOB_BYTES)
                    throw new IllegalStateException("Actual HOS post-draw storage exceeded strict copy bounds: "+bytes);
                int target=GL15.glGenBuffers();copies.add(new Copy(source,target,bytes,List.copyOf(e.getValue())));
                GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,target);GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,bytes,GL15.GL_STREAM_READ);
                GL31.glCopyBufferSubData(GL31.GL_COPY_READ_BUFFER,GL31.GL_COPY_WRITE_BUFFER,0,0,bytes);
            }
            fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);
            if(fence==0)throw new IllegalStateException("Actual HOS copy fence was not created");
            var row=new JsonObject();row.addProperty("event","actual_C34220_postdraw_GPU_copy_async_payload");row.add("actual_original_draw",actualDraw.deepCopy());
            row.addProperty("source_frame",frame);row.addProperty("actual_copy_total_bytes",total);
            row.addProperty("fence_created_after_all_copy_commands",true);row.addProperty("extra_memory_barrier_inserted",false);
            row.addProperty("boundary","Copies were enqueued after this exact original C34220 draw. Original buffer payloads/attributes/index range were not changed. No added memory barrier, flush, finish, raster replay or pre-draw readback. Payload readback occurs only after a later timeout-zero fence poll signals; cannot establish cached data visibility inside the preceding original draw.");
            PENDING.addLast(new Job(fence,row,List.copyOf(copies)));frames.add(frame);committed=true;
        } finally {
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,oldRead);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,oldWrite);
            if(GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING)!=vao||GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING)!=ebo)
                throw new IllegalStateException("HOS buffer-copy snapshot changed actual VAO/EBO");
            if(!committed){if(fence!=0)GL32.glDeleteSync(fence);for(var copy:copies)GL15.glDeleteBuffers(copy.privateCopy());}
        }
    }
    private static void add(Map<Integer,List<String>> roles,int buffer,String role){roles.computeIfAbsent(buffer,x->new ArrayList<>()).add(role);}

    static void poll()throws IOException {
        if(!ENABLED||PENDING.isEmpty())return;
        for(var it=PENDING.iterator();it.hasNext();){var job=it.next();
            int status=GL32.glClientWaitSync(job.fence(),0,0L);
            if(status==GL32.GL_TIMEOUT_EXPIRED)continue;
            if(status==GL32.GL_WAIT_FAILED)throw new IllegalStateException("HOS timeout-zero copy fence poll failed");
            if(status!=GL32.GL_ALREADY_SIGNALED&&status!=GL32.GL_CONDITION_SATISFIED)
                throw new IllegalStateException("Unrecognized HOS copy fence status");
            it.remove();int oldRead=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER);
            try {
                var row=job.row();row.addProperty("actual_zero_timeout_wait_status",status);row.addProperty("actual_wait_flags",0);row.addProperty("actual_wait_timeout_nanoseconds",0);
                row.addProperty("actual_signalled_pose_frame",GuardianPoseSockets.frame());var payloads=new JsonArray();
                for(var copy:job.copies()){
                    ByteBuffer result=BufferUtils.createByteBuffer(Math.toIntExact(copy.bytes()));
                    GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,copy.privateCopy());GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,0,result);
                    byte[] bytes=new byte[result.remaining()];result.get(bytes);
                    String file="cast_"+row.getAsJsonObject("actual_original_draw").get("cast").getAsLong()+"_frame_"+row.get("source_frame").getAsLong()+"_buffer_"+copy.original()+".bin";
                    Files.write(output().resolve(file),bytes,StandardOpenOption.CREATE_NEW);
                    var p=new JsonObject();p.addProperty("actual_original_buffer",copy.original());p.addProperty("actual_private_copy_buffer",copy.privateCopy());p.add("actual_roles",new Gson().toJsonTree(copy.roles()));
                    p.addProperty("actual_storage_bytes",copy.bytes());p.addProperty("actual_payload_file",file);p.addProperty("actual_payload_sha256",sha(bytes));payloads.add(p);
                }
                row.add("actual_buffer_payloads",payloads);row.addProperty("actual_GPU_buffer_payload_readback",true);write(row);
            } finally {
                GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,oldRead);GL32.glDeleteSync(job.fence());for(var copy:job.copies())GL15.glDeleteBuffers(copy.privateCopy());
            }
        }
    }
    static void close()throws IOException {
        if(!ENABLED)return;poll();
        while(!PENDING.isEmpty()){var job=PENDING.removeFirst();
            GL32.glDeleteSync(job.fence());for(var copy:job.copies())GL15.glDeleteBuffers(copy.privateCopy());
            job.row().addProperty("event","actual_C34220_postdraw_copy_retired_without_signalled_readback");job.row().addProperty("actual_GPU_buffer_payload_readback",false);write(job.row());
        }
        FRAMES.clear();
    }
    private static Path output()throws IOException {
        Path out=Minecraft.getInstance().gameDirectory.toPath().resolve("hammer-of-sol-layer-development-diagnostic")
            .resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));Files.createDirectories(out);return out;
    }
    private static String sha(byte[] bytes){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}}
    private static void write(JsonObject row)throws IOException {row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);Files.writeString(output().resolve("actual_postdraw_async_buffer_payloads.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
}
