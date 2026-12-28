package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient;
import com.atlanticpho.destiny2mod.client.NativeBladeRootMotionClient;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.animation.NativeBladeBarrageMotion;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

/** Existing actual skin/held RETURN witnesses only. No pose, draw, release,
 * cast or input is generated here. One actual release photograph is bounded
 * across the shared batch; a written PNG does not imply visual acceptance. */
public final class NativeBladeCompletionFeedback {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final String CONTRACT="weapon.blade_current_body_contract";
    private static final Set<String> BONES=Set.of("torso","head","leftArm","rightArm","leftLeg","rightLeg");
    private static final Set<String> HINGES=Set.of("torso","leftLeg","rightLeg");
    private record Hinge(AbstractClientPlayer owner,Object level,long cast,long frame,GuardianMotionClips.Clip clip,
                         Object actualBend,String role,JsonObject track) {}
    private static final class Run {
        final String id;final JsonArray frames=new JsonArray();final List<String> failures=new ArrayList<>();
        final Map<GuardianMotionClips.Clip,Map<String,float[]>> skins=new IdentityHashMap<>();
        final Map<GuardianMotionClips.Clip,Map<String,Object>> completedSources=new IdentityHashMap<>();
        final Map<ModelPart,Hinge> hingeTracks=new IdentityHashMap<>();
        final Map<String,Hinge> renderedHinges=new TreeMap<>();
        final Map<String,JsonObject> hingeReturns=new TreeMap<>();
        final JsonArray localRoot=new JsonArray(),serverRoot=new JsonArray();
        final Set<Long> localRootTicks=new HashSet<>(),serverRootTicks=new HashSet<>();
        Map<String,Object> latestServerRoot=Map.of();
        boolean rootRaisedBeforeSalvo,localRootRetired,serverRootRetired;
        boolean localRootCollided,serverRootCollided;
        double maximumLocalRootHeightError,maximumServerRootHeightError;
        final Map<Long,JsonObject> localRootMoveArguments=new LinkedHashMap<>();
        int actualEndTravelReturns;
        final JsonObject photo=new JsonObject();final ConcurrentLinkedQueue<String> callbacks=new ConcurrentLinkedQueue<>();
        Object level;long identity,skinFrame=-1,hingeFrame=-1,lastFrame=-1;int complete,retained,released,cleanup;boolean finished;
        Run(String id){this.id=id;photo.addProperty("status","not_covered");photo.addProperty("requested",false);}
    }
    private static final Map<String,Run> RUNS=new LinkedHashMap<>();
    private static Run active;private static Path output;private static String candidate;
    public static void configure(Path directory,String sha){RUNS.clear();active=null;candidate=sha;output=directory.resolve("blade-current-body/receipt.json");}
    public static void begin(String id,long inventory){active=null;if(inventory!=375052471L)return;active=new Run(id);RUNS.put(id,active);}
    public static void server(GuardianMotionFeedbackFixture.Snapshot actual){
        var r=active;if(r==null||r.finished||actual==null||!r.id.equals(actual.id())||actual.bladeRoot().isEmpty())return;
        var state=actual.bladeRoot();r.latestServerRoot=state;
        checkRootHeight(r,state,true);
        if(Boolean.FALSE.equals(state.get("active")))r.serverRootRetired=true;
        if(state.get("actual_tick") instanceof Number tick&&r.serverRootTicks.add(tick.longValue())&&r.serverRoot.size()<64)
            r.serverRoot.add(JSON.toJsonTree(state));
    }
    /** Test-only callback from actual movement RETURN, never a re-execution. */
    public static void localMoveArgument(net.minecraft.client.player.LocalPlayer p,net.minecraft.world.phys.Vec3 original,net.minecraft.world.phys.Vec3 actual){
        var r=active;var mc=Minecraft.getInstance();if(r==null||r.finished||p!=mc.player||p.level()!=mc.level)return;
        var state=NativeBladeRootMotionClient.snapshot(p);
        if(!Boolean.TRUE.equals(state.get("active"))||!Boolean.TRUE.equals(state.get("actual_move_consumed"))
            ||!(state.get("actual_tick") instanceof Number tick)||tick.intValue()!=p.tickCount)return;
        var row=new JsonObject();row.add("original_vanilla_argument",JSON.toJsonTree(original));row.add("actual_move_argument",JSON.toJsonTree(actual));
        row.addProperty("actual_move_argument_length_sqr",actual.lengthSqr());row.addProperty("vanilla_position_write_threshold_sqr",1.0E-7);
        r.localRootMoveArguments.put(tick.longValue(),row);
    }
    /** Every actual completed local travel, before the next cursor can overwrite
     * its collision result. Frame sampling still owns skin/photos/retirement. */
    public static void localRootMoveReturned(net.minecraft.client.player.LocalPlayer p){
        var r=active;var mc=Minecraft.getInstance();if(r==null||r.finished||p!=mc.player||p.level()!=mc.level)return;
        var state=NativeBladeRootMotionClient.snapshot(p);
        if(!Boolean.TRUE.equals(state.get("actual_move_consumed"))||!(state.get("actual_tick") instanceof Number tick)||tick.intValue()!=p.tickCount)return;
        if(!(state.get("identity") instanceof Number cast)||cast.longValue()<=0
            ||!Boolean.TRUE.equals(state.get("paid_CAST_and_accepted_action_joined")))return;
        if(r.identity>0&&r.identity!=cast.longValue()){fail(r,"different_actual_cast_in_endTravel_RETURN");return;}
        checkRootHeight(r,state,false);
        if(r.localRootTicks.add(tick.longValue())&&r.localRoot.size()<64){
            var row=JSON.toJsonTree(state).getAsJsonObject();row.addProperty("observer_site","actual_NativeBladeRootMotionClient.endTravel_RETURN");
            row.addProperty("actual_owner_object",System.identityHashCode(p));row.addProperty("actual_world",p.level().dimension().location().toString());
            var argument=r.localRootMoveArguments.remove(tick.longValue());
            if(argument==null)fail(r,"actual_root_move_argument_RETURN_not_joined_to_endTravel");else row.add("actual_move_argument_RETURN",argument);
            r.localRoot.add(row);r.actualEndTravelReturns++;
        }
    }
    private static void checkRootHeight(Run r,Map<String,Object> state,boolean server){
        if(Boolean.TRUE.equals(state.get("collision"))){if(server)r.serverRootCollided=true;else r.localRootCollided=true;}
        if(!Boolean.TRUE.equals(state.get("active"))||(server?r.serverRootCollided:r.localRootCollided))return;
        if(state.get("anchor_y") instanceof Number anchor&&state.get("actual_consumed_source_height") instanceof Number height
                &&state.get("after_y") instanceof Number actual&&state.containsKey("actual_tick")){
            double error=Math.abs(actual.doubleValue()-anchor.doubleValue()-height.doubleValue());
            if(server)r.maximumServerRootHeightError=Math.max(r.maximumServerRootHeightError,error);
            else r.maximumLocalRootHeightError=Math.max(r.maximumLocalRootHeightError,error);
            if(error>1e-4)fail(r,server?"server_actual_Y_drifted_from_consumed_source_height":"local_actual_Y_drifted_from_consumed_source_height");
        }
    }
    public static void body(AbstractClientPlayer player,GuardianMotionClips.Clip clip,String bone,TransformType type,Vec3f result){
        var mc=Minecraft.getInstance();var r=active;if(r==null||r.finished||mc.player!=player||clip==null||result==null||type!=TransformType.ROTATION||!BONES.contains(bone)||IrisShadowPass.active())return;
        long frame=GuardianPoseSockets.frame();if(r.skinFrame!=frame){r.skins.clear();r.completedSources.clear();r.skinFrame=frame;}
        r.skins.computeIfAbsent(clip,k->new TreeMap<>()).put(bone,new float[]{result.getX(),result.getY(),result.getZ()});
        if(clip.tracks().containsKey(CONTRACT)){
            var source=NativeBladeBarrageMotion.snapshot(player);
            if(Boolean.TRUE.equals(source.get("consumed"))&&source.get("frame") instanceof Number f&&f.longValue()==frame
                &&source.get("actual_completed_clip") instanceof Number object&&object.intValue()==System.identityHashCode(clip))r.completedSources.put(clip,source);
        }
    }
    /** The argument is the actual sample supplied to EmoteSkinParts.track. This method
     * only reads its normal RETURN map, including the private actual Bend record. */
    public static void hingesTracked(HumanoidModel<?> model,EmoteClient.Sample sample,LivingEntity entity,float partial,Map<ModelPart,?> bends){
        var r=active;var mc=Minecraft.getInstance();if(r==null||r.finished||entity!=mc.player||!(entity instanceof AbstractClientPlayer player)
            ||!(model instanceof PlayerModel<?>)||IrisShadowPass.active())return;
        r.hingeTracks.remove(model.body);r.hingeTracks.remove(model.leftLeg);r.hingeTracks.remove(model.rightLeg);
        if(sample==null||sample.clip()==null||!sample.clip().tracks().containsKey(CONTRACT)||sample.weight()<=0
            ||GuardianActionClient.actionKind(player)!=141)return;
        long frame=GuardianPoseSockets.frame(),cast=GuardianActionClient.actionInstance(player);var source=NativeBladeBarrageMotion.snapshot(player);
        if(cast<=0||!Boolean.TRUE.equals(source.get("consumed"))||!(source.get("cast") instanceof Number c)||c.longValue()!=cast
            ||!(source.get("frame") instanceof Number f)||f.longValue()!=frame
            ||!(source.get("actual_completed_clip") instanceof Number n)||n.intValue()!=System.identityHashCode(sample.clip()))return;
        for(String role:HINGES){
            var part=role.equals("torso")?model.body:role.equals("leftLeg")?model.leftLeg:model.rightLeg;var bend=bends.get(part);if(bend==null)continue;
            try{
                if(!(member(bend,"rotation") instanceof Quaternionf rotation))continue;
                var row=new JsonObject();row.addProperty("part_role",role);row.addProperty("actual_owner",player.getId());row.addProperty("actual_identity",cast);
                row.addProperty("actual_track_frame",frame);row.addProperty("actual_part_object",System.identityHashCode(part));row.addProperty("actual_source_object",System.identityHashCode(sample.clip()));
                row.addProperty("actual_Bend_object",System.identityHashCode(bend));row.addProperty("actual_setupAnim_partial",partial);row.addProperty("actual_sample_time",sample.time());row.addProperty("actual_sample_weight",sample.weight());
                row.addProperty("actual_pivot_blocks",((Number)member(bend,"pivot")).floatValue());row.addProperty("actual_upper",(Boolean)member(bend,"upper"));
                row.add("actual_joint_xyzw",JSON.toJsonTree(new float[]{rotation.x,rotation.y,rotation.z,rotation.w}));row.addProperty("actual_track_normal_RETURN",true);row.addProperty("observer_recalled_pose_or_draw",false);
                r.hingeTracks.put(part,new Hinge(player,player.level(),cast,frame,sample.clip(),bend,role,row));
            }catch(Exception error){fail(r,"actual_Bend_record_unreadable:"+error.getClass().getSimpleName());}
        }
    }
    /** Body/leg cannot be handled by the arm-only helpers which precede BENDS.
     * A true normal RETURN with this nonempty cached mesh is the actual hinge draw. */
    public static void hingeRendered(ModelPart part,PoseStack pose,boolean returned,Object actualBend,Object actualMesh){
        var r=active;var mc=Minecraft.getInstance();if(r==null||r.finished||!returned||IrisShadowPass.active()||!part.visible||part.skipDraw)return;
        var tracked=r.hingeTracks.get(part);long frame=GuardianPoseSockets.frame();if(tracked==null||tracked.owner()!=mc.player||tracked.level()!=mc.level
            ||tracked.frame()!=frame||tracked.actualBend()!=actualBend||actualBend==null||!(actualMesh instanceof List<?> mesh)||mesh.isEmpty()
            ||GuardianActionClient.actionKind(tracked.owner())!=141||GuardianActionClient.actionInstance(tracked.owner())!=tracked.cast())return;
        if(r.hingeFrame!=frame){r.renderedHinges.clear();r.hingeReturns.clear();r.hingeFrame=frame;}
        var row=tracked.track().deepCopy();row.addProperty("actual_render_frame",frame);row.addProperty("same_actual_Bend_at_render_RETURN",true);
        row.addProperty("actual_EmoteSkinParts_render_normal_RETURN",true);row.addProperty("actual_mesh_object",System.identityHashCode(actualMesh));row.addProperty("actual_surface_quads",mesh.size());
        row.add("actual_final_ModelPart_pose_9",JSON.toJsonTree(new float[]{part.x,part.y,part.z,part.xRot,part.yRot,part.zRot,part.xScale,part.yScale,part.zScale}));
        row.add("actual_parent_pose_16",JSON.toJsonTree(pose.last().pose().get(new float[16])));row.addProperty("surface_RETURN_is_not_pixel_acceptance",true);
        r.renderedHinges.put(tracked.role(),tracked);r.hingeReturns.put(tracked.role(),row);
    }
    private static Object member(Object record,String name)throws ReflectiveOperationException{var accessor=record.getClass().getDeclaredMethod(name);accessor.setAccessible(true);return accessor.invoke(record);}
    /** The supplied rows are the existing successful two actual continuous
     * arm-surface returns, filtered by this frame/owner/action in the caller. */
    public static void frame(Minecraft mc,JsonArray actualTwoSurfaces){
        var r=active;if(r==null||r.finished||mc.player==null||mc.level==null||IrisShadowPass.active()||mc.options.getCameraType().isFirstPerson()||mc.getCameraEntity()!=mc.player)return;
        long frame=GuardianPoseSockets.frame();if(r.lastFrame==frame)return;r.lastFrame=frame;
        int action=GuardianActionClient.actionKind(mc.player);long identity=GuardianActionClient.actionInstance(mc.player);
        var root=NativeBladeRootMotionClient.snapshot(mc.player);
        if(!root.isEmpty()){
            checkRootHeight(r,root,false);
            if(Boolean.FALSE.equals(root.get("active")))r.localRootRetired=true;
            if(root.get("actual_tick") instanceof Number tick&&r.localRootTicks.add(tick.longValue())&&r.localRoot.size()<64)
                r.localRoot.add(JSON.toJsonTree(root));
            var phase=NativeBladeBarrageSalvoClient.phase(mc.player);
            if(action==141&&(phase==null||phase.highestSalvo()<0)&&Boolean.TRUE.equals(root.get("actual_move_consumed"))
                &&root.get("identity") instanceof Number cast&&cast.longValue()==identity&&root.get("anchor_y") instanceof Number anchor
                &&mc.player.getY()-anchor.doubleValue()>.1)r.rootRaisedBeforeSalvo=true;
        }
        var draws=NativeBladeBarrageSalvoClient.diagnosticDraws().stream().filter(d->d.frame()==frame&&d.owner()==mc.player.getId()&&d.identity()==identity&&d.nativeSubmittedPasses()>0&&"80CEEFD7".equals(d.sourceModel())).toList();
        if(action!=141){
            if(r.identity>0&&r.level==mc.level&&r.skinFrame==frame&&r.skins.entrySet().stream().anyMatch(e->!e.getKey().tracks().containsKey(CONTRACT)&&e.getValue().keySet().containsAll(BONES))&&NativeBladeBarrageSalvoClient.phase(mc.player)==null&&draws.isEmpty())r.cleanup++;
            return;
        }
        if(actualTwoSurfaces==null||actualTwoSurfaces.size()!=2||r.skinFrame!=frame)return;
        var selected=r.skins.entrySet().stream().filter(e->{var source=r.completedSources.get(e.getKey());return e.getKey().tracks().containsKey(CONTRACT)&&e.getValue().keySet().containsAll(BONES)
            &&source!=null&&source.get("cast") instanceof Number cast&&cast.longValue()==identity
            &&source.get("actual_completed_clip") instanceof Number n&&n.intValue()==System.identityHashCode(e.getKey())
            &&actualTwoSurfaces.asList().stream().map(JsonElement::getAsJsonObject).allMatch(row->row.has("actual_source_object")&&row.get("actual_source_object").getAsInt()==System.identityHashCode(e.getKey()));}).findFirst();
        if(selected.isEmpty())return;
        var skin=selected.get();var source=r.completedSources.get(skin.getKey());if(!skin.getKey().tracks().containsKey("leftHand.rotation")||!skin.getKey().tracks().containsKey("rightHand.rotation")){fail(r,"source_Hand_pair_lost_before_actual_skin");return;}
        if(!skin.getKey().tracks().containsKey("body.blade_pelvis_rotation")
                ||!(source.get("body_proportion_adapter") instanceof Map<?,?> adapter)
                ||!Boolean.TRUE.equals(adapter.get("hip_pivots_keep_original_pelvis_basis"))
                ||!(adapter.get("source_pelvis_bone") instanceof Number pelvis)||pelvis.intValue()!=1
                ||!(adapter.get("source_chest_bone") instanceof Number chest)||chest.intValue()!=11){
            fail(r,"actual_skin_missing_Blade_proportion_adapter_or_original_hip_basis");return;
        }
        if(r.hingeFrame!=frame||!r.renderedHinges.keySet().containsAll(HINGES)
            ||r.renderedHinges.values().stream().anyMatch(h->h.owner()!=mc.player||h.level()!=mc.level||h.cast()!=identity||h.frame()!=frame||h.clip()!=skin.getKey()))return;
        for(var values:skin.getValue().values())for(float value:values)if(!Float.isFinite(value)){fail(r,"nonfinite_actual_skin_RETURN");return;}
        if(r.identity==0){r.identity=identity;r.level=mc.level;}else if(r.identity!=identity||r.level!=mc.level){fail(r,"different_actual_cast_inside_one_case");return;}
        r.complete++;var phase=NativeBladeBarrageSalvoClient.phase(mc.player);
        boolean retained=phase!=null&&phase.highestSalvo()==0&&phase.held()&&!draws.isEmpty();
        boolean released=phase!=null&&phase.highestSalvo()==1&&!phase.held()&&draws.isEmpty();
        if(retained)r.retained++;if(released)r.released++;
        var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("tick",mc.level.getGameTime());row.addProperty("actual_action",action);row.addProperty("cast",identity);
        row.add("actual_completed_source",JSON.toJsonTree(source));row.addProperty("same_actual_completed_clip",true);row.add("actual_six_skin_rotation_RETURN",JSON.toJsonTree(skin.getValue()));row.add("actual_two_continuous_arm_surface_RETURN",actualTwoSurfaces.deepCopy());
        row.add("actual_waist_and_two_knee_surface_RETURN",JSON.toJsonTree(r.hingeReturns));row.addProperty("same_actual_completed_clip_waist_and_knees",true);
        row.add("actual_local_root_motion",JSON.toJsonTree(root));row.add("latest_actual_server_root_motion",JSON.toJsonTree(r.latestServerRoot));
        row.add("actual_local_player_position",JSON.toJsonTree(mc.player.position()));
        row.add("actual_native_fan_draw_RETURN",JSON.toJsonTree(draws));row.add("actual_received_salvo_phase",JSON.toJsonTree(phase));row.addProperty("original_Hand_pair_tracks_preserved",true);row.addProperty("observer_sampled_or_drew",false);
        if(r.frames.size()<10&&(r.complete==1||retained&&r.retained==1||released&&r.released==1))r.frames.add(row.deepCopy());
        boolean air=r.id.endsWith("_air");
        if(!r.photo.get("requested").getAsBoolean()&&(air?released:retained)
                &&source.get("time") instanceof Number t&&t.floatValue()>=(air?14:7))photograph(mc,r,row);
    }
    private static void photograph(Minecraft mc,Run r,JsonObject join){
        Path file=output.getParent().resolve(r.id.endsWith("_air")?"screenshots/blade-release-air.png":"screenshots/blade-release.png");
        r.photo.add("actual_renderer_submissions_at_photo",NativeSolarSixFxClientObserver.completedFrameForPhoto());
        r.photo.addProperty("status","requested_from_actual_frame_join");r.photo.addProperty("requested",true);r.photo.addProperty("file",file.toString());r.photo.addProperty("frame",GuardianPoseSockets.frame());r.photo.addProperty("actual_view",mc.options.getCameraType().name());r.photo.add("actual_source_skin_fan_join",join.deepCopy());r.photo.addProperty("viewport_width",mc.getMainRenderTarget().width);r.photo.addProperty("viewport_height",mc.getMainRenderTarget().height);r.photo.addProperty("visual_acceptance",false);
        try{Files.createDirectories(file.getParent());Screenshot.grab(output.getParent().toFile(),file.getFileName().toString(),mc.getMainRenderTarget(),message->{r.callbacks.add(message.getString());mc.execute(()->{try{persist();}catch(Exception error){fail(r,error.toString());}});});}
        catch(Exception error){r.photo.addProperty("status","write_request_failed");r.photo.addProperty("error",error.toString());}
    }
    public static JsonObject finish(String id){var r=RUNS.get(id);if(r==null)return new JsonObject();if(!r.finished){if(r.complete==0)fail(r,"completed_AD86_six_skin_two_arm_three_waist_knee_surface_join_missing");if(r.retained==0)fail(r,"same_frame_first_salvo_retained_fan_missing");if(r.released==0)fail(r,"same_frame_final_salvo_actual_fan_retirement_missing");if(r.cleanup==0)fail(r,"actual_post_cast_non_Blade_body_cleanup_missing");
        if(!r.rootRaisedBeforeSalvo)fail(r,"original_Z_root_not_actually_consumed_before_first_salvo");
        if(r.localRootTicks.size()<2||r.serverRootTicks.size()<2)fail(r,"same_paid_local_and_server_root_steps_missing");
        if(r.actualEndTravelReturns<2)fail(r,"actual_endTravel_RETURN_root_observer_not_installed_or_missing");
        if(!r.localRootRetired||!r.serverRootRetired)fail(r,"actual_root_adapter_did_not_retire_with_paid_action");
        r.finished=true;}try{persist();}catch(Exception error){fail(r,error.toString());}return summary(r);}
    private static JsonObject summary(Run r){var row=new JsonObject();row.addProperty("case",r.id);row.addProperty("cast",r.identity);row.addProperty("complete_body_actual_frames",r.complete);row.addProperty("actual_retained_fan_frames",r.retained);row.addProperty("actual_released_fan_frames",r.released);row.addProperty("actual_post_cast_cleanup_frames",r.cleanup);row.add("actual_joins",r.frames);row.add("failures",JSON.toJsonTree(r.failures));
        row.add("actual_local_root_steps",r.localRoot);row.add("actual_server_root_steps",r.serverRoot);
        row.addProperty("original_Z_raised_player_before_first_salvo",r.rootRaisedBeforeSalvo);row.addProperty("actual_local_root_retired",r.localRootRetired);row.addProperty("actual_server_root_retired",r.serverRootRetired);
        row.addProperty("actual_local_endTravel_RETURN_steps",r.actualEndTravelReturns);
        row.addProperty("maximum_local_free_root_height_error_blocks",r.maximumLocalRootHeightError);row.addProperty("maximum_server_free_root_height_error_blocks",r.maximumServerRootHeightError);
        var callbacks=new JsonArray();for(String value:r.callbacks)callbacks.add(value);r.photo.add("actual_write_callbacks",callbacks);try{if(r.photo.has("file")){Path file=Path.of(r.photo.get("file").getAsString());boolean written=Files.isRegularFile(file)&&Files.size(file)>0&&!callbacks.isEmpty();r.photo.addProperty("write_observed",written);if(written)r.photo.addProperty("status","written_from_actual_frame_join");}}catch(Exception error){r.photo.addProperty("write_error",error.toString());}
        row.add("photo",r.photo.deepCopy());row.addProperty("visual_acceptance",false);row.addProperty("native_release_schedule_restored",false);row.addProperty("native_root_motion_restored",false);return row;}
    private static void fail(Run r,String value){if(r.failures.size()<12&&!r.failures.contains(value))r.failures.add(value);}
    private static void persist()throws Exception{var row=new JsonObject();row.addProperty("candidate_sha256",candidate);var cases=new JsonObject();RUNS.forEach((k,v)->cases.add(k,summary(v)));row.add("cases",cases);Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(row)+"\n");}
    private NativeBladeCompletionFeedback(){}
}
