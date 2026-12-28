package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.Gson;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * 护甲系列注册表（armor_series.json）。
 * 每个系列定义 2 件 / 4 件穿戴时激活的属性加成（自定义键值组合）。
 * 支持的效果键由 ArmorSetHandler 处理（damage_reduction / max_health / movement_speed 等）。
 */
public final class ArmorSetRegistry {
    private static volatile Map<String, ArmorSetDef> SERIES = Map.of();

    private ArmorSetRegistry() {
    }

    public static void init() {
        try (InputStream is = Destiny2Mod.class.getResourceAsStream("/data/destiny2mod/armor_series.json")) {
            if (is == null) {
                Destiny2Mod.LOGGER.warn("armor_series.json 未找到");
                return;
            }
            SeriesList list = new Gson().fromJson(new java.io.InputStreamReader(is, StandardCharsets.UTF_8), SeriesList.class);
            var series = new HashMap<String, ArmorSetDef>();
            for (ArmorSetDef def : list.series) {
                series.put(def.id, def);
            }
            SERIES = Map.copyOf(series);
            Destiny2Mod.LOGGER.info("已加载 {} 个护甲系列", SERIES.size());
        } catch (Exception e) {
            Destiny2Mod.LOGGER.error("加载 armor_series.json 失败", e);
        }
    }

    @Nullable
    public static ArmorSetDef get(String id) {
        return id == null ? null : SERIES.get(id);
    }

    public static Map<String, ArmorSetDef> getAll() {
        return SERIES;
    }

    /** 护甲系列定义（bonus2/bonus4 为属性加成映射：键=属性，值=数值）。 */
    public record ArmorSetDef(String id, String name, Map<String, Double> bonus2, Map<String, Double> bonus4) {
        public double bonus(int pieces,String stat) {
            if(pieces<2)return 0;
            Double first=bonus2.get(stat);
            Double second=pieces>=4?bonus4.get(stat):null;
            return (first==null?0:first)+(second==null?0:second);
        }
    }

    private static class SeriesList {
        List<ArmorSetDef> series;
    }
}
