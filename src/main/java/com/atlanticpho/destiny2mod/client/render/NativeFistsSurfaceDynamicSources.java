package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;

/** Every actual source6D92 entry and mask, initialized before the source Work
 * table starts. The input is the allocation's real top-root activation storage;
 * the actor977A tag provider is deliberately a different API and domain. */
final class NativeFistsSurfaceDynamicSources {
    private static final Map<Integer,NativeSolarDynamicParticles.Source> SOURCES=new LinkedHashMap<>();
    static void install(NativeSolarSourceAssets assets)throws IOException {
        var prepared=prepare(assets.parameter("arc_fists_surface_dynamic_initializer"));
        if(!NativeFistsSurfaceSources.SEQUENCES.containsAll(prepared.keySet()))throw new IOException("Unowned surface dynamic source");
        SOURCES.clear();SOURCES.putAll(prepared);
        prepared.values().forEach(assets::registerDynamicParticles);
    }
    static Map<Integer,NativeSolarDynamicParticles.Source> prepare(JsonObject source)throws IOException {
        var result=new LinkedHashMap<Integer,NativeSolarDynamicParticles.Source>();
        for(var raw:source.getAsJsonArray("sequences")){
            var s=raw.getAsJsonObject();int sequence=hex(s.get("sequence").getAsString());var entries=new ArrayList<NativeSolarDynamicParticles.Entry>();
            for(var entryValue:s.getAsJsonArray("entries")){
                var entry=entryValue.getAsJsonObject();var candidates=new ArrayList<NativeSolarDynamicParticles.Candidate>();
                for(var value:entry.getAsJsonArray("candidates")){var c=value.getAsJsonObject();candidates.add(new NativeSolarDynamicParticles.Candidate(ints(c.getAsJsonArray("required_bits")),ints(c.getAsJsonArray("excluded_bits")),hex(c.get("particle").getAsString())));}
                entries.add(new NativeSolarDynamicParticles.Entry(entry.get("offset").getAsInt(),candidates));
            }
            if(entries.isEmpty())throw new IOException("Empty dynamic source");
            var actual=new NativeSolarDynamicParticles.Source(sequence,s.get("runtime160_offset").getAsInt(),s.get("definition_offset").getAsInt(),entries);
            if(result.putIfAbsent(sequence,actual)!=null)throw new IOException("Duplicate actual surface dynamic source");
        }
        return Map.copyOf(result);
    }
    static void clearSources(){SOURCES.clear();}
    static Allocation create(int sequence,Supplier<NativeSolarDynamicParticles.OriginalTags> actualTopRootStorage){
        var source=SOURCES.get(sequence);return source==null?null:new Allocation(source,actualTopRootStorage);
    }
    static final class Allocation {
        private final NativeSolarDynamicParticles selector;
        Allocation(NativeSolarDynamicParticles.Source actualSource,Supplier<NativeSolarDynamicParticles.OriginalTags> actualTopRootStorage){
            selector=new NativeSolarDynamicParticles(actualSource);var bits=Objects.requireNonNull(actualTopRootStorage.get(),"Actual top-root source activation storage required");
            selector.initializeOriginal18F69F0(bits::originalBit);
        }
        int originalParticle(int sourceIndex){return selector.originalParticle198(sourceIndex);}
        Map<String,Object> snapshot(){return Map.of("source_sequence",String.format("%08X",selector.source().sequence()),"source_runtime160",selector.source().runtimeNested160(),"source_definition",selector.source().definitionNested(),"selected_source_slots",java.util.stream.IntStream.range(0,selector.source().entries().size()).mapToObj(i->String.format("%08X",selector.originalParticle198(i))).toList(),"current_initializer","18F1510/18F1980","actor977A_was_used_as_toproot_storage",false);}
    }
    private static int[] ints(JsonArray a){int[] values=new int[a.size()];for(int i=0;i<values.length;i++)values[i]=a.get(i).getAsInt();return values;}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private NativeFistsSurfaceDynamicSources(){}
}
