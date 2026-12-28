package com.atlanticpho.destiny2mod.config.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 与 TACZ com.tacz.guns.config.client.RenderConfig 一致。
 * 1.21.1 适配：ForgeConfigSpec → NeoForge ModConfigSpec；CROSSHAIR_TYPE 裁剪（CrosshairType 未移植）。
 * init(builder) 由 ClientConfig 聚合调用后 build()，并注册为客户端 config。
 */
public class RenderConfig {
    public static ModConfigSpec.BooleanValue BARRICADE_CAST_ANIMATION;
    public static ModConfigSpec.BooleanValue BARRICADE_THIRD_PERSON;
    public static ModConfigSpec.BooleanValue BARRICADE_PARTICLE_MATERIAL;
    public static ModConfigSpec.IntValue GUN_LOD_RENDER_DISTANCE;
    public static ModConfigSpec.IntValue BULLET_HOLE_PARTICLE_LIFE;
    public static ModConfigSpec.DoubleValue BULLET_HOLE_PARTICLE_FADE_THRESHOLD;
    public static ModConfigSpec.DoubleValue HIT_MARKET_START_POSITION;
    public static ModConfigSpec.BooleanValue HEAD_SHOT_DEBUG_HITBOX;
    public static ModConfigSpec.BooleanValue GUN_HUD_ENABLE;
    public static ModConfigSpec.BooleanValue PERK_TRAIT_HUD_ENABLE;
    public static ModConfigSpec.BooleanValue KILL_AMOUNT_ENABLE;
    public static ModConfigSpec.DoubleValue KILL_AMOUNT_DURATION_SECOND;
    public static ModConfigSpec.IntValue TARGET_RENDER_DISTANCE;
    public static ModConfigSpec.BooleanValue FIRST_PERSON_BULLET_TRACER_ENABLE;
    public static ModConfigSpec.BooleanValue DISABLE_INTERACT_HUD_TEXT;
    public static ModConfigSpec.IntValue DAMAGE_COUNTER_RESET_TIME;
    public static ModConfigSpec.BooleanValue DISABLE_MOVEMENT_ATTRIBUTE_FOV;
    public static ModConfigSpec.BooleanValue ENABLE_TACZ_ID_IN_TOOLTIP;

    public static void init(ModConfigSpec.Builder builder) {
        builder.push("render");
        BARRICADE_CAST_ANIMATION=builder.comment("Play the editable PlayerAnimator barricade deployment clip.").define("BarricadeCastAnimation",true);
        BARRICADE_THIRD_PERSON=builder.comment("Temporarily use third person during your own barricade cast and restore the previous camera afterwards.").define("BarricadeThirdPerson",true);
        BARRICADE_PARTICLE_MATERIAL=builder.comment("Use the translucent particle shader for barricades; helps shaderpacks without translucent entity support.").define("BarricadeParticleMaterial",true);
        builder.comment("How far to display the lod model, 0 means always display");
        GUN_LOD_RENDER_DISTANCE = builder.defineInRange("GunLodRenderDistance", 0, 0, Integer.MAX_VALUE);
        builder.comment("The existence time of bullet hole particles, in tick");
        BULLET_HOLE_PARTICLE_LIFE = builder.defineInRange("BulletHoleParticleLife", 400, 0, Integer.MAX_VALUE);
        builder.comment("The threshold for fading out when rendering bullet hole particles");
        BULLET_HOLE_PARTICLE_FADE_THRESHOLD = builder.defineInRange("BulletHoleParticleFadeThreshold", 0.98, 0.0, 1.0);
        builder.comment("The starting position of the hit marker");
        HIT_MARKET_START_POSITION = builder.defineInRange("HitMarketStartPosition", 4.0, -1024.0, 1024.0);
        builder.comment("Whether or not to display the head shot's hitbox");
        HEAD_SHOT_DEBUG_HITBOX = builder.define("HeadShotDebugHitbox", false);
        builder.comment("Whether or not to display the gun's HUD");
        GUN_HUD_ENABLE = builder.define("GunHUDEnable", true);
        builder.comment("Whether or not to display the weapon trait timer (rampage etc., D2 style on the right side)");
        PERK_TRAIT_HUD_ENABLE = builder.define("PerkTraitHudEnable", true);
        builder.comment("Whether or not to display the kill amount");
        KILL_AMOUNT_ENABLE = builder.define("KillAmountEnable", true);
        builder.comment("The duration of the kill amount, in second");
        KILL_AMOUNT_DURATION_SECOND = builder.defineInRange("KillAmountDurationSecond", 3.0, 0.0, Double.MAX_VALUE);
        builder.comment("The farthest render distance of the target, including minecarts type");
        TARGET_RENDER_DISTANCE = builder.defineInRange("TargetRenderDistance", 128, 0, Integer.MAX_VALUE);
        builder.comment("Whether or not to render first person bullet trail");
        FIRST_PERSON_BULLET_TRACER_ENABLE = builder.define("FirstPersonBulletTracerEnable", true);
        builder.comment("Disable the interact hud text in center of the screen");
        DISABLE_INTERACT_HUD_TEXT = builder.define("DisableInteractHudText", false);
        builder.comment("Max time the damage counter will reset");
        DAMAGE_COUNTER_RESET_TIME = builder.defineInRange("DamageCounterResetTime", 2000, 10, Integer.MAX_VALUE);
        builder.comment("Disable the fov effect from the movement speed attribute while holding a gun");
        DISABLE_MOVEMENT_ATTRIBUTE_FOV = builder.define("DisableMovementAttributeFov", true);
        builder.comment("Enable the display of the TACZ ID in the tooltip when Advanced Tooltip is enabled");
        ENABLE_TACZ_ID_IN_TOOLTIP = builder.define("EnableTaczIdInTooltip", true);
        builder.pop();
    }
}
