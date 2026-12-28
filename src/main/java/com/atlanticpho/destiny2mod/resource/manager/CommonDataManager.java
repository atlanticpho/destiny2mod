package com.atlanticpho.destiny2mod.resource.manager;

import com.atlanticpho.destiny2mod.resource.network.DataType;
import com.google.gson.Gson;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

public class CommonDataManager<T> extends JsonDataManager<T> implements INetworkCacheReloadListener {
    private final DataType type;
    private final boolean network;

    public CommonDataManager(DataType type, Class<T> dataClass, Gson pGson, String directory, String marker) {
        this(type, dataClass, pGson, directory, marker, true);
    }

    public CommonDataManager(DataType type, Class<T> dataClass, Gson gson, String directory, String marker, boolean network) {
        super(dataClass, gson, directory, marker);
        this.type = type;
        this.network = network;
    }

    public CommonDataManager(DataType type, Class<T> dataClass, Gson pGson, FileToIdConverter fileToIdConverter, String marker) {
        super(dataClass, pGson, fileToIdConverter, marker);
        this.type = type;
        this.network = true;
    }

    @Override
    public void loadUnpublished(ResourceManager manager, ProfilerFiller profiler) {
        apply(prepare(manager, profiler), manager, profiler);
    }

    @Override
    protected boolean exportNetwork() { return network; }

    public void clear() {
        current = new Generation<>(Map.of(), Map.of());
    }

    @Override
    public Map<ResourceLocation, String> getNetworkCache() {
        return current.network();
    }

    @Override
    public DataType getType() {
        return this.type;
    }
}
