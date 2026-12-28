package com.atlanticpho.destiny2mod.client.render;

import java.util.Arrays;

/**
 * Source type24 query lifecycle:20F1B0,1ED650,1FEA80,1FD690 and18EFF60.
 * Unregistered. The renderer supplies actual GPU receipts and source draw calls.
 */
final class NativeSolarOcclusionQueries {
    static final int RINGS = 2;
    static final int QUERIES_PER_RING = 256;
    static final int EFFECTS = 1024;
    private static final int PENDING = 1, VALID = 2, ZERO = 4;

    record Receipt(boolean ready, int unsignedSamples) {}

    interface Backend {
        default boolean reserve(int ring, int index) { return true; }
        default void release(int ring, int index) {}
        /** Original18D3F70: query the retained GPU object without waiting for completion. */
        Receipt poll(int ring, int queryIndex);
        /** Original18D51D0/18D5240 surround the complete48-index query draw. */
        void begin(int ring, int queryIndex);
        void end(int ring, int queryIndex);
        /** Original18D51B0/18D5220 surround each normal flare draw. */
        void beginPredicate(int ring, int queryIndex);
        void endPredicate();
    }

    /** Only needed by original non-owned records with flag8 clear. */
    interface SharedRandom {
        int advanceOriginalLcg();
    }

    private static final class Record {
        int samples, flags, idleAge, pendingAge;
        void reset() { samples = flags = idleAge = pendingAge = 0; }
    }

    private static final class Ring {
        final Record[] records = new Record[QUERIES_PER_RING];
        final java.util.BitSet allocated = new java.util.BitSet(QUERIES_PER_RING);
        final java.util.BitSet mapped = new java.util.BitSet(EFFECTS);
        final boolean[] requested = new boolean[QUERIES_PER_RING];
        final int[] nextFree = new int[QUERIES_PER_RING];
        final int[] effectToQuery = new int[EFFECTS];
        final int[] expectedSamples = new int[EFFECTS];
        int freeHead;

        Ring() {
            // B9ADF0 constructs0->1->...->255->FFFF;294000 releases to the head.
            for (int i = 0; i < QUERIES_PER_RING; i++) {
                records[i] = new Record();
                nextFree[i] = i + 1;
            }
            nextFree[QUERIES_PER_RING - 1] = -1;
            Arrays.fill(effectToQuery, -1); //20F29E fills exactly1000 bytes withFF.
        }

        int allocate() {
            int index = freeHead;
            if (index < 0) return -1;
            freeHead = nextFree[index];
            allocated.set(index);
            records[index].reset(); //1FD77F clears the actual8-byte record.
            return index;
        }

        void release(int index) {
            allocated.clear(index);
            nextFree[index] = freeHead;
            freeHead = index;
            //294000 does not erase the8-byte payload or requested bit.
        }
    }

    private final Ring[] rings = {new Ring(), new Ring()};
    private final Backend backend;
    private final boolean useGpuPredicate;
    private int currentRing; //03A89FFC is in the original PE zero-fill region.

    NativeSolarOcclusionQueries(Backend backend, SharedRandom sharedRandom) {
        this(backend, sharedRandom, true);
    }

    NativeSolarOcclusionQueries(Backend backend, SharedRandom sharedRandom, boolean useGpuPredicate) {
        if (backend == null || sharedRandom == null)
            throw new IllegalArgumentException("Actual GPU and shared RNG bridges required");
        this.backend = backend;
        this.useGpuPredicate = useGpuPredicate;
    }

    /** B1F8A0 writes max(1,min(2,498FB0())). This is the actual scene4A248 producer. */
    static int sceneRingCount(int originalDeviceCount) {
        return Math.max(1, Math.min(2, originalDeviceCount));
    }

    /** MC ownership boundary: never let a newly allocated flare inherit a
     * retired grenade's pending query or expected sample count. */
    void retireMcEffect(int effect) {
        if(effect<0||effect>=EFFECTS)throw new IllegalArgumentException("Invalid MC flare index");
        for(int ringIndex=0;ringIndex<rings.length;ringIndex++) {
            Ring ring=rings[ringIndex];
            int query=ring.effectToQuery[effect];
            if(query>=0) { release(ringIndex, query);ring.requested[query]=false; }
            ring.mapped.clear(effect);ring.effectToQuery[effect]=-1;ring.expectedSamples[effect]=0;
        }
    }

    /**
     * Called once at source1FEA80, before visible effects update visibility/request.
     * Original source pool iteration is ascending; idle cleanup is effect-index order.
     * viewport dimensions here come from7D1B80(2), not the flare's projection viewport.
     */
    void beginFrame(int sourceSceneRingCount, int sourceQueryWidth, int sourceQueryHeight) {
        if (sourceSceneRingCount < 1 || sourceSceneRingCount > RINGS
                || (sourceQueryWidth & ~0xffff) != 0 || (sourceQueryHeight & ~0xffff) != 0)
            throw new IllegalArgumentException("Initialized source scene/query viewport required");
        currentRing = (currentRing + 1) % sourceSceneRingCount;
        Ring ring = rings[currentRing];
        Arrays.fill(ring.requested, false); //1ED66F..677 clears all256 request bits.
        for(int i=ring.allocated.nextSetBit(0);i>=0;i=ring.allocated.nextSetBit(i+1)){
            Record record = ring.records[i];
            if (record.idleAge < 255) record.idleAge++;
            boolean pending = (record.flags & PENDING) != 0;
            boolean timedOut = false;
            if (pending) {
                if (record.pendingAge < 255) record.pendingAge++;
                timedOut = record.pendingAge > 3;
            }
            if (pending) {
                Receipt receipt = backend.poll(currentRing, i);
                if (receipt == null) throw new IllegalStateException("Missing actual GPU query receipt");
                if (receipt.ready()) {
                    record.samples = receipt.unsignedSamples();
                    record.flags = (record.flags | VALID) & ~PENDING;
                    record.flags = record.samples == 0 ? record.flags | ZERO : record.flags & ~ZERO;
                    continue;
                }
            }
            if (timedOut) record.flags &= ~PENDING;
        }
        for(int effect=ring.mapped.nextSetBit(0);effect>=0;effect=ring.mapped.nextSetBit(effect+1)){
            int index = ring.effectToQuery[effect];
            if (index >= 0 && ring.records[index].idleAge > 4) {
                release(currentRing, index);
                ring.mapped.clear(effect);ring.effectToQuery[effect] = -1;
                //The original expected-sample array is retained on this path.
            }
        }
    }

    /** Call before request():1FF8C0 reads the previous expected value for this ring. */
    NativeSolarWork39Visibility.QueryReceipt visibilityReceipt(int sourceEffectIndex) {
        requireEffect(sourceEffectIndex);
        Ring ring = rings[currentRing];
        int index = ring.effectToQuery[sourceEffectIndex];
        boolean ready = index >= 0 && (ring.records[index].flags & VALID) != 0;
        return new NativeSolarWork39Visibility.QueryReceipt(ready,
                ready ? ring.records[index].samples : 0, ring.expectedSamples[sourceEffectIndex]);
    }

    /**
     * Original1FD690: allocation failure/pending/cooldown does not skip expected-area writes.
     * Every visit resets idle age; only a newly admitted request resets pending age.
     */
    void request(int sourceEffectIndex, int originalUnsignedExpectedSamples) {
        requireEffect(sourceEffectIndex);
        Ring ring = rings[currentRing];
        int index = ring.effectToQuery[sourceEffectIndex];
        if (index < 0) {
            index = ring.allocate();
            if (index >= 0 && !backend.reserve(currentRing, index)) {
                ring.release(index);
                index = -1;
            }
            ring.effectToQuery[sourceEffectIndex] = index;
            if(index>=0)ring.mapped.set(sourceEffectIndex);
        }
        if (index >= 0) {
            Record record = ring.records[index];
            record.idleAge = 0;
            if ((record.flags & PENDING) == 0) {
                record.flags |= PENDING;
                record.pendingAge = 0;
                ring.requested[index] = true;
            }
        }
        ring.expectedSamples[sourceEffectIndex] = originalUnsignedExpectedSamples;
    }

    /** Actual querypass after source material/scope admission. No substitute geometry. */
    void drawQuery(int sourceEffectIndex, Runnable original48IndexDraw) {
        requireEffect(sourceEffectIndex);
        if (original48IndexDraw == null) throw new IllegalArgumentException("Original query draw required");
        Ring ring = rings[currentRing];
        int index = ring.effectToQuery[sourceEffectIndex];
        if (index < 0 || !ring.requested[index]) return;
        backend.begin(currentRing, index);
        try { original48IndexDraw.run(); }
        finally { backend.end(currentRing, index); }
        //Original18EFF60 leaves requested set; it is cleared by the next1ED650.
    }

    /** Original18EFBA0 binds the retained predicate even when no new query was requested. */
    void drawFlare(int sourceEffectIndex, Runnable originalElementDraw) {
        requireEffect(sourceEffectIndex);
        if (originalElementDraw == null) throw new IllegalArgumentException("Original element draw required");
        int index = rings[currentRing].effectToQuery[sourceEffectIndex];
        if (index < 0) { originalElementDraw.run(); return; }
        if (!useGpuPredicate) {
            var record = rings[currentRing].records[index];
            // Draw from the last completed visibility result while a new
            // result is pending. This keeps the query pass asynchronous.
            if ((record.flags & VALID) == 0 || record.samples != 0) originalElementDraw.run();
            return;
        }
        backend.beginPredicate(currentRing, index);
        try { originalElementDraw.run(); }
        finally { backend.endPredicate(); }
    }

    /**1F09E0 releases mappings in ascending effect order, then clears maps and their occupancy bits. */
    void releaseOriginal1F09e0() {
        for(int ringIndex=0;ringIndex<rings.length;ringIndex++) {
            Ring ring=rings[ringIndex];
            for(int effect=ring.mapped.nextSetBit(0);effect>=0;effect=ring.mapped.nextSetBit(effect+1)){
                int query=ring.effectToQuery[effect];
                if(query!=-1)release(ringIndex, query);
            }
            ring.mapped.clear();Arrays.fill(ring.effectToQuery,-1);
            //The source leaves expectedSamples and query payload bytes intact on this path.
        }
    }

    private void release(int ring, int index) {
        backend.release(ring, index);
        rings[ring].release(index);
    }

    private static void requireEffect(int index) {
        if (index < 0 || index >= EFFECTS) throw new IllegalArgumentException("Original effect-pool index required");
    }
}
