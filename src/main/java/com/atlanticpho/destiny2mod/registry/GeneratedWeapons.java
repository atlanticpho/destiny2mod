package com.atlanticpho.destiny2mod.registry;

import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.google.gson.stream.JsonReader;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Generated at installation time, before the registry is frozen; no per-weapon Java edits. */
public final class GeneratedWeapons {
    public static Map<String,Holder<Item>> register() {
        var result=new LinkedHashMap<String,Holder<Item>>();
        try(var stream=GeneratedWeapons.class.getResourceAsStream("/assets/destiny2mod/generated_weapons.json")) {
            if(stream==null)return Map.of();
            var reader=new JsonReader(new InputStreamReader(stream,StandardCharsets.UTF_8));
            reader.beginArray();
            while(reader.hasNext()) {
                String id=null,gun=null,quality=null;
                boolean sword=false;
                reader.beginObject();
                while(reader.hasNext())switch(reader.nextName()){
                    case "id" -> id=reader.nextString();
                    case "gun_id" -> gun=reader.nextString();
                    case "rarity" -> quality=reader.nextString();
                    case "type" -> sword="sword".equals(reader.nextString());
                    default -> reader.skipValue();
                }
                reader.endObject();
                var gunId=ResourceLocation.parse(gun);
                var rarity=Rarity.valueOf(quality);
                boolean isSword=sword;
                result.put(id,ModRegistry.ITEMS.register(id+"_gun",()->isSword
                    ? new com.atlanticpho.destiny2mod.item.SourceSwordItem(gunId,rarity,new Item.Properties().stacksTo(1))
                    : new GunItem(gunId,rarity,new Item.Properties().stacksTo(1))));
            }
            reader.endArray();
        } catch(Exception e){throw new IllegalStateException("Invalid generated weapon registry",e);}
        return java.util.Collections.unmodifiableMap(result);
    }
    private GeneratedWeapons(){}
}
