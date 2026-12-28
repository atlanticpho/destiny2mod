package com.atlanticpho.destiny2mod.client.render;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
/** Actual source constructor storage of the exact sequence root containing6D92.
 * It is not977A actor tags, a guessed planet/quality table, or a zero mask.
 * Subsequent native constraint publishers have not been recreated. */
final class NativeFistsTopRootConditionStorage {
    record Source(int sequence,int conditions,int capacity){}
    private static final Map<Integer,Source> SOURCES=new LinkedHashMap<>();
    static void install(NativeSolarSourceAssets assets)throws IOException{
        var prepared=prepare(assets.parameter("arc_fists_toproot_condition_storage"));
        if(prepared.size()!=5)throw new IOException("All actual conditional source roots required");
        SOURCES.clear();SOURCES.putAll(prepared);
    }
    static Map<Integer,Source> prepare(com.google.gson.JsonObject root)throws IOException {
        var result=new LinkedHashMap<Integer,Source>();
        for(var raw:root.getAsJsonArray("roots")){var r=raw.getAsJsonObject();int sequence=Integer.parseUnsignedInt(r.get("sequence").getAsString(),16),n=r.get("source_condition_count").getAsInt(),capacity=r.get("source_bit_storage_capacity").getAsInt();
            result.put(sequence,new Source(sequence,n,capacity));
        }
        return Map.copyOf(result);
    }
    static State allocate(Object actualSequenceRoot,int originalSequence){return new State(actualSequenceRoot,Objects.requireNonNull(SOURCES.get(originalSequence),"Undeclared actual top sequence root"));}
    static final class State implements NativeSolarDynamicParticles.OriginalTags {
        private final Object actualRoot;private final Source source;private final int[] current;
        State(Object actualRoot,Source source){this.actualRoot=Objects.requireNonNull(actualRoot);this.source=source;current=new int[(source.capacity()+31)/32];
            // CurrentD0E100's two explicit ranges. No unknown named input is filled.
            for(int i=0;i<source.conditions();i++)current[i>>>5]|=1<<(i&31);

        }
        @Override public boolean originalBit(int index){if(index<0||index>=source.capacity())throw new IllegalArgumentException("Bit outside this actual source root storage");return(current[index>>>5]&(1<<(index&31)))!=0;}
        Map<String,Object> snapshot(){return Map.of("actual_sequence_root",String.valueOf(actualRoot),"source_sequence",String.format("%08X",source.sequence()),"original_condition_count",source.conditions(),"current_storage_words",current.clone(),"original_constructor_ranges_restored",true,"MC_allocation_storage",true,"native_world_or_creation_constraint_publisher_restored",false,"native_live_root_storage_captured",false);}
    }
    static void clearSources(){SOURCES.clear();}
    private NativeFistsTopRootConditionStorage(){}
}
