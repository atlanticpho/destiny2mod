package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

/** The actual six8172 bodies and9479 sequence runtime templates. This is stored
 * source initialization, not an absent-query substitute or permanent constant.
 */
final class NativeFistsSurfaceSequenceSettings {
    record Source(int sequence,byte[] body,byte[] runtime) {}
    private static final Map<Integer,Source> SOURCES=new LinkedHashMap<>();
    static void install(NativeSolarSourceAssets assets)throws IOException {
        var prepared=prepare(assets.parameter("arc_fists_surface_sequence_settings"));
        if(prepared.size()!=6)throw new IOException("All six actual8172 surface sequence bodies required");
        SOURCES.clear();SOURCES.putAll(prepared);
    }
    static Map<Integer,Source> prepare(JsonObject definitions)throws IOException {
        var result=new LinkedHashMap<Integer,Source>();
        for(var v:definitions.getAsJsonArray("sequences")) {
            var row=v.getAsJsonObject();int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16);
            byte[] body=HexFormat.of().parseHex(row.get("original8172_body24").getAsString()),runtime=HexFormat.of().parseHex(row.get("original9479_runtime").getAsString());
            if(body.length!=24||runtime.length!=0x3a0)throw new IOException("Complete actual8172/9479 storage required");
            if(result.putIfAbsent(sequence,new Source(sequence,body,runtime))!=null)throw new IOException("Duplicate actual surface source settings");
        }
        return Map.copyOf(result);
    }
    static void clearSources(){SOURCES.clear();}
    static State copyForAllocation(Object actualAllocation,int sequence) {
        return new State(actualAllocation,Objects.requireNonNull(SOURCES.get(sequence),"Actual8172 source body not registered"));
    }
    static final class State {
        private final Object allocation;private final String sequence;
        private final byte[] originalBody24,originalRuntime9479;

        State(Object actualAllocation,Source source) {
            allocation=Objects.requireNonNull(actualAllocation);sequence=String.format("%08X",source.sequence());
            originalBody24=source.body();originalRuntime9479=source.runtime();

        }
        boolean sourceSequence380EqualsOne(){return actual9479Byte380()==1;}
        int actual8172Byte13(){return Byte.toUnsignedInt(originalBody24[0x13]);}
        int actual9479Byte380(){return actual8172Byte13();}

        Map<String,Object> snapshot(){return Map.of("actual_allocation",String.valueOf(allocation),"sequence",sequence,"actual_source8172_present",true,"source8172_initial13",Byte.toUnsignedInt(originalBody24[0x13]),"actual8172_byte13",actual8172Byte13(),"source9479_initial380",Byte.toUnsignedInt(originalRuntime9479[0x380]),"actual9479_byte380",actual9479Byte380(),"constructor_source_copy","BDDB62..66","later_native_publisher_captured",false);}
    }
}
