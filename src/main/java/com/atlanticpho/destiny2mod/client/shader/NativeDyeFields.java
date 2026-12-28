package com.atlanticpho.destiny2mod.client.shader;

import com.atlanticpho.destiny2mod.client.render.NativeMaterialTime;
import com.google.gson.*;
import java.util.*;

/** The source dye scope's complete 21 float4 output layout, shared by CPU and GPU producers. */
public final class NativeDyeFields {
    public static final List<String> NAMES;
    static {
        var names=new ArrayList<>(List.of("DetailDiffuseTransform","DetailNormalTransform","SpecAaTransform"));
        for(String prefix:List.of("Primary","Secondary"))for(String suffix:List.of("AlbedoTint","EmissiveTintColorAndIntensityBias",
                "MaterialParams","MaterialAdvancedParams","RoughnessRemap","WornAlbedoTint","WearRemap","WornRoughnessRemap","WornMaterialParameters"))names.add(prefix+suffix);
        NAMES=List.copyOf(names);
    }
    private static final List<String> WEAPON = List.of("Weapon1", "Weapon2", "Weapon3");
    private static final List<String> ARMOR = List.of("ArmorPlate", "ArmorSuit", "ArmorCloth");

    // Old weapon manifests predate dye_family. Never infer a family from a shared preset.
    public static int channelIndex(JsonObject manifest, String channel) {
        String family = manifest.has("dye_family") ? manifest.get("dye_family").getAsString() : "weapon";
        return switch (family) {
            case "weapon" -> WEAPON.indexOf(channel);
            case "armor" -> ARMOR.indexOf(channel);
            default -> throw new IllegalArgumentException("Unknown dye family " + family);
        };
    }

    public static JsonObject[] selected(JsonObject manifest,JsonObject preset){
        var rows=new JsonObject[3];
        int locked=0;
        for(var e:manifest.getAsJsonArray("default_dyes")){
            var row=e.getAsJsonObject();String channel=row.get("channel").getAsString();
            int index=channelIndex(manifest,channel);
            if(index>=0){
                rows[index]=row;
                if(row.has("locked")&&row.get("locked").getAsBoolean())locked|=1<<index;
            }
        }
        for(var e:preset.getAsJsonArray("dyes")){
            var row=e.getAsJsonObject();
            int index=channelIndex(manifest,row.get("channel").getAsString());
            if(index>=0&&(locked&(1<<index))==0)rows[index]=row;
        }
        return rows;
    }
    private static final Gson GSON = new Gson();
    public static Map<String,NativeMaterialTime.Expression> outputs(JsonObject row){
        var result=new LinkedHashMap<String,NativeMaterialTime.Expression>();
        if(row.has("tfx")&&row.getAsJsonObject("tfx").has("Pixel")){
            var pixel=row.getAsJsonObject("tfx").getAsJsonObject("Pixel");
            if(pixel.has("outputs"))for(var entry:pixel.getAsJsonObject("outputs").entrySet()){
                var output=entry.getValue().getAsJsonObject();String field=output.get("field").getAsString();
                var expression=GSON.fromJson(output.get("expression"),NativeMaterialTime.Expression.class);
                result.put(field,expression);
            }
        }
        return result;
    }
    public static JsonObject evaluate(JsonObject row,double seconds){
        var source=row.getAsJsonObject("fields");
        var bindings=outputs(row);
        if(bindings.isEmpty())return source;
        var fields=new JsonObject();
        for(var entry:source.entrySet())fields.add(entry.getKey(),entry.getValue());
        for(var entry:bindings.entrySet())fields.add(entry.getKey(),GSON.toJsonTree(entry.getValue().evaluate(seconds)));
        return fields;
    }
    public static boolean requiresMaterial(JsonObject[] rows){
        for(var row:rows) {
            var tfx=row.getAsJsonObject("tfx");
            if(tfx==null)continue;
            var pixel=tfx.getAsJsonObject("Pixel");
            if(pixel==null)continue;
            var outputs=pixel.getAsJsonObject("outputs");
            if(outputs==null)continue;
            for(var output:outputs.entrySet())
                if(!output.getValue().getAsJsonObject().get("field").getAsString().endsWith("EmissiveTintColorAndIntensityBias"))return true;
        }
        return false;
    }
    private NativeDyeFields(){}
}
