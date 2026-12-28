package com.atlanticpho.destiny2mod.resource.manager;

import com.atlanticpho.destiny2mod.resource.network.DataType;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

public interface INetworkCacheReloadListener extends PreparableReloadListener {
    /** Only used while constructing a private common resource generation. */
    void loadUnpublished(ResourceManager manager, ProfilerFiller profiler);
    Map<ResourceLocation, String> getNetworkCache();

    DataType getType();
}
