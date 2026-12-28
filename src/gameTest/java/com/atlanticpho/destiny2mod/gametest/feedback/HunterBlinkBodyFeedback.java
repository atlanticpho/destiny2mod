package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.HunterActionRules;
import com.atlanticpho.destiny2mod.client.NativeHunterAirActionClient;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianFeedbackBatchFixture;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;

/** Two short cases owned by the one feedback controller. The fixture prepares
 * a low ceiling only; normal keys, C2S, collision and authority own the action.
 * Observers read actual composition returns and skin calls, never pose/sample. */
public final class HunterBlinkBodyFeedback {
    public static final String AIR="hunter_blink_original_body_air",LAND="hunter_blink_original_body_early_land";
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Set<String> BODY=Set.of("head","torso","leftArm","rightArm","leftLeg","rightLeg");
    private record Composition(GuardianActionMotion motion,long instance,GuardianMotionClips.Clip base,
        GuardianMotionClips.Clip source,GuardianMotionClips.Clip returned,float time,float weight,float partial,
        long frame,boolean grounded,float lowerError,int lowerChannels){}
    private record Seen(GuardianMotionClips.Clip clip,Set<String> bones){}
    private static final class Run {
        final String id;final Set<String> failures=new LinkedHashSet<>();
        final JsonArray inputs=new JsonArray(),selections=new JsonArray(),compositions=new JsonArray(),skin=new JsonArray(),contacts=new JsonArray();
        final Map<GuardianMotionClips.Clip,Composition> completed=new IdentityHashMap<>();
        final Map<Long,Seen> frames=new LinkedHashMap<>();final Set<Long> airFrames=new LinkedHashSet<>(),groundFrames=new LinkedHashSet<>();
        long first=-1,jump=-1,request=-1,instance,start,lastSelection=-1,lastGround=-1;int stableGround,duration;
        boolean selected,retired,ready,ceilingHit;float maxClockError,maxLowerError;
        Run(String id){this.id=id;}
    }
    private static Run current;
    public static boolean handles(String id){return AIR.equals(id)||LAND.equals(id);}
    public static void begin(String id){current=handles(id)?new Run(id):null;}
    private static void keys(Minecraft mc,boolean forward,boolean jump){
        mc.options.keyUp.setDown(forward);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keyJump.setDown(jump);mc.options.keySprint.setDown(false);mc.options.keyShift.setDown(false);
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
    }
    private static void input(Run r,String name,long now){var row=new JsonObject();row.addProperty("normal_input",name);row.addProperty("client_tick",now);r.inputs.add(row);}
    private static void require(Run r,boolean value,String failure){if(!value)r.failures.add(failure);}
    public static void tick(Minecraft mc,GuardianFeedbackBatchFixture.Snapshot server,long now){
        var r=current;if(r==null||mc.player==null||server==null||!r.id.equals(server.scenario()))return;
        keys(mc,false,false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);mc.setCameraEntity(mc.player);
        if(r.first<0)r.first=now;var h=server.hunter();if(h==null)return;
        if(r.jump>=0){
            boolean above=mc.player.verticalCollision&&!mc.player.verticalCollisionBelow;r.ceilingHit|=above;
            if(r.contacts.size()<48){var row=new JsonObject();row.addProperty("client_tick",now);row.addProperty("actual_grounded",mc.player.onGround());
                row.addProperty("actual_collision_above",above);row.addProperty("actual_collision_below",mc.player.verticalCollisionBelow);
                row.addProperty("actual_air_instance",NativeHunterAirActionClient.instance(mc.player));row.add("position",JSON.toJsonTree(mc.player.position()));r.contacts.add(row);}
        }
        require(r,h.element().equals("arc")&&h.selectedMode().equals("BLINK")&&h.movementHash()==95544329L,"actual_Hunter_Arc_Blink_option_missing");
        if(r.jump<0){
            if(server.tick()!=r.lastGround){r.lastGround=server.tick();r.stableGround=now-server.tick()<=2&&server.grounded()
                &&h.verticalCollisionBelow()&&mc.player.onGround()&&mc.player.verticalCollisionBelow?r.stableGround+1:0;}
            if(now-r.first<4||r.stableGround<2)return;
            mc.player.setYRot(0);mc.player.setXRot(0);keys(mc,true,true);r.jump=now;input(r,"real_ground_jump_key",now);return;
        }
        if(r.request<0){
            keys(mc,true,false);
            if(now-r.jump<2||mc.player.onGround()||server.grounded()||now-server.tick()>2)return;
            NetworkHandler.sendToServer(new GuardianJumpPacket());r.request=now;input(r,"one_normal_air_jump_C2S",now);return;
        }
        require(r,h.acceptedAir().size()<=1,"body_case_accepted_more_than_one_Blink");
        if(h.acceptedAir().isEmpty())return;var accepted=h.acceptedAir().getFirst();
        if(r.instance==0){r.instance=accepted.instance();r.start=accepted.start();r.duration=accepted.duration();input(r,"actual_server_Blink_accepted",now);}
        require(r,accepted.instance()==r.instance&&accepted.start()==r.start&&accepted.duration()==r.duration&&r.duration==14,"accepted_Blink_identity_or_clock_changed");
        var motion=NativeHunterAirActionClient.motion(mc.player);
        if(motion!=null){
            require(r,NativeHunterAirActionClient.instance(mc.player)==r.instance&&motion.start()==r.start&&motion.duration()==r.duration,"actual_client_Blink_does_not_join_server");
            var facts=NativeHunterBlinkMotion.snapshot(mc.player);
            boolean selected=Boolean.TRUE.equals(facts.get("source_selection_executed"))&&Boolean.TRUE.equals(facts.get("actual_clip_is_loaded_cache"))
                &&"80A8A6D5".equals(facts.get("source_clip"))&&NativeHunterBlinkMotion.owns(mc.player,motion.definition());
            r.selected|=selected;require(r,selected,"actual_original_Hunter_Blink_selection_or_Clip_missing");
            if(r.lastSelection!=now&&r.selections.size()<16){r.lastSelection=now;var row=JSON.toJsonTree(facts).getAsJsonObject();row.addProperty("client_tick",now);row.addProperty("actual_frame",GuardianPoseSockets.frame());r.selections.add(row);}
        }
        if(now-r.start>=HunterActionRules.BLINK_FP_TICKS+3){
            r.retired=h.currentAir()==null&&motion==null&&NativeHunterAirActionClient.blinkTime(mc.player,0)<0;
            require(r,r.retired,"actual_body_or_independent_FP_not_naturally_retired");
            require(r,h.actualStops().stream().anyMatch(s->s.instance()==r.instance&&s.start()==r.start&&s.duration()==14&&s.observedAge()==14),"same_instance_natural_14tick_marker_missing");
            r.ready=true;
        }
    }
    /** Actual six-argument upperBody RETURN. Base/result are already frozen
     * production poses: compare their stored lower channels without sampling. */
    public static void composed(Player player,GuardianMotionClips.Clip base,GuardianMotionClips.Clip source,
        GuardianMotionClips.Clip returned,float time,float weight,float partial){
        var r=current;var mc=Minecraft.getInstance();if(r==null||player!=mc.player||returned==null)return;
        var motion=NativeHunterAirActionClient.motion(player);long instance=NativeHunterAirActionClient.instance(player);
        if(motion==null||!NativeHunterBlinkMotion.owns(player,motion.definition())||source!=motion.clip()||source!=GuardianMotionClips.get(NativeHunterBlinkMotion.CLIP))return;
        require(r,returned.localRig()&&base.localRig()&&Float.isFinite(time)&&Float.isFinite(weight),"nonfinite_or_nonlocal_actual_Blink_composition");
        float expected=Math.clamp((player.level().getGameTime()-motion.start()+partial)/motion.duration(),0,1)*source.lastKeyTick();
        r.maxClockError=Math.max(r.maxClockError,Math.abs(expected-time));require(r,r.maxClockError<.003f,"actual_source_clock_differs_from_accepted_14tick_adapter");
        float error=0;int channels=0;
        for(var entry:base.tracks().entrySet()){
            String key=entry.getKey();if(!(key.startsWith("leftLeg.")||key.startsWith("rightLeg.")||key.equals("torso.position")||key.equals("torso.rotation")))continue;
            var before=entry.getValue();var after=returned.tracks().get(key);
            if(before.size()!=1||after==null||after.size()!=1){r.failures.add("actual_lower_pose_was_not_a_frozen_production_channel");continue;}
            var a=before.getFirst();var b=after.getFirst();channels++;
            error=Math.max(error,Math.max(Math.abs(a.x()-b.x()),Math.max(Math.abs(a.y()-b.y()),Math.abs(a.z()-b.z()))));
        }
        r.maxLowerError=Math.max(r.maxLowerError,error);require(r,channels>=6&&error<.001f,"Blink_upper_changed_actual_base_pelvis_or_leg_channels");
        long frame=GuardianPoseSockets.frame();var c=new Composition(motion,instance,base,source,returned,time,weight,partial,frame,player.onGround(),error,channels);
        r.completed.put(returned,c);
        if(r.compositions.size()<36){var row=new JsonObject();row.addProperty("actual_frame",frame);row.addProperty("actual_instance",instance);
            row.addProperty("grounded_at_real_composition",c.grounded());row.addProperty("source_time",time);row.addProperty("source_weight",weight);
            row.addProperty("source_object",System.identityHashCode(source));row.addProperty("actual_base_object",System.identityHashCode(base));
            row.addProperty("actual_completed_object",System.identityHashCode(returned));row.addProperty("lower_channels_compared",channels);row.addProperty("lower_error",error);
            row.addProperty("shadow_composition",IrisShadowPass.active());r.compositions.add(row);}
    }
    /** Called by the real Gait ClipTransform operation after it executes once. */
    public static void skinConsumed(AbstractClientPlayer player,GuardianMotionClips.Clip clip,String bone,
        TransformType type,GuardianActionPlayback.Sample sample,Vec3f result){
        var r=current;var mc=Minecraft.getInstance();if(r==null||r.instance<=0||player!=mc.player||mc.getCameraEntity()!=player
            ||mc.options.getCameraType().isFirstPerson()||IrisShadowPass.active()||type!=TransformType.ROTATION||!BODY.contains(bone))return;
        var c=r.completed.get(clip);var actual=NativeHunterAirActionClient.motion(player);
        if(c==null||actual==null||c.motion()!=actual||c.instance()!=r.instance||c.source()!=actual.clip()||c.returned()!=clip)return;
        require(r,sample.active()&&sample.time()==0&&sample.weight()==1,"actual_skin_did_not_consume_the_completed_frozen_Blink_Clip");
        require(r,Float.isFinite(result.getX())&&Float.isFinite(result.getY())&&Float.isFinite(result.getZ()),"actual_Blink_skin_return_nonfinite");
        long frame=GuardianPoseSockets.frame();var seen=r.frames.get(frame);
        if(seen==null||seen.clip()!=clip){seen=new Seen(clip,new HashSet<>());r.frames.put(frame,seen);}seen.bones().add(bone);
        if(!seen.bones().containsAll(BODY))return;
        var frames=player.onGround()?r.groundFrames:r.airFrames;if(!frames.add(frame))return;
        require(r,c.grounded()==player.onGround(),"skin_used_a_completed_pose_from_the_wrong_air_ground_branch");
        if(r.skin.size()<24){var row=new JsonObject();row.addProperty("actual_frame",frame);row.addProperty("actual_instance",r.instance);
            row.addProperty("accepted_age",player.level().getGameTime()-r.start);row.addProperty("actual_grounded",player.onGround());
            row.addProperty("actual_source_object",System.identityHashCode(c.source()));row.addProperty("actual_completed_Clip_object",System.identityHashCode(clip));
            row.addProperty("composition_frame",c.frame());row.addProperty("lower_channels_preserved",c.lowerChannels());row.addProperty("lower_error",c.lowerError());
            row.add("actual_skin_bones",JSON.toJsonTree(BODY));r.skin.add(row);}
    }
    public static boolean ready(){return current!=null&&current.ready;}
    public static JsonObject finish(String id){
        var row=new JsonObject();var r=current;if(r==null||!handles(id)||!r.id.equals(id)){row.addProperty("handled",false);row.add("failures",new JsonArray());return row;}
        require(r,r.jump>=0&&r.request>=0&&r.instance>0,"normal_jump_and_single_Blink_not_executed");
        require(r,r.selected,"actual_original_selector_not_observed");require(r,r.airFrames.size()>=2,"two_actual_air_skin_frames_missing");
        if(LAND.equals(id)){require(r,r.ceilingHit,"actual_LocalPlayer_head_collision_with_prepared_ceiling_missing");
            require(r,r.groundFrames.size()>=2,"two_actual_early_landing_ground_skin_frames_missing");}
        require(r,r.retired,"actual_natural_retirement_missing");row.addProperty("handled",true);row.addProperty("case",id);
        row.addProperty("actual_instance",r.instance);row.addProperty("actual_start",r.start);row.addProperty("accepted_duration",r.duration);
        row.addProperty("actual_air_skin_frames",r.airFrames.size());row.addProperty("actual_ground_skin_frames",r.groundFrames.size());
        row.addProperty("maximum_source_clock_error",r.maxClockError);row.addProperty("maximum_lower_channel_error",r.maxLowerError);
        row.add("normal_inputs",r.inputs);row.add("actual_selection",r.selections);row.add("actual_composition_returns",r.compositions);row.add("actual_TP_skin_calls",r.skin);
        row.add("actual_LocalPlayer_contacts",r.contacts);row.addProperty("actual_LocalPlayer_ceiling_hit",r.ceilingHit);
        row.addProperty("observer_calls_pose_sample_receive_or_movement",false);row.addProperty("ground_velocity_or_cast_injected",false);
        row.addProperty("full_native_Blink_claimed",false);row.addProperty("visual_acceptance",false);row.add("failures",JSON.toJsonTree(r.failures));
        keys(Minecraft.getInstance(),false,false);current=null;return row;
    }
    private HunterBlinkBodyFeedback(){}
}
