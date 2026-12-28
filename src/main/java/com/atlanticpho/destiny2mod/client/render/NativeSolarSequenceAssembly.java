package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/** One allocation's actual source sequences, clocks, graph inputs and callbacks. Unregistered. */
final class NativeSolarSequenceAssembly {
    record Creation(int originalGlobal340,int wrapperDefinition92,int creationFlags6c,boolean original79bd20,
                    NativeSolarSequenceActivation.CreationOverrides optionalOverrides) {}
    interface Scene {
        NativeSolarSequenceLifecycle.Scene originalLifecycleScene(NativeSolarChildActors.Node node,int sequence);
        Supplier<List<NativeSolarSequenceLifecycle.Listener>> originalCompletionListeners(NativeSolarChildActors.Node node,int sequence);
        NativeSolarSequenceExecution.Scene originalExecutionScene(NativeSolarChildActors.Node node,int sequence,
                                                                  NativeSolarActorScene.Sequence routes);
        /**Actual source creation context fields; no inferred MC defaults or bootstrap global values. */
        Creation originalCreation9479(NativeSolarChildActors.Node node,int sequence);
        /**Services use the same actors/routes; suppliers resolve after construction, never at bind time. */
        NativeSolarTypedWorkFactory.Services originalWorkServices(NativeSolarChildActors.Node node,int sequence,
                NativeSolarActorScene.Sequence routes,Supplier<NativeSolarSequenceActivation> activation,
                Supplier<NativeSolarTypedWorkFactory> factory,NativeSolarDynamicParticles dynamicParticles);
        NativeSolarTypedWorkFactory.AdditionalKinds originalParticleFactory(NativeSolarChildActors.Node node,int sequence,
                NativeSolarActorScene.Sequence routes,Supplier<NativeSolarSequenceActivation> activation,
                NativeSolarDynamicParticles dynamicParticles);
    }
    private static final class Holder<T> implements Supplier<T> {
        private T value;
        @Override public T get() { return Objects.requireNonNull(value,"Original sequence construction has not published this instance"); }
        void publish(T actual) {
            if(value!=null)throw new IllegalStateException("Original sequence instance was already published");
            value=Objects.requireNonNull(actual);
        }
    }
    static boolean isSequence(NativeSolarChildActorSources.Component component) {
        return component.definitionSchema()==0x80808179;
    }
    private final NativeSolarChildActors.Node node;
    private final List<NativeSolarSequenceExecution> ordered;
    private final Map<Integer,NativeSolarSequenceExecution> sequences=new LinkedHashMap<>();

    NativeSolarSequenceAssembly(NativeSolarChildActors.Node actualNode,NativeSolarActorScene actualScene,
            NativeSolarWorkClock.SharedRandom actualSharedRandom,NativeSolarFloatMath actualMath,
            NativeSolarOriginalMath actualOriginalMath,NativeSolarSequenceOwner.Settings actualSettings,
            NativeSolarWork29Queues actualQueues,NativeSolarSequenceLifecycle.PersistentOwnerPool actualPersistentPool,
            Scene actualBackends) {
        node=Objects.requireNonNull(actualNode);Objects.requireNonNull(actualScene);Objects.requireNonNull(actualBackends);
        Objects.requireNonNull(actualSharedRandom);Objects.requireNonNull(actualMath);Objects.requireNonNull(actualOriginalMath);
        Objects.requireNonNull(actualSettings);Objects.requireNonNull(actualQueues);Objects.requireNonNull(actualPersistentPool);
        for(var component:node.sourceComponents()) {
            if(!isSequence(component))continue;
            int sequence=component.tag();
            var lifecycle=node.graphOwner().bindOriginalSequenceLifecycle(sequence,
                    Objects.requireNonNull(actualBackends.originalLifecycleScene(node,sequence)),actualPersistentPool,
                    Objects.requireNonNull(actualBackends.originalCompletionListeners(node,sequence)));
            //The BIN B0 template is invalid.10EE680 publishes entity2C, then actual941870 results later.
            var routes=actualScene.assembleOriginalRoutes(node,sequence,NativeSolarChildActors.Weak.invalid());
            var dynamic=new NativeSolarDynamicParticles(NativeSolarDynamicParticleSources.require(sequence));
            Holder<NativeSolarSequenceActivation> activationHolder=new Holder<>();
            Holder<NativeSolarTypedWorkFactory> factoryHolder=new Holder<>();
            var services=Objects.requireNonNull(actualBackends.originalWorkServices(node,sequence,routes,
                    activationHolder,factoryHolder,dynamic));
            var factory=new NativeSolarTypedWorkFactory(sequence,node.graphOwner(),actualSharedRandom,actualMath,
                    actualOriginalMath,actualQueues,services,actualBackends.originalParticleFactory(node,sequence,
                    routes,activationHolder,dynamic));
            factoryHolder.publish(factory);
            var owner=NativeSolarSequenceFactory.createOriginalTemplate(sequence,node.graphOwner(),factory,
                    actualSharedRandom,actualSettings);
            node.bindOriginalSequence(sequence,owner);node.bindOriginalWorkFactory(sequence,factory);
            var executionScene=Objects.requireNonNull(actualBackends.originalExecutionScene(node,sequence,routes));
            var activation=new NativeSolarSequenceActivation(NativeSolarSequenceActivationSources.source(sequence),
                    node.graphOwner(),actualScene.actors(),owner,routes.originalRoutes(),actualMath,executionScene);
            activationHolder.publish(activation);
            var creation=Objects.requireNonNull(actualBackends.originalCreation9479(node,sequence));
            activation.prepareOriginal10E8470(creation.originalGlobal340(),creation.wrapperDefinition92(),
                    creation.creationFlags6c(),creation.original79bd20(),creation.optionalOverrides());
            var execution=new NativeSolarSequenceExecution(node,routes,actualScene.actors(),owner,factory,activation,
                    actualSharedRandom,dynamic,executionScene);
            if(sequences.putIfAbsent(sequence,execution)!=null)
                throw new IllegalArgumentException("Original wrapper contains a duplicate sequence component");
        }
        ordered=List.copyOf(sequences.values());
    }
    NativeSolarChildActors.Node originalNode() { return node; }
    List<NativeSolarSequenceExecution> originalSequences() { return ordered; }
    NativeSolarSequenceExecution require(int sequence) {
        return Objects.requireNonNull(sequences.get(sequence),"Sequence is not owned by this allocation");
    }
    /**Generic postload dispatch, at its real nested6D92 method0 invocation, before any Work can spawn. */
    void initializeOriginal6D92(int sequence,NativeSolarDynamicParticles.OriginalTags actualRootTags) {
        require(sequence).dynamicParticles().initializeOriginal18F69F0(actualRootTags);
    }
    /**Actual nested6E14 method2 publishes its95B2 graph binding and four original local references. */
    void initializeOriginal6E14(int sequence,NativeSolarObjectChannels.Buffer actualBuffer) {
        require(sequence).routes().bindOriginalObjectChannels1A0(actualBuffer);
    }
    /**Generic9479 method1 dispatch, in the caller's actual component order. */
    void initializeOriginal9479(int sequence) { require(sequence).initializeOriginal10Ee680(); }
    /**Actual component job dispatch, rather than a second scheduler for every possible sequence. */
    boolean frameOriginal9479(int sequence,long sourceDeltaTicks,long sourceNow) {
        return require(sequence).frameOriginal10Eaf00(sourceDeltaTicks,sourceNow);
    }
    void destroyOriginal9479(int sequence) { require(sequence).destroyOriginal10Ec610(); }
}
