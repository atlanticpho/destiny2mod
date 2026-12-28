package com.atlanticpho.destiny2mod.client.skin;

import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;

/** The actual UI catalog can reorder favorites without Minecraft or resource access. */
public final class ShaderCatalogResourceChecks {
    static Field field(Class<?> c,String n)throws Exception{var f=c.getDeclaredField(n);f.setAccessible(true);return f;}
    public static void main(String[] args)throws Exception {
        var root=Path.of("src/main/resources/assets");var available=new TreeMap<ResourceLocation,Resource>();
        int[] opens={0};boolean[] deny={false};
        try(var files=Files.walk(root)) {
            for(var p:files.filter(Files::isRegularFile).toList()) {
                var rel=root.relativize(p);if(rel.getNameCount()<3||!rel.getName(1).toString().equals("shaders")||!p.toString().endsWith(".json"))continue;
                var id=ResourceLocation.fromNamespaceAndPath(rel.getName(0).toString(),rel.subpath(1,rel.getNameCount()).toString().replace('\\','/'));
                available.put(id,new Resource(null,()->{if(deny[0])throw new AssertionError("UI reopened "+id);opens[0]++;return Files.newInputStream(p);}));
            }
        }
        var manager=(ResourceManager)Proxy.newProxyInstance(ResourceManager.class.getClassLoader(),new Class[]{ResourceManager.class},(proxy,method,values)->{
            if(deny[0])throw new AssertionError("Runtime resource query");
            if(method.getName().equals("listResources"))return available;
            throw new UnsupportedOperationException(method.getName());
        });
        var source=ShaderCatalog.prepare(manager);if(source.size()<2)throw new AssertionError("Actual dye presets missing");
        var owner=field(ClientSkinManager.class,"files");
        owner.set(null,new ClientSkinManager.FileMaterials(Set.of(),Set.of(),Set.of(),Set.of(),Set.of(),source));
        field(ShaderFavorites.class,"loaded").setBoolean(null,true);
        @SuppressWarnings("unchecked") var favorites=(Set<String>)field(ShaderFavorites.class,"FAVORITES").get(null);
        favorites.clear();deny[0]=true;int reads=opens[0];
        var first=ShaderCatalog.entries();var chosen=first.getLast();favorites.add(chosen.id());field(ShaderFavorites.class,"revision").setLong(null,1);
        var second=ShaderCatalog.entries();if(second.getFirst()!=chosen)throw new AssertionError("Favorite did not reorder existing entries");
        if(second!=ShaderCatalog.entries())throw new AssertionError("Unchanged UI rebuilt list");
        if(first.size()!=second.size()||opens[0]!=reads)throw new AssertionError("Favorite changed prepared resource contents");
        owner.set(null,new ClientSkinManager.FileMaterials(Set.of(),Set.of(),Set.of(),Set.of(),Set.of(),source.subList(0,1)));
        if(ShaderCatalog.entries().size()!=1)throw new AssertionError("UI retained obsolete resource generation");
        System.out.println("PASS ShaderCatalogResourceChecks presets="+source.size()+" prepare_reads="+reads+" runtime_reads=0 favorites_reorder=true generation_replaced=true");
    }
}
