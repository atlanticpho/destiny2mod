package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;
import java.nio.*;
import java.util.*;

/** Rift's two original Work39 records retain their generic node flag20.
 * The Work39 handler does not read that generic flag; its three source
 * opacity curves are independently constant1, as in the existing Well path.
 * No original curve, element colour, opacity or frame strength is rewritten. */
final class NativeSolarRiftFieldFlare implements NativeSolarWork39Lifecycle.Scene,NativeSolarWork39Frame.Sequence {
    private record Source(int sequence,int work,int resource,NativeSolarWork39Lifecycle.Definition definition,byte[] runtime){}
    private static final Map<Long,Source> SOURCES=new LinkedHashMap<>();
    private static long key(int sequence,int work){return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);}
    static void loadSource(NativeSolarSourceAssets assets)throws IOException {
        SOURCES.clear();
        for(var value:assets.parameter("solar_rift_flare").getAsJsonArray("works")){
            var row=value.getAsJsonObject();int sequence=hex(row.get("sequence").getAsString()),index=row.get("work").getAsInt(),resource=hex(row.get("tag").getAsString());
            var work=bytes(row.get("original_work").getAsString());
            byte[] runtime=HexFormat.of().parseHex(row.get("original_runtime").getAsString());
            // Preserve Rift's authored local offset; it differs from Well's
            // zero-offset flare and must remain a real route-space vector.
            float[] offset=new float[4];for(int i=0;i<4;i++)offset[i]=work.getFloat(0x30+i*4);
            var definition=new NativeSolarWork39Lifecycle.Definition(sequence,index,row.get("offset").getAsInt(),resource,work.getInt(0x28),offset);
            SOURCES.put(key(sequence,index),new Source(sequence,index,resource,definition,runtime));
        }
    }
    static void clearSource(){SOURCES.clear();}
    final NativeSolarRiftFieldScene.Phase phase;
    final int sequence,work,resource;
    final NativeSolarWork39Lifecycle state;
    private final NativeSolarWork39Frame frame=new NativeSolarWork39Frame();
    private NativeSolarWork39Lifecycle.RenderRequest request;
    boolean allocated,destroyed;
    int allocations;
    private final NativeSolarWork23.OwnerReferences references=new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{});
    NativeSolarRiftFieldFlare(NativeSolarRiftFieldScene.Phase phase,int index,NativeSolarWorkClock.State clock){
        this.phase=Objects.requireNonNull(phase);var source=Objects.requireNonNull(SOURCES.get(key(phase.sequence(),index)),"Missing Rift original flare source");
        sequence=source.sequence();work=source.work();resource=source.resource();state=new NativeSolarWork39Lifecycle(source.definition(),source.runtime(),clock,references,this);
    }
    NativeSolarSequenceOwner.Callbacks callbacks(){return state.callbacks();}
    List<NativeSolarWork39Render.Collected> records(){
        if(!allocated||destroyed)return List.of();frame.beginOriginalFrame1F0920();
        return List.of(new NativeSolarWork39Render.Collected(0,frame.sampleOriginal1F0080(1,request,this,true,resource,1)));
    }
    void close(){state.stopOriginalSlot28();destroyed=true;}
    @Override public boolean originalUpdateMode1652E30(){return false;}
    @Override public int originalComponentOwnerEda6f0(){return phase.actorId();}
    @Override public NativeSolarWork33.Pose originalRoute10Ec450(int selector,int count){return phase.poses(selector).getFirst();}
    @Override public int originalAllocateF6d340(NativeSolarWork39Lifecycle.RenderRequest value){request=value;allocated=true;destroyed=false;allocations++;return 1;}
    @Override public void originalUpdateF6c290(int handle,NativeSolarWork39Lifecycle.RenderRequest value){request=value;}
    @Override public void originalRenderReleaseF6c970(int handle){allocated=false;destroyed=true;}
    @Override public NativeSolarWork39Lifecycle originalWork39(int index){if(index!=work)throw new IllegalArgumentException("Unowned Rift flare Work");return state;}
    @Override public NativeSolarObjectChannels.Snapshot originalObjectChannels19107B0(){return phase.channels();}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static ByteBuffer bytes(String value){return ByteBuffer.wrap(HexFormat.of().parseHex(value)).order(ByteOrder.LITTLE_ENDIAN);}
}
