package com.atlanticpho.destiny2mod.client.resource.manager;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.animation.gltf.AnimationStructure;
import com.atlanticpho.destiny2mod.client.animation.pojo.gltf.RawAnimationStructure;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.google.common.collect.Maps;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jetbrains.annotations.NotNull;

/** 与 TACZ com.tacz.guns.client.resource.manager.GltfManager 逐字一致。 */
public class GltfManager {
    private Map<ResourceLocation, AnimationStructure> dataMap = Map.of();
    private final FileToIdConverter files = new FileToIdConverter("animations", ".gltf");

    Map<ResourceLocation, AnimationStructure> prepareDisplayed(ResourceManager resources,
            Iterable<com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay> displays,
            java.util.Set<ResourceLocation> bedrock) {
        var requested = new java.util.HashSet<ResourceLocation>();
        for (var display : displays) {
            var id = display.getAnimationLocation();
            if (id != null && !bedrock.contains(id)) requested.add(id);
        }
        Map<ResourceLocation, AnimationStructure> output = new HashMap<>();
        for (var id : requested) {
            var file = files.idToFile(id);
            var resource = resources.getResource(file);
            if (resource.isEmpty()) continue;
            try (var reader = resource.get().openAsReader()) {
                var raw = ClientAssetsManager.GSON.fromJson(reader, RawAnimationStructure.class);
                output.put(id, new AnimationStructure(raw));
            } catch (JsonParseException | IOException | IllegalArgumentException error) {
                Destiny2Mod.LOGGER.warn("Failed to read gltf animation file: {}", file, error);
            }
        }
        return Map.copyOf(output);
    }

    void apply(Map<ResourceLocation, AnimationStructure> prepared, ResourceManager resources, ProfilerFiller profiler) {
        dataMap = prepared;
    }

    public AnimationStructure getGltfAnimation(ResourceLocation id) {
        return this.dataMap.get(id);
    }
}
