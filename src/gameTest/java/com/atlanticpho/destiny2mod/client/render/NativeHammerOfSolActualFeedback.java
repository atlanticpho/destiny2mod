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

/** Feedback FROM the actual indexed C34220 draw, not a second VS replay.
 * Opt-in TF linkage changes driver optimization, and may suppress the bug.
 * Rasterization stays enabled. First2 frames; no explicit wait/flush/finish. */
final class NativeHammerOfSolActualFeedback {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerOfSolActualFeedback")
        &&Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");
    private static final boolean LINK_ENABLED=(Boolean.getBoolean("destiny2mod.hammerOfSolActualFeedback")
        ||Boolean.getBoolean("destiny2mod.hammerOfSolFeedbackLinkOnly"))
        &&Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");
    private static final Map<String,Set<Long>> FRAMES=new HashMap<>();
    private static final ArrayDeque<Capture> PENDING=new ArrayDeque<>();
    static final class Capture {
        final JsonObject source;final int object,buffer,query,previousObject,previousBuffer;final long bytes;
        long fence;
        Capture(JsonObject source,int object,int buffer,int query,int previousObject,int previousBuffer,long bytes){this.source=source;this.object=object;this.buffer=buffer;this.query=query;this.previousObject=previousObject;this.previousBuffer=previousBuffer;this.bytes=bytes;}
    }
    private NativeHammerOfSolActualFeedback(){}
    static boolean capturesPosition(String material,String stage){
        return LINK_ENABLED&&"Vertex".equals(stage)&&"80C34220".equals(material)||NativeBurningMaulStreakDiagnostic.linkMaterial(material,stage);
    }
    static void configureLink(String material,String stage,int program){
        configureLink(capturesPosition(material,stage),program);
    }
    static void configureLink(boolean capturePosition,int program){
        if(capturePosition)
            GL30.glTransformFeedbackVaryings(program,new CharSequence[]{"gl_Position"},GL30.GL_INTERLEAVED_ATTRIBS);
    }
    /** Called after binding this exact indexed draw's VAO, before GL draw.
     * An absent opt-in AsyncSamples draw context returns before ANY GL call. */
    static void beforeDrawStateProbe(){
        JsonObject row=NativeHammerOfSolAsyncSamples.activeOriginalDraw();
        if(row==null)return;
        var before=new JsonObject();
        before.addProperty("actual_VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));
        before.addProperty("actual_EBO",GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING));
        before.addProperty("actual_fixed_restart_during_draw",GL11.glIsEnabled(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX));
        before.addProperty("actual_ordinary_restart_during_draw",GL11.glIsEnabled(GL31.GL_PRIMITIVE_RESTART));
        before.addProperty("actual_ordinary_restart_index",Integer.toUnsignedString(GL11.glGetInteger(GL31.GL_PRIMITIVE_RESTART_INDEX)));
        int pipeline=GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING);
        before.addProperty("actual_pipeline",pipeline);before.addProperty("actual_current_program",GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM));
        if(pipeline!=0){
            before.addProperty("actual_stage_vertex_program",GL41.glGetProgramPipelinei(pipeline,GL20.GL_VERTEX_SHADER));
            before.addProperty("actual_stage_pixel_program",GL41.glGetProgramPipelinei(pipeline,GL20.GL_FRAGMENT_SHADER));
        }
        int[] polygon=new int[2],viewport=new int[4];GL11.glGetIntegerv(GL11.GL_POLYGON_MODE,polygon);GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        before.add("actual_polygon_mode",new Gson().toJsonTree(polygon));before.addProperty("actual_line_width",GL11.glGetFloat(GL11.GL_LINE_WIDTH));before.add("actual_viewport",new Gson().toJsonTree(viewport));
        before.addProperty("actual_feedback_capture_enabled",ENABLED);before.addProperty("actual_feedback_link_enabled",LINK_ENABLED);
        before.addProperty("boundary","Actual raw indexed-draw state after its VAO and topology restart selection, before glDraw; no state changes or GPU readback. This is distinct from the after-finally restart snapshot.");
        row.add("actual_original_draw_before",before);
    }
    static boolean captureRoom(){return PENDING.size()<4&&FRAMES.size()<64;}
    static Capture begin(NativeSolarMaterialGl.RasterPipeline expected,int vao,int topology,int count,long offset,boolean arrays){return begin(expected,vao,topology,count,offset,arrays,1);}
    static Capture begin(NativeSolarMaterialGl.RasterPipeline expected,int vao,int topology,int count,long offset,boolean arrays,int instances){
        if(!ENABLED&&!NativeBurningMaulStreakDiagnostic.linkEnabled())return null;
        JsonObject row=ENABLED?NativeHammerOfSolAsyncSamples.activeOriginalDraw():null;
        boolean maul=row==null;
        if(maul)row=NativeBurningMaulStreakDiagnostic.activeOriginalDraw();
        if(row==null||!maul&&(!"80C34226".equals(row.get("model").getAsString())||!"80C34220".equals(row.get("material").getAsString())))return null;
        if(maul){row=row.deepCopy();row.addProperty("Maul_streak_diagnostic",true);}
        long frame=row.get("actual_pose_frame").getAsLong();String key=row.get("owner")+"/"+row.get("cast")+(maul?"/"+row.get("material")+"/"+row.get("effect_handle")+"/"+row.get("source_action")+"/"+row.get("actual_locomotion"):"");
        var frames=FRAMES.computeIfAbsent(key,x->new LinkedHashSet<>());if(frames.contains(frame)||frames.size()>=(maul?5:2))return null;
        if(FRAMES.size()>64||PENDING.size()>=4){if(maul){row.addProperty("actual_TF_capture_unavailable","Bounded diagnostic capture queue/identity limit; original draw unchanged.");NativeBurningMaulStreakDiagnostic.retired(row);return null;}throw new IllegalStateException("Bounded actual HOS feedback queue exceeded");}
        if(maul){
            row.addProperty("actual_VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));row.addProperty("actual_EBO",GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING));row.addProperty("actual_fixed_restart_during_draw",GL11.glIsEnabled(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX));row.addProperty("actual_ordinary_restart_during_draw",GL11.glIsEnabled(GL31.GL_PRIMITIVE_RESTART));row.addProperty("actual_ordinary_restart_index",Integer.toUnsignedString(GL11.glGetInteger(GL31.GL_PRIMITIVE_RESTART_INDEX)));
            row.addProperty("actual_topology",topology);row.addProperty("actual_draw_count",count);row.addProperty("actual_instances",instances);row.addProperty("actual_arrays",arrays);
            var attributes=new JsonArray();for(var value:expected.vertex().source().originalAbi().getAsJsonArray("signature")){var v=value.getAsJsonObject();if(v.get("output").getAsBoolean()||v.get("semantic").getAsString().startsWith("SV_"))continue;int location=GL20.glGetAttribLocation(expected.vertex().program(),"Attribute_"+v.get("semantic").getAsString());if(location<0)continue;var a=new JsonObject();a.addProperty("semantic",v.get("semantic").getAsString());a.addProperty("location",location);a.addProperty("actual_size",GL20.glGetVertexAttribi(location,GL20.GL_VERTEX_ATTRIB_ARRAY_SIZE));a.addProperty("actual_type",GL20.glGetVertexAttribi(location,GL20.GL_VERTEX_ATTRIB_ARRAY_TYPE));a.addProperty("actual_normalized",GL20.glGetVertexAttribi(location,GL20.GL_VERTEX_ATTRIB_ARRAY_NORMALIZED));a.addProperty("actual_stride",GL20.glGetVertexAttribi(location,GL20.GL_VERTEX_ATTRIB_ARRAY_STRIDE));a.addProperty("actual_buffer",GL20.glGetVertexAttribi(location,GL20.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING));a.addProperty("actual_divisor",GL20.glGetVertexAttribi(location,GL33.GL_VERTEX_ATTRIB_ARRAY_DIVISOR));attributes.add(a);}row.add("actual_linked_VAO_attributes",attributes);
        }
        int pipeline=GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING);var stages=new JsonObject();
        for(int stage:new int[]{GL20.GL_VERTEX_SHADER,GL20.GL_FRAGMENT_SHADER,GL32.GL_GEOMETRY_SHADER,GL40.GL_TESS_CONTROL_SHADER,GL40.GL_TESS_EVALUATION_SHADER,GL43.GL_COMPUTE_SHADER})
            stages.addProperty("0x"+Integer.toHexString(stage),GL41.glGetProgramPipelinei(pipeline,stage));
        stages.addProperty("active_program",GL41.glGetProgramPipelinei(pipeline,GL41.GL_ACTIVE_PROGRAM));stages.addProperty("validation_status_without_new_validation",GL41.glGetProgramPipelinei(pipeline,GL20.GL_VALIDATE_STATUS));row.add("actual_pipeline_stage_programs_before_draw",stages);
        int vertex=GL41.glGetProgramPipelinei(pipeline,GL20.GL_VERTEX_SHADER);
        row.addProperty("actual_pipeline_vertex_matches_expected",vertex==expected.vertex().program());row.addProperty("actual_pipeline_pixel_matches_expected",GL41.glGetProgramPipelinei(pipeline,GL20.GL_FRAGMENT_SHADER)==expected.pixel().program());
        if(pipeline!=expected.pipeline()||vertex!=expected.vertex().program()||GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)!=0
            ||GL41.glGetProgramPipelinei(pipeline,GL32.GL_GEOMETRY_SHADER)!=0||GL41.glGetProgramPipelinei(pipeline,GL40.GL_TESS_CONTROL_SHADER)!=0||GL41.glGetProgramPipelinei(pipeline,GL40.GL_TESS_EVALUATION_SHADER)!=0){row.addProperty("actual_TF_capture_blocked","Actual active pipeline/stages differ from certified VS-only geometry; original draw remains unchanged.");return null;}
        if((!maul&&(arrays||topology!=GL11.GL_TRIANGLE_STRIP))||(maul&&topology!=GL11.GL_TRIANGLE_STRIP&&topology!=GL11.GL_TRIANGLES)||count<1||count>1_000_000||instances<1||GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING)!=vao)
            throw new IllegalStateException("Actual selected source triangle topology/VAO required");
        if(GL11.glIsEnabled(GL30.GL_RASTERIZER_DISCARD))throw new IllegalStateException("Actual feedback must preserve normal rasterization");
        if(GL11.glGetBoolean(GL40.GL_TRANSFORM_FEEDBACK_BUFFER_ACTIVE)||GL15.glGetQueryi(GL30.GL_TRANSFORM_FEEDBACK_PRIMITIVES_WRITTEN,GL15.GL_CURRENT_QUERY)!=0)
            throw new IllegalStateException("Actual feedback refuses existing TF/query");
        if(GL20.glGetProgrami(vertex,GL30.GL_TRANSFORM_FEEDBACK_VARYINGS)!=1){row.addProperty("actual_TF_capture_blocked","Actual VS was not linked with the opt-in gl_Position capture.");return null;}
        IntBuffer size=BufferUtils.createIntBuffer(1),type=BufferUtils.createIntBuffer(1);String varying=GL30.glGetTransformFeedbackVarying(vertex,0,size,type);
        if(!varying.equals("gl_Position")||size.get(0)!=1||type.get(0)!=GL20.GL_FLOAT_VEC4)throw new IllegalStateException("Actual linked output is not gl_Position vec4");
        int oldObject=GL11.glGetInteger(GL40.GL_TRANSFORM_FEEDBACK_BINDING),oldBuffer=GL11.glGetInteger(GL30.GL_TRANSFORM_FEEDBACK_BUFFER_BINDING);
        int object=GL40.glGenTransformFeedbacks(),buffer=GL15.glGenBuffers(),query=GL15.glGenQueries();long bytes=Math.multiplyExact(Math.multiplyExact((long)count,instances),48L);
        boolean started=false;try{
            GL40.glBindTransformFeedback(GL40.GL_TRANSFORM_FEEDBACK,object);GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,buffer);GL15.glBufferData(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,bytes,GL15.GL_STREAM_READ);GL30.glBindBufferBase(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,0,buffer);
            GL15.glBeginQuery(GL30.GL_TRANSFORM_FEEDBACK_PRIMITIVES_WRITTEN,query);GL30.glBeginTransformFeedback(GL11.GL_TRIANGLES);started=true;
            row.addProperty("actual_TF_fixed_restart_during_draw",GL11.glIsEnabled(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX));row.addProperty("actual_TF_link_changed_driver_program",true);row.addProperty("actual_TF_rasterizer_discard",false);row.addProperty("actual_TF_index_byte_offset",offset);
            frames.add(frame);return new Capture(row,object,buffer,query,oldObject,oldBuffer,bytes);
        }finally{if(!started){GL40.glBindTransformFeedback(GL40.GL_TRANSFORM_FEEDBACK,oldObject);GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,oldBuffer);GL15.glDeleteQueries(query);GL15.glDeleteBuffers(buffer);GL40.glDeleteTransformFeedbacks(object);}}
    }
    static void end(Capture capture){
        if(capture==null)return;
        try{GL30.glEndTransformFeedback();GL15.glEndQuery(GL30.GL_TRANSFORM_FEEDBACK_PRIMITIVES_WRITTEN);capture.fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);if(capture.fence==0)throw new IllegalStateException("Actual feedback fence unavailable");PENDING.addLast(capture);}
        finally{GL40.glBindTransformFeedback(GL40.GL_TRANSFORM_FEEDBACK,capture.previousObject);GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,capture.previousBuffer);}
    }
    static void poll()throws IOException {
        if((!ENABLED&&!NativeBurningMaulStreakDiagnostic.linkEnabled())||PENDING.isEmpty())return;
        for(var it=PENDING.iterator();it.hasNext();){var c=it.next();
            // A later pose frame only: even an already-signalled same-frame
            // fence never causes payload access during the captured frame.
            if(GuardianPoseSockets.frame()<=c.source.get("actual_pose_frame").getAsLong())continue;
            int status=GL32.glClientWaitSync(c.fence,0,0L);if(status==GL32.GL_TIMEOUT_EXPIRED)continue;
            if(status==GL32.GL_WAIT_FAILED)throw new IllegalStateException("Actual feedback timeout-zero fence failed");
            if(GL15.glGetQueryObjecti(c.query,GL15.GL_QUERY_RESULT_AVAILABLE)==GL11.GL_FALSE)continue;
            it.remove();int oldRead=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER);
            try{
                long triangles=GL33.glGetQueryObjectui64(c.query,GL15.GL_QUERY_RESULT);long bytes=Math.multiplyExact(triangles,48L);
                if(bytes<0||bytes>c.bytes)throw new IllegalStateException("Actual feedback output exceeds certified indexed bound");
                ByteBuffer data=BufferUtils.createByteBuffer(Math.toIntExact(bytes));GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,c.buffer);if(bytes>0)GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,0,data);
                byte[] payload=new byte[data.remaining()];data.get(payload);JsonObject row=new JsonObject();row.addProperty("event","actual_original_C34220_indexed_draw_vertex_feedback");row.add("actual_original_draw",c.source.deepCopy());row.addProperty("actual_written_triangles",triangles);row.addProperty("actual_written_vertices",triangles*3);row.addProperty("actual_readback_pose_frame",GuardianPoseSockets.frame());row.addProperty("actual_zero_timeout_wait_status",status);
                if(c.source.has("Maul_streak_diagnostic")){
                    row.addProperty("actual_written_triangles",triangles);row.addProperty("feedback_from_original_draw",true);row.addProperty("VS_replay",false);row.addProperty("shader_link_changed_for_diagnostic",true);
                    NativeBurningMaulStreakDiagnostic.feedback(row,ByteBuffer.wrap(payload).order(ByteOrder.nativeOrder()).asFloatBuffer());continue;
                }
                String file="actual_tf_cast_"+c.source.get("cast").getAsLong()+"_frame_"+c.source.get("actual_pose_frame").getAsLong()+".bin";Files.write(output().resolve(file),payload,StandardOpenOption.CREATE_NEW);row.addProperty("actual_GL_clip_payload_file",file);row.addProperty("actual_GL_clip_payload_bytes",payload.length);row.addProperty("actual_GL_clip_payload_sha256",sha(payload));
                bounds(row,ByteBuffer.wrap(payload).order(ByteOrder.nativeOrder()).asFloatBuffer());row.addProperty("feedback_from_original_draw",true);row.addProperty("VS_replay",false);row.addProperty("shader_link_changed_for_diagnostic",true);row.addProperty("boundary","Captures gl_Position from the one actual indexed draw while normal rasterization remains enabled. Original compiled body unchanged, TF varying added before original program link; driver optimization/cadence can change, so disappearance cannot establish a fix. Later-frame timeout-zero signalled fence/query availability before private output readback; no flush/finish/wait.");write(row);
            }finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,oldRead);delete(c);}
        }
    }
    static void close()throws IOException {if(!ENABLED&&!NativeBurningMaulStreakDiagnostic.linkEnabled())return;poll();while(!PENDING.isEmpty()){var c=PENDING.removeFirst();delete(c);var r=new JsonObject();r.addProperty("event","actual_HOS_feedback_retired_without_readback");r.add("actual_original_draw",c.source.deepCopy());if(c.source.has("Maul_streak_diagnostic")){r.addProperty("event","actual_Maul_feedback_retired_without_readback");NativeBurningMaulStreakDiagnostic.retired(r);}else write(r);}FRAMES.clear();}
    private static void delete(Capture c){GL32.glDeleteSync(c.fence);GL15.glDeleteQueries(c.query);GL15.glDeleteBuffers(c.buffer);GL40.glDeleteTransformFeedbacks(c.object);}
    private static Path output()throws IOException{var p=Minecraft.getInstance().gameDirectory.toPath().resolve("hammer-of-sol-layer-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));Files.createDirectories(p);return p;}
    private static String sha(byte[] bytes){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}catch(NoSuchAlgorithmException error){throw new AssertionError(error);}}
    private static void bounds(JsonObject row,FloatBuffer p){int invalid=0,positive=0,nonpositive=0;double[] min={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY},max={-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY};double[] nmin={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY},nmax={-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY};while(p.remaining()>=4){float[] v={p.get(),p.get(),p.get(),p.get()};boolean ok=true;for(float x:v)ok&=Float.isFinite(x);if(!ok){invalid++;continue;}for(int k=0;k<4;k++){min[k]=Math.min(min[k],v[k]);max[k]=Math.max(max[k],v[k]);}if(v[3]>0){positive++;for(int k=0;k<3;k++){double x=(double)v[k]/v[3];nmin[k]=Math.min(nmin[k],x);nmax[k]=Math.max(nmax[k],x);}}else nonpositive++;}row.addProperty("actual_GPU_nonfinite_vertices",invalid);row.addProperty("actual_GPU_positive_w_vertices",positive);row.addProperty("actual_GPU_nonpositive_w_vertices",nonpositive);row.add("actual_GL_clip_min",positive+nonpositive==0?JsonNull.INSTANCE:new Gson().toJsonTree(min));row.add("actual_GL_clip_max",positive+nonpositive==0?JsonNull.INSTANCE:new Gson().toJsonTree(max));row.add("actual_GL_NDC_min",positive==0?JsonNull.INSTANCE:new Gson().toJsonTree(nmin));row.add("actual_GL_NDC_max",positive==0?JsonNull.INSTANCE:new Gson().toJsonTree(nmax));}
    private static void write(JsonObject row)throws IOException{row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);Files.writeString(output().resolve("actual_original_draw_vertex_feedback.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
}
