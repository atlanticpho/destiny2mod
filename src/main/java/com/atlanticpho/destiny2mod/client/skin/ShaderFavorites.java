package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.item.WeaponShaderService;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Local UI preference. Never changes weapon components or server inventories. */
public final class ShaderFavorites {
    private static final Set<String> FAVORITES=new HashSet<>();
    private static boolean loaded;private static long revision;
    private ShaderFavorites(){}
    private static Path file(){return SkinApplier.gameDir().resolve("d2skins/favorites.json");}
    public static void load(){
        if(loaded)return;
        if(Files.notExists(file())){loaded=true;return;}
        var read=new HashSet<String>();
        try{for(var value:JsonParser.parseString(Files.readString(file())).getAsJsonArray()){
            String id=value.getAsString();if(WeaponShaderService.valid(id)&&!id.equals("factory"))read.add(id);
        }
        FAVORITES.addAll(read);loaded=true;revision++;
        }catch(Exception invalid){Destiny2Mod.LOGGER.warn("Cannot read local shader favorites",invalid);}
    }
    public static long revision(){return revision;}
    public static boolean contains(String id){return FAVORITES.contains(id);}
    public static void toggle(String id){
        load();if(!loaded||!WeaponShaderService.valid(id)||id.equals("factory"))return;
        var updated=new TreeSet<>(FAVORITES);if(!updated.remove(id))updated.add(id);
        Path target=file(),temporary=target.resolveSibling("favorites."+UUID.randomUUID()+".tmp");
        try{
            Files.createDirectories(target.getParent());Files.writeString(temporary,new Gson().toJson(updated));
            Files.move(temporary,target,StandardCopyOption.REPLACE_EXISTING);
            FAVORITES.clear();FAVORITES.addAll(updated);revision++;
        }catch(Exception failure){Destiny2Mod.LOGGER.warn("Cannot save local shader favorites",failure);}
        finally{try{Files.deleteIfExists(temporary);}catch(java.io.IOException ignored){}}
    }
}
