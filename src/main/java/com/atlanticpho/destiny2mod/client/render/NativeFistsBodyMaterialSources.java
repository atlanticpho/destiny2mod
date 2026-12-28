package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;

/** Pinned source definitions; source installation never activates an effect. */
final class NativeFistsBodyMaterialSources {
    private static final String PATH="/data/destiny2mod/native_fists_body_materials.json";
    private static final String SHA="7945c7fb66d68218277abf7f55d0af6fa57658868cb3320a1b5cc99d24594e41";

    record Key(int sequence,int work) {}
    record Prepared(java.util.Map<Key,NativeFistsBodyMaterialStack.SourceDefinition> definitions,java.util.Map<String,Object> facts) {}
    private static Prepared current;
    static Prepared prepareSources(NativeSolarSourceAssets assets)throws java.io.IOException {
        var addition=assets.installationParameter("arc_fists_model_linked_body_materials");
        var catalog=load();
        for(var raw:addition.getAsJsonArray("rows")){
            var row=raw.getAsJsonObject();
            catalog.getAsJsonArray("rows").add(row);
        }
        int bundles=0;var choices=new java.util.LinkedHashMap<String,String>();
        var definitions=new java.util.LinkedHashMap<Key,NativeFistsBodyMaterialStack.SourceDefinition>();
        for(var raw:catalog.getAsJsonArray("rows")){
            var row=raw.getAsJsonObject();var compiled=NativeFistsBodyMaterialStack.prepare(row,assets);
            definitions.put(new Key(compiled.sequence(),compiled.work()),compiled);
            for(var entry:compiled.posedMaterials().entrySet()){
                choices.put(row.get("sequence").getAsString()+":"+compiled.work()+":"+entry.getKey(),entry.getValue());
                bundles++;
            }
        }
        var facts=java.util.Map.<String,Object>of("source_definitions",catalog.getAsJsonArray("rows").size(),"source_bundles5",bundles,
            "MC_baked_geometry_material_choices",java.util.Map.copyOf(choices),"native_variant_selector_recovered",false,"Work_started",false);
        return new Prepared(java.util.Map.copyOf(definitions),facts);
    }
    static void install(Prepared prepared){current=prepared;}
    static java.util.Map<String,Object> preparationFacts(){return java.util.Objects.requireNonNull(current,"Fists material sources not prepared").facts();}
    static NativeFistsBodyMaterialStack.SourceDefinition definition(int sequence,int work){return java.util.Objects.requireNonNull(current.definitions().get(new Key(sequence,work)),"Absent original Fists material Work");}
    static NativeFistsBodyMaterialStack.SourceDefinition recipient(int sequence,int work){
        var source=current.definitions().get(new Key(sequence,work));
        return source!=null&&source.origin()==NativeFistsBodyMaterialStack.SourceOrigin.WORK29_CREATED_WRAPPER?source:null;
    }
    static void retire(Prepared owned){if(current==owned){current=null;}}

    private static JsonObject load(){
        try(var stream=NativeFistsBodyMaterialSources.class.getResourceAsStream(PATH)){
            if(stream==null)throw new IllegalStateException("Missing complete Fists material source catalog");
            return JsonParser.parseReader(new java.io.InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(java.io.IOException error){throw new IllegalStateException("Cannot read original Fists material sources",error);}
    }
    private NativeFistsBodyMaterialSources(){}
}
