package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

/**
 * Unregistered OpenGL binding for the original query/predicate pair.
 * Both D3D objects cover identical draws. One GL_SAMPLES_PASSED object supplies
 * its64-bit count and the equivalent GPU predicate(count!=0).
 * No object is constructed or method called before whole-skill admission.
 */
final class NativeSolarOcclusionGl implements NativeSolarOcclusionQueries.Backend, AutoCloseable {
    /** One world owns the names. Only physical query objects are shared.
     * Each async family keeps its original independent two-ring budget. */
    static final class Pool implements AutoCloseable {
        private static final int LIMIT = NativeSolarOcclusionQueries.RINGS * NativeSolarOcclusionQueries.QUERIES_PER_RING;
        final boolean predicate;
        private int[] available = new int[0];
        private int free, allocated;
        private boolean closed;

        Pool(boolean predicate) { this.predicate = predicate; }

        int acquire() {
            if (closed) throw new IllegalStateException("Retired query pool");
            if (free == 0) {
                if (!predicate && allocated == LIMIT) return 0;
                // Allocate in batches only for simultaneous reservations. Never
                // suppress a conditional draw because another cast uses the pool.
                int[] batch = new int[32];
                if (allocated + batch.length > available.length)
                    available = java.util.Arrays.copyOf(available, Math.max(available.length * 2, allocated + batch.length));
                GL15.glGenQueries(batch);
                System.arraycopy(batch, 0, available, 0, batch.length);
                allocated += batch.length;
                free = batch.length;
            }
            return available[--free];
        }
        void release(int id) { available[free++] = id; }
        @Override public void close() {
            if (closed) return;
            if (free != allocated) throw new IllegalStateException("Outstanding flare queries");
            if (free != 0) GL15.glDeleteQueries(java.util.Arrays.copyOf(available, free));
            closed = true;
        }
    }

    private final int[][] queryIds = new int[NativeSolarOcclusionQueries.RINGS]
            [NativeSolarOcclusionQueries.QUERIES_PER_RING];
    private final boolean[][] issued = new boolean[NativeSolarOcclusionQueries.RINGS]
            [NativeSolarOcclusionQueries.QUERIES_PER_RING];
    private int activeRing = -1, activeQuery = -1;
    private boolean predicateActive, closed;
    private final Pool pool;

    NativeSolarOcclusionGl(Pool pool) {
        RenderSystem.assertOnRenderThread();
        this.pool = java.util.Objects.requireNonNull(pool);
    }

    @Override public boolean reserve(int ring, int index) {
        int id = pool.acquire();
        queryIds[ring][index] = id;
        return id != 0;
    }

    @Override public void release(int ring, int index) {
        if (queryIds[ring][index] != 0) {
            pool.release(queryIds[ring][index]);
            queryIds[ring][index] = 0;
            issued[ring][index] = false;
        }
    }

    @Override
    public NativeSolarOcclusionQueries.Receipt poll(int ring, int index) {
        int query = query(ring, index);
        if (ring == activeRing && index == activeQuery)
            throw new IllegalStateException("Source poll cannot occur inside its query draw");
        if (!issued[ring][index] || GL15.glGetQueryObjecti(query, GL15.GL_QUERY_RESULT_AVAILABLE) == 0)
            return new NativeSolarOcclusionQueries.Receipt(false, 0);
        //GetData returns64 bits; source18D3FCA stores low32. The32-bit GL getter
        //would clamp large counts, which does not implement that source operation.
        long samples = GL33.glGetQueryObjectui64(query, GL15.GL_QUERY_RESULT);
        return new NativeSolarOcclusionQueries.Receipt(true, (int) samples);
    }

    @Override
    public void begin(int ring, int index) {
        int query = query(ring, index);
        if (activeQuery >= 0 || predicateActive)
            throw new IllegalStateException("Source query/predicate passes overlap");
        GL15.glBeginQuery(GL15.GL_SAMPLES_PASSED, query);
        activeRing = ring;
        activeQuery = index;
    }

    @Override
    public void end(int ring, int index) {
        query(ring, index);
        if (activeRing != ring || activeQuery != index)
            throw new IllegalStateException("Mismatched source query end");
        GL15.glEndQuery(GL15.GL_SAMPLES_PASSED);
        issued[ring][index] = true;
        activeRing = activeQuery = -1;
    }

    @Override
    public void beginPredicate(int ring, int index) {
        int query = query(ring, index);
        if (activeQuery >= 0 || predicateActive || !issued[ring][index])
            throw new IllegalStateException("Original predicate requires an issued, inactive query");
        //D3D SetPredication(predicate,FALSE) discards draws when predicate==FALSE.
        //QUERY_WAIT preserves that condition on the GPU; NO_WAIT could render a
        //known-occluded flare while the GPU result is still pending.
        GL30.glBeginConditionalRender(query, GL30.GL_QUERY_WAIT);
        predicateActive = true;
    }

    @Override
    public void endPredicate() {
        RenderSystem.assertOnRenderThread();
        if (closed || !predicateActive) throw new IllegalStateException("No active source predicate");
        GL30.glEndConditionalRender();
        predicateActive = false;
    }

    @Override
    public void close() {
        RenderSystem.assertOnRenderThread();
        if (closed) return;
        if (activeQuery >= 0 || predicateActive)
            throw new IllegalStateException("Finish source GPU passes before releasing queries");
        for (int ring = 0; ring < queryIds.length; ring++) {
            for (int index = 0; index < queryIds[ring].length; index++) {
                release(ring, index);
            }
        }
        closed = true;
    }

    private int query(int ring, int index) {
        RenderSystem.assertOnRenderThread();
        if (closed || ring < 0 || ring >= queryIds.length || index < 0 || index >= queryIds[ring].length)
            throw new IllegalStateException("Live original query-pool entry required");
        return queryIds[ring][index];
    }
}
