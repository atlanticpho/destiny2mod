package com.atlanticpho.destiny2mod.resource.network;

import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import com.atlanticpho.destiny2mod.resource.index.CommonAmmoIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonAttachmentIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonBlockIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData;
import com.atlanticpho.destiny2mod.resource.pojo.data.block.BlockData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.atlanticpho.destiny2mod.resource.pojo.GunIndexPOJO;
import com.atlanticpho.destiny2mod.resource.pojo.AttachmentIndexPOJO;
import com.atlanticpho.destiny2mod.resource.pojo.BlockIndexPOJO;
import com.atlanticpho.destiny2mod.resource.pojo.AmmoIndexPOJO;
import com.google.gson.reflect.TypeToken;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** Server resources, decoded independently of the published generation. */
public enum CommonNetworkCache implements ICommonResourceProvider {
    INSTANCE;

    private volatile Prepared current = Prepared.empty();
    private static final Prepared EMPTY = INSTANCE.current;

    /** Only the compiler can populate this owner; publication exposes read-only maps. */
    public static final class Prepared implements ICommonResourceProvider {
        private Map<ResourceLocation, GunData> gunData = new HashMap<>();
        private Map<ResourceLocation, AttachmentData> attachmentData = new HashMap<>();
        private Map<ResourceLocation, BlockData> blockData = new HashMap<>();
        private Map<ResourceLocation, CommonGunIndex> gunIndex = new HashMap<>();
        private Map<ResourceLocation, CommonAmmoIndex> ammoIndex = new HashMap<>();
        private Map<ResourceLocation, CommonAttachmentIndex> attachmentIndex = new HashMap<>();
        private Map<ResourceLocation, CommonBlockIndex> blockIndex = new HashMap<>();
        private Map<ResourceLocation, Set<String>> attachmentTags = new HashMap<>();
        private Map<ResourceLocation, Set<String>> allowAttachmentTags = new HashMap<>();

        private Prepared() {}
        private static Prepared empty() {
            Prepared empty = new Prepared();
            empty.freeze();
            return empty;
        }
        private void freeze() {
            gunData = Map.copyOf(gunData);
            attachmentData = Map.copyOf(attachmentData);
            blockData = Map.copyOf(blockData);
            gunIndex = Map.copyOf(gunIndex);
            ammoIndex = Map.copyOf(ammoIndex);
            attachmentIndex = Map.copyOf(attachmentIndex);
            blockIndex = Map.copyOf(blockIndex);
            attachmentTags.replaceAll((id, tags) -> Set.copyOf(tags));
            allowAttachmentTags.replaceAll((id, tags) -> com.atlanticpho.destiny2mod.util.AllowAttachmentTagMatcher.expand(tags, attachmentTags));
            attachmentTags = Map.copyOf(attachmentTags);
            allowAttachmentTags = Map.copyOf(allowAttachmentTags);
        }
        private void load(Gson gson, DataType type, Map<ResourceLocation, String> documents) {
            for (var entry : documents.entrySet()) {
                var id = entry.getKey();
                String json = entry.getValue();
                try {
                    switch (type) {
                        case GUN_DATA -> gunData.put(id, decode(gson, json, GunData.class));
                        case ATTACHMENT_DATA -> attachmentData.put(id, decode(gson, json, AttachmentData.class));
                        case BLOCK_DATA -> blockData.put(id, decode(gson, json, BlockData.class));
                        case GUN_INDEX -> gunIndex.put(id, CommonGunIndex.getInstance(decode(gson, json, GunIndexPOJO.class), this));
                        case AMMO_INDEX -> ammoIndex.put(id, CommonAmmoIndex.getInstance(decode(gson, json, AmmoIndexPOJO.class)));
                        case ATTACHMENT_INDEX -> attachmentIndex.put(id, CommonAttachmentIndex.getInstance(decode(gson, json, AttachmentIndexPOJO.class), this));
                        case BLOCK_INDEX -> blockIndex.put(id, CommonBlockIndex.getInstance(decode(gson, json, BlockIndexPOJO.class), this));
                        case ATTACHMENT_TAGS -> tags(gson, id, json, false);
                        case ALLOW_ATTACHMENT_TAGS -> tags(gson, id, json, true);
                        // These existing wire groups have no consumer here.
                        // Preserve their protocol compatibility independently
                        // of the resource types this owner actually compiles.
                        case RECIPES, RECIPE_FILTER -> {}
                    }
                } catch (IllegalArgumentException | JsonParseException error) {
                    throw new JsonParseException("Invalid network " + type + " resource " + id, error);
                }
            }
        }
        private static <T> T decode(Gson gson, String json, Class<T> type) {
            T decoded = gson.fromJson(json, type);
            if (decoded == null) throw new JsonParseException("Resource must contain " + type.getSimpleName());
            return decoded;
        }
        private static final TypeToken<List<String>> TAGS = new TypeToken<>() {};
        private void tags(Gson gson, ResourceLocation id, String json, boolean allow) {
            List<String> values = gson.fromJson(json, TAGS.getType());
            if (values == null) throw new JsonParseException("Attachment tags must be an array");
            String prefix = "allow_attachments/";
            if (id.getPath().startsWith(prefix)) {
                id = id.withPath(id.getPath().substring(prefix.length()));
                allow = true;
            }
            (allow ? allowAttachmentTags : attachmentTags).computeIfAbsent(id, key -> new HashSet<>()).addAll(values);
        }
        @Override public GunData getGunData(ResourceLocation id) { return gunData.get(id); }
        @Override public AttachmentData getAttachmentData(ResourceLocation id) { return attachmentData.get(id); }
        @Override public BlockData getBlockData(ResourceLocation id) { return blockData.get(id); }
        @Override public CommonGunIndex getGunIndex(ResourceLocation id) { return gunIndex.get(id); }
        @Override public CommonAmmoIndex getAmmoIndex(ResourceLocation id) { return ammoIndex.get(id); }
        @Override public CommonAttachmentIndex getAttachmentIndex(ResourceLocation id) { return attachmentIndex.get(id); }
        @Override public CommonBlockIndex getBlockIndex(ResourceLocation id) { return blockIndex.get(id); }
        @Override public Set<Map.Entry<ResourceLocation, CommonGunIndex>> getAllGuns() { return gunIndex.entrySet(); }
        @Override public Set<Map.Entry<ResourceLocation, CommonAmmoIndex>> getAllAmmos() { return ammoIndex.entrySet(); }
        @Override public Set<Map.Entry<ResourceLocation, CommonAttachmentIndex>> getAllAttachments() { return attachmentIndex.entrySet(); }
        @Override public Set<Map.Entry<ResourceLocation, CommonBlockIndex>> getAllBlocks() { return blockIndex.entrySet(); }
        @Override public Set<String> getAllowAttachmentTags(ResourceLocation id) { return allowAttachmentTags.get(id); }
        @Override public Set<String> getAttachmentTags(ResourceLocation id) { return attachmentTags.get(id); }
    }

    public static Prepared prepare(Map<DataType, Map<ResourceLocation, String>> cache) {
        Prepared prepared = new Prepared();
        Gson gson = CommonAssetsManager.networkGson();
        // Indices resolve only after all raw data and tags belong to this generation.
        for (var group : cache.entrySet()) if (!isIndex(group.getKey())) prepared.load(gson, group.getKey(), group.getValue());
        for (var group : cache.entrySet()) if (isIndex(group.getKey())) prepared.load(gson, group.getKey(), group.getValue());
        prepared.freeze();
        return prepared;
    }
    private static boolean isIndex(DataType type) {
        return switch (type) {
            case GUN_INDEX, AMMO_INDEX, ATTACHMENT_INDEX, BLOCK_INDEX -> true;
            case GUN_DATA, ATTACHMENT_DATA, BLOCK_DATA, ATTACHMENT_TAGS, ALLOW_ATTACHMENT_TAGS, RECIPES, RECIPE_FILTER -> false;
        };
    }
    public Prepared snapshot() { return current; }
    private long revision;
    public synchronized long reserve(){return ++revision;}
    public synchronized boolean accepts(long ticket){return revision==ticket;}
    public synchronized boolean publish(long ticket,Prepared prepared){
        if(ticket!=revision)return false;
        current=prepared;
        return true;
    }
    public synchronized void clear(){++revision;current=EMPTY;}
    public void fromNetwork(Map<DataType, Map<ResourceLocation, String>> cache){
        long ticket=reserve();
        publish(ticket,prepare(cache));
    }

    @Override public GunData getGunData(ResourceLocation id) { return current.getGunData(id); }
    @Override public AttachmentData getAttachmentData(ResourceLocation id) { return current.getAttachmentData(id); }
    @Override public BlockData getBlockData(ResourceLocation id) { return current.getBlockData(id); }
    @Override public CommonGunIndex getGunIndex(ResourceLocation id) { return current.getGunIndex(id); }
    @Override public CommonAmmoIndex getAmmoIndex(ResourceLocation id) { return current.getAmmoIndex(id); }
    @Override public CommonAttachmentIndex getAttachmentIndex(ResourceLocation id) { return current.getAttachmentIndex(id); }
    @Override public CommonBlockIndex getBlockIndex(ResourceLocation id) { return current.getBlockIndex(id); }
    @Override public Set<Map.Entry<ResourceLocation, CommonGunIndex>> getAllGuns() { return current.getAllGuns(); }
    @Override public Set<Map.Entry<ResourceLocation, CommonAmmoIndex>> getAllAmmos() { return current.getAllAmmos(); }
    @Override public Set<Map.Entry<ResourceLocation, CommonAttachmentIndex>> getAllAttachments() { return current.getAllAttachments(); }
    @Override public Set<Map.Entry<ResourceLocation, CommonBlockIndex>> getAllBlocks() { return current.getAllBlocks(); }
    @Override public Set<String> getAllowAttachmentTags(ResourceLocation id) { return current.getAllowAttachmentTags(id); }
    @Override public Set<String> getAttachmentTags(ResourceLocation id) { return current.getAttachmentTags(id); }
}
