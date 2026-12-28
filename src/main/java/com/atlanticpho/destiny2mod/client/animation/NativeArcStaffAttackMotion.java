package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeArcStaffAttackSource;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

/** Each accepted attack publication has its own source-time activity. The
 * paid super identity may span several attacks and must never reset/reject it. */
public final class NativeArcStaffAttackMotion {
    private static ClientLevel world;
    private static final Map<Integer,Clock> CLOCKS=new HashMap<>();
    private static final Map<Integer,Activities> ACTIVITIES=new HashMap<>();
    private static NativeArcStaffStandingControlSampler controls;
    static void resources(NativeArcStaffStandingControlSampler prepared){clear();controls=prepared;}
    private static final class Request {
        final int action;final GuardianActionMotion motion;
        int provider; // 0 source clip, 1 completed standing/guard, 2 completed travel
        String retainedSource="source";
        java.util.function.Function<Float,NativeControlCompositor.Pose> retainedControls;
        float controlTime=Float.NaN;NativeControlCompositor.Pose controls;
        Request(int action,GuardianActionMotion motion){this.action=action;this.motion=motion;}
    }
    private static final class Activities {
        final Player owner;final long cast;
        final GuardianActivityPlayback<Request> playback=new GuardianActivityPlayback<>();
        boolean releasing;
        long switches,samples;float observedPreviousWeight,presentationWeight=1;
        long controlTransitions;boolean controlSpaceTransition;
        NativeControlCompositor.Pose cachedInput;
        GuardianMotionClips.Clip presented;
        float cachedWeight;double cachedOrdinal=Double.NaN;
        com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample cached;
        Activities(Player owner,long cast){this.owner=owner;this.cast=cast;}
    }
    private static boolean staff(int action){return action==28||action==GuardianActionPacket.ARC_STAFF_GUARD||NativeArcStaffAttackSource.action(action);}
    private static final class Clock {
        final long identity,start,publication;
        final NativeSkillCastClock clock;
        final NativeArcStaffAttackSource.Route source;
        double elapsed;long samples;
        Clock(GuardianActionPacket packet,double ordinal){identity=packet.instance();start=packet.start();publication=packet.serverPublishedTick();
            source=NativeArcStaffAttackSource.byAction(packet.action());clock=new NativeSkillCastClock(start,publication,ordinal);}
    }
    private static void ensureWorld(){var current=Minecraft.getInstance().level;if(world!=current){CLOCKS.clear();ACTIVITIES.clear();world=current;}}
    /** Called before the accepted packet replaces its predecessor's samplers.
     * MC authority selects requests; original 715C70/714050 own their two-slot
     * weights. No activity/raid graph is instantiated by this body controller. */
    public static void accepted(Player player,GuardianActionPacket packet,GuardianActionMotion motion,float partial){
        ensureWorld();
        if(!staff(packet.action())){retire(player);return;}
        long cast=GuardianActionIdentity.cast(packet.instance());var state=ACTIVITIES.get(player.getId());
        if(state==null||state.owner!=player||state.cast!=cast||state.releasing){state=new Activities(player,cast);ACTIVITIES.put(player.getId(),state);}
        var old=state.playback.current();
        if(old!=null)retain(old,player,partial);
        int group=NativeArcStaffAttackSource.action(packet.action())?motion.clip().activityClass():NativeArcStaffStandingMotion.activityClass(packet.action());
        state.playback.select(new Request(packet.action(),motion),group,com.atlanticpho.destiny2mod.client.NativeSkillClientClock.eventOrdinal(partial)/20);
        state.cached=null;state.switches++;
    }
    private static boolean retain(Request request,Player player,float partial){
        var standing=request.provider==1?NativeArcStaffStandingMotion.retainPose(player,partial):null;
        var travel=request.provider==2?NativeArcStaffTravelMotion.retainPose(player,partial):null;
        request.retainedSource=standing!=null?"standing_guard_with_owned_base":travel!=null?"owned_travel":"source";
        request.retainedControls=standing!=null?standing:travel!=null?travel:tick->sourceControls(request,player,tick);
        return standing!=null||travel!=null;
    }
    /** Transfer presentation to the existing MC cancellation envelope before
     * its active action disappears. Keep both source clocks and the selected
     * movement/guard provider; releasing an owner is not a new idle request.
     * This does not claim the unrelated B5E350/B5E420 retired-list scheduler. */
    public static boolean release(Player player,float partial){
        var state=activities(player,partial);if(state==null)return false;if(state.releasing)return true;
        if(!retain(state.playback.current(),player,partial)){retire(player);return false;}
        state.releasing=true;return true;
    }
    private static Activities activities(Player player,float partial){
        ensureWorld();var state=ACTIVITIES.get(player.getId());
        if(state==null)return null;
        if(state.owner!=player||!player.isAlive()||player.isRemoved()||player.level()!=world
                ||(state.releasing?GuardianActionClient.motion(player)!=state.playback.current().motion
                    :state.cast!=GuardianActionIdentity.cast(GuardianActionClient.actionInstance(player))
                        ||!staff(GuardianActionClient.actionKind(player)))){retire(state.owner);return null;}
        state.playback.advance(com.atlanticpho.destiny2mod.client.NativeSkillClientClock.eventOrdinal(partial)/20);
        return state;
    }
    private static com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample sourcePose(Request request,Player player,float partial){
        var motion=request.motion;var clip=motion.clip();if(clip==null)return null;
        float time=Math.min(motion.elapsedTicks(player.level().getGameTime(),partial),clip.lastKeyTick());
        return new com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample(clip,time,1);
    }
    private static NativeControlCompositor.Pose sourceControls(Request request,Player player,float partial){
        if(!NativeArcStaffAttackSource.action(request.action))return null;
        var route=NativeArcStaffAttackSource.byAction(request.action);
        float time=request.motion.elapsedTicks(player.level().getGameTime(),partial);
        time=Math.clamp(time/route.sourceEnd(),0,1);
        if(request.controlTime!=time){request.controls=controls.attackPose(route.sourceClip(),time);request.controlTime=time;}
        return request.controls;
    }
    /** One final pose per selected source/clock. Providers only produce controls;
     * skin, armor and the weapon consume the same completed result. */
    private static com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample pose(Player player,float partial,Activities state){
        var slots=state.playback;var request=slots.current();
        double ordinal=NativeSkillClientClock.eventOrdinal(partial);
        if(state.releasing&&state.cached!=null&&state.cachedOrdinal==ordinal&&state.cachedWeight==slots.previousWeight())return state.cached;
        NativeControlCompositor.Pose to;
        if(state.releasing)to=request.retainedControls.apply(partial);
        else {
            to=NativeArcStaffStandingMotion.controlPose(player,partial);request.provider=to==null?0:1;
            if(to==null){to=NativeArcStaffTravelMotion.controlPose(player,partial);if(to!=null)request.provider=2;}
            if(to==null)to=sourceControls(request,player,partial);
        }
        if(to==null)return null;
        state.samples++;state.observedPreviousWeight=slots.previousWeight();
        if(state.cached!=null&&state.cachedInput==to&&state.cachedOrdinal==ordinal&&state.cachedWeight==slots.previousWeight())return state.cached;
        var previous=slots.previous();var from=previous==null?null:previous.retainedControls.apply(partial);
        var completed=from==null?controls.complete(controls.compose(to)):controls.completeActivities(List.of(
            new NativeControlCompositor.Activity(to,slots.currentClass(),slots.currentWeight()),
            new NativeControlCompositor.Activity(from,slots.previousClass(),slots.previousWeight())));
        var body=NativeGuardianSuperMotion.completeHands(player,GuardianPoseComposition.frozen(completed.values()));
        state.cached=new com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample(body,0,1);
        state.cachedInput=to;state.cachedOrdinal=ordinal;state.cachedWeight=slots.previousWeight();
        state.controlSpaceTransition=from!=null;if(from!=null)state.controlTransitions++;
        state.presented=body;
        if(!state.releasing){
            if(request.provider==1)NativeArcStaffStandingMotion.presented(player,state.cached);
            if(request.provider==2)NativeArcStaffTravelMotion.presented(player,state.cached);
        }
        return state.cached;
    }
    public static GuardianActionClient.MotionFrame fullBody(Player player,GuardianActionClient.MotionFrame frame,float partial){
        if(!staff(frame.definition().action()))return frame;
        var state=activities(player,partial);if(state==null)return frame;
        var pose=pose(player,partial,state);
        if(pose==null)return frame;
        state.presentationWeight=frame.sample().weight();
        return new GuardianActionClient.MotionFrame(frame.definition(),pose.clip(),
            new GuardianActionPlayback.Sample(pose.time(),frame.sample().weight(),frame.sample().active()),frame.sourceTime());
    }
    public static com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample presentation(Player player,float partial){
        var state=activities(player,partial);if(state==null)return null;
        var motion=state.playback.current().motion;
        var sample=motion.sample(player.level().getGameTime(),partial,false);if(!sample.active())return null;
        var pose=pose(player,partial,state);if(pose==null)return null;
        state.presentationWeight=sample.weight();
        return new com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample(pose.clip(),pose.time(),sample.weight());
    }
    public static boolean namedOutputs(Player player,float partial,GuardianNamedOutputs outputs){
        var state=activities(player,partial);if(state==null)return false;
        var slots=state.playback;
        if(state.releasing&&!slots.current().motion.sample(player.level().getGameTime(),partial,false).active()){
            outputs.finish(slots.secondaryWeight());return true;
        }
        addOutput(outputs,slots.current(),player,partial,slots.currentWeight(),slots.currentClass());
        addOutput(outputs,slots.previous(),player,partial,slots.previousWeight(),slots.previousClass());
        outputs.finish(slots.secondaryWeight());return true;
    }
    private static void addOutput(GuardianNamedOutputs outputs,Request request,Player player,float partial,float weight,int group){
        if(request==null||weight<=0.0001f)return;
        var pose=sourcePose(request,player,partial);if(pose!=null)outputs.add(pose.clip(),pose.time(),weight,group==2);
    }
    public static Map<String,Object> transitionSnapshot(Player player){
        var state=ACTIVITIES.get(player.getId());if(state==null||state.owner!=player)return Map.of("active",false);
        var slots=state.playback;
        return Map.ofEntries(Map.entry("active",true),Map.entry("releasing",state.releasing),Map.entry("presentation_weight",state.presentationWeight),Map.entry("cast",state.cast),Map.entry("switches",state.switches),Map.entry("skin_samples",state.samples),
            Map.entry("current_action",slots.current().action),Map.entry("previous_action",slots.previous()==null?0:slots.previous().action),
            Map.entry("current_class",slots.currentClass()),Map.entry("previous_class",slots.previousClass()),Map.entry("current_weight",slots.currentWeight()),
            Map.entry("previous_weight",slots.previousWeight()),Map.entry("skin_previous_weight",state.observedPreviousWeight),Map.entry("secondary_weight",slots.secondaryWeight()),
            Map.entry("presented_clip_identity",state.presented==null?0:System.identityHashCode(state.presented)),
            Map.entry("control_space_transition",state.controlSpaceTransition),Map.entry("control_transition_samples",state.controlTransitions),
            Map.entry("current_source",slots.current().retainedSource),Map.entry("previous_source",slots.previous()==null?"none":slots.previous().retainedSource));
    }
    public static void retire(Player player){
        var state=ACTIVITIES.get(player.getId());if(state==null||state.owner!=player)return;
        ACTIVITIES.remove(player.getId());CLOCKS.remove(player.getId());
        NativeArcStaffStandingMotion.retire(player.getId(),state.cast);
        NativeArcStaffTravelMotion.retire(player.getId(),state.cast);
    }
    public static java.util.function.DoubleUnaryOperator elapsedProvider(GuardianActionPacket packet){
        ensureWorld();var level=world;
        var state=new Clock(packet,NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
        CLOCKS.put(packet.entityId(),state);
        return partial->{if(Minecraft.getInstance().level!=level)return state.elapsed;
            state.elapsed=state.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal((float)partial));state.samples++;return state.elapsed;};
    }
    /** Read-only clock evidence. A source-time observation is not a skin draw;
     * acceptance must separately capture the actual skin/armor consumer. */
    public static Map<String,Object> snapshot(Player player){
        ensureWorld();var state=CLOCKS.get(player.getId());
        if(state==null||player.level()!=world||GuardianActionClient.actionInstance(player)!=state.identity)return Map.of("clock_observed",false);
        var row=state.source;var out=new LinkedHashMap<String,Object>();
        out.put("clock_observed",state.samples>0);out.put("action",row.action());out.put("request",row.request());out.put("source_clip",row.sourceClip());
        out.put("body_clip",row.clip());out.put("bank_row",row.bank());out.put("identity",state.identity);out.put("cast",GuardianActionIdentity.cast(state.identity));
        out.put("source_time_ticks",Math.min(state.elapsed,row.sourceEnd()));out.put("elapsed_ticks",state.elapsed);out.put("source_end_ticks",row.sourceEnd());
        out.put("source_frame",Math.min(state.elapsed,row.sourceEnd())*1.5);out.put("samples",state.samples);out.put("server_start",state.start);out.put("server_publication",state.publication);
        out.put("source_extra_layer_count",0);out.put("current245114_reader_verified",false);out.put("actual_skin_draw_verified",false);return out;
    }
    public static void clear(){CLOCKS.clear();ACTIVITIES.clear();world=null;}
    private NativeArcStaffAttackMotion(){}
}
