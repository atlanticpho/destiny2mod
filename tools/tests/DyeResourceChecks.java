package com.atlanticpho.destiny2mod.client.skin;

import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Real installed manifest + preset closure, through the runtime loader, excluding source receipts. */
public final class DyeResourceChecks {
    public static void main(String[] args)throws Exception{
        Path assets=Path.of("src/main/resources/assets");Set<String> loaded=new TreeSet<>();
        ResourceManager manager=(ResourceManager)Proxy.newProxyInstance(ResourceManager.class.getClassLoader(),new Class[]{ResourceManager.class},(proxy,method,values)->{
            if(!method.getName().equals("getResource"))throw new UnsupportedOperationException(method.getName());
            ResourceLocation location=(ResourceLocation)values[0];Path file=assets.resolve(location.getNamespace()).resolve(location.getPath());
            if(!Files.isRegularFile(file))return Optional.empty();
            loaded.add(location.toString());return Optional.of(new Resource(null,()->Files.newInputStream(file)));
        });
        var inputType=Class.forName(SkinApplier.class.getName()+"$Inputs");
        var constructor=inputType.getDeclaredConstructors()[0];constructor.setAccessible(true);
        var preload=SkinApplier.class.getDeclaredMethod("preloadNativeInputs",JsonObject.class,JsonObject.class,inputType);preload.setAccessible(true);
        int cases=0;
        for(String weapon:List.of("1392919471","4230965989","1270948323"))for(String shader:List.of("2357830697","1781477733")){
            var base=ResourceLocation.parse("destiny2_gunpack:textures/gun/uv/weapon_"+weapon+".png");
            var definition=ResourceLocation.parse("destiny2_shared:shaders/"+shader+".json");
            var input=constructor.newInstance(manager,base,Path.of("unused-preset"),definition);
            var manifest=JsonParser.parseString(Files.readString(assets.resolve(base.getNamespace()).resolve(base.getPath().replace(".png",".dye.json")))).getAsJsonObject();
            var preset=JsonParser.parseString(Files.readString(assets.resolve(definition.getNamespace()).resolve(definition.getPath()))).getAsJsonObject();
            preload.invoke(null,manifest,preset,input);cases++;
        }
        if(loaded.stream().anyMatch(s->s.matches(".*[A-F]{8}\\.png")))throw new AssertionError("Raw source receipt mistaken for runtime dependency");
        System.out.println("DYE_RESOURCE_CHECKS_PASS actual_cases="+cases+" installed_dependencies="+loaded.size()+" raw_receipts_loaded=false");
    }
}
