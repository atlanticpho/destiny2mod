package com.atlanticpho.destiny2mod.equipment;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.LightConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * 武器掉落分层（T1-T5）配置加载器。
 * 从 data/destiny2mod/tier_config.json 读取「击杀条件 → Tier 范围」规则：
 * - 规则按数组顺序匹配，命中第一条即生效；
 * - 条件（dimensions / entities / structures）同为 AND，均可选；
 * - 异域武器强制 exotic_tier（默认 5）；命令/创造栏固定 command_tier（默认 5）。
 */
public final class TierDropConfig {
    private record Rules(List<TierRule> rules,int min,int max,int exotic,int command){}
    private static volatile Rules current=new Rules(List.of(),1,3,5,5);

    private TierDropConfig() {
    }

    public static void load() {
        int defaultMin=1,defaultMax=3;
        try (InputStream in = TierDropConfig.class.getResourceAsStream("/data/destiny2mod/tier_config.json")) {
            if (in == null) {
                Destiny2Mod.LOGGER.error("未找到 tier_config.json，沿用当前配置");
                return;
            }
            var root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonElement def = root.get("default_tier_range");
            if (def != null && def.isJsonArray() && def.getAsJsonArray().size() >= 2) {
                JsonArray a = def.getAsJsonArray();
                defaultMin = a.get(0).getAsInt();
                defaultMax = a.get(1).getAsInt();
            }
            JsonArray arr = root.getAsJsonArray("rules");
            int count=arr==null?0:arr.size();
            var rules=new ArrayList<TierRule>(count);
            for (int i=0;i<count;i++) {
                JsonObject o = arr.get(i).getAsJsonObject();
                JsonArray range = o.getAsJsonArray("tier_range");
                int min=defaultMin, max=defaultMax;
                if (range!=null && range.size()>=2) {
                    min=range.get(0).getAsInt();
                    max=range.get(1).getAsInt();
                }
                rules.add(new TierRule(
                    stringList(o, "dimensions"),
                    stringList(o, "entities"),
                    structures(o), min, max));
            }
            current=new Rules(rules,defaultMin,defaultMax,
                    root.has("exotic_tier")?root.get("exotic_tier").getAsInt():5,
                    root.has("command_tier")?root.get("command_tier").getAsInt():5);
            Destiny2Mod.LOGGER.info("分层配置 tier_config.json 已加载（规则 {} 条）",rules.size());
        } catch (Exception ex) {
            Destiny2Mod.LOGGER.error("加载 tier_config.json 失败", ex);
        }
    }

    /** 按击杀上下文 roll 武器 Tier（无命中规则时用默认范围）。 */
    public static int rollTier(ServerLevel level, BlockPos pos, EntityType<?> killed) {
        var config=current;
        for (TierRule r : config.rules()) {
            if (r.matches(level, pos, killed)) {
                return roll(r.min, r.max);
            }
        }
        return roll(config.min(), config.max());
    }

    /** 异域武器固定 Tier（默认 5）。 */
    public static int exoticTier() {
        return current.exotic();
    }

    /** 命令 / 创造栏产出固定 Tier（默认 5）。 */
    public static int commandTier() {
        return current.command();
    }

    private static int roll(int min, int max) {
        if (max <= min) return min;
        return min + LightConfig.random().nextInt(max - min + 1);
    }

    private static List<String> stringList(JsonObject o, String key) {
        JsonArray entries=o.getAsJsonArray(key);
        if (entries==null) return List.of();
        var out=new ArrayList<String>(entries.size());
        for (JsonElement entry:entries) out.add(entry.getAsString());
        return out;
    }

    private static List<ResourceLocation> structures(JsonObject o) {
        JsonArray entries=o.getAsJsonArray("structures");
        if (entries==null) return List.of();
        var out=new ArrayList<ResourceLocation>(entries.size());
        for (JsonElement entry:entries) out.add(ResourceLocation.parse(entry.getAsString()));
        return out;
    }

    private record TierRule(List<String> dimensions, List<String> entities,
                            List<ResourceLocation> structures, int min, int max) {
        boolean matches(ServerLevel level, BlockPos pos, EntityType<?> killed) {
            if (!dimensions.isEmpty()) {
                String dim = level.dimension().location().toString();
                if (!dimensions.contains(dim)) return false;
            }
            if (!entities.isEmpty()) {
                String id = BuiltInRegistries.ENTITY_TYPE.getKey(killed).toString();
                if (!entities.contains(id)) return false;
            }
            if (!structures.isEmpty() && !insideAnyStructure(level, pos, structures)) {
                return false;
            }
            return true;
        }

        private static boolean insideAnyStructure(ServerLevel level, BlockPos pos, List<ResourceLocation> structureIds) {
        for (ResourceLocation rl : structureIds) {
                Optional<Holder.Reference<Structure>> holder = level.registryAccess()
                    .registryOrThrow(Registries.STRUCTURE)
                    .getHolder(ResourceKey.create(Registries.STRUCTURE, rl));
                if (holder.isPresent()) {
                    StructureStart start = level.structureManager().getStructureAt(pos, holder.get().value());
                    if (start.isValid()) return true;
                }
            }
            return false;
        }
    }
}
