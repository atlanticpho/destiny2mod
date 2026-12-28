package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.glfw.GLFW;

/** Development capture of a real paid Maul and its currently implemented
 * subset. Missing native attack and named-input layers keep whole-skill false. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeBurningMaulFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.burningMaulFullHarness");
    private static long ticks,ready=-1,requested=-1,cast=-1,start=-1,quiet=-1,lastDraw=-1,lastReceipt=-1;
    private static boolean configured,primary,secondary,airPrimary,airSecondary,checkSent,checkAck,done,respawn,sourceWriteSeen,missingWorksSeen,waveSeen,waveMovingSeen,waveStoppedSeen,terminalSeen,terminalTailSeen;
    private static final Set<Long> DISTORTION_FRAMES=new HashSet<>();
    private static int stableFrames,castArmFrames,heldFrames,lateHeldFrames,earlyFP;
    private static Path output;private static net.minecraft.world.entity.decoration.ArmorStand observer;private static boolean observing;
    private static final Set<String> SHOTS=new HashSet<>(),MATERIALS=new TreeSet<>();
    private static final Set<String> CPU_TAGS=new TreeSet<>(),GPU_TAGS=new TreeSet<>(),RASTER_TAGS=new TreeSet<>(),BODY_MATERIALS=new TreeSet<>();
    private static final Set<Integer> EXPECTED_WORKS=Set.of(4,5,6,7,9,10,11,12,15,16,17,20,21,23,24,25,26,27,28,29,31);
    private static final Set<Integer> ACTUAL_WORK_STARTS=new TreeSet<>();
    private static final Map<Integer,Set<Integer>> ATTACK_WINDOWS=new LinkedHashMap<>();
    private static final Set<Integer> CONTACT_ACTIONS=new TreeSet<>(),WINDUP_LIGHTS=new TreeSet<>(),SPIN_SCENES=new TreeSet<>();
    private static final List<java.util.concurrent.CompletableFuture<Void>> WRITES=new ArrayList<>();
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System event){if(!ENABLED||done)return;String text=event.getMessage().getString();
        if(text.equals("[BurningMaulFixture] READY")){ready=ticks;journal("fixture_ready",null);}
        if(text.startsWith("[BurningMaulFixture] PAID ")){var values=text.split(" ");cast=Long.parseLong(values[2]);start=Long.parseLong(values[3]);journal("actual_paid_7200_cast119",null);}
        if(text.equals("[BurningMaulFixture] CHECK "+cast+" IMPLEMENTED_SUBSET_PASS WHOLE_SKILL_INCOMPLETE"))checkAck=true;
    }
    private static double age(){var mc=Minecraft.getInstance();return cast>0&&NativeSkillClientClock.bound(mc.player.getId(),cast)?NativeSkillClientClock.elapsedTicks(mc.player.getId(),cast,mc.getTimer().getGameTimeDeltaPartialTick(false)):-1;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;ticks++;
        if(output==null)output=mc.gameDirectory.toPath().resolve("burning-maul-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));
        if(ticks>1400)fail("paid Maul subset watchdog");
        if(mc.player.isDeadOrDying()){if(!respawn){respawn=true;mc.player.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));}return;}
        if(!configured){configured=true;mc.setScreen(null);mc.options.hideGui=true;mc.options.pauseOnLostFocus=false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);mc.player.connection.sendCommand("d2maulfull prepare");return;}
        if(ticks%20==0){long window=mc.getWindow().getWindow();GLFW.glfwShowWindow(window);GLFW.glfwRestoreWindow(window);}
        if(ready<0)return;
        if(requested<0&&ticks-ready>=40&&stableFrames>=100){requested=ticks;NetworkHandler.sendToServer(new AbilityRequestPacket(3));journal("actual_normal_super3_C2S",null);return;}
        if(cast<=0)return;
        var state=NativeRoamingSuperClient.state(mc.player);double elapsed=age();
        if(state!=null&&state.inventoryHash()==2747500760L&&state.castId()==cast){
            if(mc.getCameraEntity()==mc.player&&mc.options.getCameraType().isFirstPerson())earlyFP++;
            if(!primary&&elapsed>=65&&lateHeldFrames>0){primary=true;NetworkHandler.sendToServer(new AbilityRequestPacket(5));journal("actual_request_primary5_C2S",null);}
            if(primary&&!secondary&&elapsed>=125){secondary=true;NetworkHandler.sendToServer(new AbilityRequestPacket(6));journal("actual_request_secondary6_C2S",null);}
            mc.options.keyJump.setDown(elapsed>=190&&elapsed<193||elapsed>=230&&elapsed<233);
            if(secondary&&!airPrimary&&elapsed>=195&&!mc.player.onGround()){airPrimary=true;NetworkHandler.sendToServer(new AbilityRequestPacket(5));journal("actual_air_primary5_C2S",null);}
            if(airPrimary&&!airSecondary&&elapsed>=235&&!mc.player.onGround()){airSecondary=true;NetworkHandler.sendToServer(new AbilityRequestPacket(6));journal("actual_air_secondary6_C2S",null);}
        }else if(primary&&secondary&&airPrimary&&airSecondary&&elapsed>250){
            mc.options.keyJump.setDown(false);
            if(lastDraw>=ticks-1){quiet=-1;return;}if(quiet<0)quiet=ticks;
            if(ticks-quiet>=20){
                if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2maulfull check");return;}
                if(!checkAck)return;
                for(int action:new int[]{182,183,184,185})if(!ATTACK_WINDOWS.getOrDefault(action,Set.of()).containsAll(Set.of(0,1,2)))fail("Actual Maul attack early/mid/late frames missing "+action);
                if(!waveSeen||!waveMovingSeen||!waveStoppedSeen||!terminalSeen||!terminalTailSeen||!GPU_TAGS.containsAll(Set.of("80C33EDA","80C33085","80C33086","80C338DF"))||!CPU_TAGS.contains("80C338E3")||!RASTER_TAGS.contains("80C33087")||!"source_tail_retired".equals(NativeBurningMaulPresentation.diagnosticRetirement(new NativeSolarGrenadeOwner.Identity(mc.player.getId(),cast))))fail("Actual wave/terminal source retirement incomplete; born="+waveSeen+" moving="+waveMovingSeen+" stopped="+waveStoppedSeen+" terminal="+terminalSeen+" tail="+terminalTailSeen);
                if(castArmFrames<1||heldFrames<1||lateHeldFrames<1||earlyFP!=0
                        ||!MATERIALS.containsAll(Set.of("80C3B38E","80C3B38B"))||MATERIALS.contains("80C3B38F")
                        ||!CPU_TAGS.containsAll(Set.of("80D918A7","80D918A4"))||!RASTER_TAGS.containsAll(Set.of("80D918A6","80D918A3"))||!CPU_TAGS.containsAll(Set.of("80C3B3F7","80C3B404","80C3B407"))||!GPU_TAGS.containsAll(Set.of("80C32DDB","80C32DDC","80C32DE1"))||!SPIN_SCENES.containsAll(Set.of(182,184))||CONTACT_ACTIONS.size()!=4||!WINDUP_LIGHTS.containsAll(Set.of(183,185))||!BODY_MATERIALS.containsAll(Set.of("80A5A8D3","80C36A7B"))||!sourceWriteSeen||!missingWorksSeen||!ACTUAL_WORK_STARTS.containsAll(EXPECTED_WORKS)
                        ||!mc.options.getCameraType().isFirstPerson())fail("actual Maul cast/held/required/source path incomplete; cpuParticleTags="+CPU_TAGS+" rasterMaterials="+RASTER_TAGS+" contacts="+CONTACT_ACTIONS+" windupLights="+WINDUP_LIGHTS+" held="+heldFrames+" late="+lateHeldFrames+" earlyFP="+earlyFP+" sourceWrite="+sourceWriteSeen+" missingRequired="+missingWorksSeen+" startedRoot="+ACTUAL_WORK_STARTS);
                if(NativeBurningMaulDistortionDiagnostic.enabled()){
                    NativeBurningMaulDistortionDiagnostic.finishWrites();
                    var pixels=NativeBurningMaulDistortionDiagnostic.diagnosticSamples(mc.player.getId(),cast);
                    if(pixels.stream().noneMatch(r->r.get("actual_changed_decoded_signed_displacement_pixels").getAsInt()>0))fail("Maul C36A7B actual single-draw signed displacement contribution not observed");
                    for(var sample:pixels)for(String path:List.of("actual_before_channels_png","actual_after_channels_png","actual_signed_delta_png"))
                        if(!Files.isRegularFile(Path.of(sample.get(path).getAsString())))fail("Missing actual Maul distortion PNG");
                    var row=new JsonObject();row.add("actual_same_cast_target_pixel_samples",new Gson().toJsonTree(pixels));journal("actual_Work30_distortion_contribution_checked",row);
                }
                capture("quiet20");finishImages();var result=new JsonObject();result.addProperty("implemented_subset_pass",true);
                result.addProperty("whole_skill_complete",false);result.addProperty("visual_acceptance",false);
                result.addProperty("missing_required_held_material","80C3B38F:96B4D901 native live writer");
                result.addProperty("four_selected_original_attack_routes_verified",true);result.addProperty("native_whole_attack_runtime_restored",false);
                result.addProperty("actual_source_wave_moving_and_stopped",waveSeen&&waveMovingSeen&&waveStoppedSeen);result.addProperty("actual_terminal_W29_and_original_CPU_tail_seen",terminalSeen&&terminalTailSeen);result.addProperty("cast_arm_frames",castArmFrames);
                result.add("actual_spin_surrounding_scenes",new Gson().toJsonTree(SPIN_SCENES));
                result.add("actual_windup_source_lights",new Gson().toJsonTree(WINDUP_LIGHTS));
                result.add("actual_contact_source_actions",new Gson().toJsonTree(CONTACT_ACTIONS));
                result.add("actual_complete_request_action_windows",new Gson().toJsonTree(ATTACK_WINDOWS));
                result.addProperty("attack_control_policy","SOURCE_6629_ZERO_NONZERO_WITH_MC_ACTUAL_UPWARD_CONTACT_HOST_NO_NATIVE_SLOPE_ENUM_GUESSED");
                result.addProperty("actual_Work3_tick_write_seen",sourceWriteSeen);result.addProperty("required_W32_W33_withheld_seen",missingWorksSeen);
                result.add("actual_original_Work4_starts",new Gson().toJsonTree(ACTUAL_WORK_STARTS));
                result.addProperty("held_frames",heldFrames);result.addProperty("late_held_frames",lateHeldFrames);result.addProperty("early_FP_frames",earlyFP);
                result.add("actual_raster_materials",new Gson().toJsonTree(MATERIALS));journal("DEVELOPMENT_IMPLEMENTED_SUBSET_PASS_WHOLE_SKILL_INCOMPLETE",result);
                done=true;mc.options.hideGui=false;mc.stop();
            }
        }
    }
    /** Development side view of the actual same paid wave and air spin. The
     * grounded spin retains the normal owner camera for comparison. */
    @SubscribeEvent public static void pre(RenderFrameEvent.Pre event){if(!ENABLED||done||cast<=0)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        var state=NativeRoamingSuperClient.state(mc.player);double elapsed=age();boolean side=state!=null&&state.castId()==cast&&(elapsed>=135&&elapsed<175||elapsed>=195&&elapsed<218);
        if(!side){if(observing){mc.setCameraEntity(mc.player);mc.options.setCameraType(state==null?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_BACK);observing=false;}return;}
        var look=mc.player.position().add(0,.8,0);
        for(var scene:NativeBurningMaulPresentation.diagnosticCasts())if(scene.id.owner()==mc.player.getId()&&scene.id.cast()==cast)for(var phase:scene.phases)if(phase.wave!=null&&!phase.wave.stopped()){
            var pose=phase.wave.pose();look=scene.space.positionToMc(new net.minecraft.world.phys.Vec3(pose.positionScale()[0],pose.positionScale()[1],pose.positionScale()[2])).add(0,.5,0);
        }
        var eye=look.add(4,2.5,-5);if(observer==null)observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,eye.x,eye.y,eye.z);
        var delta=look.subtract(eye);float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)),pitch=(float)Math.toDegrees(Math.atan2(-delta.y,delta.horizontalDistance()));
        observer.setPos(eye.x,eye.y-observer.getEyeHeight(),eye.z);observer.setYRot(yaw);observer.yRotO=yaw;observer.setYHeadRot(yaw);observer.yHeadRotO=yaw;observer.setXRot(pitch);observer.xRotO=pitch;observer.setOldPosAndRot();mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);observing=true;
    }
    @SubscribeEvent public static void post(RenderFrameEvent.Post event){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||output==null)return;
        var target=mc.getMainRenderTarget();if(target.width<640||target.height<360||GLFW.glfwGetWindowAttrib(mc.getWindow().getWindow(),GLFW.GLFW_ICONIFIED)!=0){stableFrames=0;return;}stableFrames++;
        if(cast<=0)return;
        for(var sample:NativeBurningMaulDistortionDiagnostic.diagnosticSamples(mc.player.getId(),cast))if(DISTORTION_FRAMES.add(sample.get("frame").getAsLong())){
            if(sample.get("pose_frame").getAsLong()==GuardianPoseSockets.frame())sample.addProperty("actual_completed_scene_same_frame_png",capture("actual_distortion_context_"+sample.get("frame").getAsLong()));
            journal("actual_Work30_single_draw_RGBA8_signed_target",sample);
        }
        double elapsed=age();var motion=GuardianActionClient.motionFrame(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
        for(var scene:NativeBurningMaulPresentation.diagnosticCasts())if(scene.id.owner()==mc.player.getId()&&scene.id.cast()==cast){
            var parameter=scene.parameters.diagnostic();
            if(!sourceWriteSeen&&Boolean.TRUE.equals(parameter.get("available"))&&((Number)parameter.get("actual_tick_writes")).longValue()>0){var actual=scene.parameters.rows();if(actual.size()!=1||actual.getFirst().name()!=0x4F66E0DD||actual.getFirst().value().xBits()!=0||actual.getFirst().value().yBits()!=0||actual.getFirst().value().zBits()!=0||actual.getFirst().value().wBits()!=0)fail("actual Work3 source bit pattern differs");sourceWriteSeen=true;var row=new JsonObject();row.add("actual_parameter_state",new Gson().toJsonTree(parameter));journal("actual_Work3_root_write",row);}
            if(!missingWorksSeen&&scene.phases.stream().anyMatch(p->p.rejectedWorks.keySet().containsAll(Set.of(32,33)))){missingWorksSeen=true;var row=new JsonObject();row.add("actual_required_input_rejections",new Gson().toJsonTree(scene.phases.stream().map(p->p.rejectedWorks).toList()));journal("missing_inputs_withheld_individually",row);}
            boolean changed=false;for(var phase:scene.phases)if(phase.sequence==0x80C3B374)for(var work:phase.callbacks.keySet())if(EXPECTED_WORKS.contains(work))changed|=ACTUAL_WORK_STARTS.add(work);
            for(var phase:scene.phases)if((phase.sequence==0x80C3B408||phase.sequence==0x80C3B4A1)&&scene.simulationTime-phase.born>.2&&!SPIN_SCENES.contains(phase.sourceAction)){
                var expected=phase.sequence==0x80C3B408?Set.of(6,7,8,9,10,11,12,13,14):Set.of(7,8,9,10,11,12,13,14,15);
                if(!phase.callbacks.keySet().containsAll(expected)){
                    if(SHOTS.add("spin_pending_"+phase.sourceAction)){var wait=new JsonObject();wait.addProperty("action",phase.sourceAction);wait.addProperty("phase_age",scene.simulationTime-phase.born);wait.addProperty("actual_body_action",GuardianActionClient.actionKind(mc.player));wait.addProperty("actual_body_instance",GuardianActionClient.actionInstance(mc.player));wait.addProperty("source_attack",phase.sourceAttack);wait.add("pending_actual_sockets",new Gson().toJsonTree(phase.pending.keySet()));journal("spin_waiting_actual_same_attack_body_socket",wait);}continue;
                }
                SPIN_SCENES.add(phase.sourceAction);
                var row=new JsonObject();row.addProperty("action",phase.sourceAction);row.addProperty("phase_age_seconds",scene.simulationTime-phase.born);row.addProperty("source_attack",phase.sourceAttack);row.addProperty("image",capture("actual_spin_surrounding_fx_"+phase.sourceAction));journal("actual_spin_nine_source_layers_same_paid_attack",row);
            }
            for(var phase:scene.phases)if(phase.sequence==0x80C3B41E&&phase.wave!=null){
                var sample=phase.wave.at();double sourceAge=scene.simulationTime-phase.born;
                if(!waveSeen){waveSeen=true;var row=new JsonObject();row.add("actual_authority_sample",new Gson().toJsonTree(sample));row.addProperty("phase_born_seconds",phase.born);row.addProperty("image",capture("actual_wave_source_born"));journal("actual_Work2_moving_wave_phase",row);}
                if(!waveMovingSeen&&sourceAge>.2&&!phase.wave.stopped()){
                    var pose=phase.wave.pose();var world=scene.space.positionToMc(new net.minecraft.world.phys.Vec3(pose.positionScale()[0],pose.positionScale()[1],pose.positionScale()[2]));
                    var moving=phase.channels().query(0x414428AF).orElseThrow();if(moving.xBits()!=Float.floatToRawIntBits(1000f))fail("Actual source moving getter was normalized or lost");
                    waveMovingSeen=true;var row=new JsonObject();row.addProperty("source_age_seconds",sourceAge);row.add("actual_world_position",new Gson().toJsonTree(world));row.add("actual_authority_sample",new Gson().toJsonTree(sample));row.addProperty("image",capture("actual_wave_advancing_position"));journal("actual_wave_source_position_and_1000_getter",row);
                }
                if(!waveStoppedSeen&&phase.wave.stopped()){waveStoppedSeen=true;var moving=phase.channels().query(0x414428AF).orElseThrow();if(moving.xBits()!=0)fail("Stopped wave source getter must preserve authored zero stopfade");var row=new JsonObject();row.add("actual_stop",new Gson().toJsonTree(sample));journal("actual_wave_stopped_head_preserves_original_tails",row);}
            }
            for(var phase:scene.phases)if(phase.sequence==0x80C3B48B&&phase.sourceAction==185){
                if(!phase.callbacks.keySet().equals(Set.of(28,29,30,31)))fail("Terminal original G15 particle callbacks differ "+phase.callbacks.keySet());
                if(!terminalSeen){terminalSeen=true;var row=new JsonObject();row.addProperty("source_attack",phase.sourceAttack);row.addProperty("source_age_seconds",scene.simulationTime-phase.born);row.addProperty("image",capture("actual_terminal_G15_particles"));row.add("actual_works",new Gson().toJsonTree(phase.callbacks.keySet()));journal("actual_terminal_G15_four_particle_works",row);}
                for(var item:scene.batch.collect(0))if(item.source().tag().equals("80C32090")){
                    long tail=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(5.05f);
                    if(item.effect().remainingClock78!=tail)fail("Terminal original CPU tail bound changed");
                    if(!terminalTailSeen&&(item.effect().flagsAC&1)==0&&item.effect().restartClock80>scene.sourceNow()){
                        terminalTailSeen=true;var row=new JsonObject();row.addProperty("source_age_seconds",scene.simulationTime-phase.born);row.addProperty("actual_tail_source_ticks",item.effect().remainingClock78);row.addProperty("actual_tail_due",item.effect().restartClock80);row.addProperty("actual_source_now",scene.sourceNow());journal("actual_terminal_stopped_emitter_retains_CPU_5_05_tail",row);
                    }
                }
            }
            for(var phase:scene.phases)if((phase.sequence==0x80C3B40E||phase.sequence==0x80C3B4A2)&&!WINDUP_LIGHTS.contains(phase.sourceAction)){
                var lights=new ArrayList<NativeSolarMcLightFrame.Input>();
                phase.auxiliary.lights(lights);
                if(lights.isEmpty())continue;
                WINDUP_LIGHTS.add(phase.sourceAction);
                var row=new JsonObject();row.addProperty("action",phase.sourceAction);row.addProperty("source_attack",phase.sourceAttack);row.addProperty("source_sequence",String.format("%08X",phase.sequence));row.addProperty("phase_age_seconds",scene.simulationTime-phase.born);row.addProperty("image",capture("actual_windup_light_"+phase.sourceAction));journal("actual_source_windup_light_with_matching_paid_body_socket",row);
            }
            for(var phase:scene.phases)if(phase.sequence==0x80D918A8&&phase.callbacks.keySet().containsAll(Set.of(0,1))){
                int action=phase.sourceAction;
                if(action<182||action>185)fail("Contact phase has no actual source action");
                if(CONTACT_ACTIONS.add(action)){var row=new JsonObject();row.addProperty("action",action);row.addProperty("contact_source", "80D9087A/80D918A8");row.addProperty("phase_age_seconds",scene.simulationTime-phase.born);row.addProperty("image",capture("actual_contact_"+action));journal("actual_selected_contact_two_source_Works",row);}
            }
            if(changed){var row=new JsonObject();row.add("actual_original_Work4_start_indices",new Gson().toJsonTree(ACTUAL_WORK_STARTS));row.add("still_pending",new Gson().toJsonTree(scene.phases.stream().flatMap(p->p.pending.keySet().stream()).toList()));journal("actual_source_work_and_socket_admission",row);}
        }
        if(motion!=null&&motion.definition().action()==119&&motion.sample().active()&&motion.sample().weight()>0)castArmFrames++;
        var draws=NativeSkillHeldSourceCapture.diagnosticDraws().stream().filter(d->d.held().ownerId()==mc.player.getId()&&d.held().inventoryHash()==2747500760L
            &&d.held().cast()==cast&&d.held().frame()==GuardianPoseSockets.frame()&&d.model().equals("80C3B392")&&d.submittedPasses()>0).toList();
        if(motion!=null&&motion.definition().action()>=182&&motion.definition().action()<=185&&motion.sample().active()&&motion.sample().weight()>0&&!draws.isEmpty()){
            int action=motion.definition().action();float actionAge=GuardianActionClient.actionTime(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
            var attackBindings=NativeSkillMeshAssets.bindings().stream().filter(b->b.action()==action&&b.inventoryHash()==2747500760L&&b.view()==NativeSkillMeshAssets.View.TP).toList();
            if(attackBindings.size()!=1||!attackBindings.getFirst().bodyClip().equals(motion.definition().clip())
                ||draws.stream().anyMatch(d->d.held().actionKind()!=action||Math.abs(d.held().sourceTime()-motion.sample().time())>.1f))
                fail("Maul attack held capture must use its own matching source curve and actual body clock");
            int duration=switch(action){case 182->16;case 183->17;case 184->40;default->47;};
            int window=Math.min(2,(int)(actionAge/duration*3));
            if(ATTACK_WINDOWS.computeIfAbsent(action,k->new TreeSet<>()).add(window)){
                var row=new JsonObject();row.addProperty("action",action);row.addProperty("action_age_ticks",actionAge);row.addProperty("window",window);
                row.addProperty("action_identity",GuardianActionClient.actionInstance(mc.player));row.addProperty("parent",cast);
                row.addProperty("actual_attack_socket_body",attackBindings.getFirst().bodyClip());
                row.addProperty("actual_attack_socket_time",draws.getFirst().held().sourceTime());
                row.addProperty("image",capture("actual_request_"+action+"_window_"+window));
                row.add("same_frame_held",new Gson().toJsonTree(draws.stream().map(d->Map.of("frame",d.held().frame(),"action",d.held().actionKind(),"parent",d.held().cast(),"passes",d.submittedPasses(),"transparent",d.transparent())).toList()));
                journal("actual_paid_attack_body_and_held",row);
            }
        }
        if(!draws.isEmpty()){lastDraw=ticks;heldFrames++;if(elapsed>=45)lateHeldFrames++;}
        for(var receipt:NativeSolarMcRenderer.particleReceipts())if(receipt.cast().owner()==mc.player.getId()&&receipt.cast().cast()==cast){
            if(receipt.rasterDraws()>0)lastDraw=ticks;
            boolean changed=CPU_TAGS.addAll(receipt.cpuTags());changed|=GPU_TAGS.addAll(receipt.gpuTags());changed|=RASTER_TAGS.addAll(receipt.rasterTags());
            if(changed){var row=new JsonObject();row.add("actual_same_cast_particle_receipt",new Gson().toJsonTree(receipt));journal("actual_source_stages_first_seen",row);}
        }
        var frame=NativeSolarFrameReceipt.latest();
        if(frame!=null&&frame.serial()!=lastReceipt){lastReceipt=frame.serial();for(var submission:frame.submissions())if(submission.stage().equals("Raster")){
            if(submission.domain().equals("native_skill_held_world"))MATERIALS.add(submission.material());
            if(submission.domain().startsWith("burning_maul_body_")){BODY_MATERIALS.add(submission.material());
                if(SHOTS.add("body_"+submission.material())){var row=new JsonObject();row.addProperty("image",capture("actual_body_"+submission.material()));row.add("actual_source_submission",new Gson().toJsonTree(submission));journal("actual_body_material_same_frame",row);}}
        }}
        if(!draws.isEmpty()&&draws.stream().anyMatch(d->d.transparent())&&draws.stream().anyMatch(d->!d.transparent())){
            String label=elapsed<26?"cast_held":elapsed>=45&&elapsed<65?"sustained_held":elapsed>=110&&elapsed<150?"after_MC_secondary":null;
            if(label!=null&&SHOTS.add(label)){String image=capture(label);var row=new JsonObject();row.addProperty("image",image);
                var submissions=new JsonArray();for(var draw:draws){var h=draw.held();var submission=new JsonObject();submission.addProperty("owner",h.ownerId());submission.addProperty("inventory",h.inventoryHash());submission.addProperty("cast",h.cast());submission.addProperty("frame",h.frame());submission.addProperty("sourceTime",h.sourceTime());submission.addProperty("view",h.view().name());submission.addProperty("model",draw.model());submission.addProperty("passes",draw.submittedPasses());submission.addProperty("transparent",draw.transparent());submissions.add(submission);}
                row.add("actual_held_submissions",submissions);row.addProperty("source_age_ticks",elapsed);journal("actual_same_frame_cast_and_held",row);}
        }
    }
    private static String capture(String label){var mc=Minecraft.getInstance();String name=label+"_actual_age_"+String.format(Locale.ROOT,"%.3f",age())+"_frame_"+GuardianPoseSockets.frame()+".png";
        try{Files.createDirectories(output);var image=Screenshot.takeScreenshot(mc.getMainRenderTarget());if(image.getWidth()<640||image.getHeight()<360){image.close();throw new IllegalStateException("Invalid actual framebuffer");}
            WRITES.add(java.util.concurrent.CompletableFuture.runAsync(()->{try(image){image.writeToFile(output.resolve(name));}catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}}));return name;
        }catch(Exception e){throw new IllegalStateException(e);}}
    private static void finishImages(){NativeBurningMaulDistortionDiagnostic.finishWrites();for(var write:WRITES)write.join();WRITES.clear();}
    private static void journal(String event,JsonObject evidence){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();
        row.addProperty("event",event);row.addProperty("cast",cast);row.addProperty("actual_server_start",start);row.addProperty("client_tick_ordinal",ticks);
        row.addProperty("source_age_ticks",mc.player==null?-1:age());row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());
        row.addProperty("camera",mc.options.getCameraType().name());row.addProperty("development_side_observer",observing);if(evidence!=null)row.add("evidence",evidence);
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception e){throw new IllegalStateException(e);}}
    private static void fail(String text){finishImages();journal("FAIL:"+text,null);done=true;Minecraft.getInstance().stop();throw new IllegalStateException(text);}
    private NativeBurningMaulFullClientHarness(){}
}
