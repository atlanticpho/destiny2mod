package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

/** MC accepted idle/guard activities consume source Staff control stacks.
 * Native category/state activation and the B219A354
 * default-namespace pose-space provider remain outside this host. */
public final class NativeArcStaffStandingMotion {
    private static ClientLevel world;
    private static NativeArcStaffStandingControlSampler sampler;
    private static final Map<Integer,Session> SESSIONS=new HashMap<>();
    private static final class Session {
        final long cast;
        int action;
        NativeAnimationParameters guardParameters;
        NativeSkillCastClock clock;
        final NativeAnimationParameters airParameters;
        double airStart=Double.NaN,airObserved=Double.NaN;
        float[][] airControls;
        double elapsed,observed=Double.NaN;
        long publication;
        long samples;
        float sourceSeconds;
        float guardWeight,sourceSpeed,airPhase,airWeight;
        float[] airDirection;
        float[][] baseControls;
        NativeControlCompositor.Pose sourcePose,airPose;
        EmoteClient.Sample pose;
        Session(GuardianActionPacket packet,double ordinal){
            cast=GuardianActionIdentity.cast(packet.instance());publication=packet.serverPublishedTick();
            action=packet.action();guardParameters=action==GuardianActionPacket.ARC_STAFF_GUARD?sampler.newGuardState():null;
            airParameters=sampler.newAirState();
            clock=new NativeSkillCastClock(packet.start(),publication,ordinal);
        }
    }
    private static void ensureWorld(){var current=Minecraft.getInstance().level;if(world!=current){SESSIONS.clear();world=current;}}
    static void resources(NativeArcStaffStandingControlSampler prepared){clear();sampler=prepared;NativeArcStaffAttackMotion.resources(prepared);}
    /** Repeated publications retain the activity start. Switching between
     * idle and guard starts that activity's clock within the same paid cast. */
    public static void receive(GuardianActionPacket packet){
        ensureWorld();if(world==null)return;
        if(packet.action()!=28&&packet.action()!=GuardianActionPacket.ARC_STAFF_GUARD){SESSIONS.remove(packet.entityId());return;}
        var session=SESSIONS.get(packet.entityId());
        double ordinal=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if(session==null||session.cast!=GuardianActionIdentity.cast(packet.instance())){
            SESSIONS.put(packet.entityId(),new Session(packet,ordinal));return;
        }
        if(session.action!=packet.action()){
            // A replaced activity may still occupy the controller's previous
            // slot. Its clock and filter state must not become the new guard.
            session=new Session(packet,ordinal);SESSIONS.put(packet.entityId(),session);
        }
        if(packet.serverPublishedTick()>=session.publication){
            session.clock.observePublication(packet.serverPublishedTick(),ordinal);session.publication=packet.serverPublishedTick();
        }
    }
    static NativeControlCompositor.Pose controlPose(Player player,float partial){
        ensureWorld();
        var session=SESSIONS.get(player.getId());if(session==null)return null;
        boolean owns=player.level()==world&&player.isAlive()&&!player.isRemoved()
            &&GuardianActionClient.actionKind(player)==session.action
            &&session.cast==GuardianActionIdentity.cast(GuardianActionClient.actionInstance(player));
        if(!owns){SESSIONS.remove(player.getId());return null;}
        return sampleControls(session,player,partial,false,false,null);
    }
    static int activityClass(int action){return sampler.activityClass(action==GuardianActionPacket.ARC_STAFF_GUARD);}
    static void presented(Player player,EmoteClient.Sample pose){
        var session=SESSIONS.get(player.getId());if(session!=null)session.pose=pose;
    }
    static java.util.function.Function<Float,NativeControlCompositor.Pose> retainPose(Player player,float partial){
        var session=SESSIONS.get(player.getId());if(session==null||session.sourcePose==null)return null;
        var locomotion=NativeArcStaffTravelMotion.retainControls(player,partial);
        boolean airborne=session.airPose!=null;
        return tick->sampleControls(session,player,tick,true,airborne,locomotion);
    }
    private static NativeControlCompositor.Pose sampleControls(Session session,Player player,float partial,boolean retired,boolean retiredAir,
            java.util.function.Function<Float,float[][]> retainedLocomotion){
        // These are restrictions of this partial MC host, not evidence about
        // which native locomotion/activity state the original actor selects.
        boolean guarding=session.action==GuardianActionPacket.ARC_STAFF_GUARD;
        boolean airborne=retired?retiredAir:!player.onGround()&&!player.isInWaterOrBubble()&&!player.isInLava()
            &&!player.onClimbable()&&!player.isPassenger()&&!player.isFallFlying()&&!player.getAbilities().flying;
        // The accepted action/cast in presentation() owns this pose. A budget
        // packet can precede its STOP and must not tear down the selected body.
        boolean eligible=!player.isInWaterOrBubble()&&(airborne||player.onGround()&&(guarding||!player.isCrouching()&&player.getDeltaMovement().horizontalDistanceSqr()<1e-5
            // MC standing follows actual displacement, including held input blocked by a wall.
            &&player.getX()==player.xo&&player.getZ()==player.zo));
        if(!retired&&!eligible)return null;
        // The actual accepted first idle publication starts this MC activity.
        // Repeated action28 publications do not truncate its100-frame source
        // loop. No unknown one-way latency or native phase is inferred.
        session.elapsed=session.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial));
        float[][] locomotion=airborne?airborneControls(session,player,partial):guarding?
            retired?(retainedLocomotion==null?null:retainedLocomotion.apply(partial)):NativeArcStaffTravelMotion.controls(player,partial):null;
        boolean wasAirborne=session.airPose!=null;
        if(!airborne){session.airStart=Double.NaN;session.airObserved=Double.NaN;session.airControls=null;session.airPose=null;}
        if(session.sourcePose!=null&&session.elapsed==session.observed&&locomotion==session.baseControls&&(guarding||airborne==wasAirborne&&(!airborne||session.sourcePose==session.airPose)))return session.sourcePose;
        float basePhase=(float)((session.elapsed/20)%sampler.duration())/sampler.duration();
        if(guarding){
            float dt=Double.isNaN(session.observed)?0:(float)Math.max(0,(session.elapsed-session.observed)/20);
            // Current engine16 reads physical linear speed. MC's queued
            // deltaMovement includes downward gravity even while grounded;
            // this host uses completed displacement, as the travel clock does.
            double dx=player.getX()-player.xo,dy=player.getY()-player.yo,dz=player.getZ()-player.zo;
            session.sourceSpeed=(float)NativeSkillMetric.sourceUnits(Math.sqrt(dx*dx+dy*dy+dz*dz)*20);
            float crouch=player.isCrouching()?1:0,speed=session.sourceSpeed;
            session.guardParameters.begin(dt,Map.of("B2EBA402",new float[]{crouch,crouch,crouch,crouch}),
                Map.of(16,new float[]{speed,speed,speed,speed}),Map.of());
            session.guardWeight=session.guardParameters.read("1:126")[0];
            session.sourceSeconds=(float)((session.elapsed/20)%sampler.guardDuration());
            session.sourcePose=sampler.guardPose(session.sourceSeconds/sampler.guardDuration(),
                locomotion==null?sampler.standingControls(basePhase):locomotion,session.guardWeight);
        }else{
            session.sourceSeconds=basePhase*sampler.duration();session.sourcePose=airborne?session.airPose:sampler.standingPose(basePhase);
        }
        session.baseControls=locomotion;
        session.observed=session.elapsed;session.samples++;return session.sourcePose;
    }
    private static float[][] airborneControls(Session session,Player player,float partial){
        double now=NativeSkillClientClock.eventOrdinal(partial);
        if(Double.isNaN(session.airStart))session.airStart=now;
        if(session.airPose!=null&&now<=session.airObserved)return session.airControls;
        float dt=Double.isNaN(session.airObserved)?0:(float)((now-session.airObserved)/20);
        double yaw=Math.toRadians(net.minecraft.util.Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot)),sin=Math.sin(yaw),cos=Math.cos(yaw);
        double dx=player.getX()-player.xo,dy=player.getY()-player.yo,dz=player.getZ()-player.zo;
        float[] velocity={(float)NativeSkillMetric.sourceUnits((-sin*dx+cos*dz)*20),
            (float)NativeSkillMetric.sourceUnits((cos*dx+sin*dz)*20),(float)NativeSkillMetric.sourceUnits(dy*20),0};
        session.airParameters.begin(dt,Map.of(),Map.of(4,new float[]{player.zza,player.xxa,0,0},5,velocity),Map.of());
        var direction=session.airParameters.read("1:1");float weight=session.airParameters.read("1:42")[0];
        // A954 is a nonlooping46-frame airborne activity. Hold its last
        // source pose during a longer fall; guard has its own looping clock.
        float phase=(float)Math.clamp((now-session.airStart)/20/sampler.airDuration(),0,1);
        session.airPhase=phase;session.airWeight=weight;session.airDirection=direction;
        session.airPose=sampler.airbornePose(phase,direction[0],direction[1],weight);
        session.airControls=session.action==GuardianActionPacket.ARC_STAFF_GUARD?sampler.compose(session.airPose):null;session.airObserved=now;
        return session.airControls;
    }
    public static Map<String,Object> snapshot(Player player){
        var session=SESSIONS.get(player.getId());if(session==null||player.level()!=world)return Map.of("consumed",false);
        return Map.ofEntries(Map.entry("consumed",session.pose!=null),Map.entry("cast",session.cast),
            Map.entry("samples",session.samples),Map.entry("elapsed_ticks",session.elapsed),
            Map.entry("last_publication_tick",session.publication),Map.entry("source_seconds",session.sourceSeconds),
            Map.entry("bank_row",session.action==GuardianActionPacket.ARC_STAFF_GUARD?1687:1068),
            Map.entry("source_clip",session.action==GuardianActionPacket.ARC_STAFF_GUARD?"80A8AB00":"80A8A923"),
            Map.entry("guard_layer20_weight",session.guardWeight),Map.entry("source_speed",session.sourceSpeed),
            Map.entry("guard_moving_base",session.baseControls!=null),
            Map.entry("airborne_base",session.airPose!=null),Map.entry("airborne_source_clip","80A8A954"),
            Map.entry("airborne_phase",session.airPhase),Map.entry("airborne_secondary_weight",session.airWeight),
            Map.entry("airborne_direction",session.airDirection==null?new float[0]:session.airDirection.clone()),
            Map.entry("completed_clip_identity",session.pose==null?0:System.identityHashCode(session.pose.clip())),
            Map.entry("complete_source_route",false),Map.entry("missing_secondary_property","B219A354"),
            Map.entry("MC_accepted_idle_activity_clock",true));
    }
    static void retire(int owner,long cast){var session=SESSIONS.get(owner);if(session!=null&&session.cast==cast)SESSIONS.remove(owner);}
    public static void clear(){SESSIONS.clear();world=null;}
    private NativeArcStaffStandingMotion(){}
}
