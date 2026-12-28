package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorSelection;
import com.atlanticpho.destiny2mod.ability.NativeSolarComponentRoot;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildFeedbackSource;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.LongSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Concrete MC inputs shared by Work27/29/75. Registers real scene candidates and
 * local feedback recipients against the same source registry as every child actor.
 * It owns no new renderer, event subscriber, gameplay damage or native global pool. */
final class NativeSolarMcTargetScene implements AutoCloseable {
    private final NativeSolarActorScene actors;
    private final NativeSolarMcChildScene children;
    private final ClientLevel level;
    private final Entity castOwner;
    private final LongSupplier now;
    private final NativeSolarMcSpatialScene spatial;
    private final NativeSolarMcTargets targets;
    private final NativeSolarMcFeedback feedback;
    private final NativeSolarMcLocalEvents events;
    private final Map<Entity,Integer> published=new IdentityHashMap<>();
    private final Map<Integer,External> external=new LinkedHashMap<>();
    private NativeSolarChildFactory factory;
    private boolean closed;
    NativeSolarMcTargetScene(NativeSolarActorScene scene,NativeSolarMcChildScene childScene,ClientLevel world,
                            Entity owner,LongSupplier sourceNow,NativeSolarFloatMath math) {
        actors=Objects.requireNonNull(scene);children=Objects.requireNonNull(childScene);level=Objects.requireNonNull(world);
        castOwner=Objects.requireNonNull(owner);now=Objects.requireNonNull(sourceNow);
        // MC collision layers: all solid blocks participate in source LOS/ground
        // casts; fluids are excluded. These are host policy, not D2 material bits.
        spatial=new NativeSolarMcSpatialScene(actors,level,owner,0x7fffffff,0);
        feedback=new NativeSolarMcFeedback(actors,math,now,owner.getUUID().hashCode());
        targets=new NativeSolarMcTargets(actors,children,spatial,feedback::enqueueWork29);
        events=new NativeSolarMcLocalEvents(actors,this::localPlayer);
    }
    NativeSolarTargetActorInputs inputs(){return targets.inputs();}
    NativeSolarMcSpatialScene spatial(){return spatial;}
    NativeSolarWork29Scene.Recipients recipients(){return targets.recipients();}
    NativeSolarMcFeedback feedback(){return feedback;}
    NativeSolarActorSelection.Context context(int entity){return targets.context(entity);}
    void bindFactory(NativeSolarChildFactory shared) {
        if(factory!=null&&factory!=shared)throw new IllegalArgumentException("Shared child factory changed");
        if(factory!=null)return;factory=Objects.requireNonNull(shared);
        for(int entity:published.values())factory.bindOriginalRelation(entity,List.of(actors.originalEntityMainOwner4C(entity)),List.of(),List.of());
    }
    void publishOwned(NativeSolarChildActors.Node node){targets.publishOwned(node);}
    /** Factory already publishes the cast owner; reuse its identity, frame and collider. */
    void publishExisting(int sourceEntity,Entity entity) {
        if(published.containsKey(entity))return;
        if(actors.originalMcColliderForEntity(sourceEntity)==null)actors.bindOriginalMcCollider(sourceEntity,entity);
        targets.publishMcCollider(sourceEntity,entity,0x00bffcc1);
        published.put(entity,sourceEntity);
        if(factory!=null)factory.bindOriginalRelation(sourceEntity,List.of(actors.originalEntityMainOwner4C(sourceEntity)),List.of(),List.of());
    }
    /** Once per whole-skill MC frame, before any Work29 sphere queries. */
    void frame() {
        if(closed)return;
        for(Entity entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(level).colliders()) {
            if(entity.isRemoved()||!(entity instanceof LivingEntity||entity instanceof Projectile))continue;
            Integer id=published.get(entity);
            if(id==null) {
                Integer shared=actors.originalEntityForMcCollider(entity);
                if(shared!=null){publishExisting(shared,entity);continue;}
                var identity=children.allocateOriginalIdentity();id=identity.sourceId();
                // External MC entities have no extracted component/tag allocation.
                actors.actors().publish(id,identity.allocation(),0,-1,0,null,id);
                var state=new External(id,entity);external.put(id,state);
                actors.bindOriginalExternalEntity(id,state);
                actors.storeOriginalAttachmentQuery(id,new NativeSolarActorScene.Attachment(-1,null,children.originalEntityPoseProvider(id)));
                actors.storeOriginalSocketCache3(id,null);
                children.bindMcExternal(id,entity,(carrier,partial,space)->new NativeSolarMcActorGraphBridge.Pose(
                        space.positionFromMc(carrier.position()),space.vectorFromMc(carrier.getDeltaMovement().scale(20)),
                        space.directionFromMc(carrier.getLookAngle()),space.directionFromMc(new Vec3(0,1,0))),
                        state.revision,new NativeSolarMcChildScene.TargetPolicy(Set.of(),false,entity.isSpectator()));
                actors.bindOriginalMcCollider(id,entity);publishExisting(id,entity);
            }
            var state=external.get(id);if(state!=null)state.capture();
        }
        for(var it=published.entrySet().iterator();it.hasNext();) {
            var row=it.next();if(!row.getKey().isRemoved())continue;
            var actor=actors.actors().require(row.getValue());actor.storeOriginalFlags4(actor.flags4()|4);
            for(var related:actors.children().originalOwnersOfEntity(row.getValue()))
                actors.children().retireOriginalComponentOwner(related.actor().sourceId());
            targets.retireMcCollider(row.getValue());
            if(external.remove(row.getValue())!=null)retireExternal(row.getValue());
            else actors.retireOriginalMcCollider(row.getValue());
            it.remove();
        }
        targets.publishPlayerRows();
        events.frame();
    }
    NativeSolarWork29Scene.Runtime runtime(NativeSolarChildActors.Node node,NativeSolarActorScene.Sequence routes) {
        return new NativeSolarWork29Scene.Runtime() {
            @Override public NativeSolarActorSelection.Context originalSelectionContext() {
                Integer entity=actors.originalEntityForMcCollider(castOwner);
                return targets.context(Objects.requireNonNull(entity,"MC caster target context not published"));
            }
            @Override public float originalSelectorRange10fb30(){return 0;} // No frozen selector uses its range bit.
            @Override public float originalTime446fe0(){return com.atlanticpho.destiny2mod.ability.NativeSolarFeedbackClock.sourceSeconds(now.getAsLong());}
            @Override public long originalNow181b60(){return now.getAsLong();}
            @Override public int originalPolicy304(){return 0;} // MC uses the shared bounded job queue, no native per-player queue policy.
            @Override public boolean originalPriority854870(){return castOwner==Minecraft.getInstance().player;}
            @Override public long original847700Context(){return node.actor().allocation();}
        };
    }
    NativeSolarWork75.Scene localEvents(NativeSolarChildActors.Node node,NativeSolarActorScene.Sequence routes){return events.forSequence(node,routes);}
    void enqueueComponentFeedback(int feedbackTag,int recipient,float[] sourceDirection,float strength) {
        feedback.enqueueComponent(feedbackTag,recipient,sourceDirection,strength);
    }
    void enqueueChildContactFeedback(int component,int recipient,float[] sourceDirection,Vec3 sourceOrigin,float normalizedMCstrength) {
        actors.actors().require(recipient);Objects.requireNonNull(sourceOrigin);
        //MC publishes the actual local-camera6F2BB0 recipient independently.
        //It has no original1612350.flag40 record or2C3E action receiver. Each
        //of these ten frozen3FB8 rows requires one of those providers, so its
        //EDC9C0 sound action is inactive before any resource can be selected.
        //This does not suppress the separate16EB590 ->EDB360 ->E88E70 feedback.
        for(var row:NativeSolarChildFeedbackSource.actions(component))
            if(NativeSolarChildFeedbackSource.actionReceiverAdmitted(row,false,false))
                throw new IllegalArgumentException("New child action requires its actual MC recipient/audio mapping");
        feedback.enqueueChildComponent(component,recipient,sourceDirection,normalizedMCstrength);
    }
    int localPlayer() {
        var player=Minecraft.getInstance().player;if(player==null)return -1;
        Integer id=actors.originalEntityForMcCollider(player);return id==null?-1:id;
    }
    private final class External implements NativeSolarActorScene.ExternalEntity {
        final int entity;final Entity carrier;final NativeSolarComponentRoot root=new NativeSolarComponentRoot(0);
        int revision;Vec3 position;float yaw,pitch;
        External(int entity,Entity carrier){this.entity=entity;this.carrier=carrier;position=carrier.position();yaw=carrier.getYRot();pitch=carrier.getXRot();}
        void capture() {
            if(!position.equals(carrier.position())||yaw!=carrier.getYRot()||pitch!=carrier.getXRot()) {
                position=carrier.position();yaw=carrier.getYRot();pitch=carrier.getXRot();revision++;
                children.updateMcExternalRevision(entity,revision);
            }
        }
        @Override public NativeSolarWork33.Pose originalPose() {
            Vec3 p=actors.sourceSpace().positionFromMc(carrier.position());
            Vec3 f=actors.sourceSpace().directionFromMc(carrier.getLookAngle()).normalize();
            var q=new Quaternionf().rotationTo(1,0,0,(float)f.x,(float)f.y,(float)f.z);
            return new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1);
        }
        @Override public int originalRevision48(){return revision;}
        @Override public int originalMainOwner4C(){return entity;}
        @Override public NativeSolarComponentRoot originalComponentRoot(int owner){if(owner!=entity)throw new IllegalArgumentException();return root;}
    }
    private void retireExternal(int entity){
        if(factory!=null)factory.retireExternal(entity);
        children.retireMcExternal(entity);
        actors.retireOriginalExternalEntity(entity);
        actors.actors().retire(entity);
    }
    @Override public void close() {
        if(closed)return;closed=true;feedback.close();events.close();
        for(int entity:external.keySet()) { targets.retireMcCollider(entity);retireExternal(entity); }
        external.clear();published.clear();
    }
}
