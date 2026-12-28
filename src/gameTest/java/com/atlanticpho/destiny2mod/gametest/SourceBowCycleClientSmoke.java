package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.event.common.GunFireEvent;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.GL11;

/** Actual input -> reload/charge packets -> source state machine -> rendered
 * charge layer, while ADS stays held or the real player is airborne. Does not
 * inject animation names, charge phases, source parameters or accepted shots. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceBowCycleClientSmoke {
    private static final String[] GUNS={"weapon_3260753130","weapon_720351794","weapon_814876685"};
    private static final String[] MODES={"continuous_ads","air_ads","jump_ads","air_hip","cancel_ads","overdraw_ads"};
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final JsonObject RECEIPT=new JsonObject();
    private static final JsonArray CASES=new JsonArray();
    private static final Set<String> ACTIONS=new TreeSet<>(),CLIPS=new TreeSet<>();
    private static int index,stage,age,startup,rounds,clientShots,glErrors;
    private static volatile int serverShots;
    private static volatile boolean equipped;
    private static volatile String failure,instance;
    private static UUID owner;
    private static long poseBase,chargeFrames,airChargeFrames,jumpChargeFrames,frames;
    private static float minAim,maxPhase;
    private static float maxHoldWeight,minHoldPhase,maxHoldPhase;
    private static long holdFrames,adsNockFrames;
    private static boolean reloadSeen;
    private static boolean cancelSeen;
    private static Object observedCancellation;
    private static long observedCancelNanos,cancelClockFrames,zeroChargeRecoveryFrames;
    private static float observedRemaining,observedRecovery,observedDuration,observedDecayRate,observedRecoveryLimit;
    private static boolean cancelClockClosed;
    private static double maxRecoveryAdvanceExcess;
    private static float firstCancelPhase,lastCancelPhase;
    private static float maxSecondClock,maxThirdClock;
    private static long directionFrames;
    private static long releaseAckFrame=-1;
    private static float minDirection,maxDirection;
    private static Path output;
    private static NativeSourceStateMachine machine;
    private static org.joml.Vector3f baseRight,baseLeft;
    private static long geometryFrames,geometryHoldFrames,geometryBaseFrames;
    private static float maximumRightDraw,maximumLeftDraw,minimumHeldRightDraw;
    private static String gunFilter="",modeFilter="";
    private static JsonArray temporalFrames=new JsonArray(),temporalScreenshots=new JsonArray();
    private static final List<Double> FRAME_INTERVALS_MS=new ArrayList<>();
    private static long temporalStartNanos,lastFrameNanos,temporalMatchedFrames,temporalMismatchedFrames;
    private static long basePatchedPrograms,baseUniformRegistrations,baseCaptures,baseValidUniformReads;
    private static String temporalFile,temporalGun,temporalMode;
    private static JsonObject baseOwnedMotion=new JsonObject();
    private static JsonObject temporalProgramMetadata=new JsonObject();
    private static boolean active(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"bow_cycle".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    private static String gun(){return GUNS[index/MODES.length];}
    private static String mode(){return MODES[index%MODES.length];}
    private static boolean ads(){return !mode().equals("air_hip");}
    private static boolean flight(){return mode().startsWith("air_");}
    private static boolean selectedCase(){return (gunFilter.isEmpty()||gunFilter.equals(gun()))&&(modeFilter.isEmpty()||modeFilter.equals(mode()));}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Bow cycle: "+why);}
    private static void next(int value){stage=value;age=0;releaseAckFrame=-1;}
    /** Called by the hand consumer after the real machine has evaluated, before
     * RenderHand cleanup. RenderFrame.Post would read already-cleaned bones. */
    private static void geometry(org.joml.Matrix4f ignored){
        if(!active()||machine==null||index>=GUNS.length*MODES.length||stage<1||stage>2)return;
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        var model=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getGunModel();
        var inverseRoot=boneMatrix(model,"root").invert();
        var right=inverseRoot.transformPosition(boneMatrix(model,"righthand").getTranslation(new org.joml.Vector3f()));
        var left=inverseRoot.transformPosition(boneMatrix(model,"lefthand").getTranslation(new org.joml.Vector3f()));
        check(right.isFinite()&&left.isFinite(),"finite actual rendered hand/root geometry");
        float phase=machine.chargeController().phase();
        if(stage==1&&phase==0){baseRight=right;baseLeft=left;geometryBaseFrames++;return;}
        if(stage!=2||baseRight==null||baseLeft==null)return;
        geometryFrames++;float rd=right.distance(baseRight),ld=left.distance(baseLeft);
        maximumRightDraw=Math.max(maximumRightDraw,rd);maximumLeftDraw=Math.max(maximumLeftDraw,ld);
        if(mode().equals("air_hip")&&!mc.player.onGround()&&phase>=.99f&&age>=60){
            geometryHoldFrames++;minimumHeldRightDraw=Math.min(minimumHeldRightDraw,rd);
            check(rd>.15f,"airborne long hold must retain actual right-hand draw, not a tiny jump delta: "+rd);
        }
    }
    private static org.joml.Matrix4f boneMatrix(com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel model,String name){
        var chain=new LinkedList<String>();var visited=new HashSet<String>();
        for(String node=name;node!=null;){
            check(visited.add(node),"acyclic actual bone hierarchy");chain.addFirst(node);
            var bone=model.getBone(node);check(bone!=null,"actual geometry bone "+node);node=bone.getParent();
        }
        var pose=new com.mojang.blaze3d.vertex.PoseStack();
        for(String node:chain){var part=model.getNode(node);check(part!=null,"actual renderer part "+node);part.translateAndRotateAndScale(pose);}
        return new org.joml.Matrix4f(pose.last().pose());
    }
    @SubscribeEvent public static void shot(GunFireEvent event){
        if(!active()||owner==null||!owner.equals(event.getShooter().getUUID()))return;
        var stack=event.getShooter().getMainHandItem();
        if(!Objects.equals(instance,ShotContext.weaponId(stack)))return;
        if(event.getLogicalSide()==LogicalSide.CLIENT)clientShots++;
    }
    @SubscribeEvent public static void serverShot(GunShootEvent event){
        if(active()&&owner!=null&&owner.equals(event.getShooter().getUUID())
            &&event.getLogicalSide()==LogicalSide.SERVER&&!event.isCanceled()
            &&Objects.equals(instance,ShotContext.weaponId(event.getShooter().getMainHandItem())))serverShots++;
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!active()||machine==null||stage<1||index>=GUNS.length*MODES.length)return;
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        observeTemporalFrame();
        if(stage<2)return;
        frames++;
        while(GL11.glGetError()!=GL11.GL_NO_ERROR)glErrors++;
        float aim=IGunOperator.fromLivingEntity(mc.player).getSynAimingProgress();
        if(ads()&&!(mode().equals("cancel_ads")&&stage==4)){minAim=Math.min(minAim,aim);check(aim>=.9f,"held ADS dropped during "+mode()+" action="+machine.currentSourceAction()+" aim="+aim);}
        ACTIONS.add(String.valueOf(machine.currentSourceAction()));
        var runner=machine.getAnimationController().getAnimation(0);
        if(runner!=null){CLIPS.add(runner.getAnimation().name);if(runner.getTransitionTo()!=null)CLIPS.add(runner.getTransitionTo().getAnimation().name);}
        float phase=machine.chargeController().phase();maxPhase=Math.max(maxPhase,phase);
        var witness=machine.chargeController().samplingWitness();
        if(witness!=null){
            if(witness.holdWeight()>.5f){holdFrames++;maxHoldWeight=Math.max(maxHoldWeight,witness.holdWeight());minHoldPhase=Math.min(minHoldPhase,witness.holdPhase());maxHoldPhase=Math.max(maxHoldPhase,witness.holdPhase());}
            if(witness.action().startsWith("reload")&&witness.adsClip()!=null&&witness.adsClip().toUpperCase(Locale.ROOT).contains("80A8A20B")&&witness.adsWeight()>.9f)adsNockFrames++;
        }
        if(stage==2&&phase>0){
            chargeFrames++;
            if(mode().equals("air_hip"))check(witness!=null&&"jump".equals(witness.action())&&witness.chargePhase()>0,"original HIP airborne branch consumes its owned jump charge layer");
            else check(!"jump".equals(machine.currentSourceAction()),"airborne idle overrides the original ADS charge layer");
            if(!mc.player.onGround()){
                airChargeFrames++;
                if(mode().equals("jump_ads")&&!mc.player.getAbilities().flying)jumpChargeFrames++;
            }
        }
        reloadSeen|=IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType().isReloading();
        reloadSeen|=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading;
        var material=NativeObjectChannels.renderSnapshot(mc.player,mc.player.getMainHandItem());
        var direction=material.get("50BC8D0A");
        if(stage==2&&direction!=null){
            for(float component:direction)check(Float.isFinite(component),"finite original actor direction vector");
            directionFrames++;minDirection=Math.min(minDirection,direction[0]);maxDirection=Math.max(maxDirection,direction[0]);
        }
        maxSecondClock=Math.max(maxSecondClock,material.getOrDefault("8C2B3422",new float[4])[0]);
        maxThirdClock=Math.max(maxThirdClock,material.getOrDefault("F7B1BF03",new float[4])[0]);
        if(stage==4)observeCancelClock(material);
        if(stage==4&&material.getOrDefault("E0DE5647",new float[4])[0]>.5f){
            float cancelled=material.getOrDefault("7AA347DD",new float[4])[0];
            if(!cancelSeen)firstCancelPhase=cancelled;cancelSeen=true;lastCancelPhase=cancelled;
            check(material.getOrDefault("8C2B3422",new float[4])[0]==0&&material.getOrDefault("F7B1BF03",new float[4])[0]==0,"native state8 clears held second/third clocks");
        }
    }
    /** Observes counters written by the actual render consumer. Never invokes
     * enabled(), modifies history, samples the GPU or changes shader settings. */
    private static JsonObject temporalSnapshot(){
        var row=new JsonObject();
        row.addProperty("elapsed_seconds",(System.nanoTime()-temporalStartNanos)*1e-9);
        row.addProperty("stage",stage);row.addProperty("stage_age_ticks",age);
        row.addProperty("frame_seq",ClientEvent.frameSeq());row.addProperty("captured_frame",IrisWeaponTemporalBridge.capturedFrame());
        row.addProperty("patched_programs",IrisWeaponTemporalBridge.patchedPrograms);
        row.addProperty("uniform_registrations",IrisWeaponTemporalBridge.uniformRegistrations);
        row.addProperty("captures",IrisWeaponTemporalBridge.captures);
        row.addProperty("valid_uniform_reads",IrisWeaponTemporalBridge.validUniformReads);
        row.add("owned_motion",JSON.toJsonTree(com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge.diagnostics()));
        if(machine!=null){row.addProperty("source_action",String.valueOf(machine.currentSourceAction()));row.addProperty("charge_phase",machine.chargeController().phase());}
        return row;
    }
    private static void resetTemporalDiagnostics(){
        temporalFrames=new JsonArray();temporalScreenshots=new JsonArray();FRAME_INTERVALS_MS.clear();
        temporalStartNanos=System.nanoTime();lastFrameNanos=0;temporalMatchedFrames=temporalMismatchedFrames=0;
        basePatchedPrograms=IrisWeaponTemporalBridge.patchedPrograms;baseUniformRegistrations=IrisWeaponTemporalBridge.uniformRegistrations;
        baseCaptures=IrisWeaponTemporalBridge.captures;baseValidUniformReads=IrisWeaponTemporalBridge.validUniformReads;
        baseOwnedMotion=JSON.toJsonTree(com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge.diagnostics()).getAsJsonObject();
        temporalFile=String.format(Locale.ROOT,"%02d-%s-%s-temporal.json",index,gun(),mode());
        temporalGun=gun();temporalMode=mode();
        temporalProgramMetadata=observeTemporalPrograms();
    }
    private static void observeTemporalFrame(){
        long now=System.nanoTime();var row=temporalSnapshot();
        if(lastFrameNanos!=0){double interval=(now-lastFrameNanos)*1e-6;FRAME_INTERVALS_MS.add(interval);row.addProperty("frame_interval_ms",interval);}
        lastFrameNanos=now;
        boolean matching=IrisWeaponTemporalBridge.capturedFrame()==ClientEvent.frameSeq();
        row.addProperty("capture_matches_render_frame",matching);
        if(matching)temporalMatchedFrames++;else temporalMismatchedFrames++;
        temporalFrames.add(row);
    }
    private static JsonObject temporalSummary(){
        var row=temporalSnapshot();
        var ownedDelta=new JsonObject();
        var owned=row.getAsJsonObject("owned_motion");
        for(String key:new String[]{"patched_pairs","sampler_registrations","shader_applies","owned_draws","valid_draws","arm_draws","mesh_draws","fp_mesh_draws","world_mesh_draws","valid_arm_draws","valid_fp_mesh_draws","valid_world_mesh_draws","rejected_programs","rejected_targets","attachment_restores","restores_failed","texture_clears","composite_reads","target_resizes","skin_prepared","skin_draws","valid_skin_draws","rejected_skin_programs","suppressed_frames","gpu_dispatches","gpu_palette_uploads","gpu_previous_palette_uploads","gpu_previous_palette_bytes","gpu_previous_vertices","gpu_vertices_readbacks","resident_uploads","resident_vertices","cpu_deformations"}){
            if(baseOwnedMotion.has(key))ownedDelta.addProperty(key,owned.get(key).getAsLong()-baseOwnedMotion.get(key).getAsLong());
        }
        row.add("owned_motion_delta",ownedDelta);
        row.addProperty("weapon",temporalGun);row.addProperty("mode",temporalMode);
        row.add("actual_iris_program_metadata",temporalProgramMetadata);
        row.addProperty("patched_programs_delta",IrisWeaponTemporalBridge.patchedPrograms-basePatchedPrograms);
        row.addProperty("uniform_registrations_delta",IrisWeaponTemporalBridge.uniformRegistrations-baseUniformRegistrations);
        row.addProperty("captures_delta",IrisWeaponTemporalBridge.captures-baseCaptures);
        row.addProperty("valid_uniform_reads_delta",IrisWeaponTemporalBridge.validUniformReads-baseValidUniformReads);
        row.addProperty("capture_matches_render_frames",temporalMatchedFrames);row.addProperty("capture_mismatches_render_frames",temporalMismatchedFrames);
        var intervals=new ArrayList<>(FRAME_INTERVALS_MS);Collections.sort(intervals);
        row.addProperty("frame_interval_count",intervals.size());
        if(!intervals.isEmpty()){
            row.addProperty("frame_interval_mean_ms",intervals.stream().mapToDouble(Double::doubleValue).average().orElseThrow());
            for(int percentile:new int[]{50,90,95,99})row.addProperty("frame_interval_p"+percentile+"_ms",intervals.get(Math.max(0,(int)Math.ceil(intervals.size()*percentile/100.0)-1)));
            row.addProperty("frame_interval_max_ms",intervals.getLast());
            for(int threshold:new int[]{25,33,50,100})row.addProperty("frame_intervals_over_"+threshold+"ms",intervals.stream().filter(value->value>threshold).count());
        }
        row.addProperty("diagnostic_boundary","RenderFrame.Post intervals include scheduling and capture work; they do not isolate GPU cost or establish ghosting cause. Counters are read-only; no call to enabled().");
        return row;
    }
    /** Read the actual Iris pass name and its installed matrix supplier once,
     * outside measured frames. No supplier invocation or GL state query. */
    private static JsonObject observeTemporalPrograms(){
        var result=new JsonObject();var programs=new JsonArray();result.add("passes_with_actual_bridge_matrix_supplier",programs);
        try{
            var iris=Class.forName("net.irisshaders.iris.Iris");
            result.addProperty("shaderpack",String.valueOf(iris.getMethod("getCurrentPackName").invoke(null)));
            var manager=iris.getMethod("getPipelineManager").invoke(null);
            var pipeline=manager.getClass().getMethod("getPipelineNullable").invoke(manager);
            if(pipeline==null){result.addProperty("status","NO_PIPELINE");return result;}
            result.addProperty("pipeline_class",pipeline.getClass().getName());
            for(var rendererField:pipeline.getClass().getDeclaredFields()){
                if(!rendererField.getType().getName().equals("net.irisshaders.iris.pipeline.CompositeRenderer"))continue;
                rendererField.setAccessible(true);var renderer=rendererField.get(pipeline);if(renderer==null)continue;
                for(var pass:(Iterable<?>)readField(renderer,"passes")){
                    var program=readField(pass,"program");if(program==null)continue;
                    var uniforms=readField(program,"uniforms");
                    for(var uniform:(Iterable<?>)readField(uniforms,"perFrame")){
                        if(!uniform.getClass().getName().equals("net.irisshaders.iris.gl.uniform.MatrixUniform"))continue;
                        var supplier=readField(uniform,"value");String supplierType=supplier.getClass().getName();
                        if(!supplierType.startsWith(IrisWeaponTemporalBridge.class.getName()+"$$Lambda"))continue;
                        var row=new JsonObject();row.addProperty("renderer_field",rendererField.getName());
                        row.addProperty("actual_program_name",String.valueOf(readField(pass,"name")));
                        row.addProperty("actual_supplier_class",supplierType);programs.add(row);
                    }
                }
            }
            result.addProperty("status","OBSERVED");
        }catch(ClassNotFoundException missing){result.addProperty("status","IRIS_ABSENT");}
        catch(ReflectiveOperationException|RuntimeException error){result.addProperty("status","UNAVAILABLE");result.addProperty("failure",error.toString());}
        return result;
    }
    private static Object readField(Object owner,String name)throws ReflectiveOperationException{
        var field=owner.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(owner);
    }
    private static void writeTemporalDiagnostics(){
        if(temporalFile==null)return;
        var detail=temporalSummary();detail.addProperty("schema","actual_bow_temporal_observer_v1");
        detail.add("actual_shaderpack_enabled",RECEIPT.get("actual_shaderpack_enabled"));
        detail.add("frames",temporalFrames);detail.add("screenshots",temporalScreenshots);
        try{Files.writeString(output.resolve(temporalFile),JSON.toJson(detail));}
        catch(Exception error){throw new IllegalStateException(error);}
    }
    /** Read-only observer of the actual MC cancellation object; never supplies
     * its inputs or advances its clock. Original getters remain renderer-owned. */
    private static void observeCancelClock(Map<String,float[]> material){
        try{
            var field=NativeObjectChannels.class.getDeclaredField("cancelledCharge");field.setAccessible(true);var current=field.get(null);
            if(current==null){
                if(observedCancellation!=null){
                    double remaining=observedRemaining<=0?0:observedRemaining/(double)(observedDuration*observedDecayRate);
                    double needed=remaining+Math.max(0,observedRecoveryLimit-observedRecovery);
                    double elapsed=(System.nanoTime()-observedCancelNanos)*1e-9;
                    check(needed<=elapsed+.01,"actual cancellation cannot finish before source decay plus recovery: needed="+needed+" elapsed="+elapsed);
                    cancelClockClosed=true;observedCancellation=null;
                }
                return;
            }
            var type=current.getClass();var remainingField=type.getDeclaredField("remaining");var recoveryField=type.getDeclaredField("recovered");var durationField=type.getDeclaredField("duration");var lastField=type.getDeclaredField("last");var profileField=type.getDeclaredField("profile");
            for(var f:new java.lang.reflect.Field[]{remainingField,recoveryField,durationField,lastField,profileField})f.setAccessible(true);
            float remaining=remainingField.getFloat(current),recovered=recoveryField.getFloat(current);long last=lastField.getLong(current);
            if(observedCancellation==current){
                double elapsed=(last-observedCancelNanos)*1e-9;double excess=recovered-observedRecovery-elapsed;maxRecoveryAdvanceExcess=Math.max(maxRecoveryAdvanceExcess,excess);
                check(excess<=1e-5,"actual frame cannot fabricate cancellation recovery time: excess="+excess);
            }
            var profile=(com.atlanticpho.destiny2mod.client.render.NativeBowMaterialInputs.Profile)profileField.get(current);
            observedCancellation=current;observedCancelNanos=last;observedRemaining=remaining;observedRecovery=recovered;observedDuration=durationField.getFloat(current);observedDecayRate=profile.cancel_decay_rate;observedRecoveryLimit=profile.cancel_recovery_seconds;cancelClockFrames++;
            if(remaining==0&&material.getOrDefault("E0DE5647",new float[4])[0]>.5f)zeroChargeRecoveryFrames++;
        }catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }
    private static void capture(Minecraft mc,String suffix){
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(String.format(Locale.ROOT,"%02d-%s-%s-%s.png",index,gun(),mode(),suffix)));}
        catch(Exception error){throw new IllegalStateException(error);}
        var snapshot=temporalSnapshot();snapshot.addProperty("suffix",suffix);temporalScreenshots.add(snapshot);
    }
    private static void write(Minecraft mc,String status){
        try{
            RECEIPT.addProperty("status",status);RECEIPT.addProperty("gl_errors",glErrors);RECEIPT.add("cases",CASES);
            RECEIPT.addProperty("actual_render_frames",frames);
            Files.writeString(output.resolve("acceptance.json"),JSON.toJson(RECEIPT));
            writeTemporalDiagnostics();
        }catch(Exception error){throw new IllegalStateException(error);}
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        try{
            if(output==null){
                String label=System.getProperty("destiny2mod.bowCycleLabel","current");check(label.matches("[a-zA-Z0-9_-]+"),"bounded label");
                output=mc.gameDirectory.toPath().resolve("bow-cycle-runtime/"+label);Files.createDirectories(output);
                RECEIPT.addProperty("schema","actual_bow_charge_cycles_v1");RECEIPT.addProperty("actual_client_input",true);
                gunFilter=System.getProperty("destiny2mod.bowCycleGun","");modeFilter=System.getProperty("destiny2mod.bowCycleMode","");
                check(gunFilter.isEmpty()||Arrays.asList(GUNS).contains(gunFilter),"known diagnostic gun filter");
                check(modeFilter.isEmpty()||Arrays.asList(MODES).contains(modeFilter),"known diagnostic mode filter");
                RECEIPT.addProperty("test_only_gun_filter",gunFilter);RECEIPT.addProperty("test_only_mode_filter",modeFilter);
                RECEIPT.addProperty("visual_ghosting_not_asserted",true);
                com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.neutralHandParentProbe=SourceBowCycleClientSmoke::geometry;
                try{RECEIPT.addProperty("actual_shaderpack_enabled",(boolean)Class.forName("net.irisshaders.iris.Iris").getMethod("isPackInUseQuick").invoke(null));}
                catch(ClassNotFoundException noIris){RECEIPT.addProperty("actual_shaderpack_enabled",false);}
                write(mc,"RUNNING");
            }
            mc.options.keyAttack.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyUse.setDown(false);
            while(stage==0&&index<GUNS.length*MODES.length&&!selectedCase())index++;
            if(index==GUNS.length*MODES.length){check(glErrors==0,"GL errors");com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.neutralHandParentProbe=null;write(mc,"PASS");Destiny2Mod.LOGGER.info("[BowCycleClient] PASS {} actual input/render cases",CASES.size());mc.stop();return;}
            age++;check(age<500,"stage timeout: "+gun()+" "+mode()+" stage="+stage+" shots="+clientShots+"/"+serverShots);
            if(stage>0)mc.options.keyUse.setDown(ads());
            switch(stage){
                case 0->{
                    mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.fov().set(70);mc.options.setCameraType(CameraType.FIRST_PERSON);
                    mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                    machine=null;equipped=false;instance=null;rounds=clientShots=serverShots=0;poseBase=chargeFrames=airChargeFrames=jumpChargeFrames=0;
                    observedCancellation=null;cancelClockFrames=zeroChargeRecoveryFrames=0;cancelClockClosed=false;maxRecoveryAdvanceExcess=0;
                    baseRight=baseLeft=null;geometryFrames=geometryHoldFrames=geometryBaseFrames=0;maximumRightDraw=maximumLeftDraw=0;minimumHeldRightDraw=Float.POSITIVE_INFINITY;
                    minAim=1;maxPhase=0;reloadSeen=false;ACTIONS.clear();CLIPS.clear();owner=mc.player.getUUID();
                    maxHoldWeight=maxHoldPhase=0;minHoldPhase=Float.POSITIVE_INFINITY;holdFrames=adsNockFrames=0;
                    cancelSeen=false;firstCancelPhase=lastCancelPhase=0;
                    maxSecondClock=maxThirdClock=0;
                    directionFrames=0;minDirection=Float.POSITIVE_INFINITY;maxDirection=Float.NEGATIVE_INFINITY;
                    resetTemporalDiagnostics();
                    String slug=gun();boolean flying=flight();
                    mc.getSingleplayerServer().execute(()->{try{
                        var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);var level=p.serverLevel();
                        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                        for(int x=-4;x<=4;x++)for(int z=-20;z<=5;z++){
                            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                            for(int y=80;y<85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
                        }
                        p.setGameMode(GameType.CREATIVE);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getInventory().selected=0;
                        var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
                        stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),100);
                        instance=ShotContext.weaponId(stack);p.getInventory().setItem(0,stack);
                        p.getAbilities().flying=flying;p.onUpdateAbilities();p.connection.teleport(.5,flying?82:80,.5,180,0);p.connection.resetPosition();p.inventoryMenu.broadcastChanges();equipped=true;
                    }catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[BowCycleClient] SERVER_FAIL",error);}});
                    next(1);
                }
                case 1->{
                    mc.player.getInventory().selected=0;
                    if(!equipped||age<60||!instance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                    check(IGun.getIGunOrNull(mc.player.getMainHandItem()).getCurrentAmmoCount(mc.player.getMainHandItem())==1,"actual starting arrow");
                    machine=(NativeSourceStateMachine)TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                    check(machine.chargeController()!=null,"owned charge control installed");
                    if(geometryBaseFrames==0)return;
                    if(ads()&&IGunOperator.fromLivingEntity(mc.player).getSynAimingProgress()<.99f)return;
                    if(flight())check(mc.player.getAbilities().flying&&!mc.player.onGround(),"actual creative flight before starting draw");
                    else check(mc.player.onGround(),"actual ground before starting draw");
                    poseBase=machine.chargeController().poseEvaluations();next(2);
                }
                case 2->{
                    // Actual camera/actor input; source channels are never injected.
                    mc.player.setYRot(180+30*(float)Math.sin(age*.12));
                    mc.options.keyAttack.setDown(true);
                    if(mode().equals("cancel_ads")&&age>=35&&machine.chargeController().phase()>=.99f){
                        mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));next(4);return;
                    }
                    if(mode().equals("jump_ads")&&age==15)mc.options.keyJump.setDown(true);
                    if(age<(mode().equals("overdraw_ads")?200:90)||machine.chargeController().phase()<.99f)return;
                    check(machine.chargeController().poseEvaluations()>poseBase,"actual rendered charge pose consumed");
                    check(holdFrames>2&&maxHoldWeight>.9f&&maxHoldPhase-minHoldPhase>.05f,"original independent mode3 hold consumed and advances");
                    if(mode().equals("air_hip"))check(geometryFrames>8&&geometryHoldFrames>=8&&minimumHeldRightDraw>.15f,"actual airborne hand/root geometry stays drawn throughout long hold");
                    if(flight())check(airChargeFrames>0,"actual airborne charging frames");
                    if(mode().equals("jump_ads"))check(jumpChargeFrames>0,"actual grounded draw -> jump -> charge remains rendered");
                    if(mode().equals("overdraw_ads"))check(maxSecondClock>.95f&&maxThirdClock>.99f,"actual original seven-second hold and final native getter8 state consumed by renderer");
                    if(!gun().equals("weapon_3260753130"))check(directionFrames>2&&maxDirection-minDirection>.2f,"owned parent direction follows actual actor rotation");
                    capture(mc,"draw-"+rounds);mc.options.keyAttack.setDown(false);next(3);
                }
                case 3->{
                    int target=rounds+1;if(clientShots<target||serverShots<target||age<5)return;
                    // A slow GPU may execute several client ticks without a
                    // rendered frame. The charge controller is render-owned:
                    // observe a real post-ack frame before inspecting its phase.
                    if(releaseAckFrame<0){releaseAckFrame=frames;return;}
                    if(frames<=releaseAckFrame)return;
                    check(machine.chargeController().phase()==0,"accepted release clears its original charge phase after rendered ack: "+gun()+" "+mode()+" phase="+machine.chargeController().phase());
                    check(NativeObjectChannels.renderSnapshot(mc.player,mc.player.getMainHandItem()).getOrDefault("E0DE5647",new float[4])[0]==0,"normal discharge must never enter native cancellation state8");
                    rounds++;
                    if(mode().equals("continuous_ads")&&rounds<3){poseBase=machine.chargeController().poseEvaluations();next(2);return;}
                    if(mode().equals("continuous_ads"))check(reloadSeen,"actual automatic nock/reload exercised under held ADS");
                    if(mode().equals("continuous_ads"))check(adsNockFrames>0,"actual original ADS nock clip is sampled under held ADS");
                    capture(mc,"released");
                    var row=new JsonObject();row.addProperty("weapon",gun());row.addProperty("mode",mode());row.addProperty("actual_client_shots",clientShots);row.addProperty("actual_server_shots",serverShots);
                    row.addProperty("held_ads_minimum",minAim);row.addProperty("actual_charge_frames",chargeFrames);row.addProperty("actual_air_charge_frames",airChargeFrames);row.addProperty("actual_jump_charge_frames",jumpChargeFrames);
                    row.addProperty("max_charge_phase",maxPhase);row.addProperty("source_pose_evaluations",machine.chargeController().poseEvaluations());row.addProperty("automatic_nock_seen",reloadSeen);
                    row.addProperty("actual_geometry_base_frames",geometryBaseFrames);row.addProperty("actual_geometry_frames",geometryFrames);row.addProperty("actual_air_hip_long_hold_geometry_frames",geometryHoldFrames);
                    row.addProperty("maximum_righthand_relative_root_draw_blocks",maximumRightDraw);row.addProperty("maximum_lefthand_relative_root_draw_blocks",maximumLeftDraw);
                    if(geometryHoldFrames>0)row.addProperty("minimum_air_hip_held_righthand_relative_root_draw_blocks",minimumHeldRightDraw);
                    row.addProperty("actual_independent_hold_frames",holdFrames);row.addProperty("max_hold_weight",maxHoldWeight);row.addProperty("hold_phase_range",holdFrames>0?maxHoldPhase-minHoldPhase:0);row.addProperty("actual_ads_nock_frames",adsNockFrames);
                    row.addProperty("max_native_second_clock",maxSecondClock);row.addProperty("max_native_third_clock",maxThirdClock);
                    row.addProperty("actual_actor_direction_frames",directionFrames);row.addProperty("actual_actor_direction_range",directionFrames>0?maxDirection-minDirection:0);
                    row.add("actual_source_actions",JSON.toJsonTree(ACTIONS));row.add("actual_rendered_clips",JSON.toJsonTree(CLIPS));row.addProperty("passed",true);CASES.add(row);
                    row.add("actual_temporal_observer",temporalSummary());row.addProperty("temporal_frames_file",temporalFile);
                    Destiny2Mod.LOGGER.info("[BowCycleClient] {}",row);index++;machine=null;next(0);write(mc,"RUNNING");
                }
                case 4->{
                    // Opening the actual inventory cancels through the normal
                    // input handler, while the same weapon stays in its slot.
                    if(age<2){mc.options.keyAttack.setDown(true);return;}
                    mc.setScreen(null);
                    if(age<140)return;
                    check(clientShots==0&&serverShots==0,"inventory cancellation cannot discharge an arrow");
                    check(cancelSeen&&firstCancelPhase>lastCancelPhase,"original state8 penalty and decay consumed by material renderer");
                    check(cancelClockFrames>1&&zeroChargeRecoveryFrames>0&&cancelClockClosed,"actual source recovery window stays active after charge reaches zero then naturally closes");
                    var material=NativeObjectChannels.renderSnapshot(mc.player,mc.player.getMainHandItem());
                    check(material.getOrDefault("E0DE5647",new float[4])[0]==0,"original state8 ends after source decay/recovery");
                    var row=new JsonObject();row.addProperty("weapon",gun());row.addProperty("mode",mode());row.addProperty("actual_client_shots",clientShots);row.addProperty("actual_server_shots",serverShots);
                    row.addProperty("native_cancel_seen",cancelSeen);row.addProperty("cancel_initial_charge",firstCancelPhase);row.addProperty("cancel_last_charge",lastCancelPhase);
                    row.addProperty("actual_cancel_clock_frames",cancelClockFrames);row.addProperty("actual_zero_charge_recovery_frames",zeroChargeRecoveryFrames);row.addProperty("actual_cancel_clock_closed",cancelClockClosed);row.addProperty("max_recovery_advance_excess_seconds",maxRecoveryAdvanceExcess);
                    row.addProperty("passed",true);CASES.add(row);
                    row.add("actual_temporal_observer",temporalSummary());row.addProperty("temporal_frames_file",temporalFile);
                    Destiny2Mod.LOGGER.info("[BowCycleClient] {}",row);index++;machine=null;next(0);write(mc,"RUNNING");
                }
                default->throw new AssertionError("Unknown fixture stage");
            }
        }catch(Throwable error){
            if(output!=null){RECEIPT.addProperty("failure",error.toString());write(mc,"FAIL");}
            throw error instanceof RuntimeException runtime?runtime:new IllegalStateException(error);
        }
    }
}
