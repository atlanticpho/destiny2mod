package com.atlanticpho.destiny2mod.component;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Destiny2Mod.MODID);

    public static final Supplier<DataComponentType<WeaponElement>> WEAPON_ELEMENT =
        DATA_COMPONENT_TYPES.registerComponentType("weapon_element",
            b -> b.persistent(WeaponElement.CODEC).networkSynchronized(WeaponElement.STREAM_CODEC));

    public static final Supplier<DataComponentType<String>> ARMOR_INSTANCE =
        DATA_COMPONENT_TYPES.registerComponentType("armor_instance",b->b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
    public static final Supplier<DataComponentType<String>> ARMOR_APPEARANCE =
        DATA_COMPONENT_TYPES.registerComponentType("armor_appearance",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
    public static final Supplier<DataComponentType<Boolean>> ARMOR_FEMALE =
        DATA_COMPONENT_TYPES.registerComponentType("armor_female",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> ADEPT =
        DATA_COMPONENT_TYPES.registerComponentType("adept",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final Supplier<DataComponentType<Integer>> WORKSHOP_REVISION =
        DATA_COMPONENT_TYPES.registerComponentType("workshop_revision",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Supplier<DataComponentType<Integer>> CATALYST_GOAL =
        DATA_COMPONENT_TYPES.registerComponentType("catalyst_goal",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Supplier<DataComponentType<Integer>> CATALYST_KILLS =
        DATA_COMPONENT_TYPES.registerComponentType("catalyst_kills",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Supplier<DataComponentType<Boolean>> CATALYST_ACTIVE =
        DATA_COMPONENT_TYPES.registerComponentType("catalyst_active",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final Supplier<DataComponentType<Float>> CATALYST_FLINCH =
        DATA_COMPONENT_TYPES.registerComponentType("catalyst_flinch",
            builder -> builder.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));

    public static final Supplier<DataComponentType<String>> WEAPON_INSTANCE_ID =
        DATA_COMPONENT_TYPES.registerComponentType("weapon_instance_id",
            builder -> builder.persistent(Codec.string(0, 64)).networkSynchronized(ByteBufCodecs.stringUtf8(64)));

    public static final Supplier<DataComponentType<String>> WEAPON_SOURCE =
        DATA_COMPONENT_TYPES.registerComponentType("weapon_source",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static final Supplier<DataComponentType<Integer>> LIGHT_LEVEL =
        DATA_COMPONENT_TYPES.registerComponentType("light_level",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));

    public static final Supplier<DataComponentType<Rarity>> RARITY =
        DATA_COMPONENT_TYPES.registerComponentType("rarity",
            builder -> builder.persistent(Rarity.CODEC).networkSynchronized(Rarity.STREAM_CODEC));

    public static final Supplier<DataComponentType<Integer>> AMMO =
        DATA_COMPONENT_TYPES.registerComponentType("ammo",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<WeaponType>> WEAPON_TYPE =
        DATA_COMPONENT_TYPES.registerComponentType("weapon_type",
            builder -> builder.persistent(WeaponType.CODEC).networkSynchronized(WeaponType.STREAM_CODEC));

    public static final Supplier<DataComponentType<AmmoType>> AMMO_TYPE =
        DATA_COMPONENT_TYPES.registerComponentType("ammo_type",
            builder -> builder.persistent(AmmoType.CODEC).networkSynchronized(AmmoType.STREAM_CODEC));

    // Phase 6: 当前弹匣弹药（运行时状态）。枪械属性由 gunData 统一驱动（GunDataAccess），不再存快照。
    // Server-selected duration of the current reload, copied in the reload animation packet.
    public static final Supplier<DataComponentType<Integer>> GUN_RELOAD_DURATION =
        DATA_COMPONENT_TYPES.registerComponentType("gun_reload_duration",
            builder -> builder.networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Supplier<DataComponentType<Integer>> GUN_RESERVE =
        DATA_COMPONENT_TYPES.registerComponentType("gun_reserve",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Supplier<DataComponentType<Integer>> GUN_AMMO =
        DATA_COMPONENT_TYPES.registerComponentType("gun_ammo",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Supplier<DataComponentType<net.minecraft.nbt.CompoundTag>> GUN_HEAT =
        DATA_COMPONENT_TYPES.registerComponentType("gun_heat",
            builder -> builder.persistent(net.minecraft.nbt.CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG));
    // 膛内弹标记（manual_action 泵动枪：拉栓上膛 → 射击消耗）。独立组件而非 CUSTOM_DATA NBT，
    // CUSTOM_DATA 内部 tag 原地写在 1.21.1 上存在写入不可靠问题（读写不同步/丢失）。
    public static final Supplier<DataComponentType<Boolean>> GUN_BARREL_BULLET =
        DATA_COMPONENT_TYPES.registerComponentType("gun_barrel_bullet",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    // 射击模式在 gunData fire_mode 列表中的索引（fireSelect 切换）。
    public static final Supplier<DataComponentType<Integer>> GUN_FIRE_MODE =
        DATA_COMPONENT_TYPES.registerComponentType("gun_fire_mode",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    // 武器 perk 3 槽（perk1 固有/起源特性、perk2 功能、perk3 伤害）。
    public static final Supplier<DataComponentType<WeaponPerks>> WEAPON_PERKS =
        DATA_COMPONENT_TYPES.registerComponentType("weapon_perks",
            builder -> builder.persistent(WeaponPerks.CODEC).networkSynchronized(WeaponPerks.STREAM_CODEC));

    // 护甲套装标记（固定系列，非随机）。
    public static final Supplier<DataComponentType<ArmorSet>> ARMOR_SET =
        DATA_COMPONENT_TYPES.registerComponentType("armor_set",
            builder -> builder.persistent(ArmorSet.CODEC).networkSynchronized(ArmorSet.STREAM_CODEC));

    // 武器 Perk 实例数据（GDD §10.1 全槽结构：框架/弹膛/弹匣/双列候选 Trait/Origin/宗师化/模组）。
    public static final Supplier<DataComponentType<WeaponPerkData>> WEAPON_PERK_DATA =
        DATA_COMPONENT_TYPES.registerComponentType("weapon_perk_data",
            builder -> builder.persistent(WeaponPerkData.CODEC).networkSynchronized(WeaponPerkData.STREAM_CODEC));

    // 分层 T1-T5（武器/护甲共用，掉落固定不可升级；独立暴露便于查询）。
    public static final Supplier<DataComponentType<Integer>> TIER =
        DATA_COMPONENT_TYPES.registerComponentType("tier",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    // D2 染色皮肤（皮肤后缀 id；渲染时基准贴图 + "_skinId"；空/factory = 原厂）。
    public static final Supplier<DataComponentType<String>> GUN_SKIN =
        DATA_COMPONENT_TYPES.registerComponentType("gun_skin",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static final Supplier<DataComponentType<com.atlanticpho.destiny2mod.armor.D2ArmorData>> ARMOR_DATA =
        DATA_COMPONENT_TYPES.registerComponentType("armor_data", builder -> builder
            .persistent(com.atlanticpho.destiny2mod.armor.D2ArmorData.CODEC)
            .networkSynchronized(ByteBufCodecs.fromCodec(com.atlanticpho.destiny2mod.armor.D2ArmorData.CODEC)));
    public static final Supplier<DataComponentType<com.atlanticpho.destiny2mod.armor.GuardianClass>> GUARDIAN_CLASS =
        DATA_COMPONENT_TYPES.registerComponentType("class", builder -> builder
            .persistent(com.atlanticpho.destiny2mod.armor.GuardianClass.CODEC)
            .networkSynchronized(ByteBufCodecs.fromCodec(com.atlanticpho.destiny2mod.armor.GuardianClass.CODEC)));

    public static final Supplier<DataComponentType<net.minecraft.nbt.CompoundTag>> PERK_ACTIVE =
        DATA_COMPONENT_TYPES.registerComponentType("perk_active",
            builder -> builder.networkSynchronized(ByteBufCodecs.COMPOUND_TAG));

    private ModDataComponents() {}

    public static void register(IEventBus bus) {
        DATA_COMPONENT_TYPES.register(bus);
    }
}
