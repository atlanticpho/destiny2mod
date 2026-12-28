package com.atlanticpho.destiny2mod.resource.manager;

import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.network.DataType;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * 与 TACZ com.tacz.guns.resource.manager.AttachmentsTagManager 一致（1.21.1 适配）。
 * 数据目录：data/&lt;namespace&gt;/tacz_tags/attachments/*.json（tag 定义，json 为字符串数组）
 * 与 .../allow_attachments/*.json（枪械允许安装的附件 tag）。
 */
public class AttachmentsTagManager extends SimplePreparableReloadListener<AttachmentsTagManager.Generation> implements INetworkCacheReloadListener {
    private static final String ALLOW_ATTACHMENTS_PREFIX = "allow_attachments/";
    private static final int ALLOW_ATTACHMENTS_PREFIX_LENGTH = ALLOW_ATTACHMENTS_PREFIX.length();
    protected record Generation(Map<ResourceLocation, Set<String>> tags,
                              Map<ResourceLocation, Set<String>> allowed,
                              Map<ResourceLocation, String> network) {}
    private volatile Generation generation = new Generation(Map.of(), Map.of(), Map.of());
    private final Gson gson;
    private final FileToIdConverter fileToIdConverter;

    private final boolean sync;
    private static final TypeToken<List<String>> LIST = new TypeToken<>() {};

    public AttachmentsTagManager() { this(true); }

    public AttachmentsTagManager(boolean sync) {
        this.sync=sync;
        this.gson = CommonAssetsManager.GSON;
        this.fileToIdConverter = FileToIdConverter.json("tacz_tags/attachments");
    }

    @Override
    public void loadUnpublished(ResourceManager manager, ProfilerFiller profiler) {
        apply(prepare(manager, profiler), manager, profiler);
    }

    @Override
    protected Generation prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, Set<String>> tags = new HashMap<>(), allowed = new HashMap<>();
        Map<ResourceLocation, String> network = sync ? new HashMap<>() : Map.of();
        for (var entry : fileToIdConverter.listMatchingResourceStacks(resourceManager).entrySet()) {
            ResourceLocation id = fileToIdConverter.fileToId(entry.getKey());
            List<String> parsed = new ArrayList<>();
            for (var resource : entry.getValue()) {
                try (var reader = resource.openAsReader()) {
                    List<String> list = gson.fromJson(reader, LIST.getType());
                    if (list == null) throw new JsonParseException("Attachment tags must be an array");
                    parsed.addAll(list);
                } catch (java.io.IOException | JsonParseException e) {
                    throw new JsonParseException("Failed to load attachment tags " + id, e);
                }
            }
            if (id.getPath().startsWith(ALLOW_ATTACHMENTS_PREFIX)) {
                if (id.getPath().length() > ALLOW_ATTACHMENTS_PREFIX_LENGTH) {
                    ResourceLocation allowId = id.withPath(id.getPath().substring(ALLOW_ATTACHMENTS_PREFIX_LENGTH));
                    allowed.computeIfAbsent(allowId, k -> new HashSet<>()).addAll(parsed);
                }
            } else {
                tags.computeIfAbsent(id, k -> new HashSet<>()).addAll(parsed);
            }
            if (sync) network.put(id, this.gson.toJson(parsed));
        }
        tags.replaceAll((id, values) -> Set.copyOf(values));
        allowed.replaceAll((id, values) -> com.atlanticpho.destiny2mod.util.AllowAttachmentTagMatcher.expand(values, tags));
        return new Generation(Map.copyOf(tags), Map.copyOf(allowed), Map.copyOf(network));
    }

    @Override
    protected void apply(Generation prepared, ResourceManager manager, ProfilerFiller profiler) {
        this.generation = prepared;
    }

    @Override
    public Map<ResourceLocation, String> getNetworkCache() {
        return this.generation.network();
    }

    @Override
    public DataType getType() {
        return DataType.ATTACHMENT_TAGS;
    }

    public Set<String> getAttachmentTags(ResourceLocation tagId) {
        return this.generation.tags().get(tagId);
    }

    public Set<String> getAllowAttachmentTags(ResourceLocation gunId) {
        return this.generation.allowed().get(gunId);
    }
}
