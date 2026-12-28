package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.JsonParseException;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.data.gson.AnimationSerializing;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * 与 TACZ com.tacz.guns.compat.playeranimator.animation.PlayerAnimatorAssetManager 一致（1.21.1 适配）。
 */
public class PlayerAnimatorAssetManager extends SimplePreparableReloadListener<Map<ResourceLocation, HashMap<String, KeyframeAnimation>>> {
    private static PlayerAnimatorAssetManager INSTANCE;
    private final FileToIdConverter filetoidconverter;
    private volatile Map<ResourceLocation, HashMap<String, KeyframeAnimation>> animations;

    public PlayerAnimatorAssetManager() {
        this.filetoidconverter = FileToIdConverter.json("player_animator");
        this.animations = new HashMap<>();
    }

    public static PlayerAnimatorAssetManager get() {
        if (INSTANCE == null) {
            INSTANCE = new PlayerAnimatorAssetManager();
        }
        return INSTANCE;
    }

    void putAnimation(ResourceLocation id, InputStream stream) throws IOException {
        var file = decode(AnimationSerializing.deserializeAnimation(stream));
        this.animations.computeIfAbsent(id, k -> new HashMap<>()).putAll(file);
    }

    private static HashMap<String, KeyframeAnimation> decode(List<KeyframeAnimation> list) {
        var file = new HashMap<String, KeyframeAnimation>();
        for (KeyframeAnimation animation : list) {
            Object name = animation.extraData.get("name");
            if (name instanceof String) {
                String key = PlayerAnimationRegistry.serializeTextToString((String) name).toLowerCase(Locale.ENGLISH);
                file.put(key, animation);
            }
        }
        return file;
    }

    Optional<KeyframeAnimation> getAnimations(ResourceLocation id, String animationName) {
        HashMap<String, KeyframeAnimation> map = this.animations.get(id);
        if (map == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(map.get(animationName));
    }

    public boolean containsKey(ResourceLocation id) {
        return this.animations.containsKey(id);
    }

    public void clearAll() {
        this.animations.clear();
    }

    @Override
    protected Map<ResourceLocation, HashMap<String, KeyframeAnimation>> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, HashMap<String, KeyframeAnimation>> result = new HashMap<>();
        for (Map.Entry<ResourceLocation, Resource> entry : this.filetoidconverter.listMatchingResources(resourceManager).entrySet()) {
            ResourceLocation id = this.filetoidconverter.fileToId(entry.getKey());
            try (BufferedReader reader = entry.getValue().openAsReader()) {
                var file = decode(AnimationSerializing.deserializeAnimation(reader));
                if (!file.isEmpty()) result.put(id, file);
            } catch (IllegalArgumentException | IOException | JsonParseException e) {
                Destiny2Mod.LOGGER.warn("Failed to player animation file: {}, entry: {}", entry.getKey(), entry.getValue(), e);
            }
        }
        return result;
    }

    @Override
    protected void apply(Map<ResourceLocation, HashMap<String, KeyframeAnimation>> loaded, ResourceManager resourceManager, ProfilerFiller profiler) {
        this.animations = loaded;
    }
}
