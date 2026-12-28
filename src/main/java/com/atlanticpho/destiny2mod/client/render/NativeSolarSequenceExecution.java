package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** Actual9479 postinitializer, frame and native extra callback ordering. Unregistered. */
final class NativeSolarSequenceExecution {
    interface RestartReference {
        boolean original233230();
        boolean originalWeakLive();
        void originalC3c1c0();
    }
    interface Scene extends NativeSolarSequenceActivation.Scene,NativeSolarSequenceLifecycle.Scene {
        /**ActualDECF0 result; null is an explicit query miss, never a guessed unavailable input. */
        NativeSolarSequenceTime.Binding originalTimeBinding348();
        /**ActualDD3E0 enumeration; each941870 call remains deferred until its source-order visit. */
        List<Supplier<NativeSolarChildActors.Weak>> original941870Providers(int actualEntity2C);
        NativeSolarSockets.PoseProvider originalPoseQuery644a00(int actualEntity2C,int mainOwner4C);
        void original63e350(int actualEntity2C,int mode);
        boolean original7978a0(int resolvedOwner);
        void original7977c0(int resolvedOwner);
        /**Actual643340→controller byte9, sampled even when the later threshold branch is skipped. */
        int originalControllerViewQuality9(int actualEntity2C);
        void original642bc0(int actualEntity2C,int request);
        boolean originalActorBitset32a3680(int actualEntity2C);
    }
    private final NativeSolarChildActors.Node node;
    private final NativeSolarActorScene.Sequence routeOwner;
    private final NativeSolarActorState.Registry actors;
    private final NativeSolarSequenceOwner owner;
    private final NativeSolarTypedWorkFactory works;
    private final NativeSolarSequenceActivation activation;
    private final NativeSolarSequenceLifecycle lifecycle;
    private final NativeSolarWorkClock.SharedRandom random;
    private final NativeSolarDynamicParticles dynamicParticles;
    private final Scene scene;
    private RestartReference restart50; //All17 BIN references50 are explicitly invalid.
    private java.util.function.LongUnaryOperator deltaProvider2e8; //All17 BIN references2E8 are invalid.
    private NativeSolarChildActors.Weak weakB8=NativeSolarChildActors.Weak.invalid();
    private int seed6c;
    private boolean initialized,destroyed;

    NativeSolarSequenceExecution(NativeSolarChildActors.Node actualNode,NativeSolarActorScene.Sequence actualRoutes,
            NativeSolarActorState.Registry actualActors,NativeSolarSequenceOwner actualOwner,
            NativeSolarTypedWorkFactory actualWorks,NativeSolarSequenceActivation actualActivation,
            NativeSolarWorkClock.SharedRandom actualRandom,NativeSolarDynamicParticles actualDynamicParticles,Scene actualScene) {
        node=Objects.requireNonNull(actualNode);routeOwner=Objects.requireNonNull(actualRoutes);
        actors=Objects.requireNonNull(actualActors);owner=Objects.requireNonNull(actualOwner);
        works=Objects.requireNonNull(actualWorks);activation=Objects.requireNonNull(actualActivation);
        lifecycle=node.graphOwner().originalSequenceLifecycle(activation.source().sequence());
        random=Objects.requireNonNull(actualRandom);dynamicParticles=Objects.requireNonNull(actualDynamicParticles);
        scene=Objects.requireNonNull(actualScene);
        //10EA920 visits all group states but only writes91E0. None of the175 owned states has that type.
    }
    NativeSolarSequenceActivation activation() { return activation; }
    NativeSolarTypedWorkFactory works() { return works; }
    NativeSolarActorScene.Sequence routes() { return routeOwner; }
    NativeSolarDynamicParticles dynamicParticles() { return dynamicParticles; }
    int originalSeed6c() { return seed6c; }
    NativeSolarChildActors.Weak originalB8() { return weakB8; }
    void storeOriginalRestart50(RestartReference actualReferenceOrNull) { restart50=actualReferenceOrNull; }
    void storeOriginalDeltaProvider2e8(java.util.function.LongUnaryOperator actualProviderOrNull) { deltaProvider2e8=actualProviderOrNull; }

    /** Registered9479 method1; the generic component dispatcher chooses its actual invocation order. */
    void initializeOriginal10Ee680() {
        if(initialized||destroyed)throw new IllegalStateException("Original9479 postinitialization state changed");
        activation.originalTime().initializeOriginal10EE680(scene.originalTimeBinding348());
        int resolved=scene.originalD6A30(node.actor().sourceId());
        boolean authority=scene.original799720(resolved);
        int entity=node.originalEntity2C();
        if(entity!=-1) {
            routeOwner.storeOriginalB0(weak(entity));
            for(var query:List.copyOf(scene.original941870Providers(entity)))
                routeOwner.storeOriginalB0(Objects.requireNonNull(query.get()));
        }
        int flags=lifecycle.originalFlags382();
        if(!authority)flags&=~0x100;
        flags|=0x40;lifecycle.storeOriginalFlags382(flags);
        if((flags&1)!=0)
            routeOwner.storeOriginalPoseInterface148(scene.originalPoseQuery644a00(entity,scene.originalEntityMainOwner4C(entity)));
        var actor=actors.require(entity);
        if((actor.flags4()&0x10000)==0) {
            actor.storeOriginalFlags4(actor.flags4()|0x10000);
            scene.original63e350(entity,0);
        }
        if((activation.originalFlags345()&2)!=0)scene.original10E9290();
        if(authority)seed6c=random.originalNextUpper16();
        //No91E0 group matched, so10EA920 does not query authority again or publish owner68/79BBD0.
        if((activation.source().definitionFlags3A8()&1)!=0&&activation.originalMode342()!=1&&authority) {
            activation.originalStart10ECC40(0.0f);
            lifecycle.storeOriginalFlags382(lifecycle.originalFlags382()|2);
        }
        if(weakB8.sourceId()==-1)weakB8=weak(entity);
        initialized=true;
    }

    /** Registered9479 method5. Work callbacks and group clocks share the actual owner instances. */
    boolean frameOriginal10Eaf00(long actualDeltaTicks,long actualNow141b2a0) {
        if(!initialized||destroyed)throw new IllegalStateException("Original9479 sequence is not live");
        int entity=node.originalEntity2C();
        int resolved=scene.originalD6A30(node.actor().sourceId());
        boolean authority=scene.original799720(resolved); //Always sampled before the start/view branches.
        activation.originalInitialAutoStart10EAF00();
        int flags=lifecycle.originalFlags382();
        if((flags&4)==0) {
            lifecycle.storeOriginalFlags382(flags|4);
            if((activation.source().definitionFlags3A8()&4)!=0&&scene.original7978a0(resolved)&&authority)
                scene.original7977c0(resolved);
        }
        var routes=routeOwner.originalRoutes();
        if(routes.originalCachedRevision2D0()!=-1)routes.clearExternalPublicationMask();
        int quality=scene.originalControllerViewQuality9(entity);
        int threshold=activation.source().viewThreshold3A9();
        if(activation.originalMode344()!=1&&threshold!=255&&quality<(byte)threshold) {
            lifecycle.storeOriginalFlags382(lifecycle.originalFlags382()&~0x10);
            scene.original642bc0(entity,activation.source().request3AA());
        }
        flags=lifecycle.originalFlags382();
        if((flags&0x400)!=0||(restart50!=null&&restart50.originalWeakLive()&&restart50.original233230())) {
            lifecycle.storeOriginalFlags382(lifecycle.originalFlags382()&~0x400);
            if(restart50!=null&&restart50.originalWeakLive())restart50.originalC3c1c0();
            activation.originalStop10EDDD0();activation.originalStart10ECC40(0.0f);
        }
        boolean advanced=false;
        flags=lifecycle.originalFlags382();
        if((flags&0x20)==0&&(flags&0x10)!=0) {
            long delta=deltaProvider2e8==null?actualDeltaTicks:deltaProvider2e8.applyAsLong(actualDeltaTicks);
            delta=activation.originalTime().original10E7FC0(delta,activation.originalElapsed90(),actualNow141b2a0,
                    scene.originalActorBitset32a3680(entity),owner.activeGroupCount(),owner.activeWorkCount(),false);
            activation.addOriginalElapsed90(delta);
            //All17 actual runtime98 and definition3AB counts arezero: no stale-reference or actorflag publication loop.
            advanced=owner.advanceOriginal10Ea430(delta);
            if(!advanced)owner.clearOriginalDisabledGroups();
        }
        if((lifecycle.originalFlags382()&0x20)!=0){lifecycle.original10ED1D0();return true;}
        return advanced;
    }
    void publicationOriginal10Ede70(int value340,int mask341) {
        activation.storeOriginalPublication340341(value340,mask341);works.publicationOriginalSlot58(value340,mask341);
    }
    void resourcesOriginal10Efa40() { routeOwner.originalRoutes().rebindSockets();works.rebuildOriginalSlot40(); }
    void visibilityOriginal10Ea9f0() { works.visibilityOriginalSlot48(!actors.actor644930(node.originalEntity2C())); }
    void destroyOriginal10Ec610() {
        if(destroyed)return;
        lifecycle.storeOriginalFlags382(lifecycle.originalFlags382()|0x80);
        routeOwner.storeOriginalB0(NativeSolarChildActors.Weak.invalid());
        works.destroyOriginalSlot28();lifecycle.original10EAB70();destroyed=true;
    }
    private NativeSolarChildActors.Weak weak(int entity) {
        if(entity==-1)return NativeSolarChildActors.Weak.invalid();
        return new NativeSolarChildActors.Weak(entity,actors.require(entity).allocation());
    }
}
