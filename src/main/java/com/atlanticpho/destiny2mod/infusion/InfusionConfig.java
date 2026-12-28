package com.atlanticpho.destiny2mod.infusion;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * 灌注系统配置加载器（整合设计方案 Phase 4）。
 * 所有数值从 data/destiny2mod/infusion_config.json 读取（[PLACEHOLDER] 待平衡）。
 */
public final class InfusionConfig {
    private record Cost(Item item,int count,int xp) {}
    private static volatile Cost cost = new Cost(Items.EMERALD,10,10);

    private InfusionConfig() {}

    public static void load() {
        try (InputStream in = InfusionConfig.class.getResourceAsStream("/data/destiny2mod/infusion_config.json")) {
            if (in == null) {
                Destiny2Mod.LOGGER.error("未找到 infusion_config.json，将使用内置默认配置");
                return;
            }
            var root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            Item material = root.has("material_item")
                ? BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(root.get("material_item").getAsString())).orElseThrow()
                : Items.EMERALD;
            cost = new Cost(material, root.has("material_count") ? Math.max(0,root.get("material_count").getAsBigDecimal().intValueExact()) : 10,
                root.has("xp_cost") ? Math.max(0,root.get("xp_cost").getAsBigDecimal().intValueExact()) : 10);
            Destiny2Mod.LOGGER.info("灌注配置 infusion_config.json 已加载");
        } catch (Exception ex) {
            Destiny2Mod.LOGGER.error("加载 infusion_config.json 失败", ex);
        }
    }

    /** 灌注消耗的材料物品（默认绿宝石）。 */
    public static Item materialItem() { return cost.item; }
    public static int materialCount() { return cost.count; }
    public static int xpCost() { return cost.xp; }
}
