package com.atlanticpho.destiny2mod.ability;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;

/**
 * Unregistered, actor-owned 245048 object-channel storage and input transport.
 * No scheduler, game event, renderer, or global singleton registers this class.
 * Source expressions and interpolators are retained for an explicit original
 * stage consumer; this class never replaces one with a constant or evaluates
 * it at a different point in the original Work/phase order.
 */
public final class NativeSolarNamedGraph {
    public static final int EMPTY_NAMESPACE = 0x811C9DC5;
    public static final int INVALID = -1;
    public static final int CREATION_CAPACITY = 32;

    /** A distinct actual actor allocation and its owned graph resource. */
    public record Owner(long actorAllocationIdentity, int graphResourceTag) {}

    /** Raw IEEE754 source bits; transport does not canonicalize NaNs or -0. */
    public record Vec4(int xBits, int yBits, int zBits, int wBits) {
        public static Vec4 broadcastBits(int bits) {
            return new Vec4(bits, bits, bits, bits);
        }

        public Vec4 plus(Vec4 other) {
            Objects.requireNonNull(other);
            return new Vec4(add(xBits, other.xBits), add(yBits, other.yBits),
                    add(zBits, other.zBits), add(wBits, other.wBits));
        }

        private static int add(int a, int b) {
            return Float.floatToRawIntBits(Float.intBitsToFloat(a) + Float.intBitsToFloat(b));
        }
    }

    /** Original 12-byte namespace/key/channel table row, including aliases. */
    public record Alias(int namespace, int key, int channelIndex) {}

    public record Interpolator(int schema, int mode, int sourceStateIndex,
                               Vec4 initial, Vec4 originalStateStorage, byte[] originalDescriptor) {
    }

    /** Generated definitions own their arrays. Consumers only read these values.
     * The 13 shipped graphs use at most two little-endian dependency words. */
    public record Channel(int index, int key, Vec4 initial, byte[] bytecode,
                          List<Vec4> constants, int[] inputIndices,
                          long dependencyMask, int publicationSlot,
                          int forwardingFirst, int forwardingLast, int forwardingAlias,
                          Interpolator interpolator) {
    }

    public record Source(int resourceTag, List<Channel> channels, List<Alias> exports,
                         List<Alias> imports, List<Alias> externalAliases,
                         int optionalImportFirst, int optionalImportLast, int peerCapacity,
                         int propertyCount, int timeChannel, int actorRandomChannel, int actorScalarChannel,
                         int interpolationSlots) {}

    /** Caller must implement the actual local parameter authority/dirty rules. */
    public interface LocalParameters {
        int findIndex(int key);
        Vec4 read(int index);
        boolean writeWithOriginalAuthority(int index, Vec4 value);
    }

    /** Called only at the original81B0/849C actor creation request. */
    @FunctionalInterface public interface CreationExpression {
        Vec4 sampleCurrentBoundGraph();
    }

    public record ExpressionRow(int key, CreationExpression expression) {
        public ExpressionRow { Objects.requireNonNull(expression); }
    }

    public record CreationRow(int key, Vec4 sampledValue) {
        public CreationRow { Objects.requireNonNull(sampledValue); }
    }

    /** Original95B99 append rows used by the owned actors. */
    public static final class CreationContext {
        private final ArrayList<CreationRow> rows = new ArrayList<>();

        /** DB8C0/10E7980 reject the entire batch when original capacity is exceeded. */
        public boolean appendAtCreationRequest(List<ExpressionRow> sourceRows) {
            Objects.requireNonNull(sourceRows);
            if (sourceRows.size() > CREATION_CAPACITY - rows.size()) return false;
            for (ExpressionRow row : sourceRows) {
                rows.add(new CreationRow(row.key(), row.expression().sampleCurrentBoundGraph()));
            }
            return true;
        }

        boolean appendChannels(NativeSolarNamedGraph graph,Channel[] channels){
            if(channels.length>CREATION_CAPACITY-rows.size())return false;
            for(Channel channel:channels)rows.add(new CreationRow(channel.key(),graph.current(channel.index())));
            return true;
        }
        public void copyOriginalFrom(CreationContext source) {
            if(source==this)return;
            rows.clear();
            rows.ensureCapacity(source.rows.size());
            for(int i=0;i<source.rows.size();i++)rows.add(source.rows.get(i));
        }
    }

    public record Modulation(int key, int baselineScalarBits, int eventScalarBits, int mode) {}
    public record Binding(NativeSolarNamedGraph provider, int providerChannelIndex,
                          int importedNamespace, int providerAliasIndex) {
        public Binding { Objects.requireNonNull(provider); }
    }
    private record Outgoing(NativeSolarNamedGraph importer, int importedIndex, int aliasIndex) {}

    private final Owner owner;
    private final Source source;
    private final Vec4[] values;
    private final Binding[] links;
    private final BitSet dirtyChannels = new BitSet();
    private final BitSet publicationSlots = new BitSet();
    private final Vec4[] interpolationStates;
    private final List<Outgoing> outgoing = new ArrayList<>();
    private Runnable originalActivation;

    public NativeSolarNamedGraph(Owner owner, Source source) {
        this.owner = Objects.requireNonNull(owner);
        this.source = Objects.requireNonNull(source);
        if (owner.graphResourceTag() != source.resourceTag()) {
            throw new IllegalArgumentException("Actor graph/source resource mismatch");
        }
        values = new Vec4[source.channels().size()];
        links = new Binding[values.length];
        interpolationStates = source.interpolationSlots() == 0 ? null : new Vec4[source.interpolationSlots()];
        for (Channel row : source.channels()) {
            values[row.index()] = row.initial();
            Interpolator interpolation = row.interpolator();
            if (interpolation != null && interpolation.sourceStateIndex() >= 0) {
                interpolationStates[interpolation.sourceStateIndex()] = interpolation.originalStateStorage();
            }
        }
    }

    public Owner owner() { return owner; }
    public Source source() { return source; }
    public Vec4 current(int index) { checkIndex(index, values.length); return values[index]; }
    public Binding binding(int index) { checkIndex(index, links.length); return links[index]; }
    public boolean isOriginalDirty(int index) { checkIndex(index, values.length); return dirtyChannels.get(index); }
    public int originalDirtyWord(int word) {
        int first=word*32,bits=0;
        for(int i=dirtyChannels.nextSetBit(first);i>=0&&i<first+32;i=dirtyChannels.nextSetBit(i+1))bits|=1<<(i-first);
        return bits;
    }
    public void attachOriginalActivation(Runnable actualOwnerActivation) {
        if (originalActivation != null) throw new IllegalStateException("Graph already has an original owner");
        originalActivation = Objects.requireNonNull(actualOwnerActivation);
    }
    /** E03C0 ->8A24B0 ORs the full channel range, beforeE2680 applies creation imports. */
    public void initializeOriginalE03C0() { dirtyChannels.set(0, values.length); }
    public boolean takePublicationSlot(int slot) {
        boolean changed = publicationSlots.get(slot);
        publicationSlots.clear(slot);
        return changed;
    }

    public Vec4 interpolationState(int slot) { return interpolationStates[slot]; }
    public void storeInterpolationState(int slot, Vec4 value) { interpolationStates[slot] = value; }

    /** E2650 reads the current graph array; this does not reevaluate on a query. */
    public Vec4 currentByKey(int key) {
        for (Channel row : source.channels()) if (row.key() == key) return current(row.index());
        throw new IllegalArgumentException("Key is not owned by this original graph");
    }

    /** E0710 thenE0C20: store raw value, publication slot and original dependency OR. */
    public void publishOriginal(int index, Vec4 value) {
        publishOriginal(index,value,null);
    }
    private void publishOriginal(int index, Vec4 value,List<Runnable> pending) {
        checkIndex(index, values.length);
        values[index] = Objects.requireNonNull(value);
        Channel row = source.channels().get(index);
        if (row.publicationSlot() >= 0) publicationSlots.set(row.publicationSlot());
        markOriginalDependencies(index,pending);
    }

    /** E04B0/E0C20 activate a matched property without overwriting its current value. */
    public void activateOriginalBoundProperty(int index, boolean enabled) {
        checkIndex(index, values.length);
        if (enabled) markOriginalDependencies(index,null);
        else dirtyChannels.clear(index);
    }

    private void markOriginalDependencies(int index,List<Runnable> pending) {
        if (!dirtyChannels.get(index)) {
            for (long bits = source.channels().get(index).dependencyMask(); bits != 0; bits &= bits - 1) {
                dirtyChannels.set(Long.numberOfTrailingZeros(bits));
            }
            if (originalActivation != null) {
                if(pending==null)originalActivation.run();
                else pending.add(originalActivation);
            }
        }
    }

    /** E2680: append rows only match original optional imports, in source order. */
    public void applyOriginalCreationContext(CreationContext context) {
        Objects.requireNonNull(context);
        for (CreationRow row : context.rows) {
            int index = optionalImportIndex(row.key());
            if (index != INVALID) publishOriginal(index, row.sampledValue());
        }
        // Inline overrides are a separate local-first branch, not append aliases.
    }

    /** A74B2C60E0: actual admitted event counts remain with the original caller. */
    public boolean applyOriginalModulation(Modulation row, LocalParameters local) {
        Objects.requireNonNull(row);
        Objects.requireNonNull(local);
        Vec4 event = Vec4.broadcastBits(row.eventScalarBits());
        int localIndex = local.findIndex(row.key());
        if (localIndex != INVALID) {
            Vec4 next = row.mode() == 0 ? event : local.read(localIndex).plus(event);
            return local.writeWithOriginalAuthority(localIndex, next);
        }
        int index = optionalImportIndex(row.key());
        if (index == INVALID) return false;
        publishOriginal(index, row.mode() == 0 ? event : current(index).plus(event));
        return true;
    }

    /** 2C6D70 uses row+4 baseline; it does not undo by subtracting an event. */
    public boolean resetOriginalModulation(Modulation row, LocalParameters local) {
        Objects.requireNonNull(row);
        Objects.requireNonNull(local);
        Vec4 baseline = Vec4.broadcastBits(row.baselineScalarBits());
        int localIndex = local.findIndex(row.key());
        if (localIndex != INVALID) return local.writeWithOriginalAuthority(localIndex, baseline);
        int index = optionalImportIndex(row.key());
        if (index == INVALID) return false;
        publishOriginal(index, baseline);
        return true;
    }

    /**
     * E2D30/E17A0/E08F0 after the actual peer/owner has already been admitted.
     * Caller retains E29F0 capacity/duplicate rules and original actor direction.
     * A namespace mismatch or absent export leaves the previous value intact.
     */
    public void bindAdmittedOriginalNamespace(int namespace, NativeSolarNamedGraph provider) {
        bindAdmittedOriginalNamespace(namespace,provider,null);
    }
    void bindAdmittedOriginalNamespace(int namespace, NativeSolarNamedGraph provider,List<Runnable> pending) {
        Objects.requireNonNull(provider);
        for (Alias imported : source.imports()) {
            if (imported.namespace() != namespace) continue;
            bindOriginalImport(imported, provider,pending);
        }
    }

    /** E3D80/E40C0 only consider the authored optional range on the same actor. */
    public void bindOriginalSameActorOptionalRange(NativeSolarNamedGraph provider) {
        Objects.requireNonNull(provider);
        if (provider == this || source.optionalImportFirst() == INVALID) return;
        if (provider.owner.actorAllocationIdentity() != owner.actorAllocationIdentity()) {
            throw new IllegalArgumentException("Original optional provider belongs to another actor");
        }
        for (int i = source.optionalImportFirst(); i <= source.optionalImportLast(); i++) {
            bindOriginalImport(source.imports().get(i), provider);
        }
    }

    /** E3D80/DD0E0 actual entity query may include independently allocated related component owners. */
    public void bindOriginalEntityOptionalRange(NativeSolarNamedGraph provider,
                                               int actualImporterEntity2C, int actualProviderEntity2C) {
        Objects.requireNonNull(provider);
        if (actualImporterEntity2C == INVALID || actualImporterEntity2C != actualProviderEntity2C)
            throw new IllegalArgumentException("Original graph query crossed entity2C identities");
        if (provider == this || source.optionalImportFirst() == INVALID) return;
        for (int i = source.optionalImportFirst(); i <= source.optionalImportLast(); i++)
            bindOriginalImport(source.imports().get(i), provider);
    }

    private void bindOriginalImport(Alias imported, NativeSolarNamedGraph provider) {
        bindOriginalImport(imported,provider,null);
    }
    private void bindOriginalImport(Alias imported, NativeSolarNamedGraph provider,List<Runnable> pending) {
        int importedIndex = imported.channelIndex();
        // E17A0@E18E3: an existing import is never replaced by a later provider.
        if (links[importedIndex] != null) return;
        int aliasIndex = provider.exportAliasIndex(imported.key());
        if (aliasIndex == INVALID) return;
        int providerIndex = provider.source.exports().get(aliasIndex).channelIndex();
        links[importedIndex] = new Binding(provider, providerIndex, imported.namespace(), aliasIndex);
        // E08F0 copies the old export head into this import, then publishes this as the new head.
        provider.outgoing.add(0, new Outgoing(this, importedIndex, aliasIndex));
        publishOriginal(importedIndex, provider.current(providerIndex),pending);
    }

    /** E2370's actual namespace chain. All13 owned graphs have no output property rows. */
    public void forwardOriginalChannel(int index) {
        checkIndex(index, values.length);
        int alias = source.channels().get(index).forwardingAlias();
        if (alias == INVALID || alias == 0xFFFF) return;
        // Publication only updates values and marks the owner active. Unlink runs separately.
        for (int i=0;i<outgoing.size();i++) {
            Outgoing link=outgoing.get(i);
            if (link.aliasIndex() == alias)
                link.importer().publishOriginal(link.importedIndex(), current(index));
        }
    }

    /** Explicit original propagation stage; never install a perpetual root alias. */
    public boolean refreshOriginalBoundValue(int index) {
        checkIndex(index, links.length);
        Binding link = links[index];
        if (link == null) return false;
        publishOriginal(index, link.provider().current(link.providerChannelIndex()));
        return true;
    }

    /** E1480 restores this graph's source template, only for the removed provider. */
    public void unlinkOriginalProvider(Owner removedProvider) {
        unlinkOriginal(removedProvider, null,null);
    }

    /** Removing one scope leaves other scopes/lifetimes of the same owner intact. */
    public void unlinkOriginalNamespace(int namespace, Owner removedProvider) {
        unlinkOriginal(removedProvider, namespace,null);
    }

    void unlinkOriginal(Owner removedProvider, Integer namespace,List<Runnable> pending) {
        Objects.requireNonNull(removedProvider);
        for (int index = 0; index < links.length; index++) {
            Binding link = links[index];
            if (link != null && link.provider().owner.equals(removedProvider)
                    && (namespace == null || link.importedNamespace() == namespace)) {
                var edges=link.provider().outgoing;
                for(int i=edges.size()-1;i>=0;i--){
                    var edge=edges.get(i);
                    if(edge.importer()==this && edge.importedIndex()==index)edges.remove(i);
                }
                links[index] = null;
                publishOriginal(index, source.channels().get(index).initial(),pending);
            }
        }
    }

    /** Original stage consumer stores its result and clears only its actual row bit. */
    public void storeOriginalStageResult(int index, Vec4 result, boolean originalStillPolling) {
        checkIndex(index, values.length);
        values[index] = Objects.requireNonNull(result);
        dirtyChannels.set(index, originalStillPolling);
    }

    private int optionalImportIndex(int key) {
        if (source.optionalImportFirst() == INVALID) return INVALID;
        for (int i = source.optionalImportFirst(); i <= source.optionalImportLast(); i++) {
            Alias row = source.imports().get(i);
            if (row.key() == key) return row.channelIndex();
        }
        return INVALID;
    }

    /** E17A0 has already selected the import namespace before local key lookup. */
    private int exportAliasIndex(int key) {
        for (int index = 0; index < source.exports().size(); index++)
            if (source.exports().get(index).key() == key) return index;
        return INVALID;
    }

    private static void checkIndex(int index, int size) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);
    }
}
