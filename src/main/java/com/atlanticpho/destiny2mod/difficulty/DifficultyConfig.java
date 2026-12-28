package com.atlanticpho.destiny2mod.difficulty;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * 内容光等及战斗曲线配置。曲线默认速度按 2026-10-03 用户确认值执行。
 * 固定内容档位从 data/destiny2mod/entity_config.json 读取。
 */
public final class DifficultyConfig {
    private static JsonObject root;
    private record Curves(double over,double under,float scale,long window) {}
    private static volatile Curves curves=new Curves(100,100,0,48000);

    private DifficultyConfig() {}

    /** Each 100 power closes half the remaining gap to the asymptote by default. */
    public static double overpowerHalfDistance() { return curves.over; }
    public static double underpowerHalfDistance() { return curves.under; }

    private static double curveHalfDistance(JsonObject root,String key) {
        if (root == null || !root.has(key)) return 100;
        var value = root.get(key);
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) return 100;
        double distance = value.getAsDouble();
        return Double.isFinite(distance) && distance > 0 ? distance : 100;
    }

    /** Explicit fixed content values only; an unconfigured mob never inherits nearby player power. */
    public static int fixedContentLight(net.minecraft.world.entity.Entity entity) {
        if (root == null) return 0;
        var id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if (root.has("fixed_entity_light") && root.getAsJsonObject("fixed_entity_light").has(id))
            return Math.max(0, root.getAsJsonObject("fixed_entity_light").get(id).getAsInt());
        var dimension = entity.level().dimension().location().toString();
        if (root.has("fixed_dimension_light") && root.getAsJsonObject("fixed_dimension_light").has(dimension))
            return Math.max(0, root.getAsJsonObject("fixed_dimension_light").get(dimension).getAsInt());
        return 0;
    }

    public static void load() {
        try (InputStream in = DifficultyConfig.class.getResourceAsStream("/data/destiny2mod/entity_config.json")) {
            if (in == null) {
                Destiny2Mod.LOGGER.error("未找到 entity_config.json，将使用内置默认配置");
                return;
            }
            var next = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            float scale=next.has("native_damage_mc_health_per_source_unit")?next.get("native_damage_mc_health_per_source_unit").getAsFloat():0;
            if(!Float.isFinite(scale)||scale<0)scale=0;
            var profile = new Curves(curveHalfDistance(next,"overpower_half_distance"),
                    curveHalfDistance(next,"underpower_half_distance"), scale,
                    next.has("high_light_window_ticks")?next.get("high_light_window_ticks").getAsLong():48000L);
            root=next;
            curves=profile;
            Destiny2Mod.LOGGER.info("动态难度配置 entity_config.json 已加载");
        } catch (Exception ex) {
            Destiny2Mod.LOGGER.error("加载 entity_config.json 失败", ex);
        }
    }

    /** One conversion unit for all source-backed guns and targets. No guessed default. */
    public static float requireNativeDamageUnitScale() {
        float scale=curves.scale;
        if(scale==0)throw new IllegalStateException("Native damage unit conversion is not configured");
        return scale;
    }

    /** MINOR 光等相对玩家光等的偏移区间 [min, max]。 */
    public static int[] minorLightRange() {
        return range("minor_light_range", -50, 50);
    }

    /** MAJOR 光等相对玩家光等的偏移区间 [min, max]。 */
    public static int[] majorLightRange() {
        return range("major_light_range", 20, 50);
    }

    /** ULTRA 固定光等。 */
    public static int ultraLight() {
        return root != null && root.has("ultra_light") ? root.get("ultra_light").getAsInt() : 1050;
    }

    /** BOSS 固定光等。 */
    public static int bossLight() {
        return root != null && root.has("boss_light") ? root.get("boss_light").getAsInt() : 1560;
    }

    /** 敌人生成参考「历史最高光等」的有效窗口（tick，默认 2 个游戏日 = 48000）。 */
    public static long highLightWindowTicks() {
        return curves.window;
    }

    private static int[] range(String key, int defMin, int defMax) {
        if (root != null && root.has(key)) {
            JsonArray arr = root.getAsJsonArray(key);
            if (arr.size() >= 2) {
                return new int[]{arr.get(0).getAsInt(), arr.get(1).getAsInt()};
            }
        }
        return new int[]{defMin, defMax};
    }

}
