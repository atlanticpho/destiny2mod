package com.atlanticpho.destiny2mod.config.sync;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 与 TACZ com.tacz.guns.config.sync.SyncConfig 一致（1.21.1 适配：ForgeConfigSpec → NeoForge ModConfigSpec）。
 */
public class SyncConfig {
    public static ModConfigSpec.BooleanValue SLIDE_OFF_EDGES;
    public static ModConfigSpec.BooleanValue SPRINT_STEP_ONE_BLOCK;
    public static ModConfigSpec.ConfigValue<List<String>> INTERACT_KEY_WHITELIST_BLOCKS;
    public static ModConfigSpec.ConfigValue<List<String>> INTERACT_KEY_WHITELIST_ENTITIES;
    public static ModConfigSpec.ConfigValue<List<String>> INTERACT_KEY_BLACKLIST_BLOCKS;
    public static ModConfigSpec.ConfigValue<List<String>> INTERACT_KEY_BLACKLIST_ENTITIES;
    public static ModConfigSpec.DoubleValue DAMAGE_BASE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue ARMOR_IGNORE_BASE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue HEAD_SHOT_BASE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WEIGHT_SPEED_MULTIPLIER;
    public static ModConfigSpec.ConfigValue<List<String>> HEAD_SHOT_AABB;
    public static ModConfigSpec.IntValue AMMO_BOX_STACK_SIZE;
    public static ModConfigSpec.ConfigValue<List<List<String>>> CLIENT_GUN_PACK_DOWNLOAD_URLS;
    public static ModConfigSpec.BooleanValue ENABLE_CRAWL;

    public static ModConfigSpec.IntValue RESERVE_CAPACITY, VAULT_CAPACITY;
    public static ModConfigSpec.BooleanValue REMOTE_VAULT;
    public static ModConfigSpec.DoubleValue SPARROW_SPEED,SPARROW_BOOST_SPEED;
    public static ModConfigSpec.IntValue SPARROW_COOLDOWN;
    public static void init(ModConfigSpec.Builder builder) {
        builder.push("sparrow");
        SPARROW_SPEED=builder.comment("MC blocks per tick; provisional traversal tuning.").defineInRange("speed",.6,.1,1.5);
        SPARROW_BOOST_SPEED=builder.defineInRange("boostSpeed",1.0,.1,2.0);
        SPARROW_COOLDOWN=builder.defineInRange("summonCooldownTicks",60,0,1200);
        builder.pop();
        builder.push("armory");
        RESERVE_CAPACITY=builder.comment("Spare weapons per category; reducing capacity never deletes existing gear.").defineInRange("reserveCapacity",9,1,27);
        VAULT_CAPACITY=builder.comment("Provisional personal vault capacity, not an expansion economy.").defineInRange("vaultCapacity",90,1,540);
        REMOTE_VAULT=builder.comment("Allow manual remote vault transfers outside firing/reloading. Automatic overflow is independent.").define("remoteVault",true);
        builder.pop();
        builder.push("guardian_movement");
        SLIDE_OFF_EDGES=builder.comment("Allow sliding off ledges while crouch is held.").define("slideOffEdges",true);
        SPRINT_STEP_ONE_BLOCK=builder.comment("Step up one-block obstacles while sprinting, without jumping.").define("sprintStepOneBlock",true);
        builder.pop();
        interactKey(builder);
        baseMultiplier(builder);
        RarityDamageConfig.init(builder);
        misc(builder);
    }

    private static void interactKey(ModConfigSpec.Builder builder) {
        builder.push("interact_key");
        builder.comment("These whitelist blocks can be interacted with when the interact key is pressed");
        INTERACT_KEY_WHITELIST_BLOCKS = builder.define("InteractKeyWhitelistBlocks", List.of());
        builder.comment("These whitelist entities can be interacted with when the interact key is pressed");
        INTERACT_KEY_WHITELIST_ENTITIES = builder.define("InteractKeyWhitelistEntities", List.of());
        builder.comment("These blacklist blocks can be interacted with when the interact key is pressed");
        INTERACT_KEY_BLACKLIST_BLOCKS = builder.define("InteractKeyBlacklistBlocks", List.of());
        builder.comment("These blacklist entities can be interacted with when the interact key is pressed");
        INTERACT_KEY_BLACKLIST_ENTITIES = builder.define("InteractKeyBlacklistEntities", List.of());
        builder.pop();
    }

    private static void baseMultiplier(ModConfigSpec.Builder builder) {
        builder.push("base_multiplier");
        builder.comment("All base damage number is multiplied by this factor");
        DAMAGE_BASE_MULTIPLIER = builder.defineInRange("DamageBaseMultiplier", 1.0d, 0.0d, Double.MAX_VALUE);
        builder.comment("All armor ignore damage number is multiplied by this factor");
        ARMOR_IGNORE_BASE_MULTIPLIER = builder.defineInRange("ArmorIgnoreBaseMultiplier", 1.0d, 0.0d, Double.MAX_VALUE);
        builder.comment("All head shot damage number is multiplied by this factor");
        HEAD_SHOT_BASE_MULTIPLIER = builder.defineInRange("HeadShotBaseMultiplier", 1.0d, 0.0d, Double.MAX_VALUE);
        builder.comment("The movement speed will decrease per kg of weight. 0.015 means 1.5% speed decrease per kg. Set a negative value to disable this feature");
        WEIGHT_SPEED_MULTIPLIER = builder.defineInRange("WeightSpeedMultiplier", 0.015d, -1.0d, Double.MAX_VALUE);
        builder.pop();
    }

    private static void misc(ModConfigSpec.Builder builder) {
        builder.push("misc");
        builder.comment("The entity's head hitbox during the headshot");
        builder.comment("Format: touhou_little_maid:maid [-0.5, 1.0, -0.5, 0.5, 1.5, 0.5]");
        HEAD_SHOT_AABB = builder.define("HeadShotAABB", List.of());
        builder.comment("The maximum stack size of ammo that the ammo box can hold");
        AMMO_BOX_STACK_SIZE = builder.defineInRange("AmmoBoxStackSize", 3, 1, Integer.MAX_VALUE);
        builder.comment("Deprecated. Use vanilla server resource pack");
        CLIENT_GUN_PACK_DOWNLOAD_URLS = builder.define("ClientGunPackDownloadUrls", List.of());
        builder.comment("Whether or not players are allowed to use the crawl feature");
        ENABLE_CRAWL = builder.define("EnableCrawl", true);
        builder.pop();
    }
}
