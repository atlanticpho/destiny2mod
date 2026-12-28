package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Whole owned sequence construction from all source nodes and actual typed callbacks. Unregistered. */
final class NativeSolarSequenceFactory {
    record WorkRow(int index,int sourceOffset,int sourceSchema,int nameHash,int parentPacked,
                   NativeSolarWorkClock.SourceDefinition definition,
                   int runtimeOffset,int runtimeSchema,byte[] runtimeBytes) {
        ByteBuffer runtime(){return ByteBuffer.wrap(runtimeBytes).order(ByteOrder.LITTLE_ENDIAN);}
    }
    record Source(int sequence,List<WorkRow> works) {}
    interface TypedCallbacks {
        /** Every actual Work index is bound separately, including source-confirmed null slots. */
        NativeSolarSequenceOwner.Callbacks bindOriginal(int sequence,WorkRow source,
                NativeSolarWorkClock.State actualClock,NativeSolarGraphOwner actualActor);
    }

    private NativeSolarSequenceFactory() {}

    /**
     * Restore the literal owned clock/list template. Original activation starts
     * groups afterwards; this factory never starts every root group implicitly.
     * Settings and RNG are mandatory actual source inputs, shared across actors.
     */
    static NativeSolarSequenceOwner createOriginalTemplate(int sequence,NativeSolarGraphOwner owner,
            TypedCallbacks actualCallbacks,NativeSolarWorkClock.SharedRandom actualRandom,
            NativeSolarSequenceOwner.Settings actualSettings) {
        Objects.requireNonNull(owner);Objects.requireNonNull(actualCallbacks);
        var source=NativeSolarSequenceSources.source(sequence);
        var groups=NativeSolarSequenceGroupSources.source(sequence);
        List<NativeSolarSequenceOwner.Work> works=new ArrayList<>(source.works().size());
        NativeSolarWorkClock.State[] workStates=new NativeSolarWorkClock.State[source.works().size()];
        for(var row:source.works()) {
            // The 17 source templates have zeroed work clock prefixes.
            var state=new NativeSolarWorkClock.State(0);
            workStates[row.index()]=state;
            var callbacks=Objects.requireNonNull(actualCallbacks.bindOriginal(sequence,row,state,owner));
            works.add(new NativeSolarSequenceOwner.Work(row.definition(),row.parentPacked(),callbacks));
        }
        NativeSolarSourceGroup.State[] groupStates=new NativeSolarSourceGroup.State[groups.size()];
        float[] selectedDelay=new float[groups.size()];boolean[] disabled=new boolean[groups.size()];
        // All 175 original group records are zero, including the child-active byte.
        for(int i=0;i<groupStates.length;i++)groupStates[i]=new NativeSolarSourceGroup.State(0,true);
        var empty=it.unimi.dsi.fastutil.ints.IntArrays.EMPTY_ARRAY;
        return new NativeSolarSequenceOwner(works,
                NativeSolarSequenceSources.definition(sequence).groupPlan(),
                workStates,groupStates,selectedDelay,disabled,0xffff,0xffff,
                empty,empty,Objects.requireNonNull(actualRandom),
                Objects.requireNonNull(actualSettings),owner.bindOriginalSequenceInputs(sequence));
    }
}
