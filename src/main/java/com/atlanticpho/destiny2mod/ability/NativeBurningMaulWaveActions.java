package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.BurningMaulWavePacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Authority for the selected185 F0 related child -> C3B4AC constructor-default W2
 * -> independent C2F31F. No generic super splash, client damage or fabricated end blast.
 * Source18 speed /24 path limit / six distance events are separate from the MC terrain
 * host below. Unknown later external CCD overrides are not asserted permanently zero. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBurningMaulWaveActions {
    public static final String HOST_POLICY="MC_LOADED_COLLIDER_GROUND_PROJECT_STEP_AND_EXACT_BARRICADE_STOP; ORIGINAL_SURFACE_STEERING_UNRECOVERED";
    public static final String CHILD_BOUNDARY="DISTANCE_ACTOR_CREATION_WITNESS_ONLY; UNPORTED_CHILD_BRANCH_REQUIRES_ORIGINAL_INPUTS; NO_GENERIC_EXPLOSION";
    // MC geometry/transport policies, not authored 2D53 parameters or native seconds.
    private static final double GROUND_ABOVE=1.05,GROUND_BELOW=1.25,MAX_STEP=1.01,WALL_CLEARANCE=.12;
    private static final double SOURCE_SURFACE_CLEARANCE=.035;
    private static final long MC_TRACKING_REPLAY_TICKS=200;

    private record Key(UUID owner,long attack){}
    private record Ground(Vec3 point,Vec3 normal,int failure){}
    private record Step(Vec3 point,Vec3 normal,int failure){}
    public record Snapshot(long cast,long attack,long hitTick,Double sourceBornTick,double sourceAge,
        Vec3 position,Vec3 forward,Vec3 normal,double travelledSource,int nextDistanceEvent,boolean born,
        boolean moving,int stopReason,long lastTick,String collisionHost){}
    public record Retirement(long cast,long attack,long tick,double sourceAge,double travelledSource,int distanceEvents,int reason){}
    private static final class Wave {
        final ServerPlayer owner;final ServerLevel level;final NativeBurningMaulAttackActions.Attack attack;
        final long hitTick;double bornTick;final List<BurningMaulWavePacket> children=new ArrayList<>();
        double clock,travelled;Vec3 point,forward,normal=new Vec3(0,1,0);int nextEvent,stopReason;
        boolean born,moving;long stoppedAt=-1;BurningMaulWavePacket birth,latest;
        Wave(ServerPlayer p,NativeBurningMaulAttackActions.Attack a){owner=p;level=p.serverLevel();attack=a;
            hitTick=level.getGameTime();clock=hitTick;}
    }
    private static final Map<Key,Wave> WAVES=new LinkedHashMap<>();

    private static Snapshot snapshot(Wave w){return new Snapshot(w.attack.parent(),w.attack.identity(),w.hitTick,w.born?w.bornTick:null,age(w),
        w.point,w.forward,w.normal,w.travelled,w.nextEvent,w.born,w.moving,w.stopReason,w.level.getGameTime(),HOST_POLICY);}
    /** Register the actual185 HitActions source parent; HeavyRegions owns its actual Work2 callback. */
    public static void begin(ServerPlayer owner,NativeBurningMaulAttackActions.Attack attack){
        if(attack.action()!=185)return;
        if(!attack.secondary()||attack.identity()<=0||attack.identity()==attack.parent())throw new IllegalArgumentException("Actual185 heavy source action required");
        var key=new Key(owner.getUUID(),attack.identity());if(WAVES.containsKey(key))return;
        var wave=new Wave(owner,attack);if(!valid(wave))throw new IllegalStateException("Same owner/cast/action required for the selected Maul advancing child");

        WAVES.put(key,wave);
    }
    public static void ended(ServerPlayer owner,long parent){
        for(var row:List.copyOf(WAVES.entrySet()))if(row.getValue().owner==owner&&row.getValue().attack.parent()==parent){
            stop(row.getValue(),BurningMaulWavePacket.PARENT_ENDED);WAVES.remove(row.getKey(),row.getValue());
        }
    }
    private static boolean valid(Wave w){
        var p=w.owner;var state=NativeRoamingSupers.trackingState(p);
        return p.isAlive()&&!p.isRemoved()&&!p.hasDisconnected()&&p.serverLevel()==w.level&&GuardianPlayerInstances.canPublish(p)
            &&state!=null&&state.inventoryHash()==2747500760L&&state.castIdentity()==w.attack.parent();
    }
    private static boolean actionValid(Wave w){
        var action=GuardianActionAuthority.tracking(w.owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        return action!=null&&action.instance()==w.attack.identity()&&action.action()==185;
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var row:List.copyOf(WAVES.entrySet())){
            var w=row.getValue();long now=w.level.getGameTime();
            if(!valid(w)){stop(w,BurningMaulWavePacket.OWNER_INVALID);WAVES.remove(row.getKey(),w);continue;}
            if(w.stoppedAt>=0){if(now-w.stoppedAt>=MC_TRACKING_REPLAY_TICKS)WAVES.remove(row.getKey(),w);continue;}
            if(now>=w.attack.start()+w.attack.duration()||!actionValid(w)){
                stop(w,BurningMaulWavePacket.ACTION_EXPIRED);WAVES.remove(row.getKey(),w);continue;
            }
            if(!w.born){w.clock=now;continue;} // only the actual original Work2 callback may create it
            advanceTo(w,now);
        }
    }
    /** Called solely after original C3B4AC Work1 normal query completion and the
     * selected G3/W2 source cursor. Authored wait and cursor transitions remain
     * in the existing sequence interpreter, not a second independent countdown. */
    public static void sourceCreated(ServerPlayer owner,NativeBurningMaulAttackActions.Attack attack,double sourceAge){
        var w=WAVES.get(new Key(owner.getUUID(),attack.identity()));
        if(w==null||w.attack.parent()!=attack.parent()||!valid(w)||w.stoppedAt>=0)
            throw new IllegalStateException("Missing actual same-source Maul wave creation parent");
        if(w.born)throw new IllegalStateException("Duplicate actual Maul Work2 creation");
        if(!Double.isFinite(sourceAge)||sourceAge+1e-7<NativeBurningMaulWaveSource.delaySeconds())
            throw new IllegalArgumentException("Original Maul wait/cursor not reached");
        w.bornTick=w.hitTick+sourceAge*20d;w.clock=w.bornTick;
        if(w.bornTick>w.level.getGameTime()+1e-7)throw new IllegalStateException("Future Maul creation callback");
        born(w);advanceTo(w,w.level.getGameTime());
    }
    private static void advanceTo(Wave w,double now){
        double start=w.clock;
        // Anchor every third-tick boundary to the beginning of this interval.
        // Adding 1/3 repeatedly to an absolute world clock leaves a false fourth step.
        for(int step=1;w.clock<now&&w.stoppedAt<0;step++){
            double end=substepEnd(start,step,now);
            if(w.moving&&end>w.clock)advance(w,(end-w.clock)/20d,end);
            w.clock=end;
        }
        if(w.clock>start&&w.born&&w.moving)publish(w,BurningMaulWavePacket.MOVE,-1,0f,w.point,w.normal,0);
    }
    static double substepEnd(double start,int step,double now){return Math.min(now,start+step/3d);}
    private static void born(Wave w){
        // The related parent follows current owner C0/D0+aim until this actual creation.
        // Source local X uses the current aim frame. Terrain travel then flattens it in
        // the MC host, instead of claiming the original surface-steering runtime.
        Vec3 aim=w.owner.getLookAngle().normalize();
        Vec3 heading=aim.multiply(1,0,1);
        if(heading.lengthSqr()<1e-10)heading=Vec3.directionFromRotation(0,w.owner.getYRot());
        w.forward=heading.normalize();var offset=NativeBurningMaulWaveSource.creationOffsetSource();
        if(offset.y()!=0f||offset.z()!=0f)throw new IllegalStateException("Unimplemented selected Maul source-local creation frame");
        Vec3 sourcePoint=w.owner.position().add(aim.scale(NativeSkillMetric.blocks(offset.x())));
        Ground ground=ground(w,sourcePoint);w.point=ground.point();w.normal=ground.normal();w.born=true;w.moving=true;
        w.birth=publish(w,BurningMaulWavePacket.BORN,-1,0f,w.point,w.normal,0);
        if(ground.failure()!=0)stop(w,ground.failure());
    }
    private static Ground ground(Wave w,Vec3 point){
        if(!w.level.hasChunkAt(BlockPos.containing(point)))return new Ground(point,new Vec3(0,1,0),BurningMaulWavePacket.CHUNK_UNAVAILABLE);
        var hit=w.level.clip(new ClipContext(point.add(0,GROUND_ABOVE,0),point.add(0,-GROUND_BELOW,0),
            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,w.owner));
        if(hit.getType()==HitResult.Type.MISS)return new Ground(point,new Vec3(0,1,0),BurningMaulWavePacket.GROUND_UNAVAILABLE);
        Vec3 at=hit.getLocation().add(0,NativeSkillMetric.blocks(SOURCE_SURFACE_CLEARANCE),0);
        if(Math.abs(at.y-point.y)>MAX_STEP)return new Ground(point,new Vec3(0,1,0),BurningMaulWavePacket.STEP_TOO_HIGH);
        return new Ground(at,Vec3.atLowerCornerOf(hit.getDirection().getNormal()),0);
    }
    private static Step terrainStep(Wave w,double sourceDistance){
        Vec3 next=w.point.add(w.forward.scale(NativeSkillMetric.blocks(sourceDistance)));
        Ground ground=ground(w,next);if(ground.failure()!=0)return new Step(w.point,w.normal,ground.failure());
        Vec3 destination=ground.point();double height=Math.max(w.point.y,destination.y)+WALL_CLEARANCE;
        Vec3 from=new Vec3(w.point.x,height,w.point.z),to=new Vec3(destination.x,height,destination.z);
        var block=w.level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,w.owner));
        var barrier=BarricadeEntity.trace(w.level,from,to);
        Vec3 hit=null,normal=null;
        if(block.getType()!=HitResult.Type.MISS){hit=block.getLocation();normal=Vec3.atLowerCornerOf(block.getDirection().getNormal());}
        if(barrier!=null&&(hit==null||from.distanceToSqr(barrier.getLocation())<from.distanceToSqr(hit))){
            hit=barrier.getLocation();normal=w.forward.scale(-1);
        }
        if(hit==null)return new Step(destination,ground.normal(),0);
        double segment=from.distanceTo(to),fraction=segment>1e-10?Math.clamp(from.distanceTo(hit)/segment,0d,1d):0;
        // A tiny MC numerical backoff keeps the authority point on its side of a wall.
        fraction=Math.max(0,fraction-1e-6/Math.max(segment,1e-6));
        return new Step(w.point.lerp(destination,fraction),normal,BurningMaulWavePacket.BLOCKED);
    }
    private static void advance(Wave w,double seconds,double endClock){
        double requested=Math.min(NativeBurningMaulWaveSource.speedSource()*seconds,NativeBurningMaulWaveSource.maxDistanceSource()-w.travelled);
        if(requested<=0)return;
        Vec3 from=w.point;Step step=terrainStep(w,requested);Vec3 destination=step.point();
        double distance=NativeSkillMetric.sourceUnits(from.distanceTo(destination));
        double remaining=NativeBurningMaulWaveSource.maxDistanceSource()-w.travelled;
        if(distance>remaining){destination=from.lerp(destination,remaining/distance);distance=remaining;}
        double previous=w.travelled,next=previous+distance;
        var events=NativeBurningMaulWaveSource.events();
        while(w.nextEvent<events.size()&&events.get(w.nextEvent).distanceSource()<=next+1e-6){
            var event=events.get(w.nextEvent);double f=distance>1e-12?Math.clamp((event.distanceSource()-previous)/distance,0d,1d):0;
            Vec3 carrierPoint=from.lerp(destination,f);
            Vec3 childPoint=carrierPoint.add(w.forward.scale(NativeSkillMetric.blocks(event.forwardOffsetSource())));
            // Original offset1 is a forward position offset, never a zero/one scale.
            // This witness does not admit any unprovided terminal actor subbranch.
            var packet=packet(w,BurningMaulWavePacket.DISTANCE,w.nextEvent,event.forwardOffsetSource(),childPoint,step.normal(),0,
                (w.clock+(endClock-w.clock)*f-w.bornTick)/20d,event.distanceSource());
            w.children.add(packet);publish(w,packet);w.nextEvent++;
        }
        w.point=destination;w.normal=step.normal();w.travelled=next;w.clock=endClock;
        if(step.failure()!=0)stop(w,step.failure());
        else if(w.travelled+1e-6>=NativeBurningMaulWaveSource.maxDistanceSource()){
            w.travelled=NativeBurningMaulWaveSource.maxDistanceSource();stop(w,BurningMaulWavePacket.DISTANCE_LIMIT);
        }
    }
    private static double age(Wave w){return w.born?Math.max(0,(w.clock-w.bornTick)/20d):0;}
    private static BurningMaulWavePacket packet(Wave w,int stage,int ordinal,float offset,Vec3 point,Vec3 normal,int reason,double age,double travelled){
        int definition=stage==BurningMaulWavePacket.DISTANCE?parseTag(NativeBurningMaulWaveSource.events().get(ordinal).actor()):0x80C2F31F;
        int sequence=stage==BurningMaulWavePacket.DISTANCE?-1:0x80C3B41E;
        long tick=w.level.getGameTime();
        return new BurningMaulWavePacket(w.owner.getId(),w.attack.parent(),w.attack.identity(),185,stage,ordinal,definition,sequence,
            tick,tick,w.bornTick,(float)Math.max(0,age),(float)travelled,offset,stage!=BurningMaulWavePacket.STOP,reason,point,w.forward,normal);
    }
    private static int parseTag(String tag){return (int)Long.parseUnsignedLong(tag,16);}
    private static BurningMaulWavePacket publish(Wave w,int stage,int ordinal,float offset,Vec3 point,Vec3 normal,int reason){
        var p=packet(w,stage,ordinal,offset,point,normal,reason,age(w),w.travelled);publish(w,p);return p;
    }
    private static void publish(Wave w,BurningMaulWavePacket p){
        if(!p.valid())throw new IllegalStateException("Invalid actual Maul wave witness: "+p);
        if(p.stage()!=BurningMaulWavePacket.DISTANCE)w.latest=p;

        for(var viewer:w.level.players())if(viewer==w.owner||viewer.distanceToSqr(w.point)<96*96)send(viewer,p);
    }
    private static void send(ServerPlayer viewer,BurningMaulWavePacket p){
        if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(BurningMaulWavePacket.TYPE))
            NetworkHandler.sendToClientPlayer(p.publishedAt(Math.max(p.serverTick(),viewer.serverLevel().getGameTime())),viewer);
    }
    private static void stop(Wave w,int reason){
        if(w.stoppedAt>=0)return;w.stoppedAt=w.level.getGameTime();w.stopReason=reason;w.moving=false;
        if(w.born)publish(w,BurningMaulWavePacket.STOP,-1,0f,w.point,w.normal,reason);

    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(!(event.getEntity() instanceof ServerPlayer viewer))return;
        for(var w:WAVES.values())if(w.level==viewer.serverLevel()&&event.getTarget()==w.owner&&w.birth!=null){
            send(viewer,w.birth);for(var child:w.children)send(viewer,child);if(w.latest!=w.birth)send(viewer,w.latest);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){WAVES.clear();}
    private NativeBurningMaulWaveActions(){}
}
