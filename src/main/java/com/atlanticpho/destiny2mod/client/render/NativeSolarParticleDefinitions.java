package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** A source generation's installed Work4 declarations. Runtime construction
 * and device preparation share these definitions, including dynamic choices. */
final class NativeSolarParticleDefinitions {
    private record WorkKey(int sequence,int work) {}
    private record DynamicKey(int sequence,int index) {}
    private final Map<WorkKey,NativeSolarWork4.Definition> works=new LinkedHashMap<>();
    private final Map<WorkKey,NativeSolarWork4.InitialState> initialStates=new LinkedHashMap<>();
    private final Map<DynamicKey,Set<Integer>> dynamic=new LinkedHashMap<>();
    private final Map<String,String> models=new LinkedHashMap<>();
    private Collection<List<NativeSolarWork4.Definition>> grenadeWorks=List.of();

    NativeSolarWork4.Definition register(JsonObject source){
        var key=new WorkKey(Integer.parseUnsignedInt(source.get("sequence").getAsString(),16),source.get("work_index").getAsInt());
        initialStates.computeIfAbsent(key,k->NativeSolarWork4.InitialState.read(HexFormat.of().parseHex(source.get("runtime40").getAsString())));
        return works.computeIfAbsent(key,k->read(k,source));
    }
    private static NativeSolarWork4.Definition read(WorkKey key,JsonObject source){
        var sourceRows=source.getAsJsonArray("particles");
        var selected=source.getAsJsonArray("presented_particle_ordinals");
        int count=selected==null?sourceRows.size():selected.size();
        var particles=new ArrayList<NativeSolarWork4.ParticleRow>(count);
        for(int i=0;i<count;i++){
            int ordinal=selected==null?i:selected.get(i).getAsInt();
            var value=sourceRows.get(ordinal);
            var row=value.getAsJsonObject();
            var original=row.get("original24").getAsString();
            int particleId=Integer.reverseBytes(HexFormat.fromHexDigits(original,32,40));
            int dynamicIndex=Integer.reverseBytes(HexFormat.fromHexDigits(original,40,48));
            var routes=row.getAsJsonArray("selectors");
            int[] selectors=new int[routes.size()];
            for(int k=0;k<selectors.length;k++)selectors[k]=routes.get(k).getAsInt();
            var particle=row.get("particle");
            particles.add(new NativeSolarWork4.ParticleRow(row.get("ordinal").getAsInt(),row.get("source_offset").getAsInt(),
                    row.get("source_location_count").getAsInt(),row.get("pose_definition_offset").getAsInt(),particleId,dynamicIndex,
                    selectors,particle==null||particle.isJsonNull()?null:particle.getAsString()));
        }
        return new NativeSolarWork4.Definition(key.sequence(),key.work(),source.get("source_offset").getAsInt(),java.util.Collections.unmodifiableList(particles));
    }
    void registerWorks(Collection<List<NativeSolarWork4.Definition>> definitions){
        // Fixed Work4 instances are created by NativeSolarTypedWorkFactory. They share
        // dependencies with scene emitters, not scene-specific route selectors.
        grenadeWorks=definitions;
    }
    NativeSolarWork4.Definition require(int sequence,int work){
        return Objects.requireNonNull(works.get(new WorkKey(sequence,work)),"Work4 declaration was not installed by this source generation");
    }
    NativeSolarWork4.InitialState initialState(int sequence,int work){
        return Objects.requireNonNull(initialStates.get(new WorkKey(sequence,work)),"Work4 initial state was not installed by this source generation");
    }
    void registerDynamic(NativeSolarDynamicParticles.Source source){
        for(int index=0;index<source.entries().size();index++){
            var entry=source.entries().get(index);
            dynamic.computeIfAbsent(new DynamicKey(source.sequence(),index),k->{
                var particles=LinkedHashSet.<Integer>newLinkedHashSet(entry.candidates().size());
                for(var candidate:entry.candidates())particles.add(candidate.particle());
                return particles;
            });
        }
    }
    void registerDynamic(int sequence,int index,com.google.gson.JsonArray candidates){
        dynamic.computeIfAbsent(new DynamicKey(sequence,index),k->{
            var particles=LinkedHashSet.<Integer>newLinkedHashSet(candidates.size());
            for(var candidate:candidates)
                particles.add(Integer.parseUnsignedInt(candidate.getAsJsonObject().get("particle").getAsString(),16));
            return particles;
        });
    }
    void registerModel(String model,String binding){models.putIfAbsent(model,binding);}
    void registerModels(Map<String,String> bindings){
        bindings.forEach(models::putIfAbsent);
    }
    Set<String> particleTags(){
        var result=new LinkedHashSet<String>();
        collectTags(works.values(),result);
        for(var sequence:grenadeWorks)collectTags(sequence,result);
        return Set.copyOf(result);
    }
    private void collectTags(Collection<NativeSolarWork4.Definition> definitions,Set<String> result){
        for(var work:definitions)for(var row:work.particles()){
            if(row.dynamicIndex()==-1){if(row.directParticle()!=-1)result.add(tag(row.directParticle()));}
            else{
                var key=new DynamicKey(work.sequence(),row.dynamicIndex());
                var candidates=dynamic.get(key);
                if(candidates==null)throw new NullPointerException("Installed Work4 has no declared dynamic particle candidates: "+key);
                for(int particle:candidates)if(particle!=-1)result.add(tag(particle));
            }
        }
    }
    Map<String,String> modelBindings(){return Map.copyOf(models);}
    private static String tag(int value){return String.format("%08X",value);}
}
