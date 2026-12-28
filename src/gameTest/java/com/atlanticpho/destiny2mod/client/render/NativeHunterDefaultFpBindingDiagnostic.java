package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

/** Same-cast, same-frame delivery of the two newly selected source FP routes.
 * Draw evidence is kept separate from the actual PNG for visual review. */
final class NativeHunterDefaultFpBindingDiagnostic {
    private record Key(long cast,long hash,NativeSkillMeshAssets.View view){}
    private static final Map<Key,Integer> COMPLETE=new LinkedHashMap<>();
    private static final Map<Key,Long> LAST=new LinkedHashMap<>();
    private static final Set<Key> MID_PICTURED=new HashSet<>();
    private static final Set<Key> LATE_PICTURED=new HashSet<>();
    private static final Map<Key,List<java.util.concurrent.CompletableFuture<Void>>> PNG_WRITES=new HashMap<>();
    static void observe(long expectedCast,long hash,boolean firstPerson,NativeSolarFrameReceipt.Frame frame,Path output){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||output==null||frame==null)return;
        int expectedAction=hash==4016776973L?179:hash==4016776974L?180:0;if(expectedAction==0)return;
        int kind=GuardianActionClient.actionKind(mc.player);long cast=GuardianActionClient.actionInstance(mc.player),poseFrame=GuardianPoseSockets.frame();
        if(kind!=expectedAction||cast<=0||expectedCast>0&&cast!=expectedCast)return;
        var view=firstPerson?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP;var key=new Key(cast,hash,view);
        if(LAST.getOrDefault(key,-1L)==poseFrame)return;LAST.put(key,poseFrame);
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false),age=GuardianActionClient.actionTime(mc.player,partial);
        var motion=GuardianActionClient.motionFrame(mc.player,partial);var fp=NativeGuardianFPAssets.get(kind);
        var socket=GuardianPoseSockets.current(mc.player,firstPerson?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_HAND);
        String model="80C33BD4",material="80C33BD1";
        var draws=NativeSkillHeldSourceCapture.diagnosticDraws().stream().filter(d->d.model().equals(model)&&d.submittedPasses()>0
            &&d.held().ownerId()==mc.player.getId()&&d.held().inventoryHash()==hash&&d.held().cast()==cast&&d.held().actionKind()==kind
            &&d.held().view()==view&&d.held().frame()==poseFrame&&d.held().level()==mc.level).toList();
        String domain=firstPerson?"native_skill_held_first_person":"native_skill_held_world";
        var submissions=frame.submissions().stream().filter(d->d.domain().equals(domain)&&d.stage().equals("Raster")&&d.commands()>0).toList();
        var materials=submissions.stream().map(NativeSolarFrameReceipt.Submission::material).collect(java.util.stream.Collectors.toSet());
        boolean sourcePose=age>=0&&age<18&&motion!=null&&motion.definition().action()==kind&&motion.definition().clip().equals("native_245048_snare_a80a")
            &&motion.sample().active()&&motion.sample().weight()>0&&motion.definition().includesBone("rightArm")
            &&fp!=null&&fp.sourceClip().equals("80A8A5A3")&&fp.end()==18;
        boolean actualView=firstPerson?mc.getCameraEntity()==mc.player&&mc.options.getCameraType().isFirstPerson():mc.getCameraEntity()!=mc.player;
        boolean delivered=sourcePose&&age<Objects.requireNonNull(com.atlanticpho.destiny2mod.ability.NativeMeleeGameplay.profile(hash)).releaseTick()
            &&draws.stream().allMatch(d->Math.abs(d.held().sourceTime()-age)<.05f)
            &&actualView&&socket.isPresent()&&socket.get().frame()==poseFrame
            &&draws.stream().anyMatch(d->!d.transparent()&&d.submittedPasses()==1)
            &&draws.stream().noneMatch(d->d.transparent()&&d.submittedPasses()>0)
            &&materials.contains(material)&&java.util.Collections.disjoint(materials,Set.of("80C33F24","80C37818","80C3722D"));
        var row=new JsonObject();row.addProperty("actual_cast",cast);row.addProperty("actual_inventory_hash",hash);row.addProperty("actual_action",kind);
        row.addProperty("actual_pose_frame",poseFrame);row.addProperty("actual_receipt_serial",frame.serial());row.addProperty("actual_game_tick",mc.level.getGameTime());
        row.addProperty("actual_action_age_ticks",age);row.addProperty("actual_FP_source_clip",fp==null?null:fp.sourceClip());row.addProperty("actual_view",view.name());
        row.addProperty("actual_accepted_body_clip",motion==null?null:motion.definition().clip());row.addProperty("actual_same_frame_right_hand_socket",socket.isPresent()&&socket.get().frame()==poseFrame);
        row.addProperty("actual_body_has_elbow_joint",GuardianActionClient.castJoint(mc.player,"rightArm",partial)!=null);
        row.addProperty("held_source_ready",NativeHunterSolarKnifeHeldSource.ready(mc.player.getId(),cast));
        row.addProperty("actual_release_received",com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient.releaseReceived(mc.player,hash));
        row.addProperty("actual_release_effective_hidden",com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient.released(mc.player,hash));
        var clock=NativeHunterDefaultClockDiagnostic.observe(mc.player,cast,hash,partial);if(clock!=null)row.add("actual_forced_clock_case",clock);
        row.add("loaded_item_bindings",new Gson().toJsonTree(NativeSkillMeshAssets.bindings().stream().filter(b->b.inventoryHash()==hash).map(b->b.view()+"/"+b.action()+"/"+b.bodyClip()).toList()));
        row.add("actual_captured_held",new Gson().toJsonTree(NativeSkillHeldSourceCapture.current(view).stream().map(h->h.ownerId()+"/"+h.cast()+"/"+h.actionKind()+"/"+h.frame()).toList()));
        row.addProperty("actual_selected_held_source0_only_delivered",delivered);row.addProperty("original_held_stage7_exists",false);row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());
        row.addProperty("held_slot_is_MC_assignment",true);row.addProperty("native_held_factory_recovered",true);row.addProperty("native_basic_held_actor_factory_recovered",true);row.addProperty("native_FP_held_factory_context_recovered",false);row.addProperty("native_held_locator_selection_recovered",false);row.addProperty("native_FP_locator_selection_recovered",false);row.addProperty("visual_acceptance_passed",false);
        var actualDraws=new JsonArray();JsonObject sourceGrip=null;
        for(var draw:draws){
            var d=new JsonObject();d.addProperty("actual_held_source_time_ticks",draw.held().sourceTime());d.addProperty("model",draw.model());d.addProperty("transparent",draw.transparent());d.addProperty("submitted_passes",draw.submittedPasses());d.add("actual_captured_baseline_matrix_before_own_grip_rebase",new Gson().toJsonTree(draw.held().heldLocalBlocksToWorldRelative().get(new float[16])));
            try{var proof=NativeHunterSolarKnifeHeldSource.sourceGripEvidence(draw.held());d.add("actual_source_grip",proof);if(sourceGrip==null)sourceGrip=proof;}catch(java.io.IOException error){throw new IllegalStateException("Actual selected-item source grip proof failed",error);}
            actualDraws.add(d);
        }
        row.add("actual_source_grip",sourceGrip==null?JsonNull.INSTANCE:sourceGrip);row.add("source_grip_recovered",sourceGrip==null?JsonNull.INSTANCE:sourceGrip.get("source_grip_recovered"));
        row.add("actual_draws",actualDraws);row.add("actual_submissions",new Gson().toJsonTree(submissions));
        var geometry=NativeHunterHeldGeometryDiagnostic.latest(cast,view);
        boolean sameGeometry=geometry!=null&&geometry.get("frame").getAsLong()==poseFrame&&geometry.get("inventory_hash").getAsLong()==hash;
        row.add("same_frame_actual_opaque_geometry",sameGeometry?geometry:JsonNull.INSTANCE);
        row.addProperty("opaque_pixel_boundary","When enabled, actual GPU opaque pixels are read from this same-cast/current-frame source draw after the host depth test. CPU projected coverage, submissions and final-frame visibility are separate evidence; no pixel-count visual acceptance threshold is used.");
        try{
            Files.createDirectories(output);
            if(delivered){COMPLETE.merge(key,1,Integer::sum);
                // The initial off-screen pose is still recorded, but an early
                // synchronous readback/PNG must not consume the six-tick real
                // release window before the hand reaches its middle pose.
                if(age>=2&&(!MID_PICTURED.contains(key)||age>=4&&!LATE_PICTURED.contains(key))){
                    String name="actual_default_bound_held_"+view+"_cast_"+cast+"_action_age_"+age+"_frame_"+poseFrame+".png";
                    long readStart=System.nanoTime();
                    var image=Screenshot.takeScreenshot(mc.getMainRenderTarget());
                    {
                        long readEnd=System.nanoTime();row.addProperty("actual_takeScreenshot_nanoseconds",readEnd-readStart);
                        row.addProperty("actual_image_width",image.getWidth());row.addProperty("actual_image_height",image.getHeight());
                        if(image.getWidth()<=1||image.getHeight()<=1){image.close();throw new IllegalStateException("The actual middle-pose screenshot has a minimized render surface");}
                        row.addProperty("actual_PNG_encoding_asynchronous",true);
                        var io=new JsonObject();io.addProperty("actual_cast",cast);io.addProperty("actual_pose_frame",poseFrame);io.addProperty("actual_source_age_ticks",age);io.addProperty("actual_frame_png",name);
                        var future=java.util.concurrent.CompletableFuture.runAsync(()->{
                            long writeStart=System.nanoTime();try(image){image.writeToFile(output.resolve(name));io.addProperty("actual_PNG_write_nanoseconds",System.nanoTime()-writeStart);
                                synchronized(PNG_WRITES){Files.writeString(output.resolve("default-fp-png-io.jsonl"),io+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
                            }catch(Exception error){throw new java.util.concurrent.CompletionException(error);}
                        });
                        PNG_WRITES.computeIfAbsent(key,k->new ArrayList<>()).add(future);
                    }
                    MID_PICTURED.add(key);if(age>=4)LATE_PICTURED.add(key);row.addProperty("actual_frame_png",name);
                }
            }
            Files.writeString(output.resolve("default-fp-binding-frames.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        }catch(Exception error){throw new IllegalStateException(error);}
    }
    static void require(long cast,long hash,boolean firstPerson){
        var key=new Key(cast,hash,firstPerson?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP);
        if(COMPLETE.getOrDefault(key,0)<1||!MID_PICTURED.contains(key))throw new IllegalStateException("New default FP binding lacks same-cast current-frame action/FP clip/actual selected heldC33BD4/source0 only/no borrowed fire/socket/actual PNG at a real age in [2,release): "+key);
        for(var write:PNG_WRITES.getOrDefault(key,List.of()))write.join();
        NativeHunterDefaultClockDiagnostic.require(cast,hash);
    }
    private NativeHunterDefaultFpBindingDiagnostic(){}
}
