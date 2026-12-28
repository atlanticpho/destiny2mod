package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Opt-in reads of one real C32085 GPU/prepare/raster submission. Never changes
 * particle data, source age, width, draw ordering, material or display gain. */
final class NativeSolarSparkDiagnostic {
    private static final Map<NativeSolarGrenadeOwner.Identity,Set<Integer>> BINS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<String,Object>> CURRENT=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<String,Object>> ALLOCATED=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<String,Object>> INTEGRATION=new LinkedHashMap<>();
    private static final Gson JSON=new GsonBuilder().serializeNulls().create();
    private record ForcedStall(NativeSolarGrenadeOwner.Identity cast,long frame,double actualAge) {}
    private static ForcedStall pendingForcedStall;
    private static boolean forcedStallConsumed;
    private static boolean forcedStallEnabled(){return enabled()&&Boolean.getBoolean("destiny2mod.solarSparkForcedStall");}
    static boolean enabled(){return Boolean.getBoolean("destiny2mod.solarSparkProbe")
        &&(Boolean.getBoolean("destiny2mod.incendiaryGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.fusionGrenadeFullHarness"));}

    static void allocated(NativeSolarGrenadeOwner.Identity id,String particle,NativeSolarParticleCpu.State state,
                          NativeSolarSourceInputs.Bounds bounds,NativeSolarSourceInputs.View view,double simulation){
        if(!enabled()||!particle.equals("80C32085"))return;
        var row=new LinkedHashMap<String,Object>();row.put("cast",id.toString());row.put("particle",particle);
        row.put("client_tick",Minecraft.getInstance().level.getGameTime());row.put("frame",NativeSolarFrameReceipt.pendingSerial());
        row.put("source_simulation_seconds",simulation);row.put("creation_eye_source",new float[]{view.x(),view.y(),view.z()});
        row.put("creation_bounds_source",new float[]{bounds.x(),bounds.y(),bounds.z(),bounds.radius()});
        row.put("creation_descriptor51",state.originalUncheckedDescriptor(51,1));row.put("creation_descriptor16",state.originalUncheckedDescriptor(16,1));
        ALLOCATED.put(id,row);while(ALLOCATED.size()>64)ALLOCATED.remove(ALLOCATED.keySet().iterator().next());write("allocated",row);
    }

    /** Capture the exact prior stream before this frame's birth/update.
     * The map remains bounded and is replaced each frame; record indices refer
     * to the current output layout, with only real existing inputs included. */
    static void beforeIntegration(NativeSolarMcParticleCollector.Source cast,NativeSolarMcParticleRecords.Updated actual,
                                  int previousBuffer,NativeSolarSparkIntegration.FramePlan frame) {
        if(!enabled()||!actual.collected().source().tag().equals("80C32085"))return;
        var plan=frame.integration();var row=new LinkedHashMap<String,Object>();row.put("strategy","MC_CERTIFIED_C30525_MAX_1_OVER_60_STEP");
        row.put("time_owner",frame.timeOwner());row.put("source_allocation_seconds",frame.allocationSourceSeconds());
        row.put("source_current_seconds",frame.currentSourceSeconds());row.put("actual_render_elapsed_seconds",frame.renderElapsedSeconds());
        row.put("new_births",frame.newBirths());row.put("existing_records",frame.existingRecords());
        row.put("MC_stopped_short_work_burst_only_handoff",frame.stoppedBurstOnlyHandoff());
        row.put("frame",NativeSolarFrameReceipt.pendingSerial());row.put("actual_elapsed_seconds",plan.elapsedSeconds());
        row.put("substeps",plan.steps());row.put("step_seconds",plan.stepSeconds());row.put("integrated_seconds",plan.integratedSeconds());
        row.put("elapsed_float_roundoff_seconds",plan.integratedSeconds()-plan.elapsedSeconds());
        row.put("scene_policy","All substeps use this actual MC frame's camera/depth/normals; positions resample the authored static noise each step. No native clock cap is claimed.");
        List<Integer> indices=new ArrayList<>();List<Float> values=new ArrayList<>();int base=0;
        for(var group:actual.groups()) {
            int old=group.records.size()-group.newBirths,start=0;
            while(start<old) {
                int offset=group.records.get(start).previousGpuByteOffset;
                if(offset<0)throw new IllegalStateException("Diagnostic prior source stream is unavailable");
                int end=start+1;while(end<old&&group.records.get(end).previousGpuByteOffset==offset+(end-start)*64)end++;
                float[] source=buffer(previousBuffer,offset,(end-start)*16);
                for(int i=start;i<end;i++)indices.add(base+i);for(float value:source)values.add(value);start=end;
            }
            base+=group.records.size();
        }
        row.put("existing_input_output_record_indices",indices);row.put("gpu_input_records_all",values);
        INTEGRATION.put(cast.identity(),row);while(INTEGRATION.size()>64)INTEGRATION.remove(INTEGRATION.keySet().iterator().next());
    }

    static void prepared(NativeSolarMcParticleCollector.Source cast,NativeSolarMcParticleRecords.Updated actual,
                         NativeSolarMcFrameBindings.Frame frame,int updatedBuffer,int gpuOffset,
                         int preparedBuffer,int preparedOffset,int count,float dt){
        if(!enabled()||!actual.collected().source().tag().equals("80C32085")||count==0)return;
        byte[] cpu=actual.collected().cpuSource().originalSource();
        if(Byte.toUnsignedInt(cpu[0x14C])!=4||Byte.toUnsignedInt(cpu[0x14D])!=6)
            throw new IllegalStateException("C32085 diagnostic requires its actual GPU4/prepared6 row ABI");
        double simulation;long event;
        if(cast instanceof NativeIncendiaryGrenadePresentation.Cast c&&c.burst!=null){simulation=c.simulationTime;event=c.burst.serverTick();}
        else if(cast instanceof NativeFusionGrenadePresentation.Cast c&&c.burst!=null){simulation=c.simulationTime;event=c.burst.serverTick();}
        else return;
        var mc=Minecraft.getInstance();double actualAge=(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false)-event)/20.0;
        int bin=Math.clamp((int)Math.floor(actualAge*10),0,12);
        var bins=BINS.computeIfAbsent(cast.identity(),k->new TreeSet<>());if(!bins.add(bin))return;
        while(BINS.size()>64)BINS.remove(BINS.keySet().iterator().next());
        float[] gpu=buffer(updatedBuffer,gpuOffset,count*16),prepared=buffer(preparedBuffer,preparedOffset,count*24);
        var state=actual.collected().effect().CPU.sourceState();var bounds=actual.collected().bounds();
        var row=new LinkedHashMap<String,Object>();row.put("cast",cast.identity().toString());row.put("frame",NativeSolarFrameReceipt.pendingSerial());
        if(ALLOCATED.containsKey(cast.identity()))row.put("actual_allocation",ALLOCATED.get(cast.identity()));
        row.put("event_tick",event);row.put("client_tick",mc.level.getGameTime());row.put("actual_age_seconds",actualAge);
        row.put("source_simulation_seconds",simulation);row.put("source_event_age_seconds",simulation-event/20.0);row.put("render_delta_seconds",dt);
        row.put("gpu_records",count);row.put("new_births",actual.groups().stream().mapToInt(g->g.newBirths).sum());
        var integration=INTEGRATION.get(cast.identity());
        if(integration!=null&&((Number)integration.get("frame")).longValue()==NativeSolarFrameReceipt.pendingSerial())row.put("MC_gpu_integration",integration);
        row.put("gpu_output_records_all",gpu);row.put("prepared_output_records_all",prepared);
        row.put("eye_source",frame.camera().cameraSource());row.put("bounds_source",new float[]{bounds.x(),bounds.y(),bounds.z(),bounds.radius()});
        row.put("descriptor51_source_surface_distance",state.originalUncheckedDescriptor(51,1));
        row.put("descriptor16_actual_pending_burst_source",state.originalUncheckedDescriptor(16,1));
        row.put("generic26_row2",Arrays.copyOfRange(state.originalBankPrefix(5,3),8,12));
        row.put("gpu_first_records",Arrays.copyOf(gpu,Math.min(gpu.length,8*16)));
        row.put("prepared_first_records",Arrays.copyOf(prepared,Math.min(prepared.length,8*24)));
        row.put("gpu_age_w_min_mean_max",stats(gpu,16,3));row.put("gpu_lifetime_row2z_min_mean_max",stats(gpu,16,10));
        row.put("prepared_width_row3z_min_mean_max",stats(prepared,24,14));
        row.put("prepared_length_factor_row3y_min_mean_max",stats(prepared,24,13));
        row.put("prepared_intensity_row3w_min_mean_max",stats(prepared,24,15));
        row.put("cpu_fallback_lifetime128",actual.collected().cpuSource().sourceView().getFloat(0x128));
        row.put("gpu_all_finite",finite(gpu));row.put("prepared_all_finite",finite(prepared));
        row.put("gpu_nonfinite",nonfiniteRecords(gpu,16));row.put("prepared_nonfinite",nonfiniteRecords(prepared,24));
        row.put("boundary","Real GPU buffer reads before actual raster. Native width1; count/finite/submission alone are not visible-image evidence.");
        CURRENT.put(cast.identity(),row);while(CURRENT.size()>64)CURRENT.remove(CURRENT.keySet().iterator().next());write("prepared",row);
    }

    static Map<String,Object> current(Object cast){if(!enabled())return null;var row=CURRENT.get(cast);
        return row!=null&&((Number)row.get("frame")).longValue()==NativeSolarFrameReceipt.pendingSerial()?row:null;}
    static boolean layerRequested(List<? extends NativeSolarMcParticleCollector.Source> first,List<? extends NativeSolarMcParticleCollector.Source> second){
        if(!enabled())return false;
        for(var list:List.of(first,second))for(var cast:list){long event;
            if(cast instanceof NativeIncendiaryGrenadePresentation.Cast c&&c.burst!=null)event=c.burst.serverTick();
            else if(cast instanceof NativeFusionGrenadePresentation.Cast c&&c.burst!=null)event=c.burst.serverTick();else continue;
            var mc=Minecraft.getInstance();double age=(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false)-event)/20.0;
            if(age<0||age>1.25)continue;int bin=Math.clamp((int)Math.floor(age*10),0,12);
            if(!BINS.getOrDefault(cast.identity(),Set.of()).contains(bin)
                &&cast.particles().collect(0).stream().anyMatch(p->p.source().tag().equals("80C32085")))return true;
        }return false;
    }
    static FloatBuffer before(NativeSolarMcParticleRenderer.Draw draw){
        if(!draw.material().equals("80C30521")||current(draw.vertex().resources().get("mc:particle_cast"))==null)return null;
        return image(draw.targets());
    }
    static void after(NativeSolarMcParticleRenderer.Draw draw,FloatBuffer before,int samples,
                      NativeSolarOwnedMaterialBindings.BoundStage vertex,NativeSolarOwnedMaterialBindings.BoundStage pixel,String selected){
        if(before==null)return;FloatBuffer after=null;
        try{after=image(draw.targets());double max=0,sum=0;int changed=0,hdr=0;int minX=Integer.MAX_VALUE,minY=Integer.MAX_VALUE,maxX=-1,maxY=-1;
            int width=draw.targets().originalWidth(),height=draw.targets().originalHeight();
            // A bad input pixel must not poison every aggregate, nor be
            // silently reported as zero contribution. Preserve both actual
            // images' raw bits and mark finite-subset statistics explicitly.
            int validRgb=0,invalidRgb=0,priorInvalidPixels=0,afterInvalidPixels=0,newInvalidPixels=0;
            int[] beforeLanes=new int[4],afterLanes=new int[4],newLanes=new int[4];
            List<Map<String,Object>> invalidSamples=new ArrayList<>(),newInvalidSamples=new ArrayList<>();
            for(int i=0;i<width*height;i++) {
                boolean priorBad=false,afterBad=false,newBad=false,rgbFinite=true;
                for(int lane=0;lane<4;lane++) {
                    float prior=before.get(i*4+lane),current=after.get(i*4+lane);
                    boolean badPrior=!Float.isFinite(prior),badCurrent=!Float.isFinite(current);
                    if(badPrior){beforeLanes[lane]++;priorBad=true;}
                    if(badCurrent){afterLanes[lane]++;afterBad=true;}
                    if(!badPrior&&badCurrent){newLanes[lane]++;newBad=true;}
                    if(lane<3&&(badPrior||badCurrent))rgbFinite=false;
                    if((badPrior||badCurrent)&&(invalidSamples.size()<128||!badPrior&&badCurrent&&newInvalidSamples.size()<128)) {
                        var sample=new LinkedHashMap<String,Object>();sample.put("x",i%width);sample.put("y",i/width);
                        sample.put("lane",lane);sample.put("channel","RGBA".substring(lane,lane+1));
                        sample.put("before",prior);sample.put("after",current);
                        sample.put("before_raw_bits",bits(prior));sample.put("after_raw_bits",bits(current));
                        sample.put("introduced_by_this_draw",!badPrior&&badCurrent);
                        if(invalidSamples.size()<128)invalidSamples.add(sample);
                        if(!badPrior&&badCurrent&&newInvalidSamples.size()<128)newInvalidSamples.add(sample);
                    }
                }
                if(priorBad)priorInvalidPixels++;if(afterBad)afterInvalidPixels++;if(newBad)newInvalidPixels++;
                if(!rgbFinite){invalidRgb++;continue;}validRgb++;
                double r=Math.max(0,(double)after.get(i*4)-before.get(i*4));
                double g=Math.max(0,(double)after.get(i*4+1)-before.get(i*4+1));
                double b=Math.max(0,(double)after.get(i*4+2)-before.get(i*4+2));
                double luminance=.2126*r+.7152*g+.0722*b;sum+=luminance;max=Math.max(max,luminance);
                if(luminance>1e-5){changed++;int x=i%width,y=i/width;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}if(luminance>1)hdr++;
            }
            var row=new LinkedHashMap<>(Objects.requireNonNull(current(draw.vertex().resources().get("mc:particle_cast"))));
            row.put("actual_target_size",new int[]{width,height});row.put("actual_gl_samples_passed",samples);
            row.put("HDR_delta_statistics_scope","Only pixels whose before/after RGB are finite; excluded pixels are separately counted, never replaced with zero.");
            row.put("HDR_delta_valid_RGB_pixels",validRgb);row.put("HDR_delta_nonfinite_RGB_pixels_excluded",invalidRgb);
            row.put("HDR_before_nonfinite_pixels",priorInvalidPixels);row.put("HDR_after_nonfinite_pixels",afterInvalidPixels);
            row.put("HDR_new_nonfinite_pixels_this_draw",newInvalidPixels);
            row.put("HDR_before_nonfinite_RGBA_lanes",beforeLanes);row.put("HDR_after_nonfinite_RGBA_lanes",afterLanes);
            row.put("HDR_new_nonfinite_RGBA_lanes_this_draw",newLanes);
            row.put("HDR_nonfinite_samples",invalidSamples);row.put("HDR_new_nonfinite_samples_this_draw",newInvalidSamples);row.put("HDR_nonfinite_sample_limit",128);
            row.put("positive_HDR_delta_pixels",changed);row.put("positive_HDR_delta_luminance_sum",sum);row.put("positive_HDR_delta_luminance_max",max);
            row.put("spark_delta_pixels_above_unit",hdr);row.put("positive_HDR_delta_pixel_bounds",new int[]{minX,minY,maxX,maxY});
            row.put("resolved_render_states",selected);row.put("VS_cb1",vertex.originalConstantBuffers().get("C_cb1"));
            row.put("VS_cb12_actual_source_clip_and_eye",vertex.originalConstantBuffers().get("C_cb12"));
            row.put("VS_cb0_row2",slice(vertex,"C_cb0",2));row.put("VS_cb0_row102",slice(vertex,"C_cb0",102));
            row.put("PS_cb0_row105",slice(pixel,"C_cb0",105));row.put("PS_frame13_row1",slice(pixel,"C_cb13",1));
            row.put("PS_advanced8_row7",slice(pixel,"C_cb8",7));row.put("MC_width",draw.vertex().resources().get("mc:solar_spark_width"));
            row.put("boundary","Difference across only this real C30521 draw in the actual HDR target; excludes later flare/glare/display transfer. It is image contribution, not visual acceptance.");write("raster",row);
            if(forcedStallEnabled()&&!forcedStallConsumed&&pendingForcedStall==null)
                pendingForcedStall=new ForcedStall((NativeSolarGrenadeOwner.Identity)draw.vertex().resources().get("mc:particle_cast"),
                        ((Number)row.get("frame")).longValue(),((Number)row.get("actual_age_seconds")).doubleValue());
        }finally{MemoryUtil.memFree(before);if(after!=null)MemoryUtil.memFree(after);}
    }
    /** A separately opted-in development stall occurs only after a real spark
     * raster and the complete final frame. It changes no source clock/data;
     * the next real render interval includes the measured wall time. */
    @net.neoforged.fml.common.EventBusSubscriber(modid=Destiny2Mod.MODID,value=net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ForcedStallEvents {
        @net.neoforged.bus.api.SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
        public static void afterFrame(net.neoforged.neoforge.client.event.RenderFrameEvent.Post ignored) {
            if(!forcedStallEnabled()||forcedStallConsumed||pendingForcedStall==null)return;
            var completed=NativeSolarFrameReceipt.latest();var pending=pendingForcedStall;
            if(completed==null||completed.serial()<pending.frame())return;
            // Receipt.cast lists only the legacy primary Solar family. The
            // exact Inc/Fusion cast is established by the real raster above;
            // serial completion covers every family's final composition.
            forcedStallConsumed=true;pendingForcedStall=null;
            var row=new LinkedHashMap<String,Object>();row.put("cast",pending.cast().toString());
            row.put("frame",pending.frame());row.put("completed_frame",completed.serial());
            row.put("actual_age_seconds_before_stall",pending.actualAge());row.put("requested_stall_milliseconds",1400);
            row.put("forced_diagnostic_stall",true);row.put("native_clock_limit_recovered",false);
            row.put("boundary","Opt-in forced wall-clock stall after completed real paid frame; no particle/Work/source clock values are assigned or restarted.");
            write("forced_diagnostic_stall_begin",row);long began=System.nanoTime();boolean interrupted=false;
            try{Thread.sleep(1400L);}catch(InterruptedException stop){interrupted=true;Thread.currentThread().interrupt();}
            row.put("measured_wall_elapsed_seconds",(System.nanoTime()-began)/1_000_000_000.0);row.put("interrupted",interrupted);
            write("forced_diagnostic_stall_end",row);
        }
        private ForcedStallEvents(){}
    }
    private static float[] slice(NativeSolarOwnedMaterialBindings.BoundStage s,String key,int row){var b=s.originalConstantBuffers().get(key);return b==null||b.length<(row+1)*4?null:Arrays.copyOfRange(b,row*4,row*4+4);}
    private static FloatBuffer image(NativeSolarMaterialGl.Framebuffer target){
        int old=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER);
        var result=MemoryUtil.memAllocFloat(target.originalWidth()*target.originalHeight()*4);
        try{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,target.framebuffer());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
            GL11.glReadPixels(0,0,target.originalWidth(),target.originalHeight(),GL11.GL_RGBA,GL11.GL_FLOAT,result);return result;
        }catch(RuntimeException e){MemoryUtil.memFree(result);throw e;}finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,old);GL11.glReadBuffer(oldBuffer);}
    }
    private static float[] buffer(int handle,int offset,int floats){
        var bytes=ByteBuffer.allocateDirect(floats*4).order(ByteOrder.LITTLE_ENDIAN);int old=GL11.glGetInteger(GL42.GL_COPY_READ_BUFFER_BINDING);
        GL42.glMemoryBarrier(GL42.GL_BUFFER_UPDATE_BARRIER_BIT);
        try{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,handle);GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,offset,bytes);}
        finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,old);}var result=new float[floats];bytes.asFloatBuffer().get(result);return result;
    }
    private static boolean finite(float[] values){for(float f:values)if(!Float.isFinite(f))return false;return true;}
    private static String bits(float value){return String.format("0x%08X",Float.floatToRawIntBits(value));}
    private static Map<String,Object> nonfiniteRecords(float[] values,int stride) {
        var result=new LinkedHashMap<String,Object>();int count=0,records=0;int[] lanes=new int[stride];
        List<Map<String,Object>> samples=new ArrayList<>();
        for(int record=0;record<values.length/stride;record++) {
            boolean bad=false;float age=values[record*stride+3];
            for(int scalar=0;scalar<stride;scalar++) {
                float value=values[record*stride+scalar];if(Float.isFinite(value))continue;
                count++;lanes[scalar]++;bad=true;
                if(samples.size()<256) {
                    var sample=new LinkedHashMap<String,Object>();sample.put("record",record);sample.put("row",scalar/4);
                    sample.put("lane",scalar%4);sample.put("flat_lane",scalar);sample.put("value",value);
                    sample.put("raw_bits",bits(value));sample.put("normalized_age",age);sample.put("normalized_age_raw_bits",bits(age));
                    sample.put("past_C30521_age_rejection",Float.isFinite(age)?age>Float.intBitsToFloat(0x3F7FBE77):null);
                    // The raster reads prepared rows0..3. Rows4/5 remain real
                    // prepare output but are not C30521 VS attributes.
                    if(stride==24)sample.put("C30521_raster_attribute",scalar<16);samples.add(sample);
                }
            }
            if(bad)records++;
        }
        result.put("nonfinite_scalar_count",count);result.put("affected_records",records);
        result.put("nonfinite_counts_by_flat_lane",lanes);result.put("samples",samples);
        result.put("sample_limit",256);result.put("samples_truncated",count>samples.size());return result;
    }
    /** JSON has no NaN/Infinity values. Keep an explicit null at the original
     * lane and preserve its type/raw IEEE bits/path separately. This is a
     * diagnostic representation only; the source/GPU values are never changed. */
    private static Object jsonFinite(Object value,String path,List<Map<String,Object>> invalid) {
        if(value instanceof Float number&&!Float.isFinite(number)) {
            var note=new LinkedHashMap<String,Object>();note.put("path",path);note.put("type","float32");
            note.put("classification",Float.toString(number));note.put("raw_bits",bits(number));invalid.add(note);return null;
        }
        if(value instanceof Double number&&!Double.isFinite(number)) {
            var note=new LinkedHashMap<String,Object>();note.put("path",path);note.put("type","float64");
            note.put("classification",Double.toString(number));note.put("raw_bits",String.format("0x%016X",Double.doubleToRawLongBits(number)));invalid.add(note);return null;
        }
        if(value instanceof Map<?,?> map) {
            var result=new LinkedHashMap<String,Object>();for(var entry:map.entrySet()) {
                String key=String.valueOf(entry.getKey());result.put(key,jsonFinite(entry.getValue(),path+"."+key,invalid));
            }return result;
        }
        if(value instanceof Iterable<?> iterable) {
            var result=new ArrayList<Object>();int i=0;for(var item:iterable)result.add(jsonFinite(item,path+"["+(i++)+"]",invalid));return result;
        }
        if(value!=null&&value.getClass().isArray()) {
            var result=new ArrayList<Object>();for(int i=0;i<Array.getLength(value);i++)result.add(jsonFinite(Array.get(value,i),path+"["+i+"]",invalid));return result;
        }
        return value;
    }
    private static double[] stats(float[] values,int stride,int lane){double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY,sum=0;int count=0;
        for(int i=lane;i<values.length;i+=stride){if(!Float.isFinite(values[i]))continue;min=Math.min(min,values[i]);max=Math.max(max,values[i]);sum+=values[i];count++;}
        return count==0?new double[]{Double.NaN,Double.NaN,Double.NaN}:new double[]{min,sum/count,max};}
    private static void write(String stage,Map<String,Object> values){
        var row=new LinkedHashMap<>(values);row.put("stage",stage);
        var folder=Minecraft.getInstance().gameDirectory.toPath().resolve("solar-grenade-development-diagnostic")
            .resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve("spark_actual_readback");
        List<Map<String,Object>> nonfinite=new ArrayList<>();
        @SuppressWarnings("unchecked") var serializable=(Map<String,Object>)jsonFinite(row,"$",nonfinite);
        serializable.put("json_nonfinite_scalar_count",nonfinite.size());serializable.put("json_nonfinite_scalars",nonfinite);
        serializable.put("json_nonfinite_policy","Explicit null in original lane; IEEE raw bits and path retained. No source/GPU value is changed.");
        try{Files.createDirectories(folder);Files.writeString(folder.resolve("samples.jsonl"),JSON.toJson(serializable)+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(java.io.IOException e){throw new java.io.UncheckedIOException("Cannot preserve actual spark diagnostic",e);}
        Destiny2Mod.LOGGER.info("[SparkActualReadback] stage={} cast={} frame={} age={} count={} deltaPixels={} peak={}",stage,row.get("cast"),row.get("frame"),row.get("actual_age_seconds"),row.get("gpu_records"),row.get("positive_HDR_delta_pixels"),row.get("positive_HDR_delta_luminance_max"));
    }
    private NativeSolarSparkDiagnostic(){}
}
