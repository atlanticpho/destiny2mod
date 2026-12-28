package com.atlanticpho.destiny2mod.config.sync;

import com.atlanticpho.destiny2mod.component.Rarity;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-owned source-unit conversion. Registry COMMON is white Basic;
 * registry UNCOMMON is green Common. Tier T1-T5 never changes this factor. */
public final class RarityDamageConfig {
    public static ModConfigSpec.DoubleValue BASIC, COMMON, RARE, LEGENDARY, EXOTIC;
    private static ModConfigSpec serverSpec;
    private RarityDamageConfig() {}
    public static void bindSpec(ModConfigSpec spec) { serverSpec = spec; }

    public static void init(ModConfigSpec.Builder builder) {
        builder.comment("Decoded original damage to Minecraft health units. Weapons without a verified source base retain their existing damage.")
            .translation("destiny2mod.configuration.rarity_damage").push("rarity_damage");
        BASIC = value(builder, "basic", .1);
        COMMON = value(builder, "common", .2);
        RARE = value(builder, "rare", .3);
        LEGENDARY = value(builder, "legendary", .5);
        EXOTIC = value(builder, "exotic", .7);
        builder.pop();
    }

    private static ModConfigSpec.DoubleValue value(ModConfigSpec.Builder builder, String key, double fallback) {
        return builder.translation("destiny2mod.configuration.rarity_damage." + key)
            .comment("Multiplier for decoded source damage, including weapon-owned perk damage; not an additional multiplier on already converted damage.")
            .defineInRange(key, fallback, 0d, 1000d);
    }

    public static float multiplier(Rarity rarity) {
        ModConfigSpec.DoubleValue value = switch (rarity) {
            case COMMON -> BASIC;
            case UNCOMMON -> COMMON;
            case RARE -> RARE;
            case LEGENDARY -> LEGENDARY;
            case EXOTIC -> EXOTIC;
        };
        double fallback = switch (rarity) {
            case COMMON -> .1; case UNCOMMON -> .2; case RARE -> .3;
            case LEGENDARY -> .5; case EXOTIC -> .7;
        };
        // Data/tool previews can run before a world SERVER config is loaded.
        // Dedicated/integrated server combat always reads the loaded spec.
        return value == null || serverSpec == null || !serverSpec.isLoaded() ? (float) fallback : value.get().floatValue();
    }
}
