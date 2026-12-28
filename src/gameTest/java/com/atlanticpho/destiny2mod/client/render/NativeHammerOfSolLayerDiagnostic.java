package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.*;

/** Bounded actual-draw evidence only. Readbacks deliberately stall this
 * diagnostic run; they do not prove normal rendering cadence or acceptance. */
final class NativeHammerOfSolLayerDiagnostic {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerOfSolLayerProbe")
        &&Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");
    // Optional exact material selection limits forced readback work. It does
    // not change source selection, birth, update, draw, or any production path.
    private static final String MATERIAL=System.getProperty("destiny2mod.hammerOfSolLayerProbeMaterial","");
    private static final int SCOPE=Integer.getInteger("destiny2mod.hammerOfSolLayerProbeScope",0);
    private static final double MIN_AGE=Double.parseDouble(System.getProperty("destiny2mod.hammerOfSolLayerProbeMinAgeSeconds","0"));
    private static final Map<String,JsonObject> WORKS=new LinkedHashMap<>();
    private static final Map<String,Integer> ATTEMPTS=new LinkedHashMap<>(),PREPARE_COUNTS=new LinkedHashMap<>();
    private static final Set<String> CONTRIBUTED=new HashSet<>(),NON_COLOUR=new HashSet<>();
    private static final Map<String,Prepared> PREPARED=new LinkedHashMap<>();
    private static final Set<String> RIGID_SAMPLES=new HashSet<>();
    private static final Set<String> RIGID_COLOUR_SAMPLES=new HashSet<>();
    record RigidColour(JsonObject metadata,float[] pixels){}
    static RigidColour beforeRigid(JsonObject model,JsonObject mesh,JsonObject part,String material,int stage,NativeSolarMaterialGl.Framebuffer target){
        if(!Boolean.getBoolean("destiny2mod.hammerOfSolRigidLayerProbe")||!Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness")||stage!=7)return null;
        String tag=model.get("model").getAsString();if(!Set.of("80C34226","80C34258").contains(tag))return null;
        var casts=NativeHammerOfSolPresentation.diagnosticCasts();if(casts.size()!=1)return null;var cast=casts.getFirst();
        if(cast.phases.stream().noneMatch(p->p.scope==3&&!p.stopped))return null;
        String key=cast.id+"/"+tag+"/"+material+"/"+part.get("index_offset");if(!RIGID_COLOUR_SAMPLES.add(key))return null;
        var row=new JsonObject();row.addProperty("event","actual_rigid_transparent_single_draw_HDR_difference");row.addProperty("cast",cast.id.cast());row.addProperty("frame",NativeSolarFrameReceipt.pendingSerial());row.addProperty("pose_frame",GuardianPoseSockets.frame());row.addProperty("material",material);row.addProperty("model",tag);row.addProperty("actual_super_elapsed_seconds",cast.simulationTime-cast.accepted.serverTick()/20.);row.addProperty("actual_camera",Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().toString());row.addProperty("width",target.originalWidth());row.addProperty("height",target.originalHeight());row.add("actual_model",model.deepCopy());row.add("actual_mesh",mesh.deepCopy());row.add("actual_part",part.deepCopy());
        return new RigidColour(row,image(target,0));
    }
    static void rigidBound(RigidColour probe,NativeSolarOwnedMaterialBindings.BoundStage bound){
        if(probe==null)return;for(String key:List.of("C_cb0","C_cb1","C_cb12"))if(bound.originalConstantBuffers().containsKey(key))addFloats(probe.metadata(),"actual_bound_"+key,bound.originalConstantBuffers().get(key));
    }
    static void afterRigid(RigidColour probe,NativeSolarMaterialGl.Framebuffer target)throws IOException{
        if(probe==null)return;var row=probe.metadata();float[] after=image(target,0),delta=new float[after.length];int width=target.originalWidth(),height=target.originalHeight(),changed=0,invalid=0,minX=width,minY=height,maxX=-1,maxY=-1;float peak=0;
        for(int i=0;i<width*height;i++){boolean differs=false,finite=true;for(int lane=0;lane<3;lane++){int at=i*4+lane;delta[at]=after[at]-probe.pixels()[at];finite&=Float.isFinite(delta[at]);differs|=after[at]!=probe.pixels()[at];peak=Math.max(peak,delta[at]);}if(!finite){invalid++;continue;}if(differs){changed++;minX=Math.min(minX,i%width);maxX=Math.max(maxX,i%width);minY=Math.min(minY,height-1-i/width);maxY=Math.max(maxY,height-1-i/width);}}
        row.addProperty("actual_changed_RGB_pixels",changed);row.addProperty("actual_nonfinite_RGB_pixels",invalid);row.addProperty("peak_positive_HDR_difference",peak);row.add("changed_pixel_bounds",maxX<0?JsonNull.INSTANCE:new Gson().toJsonTree(new int[]{minX,minY,maxX,maxY}));
        String name="rigid_"+row.get("model").getAsString()+"_"+row.get("material").getAsString()+"_frame_"+row.get("frame").getAsLong();png(name+"_before.png",probe.pixels(),width,height,false);png(name+"_after.png",after,width,height,false);png(name+"_delta.png",delta,width,height,true);row.addProperty("actual_delta_png",name+"_delta.png");row.addProperty("boundary","Exactly one unchanged actual indexed transparent model draw, bracketed on its real scene HDR target; forced development readback, not normal cadence or acceptance.");write(row);
    }
    static boolean rigidWanted(JsonObject model,JsonObject part,String material){
        if(!ENABLED||SCOPE!=1||!"80C34226".equals(model.get("model").getAsString()))return false;
        var casts=NativeHammerOfSolPresentation.diagnosticCasts();if(casts.size()!=1)return false;
        var cast=casts.getFirst();if(cast.phases.stream().noneMatch(p->p.scope==1&&cast.simulationTime-p.born>=MIN_AGE))return false;
        return !RIGID_SAMPLES.contains(cast.id+"/"+material+"/"+part.get("index_offset"));
    }
    static void rigid(JsonObject model,JsonObject mesh,JsonObject part,String material,
                      NativeSolarOwnedMaterialBindings.BoundStage bound)throws IOException{
        var casts=NativeHammerOfSolPresentation.diagnosticCasts();if(casts.size()!=1)return;var cast=casts.getFirst();
        if(!RIGID_SAMPLES.add(cast.id+"/"+material+"/"+part.get("index_offset")))return;
        var row=new JsonObject();row.addProperty("event","actual_C34226_bound_vertex_constants");row.addProperty("cast",cast.id.cast());row.addProperty("frame",GuardianPoseSockets.frame());
        row.addProperty("actual_super_elapsed_seconds",cast.simulationTime-cast.accepted.serverTick()/20.);row.addProperty("material",material);
        row.add("actual_model",model.deepCopy());row.add("actual_mesh",mesh.deepCopy());row.add("actual_part",part.deepCopy());
        for(String key:List.of("C_cb0","C_cb1","C_cb12"))if(bound.originalConstantBuffers().containsKey(key))addFloats(row,"actual_bound_"+key,bound.originalConstantBuffers().get(key));
        row.addProperty("boundary","Actual successful vertex binder immediately surrounding this original indexed draw; single real paid harness cast. No replayed shader, replacement pose, or zero-filled constants.");write(row);
    }
    private record Prepared(long frame,float[] input,float[] output,JsonObject evidence){}
    record Before(String key,JsonObject metadata,int width,int height,float[][] planes,
            Map<String,float[]> vertex,Map<String,float[]> pixel,long started){}
    static boolean enabled(){return ENABLED;}
    static void annotate(Map<String,Object> resources,NativeSolarMcParticleCollector.Source source,
                         NativeSolarMcParticleRecords.Updated actual)throws IOException{
        if(!ENABLED||!(source instanceof NativeHammerOfSolPresentation.Cast cast))return;
        var metadata=metadata(cast,actual);if(metadata!=null)resources.put("mc:hos_layer_probe",metadata);
    }
    private static JsonObject metadata(NativeHammerOfSolPresentation.Cast cast,NativeSolarMcParticleRecords.Updated actual)throws IOException{
        // Work4 may detach attachment48 while its original records still have
        // a live tail. Join the actual batch allocation, never a stale actor ID.
        var owner=cast.batch.diagnosticOwner(actual.collected().effect());
        if(owner==null||owner.phase().scope!=SCOPE)return null;var phase=owner.phase();
        String particle=actual.collected().source().tag();var work=cast.batch.sourceDefinition(phase.sequence,owner.work());
        if(work==null)throw new IOException("Actual source raster has no owned emitter identity");
        var row=new JsonObject();row.addProperty("owner",cast.id.owner());row.addProperty("cast",cast.id.cast());row.addProperty("frame",NativeSolarFrameReceipt.pendingSerial());row.addProperty("pose_frame",GuardianPoseSockets.frame());
        row.addProperty("sequence",String.format("%08X",phase.sequence));row.addProperty("scope",phase.scope);row.addProperty("actual_actor",phase.actorId);row.addProperty("work",work.workIndex());row.addProperty("source_offset",work.sourceOffset());
        row.addProperty("particle",particle);row.addProperty("CPU",actual.collected().source().requireSlot(0));row.addProperty("effect_handle",actual.collected().effect().identity.packed());
        row.addProperty("source_simulation_seconds",cast.simulationTime);row.addProperty("source_phase_age_seconds",cast.simulationTime-phase.born);row.addProperty("source_work_head_active",(actual.collected().effect().flagsAC&1)!=0);
        row.addProperty("source_pass",Byte.toUnsignedInt(actual.collected().cpuSource().sourceByte(0x14E)));row.addProperty("source_resolution_group",Byte.toUnsignedInt(actual.collected().cpuSource().sourceByte(0x151)));
        row.addProperty("actual_records",actual.groups().stream().mapToInt(g->g.records.size()).sum());return row;
    }
    private static String identity(JsonObject metadata){return metadata.get("owner").getAsInt()+"/"+metadata.get("cast").getAsLong()+"/"+metadata.get("effect_handle").getAsLong();}
    /** Called after the unchanged real CS dispatch and before raster assembly. */
    static void prepared(NativeSolarMcParticleCollector.Source source,NativeSolarMcParticleRecords.Updated actual,
            int cpuBuffer,int cpuOffset,int outputBuffer,int outputOffset,int records,List<NativeSolarOwnedParticleRuntime.Dispatch> dispatches)throws IOException{
        if(!ENABLED||records==0||!actual.collected().source().tag().equals("80C347EF")||!(source instanceof NativeHammerOfSolPresentation.Cast cast))return;
        var meta=metadata(cast,actual);if(meta==null)return;String key=identity(meta);
        if(PREPARE_COUNTS.getOrDefault(key,0)>=3||PREPARE_COUNTS.size()>=128&&!PREPARE_COUNTS.containsKey(key))return;PREPARE_COUNTS.merge(key,1,Integer::sum);
        int n=Math.min(records,3);float[] input=buffer(cpuBuffer,cpuOffset,n*12),output=buffer(outputBuffer,outputOffset,n*20);
        var evidence=meta.deepCopy();evidence.addProperty("event","actual_C347EF_CPU3_original_C347EC_prepare5");evidence.addProperty("sampled_records",n);
        evidence.addProperty("actual_CPU_byte_offset",cpuOffset);evidence.addProperty("actual_prepare_byte_offset",outputOffset);
        addFloats(evidence,"actual_CPU_input_rows3",input);addFloats(evidence,"actual_prepare_output_rows5",output);
        boolean copies=true;for(int i=0;i<n;i++)for(int lane=0;lane<8;lane++)copies&=Float.floatToRawIntBits(input[i*12+lane])==Float.floatToRawIntBits(output[i*20+lane]);
        evidence.addProperty("first_two_rows_copied_bit_exact",copies);
        var cb=new JsonArray();for(var dispatch:dispatches)if(dispatch.source().material().equals("80C347EC")){
            var values=dispatch.bindings().originalConstantBuffers().get("C_cb0");
            if(values!=null&&values.length>=12&&values[4]*16>=cpuOffset&&values[4]*16<cpuOffset+records*48){var entry=new JsonObject();addFloats(entry,"actual_bound_compute_C_cb0",values);cb.add(entry);}
        }
        evidence.add("actual_compute_dispatches",cb);if(cb.isEmpty())throw new IOException("The actual C347EC dispatch constants were not joined to its CPU input offset");
        PREPARED.put(key,new Prepared(NativeSolarFrameReceipt.pendingSerial(),input,output,evidence));while(PREPARED.size()>16)PREPARED.remove(PREPARED.keySet().iterator().next());write(evidence);
    }
    static Before before(NativeSolarMcParticleRenderer.Draw draw,NativeSolarOwnedMaterialBindings.BoundStage vertex,
                         NativeSolarOwnedMaterialBindings.BoundStage pixel)throws IOException{
        if(!ENABLED||!(draw.vertex().resources().get("mc:hos_layer_probe")instanceof JsonObject metadata))return null;
        if(!MATERIAL.isEmpty()&&!draw.material().equals(MATERIAL))return null;
        if(metadata.get("source_phase_age_seconds").getAsDouble()<MIN_AGE)return null;
        String key=identity(metadata)+"/"+draw.material();
        if(metadata.get("source_pass").getAsInt()!=7){if(NON_COLOUR.size()<128&&NON_COLOUR.add(key)){var row=metadata.deepCopy();row.addProperty("event","actual_non_scene_colour_pass");row.addProperty("material",draw.material());row.addProperty("boundary","Category8 signed distortion/category22 field is not an individual scene HDR colour layer.");write(row);}return null;}
        if(CONTRIBUTED.contains(key)||ATTEMPTS.getOrDefault(key,0)>=3||ATTEMPTS.size()>=128&&!ATTEMPTS.containsKey(key))return null;
        ATTEMPTS.merge(key,1,Integer::sum);long began=System.nanoTime();
        int planes=draw.targets().colors().size()==4?2:1;float[][] before=new float[planes][];for(int i=0;i<planes;i++)before[i]=image(draw.targets(),i);
        return new Before(key,metadata.deepCopy(),draw.targets().originalWidth(),draw.targets().originalHeight(),before,copy(vertex.originalConstantBuffers()),copy(pixel.originalConstantBuffers()),began);
    }
    static void after(NativeSolarMcParticleRenderer.Draw draw,Before before)throws IOException{
        if(before==null)return;var row=before.metadata().deepCopy();row.addProperty("event","actual_source_material_HDR_difference");row.addProperty("material",draw.material());row.addProperty("attempt",ATTEMPTS.get(before.key()));
        row.addProperty("width",before.width());row.addProperty("height",before.height());row.addProperty("colour_attachments_sampled",before.planes().length);
        var planes=new JsonArray();boolean changed=false;
        for(int p=0;p<before.planes().length;p++){
            var after=image(draw.targets(),p);var old=before.planes()[p];float[] difference=new float[after.length];long pixels=0,invalid=0,alphaPixels=0,alphaInvalid=0;int minX=before.width(),minY=before.height(),maxX=-1,maxY=-1;double peak=0,minimum=0,alphaPeak=0,alphaMinimum=0;
            for(int i=0;i<after.length/4;i++){
                boolean differs=false,finite=true;for(int lane=0;lane<3;lane++){float a=after[i*4+lane],b=old[i*4+lane];finite&=Float.isFinite(a)&&Float.isFinite(b);difference[i*4+lane]=a-b;finite&=Float.isFinite(difference[i*4+lane]);differs|=a!=b;}
                float alpha=after[i*4+3]-old[i*4+3];if(Float.isFinite(alpha)&&Float.isFinite(after[i*4+3])&&Float.isFinite(old[i*4+3])){if(alpha!=0)alphaPixels++;alphaPeak=Math.max(alphaPeak,alpha);alphaMinimum=Math.min(alphaMinimum,alpha);}else alphaInvalid++;
                if(!finite){invalid++;continue;}if(differs){pixels++;minX=Math.min(minX,i%before.width());maxX=Math.max(maxX,i%before.width());minY=Math.min(minY,before.height()-1-i/before.width());maxY=Math.max(maxY,before.height()-1-i/before.width());}
                for(int lane=0;lane<3;lane++){peak=Math.max(peak,difference[i*4+lane]);minimum=Math.min(minimum,difference[i*4+lane]);}
            }
            var item=new JsonObject();item.addProperty("attachment",p);item.addProperty("actual_changed_finite_RGB_pixels",pixels);item.addProperty("nonfinite_RGB_input_or_delta_pixels",invalid);item.addProperty("actual_changed_finite_alpha_pixels",alphaPixels);item.addProperty("nonfinite_alpha_input_or_delta_pixels",alphaInvalid);item.addProperty("max_positive_alpha_delta",alphaPeak);item.addProperty("minimum_alpha_delta",alphaMinimum);item.addProperty("max_positive_HDR_delta",peak);item.addProperty("minimum_HDR_delta",minimum);
            item.add("changed_pixel_bounds",maxX<0?JsonNull.INSTANCE:new Gson().toJsonTree(new int[]{minX,minY,maxX,maxY}));changed|=pixels>0;
            String prefix="cast_"+row.get("cast").getAsLong()+"_particle_"+row.get("particle").getAsString()+"_"+draw.material()+"_frame_"+row.get("frame").getAsLong()+"_attempt_"+ATTEMPTS.get(before.key())+"_attachment_"+p;
            png(prefix+"_before.png",old,before.width(),before.height(),false);png(prefix+"_after.png",after,before.width(),before.height(),false);png(prefix+"_positive_delta.png",difference,before.width(),before.height(),true);
            item.addProperty("before_png",prefix+"_before.png");item.addProperty("after_png",prefix+"_after.png");item.addProperty("positive_delta_png",prefix+"_positive_delta.png");planes.add(item);
        }
        row.add("actual_HDR_planes",planes);row.addProperty("diagnostic_wall_nanoseconds",System.nanoTime()-before.started());
        row.addProperty("boundary","Each plane brackets exactly one unchanged real draw. Low-resolution MRT planes precede the original resolve; PNGs use diagnostic x/(1+x) positive tone mapping. Negative changes remain in numeric minima; nonfinite values are counted. Readback stalls are forced development workload, not normal timing or acceptance.");
        for(String name:List.of("C_cb1","C_cb12","C_cb0"))if(before.vertex().containsKey(name))addFloats(row,"actual_bound_VS_"+name,before.vertex().get(name));
        for(String name:List.of("C_cb8","C_cb13"))if(before.pixel().containsKey(name))addFloats(row,"actual_bound_PS_"+name,before.pixel().get(name));
        var actualGeometry=new JsonObject();actualGeometry.addProperty("mode",draw.geometry().mode());actualGeometry.addProperty("count",draw.geometry().count());actualGeometry.addProperty("instances",draw.geometry().instances());
        var attributes=new JsonArray();for(var v:draw.geometry().vertices()){var a=new JsonObject();a.addProperty("semantic",v.semantic());a.addProperty("buffer",v.sourceBuffer());a.addProperty("byte_offset",v.offset());a.addProperty("stride",v.stride());a.addProperty("components",v.components());a.addProperty("divisor",v.divisor());attributes.add(a);}actualGeometry.add("actual_vertex_attributes",attributes);row.add("actual_draw_geometry",actualGeometry);
        if(draw.material().equals("80C347ED")){
            var prepared=PREPARED.get(identity(before.metadata()));if(prepared!=null&&prepared.frame()==row.get("frame").getAsLong())
                row.add("same_frame_original_CPU_prepare",prepared.evidence().deepCopy());
            else row.addProperty("actual_prepare_evidence_unavailable","No same-frame prepared sample; no stale rows or zeros substituted");
            var base=draw.geometry().vertices().stream().filter(v->v.semantic().equals("TEXCOORD0")).findFirst().orElseThrow(()->new IOException("Actual C347ED TEXCOORD0 missing"));
            for(int index=0;index<5;index++){final int i=index;var attribute=draw.geometry().vertices().stream().filter(v->v.semantic().equals("TEXCOORD"+i)).findFirst().orElseThrow(()->new IOException("Actual C347ED prepared attribute missing"));
                if(attribute.sourceBuffer()!=base.sourceBuffer()||attribute.offset()!=base.offset()+index*16L||attribute.stride()!=80||attribute.components()!=4||attribute.divisor()!=1)throw new IOException("Actual C347ED five-row prepared vertex route differs");}
            float[] consumed=buffer(base.sourceBuffer(),Math.toIntExact(base.offset()),Math.min(3,draw.geometry().instances())*20);
            addFloats(row,"actual_consumed_prepared_vertex_rows5",consumed);row.add("actual_bound_quad_projection",corners(consumed,before.vertex()));
        }
        write(row);if(changed)CONTRIBUTED.add(before.key());
    }
    private static JsonArray corners(float[] prepared,Map<String,float[]> buffers){
        var results=new JsonArray();var cb1=Objects.requireNonNull(buffers.get("C_cb1"));var view=Objects.requireNonNull(buffers.get("C_cb12"));var mat=Objects.requireNonNull(buffers.get("C_cb0"));
        for(int at=0;at<prepared.length;at+=20){
            double[] center=transform(cb1,prepared[at+4],prepared[at+5],prepared[at+6],1),direction=transform(cb1,prepared[at],prepared[at+1],prepared[at+2],0);
            double dnorm=length(direction);for(int i=0;i<3;i++)direction[i]/=dnorm;
            double[] camera={view[28]-center[0],view[29]-center[1],view[30]-center[2]},cross={camera[1]*direction[2]-camera[2]*direction[1],camera[2]*direction[0]-camera[0]*direction[2],camera[0]*direction[1]-camera[1]*direction[0]};
            double cnorm=length(cross);for(int i=0;i<3;i++)cross[i]/=cnorm;
            double phase=prepared[at+11]*(double)Float.intBitsToFloat(0x3e8f5c29);phase-=Math.floor(phase);double fade=clamp((mat[103*4]-phase+1)*(double)Float.intBitsToFloat(0x40555554)),distance=length(camera);
            fade*=clamp(distance*mat[107*4]+mat[107*4+1]-phase*mat[97*4]*mat[107*4]);fade*=mat[9*4+1]*mat[109*4];if(prepared[at+3]>Float.intBitsToFloat(0x3f7fbe77))fade=0;
            boolean culled=fade<Float.intBitsToFloat(0x358637bd)||mat[10*4]<Float.intBitsToFloat(0x358637bd);var row=new JsonObject();row.addProperty("record",at/20);row.addProperty("actual_VS_early_cull",culled);number(row,"actual_VS_opacity",fade);number(row,"direction_norm",dnorm);number(row,"camera_cross_direction_norm",cnorm);row.add("actual_source_center",doubles(center));
            var corners=new JsonArray();double angle=prepared[at+7],s=Math.sin(angle),c=Math.cos(angle),width=prepared[at+15];
            for(int[] sign:new int[][]{{-1,1},{-1,-1},{1,1},{1,-1}}){
                double x=sign[1]*prepared[at+9],y=sign[0]*prepared[at+8],rx=x*c+y*s,ry=y*c-x*s;double[] point=new double[3];
                for(int i=0;i<3;i++)point[i]=center[i]+direction[i]*width*ry+cross[i]*width*rx;
                double[] clip=transform(view,point[0],point[1],point[2],1);if(culled)clip=new double[]{10000,10000,-10000,1};clip[2]=2*clip[2]-clip[3];corners.add(doubles(clip));
            }
            row.add("actual_adapted_GL_clip_corners",corners);row.addProperty("projection_boundary","CPU replay of original VS equations using actual bound cb1/cb12/material rows and GPU-prepared input; not GPU transform feedback. Native texture-origin clip adapter is applied.");results.add(row);
        }
        return results;
    }
    private static double[] transform(float[] m,double x,double y,double z,double w){return new double[]{m[0]*x+m[4]*y+m[8]*z+m[12]*w,m[1]*x+m[5]*y+m[9]*z+m[13]*w,m[2]*x+m[6]*y+m[10]*z+m[14]*w,m[3]*x+m[7]*y+m[11]*z+m[15]*w};}
    private static double length(double[] values){return Math.sqrt(values[0]*values[0]+values[1]*values[1]+values[2]*values[2]);}
    private static double clamp(double n){return Double.isNaN(n)?0:Math.max(0,Math.min(1,n));}
    private static JsonArray doubles(double[] values){var result=new JsonArray();for(double v:values)if(Double.isFinite(v))result.add(v);else result.add(JsonNull.INSTANCE);return result;}
    private static void number(JsonObject row,String key,double value){if(Double.isFinite(value))row.addProperty(key,value);else row.add(key,JsonNull.INSTANCE);}
    private static void addFloats(JsonObject row,String key,float[] values){var array=new JsonArray();var bits=new JsonArray();int nonfinite=0;for(float v:values){if(Float.isFinite(v))array.add(v);else{array.add(JsonNull.INSTANCE);nonfinite++;}bits.add(String.format("%08X",Float.floatToRawIntBits(v)));}row.add(key,array);row.add(key+"_raw_bits",bits);row.addProperty(key+"_nonfinite_lanes",nonfinite);}
    private static Map<String,float[]> copy(Map<String,float[]> values){var result=new HashMap<String,float[]>();values.forEach((k,v)->result.put(k,v.clone()));return Map.copyOf(result);}
    private static float[] buffer(int handle,int offset,int count){
        int old=GL11.glGetInteger(GL42.GL_COPY_READ_BUFFER_BINDING);var bytes=ByteBuffer.allocateDirect(count*4).order(ByteOrder.LITTLE_ENDIAN);
        GL42.glMemoryBarrier(GL42.GL_BUFFER_UPDATE_BARRIER_BIT|GL43.GL_SHADER_STORAGE_BARRIER_BIT);
        try{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,handle);GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,offset,bytes);}finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,old);}
        float[] out=new float[count];bytes.asFloatBuffer().get(out);return out;
    }
    private static float[] image(NativeSolarMaterialGl.Framebuffer target,int attachment){
        int old=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),read=GL11.glGetInteger(GL11.GL_READ_BUFFER),pack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int align=GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT),row=GL11.glGetInteger(GL11.GL_PACK_ROW_LENGTH),x=GL11.glGetInteger(GL11.GL_PACK_SKIP_PIXELS),y=GL11.glGetInteger(GL11.GL_PACK_SKIP_ROWS);
        var bytes=ByteBuffer.allocateDirect(target.originalWidth()*target.originalHeight()*16).order(ByteOrder.LITTLE_ENDIAN);
        try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,1);GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,0);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,target.framebuffer());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0+attachment);GL11.glReadPixels(0,0,target.originalWidth(),target.originalHeight(),GL11.GL_RGBA,GL11.GL_FLOAT,bytes);
        }finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,old);GL11.glReadBuffer(read);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pack);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,align);GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,row);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,x);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,y);}
        float[] result=new float[bytes.capacity()/4];bytes.asFloatBuffer().get(result);return result;
    }
    private static Path output()throws IOException{var p=Minecraft.getInstance().gameDirectory.toPath().resolve("hammer-of-sol-layer-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));Files.createDirectories(p);return p;}
    private static void png(String name,float[] rgba,int width,int height,boolean delta)throws IOException{
        try(var image=new NativeImage(width,height,false)){
            for(int i=0;i<width*height;i++){int colour=0xff000000;for(int lane=0;lane<3;lane++){float v=rgba[i*4+lane];double mapped=Float.isFinite(v)&&v>0?v/(1.+v):0;int b=(int)Math.round(255*Math.pow(mapped,1/2.2));colour|=Math.clamp(b,0,255)<<(lane*8);}image.setPixelRGBA(i%width,height-1-i/width,colour);}image.writeToFile(output().resolve(name));
        }
    }
    private static void write(JsonObject row)throws IOException{row.addProperty("development_diagnostic",true);row.addProperty("forced_readback_workload",true);row.addProperty("visual_acceptance_passed",false);Files.writeString(output().resolve("actual_source_layers.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
    private NativeHammerOfSolLayerDiagnostic(){}
}
