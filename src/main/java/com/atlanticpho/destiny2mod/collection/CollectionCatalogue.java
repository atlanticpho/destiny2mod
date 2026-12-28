package com.atlanticpho.destiny2mod.collection;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Installed inventory identities. Client meshes are loaded by the reload listener. */
public final class CollectionCatalogue {
    public record Entry(String id,long inventoryHash,String kind,String name,String englishName,String model,String icon,int action,java.util.List<Long> modSockets) {
        public Entry{modSockets=modSockets==null?java.util.List.of():java.util.List.copyOf(modSockets);}
    }
    public static final Map<String,Entry> ENTRIES=load();
    private static Map<String,Entry> load(){
        try(var stream=CollectionCatalogue.class.getResourceAsStream("/assets/destiny2mod/collections/catalogue.json")){
            var reader=new com.google.gson.stream.JsonReader(new InputStreamReader(stream,StandardCharsets.UTF_8));
            var entry=new Gson().getAdapter(Entry.class);
            var result=new LinkedHashMap<String,Entry>();
            reader.beginArray();
            while(reader.hasNext()){
                var row=entry.read(reader);
                result.put(row.id(),row);
            }
            reader.endArray();
            return Collections.unmodifiableMap(result);
        }catch(Exception e){throw new IllegalStateException("Installed collection catalogue failed",e);}
    }
    // Server equipment identity is fixed at item registration. Client paints follow CollectionAssets reloads.
    private static final Set<String> SHADERS=loadShaderIds();
    private static Set<String> loadShaderIds(){
        try(var stream=CollectionCatalogue.class.getResourceAsStream("/assets/destiny2mod/collections/dye_presets.json");
            var reader=new com.google.gson.stream.JsonReader(new InputStreamReader(Objects.requireNonNull(stream),StandardCharsets.UTF_8))){
            var ids=new HashSet<String>();
            reader.beginObject();
            while(reader.hasNext()){ids.add(reader.nextName());reader.skipValue();}
            reader.endObject();
            return ids;
        }catch(Exception e){throw new IllegalStateException("Missing collection dye index",e);}
    }
    public static String base(String key){int i=key.indexOf('|');return i<0?key:key.substring(0,i);}
    public static String dye(String key){int i=key.indexOf('|');return i<0?"":key.substring(i+1);}
    public static String key(String id,String shader){return shader.isEmpty()?id:id+"|"+shader;}
    public static boolean supported(String id){return SHADERS.contains(id);}
    public static String appearance(net.minecraft.world.entity.player.Player player,String kind){
        String key=player.getPersistentData().getString("destiny2mod.collection."+kind);
        var entry=ENTRIES.get(base(key));
        if(entry==null||!entry.kind().equals(kind))return "";
        return supported(dye(key))?key:entry.id();
    }
    public static String selected(net.minecraft.world.entity.player.Player player,String kind){
        return base(appearance(player,kind));
    }
    private CollectionCatalogue(){}
}
