package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Work29's six source layers, hosted by the accepted MC flight action.
 * The MC collision query is an explicit physics adapter; it does not emulate
 * Destiny's outer state machine, collision filters or protected callbacks. */
public final class NativeThundercrashMotion {
    private static NativeThundercrashControlSampler sampler;
    private static ClientLevel world;
    private static final Map<Integer,Session> SESSIONS=new HashMap<>();
    private static final Map<Integer,Physics> PHYSICS=new HashMap<>();
    private static final class Physics {
        final Player owner;final long paid;
        int tick=Integer.MIN_VALUE;float collision,vertical;long queries;
        Physics(Player owner,long paid){this.owner=owner;this.paid=paid;}
    }

    private static final class Session {
        final GuardianActionMotion motion;
        final NativeAnimationParameters parameters;
        float elapsed=Float.NaN;
        float[] prediction=new float[4];
        Physics physics;
        long samples;
        NativeThundercrashControlSampler.Completed source;
        EmoteClient.Sample pose;
        Session(GuardianActionMotion motion){this.motion=motion;parameters=sampler.newParameters();}
    }

    static void resources(NativeThundercrashControlSampler prepared){clear();sampler=prepared;}
    public static void clear(){SESSIONS.clear();PHYSICS.clear();world=null;}
    public static void release(Player player){SESSIONS.remove(player.getId());}

    /** A swept MC body, not a ray from the camera. This also includes entities
     * and does not alter the authoritative server collision/damage decision. */
    private static boolean intersects(AABB obstacle,AABB body,Vec3 delta){
        Vec3 center=body.getCenter();
        AABB expanded=obstacle.inflate(body.getXsize()/2,body.getYsize()/2,body.getZsize()/2);
        return expanded.contains(center)||expanded.clip(center,center.add(delta)).isPresent();
    }
    private static void inputs(Player player,Physics state){
        if(state.tick==player.tickCount)return;
        state.tick=player.tickCount;state.queries++;
        Vec3 velocity=(player==Minecraft.getInstance().player?player.getDeltaMovement():
                new Vec3(player.getX()-player.xo,player.getY()-player.yo,player.getZ()-player.zo)).scale(20);
        state.vertical=(float)NativeSkillMetric.sourceUnits(velocity.y);
        // Authoritative Thundercrash disables gravity during flight. The
        // source's one-second prediction uses that actual MC velocity.
        Vec3 delta=velocity.scale(sampler.predictionSeconds());
        AABB body=player.getBoundingBox(),sweep=body.expandTowards(delta);
        boolean hit=false;
        for(var shape:player.level().getBlockCollisions(player,sweep)){
            for(var box:shape.toAabbs())if(intersects(box,body,delta)){hit=true;break;}
            if(hit)break;
        }
        if(!hit)for(var entity:player.level().getEntities(player,sweep,e->e.isPickable()&&!e.isSpectator())){
            if(intersects(entity.getBoundingBox(),body,delta)){hit=true;break;}
        }
        state.collision=hit?1:0;
    }

    /** Raw 4CCB1AAA input shared by the motion and effect owners. A source
     * filter owns its own history; this method never returns a filtered pose
     * channel in place of the actual MC swept-body query. */
    public static float collisionPrediction(Player player,long actualPaidIdentity){
        return physics(player,actualPaidIdentity).collision;
    }
    private static Physics physics(Player player,long actualPaidIdentity){
        var current=Minecraft.getInstance().level;
        if(world!=current){clear();world=current;}
        if(world==null||player.level()!=world||!player.isAlive()||player.isRemoved())
            throw new IllegalStateException("Thundercrash prediction requires its actual live actor");
        long paid=GuardianActionIdentity.cast(actualPaidIdentity);
        var state=PHYSICS.get(player.getId());
        if(state==null||state.owner!=player||state.paid!=paid){state=new Physics(player,paid);PHYSICS.put(player.getId(),state);}
        inputs(player,state);return state;
    }
    /** Called by the paid presentation owner at END/STOP, independently of
     * the flight animation ending when contact starts. */
    public static void releasePhysics(Player player,long actualPaidIdentity){
        var state=PHYSICS.get(player.getId());
        if(state!=null&&state.owner==player&&state.paid==GuardianActionIdentity.cast(actualPaidIdentity))PHYSICS.remove(player.getId());
    }

    public static EmoteClient.Sample presentation(Player player,float partial){
        var current=Minecraft.getInstance().level;
        if(world!=current){clear();world=current;}
        var motion=GuardianActionClient.motion(player);
        if(world==null||player.level()!=world||!player.isAlive()||player.isRemoved()
                ||GuardianActionClient.actionKind(player)!=18||motion==null||motion.definition().action()!=18){release(player);return null;}
        var active=motion.sample(world.getGameTime(),partial,true);
        if(!active.active()){release(player);return null;}
        var state=SESSIONS.get(player.getId());
        if(state==null||state.motion!=motion){state=new Session(motion);SESSIONS.put(player.getId(),state);}
        float elapsed=motion.elapsedTicks(world.getGameTime(),partial);
        if(state.pose!=null&&state.elapsed==elapsed)return state.pose;
        state.physics=physics(player,GuardianActionClient.actionInstance(player));
        float dt=Float.isNaN(state.elapsed)?0:Math.max(0,(elapsed-state.elapsed)/20);
        state.prediction=sampler.prediction(state.prediction,state.physics.collision,dt);
        state.parameters.begin(dt,Map.of("4B2EED7B",state.prediction),
                Map.of(5,new float[]{0,0,state.physics.vertical,0}),Map.of());
        // Source fixed clocks have separate durations. They start at the
        // accepted flight publication, never at the preceding cast's start.
        float seconds=elapsed/20;
        state.source=sampler.sampleElapsed(seconds,state.parameters);
        state.pose=new EmoteClient.Sample(GuardianPoseComposition.frozen(state.source.values()),0,active.weight());
        state.elapsed=elapsed;state.samples++;return state.pose;
    }
    static GuardianActionClient.MotionFrame fullBody(Player player,GuardianActionClient.MotionFrame frame,float partial){
        if(frame.definition().action()!=18)return frame;
        var pose=presentation(player,partial);if(pose==null)return frame;
        return new GuardianActionClient.MotionFrame(frame.definition(),pose.clip(),
                new GuardianActionPlayback.Sample(0,pose.weight(),true),frame.sourceTime());
    }
    public static Map<String,Object> snapshot(Player player){
        var state=SESSIONS.get(player.getId());
        if(state==null||state.source==null)return Map.of("consumed",false);
        return Map.of("consumed",true,"action",18,"source_action","1C22E18E","elapsed_ticks",state.elapsed,
                "samples",state.samples,"physics_queries",state.physics.queries,"MC_collision",state.physics.collision,
                "filtered_collision",state.prediction[0],"layer_phases",state.source.layerPhases(),"layer_weights",state.source.layerWeights());
    }
    private NativeThundercrashMotion(){}
}
