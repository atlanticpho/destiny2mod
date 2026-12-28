package com.atlanticpho.destiny2mod.client.resource.manager;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.PackInfo;
import com.google.common.collect.Maps;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

/**
 * 按资源命名空间加载枪包信息。
 * 1.21.1 适配：Gson 实例改用 ClientAssetsManager.GSON（TACZ 原用 CommonAssetsManager.GSON，本 mod 不移植服务端资源管理器）。
 */
public class PackInfoManager extends SimplePreparableReloadListener<Map<String, PackInfo>> {
    private static final Marker MARKER = MarkerManager.getMarker("PackInfoLoader");
    private static final String PACK_INFO_NAME = "gunpack_info.json";
    private volatile Map<String, PackInfo> dataMap = Map.of();

    @Override
    protected Map<String, PackInfo> prepare(ResourceManager manager, ProfilerFiller pProfiler) {
        HashMap<String, PackInfo> output = Maps.newHashMap();
        for (String namespaces : manager.getNamespaces()) {
            var rl=manager.getResource(ResourceLocation.fromNamespaceAndPath(namespaces, PACK_INFO_NAME)).orElse(null);
            if(rl==null)continue;
            try (BufferedReader reader = rl.openAsReader()) {
                    PackInfo packInfo = GsonHelper.fromJson(ClientAssetsManager.GSON, reader, PackInfo.class, true);
                    output.put(namespaces, packInfo);
            } catch (JsonParseException | IOException | IllegalArgumentException jsonparseexception) {
                    Destiny2Mod.LOGGER.error("Couldn't parse pack info for namespace '{}' from {}", namespaces, rl, jsonparseexception);
                }

        }
        return output;
    }

    @Override
    protected void apply(Map<String, PackInfo> pObject, ResourceManager pResourceManager, ProfilerFiller pProfiler) {
        this.dataMap=pObject;
    }

    public PackInfo getData(String namespace) {
        return this.dataMap.get(namespace);
    }
}
