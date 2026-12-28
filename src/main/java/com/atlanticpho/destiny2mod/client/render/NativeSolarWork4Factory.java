package com.atlanticpho.destiny2mod.client.render;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Concrete original Work4 factory for the whole sequence container. Unregistered. */
final class NativeSolarWork4Factory implements NativeSolarTypedWorkFactory.AdditionalKinds {
    interface Scenes {
        NativeSolarWork4.Scene originalParticleScene(NativeSolarWork4.Definition definition,
                                                    NativeSolarGraphOwner actualActor);
    }
    private final NativeSolarWork4.Effects effects;
    private final Scenes scenes;
    private final Map<Long,NativeSolarWork4> works=new HashMap<>();
    NativeSolarWork4Factory(NativeSolarWork4.Effects actualEffects,Scenes actualScenes) {
        effects=Objects.requireNonNull(actualEffects);scenes=Objects.requireNonNull(actualScenes);
    }
    record Prepared(NativeSolarWork4.Definition definition,NativeSolarWork4.InitialState initial){}
    @Override public NativeSolarSequenceOwner.Callbacks bindOriginal(int sequence,
            NativeSolarSequenceFactory.WorkRow source,NativeSolarWorkClock.State actualClock,
            NativeSolarGraphOwner actualActor) {
        long id=key(sequence,source.index());
        if(works.containsKey(id))throw new IllegalArgumentException("Particle Work was already assembled in this actor allocation");
        var prepared=(Prepared)NativeSolarSequenceSources.binding(sequence,source);
        var definition=prepared.definition();
        var work=new NativeSolarWork4(definition,prepared.initial(),actualClock,effects,
                scenes.originalParticleScene(definition,actualActor));
        works.put(id,work);
        return work.callbacks();
    }
    NativeSolarWork4 originalInstance(int sequence,int work) {
        return Objects.requireNonNull(works.get(key(sequence,work)),"Original Work4 is not assembled");
    }
    @Override public NativeSolarWork4 originalParticleWork(int sequence,int work) {
        return originalInstance(sequence,work);
    }
    NativeSolarWork4.Effects originalEffectPool() { return effects; }
    private static long key(int sequence,int work) {
        return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);
    }
}
