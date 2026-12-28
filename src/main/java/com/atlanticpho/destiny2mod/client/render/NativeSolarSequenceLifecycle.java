package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** Original16CB190/10ED1D0 and persistent owner33C policy. Unregistered. */
final class NativeSolarSequenceLifecycle implements NativeSolarGraphOwner.Completion {
    record Source(int sequence, int original343, int originalFlags382, int originalReferences384,
                  int originalPersistentOwner33C, int definitionPersistentCount230, int definitionFlags3A8) {
        Source {
            if ((original343 & ~255) != 0 || (originalFlags382 & ~65535) != 0
                    || (originalReferences384 & ~255) != 0 || definitionPersistentCount230 < 0)
                throw new IllegalArgumentException("Original sequence lifecycle fields required");
        }
    }
    /** The original notification receives this exact sequence component context. */
    @FunctionalInterface interface Listener { void original16CB190(NativeSolarSequenceLifecycle sequence); }
    interface Scene {
        int originalD6A30(int componentOwner24);
        int originalEntityMainOwner4C(int entity2C);
        boolean original799720(int resolvedComponentOwner);
        boolean originalActorBitset10ED239(int entity2C);
        void original256F30(int entity2C);
        void original63C100(int entity2C, int resolvedComponentOwner);
    }
    /** Actual293CA0/294280/294000 pool; a failed original allocation returns-1. */
    interface PersistentOwnerPool {
        boolean original293CA0Full();
        int original294280Allocate(int actualComponentOwner24);
        void original294000Release(int exactHandle);
    }

    private final Source source;
    private final NativeSolarActorState.Actor actor;
    private final Scene scene;
    private final PersistentOwnerPool pool;
    private final Supplier<List<Listener>> actualListeners;
    private final NativeSolarWork23.OwnerReferences references;
    private int mode343, flags382, persistentOwner33C;

    NativeSolarSequenceLifecycle(Source actualSource, NativeSolarActorState.Actor actualActor,
            Scene actualScene, PersistentOwnerPool actualPool,
            Supplier<List<Listener>> originalListenerOrder) {
        source = Objects.requireNonNull(actualSource); actor = Objects.requireNonNull(actualActor);
        scene = Objects.requireNonNull(actualScene); pool = Objects.requireNonNull(actualPool);
        actualListeners = Objects.requireNonNull(originalListenerOrder);
        mode343 = source.original343(); flags382 = source.originalFlags382();
        persistentOwner33C = source.originalPersistentOwner33C();
        references = new NativeSolarWork23.OwnerReferences(source.originalReferences384(),
                () -> (flags382 & 0x80) != 0, this::original10EAB70, this::original10E9940);
    }

    NativeSolarWork23.OwnerReferences originalOwnerReferences() { return references; }
    int originalFlags382() { return flags382; }
    int originalPersistentOwner33C() { return persistentOwner33C; }
    int originalMode343() { return mode343; }
    void storeOriginal343(int value) { mode343 = value & 255; }
    void storeOriginalFlags382(int value) { flags382 = value & 65535; }

    /** Always notify before the optional original owner termination request. */
    @Override public void originalRootCompleted(NativeSolarActorState.Actor actualActor, int sequence) {
        if (actualActor != actor || sequence != source.sequence())
            throw new IllegalArgumentException("Completion belongs to another original sequence allocation");
        boolean terminate = mode343 == 2 || ((source.definitionFlags3A8() & 2) != 0 && mode343 != 1);
        for (Listener listener : List.copyOf(actualListeners.get()))
            Objects.requireNonNull(listener).original16CB190(this);
        if (terminate) original10ED1D0();
    }

    /** This differs from Work38: main-owner branch does not require799720. */
    void original10ED1D0() {
        int entity = actor.originalEntity2C();
        int resolved = scene.originalD6A30(actor.sourceId());
        if (resolved == scene.originalEntityMainOwner4C(entity)) {
            flags382 |= 0x20;
            if (scene.originalActorBitset10ED239(entity)) scene.original256F30(entity);
        } else if (scene.original799720(resolved)) {
            scene.original63C100(entity, resolved);
        } else {
            flags382 |= 0x20;
        }
    }

    /** 10E9940: register only a sequence with actual persistent definitions. */
    void original10E9940() {
        if (persistentOwner33C != -1 || source.definitionPersistentCount230() <= 0) return;
        if (!pool.original293CA0Full())
            persistentOwner33C = pool.original294280Allocate(actor.sourceId());
    }

    /** 10EAB70: release the exact pool entry and then invalidate it. */
    void original10EAB70() {
        if (persistentOwner33C == -1) return;
        pool.original294000Release(persistentOwner33C);
        persistentOwner33C = -1;
    }
}
