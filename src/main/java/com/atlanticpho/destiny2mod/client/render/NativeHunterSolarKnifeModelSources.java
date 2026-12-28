package com.atlanticpho.destiny2mod.client.render;

import java.util.*;

/** Actual Work5/6CEF reader inputs. The selected stage7 material and strength
 * come from the same source work; no other material in its list is enabled. */
final class NativeHunterSolarKnifeModelSources {
    record Selected(String material,NativeHudCurve strength){}
    private static NativeSolarSourceAssets catalog;private static final Map<Integer,Selected> SOURCES=new HashMap<>();
    static Set<String> prepare(NativeSolarSourceAssets assets){
        var prepared=new HashMap<Integer,Selected>();
        var materials=new LinkedHashSet<String>();
        for(var value:read(assets).getAsJsonArray("works")){
            var row=value.getAsJsonObject();
            int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16);
            String material=row.get("selected_material").getAsString();
            var strength=new NativeHudCurve(row.getAsJsonObject("strength").getAsJsonObject("expression"));
            if(prepared.put(sequence,new Selected(material,strength))!=null)
                throw new IllegalStateException("Ambiguous current Hunter Knife Work5");
            materials.add(material);
        }
        SOURCES.clear();SOURCES.putAll(prepared);catalog=assets;
        return materials;
    }

    static Selected selected(NativeSolarSourceAssets assets,int sequence){
        if(catalog!=assets)throw new IllegalStateException("Knife source generation has not been prepared");
        return Objects.requireNonNull(SOURCES.get(sequence),"Current source sequence has no selected Work5");
    }
    private static com.google.gson.JsonObject read(NativeSolarSourceAssets assets){try{return assets.parameter("hunter_solar_knife_model_overrides");}catch(java.io.IOException error){throw new java.io.UncheckedIOException(error);}}
    private NativeHunterSolarKnifeModelSources(){}
}
