package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/**1EE400/1F08D0 original owned lens-flare records; shared by lifecycle and frame collector. */
final class NativeSolarType24Pool implements NativeSolarRenderResources.SourceType {
    record Record(NativeSolarWork39Lifecycle.RenderRequest source,
                  NativeSolarWork39Frame.Sequence actualSequence) {
        Record {
            Objects.requireNonNull(source);Objects.requireNonNull(actualSequence);
            if(source.previousResource()!=-1||source.flags()!=0||source.sourceResource()!=NativeSolarWork39.RESOURCE)
                throw new IllegalArgumentException("Only the restored owned type24 source branch is admitted");
        }
    }
    private final NativeSolarIndexPool<Record> records;
    private final NativeSolarWork39Frame frame=new NativeSolarWork39Frame();
    private final int poolNameHash90;
    private final NativeSolarOcclusionQueries queries;
    private final NativeSolarOcclusionGl queryDevice;

    NativeSolarType24Pool(NativeSolarIndexPool.Initialization actualPoolRegistration,int actualPoolNameHash90,
                         NativeSolarOcclusionQueries actualQueries,
                         NativeSolarOcclusionGl actualQueryDevice) {
        //1F0930 loads capacity from2979A80; the source initial value is512 and may be configured.
        if(actualPoolRegistration.threeBitGeneration()||actualPoolRegistration.generationMask()!=-1
                ||actualPoolRegistration.capacity()>NativeSolarOcclusionQueries.EFFECTS)
            throw new IllegalArgumentException("Original type24 C0000040 pool registration required");
        records=new NativeSolarIndexPool<>(actualPoolRegistration);
        poolNameHash90=actualPoolNameHash90;
        queries=Objects.requireNonNull(actualQueries);queryDevice=Objects.requireNonNull(actualQueryDevice);
    }
    /**507E0 slot08=1F0050, not1F0BC0:2992E0 releases and reseeds all pool slots. */
    @Override public void rebuildOriginal08(int actualSeed27Ad1b8) {
        records.rebuildOriginal293B50(actualSeed27Ad1b8,poolNameHash90);
    }
    @Override public void stopOriginal10() { releaseAllOriginal1F0bc0(); }
    /**1F09E0: retire the query rings and allocation. The generation owns the shared mesh. */
    @Override public void disposeOriginal18() {
        queries.releaseOriginal1F09e0();queryDevice.close();records.resetOriginalB9Adf0();
    }
    record Creation(NativeSolarWork39Lifecycle.RenderRequest request,NativeSolarWork39Frame.Sequence sequence) {}
    @Override public boolean createOriginal78(NativeSolarRenderResources.Record generic,Object payload) {
        if(!(payload instanceof Creation creation))throw new IllegalArgumentException("Original type24 request required");
        return createOriginal1Ee400(generic,creation.request(),creation.sequence());
    }
    @Override public void destroyOriginal80(int handle) { destroyOriginal1F08d0(handle); }
    /** Source type24 registry+88 is7D070, a true no-op. */
    @Override public void releaseOriginal88(int handle) {}
    boolean createOriginal1Ee400(NativeSolarRenderResources.Record actualGeneric,
                                NativeSolarWork39Lifecycle.RenderRequest request,
                                NativeSolarWork39Frame.Sequence sequence) {
        int handle=records.allocateOriginal13F52d0(id->new Record(request,sequence));
        if(handle==-1) { actualGeneric.typeHandle=-1;return false; }
        actualGeneric.flags38&=~1;actualGeneric.counts6[0]=0;
        actualGeneric.flags38&=~8;actualGeneric.counts6[3]=0;
        actualGeneric.flags38|=0x800;actualGeneric.counts6[11]=1;
        actualGeneric.typeHandle=handle;return true;
    }
    /** Called by the actual immediate or deferred renderer destruction stage, never at a guessed boundary. */
    void destroyOriginal1F08d0(NativeSolarRenderResources.Record actualGeneric) {
        destroyOriginal1F08d0(actualGeneric.typeHandle);actualGeneric.typeHandle=-1;
    }
    void destroyOriginal1F08d0(int originalType24Handle) {
        if(originalType24Handle!=-1)records.releaseOriginal294000(originalType24Handle); //2993E0's first branch.
    }
    /**1F0BC0 is slot10;299350 clears only the pool50 flag after releasing ascending records. */
    void releaseAllOriginal1F0bc0() {
        for(int handle:records.originalHandlesAscending())records.releaseOriginal294000(handle);
    }
    void beginOriginalFrame1F0920() { frame.beginOriginalFrame1F0920(); }
    NativeSolarWork39Render.Collected sampleOriginal1Ef710(int originalType24Handle,boolean actualFrameAllocationSucceeded) {
        var record=records.require(originalType24Handle);
        var sampled=frame.sampleOriginal1F0080(originalType24Handle,record.source(),record.actualSequence(),actualFrameAllocationSucceeded);
        return sampled==null?null:new NativeSolarWork39Render.Collected(records.originalIndexE792e0(originalType24Handle),sampled);
    }
    List<Integer> originalHandlesAscending() { return records.originalHandlesAscending(); }
    Record require(int handle) { return records.require(handle); }
}
