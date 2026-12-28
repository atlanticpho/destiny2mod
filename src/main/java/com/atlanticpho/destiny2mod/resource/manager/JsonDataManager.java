package com.atlanticpho.destiny2mod.resource.manager;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import java.util.HashMap;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jetbrains.annotations.NotNull;

/** Publishes one fully decoded resource generation after a successful reload. */
public class JsonDataManager<T> extends SimplePreparableReloadListener<JsonDataManager.Generation<T>> {
    public record Generation<T>(Map<ResourceLocation,T> data, Map<ResourceLocation,String> network) {
        public Generation {
            data = Map.copyOf(data);
            network = Map.copyOf(network);
        }
    }
    protected volatile Generation<T> current = new Generation<>(Map.of(), Map.of());
    private final Gson gson;
    private final Class<T> dataClass;
    private final Marker marker;
    private final FileToIdConverter fileToIdConverter;

    public JsonDataManager(Class<T> dataClass, Gson pGson, String directory, String marker) {
        this(dataClass, pGson, FileToIdConverter.json(directory), marker);
    }

    public JsonDataManager(Class<T> dataClass, Gson pGson, FileToIdConverter fileToIdConverter, String marker) {
        this.gson = pGson;
        this.dataClass = dataClass;
        this.marker = MarkerManager.getMarker(marker);
        this.fileToIdConverter = fileToIdConverter;
    }

    protected boolean exportNetwork() { return false; }

    // Convert one file at a time. Only typed values and required wire documents
    // cross the preparation barrier. A failed conversion cannot alter current.
    protected final class Builder {
        private final Map<ResourceLocation,T> data = new HashMap<>();
        private final Map<ResourceLocation,String> network = new HashMap<>();

        public void add(ResourceLocation id, JsonElement element) {
            try {
                if (element == null) throw new JsonParseException("Resource must contain JSON");
                // Retain the established tree adapter's numeric conversions, e.g.
                // fractional source RPM in an integer field. Only this file is live.
                T value = gson.fromJson(element, dataClass);
                if (value == null) throw new JsonParseException("Resource must contain " + dataClass.getSimpleName());
                initialize(value);
                data.put(id, value);
                if (exportNetwork()) network.put(id, element.toString());
            } catch (JsonParseException e) {
                throw new JsonParseException("Failed to load data file " + id, e);
            }
        }

        public Generation<T> build() { return new Generation<>(data, network); }
    }

    protected final Builder builder() { return new Builder(); }

    // Displays never publish wire documents. Their adapters read directly from the pack.
    protected final Generation<T> prepareStaticDefinitions(ResourceManager manager) {
        var files=fileToIdConverter.listMatchingResources(manager);
        var values=HashMap.<ResourceLocation,T>newHashMap(files.size());
        for(var entry:files.entrySet()){
            try(var reader=entry.getValue().openAsReader()){
                T value=gson.fromJson(reader,dataClass);
                initialize(value);
                values.put(fileToIdConverter.fileToId(entry.getKey()),value);
            }catch(java.io.IOException | JsonParseException e){
                throw new JsonParseException("Failed to read display file "+entry.getKey(),e);
            }
        }
        return new Generation<>(values,Map.of());
    }

    @NotNull
    @Override
    protected Generation<T> prepare(ResourceManager manager, ProfilerFiller profiler) {
        var result = builder();
        for (var entry : fileToIdConverter.listMatchingResources(manager).entrySet()) {
            try (var reader = entry.getValue().openAsReader()) {
                result.add(fileToIdConverter.fileToId(entry.getKey()), gson.fromJson(reader, JsonElement.class));
            } catch (java.io.IOException | JsonParseException e) {
                throw new JsonParseException("Failed to read resource " + entry.getKey(), e);
            }
        }
        return result.build();
    }

    @Override
    protected void apply(Generation<T> prepared, ResourceManager manager, ProfilerFiller profiler) {
        current = prepared;
        Destiny2Mod.LOGGER.info("[{}] loaded {} entries", marker, prepared.data().size());
    }

    protected void initialize(T value) {}

    public Class<T> getDataClass() {
        return this.dataClass;
    }

    public Marker getMarker() {
        return this.marker;
    }

    public Gson getGson() {
        return this.gson;
    }

    public T getData(ResourceLocation id) {
        return current.data().get(id);
    }

    public Map<ResourceLocation, T> getAllData() {
        return current.data();
    }
}
