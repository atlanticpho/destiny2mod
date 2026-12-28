package com.atlanticpho.destiny2mod.ability;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Unregistered source-only assembly of DAB10/E29F0/E3BD0 actor graph peers.
 * The caller supplies the actual D78D0 anchor and ordered DD0E0 results. This
 * class does not select an upstream actor, invent a namespace, or admit a skill.
 */
public final class NativeSolarActorScope {
    private static final int EMPTY = NativeSolarNamedGraph.EMPTY_NAMESPACE;

    public record Peer(int slot, long providerActorAllocation, int namespace) {}
    /** One actual DD0E0 result; component allocation and entity2C are distinct. */
    public record EntityGraph(int entity2C, NativeSolarNamedGraph graph) {}
    private record Backlink(NativeSolarActorScope importer, int slot) {}

    private static final class Slot {
        NativeSolarActorScope provider;
        int namespace = EMPTY;
    }

    private final NativeSolarNamedGraph anchor;
    private final List<NativeSolarNamedGraph> orderedGraphs;
    private Supplier<List<EntityGraph>> actualEntityGraphQuery;
    private int actualEntity2C = -1;
    private final Slot[] peers;
    private final List<Backlink> backlinks = new ArrayList<>();
    private int activeCount;
    private int highWaterCount;
    private boolean retired,retiring;

    /** No graph-query success or result ordering is inferred by the constructor. */
    public NativeSolarActorScope(NativeSolarNamedGraph actualD78D0Anchor,
                                 List<NativeSolarNamedGraph> actualDD0E0Order) {
        anchor = Objects.requireNonNull(actualD78D0Anchor);
        orderedGraphs = List.copyOf(actualDD0E0Order);
        for (NativeSolarNamedGraph graph : orderedGraphs) {
            if (graph.owner().actorAllocationIdentity() != actorAllocation()) {
                throw new IllegalArgumentException("Original graph query crossed actor allocations");
            }
        }
        peers = new Slot[anchor.source().peerCapacity()];
        for (int i = 0; i < peers.length; i++) peers[i] = new Slot();
    }

    public long actorAllocation() { return anchor.owner().actorAllocationIdentity(); }
    public int activePeerCount() { return activeCount; }
    public int peerHighWaterCount() { return highWaterCount; }

    /**
     * Install the actual entity query, sampled at each DAB10/unlink call. Related
     * component owners may have different allocations while referring to this
     * entity. The query order is retained and no absent result becomes self.
     */
    public void bindOriginalEntityGraphQuery(int entity2C, Supplier<List<EntityGraph>> query) {
        if (retired || retiring || actualEntityGraphQuery != null)
            throw new IllegalStateException("Original entity graph query was already bound/retired");
        actualEntity2C = entity2C;
        actualEntityGraphQuery = Objects.requireNonNull(query);
    }

    private List<NativeSolarNamedGraph> currentOriginalGraphs() {
        if (actualEntityGraphQuery == null) return orderedGraphs;
        List<NativeSolarNamedGraph> result = new ArrayList<>();
        for (EntityGraph row : List.copyOf(actualEntityGraphQuery.get())) {
            if (row.entity2C() != actualEntity2C || actualEntity2C == -1)
                throw new IllegalArgumentException("DD0E0 result belongs to another original entity");
            result.add(Objects.requireNonNull(row.graph()));
        }
        return List.copyOf(result);
    }

    public List<Peer> currentPeers() {
        List<Peer> result = new ArrayList<>();
        for (int i = 0; i < highWaterCount; i++) {
            Slot row = peers[i];
            if (row.provider != null) {
                result.add(new Peer(i, row.provider.actorAllocation(), row.namespace));
            }
        }
        return List.copyOf(result);
    }

    /**
     * DAB10(A, namespaceA, B, namespaceB): A imports B under namespaceB.
     * The reverse edge exists only when namespaceA is not the empty FNV basis.
     * A missing actual95CE query is represented by null and preserves state.
     */
    public static boolean admitOriginalLink(NativeSolarActorScope a, int namespaceA,
                                           NativeSolarActorScope b, int namespaceB) {
        if (a == null || b == null || a.retired || b.retired || a.retiring || b.retiring) return false;
        if (!a.canAdmit(namespaceB)) return false;
        boolean reverse = namespaceA != EMPTY;
        if (reverse && !b.canAdmit(namespaceA)) return false;
        if (reverse && a == b
                && (namespaceA == namespaceB || a.peers.length - a.activeCount < 2)) {
            return false;
        }

        List<NativeSolarNamedGraph> graphsA = a.currentOriginalGraphs();
        List<NativeSolarNamedGraph> graphsB = b.currentOriginalGraphs();
        var pending=new ArrayList<Runnable>();
        a.appendPeer(b, namespaceB);
        if (reverse) b.appendPeer(a, namespaceA);
        for (NativeSolarNamedGraph graphA : graphsA) {
            for (NativeSolarNamedGraph graphB : graphsB) {
                graphA.bindAdmittedOriginalNamespace(namespaceB, graphB,pending);
                if (reverse) graphB.bindAdmittedOriginalNamespace(namespaceA, graphA,pending);
            }
        }
        pending.forEach(Runnable::run);
        return true;
    }

    /** E29F0 deliberately examines even interior holes up to the high water mark. */
    private boolean canAdmit(int namespace) {
        if (activeCount >= peers.length) return false;
        for (int i = 0; i < highWaterCount; i++) {
            if (peers[i].namespace == namespace) return false;
        }
        return true;
    }

    private void appendPeer(NativeSolarActorScope provider, int namespace) {
        int slot = highWaterCount;
        if (activeCount < highWaterCount) {
            slot = 0;
            while (peers[slot].provider != null) slot++;
        } else {
            highWaterCount++;
        }
        Slot row = peers[slot];
        row.provider = provider;
        row.namespace = namespace;
        activeCount++;
        provider.backlinks.add(new Backlink(this, slot));
    }

    /**
     * Explicit original peer retirement only. Namespace and allocation both
     * match; another scope of the same actor keeps its import and lifetime.
     */
    public boolean unlinkOriginalPeer(int namespace, NativeSolarActorScope provider) {
        Objects.requireNonNull(provider);
        for (int i = 0; i < highWaterCount; i++) {
            Slot row = peers[i];
            if (row.provider == provider && row.namespace == namespace) {
                List<NativeSolarNamedGraph> importerGraphs = currentOriginalGraphs();
                List<NativeSolarNamedGraph> providerGraphs = provider.currentOriginalGraphs();
                var pending=new ArrayList<Runnable>();
                for (NativeSolarNamedGraph graph : importerGraphs) {
                    for (NativeSolarNamedGraph providerGraph : providerGraphs) {
                        graph.unlinkOriginal(providerGraph.owner(),namespace,pending);
                    }
                }
                removeOriginalPeerRecord(i);
                pending.forEach(Runnable::run);
                return true;
            }
        }
        return false;
    }

    /** E1980 resets namespace to811, retains interior holes, and trims trailing holes. */
    private void removeOriginalPeerRecord(int slot) {
        Slot row = peers[slot];
        NativeSolarActorScope provider = row.provider;
        provider.backlinks.removeIf(link -> link.importer() == this && link.slot() == slot);
        row.provider = null;
        row.namespace = EMPTY;
        activeCount--;
        if (slot + 1 == highWaterCount) {
            do { highWaterCount--; }
            while (highWaterCount > 0 && peers[highWaterCount - 1].provider == null);
        }
    }

    /** Called at actual actor/component destruction, never ordinary action recovery. */
    public void retireOriginalActorScope() {
        if (retired || retiring) return;
        retiring=true;
        try {
            // Resolve every participating supplier before changing any link. A
            // query failure leaves the same live scope available for retry.
            var peersToRemove = new java.util.LinkedHashSet<>(backlinks);
            for (int i=0;i<highWaterCount;i++) {
                if(peers[i].provider!=null)peersToRemove.add(new Backlink(this,i));
            }
            var graphs=new java.util.IdentityHashMap<NativeSolarActorScope,List<NativeSolarNamedGraph>>();
            for(var link:peersToRemove){
                var importer=link.importer();
                var provider=importer.peers[link.slot()].provider;
                graphs.computeIfAbsent(importer,NativeSolarActorScope::currentOriginalGraphs);
                graphs.computeIfAbsent(provider,NativeSolarActorScope::currentOriginalGraphs);
            }
            var pending=new ArrayList<Runnable>();
            for(var link:peersToRemove){
                var importer=link.importer();
                var row=importer.peers[link.slot()];
                for(var graph:graphs.get(importer))for(var provider:graphs.get(row.provider))
                    graph.unlinkOriginal(provider.owner(),row.namespace,pending);
                importer.removeOriginalPeerRecord(link.slot());
            }
            retired=true;
            pending.forEach(Runnable::run);
        } finally {
            retiring=false;
        }
    }
}
