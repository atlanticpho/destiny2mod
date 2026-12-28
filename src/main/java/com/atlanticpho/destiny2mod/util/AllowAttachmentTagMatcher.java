package com.atlanticpho.destiny2mod.util;

import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/**
 * 与 TACZ com.tacz.guns.util.AllowAttachmentTagMatcher 一致（1.21.1 适配 CommonAssetsManager）。
 */
public final class AllowAttachmentTagMatcher {
    private static final String TAG_PREFIX = "#";

    public static boolean match(ResourceLocation gunId, ResourceLocation attachmentId) {
        ICommonResourceProvider provider = CommonAssetsManager.get();
        Set<String> allowTags = provider.getAllowAttachmentTags(gunId);
        return allowTags != null && allowTags.contains(key(attachmentId));
    }
    private static String key(ResourceLocation id) {
        return "minecraft".equals(id.getNamespace()) ? id.getPath() : id.toString();
    }
    public static Set<String> expand(Set<String> tags, java.util.Map<ResourceLocation,Set<String>> lookup) {
        var pending = new ArrayDeque<>(tags);
        var visited = new HashSet<ResourceLocation>();
        var result = new HashSet<String>();
        while (!pending.isEmpty()) {
            String tag = pending.removeFirst();
            if (tag.startsWith(TAG_PREFIX)) {
                var id = ResourceLocation.parse(tag.substring(1));
                if (!visited.add(id)) continue;
                var children = lookup.get(id);
                if (children != null) pending.addAll(children);
            } else result.add(key(ResourceLocation.parse(tag)));
        }
        return Set.copyOf(result);
    }
}
