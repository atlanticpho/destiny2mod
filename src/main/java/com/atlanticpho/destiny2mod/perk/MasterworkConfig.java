package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * 大师杰作配置（W5.1）：加载 data/destiny2mod/masterwork_targets.json。
 * <ul>
 *   <li>{@code kills_per_tier}：阶内门槛（首版 100/阶，GDD §6 待平衡）。</li>
 *   <li>{@code max_tier}：十阶封顶。</li>
 *   <li>{@code entities}：全局生物权重；枪械池内 {@code masterwork_overrides} 优先（见
 *       {@link WeaponPerkRegistry#masterworkWeight}）。</li>
 * </ul>
 */
public final class MasterworkConfig {
    private static final String PATH = "/data/destiny2mod/masterwork_targets.json";
    private static final int DEFAULT_KILLS_PER_TIER = 100;
    private static final int DEFAULT_MAX_TIER = 10;
    private static final int DEFAULT_WEIGHT = 1;

    private record Config(int kills, int maxTier, int weight, Map<ResourceLocation, Integer> weights) {}
    private static final Config DEFAULT = new Config(DEFAULT_KILLS_PER_TIER, DEFAULT_MAX_TIER, DEFAULT_WEIGHT, Map.of());
    private static volatile Config current = DEFAULT;

    private MasterworkConfig() {
    }

    public static void load() {
        var weights = new HashMap<ResourceLocation, Integer>();
        try (InputStream in = MasterworkConfig.class.getResourceAsStream(PATH)) {
            if (in == null) {
                Destiny2Mod.LOGGER.warn("未找到 masterwork_targets.json，大师杰作使用内置默认值");
                current = DEFAULT;
                return;
            }
            var root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            if (root.has("entities")) {
                JsonObject entities = root.getAsJsonObject("entities");
                entities.entrySet().forEach(e -> {
                    ResourceLocation id = ResourceLocation.tryParse(e.getKey());
                    if (id == null) {
                        return;
                    }
                    int w = e.getValue().isJsonPrimitive() ? e.getValue().getAsInt() : DEFAULT_WEIGHT;
                    weights.put(id, Math.max(0, w));
                });
            }
            current = new Config(
                    root.has("kills_per_tier") ? Math.max(1, root.get("kills_per_tier").getAsInt()) : DEFAULT_KILLS_PER_TIER,
                    root.has("max_tier") ? Math.max(1, root.get("max_tier").getAsInt()) : DEFAULT_MAX_TIER,
                    root.has("default_weight") ? Math.max(0, root.get("default_weight").getAsInt()) : DEFAULT_WEIGHT,
                    Map.copyOf(weights));
            Destiny2Mod.LOGGER.info("大师杰作配置已加载：{} 个生物权重，{} 击杀/阶", weights.size(), killsPerTier());
        } catch (Exception ex) {
            Destiny2Mod.LOGGER.error("加载 masterwork_targets.json 失败", ex);
        }
    }

    /** 阶内门槛（加权击杀）。 */
    public static int killsPerTier() {
        return current.kills();
    }

    /** 十阶封顶。 */
    public static int maxTier() {
        return current.maxTier();
    }

    /** 未在表中列出的生物默认权重。 */
    public static int defaultWeight() {
        return current.weight();
    }

    /** 全局表内该生物的权重（未命中返回 {@link #defaultWeight()}）。 */
    public static int globalWeight(ResourceLocation entityId) {
        if (entityId == null) {
            return defaultWeight();
        }
        var config = current;
        return config.weights().getOrDefault(entityId, config.weight());
    }

    /** 全局表内该生物的权重（按实体实例取 id）。 */
    public static int globalWeight(LivingEntity entity) {
        if (entity == null) {
            return defaultWeight();
        }
        EntityType<?> type = entity.getType();
        ResourceLocation id = type == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(type);
        return globalWeight(id);
    }
}
