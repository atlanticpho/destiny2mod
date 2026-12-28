package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarChildContactMotion;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildController;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildSteering;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildTargetSource;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarPhysicsCreation;
import com.atlanticpho.destiny2mod.ability.NativeSolarTargetClock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** C304C9's actual cast-owned MC motion/contact/2DCC continuation.
 * The original controller, curves, shared RNG, steering and pending gates stay
 * together. MC supplies one live target body per virtual child, its displacement,
 * block/entity contacts and accepted-cast authority; no client gameplay damage.
 * The original specialized335F9/36519 material classes have no MC counterpart.
 * MC solid/actor contacts enter the authored A721 base collision family only.
 */
final class NativeSolarMcChildTargets implements AutoCloseable {
    record Continuation(NativeSolarChildActors.Node originalOwner,int wrapper,
                        NativeSolarWork16.Frame frame,NativeSolarNamedGraph.CreationContext creation) {}
    private record Hit(int entity,int kind,Vec3 point,Vec3 normal,float fraction) {}
    // Explicit MC world-gravity input: the accepted grenade's server adapter
    // uses .035 blocks/tick^2. Source space is meters/second, +Z is MC up.
    // C304 owner194 is authored1; its198/19C/1A0/1A4/1A8/1B4 are all0.
    private static final float MC_GRAVITY=0.035f*20.0f*20.0f;
    private final NativeSolarActorScene actors;
    private final NativeSolarMcTargetScene targets;
    private final NativeSolarMcChildScene children;
    private final NativeSolarFloatMath math;
    private final NativeSolarWorkClock.SharedRandom random;
    private final Consumer<Continuation> publish;
    private final IntConsumer retire;
    private final Map<Integer,Entry> entries=new LinkedHashMap<>();

    NativeSolarMcChildTargets(NativeSolarActorScene actors,NativeSolarMcTargetScene targets,
            NativeSolarMcChildScene children,NativeSolarFloatMath math,NativeSolarWorkClock.SharedRandom random,
            Consumer<Continuation> publish,IntConsumer retire) {
        this.actors=Objects.requireNonNull(actors);this.targets=Objects.requireNonNull(targets);
        this.children=Objects.requireNonNull(children);this.math=Objects.requireNonNull(math);
        this.random=Objects.requireNonNull(random);this.publish=Objects.requireNonNull(publish);this.retire=Objects.requireNonNull(retire);
    }
    void bind(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request) {
        if(node.actor().wrapperTag()!=NativeSolarChildTargetSource.OWNER)return;
        if(!node.ownsOriginalEntity()||node.component(NativeSolarChildTargetSource.COMPONENT)!=null)
            throw new IllegalArgumentException("C304 target must own its actual independent entity/component");
        var entry=new Entry(node,request);
        if(entries.putIfAbsent(node.actor().sourceId(),entry)!=null)throw new IllegalArgumentException("C304 target already bound");
        node.bindOriginalComponent(NativeSolarChildTargetSource.COMPONENT,entry.target);
        node.bindOriginalComponent(0x80C304C1,entry.steering);
    }
    void retire(int owner){entries.remove(owner);}
    void frame(long deltaTicks,long now) {
        float delta=NativeSolarWorkClock.ticksToSeconds(deltaTicks);
        if(!(delta>0))return;
        for(var entry:List.copyOf(entries.values()))if(!entry.node.actor().retired()&&!entry.finished)entry.frame(delta,now);
    }
    @Override public void close(){entries.clear();}

    private final class Entry implements NativeSolarChildController.Scene,NativeSolarChildSteering.Publication {
        final NativeSolarChildActors.Node node;
        final NativeSolarPhysicsCreation.State physics;
        final NativeSolarNamedGraph.CreationContext creation=new NativeSolarNamedGraph.CreationContext();
        final NativeSolarTargetClock.Target clock=new NativeSolarTargetClock.Target();
        final NativeSolarChildController.Target target;
        final NativeSolarChildSteering.State steering=new NativeSolarChildSteering.State(null);
        final NativeSolarChildController controller;
        Hit contact;
        long lastContact=-1;
        Vec3 lastNormal=Vec3.ZERO;
        boolean finished,ownerTermination,contactDispatchTerminated;
        Entry(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request) {
            this.node=node;physics=(NativeSolarPhysicsCreation.State)Objects.requireNonNull(node.component(0x80C30946));
            creation.copyOriginalFrom(request.creation95b99());
            // Original29B5@2880 is zeroed ages/counts/pending, F0 absent,
            // contact115=1, timestamp118=-1. BDFF90 subsequently sets160 bits0/24.
            // No original authority lifetime modifier or optional creation3C is supplied by MC.
            clock.limit108=0;clock.limit10C=NativeSolarChildTargetSource.DEFINITION_AGE_GATE_6C;
            clock.limit110=NativeSolarChildTargetSource.DEFINITION_TERMINAL_70;
            clock.mode114=NativeSolarChildTargetSource.DEFINITION_TERMINAL_MODE_78;
            clock.flags160=1|(1<<24);
            var initial=vector(physics.linear1A0);
            if(request.motion8621==null)initial=motion(node.pose().forward().scale(Float.intBitsToFloat(0x3F4CCCCD)));
            target=new NativeSolarChildController.Target(clock,initial,new NativeSolarChildContactMotion.Vector(0,0,0),
                    new NativeSolarChildContactMotion.Vector(0,0,0),1,0,0,0,0,0,(byte)0,(byte)1,-1,false);
            controller=new NativeSolarChildController(List.of(target),(offset,input)->NativeSolarMcChildTargetSources.scalar(offset,input,0),
                    NativeSolarMcChildTargetSources.directions(),math,new NativeSolarChildController.RandomStream() {
                        @Override public int state(){return random.state();}
                        @Override public void state(int value){
                            // C52590 advances the same enclosing stream exactly twice.
                            random.originalNextUpper16();random.originalNextUpper16();
                            if(random.state()!=value)throw new IllegalStateException("Original contact RNG stream diverged");
                        }
                    },this);
        }
        void frame(float delta,long now) {
            var pose=node.pose();var position=pose.position();var forward=pose.forward();
            // No target lock/remembered-point creation payload is present in this
            // MC Work16 path. The source mode3 no-target branch is still updated.
            var steered=NativeSolarChildSteering.ownerStep(steering,new NativeSolarChildSteering.Frame(delta,
                    NativeSolarChildSteering.periodicSeconds(now),steer(position),steer(forward),steer(target.velocity1F0),null,
                    false,false,children.originalAuthority(node),true,finished,false,
                    lastContact<0?null:NativeSolarWorkClock.ticksToSeconds(now-lastContact),steer(lastNormal)),math,this);
            if(NativeSolarTargetClock.canEnterOriginalBDBEB0(clock)&&(clock.flags160&(1<<23))==0) {
                // BD8F80: source gravity194 remains1, optional1E1 drag is absent,
                // 1B4 distance cap is0; integrate the mean old/new velocity.
                Vec3 previous=vec(motion(steered)),velocity=previous.add(0,0,-MC_GRAVITY*delta);
                Vec3 next=position.add(previous.add(velocity).scale(0.5f*delta));
                target.velocity1F0=motion(velocity);target.motion200=motion(velocity);
                // BE7060 computes the actual elapsed interval before BD5C90.
                // The serialized initializer is0; this is its real MC frame write.
                target.factor13C=delta;target.remaining140=0;
                target.displacement210=motion(next);
                var hit=contactDispatchTerminated?null:cast(position,next);
                if(hit!=null) {
                    contact=hit;lastContact=now;lastNormal=hit.normal();
                    target.displacement210=motion(hit.point());
                    storePose(hit.point(),velocity);
                    Entity collider=hit.entity()==-1?null:actors.originalMcColliderForEntity(hit.entity());
                    boolean actorPresent=collider!=null;
                    boolean damageable=collider instanceof LivingEntity&&collider.isAlive()&&!collider.isSpectator();
                    // Explicit MC input: actual body/health/team replace original
                    // actor-resource predicates. They are not D2 type identities.
                    int relation=collider==null?-1:collider.isAlliedTo(node.carrier())?1:0;
                    float speed=(float)velocity.length();
                    float incidence=speed==0?0:(float)Math.max(0,Math.min(1,-velocity.dot(hit.normal())/speed));
                    float angle=math.arcCosine(incidence);
                    var originalContact=new NativeSolarChildController.Contact(0,true,hit.kind(),motion(hit.normal()),motion(forward),
                            angle,incidence,now,false,hit.fraction(),damageable,0,0);
                    controller.contact(target,originalContact,tag->tag==0x80C3A721,offset->{
                        int word=switch(offset){case 7616,11360,15104->0x80;case 7064,10808,14552->0x4904;case 6512,10256,14000->0x100;
                            default->throw new IllegalArgumentException("Unowned C304 action");};
                        // All nine additional frozen action gates are absent;
                        // original probability expression is literal1.
                        return NativeSolarChildTargetSource.word28(word,actorPresent,damageable,damageable,
                                collider==null?0:NativeSolarMcTargets.mcType(collider),relation);
                    });
                    storePose(vec(target.displacement210),vec(target.velocity1F0));
                } else storePose(next,velocity);
            }
            NativeSolarTargetClock.markAfterOriginalBE7060Update(clock);
            NativeSolarTargetClock.advanceOriginalCounters(clock,delta);
            NativeSolarTargetClock.applyOriginalSecondaryAgeBranch(clock);
            var terminal=NativeSolarTargetClock.applyOriginalTerminalBranch(clock,NativeSolarChildTargetSource.DEFINITION_COUNT_THRESHOLD_74);
            if(terminal==NativeSolarTargetClock.TerminalContinuation.CALL_BDE040)requestOwnerTermination();
            if(!ownerTermination&&NativeSolarTargetClock.needsOriginalBE76B0(clock))continuePending();
            if(ownerTermination&&!finished){finished=true;retire.accept(node.actor().sourceId());}
        }
        private void continuePending() {
            switch(NativeSolarTargetClock.originalBE76B0PendingRoute(clock.pendingC0)) {
                case CHECK_BDA9A0 -> {
                    if(!NativeSolarTargetClock.originalBDA9A0Gate(clock,0,0)
                            ||!NativeSolarTargetClock.canEnterOriginalBDA0E0(clock,children.originalAuthority(node)))return;
                    // This source has no pending1 override. Its immutable reference
                    // pair is checked with the target program at installation.
                    var copied=new NativeSolarNamedGraph.CreationContext();copied.copyOriginalFrom(creation);
                    publish.accept(new Continuation(node,NativeSolarChildTargetSource.ACTOR_FALLBACK,node.frame(),copied));
                    NativeSolarTargetClock.clearAfterSuccessfulOriginalBE76B0(clock);
                    finished=true;retire.accept(node.actor().sourceId());
                }
                case FINISH_BE7A39 -> {finished=true;retire.accept(node.actor().sourceId());}
                case SPECIAL_OWNER_BE770B -> throw new IllegalStateException("C304 has no authored pending3 producer in this MC cast");
                case RETURN_ORIGINAL_TRUE -> NativeSolarTargetClock.clearAfterSuccessfulOriginalBE76B0(clock);
            }
        }
        private void storePose(Vec3 point,Vec3 velocity) {
            var old=node.frame();float[] p=old.positionAndScale();
            var next=new NativeSolarWork16.Frame(old.quaternion(),new float[]{(float)point.x,(float)point.y,(float)point.z,p[3]});
            if(!point.equals(node.pose().position()))node.storeOriginalPoseRevision48(node.originalPoseRevision48()+1);
            node.storeOriginalPose(next,velocity);
            physics.linear1A0=new float[]{(float)velocity.x,(float)velocity.y,(float)velocity.z,0};
            physics.moving290=velocity.lengthSqr()>0;
        }
        @Override public void terminal9(NativeSolarChildController.Target target,NativeSolarChildController.Contact c,int action,int component) {
            if(component!=NativeSolarChildTargetSource.TERMINAL_9_FALLBACK)throw new IllegalArgumentException();
            if(contact.entity()!=-1)targets.enqueueChildContactFeedback(component,contact.entity(),
                    new float[]{c.normal().x(),c.normal().y(),c.normal().z(),0},contact.point(),1);
        }
        @Override public void publishDefinition(NativeSolarChildController.Target target,int offset){markOwnerChanged();}
        @Override public void bindContact(NativeSolarChildController.Target target,NativeSolarChildController.Contact c){lastContact=c.original181B60Timestamp();lastNormal=vec(c.normal());}
        @Override public void dispatchContact(NativeSolarChildController.Target target,NativeSolarChildController.Contact c,int mode,int payload18){bindContact(target,c);markOwnerChanged();}
        @Override public void dispatchKind2Contact(NativeSolarChildController.Target target,NativeSolarChildController.Contact c){bindContact(target,c);markOwnerChanged();}
        @Override public void requestDispatchTermination(NativeSolarChildController.Target target){contactDispatchTerminated=true;}
        @Override public void requestOwnerTermination(){ownerTermination=true;}
        @Override public void publishOriginalMotionInterface(NativeSolarChildController.Target target){storePose(node.pose().position(),vec(target.velocity1F0));markOwnerChanged();}
        @Override public void clearOriginalTarget(){contact=null;}
        @Override public void selectOriginalTarget(int actor){actors.actors().require(actor);}
        @Override public void markOwnerChanged(){children.sourceActorDirty(node);}

        private Hit cast(Vec3 fromSource,Vec3 toSource) {
            if(fromSource.equals(toSource))return null;
            var space=actors.sourceSpace();Vec3 from=space.positionToMc(fromSource),to=space.positionToMc(toSource);
            var level=node.carrier().level();var delta=to.subtract(from);double square=delta.lengthSqr();
            var block=level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,node.carrier()));
            Hit result=null;double best=1;
            if(block.getType()!=HitResult.Type.MISS) {
                best=block.getLocation().subtract(from).dot(delta)/square;
                Vec3 normal=new Vec3(block.getDirection().getStepX(),block.getDirection().getStepY(),block.getDirection().getStepZ());
                result=new Hit(-1,0,space.positionFromMc(block.getLocation()),space.directionFromMc(normal),(float)best);
            }
            for(Entity entity:level.getEntities(node.carrier(),new AABB(from,to).inflate(0.001),
                    e->(e instanceof LivingEntity||e instanceof Projectile)&&e.isAlive()&&!e.isRemoved()&&!e.isSpectator())) {
                Integer id=actors.originalEntityForMcCollider(entity);if(id==null)continue;
                var box=entity.getBoundingBox();var point=box.contains(from)?java.util.Optional.of(from):box.clip(from,to);
                if(point.isEmpty())continue;double fraction=point.get().subtract(from).dot(delta)/square;
                if(fraction<0||fraction>best||result!=null&&fraction==best)continue;
                best=fraction;Vec3 normal=normal(box,point.get(),delta);
                result=new Hit(id,NativeSolarMcTargets.mcType(entity),space.positionFromMc(point.get()),space.directionFromMc(normal),(float)fraction);
            }
            return result;
        }
    }
    private static Vec3 normal(AABB box,Vec3 point,Vec3 direction) {
        double[] distances={Math.abs(point.x-box.minX),Math.abs(point.x-box.maxX),Math.abs(point.y-box.minY),
                Math.abs(point.y-box.maxY),Math.abs(point.z-box.minZ),Math.abs(point.z-box.maxZ)};
        int face=0;for(int i=1;i<6;i++)if(distances[i]<distances[face])face=i;
        if(box.contains(point)&&distances[face]>0.001)return direction.lengthSqr()==0?Vec3.ZERO:direction.normalize().scale(-1);
        return switch(face){case 0->new Vec3(-1,0,0);case 1->new Vec3(1,0,0);case 2->new Vec3(0,-1,0);
            case 3->new Vec3(0,1,0);case 4->new Vec3(0,0,-1);case 5->new Vec3(0,0,1);default->throw new AssertionError();};
    }
    private static NativeSolarChildContactMotion.Vector vector(float[] v){return new NativeSolarChildContactMotion.Vector(v[0],v[1],v[2]);}
    private static NativeSolarChildContactMotion.Vector motion(Vec3 v){return new NativeSolarChildContactMotion.Vector((float)v.x,(float)v.y,(float)v.z);}
    private static NativeSolarChildContactMotion.Vector motion(NativeSolarChildSteering.Vector v){return new NativeSolarChildContactMotion.Vector(v.x(),v.y(),v.z());}
    private static NativeSolarChildSteering.Vector steer(Vec3 v){return new NativeSolarChildSteering.Vector((float)v.x,(float)v.y,(float)v.z);}
    private static NativeSolarChildSteering.Vector steer(NativeSolarChildContactMotion.Vector v){return new NativeSolarChildSteering.Vector(v.x(),v.y(),v.z());}
    private static Vec3 vec(NativeSolarChildContactMotion.Vector v){return new Vec3(v.x(),v.y(),v.z());}
}
