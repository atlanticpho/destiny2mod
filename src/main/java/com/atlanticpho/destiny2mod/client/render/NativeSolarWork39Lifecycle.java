package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

/** Work39 clocks and render handles. Projection reads the live route from the frame. */
final class NativeSolarWork39Lifecycle extends NativeSolarSequenceOwner.Callbacks {
    record Definition(int sequence, int workIndex, int sourceOffset, int resource,
                      int route, float[] localOffset) {
        Definition { localOffset = vector(localOffset); }
        @Override public float[] localOffset() { return localOffset.clone(); }
    }
    // Resource-owned templates never contain a live owner, clock or GL handle.
    static final class Prepared {
        final Definition definition;
        final String tag;
        final int tagId;
        final float opacity;
        private final Initial initial;

        Prepared(int sequence,int index,int offset,String tag,int tagId,
                 byte[] workBytes,String runtime) {
            this(sequence,index,offset,tag,tagId,workBytes,runtime,1f);
        }
        Prepared(int sequence,int index,int offset,String tag,int tagId,
                 byte[] workBytes,String runtime,float opacity) {
            this.opacity=opacity;
            var work=ByteBuffer.wrap(workBytes).order(ByteOrder.LITTLE_ENDIAN);
            this.tag=tag;
            this.tagId=tagId;
            definition=new Definition(sequence,index,offset,work.getInt(0x24),
                    work.getInt(0x28),read(work,0x30));
            initial=new Initial(java.util.HexFormat.of().parseHex(runtime));
        }
    }

    private static final class Initial {
        final int render,visible;
        final float progress;

        Initial(byte[] runtime) {
            if(runtime.length!=96)throw new IllegalArgumentException("Original6A47 runtime required");
            var raw=ByteBuffer.wrap(runtime).order(ByteOrder.LITTLE_ENDIAN);
            render=raw.getInt(0x18);
            progress=raw.getFloat(0x50);
            visible=raw.get(0x58)&255;
        }
    }

    record RenderRequest(int previousResource, int componentOwner, int workIndex,
                         int route, float[] localOffset, int sourceResource, int flags) {
        RenderRequest { localOffset = vector(localOffset); }
        @Override public float[] localOffset() { return localOffset.clone(); }
    }
    interface Scene {
        /** Live1652E30 byte; the offline bootstrap's value is not an admission proof. */
        boolean originalUpdateMode1652E30();
        int originalComponentOwnerEda6f0();
        /** F6D340 with type24 and outer flags=-1. */
        int originalAllocateF6d340(RenderRequest request);
        void originalUpdateF6c290(int handle, RenderRequest request);
        /** F6C970 performs the original type24 destruction and handle invalidation. */
        void originalRenderReleaseF6c970(int handle);
    }

    private final Definition source;
    private final NativeSolarWorkClock.State clock;
    private final NativeSolarWork23.OwnerReferences references;
    private final Scene scene;
    private int render18, visible58;
    private float progress50;

    NativeSolarWork39Lifecycle(Definition source, byte[] originalRuntime,
            NativeSolarWorkClock.State actualClock, NativeSolarWork23.OwnerReferences actualReferences,
                          Scene actualScene) {
        this(source,new Initial(originalRuntime),actualClock,actualReferences,actualScene);
    }

    NativeSolarWork39Lifecycle(Prepared prepared, NativeSolarWorkClock.State clock,
                               NativeSolarWork23.OwnerReferences references, Scene scene) {
        this(prepared.definition,prepared.initial,clock,references,scene);
    }

    private NativeSolarWork39Lifecycle(Definition source, Initial initial,
            NativeSolarWorkClock.State actualClock, NativeSolarWork23.OwnerReferences actualReferences,
                                       Scene actualScene) {
        this.source = Objects.requireNonNull(source); clock = Objects.requireNonNull(actualClock);
        references = Objects.requireNonNull(actualReferences);
        scene = Objects.requireNonNull(actualScene);
        render18=initial.render;
        progress50=initial.progress;
        visible58=initial.visible;
    }

    @Override int slots(){return START|END|STOP|TICK|VISIBILITY;}
    NativeSolarSequenceOwner.Callbacks callbacks(){return this;}
    @Override void start08(int i,NativeSolarWorkClock.State s,float v){start();}
    @Override void end10(int i,NativeSolarWorkClock.State s){stop();}
    @Override void stop18(int i,NativeSolarWorkClock.State s){stop();}
    @Override void tick30(int i,NativeSolarWorkClock.State s,float v){tick();}
    @Override void visibility48(int i,NativeSolarWorkClock.State s,boolean v){visible58=NativeSolarWork39.visibilityByte(v?1:0);}

    /**18FA5A0 uses this same Work's remaining clock, including the -1 sentinel. */
    private void start() {
        if (source.resource() != -1) {
            progress50 = 0.0f;
            if(render18!=-1)return;
            if(scene.originalUpdateMode1652E30())return;
            try{ensureOriginal18Fa1d0(false);}
            catch(RuntimeException|Error failure){releaseOriginalF6c920();throw failure;}
        }
        if(render18!=-1)try{references.add(1);}catch(RuntimeException|Error failure){stop();throw failure;}
    }

    private void ensureOriginal18Fa1d0(boolean update) {
        var request = new RenderRequest(-1, scene.originalComponentOwnerEda6f0(), source.workIndex(),
                source.route(), source.localOffset, source.resource(), 0);
        if (!update) render18 = scene.originalAllocateF6d340(request);
        else scene.originalUpdateF6c290(render18, request);
    }
    private void tick() {
        if (source.resource() == -1) return;
        progress50 = clock.selectedDuration > 0.0f
                ? NativeSolarWork39.remainingRatio(clock.selectedDuration,
                    NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)) : 0.0f;
    }

    /** Release the sequence reference before retiring the render handle. */
    private void stop() {
        if (render18 != -1) {
            try{references.add(-1);}finally{releaseOriginalF6c920();}
        }
        progress50 = 0.0f;
    }

    private void releaseOriginalF6c920() {
        if (render18 == -1) return;
        int render=render18;
        render18=-1;
        scene.originalRenderReleaseF6c970(render);
    }

    /** Original registry slot40, invoked by the owner's actual rebuild stage. */
    void rebuildOriginal18Fa170() { if(render18!=-1&&scene.originalUpdateMode1652E30())ensureOriginal18Fa1d0(true); }
    /** Original slot28 shares18FA790. */
    void stopOriginalSlot28() { stop(); }
    float originalProgress50() { return progress50; }
    int originalVisibility58() { return visible58; }
    private static float[] vector(float[] v) {
        if (v.length != 4) throw new IllegalArgumentException("Original float4 required");
        return v.clone();
    }
    private static float[] read(ByteBuffer b, int at) {
        return new float[]{b.getFloat(at), b.getFloat(at + 4), b.getFloat(at + 8), b.getFloat(at + 12)};
    }
}
