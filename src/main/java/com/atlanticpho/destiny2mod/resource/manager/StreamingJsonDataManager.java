package com.atlanticpho.destiny2mod.resource.manager;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.util.function.Function;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Large client models/animations are decoded once, without a directory of JSON trees. */
public class StreamingJsonDataManager<T> extends SimplePreparableReloadListener<StreamingJsonDataManager.Generation<T>> {
    public record Generation<T>(Map<ResourceLocation,T> entries, java.util.Set<ResourceLocation> packaged) {
        public Generation {
            entries = Map.copyOf(entries);
            packaged = java.util.Set.copyOf(packaged);
        }
    }
    // Models and animations are separate reload listeners; bound their large
    // allocations to one file at a time even when Minecraft prepares in parallel.
    private static final Object PREPARE_LOCK = new Object();
    private volatile Generation<T> current = new Generation<>(Map.of(), java.util.Set.of());
    private final boolean reusable;
    private final Function<Reader,T> decode;
    private final FileToIdConverter converter;
    private final String marker;

    public StreamingJsonDataManager(Class<T> dataClass, Gson gson, FileToIdConverter converter, String marker) {
        this(reader -> gson.fromJson(reader, dataClass), converter, marker, false);
    }

    /** Opt in only for static model data, never for animation/player instances. */
    public static <T> StreamingJsonDataManager<T> staticModels(Class<T> type, Gson gson,
            FileToIdConverter converter, String marker) {
        return staticModels(reader -> gson.fromJson(reader, type), converter, marker);
    }

    public static <T> StreamingJsonDataManager<T> staticModels(Function<Reader,T> decode,
            FileToIdConverter converter, String marker) {
        return new StreamingJsonDataManager<>(decode, converter, marker, true);
    }

    /** Only the decoder result survives preparation. Intermediate trees belong to one file. */
    protected StreamingJsonDataManager(Function<Reader,T> decode, FileToIdConverter converter, String marker) {
        this(decode, converter, marker, false);
    }

    protected StreamingJsonDataManager(Function<Reader,T> decode, FileToIdConverter converter,
            String marker, boolean reusable) {
        this.reusable = reusable;
        this.decode = decode;
        this.converter = converter;
        this.marker = marker;
    }

    /** Immutable models may be reused directly. Animation templates retain
     * their compiled curves but must renew the mutable playback shell. */
    protected T reuseUnchanged(T previous) { return previous; }

    protected T decode(Resource resource,Reader reader) {
        return decode.apply(reader);
    }

    protected Map<ResourceLocation, Resource> discover(ResourceManager manager) {
        return converter.listMatchingResources(manager);
    }

    @Override
    protected Generation<T> prepare(ResourceManager manager, ProfilerFiller profiler) {
        return prepareResources(discover(manager));
    }

    protected final Generation<T> prepareResources(Map<ResourceLocation, Resource> resources) {
        var previous = current;
        int reused = 0;
        var packaged = new java.util.HashSet<ResourceLocation>();
        Map<ResourceLocation, T> result = new LinkedHashMap<>();

        for (var entry : resources.entrySet()) {
            ResourceLocation id = converter.fileToId(entry.getKey());
            var resource = entry.getValue();
            try {
                T decoded;
                if (reusable) {
                    boolean fixed = "mod/destiny2mod".equals(resource.sourcePackId());
                    if (fixed) packaged.add(id);
                    boolean sameArchive = fixed && previous.packaged().contains(id);
                    if(sameArchive){
                        result.put(id,reuseUnchanged(previous.entries().get(id)));
                        reused++;
                        continue;
                    }
                    synchronized(PREPARE_LOCK){
                        try(var reader=resource.openAsReader()){decoded=decode(resource,reader);}
                    }
                } else {
                    try (var reader = resource.openAsReader()) {
                        decoded = decode(resource,reader);
                    }
                }
                if (decoded == null) throw new JsonParseException("Empty resource for " + marker);
                result.put(id, decoded);
            } catch (IOException | JsonParseException error) {
                throw new JsonParseException("Failed streaming resource " + entry.getKey(), error);
            }
        }
        Destiny2Mod.LOGGER.info("[{}] streamed {} resources, reused {} unchanged entries, large-file concurrency=1",
                marker, resources.size(), reused);
        return new Generation<>(result,packaged);
    }

    @Override
    protected void apply(Generation<T> prepared, ResourceManager manager, ProfilerFiller profiler) {
        current = prepared;
        Destiny2Mod.LOGGER.info("[{}] loaded {} streamed entries", marker, prepared.entries().size());
    }

    public T getData(ResourceLocation id) { return current.entries().get(id); }
    public Map<ResourceLocation, T> getAllData() { return current.entries(); }
}
