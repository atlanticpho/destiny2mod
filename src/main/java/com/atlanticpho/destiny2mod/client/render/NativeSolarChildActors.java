package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorScope;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorCreationFlags;
import com.atlanticpho.destiny2mod.ability.NativeSolarB11FLifecycle;
import com.atlanticpho.destiny2mod.ability.NativeSolarB11FAdmission;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildGroupProperties;
import com.atlanticpho.destiny2mod.ability.NativeSolarComponentRoot;
import com.atlanticpho.destiny2mod.ability.NativeSolarComponentConditionSources;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarPhysicsCreation;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Shared source actor allocations for the whole Solar skill. Unregistered.
 * Each child owns its frame, components, graph and lifetime while retaining an
 * actual MC carrier for world/camera sampling. Source IDs are never MC entity IDs. */
final class NativeSolarChildActors {
    record Identity(int sourceId,long allocation) {}
    record Weak(int sourceId,long allocation) {
        static Weak invalid() { return new Weak(-1,-1L); }
    }
    record Removal(int entityActor2C,int weakComponentOwner24,int entityMainOwner4C) {}
    record ComponentAllocation(Prepared request,NativeSolarChildActorSources.Component component,int entity,int pendingOwner) {}
    interface Identities {
        Identity allocateOriginalIdentity();
        void releaseOriginalIdentity(Identity actualUnusedIdentity);
    }
    interface Admission {
        /**144B1B0 receives the real newly allocated component-owner ID before any preinitializer. */
        boolean admitOriginal(Prepared request,int actualEntity,int actualPendingOwner);
    }
    interface DestructionSequence {
        void startOriginal();
        boolean runningOriginal();
    }
    /** Actual scene/component-query inputs. Their source sentinels are not guessed from MC visibility. */
    interface Scene {
        NativeSolarActorState.TagComponent queryActual977A(Prepared request);
        boolean originalAuthority(Node actor);
        int actualPlayerActor(Node actor);
        int[] actualAttachedTargets(Node actor,int componentTag);
        Removal actualRemovalIdentity(Node actor,int componentTag);
        /**63C100 removes a component owner from an entity; it need not retire that entity. */
        void removeOriginalComponentOwner(int actualEntityActor,int actualWeakComponentOwner);
        DestructionSequence resolveOriginal918C(Node actor,int componentTag);
        NativeSolarPhysicsCreation.Context actualPhysicsContext(Node actor,Prepared request);
        /** Bind actual getters, original component/sequence callbacks and all remaining owned state. */
        void assembleOriginalComponents(Node actor,Prepared request);
        /** Actual DD0E0 enumeration order, including an explicitly empty query result. */
        List<NativeSolarGraphOwner.EntityGraph> actualEntityGraphQuery(Node actor);
        /** Actual D78D0 anchor for the entity, including its related component owners. */
        NativeSolarGraphOwner originalGraphAnchor(int actualEntity2C);
        /** Actual source-space pose of a selected entity whose main owner is outside this container. */
        NativeSolarMcActorGraphBridge.Pose actualExternalEntityPose(int actualEntity2C);
        int actualExternalEntityPoseRevision48(int actualEntity2C);
        void sourceLifetimeChanged(Node actor,int componentTag);
        void sourceLifetimeInitialized(Node actor,int componentTag);
        void sourceActorDirty(Node actor);
        void sourcePlayerCounterChanged(int actualPlayer,int originalOffset,int value);
        void originalActorRetired(Node actor);
    }

    /** Source CD2DC0 result plus the actual creation-scene fields used by641D60. */
    static final class Prepared implements NativeSolarWork16.Prepared {
        final NativeSolarChildActorSources.Wrapper source;
        final Entity carrier;
        int publicationFlags4;
        final int componentRootFlags0;
        final int definitionFlags94;
        final boolean allowInactive54;
        final int creation64;
        NativeSolarPhysicsCreation.Payload motion8621;
        final Map<Integer,NativeSolarPhysicsCreation.State> preinitializedPhysics=new LinkedHashMap<>();
        final NativeSolarNamedGraph.CreationContext creation=new NativeSolarNamedGraph.CreationContext();
        final Map<Integer,NativeSolarB11FAdmission.Result> b11fAdmission=new LinkedHashMap<>();
        NativeSolarWork16.Frame frame;
        int ownership=-1,relation20=-1,flags6C;

        Prepared(NativeSolarChildActorSources.Wrapper actualWrapper,Entity actualCarrier,NativeSolarWork16.Frame actualFrame,
                 int actualPublicationFlags4,int actualComponentRootFlags0,boolean originalAllowInactive54,
                 int originalCreation64,int originalFlags6C,NativeSolarPhysicsCreation.Payload actual8621) {
            source=actualWrapper;carrier=Objects.requireNonNull(actualCarrier);
            frame=Objects.requireNonNull(actualFrame);publicationFlags4=actualPublicationFlags4;
            componentRootFlags0=actualComponentRootFlags0;
            definitionFlags94=source.definitionFlags94();allowInactive54=originalAllowInactive54;
            creation64=originalCreation64;flags6C=originalFlags6C;
            boolean ownsPhysics=source.ownsSchema(0x80808646);
            if(!ownsPhysics&&actual8621!=null)throw new IllegalArgumentException("8621 requires this actor's actual8646 component");
            motion8621=actual8621==null?null:actual8621.copy();
        }
        /** Fields proven by160E0B0, after the caller has resolved the actual9AD8 wrapper.
         * Live publication/root flags remain the result of actual staged component callbacks. */
        static Prepared fromOriginalCd2dc0(NativeSolarChildActorSources.Wrapper wrapper,Entity carrier,NativeSolarWork16.Frame frame,
                                          int actualPublicationFlags4,int actualComponentRootFlags0) {
            var defaults=new NativeSolarActorCreationFlags.Context();
            return new Prepared(wrapper,carrier,frame,actualPublicationFlags4,actualComponentRootFlags0,
                    defaults.allowInactive54,defaults.physics64,defaults.flags6C,null);
        }
        @Override public void frame(NativeSolarWork16.Frame value) { frame=Objects.requireNonNull(value); }
        @Override public NativeSolarWork16.Frame frame() { return frame; }
        @Override public void ownership(int actor) { ownership=actor; }
        @Override public void setFlag6c(int mask) { flags6C|=mask; }
        @Override public void relationActor20(int actor) { relation20=actor; }
        @Override public int definitionFlags94() { return definitionFlags94; }
        @Override public boolean allowInactive54() { return allowInactive54; }
        @Override public NativeSolarNamedGraph.CreationContext creation95b99() { return creation; }
        void admittedOriginalB11F(int componentTag,NativeSolarB11FAdmission.Result actualResult) {
            if(source.component(componentTag).definitionSchema()!=0x8080B11F||!actualResult.admitted())
                throw new IllegalArgumentException("A rejected or unowned status effect cannot be assembled");
            if(b11fAdmission.putIfAbsent(componentTag,actualResult)!=null)
                throw new IllegalArgumentException("Original preinitialization was already recorded");
        }
        void initializeOriginal264c90(int componentTag,NativeSolarPhysicsCreation.Context actualContext) {
            if(source.component(componentTag).definitionSchema()!=0x80808646)
                throw new IllegalArgumentException("Original8646 component required");
            if(preinitializedPhysics.putIfAbsent(componentTag,NativeSolarPhysicsCreation.initialize(
                    NativeSolarChildActorSources.originalPhysics(componentTag),actualContext,motion8621))!=null)
                throw new IllegalArgumentException("Original physics preinitializer ran twice");
        }
        @Override public NativeSolarWork16.MotionPayload findPayload(int schema,int component) {
            if(schema!=0x80808621||component!=0x80808646)throw new IllegalArgumentException("Unowned creation payload query");
            var physics=source.components().stream().filter(c->c.definitionSchema()==component).findFirst();
            if(physics.isEmpty())return null;
            if(motion8621==null)motion8621=NativeSolarChildActorSources.originalPhysicsPayload(physics.get().tag());
            return motion8621::work16;
        }
    }

    final class Node implements NativeSolarMcActorGraphBridge.PoseOwner {
        @Override public NativeSolarMcActorGraphBridge.Pose actualSourcePose(net.minecraft.world.entity.Entity carrier,
                float partial,NativeSolarMcActorGraphBridge.Space sourceSpace){return pose();}
        private final NativeSolarActorState.Actor actor;
        private final Entity carrier;
        private final NativeSolarChildActorSources.Wrapper source;
        private final int ownership;
        private final boolean ownsEntity;
        private NativeSolarWork16.Frame frame;
        private Vec3 sourceVelocity=Vec3.ZERO;
        private NativeSolarGraphOwner graphOwner;
        private final Map<Integer,Object> components=new LinkedHashMap<>();
        private final Map<Integer,NativeSolarB11FLifecycle> effects=new LinkedHashMap<>();
        private final Map<Integer,DestructionSequence> destruction=new LinkedHashMap<>();
        private final Map<Integer,NativeSolarSequenceOwner> sequences=new LinkedHashMap<>();
        private final Map<Integer,NativeSolarTypedWorkFactory> workFactories=new LinkedHashMap<>();
        private boolean initialized,retiring;
        private int publication340,publication341;
        private final NativeSolarComponentRoot componentRoot;
        private boolean bindingsApplied;
        private Integer poseRevision48;

        private Node(NativeSolarActorState.Actor actor,Prepared request,boolean ownsEntity) {
            this.actor=actor;source=request.source;carrier=request.carrier;frame=request.frame;ownership=request.ownership;
            this.ownsEntity=ownsEntity;
            componentRoot=new NativeSolarComponentRoot(request.componentRootFlags0);
            //1458370..145837E zeroes the new entity's fullE0 bytes before component callbacks.
            //No write replaces48 in1458320; later actual pose writers remain independent.
            if(ownsEntity)poseRevision48=0;
        }
        NativeSolarActorState.Actor actor() { return actor; }
        NativeSolarGraphOwner graphOwner() { return graphOwner; }
        Entity carrier() { return carrier; }
        int originalOwnership() { return ownership; }
        int originalEntity2C() { return actor.originalEntity2C(); }
        boolean ownsOriginalEntity() { return ownsEntity; }
        int originalComponentRootFlags0() { return componentRoot.originalFlags0(); }
        NativeSolarComponentRoot originalComponentRoot() { return componentRoot; }
        int wrapperTag() { return source.tag(); }

        // Only the pose destinations call a provider. Other stores in B9EFE0
        // had no reader. The 918C destruction lookups are in NativeSolarMcChildScene.
        boolean applyOriginalB9efe0(NativeSolarChildFactory.Publications scene) {
            if(bindingsApplied)throw new IllegalStateException("Original wrapper bindings were already applied");
            bindingsApplied=true;
            return switch(source.tag()){
                case 0x80A5A77F -> scene.originalEntityPoseProvider(originalEntity2C()).admitsOriginal(SINGLE_POSE);
                case 0x80C372C1 -> ((NativeSolarSockets.PoseProvider)component(0x80C3727E)).admitsOriginal(SINGLE_POSE);
                case 0x80C304C9 -> scene.originalEntityPoseProvider(originalEntity2C()).admitsOriginal(EMPTY_POSE)
                        &&scene.originalEntityPoseProvider(originalEntity2C()).admitsOriginal(SINGLE_POSE);
                default -> true;
            };
        }
        private static final NativeSolarSockets.PoseRequirement EMPTY_POSE=new NativeSolarSockets.PoseRequirement(0,-1,0);
        private static final NativeSolarSockets.PoseRequirement SINGLE_POSE=new NativeSolarSockets.PoseRequirement(1,-1,0);
        /** The actual per-component DA1F0 callback publishes its own relative20 storage. */
        @NativeRenderLayout.FrameEntry
        NativeSolarComponentRoot.Conditions initializeOriginalDa1f0(int componentTag) {
            source.component(componentTag);
            return componentRoot.initializeOriginalDa1f0(NativeSolarComponentConditionSources.require(componentTag));
        }
        NativeSolarWork16.Frame frame() { return frame; }
        /** Entity48 belongs to the actual entity, including when this is a related component owner. */
        int originalPoseRevision48() {
            if(!ownsEntity) {
                Node main=entityMainOwners.get(actor.originalEntity2C());
                return main==null?scene.actualExternalEntityPoseRevision48(actor.originalEntity2C())
                        :main.originalPoseRevision48();
            }
            return Objects.requireNonNull(poseRevision48,"Original entity48 has not been initialized by its actual writer");
        }
        void storeOriginalPoseRevision48(int actualRevision) {
            if(!ownsEntity) {
                Node main=entityMainOwners.get(actor.originalEntity2C());
                if(main==null)throw new IllegalStateException("External entity48 must be written through its actual scene owner");
                main.storeOriginalPoseRevision48(actualRevision);
            } else poseRevision48=actualRevision;
        }
        List<NativeSolarChildActorSources.Component> sourceComponents() { return source.components(); }
        Object component(int sourceTag) { return components.get(sourceTag); }
        NativeSolarB11FLifecycle effect(int sourceTag) {
            return Objects.requireNonNull(effects.get(sourceTag),"Actual owned B11F instance is absent");
        }
        /** The original source motion/contact/attachment callback supplies this actor's current pose. */
        void storeOriginalPose(NativeSolarWork16.Frame actualFrame,Vec3 actualSourceVelocity) {
            frame=Objects.requireNonNull(actualFrame);sourceVelocity=Objects.requireNonNull(actualSourceVelocity);
        }
        NativeSolarMcActorGraphBridge.Pose pose() {
            if(!ownsEntity) {
                Node main=entityMainOwners.get(actor.originalEntity2C());
                return main==null?Objects.requireNonNull(scene.actualExternalEntityPose(actor.originalEntity2C())):main.pose();
            }
            float[] p=frame.positionAndScale();
            var axes=NativeSolarSpawnTransform.axes(frame.quaternion());
            float[] up=NativeSolarSpawnTransform.rotate(frame.quaternion(),new float[]{0,0,1,0});
            return new NativeSolarMcActorGraphBridge.Pose(new Vec3(p[0],p[1],p[2]),sourceVelocity,
                    xyz(axes.forward()),xyz(up));
        }
        /** Additional actual component ports are installed against their exact owned resource. */
        void bindOriginalComponent(int sourceTag,Object runtime) {
            source.component(sourceTag);
            if(components.putIfAbsent(sourceTag,Objects.requireNonNull(runtime))!=null)
                throw new IllegalArgumentException("Original component already has an instance");
        }
        void bindOriginalSequence(int componentTag,NativeSolarSequenceOwner runtime) {
            var declaration=source.component(componentTag);
            if(declaration.definitionSchema()!=0x80808179)
                throw new IllegalArgumentException("Original sequence component expected");
            bindOriginalComponent(componentTag,runtime);sequences.put(componentTag,runtime);
        }
        /** Shares the same live40E0 fields with source recovery/hit callbacks and graph getters. */
        void bindOriginalChildGroup(NativeSolarChildGroupProperties.Root actualRoot) {
            int tag=actualRoot.component4020().componentTag;
            if(source.component(tag).definitionSchema()!=0x80803FFC)
                throw new IllegalArgumentException("Original3FFC component expected");
            bindOriginalComponent(tag,actualRoot);
            NativeSolarChildGroupGetters.bindOriginal(graphOwner,actualRoot);
        }
        NativeSolarSequenceOwner sequence(int componentTag) { return Objects.requireNonNull(sequences.get(componentTag)); }
        void bindOriginalWorkFactory(int sequenceTag,NativeSolarTypedWorkFactory factory) {
            if(source.component(sequenceTag).definitionSchema()!=0x80808179)
                throw new IllegalArgumentException("Original sequence component required");
            if(workFactories.putIfAbsent(sequenceTag,Objects.requireNonNull(factory))!=null)
                throw new IllegalArgumentException("Original sequence work factory is already bound");
        }
        NativeSolarTypedWorkFactory originalWorkFactory(int sequenceTag) {
            return Objects.requireNonNull(workFactories.get(sequenceTag),"Actual sequence work factory has not been assembled");
        }
        /** The component dispatch owner selects the actual callback stage; this is not a second scheduler. */
        void activateOriginalB11F(int componentTag) {
            var effect=effect(componentTag);
            effect.activate(scene.actualPlayerActor(this),scene.actualAttachedTargets(this,componentTag));
        }
        void initializeOriginalLifetime(int componentTag) { effect(componentTag).initializeLifetime(); }
        boolean advanceOriginalLifetime(int componentTag,long actualDeltaTicks) {
            return effect(componentTag).tickLifetime(actualDeltaTicks);
        }
        void relationChanged(int actualTarget,boolean oldParentIsSelf,boolean newParentIsSelf) {
            for(var effect:effects.values())effect.targetRelationChanged(actualTarget,oldParentIsSelf,newParentIsSelf);
        }
        void publicationBytes(int original340,int original341) {
            publication340=original340&255;publication341=original341&255;
        }
        int publication340() { return publication340; }
        int publication341() { return publication341; }
    }

    private final NativeSolarActorState.Registry registry;
    private final NativeSolarMcActorGraphBridge.Space space;
    private final Identities identities;
    private final Scene scene;
    private final Map<Integer,Node> actors=new LinkedHashMap<>();
    private final Map<Integer,Node> entityMainOwners=new LinkedHashMap<>();
    private final Map<Integer,int[]> playerCounters=new LinkedHashMap<>();
    private final List<Consumer<Node>> ownerRetirementListeners=new ArrayList<>();

    NativeSolarChildActors(NativeSolarActorState.Registry sharedRegistry,
                          NativeSolarMcActorGraphBridge.Space actualSourceSpace,
                          Identities actualIdentityAllocator,Scene actualScene) {
        registry=Objects.requireNonNull(sharedRegistry);space=Objects.requireNonNull(actualSourceSpace);
        identities=Objects.requireNonNull(actualIdentityAllocator);scene=Objects.requireNonNull(actualScene);
    }
    NativeSolarActorState.Registry registry() { return registry; }
    void onOriginalOwnerRetired(Consumer<Node> actualListener) { ownerRetirementListeners.add(Objects.requireNonNull(actualListener)); }
    Node findOriginal(int sourceId) {
        Node result=actors.get(sourceId);
        if(result==null)result=entityMainOwners.get(sourceId);
        return result==null||result.actor.retired()?null:result;
    }
    Node require(int sourceId) {
        Node result=findOriginal(sourceId);
        if(result==null)throw new IllegalArgumentException("Child allocation is not live");
        return result;
    }
    /** Live original component-owner allocation order, never a second entity identity map. */
    List<Node> originalOwnersOfEntity(int entity) {
        registry.require(entity);var result=new ArrayList<Node>();
        for(Node node:actors.values())if(node.originalEntity2C()==entity&&!node.actor.retired())result.add(node);
        return List.copyOf(result);
    }

    /**641D60 publication. Call after actual source preadmission callbacks have admitted this request. */
    Node publishOriginalActor(Prepared request,int actualParent3C) {
        return publishOriginalOwner(request,actualParent3C,false,null);
    }
    Node publishOriginalActor(Prepared request,int actualParent3C,Admission admission) {
        return publishOriginalOwner(request,actualParent3C,false,Objects.requireNonNull(admission));
    }
    /** D92C0 allocates a component owner whose root2C remains the selected entity. */
    Node publishOriginalRelatedComponent(Prepared request,int actualParent3C) {
        if(request.relation20==-1)throw new IllegalArgumentException("D92C0 requires an actual selected entity");
        registry.require(request.relation20);
        return publishOriginalOwner(request,actualParent3C,true,null);
    }
    Node publishOriginalRelatedComponent(Prepared request,int actualParent3C,Admission admission) {
        if(request.relation20==-1)throw new IllegalArgumentException("D92C0 requires an actual selected entity");
        registry.require(request.relation20);
        return publishOriginalOwner(request,actualParent3C,true,Objects.requireNonNull(admission));
    }
    private Node publishOriginalOwner(Prepared request,int actualParent3C,boolean related,Admission admission) {
        int entity=request.relation20;
        Identity entityIdentity=null,owner=null;
        boolean entityPublished=false,ownerPublished=false,assembled=false;
        try {
            if(!related) {
                entityIdentity=Objects.requireNonNull(identities.allocateOriginalIdentity());
                entity=entityIdentity.sourceId();
                registry.publish(entity,entityIdentity.allocation(),request.publicationFlags4,actualParent3C,
                        request.source.tag(),scene.queryActual977A(request),entity);
                entityPublished=true;
            }
            owner=Objects.requireNonNull(identities.allocateOriginalIdentity());
            if(admission!=null&&!admission.admitOriginal(request,entity,owner.sourceId()))return null;
            var actualEntity=registry.require(entity);
            var actor=registry.publish(owner.sourceId(),owner.allocation(),actualEntity.flags4(),actualEntity.parent3C(),
                    request.source.tag(),null,entity);
            ownerPublished=true;
            Node node=new Node(actor,request,!related);actors.put(actor.sourceId(),node);
            if(!related)entityMainOwners.put(entity,node);
            node.graphOwner=NativeSolarGraphOwner.create(registry,actor,request.carrier,space,
                    node,request.creation);
            for(var component:request.source.components()) {
                if(component.definitionSchema()==0x80808646) {
                    var physics=request.preinitializedPhysics.get(component.tag());
                    if(admission!=null&&physics==null)
                        throw new IllegalStateException("264C90 must run at this component's actual DA1F0 preinitialization stage");
                    if(physics==null)physics=NativeSolarPhysicsCreation.initialize(
                        NativeSolarChildActorSources.originalPhysics(component.tag()),
                        scene.actualPhysicsContext(node,request),request.motion8621);
                    node.bindOriginalComponent(component.tag(),physics);node.sourceVelocity=xyz(physics.linear1A0);
                } else if(component.definitionSchema()==0x8080B11F) {
                    var effect=new NativeSolarB11FLifecycle(component.tag(),lifetimeScene(node,component.tag()));
                    effect.initializeOriginalFields();node.effects.put(component.tag(),effect);
                    node.bindOriginalComponent(component.tag(),effect);
                    effect.applyOriginalAdmission(request.b11fAdmission.get(component.tag()));
                }
            }
            scene.assembleOriginalComponents(node,request);
            assembled=true;
            return node;
        } finally {
            if(!assembled){
                try {
                    if(ownerPublished&&actors.containsKey(owner.sourceId()))discardOriginalPendingOwner(owner.sourceId());
                    else {
                        if(ownerPublished)registry.retire(owner.sourceId());
                        if(owner!=null)identities.releaseOriginalIdentity(owner);
                        if(entityPublished)registry.retire(entity);
                        if(entityIdentity!=null)identities.releaseOriginalIdentity(entityIdentity);
                    }
                } finally {
                    if(!related)entityMainOwners.remove(entity);
                }
            }
        }
    }

    /** After actual owned property getters have been installed; GraphOwner runs originalE2A60 dt0. */
    void initializeOriginalGraph(int sourceId) {
        Node node=require(sourceId);
        if(node.initialized)throw new IllegalStateException("Actor graph initialized twice");
        node.graphOwner.bindOriginalEntityGraphQuery(()->scene.actualEntityGraphQuery(node));
        node.graphOwner.initializeOriginalActor();node.initialized=true;
    }
    void updateOriginalGraph(int sourceId,float actualSourceTimeSeconds,float actualDeltaSeconds) {
        Node node=require(sourceId);
        if(!node.initialized)throw new IllegalStateException("Original graph initialization must precede frame callbacks");
        node.graphOwner.updateOriginalFrame(actualSourceTimeSeconds,actualDeltaSeconds);
    }
    boolean connectOriginalNamespace(int sourceId,int namespace,int otherSourceId,int otherNamespace) {
        var first=scene.originalGraphAnchor(registry.require(sourceId).originalEntity2C());
        var second=scene.originalGraphAnchor(registry.require(otherSourceId).originalEntity2C());
        if(first==null||second==null)return false;
        return NativeSolarActorScope.admitOriginalLink(first.scope(),namespace,second.scope(),otherNamespace);
    }
    Weak weakOriginal(int sourceId) {
        if(sourceId==-1)return Weak.invalid();
        var actor=registry.require(sourceId);return new Weak(sourceId,actor.allocation());
    }
    Node resolveOriginal(Weak weak) {
        if(weak.sourceId()==-1)return null;
        Node node=actors.get(weak.sourceId());
        if(node==null)node=entityMainOwners.get(weak.sourceId());
        if(node==null||node.actor.retired())return null;
        var identity=registry.require(weak.sourceId());
        return identity.allocation()==weak.allocation()?node:null;
    }
    void sourceFlagsFromRelatedDefinition(int child,boolean bit3,boolean bit4) {
        var node=require(child);
        node.componentRoot.storeOriginalFlags0((node.componentRoot.originalFlags0()&~0x18)|(bit3?8:0)|(bit4?0x10:0));
    }
    void sourceParentChanged(int child,int actualParent3C) {
        registry.require(require(child).originalEntity2C()).storeOriginalParent3C(actualParent3C);
    }

    /** Register actual A3C270 record contents before original counter callbacks occur. */
    void publishOriginalPlayerCounters(int player,int actual20,int actual24) {
        if(player==-1||playerCounters.putIfAbsent(player,new int[]{actual20,actual24})!=null)
            throw new IllegalArgumentException("Original player counter record already bound or invalid");
    }
    private void adjustPlayerCounter(int player,int offset,int delta) {
        int[] state=Objects.requireNonNull(playerCounters.get(player),"Actual source player counter record is unbound");
        int index=offset==0x20?0:offset==0x24?1:-1;
        if(index<0)throw new IllegalArgumentException("Unknown original player counter");
        state[index]+=delta;scene.sourcePlayerCounterChanged(player,offset,state[index]);
    }
    private NativeSolarB11FLifecycle.Scene lifetimeScene(Node node,int componentTag) {
        return new NativeSolarB11FLifecycle.Scene() {
            @Override public void adjustPlayerCounter(int player,int offset,int delta) { NativeSolarChildActors.this.adjustPlayerCounter(player,offset,delta); }
            @Override public boolean authority() { return scene.originalAuthority(node); }
            @Override public boolean startDestructionSequence() {
                DestructionSequence sequence=scene.resolveOriginal918C(node,componentTag);
                if(sequence==null)return false;
                node.destruction.put(componentTag,sequence);sequence.startOriginal();return true;
            }
            @Override public boolean destructionSequenceRunning() {
                var sequence=node.destruction.get(componentTag);return sequence!=null&&sequence.runningOriginal();
            }
            @Override public void lifetimeChanged() { scene.sourceLifetimeChanged(node,componentTag); }
            @Override public void initializedLifetimePublication() { scene.sourceLifetimeInitialized(node,componentTag); }
            @Override public void dirtyActor() { scene.sourceActorDirty(node); }
            @Override public void removeOriginalActor() {
                Removal removal=Objects.requireNonNull(scene.actualRemovalIdentity(node,componentTag));
                if(removal.weakComponentOwner24()==removal.entityMainOwner4C())
                    retireOriginalActor(removal.entityActor2C());
                else scene.removeOriginalComponentOwner(removal.entityActor2C(),removal.weakComponentOwner24());
            }
        };
    }
    void retireOriginalActor(int sourceId) {
        Node node=require(sourceId);
        if(node.ownsEntity) {
            int entity=node.originalEntity2C();
            for(Node related:new ArrayList<>(actors.values()))
                if(related!=node&&related.originalEntity2C()==entity)retireOriginalComponentOwner(related.actor.sourceId());
            retireOriginalComponentOwner(node.actor.sourceId());
            entityMainOwners.remove(entity);registry.retire(entity);
        } else retireOriginalComponentOwner(node.actor.sourceId());
    }
    /** Actual63C100 retirement of one related allocation, preserving its entity. */
    void retireOriginalComponentOwner(int componentOwner) {
        Node node=actors.get(componentOwner);
        if(node==null)throw new IllegalArgumentException("Original component owner is not live");
        if(node.retiring)return;node.retiring=true;
        for(var effect:new ArrayList<>(node.effects.values()))effect.deactivate(scene.actualPlayerActor(node));
        node.graphOwner.retireOriginalActor();scene.originalActorRetired(node);
        for(var listener:List.copyOf(ownerRetirementListeners))listener.accept(node);
        actors.remove(componentOwner);registry.retire(componentOwner);
    }
    /** D98D8/D98F0 after a rejected B9EFE0: no ordinary B11F deactivation callback. */
    void discardOriginalPendingOwner(int componentOwner) {
        Node node=Objects.requireNonNull(actors.get(componentOwner));
        try {
            if(node.graphOwner!=null)node.graphOwner.retireOriginalActor();
            scene.originalActorRetired(node);
            for(var listener:List.copyOf(ownerRetirementListeners))listener.accept(node);
        } finally {
        actors.remove(componentOwner);registry.retire(componentOwner);
        identities.releaseOriginalIdentity(new Identity(componentOwner,node.actor.allocation()));
        if(node.ownsEntity) {
            int entity=node.originalEntity2C();var actual=registry.require(entity);
            entityMainOwners.remove(entity);registry.retire(entity);
            identities.releaseOriginalIdentity(new Identity(entity,actual.allocation()));
        }
        }
    }
    private static Vec3 xyz(float[] v) { return new Vec3(v[0],v[1],v[2]); }
}
