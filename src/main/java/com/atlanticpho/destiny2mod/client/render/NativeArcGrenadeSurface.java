package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildFeedbackClock;

/** A source sequence owns its material queries and their queued responses. */
final class NativeArcGrenadeSurface implements NativeFistsSurfaceResponse.Host,NativeFistsWholeAudio.Host,NativeFistsMcFeedback.RecipientProvider {
    private static final float[] RECIPIENT_FORWARD={0,0,1,0};
    private final net.minecraft.world.entity.Entity owner;
    private final long inventory,paid;
    private final NativeArcGrenadePhases.Definition definition;
    private final NativeArcGrenadeParticles particles;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeThermiteSourceTimeline.Host inputs;
    private final List<NativeArcGrenadePhases.Phase> children;
    private boolean closed;
    private final ArrayDeque<Runnable> pending=new ArrayDeque<>();
    private final NativeFistsSurfaceResponse response;
    private final NativeFistsWholeAudio.Unit sound;
    private NativeFistsMcFeedback.Unit feedback;
    private final NativeFistsMcFeedback.SourceSet feedbackSources;

    NativeArcGrenadeSurface(NativeArcGrenadePhases.Phase phase,Map<Integer,NativeFistsSurfaceResponse.Definition> sources,
                            NativeFistsMcAudioPlayback.PreparedSource sounds,NativeFistsMcFeedback.SourceSet feedbackSources){
        this(phase.owner,phase.inventory,phase.paid,phase.definition,phase.particles,phase.timeline,phase,phase.children,sources,sounds,feedbackSources);
    }
    NativeArcGrenadeSurface(net.minecraft.world.entity.Entity owner,long inventory,long paid,
                            NativeArcGrenadePhases.Definition definition,NativeArcGrenadeParticles particles,
                            NativeThermiteSourceTimeline timeline,NativeThermiteSourceTimeline.Host inputs,List<NativeArcGrenadePhases.Phase> children,
                            Map<Integer,NativeFistsSurfaceResponse.Definition> sources,
                            NativeFistsMcAudioPlayback.PreparedSource sounds,NativeFistsMcFeedback.SourceSet feedbackSources){
        this.owner=owner;this.inventory=inventory;this.paid=paid;this.definition=definition;
        this.particles=particles;this.timeline=timeline;this.inputs=inputs;this.children=children;
        this.feedbackSources=feedbackSources;
        sound=new NativeFistsWholeAudio.Unit(this,NativeFistsWork6Sources::require,sounds,inventory);
        response=new NativeFistsSurfaceResponse(this,sources);
    }
    NativeSolarSequenceOwner.Callbacks callbacks(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        return response.create(work,clock);
    }
    void dispatch(){while(!pending.isEmpty())pending.removeFirst().run();}
    void frame(){
        if(!timeline.active()&&response.released())sound.endPaidOwner("surface requests consumed");
        sound.frame(sourceNow());
        if(feedback!=null){
            if(!timeline.active())feedback.endPaidOwner("impact timeline completed");
            feedback.frame(sourceNow());
        }
    }
    boolean released(){return pending.isEmpty()&&response.released()&&sound.released()&&(feedback==null||feedback.released());}
    void close(){closed=true;if(feedback!=null)feedback.hardStop("impact removed");pending.clear();response.hardStop("grenade impact removed");sound.hardStop("grenade impact removed");}

    void feedback(NativeThundercrashEffects.Contact contact,int sourceOffset){
        var poses=particles.poses(contact.frame());
        if(poses.isEmpty())return;
        var pose=poses.getFirst();
        var frame=new NativeSolarWork16.Frame(pose.rotation(),pose.positionScale());
        var request=NativeThundercrashContacts.feedbackRequest(contact,frame,this,sourceOffset,particles.actorId(),actualSelectedActorFrame());
        if(request==null)return;
        if(feedback==null)feedback=feedbackSources==null?new NativeFistsMcFeedback.Unit(this):new NativeFistsMcFeedback.Unit(this,feedbackSources);
        feedback.enqueue(request);
    }
    NativeSolarSequenceOwner.Callbacks actorFeedback(NativeFistsWork13.Definition source){
        if(feedback==null)feedback=feedbackSources==null?new NativeFistsMcFeedback.Unit(this):new NativeFistsMcFeedback.Unit(this,feedbackSources);
        return new NativeFistsWork13(source,feedback).callbacks();
    }
    public List<NativeFistsWork13.Recipient> actualRecipients(NativeFistsWork13.Definition source){
        var viewer=Minecraft.getInstance().player;
        if(viewer!=owner||viewer==null)return List.of();
        return List.of(new NativeFistsWork13.Recipient(owner.getId(),viewer.getId(),viewer.getId(),actualSelectedActorFrame().positionScale(),new float[4]));
    }
    public boolean actualLocalRecipient(NativeFistsWork13.Recipient recipient){
        var player=Minecraft.getInstance().player;return player!=null&&recipient.recipientActor()==player.getId();
    }
    public NativeSolarWork33.Pose actualLocalRecipientPose(){
        var mc=Minecraft.getInstance();var player=mc.player;float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        var pose=NativeSolarMcActorGraphBridge.actualMcEntityPose().actualSourcePose(player,partial,space());
        double yaw=Math.toRadians(player.getViewYRot(partial));
        var left=space().directionFromMc(new Vec3(Math.cos(yaw),0,Math.sin(yaw))).normalize();
        return new NativeSolarWork33.Pose(NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(vector(pose.forward().normalize(),0),vector(left,0),math()),vector(pose.position(),1));
    }
    private static float[] vector(Vec3 xyz,float w){return new float[]{(float)xyz.x,(float)xyz.y,(float)xyz.z,w};}
    public NativeSolarChildFeedbackClock.Vector actualRecipientPlaneNormal(){return new NativeSolarChildFeedbackClock.Vector(0,0,1);}
    public NativeSolarChildFeedbackClock.Vector actualRecipientForward(){
        var look=Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector();
        var direction=space().directionFromMc(new Vec3(look.x(),look.y(),look.z()));
        return new NativeSolarChildFeedbackClock.Vector((float)direction.x,(float)direction.y,(float)direction.z);
    }
    public int nextOriginalRandomState(){var rng=particles.random;rng.originalNextUpper16();return rng.state();}

    static void selectRecipients(NativeArcGrenadePhases.Phase parent,NativeArcGrenadePhases.SpatialQuery request,NativeArcGrenadePhases.Definition child){
        var particles=parent.particles;
        for(var pose:particles.poses(request.selector())){
            var p=pose.positionScale();
            double radius=request.radius()*p[3]/com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
            if(radius<=0)continue;
            var origin=particles.space.positionToMc(p[0],p[1],p[2]);
            var area=new net.minecraft.world.phys.AABB(origin.x-radius,origin.y-radius,origin.z-radius,origin.x+radius,origin.y+radius,origin.z+radius);
            double radiusSquared=radius*radius;
            for(var target:parent.owner.level().getEntitiesOfClass(LivingEntity.class,area,t->!t.isRemoved())){
                if(target.getBoundingBox().distanceToSqr(origin)>radiusSquared)continue;
                var instance=new NativeArcGrenadePhases.Phase(parent.owner,parent.inventory,parent.paid,null,target.position(),child,target.getUUID().hashCode());
                instance.recipient=target;
                instance.particles.aspectOwner=particles.aspectOwner;
                var point=target.position();double scale=particles.space.unitsPerBlock();
                instance.creationDirection=NativeSolarSpawnTransform.normalizedOr(new float[]{(float)((point.x-origin.x)*scale),(float)(-(point.z-origin.z)*scale),(float)((point.y-origin.y)*scale),0},RECIPIENT_FORWARD,particles.resources.math());
                var toOrigin=origin.subtract(target.getEyePosition()).normalize();
                float dot=(float)target.getViewVector(1).dot(toOrigin);
                instance.flashStrength=request.angle().sample(dot,null);
                instance.particles.recipient(target,instance.flashStrength,instance.lifetime);
                instance.start(0);
                parent.children.add(instance);
            }
        }
    }

    public int sequence(){return definition.sequence();}
    public long actualSourceOwner(){return paid;}
    public long actualPaidCast(){return paid;}
    public UUID actualPaidOwnerUuid(){return owner.getUUID();}
    public long actualCauseEvent(){return particles.sourceNow()+1;}
    public long sourceNow(){return particles.sourceNow();}
    public LivingEntity actualControlledSourceActor(){return (LivingEntity)owner;}
    public NativeSolarMcSpace space(){return particles.space;}
    public NativeSolarFloatMath math(){return particles.resources.math();}
    public List<NativeSolarWork33.Pose> actualSourceFrames(int selector){
        var frames=particles.poses(selector);
        if(sequence()!=0x80C3369F&&sequence()!=0x80C33DED)return frames;
        // MC supplies a feet/landing position without the impact actor's normal.
        // Orient only the Work30 ray into the floor. Preserve the actor basis
        // for the surface creator and all the other works. Step off the exact
        // collision plane so clip can report the face under a grounded actor.
        var p=frames.getFirst().positionScale();
        p[2]+=0.001f;
        float[] down=NativeSolarSpawnTransform.fromOriginalForwardUp(
                new float[]{0,0,-1,0},new float[]{1,0,0,0},math());
        return List.of(new NativeSolarWork33.Pose(down,p));
    }
    public NativeSolarWork33.Pose actualSelectedActorFrame(){return particles.ownerPose();}
    public NativeFistsWholeAudio.Unit audio(){return sound;}
    public void enqueueActualSurfaceCreator(Runnable operation){pending.addLast(operation);}
    public boolean actualAllocationRetired(){return closed;}
    public void allocateActualSurfaceChild(int wrapper,NativeSolarWork16.Frame frame,Map<Integer,NativeSolarWork33.Pose> external,
                                          Map<String,float[]> creation,Map<String,Object> source){

        NativeArcGrenadePhases.surfaceChild(owner,inventory,paid,particles.space,children,particles.aspectOwner,wrapper,frame,external);
    }
    public float[] currentBoundInput(int index){
        float v=inputs.scalar(definition.plan().boundKey(index));
        return new float[]{v,v,v,v};
    }
    public NativeSolarRoutes.Socket bindSocket(int name,int selector){return particles.bindSocket(name,selector);}
}
