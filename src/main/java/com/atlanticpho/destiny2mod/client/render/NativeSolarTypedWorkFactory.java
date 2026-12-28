package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Per-sequence typed construction of every owned Work. Unregistered whole-skill assembly. */
final class NativeSolarTypedWorkFactory implements NativeSolarSequenceFactory.TypedCallbacks {
    // Keep the creation owner query at the original start callback. One
    // work-local dispatch object replaces four captured function instances.
    private static final class CreationCallbacks extends NativeSolarSequenceOwner.Callbacks {
        private final NativeSolarWork16 work;
        private final Services services;
        private final NativeSolarWork16.Definition source;
        CreationCallbacks(NativeSolarWork16 work,Services services,NativeSolarWork16.Definition source){
            super(START|END|STOP|TICK);
            this.work=work;this.services=services;this.source=source;
        }
        @Override void start08(int index,NativeSolarWorkClock.State state,float elapsed){
            work.start(Objects.requireNonNull(services.originalCreationOwner(source)));
        }
        @Override void end10(int index,NativeSolarWorkClock.State state){work.endOrStop();}
        @Override void stop18(int index,NativeSolarWorkClock.State state){work.endOrStop();}
        @Override void tick30(int index,NativeSolarWorkClock.State state,float delta){work.tick(delta);}
    }
    /** Actual actor/model/audio/render queries, shared with the one child/graph container. */
    interface Services {
        NativeSolarOwnedWorkFactory.Scene originalOwnedWorkScene();
        NativeSolarWork6.Scene originalAudioScene(NativeSolarWork6.Definition source);
        NativeSolarWork6.Playback originalAudioPlayback();
        NativeSolarWork16.Scene originalActorCreationScene();
        /** Sample10F12A0/B0/entity2C only when the original start callback requests it. */
        NativeSolarWork16.Owner originalCreationOwner(NativeSolarWork16.Definition source);
        NativeSolarWork23.Scene originalScreenScene(NativeSolarWork23.Definition source);
        NativeSolarWork29.Scene originalTargetScene(NativeSolarWork29Dispatch.Work source);
        NativeSolarWork33.Scene originalLightScene(NativeSolarWork33.Definition source);
        NativeSolarWork75.Scene originalLocalEventScene(NativeSolarWork75.Definition source);
        NativeSolarWork39Lifecycle.Scene originalLensFlareScene(NativeSolarWork39Lifecycle.Definition source);
    }
    /** Implemented by the actual Work4 lifecycle factory, never an empty fallback. */
    interface AdditionalKinds {
        NativeSolarSequenceOwner.Callbacks bindOriginal(int sequence,NativeSolarSequenceFactory.WorkRow source,
                NativeSolarWorkClock.State actualClock,NativeSolarGraphOwner actualActor);
        NativeSolarWork4 originalParticleWork(int sequence,int work);
    }
    private final int sequence;
    private final NativeSolarGraphOwner actor;
    private final NativeSolarSequenceGraphBindings.Bound inputs;
    private final NativeSolarWorkClock.SharedRandom random;
    private final NativeSolarFloatMath math;
    private final NativeSolarOriginalMath originalMath;
    private final NativeSolarWork29Queues targetQueues;
    private final Services services;
    private final AdditionalKinds additional;
    private final NativeSolarOwnedWorkFactory owned;
    private final Map<Integer,Object> instances=new HashMap<>();
    private final Map<Integer,NativeSolarWorkClock.State> clocks=new HashMap<>();
    private final Map<Integer,NativeSolarSequenceFactory.WorkRow> rows=new TreeMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> boundCallbacks=new HashMap<>();

    NativeSolarTypedWorkFactory(int originalSequence,NativeSolarGraphOwner actualActor,
            NativeSolarWorkClock.SharedRandom sharedRandom,NativeSolarFloatMath actualMath,
            NativeSolarOriginalMath actualOriginalMath,NativeSolarWork29Queues sharedTargetQueues,
            Services actualServices,AdditionalKinds actualAdditionalKinds) {
        sequence=originalSequence;actor=Objects.requireNonNull(actualActor);
        random=Objects.requireNonNull(sharedRandom);math=Objects.requireNonNull(actualMath);
        originalMath=Objects.requireNonNull(actualOriginalMath);targetQueues=Objects.requireNonNull(sharedTargetQueues);
        services=Objects.requireNonNull(actualServices);additional=actualAdditionalKinds;
        inputs=NativeSolarSequenceGraphBindings.bind(actor.actor().wrapperTag(),sequence,actor.actor().allocation(),
                Map.of(actor.graph().source().resourceTag(),actor.graph()));
        owned=new NativeSolarOwnedWorkFactory(sequence,actor,Objects.requireNonNull(services.originalOwnedWorkScene()));
    }

    NativeSolarOwnedWorkFactory originalOwnedWorks() { return owned; }
    NativeSolarWorkClock.State originalClock(int index) {
        return Objects.requireNonNull(clocks.get(index),"Actual Work clock is not assembled");
    }
    <T> T originalInstance(int index,Class<T> type) {
        return type.cast(Objects.requireNonNull(instances.get(index),"Actual typed Work instance is not assembled"));
    }

    @Override public NativeSolarSequenceOwner.Callbacks bindOriginal(int actualSequence,
            NativeSolarSequenceFactory.WorkRow row,NativeSolarWorkClock.State clock,NativeSolarGraphOwner actualActor) {
        if(sequence!=actualSequence||actor!=actualActor)
            throw new IllegalArgumentException("Typed callbacks crossed an original sequence allocation");
        if(clocks.putIfAbsent(row.index(),Objects.requireNonNull(clock))!=null)
            throw new IllegalArgumentException("Original Work index was constructed twice");
        rows.put(row.index(),row);
        NativeSolarSequenceOwner.Callbacks callbacks;
        var binding=NativeSolarSequenceSources.binding(sequence,row);
        switch(row.definition().kind()) {
            case 0 -> callbacks=NativeSolarWork0.callbacks(row.definition());
            case 2 -> {
                var source=(NativeSolarWork2Sources.Source)binding;
                var channel=source.newOriginalChannel();instances.put(row.index(),channel);
                var bound=actor.bridge().bindOriginalWork2(sequence,row.index(),channel,source.expression(),inputs);
                callbacks=NativeSolarWork2.callbacks(source.definition(),bound);
            }
            case 5,27,38 -> callbacks=owned.bindOriginal(row,clock,(NativeSolarOwnedWorkFactory.Definition)binding);
            case 6 -> {
                var source=(NativeSolarWork6.Definition)binding;
                var work=new NativeSolarWork6(source,inputs,Objects.requireNonNull(services.originalAudioScene(source)),
                        Objects.requireNonNull(services.originalAudioPlayback()));
                instances.put(row.index(),work);callbacks=work.callbacks();
            }
            case 16 -> {
                var source=(NativeSolarWork16.Definition)binding;
                var state=new NativeSolarWork16.State(NativeSolarChildActors.Weak.invalid(),NativeSolarChildActors.Weak.invalid());
                var work=new NativeSolarWork16(source,state,random,math,
                        Objects.requireNonNull(services.originalActorCreationScene()));
                instances.put(row.index(),work);
                callbacks=new CreationCallbacks(work,services,source);
            }
            case 23 -> {
                var source=(NativeSolarWork23.Definition)binding;
                var work=new NativeSolarWork23(source,Objects.requireNonNull(services.originalScreenScene(source)),
                        actor.originalSequenceLifecycle(sequence).originalOwnerReferences(),originalMath);
                instances.put(row.index(),work);callbacks=work.callbacks();
            }
            case 29 -> {
                var source=(NativeSolarWork29Dispatch.Work)binding;
                var work=new NativeSolarWork29(source,row,clock,targetQueues,random,math,
                        Objects.requireNonNull(services.originalTargetScene(source)));
                instances.put(row.index(),work);callbacks=work.callbacks();
            }
            case 33 -> {
                var source=(NativeSolarWork33.Definition)binding;
                var work=new NativeSolarWork33(source,Objects.requireNonNull(services.originalLightScene(source)),math);
                instances.put(row.index(),work);callbacks=work.callbacks();
            }
            case 75 -> {
                var source=(NativeSolarWork75.Definition)binding;
                var work=new NativeSolarWork75(source,Objects.requireNonNull(services.originalLocalEventScene(source)));
                instances.put(row.index(),work);callbacks=work.callbacks();
            }
            case 39 -> {
                var source=(NativeSolarWork39Lifecycle.Definition)binding;
                var work=new NativeSolarWork39Lifecycle(source,row.runtimeBytes(),clock,
                        actor.originalSequenceLifecycle(sequence).originalOwnerReferences(),
                        Objects.requireNonNull(services.originalLensFlareScene(source)));
                instances.put(row.index(),work);callbacks=work.callbacks();
            }
            case 4 -> {
                if(additional==null)
                    throw new IllegalStateException("Actual original Work lifecycle is not assembled: kind"+row.definition().kind());
                callbacks=Objects.requireNonNull(additional.bindOriginal(sequence,row,clock,actor));
                if(!callbacks.hasStart08()||!callbacks.hasEnd10()||!callbacks.hasStop18())
                    throw new IllegalArgumentException("Original registered lifecycle slots cannot become empty callbacks");
            }
            default -> throw new IllegalArgumentException("New unconverted original Work kind"+row.definition().kind());
        }
        var guarded=guard(row.index(),clock,callbacks);boundCallbacks.put(row.index(),guarded);
        return guarded;
    }

    /**10EA2A0 dispatches actual slot20 in definition order; its caller supplies the real stop bit. */
    void forwardOriginalSlot20(boolean actualStop) {
        for(var row:rows.values())if(row.definition().kind()==6)
            originalInstance(row.index(),NativeSolarWork6.class).forwarded(actualStop);
    }
    /**10EC610 dispatches destructor28, distinct from scheduler stop18. */
    void destroyOriginalSlot28() {
        for(var row:rows.values()) {
            int index=row.index();
            switch(row.definition().kind()) {
                case 4 -> additional.originalParticleWork(sequence,index).stopOriginalSlot28();
                case 5,6,16,23,33 -> {
                    var action=boundCallbacks.get(index);
                    if(action.hasEnd10())action.end10(index,originalClock(index));
                }
                case 29 -> originalInstance(index,NativeSolarWork29.class).destroyOriginal172a070();
                case 39 -> originalInstance(index,NativeSolarWork39Lifecycle.class).stopOriginalSlot28();
                case 0,2,27,38,75 -> {} //Actual registry28 is null for these kinds.
                default -> throw new IllegalStateException("Unconverted original destructor slot");
            }
        }
    }
    /**10EFA40 first rebinds owner sockets, then these actual resource callbacks40. */
    void rebuildOriginalSlot40() {
        for(var row:rows.values())switch(row.definition().kind()) {
            case 33 -> originalInstance(row.index(),NativeSolarWork33.class).resourceChanged();
            case 39 -> originalInstance(row.index(),NativeSolarWork39Lifecycle.class).rebuildOriginal18Fa170();
            default -> {} //All other owned registry40 entries are null.
        }
    }
    /**10EA9F0 supplies inverse original644930 to every non-null visibility48. */
    void visibilityOriginalSlot48(boolean actualInverse644930) {
        for(var row:rows.values()) {
            var action=boundCallbacks.get(row.index());
            if(action.hasVisibility48())action.visibility48(row.index(),originalClock(row.index()),actualInverse644930);
        }
    }
    void placementOriginalSlot50() {
        for(var row:rows.values())if(row.definition().kind()==4)
            additional.originalParticleWork(sequence,row.index()).placementOriginalSlot50();
    }
    /**10EDE70 stores owner340/341 before forwarding slot58; these are value and mask bytes. */
    void publicationOriginalSlot58(int actual340,int actual341) {
        if(((actual340|actual341)&~255)!=0)throw new IllegalArgumentException("Original publication bytes required");
        for(var row:rows.values())switch(row.definition().kind()) {
            case 4 -> additional.originalParticleWork(sequence,row.index()).flagsOriginalSlot58();
            case 16 -> originalInstance(row.index(),NativeSolarWork16.class).categoryOriginal1430040(actual340,actual341);
            case 33 -> originalInstance(row.index(),NativeSolarWork33.class).ownerViewFlags(actual340,actual341);
            default -> {} //Other owned registry58 entries are null.
        }
    }
    void synchronizationOriginalSlot60(long actualToken) {
        for(var row:rows.values())if(row.definition().kind()==6)
            originalInstance(row.index(),NativeSolarWork6.class).synchronizationToken(actualToken);
    }
    // Decode only actual declaration rows. State, clocks and scene inputs are
    // still bound per actor. Other kinds are owned by the delegated factories.
    static Object prepareBinding(int sequence,NativeSolarSequenceFactory.WorkRow row){
        return switch(row.definition().kind()){
            case 4 -> new NativeSolarWork4Factory.Prepared(NativeSolarWork4Sources.require(sequence,row.index()),
                    NativeSolarWork4.InitialState.read(row.runtimeBytes()));
            case 5,27,38 -> NativeSolarOwnedWorkSources.source(sequence,row.index());
            case 2 -> NativeSolarWork2Sources.require(sequence,row.index());
            case 6 -> NativeSolarWork6Sources.require(sequence,row.index());
            case 16 -> NativeSolarWork16Sources.find(sequence,row.index());
            case 23 -> NativeSolarWork23Sources.require(sequence,row.index());
            case 29 -> NativeSolarWork29Sources.find(sequence,row.index());
            case 33 -> NativeSolarWork33Sources.require(sequence,row.index());
            case 75 -> NativeSolarWork75Sources.require(sequence,row.index());
            case 39 -> NativeSolarWork39LifecycleSources.require(sequence,row.index());
            default -> null;
        };
    }
    private static void check(int expected,NativeSolarWorkClock.State expectedClock,
                              int index,NativeSolarWorkClock.State clock) {
        if(index!=expected||clock!=expectedClock)
            throw new IllegalArgumentException("Typed callback must use its original index and clock instance");
    }
    private static NativeSolarSequenceOwner.Callbacks guard(int index,NativeSolarWorkClock.State state,
                                                           NativeSolarSequenceOwner.Callbacks original) {
        return new Guarded(index,state,original);
    }
    private static final class Guarded extends NativeSolarSequenceOwner.Callbacks {
        private final int index;
        private final NativeSolarWorkClock.State clock;
        private final NativeSolarSequenceOwner.Callbacks target;
        Guarded(int index,NativeSolarWorkClock.State clock,NativeSolarSequenceOwner.Callbacks target){
            super(target.slots());
            this.index=index;this.clock=clock;this.target=target;
        }
        @Override float duration00(int i,NativeSolarWorkClock.State s,float v){check(index,clock,i,s);return target.duration00(i,s,v);}
        @Override void start08(int i,NativeSolarWorkClock.State s,float v){check(index,clock,i,s);target.start08(i,s,v);}
        @Override void end10(int i,NativeSolarWorkClock.State s){check(index,clock,i,s);target.end10(i,s);}
        @Override void stop18(int i,NativeSolarWorkClock.State s){check(index,clock,i,s);target.stop18(i,s);}
        @Override void tick30(int i,NativeSolarWorkClock.State s,float v){check(index,clock,i,s);target.tick30(i,s,v);}
        @Override void visibility48(int i,NativeSolarWorkClock.State s,boolean v){check(index,clock,i,s);target.visibility48(i,s,v);}
    }
}
