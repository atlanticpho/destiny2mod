package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/** Current AC08C0 kind3 registration: START binds, tick30 performs the real
 * 8757/8760 name lookup and875C+20 write, END+70=0 retains the current value. */
final class NativeFistsVisualOriginalWork3 {
    record SourceKey(int sequence,int work){}
    record Source(int sequence,int work,int offset,int key,float[] value) {}
    record Target(NativeFistsVisualChannels.Context context,NativeFistsVisualInputCells cells){
        Target {Objects.requireNonNull(context);Objects.requireNonNull(cells);
            if(!context.actualAllocationContext().equals(cells.actualAllocationContext()))
                throw new IllegalArgumentException("Named source setter crossed actual allocation storage");}
    }
    private static Map<SourceKey,Source> sources;
    static void clearSources(){sources=null;}
    /** Prepared constant setters retain their authored value, including the
     * impact value one. They are never inferred from an ability's phase name. */
    static Map<SourceKey,Source> prepareConstantSetters(JsonObject contracts)throws IOException{
        var result=new LinkedHashMap<SourceKey,Source>();
        for(var item:contracts.getAsJsonArray("works")){
            var row=item.getAsJsonObject();if(row.get("kind").getAsInt()!=3)continue;
            var values=row.getAsJsonObject("expression").getAsJsonArray("constants_bits");
            float[] value=new float[4];for(int i=0;i<4;i++)value[i]=Float.intBitsToFloat((int)values.get(0).getAsJsonArray().get(i).getAsLong());
            int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),work=row.get("work").getAsInt();
            var key=new SourceKey(sequence,work);
            result.put(key,new Source(sequence,work,row.get("source_offset").getAsInt(),targetKey(row),value));
        }
        return Map.copyOf(result);
    }
    private static int targetKey(JsonObject row){
        String bytes=row.get("original_work_bytes").getAsString();
        return Integer.reverseBytes(HexFormat.fromHexDigits(bytes,0x68*2,0x6C*2));
    }
    static void install(NativeSolarSourceAssets actualAssets)throws IOException{
        var map=new LinkedHashMap<SourceKey,Source>();
        for(var raw:actualAssets.installationParameter("arc_fists_visual_work3").getAsJsonArray("works")){
            var d=raw.getAsJsonObject();
            int sequence=Integer.parseUnsignedInt(d.get("sequence").getAsString(),16),index=d.get("work").getAsInt();
            var bits=d.getAsJsonArray("constant_bits");
            float[] value=new float[4];
            for(int i=0;i<4;i++)value[i]=Float.intBitsToFloat(Integer.parseUnsignedInt(bits.get(i).getAsString(),16));
            map.put(new SourceKey(sequence,index),new Source(sequence,index,d.get("source_offset").getAsInt(),targetKey(d),value));
        }
        for(var raw:actualAssets.installationParameter("arc_fists_model_linked_Work_contracts").getAsJsonArray("works")){
            var d=raw.getAsJsonObject();if(d.get("kind").getAsInt()!=3)continue;
            int sequence=Integer.parseUnsignedInt(d.get("sequence").getAsString(),16),index=d.get("work").getAsInt();
            map.put(new SourceKey(sequence,index),new Source(sequence,index,d.get("source_offset").getAsInt(),targetKey(d),new float[4]));
        }
        sources=map;
    }
    static NativeSolarSequenceOwner.Callbacks callbacks(int actualSequence,NativeThermiteSourceTimeline.Work actualWork,
            NativeFistsVisualChannels.Context actualRootContext,NativeFistsVisualInputCells actualRootCells,
            Runnable invalidateActualQueriedContexts){
        Objects.requireNonNull(actualRootContext);Objects.requireNonNull(actualRootCells);Objects.requireNonNull(invalidateActualQueriedContexts);
        if(actualSequence!=0x80C3D84D||actualRootContext.actualGraphResource()!=0x80C3D866||!actualRootContext.actualAllocationContext().equals(actualRootCells.actualAllocationContext()))throw new IllegalArgumentException("Actual root D865 target allocation required");
        return callbacks(actualSequence,actualWork,key->actualRootCells.hasOriginalName(key)
            ?new Target(actualRootContext,actualRootCells):null,invalidateActualQueriedContexts);
    }
    /** Selector255 starts at the phase's actual controlled actor. The caller
     * queries only its admitted, same-actor MC related allocations in creation
     * order. A paid root is not an unconditional missing-target fallback. */
    static NativeSolarSequenceOwner.Callbacks callbacks(int actualSequence,NativeThermiteSourceTimeline.Work actualWork,
            Function<String,Target> actualNamedTarget,Runnable invalidateActualQueriedContexts){
        Objects.requireNonNull(actualNamedTarget);Objects.requireNonNull(invalidateActualQueriedContexts);
        var source=Objects.requireNonNull(Objects.requireNonNull(sources,"Fists original Work3 not installed").get(new SourceKey(actualSequence,actualWork.index())),"Unselected original Fists Work3");
        return callbacks(source,actualWork,actualNamedTarget,invalidateActualQueriedContexts);
    }
    static NativeSolarSequenceOwner.Callbacks callbacks(Source source,NativeThermiteSourceTimeline.Work actualWork,
            Function<String,Target> actualNamedTarget,Runnable invalidateActualQueriedContexts){
        if(actualWork.kind()!=3||actualWork.source().get("offset").getAsInt()!=source.offset())throw new IllegalArgumentException("Different original Fists Work3");
        boolean[] bound={false};
        String key=HexFormat.of().withUpperCase().toHexDigits(source.key());
        String writer=HexFormat.of().withUpperCase().toHexDigits(source.sequence())+"/W"+source.work()+"/actual_tick30_AC0940_F194B0_F18F40";
        return new NativeSolarSequenceOwner.Callbacks(null,(index,state,elapsed)->bound[0]=true,
            (index,state)->bound[0]=false,(index,state)->bound[0]=false,(index,state,delta)->{
                if(!bound[0])throw new IllegalStateException("Original Work3 tick before actual target bind");
                var target=actualNamedTarget.apply(key);
                if(target==null)return; // Actual bounded MC setter domain miss; retry next tick.
            target.cells().writeOriginalName(key,source.value(),writer,target.context().actualFrame());
                // Actual original typed setter schedules the matching getter
                // and its graph dependents. The MC adapter invalidates actual
                // contexts queried in this frame; it never reruns Work ticks.
                invalidateActualQueriedContexts.run();
            },null);
    }
    private NativeFistsVisualOriginalWork3(){}
}
