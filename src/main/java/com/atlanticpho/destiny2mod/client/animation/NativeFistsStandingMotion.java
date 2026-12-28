package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

/** An explicit MC stationary-idle host for the original Fists primary
 * standing stack. This does not recover native category/state activation,
 * locomotion, guard, grip IK or the missing B219A354 secondary pose-space. */
public final class NativeFistsStandingMotion {
    private static ClientLevel world;
    private static NativeFistsStandingControlSampler sampler;
    private static final Map<Integer,Session> SESSIONS=new HashMap<>();
    private static final class Session {
        final long cast;
        final NativeSkillCastClock clock;
        double elapsed,observed=Double.NaN;
        long publication;
        long samples;
        float sourceSeconds;
        EmoteClient.Sample pose, locomotion;
        String posture;
        Session(GuardianActionPacket packet,double ordinal){
            cast=GuardianActionIdentity.cast(packet.instance());publication=packet.serverPublishedTick();
            clock=new NativeSkillCastClock(packet.start(),publication,ordinal);
        }
    }
    private static void ensureWorld(){var current=Minecraft.getInstance().level;if(world!=current){SESSIONS.clear();world=current;}}
    static void resources(NativeFistsStandingControlSampler prepared){clear();sampler=prepared;}
    /** Called only after GuardianActionClient accepts the actual action.
     * Successive action13 publications retain this activity's original start;
     * a real non-idle phase ends it, even when its paid cast identity is shared. */
    public static void receive(GuardianActionPacket packet){
        ensureWorld();if(world==null)return;
        if(packet.action()!=13){SESSIONS.remove(packet.entityId());return;}
        var session=SESSIONS.get(packet.entityId());
        double ordinal=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if(session==null||session.cast!=GuardianActionIdentity.cast(packet.instance())){
            SESSIONS.put(packet.entityId(),new Session(packet,ordinal));return;
        }
        if(packet.serverPublishedTick()>=session.publication){
            session.clock.observePublication(packet.serverPublishedTick(),ordinal);session.publication=packet.serverPublishedTick();
        }
    }
    static boolean ownsLocomotion(Player player){
        var session=SESSIONS.get(player.getId());
        return session!=null && player.level()==world && player.isAlive() && !player.isRemoved()
                && GuardianActionClient.actionKind(player)==13
                && session.cast==GuardianActionIdentity.cast(GuardianActionClient.actionInstance(player))
                && SuperClient.active(player) && SuperClient.selection(player)==0;
    }
    public static EmoteClient.Sample presentation(Player player,float partial){
        ensureWorld();
        var session=SESSIONS.get(player.getId());if(session==null)return null;
        boolean owns=player.level()==world&&player.isAlive()&&!player.isRemoved()
            &&GuardianActionClient.actionKind(player)==13
            &&session.cast==GuardianActionIdentity.cast(GuardianActionClient.actionInstance(player));
        if(!owns){SESSIONS.remove(player.getId());return null;}
        // Use the same observed entity displacement as the ground sampler.
        // Tracked players need not have local input or deltaMovement populated.
        double dx=player.getX()-player.xo,dz=player.getZ()-player.zo;
        boolean active=SuperClient.active(player)&&SuperClient.selection(player)==0;
        boolean eligible=active&&!player.isCrouching()
            &&player.onGround()&&!player.isInWaterOrBubble()&&dx*dx+dz*dz<1e-5
            &&Math.abs(player.zza)<1e-4&&Math.abs(player.xxa)<1e-4;
        if(!eligible){
            session.locomotion=active?NativeGuardianGroundPose.presentation(player,partial):null;
            session.posture=!player.onGround()?"fists_of_havoc_airborne":player.isCrouching()?"fists_of_havoc_crouch":"fists_of_havoc";
            return session.locomotion;
        }
        session.locomotion=null;session.posture=null;
        // The actual accepted first idle publication starts this MC activity.
        // Repeated action13 publications do not truncate its165-frame source
        // loop. No unknown one-way latency or native phase is inferred.
        session.elapsed=session.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial));
        if(session.pose!=null&&session.elapsed==session.observed)return session.pose;
        session.sourceSeconds=(float)((session.elapsed/20)%sampler.duration());
        var completed=sampler.sample(session.sourceSeconds/sampler.duration());
        session.pose=new EmoteClient.Sample(GuardianPoseComposition.frozen(completed.values()),0,1);
        session.observed=session.elapsed;session.samples++;return session.pose;
    }
    public static Map<String,Object> snapshot(Player player){
        var session=SESSIONS.get(player.getId());if(session==null||player.level()!=world)return Map.of("consumed",false);
        if(session.posture!=null)return Map.of("consumed",session.locomotion!=null,"cast",session.cast,
                "locomotion_profile",session.posture,
                "dynamic_source_layers",NativeGuardianSuperMotion.dynamicAimSnapshot(player),
                "completed_clip_identity",session.locomotion==null?0:System.identityHashCode(session.locomotion.clip()));
        return Map.ofEntries(Map.entry("consumed",session.pose!=null),Map.entry("cast",session.cast),
            Map.entry("samples",session.samples),Map.entry("elapsed_ticks",session.elapsed),
            Map.entry("last_publication_tick",session.publication),Map.entry("source_seconds",session.sourceSeconds),
            Map.entry("bank_row",1177),Map.entry("source_clip","80A8A9AF"),
            Map.entry("completed_clip_identity",session.pose==null?0:System.identityHashCode(session.pose.clip())),
            Map.entry("complete_source_route",false),Map.entry("missing_secondary_property","B219A354"),
            Map.entry("MC_accepted_idle_activity_clock",true));
    }
    public static void clear(){SESSIONS.clear();world=null;}
    private NativeFistsStandingMotion(){}
}
