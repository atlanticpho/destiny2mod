package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorScope;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedInputSources;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;

/** Actual actor graph stagesE03C0/E2A60/E1740/E2370. Unregistered whole-skill owner. */
final class NativeSolarGraphOwner {
    record EntityGraph(int originalEntity2C, NativeSolarNamedGraph graph) {}
    @FunctionalInterface interface Completion {
        /** Actual16CB190 observers and343/3A8 policy; an empty callback is not a valid binding. */
        void originalRootCompleted(NativeSolarActorState.Actor actor, int sequence);
    }
    private static final float EPSILON = Float.intBitsToFloat(0x38D1B717);
    private final NativeSolarActorState.Registry actors;
    private final NativeSolarActorState.Actor actor;
    private final NativeSolarNamedGraph graph;
    private final NativeSolarActorScope scope;
    private final NativeSolarMcActorGraphBridge bridge;
    private final NativeSolarGraphProperties properties;
    private final Map<Integer, NativeParameterInterpolation.Spec> interpolators;
    private final Map<Integer, NativeSolarSequenceLifecycle> sequenceLifecycles = new HashMap<>();
    private boolean activeCE = true;
    private boolean initialized;
    private boolean retired;
    private Supplier<List<EntityGraph>> actualEntityQuery;

    static NativeSolarGraphOwner create(NativeSolarActorState.Registry actualActors,
            NativeSolarActorState.Actor actualActor, Entity actualCarrier,
            NativeSolarMcActorGraphBridge.Space actualSpace,
            NativeSolarMcActorGraphBridge.PoseOwner actualSourcePose,
            NativeSolarNamedGraph.CreationContext actualCreation) {
        return new NativeSolarGraphOwner(actualActors, actualActor, actualCarrier,
                actualSpace, actualSourcePose, actualCreation);
    }

    private NativeSolarGraphOwner(NativeSolarActorState.Registry actualActors,
            NativeSolarActorState.Actor actualActor, Entity actualCarrier,
            NativeSolarMcActorGraphBridge.Space actualSpace,
            NativeSolarMcActorGraphBridge.PoseOwner actualSourcePose,
            NativeSolarNamedGraph.CreationContext actualCreation) {
        actors = Objects.requireNonNull(actualActors);
        actor = Objects.requireNonNull(actualActor);
        if (actors.require(actor.sourceId()) != actor)
            throw new IllegalArgumentException("Actor is not published in this whole-skill registry");
        int tag = NativeSolarNamedInputSources.graphForOriginalWrapper(actor.wrapperTag());
        graph = NativeSolarNamedInputSources.createAtOriginalE2680(actor.allocation(), tag, actualCreation);
        scope = new NativeSolarActorScope(graph, List.of(graph));
        graph.attachOriginalActivation(() -> activeCE = true);
        bridge = new NativeSolarMcActorGraphBridge(actualCarrier, graph, scope, actualSpace,
                actualSourcePose, new NativeSolarMcActorGraphBridge.Publication() {
                    @Override public void graphBecameDirty(NativeSolarNamedGraph actual) {
                        if (actual != graph) throw new IllegalArgumentException("Foreign original graph job");
                        activeCE = true;
                    }
                    @Override public void afterOriginalPropertySample(NativeSolarNamedGraph actual, int index) {
                        if (actual != graph) throw new IllegalArgumentException("Foreign original graph forwarding");
                        graph.forwardOriginalChannel(index);
                    }
                });
        interpolators=NativeSolarChildActorSources.source(actor.wrapperTag()).interpolators();
        properties = new NativeSolarGraphProperties(this);
    }

    NativeSolarNamedGraph graph() { return graph; }
    NativeSolarActorScope scope() { return scope; }
    NativeSolarMcActorGraphBridge bridge() { return bridge; }
    NativeSolarActorState.Actor actor() { return actor; }
    NativeSolarGraphProperties properties() { return properties; }
    NativeSolarSequenceLifecycle bindOriginalSequenceLifecycle(int sequence,
            NativeSolarSequenceLifecycle.Scene actualScene,
            NativeSolarSequenceLifecycle.PersistentOwnerPool actualPool,
            Supplier<List<NativeSolarSequenceLifecycle.Listener>> actualListeners) {
        if (NativeSolarChildActorSources.source(actor.wrapperTag()).component(sequence).definitionSchema() != 0x80808179)
            throw new IllegalArgumentException("Sequence lifecycle is not owned by this actual wrapper");
        NativeSolarSequenceLifecycle lifecycle = new NativeSolarSequenceLifecycle(
                NativeSolarSequenceLifecycleSources.source(sequence), actor, actualScene, actualPool, actualListeners);
        if (sequenceLifecycles.putIfAbsent(sequence, lifecycle) != null)
            throw new IllegalArgumentException("Original sequence lifecycle already exists");
        return lifecycle;
    }
    NativeSolarSequenceLifecycle originalSequenceLifecycle(int sequence) {
        return Objects.requireNonNull(sequenceLifecycles.get(sequence), "Actual sequence lifecycle is not assembled");
    }
    NativeSolarSequenceOwner.Inputs bindOriginalSequenceInputs(int sequence) {
        return bindOriginalSequenceInputs(sequence, originalSequenceLifecycle(sequence));
    }
    /** Actual DD0E0 result order, including related component owners; never inferred from tag equality. */
    void bindOriginalEntityGraphQuery(List<EntityGraph> actualQueryOrder) {
        List<EntityGraph> snapshot = List.copyOf(actualQueryOrder);
        bindOriginalEntityGraphQuery(() -> snapshot);
    }
    /** The actual DD0E0 provider is sampled again at later DAB10/retirement stages. */
    void bindOriginalEntityGraphQuery(Supplier<List<EntityGraph>> actualQuery) {
        if (initialized) throw new IllegalStateException("Original actor query was already consumed");
        if (actualEntityQuery != null) throw new IllegalStateException("Original actor query was already bound");
        actualEntityQuery = Objects.requireNonNull(actualQuery);
        scope.bindOriginalEntityGraphQuery(actor.originalEntity2C(), () -> actualEntityQuery.get().stream()
                .map(row -> new NativeSolarActorScope.EntityGraph(row.originalEntity2C(), row.graph())).toList());
    }

    /**E2A60, after actual owned getter/namespace/component initialization is complete. */
    void initializeOriginalActor() {
        if (initialized || retired) throw new IllegalStateException("Original graph initialization state changed");
        for (int index = 0; index < graph.source().propertyCount(); index++)
            if (!bridge.hasOriginalProperty(index))
                throw new IllegalStateException("Actual original graph getter is not assembled: " + index);
        if (graph.source().actorScalarChannel() != -1 || graph.source().timeChannel() != -1)
            throw new IllegalStateException("New original actor/time special channel requires source binding");
        int random = graph.source().actorRandomChannel();
        if (random != -1) {
            int state = actor.originalEntity2C() * 0x19660D + 0x3C6EF35F;
            float value = (float) (state >>> 16) * Float.intBitsToFloat(0x37800080);
            graph.storeOriginalStageResult(random,
                    NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(value)), false);
        }
        if (actualEntityQuery == null)
            throw new IllegalStateException("Actual DD0E0 graph query result is not assembled");
        for (EntityGraph provider : List.copyOf(actualEntityQuery.get()))
            graph.bindOriginalEntityOptionalRange(provider.graph(), actor.originalEntity2C(), provider.originalEntity2C());
        initialized = true;
        // E2A60 first runs these stages withdt0; this does not consume a simulation frame.
        propertyStage(); computedStage(0.0f);
    }

    /**E1740 keeps the component scheduled while either stage reports active work. */
    void updateOriginalFrame(float actualSourceTimeSeconds, float actualDeltaSeconds) {
        if (!initialized || retired) throw new IllegalStateException("Original graph is not live/assembled");
        if (!Float.isFinite(actualSourceTimeSeconds) || !Float.isFinite(actualDeltaSeconds)
                || actualDeltaSeconds < 0.0f) throw new IllegalArgumentException("Actual source frame time required");
        if (!activeCE) return;
        boolean properties = propertyStage();
        boolean computed = computedStage(actualDeltaSeconds);
        if (!(properties || computed)) activeCE = false;
    }

    NativeSolarSequenceOwner.Inputs bindOriginalSequenceInputs(int sequence, Completion actualCompletion) {
        Objects.requireNonNull(actualCompletion);
        var bound = NativeSolarSequenceGraphBindings.bind(actor.wrapperTag(), sequence,
                actor.allocation(), Map.of(graph.source().resourceTag(), graph));
        return bridge.bindOriginalSequenceInputs(sequence, bound, new NativeSolarMcActorGraphBridge.ActorInputs() {
            @Override public boolean actor644930() { return actors.actor644930(actor.originalEntity2C()); }
            @Override public int originalActorId2C() { return actor.originalEntity2C(); }
            @Override public NativeSolarMcActorGraphBridge.TagBuffers originalTags977A(int sourceActor) {
                var tags = actors.tags977A(sourceActor);
                return tags == null ? new NativeSolarMcActorGraphBridge.TagBuffers(false, null, null, null)
                        : new NativeSolarMcActorGraphBridge.TagBuffers(true,
                            tags.runtime30(), tags.runtime68(), tags.definition68());
            }
            @Override public void rootCompleted() { actualCompletion.originalRootCompleted(actor, sequence); }
        });
    }

    private boolean propertyStage() {
        boolean polling = false;
        DirtyIndices indices = new DirtyIndices(0, graph.source().propertyCount());
        for (int index; (index = indices.next()) != -1;)
            polling |= bridge.sampleOriginalPropertyStage(index);
        return polling;
    }

    private boolean computedStage(float delta) {
        boolean active = false;
        DirtyIndices indices = new DirtyIndices(graph.source().propertyCount(), graph.source().channels().size());
        for (int index; (index = indices.next()) != -1;) {
            var source = graph.source().channels().get(index);
            float[] previous = NativeSolarGraphExpressions.vector(graph.current(index));
            float[] target;
            boolean changed = false, self = false;
            if (source.publicationSlot() != -1) {
                target = previous;
                changed = graph.takePublicationSlot(source.publicationSlot());
            } else if (source.bytecode().length == 0) {
                target = previous; changed = true;
            } else {
                for (int input : source.inputIndices()) {
                    if (!graph.isOriginalDirty(input)) continue;
                    if (input == index) self = true; else changed = true;
                }
                target = NativeSolarGraphExpressions.evaluate(graph, source);
                boolean finite = true;
                for (float lane : target) finite &= Float.isFinite(lane);
                if (!finite) target = new float[4]; // E387E..E38D6 clears the whole invalid vector.
                if (self) for (int lane = 0; lane < 4; lane++) {
                    float difference = previous[lane] == target[lane] ? 0.0f : target[lane] - previous[lane];
                    if (!(NativeSolarGraphExpressions.max(0.0f - difference, difference) <= EPSILON)) changed = true;
                }
            }
            var interpolator = source.interpolator();
            float[] result;
            if (interpolator == null) {
                result = target;
                for (int lane = 0; lane < 4; lane++) result[lane] = NativeSolarGraphExpressions.min(
                        NativeSolarGraphExpressions.max(result[lane], -1.0e9f), 1.0e9f);
            } else {
                float[] velocity = interpolator.sourceStateIndex() == -1 ? new float[4]
                        : NativeSolarGraphExpressions.vector(graph.interpolationState(
                            interpolator.sourceStateIndex()));
                var next = NativeParameterInterpolation.step(interpolators.get(index), previous, target, delta, velocity);
                result = next.value(); changed |= next.active();
                if (interpolator.sourceStateIndex() != -1)
                    graph.storeInterpolationState(interpolator.sourceStateIndex(),
                            NativeSolarGraphExpressions.raw(next.velocity()));
            }
            graph.storeOriginalStageResult(index, NativeSolarGraphExpressions.raw(result), changed);
            graph.forwardOriginalChannel(index);
            active |= changed;
        }
        return active;
    }

    /** Original bit iterator caches each current word; later words are read when reached. */
    private final class DirtyIndices {
        private int cursor, cached;
        private final int end;
        DirtyIndices(int first, int last) {
            cursor = first; end = last;
            cached = graph.originalDirtyWord(first >>> 5) >>> (first & 31);
        }
        int next() {
            while (cursor < end) {
                if (cached == 0) {
                    cursor = (cursor + 31) & ~31;
                    if (cursor >= end) return -1;
                    cached = graph.originalDirtyWord(cursor >>> 5);
                    if (cached == 0) { cursor += 32; continue; }
                }
                if ((cached & 1) != 0) {
                    int result = cursor++; cached >>>= 1;
                    return result;
                }
                cursor++; cached >>>= 1;
            }
            return -1;
        }
    }

    static Map<Integer, NativeParameterInterpolation.Spec> interpolators(int wrapper) {
        var graph=NativeSolarNamedInputSources.source(NativeSolarNamedInputSources.graphForOriginalWrapper(wrapper));
        var specs=new HashMap<Integer,NativeParameterInterpolation.Spec>();
        for(var channel:graph.channels()){
            var definition=channel.interpolator();
            if(definition==null)continue;
            var raw=ByteBuffer.wrap(definition.originalDescriptor()).order(ByteOrder.LITTLE_ENDIAN);
            int mode=definition.mode();
            specs.put(channel.index(),new NativeParameterInterpolation.Spec(mode,mode!=2&&raw.get(24)!=0,
                    raw.getFloat(mode==2?24:28),mode==4?raw.getFloat(32):raw.getFloat(28)));
        }
        return Map.copyOf(specs);
    }

    void retireOriginalActor() {
        if (retired) return;
        retired = true; activeCE = false;
        bridge.retireOriginalActor();
    }
}
