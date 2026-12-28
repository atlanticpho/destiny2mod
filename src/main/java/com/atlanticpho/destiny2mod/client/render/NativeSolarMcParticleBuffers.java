package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.lwjgl.opengl.GL30;

/** Concrete MC particle storage for the original birth/update/prepare graph.
 * Native getter numbers only label shader dependencies. Storage allocation,
 * capacities and reuse are MC policy and cannot enable whole-skill admission.
 */
final class NativeSolarMcParticleBuffers implements AutoCloseable {
    record Storage(int handle,long bytes,NativeSolarOwnedMaterialBindings.SourceResourceView typedViews) {}
    private final NativeSolarMaterialGl device;
    private final Storage[] stream=new Storage[4],arena=new Storage[3];
    private Storage prepared;
    private final Storage originalNullSrv;
    private boolean collected;
    NativeSolarMcParticleBuffers(NativeSolarMaterialGl device,long particleStreamBytes,long cpuArenaBytes,long preparedBytes) {
        this.device=Objects.requireNonNull(device);
        for(int i=0;i<stream.length;i++)stream[i]=allocate(particleStreamBytes);
        for(int i=0;i<arena.length;i++)arena[i]=allocate(cpuArenaBytes);
        prepared=allocate(preparedBytes);
        //7714A0's original -1/null SRV branch has defined zero reads. This
        //view represents that API branch, never an absent owned source asset.
        originalNullSrv=allocate(16);device.uploadMcStorage(originalNullSrv.handle(),0,ByteBuffer.allocateDirect(16));
    }
    private Storage allocate(long bytes) {
        int handle=device.allocateMcStorage(bytes);
        //The actual CS writer stores one16-byte row per UAV index; prepare
        //and strip readers advance the same index by one row (byte offsets
        //are divided by16 by the scope binder). R32F instead advances4 bytes
        //and supplies default YZW=(0,0,1), corrupting positions/lifetimes.
        //Use the producer/reader address contract, not temporary vector size.
        var srv=device.createBufferSrv(handle,GL30.GL_RGBA32F,0,bytes,"float",new int[]{0,0,0,0});
        var views=new NativeSolarMaterialGl.BufferViews(srv,new NativeSolarMaterialGl.BufferView(handle,0,bytes));
        return new Storage(handle,bytes,new NativeSolarOwnedMaterialBindings.SourceResourceView("Buffer","float",views));
    }
    void ensureCapacity(long particleBytes,long cpuBytes,long preparedBytes) {
        if(collected)throw new IllegalStateException("Capacity changes precede frame bindings");
        for(int i=0;i<4;i++)stream[i]=grow(stream[i],particleBytes,i==0);
        for(int i=0;i<3;i++)arena[i]=grow(arena[i],cpuBytes,false);
        prepared=grow(prepared,preparedBytes,false);
    }
    private Storage grow(Storage current,long required,boolean previous) {
        if(required<=current.bytes())return current;
        long next=current.bytes();while(next<required)next=Math.multiplyExact(next,2);
        Storage result=allocate(next);if(previous)device.copyMcStorage(current.handle(),result.handle(),current.bytes());release(current);return result;
    }
    private void release(Storage storage) {
        var views=(NativeSolarMaterialGl.BufferViews)storage.typedViews().originalBacking();
        device.releaseMcStorage(storage.handle(),views.shaderView());
    }
    void uploadCpuArena(int index,ByteBuffer actualWrittenPrefix) {
        if(index<0||index>=3)throw new IllegalArgumentException("Actual CPU stream index required");
        device.uploadMcStorage(arena[index].handle(),0,actualWrittenPrefix);
    }
    /** A fresh MC frame keeps previous GPU state until all original update
     * phases finish. Birth and update outputs are distinct alias identities.
     */
    NativeSolarParticleGpuOrder.OriginalBuffers beginFrame(
            NativeSolarOwnedMaterialBindings.SourceResourceView actualOptionalOwner,Integer actualOptionalBaseScalar) {
        if(collected)throw new IllegalStateException("Previous MC particle frame was not finished");collected=true;
        return new NativeSolarParticleGpuOrder.OriginalBuffers(stream[0].typedViews(),stream[1].typedViews(),
            stream[2].typedViews(),stream[3].typedViews(),arena[0].typedViews(),arena[1].typedViews(),arena[2].typedViews(),
            actualOptionalOwner,actualOptionalBaseScalar);
    }
    private static final int[] UNBIND_IDS={0x392480,0x393050,0x3926A0,0x392C50};
    Map<Integer,NativeSolarMaterialGl.OriginalBufferLookup> originalUnbindViews() {
        Map<Integer,NativeSolarMaterialGl.OriginalBufferLookup> views=new LinkedHashMap<>();
        for(int i=0;i<4;i++)views.put(UNBIND_IDS[i],
            new NativeSolarMaterialGl.OriginalBufferLookup(false,new NativeSolarMaterialGl.StorageIdentity("buffer",stream[i].handle())));
        return Map.copyOf(views);
    }
    /** The first original queue/order has completed before the MC substep.
     * Copy the completed arena to the now-unused birth scratch with the same
     * base0/byte offsets; each mode1 update retains its exact target slice.
     * Source and destination are distinct real storage allocations. */
    void copyUpdatedToBirthScratch(int from,int end) {
        if(from<0||end<=from||end>stream[2].bytes())throw new IllegalArgumentException("Spark scratch extent");
        if(!collected)throw new IllegalStateException("MC substeps require a collected actual frame");
        device.unbindOriginalAllocation(new NativeSolarMaterialGl.StorageIdentity("buffer",stream[1].handle()));
        device.unbindOriginalAllocation(new NativeSolarMaterialGl.StorageIdentity("buffer",stream[2].handle()));
        device.copyMcStorage(stream[2].handle(),stream[1].handle(),from,end-from);
    }
    int previousParticleBuffer(){return stream[0].handle();}
    NativeSolarOwnedMaterialBindings.SourceResourceView updatedParticles(){return stream[2].typedViews();}
    NativeSolarOwnedMaterialBindings.SourceResourceView preparedOutput(){return prepared.typedViews();}
    NativeSolarOwnedMaterialBindings.SourceResourceView arena(int index){return arena[index].typedViews();}
    NativeSolarOwnedMaterialBindings.SourceResourceView originalNullSrv(){return originalNullSrv.typedViews();}
    NativeSolarOwnedMaterialBindings.SourceResourceView auxiliaryOutput(){return stream[3].typedViews();}
    int arenaBuffer(int index){return arena[index].handle();}
    int preparedVertexBuffer(){return prepared.handle();}
    long preparedCapacity(){return prepared.bytes();}
    /** MC ping-pong transports the original completed stream to the next frame. */
    void finishFrame() {
        if(!collected)throw new IllegalStateException("No collected MC particle frame");
        Storage previous=stream[0];stream[0]=stream[2];stream[2]=previous;collected=false;
    }
    @Override public void close(){for(Storage value:stream)release(value);for(Storage value:arena)release(value);release(prepared);release(originalNullSrv);collected=false;}
}
