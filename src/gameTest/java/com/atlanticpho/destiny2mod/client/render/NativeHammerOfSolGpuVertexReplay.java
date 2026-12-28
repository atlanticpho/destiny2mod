package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.*;
import java.nio.IntBuffer;
import org.lwjgl.BufferUtils;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.*;

/** Opt-in bounded GPU VS replay AFTER an unchanged real indexed draw.
 * This is not feedback from that original draw. It shares its actual attached
 * compiled VS, live driver uniforms, sampler units, VAO/EBO and index range.
 * It never substitutes a shader source, attribute buffer, matrix or texture. */
final class NativeHammerOfSolGpuVertexReplay {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerOfSolGpuVertexReplay")
        &&Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");
    private static final Map<String,LinkedHashSet<Long>> FRAMES=new LinkedHashMap<>();
    private static final int FRAME_LIMIT=3;
    private NativeHammerOfSolGpuVertexReplay(){}
    /** Retain only the same real compiled shader object on its production
     * stage program for this diagnostic. createStage still glDeleteShader's
     * handle: deletion is deferred until both actual/TF programs detach/die. */
    static boolean retainAttachedShader(String material,String stage){
        return ENABLED&&"Vertex".equals(stage)
            &&Set.of("80C3421A","80C34220","80C3424B","80C34254").contains(material);
    }

    static void afterDraw(JsonObject model,JsonObject mesh,JsonObject part,String material,int submittedStage,
            NativeSolarMaterialGl.RasterPipeline actualPipeline,int actualVao)throws IOException {
        if(!ENABLED||submittedStage!=7)return;
        String modelTag=model.get("model").getAsString();
        if(!Set.of("80C34226","80C34258").contains(modelTag))return;
        var casts=NativeHammerOfSolPresentation.diagnosticCasts();if(casts.size()!=1)return;
        var cast=casts.getFirst();if(cast.phases.stream().noneMatch(p->p.scope==3&&!p.stopped))return;
        long frame=GuardianPoseSockets.frame();
        String key=cast.id+"/"+modelTag+"/"+material+"/"+part.get("index_offset");
        var frames=FRAMES.computeIfAbsent(key,x->new LinkedHashSet<>());
        if(frames.contains(frame)||frames.size()>=FRAME_LIMIT)return;
        if(GL11.glGetBoolean(GL40.GL_TRANSFORM_FEEDBACK_BUFFER_ACTIVE))
            throw new IllegalStateException("HOS diagnostic refuses to interrupt existing transform feedback");
        int count=part.get("index_count").getAsInt(),primitive=part.get("primitive_type").getAsInt();
        if(count<=0||count>1_000_000||(primitive!=3&&primitive!=5))
            throw new IllegalStateException("Bounded original HOS indexed triangles/strip required");
        int mode=primitive==3?GL11.GL_TRIANGLES:GL11.GL_TRIANGLE_STRIP;
        long offset=2L*part.get("index_offset").getAsInt();
        int originalProgram=actualPipeline.vertex().program();
        if(GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)!=0
                ||GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING)!=actualPipeline.pipeline()
                ||GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING)!=actualVao)
            throw new IllegalStateException("HOS replay must immediately follow its unchanged real GPU draw");
        var row=new JsonObject();row.addProperty("event","actual_GPU_same_VS_indexed_replay");
        row.addProperty("cast",cast.id.cast());row.addProperty("owner",cast.id.owner());row.addProperty("frame",frame);
        row.addProperty("receipt_frame",NativeSolarFrameReceipt.pendingSerial());row.addProperty("model",modelTag);row.addProperty("material",material);
        row.addProperty("actual_super_seconds",cast.simulationTime-cast.accepted.serverTick()/20.);
        row.addProperty("actual_camera",Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().toString());
        row.add("actual_part",part.deepCopy());row.add("actual_mesh",mesh.deepCopy());
        row.addProperty("actual_vertex_program",originalProgram);row.addProperty("actual_pipeline",actualPipeline.pipeline());row.addProperty("actual_VAO",actualVao);
        row.addProperty("actual_index_buffer",GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING));row.addProperty("actual_index_byte_offset",offset);
        row.addProperty("actual_index_type",GL11.GL_UNSIGNED_SHORT);row.addProperty("actual_base_vertex",0);row.addProperty("actual_instances",1);
        row.add("actual_attributes",attributes(originalProgram));
        int oldProgram=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),oldPipeline=GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING);
        int oldVao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING),oldTf=GL11.glGetInteger(GL40.GL_TRANSFORM_FEEDBACK_BINDING);
        int oldTfBuffer=GL11.glGetInteger(GL30.GL_TRANSFORM_FEEDBACK_BUFFER_BINDING),oldQuery=GL15.glGetQueryi(GL30.GL_TRANSFORM_FEEDBACK_PRIMITIVES_WRITTEN,GL15.GL_CURRENT_QUERY);
        boolean discard=GL11.glIsEnabled(GL30.GL_RASTERIZER_DISCARD),fixed=GL11.glIsEnabled(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);
        if(oldQuery!=0)throw new IllegalStateException("HOS replay refuses to nest a live TF query");
        int replay=0,tf=0,buffer=0,query=0;boolean tfActive=false,queryActive=false;
        try {
            replay=linkedReplay(originalProgram,row);row.add("actual_driver_uniforms",copyUniforms(originalProgram,replay));
            long bytes=Math.multiplyExact(Math.multiplyExact((long)count,3L),16L);
            tf=GL40.glGenTransformFeedbacks();buffer=GL15.glGenBuffers();query=GL15.glGenQueries();
            GL40.glBindTransformFeedback(GL40.GL_TRANSFORM_FEEDBACK,tf);
            GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,buffer);GL15.glBufferData(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,bytes,GL15.GL_STREAM_READ);
            GL30.glBindBufferBase(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,0,buffer);
            GL41.glBindProgramPipeline(0);GL20.glUseProgram(replay);GL30.glBindVertexArray(actualVao);GL11.glEnable(GL30.GL_RASTERIZER_DISCARD);
            if(primitive==5)GL11.glEnable(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);else GL11.glDisable(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);
            GL15.glBeginQuery(GL30.GL_TRANSFORM_FEEDBACK_PRIMITIVES_WRITTEN,query);queryActive=true;
            GL30.glBeginTransformFeedback(GL11.GL_TRIANGLES);tfActive=true;
            GL32.glDrawElementsInstancedBaseVertex(mode,count,GL11.GL_UNSIGNED_SHORT,offset,1,0);
            GL30.glEndTransformFeedback();tfActive=false;GL15.glEndQuery(GL30.GL_TRANSFORM_FEEDBACK_PRIMITIVES_WRITTEN);queryActive=false;
            long triangles=Integer.toUnsignedLong(GL15.glGetQueryObjectui(query,GL15.GL_QUERY_RESULT));
            if(triangles>count)throw new IllegalStateException("HOS TF output exceeded strict source-index upper bound");
            int vertices=Math.toIntExact(triangles*3),lanes=Math.multiplyExact(vertices,4);
            float[] clips=new float[lanes];if(lanes>0)GL15.glGetBufferSubData(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,0,clips);
            row.addProperty("actual_GPU_written_triangles",triangles);row.addProperty("actual_GPU_written_vertices",vertices);
            addClips(row,clips);frames.add(frame);
        } finally {
            if(tfActive)GL30.glEndTransformFeedback();if(queryActive)GL15.glEndQuery(GL30.GL_TRANSFORM_FEEDBACK_PRIMITIVES_WRITTEN);
            GL40.glBindTransformFeedback(GL40.GL_TRANSFORM_FEEDBACK,oldTf);GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,oldTfBuffer);
            GL30.glBindVertexArray(oldVao);GL20.glUseProgram(oldProgram);GL41.glBindProgramPipeline(oldPipeline);
            if(discard)GL11.glEnable(GL30.GL_RASTERIZER_DISCARD);else GL11.glDisable(GL30.GL_RASTERIZER_DISCARD);
            if(fixed)GL11.glEnable(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);else GL11.glDisable(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);
            if(query!=0)GL15.glDeleteQueries(query);if(buffer!=0)GL15.glDeleteBuffers(buffer);if(tf!=0)GL40.glDeleteTransformFeedbacks(tf);if(replay!=0)GL20.glDeleteProgram(replay);
        }
        row.addProperty("GPU_transform_feedback",true);row.addProperty("feedback_from_original_draw",false);
        row.addProperty("boundary","Development GPU replay after the actual draw: same attached compiled original VS, driver-read uniforms/sampler units, same live VAO/EBO/index range. Not original-draw feedback, normal cadence, or visual acceptance. gl_Position includes original wrapper GL Y/Z conversion.");
        row.addProperty("development_diagnostic",true);row.addProperty("forced_readback_workload",true);row.addProperty("visual_acceptance_passed",false);
        Path out=Minecraft.getInstance().gameDirectory.toPath().resolve("hammer-of-sol-layer-development-diagnostic")
            .resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));Files.createDirectories(out);
        Files.writeString(out.resolve("actual_gpu_vertex_replay.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
    }

    private static int linkedReplay(int original,JsonObject metadata){
        int[] shaders=new int[GL20.glGetProgrami(original,GL20.GL_ATTACHED_SHADERS)];GL20.glGetAttachedShaders(original,(int[])null,shaders);
        int vertex=0;for(int shader:shaders)if(GL20.glGetShaderi(shader,GL20.GL_SHADER_TYPE)==GL20.GL_VERTEX_SHADER){if(vertex!=0)throw new IllegalStateException("Multiple attached VS objects");vertex=shader;}
        if(vertex==0)throw new IllegalStateException("Actual compiled VS object unavailable; no source replacement permitted");
        metadata.addProperty("actual_attached_vertex_shader",vertex);
        metadata.addProperty("actual_attached_shader_delete_pending",GL20.glGetShaderi(vertex,GL20.GL_DELETE_STATUS)!=0);
        metadata.addProperty("diagnostic_only_retains_actual_compiled_VS_object",true);
        int result=GL20.glCreateProgram();boolean success=false;
        try {
            GL41.glProgramParameteri(result,GL41.GL_PROGRAM_SEPARABLE,GL11.GL_TRUE);GL20.glAttachShader(result,vertex);
            for(int i=0;i<GL20.glGetProgrami(original,GL20.GL_ACTIVE_ATTRIBUTES);i++){
                IntBuffer size=BufferUtils.createIntBuffer(1),type=BufferUtils.createIntBuffer(1);String name=GL20.glGetActiveAttrib(original,i,size,type);int location=GL20.glGetAttribLocation(original,name);
                if(location>=0)GL20.glBindAttribLocation(result,location,name);
            }
            GL30.glTransformFeedbackVaryings(result,new CharSequence[]{"gl_Position"},GL30.GL_INTERLEAVED_ATTRIBS);GL20.glLinkProgram(result);
            if(GL20.glGetProgrami(result,GL20.GL_LINK_STATUS)==GL11.GL_FALSE)throw new IllegalStateException("Actual VS TF relink failed: "+GL20.glGetProgramInfoLog(result));
            success=true;return result;
        } finally {if(!success)GL20.glDeleteProgram(result);}
    }

    /** All values are queried from the actual original program, not BoundStage. */
    private static JsonArray copyUniforms(int original,int replay){
        JsonArray rows=new JsonArray();
        for(int i=0;i<GL20.glGetProgrami(original,GL20.GL_ACTIVE_UNIFORMS);i++){
            IntBuffer size=BufferUtils.createIntBuffer(1),type=BufferUtils.createIntBuffer(1);String name=GL20.glGetActiveUniform(original,i,size,type);
            String base=name.endsWith("[0]")?name.substring(0,name.length()-3):name;
            for(int element=0;element<size.get(0);element++){
                String item=size.get(0)>1?base+"["+element+"]":name;int from=GL20.glGetUniformLocation(original,item),to=GL20.glGetUniformLocation(replay,item);
                if(from<0)throw new IllegalStateException("Cannot query actual uniform "+item);
                var row=new JsonObject();row.addProperty("name",item);row.addProperty("type",type.get(0));row.addProperty("actual_location",from);row.addProperty("replay_location",to);
                switch(type.get(0)){
                    case GL11.GL_FLOAT,GL20.GL_FLOAT_VEC2,GL20.GL_FLOAT_VEC3,GL20.GL_FLOAT_VEC4->{
                        int n=type.get(0)==GL11.GL_FLOAT?1:type.get(0)-GL20.GL_FLOAT_VEC2+2;float[] values=new float[n];GL20.glGetUniformfv(original,from,values);row.add("value",floats(values));
                        if(to>=0)switch(n){case 1->GL41.glProgramUniform1fv(replay,to,values);case 2->GL41.glProgramUniform2fv(replay,to,values);case 3->GL41.glProgramUniform3fv(replay,to,values);case 4->GL41.glProgramUniform4fv(replay,to,values);}
                    }
                    case GL11.GL_INT,GL20.GL_BOOL,GL20.GL_SAMPLER_2D,GL20.GL_SAMPLER_3D,GL20.GL_SAMPLER_CUBE,GL31.GL_SAMPLER_BUFFER,GL31.GL_INT_SAMPLER_BUFFER,GL31.GL_UNSIGNED_INT_SAMPLER_BUFFER->{
                        int value=GL20.glGetUniformi(original,from);row.addProperty("value",value);if(to>=0)GL41.glProgramUniform1i(replay,to,value);
                    }
                    case GL20.GL_INT_VEC2,GL20.GL_INT_VEC3,GL20.GL_INT_VEC4,GL20.GL_BOOL_VEC2,GL20.GL_BOOL_VEC3,GL20.GL_BOOL_VEC4->{
                        int n=type.get(0)>=GL20.GL_BOOL_VEC2?type.get(0)-GL20.GL_BOOL_VEC2+2:type.get(0)-GL20.GL_INT_VEC2+2;
                        int[] values=new int[n];GL20.glGetUniformiv(original,from,values);row.add("value",new Gson().toJsonTree(values));
                        if(to>=0)switch(n){case 2->GL41.glProgramUniform2iv(replay,to,values);case 3->GL41.glProgramUniform3iv(replay,to,values);case 4->GL41.glProgramUniform4iv(replay,to,values);}
                    }
                    case GL11.GL_UNSIGNED_INT,GL30.GL_UNSIGNED_INT_VEC2,GL30.GL_UNSIGNED_INT_VEC3,GL30.GL_UNSIGNED_INT_VEC4->{
                        int n=type.get(0)==GL11.GL_UNSIGNED_INT?1:type.get(0)-GL30.GL_UNSIGNED_INT_VEC2+2;
                        int[] values=new int[n];GL30.glGetUniformuiv(original,from,values);var bits=new JsonArray();
                        for(int value:values)bits.add(String.format(Locale.ROOT,"%08X",value));row.add("value_u32_bits",bits);
                        if(to>=0)switch(n){case 1->GL41.glProgramUniform1uiv(replay,to,values);case 2->GL41.glProgramUniform2uiv(replay,to,values);case 3->GL41.glProgramUniform3uiv(replay,to,values);case 4->GL41.glProgramUniform4uiv(replay,to,values);}
                    }
                    default->throw new IllegalStateException("Unproved HOS replay uniform type 0x"+Integer.toHexString(type.get(0))+" "+item);
                }
                rows.add(row);
            }
        }
        for(int i=0;i<GL20.glGetProgrami(replay,GL20.GL_ACTIVE_UNIFORMS);i++){
            IntBuffer size=BufferUtils.createIntBuffer(1),type=BufferUtils.createIntBuffer(1);String name=GL20.glGetActiveUniform(replay,i,size,type);
            if(GL20.glGetUniformLocation(original,name)<0)throw new IllegalStateException("Replay-only uniform has no actual producer: "+name);
        }
        return rows;
    }
    private static JsonArray attributes(int program){
        var rows=new JsonArray();for(int i=0;i<GL20.glGetProgrami(program,GL20.GL_ACTIVE_ATTRIBUTES);i++){
            IntBuffer size=BufferUtils.createIntBuffer(1),type=BufferUtils.createIntBuffer(1);String name=GL20.glGetActiveAttrib(program,i,size,type);int location=GL20.glGetAttribLocation(program,name);if(location<0)continue;
            var row=new JsonObject();row.addProperty("name",name);row.addProperty("location",location);
            for(int pname:new int[]{GL20.GL_VERTEX_ATTRIB_ARRAY_ENABLED,GL20.GL_VERTEX_ATTRIB_ARRAY_SIZE,GL20.GL_VERTEX_ATTRIB_ARRAY_TYPE,GL20.GL_VERTEX_ATTRIB_ARRAY_NORMALIZED,GL20.GL_VERTEX_ATTRIB_ARRAY_STRIDE,GL20.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING,GL30.GL_VERTEX_ATTRIB_ARRAY_INTEGER,GL33.GL_VERTEX_ATTRIB_ARRAY_DIVISOR})row.addProperty("0x"+Integer.toHexString(pname),GL20.glGetVertexAttribi(location,pname));
            row.addProperty("byte_pointer",GL20.glGetVertexAttribPointer(location,GL20.GL_VERTEX_ATTRIB_ARRAY_POINTER));rows.add(row);
        }return rows;
    }
    private static JsonArray floats(float[] values){var result=new JsonArray();for(float value:values)if(Float.isFinite(value))result.add(value);else result.add(JsonNull.INSTANCE);return result;}
    private static void addClips(JsonObject row,float[] values){
        int finite=0,positive=0,nonpositive=0,invalid=0;double[] min={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY},max={-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY};
        double[] nmin={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY},nmax={-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY};
        var raw=new JsonArray();for(int i=0;i<values.length;i+=4){boolean valid=true;for(int k=0;k<4;k++)valid&=Float.isFinite(values[i+k]);if(!valid){invalid++;continue;}finite++;for(int k=0;k<4;k++){min[k]=Math.min(min[k],values[i+k]);max[k]=Math.max(max[k],values[i+k]);}if(values[i+3]>0){positive++;for(int k=0;k<3;k++){double x=(double)values[i+k]/values[i+3];nmin[k]=Math.min(nmin[k],x);nmax[k]=Math.max(nmax[k],x);}}else nonpositive++;}
        // Exact per-emitted-vertex bits make later indexed CPU replay possible;
        // include all bounded source outputs, not only handpicked extrema.
        for(float value:values)raw.add(String.format(Locale.ROOT,"%08X",Float.floatToRawIntBits(value)));
        row.add("actual_GPU_gl_Position_raw_bits",raw);row.addProperty("finite_vertices",finite);row.addProperty("nonfinite_vertices",invalid);row.addProperty("positive_w_vertices",positive);row.addProperty("nonpositive_w_vertices",nonpositive);
        row.add("actual_GPU_GL_clip_min",finite==0?JsonNull.INSTANCE:new Gson().toJsonTree(min));row.add("actual_GPU_GL_clip_max",finite==0?JsonNull.INSTANCE:new Gson().toJsonTree(max));
        row.add("actual_GPU_GL_NDC_min",positive==0?JsonNull.INSTANCE:new Gson().toJsonTree(nmin));row.add("actual_GPU_GL_NDC_max",positive==0?JsonNull.INSTANCE:new Gson().toJsonTree(nmax));
    }
}
