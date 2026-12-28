package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.render.NativeSolarMcFlareRenderer.Definition;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The owner catalogs supply the selected Work39 rows and their tag encoding.
 * No mutable effect state or GL object is needed to decode them. */
final class NativeSolarFlareSources {
    final Definition base, fists, well, healing, warlock;
    final Map<Integer,Definition> rifts;
    final Map<String,Definition> tripmine, hammer, proximity, hammerOfSol, maul;

    NativeSolarFlareSources(NativeSolarSourceAssets assets) throws IOException {
        base=assets.registerFlare(NativeSolarWork39Parameters.defaultTags(),NativeSolarWork39.elements());
        var fist=NativeFistsDisplaySources.flare(assets);
        if(fist.getAsJsonArray("elements").size()!=2)throw new IOException("All original Fists flare elements are required");
        fists=register(assets,fist,false);
        well=assets.registerFlare(NativeWellFieldFlare.parameterTags(),NativeWellFieldFlare.elements());
        var sequences=new LinkedHashMap<Integer,Definition>();
        for(var value:assets.parameter("solar_rift_flare").getAsJsonArray("works")){
            int sequence=Integer.parseUnsignedInt(value.getAsJsonObject().get("sequence").getAsString(),16);
            if(!sequences.containsKey(sequence))sequences.put(sequence,assets.registerFlare(
                    NativeSolarRiftPresentation.flareParameterTags(sequence),NativeSolarRiftPresentation.flareElements(sequence)));
        }
        rifts=Map.copyOf(sequences);
        healing=NativeHealingGrenadePresentation.enabled()?first(assets,NativeHealingAuxiliary.SOURCE):null;
        warlock=NativeSolarWarlockMeleePresentation.enabled()?first(assets,NativeSolarWarlockMeleeAuxiliary.SOURCE):null;
        tripmine=NativeTripmineGrenadePresentation.enabled()?groups(assets,List.of(NativeTripmineAuxiliary.SOURCE),false):Map.of();
        hammer=NativeThrowingHammerPresentation.enabled()?groups(assets,List.of(NativeThrowingHammerAuxiliary.SOURCE),false):Map.of();
        proximity=NativeProximityKnifePresentation.enabled()?groups(assets,List.of(NativeProximityKnifeAuxiliary.SOURCE),false):Map.of();
        hammerOfSol=NativeHammerOfSolPresentation.enabled()?groups(assets,NativeHammerOfSolAuxiliary.SOURCES,true):Map.of();
        maul=NativeBurningMaulPresentation.enabled()?groups(assets,NativeBurningMaulAuxiliary.SOURCES,true):Map.of();
    }

    private static Definition first(NativeSolarSourceAssets assets,String source)throws IOException {
        for(var item:assets.parameter(source).getAsJsonArray("works")){
            var row=item.getAsJsonObject();
            if(row.get("kind").getAsInt()==39)return register(assets,row,false);
        }
        throw new IOException("Missing Work39 source in "+source);
    }

    private static Map<String,Definition> groups(NativeSolarSourceAssets assets,List<String> sources,boolean hex)throws IOException {
        var groups=new LinkedHashMap<String,Definition>();
        for(String source:sources)for(var item:assets.parameter(source).getAsJsonArray("works")){
            var row=item.getAsJsonObject();
            if(row.get("kind").getAsInt()!=39)continue;
            String tag=row.get("tag").getAsString();
            if(!groups.containsKey(tag))groups.put(tag,register(assets,row,hex));
        }
        return Map.copyOf(groups);
    }

    static Definition register(NativeSolarSourceAssets assets,JsonObject row,boolean hex)throws IOException {
        return assets.registerFlare(definition(row,hex,15));
    }

    static Definition definition(JsonObject row,boolean hex,int flags){
        var tags=new ArrayList<String>();
        var elements=new ArrayList<NativeSolarWork39.Element>();
        tags.add(row.get("main_parameters").getAsString());
        for(var value:row.getAsJsonArray("elements")){
            var layer=value.getAsJsonObject();
            int material=number(layer,"material",hex),parameters=number(layer,"parameters",hex);
            elements.add(new NativeSolarWork39.Element(material,parameters,layer.get("flags").getAsInt()));
            tags.add(java.util.HexFormat.of().withUpperCase().toHexDigits(parameters));
        }
        return new Definition(tags,elements,flags);
    }

    private static int number(JsonObject layer,String key,boolean hex){
        return hex?Integer.parseUnsignedInt(layer.get(key).getAsString(),16):layer.get(key).getAsInt();
    }
}
