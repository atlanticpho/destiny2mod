package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorSelection;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntBinaryOperator;
import java.util.function.Supplier;

/** Live source identity/query records shared by the actual Work29 predicates and queues. Unregistered. */
final class NativeSolarTargetActorInputs implements NativeSolarActorSelection.Queries,
        NativeSolarWork29Conditions.Queries,NativeSolarWork29PresentationConditions.Queries,NativeSolarWork29Queues.Scene {
    /** Nullable members are explicit successful query-miss results, never missing bindings. */
    record Actor(int sourceType8,NativeSolarActorSelection.Context original8485b0,Long originalTargetToken,
                 int originalPlayer1612350,boolean actorBit1743860,int originalTeamOverride164f5d0,
                 Integer originalInterface8ControllerC8,Boolean original3ff7Host662) {
        Actor { Objects.requireNonNull(original8485b0); }
    }
    private record Live(long allocation,Supplier<Actor> value) {}
    private record Named(Supplier<NativeSolarNamedGraph.Vec4> value) {}
    private final NativeSolarActorScene scene;
    private final NativeSolarCreationAuthority authority;
    private final IntBinaryOperator team1650210;
    private final Map<Integer,Live> actors=new LinkedHashMap<>();
    private final Map<Integer,Integer> slots=new LinkedHashMap<>();
    private final Map<NativeSolarActorSelection.Context,Integer> ownerContexts=new LinkedHashMap<>();
    private final Map<Integer,Map<Integer,Named>> named=new LinkedHashMap<>();
    private final Map<Integer,Supplier<Boolean>> mcDamageClasses=new LinkedHashMap<>();
    NativeSolarTargetActorInputs(NativeSolarActorScene actualScene,NativeSolarCreationAuthority actualAuthority,
                                 IntBinaryOperator actualTeam1650210) {
        scene=Objects.requireNonNull(actualScene);authority=Objects.requireNonNull(actualAuthority);
        team1650210=Objects.requireNonNull(actualTeam1650210);
    }
    void retire(int entity,NativeSolarActorSelection.Context context){
        slots.remove(entity&0x1fff,entity);actors.remove(entity);
        named.remove(entity);mcDamageClasses.remove(entity);ownerContexts.remove(context);
    }
    void bindOriginalActor(int entity,Supplier<Actor> actualSourceRecords) {
        var identity=scene.actors().require(entity);int slot=entity&0x1fff;
        Integer old=slots.get(slot);
        if(old!=null&&old!=entity&&actors.containsKey(old)) {
            var previous=actors.get(old);
            if(scene.actors().resolveOriginal(old,previous.allocation())!=null)
                throw new IllegalArgumentException("Two live original entities cannot occupy one source slot");
        }
        actors.put(entity,new Live(identity.allocation(),Objects.requireNonNull(actualSourceRecords)));slots.put(slot,entity);
    }
    /**294C60 resolves the actual weak pair; its source result is bound separately from the token. */
    void bindOriginalOwnerContext(NativeSolarActorSelection.Context actualContext,int actualResolvedEntityOrMinusOne) {
        if(actualResolvedEntityOrMinusOne!=-1)scene.actors().require(actualResolvedEntityOrMinusOne);
        ownerContexts.put(Objects.requireNonNull(actualContext),actualResolvedEntityOrMinusOne);
    }
    /** ActualD62D0/D4FA0 resolver, including an explicit supplier that returns null for both misses. */
    void bindOriginalNamedLookup(int entity,int key,Supplier<NativeSolarNamedGraph.Vec4> actualLookup) {
        scene.actors().require(entity);named.computeIfAbsent(entity,x->new LinkedHashMap<>())
                .put(key,new Named(Objects.requireNonNull(actualLookup)));
    }
    void bindMcRequiredTagAdmission(int externalEntity,Supplier<Boolean> actualDamageable) {
        if(scene.children().findOriginal(externalEntity)!=null)
            throw new IllegalArgumentException("Owned source actors retain their original tags");
        scene.actors().require(externalEntity);mcDamageClasses.put(externalEntity,Objects.requireNonNull(actualDamageable));
    }
    @Override public Boolean mcRequiredTagAdmission(int entity) {
        var value=mcDamageClasses.get(entity);return value==null?null:Objects.requireNonNull(value.get());
    }
    @Override public int originalOwnerEntity2c(NativeSolarActorSelection.Context context) {
        return Objects.requireNonNull(ownerContexts.get(context),"Actual294C60 context resolution was not bound");
    }
    @Override public int originalEntityParent3c(int entity) { return scene.actors().require(entity).parent3C(); }
    @Override public Long originalTargetToken(int target) { return actor(target).originalTargetToken(); }
    @Override public NativeSolarActorSelection.Context original8485b0(int target) { return actor(target).original8485b0(); }
    @Override public int originalPlayer1612350(int target) { return actor(target).originalPlayer1612350(); }
    @Override public boolean originalActorBit1743860(int target) { return actor(target).actorBit1743860(); }
    @Override public int originalTeamOverride164f5d0(int target) { return actor(target).originalTeamOverride164f5d0(); }
    @Override public int originalTeamRelation1650210(int first,int second) { return team1650210.applyAsInt(first,second); }
    @Override public Integer originalInterface8ControllerC8(int target) { return actor(target).originalInterface8ControllerC8(); }
    @Override public Boolean original3ff7Host662(int target) { return actor(target).original3ff7Host662(); }
    @Override public boolean original846a40(int signedTeam,int target) {
        throw new IllegalArgumentException("No frozen Work29 selector uses bit5");
    }
    @Override public boolean original17235f0(int target,float range) {
        throw new IllegalArgumentException("No frozen Work29 selector uses bit6");
    }
    @Override public int originalPredicateEntity(int recipient) {
        if(recipient==-1)return -1;
        int owner=scene.originalEntityMainOwner4C(recipient);
        return owner==-1?-1:scene.actors().require(owner).originalEntity2C();
    }
    @Override public int originalEntitySlotByte8(int slot) { return actor(entityForSlot(slot)).sourceType8()&255; }
    @Override public int originalEntitySlotParent3c(int slot) { return originalEntityParent3c(entityForSlot(slot)); }
    @Override public int[] actualMerged977ATags(int entity) {
        var source=scene.actors().tags977A(entity);if(source==null)return null;
        int[] a=source.runtime30(),b=source.runtime68(),c=source.definition68();
        for(int i=0;i<14;i++)a[i]|=b[i]|c[i];return a;
    }
    @Override public NativeSolarNamedGraph.Vec4 actualD7020(int entity,int key) {
        var values=Objects.requireNonNull(named.get(entity),"Actual named-storage query was not bound");
        return Objects.requireNonNull(values.get(key),"Actual named-storage key was not bound").value().get();
    }
    @Override public NativeSolarChildActors.Weak originalTargetWeak(int target) { return scene.children().weakOriginal(target); }
    @Override public int resolveOriginalTargetWeak(NativeSolarChildActors.Weak weak) {
        var actor=scene.actors().resolveOriginal(weak.sourceId(),weak.allocation());return actor==null?-1:actor.originalEntity2C();
    }
    @Override public int actualEntityFlags4(int target) { return scene.actors().require(target).flags4(); }
    @Override public int actualEntityByte8(int target) { return actor(target).sourceType8()&255; }
    @Override public boolean originalPriority32a3680(int target) { return authority.originalEntityBit32a3680(target); }
    private int entityForSlot(int slot) {
        return Objects.requireNonNull(slots.get(slot),"Actual low13 entity slot was not bound");
    }
    private Actor actor(int entity) {
        var bound=Objects.requireNonNull(actors.get(entity),"Actual original target queries were not bound");
        if(scene.actors().resolveOriginal(entity,bound.allocation())==null)throw new IllegalStateException("Stale original target allocation");
        return Objects.requireNonNull(bound.value().get());
    }
}
