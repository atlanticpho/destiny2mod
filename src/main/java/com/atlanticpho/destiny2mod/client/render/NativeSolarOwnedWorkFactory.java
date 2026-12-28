package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarOwnedWorkCallbacks;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Actual per-index27/38/5 callback assembly for SequenceFactory. Unregistered. */
final class NativeSolarOwnedWorkFactory {
    record Definition(int kind,NativeSolarOwnedWorkCallbacks.Source27 source27,int sourceMaterial24,
                      boolean includeAttachments49,float weightEnd) {}
    interface Scene {
        void original172A580(Definition definition,NativeSolarOwnedWorkCallbacks.Request27 request,
                             NativeSolarSequenceGraphBindings.Bound actualInputs);
        NativeSolarOwnedWorkCallbacks.Bridge38 actualRelationBridge38();
        NativeSolarOwnedWorkCallbacks.Bridge5 actualMaterialBridge5();
        /** Actual10F1190/source20 selection; B0 andentity2C remain separate. */
        int originalSelectedActor5(Definition definition);
        /**3407E0 requires both originalB1F3F0 and callerconfiguration+8. */
        boolean originalB1F3F0();
        int actualKind5CallerConfiguration8();
    }
    private final int sequence;
    private final NativeSolarGraphOwner actor;
    private final NativeSolarSequenceGraphBindings.Bound inputs;
    private final Scene scene;
    private final Map<Integer,NativeSolarOwnedWorkCallbacks.State27> states27=new HashMap<>();
    private final Map<Integer,NativeSolarOwnedWorkCallbacks.State5> states5=new HashMap<>();
    private final Map<Integer,NativeSolarWorkClock.State> clocks=new HashMap<>();

    NativeSolarOwnedWorkFactory(int actualSequence,NativeSolarGraphOwner actualActor,Scene actualScene) {
        sequence=actualSequence;actor=Objects.requireNonNull(actualActor);scene=Objects.requireNonNull(actualScene);
        inputs=NativeSolarSequenceGraphBindings.bind(actor.actor().wrapperTag(),sequence,actor.actor().allocation(),
                Map.of(actor.graph().source().resourceTag(),actor.graph()));
    }
    NativeSolarOwnedWorkCallbacks.State27 original27(int originalWorkIndex) {
        return Objects.requireNonNull(states27.get(originalWorkIndex),"Actual Work27 state is not assembled");
    }
    NativeSolarOwnedWorkCallbacks.State5 original5(int originalWorkIndex) {
        return Objects.requireNonNull(states5.get(originalWorkIndex),"Actual Work5 state is not assembled");
    }
    NativeSolarWorkClock.State originalClock(int originalWorkIndex) {
        return Objects.requireNonNull(clocks.get(originalWorkIndex),"Actual owned Work clock is not assembled");
    }
    boolean hasOriginal5(int index) { return states5.containsKey(index); }
    record MaterialParameters(float age,float strength) {}
    MaterialParameters original3434e0(int index) {
        var clock=originalClock(index);
        float remaining=NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);
        float age=clock.selectedDuration>0?Math.min(1,Math.max(0,1-remaining/clock.selectedDuration)):0;
        // All three Work5 +0x50 programs load a literal float4 of ones.
        return new MaterialParameters(age,1f);
    }

    NativeSolarSequenceOwner.Callbacks bindOriginal(NativeSolarSequenceFactory.WorkRow row,
                                                    NativeSolarWorkClock.State clock,Definition source) {
        if(clocks.putIfAbsent(row.index(),Objects.requireNonNull(clock))!=null)
            throw new IllegalArgumentException("Actual Work clock already exists");
        var owner=new NativeSolarOwnedWorkCallbacks.Owner(actor.actor().allocation(),sequence,row.index());
        ByteBuffer raw=row.runtime();
        if(source.kind()==27) {
            var state=new NativeSolarOwnedWorkCallbacks.State27(owner,raw.getFloat(0x34),
                    new NativeSolarNamedGraph.Vec4(raw.getInt(0x20),raw.getInt(0x24),raw.getInt(0x28),raw.getInt(0x2C)),raw.get(0x30)!=0);
            if(states27.putIfAbsent(row.index(),state)!=null)throw new IllegalArgumentException("Actual Work27 already exists");
            NativeSolarOwnedWorkCallbacks.Bridge27 bridge=request->scene.original172A580(source,request,inputs);
            return new NativeSolarSequenceOwner.Callbacks(null,
                    (index,current,elapsed)->NativeSolarOwnedWorkCallbacks.start27(state,source.source27(),clock(current),bridge),
                    (index,current)->NativeSolarOwnedWorkCallbacks.end27(state,source.source27(),clock(current),bridge),
                    (index,current)->NativeSolarOwnedWorkCallbacks.end27(state,source.source27(),clock(current),bridge),
                    (index,current,delta)->NativeSolarOwnedWorkCallbacks.tick27(state,source.source27(),clock(current),delta,bridge),null);
        }
        if(source.kind()==38) {
            return new NativeSolarSequenceOwner.Callbacks(null,
                    (index,current,elapsed)->NativeSolarOwnedWorkCallbacks.start38(actor.actor().sourceId(),
                            actor.actor().originalEntity2C(),scene.actualRelationBridge38()),null,null,null,null);
        }
        if(source.kind()!=5)throw new IllegalArgumentException("Unowned callback kind");
        if(!NativeSolarOwnedWorkCallbacks.originalKind5Registration(scene.originalB1F3F0(),scene.actualKind5CallerConfiguration8()))
            return NativeSolarSequenceOwner.Callbacks.NONE;
        var state=new NativeSolarOwnedWorkCallbacks.State5(raw.getInt(0x18),raw.getFloat(0x1C));
        if(states5.putIfAbsent(row.index(),state)!=null)throw new IllegalArgumentException("Actual Work5 already exists");
        NativeSolarSequenceOwner.Action end=(index,current)->NativeSolarOwnedWorkCallbacks.end5(state,
                scene.originalSelectedActor5(source),source.includeAttachments49(),scene.actualMaterialBridge5());
        return new NativeSolarSequenceOwner.Callbacks(null,
                (index,current,elapsed)->NativeSolarOwnedWorkCallbacks.start5(state,owner,source.sourceMaterial24(),
                        actor.actor().sourceId(),()->scene.originalSelectedActor5(source),source.includeAttachments49(),
                        ()->clock(current),scene.actualMaterialBridge5()),end,end,null,null);
    }
    private static NativeSolarOwnedWorkCallbacks.Clock clock(NativeSolarWorkClock.State state) {
        boolean indefinite=state.remainingTicks==NativeSolarWorkClock.INDEFINITE;
        return new NativeSolarOwnedWorkCallbacks.Clock(state.selectedDuration,indefinite,
                indefinite?-1.0f:NativeSolarWorkClock.ticksToSeconds(state.remainingTicks));
    }
}
