package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorCreationFlags;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildEntityLifecycle;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildGroupProperties;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorTagSources;
import com.atlanticpho.destiny2mod.ability.NativeSolarPhysicsCreation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** MC scene facilities for the selected grenade's component owners. Unregistered.
 * Source ids/allocations are MC-side identities, deliberately separate from Entity ids.
 * Authority means an accepted server grenade snapshot. Native thread, scene allocation,
 * replication and authority-record engines are replaced by this explicit MC scene.
 */
final class NativeSolarMcChildScene implements NativeSolarChildActors.Scene,
        NativeSolarChildActors.Identities,NativeSolarChildFactory.Publications,NativeSolarChildAdmission.Queries {
    interface Assemblies {
        void assembleOriginalComponents(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request);
        /** B9EFE0 has finished before this callback. Owns the actual source initialization order. */
        void initializeOriginalComponents(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request);
        void retireOriginalComponents(NativeSolarChildActors.Node node);
    }
    private record External(Entity entity,NativeSolarMcActorGraphBridge.PoseOwner pose,int revision) {}
    /** All decisions in this record are explicit MC gameplay inputs, not recovered native defaults. */
    record TargetPolicy(Set<Integer> rejectedEffectKeys,boolean bypassStackLimit,boolean excludeFlagOneEffects) {
        TargetPolicy { rejectedEffectKeys=Set.copyOf(rejectedEffectKeys); }
    }
    private static final AtomicInteger SOURCE_IDS=new AtomicInteger(0x40000000);
    private static final AtomicLong ALLOCATIONS=new AtomicLong(1);
    private final ClientLevel level;
    private final Entity mcOwner;
    private final NativeSolarMcActorGraphBridge.Space space;
    private final NativeSolarActorState.Registry registry;
    private final NativeSolarChildActors children;
    private final NativeSolarCreationAuthority authority=new NativeSolarCreationAuthority();
    private final NativeSolarChildAdmission admission;
    private final Assemblies assemblies;
    private NativeSolarActorScene actors;
    private final Map<Integer,External> external=new LinkedHashMap<>();
    private final Map<Integer,TargetPolicy> targetPolicies=new HashMap<>();
    private final Map<Integer,int[]> attached=new HashMap<>();
    private final Map<Integer,NativeSolarWork16.MotionMessage> motions=new HashMap<>();
    private final Map<Integer,NativeSolarWork16.GroundContact> ground=new HashMap<>();
    private final Set<Integer> initialized=new HashSet<>(),visible=new HashSet<>(),dirty=new HashSet<>();
    private final Map<Integer,int[]> playerCounters=new HashMap<>();
    private int playerActor=-1;
    private boolean accepted;

    NativeSolarMcChildScene(ClientLevel actualLevel,Entity actualOwner,NativeSolarMcActorGraphBridge.Space actualSpace,
                           NativeSolarActorState.Registry sharedRegistry,Assemblies actualAssemblies) {
        level=Objects.requireNonNull(actualLevel);mcOwner=Objects.requireNonNull(actualOwner);
        if(mcOwner.level()!=level)throw new IllegalArgumentException("Owner and child scene differ");
        space=Objects.requireNonNull(actualSpace);registry=Objects.requireNonNull(sharedRegistry);
        assemblies=Objects.requireNonNull(actualAssemblies);children=new NativeSolarChildActors(registry,space,this,this);
        admission=new NativeSolarChildAdmission(children,authority,this);
    }
    NativeSolarChildActors children(){return children;}
    NativeSolarCreationAuthority authority(){return authority;}
    NativeSolarChildAdmission admission(){return admission;}
    void bindActors(NativeSolarActorScene actualActors) {
        if(actors!=null||actualActors.children()!=children)throw new IllegalArgumentException("Shared actor scene differs or is already bound");
        actors=actualActors;
    }
    /** Called only after the server has accepted this cast; not inferred from ClientLevel authority. */
    void acceptedServerCast(int actualPlayerSourceId) {
        registry.require(actualPlayerSourceId);
        if(accepted) {
            if(playerActor!=actualPlayerSourceId)throw new IllegalArgumentException("Accepted cast owner changed");
            return;
        }
        accepted=true;playerActor=actualPlayerSourceId;
        children.publishOriginalPlayerCounters(playerActor,0,0); // New MC per-cast counters, not native global-player defaults.
    }
    /** Bootstrap the server-selected root without requiring an already running sequence.
     * assembleOriginalComponents must install the shared factories and their entity relation
     * before initializeOriginalComponents may start source work. The request owns source
     * flags, creation inputs and pose; this method does not invent a namespace link. */
    NativeSolarChildActors.Node publishAcceptedRoot(NativeSolarChildActors.Prepared request,int actualParent3C) {
        if(!accepted||actors==null)throw new IllegalStateException("Accepted cast and shared scene must be bound first");
        if(actualParent3C!=-1)registry.require(actualParent3C);
        var node=children.publishOriginalActor(request,actualParent3C,admission);
        if(node==null)return null;
        var root=node.originalComponentRoot();
        root.storeOriginalFlags0(NativeSolarActorCreationFlags.componentRootAfterOriginalD936c(root.originalFlags0()));
        var entity=registry.require(node.originalEntity2C());
        entity.storeOriginalFlags4(NativeSolarActorCreationFlags.entityAfterOriginalD937d(entity.flags4()));
        if(!node.applyOriginalB9efe0(this)
                ||!originalD92c0Completed(node,request)) {
            children.discardOriginalPendingOwner(node.actor().sourceId());return null;
        }
        // Accepted MC roots are published as visible scene bodies. Native constructor
        // bits are consumed in the same order as the child-factory publication tail.
        entity.storeOriginalFlags4(NativeSolarActorCreationFlags.entityAfterOriginal145970f(entity.flags4(),
                authority.original79c5e0(node.originalEntity2C(),actors)));
        authority.original79d3f0(node.originalEntity2C(),actors);
        originalD9ee0(node.originalEntity2C(),node.actor().sourceId());
        original6375d0(node.originalEntity2C(),true);
        original1456ea0(node.originalEntity2C(),node.actor().sourceId());
        var record=authority.originalRecord(node.actor().sourceId());
        if(record!=null&&(record.originalFlags130()&1)!=0)original79cb70(record);
        entity.storeOriginalFlags4(NativeSolarActorCreationFlags.entityAfterOriginal1459751(entity.flags4()));
        if(record!=null&&(record.originalFlags130()&1)!=0)original7979a0(record);
        return node;
    }
    private static final byte[] INITIAL_CONTEXT=java.util.HexFormat.of().parseHex("ffffffffffffffff000000000000000000000000000000000000000000000000000000000000000000ffffffff00000000000000000000000000803f0000000000000000");
    void bindMcExternal(int sourceEntity,Entity actualEntity,NativeSolarMcActorGraphBridge.PoseOwner actualPose,
                        int actualPoseRevision,TargetPolicy actualTargetPolicy) {
        registry.require(sourceEntity);
        if(actualEntity.level()!=level)throw new IllegalArgumentException("Target belongs to another level");
        external.put(sourceEntity,new External(actualEntity,Objects.requireNonNull(actualPose),actualPoseRevision));
        targetPolicies.put(sourceEntity,Objects.requireNonNull(actualTargetPolicy));
        admission.publishOriginalExternalEffects(sourceEntity,List.of()); // This adapter's external MC entity has no D2 component allocations.
    }
    void retireMcExternal(int entity){
        external.remove(entity);targetPolicies.remove(entity);playerCounters.remove(entity);
        admission.retireExternal(entity);authority.forgetExternal(entity);
    }
    void updateMcExternalRevision(int sourceEntity,int revision) {
        var old=Objects.requireNonNull(external.get(sourceEntity));external.put(sourceEntity,new External(old.entity,old.pose,revision));
    }
    void bindMcAttachedTargets(int componentOwner,int[] actualSourceEntities) {
        if(actualSourceEntities.length>4)throw new IllegalArgumentException("Owned B11F target capacity is four");
        for(int entity:actualSourceEntities)registry.require(entity);attached.put(componentOwner,actualSourceEntities.clone());
    }
    NativeSolarWork16.MotionMessage originalMotion(int entity){return motions.get(entity);}
    NativeSolarWork16.GroundContact originalGround(int entity){return ground.get(entity);}
    List<Integer> takeMcDirtyOwners(){var result=List.copyOf(dirty);dirty.clear();return result;}
    boolean mcVisible(int entity){return visible.contains(entity);}

    @Override public NativeSolarChildActors.Identity allocateOriginalIdentity() {
        int id=SOURCE_IDS.getAndIncrement();if(id<=0)throw new IllegalStateException("MC source identity range exhausted");
        return new NativeSolarChildActors.Identity(id,ALLOCATIONS.getAndIncrement());
    }
    @Override public void releaseOriginalIdentity(NativeSolarChildActors.Identity identity) {
        // Monotonic identities are never reused; stale source weak references cannot alias another MC child.
        initialized.remove(identity.sourceId());dirty.remove(identity.sourceId());
    }
    @Override public NativeSolarActorState.TagComponent queryActual977A(NativeSolarChildActors.Prepared request) {
        return NativeSolarActorTagSources.forOwnedWrapper(request.source.tag());
    }
    @Override public boolean originalAuthority(NativeSolarChildActors.Node actor){return accepted;}
    @Override public int actualPlayerActor(NativeSolarChildActors.Node actor){return playerActor;}
    @Override public int[] actualAttachedTargets(NativeSolarChildActors.Node actor,int componentTag) {
        int[] targets=attached.get(actor.actor().sourceId());return targets==null?new int[0]:targets.clone();
    }
    @Override public NativeSolarChildActors.Removal actualRemovalIdentity(NativeSolarChildActors.Node actor,int componentTag) {
        int entity=actor.originalEntity2C();return new NativeSolarChildActors.Removal(entity,actor.actor().sourceId(),actors.originalEntityMainOwner4C(entity));
    }
    @Override public void removeOriginalComponentOwner(int entity,int owner) {
        if(children.require(owner).originalEntity2C()!=entity)throw new IllegalArgumentException("Removal crossed entity ownership");
        children.retireOriginalComponentOwner(owner);
    }
    @Override public NativeSolarChildActors.DestructionSequence resolveOriginal918C(NativeSolarChildActors.Node actor,int componentTag) {
        // The five B11F self-destruction fields are runtime918B@480. Their separate
        // activation field@880 may point at an actual audio/particle sequence.
        // All six published 918C destinations at offset 480 have an absent optional provider.
        boolean empty=switch(actor.wrapperTag()){
            case 0x80C3BA57 -> componentTag==0x80C31065;
            case 0x80C3A65F -> componentTag==0x80A5B712;
            case 0x80C3BA81,0x80C3BA83 -> componentTag==0x80C3106A;
            case 0x80C3BA42 -> componentTag==0x80C310A6;
            case 0x80C3BA86 -> componentTag==0x80C31166;
            default -> false;
        };
        if(empty)return null;
        throw new IllegalStateException("Owned B11F destruction binding is missing");
    }
    @Override public NativeSolarPhysicsCreation.Context actualPhysicsContext(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request) {
        return physicsContext(request,node.originalEntity2C());
    }
    private NativeSolarPhysicsCreation.Context physicsContext(NativeSolarChildActors.Prepared request,int entity) {
        int parent=-1;
        if(request.ownership!=-1) {
            var parentNode=children.findOriginal(request.ownership);
            if(parentNode!=null)for(var component:parentNode.sourceComponents())
                if(parentNode.component(component.tag())instanceof NativeSolarPhysicsCreation.State state){parent=state.filter258;break;}
        }
        // MC world/filter namespaces replace native scene ids. They are not source BSS defaults.
        int mcWorldNamespace=level.dimension().location().hashCode();
        return new NativeSolarPhysicsCreation.Context(mcWorldNamespace&65535,parent,request.creation64,
                request.allowInactive54,mcWorldNamespace,request.frame.positionAndScale()[3]);
    }
    @Override public void assembleOriginalComponents(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request) {
        for(var component:node.sourceComponents())node.initializeOriginalDa1f0(component.tag());
        for(var component:node.sourceComponents())if(component.definitionSchema()==0x80803FFC) {
            //C356F5 belongs to the primary MC projectile. Its body/lifetime
            //are server-owned and no owned graph getter reads its40E0 meter.
            //Sharing a schema does not make it C31069/C31163's frozen rule.
            if(component.tag()==0x80C356F5)continue;
            // Both frozen4020 runtime bodies begin at224. This is their exact
            // source364..3A8 context, including absent weak pairs and scalar1.

            var state=new NativeSolarChildEntityLifecycle.State(component.tag(),0,0,100,0,0,0,false,INITIAL_CONTEXT);
            // MC publication has no optional native creation override for this field.
            NativeSolarChildEntityLifecycle.initializeSelectedFields(state,0);
            node.bindOriginalChildGroup(new NativeSolarChildGroupProperties.Root(state,
                    NativeSolarChildGroupProperties.sourceRuntime(component.tag())));
        }
        authority.storeOriginalQuery(node.actor().sourceId(),new NativeSolarCreationAuthority.Record(node.actor().sourceId(),accepted?1:0));
        authority.storeOriginalEntityBit32a3680(node.originalEntity2C(),accepted);
        // Virtual bodies have no independent MC Entity attachment. Their real source pose lives on the Node.
        if(node.ownsOriginalEntity())actors.storeOriginalAttachmentQuery(node.originalEntity2C(),
                new NativeSolarActorScene.Attachment(-1,null,originalEntityPoseProvider(node.originalEntity2C())));
        assemblies.assembleOriginalComponents(node,request);
    }
    @Override public List<NativeSolarGraphOwner.EntityGraph> actualEntityGraphQuery(NativeSolarChildActors.Node node) {
        return children.originalOwnersOfEntity(node.originalEntity2C()).stream()
                .map(owner->new NativeSolarGraphOwner.EntityGraph(node.originalEntity2C(),owner.graphOwner().graph())).toList();
    }
    @Override public NativeSolarGraphOwner originalGraphAnchor(int entity) {
        var owners=children.originalOwnersOfEntity(entity);return owners.isEmpty()?null:owners.getFirst().graphOwner();
    }
    @Override public NativeSolarMcActorGraphBridge.Pose actualExternalEntityPose(int entity) {
        var value=Objects.requireNonNull(external.get(entity),"MC external pose not bound");
        return value.pose.actualSourcePose(value.entity,0,space);
    }
    @Override public int actualExternalEntityPoseRevision48(int entity){return Objects.requireNonNull(external.get(entity)).revision;}
    @Override public void sourceLifetimeChanged(NativeSolarChildActors.Node actor,int componentTag){publishComponentDirty(actor,componentTag);}
    @Override public void sourceLifetimeInitialized(NativeSolarChildActors.Node actor,int componentTag){publishComponentDirty(actor,componentTag);}
    private void publishComponentDirty(NativeSolarChildActors.Node node,int component) {
        dirty.add(node.actor().sourceId());
        for(var row:NativeSolarGraphPropertySources.ports(node.actor().wrapperTag()).values())
            if(row.port().componentResource()==component)node.graphOwner().bridge().activateOriginalPort(row.port(),true);
    }
    @Override public void sourceActorDirty(NativeSolarChildActors.Node actor){dirty.add(actor.actor().sourceId());}
    @Override public void sourcePlayerCounterChanged(int player,int offset,int value) {
        int[] counters=playerCounters.computeIfAbsent(player,key->new int[2]);counters[offset==0x20?0:1]=value;
    }
    @Override public void originalActorRetired(NativeSolarChildActors.Node actor) {
        assemblies.retireOriginalComponents(actor);initialized.remove(actor.actor().sourceId());dirty.remove(actor.actor().sourceId());
        authority.forgetOriginalOwner(actor.actor().sourceId());attached.remove(actor.actor().sourceId());
        if(actor.ownsOriginalEntity()){visible.remove(actor.originalEntity2C());motions.remove(actor.originalEntity2C());ground.remove(actor.originalEntity2C());}
    }
    @Override public boolean originalD92c0Completed(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request) {
        if(!accepted)return false;
        if(!initialized.add(node.actor().sourceId()))throw new IllegalStateException("MC child initialized twice");
        assemblies.initializeOriginalComponents(node,request);return true;
    }
    @Override public NativeSolarSockets.PoseProvider originalEntityPoseProvider(int entity) {
        registry.require(entity);
        return new NativeSolarSockets.PoseProvider() {
            @Override public boolean admitsOriginal(NativeSolarSockets.PoseRequirement required) {
                return required.count()<=1&&required.format()==-1;
            }
            @Override public NativeSolarWork33.Pose readOriginalPose(int selector,int mode,boolean alternate) {
                if(selector!=0)throw new IllegalArgumentException("MC entity frame contains one pose");
                return actors.originalEntityPose(entity);
            }
        };
    }
    @Override public void originalD9ee0(int entity,int owner){dirty.add(owner);}
    @Override public void original1456ea0(int entity,int owner){dirty.add(owner);}
    @Override public void original6375d0(int entity,boolean value){if(value)visible.add(entity);else visible.remove(entity);}
    @Override public boolean original63de00(int entity){return dirty.contains(actors.originalEntityMainOwner4C(entity));}
    @Override public void original642950(int entity){dirty.add(actors.originalEntityMainOwner4C(entity));}
    @Override public void original79cb70(NativeSolarCreationAuthority.Record record){dirty.add(record.originalRecord());}
    @Override public void original7979a0(NativeSolarCreationAuthority.Record record){dirty.add(record.originalRecord());}
    @Override public void originalRelatedComponents(int owner){dirty.add(owner);}
    @Override public void original1454db0(int entity){dirty.add(actors.originalEntityMainOwner4C(entity));}
    @Override public void originalD68b50(int entity,int a,int b){for(var node:children.originalOwnersOfEntity(entity))node.publicationBytes(a,b);}
    @Override public void original643220(int entity){visible.add(entity);}
    @Override public void original9449(int entity,NativeSolarWork16.MotionMessage message) {
        motions.put(entity,message);var node=children.require(entity);
        float[] v=message.linear();node.storeOriginalPose(node.frame(),new Vec3(v[0],v[1],v[2]));
        for(var component:node.sourceComponents())if(node.component(component.tag())instanceof NativeSolarPhysicsCreation.State state) {
            state.linear1A0=v.clone();state.angular1B0=message.angular().clone();state.moving290=true;
        }
    }
    @Override public void original9447(int entity,NativeSolarWork16.GroundContact message){ground.put(entity,message);}
    @Override public void releaseOriginalPending9c(int entry){dirty.remove(entry);}
    @Override public int originalCreatorNamespace27d5134(){return 0xD004E927;} // MC binding names the source creator relation explicitly.
    @Override public boolean originalInterface9RejectsKey(int target,int effectKey) {
        var value=external.get(target);
        if(value!=null&&(value.entity.isRemoved()||!value.entity.isAlive()))return true;
        var policy=targetPolicies.get(target);return policy!=null&&policy.rejectedEffectKeys.contains(effectKey);
    }
    @Override public boolean original952000OnlyBranch(int target,NativeSolarChildActors.Prepared request) {
        var policy=targetPolicies.get(target);return policy!=null&&policy.bypassStackLimit;
    }
    @Override public boolean original1743860(int target) {
        var policy=targetPolicies.get(target);return policy!=null&&policy.excludeFlagOneEffects;
    }
    @Override public void dirtyOriginalPendingOwner(int owner){dirty.add(owner);}
    @Override public boolean originalOtherPreinitializer(NativeSolarChildActors.ComponentAllocation allocation) {
        if(!accepted)return false;
        if(allocation.component().definitionSchema()==0x80808646)
            allocation.request().initializeOriginal264c90(allocation.component().tag(),physicsContext(allocation.request(),allocation.entity()));
        return true; // Other source component state is created by this same complete skill assembler.
    }
}
