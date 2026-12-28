package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.*;
import java.nio.IntBuffer;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** Bounded nonblocking queries around the unchanged real transparent draw.
 * Default false makes no GL calls. Results count depth/stencil-passing samples,
 * including possible overdraw/MSAA, not distinct pixels or visual acceptance. */
final class NativeHammerOfSolAsyncSamples {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerOfSolAsyncSamples")
        &&Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");
    private static final int MAX_PENDING=64,MAX_FRAMES=12;
    private static final ArrayDeque<Probe> PENDING=new ArrayDeque<>();
    private static final Map<String,LinkedHashSet<Long>> FRAMES=new LinkedHashMap<>();
    private static long serial;
    private static Probe active;
    private NativeHammerOfSolAsyncSamples(){}
    static JsonObject activeOriginalDraw(){return active==null?null:active.row;}
    static final class Probe {
        final int query,vao,pipeline;final JsonObject row;
        boolean bound;
        Probe(int query,int vao,int pipeline,JsonObject row){this.query=query;this.vao=vao;this.pipeline=pipeline;this.row=row;}
    }

    static Probe begin(JsonObject model,JsonObject mesh,JsonObject part,String material,int submittedStage,
            NativeSolarMaterialGl.RasterPipeline pipeline,int vao,NativeSolarMaterialGl.Framebuffer output)throws IOException {
        if(!ENABLED||submittedStage!=7)return null;
        String tag=model.get("model").getAsString();
        if(!Set.of("80C34226","80C34258").contains(tag))return null;
        if(!Set.of("80C3421A","80C34220","80C3424B","80C34254").contains(material))
            throw new IllegalStateException("Unproved HOS async-transparent query material");
        var casts=NativeHammerOfSolPresentation.diagnosticCasts();if(casts.size()!=1)return null;
        var cast=casts.getFirst();
        // Scope2 is created only by the actual due ATTACK packet. Contact
        // may already have stopped scope3 while the offending held draw lives.
        var attack=cast.phases.stream().filter(p->p.scope==2&&cast.simulationTime>=p.born)
            .min(Comparator.comparingDouble(p->p.born)).orElse(null);
        if(attack==null)return null;
        long frame=GuardianPoseSockets.frame();String key=cast.id.toString();
        var frames=FRAMES.computeIfAbsent(key,x->new LinkedHashSet<>());
        if(!frames.contains(frame)&&frames.size()>=MAX_FRAMES)return null;
        if(FRAMES.size()>64)throw new IllegalStateException("Bounded HOS query cast history exceeded");
        if(active!=null||GL15.glGetQueryi(GL15.GL_SAMPLES_PASSED,GL15.GL_CURRENT_QUERY)!=0)
            throw new IllegalStateException("HOS samples diagnostic refuses to nest or replace an existing samples query");
        if(PENDING.size()>=MAX_PENDING){
            var skipped=new JsonObject();skipped.addProperty("event","original_HOS_async_samples_queue_full");skipped.addProperty("cast",cast.id.cast());skipped.addProperty("frame",frame);skipped.addProperty("model",tag);skipped.addProperty("material",material);skipped.addProperty("pending",PENDING.size());write(List.of(skipped));return null;
        }
        frames.add(frame);
        var row=new JsonObject();row.addProperty("event","original_HOS_transparent_draw_async_samples");row.addProperty("query_serial",++serial);
        row.addProperty("cast",cast.id.cast());row.addProperty("owner",cast.id.owner());row.addProperty("actual_pose_frame",frame);row.addProperty("actual_receipt_frame",NativeSolarFrameReceipt.pendingSerial());
        row.addProperty("actual_source_seconds",cast.simulationTime);row.addProperty("actual_super_seconds",cast.simulationTime-cast.accepted.serverTick()/20.);
        row.addProperty("actual_first_attack_source_seconds",attack.born);row.addProperty("actual_since_first_attack_seconds",cast.simulationTime-attack.born);
        var attackEvent=attack.actualEvent();if(attackEvent==null)throw new IllegalStateException("ATTACK source phase lacks its actual packet");
        row.addProperty("actual_attack_tick",attackEvent.serverTick());row.addProperty("actual_attack_ordinal",attackEvent.ordinal());row.addProperty("actual_attack_action_identity",attackEvent.actionIdentity());
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();var cp=camera.getPosition();row.add("actual_camera_position",new Gson().toJsonTree(new double[]{cp.x,cp.y,cp.z}));row.addProperty("actual_camera_yaw",camera.getYRot());row.addProperty("actual_camera_pitch",camera.getXRot());
        row.addProperty("model",tag);row.addProperty("material",material);row.add("actual_model",model.deepCopy());row.add("actual_mesh",mesh.deepCopy());row.add("actual_part",part.deepCopy());
        row.addProperty("actual_target_width",output.originalWidth());row.addProperty("actual_target_height",output.originalHeight());row.addProperty("actual_target_framebuffer",output.framebuffer());
        row.addProperty("actual_source_index_type",GL11.GL_UNSIGNED_SHORT);row.addProperty("actual_source_index_byte_offset",2L*part.get("index_offset").getAsInt());row.addProperty("actual_source_base_vertex",0);row.addProperty("actual_source_instances",1);
        int primitive=part.get("primitive_type").getAsInt();row.addProperty("actual_draw_mode",switch(primitive){case 3->GL11.GL_TRIANGLES;case 5->GL11.GL_TRIANGLE_STRIP;default->throw new IllegalStateException("Unproved HOS query topology");});
        row.addProperty("actual_vertex_program",pipeline.vertex().program());row.addProperty("actual_pixel_program",pipeline.pixel().program());row.addProperty("actual_pipeline",pipeline.pipeline());
        var phases=new JsonArray();for(var phase:cast.phases)if(phase.scope==3&&!phase.stopped){var p=new JsonObject();p.addProperty("sequence",String.format(Locale.ROOT,"%08X",phase.sequence));p.addProperty("actor",phase.actorId);p.addProperty("born_source_seconds",phase.born);p.addProperty("actual_age_seconds",cast.simulationTime-phase.born);phases.add(p);}row.add("actual_live_flight_phases",phases);
        int query=GL15.glGenQueries();Probe result=new Probe(query,vao,pipeline.pipeline(),row);
        GL15.glBeginQuery(GL15.GL_SAMPLES_PASSED,query);active=result;return result;
    }

    /** Called by the existing successful real-draw BoundStage callback. */
    static void bound(Probe probe,NativeSolarOwnedMaterialBindings.BoundStage actual){
        if(probe==null)return;if(active!=probe)throw new IllegalStateException("HOS async query lost its owning draw");
        for(String key:List.of("C_cb0","C_cb1","C_cb12")){
            float[] values=actual.originalConstantBuffers().get(key);if(values==null)continue;
            var floats=new JsonArray();var bits=new JsonArray();int nonfinite=0;
            for(float value:values){bits.add(String.format(Locale.ROOT,"%08X",Float.floatToRawIntBits(value)));if(Float.isFinite(value))floats.add(value);else{floats.add(JsonNull.INSTANCE);nonfinite++;}}
            probe.row.add("actual_original_VS_BoundStage_"+key,floats);probe.row.add("actual_original_VS_BoundStage_"+key+"_raw_bits",bits);probe.row.addProperty("actual_original_VS_BoundStage_"+key+"_nonfinite",nonfinite);
        }
        probe.row.addProperty("actual_VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));probe.row.addProperty("actual_EBO",GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING));
        probe.row.addProperty("actual_bound_pipeline",GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING));probe.row.addProperty("actual_current_program",GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM));
        if(GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING)!=probe.vao||GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING)!=probe.pipeline||GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)!=0)
            throw new IllegalStateException("HOS query metadata did not surround its exact original GPU draw");
        driverSnapshot(probe,actual);
        NativeHammerOfSolAsyncBuffers.afterDraw(probe.row);
        probe.bound=true;
    }

    /** CPU driver state only, after that same successful actual draw. No
     * buffer payload mapping/readback, raster replay or result wait. */
    private static void driverSnapshot(Probe probe,NativeSolarOwnedMaterialBindings.BoundStage submitted){
        int program=probe.row.get("actual_vertex_program").getAsInt();
        int oldActiveTexture=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),oldCopy=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER);
        int oldVao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING),oldEbo=GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING);
        int oldArray=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING),oldProgram=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),oldPipeline=GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING);
        try {
            var buffers=new JsonObject();var mismatches=new JsonArray();int compared=0;
            for(String key:List.of("C_cb0","C_cb1","C_cb12")){
                float[] expected=submitted.originalConstantBuffers().get(key);
                if(expected==null)continue;
                if(expected.length%4!=0)throw new IllegalStateException("Submitted vec4 buffer has partial row");
                var values=new JsonArray();var bits=new JsonArray();var locations=new JsonArray();
                for(int row=0;row<expected.length/4;row++){
                    int location=GL20.glGetUniformLocation(program,key+"["+row+"]");locations.add(location);
                    if(location<0){for(int k=0;k<4;k++){values.add(JsonNull.INSTANCE);bits.add(JsonNull.INSTANCE);}continue;}
                    float[] actual=new float[4];GL20.glGetUniformfv(program,location,actual);
                    for(int lane=0;lane<4;lane++){
                        int at=row*4+lane,from=Float.floatToRawIntBits(expected[at]),to=Float.floatToRawIntBits(actual[lane]);compared++;
                        if(Float.isFinite(actual[lane]))values.add(actual[lane]);else values.add(JsonNull.INSTANCE);
                        bits.add(String.format(Locale.ROOT,"%08X",to));
                        if(from!=to){var delta=new JsonObject();delta.addProperty("buffer",key);delta.addProperty("row",row);delta.addProperty("lane",lane);delta.addProperty("submitted_bits",String.format(Locale.ROOT,"%08X",from));delta.addProperty("actual_driver_bits",String.format(Locale.ROOT,"%08X",to));mismatches.add(delta);}
                    }
                }
                var b=new JsonObject();b.add("actual_driver_values",values);b.add("actual_driver_raw_bits",bits);b.add("actual_driver_row_locations",locations);buffers.add(key,b);
            }
            probe.row.add("actual_driver_VS_buffers",buffers);probe.row.addProperty("actual_submitted_vs_driver_compared_active_lanes",compared);
            probe.row.addProperty("actual_submitted_vs_driver_mismatched_active_lanes",mismatches.size());probe.row.add("actual_submitted_vs_driver_mismatches",mismatches);
            var attributes=new JsonArray();
            for(int i=0;i<GL20.glGetProgrami(program,GL20.GL_ACTIVE_ATTRIBUTES);i++){
                IntBuffer size=BufferUtils.createIntBuffer(1),type=BufferUtils.createIntBuffer(1);String name=GL20.glGetActiveAttrib(program,i,size,type);int location=GL20.glGetAttribLocation(program,name);if(location<0)continue;
                var a=new JsonObject();a.addProperty("name",name);a.addProperty("location",location);a.addProperty("shader_scalar_type",type.get(0));
                for(int pname:new int[]{GL20.GL_VERTEX_ATTRIB_ARRAY_ENABLED,GL20.GL_VERTEX_ATTRIB_ARRAY_SIZE,GL20.GL_VERTEX_ATTRIB_ARRAY_TYPE,GL20.GL_VERTEX_ATTRIB_ARRAY_NORMALIZED,GL20.GL_VERTEX_ATTRIB_ARRAY_STRIDE,GL20.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING,GL30.GL_VERTEX_ATTRIB_ARRAY_INTEGER,GL33.GL_VERTEX_ATTRIB_ARRAY_DIVISOR})a.addProperty("0x"+Integer.toHexString(pname),GL20.glGetVertexAttribi(location,pname));
                int buffer=GL20.glGetVertexAttribi(location,GL20.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING);
                a.addProperty("byte_pointer",GL20.glGetVertexAttribPointer(location,GL20.GL_VERTEX_ATTRIB_ARRAY_POINTER));
                if(buffer!=0)a.addProperty("actual_bound_buffer_byte_size",bufferSize(buffer));attributes.add(a);
            }
            probe.row.add("actual_driver_vertex_attributes",attributes);probe.row.addProperty("actual_driver_EBO_byte_size",oldEbo==0?0:bufferSize(oldEbo));
            var viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);probe.row.add("actual_driver_viewport",new Gson().toJsonTree(viewport));
            int pipeline=GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING);var actualStages=new JsonObject();
            for(int stage:new int[]{GL20.GL_VERTEX_SHADER,GL20.GL_FRAGMENT_SHADER,GL32.GL_GEOMETRY_SHADER,GL40.GL_TESS_CONTROL_SHADER,GL40.GL_TESS_EVALUATION_SHADER,GL43.GL_COMPUTE_SHADER})actualStages.addProperty("0x"+Integer.toHexString(stage),GL41.glGetProgramPipelinei(pipeline,stage));
            actualStages.addProperty("active_program",GL41.glGetProgramPipelinei(pipeline,GL41.GL_ACTIVE_PROGRAM));actualStages.addProperty("validation_status_without_new_validation",GL41.glGetProgramPipelinei(pipeline,GL20.GL_VALIDATE_STATUS));probe.row.add("actual_pipeline_stage_programs_after_draw",actualStages);
            probe.row.addProperty("actual_driver_draw_framebuffer",GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING));
            probe.row.addProperty("actual_driver_framebuffer_samples",GL11.glGetInteger(GL13.GL_SAMPLES));
            int[] polygonMode=new int[2];GL11.glGetIntegerv(GL11.GL_POLYGON_MODE,polygonMode);
            probe.row.add("actual_driver_polygon_mode",new Gson().toJsonTree(polygonMode));
            probe.row.addProperty("actual_driver_line_width",GL11.glGetFloat(GL11.GL_LINE_WIDTH));
            probe.row.addProperty("actual_driver_point_size",GL11.glGetFloat(GL11.GL_POINT_SIZE));
            var raster=new JsonObject();for(int capability:new int[]{GL11.GL_DEPTH_TEST,GL11.GL_CULL_FACE,GL11.GL_SCISSOR_TEST,GL32.GL_DEPTH_CLAMP,GL30.GL_RASTERIZER_DISCARD})raster.addProperty("0x"+Integer.toHexString(capability),GL11.glIsEnabled(capability));probe.row.add("actual_driver_raster_capabilities",raster);
            probe.row.addProperty("actual_driver_fixed_restart_after_draw",GL11.glIsEnabled(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX));
            probe.row.addProperty("fixed_restart_snapshot_boundary","After draw() restored its try/finally state; not a readback of the during-draw flag. Original draw enables fixed restart for source primitive5, disables it for primitive3.");
            int sampler=GL20.glGetUniformLocation(program,"C_t1_load");var skin=new JsonObject();skin.addProperty("actual_sampler_location",sampler);
            if(sampler>=0){
                int unit=GL20.glGetUniformi(program,sampler);skin.addProperty("actual_sampler_unit",unit);
                GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);int texture=GL11.glGetInteger(GL31.GL_TEXTURE_BINDING_BUFFER);
                skin.addProperty("actual_texture_buffer_object",texture);skin.addProperty("actual_unit_sampler_object",GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,unit));
                if(texture!=0){
                    int backing=GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL31.GL_TEXTURE_BUFFER_DATA_STORE_BINDING);
                    skin.addProperty("actual_view_backing_buffer",backing);skin.addProperty("actual_view_width_texels",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL11.GL_TEXTURE_WIDTH));
                    skin.addProperty("actual_view_internal_format",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL11.GL_TEXTURE_INTERNAL_FORMAT));
                    skin.addProperty("actual_view_byte_offset",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL43.GL_TEXTURE_BUFFER_OFFSET));
                    skin.addProperty("actual_view_byte_size",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL43.GL_TEXTURE_BUFFER_SIZE));
                    if(backing!=0)skin.addProperty("actual_view_backing_byte_size",bufferSize(backing));
                }
                int oob=GL20.glGetUniformLocation(program,"C_t1_outOfBounds");skin.addProperty("actual_oob_location",oob);
                if(oob>=0){int[] values=new int[4];GL30.glGetUniformuiv(program,oob,values);var bits=new JsonArray();for(int value:values)bits.add(String.format(Locale.ROOT,"%08X",value));skin.add("actual_oob_u32_bits",bits);}
            }
            probe.row.add("actual_driver_Vertex_t1",skin);
        } finally {
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,oldCopy);GL13.glActiveTexture(oldActiveTexture);
            boolean unchanged=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING)==oldVao&&GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING)==oldEbo
                &&GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING)==oldArray&&GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==oldProgram
                &&GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING)==oldPipeline&&GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER)==oldCopy&&GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE)==oldActiveTexture;
            probe.row.addProperty("actual_driver_snapshot_preserved_GL_bindings",unchanged);
            if(!unchanged)throw new IllegalStateException("HOS driver snapshot changed original draw state");
        }
        probe.row.addProperty("actual_GPU_buffer_payload_readback",false);
    }
    private static long bufferSize(int buffer){GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,buffer);return GL32.glGetBufferParameteri64(GL31.GL_COPY_READ_BUFFER,GL15.GL_BUFFER_SIZE);}
    static void end(Probe probe,boolean actualDrawSucceeded){
        if(probe==null)return;if(active!=probe)throw new IllegalStateException("HOS async query end has no matching begin");
        GL15.glEndQuery(GL15.GL_SAMPLES_PASSED);active=null;
        probe.row.addProperty("actual_original_draw_succeeded",actualDrawSucceeded);probe.row.addProperty("actual_original_draw_bound_callback",probe.bound);
        PENDING.addLast(probe);
        if(actualDrawSucceeded&&!probe.bound)throw new IllegalStateException("Successful HOS samples draw lacked exact BoundStage");
    }
    /** Frame-end only: QUERY_RESULT is never requested before AVAILABLE=true. */
    static void poll()throws IOException {
        if(!ENABLED)return;NativeHammerOfSolAsyncBuffers.poll();if(active!=null)throw new IllegalStateException("HOS samples query still active at frame end");
        var completed=new ArrayList<JsonObject>();
        for(var it=PENDING.iterator();it.hasNext();){var probe=it.next();
            if(GL15.glGetQueryObjecti(probe.query,GL15.GL_QUERY_RESULT_AVAILABLE)==GL11.GL_FALSE)continue;
            long samples=GL33.glGetQueryObjectui64(probe.query,GL15.GL_QUERY_RESULT);
            probe.row.addProperty("actual_samples_passed_u64",Long.toUnsignedString(samples));probe.row.addProperty("actual_result_available_pose_frame",GuardianPoseSockets.frame());probe.row.addProperty("actual_query_result_was_available_before_read",true);
            probe.row.addProperty("boundary","One unchanged real original indexed transparent draw, no VS replay/shader variant. Asynchronous GL_SAMPLES_PASSED read only after AVAILABLE, counts samples including overdraw/MSAA rather than unique pixels. BoundStage is the actual submitted CPU binding, not a driver uniform readback. No visual acceptance claim.");
            completed.add(probe.row);GL15.glDeleteQueries(probe.query);it.remove();
        }
        write(completed);
        NativeHammerOfSolActualFeedback.poll();
    }
    static void close()throws IOException {
        if(!ENABLED)return;poll();NativeHammerOfSolAsyncBuffers.close();NativeHammerOfSolActualFeedback.close();var unfinished=new ArrayList<JsonObject>();
        while(!PENDING.isEmpty()){var probe=PENDING.removeFirst();probe.row.addProperty("event","original_HOS_async_query_retired_without_available_result");probe.row.addProperty("query_result_read",false);unfinished.add(probe.row);GL15.glDeleteQueries(probe.query);}
        write(unfinished);FRAMES.clear();
    }
    private static void write(List<JsonObject> rows)throws IOException {
        if(rows.isEmpty())return;var text=new StringBuilder();for(var row:rows){row.addProperty("development_diagnostic",true);row.addProperty("forced_GPU_readback",false);row.addProperty("visual_acceptance_passed",false);text.append(row).append('\n');}
        Path out=Minecraft.getInstance().gameDirectory.toPath().resolve("hammer-of-sol-layer-development-diagnostic")
            .resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));Files.createDirectories(out);
        Files.writeString(out.resolve("actual_original_draw_async_samples.jsonl"),text,StandardOpenOption.CREATE,StandardOpenOption.APPEND);
    }
}
