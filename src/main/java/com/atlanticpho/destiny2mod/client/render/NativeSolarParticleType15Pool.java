package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.Objects;

/** Original212890 type15 pool, shared by actual particle creation/prepare/raster. Unregistered. */
final class NativeSolarParticleType15Pool implements NativeSolarRenderResources.SourceType {
    record Creation(byte[] definition40,byte[] resolvedSourceHandle10,Object actualFrameContext390E70) {
        Creation {
            if(definition40.length!=40||resolvedSourceHandle10.length<20)
                throw new IllegalArgumentException("Original type15 definition and resolved handle10 body required");
            definition40=definition40.clone();resolvedSourceHandle10=resolvedSourceHandle10.clone();
            Objects.requireNonNull(actualFrameContext390E70); //390E70 is the address of the actual global frame collector.
        }
        @Override public byte[] definition40() { return definition40.clone(); }
        @Override public byte[] resolvedSourceHandle10() { return resolvedSourceHandle10.clone(); }
    }
    /** Only actually written fields are represented; allocation padding never becomes a provider. */
    record Record(int prepare0,int raster4,int source8,int sourceC,int sourceE,int source10,int source14,
                  int source16,int source17,int source18,int source19,int source1C,int source20,int pass24,
                  boolean source28,Object actualFrameContext30) {}
    interface SharedBuffers {
        /**393060 and3932B0 act on the actual shared particle GPU arenas. */
        void rebuildOriginal393060();
        void stopOriginal3932B0();
        void originalReset775A20(float[] immutableSourceTransform);
        void originalReset771470();
        /**2137C0 destroys effect state, GPU buffers, frame container, then this type's pool. */
        void disposeOriginal7760C0();
        void disposeOriginal3924B0();
        void disposeOriginalAf5Ff0();
    }
    private final NativeSolarIndexPool<Record> records;
    private final int originalNameHash90;
    private final SharedBuffers buffers;
    private boolean disposed;

    NativeSolarParticleType15Pool(NativeSolarIndexPool.Initialization actualRegistration,
                                 int actualPoolNameHash90,SharedBuffers actualSharedBuffers) {
        if(actualRegistration.threeBitGeneration())throw new IllegalArgumentException("Original type15 eight-bit generation pool required");
        records=new NativeSolarIndexPool<>(actualRegistration);originalNameHash90=actualPoolNameHash90;
        buffers=Objects.requireNonNull(actualSharedBuffers);
    }
    @Override public boolean createOriginal78(NativeSolarRenderResources.Record generic,Object payload) {
        if(disposed)throw new IllegalStateException("Original type15 pool is disposed");
        if(generic.typeIndex!=15) { generic.typeHandle=-1;return false; }
        if(!(payload instanceof Creation source))throw new IllegalArgumentException("Original type15 creation payload required");
        ByteBuffer d=ByteBuffer.wrap(source.definition40()).order(ByteOrder.LITTLE_ENDIAN);
        ByteBuffer external=ByteBuffer.wrap(source.resolvedSourceHandle10()).order(ByteOrder.LITTLE_ENDIAN);
        int pass=d.getInt(0x24);
        if(pass<0||pass>=generic.counts6.length)
            throw new IllegalArgumentException("New source renderer pass outside original generic counters");
        int handle=records.allocateOriginal13F52d0(id->new Record(d.getInt(0),d.getInt(4),d.getInt(8),
                Short.toUnsignedInt(d.getShort(0xC)),Short.toUnsignedInt(external.getShort(0x10)),d.getInt(0x14),
                Short.toUnsignedInt(external.getShort(0x12)),Byte.toUnsignedInt(d.get(0x18)),Byte.toUnsignedInt(d.get(0x19)),
                Byte.toUnsignedInt(d.get(0x1A)),Byte.toUnsignedInt(d.get(0x1B)),d.getInt(0x1C),d.getInt(0x20),pass,
                external.getInt(0xC)!=-1,source.actualFrameContext390E70()));
        generic.typeHandle=handle;if(handle==-1)return false;
        generic.flags38&=~1;generic.counts6[0]=0;generic.flags38&=~8;generic.counts6[3]=0;
        generic.flags38|=1<<pass;generic.counts6[pass]=1;return true;
    }
    @Override public void destroyOriginal80(int actualTypeHandle) {
        if(actualTypeHandle!=-1)records.releaseOriginal294000(actualTypeHandle); //213580->2993E0.
    }
    /**Registry50A50 slot88=7D070, a genuine source no-op. */
    @Override public void releaseOriginal88(int actualTypeHandle) {}
    @Override public void rebuildOriginal08(int actualSeed27Ad1b8) {
        if(disposed)throw new IllegalStateException("Original type15 pool is disposed");
        records.rebuildOriginal293B50(actualSeed27Ad1b8,originalNameHash90);buffers.rebuildOriginal393060();
    }
    @Override public void stopOriginal10() {
        for(int handle:records.originalHandlesAscending())records.releaseOriginal294000(handle);
        records.resetOriginalB9Adf0();buffers.stopOriginal3932B0();
        //213908..923 builds exactly this immutable source transform, before775A20.
        buffers.originalReset775A20(new float[]{0,0,0,1});buffers.originalReset771470();
    }
    @Override public void disposeOriginal18() {
        buffers.disposeOriginal7760C0();buffers.disposeOriginal3924B0();buffers.disposeOriginalAf5Ff0();
        records.resetOriginalB9Adf0();disposed=true;
    }
    Record require(int actualHandle) { return records.require(actualHandle); }
    List<Integer> originalHandlesAscending() { return records.originalHandlesAscending(); }
}
