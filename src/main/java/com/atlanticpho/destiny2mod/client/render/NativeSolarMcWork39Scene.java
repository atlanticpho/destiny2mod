package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** Minecraft lifetime adapter for the grenade's source lens flare.
 * Handles, allocation and retirement belong to this adapter. Source placement,
 * work clocks, visibility, materials and query draws remain in the source classes.
 * No native global, allocator seed or thread identity is required here.
 */
final class NativeSolarMcWork39Scene implements NativeSolarWork39Lifecycle.Scene, NativeSolarWork39Frame.Sequence {
    static final class Batch {
        private static final class Entry {
            final int queryIndex;
            final NativeSolarMcWork39Scene owner;
            NativeSolarWork39Lifecycle.RenderRequest request;
            Entry(int queryIndex, NativeSolarMcWork39Scene owner,
                  NativeSolarWork39Lifecycle.RenderRequest request) {
                this.queryIndex=queryIndex;this.owner=owner;this.request=request;
            }
        }
        private final Map<Integer,Entry> entries=new LinkedHashMap<>();
        private final BitSet occupied=new BitSet(NativeSolarOcclusionQueries.EFFECTS);
        private final NativeSolarWork39Frame frame=new NativeSolarWork39Frame();
        private final IntConsumer retireQueryIndex;
        private int nextHandle=1;
        private boolean rebuilding;

        /** Called on the render thread when a live flare retires. The consumer
         * clears both occlusion rings and the corresponding visibility history.
         */
        Batch(IntConsumer retireQueryIndex) { this.retireQueryIndex=Objects.requireNonNull(retireQueryIndex); }

        private int allocate(NativeSolarMcWork39Scene owner, NativeSolarWork39Lifecycle.RenderRequest request) {
            requireSource(request);
            int index=occupied.nextClearBit(0);
            if(index>=NativeSolarOcclusionQueries.EFFECTS)
                throw new IllegalStateException("Minecraft Solar flare capacity exceeded");
            if(nextHandle==Integer.MAX_VALUE)
                throw new IllegalStateException("Minecraft Solar flare handle space exhausted");
            int handle=nextHandle++;
            entries.put(handle,new Entry(index,owner,request));occupied.set(index);
            return handle;
        }
        private Entry require(int handle, NativeSolarMcWork39Scene owner) {
            Entry entry=Objects.requireNonNull(entries.get(handle),"Retired Solar flare handle");
            if(entry.owner!=owner)throw new IllegalArgumentException("Solar flare belongs to another sequence");
            return entry;
        }
        private void release(int handle, NativeSolarMcWork39Scene owner) {
            Entry entry=require(handle,owner);
            retireQueryIndex.accept(entry.queryIndex);
            entries.remove(handle);occupied.clear(entry.queryIndex);
        }
        /** Resource reload keeps logical identities and source work state. */
        void rebuild(Runnable rebuildActiveWorks) {
            if(rebuilding)throw new IllegalStateException("Nested Solar flare rebuild");
            rebuilding=true;
            try { rebuildActiveWorks.run(); }
            finally { rebuilding=false; }
        }
        boolean hasLiveInstances(){return !entries.isEmpty();}

        /** Collect all live grenade flares in stable MC creation order. Source
         * range/forward checks and real depth queries perform visibility rejection;
         * no reconstruction of Destiny's global spatial tree is needed.
         */
        List<NativeSolarWork39Render.Collected> collectFrame() {
            return collectFrame(owner->new float[3]);
        }
        List<NativeSolarWork39Render.Collected> collectFrame(java.util.function.Function<NativeSolarChildActors.Node,float[]> originOffset) {
            frame.beginOriginalFrame1F0920();
            List<NativeSolarWork39Render.Collected> result=new ArrayList<>();
            for(var row:entries.entrySet()) {
                Entry entry=row.getValue();
                var data=frame.sampleOriginal1F0080(row.getKey(),entry.request,entry.owner,true);
                float[] offset=Objects.requireNonNull(originOffset.apply(entry.owner.owner));
                if(offset.length!=3)throw new IllegalArgumentException("MC cast origin offset required");
                float[] matrix=data.sourceMatrix();
                for(int lane=0;lane<3;lane++)matrix[12+lane]+=offset[lane];
                data=new NativeSolarWork39Frame.Data(matrix,data.originalObjectChannels(),data.progress48(),
                        data.opacity4C(),data.serial50(),data.visibility54());
                result.add(new NativeSolarWork39Render.Collected(entry.queryIndex,data));
            }
            return List.copyOf(result);
        }
        void clear() {
            for(Entry entry:entries.values())retireQueryIndex.accept(entry.queryIndex);
            entries.clear();occupied.clear();frame.beginOriginalFrame1F0920();
        }
        private static void requireSource(NativeSolarWork39Lifecycle.RenderRequest request) {
            if(request.previousResource()!=-1||request.flags()!=0||request.sourceResource()!=NativeSolarWork39.RESOURCE)
                throw new IllegalArgumentException("Unexpected grenade lens-flare resource");
        }
    }

    private final NativeSolarChildActors.Node owner;
    private final NativeSolarActorScene.Sequence sequence;
    private final Supplier<NativeSolarTypedWorkFactory> works;
    private final Batch batch;

    NativeSolarMcWork39Scene(NativeSolarChildActors.Node owner, NativeSolarActorScene.Sequence sequence,
                            Supplier<NativeSolarTypedWorkFactory> works, Batch batch) {
        this.owner=Objects.requireNonNull(owner);this.sequence=Objects.requireNonNull(sequence);
        this.works=Objects.requireNonNull(works);
        this.batch=Objects.requireNonNull(batch);
    }
    @Override public boolean originalUpdateMode1652E30(){return batch.rebuilding;}
    @Override public int originalComponentOwnerEda6f0(){return owner.actor().sourceId();}
    @Override public NativeSolarWork39Lifecycle originalWork39(int index) {
        return works.get().originalInstance(index,NativeSolarWork39Lifecycle.class);
    }
    @Override public NativeSolarWork33.Pose originalRoute10Ec450(int route,int count) {
        var rows=sequence.originalRoutes().query(route,1,count);
        if(rows.isEmpty())throw new IllegalStateException("Solar flare route has no pose");
        return Objects.requireNonNull(rows.getFirst().pose());
    }
    @Override public NativeSolarObjectChannels.Snapshot originalObjectChannels19107B0() {
        return sequence.originalObjectChannels19107B0();
    }
    @Override public int originalAllocateF6d340(NativeSolarWork39Lifecycle.RenderRequest request) {
        if(request.componentOwner()!=originalComponentOwnerEda6f0())throw new IllegalArgumentException("Solar flare owner mismatch");
        return batch.allocate(this,request);
    }
    @Override public void originalUpdateF6c290(int handle,NativeSolarWork39Lifecycle.RenderRequest request) {
        Batch.requireSource(request);
        if(request.componentOwner()!=originalComponentOwnerEda6f0())throw new IllegalArgumentException("Solar flare owner mismatch");
        batch.require(handle,this).request=request;
    }
    @Override public void originalRenderReleaseF6c970(int handle){batch.release(handle,this);}
}
