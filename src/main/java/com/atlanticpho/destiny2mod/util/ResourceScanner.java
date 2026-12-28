package com.atlanticpho.destiny2mod.util;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * 与 TACZ com.tacz.guns.util.ResourceScanner 一致（1.21.1 适配）。
 */
public class ResourceScanner {
    public static Map<ResourceLocation, JsonElement> scanDirectory(ResourceManager manager, FileToIdConverter converter, Gson gson) {
        Map<ResourceLocation, JsonElement> map = new HashMap<>();
        for (Map.Entry<ResourceLocation, Resource> entry : converter.listMatchingResources(manager).entrySet()) {
            ResourceLocation id = converter.fileToId(entry.getKey());
            try (BufferedReader reader = entry.getValue().openAsReader()) {
                JsonElement element = gson.fromJson(reader, JsonElement.class);
                if (element == null) throw new JsonParseException("Resource must contain JSON");
                map.put(id, element);
            } catch (IOException | JsonParseException e) {
                throw new JsonParseException("Failed to read resource " + entry.getKey(), e);
            }
        }
        return map;
    }

    public static Map<ResourceLocation, List<JsonElement>> scanDirectoryAll(ResourceManager manager, FileToIdConverter converter, Gson gson) {
        Map<ResourceLocation, List<JsonElement>> map = new HashMap<>();
        for (Map.Entry<ResourceLocation, List<Resource>> entry : converter.listMatchingResourceStacks(manager).entrySet()) {
            ResourceLocation id = converter.fileToId(entry.getKey());
            for (Resource resource : entry.getValue()) {
                try (BufferedReader reader = resource.openAsReader()) {
                    JsonElement element = gson.fromJson(reader, JsonElement.class);
                    if (element == null) throw new JsonParseException("Resource must contain JSON");
                    map.computeIfAbsent(id, k -> new ArrayList<>()).add(element);
                } catch (IOException | JsonParseException e) {
                    throw new JsonParseException("Failed to read resource " + entry.getKey(), e);
                }
            }
        }
        return map;
    }
}
