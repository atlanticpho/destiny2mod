package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.*;

/** Bounded reads of the unchanged actual Maul source streams and draws.
 * No replay, replacement shader body, pose, width, age, or time-step change.
 * Private GPU copies are read only after a later-frame, timeout-zero fence. */
public final class NativeBurningMaulStreakDiagnostic {
    private static final Set<String> MATERIALS=Set.of("80C3B38E","80C3B38B","80C3483C","80C34785");
    private static final Set<String> CASES=Set.of("maul_native_sprint_aim","maul_streak_source_geometry","maul_heavy_materials_exit_only","maul_cast119_work4_material_only");
    private static final Map<String,Set<Integer>> BINS=new LinkedHashMap<>();
    private static final Map<String,JsonObject> CURRENT=new LinkedHashMap<>();
    private record DispatchTotals(long frame,JsonObject totals){}
    private static final Map<String,DispatchTotals> DISPATCH_TOTALS=new LinkedHashMap<>();
    private static final ArrayDeque<Pending> PENDING=new ArrayDeque<>();
    private static final Set<Long> CASTS=new LinkedHashSet<>();
    private static final List<JsonObject> SAMPLES=new ArrayList<>();private static long sampleSerial;
    public static List<JsonObject> diagnosticSamples(int owner,long cast){return diagnosticSamples(owner,cast,-1);}
    public static List<JsonObject> diagnosticSamples(int owner,long cast,long afterSequence){if(!linkEnabled())return List.of();return SAMPLES.stream().filter(r->{if(r.get("diagnostic_sequence").getAsLong()<=afterSequence)return false;var m=r.has("owner")?r:r.getAsJsonObject("actual_original_draw");return m!=null&&m.get("owner").getAsInt()==owner&&m.get("cast").getAsLong()==cast;}).map(JsonObject::deepCopy).toList();}
    private static NativeSkillHeldSourceCapture.Held held;
    private static JsonObject heldPart;private static String heldMaterial;
    private static JsonObject activeDraw;
    // Kept out of activeOriginalDraw: these CPU-only rows must not enter TF/GL inspection.
    private static JsonObject activeCpuDraw;
    private record Slice(String name,int buffer,int floats,int stride,int recordBase){}
    private record Pending(long frame,long fence,JsonObject metadata,List<Slice> slices){}
    private NativeBurningMaulStreakDiagnostic(){}
    static boolean linkEnabled(){return Boolean.getBoolean("destiny2mod.guardianFeedbackBatch")&&Boolean.getBoolean("destiny2mod.burningMaulStreakProbe");}
    static boolean enabled(){return linkEnabled()&&CASES.contains(System.getProperty("destiny2mod.guardianFeedbackActiveMotionCase",""));}
    static boolean linkMaterial(String material,String stage){return linkEnabled()&&stage.equals("Vertex")&&MATERIALS.contains(material);}
    static JsonObject activeOriginalDraw(){return enabled()?activeDraw:null;}
    private static boolean admit(long cast){if(!enabled())return false;if(!CASTS.contains(cast)&&CASTS.size()>=2)return false;CASTS.add(cast);return true;}
    private static String key(JsonObject row){return row.get("owner")+"/"+row.get("cast")+"/"+row.get("effect_handle");}
    private static boolean window(JsonObject row,String kind){
        double age=row.get("source_phase_age_seconds").getAsDouble();
        int bin=age<.95?0:age<1.2?1:age<1.6?2:age<2?3:4;
        String key=key(row)+"/"+kind;if(BINS.size()>=32&&!BINS.containsKey(key))return false;
        var bins=BINS.computeIfAbsent(key,k->new LinkedHashSet<>());
        return bins.size()<5&&bins.add(bin);
    }
    /** Five age bins plus one independent actual-long-frame sample. Capacity
     * and record bounds must be checked before this consumes either window. */
    private static boolean gpuWindow(JsonObject row,String kind){
        String key=key(row)+"/"+kind;if(BINS.size()>=32&&!BINS.containsKey(key))return false;
        var bins=BINS.computeIfAbsent(key,k->new LinkedHashSet<>());
        boolean actualLongFrame=row.get("actual_render_delta_seconds").getAsDouble()>=1./3;
        if(actualLongFrame&&!bins.contains(5)){bins.add(5);row.addProperty("reserved_actual_long_frame_window",true);return true;}
        double age=row.get("source_phase_age_seconds").getAsDouble();int bin=age<.95?0:age<1.2?1:age<1.6?2:age<2?3:4;
        row.addProperty("reserved_actual_long_frame_window",false);return bins.size()<6&&bins.add(bin);
    }
    private static JsonObject metadata(NativeSolarMcParticleCollector.Source source,NativeSolarMcParticleRecords.Updated actual){
        if(!enabled()||!(source instanceof NativeBurningMaulPresentation.Cast cast)||!admit(cast.id.cast()))return null;
        String particle=actual.collected().source().tag(),cpuTag=actual.collected().source().requireSlot(0),material=actual.collected().source().requireSlot(24);
        boolean heavyCpu=(particle.equals("80D918A4")&&cpuTag.equals("80D918A2")&&material.equals("80D918A3"))||(particle.equals("80D918A7")&&cpuTag.equals("80D918A5")&&material.equals("80D918A6"));
        if(!Set.of("80C3B35A","80C3478A").contains(particle)&&!heavyCpu)return null;
        var owner=cast.batch.diagnosticOwner(actual.collected().effect());if(owner==null)return null;
        var phase=owner.phase();if(heavyCpu&&phase.sourceAction!=185)return null;
        if(System.getProperty("destiny2mod.guardianFeedbackActiveMotionCase","").equals("maul_heavy_materials_exit_only")&&phase.sourceAction!=185)return null;
        if(System.getProperty("destiny2mod.guardianFeedbackActiveMotionCase","").equals("maul_cast119_work4_material_only")
            &&(phase.sequence!=0x80C3B374||phase.scope!=0||owner.work()!=4||!particle.equals("80C3478A")))return null;
        var row=base(cast.id.owner(),cast.id.cast());
        row.addProperty("sequence",String.format("%08X",phase.sequence));row.addProperty("scope",phase.scope);
        row.addProperty("work",owner.work());row.addProperty("particle_ordinal",owner.ordinal());row.addProperty("source_action",phase.sourceAction);row.addProperty("source_attack",phase.sourceAttack);
        row.addProperty("particle",actual.collected().source().tag());row.addProperty("CPU",actual.collected().source().requireSlot(0));
        row.addProperty("effect_handle",actual.collected().effect().identity.packed());
        row.addProperty("source_simulation_seconds",cast.simulationTime);row.addProperty("source_phase_age_seconds",cast.simulationTime-phase.born);
        row.addProperty("source_cast_age_seconds",cast.simulationTime-cast.phases.getFirst().born);
        row.addProperty("actual_render_delta_seconds",cast.clockFrame.deltaSeconds());
        row.addProperty("actual_active_head",(actual.collected().effect().flagsAC&1)!=0);
        row.addProperty("actual_effect_flags",Integer.toUnsignedString(actual.collected().effect().flagsAC,16));
        byte[] cpu=actual.collected().cpuSource().originalSource();
        row.addProperty("source_birth_transform",Byte.toUnsignedInt(cpu[0x40]));row.addProperty("source_render_transform",Byte.toUnsignedInt(cpu[0x41]));
        row.addProperty("source_CPU_rows",Byte.toUnsignedInt(cpu[0x14C]));row.addProperty("source_prepared_rows",Byte.toUnsignedInt(cpu[0x14D]));
        var groups=new JsonArray();int base=0;
        for(int i=0;i<actual.groups().size();i++){
            var g=actual.groups().get(i);var r=new JsonObject();r.addProperty("group",i);r.addProperty("record_base",base);r.addProperty("count",g.records.size());r.addProperty("new_births",g.newBirths);
            floats(r,"actual_current_position_scale",g.current.positionScale());
            floats(r,"actual_current_quaternion",g.current.rotation());
            if(g.previousMcPose!=null){floats(r,"actual_previous_position_scale",g.previousMcPose.positionScale());floats(r,"actual_previous_quaternion",g.previousMcPose.rotation());}else r.add("actual_previous_MC_pose",JsonNull.INSTANCE);
            int render=Byte.toUnsignedInt(cpu[0x41]);var p=g.lastTransforms.get(render);
            if(p==null)r.addProperty("actual_render_pose_cache_unavailable",true);else{floats(r,"actual_render_position_scale",p.positionScale());floats(r,"actual_render_quaternion",p.rotation());}groups.add(r);base+=g.records.size();
        }
        row.add("actual_groups",groups);return row;
    }
    private static JsonObject base(int owner,long cast){var r=new JsonObject();r.addProperty("owner",owner);r.addProperty("cast",cast);r.addProperty("frame",NativeSolarFrameReceipt.pendingSerial());r.addProperty("actual_pose_frame",GuardianPoseSockets.frame());
        var mc=Minecraft.getInstance();r.addProperty("client_tick",mc.level.getGameTime());r.addProperty("selected_motion_case",System.getProperty("destiny2mod.guardianFeedbackActiveMotionCase",""));r.addProperty("actual_camera",mc.gameRenderer.getMainCamera().getPosition().toString());return r;}
    static void originalGpuInputs(NativeSolarMcParticleCollector.Source source,NativeSolarMcParticleRecords.Updated actual,
            int previous,int birth,int updated,int gpuOffset,NativeSolarSparkIntegration.FramePlan plan,List<NativeSolarParticleGpuOrder.BoundCommand> commands){
        var row=metadata(source,actual);if(row==null||!actual.collected().source().tag().equals("80C3B35A")||PENDING.size()>=4)return;
        int count=actual.groups().stream().mapToInt(g->g.records.size()).sum();if(count==0||count>4096||!gpuWindow(row,"original_inputs"))return;integration(row,plan);computeRows(row,actual,commands);
        var totals=new JsonObject();totals.addProperty("birth_dispatches",0);totals.addProperty("birth_records",0);totals.addProperty("update_dispatches",0);totals.addProperty("update_record_submissions",0);totals.addProperty("records_weighted_integrated_seconds",0.0);DISPATCH_TOTALS.put(key(row),new DispatchTotals(GuardianPoseSockets.frame(),totals));while(DISPATCH_TOTALS.size()>64)DISPATCH_TOTALS.remove(DISPATCH_TOTALS.keySet().iterator().next());row.add("same_frame_actual_GPU_dispatch_totals",totals);observeExtraDispatches(source,actual,commands);
        var slices=new ArrayList<Slice>();int base=0;
        try{
            for(var g:actual.groups()){
                int old=g.records.size()-g.newBirths,start=0;
                while(start<old){int offset=g.records.get(start).previousGpuByteOffset,end=start+1;while(end<old&&g.records.get(end).previousGpuByteOffset==offset+(end-start)*64)end++;
                    slices.add(copy("previous_GPU4",previous,offset,(end-start)*16,16,base+start));start=end;}
                if(g.newBirths>0)slices.add(copy("actual_initial_birth_GPU4",birth,gpuOffset+(base+old)*64,g.newBirths*16,16,base+old));base+=g.records.size();
            }
            slices.add(copy("first_original_update_GPU4_before_extra_steps",updated,gpuOffset,count*16,16,0));
            long fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);if(fence==0)throw new IllegalStateException("Actual Maul initial input copy fence unavailable");
            row.addProperty("event","actual_Maul_initial_GPU_queue_before_extra_MC_steps");PENDING.addLast(new Pending(GuardianPoseSockets.frame(),fence,row,List.copyOf(slices)));
        }catch(RuntimeException e){for(var slice:slices)GL15.glDeleteBuffers(slice.buffer());throw e;}
    }
    static void observeExtraDispatches(NativeSolarMcParticleCollector.Source source,NativeSolarMcParticleRecords.Updated actual,List<NativeSolarParticleGpuOrder.BoundCommand> commands){
        if(!enabled()||!(source instanceof NativeBurningMaulPresentation.Cast cast)||!actual.collected().source().tag().equals("80C3B35A"))return;
        String key=cast.id.owner()+"/"+cast.id.cast()+"/"+actual.collected().effect().identity.packed();var state=DISPATCH_TOTALS.get(key);if(state==null||state.frame()!=GuardianPoseSockets.frame())return;var totals=state.totals();
        for(var command:commands)if(command instanceof NativeSolarParticleGpuOrder.BoundDispatch dispatch&&dispatch.original().originalRecord().originalEmitterHandle74()==actual.collected().effect().identity.poolHandle()){
            int records=dispatch.original().originalRecord().originalCount8C();String material=dispatch.dispatch().source().material();
            if(material.equals("80C345E6")){totals.addProperty("birth_dispatches",totals.get("birth_dispatches").getAsInt()+1);totals.addProperty("birth_records",totals.get("birth_records").getAsInt()+records);}
            else if(material.equals("80C3483A")){var cb=dispatch.dispatch().bindings().originalConstantBuffers().get("C_cb0");float dt=cb[22*4];totals.addProperty("update_dispatches",totals.get("update_dispatches").getAsInt()+1);totals.addProperty("update_record_submissions",totals.get("update_record_submissions").getAsInt()+records);number(totals,"records_weighted_integrated_seconds",totals.get("records_weighted_integrated_seconds").getAsDouble()+(double)dt*records);number(totals,"minimum_actual_update_dispatch_dt_seconds",totals.has("minimum_actual_update_dispatch_dt_seconds")?Math.min(totals.get("minimum_actual_update_dispatch_dt_seconds").getAsDouble(),dt):dt);number(totals,"maximum_actual_update_dispatch_dt_seconds",totals.has("maximum_actual_update_dispatch_dt_seconds")?Math.max(totals.get("maximum_actual_update_dispatch_dt_seconds").getAsDouble(),dt):dt);}
        }
    }
    private static void integration(JsonObject row,NativeSolarSparkIntegration.FramePlan plan){
        if(plan==null){row.add("actual_MC_integration_plan",JsonNull.INSTANCE);return;}
        row.addProperty("actual_MC_integration_time_owner",plan.timeOwner());row.addProperty("actual_MC_integration_interval_start_seconds",plan.intervalStartSeconds());row.addProperty("actual_MC_integration_steps",plan.integration().steps());row.addProperty("actual_MC_integration_step_seconds",plan.integration().stepSeconds());row.addProperty("actual_MC_integration_integrated_seconds",plan.integration().integratedSeconds());row.addProperty("actual_MC_integration_total_elapsed_seconds",plan.integration().elapsedSeconds());row.addProperty("actual_new_births",plan.newBirths());row.addProperty("actual_existing_records",plan.existingRecords());
    }
    private static void computeRows(JsonObject row,NativeSolarMcParticleRecords.Updated actual,List<NativeSolarParticleGpuOrder.BoundCommand> commands){
        var dispatches=new JsonArray();
        for(var command:commands)if(command instanceof NativeSolarParticleGpuOrder.BoundDispatch dispatch
                &&dispatch.original().originalRecord().originalEmitterHandle74()==actual.collected().effect().identity.poolHandle()){
            var entry=new JsonObject();entry.addProperty("material",dispatch.dispatch().source().material());entry.addProperty("original_native_mode",dispatch.original().nativeMode());
            var cb=dispatch.dispatch().bindings().originalConstantBuffers().get("C_cb0");if(cb!=null){for(int index:new int[]{0,22,88,89,90,91,148,167})if(cb.length>=(index+1)*4)floats(entry,"actual_bound_CB0_row_"+index,Arrays.copyOfRange(cb,index*4,index*4+4));
                if(dispatch.dispatch().source().material().equals("80C3483A")&&cb.length>=92)row.addProperty("actual_first_update_dispatch_dt_seconds",cb[22*4]);}dispatches.add(entry);
        }
        row.add("same_effect_actual_bound_compute_dispatches",dispatches);
    }
    /** Copies only original written ranges. New records never read an old slot. */
    static void gpuPrepared(NativeSolarMcParticleCollector.Source source,NativeSolarMcParticleRecords.Updated actual,
            NativeSolarParticleTransformPack.Packed transforms,int updated,int gpuOffset,int prepared,int preparedOffset,NativeSolarSparkIntegration.FramePlan plan,
            List<NativeSolarParticleGpuOrder.BoundCommand> commands,List<NativeSolarOwnedParticleRuntime.Dispatch> prepares){
        var row=metadata(source,actual);if(row==null||!actual.collected().source().tag().equals("80C3B35A")||PENDING.size()>=4)return;
        int count=actual.groups().stream().mapToInt(g->g.records.size()).sum();if(count==0||count>4096||!gpuWindow(row,"records"))return;
        floats(row,"actual_transform_CB9",transforms.transformsCb9());floats(row,"actual_location_CB10",transforms.locationCb10());
        integration(row,plan);computeRows(row,actual,commands);
        var actualDispatches=DISPATCH_TOTALS.get(key(row));if(actualDispatches!=null&&actualDispatches.frame()==GuardianPoseSockets.frame())row.add("same_frame_actual_GPU_dispatch_totals",actualDispatches.totals());
        var dispatches=row.getAsJsonArray("same_effect_actual_bound_compute_dispatches");
        for(var prepare:prepares)if(prepare.source().material().equals("80C3483B")){
            var cb=prepare.bindings().originalConstantBuffers().get("C_cb0");
            if(cb!=null&&cb.length>=364&&cb[89*4]*16>=gpuOffset&&cb[89*4]*16<gpuOffset+count*64){var entry=new JsonObject();entry.addProperty("material","80C3483B");for(int index:new int[]{88,89,90})floats(entry,"actual_bound_CB0_row_"+index,Arrays.copyOfRange(cb,index*4,index*4+4));dispatches.add(entry);}
        }
        row.add("same_effect_actual_bound_compute_dispatches",dispatches);
        var slices=new ArrayList<Slice>();int base=0;
        try{
            slices.add(copy("updated_GPU4",updated,gpuOffset,count*16,16,0));slices.add(copy("prepared_GPU6",prepared,preparedOffset,count*24,24,0));
            long fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);if(fence==0)throw new IllegalStateException("Actual Maul diagnostic copy fence unavailable");
            row.addProperty("event","actual_Maul_C3B35A_GPU4_prepare6_private_copies");PENDING.addLast(new Pending(GuardianPoseSockets.frame(),fence,row,List.copyOf(slices)));
        }catch(RuntimeException e){for(var slice:slices)GL15.glDeleteBuffers(slice.buffer());throw e;}
        CURRENT.put(key(row),row);while(CURRENT.size()>64)CURRENT.remove(CURRENT.keySet().iterator().next());
    }
    static void annotate(Map<String,Object> resources,NativeSolarMcParticleCollector.Source source,NativeSolarMcParticleRecords.Updated actual,NativeSolarMcParticleGeometry.Packed packed,int groupIndex){
        var row=metadata(source,actual);if(row==null)return;
        int base=0;for(int i=0;i<groupIndex;i++)base+=actual.groups().get(i).records.size();
        row.addProperty("actual_draw_group",groupIndex);row.addProperty("actual_draw_record_base",base);row.addProperty("actual_draw_group_records",actual.groups().get(groupIndex).records.size());
        row.addProperty("actual_previous_CPU_record_array_captured",false);
        boolean cpu9=actual.collected().source().tag().equals("80C3478A");
        boolean heavyCpu=Set.of("80D918A4","80D918A7").contains(actual.collected().source().tag());
        if((cpu9||heavyCpu)&&window(row,"records")){
            int stride=row.get("source_CPU_rows").getAsInt()*4;
            var summary=packedSummary(packed.stream().order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer(),stride,base,actual.groups().get(groupIndex).records.size(),cpu9);
            summary.addProperty("actual_gpu_birth",actual.gpuBirth());
            summary.addProperty("boundary","Current selected group of the actual CPU packed stream; not a previous-frame array, final GPU vertex, driver-buffer read or pixel proof. Heavy lanes have no assigned semantic meaning.");
            if(!cpu9)row.add("actual_current_CPU_packed_summary",summary);
            if(cpu9){row.addProperty("event",summary.has("unavailable")?"actual_Maul_CPU_packed_observation_unavailable":"actual_Maul_C3478A_joined_CPU9_ribbon");row.add("actual_joined_CPU9_summary",summary.deepCopy());
                if(summary.has("maximum_actual_adjacent_center_distance_source"))row.add("maximum_actual_adjacent_center_distance_source",summary.get("maximum_actual_adjacent_center_distance_source"));write(row);}
        }
        resources.put("mc:maul_streak_probe",row);
    }
    static void particleBefore(NativeSolarMcParticleRenderer.Draw draw,NativeSolarOwnedMaterialBindings.BoundStage vertex){
        activeDraw=null;activeCpuDraw=null;if(!enabled())return;
        boolean cpuOnly=Set.of("80D918A3","80D918A6").contains(draw.material());
        if((!cpuOnly&&!Set.of("80C3483C","80C34785").contains(draw.material()))||!(draw.vertex().resources().get("mc:maul_streak_probe") instanceof JsonObject meta))return;
        if(cpuOnly&&!meta.has("actual_current_CPU_packed_summary"))return;
        if(!NativeHammerOfSolActualFeedback.captureRoom()||!window(meta,"draw_"+draw.material()))return;var row=meta.deepCopy();row.addProperty("event",cpuOnly?"actual_Maul_current_CPU_particle_draw":"actual_Maul_particle_draw");row.addProperty("material",draw.material());
        row.addProperty("mode",draw.geometry().mode());row.addProperty("first",draw.geometry().first());row.addProperty("count",draw.geometry().count());row.addProperty("instances",draw.geometry().instances());
        row.add("actual_attributes",new Gson().toJsonTree(draw.geometry().vertices()));
        if(cpuOnly){
            row.addProperty("CPU_only_observation_without_new_TF",true);row.addProperty("TF_link_may_change_driver_optimisation",false);
            row.addProperty("actual_original_draw_returned_normally",false);row.addProperty("actual_final_GPU_geometry_captured",false);row.addProperty("actual_pixels_captured",false);
            row.addProperty("actual_index_buffer",draw.geometry().indexBuffer());row.addProperty("actual_index_type",draw.geometry().indexType());row.addProperty("actual_index_offset",draw.geometry().indexOffset());row.addProperty("actual_base_vertex",draw.geometry().baseVertex());
            for(String name:List.of("C_cb1","C_cb12")){var values=vertex.originalConstantBuffers().get(name);if(values!=null){row.addProperty("actual_bound_VS_"+name+"_host_float_count",values.length);floats(row,"actual_bound_VS_"+name+"_host_prefix",Arrays.copyOf(values,Math.min(values.length,64)));}}
            row.addProperty("bound_constants_boundary","At most 64 host-bound floats per CB1/12; not a driver buffer census or transformed output.");activeCpuDraw=row;return;
        }
        for(var e:vertex.originalConstantBuffers().entrySet())floats(row,"actual_bound_VS_"+e.getKey(),e.getValue());
        var prepared=CURRENT.get(key(meta));if(prepared!=null&&prepared.get("frame").getAsLong()==meta.get("frame").getAsLong())for(String name:List.of("C_cb1","C_cb12")){var values=vertex.originalConstantBuffers().get(name);if(values!=null)floats(prepared,"actual_bound_VS_"+name,values);}
        activeDraw=row;
    }
    /** Normal return of the one production draw, not GPU completion or visual acceptance. */
    static void particleSubmitted(){if(activeCpuDraw!=null){activeCpuDraw.addProperty("actual_original_draw_returned_normally",true);
        long frame=NativeSolarFrameReceipt.pendingSerial(),pose=GuardianPoseSockets.frame();activeCpuDraw.addProperty("actual_draw_return_frame",frame);activeCpuDraw.addProperty("actual_draw_return_pose_frame",pose);
        activeCpuDraw.addProperty("draw_return_matches_collected_frame",frame==activeCpuDraw.get("frame").getAsLong()&&pose==activeCpuDraw.get("actual_pose_frame").getAsLong());}}
    static void heldBegin(NativeSkillHeldSourceCapture.Held capture){held=enabled()
        &&!System.getProperty("destiny2mod.guardianFeedbackActiveMotionCase","").equals("maul_cast119_work4_material_only")
        &&(!System.getProperty("destiny2mod.guardianFeedbackActiveMotionCase","").equals("maul_heavy_materials_exit_only")||capture.actionKind()==185)
        &&admit(capture.cast())?capture:null;}
    static void heldEnd(){held=null;heldPart=null;heldMaterial=null;activeDraw=null;activeCpuDraw=null;}
    static boolean heldWanted(JsonObject model,String material){return held!=null&&model.get("model").getAsString().equals("80C3B392")&&Set.of("80C3B38E","80C3B38B").contains(material);}
    static void selectHeld(JsonObject model,JsonObject part,String material){heldPart=heldWanted(model,material)?part.deepCopy():null;heldMaterial=heldPart==null?null:material;}
    static void heldBoundCurrent(String material,NativeSolarOwnedMaterialBindings.BoundStage bound){
        if(held==null||heldPart==null||!material.equals(heldMaterial))return;activeDraw=null;var part=heldPart;
        var row=base(held.ownerId(),held.cast());row.addProperty("effect_handle",0);
        var cast=NativeBurningMaulPresentation.diagnosticCasts().stream().filter(c->c.id.owner()==held.ownerId()&&c.id.cast()==held.cast()).findFirst().orElse(null);
        if(cast==null)return;row.addProperty("source_phase_age_seconds",cast.simulationTime-cast.phases.getFirst().born);
        var owner=Minecraft.getInstance().level.getEntity(held.ownerId());if(owner==null)return;var velocity=owner.getDeltaMovement();
        String locomotion=!owner.onGround()?"air":owner.isSprinting()?"sprint":velocity.horizontalDistanceSqr()>1e-4?"moving":"stationary";
        row.addProperty("actual_locomotion",locomotion);row.addProperty("actual_horizontal_speed_blocks_per_tick",velocity.horizontalDistance());
        if(!NativeHammerOfSolActualFeedback.captureRoom()||!window(row,"held_"+material+"_action_"+held.actionKind()+"_"+locomotion))return;row.addProperty("event","actual_Maul_held_draw");row.addProperty("model","80C3B392");row.addProperty("material",material);row.add("actual_part",part.deepCopy());row.addProperty("source_action",held.actionKind());row.addProperty("source_action_age_ticks",held.sourceTime());
        floats(row,"actual_held_affine",held.heldLocalBlocksToWorldRelative().get(new float[16]));for(var e:bound.originalConstantBuffers().entrySet())floats(row,"actual_bound_VS_"+e.getKey(),e.getValue());activeDraw=row;
    }
    static void afterDraw(){if(activeDraw!=null)write(activeDraw);if(activeCpuDraw!=null)write(activeCpuDraw);activeDraw=null;activeCpuDraw=null;heldPart=null;heldMaterial=null;}
    static void retired(JsonObject row){write(row);}
    static void feedback(JsonObject row,FloatBuffer clips){row.addProperty("event","actual_Maul_original_draw_vertex_feedback");row.add("actual_clip_summary",clipSummary(clips));var draw=row.getAsJsonObject("actual_original_draw");if(draw!=null&&draw.get("material").getAsString().equals("80C3483C"))row.add("actual_C3483C_TF_unprojected_source_edges",sourceEdges(clips,draw));write(row);}
    static void poll()throws IOException{
        if(!linkEnabled())return;NativeHammerOfSolActualFeedback.poll();
        for(var it=PENDING.iterator();it.hasNext();){var p=it.next();if(GuardianPoseSockets.frame()<=p.frame())continue;int status=GL32.glClientWaitSync(p.fence(),0,0);if(status==GL32.GL_TIMEOUT_EXPIRED)continue;if(status==GL32.GL_WAIT_FAILED)throw new IOException("Actual Maul diagnostic timeout-zero fence failed");it.remove();
            try{var a=new JsonArray();for(var s:p.slices()){var values=read(s.buffer(),s.floats());var r=recordSummary(values,s.stride(),s.recordBase());r.addProperty("stream",s.name());
                if(s.name().equals("prepared_GPU6"))r.add("C3483C_original_rsq_denominators_from_actual_inputs",denominators(values,p.metadata()));
                if(s.name().equals("previous_GPU4")||s.name().equals("actual_initial_birth_GPU4")){double minimum=Double.POSITIVE_INFINITY;float dt=p.metadata().has("actual_first_update_dispatch_dt_seconds")?p.metadata().get("actual_first_update_dispatch_dt_seconds").getAsFloat():Float.NaN;int zero=0;for(int i=0;i<values.length;i+=16){double drag=1-Math.clamp((3+Math.clamp(values[i+12],0f,1f))*dt,0,1);minimum=Math.min(minimum,drag);if(drag==0)zero++;}number(r,"actual_input_and_dt_minimum_original_drag",minimum);r.addProperty("records_original_drag_reaches_zero",zero);}
                a.add(r);}p.metadata().add("actual_stream_summaries",a);p.metadata().addProperty("readback_pose_frame",GuardianPoseSockets.frame());p.metadata().addProperty("zero_timeout_wait_status",status);write(p.metadata());}
            finally{GL32.glDeleteSync(p.fence());for(var s:p.slices())GL15.glDeleteBuffers(s.buffer());}}
    }
    static void close()throws IOException{if(!linkEnabled())return;poll();for(var p:PENDING){GL32.glDeleteSync(p.fence());for(var s:p.slices())GL15.glDeleteBuffers(s.buffer());}PENDING.clear();NativeHammerOfSolActualFeedback.close();heldEnd();BINS.clear();CURRENT.clear();DISPATCH_TOTALS.clear();CASTS.clear();SAMPLES.clear();sampleSerial=0;}
    private static Slice copy(String label,int source,int offset,int floats,int stride,int recordBase){
        int read=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER),write=GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER),buffer=GL15.glGenBuffers();
        try{GL42.glMemoryBarrier(GL42.GL_BUFFER_UPDATE_BARRIER_BIT|GL43.GL_SHADER_STORAGE_BARRIER_BIT);GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,source);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,buffer);GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,(long)floats*4,GL15.GL_STREAM_READ);GL31.glCopyBufferSubData(GL31.GL_COPY_READ_BUFFER,GL31.GL_COPY_WRITE_BUFFER,offset,0,(long)floats*4);return new Slice(label,buffer,floats,stride,recordBase);}
        catch(RuntimeException e){GL15.glDeleteBuffers(buffer);throw e;}finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,read);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,write);}}
    private static float[] read(int buffer,int floats){int old=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER);try{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,buffer);float[] out=new float[floats];GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,0,out);return out;}finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,old);}}
    /** Absolute reads only: never copy the complete packed stream or infer heavy lane semantics. */
    private static JsonObject packedSummary(FloatBuffer data,int stride,int base,int count,boolean cpu9){
        var row=new JsonObject();row.addProperty("record_base",base);row.addProperty("records",count);row.addProperty("floats_per_record",stride);row.addProperty("rows_per_record",stride/4);
        row.addProperty("heavy_lane_semantics_assigned",false);
        if(stride<=0||stride>64||count<0||count>4096||base<0||(long)(base+(long)count)*stride>data.limit()||cpu9&&stride!=36){row.addProperty("unavailable","Actual stride/count/range exceeds bounded observation; no substituted stride or partial finite claim.");return row;}
        double[] minimum=new double[stride],maximum=new double[stride];Arrays.fill(minimum,Double.POSITIVE_INFINITY);Arrays.fill(maximum,Double.NEGATIVE_INFINITY);
        int[] badByLane=new int[stride];int bad=0,firstBadRecord=-1,firstBadLane=-1,maxExpansionRecord=-1,maxCenterRecord=-1,maxPairRecord=-1;
        double maxExpansion=0,maxCenter=0,maxDistance=0;
        for(int record=0;record<count;record++){
            int at=(base+record)*stride;
            for(int lane=0;lane<stride;lane++){float value=data.get(at+lane);if(Float.isFinite(value)){minimum[lane]=Math.min(minimum[lane],value);maximum[lane]=Math.max(maximum[lane],value);}else{bad++;badByLane[lane]++;if(firstBadRecord<0){firstBadRecord=base+record;firstBadLane=lane;}}}
            if(cpu9){float expansion=data.get(at+34);if(Float.isFinite(expansion)&&Math.abs((double)expansion)>maxExpansion){maxExpansion=Math.abs((double)expansion);maxExpansionRecord=base+record;}
                double center=0,distance=0;boolean finiteCenter=true,finitePair=record>0;
                for(int lane=12;lane<15;lane++){float value=data.get(at+lane);finiteCenter&=Float.isFinite(value);center+=(double)value*value;
                    if(record>0){float previous=data.get(at-stride+lane);finitePair&=Float.isFinite(value)&&Float.isFinite(previous);double delta=(double)value-previous;distance+=delta*delta;}}
                if(finiteCenter&&Math.sqrt(center)>maxCenter){maxCenter=Math.sqrt(center);maxCenterRecord=base+record;}
                if(finitePair&&Math.sqrt(distance)>maxDistance){maxDistance=Math.sqrt(distance);maxPairRecord=base+record;}
            }
        }
        var mins=new JsonArray();var maxs=new JsonArray();var bads=new JsonArray();for(int lane=0;lane<stride;lane++){if(Double.isFinite(minimum[lane]))mins.add(minimum[lane]);else mins.add(JsonNull.INSTANCE);if(Double.isFinite(maximum[lane]))maxs.add(maximum[lane]);else maxs.add(JsonNull.INSTANCE);bads.add(badByLane[lane]);}
        row.addProperty("nonfinite_lanes",bad);row.add("finite_minimum_by_lane_nonsemantic",mins);row.add("finite_maximum_by_lane_nonsemantic",maxs);row.add("nonfinite_count_by_lane",bads);
        if(firstBadRecord>=0){var first=new JsonObject();first.addProperty("record",firstBadRecord);first.addProperty("lane",firstBadLane);float[] values=new float[stride];for(int lane=0;lane<stride;lane++)values[lane]=data.get(firstBadRecord*stride+lane);floats(first,"actual_rows",values);row.add("first_nonfinite_actual_record",first);}
        if(cpu9){number(row,"maximum_abs_row8_z_expansion_coefficient",maxExpansion);row.addProperty("maximum_expansion_coefficient_record",maxExpansionRecord);number(row,"maximum_center_length_source",maxCenter);row.addProperty("maximum_center_record",maxCenterRecord);
            number(row,"maximum_actual_adjacent_center_distance_source",maxDistance);
            if(maxPairRecord>=0){var pair=new JsonObject();pair.addProperty("previous_record",maxPairRecord-1);pair.addProperty("current_record",maxPairRecord);for(int end=0;end<2;end++){int at=(maxPairRecord-1+end)*stride;float[] center=new float[3];for(int lane=0;lane<3;lane++)center[lane]=data.get(at+12+lane);floats(pair,end==0?"previous_center_source":"current_center_source",center);number(pair,end==0?"previous_row8_z_expansion_coefficient":"current_row8_z_expansion_coefficient",data.get(at+34));}row.add("maximum_adjacent_actual_CPU9_pair",pair);}
            row.addProperty("CPU9_semantic_boundary","Selected 80C34785 VS scales its side vector by row8.z/lane34, a shader coefficient rather than world width. Center lanes12..14 are named; lane26 remains nonsemantic. Adjacent records belong to the same current group, not prior-frame arrays.");}
        return row;
    }
    private static JsonObject recordSummary(float[] values,int stride,int base){
        var row=new JsonObject();row.addProperty("rows_per_record",stride/4);row.addProperty("record_base",base);row.addProperty("records",values.length/stride);
        int nonfinite=0,maxSpeedRecord=-1,maxCenterRecord=-1;double maxSpeed=0,maxCenter=0,maxAge=Double.NEGATIVE_INFINITY,minAge=Double.POSITIVE_INFINITY;var samples=new JsonArray();
        for(int i=0;i<values.length/stride;i++){int at=i*stride;boolean bad=false;for(int j=0;j<stride;j++)if(!Float.isFinite(values[at+j])){nonfinite++;bad=true;}
            int vel=stride==36?8:0,center=stride==36?12:4,age=stride==36?15:3;double speed=0,position=0;for(int j=0;j<3;j++){speed+=Math.pow(values[at+vel+j],2);position+=Math.pow(values[at+center+j],2);}if(Math.sqrt(speed)>maxSpeed){maxSpeed=Math.sqrt(speed);maxSpeedRecord=i;}if(Math.sqrt(position)>maxCenter){maxCenter=Math.sqrt(position);maxCenterRecord=i;}minAge=Math.min(minAge,values[at+age]);maxAge=Math.max(maxAge,values[at+age]);
            if(i<2||bad&&samples.size()<10){var s=new JsonObject();s.addProperty("record",base+i);floats(s,"actual_rows",Arrays.copyOfRange(values,at,at+stride));samples.add(s);}}
        row.addProperty("nonfinite_lanes",nonfinite);number(row,"maximum_speed",maxSpeed);number(row,"maximum_center_length",maxCenter);number(row,"minimum_age",minAge);number(row,"maximum_age",maxAge);row.add("bounded_actual_record_samples",samples);if(stride==24){double maxWidth=0,maxLength=0;for(int i=0;i<values.length;i+=24){maxWidth=Math.max(maxWidth,Math.abs(values[i+14]));double speed=Math.sqrt(values[i]*values[i]+values[i+1]*values[i+1]+values[i+2]*values[i+2]);maxLength=Math.max(maxLength,Math.min((speed+.0001)*values[i+13]/30,1));}number(row,"maximum_actual_prepared_width",maxWidth);number(row,"maximum_original_capped_tail_length_source_if_identity_render",maxLength);number(row,"conservative_quad_diagonal_bound_source_if_identity_render",1+2*Math.sqrt(2)*maxWidth);}for(var entry:Map.of("maximum_speed_record",maxSpeedRecord,"maximum_center_record",maxCenterRecord).entrySet())if(entry.getValue()>=0){var r=new JsonObject();int index=entry.getValue();r.addProperty("record",base+index);floats(r,"actual_rows",Arrays.copyOfRange(values,index*stride,(index+1)*stride));row.add(entry.getKey(),r);}return row;
    }
    private static JsonObject denominators(float[] values,JsonObject metadata){
        var row=new JsonObject();if(!metadata.has("actual_bound_VS_C_cb1")||!metadata.has("actual_bound_VS_C_cb12")){row.addProperty("unavailable","No same-frame actual raster constants; no substituted identity or stale view.");return row;}
        float[] model=toFloats(metadata.getAsJsonArray("actual_bound_VS_C_cb1")),view=toFloats(metadata.getAsJsonArray("actual_bound_VS_C_cb12"));
        double minVelocity=Double.POSITIVE_INFINITY,minEye=Double.POSITIVE_INFINITY,minCross=Double.POSITIVE_INFINITY;int zeroVelocity=0,zeroEye=0,zeroCross=0;var samples=new JsonArray();
        for(int at=0;at<values.length;at+=24){double[] velocity=new double[3],eye=new double[3];for(int j=0;j<3;j++){velocity[j]=model[j]*values[at]+model[j+4]*values[at+1]+model[j+8]*values[at+2];double center=model[j]*values[at+4]+model[j+4]*values[at+5]+model[j+8]*values[at+6]+model[j+12];eye[j]=view[28+j]-center;}
            double v=dot(velocity),e=dot(eye),cross=Double.NaN;minVelocity=Math.min(minVelocity,v);minEye=Math.min(minEye,e);if(v==0)zeroVelocity++;if(e==0)zeroEye++;
            if(v>0&&e>0){double cosine=(velocity[0]*eye[0]+velocity[1]*eye[1]+velocity[2]*eye[2])/Math.sqrt(v*e);cross=Math.max(0,1-cosine*cosine);minCross=Math.min(minCross,cross);if(cross==0)zeroCross++;}
            if((v==0||e==0||!Double.isFinite(v)||!Double.isFinite(e)||cross==0)&&samples.size()<8){var sample=new JsonObject();sample.addProperty("record",at/24);number(sample,"velocity_squared",v);number(sample,"eye_distance_squared",e);number(sample,"normalised_camera_cross_velocity_squared",cross);floats(sample,"actual_prepared_rows6",Arrays.copyOfRange(values,at,at+24));samples.add(sample);}
        }
        number(row,"minimum_velocity_squared",minVelocity);number(row,"minimum_eye_distance_squared",minEye);number(row,"minimum_normalised_camera_cross_velocity_squared",minCross);row.addProperty("zero_velocity_records",zeroVelocity);row.addProperty("zero_eye_distance_records",zeroEye);row.addProperty("zero_normalised_cross_records",zeroCross);row.add("bounded_degenerate_input_samples",samples);row.addProperty("boundary","Double-precision scalar summary of the original three rsq inputs using same-frame GPU-prepared records and actual bound CB1/12; not a shader replay or actual intermediate GPU capture. Actual final clip comes separately from the real draw TF.");return row;
    }
    private static double dot(double[] v){return v[0]*v[0]+v[1]*v[1]+v[2]*v[2];}
    private static float[] toFloats(JsonArray a){float[] values=new float[a.size()];for(int i=0;i<a.size();i++)values[i]=a.get(i).isJsonNull()?Float.NaN:a.get(i).getAsFloat();return values;}
    private static JsonObject sourceEdges(FloatBuffer input,JsonObject draw){
        var row=new JsonObject();if(!draw.has("actual_bound_VS_C_cb12")){row.addProperty("unavailable","Actual bound VS cb12 absent");return row;}
        float[] view=toFloats(draw.getAsJsonArray("actual_bound_VS_C_cb12"));float[] m=Arrays.copyOf(view,16);for(int c=0;c<4;c++)m[c*4+2]=2*m[c*4+2]-m[c*4+3];var inverse=new org.joml.Matrix4f().set(m).invert();
        var values=input.duplicate();double maximum=0;int invalid=0,triangle=0,largestRecord=-1;var samples=new JsonArray();
        while(values.remaining()>=12){var p=new org.joml.Vector4f[3];boolean finite=true;for(int i=0;i<3;i++){p[i]=inverse.transform(new org.joml.Vector4f(values.get(),values.get(),values.get(),values.get()));p[i].div(p[i].w);finite&=p[i].isFinite();}double edge=0;if(finite)for(int i=0;i<3;i++){var a=p[i];var b=p[(i+1)%3];edge=Math.max(edge,Math.sqrt(Math.pow(a.x-b.x,2)+Math.pow(a.y-b.y,2)+Math.pow(a.z-b.z,2)));}else invalid++;
            if(edge>maximum){maximum=edge;largestRecord=triangle/2;}if((!finite||edge>1.05)&&samples.size()<8){var sample=new JsonObject();sample.addProperty("triangle",triangle);sample.addProperty("quad_record",triangle/2);number(sample,"maximum_source_edge",edge);var positions=new JsonArray();for(var v:p){var a=new JsonObject();floats(a,"source_position",new float[]{v.x,v.y,v.z,v.w});positions.add(a);}sample.add("actual_TF_unprojected_source_positions",positions);samples.add(sample);}triangle++;
        }
        number(row,"maximum_actual_TF_source_triangle_edge",maximum);row.addProperty("largest_edge_quad_record",largestRecord);row.addProperty("nonfinite_unprojection_triangles",invalid);row.add("bounded_large_source_edge_triangles",samples);row.addProperty("boundary","Actual unchanged indexed quad TF gl_Position inverted through its actual bound first four cb12 rows and the production GL z adapter. Not a VS replay. Compare against same-frame prepared width/velocity capped-tail bound; NDC span alone is never a failure.");return row;
    }
    private static JsonObject clipSummary(FloatBuffer input){var clips=input.duplicate();var row=new JsonObject();int bad=0,positive=0,nonpositive=0;double minW=Double.POSITIVE_INFINITY,maxW=Double.NEGATIVE_INFINITY,maxEdge=0;var samples=new JsonArray();
        while(clips.remaining()>=12){float[][] tri=new float[3][4];boolean finite=true,front=true;for(var v:tri)for(int k=0;k<4;k++){v[k]=clips.get();finite&=Float.isFinite(v[k]);}for(var v:tri){if(v[3]>0)positive++;else nonpositive++;minW=Math.min(minW,v[3]);maxW=Math.max(maxW,v[3]);front&=v[3]>0;}
            if(!finite)bad++;double edge=0;if(finite&&front)for(int a=0;a<3;a++){int b=(a+1)%3;double x=tri[a][0]/(double)tri[a][3]-tri[b][0]/(double)tri[b][3],y=tri[a][1]/(double)tri[a][3]-tri[b][1]/(double)tri[b][3];edge=Math.max(edge,Math.hypot(x,y));}maxEdge=Math.max(maxEdge,edge);
            if((!finite||edge>2)&&samples.size()<8){var r=new JsonObject();number(r,"largest_front_facing_NDC_edge",edge);var a=new JsonArray();for(var v:tri){var f=new JsonObject();floats(f,"clip",v);a.add(f);}r.add("actual_triangle",a);samples.add(r);}}
        row.addProperty("nonfinite_triangles",bad);row.addProperty("positive_w_vertices",positive);row.addProperty("nonpositive_w_vertices",nonpositive);number(row,"minimum_w",minW);number(row,"maximum_w",maxW);number(row,"maximum_all_positive_w_NDC_edge",maxEdge);row.add("bounded_nonfinite_or_large_front_facing_triangles",samples);return row;
    }
    private static void floats(JsonObject row,String name,float[] v){var a=new JsonArray();var bits=new JsonArray();for(float n:v){if(Float.isFinite(n))a.add(n);else a.add(JsonNull.INSTANCE);bits.add(String.format("%08X",Float.floatToRawIntBits(n)));}row.add(name,a);row.add(name+"_raw_bits",bits);}
    private static void number(JsonObject row,String name,double n){if(Double.isFinite(n))row.addProperty(name,n);else row.add(name,JsonNull.INSTANCE);}
    private static void write(JsonObject row){try{var out=Minecraft.getInstance().gameDirectory.toPath().resolve("burning-maul-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));Files.createDirectories(out);row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);row.addProperty("no_replay_pose_width_age_shader_body_or_additional_draw_change",true);if(!row.has("TF_link_may_change_driver_optimisation"))row.addProperty("TF_link_may_change_driver_optimisation",true);row.addProperty("diagnostic_sequence",++sampleSerial);SAMPLES.add(row.deepCopy());while(SAMPLES.size()>128)SAMPLES.removeFirst();Files.writeString(out.resolve("actual_streak_geometry.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(IOException e){throw new UncheckedIOException(e);}}
}
