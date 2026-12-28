package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorCreationFlags;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarOwnedWorkCallbacks;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Shared concrete Work16/29 child allocation, gates, relations and publication order. Unregistered. */
class NativeSolarChildFactory implements NativeSolarWork29Actor.Scene, java.util.function.Consumer<NativeSolarChildActors.Node> {
    /** These are real typed component/scene publications, not collision callbacks.
     * The whole-skill assembler supplies the actual dispatch lists and preserves query misses. */
    interface Publications {
        /** CompleteD92C0 after concrete B9EFE0 bindings, and publish the actual authority-map query. */
        boolean originalD92c0Completed(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request);
        /** Shared actual978E pose provider for the three owned mode2 bindings. */
        NativeSolarSockets.PoseProvider originalEntityPoseProvider(int actualEntity);
        void originalD9ee0(int entity,int componentOwner);
        void original1456ea0(int entity,int componentOwner);
        void original6375d0(int entity,boolean value);
        boolean original63de00(int entity);
        void original642950(int entity);
        void original79cb70(NativeSolarCreationAuthority.Record actualRecord);
        void original7979a0(NativeSolarCreationAuthority.Record actualRecord);
        void originalRelatedComponents(int componentOwner);
        void original1454db0(int entity);
        void originalD68b50(int entity,int original340,int original341);
        void original643220(int entity);
        void original9449(int entity,NativeSolarWork16.MotionMessage message);
        void original9447(int entity,NativeSolarWork16.GroundContact message);
        /**642260 releases each queued original scene entry; it does not alter component18 links. */
        void releaseOriginalPending9c(int actualEntry);
        int originalCreatorNamespace27d5134();
    }
    /** One instance per sequence allocation, sharing its real graph/route/input owner. */
    record Sequence(NativeSolarChildActors.Node owner,NativeSolarActorScene.Sequence routes,
                    NativeSolarSequenceGraphBindings.Bound bound) {
        Sequence {
            Objects.requireNonNull(owner);Objects.requireNonNull(routes);Objects.requireNonNull(bound);
            if(routes.originalSequence()!=bound.originalSequence()||owner.actor().allocation()!=bound.originalAllocation())
                throw new IllegalArgumentException("Original sequence identity differs");
        }
    }
    private static final class Relation {
        final int entity;
        final List<Integer> owners18;
        List<Integer> physicalChildren44;
        final List<Integer> pending9c;
        Relation(int entity,List<Integer> owners,List<Integer> children,List<Integer> pending) {
            this.entity=entity;owners18=new ArrayList<>(owners);physicalChildren44=List.copyOf(children);
            pending9c=new ArrayList<>(pending);
        }
    }
    private record Tail(Relation relation,int previousOwner) {}
    private final NativeSolarActorScene actors;
    private final NativeSolarChildActors children;
    private final NativeSolarCreationAuthority authority;
    private final NativeSolarChildAdmission admission;
    private final NativeSolarMcSpatialScene collision;
    private final NativeSolarFloatMath math;
    private final Publications publications;
    private final Sequence sequence;
    private final Map<Integer,Relation> relations;
    private final Depth depth;
    private static final class Depth { int value; }

    NativeSolarChildFactory(NativeSolarActorScene actualActors,NativeSolarCreationAuthority actualAuthority,
            NativeSolarChildAdmission actualAdmission,NativeSolarMcSpatialScene actualCollision,
            NativeSolarFloatMath actualMath,Publications actualPublications,Sequence actualSequence) {
        this(actualActors,actualAuthority,actualAdmission,actualCollision,actualMath,actualPublications,
                actualSequence,new LinkedHashMap<>(),new Depth());
        children.onOriginalOwnerRetired(this);
    }
    @Override public void accept(NativeSolarChildActors.Node node){
        Relation relation=relations.get(node.originalEntity2C());
        if(relation!=null)relation.owners18.remove(Integer.valueOf(node.actor().sourceId()));
        if(node.ownsOriginalEntity())relations.remove(node.originalEntity2C());
        authority.forgetOriginalOwner(node.actor().sourceId());

    }
    private NativeSolarChildFactory(NativeSolarActorScene actualActors,NativeSolarCreationAuthority actualAuthority,
            NativeSolarChildAdmission actualAdmission,NativeSolarMcSpatialScene actualCollision,
            NativeSolarFloatMath actualMath,Publications actualPublications,Sequence actualSequence,
            Map<Integer,Relation> actualRelations,Depth actualDepth) {
        actors=Objects.requireNonNull(actualActors);children=actors.children();authority=Objects.requireNonNull(actualAuthority);
        admission=Objects.requireNonNull(actualAdmission);collision=Objects.requireNonNull(actualCollision);
        math=Objects.requireNonNull(actualMath);publications=Objects.requireNonNull(actualPublications);
        sequence=Objects.requireNonNull(actualSequence);relations=actualRelations;depth=actualDepth;
    }
    NativeSolarChildFactory forOriginalSequence(Sequence actualSequence) {
        return new NativeSolarChildFactory(actors,authority,admission,collision,math,publications,actualSequence,relations,depth);
    }
    NativeSolarChildFactory(NativeSolarChildFactory shared,Sequence actualSequence) {
        this(shared.actors,shared.authority,shared.admission,shared.collision,shared.math,shared.publications,
                actualSequence,shared.relations,shared.depth);
    }
    /** Scene binds external entities with their actual main/related order and physical child list. */
    void retireExternal(int entity){relations.remove(entity);}
    void bindOriginalRelation(int entity,List<Integer> actualComponent18Order,
            List<Integer> actualPhysical44Order,List<Integer> actualPending9cEntries) {
        actors.actors().require(entity);
        if(actualComponent18Order.isEmpty()||actualComponent18Order.getFirst()!=actors.originalEntityMainOwner4C(entity))
            throw new IllegalArgumentException("Actual DA640 chain must begin at entity4C");
        for(int owner:actualComponent18Order)
            if(actors.actors().require(owner).originalEntity2C()!=entity)throw new IllegalArgumentException("Component chain crossed entities");
        if(relations.putIfAbsent(entity,new Relation(entity,actualComponent18Order,actualPhysical44Order,actualPending9cEntries))!=null)
            throw new IllegalArgumentException("Actual entity relation was already bound");
    }
    void storeOriginalPhysicalChildren44(int entity,List<Integer> actualOrder) {
        for(int child:actualOrder)actors.actors().require(child);
        relation(entity).physicalChildren44=List.copyOf(actualOrder);
    }
    void enqueueOriginalPending9c(int entity,int actualEntry) { relation(entity).pending9c.add(actualEntry); }

    @Override public NativeSolarChildActors.Prepared prepare(NativeSolarWork16.Reference reference,NativeSolarWorkClock.SharedRandom random) {
        Objects.requireNonNull(random);int tag=NativeSolarChildResources.originalWrapper(reference);if(tag==-1)return null;
        //All35 actual references resolve directly to9AD8, bypassing CD2DC0's DEA100 RNG branch.
        //160E0B0 uses immutable21DDF20 plus396E0's W mask: both initial float4s are(0,0,0,1).
        var source=NativeSolarChildActorSources.source(tag);
        return NativeSolarChildActors.Prepared.fromOriginalCd2dc0(source,sequence.owner().carrier(),
                new NativeSolarWork16.Frame(new float[]{0,0,0,1},new float[]{0,0,0,1}),
                NativeSolarActorCreationFlags.original1458320(0,source.definitionFlags94()),
                NativeSolarActorCreationFlags.original144acc0());
    }
    @Override public boolean admitsResource(int actor,NativeSolarWork16.Reference reference,boolean flag383) {
        int tag=NativeSolarChildResources.originalWrapper(reference);
        return tag!=-1&&authority.original79b600(actor,NativeSolarChildActorSources.source(tag).definitionFlags94(),flag383);
    }
    @Override public NativeSolarWork16.Frame selectedActorFrame(int actor) {
        var pose=actors.originalEntityPose(actor);return new NativeSolarWork16.Frame(pose.rotation(),pose.positionScale());
    }
    @Override public int originalFrameLimit(NativeSolarWork16.Owner owner,int selector) {
        requireOwner(owner);
        var source=NativeSolarRouteSources.require(sequence.routes().originalSequence());
        if(selector<0||selector>=source.groups().size())throw new IllegalArgumentException("Original route selector is outside its declared source array");
        return source.groups().get(selector).count();
    }
    @Override public List<NativeSolarWork16.Frame> originalFrames(NativeSolarWork16.Owner owner,int selector,int capacity) {
        requireOwner(owner);return sequence.routes().originalCreationFrames(selector,capacity);
    }
    @Override public NativeSolarNamedGraph.Vec4 currentBoundInput(NativeSolarWork16.Owner owner,int index) {
        requireOwner(owner);return actualBoundInput(sequence.routes().originalSequence(),index);
    }
    @Override public NativeSolarNamedGraph.Vec4 actualBoundInput(int sourceSequence,int index) {
        if(sourceSequence!=sequence.routes().originalSequence())throw new IllegalArgumentException("Original creation input crossed sequences");
        float[] value=sequence.bound().readOriginalFloat4(index);
        return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),Float.floatToRawIntBits(value[1]),
                Float.floatToRawIntBits(value[2]),Float.floatToRawIntBits(value[3]));
    }
    @Override public NativeSolarWork16.GroundContact groundContact(NativeSolarWork16.GroundQuery query) {
        if(query.requiredMask()!=0x00ffffff)throw new IllegalArgumentException("Original ground-query packed flags differ");
        var hit=NativeSolarWork29SpatialFilter.ray(query.start(),query.end(),query.queryKind(),math,collision);
        return hit.hit()?new NativeSolarWork16.GroundContact(hit.point()[2],hit.normal()):null;
    }
    @Override public int createActor(NativeSolarWork16.Prepared context) {
        if(depth.value>=5)return -1; //1459280 actual scene creation stack capacity.
        var request=copyForPublication(context);depth.value++;
        try {
            request.publicationFlags4=NativeSolarActorCreationFlags.original1458320(request.flags6C,request.definitionFlags94);
            var node=children.publishOriginalActor(request,-1,admission);if(node==null)return -1;
            int entity=node.originalEntity2C(),owner=node.actor().sourceId();
            bindOriginalRelation(entity,List.of(owner),List.of(),List.of()); //1458320 sets3C/40/44=-1 and9C=FFFF.
            if(!completeOriginalD92c0(node,request))return -1;
            var state=actors.actors().require(entity);
            state.storeOriginalFlags4(NativeSolarActorCreationFlags.entityAfterOriginal145970f(state.flags4(),actor79c5e0(entity)));
            authority.original79d3f0(entity,actors);
            linkRelationD9ee0(entity,owner);publications.original6375d0(entity,true);linkRelation1456ea0(entity,owner);
            if(publications.original63de00(entity))publications.original642950(entity);
            for(int actualOwner:List.copyOf(relation(entity).owners18))
                if(!actors.originalComponentOwnerInactive(actualOwner))activate79a900(actualOwner);
            state.storeOriginalFlags4(NativeSolarActorCreationFlags.entityAfterOriginal1459751(state.flags4()));
            for(int actualOwner:List.copyOf(relation(entity).owners18))
                if(!actors.originalComponentOwnerInactive(actualOwner))activate798f70(actualOwner);
            return entity;
        } finally { depth.value--; }
    }
    @Override public int createRelatedActor(int selected,NativeSolarWork16.Prepared context) {
        var request=copyForPublication(context);
        if(request.relation20!=selected)throw new IllegalArgumentException("Original related target differs");
        var node=children.publishOriginalRelatedComponent(request,actors.actors().require(selected).parent3C(),admission);
        if(node==null||!completeOriginalD92c0(node,request))return -1;return node.actor().sourceId();
    }
    private boolean completeOriginalD92c0(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request) {
        var root=node.originalComponentRoot();
        root.storeOriginalFlags0(NativeSolarActorCreationFlags.componentRootAfterOriginalD936c(root.originalFlags0()));
        var entity=actors.actors().require(node.originalEntity2C());
        entity.storeOriginalFlags4(NativeSolarActorCreationFlags.entityAfterOriginalD937d(entity.flags4()));
        if(node.applyOriginalB9efe0(publications)
                &&publications.originalD92c0Completed(node,request))return true;
        children.discardOriginalPendingOwner(node.actor().sourceId());return false;
    }
    private NativeSolarChildActors.Prepared copyForPublication(NativeSolarWork16.Prepared context) {
        var original=(NativeSolarChildActors.Prepared)context;
        var copy=new NativeSolarChildActors.Prepared(original.source,original.carrier,original.frame,
                original.publicationFlags4,original.componentRootFlags0,original.allowInactive54,
                original.creation64,original.flags6C,original.motion8621);
        copy.ownership=original.ownership;copy.relation20=original.relation20;
        copy.creation.copyOriginalFrom(original.creation);
        return copy;
    }
    @Override public int creatorNamespace27d5134() { return publications.originalCreatorNamespace27d5134(); }
    @Override public void connectNamespace(int actor,int namespace,int parent,int parentNamespace) {
        children.connectOriginalNamespace(actor,namespace,parent,parentNamespace);
    }
    @Override public void enable8ae5IfPresent(int actor) { publications.original643220(actor); }
    @Override public boolean acceptsMotionMessage(int actor) { return actors.originalAttachment278370(actor)==-1; }
    @Override public void publishMotion9449(int actor,NativeSolarWork16.MotionMessage message) { publications.original9449(actor,message); }
    @Override public void publishGround9447(int actor,NativeSolarWork16.GroundContact message) { publications.original9447(actor,message); }
    @Override public void copyPublicationBytes(int actor,int a,int b) {
        publishOriginalD68b50(actor,a,b);
        for(int child:List.copyOf(relation(actor).physicalChildren44))copyPublicationBytes(child,a,b);
    }
    @Override public Object weakEntity(int actor) { return children.weakOriginal(actor); }
    @Override public int resolveOriginalWeakEntity(Object value) {
        var weak=(NativeSolarChildActors.Weak)value;
        var actor=actors.actors().resolveOriginal(weak.sourceId(),weak.allocation());return actor==null?-1:actor.originalEntity2C();
    }
    @Override public void publishOriginalD68b50(int actor,int a,int b) { publications.originalD68b50(actor,a&255,b&255); }
    @Override public NativeSolarWork16.RelationParent relationParent(int actor) {
        Relation relation=relation(actor);
        return new NativeSolarWork16.RelationParent(authority.originalEntityBit32a3680(actor),originalEntityFlags4(actor),
                relation.owners18.size(),new Tail(relation,relation.owners18.getLast()));
    }
    @Override public int originalEntityFlags4(int actor) { return actors.actors().require(actor).flags4(); }
    @Override public boolean rejectsInactive79bd20(NativeSolarWork16.Prepared context) {
        var request=(NativeSolarChildActors.Prepared)context;
        return (request.flags6C&1)==0&&(request.definitionFlags94&0x10)!=0;
    }
    @Override public void prepareRelationParent642260(int actor) {
        Relation relation=relation(actor);
        while(!relation.pending9c.isEmpty())publications.releaseOriginalPending9c(relation.pending9c.removeFirst());
    }
    @Override public void writeRelationChildEntry(Object entry,int child) {
        var tail=(Tail)entry;
        if(tail.relation.owners18.getLast()!=tail.previousOwner)throw new IllegalStateException("Original component18 tail changed during creation");
        if(children.require(child).originalEntity2C()!=tail.relation.entity)throw new IllegalArgumentException("Related owner target differs");
        tail.relation.owners18.add(child);
    }
    @Override public void linkRelationD9ee0(int parent,int child) { publications.originalD9ee0(parent,child); }
    @Override public void linkRelation1456ea0(int parent,int child) { publications.original1456ea0(parent,child); }
    @Override public void activate79a900(int child) {
        var record=authority.originalRecord(child);
        if(record!=null&&(record.originalFlags130()&1)!=0)publications.original79cb70(record);
    }
    @Override public void activate798f70(int child) {
        var record=authority.originalRecord(child);
        if(record!=null&&(record.originalFlags130()&1)!=0)publications.original7979a0(record);
    }
    @Override public void writeRelatedFlags(int child,boolean bit3,boolean bit4) { children.sourceFlagsFromRelatedDefinition(child,bit3,bit4); }
    @Override public boolean parent644930(int actor) { return actors.actors().actor644930(actor); }
    @Override public void publishRelatedComponents(int child) { publications.originalRelatedComponents(child); }
    @Override public void publishRelatedParentInterface(int parent) { publications.original1454db0(parent); }
    @Override public boolean actor79c5e0(int target) { return authority.original79c5e0(target,actors); }
    @Override public boolean originalCreationAuthorityBit(int target) { return authority.originalEntityBit32a3680(target); }
    @Override public List<NativeSolarOwnedWorkCallbacks.State27> originalCreatedWork27(int child) {
        var node=children.require(child);var result=new ArrayList<NativeSolarOwnedWorkCallbacks.State27>();
        for(var component:node.sourceComponents())if(component.definitionSchema()==0x80808179) {
            var factory=node.originalWorkFactory(component.tag());
            for(var row:NativeSolarSequenceSources.source(component.tag()).works())if(row.definition().kind()==27)
                result.add(factory.originalOwnedWorks().original27(row.index()));
        }
        return List.copyOf(result);
    }
    private Relation relation(int entity) {
        return Objects.requireNonNull(relations.get(entity),"Actual entity component18/physical44 chain has not been bound");
    }
    private void requireOwner(NativeSolarWork16.Owner owner) {
        if(owner.actor24()!=sequence.owner().actor().sourceId())throw new IllegalArgumentException("Creation crossed actual sequence owner");
    }
}
