package com.atlanticpho.destiny2mod.resource;

import com.atlanticpho.destiny2mod.resource.index.CommonAmmoIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonAttachmentIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonBlockIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.manager.AttachmentsTagManager;
import com.atlanticpho.destiny2mod.resource.manager.CommonDataManager;
import com.atlanticpho.destiny2mod.resource.manager.INetworkCacheReloadListener;
import com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache;
import com.atlanticpho.destiny2mod.resource.network.DataType;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData;
import com.atlanticpho.destiny2mod.resource.pojo.data.block.BlockData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.ExtraDamage;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Ignite;
import com.atlanticpho.destiny2mod.resource.serialize.CommonAmmoIndexSerializer;
import com.atlanticpho.destiny2mod.resource.serialize.CommonAttachmentIndexSerializer;
import com.atlanticpho.destiny2mod.resource.serialize.CommonBlockIndexSerializer;
import com.atlanticpho.destiny2mod.resource.serialize.CommonGunIndexSerializer;
import com.atlanticpho.destiny2mod.resource.serialize.DistanceDamagePairSerializer;
import com.atlanticpho.destiny2mod.resource.serialize.IgniteSerializer;
import com.atlanticpho.destiny2mod.resource.serialize.PairSerializer;
import com.atlanticpho.destiny2mod.resource.serialize.Vec3Serializer;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;

/**
 * 与 TACZ com.tacz.guns.resource.CommonAssetsManager 一致。
 * 裁剪：Lua 脚本系统（按用户决定转 Java 实现）、配方系统（GunSmithTableRecipe）、
 * 网络同步（ServerMessageSyncGunPack/CommonNetworkCache）、Forge 事件订阅（改由本 mod 主类手动调用）。
 */
public class CommonAssetsManager implements ICommonResourceProvider {
    private record PreparedServerAssets(CommonAssetsManager assets, Runnable commitPerks) {}
    // RecipeManager and its reload-listener parents retain Object identity equality.
    // Values never retain their weak recipe key before commit.
    private static final Map<RecipeManager, PreparedServerAssets> preparedServerAssets = new java.util.WeakHashMap<>();
    private static volatile CommonAssetsManager serverInstance;
    private static volatile CommonAssetsManager clientInstance;
    private static volatile boolean clientNetworkActive;
    public static final Gson GSON = createGson(CommonAssetsManager::get).create();
    private RecipeManager committedRecipes;
    private final boolean network;
    private volatile Tables tables;

    public CommonAssetsManager() { this(true); }

    private CommonAssetsManager(boolean network) {
        this.network = network;
        this.tables = new Tables(network);
    }

    public static CommonAssetsManager localClient() { return new CommonAssetsManager(false); }

    public static CommonAssetsManager prepareClient(ResourceManager manager, ProfilerFiller profiler) {
        var candidate = localClient();
        candidate.tables.load(manager, profiler);
        return candidate;
    }

    public void reloadAndRegister(Consumer<PreparableReloadListener> register) {
        register.accept(new SimplePreparableReloadListener<Tables>() {
            @Override protected Tables prepare(ResourceManager manager, ProfilerFiller profiler) {
                Tables candidate = new Tables(network);
                candidate.load(manager, profiler);
                return candidate;
            }

            @Override protected void apply(Tables prepared, ResourceManager manager, ProfilerFiller profiler) {
                tables = prepared;
            }
        });
    }

    public Map<DataType, Map<ResourceLocation, String>> getNetworkCache() { return tables.getNetworkCache(); }
    public GunData getGunData(ResourceLocation id) { return tables.getGunData(id); }
    public AttachmentData getAttachmentData(ResourceLocation id) { return tables.getAttachmentData(id); }
    public BlockData getBlockData(ResourceLocation id) { return tables.getBlockData(id); }
    public CommonGunIndex getGunIndex(ResourceLocation gunId) { return tables.getGunIndex(gunId); }
    public Set<Map.Entry<ResourceLocation, CommonGunIndex>> getAllGuns() { return tables.getAllGuns(); }
    public CommonAmmoIndex getAmmoIndex(ResourceLocation ammoId) { return tables.getAmmoIndex(ammoId); }
    public Set<Map.Entry<ResourceLocation, CommonAmmoIndex>> getAllAmmos() { return tables.getAllAmmos(); }
    public CommonAttachmentIndex getAttachmentIndex(ResourceLocation attachmentId) { return tables.getAttachmentIndex(attachmentId); }
    public Set<Map.Entry<ResourceLocation, CommonAttachmentIndex>> getAllAttachments() { return tables.getAllAttachments(); }
    public CommonBlockIndex getBlockIndex(ResourceLocation blockId) { return tables.getBlockIndex(blockId); }
    public Set<Map.Entry<ResourceLocation, CommonBlockIndex>> getAllBlocks() { return tables.getAllBlocks(); }
    public Set<String> getAllowAttachmentTags(ResourceLocation gunId) { return tables.getAllowAttachmentTags(gunId); }
    public Set<String> getAttachmentTags(ResourceLocation tagId) { return tables.getAttachmentTags(tagId); }

    // Index adapters resolve raw data through their own candidate, never the
    // currently published tables. No cross-listener waits or partial publication.
    private static final class Tables implements ICommonResourceProvider {
        private final Gson gson = gsonFor(this);
        private final List<INetworkCacheReloadListener> listeners = new ArrayList<>();
        private final CommonDataManager<GunData> gunData;
        private final CommonDataManager<AttachmentData> attachmentData;
        private final CommonDataManager<BlockData> blockData;
        private final CommonDataManager<CommonAmmoIndex> ammoIndex;
        private final CommonDataManager<CommonGunIndex> gunIndex;
        private final CommonDataManager<CommonAttachmentIndex> attachmentIndex;
        private final CommonDataManager<CommonBlockIndex> blockIndex;
        private final AttachmentsTagManager attachmentsTagManager;

        Tables(boolean network) {
            this.gunData = this.register(new CommonDataManager<>(DataType.GUN_DATA, GunData.class, gson, "data/guns", "GunDataLoader", network));
            this.attachmentData = this.register(new CommonDataManager<>(DataType.ATTACHMENT_DATA, AttachmentData.class, gson, "data/attachments", "AttachmentDataLoader", network));
            this.blockData = this.register(new CommonDataManager<>(DataType.BLOCK_DATA, BlockData.class, gson, "data/blocks", "BlockDataLoader", network));
            this.ammoIndex = this.register(new CommonDataManager<>(DataType.AMMO_INDEX, CommonAmmoIndex.class, gson, "index/ammo", "AmmoIndexLoader", network));
            this.gunIndex = this.register(new CommonDataManager<>(DataType.GUN_INDEX, CommonGunIndex.class, gson, "index/guns", "GunIndexLoader", network));
            this.attachmentIndex = this.register(new CommonDataManager<>(DataType.ATTACHMENT_INDEX, CommonAttachmentIndex.class, gson, "index/attachments", "AttachmentIndexLoader", network));
            this.blockIndex = this.register(new CommonDataManager<>(DataType.BLOCK_INDEX, CommonBlockIndex.class, gson, "index/blocks", "BlockIndexLoader", network));
            this.attachmentsTagManager = this.register(new AttachmentsTagManager(network));

        }

        void load(ResourceManager manager, ProfilerFiller profiler) {
            // Registration order guarantees data precedes the indexes that consume it.
            for (var listener : listeners) listener.loadUnpublished(manager, profiler);
        }

        private <T extends INetworkCacheReloadListener> T register(T listener) {
            this.listeners.add(listener);
            return listener;
        }

        public Map<DataType, Map<ResourceLocation, String>> getNetworkCache() {
            com.google.common.collect.ImmutableMap.Builder<DataType, Map<ResourceLocation, String>> builder = com.google.common.collect.ImmutableMap.builder();
            for (INetworkCacheReloadListener listener : this.listeners) {
                builder.put(listener.getType(), listener.getNetworkCache());
            }
            return builder.build();
        }

        @Nullable
        public GunData getGunData(ResourceLocation id) {
            return this.gunData.getData(id);
        }

        @Nullable
        public AttachmentData getAttachmentData(ResourceLocation id) {
            return this.attachmentData.getData(id);
        }

        @Nullable
        public BlockData getBlockData(ResourceLocation id) {
            return this.blockData.getData(id);
        }

        @Nullable
        public CommonGunIndex getGunIndex(ResourceLocation gunId) {
            CommonGunIndex result = this.gunIndex.getData(gunId);
            if (result == null) {
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[GunIndex] miss id={}", gunId);
            }
            return result;
        }

        @Override
        public Set<Map.Entry<ResourceLocation, CommonGunIndex>> getAllGuns() {
            return this.gunIndex.getAllData().entrySet();
        }

        @Nullable
        public CommonAmmoIndex getAmmoIndex(ResourceLocation ammoId) {
            return this.ammoIndex.getData(ammoId);
        }

        @Override
        public Set<Map.Entry<ResourceLocation, CommonAmmoIndex>> getAllAmmos() {
            return this.ammoIndex.getAllData().entrySet();
        }

        @Nullable
        public CommonAttachmentIndex getAttachmentIndex(ResourceLocation attachmentId) {
            return this.attachmentIndex.getData(attachmentId);
        }

        @Override
        public Set<Map.Entry<ResourceLocation, CommonAttachmentIndex>> getAllAttachments() {
            return this.attachmentIndex.getAllData().entrySet();
        }

        @Nullable
        public CommonBlockIndex getBlockIndex(ResourceLocation blockId) {
            return this.blockIndex.getData(blockId);
        }

        @Override
        public Set<Map.Entry<ResourceLocation, CommonBlockIndex>> getAllBlocks() {
            return this.blockIndex.getAllData().entrySet();
        }

        @Override
        @Nullable
        public Set<String> getAllowAttachmentTags(ResourceLocation gunId) {
            return this.attachmentsTagManager.getAllowAttachmentTags(gunId);
        }

        @Override
        @Nullable
        public Set<String> getAttachmentTags(ResourceLocation tagId) {
            return this.attachmentsTagManager.getAttachmentTags(tagId);
        }
    }

    @Nullable
    public static CommonAssetsManager getServerInstance() {
        return serverInstance;
    }

    /** Gameplay reads use their logical endpoint; reload parsers bind their owner explicitly. */
    public static ICommonResourceProvider get() {
        if (net.neoforged.fml.util.thread.EffectiveSide.get().isServer()) {
            return java.util.Objects.requireNonNull(serverInstance, "Server assets are not registered");
        }
        return clientResources();
    }

    public static synchronized void stageServerAssets(RecipeManager recipes, CommonAssetsManager assets, Runnable commitPerks) {
        preparedServerAssets.put(java.util.Objects.requireNonNull(recipes), new PreparedServerAssets(
            java.util.Objects.requireNonNull(assets), java.util.Objects.requireNonNull(commitPerks)));
    }

    /** Called after vanilla has selected these actual resources, including initial server startup. */
    public static CommonAssetsManager commitServerResources(MinecraftServer server) {
        return commitServerRecipes(server.getRecipeManager());
    }

    private static synchronized CommonAssetsManager commitServerRecipes(RecipeManager recipes) {
        var prepared = preparedServerAssets.remove(recipes);
        if (prepared == null) {
            var active = serverInstance;
            if (active != null && active.committedRecipes == recipes) return active;
            throw new IllegalStateException("No prepared common assets for the server's selected recipe manager");
        }
        prepared.commitPerks().run();
        var committed = prepared.assets();
        committed.committedRecipes = recipes;
        serverInstance = committed;
        return committed;
    }

    public static void setClientInstance(CommonAssetsManager instance) {
        clientInstance = instance;
    }

    public static ICommonResourceProvider clientLocal() {
        return clientInstance == null ? CommonNetworkCache.INSTANCE.snapshot() : clientInstance;
    }

    public static ICommonResourceProvider clientResources() {
        return clientNetworkActive ? CommonNetworkCache.INSTANCE.snapshot() : clientLocal();
    }

    public static void activateClientNetworkCache() {
        clientNetworkActive = true;
    }

    public static void clearClientNetworkCache() {
        clientNetworkActive = false;
        CommonNetworkCache.INSTANCE.clear();
    }

    public static synchronized void onServerStopped() {
        preparedServerAssets.clear();
        serverInstance = null;
    }

    public static void reloadAllPack() {
        MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        PackRepository packrepository = server.getPackRepository();
        packrepository.reload();
        java.util.Collection<String> collection = packrepository.getSelectedIds();
        server.reloadResources(collection);
    }

    /** Index deserialization must resolve raw data from this exact reload/cache owner. */
    public static Gson gsonFor(ICommonResourceProvider provider) {
        return createGson(() -> provider).create();
    }

    /** The server exports source JSON, including fractional values in integral fields.
     * Only these scalar tokens need JsonPrimitive's numeric conversion (notably rpm).
     * Index POJOs bind directly to the receiving owner after their data is decoded. */
    public static Gson networkGson() {
        com.google.gson.JsonDeserializer<Integer> integer = (value, type, context) -> value.getAsInt();
        com.google.gson.JsonDeserializer<Long> longValue = (value, type, context) -> value.getAsLong();
        return dataGson()
                .registerTypeAdapter(int.class, integer)
                .registerTypeAdapter(Integer.class, integer)
                .registerTypeAdapter(long.class, longValue)
                .registerTypeAdapter(Long.class, longValue)
                .create();
    }

    private static GsonBuilder dataGson() {
        return new GsonBuilder()
                .setLenient()
                .registerTypeAdapterFactory(new com.atlanticpho.destiny2mod.util.CaseInsensitiveEnumTypeAdapterFactory())
                .registerTypeAdapterFactory(new com.atlanticpho.destiny2mod.resource.serialize.GunDataTypeAdapterFactory())
                .registerTypeAdapter(ResourceLocation.class, new ResourceLocation.Serializer())
                .registerTypeAdapter(Pair.class, new PairSerializer())
                .registerTypeAdapter(ExtraDamage.DistanceDamagePair.class, new DistanceDamagePairSerializer())
                .registerTypeAdapter(Vec3.class, new Vec3Serializer())
                .registerTypeAdapter(Ignite.class, new IgniteSerializer());
    }

    private static GsonBuilder createGson(Supplier<ICommonResourceProvider> provider) {
        return dataGson()
                .registerTypeAdapter(CommonGunIndex.class, new CommonGunIndexSerializer(provider))
                .registerTypeAdapter(CommonAmmoIndex.class, new CommonAmmoIndexSerializer())
                .registerTypeAdapter(CommonAttachmentIndex.class, new CommonAttachmentIndexSerializer(provider))
                .registerTypeAdapter(CommonBlockIndex.class, new CommonBlockIndexSerializer(provider));
    }
}
