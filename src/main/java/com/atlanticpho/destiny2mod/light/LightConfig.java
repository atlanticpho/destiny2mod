package com.atlanticpho.destiny2mod.light;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.Rarity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * 光等系统配置加载器。
 * 所有数值从 data/destiny2mod/light_config.json 读取（[PLACEHOLDER] 待平衡）。
 */
public final class LightConfig {
    private record Band(int min, int max, int low, int high) {}
    private record Definition(Integer light_cap_initial, java.util.Map<String,Integer> light_cap_milestones,
                              java.util.Map<String,Integer> vanilla_placeholder_light, java.util.Map<String,Double> rarity_cap_ratio,
                              java.util.List<Band> loot_increment_bands) {}
    private static volatile Definition root;
    private static final Band DEFAULT_BAND = new Band(0, 0, 0, 1);
    private static final Random RANDOM = new Random();

    public static void load() {
        try (InputStream in = LightConfig.class.getResourceAsStream("/data/destiny2mod/light_config.json")) {
            if (in == null) {
                Destiny2Mod.LOGGER.error("未找到 light_config.json，将使用内置默认配置");
                return;
            }
            root = new com.google.gson.Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Definition.class);
            Destiny2Mod.LOGGER.info("光等配置 light_config.json 已加载");
        } catch (Exception ex) {
            Destiny2Mod.LOGGER.error("加载 light_config.json 失败", ex);
        }
    }

    public static Random random() {
        return RANDOM;
    }

    public static int initialCap() {
        var config = root;
        return config == null || config.light_cap_initial == null ? 500 : config.light_cap_initial;
    }

    public static int placeholderLight(Item item) {
        var config = root;
        return config == null || config.vanilla_placeholder_light == null ? 0
                : config.vanilla_placeholder_light.getOrDefault(BuiltInRegistries.ITEM.getKey(item).toString(), 0);
    }

    public static double rarityRatio(Rarity rarity) {
        var config = root;
        if (config != null && config.rarity_cap_ratio != null) {
            var ratio = config.rarity_cap_ratio.get(rarity.getSerializedName());
            if (ratio != null) return ratio;
        }
        return switch (rarity) {
            case COMMON -> 0.6;
            case UNCOMMON -> 0.75;
            case RARE -> 0.85;
            case LEGENDARY, EXOTIC -> 1.0;
        };
    }

    public static int milestoneCap(String name) {
        var config = root;
        if (config != null && config.light_cap_milestones != null) {
            var cap = config.light_cap_milestones.get(name);
            if (cap != null) return cap;
        }
        return switch (name) {
            case "wither" -> 1000;
            case "ender_dragon" -> 1500;
            case "warden" -> 1580;
            default -> 500;
        };
    }

    static long increment(int playerLight) {
        var config = root;
        Band selected = DEFAULT_BAND;
        if (config != null && config.loot_increment_bands != null) {
            for (var band : config.loot_increment_bands) {
                if (playerLight >= band.min && playerLight < band.max) {
                    selected = band;
                    break;
                }
            }
        }
        return RANDOM.nextLong(Math.min(selected.low, selected.high), (long)Math.max(selected.low, selected.high) + 1L);
    }
}
