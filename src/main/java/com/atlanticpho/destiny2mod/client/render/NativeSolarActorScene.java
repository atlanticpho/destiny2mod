package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarComponentRoot;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** One actual actor/frame/socket scene shared by every owned sequence. Unregistered. */
final class NativeSolarActorScene implements NativeSolarSockets.Scene,NativeSolarAudioPlacement.Scene {
    /** A source entity outside ChildActors, such as the actual controlled player or selected target. */
    interface ExternalEntity {
        NativeSolarWork33.Pose originalPose();
        int originalRevision48();
        int originalMainOwner4C();
        NativeSolarComponentRoot originalComponentRoot(int actualComponentOwner);
    }
    record Attachment(int originalActor254,float[] actualPosition2724D0,Object actualPoseInterface635DF0) {
        Attachment {
            if(actualPosition2724D0!=null) {
                if(actualPosition2724D0.length!=4)throw new IllegalArgumentException("Original attachment float4 required");
                actualPosition2724D0=actualPosition2724D0.clone();
            }
        }
        @Override public float[] actualPosition2724D0() {
            return actualPosition2724D0==null?null:actualPosition2724D0.clone();
        }
    }
    private record SocketCache(NativeSolarSockets.Model original635DF0Index3) {}
    private final NativeSolarChildActors children;
    private final NativeSolarActorState.Registry actors;
    private final NativeSolarMcActorGraphBridge.Space space;
    private final NativeSolarFloatMath math;
    private final NativeSolarSockets sockets;
    private final NativeSolarMcSockets mcSockets;
    private final Map<Integer,ExternalEntity> external=new LinkedHashMap<>();
    private final Map<Integer,SocketCache> socketCache3=new LinkedHashMap<>();
    private final Map<Integer,Attachment> attachments=new LinkedHashMap<>();
    private final Map<Long,Map<Integer,Sequence>> sequences=new LinkedHashMap<>();
    private final Map<Entity,Integer> colliders=new IdentityHashMap<>();
    private final Map<Integer,Entity> colliderCarriers=new LinkedHashMap<>();
    private float[] sourceCamera;

    NativeSolarActorScene(NativeSolarChildActors actualChildren,NativeSolarMcActorGraphBridge.Space actualSpace,
                          NativeSolarFloatMath actualMath) {
        children=Objects.requireNonNull(actualChildren);actors=children.registry();
        space=Objects.requireNonNull(actualSpace);math=Objects.requireNonNull(actualMath);
        sockets=new NativeSolarSockets(this);
        mcSockets=new NativeSolarMcSockets(this);
    }
    NativeSolarActorState.Registry actors() { return actors; }
    NativeSolarChildActors children() { return children; }
    NativeSolarMcActorGraphBridge.Space sourceSpace() { return space; }
    NativeSolarSockets sockets() { return sockets; }
    NativeSolarMcSockets mcSockets() { return mcSockets; }
    /** Only an actual collider/recipient publication binds these identities; virtual children sharing a carrier do not. */
    void bindOriginalMcCollider(int actualEntity2C,Entity actualMcCollider) {
        actors.require(actualEntity2C);Objects.requireNonNull(actualMcCollider);
        if(colliders.containsKey(actualMcCollider)||colliderCarriers.containsKey(actualEntity2C))
            throw new IllegalArgumentException("Actual source/MC collision identity is already bound");
        colliders.put(actualMcCollider,actualEntity2C);colliderCarriers.put(actualEntity2C,actualMcCollider);
    }
    Integer originalEntityForMcCollider(Entity actualMcCollider) { return colliders.get(actualMcCollider); }
    Entity originalMcColliderForEntity(int actualEntity2C) { return colliderCarriers.get(actualEntity2C); }
    void retireOriginalMcCollider(int entity) {
        var collider=colliderCarriers.remove(entity);if(collider!=null)colliders.remove(collider);
    }
    void retireOriginalExternalEntity(int entity) {
        retireOriginalMcCollider(entity);external.remove(entity);attachments.remove(entity);socketCache3.remove(entity);
    }

    /** One MC camera sample is converted once and shared by screens, lights, particles and audio. */
    void captureOriginalCamera(Camera actualCamera) {
        Vec3 p=space.positionFromMc(Objects.requireNonNull(actualCamera).getPosition());
        sourceCamera=new float[]{(float)p.x,(float)p.y,(float)p.z,1.0f};
    }
    float[] originalCameraPoint() {
        return Objects.requireNonNull(sourceCamera,"Actual MC/source camera frame is not published").clone();
    }
    void bindOriginalExternalEntity(int actualEntity,ExternalEntity actualState) {
        actors.require(actualEntity);
        if(children.findOriginal(actualEntity)!=null||external.putIfAbsent(actualEntity,Objects.requireNonNull(actualState))!=null)
            throw new IllegalArgumentException("Original external entity already has an actual frame owner");
    }
    /** Publication is explicit even for an actual635DF0 or278370 query miss. */
    void storeOriginalSocketCache3(int actualEntity,NativeSolarSockets.Model actualModelOrNull) {
        actors.require(actualEntity);
        if(actualModelOrNull!=null&&actualModelOrNull.rootEntity2C!=actualEntity)
            throw new IllegalArgumentException("Original socket cache crossed entity identity");
        socketCache3.put(actualEntity,new SocketCache(actualModelOrNull));
    }
    void storeOriginalAttachmentQuery(int actualEntity,Attachment actualResult) {
        actors.require(actualEntity);attachments.put(actualEntity,Objects.requireNonNull(actualResult));
    }
    /** Actual B9DC90/B9D910 model publication: the caller supplies the real DD3E0 order. */
    NativeSolarSockets.Model publishOriginalSocketModel(int componentTag,int actualComponentOwner,int actualEntity,
            NativeSolarSockets.PoseProvider actualPoses,List<NativeSolarSockets.Model> actualEntityModelOrder) {
        if(actors.require(actualComponentOwner).originalEntity2C()!=actualEntity)
            throw new IllegalArgumentException("Original model component owner belongs to another entity");
        var model=new NativeSolarSockets.Model(NativeSolarSocketSources.require(componentTag),actualComponentOwner,
                actualEntity,Objects.requireNonNull(actualPoses));
        model.linkOriginalOrder(List.copyOf(actualEntityModelOrder));return model;
    }
    Sequence assembleOriginalRoutes(NativeSolarChildActors.Node actualOwner,int sourceSequence,
                                    NativeSolarChildActors.Weak actualInitialB0) {
        if(actualOwner.graphOwner().actor()!=actualOwner.actor())throw new IllegalArgumentException("Actor/graph owner differs");
        var bySequence=sequences.computeIfAbsent(actualOwner.actor().allocation(),key->new LinkedHashMap<>());
        if(bySequence.containsKey(sourceSequence))throw new IllegalArgumentException("Original route owner already assembled");
        var result=new Sequence(actualOwner,sourceSequence,actualInitialB0);bySequence.put(sourceSequence,result);return result;
    }
    @Override public NativeSolarSockets.Model originalSocketComponent(int actualEntity) {
        return Objects.requireNonNull(socketCache3.get(actualEntity),"Actual635DF0 index3 query was not published")
                .original635DF0Index3();
    }
    @Override public NativeSolarWork33.Pose originalEntityPose(int actualEntity) {
        var node=children.findOriginal(actualEntity);
        if(node!=null) {
            // require(entity2C) resolves the actual main owner, not a related owner's frozen creation frame.
            var entity=children.require(node.originalEntity2C());var f=entity.frame();
            return new NativeSolarWork33.Pose(f.quaternion(),f.positionAndScale());
        }
        return Objects.requireNonNull(requireExternal(actualEntity).originalPose());
    }
    int originalEntityRevision48(int actualEntity) {
        var node=children.findOriginal(actualEntity);
        return node==null?requireExternal(actualEntity).originalRevision48():node.originalPoseRevision48();
    }
    @Override public boolean originalComponentOwnerInactive(int actualOwner) {
        var node=children.findOriginal(actualOwner);
        return node==null?requireExternal(actors.require(actualOwner).originalEntity2C())
                .originalComponentRoot(actualOwner).inactiveD7470():node.originalComponentRoot().inactiveD7470();
    }
    @Override public boolean originalRootBit(int actualOwner,int component,int index) {
        var node=children.findOriginal(actualOwner);
        var root=node==null?requireExternal(actors.require(actualOwner).originalEntity2C()).originalComponentRoot(actualOwner)
                :node.originalComponentRoot();
        return root.originalConditions(component).originalDee10(index);
    }
    @Override public int originalEntityFlags4(int actualEntity) { return actors.require(actualEntity).flags4(); }
    @Override public void invalidateOriginalEntitySockets10F0210(int actualEntity) {
        // All assembled9479 allocations retain their real entity2C, including related component owners.
        for(var owner:sequences.values())for(var sequence:owner.values())
            if(sequence.node.originalEntity2C()==actualEntity)sequence.routes.rebindSockets();
    }
    @Override public int originalEntityMainOwner4C(int actualEntity) {
        var node=children.findOriginal(actualEntity);
        return node==null?requireExternal(actualEntity).originalMainOwner4C():children.require(actualEntity).actor().sourceId();
    }
    @Override public int originalAttachment278370(int actualEntity) { return attachment(actualEntity).originalActor254(); }
    @Override public Object originalPoseInterface635DF0(int actualEntity) { return attachment(actualEntity).actualPoseInterface635DF0(); }
    private Attachment attachment(int entity) {
        return Objects.requireNonNull(attachments.get(entity),"Actual attachment/pose query results were not published");
    }
    private ExternalEntity requireExternal(int entity) {
        return Objects.requireNonNull(external.get(entity),"Actual external source entity frame is absent");
    }

    final class Sequence implements NativeSolarRoutes.Inputs {
        private final NativeSolarChildActors.Node node;
        private final int source;
        private final NativeSolarRoutes routes;
        private NativeSolarChildActors.Weak selectedB0;
        private NativeSolarAudioPlacement.WeakOwner audioOwner;
        private NativeSolarAudioParameters.SynchronizationTable synchronization;
        private boolean audioBound;
        private NativeSolarSockets.PoseProvider poseInterface148;
        private boolean poseInterface148Bound;
        private NativeSolarObjectChannels.Buffer objectChannels1A0;
        private Sequence(NativeSolarChildActors.Node actualOwner,int originalSequence,NativeSolarChildActors.Weak actualB0) {
            node=actualOwner;source=originalSequence;selectedB0=Objects.requireNonNull(actualB0);
            routes=new NativeSolarRoutes(NativeSolarRouteSources.require(source),this,math);
        }
        NativeSolarRoutes originalRoutes() { return routes; }
        void bindOriginalObjectChannels1A0(NativeSolarObjectChannels.Buffer actualBuffer) {
            if(objectChannels1A0!=null)throw new IllegalStateException("Actual6E14 object-channel buffer already bound");
            objectChannels1A0=Objects.requireNonNull(actualBuffer);
        }
        NativeSolarObjectChannels.Snapshot originalObjectChannels19107B0() {
            var buffer=Objects.requireNonNull(objectChannels1A0,"Actual6E14 source binding is not initialized");
            //A fresh MC transport allocation; its padding is never an original channel input.
            return buffer.snapshotOriginal19107B0();
        }
        int originalObjectChannelCount() {
            return Objects.requireNonNull(objectChannels1A0,"Actual6E14 source binding is not initialized").originalCountD77510();
        }
        int originalSequence() { return source; }
        void storeOriginalB0(NativeSolarChildActors.Weak actualWeak) { selectedB0=Objects.requireNonNull(actualWeak); }
        /** Actual10ED5F0/10F12A0: liveB0 first, then the source entity2C. */
        int originalSelectedEntity() {
            var selected=actors.resolveOriginal(selectedB0.sourceId(),selectedB0.allocation());
            return selected==null?node.originalEntity2C():selected.originalEntity2C();
        }
        void storeOriginalPoseInterface148(NativeSolarSockets.PoseProvider actualProviderOrNull) {
            poseInterface148=actualProviderOrNull;poseInterface148Bound=true;
        }
        @Override public NativeSolarWork33.Pose ownerPose() {
            //10F0060 passes entity2C to459780/10E87E0. B0 selects sockets and actor queries separately.
            if((node.graphOwner().originalSequenceLifecycle(source).originalFlags382()&1)!=0) {
                if(!poseInterface148Bound)throw new IllegalStateException("Actual optional148 pose query was not bound");
                if(poseInterface148!=null)return Objects.requireNonNull(poseInterface148.readOriginalPose(0,0,false));
            }
            return originalEntityPose(node.originalEntity2C());
        }
        @Override public int entityPoseRevision48() { return originalEntityRevision48(node.originalEntity2C()); }
        @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector) {
            int selected=originalSelectedEntity();
            var mc=mcSockets.bind(selected,name);
            return mc==null?sockets.bind(selected,name,selector):mc;
        }
        @Override public float[] actorAttachmentPosition() { return attachment(originalSelectedEntity()).actualPosition2724D0(); }
        List<NativeSolarWork16.Frame> originalCreationFrames(int selector,int capacity) {
            var result=new ArrayList<NativeSolarWork16.Frame>();
            for(var routed:routes.refreshed(selector,0,capacity))if((routed.flags0()&1)!=0) {
                var pose=Objects.requireNonNull(routed.pose());
                result.add(new NativeSolarWork16.Frame(pose.rotation(),pose.positionScale()));
            }
            return List.copyOf(result);
        }
        NativeSolarWork33.Pose originalScreenPointRoute(int selector) {
            return Objects.requireNonNull(routes.resolve(selector,0).pose(),"Original screen route wrote no pose");
        }
        NativeSolarWork33.Pose originalLightRoute(int selector) {
            var result=routes.refreshed(selector,0,1);
            if(result.isEmpty())throw new IllegalStateException("Original light route wrote no pose");
            return Objects.requireNonNull(result.getFirst().pose());
        }
        void bindOriginalAudioOwner(NativeSolarAudioPlacement.WeakOwner actualOwnerOrNull,
                                    NativeSolarAudioParameters.SynchronizationTable actualTableOrNull) {
            audioOwner=actualOwnerOrNull;synchronization=actualTableOrNull;audioBound=true;
        }
        NativeSolarWork6.Scene originalAudioScene() {
            return new NativeSolarWork6.Scene() {
                @Override public int selectedActor() { return originalSelectedEntity(); }
                @Override public NativeSolarWork6.Placement actorPlacement(int entity) {
                    return NativeSolarAudioPlacement.actor(entity,actors,NativeSolarActorScene.this);
                }
                @Override public NativeSolarWork6.Placement socketPlacement(int entity,int name) {
                    var mc=mcSockets.audio(entity,name);
                    return mc==null?NativeSolarAudioPlacement.socket(entity,name,actors,NativeSolarActorScene.this,sockets):mc;
                }
                @Override public NativeSolarAudioPlacement.WeakOwner audioOwner() {
                    if(!audioBound)throw new IllegalStateException("Actual10E7CE0 audio-owner query was not bound");
                    return audioOwner;
                }
                @Override public NativeSolarAudioParameters.SynchronizationTable audioSynchronization() {
                    if(!audioBound)throw new IllegalStateException("Actual mixer synchronization query was not bound");
                    return synchronization;
                }
            };
        }
    }
}
