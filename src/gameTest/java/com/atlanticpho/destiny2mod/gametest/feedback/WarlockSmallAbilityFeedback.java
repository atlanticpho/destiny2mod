package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.gametest.GuardianFeedbackBatchFixture;
import com.atlanticpho.destiny2mod.network.GuardianJumpPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;

/** One existing-controller case: normal Warlock Blink request and repeated
 * input, observed through actual authority, cached Clip and TP skin calls.
 * No receive/sample/pose, teleport, velocity or ground-state injection. */
public final class WarlockSmallAbilityFeedback {
    private static final String CASE="warlock_blink_original_body";
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Set<String> SOURCE_BODY=Set.of("head","torso","leftArm","rightArm");
    private record Composed(GuardianActionMotion motion,long instance,GuardianMotionClips.Clip source,
                            GuardianMotionClips.Clip returned,float time,float weight,float partial,long frame){}
    private record FrameBones(GuardianMotionClips.Clip clip,Set<String> bones){}
    private static Run current;
    private static final class Run {
        final Set<String> failures=new LinkedHashSet<>();final JsonArray inputs=new JsonArray(),selections=new JsonArray(),skin=new JsonArray(),compositions=new JsonArray();
        final Map<GuardianMotionClips.Clip,Composed> composed=new IdentityHashMap<>();
        final Map<Long,FrameBones> frameBones=new LinkedHashMap<>();final Set<Long> completeFrames=new LinkedHashSet<>();
        long first=-1,jump=-1,request=-1,repeat=-1,instance,start,lastTick=Long.MIN_VALUE;
        int duration;boolean accepted,selection,retired,ready;float clockError;GuardianMotionClips.Clip clip;
    }
    public static boolean handles(String id){return CASE.equals(id);}
    public static void begin(String id){current=handles(id)?new Run():null;}
    private static void keys(Minecraft mc,boolean forward,boolean jump){
        mc.options.keyUp.setDown(forward);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keyJump.setDown(jump);mc.options.keySprint.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
    }
    private static void input(Run run,String name,long now){var row=new JsonObject();row.addProperty("input",name);row.addProperty("client_tick",now);run.inputs.add(row);}
    private static void require(Run run,boolean condition,String failure){if(!condition)run.failures.add(failure);}
    public static void tick(Minecraft mc,GuardianFeedbackBatchFixture.Snapshot server,long now){
        var run=current;if(run==null||mc.player==null||server==null||!handles(server.scenario()))return;
        keys(mc,false,false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        if(run.first<0)run.first=now;
        var witness=server.hunter();if(witness==null)return;
        if(!witness.element().equals("void")||!witness.selectedMode().equals("BLINK")||witness.movementHash()!=1237488984L){
            run.failures.add("actual_Warlock_Void_Blink_option_not_selected");return;
        }
        if(run.jump<0){
            if(now-run.first<5||now-server.tick()>3||!server.grounded()||!mc.player.onGround())return;
            mc.player.setYRot(0);mc.player.setXRot(0);keys(mc,true,true);run.jump=now;input(run,"real_ground_jump_key",now);return;
        }
        if(run.request<0){
            keys(mc,true,false);
            if(now-run.jump<2||server.grounded()||mc.player.onGround()||now-server.tick()>3)return;
            NetworkHandler.sendToServer(new GuardianJumpPacket());run.request=now;input(run,"normal_air_jump_packet_starts_Blink",now);return;
        }
        var actions=witness.acceptedAir().stream().filter(action->action.action()==42).toList();
        if(actions.size()>1)run.failures.add("repeated_input_created_second_Blink_authority_instance");
        if(!actions.isEmpty()){
            var actual=actions.getFirst();
            if(!run.accepted){run.accepted=true;run.instance=actual.instance();run.start=actual.start();run.duration=actual.duration();input(run,"actual_authority_Blink_accepted",now);}
            if(actual.instance()!=run.instance||actual.start()!=run.start||actual.duration()!=run.duration)run.failures.add("actual_Blink_authority_restarted");
            long age=now-run.start;
            if(run.repeat<0){
                if(age>=6)run.failures.add("not_covered_repeat_before_MC_release6");
                else if(age>=4){NetworkHandler.sendToServer(new GuardianJumpPacket());run.repeat=now;input(run,"normal_repeat_packet_before_MC_release6",now);}
            }
            var motion=GuardianActionClient.motion(mc.player);
            var selection=NativeWarlockBlinkMotion.snapshot(mc.player);
            if(motion!=null&&GuardianActionClient.actionInstance(mc.player)==run.instance&&NativeWarlockBlinkMotion.owns(motion.definition())){
                require(run,motion.start()==run.start&&motion.duration()==run.duration,"client_Blink_changed_accepted_server_clock");
                boolean selected=Boolean.TRUE.equals(selection.get("source_selection_executed"))
                    &&Boolean.TRUE.equals(selection.get("actual_clip_is_loaded_cache"))&&Boolean.TRUE.equals(selection.get("actual_clip_local_rig"));
                run.selection|=selected;if(!selected)run.failures.add("actual_original_Blink_selector_or_cached_Clip_missing");
                if(run.lastTick!=now&&run.selections.size()<12){run.lastTick=now;var row=JSON.toJsonTree(selection).getAsJsonObject();row.addProperty("actual_instance",run.instance);row.addProperty("client_tick",now);run.selections.add(row);}
            }
            if(age>=run.duration+5&&witness.currentAir()==null&&GuardianActionClient.actionKind(mc.player)!=42){
                run.retired=true;run.ready=true;
                require(run,witness.actualStops().stream().anyMatch(stop->stop.instance()==run.instance&&stop.start()==run.start&&stop.duration()==0&&stop.observedAge()==run.duration),"normal_same_instance_Warlock_STOP0_at_MC_deadline_missing");
                var teleports=witness.blinkTeleportRequests().stream().filter(t->t.instance()==run.instance).toList();
                require(run,teleports.size()==1&&teleports.getFirst().age()==6,"actual_vanilla_teleport_request_at_MC_release6_missing");
                require(run,!witness.earlyAirReplacement(),"same_Blink_Flight_cancelled_before_original_deadline");
                require(run,witness.acceptedThrows().isEmpty()&&witness.meleeSpendEvents()==0,"Blink_spent_unrelated_skill");
            }
        }
    }
    /** Captures the actual upperBody RETURN inside AirPose.presentation. This
     * can be a cache fill in a shadow pass; only later main skin consumption
     * counts. No presentation, composition or pose query is issued here. */
    public static void composed(Player player,GuardianMotionClips.Clip source,GuardianMotionClips.Clip returned,
        float time,float weight,float partial){
        var run=current;var mc=Minecraft.getInstance();if(run==null||player!=mc.player||returned==null)return;
        var motion=GuardianActionClient.motion(player);long instance=GuardianActionClient.actionInstance(player);
        if(motion==null||instance<=0||!NativeWarlockBlinkMotion.owns(motion.definition())||source!=motion.clip())return;
        require(run,source==GuardianMotionClips.get(NativeWarlockBlinkMotion.CLIP)&&source.localRig(),"actual_composition_did_not_read_retained_native_Blink_Clip");
        if(run.clip==null)run.clip=source;else require(run,run.clip==source,"actual_Blink_source_Clip_identity_changed");
        require(run,Float.isFinite(time)&&Float.isFinite(weight)&&Float.isFinite(partial)&&returned.localRig(),"nonfinite_actual_Blink_composition_input_or_invalid_return");
        float expected=Math.clamp(GuardianActionClient.actionTime(player,partial)/motion.duration(),0,1)*source.lastKeyTick();
        run.clockError=Math.max(run.clockError,Math.abs(expected-time));
        require(run,run.clockError<.003f,"actual_Blink_composition_source_clock_differs_from_explicit_MC_adapter");
        long frame=GuardianPoseSockets.frame();
        run.composed.put(returned,new Composed(motion,instance,source,returned,time,weight,partial,frame));
        if(run.compositions.size()<12){var row=new JsonObject();row.addProperty("actual_composition_frame",frame);row.addProperty("actual_instance",instance);
            row.addProperty("actual_source_clip_object",System.identityHashCode(source));row.addProperty("actual_returned_composed_clip_object",System.identityHashCode(returned));
            row.addProperty("actual_source_time",time);row.addProperty("actual_source_weight",weight);row.addProperty("actual_partial",partial);
            row.addProperty("composition_evaluated_in_shadow",IrisShadowPass.active());run.compositions.add(row);}
    }
    /** Called before the motion-segment gate with the actual ClipTransform
     * RETURN. Its frozen composed clip uses consumer time0/weight1; original
     * source time/weight come only from the real composition captured above. */
    public static void skinConsumed(AbstractClientPlayer player,GuardianMotionClips.Clip clip,String bone,
        TransformType type,GuardianActionPlayback.Sample sample,Vec3f result){
        var run=current;var mc=Minecraft.getInstance();
        if(run==null||run.instance<=0||player!=mc.player||mc.getCameraEntity()!=player||mc.options.getCameraType().isFirstPerson()||IrisShadowPass.active()
            ||type!=TransformType.ROTATION||!SOURCE_BODY.contains(bone)||clip==null||!sample.active()||sample.weight()<=0
            ||GuardianActionClient.actionInstance(player)!=run.instance)return;
        var actual=GuardianActionClient.motion(player);var composition=run.composed.get(clip);
        if(actual==null||composition==null||composition.instance()!=run.instance||composition.motion()!=actual
            ||composition.source()!=actual.clip()||composition.returned()!=clip||composition.weight()<=0)return;
        require(run,sample.time()==0&&sample.weight()==1,"actual_Blink_completed_pose_not_consumed_on_its_frozen_clock");
        require(run,Float.isFinite(result.getX())&&Float.isFinite(result.getY())&&Float.isFinite(result.getZ()),"nonfinite_actual_Blink_skin_return");
        long frame=GuardianPoseSockets.frame();var observed=run.frameBones.get(frame);
        if(observed==null||observed.clip()!=clip){observed=new FrameBones(clip,new HashSet<>());run.frameBones.put(frame,observed);}observed.bones().add(bone);
        if(observed.bones().containsAll(SOURCE_BODY)&&run.completeFrames.add(frame)&&run.skin.size()<12){
            var row=new JsonObject();row.addProperty("actual_frame",frame);row.addProperty("actual_instance",run.instance);
            row.addProperty("actual_source_clip_object",System.identityHashCode(composition.source()));row.addProperty("actual_composed_clip_object",System.identityHashCode(clip));
            row.addProperty("actual_composition_frame",composition.frame());row.addProperty("actual_source_time",composition.time());row.addProperty("actual_source_weight",composition.weight());
            row.addProperty("actual_consumer_time",sample.time());row.addProperty("actual_consumer_weight",sample.weight());row.add("actual_skin_calls",JSON.toJsonTree(SOURCE_BODY));
            row.add("source_upper_body_tracks",JSON.toJsonTree(SOURCE_BODY));row.addProperty("native_leg_animation_claimed",false);run.skin.add(row);
        }
    }
    public static boolean ready(){return current!=null&&current.ready;}
    public static JsonObject finish(String id){
        var row=new JsonObject();if(!handles(id)||current==null){row.addProperty("handled",false);row.add("failures",new JsonArray());return row;}
        var run=current;require(run,run.jump>=0&&run.request>=0,"not_covered_real_jump_and_normal_Blink_request");
        require(run,run.repeat>=0,"not_covered_real_repeat_before_MC_release");require(run,run.accepted&&run.duration==14,"accepted_14tick_Blink_missing");
        require(run,run.selection,"not_covered_actual_original_selector_and_Clip");require(run,run.completeFrames.size()>=2,"not_covered_two_actual_TP_skin_frames");
        require(run,run.retired,"actual_Blink_server_client_retirement_missing");
        row.addProperty("handled",true);row.addProperty("case",id);row.addProperty("actual_instance",run.instance);row.addProperty("actual_start",run.start);
        row.addProperty("actual_duration_MC_ticks",run.duration);row.addProperty("actual_complete_skin_frames",run.completeFrames.size());row.addProperty("source_clock_error",run.clockError);
        row.addProperty("required_source_skin_bones",4);row.addProperty("actual_returned_composed_clips",run.composed.size());row.add("actual_upper_body_composition_returns",run.compositions);
        row.addProperty("source_phase_clock_original",false);row.addProperty("complete_original_Blink",false);row.addProperty("visual_acceptance",false);
        row.addProperty("observer_calls_pose_sample_or_receive",false);row.add("normal_inputs",run.inputs);row.add("actual_receive_selection",run.selections);row.add("actual_TP_skin",run.skin);
        row.add("failures",JSON.toJsonTree(run.failures));var mc=Minecraft.getInstance();if(mc.player!=null)keys(mc,false,false);return row;
    }
    private WarlockSmallAbilityFeedback(){}
}
