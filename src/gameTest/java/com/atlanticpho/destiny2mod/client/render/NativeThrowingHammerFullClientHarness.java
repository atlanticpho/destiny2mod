package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Real paid melee casts and actual-age framebuffer diagnostics. No recording,
 * fake packet, free skill preview or synthetic graphics are used. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeThrowingHammerFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.throwingHammerFullHarness");
    private static final String[] CASES=switch(System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","suite")){
        case "suite"->new String[]{"ground","enemy","pickup","late","cancel","side"};
        case "scale"->new String[]{"enemy","side","pickup"};
        case "handviews"->new String[]{"enemy","heldtp"};
        default->new String[]{System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")};};
    private static int index;private static String scenario=CASES[0];private static Path output;
    private static final Set<String> CAPTURED=new HashSet<>(),MATERIALS=new TreeSet<>();
    private static final ArrayDeque<String> CAPTURES=new ArrayDeque<>();
    private static long begin=-1,ready=-1,requested=-1,cast=-1,start=-1,contact=-1,quiet=-1,lastTick=-1,lastFrame=-1,lastParticle=-1;
    private static boolean configured,aborted,pickupRequested,side,checkSent,checkAck,postReceiptSeen,complete,done;
    private static int armSamples,cpuBirths,rasterFrames;private static NativeSolarGrenadeOwner.Identity identity;
    private static long paidChatTick=-1;
    private static final JsonArray ARM_EVIDENCE=new JsonArray();
    private static ArmorStand flightObserver;private static int actualFlightFrames;
    private static ArmorStand heldObserver;private static int heldObserverStableFrames,nativeHeldFrames;
    private static Vec3 heldObserverEye;
    private static int independentHeldFrames;private static long lastHeldStateFrame=-1;
    private static String fixtureCase(){return scenario.equals("heldtp")?"enemy":scenario;}
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e){if(!ENABLED)return;var mc=Minecraft.getInstance();String text=e.getMessage().getString();
        if(text.equals("[HammerFixture] READY "+fixtureCase()))ready=mc.level.getGameTime();
        if(text.startsWith("[HammerFixture] PAID ")){var f=text.split(" ");cast=Long.parseLong(f[2]);start=Long.parseLong(f[3]);paidChatTick=mc.level.getGameTime();identity=new NativeSolarGrenadeOwner.Identity(mc.player.getId(),cast);journal("actual_paid_melee_cast_accepted");}
        if(text.equals("[HammerFixture] CHECK "+cast+" PASS")){checkAck=true;journal("server_lifecycle_damage_cover_boundary_checks_passed");}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;long now=mc.level.getGameTime();if(now==lastTick)return;lastTick=now;
        if(begin<0)begin=now;if(now-begin>1400)fail("watchdog");
        if(output==null)output=mc.gameDirectory.toPath().resolve("throwing-hammer-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(scenario);
        if(complete){if(CAPTURES.isEmpty()){journal("DEVELOPMENT_FLOW_CAPTURED_REVIEW_ACTUAL_AGE_PNG");if(index+1<CASES.length)next(now);else done=true;}return;}
        if(!configured){configured=true;mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=false;mc.setScreen(null);mc.player.connection.sendCommand("d2hammerfull "+fixtureCase());return;}
        if(ready<0||now-ready<40)return;
        if(requested<0){if(scenario.equals("heldtp")&&heldObserverStableFrames<200)return;
            if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("required real PlayerAnimator absent");aim();NetworkHandler.sendToServer(new AbilityRequestPacket(2));requested=now;journal("actual_paid_slot2_C2S_requested");return;}
        if(start>=0&&now-start<=10){aim();capture("actual_action_requested_age_"+(now-start));}
        if(scenario.equals("cancel")&&cast>0&&!aborted&&now-start>=2){aborted=true;mc.player.connection.sendCommand("d2hammerfull abort");journal("actual_pre_release_cancel_requested");}
        var live=NativeThrowingHammerPresentation.diagnosticCasts().stream().filter(c->c.id.cast()==cast).findFirst().orElse(null);
        if(live!=null){
            if(live.release!=null&&now-live.release.serverTick()<=6)capture("actual_release_requested_age_"+(now-live.release.serverTick()));
            if(live.contact!=null){if(contact<0){contact=live.contact.serverTick();journal("actual_physical_contact");}long age=now-contact;
                for(int at:new int[]{0,2,4,8,19,20,21,40,100,180,189,190,191,194,199,200,201,204,212,240,300})if(age==at)capture("contact_requested_age_"+at);
                if(scenario.equals("pickup")&&!pickupRequested&&age>=40){pickupRequested=true;mc.player.connection.sendCommand("d2hammerfull pickup_now");journal("actual_owner_walk_to_rest_point_requested");}
                if((scenario.equals("side")||scenario.equals("late"))&&!side&&age>=35){side=true;var point=live.contact.position();var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,point.x-5,point.y+1.8,point.z-4);
                    var delta=point.add(0,.7,0).subtract(observer.getEyePosition());float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)),pitch=(float)Math.toDegrees(Math.atan2(-delta.y,delta.horizontalDistance()));
                    observer.setYRot(yaw);observer.yRotO=yaw;observer.setYHeadRot(yaw);observer.yHeadRotO=yaw;observer.setXRot(pitch);observer.xRotO=pitch;observer.setOldPosAndRot();mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);journal("actual_side_view_next_to_MC_enemies_and_blocks");
                }
                if(!side&&!scenario.equals("pickup")&&age>=20){var d=live.contact.position().add(0,.3,0).subtract(mc.player.getEyePosition());mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));mc.player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
            }
        }
        if(cast>0&&live==null&&now-start>25){if(quiet<0){quiet=now;capture("actual_scope_retired");journal("actual_source_scope_retired");}
            if(now-quiet>=20&&CAPTURES.isEmpty()){
                if(!scenario.equals("cancel")){
                    if(contact<0||cpuBirths==0||rasterFrames==0||armSamples==0)fail("complete paid cast/action/physical contact/source draw evidence missing");
                    if(nativeHeldFrames==0)fail("same-cast same-frame native held opaque and flame passes with actual arm PNG missing");
                    if(scenario.equals("heldtp")&&heldObserverStableFrames<200)fail("TP observer was not actually stable for 200 render frames before the paid request");
                    if(!scenario.equals("pickup")&&!"source_tail_retired".equals(NativeThrowingHammerPresentation.diagnosticRetirement(identity)))fail("natural source tail did not retire independently of transport STOP/watchdog");
                    if(!MATERIALS.contains("80C34252")||!MATERIALS.contains("80C34254"))fail("original rigid source base/emissive pass missing");
                    if(!scenario.equals("pickup")&&!MATERIALS.containsAll(Set.of("80A5BBC3","80A5BBC6","80C34290","80C34295")))fail("selected original terminal particle layer not submitted");
                    if(!scenario.equals("pickup")&&!postReceiptSeen)fail("actual original post-particle submission receipt missing");
                    if(scenario.equals("side")&&actualFlightFrames==0)fail("actual close side view of the airborne source carrier missing");
                }
                if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2hammerfull check");return;}if(!checkAck)return;capture("quiet20");complete=true;journal("actual_paid_flow_checks_complete");
            }
        }
    }
    private static void aim(){var mc=Minecraft.getInstance();float pitch=scenario.equals("late")?-70:scenario.equals("enemy")||scenario.equals("heldtp")||scenario.equals("side")?0:35;mc.player.setYRot(0);mc.player.setXRot(pitch);mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(0,pitch,mc.player.onGround()));}
    private static void capture(String label){if(CAPTURED.add(label))CAPTURES.add(label);}
    @SubscribeEvent public static void camera(RenderFrameEvent.Pre e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        if(scenario.equals("heldtp")){
            if(!configured||ready<0)return;
            if(heldObserver==null){heldObserverEye=mc.player.position().add(-3,1.5,2);
                heldObserver=new ArmorStand(mc.level,heldObserverEye.x,heldObserverEye.y,heldObserverEye.z);
                var delta=mc.player.position().add(0,1.05,0).subtract(heldObserverEye);
                float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)),pitch=(float)Math.toDegrees(Math.atan2(-delta.y,delta.horizontalDistance()));
                heldObserver.setPos(heldObserverEye.x,heldObserverEye.y-heldObserver.getEyeHeight(),heldObserverEye.z);
                heldObserver.setYRot(yaw);heldObserver.yRotO=yaw;heldObserver.setYHeadRot(yaw);heldObserver.yHeadRotO=yaw;
                heldObserver.setXRot(pitch);heldObserver.xRotO=pitch;heldObserver.setOldPosAndRot();}
            mc.setCameraEntity(heldObserver);mc.options.setCameraType(CameraType.FIRST_PERSON);return;
        }
        if(!scenario.equals("side")||side)return;
        var live=NativeThrowingHammerPresentation.diagnosticCasts().stream().filter(c->c.id.cast()==cast).findFirst().orElse(null);if(live==null)return;
        var release=live.release!=null?live.release:live.event(ThrowingHammerLifecyclePacket.RELEASE);if(release==null)return;
        var entity=mc.level.getEntity(release.projectileId());
        if(entity instanceof GuardianSkillProjectileEntity hammer&&hammer.inventoryHash()==ThrowingHammerLifecyclePacket.INVENTORY_HASH&&!hammer.isResting()){
            positionFlightCamera(hammer.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false)),hammer.getDeltaMovement());
        }else if(flightObserver!=null&&live.contact!=null)positionFlightCamera(live.contact.position(),release.direction());
    }
    private static void positionFlightCamera(Vec3 point,Vec3 motion){var mc=Minecraft.getInstance();
        Vec3 horizontal=new Vec3(-motion.z,0,motion.x);if(horizontal.lengthSqr()<1e-8)throw new IllegalStateException("Actual side-flight direction unavailable");
        Vec3 eye=point.add(horizontal.normalize().scale(3)).add(0,.4,0);
        if(flightObserver==null)flightObserver=new ArmorStand(mc.level,eye.x,eye.y,eye.z);
        var delta=point.subtract(eye);float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)),pitch=(float)Math.toDegrees(Math.atan2(-delta.y,delta.horizontalDistance()));
        flightObserver.setPos(eye.x,eye.y-flightObserver.getEyeHeight(),eye.z);flightObserver.setYRot(yaw);flightObserver.yRotO=yaw;flightObserver.setYHeadRot(yaw);flightObserver.yHeadRotO=yaw;flightObserver.setXRot(pitch);flightObserver.xRotO=pitch;flightObserver.setOldPosAndRot();
        mc.setCameraEntity(flightObserver);mc.options.setCameraType(CameraType.FIRST_PERSON);
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!ENABLED||output==null)return;var mc=Minecraft.getInstance();
        if(scenario.equals("heldtp")&&ready>=0&&requested<0&&heldObserver!=null){
            if(mc.getCameraEntity()==heldObserver&&mc.options.getCameraType().isFirstPerson()
                    &&mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(heldObserverEye)<1e-8)heldObserverStableFrames++;
            else heldObserverStableFrames=0;
        }
        var live=NativeThrowingHammerPresentation.diagnosticCasts().stream().filter(c->c.id.cast()==cast).findFirst().orElse(null);
        independentHeldState(live);
        sampleActualActionArm(live);
        for(var receipt:NativeSolarMcRenderer.particleReceipts())if(identity!=null&&receipt.cast().equals(identity)&&receipt.frameSerial()!=lastParticle){lastParticle=receipt.frameSerial();cpuBirths+=receipt.cpuBirths();if(receipt.rasterDraws()>0)rasterFrames++;}
        var frame=NativeSolarFrameReceipt.latest();if(frame!=null&&frame.serial()!=lastFrame){lastFrame=frame.serial();for(var draw:frame.submissions())if(draw.stage().equals("Raster")&&draw.commands()>0)MATERIALS.add(draw.material());
            if(scenario.equals("side")&&mc.getCameraEntity()==flightObserver&&live!=null&&live.release!=null&&actualFlightFrames<6
                    &&frame.submissions().stream().anyMatch(d->d.material().equals("80C34252")&&d.stage().equals("Raster")&&d.commands()>0)){
                var entity=mc.level.getEntity(live.release.projectileId());
                if(entity instanceof GuardianSkillProjectileEntity hammer&&!hammer.isResting()&&hammer.getDeltaMovement().lengthSqr()>1e-8){
                    String name="actual_airborne_carrier_side_"+(++actualFlightFrames);CAPTURED.add(name);CAPTURES.addFirst(name);
                }
            }
            for(var draw:frame.submissions())if(draw.material().equals("80C34295")&&draw.commands()>0){
                if(!draw.domain().equals("post_particles")||!draw.stage().equals("Raster")||draw.colourTargets()!=1)fail("C34295 was submitted outside its reviewed original post stage");
                if(!postReceiptSeen){postReceiptSeen=true;var receipt=new JsonObject();receipt.addProperty("cast",cast);receipt.addProperty("actual_frame",frame.serial());receipt.addProperty("actual_game_tick",frame.gameTick());receipt.addProperty("actual_contact_age_ticks",contact<0?-1:frame.gameTick()-contact);
                    receipt.addProperty("domain",draw.domain());receipt.addProperty("material",draw.material());receipt.addProperty("stage",draw.stage());receipt.addProperty("colour_targets",draw.colourTargets());receipt.addProperty("commands",draw.commands());receipt.addProperty("elements",draw.elements());
                    try{Files.createDirectories(output);Files.writeString(output.resolve("post-particles.jsonl"),receipt+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception x){throw new IllegalStateException(x);}
                    if(CAPTURED.add("actual_post_particle_frame"))CAPTURES.addFirst("actual_post_particle_frame");journal("actual_post_particle_submission_recorded");
                }
            }
            if(!CAPTURES.isEmpty()){String name=CAPTURES.removeFirst()+"_actual_frame_"+lastFrame;try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name+".png"));}journal("actual_frame_png:"+name);}catch(Exception x){throw new IllegalStateException(x);}}
        }
        if(done&&CAPTURES.isEmpty())mc.stop();
    }
    /** PAID chat may reach the client after the old eight-tick sampling window.
     * Only the real, same-cast action while its authored lifetime is active can
     * supply evidence. A rendered idle hand or a one-frame cached socket cannot. */
    private static void sampleActualActionArm(NativeThrowingHammerPresentation.Cast live){
        if(live==null||start<0||identity==null)return;var mc=Minecraft.getInstance();var player=mc.player;
        if(player==null||live.owner!=player||!live.id.equals(identity))return;
        int kind=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(player);
        long actualInstance=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player);
        if(kind!=GuardianActionPacket.NATIVE_THROWING_HAMMER||actualInstance!=cast)return;
        var entry=com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.action(kind);
        if(entry==null||entry.inventoryHash()!=ThrowingHammerLifecyclePacket.INVENTORY_HASH)return;
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        float actionAge=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionTime(player,partial);
        var motion=com.atlanticpho.destiny2mod.client.GuardianActionClient.motionFrame(player,partial);
        if(actionAge<0||actionAge>=entry.duration()||motion==null||motion.definition().action()!=kind
                ||!motion.sample().active()||motion.sample().weight()<=0)return;
        var joint=com.atlanticpho.destiny2mod.client.GuardianActionClient.castJoint(player,"rightArm",partial);
        if(joint==null||!joint.isFinite())return;
        var view=player==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
        var sample=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.RIGHT_HAND);
        var phase=live.phases.stream().filter(p->p.scope==0).findFirst().orElse(null);
        if(sample.isEmpty()||sample.get().frame()!=GuardianPoseSockets.frame()||phase==null
                ||NativeThrowingHammerSockets.hand(phase).isEmpty())return;
        var actualView=view==GuardianPoseSockets.View.FIRST_PERSON?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP;
        var draws=NativeSkillHeldSourceCapture.diagnosticDraws().stream().filter(d->d.model().equals("80C34258")
            &&d.submittedPasses()>0&&d.held().ownerId()==player.getId()&&d.held().inventoryHash()==ThrowingHammerLifecyclePacket.INVENTORY_HASH
            &&d.held().cast()==cast&&d.held().actionKind()==kind&&d.held().frame()==sample.get().frame()
            &&d.held().level()==mc.level&&d.held().view()==actualView).toList();
        if(draws.stream().noneMatch(d->!d.transparent())||draws.stream().noneMatch(NativeSkillHeldSourceCapture.Draw::transparent))return;
        if(scenario.equals("heldtp")&&(actualView!=NativeSkillMeshAssets.View.TP||mc.getCameraEntity()!=heldObserver))return;
        nativeHeldFrames++;
        armSamples++;
        var row=new JsonObject();row.addProperty("actual_action_kind",kind);row.addProperty("actual_action_instance",actualInstance);
        row.addProperty("actual_action_time_ticks",actionAge);row.addProperty("actual_action_duration_ticks",entry.duration());
        row.addProperty("actual_clip",motion.definition().clip());row.addProperty("actual_clip_sample_time",motion.sample().time());
        row.addProperty("actual_clip_weight",motion.sample().weight());row.addProperty("actual_right_arm_joint",joint.toString());
        row.addProperty("actual_socket_frame",sample.get().frame());row.addProperty("actual_socket_game_time",sample.get().gameTime());
        row.addProperty("actual_socket_view",view.name());row.addProperty("actual_socket_world_position",sample.get().worldPosition().toString());
        row.addProperty("actual_client_game_tick",mc.level.getGameTime());row.addProperty("server_cast_start_tick",start);
        row.addProperty("paid_chat_arrival_client_tick",paidChatTick);row.addProperty("actual_camera_type",mc.options.getCameraType().name());
        var nativeDraws=new JsonArray();
        for(var draw:draws){var h=draw.held();var evidence=new JsonObject();evidence.addProperty("model",draw.model());
            evidence.addProperty("actual_owner",h.ownerId());evidence.addProperty("actual_cast",h.cast());
            evidence.addProperty("actual_action_kind",h.actionKind());evidence.addProperty("actual_source_time",h.sourceTime());
            evidence.addProperty("actual_pose_frame",h.frame());evidence.addProperty("actual_view",h.view().name());
            evidence.addProperty("transparent",draw.transparent());evidence.addProperty("submitted_passes",draw.submittedPasses());
            evidence.addProperty("actual_camera_origin",h.cameraOrigin().toString());
            evidence.add("actual_held_local_blocks_to_world_relative",new Gson().toJsonTree(h.heldLocalBlocksToWorldRelative().get(new float[16])));
            evidence.add("actual_projection",new Gson().toJsonTree(h.projection().get(new float[16])));nativeDraws.add(evidence);}
        row.add("actual_native_held_source_draws",nativeDraws);
        row.addProperty("actual_native_held_geometry","80C34258");row.addProperty("actual_native_held_opaque_and_transparent_same_frame",true);
        row.addProperty("held_Work5_is_explicit_MC_selection",true);
        if(armSamples==1){String name="actual_same_frame_throwing_arm_age_"+actionAge+"_socket_frame_"+sample.get().frame()+".png";
            try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name));}}
            catch(Exception x){throw new IllegalStateException(x);}row.addProperty("actual_frame_png",name);
        }
        ARM_EVIDENCE.add(row);
        if(armSamples==1)journal("actual_same_cast_action_current_frame_right_arm_and_png");
    }
    /** Independent bounded witness. Missing arm/capture/draw is data, never a
     * successful arm sample. Avoid dumping a ClientLevel through Gson. */
    private static JsonObject heldState(NativeThrowingHammerPresentation.Cast live){
        var mc=Minecraft.getInstance();var row=new JsonObject();long poseFrame=GuardianPoseSockets.frame();
        row.addProperty("actual_pose_frame",poseFrame);row.addProperty("actual_game_tick",mc.level.getGameTime());
        row.addProperty("cast",cast);row.addProperty("actual_owner",mc.player.getId());
        row.addProperty("actual_action_kind",com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(mc.player));
        row.addProperty("actual_action_instance",com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(mc.player));
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        row.addProperty("actual_action_time_ticks",com.atlanticpho.destiny2mod.client.GuardianActionClient.actionTime(mc.player,partial));
        row.addProperty("actual_camera_type",mc.options.getCameraType().name());row.addProperty("actual_camera_entity",mc.getCameraEntity()==null?-1:mc.getCameraEntity().getId());
        row.addProperty("actual_camera_is_owner",mc.getCameraEntity()==mc.player);row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());
        row.addProperty("actual_release_receipt_hides_prop",com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient.released(mc.player,ThrowingHammerLifecyclePacket.INVENTORY_HASH));
        row.addProperty("actual_native_held_ready",cast>0&&NativeThrowingHammerHeldSource.ready(mc.player.getId(),cast));
        row.addProperty("actual_cast_present",live!=null);
        if(live!=null){row.addProperty("actual_simulation_seconds",live.simulationTime);row.addProperty("actual_release_packet_present",live.release!=null);
            if(live.release!=null){row.addProperty("actual_release_server_tick",live.release.serverTick());row.addProperty("actual_simulation_minus_release_ticks",(live.simulationTime-live.release.serverTick()/20.)*20);}
            var handPhase=live.phases.stream().filter(p->p.scope==0).findFirst().orElse(null);
            row.addProperty("actual_hand_phase_present",handPhase!=null);if(handPhase!=null){row.addProperty("actual_hand_phase_stopped",handPhase.stopped);row.addProperty("actual_hand_phase_active",handPhase.timeline.active());}}
        var captured=new JsonArray();
        for(var view:NativeSkillMeshAssets.View.values())for(var held:NativeSkillHeldSourceCapture.current(view))captured.add(heldEvidence(held));
        row.add("actual_all_current_held_captures",captured);
        var submitted=new JsonArray();
        for(var draw:NativeSkillHeldSourceCapture.diagnosticDraws()){
            var evidence=heldEvidence(draw.held());evidence.addProperty("model",draw.model());evidence.addProperty("transparent",draw.transparent());evidence.addProperty("submitted_passes",draw.submittedPasses());
            evidence.addProperty("same_current_pose_frame",draw.held().frame()==poseFrame);submitted.add(evidence);}
        row.add("actual_all_native_held_draw_receipts",submitted);return row;
    }
    private static JsonObject heldEvidence(NativeSkillHeldSourceCapture.Held held){
        var row=new JsonObject();row.addProperty("actual_owner",held.ownerId());row.addProperty("inventory_hash",held.inventoryHash());
        row.addProperty("actual_cast",held.cast());row.addProperty("actual_action_kind",held.actionKind());row.addProperty("actual_source_time",held.sourceTime());
        row.addProperty("actual_pose_frame",held.frame());row.addProperty("actual_view",held.view().name());row.addProperty("actual_camera_origin",held.cameraOrigin().toString());
        row.add("actual_held_local_blocks_to_world_relative",new Gson().toJsonTree(held.heldLocalBlocksToWorldRelative().get(new float[16])));
        row.add("actual_projection",new Gson().toJsonTree(held.projection().get(new float[16])));return row;
    }
    private static void independentHeldState(NativeThrowingHammerPresentation.Cast live){
        if(requested<0||independentHeldFrames>=32)return;var mc=Minecraft.getInstance();long frame=GuardianPoseSockets.frame();
        if(frame==lastHeldStateFrame||mc.level.getGameTime()-requested>25)return;lastHeldStateFrame=frame;independentHeldFrames++;
        try{Files.createDirectories(output);Files.writeString(output.resolve("held-frames.jsonl"),heldState(live)+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(Exception x){throw new IllegalStateException(x);}
    }
    private static void next(long now){index++;scenario=CASES[index];output=null;identity=null;flightObserver=heldObserver=null;heldObserverEye=null;begin=now;ready=requested=cast=start=contact=quiet=lastParticle=paidChatTick=lastHeldStateFrame=-1;configured=aborted=pickupRequested=side=checkSent=checkAck=postReceiptSeen=complete=false;armSamples=cpuBirths=rasterFrames=actualFlightFrames=heldObserverStableFrames=nativeHeldFrames=independentHeldFrames=0;CAPTURED.clear();MATERIALS.clear();while(!ARM_EVIDENCE.isEmpty())ARM_EVIDENCE.remove(ARM_EVIDENCE.size()-1);}
    private static void journal(String event){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("event",event);row.addProperty("scenario",scenario);row.addProperty("actual_game_tick",mc.level.getGameTime());row.addProperty("cast",cast);row.addProperty("actual_action_age_ticks",start<0?-1:mc.level.getGameTime()-start);row.addProperty("actual_contact_age_ticks",contact<0?-1:mc.level.getGameTime()-contact);
        row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());row.addProperty("actual_arm_socket_samples",armSamples);row.addProperty("cpu_births",cpuBirths);row.addProperty("raster_frames",rasterFrames);row.add("submitted_raster_materials",new Gson().toJsonTree(MATERIALS));
        row.addProperty("actual_C2S_request_client_tick",requested);row.addProperty("paid_chat_arrival_client_tick",paidChatTick);
        row.addProperty("actual_native_held_source_frames",nativeHeldFrames);row.addProperty("actual_prepaid_TP_observer_stable_render_frames",heldObserverStableFrames);
        row.addProperty("actual_prepaid_TP_observer_minimum_render_frames",scenario.equals("heldtp")?200:0);row.addProperty("actual_server_fixture_case",fixtureCase());
        row.addProperty("paid_chat_arrival_age_ticks",paidChatTick<0||start<0?-1:paidChatTick-start);
        row.addProperty("actual_current_action_kind",com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(mc.player));
        row.addProperty("actual_current_action_instance",com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(mc.player));
        row.addProperty("actual_current_action_time_ticks",com.atlanticpho.destiny2mod.client.GuardianActionClient.actionTime(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false)));
        row.add("actual_current_frame_arm_evidence",ARM_EVIDENCE.deepCopy());
        row.addProperty("actual_retirement_reason",identity==null?null:NativeThrowingHammerPresentation.diagnosticRetirement(identity));
        row.addProperty("actual_post_particle_receipt_seen",postReceiptSeen);
        row.addProperty("actual_airborne_side_frames",actualFlightFrames);
        var live=NativeThrowingHammerPresentation.diagnosticCasts().stream().filter(c->c.id.cast()==cast).findFirst().orElse(null);
        row.add("actual_held_state_independent_of_arm_gate",heldState(live));
        if(live!=null){row.addProperty("source_simulation_seconds",live.simulationTime);row.addProperty("source_space_origin_MC",live.accepted.position().toString());var phases=new JsonArray();for(var phase:live.phases){var p=new JsonObject();p.addProperty("sequence",String.format("%08X",phase.sequence));p.addProperty("scope",phase.scope);p.addProperty("actual_source_age_seconds",live.simulationTime-phase.born);p.addProperty("stopped",phase.stopped);p.addProperty("timeline_active",phase.timeline.active());p.addProperty("auxiliary_released",phase.auxiliary.released());phases.add(p);}row.add("actual_source_phases",phases);row.addProperty("actual_particle_batch_empty",live.batch.empty());row.add("actual_particle_effects",new Gson().toJsonTree(live.batch.diagnosticEffects()));var events=new JsonArray();for(int phase=0;phase<=9;phase++){var packet=live.event(phase);if(packet!=null){var p=new JsonObject();p.addProperty("phase",phase);p.addProperty("server_tick",packet.serverTick());p.addProperty("actual_age_ticks",mc.level.getGameTime()-packet.serverTick());p.addProperty("position",packet.position().toString());events.add(p);}}row.add("actual_server_phases",events);}
        if(live!=null&&live.release!=null&&mc.level.getEntity(live.release.projectileId()) instanceof GuardianSkillProjectileEntity hammer){
            var point=hammer.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false));row.addProperty("actual_carrier_id",hammer.getId());row.addProperty("actual_carrier_position",point.toString());row.addProperty("actual_carrier_velocity",hammer.getDeltaMovement().toString());row.addProperty("actual_carrier_resting",hammer.isResting());row.addProperty("actual_carrier_camera_distance",mc.gameRenderer.getMainCamera().getPosition().distanceTo(point));
        }
        row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception x){throw new IllegalStateException(x);}
    }
    private static void fail(String reason){journal("FAIL:"+reason);done=true;Minecraft.getInstance().stop();throw new IllegalStateException(reason);}
    private NativeThrowingHammerFullClientHarness(){}
}
