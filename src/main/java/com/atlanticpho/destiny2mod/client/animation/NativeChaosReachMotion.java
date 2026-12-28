package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.network.GuardianRoamingSuperStatePacket;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

/** Current package controls decoded through the retained 245048 reader.
 * Actual paid Chaos roaming packets admit this MC presentation. Neither the
 * server lifetime nor this timeline is called the original Destiny scheduler.
 * No grounded/airborne condition selects either of the equivalent slot13 paths. */
public final class NativeChaosReachMotion {
    public static final long INVENTORY=1081893461L;
    private static final Map<Integer,Session> SESSIONS=new HashMap<>();
    private static final Collection<Session> RELEASED=Collections.unmodifiableCollection(SESSIONS.values());
    private static ClientLevel world;
    private static NativeChaosReachControlSampler sampler;
    private static NativeChaosReachTimeline timeline;

    public static final class Session {
        private final int ownerId;
        final long cast,start;
        final NativeSkillCastClock clock;
        NativeAnimationParameters parameters;
        long publication;
        int maximum;
        double observedTicks=Double.NaN;
        EmoteClient.Sample pose;
        NativeChaosReachTimeline.Sample sourceTime;
        float[] intent;
        float[] aim;
        float[][] directions;
        long samples;
        Session(GuardianRoamingSuperStatePacket packet,long start,double ordinal){
            ownerId=packet.entityId();
            cast=packet.castId();this.start=start;publication=packet.serverTick();maximum=packet.maximum();
            clock=new NativeSkillCastClock(start,publication,ordinal);parameters=sampler.newParameters();
        }
        void replaceControls(){
            parameters=sampler.newParameters();
            observedTicks=Double.NaN;
            pose=null;
            sourceTime=null;
        }
        public int ownerId(){return ownerId;}
        public long paidCast(){return cast;}
        /** The same paid publication supplies both the release clock and its full budget. */
        public float remainingFraction(){
            return (float)Math.clamp(1-clock.lastElapsedTicks()/maximum,0d,1d);
        }
        public double ageTicks(float partial){
            double age=clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial));
            return age<maximum?age:-1;
        }
    }

    private static void ensureWorld(){
        var level=Minecraft.getInstance().level;
        if(world!=level){SESSIONS.clear();world=level;}
    }
    static void resources(NativeChaosReachControlSampler prepared,NativeChaosReachTimeline preparedTimeline){
        ensureWorld();
        sampler=prepared;timeline=preparedTimeline;
        for(var session:SESSIONS.values())session.replaceControls();
    }

    /** Input admission and body playback use the lifetime of the same server publication. */
    public static boolean active(int ownerId,long cast,float partial){
        return releasedAgeTicks(ownerId,cast,partial)>=0;
    }

    /** Read-only live view of successfully released Chaos casts in this world. */
    public static Collection<Session> releasedCasts(){ensureWorld();return RELEASED;}

    private static double releasedAgeTicks(int ownerId,long cast,float partial){
        var session=SESSIONS.get(ownerId);
        return session==null||session.cast!=cast?-1:session.ageTicks(partial);
    }

    /** Called after NativeRoamingSuperClient accepts the actual S2C packet.
     * Chaos never spends per-attack lifetime, so serverTick-(maximum-remaining)
     * identifies its actual paid beam start. Later publications supply an age
     * floor, while a client world-time correction cannot seek the local clock. */
    public static void receive(GuardianRoamingSuperStatePacket packet){
        ensureWorld();if(world==null)return;
        if(packet.inventoryHash()!=INVENTORY||packet.remaining()<=0||!packet.consumesWeapons()
                ||!packet.behaviour().equals("chaos_reach")){
            SESSIONS.remove(packet.entityId());return;
        }
        long start=packet.serverTick()-(packet.maximum()-packet.remaining());
        if(start<0)throw new IllegalArgumentException("Chaos paid age precedes server time");
        double ordinal=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        var prior=SESSIONS.get(packet.entityId());
        if(prior==null||prior.cast!=packet.castId()){
            SESSIONS.put(packet.entityId(),new Session(packet,start,ordinal));return;
        }
        if(packet.serverTick()<prior.publication)return;
        if(prior.start!=start||prior.maximum!=packet.maximum())
            throw new IllegalArgumentException("Same Chaos cast changed its original paid lifetime");
        prior.clock.observePublication(packet.serverTick(),ordinal);prior.publication=packet.serverTick();
    }

    public static Float facingYaw(Player player,float partial){
        ensureWorld();
        var session=SESSIONS.get(player.getId());
        if(session==null||sampler==null||player.level()!=world||!player.isAlive()||player.isPassenger()
                ||session.ageTicks(partial)<0)return null;
        return NativeGuardianViewInput.originalBodyYaw(player,partial)+sampler.firingYawOffset;
    }

    public static EmoteClient.Sample presentation(Player player,float partial){
        ensureWorld();var session=SESSIONS.get(player.getId());
        if(session==null)return null;
        if(player.level()!=world||!player.isAlive()||player.isRemoved()){
            SESSIONS.remove(player.getId());return null;
        }
        double ticks=session.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial));
        if(ticks>=session.maximum){SESSIONS.remove(player.getId());return null;}
        // Source X is forward, Y is left and Z is up. Use the original view
        // even when the player renderer has temporarily replaced head rotation.
        var view=NativeGuardianViewInput.view(player,partial);
        double yaw=Math.toRadians(NativeGuardianViewInput.originalBodyYaw(player,partial));
        float forward=(float)(Math.cos(yaw)*view.z-Math.sin(yaw)*view.x);
        float left=(float)(Math.cos(yaw)*view.x+Math.sin(yaw)*view.z);
        float up=(float)view.y;
        if(session.pose!=null&&ticks==session.observedTicks&&session.aim[0]==forward
                &&session.aim[1]==left&&session.aim[2]==up)return session.pose;
        float[] aim={forward,left,up,0};
        // Input kind4 is the explicit MC forward/left binding. The original
        // parameter program applies separate1:1 and1:5 source filters.
        if(session.pose==null||ticks!=session.observedTicks){
            float[] intent={player.zza,player.xxa,0,0};
            if(!Float.isFinite(intent[0])||!Float.isFinite(intent[1]))return null;
            float dt=Double.isNaN(session.observedTicks)?0:(float)((ticks-session.observedTicks)/20);
            session.parameters.begin(dt,Map.of(),Map.of(4,intent),Map.of());
            float[] first=session.parameters.read("1:1"),second=session.parameters.read("1:5");
            session.intent=intent;
            session.directions=new float[][]{first,second,second};
            session.sourceTime=timeline.sample(ticks/20);
            session.observedTicks=ticks;
        }
        var time=session.sourceTime;
        var complete=sampler.sampleInput(time.sustain(),time.primarySeconds(),time.overlaySeconds(),session.directions,aim);
        session.pose=new EmoteClient.Sample(GuardianPoseComposition.frozen(complete.values()),0,1);
        session.aim=aim;session.samples++;
        return session.pose;
    }

    /** Read-only actual-consumer evidence; never advances input or layer time. */
    public static Map<String,Object> snapshot(Player player){
        var session=SESSIONS.get(player.getId());
        if(session==null||player.level()!=world)return Map.of("consumed",false);
        var row=new LinkedHashMap<String,Object>();row.put("consumed",session.pose!=null);
        row.put("inventory",INVENTORY);row.put("cast",session.cast);row.put("paid_beam_start",session.start);
        row.put("latest_server_publication",session.publication);row.put("elapsed_ticks",session.clock.lastElapsedTicks());
        row.put("samples",session.samples);row.put("resource_version","245114");row.put("reader_version","245048");
        if(session.pose!=null)row.put("completed_clip_identity",System.identityHashCode(session.pose.clip()));
        row.put("original_scheduler_recovered",false);row.put("cross_stage_clock_inheritance_recovered",false);
        if(session.sourceTime!=null){row.put("stage",session.sourceTime.sustain()?"sustain":"entry");
            row.put("primary_seconds",session.sourceTime.primarySeconds());row.put("overlay_seconds",session.sourceTime.overlaySeconds());
            row.put("stage_seconds",session.sourceTime.stageSeconds());row.put("MC_engine4_intent",session.intent);
            row.put("source_direction_filters",session.directions);row.put("MC_rig_direction_B",session.aim);}
        return Map.copyOf(row);
    }
    public static void clear(){SESSIONS.clear();world=null;}
    private NativeChaosReachMotion(){}
}
