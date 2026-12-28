package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

/** The actual DD06 ownerF8 row0 consumed by EA81/612EF603. Each created
 * DB84 allocation owns a distinct serialized channel and original Work2 clock. */
final class NativeFistsSurfaceLocalChannels {
    record Source(int sequence,int graph,int work,int offset,NativeSolarWork2.Definition definition,
                          float[] initial,int references,byte[] code,List<NativeSolarNamedGraph.Vec4> constants){}
    private static Source source;
    static void clearSources(){source=null;}
    static void install(NativeSolarSourceAssets assets)throws IOException{
        var root=assets.parameter("arc_fists_surface_local_channels");
        source=prepare(root);
    }
    /** The source row is shared by both abilities. Each real DB84 allocation
     * receives its own mutable channel; preparing it never installs a Fists owner. */
    static Source prepare(JsonObject root)throws IOException{
        byte[] record=HexFormat.of().parseHex(root.get("original_work_bytes").getAsString());
        var definition=NativeSolarWork2.Definition.read(record);
        byte[] row=HexFormat.of().parseHex(root.get("source_local_channel_raw64").getAsString());
        var bytes=ByteBuffer.wrap(row).order(ByteOrder.LITTLE_ENDIAN);float[] initial=new float[4];for(int i=0;i<4;i++)initial[i]=bytes.getFloat(0x20+i*4);
        var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
        for(var raw:root.getAsJsonArray("constant_raw_bits")){var a=raw.getAsJsonArray();constants.add(new NativeSolarNamedGraph.Vec4(bits(a.get(0).getAsString()),bits(a.get(1).getAsString()),bits(a.get(2).getAsString()),bits(a.get(3).getAsString())));}
        return new Source(0x80D8DD06,0x80D8EA81,root.get("work").getAsInt(),root.get("source_offset").getAsInt(),definition,initial,bytes.getInt(0x30),HexFormat.of().parseHex(root.get("expression_bytecode").getAsString()),List.copyOf(constants));
    }
    private final String actualAllocation;
    private final Source prepared;
    private final NativeSolarWork2.Channel channel;

    private boolean activated;
    NativeFistsSurfaceLocalChannels(String actualAllocationContext){
        this(actualAllocationContext,Objects.requireNonNull(source,"Surface local channels not installed"));
    }
    NativeFistsSurfaceLocalChannels(String actualAllocationContext,Source source){
        actualAllocation=Objects.requireNonNull(actualAllocationContext);prepared=Objects.requireNonNull(source);channel=new NativeSolarWork2.Channel(source.initial(),source.references());
    }
    float[] value(String actualKey){return actualKey.equals("612EF603")?channel.value.clone():null;}
    NativeSolarSequenceOwner.Callbacks callbacks(int actualSequence,NativeThermiteSourceTimeline.Work work,
            NativeFistsVisualChannels.Context context){
        var s=prepared;
        if(actualSequence!=s.sequence()||context.actualGraphResource()!=s.graph()||!context.actualAllocationContext().equals(actualAllocation)||work.index()!=s.work()||work.kind()!=2||work.source().get("offset").getAsInt()!=s.offset())throw new IllegalArgumentException("Actual DD06 Work0 and its own EA81 allocation required");
        var original=sourceCallbacks();
        return new NativeSolarSequenceOwner.Callbacks(null,
            (i,c,elapsed)->{original.start08(i,c,elapsed);published(context);},
            (i,c)->{original.end10(i,c);published(context);},
            (i,c)->{original.stop18(i,c);published(context);},
            (i,c,delta)->{original.tick30(i,c,delta);published(context);},null);
    }
    NativeSolarSequenceOwner.Callbacks sourceCallbacks(){
        var s=prepared;
        return NativeSolarWork2.callbacks(s.definition(),new NativeSolarWork2.Inputs(){
            public void activateOriginalSourceChannel(int index,boolean enabled){requireIndex(index);activated=enabled;}
            public NativeSolarWork2.Channel originalOwnerChannel(int index){requireIndex(index);return channel;}
            public float[] evaluateOriginal9205(float[] actualProgress){return NativeSolarGraphExpressions.evaluate(s.code(),s.constants(),index->{if(index!=0)throw new IllegalArgumentException("DD06 curve has no imported input"+index);return actualProgress;});}
        });
    }
        private void published(NativeFistsVisualChannels.Context context){
        // The real setter schedules this actual getter's dependents. Invalidate
        // only after the original write; never replay a source tick to refresh.
        context.invalidateOriginalPublication(GuardianPoseSockets.frame());

    }
    Map<String,Object> snapshot(){return Map.of("actual_allocation",actualAllocation,"source_sequence","80D8DD06","source_graph","80D8EA81","source_key","612EF603","actual_consumer_activated",activated,"actual_active_references",channel.activeReferences,"actual_current_value",channel.value.clone(),"native_callback_field_control_parity",true);}
    private static void requireIndex(int index){if(index!=0)throw new IllegalArgumentException("DD06 owns exactly its source row0");}
    private static int bits(String value){return (int)Long.parseUnsignedLong(value,16);}
}
