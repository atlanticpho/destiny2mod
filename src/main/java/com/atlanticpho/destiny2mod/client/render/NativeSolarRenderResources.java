package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;

/** Shared original F6D340/F6C290/F6C970 generic renderer pool for source types15 and24. */
final class NativeSolarRenderResources {
    static final class Record {
        final int typeIndex;
        int typeHandle=-1,flags38=9;
        final int[] counts6=new int[24];
        Record(int typeIndex) { this.typeIndex=typeIndex;counts6[0]=1;counts6[3]=1; }
    }
    interface SourceType {
        void rebuildOriginal08(int actualSeed27Ad1b8);
        void stopOriginal10();
        void disposeOriginal18();
        boolean createOriginal78(Record originalGeneric,Object originalCreationPayload);
        void destroyOriginal80(int originalTypeHandle);
        void releaseOriginal88(int originalTypeHandle);
    }
    record Retirement(int originalTypeHandle,int originalTypeIndex) {}
    private final NativeSolarIndexPool<Record> records;
    private final Map<Integer,SourceType> registry=new HashMap<>();
    private static final int RINGS=3,RETIREMENTS_PER_RING=1024;
    private final List<ArrayDeque<Retirement>> queued=List.of(new ArrayDeque<>(),new ArrayDeque<>(),new ArrayDeque<>());
    private final int[] state33874E0=new int[RINGS];
    private final int sourceRegistryCount,poolNameHash90;
    private int currentRing33874Dc; //Original PE.data zero-fill, beyond the section's raw bytes.
    private boolean enabled297269a,disposed;
    NativeSolarRenderResources(NativeSolarIndexPool.Initialization actualGenericRegistration,
                               int actualSourceRegistryCount,int actualPoolNameHash90,boolean actualEnabled297269a) {
        if(actualGenericRegistration.threeBitGeneration()||actualGenericRegistration.capacity()!=4096
                ||actualGenericRegistration.generationMask()!=-1||actualSourceRegistryCount<1||actualSourceRegistryCount>128)
            throw new IllegalArgumentException("Actual initialized generic pool and source job queue required");
        records=new NativeSolarIndexPool<>(actualGenericRegistration);
        sourceRegistryCount=actualSourceRegistryCount;poolNameHash90=actualPoolNameHash90;enabled297269a=actualEnabled297269a;
    }
    void registerOriginalType(int index,SourceType actualCallbacks) {
        if(index<0||index>=sourceRegistryCount||registry.putIfAbsent(index,Objects.requireNonNull(actualCallbacks))!=null)
            throw new IllegalArgumentException("Invalid or duplicate original renderer type");
    }
    int allocateOriginalF6d340(int index,Object actualPayload) {
        requireLive();
        SourceType type=registry.get(index);if(type==null)return -1;
        int handle=records.allocateOriginal13F52d0(id->new Record(index));
        if(handle==-1)return -1;
        if(type.createOriginal78(records.require(handle),actualPayload))return handle;
        records.releaseOriginal294000(handle);return -1;
    }
    void updateOriginalF6c290(int handle,int typeIndex,Object actualPayload) {
        requireLive();
        SourceType type=Objects.requireNonNull(registry.get(typeIndex),"Original type is not registered");
        var replacement=new Record(typeIndex);records.restoreOriginal293A10(handle,replacement);
        type.createOriginal78(replacement,actualPayload); //The source ignores its boolean on this path.
    }
    /**340DD80==1 selects immediate type destruction;141B5D0 is the actual queue admission. */
    boolean releaseOriginalF6c970(int handle,int actualMode340Dd80,boolean actualJobGate141B5d0) {
        requireLive();
        if(handle==-1)return false;
        Record record=records.require(handle);SourceType type=registry.get(record.typeIndex);
        if(type!=null)type.releaseOriginal88(record.typeHandle);
        if(actualMode340Dd80==1) {
            if(type==null)return true; //Original invalid-registry branch retains the generic allocation.
            type.destroyOriginal80(record.typeHandle);
        } else if(actualJobGate141B5d0&&record.typeHandle!=-1&&queued.get(currentRing33874Dc).size()<RETIREMENTS_PER_RING) {
            queued.get(currentRing33874Dc).addLast(new Retirement(record.typeHandle,record.typeIndex));
            state33874E0[currentRing33874Dc]=2;
        }
        records.releaseOriginal294000(handle);return true;
    }
    /**F6C490 flushes a different ring and reverses its SList, giving FIFO submission order. */
    void consumeOriginalF6c490() {
        requireLive();if(!enabled297269a)return;
        int ring=(currentRing33874Dc+2)%RINGS;
        //InterlockedFlushSList takes a snapshot; callbacks cannot join the detached batch.
        var detached=new ArrayDeque<>(queued.get(ring));queued.get(ring).clear();
        while(!detached.isEmpty()) {
            Retirement next=detached.removeFirst();SourceType type=registry.get(next.originalTypeIndex());
            if(next.originalTypeHandle()!=-1&&type!=null)type.destroyOriginal80(next.originalTypeHandle());
        }
        state33874E0[ring]=1;
    }
    /**F6CC20 is a separate scheduler boundary: advance and return pending entries without destroying types. */
    void advanceOriginalF6cc20() {
        requireLive();currentRing33874Dc=(currentRing33874Dc+1)%RINGS;
        queued.get(currentRing33874Dc).clear();state33874E0[currentRing33874Dc]=0;
    }
    void clearOriginalF6e860() {
        requireLive();for(int i=0;i<RINGS;i++){queued.get(i).clear();state33874E0[i]=0;}
    }
    Record require(int handle) { return records.require(handle); }
    /**F6C5C0 resets generic pool, then type08 callbacks in registry order, then clears queues. */
    void rebuildOriginalF6c5c0(int actualSeed27Ad1b8) {
        requireLive();records.rebuildOriginal293B50(actualSeed27Ad1b8,poolNameHash90);
        for(int i=0;i<sourceRegistryCount;i++){SourceType type=registry.get(i);if(type!=null)type.rebuildOriginal08(actualSeed27Ad1b8);}
        clearOriginalF6e860();enabled297269a=true;
    }
    /**F6C1B0 clears queues before type18 disposal in registry order. */
    void disposeOriginalF6c1b0() {
        requireLive();clearOriginalF6e860();
        for(int i=0;i<sourceRegistryCount;i++){SourceType type=registry.get(i);if(type!=null)type.disposeOriginal18();}
        records.resetOriginalB9Adf0();disposed=true;
    }
    private void requireLive(){if(disposed)throw new IllegalStateException("Original renderer resource pool is disposed");}
}
