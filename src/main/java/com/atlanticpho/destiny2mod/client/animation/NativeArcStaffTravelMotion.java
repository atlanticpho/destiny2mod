package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

/** Explicit MC travelled-distance host for admitted original Staff
 * movement stacks. It is not the native guard or native travel scheduler. */
public final class NativeArcStaffTravelMotion {
    private static ClientLevel world;
    private static NativeArcStaffTravelControlSampler sampler;
    private static final Map<Integer,Session> SESSIONS=new HashMap<>();
    private static final class Session {
        final Player owner;final long cast;final SourceSwordPoseCache<NativeControlCompositor.Pose> cache=new SourceSwordPoseCache<>();
        List<NativeArcStaffTravelControlSampler.Weighted> sources=List.of();
        long samples,lastFrame=-1;float phase,selectionYaw;double mcDistance,sourceDistance,cycleDistance,phaseCycleDistance,forward,left;EmoteClient.Sample completed;
        final NativeGuardianAimMotion.ViewInput aim=new NativeGuardianAimMotion.ViewInput(sampler.aimProgram());
        NativeGuardianAimMotion.Input input;
        float[][] controls;
        NativeControlCompositor.Pose sourcePose,composedSource;
        Session(Player owner,long cast){this.owner=owner;this.cast=cast;}
    }
    private static void ensureWorld(){var current=Minecraft.getInstance().level;if(world!=current){SESSIONS.clear();world=current;}}
    static void resources(NativeArcStaffTravelControlSampler prepared){clear();sampler=prepared;}
    public static void receive(GuardianActionPacket packet){
        ensureWorld();var state=SESSIONS.get(packet.entityId());
        if(!locomotionAction(packet.action())||state!=null&&state.cast!=GuardianActionIdentity.cast(packet.instance()))SESSIONS.remove(packet.entityId());
    }
    private static boolean locomotionAction(int action){return action==28||action==GuardianActionPacket.ARC_STAFF_GUARD;}
    private static double speed(NativeArcStaffTravelControlSampler.Profile p){return NativeArcStaffTravelControlSampler.speed(p);}
    private static void speedSamples(List<NativeArcStaffTravelControlSampler.Profile> rows,double observed,float weight,
            List<NativeArcStaffTravelControlSampler.Weighted> out){
        if(weight<=0)return;
        var first=rows.getFirst();
        for(int i=1;i<rows.size();i++){
            var next=rows.get(i);
            if(observed<=speed(next)){
                float blend=(float)Math.clamp((observed-speed(first))/(speed(next)-speed(first)),0,1);
                if(blend<1)out.add(new NativeArcStaffTravelControlSampler.Weighted(first,weight*(1-blend)));
                if(blend>0)out.add(new NativeArcStaffTravelControlSampler.Weighted(next,weight*blend));return;
            }
            first=next;
        }
        out.add(new NativeArcStaffTravelControlSampler.Weighted(first,weight));
    }
    private static List<NativeArcStaffTravelControlSampler.Weighted> select(double speed,double forward,double left){
        var directions=sampler.directions();
        double angle=Math.atan2(left,forward);var before=directions.getLast();var after=directions.getFirst();
        double a=Math.atan2(before.getFirst().left(),before.getFirst().forward())-2*Math.PI;
        double b=Math.atan2(after.getFirst().left(),after.getFirst().forward());
        if(angle>b){a+=2*Math.PI;b+=2*Math.PI;}
        for(int i=0;i<directions.size()-1;i++){
            var first=directions.get(i);var next=directions.get(i+1);double start=Math.atan2(first.getFirst().left(),first.getFirst().forward());
            double end=Math.atan2(next.getFirst().left(),next.getFirst().forward());
            if(angle>=start&&angle<=end){before=first;after=next;a=start;b=end;break;}
        }
        if(b-a>Math.PI/2+.001||b-a<=0)throw new IllegalArgumentException("Source Staff directions do not enclose actual motion");
        float blend=(float)Math.clamp((angle-a)/(b-a),0,1);var out=new ArrayList<NativeArcStaffTravelControlSampler.Weighted>();
        speedSamples(before,speed,1-blend,out);speedSamples(after,speed,blend,out);return List.copyOf(out);
    }
    private static boolean owns(Player player,long identity){
        return world!=null&&player.level()==world&&player.isAlive()&&!player.isRemoved()&&!player.isSpectator()
            &&locomotionAction(GuardianActionClient.actionKind(player))&&GuardianActionIdentity.valid(identity);
    }
    private static boolean groundPose(Player player){
        return player.onGround()&&!player.isCrouching()&&!player.isInWaterOrBubble()&&!player.isInLava()
            &&!player.onClimbable()&&!player.isPassenger()&&!player.isFallFlying()&&!player.getAbilities().flying;
    }
    /** Commit actual displacement only after entity movement has finished.
     * Activity probes inside entity tick may see xo reset before movement;
     * they must not commit a stationary rate for the whole render tick. */
    public static void tick(){
        ensureWorld();var mc=Minecraft.getInstance();if(world==null||mc.isPaused())return;
        for(var player:world.players()){
            long identity=GuardianActionClient.actionInstance(player),cast=GuardianActionIdentity.cast(identity);
            if(!owns(player,identity)){SESSIONS.remove(player.getId());continue;}
            var state=SESSIONS.get(player.getId());
            if(state==null||state.owner!=player||state.cast!=cast){state=new Session(player,cast);SESSIONS.put(player.getId(),state);}
            if(!state.cache.begin(player.tickCount))continue;
            double dx=player.getX()-player.xo,dz=player.getZ()-player.zo,distance=Math.hypot(dx,dz);
            if(!groundPose(player)||!Double.isFinite(distance)||distance==0){state.cache.rate(0);state.lastFrame=-1;continue;}
            double yaw=Math.toRadians(player.getYRot()),sourceDistance=NativeSkillMetric.sourceUnits(distance),cycleDistance=0;
            for(var source:select(sourceDistance,-Math.sin(yaw)*dx+Math.cos(yaw)*dz,Math.cos(yaw)*dx+Math.sin(yaw)*dz))
                cycleDistance+=source.profile().distance()*source.weight();
            state.phaseCycleDistance=cycleDistance;state.cache.rate(sourceDistance/cycleDistance);
        }
    }
    /** Render-only MC facing bridge. The native travel sampler uses this
     * same facing basis after EmoteFacing enters the actual player render.
     * Eligibility does not sample a curve or advance the distance clock. */
    public static Float facingYaw(Player player,float partial){
        ensureWorld();long identity=GuardianActionClient.actionInstance(player);
        if(!owns(player,identity)||!groundPose(player))return null;
        if(EmoteClient.sample(player,0)!=null)return null; // The existing higher-priority emote owns the body.
        double distance=Math.hypot(player.getX()-player.xo,player.getZ()-player.zo);
        return Double.isFinite(distance)&&distance>0
            ?net.minecraft.util.Mth.rotLerp(SourceSwordPoseCache.partial(partial),player.yRotO,player.getYRot()):null;
    }
    static void presented(Player player,EmoteClient.Sample pose){
        var state=SESSIONS.get(player.getId());if(state!=null)state.completed=pose;
    }
    /** Retiring guard consumes the same retained locomotion controls as its
     * previous body. It must not query a newly accepted attack's live session. */
    static java.util.function.Function<Float,float[][]> retainControls(Player player,float partial){
        var source=retainPose(player,partial);if(source==null)return null;var prepared=sampler;
        return tick->prepared.compose(source.apply(tick));
    }

    static java.util.function.Function<Float,com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor.Pose> retainPose(Player player,float partial){
        var state=SESSIONS.get(player.getId());if(state==null||state.sources.isEmpty()||state.input==null)return null;
        var prepared=sampler;var sources=state.sources;float coordinate=state.input.coordinate(),phase=state.phase;
        double start=com.atlanticpho.destiny2mod.client.NativeSkillClientClock.eventOrdinal(partial);
        double duration=0;for(var source:sources)duration+=source.profile().duration()*source.weight();final double cycle=duration;
        return tick->prepared.controlPose(sources,(float)((phase+Math.max(0,
            (com.atlanticpho.destiny2mod.client.NativeSkillClientClock.eventOrdinal(tick)-start)/20)/cycle)%1),coordinate);
    }
    /** Control composition is shared with guard; rig/auxiliary evaluation is
     * deferred until the final pose, avoiding an unused completed base body. */
    static float[][] controls(Player player,float partial){
        var source=controlPose(player,partial);if(source==null)return null;
        var state=SESSIONS.get(player.getId());
        if(state.composedSource!=source){state.controls=sampler.compose(source);state.composedSource=source;}
        return state.controls;
    }
    static NativeControlCompositor.Pose controlPose(Player player,float partial){
        ensureWorld();long identity=GuardianActionClient.actionInstance(player),cast=GuardianActionIdentity.cast(identity);
        boolean owns=owns(player,identity);
        if(!owns){SESSIONS.remove(player.getId());return null;}
        var state=SESSIONS.get(player.getId());
        if(state!=null&&(state.owner!=player||state.cast!=cast)){SESSIONS.remove(player.getId());state=null;}
        // Ground37 is a standing locomotion family. Crouch, airborne, fluid,
        // riding own different source routes. Guard consumes these controls
        // as its MC locomotion base before its own sparse source override.
        boolean eligible=groundPose(player);
        double dx=player.getX()-player.xo,dz=player.getZ()-player.zo,mcDistance=Math.hypot(dx,dz);
        if(!eligible||!Double.isFinite(mcDistance)||mcDistance==0||state==null)return null;
        double yaw=Math.toRadians(player.yRotO),forward=-Math.sin(yaw)*dx+Math.cos(yaw)*dz,left=Math.cos(yaw)*dx+Math.sin(yaw)*dz;
        double sourceDistance=NativeSkillMetric.sourceUnits(mcDistance);
        var sources=state.sourceDistance==sourceDistance&&state.forward==forward&&state.left==left
                ? state.sources : select(sourceDistance,forward,left);
        double cycleDistance=0;
        for(var source:sources)cycleDistance+=source.profile().distance()*source.weight();
        // Render-facing can select different direction weights, but only the
        // completed movement tick above owns the distance-clock advancement.
        if(!sources.equals(state.sources)){state.sources=sources;state.cache.invalidate();}
        state.cycleDistance=cycleDistance;state.mcDistance=mcDistance;state.sourceDistance=sourceDistance;
        state.selectionYaw=player.yRotO;state.forward=forward;state.left=left;
        partial=SourceSwordPoseCache.partial(partial);state.phase=(float)state.cache.phase(partial);var cached=state.cache.get(partial);
        if(cached!=null){state.lastFrame=GuardianPoseSockets.frame();state.sourcePose=cached;return cached;}
        state.input=state.aim.observe(player,partial);
        if(state.input==null)return null;
        state.sourcePose=sampler.controlPose(state.sources,state.phase,state.input.coordinate());
        state.cache.put(partial,state.sourcePose);state.samples++;state.lastFrame=GuardianPoseSockets.frame();return state.sourcePose;
    }
    /** Read actual completed body evidence; never samples or advances a clock. */
    public static Map<String,Object> snapshot(Player player){
        var state=SESSIONS.get(player.getId());if(state==null||state.owner!=player||player.level()!=world)return Map.of("consumed",false);
        var out=new LinkedHashMap<String,Object>();out.put("consumed",state.completed!=null&&state.lastFrame==GuardianPoseSockets.frame());
        out.put("cast",state.cast);out.put("samples",state.samples);out.put("frame",state.lastFrame);out.put("source_phase",state.phase);
        out.put("mc_distance_blocks",state.mcDistance);out.put("source_distance",state.sourceDistance);out.put("weighted_source_cycle_distance",state.cycleDistance);
        out.put("MC_selection_yaw_degrees",state.selectionYaw);out.put("MC_actual_forward_displacement",state.forward);out.put("MC_actual_left_displacement",state.left);
        out.put("MC_phase_rate_cycle_distance",state.phaseCycleDistance);out.put("MC_render_facing_bridge",true);
        out.put("sources",state.sources.stream().map(s->Map.of("bank_row",s.profile().bankRow(),"clip",s.profile().clip(),"weight",s.weight(),"source_seconds",state.phase*s.profile().duration())).toList());
        if(state.input!=null){out.put("aim_input_clock",state.input.clock());out.put("aim_parameter_1_61",state.input.coordinate());out.put("aim_input_updates",state.aim.updates);}
        out.put("overlay_clip","80A8A961");out.put("overlay_layer",10);out.put("overlay_source_phase",state.phase);
        out.put("completed_clip_identity",state.completed==null?0:System.identityHashCode(state.completed.clip()));
        out.put("selected_primary_and_available_layers_complete",true);
        out.put("selected_rows_source_layers_complete",state.sources.stream().noneMatch(s->sampler.unresolvedParentRows().contains(s.profile().bankRow())));
        out.put("whole_Staff_movement_complete",false);out.put("native_scheduler_recovered",false);
        out.put("excluded_bank_rows",sampler.excludedRows());out.put("unresolved_parent_rows",sampler.unresolvedParentRows());out.put("missing_secondary_property","B219A354");
        out.put("MC_selection","Actual displacement; adjacent original directions/speeds; highest admitted speed clamp; no native input substitution");return out;
    }
    static void retire(int owner,long cast){var session=SESSIONS.get(owner);if(session!=null&&session.cast==cast)SESSIONS.remove(owner);}
    public static void clear(){SESSIONS.clear();world=null;}
    private NativeArcStaffTravelMotion(){}
}
