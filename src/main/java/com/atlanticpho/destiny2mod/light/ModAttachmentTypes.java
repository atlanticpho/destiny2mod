package com.atlanticpho.destiny2mod.light;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Destiny2Mod.MODID);
    /** Live synchronized gun state belongs to this entity; never saved or copied on death. */
    public static final Supplier<AttachmentType<com.atlanticpho.destiny2mod.entity.sync.core.DataHolder>> GUN_SYNC_DATA =
        ATTACHMENT_TYPES.register("gun_sync_data", () -> AttachmentType.builder(com.atlanticpho.destiny2mod.entity.sync.core.DataHolder::new).build());
    public static final Supplier<AttachmentType<Integer>> ARC_GRENADE=ATTACHMENT_TYPES.register("arc_grenade_selection",()->AttachmentType.<Integer>builder(()->0).serialize(com.atlanticpho.destiny2mod.ability.GuardianSkillOptions.GRENADE_SELECTION).copyOnDeath().build());
    public static final Supplier<AttachmentType<com.atlanticpho.destiny2mod.ability.GuardianLoadout>> GUARDIAN_LOADOUT=
        ATTACHMENT_TYPES.register("guardian_loadout",()->AttachmentType.builder(()->com.atlanticpho.destiny2mod.ability.GuardianLoadout.empty(
            com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,com.atlanticpho.destiny2mod.ability.GuardianElement.ARC))
            .serialize(com.atlanticpho.destiny2mod.ability.GuardianLoadout.CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> ARC_MELEE=ATTACHMENT_TYPES.register("arc_melee_selection",()->AttachmentType.<Integer>builder(()->0).serialize(Codec.intRange(0,2)).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> ARC_SUPER=ATTACHMENT_TYPES.register("arc_super_selection",()->AttachmentType.<Integer>builder(()->0).serialize(Codec.intRange(0,1)).copyOnDeath().build());
    public static final Supplier<AttachmentType<Boolean>> THRUSTER=ATTACHMENT_TYPES.register("thruster_selection",()->AttachmentType.<Boolean>builder(()->false).serialize(Codec.BOOL).copyOnDeath().build());
    public static final Supplier<AttachmentType<Boolean>> RALLY_BARRICADE=ATTACHMENT_TYPES.register("rally_barricade",
        ()->AttachmentType.<Boolean>builder(()->false).serialize(Codec.BOOL).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> GRENADE_COOLDOWN=ATTACHMENT_TYPES.register("grenade_cooldown",
        ()->AttachmentType.<Integer>builder(()->0).serialize(Codec.intRange(0,72000)).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> MELEE_COOLDOWN=ATTACHMENT_TYPES.register("melee_cooldown",
        ()->AttachmentType.<Integer>builder(()->0).serialize(Codec.intRange(0,72000)).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> ARC_BUSY=ATTACHMENT_TYPES.register("arc_busy",
        ()->AttachmentType.<Integer>builder(()->0).build());
    public static final Supplier<AttachmentType<Integer>> SUPER_CHARGE=ATTACHMENT_TYPES.register("super_charge",
        ()->AttachmentType.<Integer>builder(()->0).serialize(Codec.intRange(0,7200)).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> SUPER_ACTIVE=ATTACHMENT_TYPES.register("super_active",
        ()->AttachmentType.<Integer>builder(()->0).build());
    public static final Supplier<AttachmentType<Integer>> ARC_BLIND=ATTACHMENT_TYPES.register("arc_blind",
        ()->AttachmentType.<Integer>builder(()->0).build());
    /** 增幅：充能近战击杀后获得，连锁闪电多放一串（Bungie 的 Amplified 在本模组的近似实现）。 */
    public static final Supplier<AttachmentType<Integer>> AMPLIFIED=ATTACHMENT_TYPES.register("amplified",
        ()->AttachmentType.<Integer>builder(()->0).serialize(Codec.intRange(0,400)).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> ABILITY_COOLDOWN = ATTACHMENT_TYPES.register("ability_cooldown",
        ()->AttachmentType.<Integer>builder(()->0).serialize(com.atlanticpho.destiny2mod.ability.GuardianSkillOptions.CLASS_COOLDOWN).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> ABILITY_CAST = ATTACHMENT_TYPES.register("ability_cast",
        ()->AttachmentType.<Integer>builder(()->0).build());
    public static final Supplier<AttachmentType<Integer>> ROCKET_LIFT_TICKS=ATTACHMENT_TYPES.register("rocket_lift_ticks",
        ()->AttachmentType.<Integer>builder(()->0).build());

    public static final Supplier<AttachmentType<java.util.List<Integer>>> GHOST_MODS =
        ATTACHMENT_TYPES.register("ghost_mods",()->AttachmentType.<java.util.List<Integer>>builder(()->java.util.List.of(0,0,0,0,0))
            .serialize(Codec.INT.listOf().validate(v->v.size()==4?com.mojang.serialization.DataResult.success(java.util.List.of(v.get(0),v.get(1),v.get(2),v.get(3),0)):
                v.size()==5?com.mojang.serialization.DataResult.success(java.util.List.copyOf(v)):
                com.mojang.serialization.DataResult.error(()->"Ghost slot count"))).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> GLIMMER =
        ATTACHMENT_TYPES.register("glimmer", () -> AttachmentType.<Integer>builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    public static final Supplier<AttachmentType<Integer>> BRIGHT_DUST =
        ATTACHMENT_TYPES.register("bright_dust", () -> AttachmentType.<Integer>builder(() -> 0).serialize(Codec.intRange(0,Integer.MAX_VALUE)).copyOnDeath().build());
    public static final Supplier<AttachmentType<java.util.List<String>>> DISCOVERED_ITEMS =
        ATTACHMENT_TYPES.register("discovered_items", () -> AttachmentType.<java.util.List<String>>builder(() -> java.util.List.of()).serialize(Codec.STRING.listOf()).copyOnDeath().build());
    public static final Supplier<AttachmentType<Long>> MENU_QUERY_TICK =
        ATTACHMENT_TYPES.register("menu_query_tick", () -> AttachmentType.<Long>builder(() -> -100L).build());

    public static final Supplier<AttachmentType<net.minecraft.nbt.CompoundTag>> ARMORY =
        ATTACHMENT_TYPES.register("armory", () -> AttachmentType.builder(() -> new net.minecraft.nbt.CompoundTag()).serialize(net.minecraft.nbt.CompoundTag.CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<net.minecraft.nbt.CompoundTag>> ARMORY_VIEW =
        ATTACHMENT_TYPES.register("armory_view", () -> AttachmentType.builder(() -> new net.minecraft.nbt.CompoundTag()).build());

    // 玩家光等上限（里程碑解锁），默认 500。
    public static final Supplier<AttachmentType<Integer>> PLAYER_LIGHT_CAP =
        ATTACHMENT_TYPES.register("player_light_cap",
            () -> AttachmentType.<Integer>builder(LightConfig::initialCap).serialize(Codec.INT).copyOnDeath().build());

    // 玩家历史最高光等（Phase 5：敌人生成按 2 个游戏日内的最高光等）。
    public static final Supplier<AttachmentType<Integer>> PLAYER_HIGH_LIGHT =
        ATTACHMENT_TYPES.register("player_high_light",
            () -> AttachmentType.<Integer>builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    // 达到历史最高光等的游戏时间（tick），-1 表示无记录。
    public static final Supplier<AttachmentType<Long>> PLAYER_HIGH_LIGHT_TIME =
        ATTACHMENT_TYPES.register("player_high_light_time",
            () -> AttachmentType.<Long>builder(() -> -1L).serialize(Codec.LONG).copyOnDeath().build());

    // Phase 6: 枪械射击冷却 / 换弹中（记录游戏时间 tick）。
    public static final Supplier<AttachmentType<Long>> GUN_LAST_SHOOT_TIME =
        ATTACHMENT_TYPES.register("gun_last_shoot_time",
            () -> AttachmentType.<Long>builder(() -> 0L).serialize(Codec.LONG).build());
    public static final Supplier<AttachmentType<Long>> GUN_RELOAD_UNTIL =
        ATTACHMENT_TYPES.register("gun_reload_until",
            () -> AttachmentType.<Long>builder(() -> 0L).serialize(Codec.LONG).build());
    // 泵动枪逐发装填会话（玩家侧存储：物品 CUSTOM_DATA 写入在本环境不可靠）。
    // START_TICK = -1 表示无会话；START_AMMO = 会话启动时弹匣数（用于推算当前装填到第几发）。
    public static final Supplier<AttachmentType<Long>> GUN_SHELL_START_TICK =
        ATTACHMENT_TYPES.register("gun_shell_start_tick",
            () -> AttachmentType.<Long>builder(() -> -1L).serialize(Codec.LONG).build());
    public static final Supplier<AttachmentType<Integer>> GUN_SHELL_START_AMMO =
        ATTACHMENT_TYPES.register("gun_shell_start_ammo",
            () -> AttachmentType.<Integer>builder(() -> 0).serialize(Codec.INT).build());

    // 连射加速（sweetbusiness spin-up 测试值）：上次射击毫秒时间戳 + 连射累积时长。
    public static final Supplier<AttachmentType<Long>> GUN_SPIN_LAST_MS =
        ATTACHMENT_TYPES.register("gun_spin_last_ms",
            () -> AttachmentType.<Long>builder(() -> 0L).serialize(Codec.LONG).build());
    public static final Supplier<AttachmentType<Long>> GUN_SPINUP_MS =
        ATTACHMENT_TYPES.register("gun_spinup_ms",
            () -> AttachmentType.<Long>builder(() -> 0L).serialize(Codec.LONG).build());

    public static final Supplier<AttachmentType<com.atlanticpho.destiny2mod.armor.GuardianClass>> GUARDIAN_CLASS =
        ATTACHMENT_TYPES.register("guardian_class", () -> AttachmentType.builder(() -> com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN)
            .serialize(com.atlanticpho.destiny2mod.armor.GuardianClass.CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<com.atlanticpho.destiny2mod.menu.GuardianNamecards.State>> NAMECARDS =
            ATTACHMENT_TYPES.register("namecards",()->AttachmentType.builder(()->com.atlanticpho.destiny2mod.menu.GuardianNamecards.EMPTY)
                    .serialize(com.atlanticpho.destiny2mod.menu.GuardianNamecards.CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<Boolean>> CLASS_CHOSEN = ATTACHMENT_TYPES.register("class_chosen", () -> AttachmentType.<Boolean>builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());
    public static final Supplier<AttachmentType<Float>> PLAYER_SHIELD = ATTACHMENT_TYPES.register("player_shield", () -> AttachmentType.<Float>builder(() -> 50f).serialize(Codec.floatRange(0,50)).build());
    public static final Supplier<AttachmentType<Integer>> SHIELD_RECHARGE_DELAY = ATTACHMENT_TYPES.register("shield_recharge_delay", () -> AttachmentType.<Integer>builder(() -> 0).serialize(Codec.intRange(0,100)).build());
    public static final Supplier<AttachmentType<Integer>> AIR_JUMPS = ATTACHMENT_TYPES.register("air_jumps", () -> AttachmentType.<Integer>builder(() -> 0).build());
    public static final Supplier<AttachmentType<com.atlanticpho.destiny2mod.armor.SlideState>> SLIDE_STATE =
        ATTACHMENT_TYPES.register("slide_state", () -> AttachmentType.builder(com.atlanticpho.destiny2mod.armor.SlideState::new).build());
    public static final Supplier<AttachmentType<Long>> LAST_AIR_JUMP = ATTACHMENT_TYPES.register("last_air_jump", () -> AttachmentType.<Long>builder(() -> -100L).build());

    private ModAttachmentTypes() {}
}
