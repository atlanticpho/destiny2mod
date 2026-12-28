package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** Keeps every first-person gun batch inside the hand projection's lifetime. */
public final class GunHandRenderContext implements AutoCloseable {
    private static HandBuffers handBuffers;
    private static int depth;
    private static boolean detailReady=true;
    private final boolean previousDetail;
    private boolean closed;

    // A local hand request owns this allocation. Never start an animation or bind a
    // particular player here. The first draw consumes the same empty builders.
    static void prepare() {
        if(handBuffers==null)handBuffers=new HandBuffers();
    }

    public static void releaseWorld() {
        FixedMesh.releaseWorld();
        if(handBuffers!=null&&depth==0){
            handBuffers.release();
            handBuffers=null;
        }
        com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext.releasePrepared();
    }

    private GunHandRenderContext(boolean ready) {
        previousDetail=detailReady;detailReady=ready;
        prepare();
        depth++;
    }

    public static GunHandRenderContext begin() {
        return begin(true);
    }

    public static GunHandRenderContext begin(boolean detailReady){return new GunHandRenderContext(detailReady);}
    public static boolean detailReady(){return detailReady;}

    public static boolean active() { return depth > 0; }

    public static MultiBufferSource.BufferSource buffers() {
        return depth > 0 ? handBuffers : Minecraft.getInstance().renderBuffers().bufferSource();
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        try {
            // Flush even the delegates (hands, attachments, muzzle, text) before Iris
            // restores the world projection. Never flush Iris's WORLD buffers here.
            if (depth == 1) handBuffers.finish();
        } finally {
            depth--;
            detailReady=previousDetail;
        }
    }

    private static final class HandBuffers extends MultiBufferSource.BufferSource {
        private final ArrayDeque<ByteBufferBuilder> available = new ArrayDeque<>();

        private final ByteBufferBuilder base;
        private HandBuffers() { this(new ByteBufferBuilder(256)); }
        private HandBuffers(ByteBufferBuilder base) {
            super(base,new LinkedHashMap<>());
            this.base=base;
        }

        private void release(){
            for(var buffer:available)buffer.close();
            for(var buffer:fixedBuffers.values())buffer.close();
            base.close();
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            // Model traversal retains the cube consumer while visiting mesh/glow
            // parts. A single shared builder would close it on every type switch.
            if(!fixedBuffers.containsKey(type))
                fixedBuffers.put(type,available.isEmpty()?new ByteBufferBuilder(type.bufferSize()):available.removeFirst());
            return super.getBuffer(type);
        }

        private void finish() {
            endBatch();
            // Reuse memory by peak simultaneous types, not by every animation
            // texture ever seen (including old RenderTypes after resource reload).
            available.addAll(fixedBuffers.values());
            fixedBuffers.clear();
        }
    }
}
