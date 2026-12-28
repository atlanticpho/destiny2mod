package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.client.shader.NativeDyeSynth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import java.util.*;

/** Native dye presets supplied by enabled resource packs; no hardcoded shader names or colors. */
public final class ShaderCatalog {
    public record Entry(String id,String name,String description,ResourceLocation icon,int rarity,String rarityName){}
    private static long favorites=-1;
    private static List<Entry> prepared;
    private static List<Entry> entries=List.of();
    private ShaderCatalog(){}
    static List<Entry> prepare(ResourceManager manager){
        var result=new ArrayList<Entry>();
        var resources=manager.listResources("shaders",id->id.getPath().endsWith(".json")
                && !id.getPath().startsWith("shaders/core/") && !id.getPath().startsWith("shaders/program/"));
        for(var entry:resources.entrySet())try(var reader=entry.getValue().openAsReader()){
            var input=new com.google.gson.stream.JsonReader(reader);
            input.setLenient(true);
            String schema=null, title=null, description="", rarityName="";
            ResourceLocation icon=null;
            int rarity=0;
            input.beginObject();
            while(input.hasNext())switch(input.nextName()){
                case "schema" -> schema=input.nextString();
                case "icon_resource" -> icon=ResourceLocation.tryParse(input.nextString());
                case "name" -> title=input.nextString();
                case "description" -> description=input.nextString();
                case "rarity" -> rarity=input.nextInt();
                case "rarity_name" -> rarityName=input.nextString();
                default -> input.skipValue();
            }
            input.endObject();
            if(!NativeDyeSynth.SCHEMA.equals(schema))continue;
            String path=entry.getKey().getPath(),name=path.substring("shaders/".length(),path.length()-5);
            String id=entry.getKey().getNamespace()+":"+name;
            result.add(new Entry(id,title==null?name:title,description,icon,rarity,rarityName));
        }catch(java.io.IOException|com.google.gson.JsonParseException|IllegalStateException invalid){
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("Cannot prepare shader preset metadata {}",entry.getKey(),invalid);
        }
        return List.copyOf(result);
    }
    public static List<Entry> entries(){
        var source=ClientSkinManager.shaderPresets();
        long revision=ShaderFavorites.revision();
        if(prepared==source&&favorites==revision)return entries;
        var result=new ArrayList<>(source);
        result.sort(Comparator.<Entry,Boolean>comparing(e->!ShaderFavorites.contains(e.id())).thenComparing(Entry::name).thenComparing(Entry::id));
        entries=List.copyOf(result);prepared=source;favorites=revision;return entries;
    }
}
