package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorScope;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Unregistered whole-skill actor/graph bridge. MC entity identity and frame
 * samples are real inputs; source allocations, source clocks, child poses and
 * coordinate conversion are supplied by their actual owners. No render event,
 * server service or partial effect registers this class.
 */
final class NativeSolarMcActorGraphBridge {
    record SourcePort(int componentResource, int runtimeOffset, int definitionOffset,
                      int accessorResource, int selector, int key) {}
    record Sample(NativeSolarNamedGraph.Vec4 value, boolean keepPolling) {
        Sample { Objects.requireNonNull(value); }
    }
    @FunctionalInterface interface Getter { Sample readOriginal(); }

    /** Actual source-space pose of this allocation, including virtual children. */
    record Pose(Vec3 position, Vec3 velocityPerSecond, Vec3 forward, Vec3 up) {
        Pose {
            Objects.requireNonNull(position); Objects.requireNonNull(velocityPerSecond);
            Objects.requireNonNull(forward); Objects.requireNonNull(up);
        }
    }
    interface Space {
        Vec3 positionFromMc(Vec3 actualMcPosition);
        Vec3 vectorFromMc(Vec3 actualMcVector);
        Vec3 directionFromMc(Vec3 actualMcDirection);
        Vec3 positionToMc(Vec3 actualSourcePosition);
        Vec3 vectorToMc(Vec3 actualSourceVector);
    }
    @FunctionalInterface interface PoseOwner {
        Pose actualSourcePose(Entity actualCarrier, float partialTick, Space sourceSpace);
    }
    interface Publication {
        /** Original E0C20 graph job admission, including its already-queued gate. */
        void graphBecameDirty(NativeSolarNamedGraph graph);
        /** E2F50/E2370 forwarding at this exact source stage and current link state. */
        void afterOriginalPropertySample(NativeSolarNamedGraph graph, int channelIndex);
    }
    interface ActorInputs {
        /** Actual source actor flag644930; do not derive it from unrelated MC visibility. */
        boolean actor644930();
        /** Actual source actor2C; this is distinct from the MC carrier entity ID. */
        int originalActorId2C();
        /** Actual977A lookup; a miss is its proven zero-tag branch, not an invented graph value. */
        TagBuffers originalTags977A(int actualSourceActorId);
        /** Original16CB190/343/3A8 termination is owned by the actual whole-skill actor. */
        void rootCompleted();
    }
    /** Original0940F0 ORs these three14-word buffers only after a successful977A lookup. */
    record TagBuffers(boolean present, int[] component30, int[] component68, int[] definition68) {
        TagBuffers {
            if (present) {
                if (component30 == null || component68 == null || definition68 == null
                        || component30.length != 14 || component68.length != 14 || definition68.length != 14)
                    throw new IllegalArgumentException("Actual source977A buffers must each contain14 words");
                component30 = component30.clone(); component68 = component68.clone();
                definition68 = definition68.clone();
            } else if (component30 != null || component68 != null || definition68 != null) {
                throw new IllegalArgumentException("A source977A miss cannot also carry tag buffers");
            }
        }
        @Override public int[] component30() { return component30 == null ? null : component30.clone(); }
        @Override public int[] component68() { return component68 == null ? null : component68.clone(); }
        @Override public int[] definition68() { return definition68 == null ? null : definition68.clone(); }
    }
    record Frame(long sourceActorAllocation, long mcGameTick, float partialTick,
                 long sourceFrameTicks, long sourceDeltaTicks,
                 Vec3 actualMcCarrierPosition, Vec3 actualMcCarrierVelocityPerTick,
                 Vec3 actualMcCameraPosition, Quaternionf actualMcCameraRotation,
                 Pose sourceActorPose, Vec3 sourceCameraPosition,
                 boolean actualCarrierAlive) {}
    private record Property(SourcePort source, int channelIndex, Getter getter) {}

    private final Entity carrier;
    private final NativeSolarNamedGraph graph;
    private final NativeSolarActorScope scope;
    private final Space space;
    private final PoseOwner poseOwner;
    private final Publication publication;
    private final List<Property> properties = new ArrayList<>();
    private boolean retired;

    NativeSolarMcActorGraphBridge(Entity actualCarrier, NativeSolarNamedGraph actualGraph,
                                 NativeSolarActorScope actualScope, Space actualSourceSpace,
                                 PoseOwner actualPoseOwner, Publication actualPublication) {
        carrier = Objects.requireNonNull(actualCarrier);
        graph = Objects.requireNonNull(actualGraph);
        scope = Objects.requireNonNull(actualScope);
        space = Objects.requireNonNull(actualSourceSpace);
        poseOwner = Objects.requireNonNull(actualPoseOwner);
        publication = Objects.requireNonNull(actualPublication);
        if (scope.actorAllocation() != graph.owner().actorAllocationIdentity()) {
            throw new IllegalArgumentException("Graph and scope belong to different source allocations");
        }
    }

    NativeSolarNamedGraph graph() { return graph; }
    boolean hasOriginalProperty(int index) {
        for(var row:properties)if(row.channelIndex()==index)return true;
        return false;
    }

    /**
     * The original owner pose may use its MC carrier directly. Child allocations
     * instead supply their own converted motion/attachment pose; this factory
     * never makes every child share the player's position.
     */
    static PoseOwner actualMcEntityPose() {
        return (entity, partial, sourceSpace) -> new Pose(
                sourceSpace.positionFromMc(entity.getPosition(partial)),
                sourceSpace.vectorFromMc(entity.getDeltaMovement().scale(20.0)),
                sourceSpace.directionFromMc(entity.getViewVector(partial)),
                sourceSpace.directionFromMc(new Vec3(0.0, 1.0, 0.0)));
    }

    /** The frame clock is the whole-skill owner's actual clock, not a new local timer. */
    Frame captureOriginalFrame(float partialTick, Camera actualCamera,
                               long actualSourceFrameTicks, long actualSourceDeltaTicks) {
        if (retired) throw new IllegalStateException("Original actor allocation is retired");
        Objects.requireNonNull(actualCamera);
        if (!Float.isFinite(partialTick)) throw new IllegalArgumentException("Nonfinite MC partial tick");
        Vec3 camera = actualCamera.getPosition();
        return new Frame(graph.owner().actorAllocationIdentity(), carrier.level().getGameTime(), partialTick,
                actualSourceFrameTicks, actualSourceDeltaTicks, carrier.getPosition(partialTick),
                carrier.getDeltaMovement(), camera, new Quaternionf(actualCamera.rotation()),
                Objects.requireNonNull(poseOwner.actualSourcePose(carrier, partialTick, space)),
                Objects.requireNonNull(space.positionFromMc(camera)),
                carrier.isAlive() && !carrier.isRemoved());
    }

    /** Descriptor32/51 use this frame's real converted camera and the actual emitter bounds. */
    NativeSolarSourceInputs.Distance writeOriginalFrameDistance(byte[] originalProgram,
            float[][] actualDescriptorBanks, Frame actualFrame, NativeSolarSourceInputs.Bounds actualBounds,
            float actualSourceViewDistanceScale, int originalEffectFlags,
            NativeSolarSourceInputs.OriginalLength originalLength) {
        if (retired) throw new IllegalStateException("Original actor allocation is retired");
        Objects.requireNonNull(actualFrame);
        if (actualFrame.sourceActorAllocation() != graph.owner().actorAllocationIdentity())
            throw new IllegalArgumentException("Original frame belongs to another actor allocation");
        Vec3 camera = actualFrame.sourceCameraPosition();
        var view = new NativeSolarSourceInputs.View((float) camera.x, (float) camera.y,
                (float) camera.z, actualSourceViewDistanceScale);
        var distance = NativeSolarSourceInputs.distance(originalProgram, actualBounds, view,
                originalEffectFlags, originalLength);
        NativeSolarSourceInputs.writeDistance(originalProgram, actualDescriptorBanks, distance);
        return distance;
    }

    /** Register only the port proven by the actual wrapper/weak-runtime binding. */
    void bindOriginalProperty(SourcePort actualPort, int actualGraphChannel, Getter actualGetter) {
        if (retired) throw new IllegalStateException("Original actor allocation is retired");
        Objects.requireNonNull(actualPort); Objects.requireNonNull(actualGetter);
        boolean declared = graph.source().externalAliases().stream().anyMatch(alias ->
                alias.key() == actualPort.key() && alias.channelIndex() == actualGraphChannel);
        if (!declared) throw new IllegalArgumentException("Port is not an owned external graph alias");
        if (properties.stream().anyMatch(row -> row.channelIndex() == actualGraphChannel)) {
            throw new IllegalArgumentException("Original graph property already has a provider");
        }
        properties.add(new Property(actualPort, actualGraphChannel, actualGetter));
    }

    /** E04B0 matches both original runtime and definition identity before E0C20. */
    boolean activateOriginalPort(SourcePort actualPort, boolean enabled) {
        for (Property row : properties) {
            if (!row.source().equals(actualPort)) continue;
            graph.activateOriginalBoundProperty(row.channelIndex(), enabled);
            if (enabled) publication.graphBecameDirty(graph);
            return true;
        }
        return false;
    }

    /** E2F50 reads the getter even when its return flag is false; no value is invented. */
    boolean sampleOriginalPropertyStage(int originalChannelIndex) {
        for (Property row : properties) {
            if (row.channelIndex() != originalChannelIndex) continue;
            Sample sample = Objects.requireNonNull(row.getter().readOriginal());
            graph.storeOriginalStageResult(originalChannelIndex, sample.value(), sample.keepPolling());
            publication.afterOriginalPropertySample(graph, originalChannelIndex);
            return sample.keepPolling();
        }
        throw new IllegalArgumentException("Missing actual provider for the original property stage");
    }

    /** 816E selector0/16473E0, retaining the actual Work2 reference count. */
    static Getter originalWork2Getter(NativeSolarWork2.Channel actualChannel) {
        Objects.requireNonNull(actualChannel);
        return () -> new Sample(raw(actualChannel.value), actualChannel.activeReferences > 0);
    }

    /** 2EA3 selector10/B80960, including its independent activeB1 result. */
    static Getter originalRemainingLifeGetter(NativeSolarAd9eScreen.Lifetime actualLifetime) {
        Objects.requireNonNull(actualLifetime);
        return () -> {
            NativeSolarAd9eScreen.Getter value = actualLifetime.remaining();
            return new Sample(raw(value.value()), value.active());
        };
    }

    /** The three actual91D1 ports, including the interface's+10 offset within its source row. */
    NativeSolarWork2.Inputs bindOriginalWork2(int sourceSequence, int sourceWorkIndex,
                                            NativeSolarWork2.Channel actualChannel,
                                            JsonObject originalAst,
                                            NativeSolarSequenceGraphBindings.Bound actualSequenceInputs) {
        final int targetIndex;
        final int graphChannel;
        final SourcePort port;
        final boolean readsRemainingLife;
        if (sourceSequence == 0x80C357D6 && sourceWorkIndex == 21) {
            requireGraph(0x80C357D9);
            targetIndex = 0; graphChannel = 1; readsRemainingLife = false;
            port = new SourcePort(sourceSequence, 11040, 45008, 0x80C3A7E8, 0, 0xEE8493A1);
        } else if (sourceSequence == 0x80C357D6 && sourceWorkIndex == 35) {
            requireGraph(0x80C357D9);
            targetIndex = 1; graphChannel = 2; readsRemainingLife = true;
            port = new SourcePort(sourceSequence, 11104, 45064, 0x80C3A7E8, 0, 0xFD7DE602);
        } else if (sourceSequence == 0x80C3115E && sourceWorkIndex == 4) {
            requireGraph(0x80C31161);
            targetIndex = 0; graphChannel = 3; readsRemainingLife = false;
            port = new SourcePort(sourceSequence, 6736, 40240, 0x80C3A7E8, 0, 0xA8A38D1E);
        } else {
            throw new IllegalArgumentException("Unknown owned91D1 source declaration");
        }
        JsonObject ast = originalAst;
        requireSequence(sourceSequence, actualSequenceInputs);
        bindOriginalProperty(port, graphChannel, originalWork2Getter(actualChannel));
        return new NativeSolarWork2.Inputs() {
            private void requireTarget(int index) {
                if (index != targetIndex) throw new IllegalArgumentException("Original91D1 target changed");
            }
            @Override public void activateOriginalSourceChannel(int index, boolean enabled) {
                requireTarget(index);
                if (!activateOriginalPort(port, enabled))
                    throw new IllegalStateException("Original91D1 publication port is missing");
            }
            @Override public NativeSolarWork2.Channel originalOwnerChannel(int index) {
                requireTarget(index);
                return actualChannel;
            }
            @Override public float[] evaluateOriginal9205(float[] progressInput0) {
                Map<String, float[]> values = new HashMap<>();
                values.put("original_progress_input0", progressInput0);
                if (readsRemainingLife) {
                    // source input1 is sequence bound row2, not graph row2.
                    values.put("414428AF", actualSequenceInputs.readOriginalFloat4(2));
                }
                return NativeSolarObjectExpressions.evaluate(ast, values);
            }
        };
    }

    /** Actual AD9E wrapper binding@2200 ->3576D self_destruction interface@3120. */
    void bindOriginalAd9eRemainingLife(NativeSolarAd9eScreen.Lifetime actualLifetime) {
        requireGraph(0x80C357D9);
        bindOriginalProperty(new SourcePort(0x80C3576D, 592, 3120, 0x80C3A792, 10, 0x414428AF),
                6, originalRemainingLifeGetter(actualLifetime));
    }

    /** Delayed source reads for every owned group; the52 ports retain bound-index identity. */
    NativeSolarSequenceOwner.Inputs bindOriginalSequenceInputs(int originalSequence,
            NativeSolarSequenceGraphBindings.Bound actualBoundInputs, ActorInputs actualActor) {
        requireSequence(originalSequence, actualBoundInputs);
        Objects.requireNonNull(actualActor);
        List<NativeSolarSequenceGroupSources.Row> rows = NativeSolarSequenceGroupSources.source(originalSequence);
        return new NativeSolarSequenceOwner.Inputs() {
            private boolean predicate(int group, NativeSolarSourceGroup.Predicate source) {
                if (source.kind() == 3)
                    return originalEntityTagPredicate(source, rows.get(group).originalMask(source.sourceOffset()), actualActor);
                return actualBoundInputs.passes(source.boundIndex(), source.range());
            }
            @Override public boolean startPredicatePasses(int group, NativeSolarSourceGroup.Predicate source) {
                return predicate(group, source);
            }
            @Override public boolean finishPredicatePasses(int group, NativeSolarSourceGroup.Predicate source) {
                return predicate(group, source);
            }
            @Override public boolean channelInRange(int group, NativeSolarSourceGroup.Range sourceRange) {
                return actualBoundInputs.passes(rows.get(group).channelBoundIndex(), sourceRange);
            }
            @Override public boolean actor644930() { return actualActor.actor644930(); }
            @Override public void rootCompleted() { actualActor.rootCompleted(); }
        };
    }

    private void requireSequence(int originalSequence, NativeSolarSequenceGraphBindings.Bound inputs) {
        Objects.requireNonNull(inputs);
        if (inputs.originalSequence() != originalSequence
                || inputs.originalAllocation() != graph.owner().actorAllocationIdentity())
            throw new IllegalArgumentException("Original sequence inputs belong to another actor allocation");
    }

    /**0941E0 ->0940F0 ->093D20 mode0, including exact actor-1 and lookup-miss branches. */
    private static boolean originalEntityTagPredicate(NativeSolarSourceGroup.Predicate predicate,
            NativeSolarSequenceGroupSources.Mask mask, ActorInputs inputs) {
        int actor = inputs.originalActorId2C();
        if (actor == -1) return false;
        int mode = predicate.mode();
        if (mode == 255) return true;
        if (mode != 0) throw new IllegalArgumentException("Unclosed original entity tag predicate mode");
        TagBuffers buffers = Objects.requireNonNull(inputs.originalTags977A(actor));
        ByteBuffer raw = mask.words();
        if (raw.get(112) == 0 && !anyTagIntersection(raw, 0, buffers)) return false;
        return raw.get(113) != 0 || !anyTagIntersection(raw, 56, buffers);
    }

    private static boolean anyTagIntersection(ByteBuffer mask, int offset, TagBuffers tags) {
        if (!tags.present) return false;
        for (int i = 0; i < 14; i++)
            if ((mask.getInt(offset + i * 4) & (tags.component30[i] | tags.component68[i] | tags.definition68[i])) != 0)
                return true;
        return false;
    }

    private void requireGraph(int originalTag) {
        if (graph.source().resourceTag() != originalTag)
            throw new IllegalArgumentException("Original property belongs to another graph source");
    }

    /** Explicit actor destruction only; ordinary action recovery retains released children. */
    void retireOriginalActor() {
        if (retired) return;
        retired = true;
        scope.retireOriginalActorScope();
        properties.clear();
    }

    private static NativeSolarNamedGraph.Vec4 raw(float[] value) {
        if (value.length != 4) throw new IllegalArgumentException("Original float4 required");
        return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),
                Float.floatToRawIntBits(value[1]), Float.floatToRawIntBits(value[2]),
                Float.floatToRawIntBits(value[3]));
    }
}
