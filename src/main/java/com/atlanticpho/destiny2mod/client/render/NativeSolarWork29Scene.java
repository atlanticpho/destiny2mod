package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorSelection;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Concrete Work29 scene using the same actor, child, graph, collision and recipient owners. Unregistered. */
final class NativeSolarWork29Scene extends NativeSolarChildFactory implements NativeSolarWork29.Scene,
        NativeSolarWork29Query.Runtime {
    /** One shared1743100 component activation service also consumed by Work27. */
    interface ComponentActivation { void original172c6b0(NativeSolarWork29Dispatch.ComponentRequest request); }
    interface Runtime {
        NativeSolarActorSelection.Context originalSelectionContext();
        float originalSelectorRange10fb30();
        float originalTime446fe0();
        long originalNow181b60();
        int originalPolicy304();
        boolean originalPriority854870();
        long original847700Context();
    }
    /** Actual13FCD70 records and6F2BB0 feedback recipient contexts, independent of MC entity iteration. */
    static final class Recipients {
        record Player(int occupiedIndex,int owner938,int fallbackOwner583820) {}
        record Receiver(int context60,Supplier<float[]> originalPositionA36b50,
                        Consumer<NativeSolarWork29Presentation.Request> originalE88e70) {
            Receiver { Objects.requireNonNull(originalPositionA36b50);Objects.requireNonNull(originalE88e70); }
        }
        private TreeMap<Integer,Player> players;
        private final Map<Integer,Integer> query6f2bb0=new LinkedHashMap<>();
        private final Map<Integer,Receiver> contexts=new LinkedHashMap<>();
        private List<NativeSolarWork29Presentation.PlayerRecord> order;
        void publishOriginalPlayerPool(List<Player> actualOccupiedRows) {
            var next=new TreeMap<Integer,Player>();for(Player row:actualOccupiedRows) {
                if(row.occupiedIndex()<0||next.putIfAbsent(row.occupiedIndex(),row)!=null)
                    throw new IllegalArgumentException("Duplicate or invalid original occupied player index");
            }
            order=next.values().stream().map(p->new NativeSolarWork29Presentation.PlayerRecord(p.occupiedIndex(),p.owner938())).toList();
            players=next;
        }
        void publishOriginal6f2bb0(int entity,Receiver actualOrNull) {
            int context=actualOrNull==null?-1:actualOrNull.context60();
            Integer previous=query6f2bb0.put(entity,context);
            if(previous!=null&&previous!=context&&!query6f2bb0.containsValue(previous))contexts.remove(previous);
            if(actualOrNull!=null)contexts.put(context,actualOrNull);
        }
        void retire(int entity){
            var context=query6f2bb0.remove(entity);
            if(context!=null&&context!=-1&&!query6f2bb0.containsValue(context))contexts.remove(context);
        }
        List<NativeSolarWork29Presentation.PlayerRecord> orderedPlayers() {
            if(order==null)throw new IllegalStateException("Actual player pool has not been published");
            return order;
        }
        int fallback(NativeSolarWork29Presentation.PlayerRecord player) {
            return Objects.requireNonNull(players.get(player.originalOccupiedIndex())).fallbackOwner583820();
        }
        int context(int entity) {
            return Objects.requireNonNull(query6f2bb0.get(entity),"Actual6F2BB0 query has not been published");
        }
        Receiver receiver(int context) { return Objects.requireNonNull(contexts.get(context),"Actual feedback context60 is absent"); }
    }
    private final NativeSolarActorScene actors;
    private final NativeSolarChildFactory.Sequence sequence;
    private final NativeSolarTargetActorInputs inputs;
    private final NativeSolarWork29Query query;
    private final Runtime runtime;
    private final Recipients recipients;
    private final ComponentActivation activation;
    NativeSolarWork29Scene(NativeSolarChildFactory sharedFactory,NativeSolarActorScene actualActors,
            NativeSolarChildFactory.Sequence actualSequence,NativeSolarTargetActorInputs actualInputs,
            NativeSolarMcSpatialScene actualCollision,NativeSolarFloatMath actualMath,
            Runtime actualRuntime,Recipients actualRecipients,ComponentActivation sharedActivation) {
        super(sharedFactory,actualSequence);actors=Objects.requireNonNull(actualActors);sequence=actualSequence;
        inputs=Objects.requireNonNull(actualInputs);runtime=Objects.requireNonNull(actualRuntime);
        recipients=Objects.requireNonNull(actualRecipients);activation=Objects.requireNonNull(sharedActivation);
        query=new NativeSolarWork29Query(actualSequence.routes(),actualSequence.bound(),actualCollision,actualMath,this);
    }
    @Override public NativeSolarWork29.Query queryOriginal1726180(NativeSolarWork29 work) { return query.queryOriginal1726180(work); }
    @Override public NativeSolarWork16.Frame originalQueryFrame(NativeSolarWork29 work) { return query.originalQueryFrame(work); }
    @Override public float[] originalTargetPoint28ad20(NativeSolarWork29 work,NativeSolarWork16.Frame frame,int target) {
        return query.originalTargetPoint28ad20(work,frame,target);
    }
    @Override public int actualSequenceEntity2c(NativeSolarWork29 work) { requireWork(work);return sequence.owner().originalEntity2C(); }
    @Override public int actualOwnerActor24(NativeSolarWork29 work) { requireWork(work);return sequence.owner().actor().sourceId(); }
    @Override public void markOriginalEntity2000(NativeSolarWork29 work) {
        int entity=actualSequenceEntity2c(work);if(entity==-1)return;
        var actor=actors.actors().require(entity);actor.storeOriginalFlags4(actor.flags4()|0x2000);
    }
    @Override public NativeSolarActorSelection.Context actualSelectionContext() { return runtime.originalSelectionContext(); }
    @Override public float originalSelectorRange10fb30() { return runtime.originalSelectorRange10fb30(); }
    @Override public void activateOriginalComponent(NativeSolarWork29Dispatch.ComponentRequest request) {
        if(request.sequence()!=sequence.routes().originalSequence())throw new IllegalArgumentException("Activation crossed original sequence");
        activation.original172c6b0(request);
    }
    @Override public Iterable<NativeSolarWork29Presentation.PlayerRecord> originalPlayerRecords13fcd70() { return recipients.orderedPlayers(); }
    @Override public int originalFallbackOwner583820(NativeSolarWork29Presentation.PlayerRecord player) { return recipients.fallback(player); }
    @Override public int originalOwnerEntity2c(int owner) { return actors.actors().require(owner).originalEntity2C(); }
    @Override public int originalReceiverContext60(int recipient) { return recipients.context(recipient); }
    @Override public float[] originalReceiverPositionA36b50(int context) { return recipients.receiver(context).originalPositionA36b50().get().clone(); }
    @Override public long originalNow181b60() { return runtime.originalNow181b60(); }
    @Override public float originalTime446fe0() { return runtime.originalTime446fe0(); }
    @Override public int originalPolicy304() { return runtime.originalPolicy304(); }
    @Override public boolean originalPriority854870() { return runtime.originalPriority854870(); }
    @Override public long actual847700Context(NativeSolarWork29 work) { requireWork(work);return runtime.original847700Context(); }
    @Override public void enqueueOriginalE88e70(NativeSolarWork29Presentation.Request request) {
        recipients.receiver(request.receiverContext60()).originalE88e70().accept(request);
    }
    @Override public int originalPredicateEntity(int recipient) { return inputs.originalPredicateEntity(recipient); }
    @Override public int originalEntitySlotByte8(int slot) { return inputs.originalEntitySlotByte8(slot); }
    @Override public int originalEntitySlotParent3c(int slot) { return inputs.originalEntitySlotParent3c(slot); }
    @Override public int[] actualMerged977ATags(int entity) { return inputs.actualMerged977ATags(entity); }
    @Override public NativeSolarNamedGraph.Vec4 actualD7020(int entity,int key) { return inputs.actualD7020(entity,key); }
    @Override public Boolean mcRequiredTagAdmission(int entity) { return inputs.mcRequiredTagAdmission(entity); }
    @Override public int originalOwnerEntity2c(NativeSolarActorSelection.Context context) { return inputs.originalOwnerEntity2c(context); }
    @Override public int originalEntityParent3c(int entity) { return inputs.originalEntityParent3c(entity); }
    @Override public Long originalTargetToken(int target) { return inputs.originalTargetToken(target); }
    @Override public NativeSolarActorSelection.Context original8485b0(int target) { return inputs.original8485b0(target); }
    @Override public int originalPlayer1612350(int target) { return inputs.originalPlayer1612350(target); }
    @Override public boolean originalActorBit1743860(int target) { return inputs.originalActorBit1743860(target); }
    @Override public int originalTeamOverride164f5d0(int target) { return inputs.originalTeamOverride164f5d0(target); }
    @Override public int originalTeamRelation1650210(int a,int b) { return inputs.originalTeamRelation1650210(a,b); }
    @Override public Integer originalInterface8ControllerC8(int target) { return inputs.originalInterface8ControllerC8(target); }
    @Override public Boolean original3ff7Host662(int target) { return inputs.original3ff7Host662(target); }
    @Override public boolean original846a40(int team,int target) { return inputs.original846a40(team,target); }
    @Override public boolean original17235f0(int target,float range) { return inputs.original17235f0(target,range); }
    private void requireWork(NativeSolarWork29 work) {
        if(work.source.sequence()!=sequence.routes().originalSequence())throw new IllegalArgumentException("Work belongs to another original sequence");
    }
}
