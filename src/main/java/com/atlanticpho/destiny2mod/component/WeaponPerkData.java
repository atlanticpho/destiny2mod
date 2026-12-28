package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

/**
 * 武器 Perk 实例数据（GDD §10.1，替代旧三槽 WeaponPerks）。
 * - archetype 固定不 roll；barrel/magazine 单候选（可重塑）；
 * - trait1/trait2 为候选列（candidates + selected，GUI 免费切换，越界回退 0）；
 * - origin_trait 由来源决定（双候选时 originSelected 激活）；
 * - masterwork 十阶（tier 0..10 / progress 阶内加权击杀 / kills 总击杀 / stat 聚焦属性）；
 * - mods 武器模组（紫 0..1）。
 */
public record WeaponPerkData(
    ResourceLocation archetype,
    ResourceLocation barrel,
    ResourceLocation magazine,
    List<ResourceLocation> trait1, int trait1Selected,
    List<ResourceLocation> trait2, int trait2Selected,
    List<ResourceLocation> originTrait, int originSelected,
    int masterworkTier, int masterworkProgress, int masterworkKills, MasterworkStat masterworkStat,
    List<ResourceLocation> mods
) {
    public WeaponPerkData {
        trait1 = List.copyOf(trait1);
        trait2 = List.copyOf(trait2);
        originTrait = List.copyOf(originTrait);
        mods = List.copyOf(mods);
        trait1Selected = safeIdx(trait1Selected, trait1.size());
        trait2Selected = safeIdx(trait2Selected, trait2.size());
        originSelected = safeIdx(originSelected, originTrait.size());
        masterworkTier = Math.clamp(masterworkTier, 0, com.atlanticpho.destiny2mod.perk.MasterworkConfig.maxTier());
        masterworkProgress = Math.max(0, masterworkProgress);
        masterworkKills = Math.max(0, masterworkKills);
    }

    /**
     * 大师杰作聚焦属性（W5.3，GDD §6.4 属性池）。每阶按 {@link #perPoint} 累加，十阶封顶。
     *
     * <ul>
     *   <li>{@code PERCENT}：每点 +1%（或 +0.8%），由 {@link #direction} 决定是加成还是缩减（时间类越短越好）。</li>
     *   <li>{@code FLAT}：每点 +固定值（射程格 / 冲击 / 爆炸半径格）。</li>
     * </ul>
     * 本 MOD 当前仅枪械：护盾时长/冲击/拉弓时间/蓄力时间无对应系统，保留枚举与数值，
     * 应用点留待对应武器类型实装后接入（见 {@link #applicable}）。
     */
    public enum MasterworkStat implements StringRepresentable {
        STABILITY("stability", "稳定性", 0.01f, BonusKind.PERCENT, Direction.REDUCE, true),
        HANDLING("handling", "操控", 0.01f, BonusKind.PERCENT, Direction.REDUCE, true),
        RELOAD("reload", "装填", 0.01f, BonusKind.PERCENT, Direction.REDUCE, true),
        VELOCITY("velocity", "弹速", 0.01f, BonusKind.PERCENT, Direction.INCREASE, true),
        SHIELD_DURATION("shield_duration", "护盾时长", 0.01f, BonusKind.PERCENT, Direction.INCREASE, false),
        RANGE("range", "射程", 1.0f, BonusKind.FLAT, Direction.INCREASE, true),
        IMPACT("impact", "冲击", 0.2f, BonusKind.FLAT, Direction.INCREASE, false),
        BLAST_RADIUS("blast_radius", "爆炸半径", 0.4f, BonusKind.FLAT, Direction.INCREASE, true),
        DRAW_TIME("draw_time", "拉弓时间", 0.01f, BonusKind.PERCENT, Direction.REDUCE, false),
        CHARGE_TIME("charge_time", "蓄力时间", 0.008f, BonusKind.PERCENT, Direction.REDUCE, false);

        /** 增益量纲：百分比（乘算）或平增值（加算）。 */
        public enum BonusKind { PERCENT, FLAT }

        /** 增益方向：REDUCE=该属性越短/越小越好（时间、散布）；INCREASE=越大越好（速度、格数）。 */
        public enum Direction { REDUCE, INCREASE }

        private final String name;
        private final String label;
        private final float perPoint;
        private final BonusKind kind;
        private final Direction direction;
        /** 本 MOD 当前是否有应用点（false=仅保留数值，待对应武器/系统实装）。 */
        private final boolean applicable;

        MasterworkStat(String name, String label, float perPoint, BonusKind kind,
                       Direction direction, boolean applicable) {
            this.name = name;
            this.label = label;
            this.perPoint = perPoint;
            this.kind = kind;
            this.direction = direction;
            this.applicable = applicable;
        }

        @Override public String getSerializedName() { return this.name; }
        public String label() { return this.label; }
        public float perPoint() { return this.perPoint; }
        public BonusKind kind() { return this.kind; }
        public Direction direction() { return this.direction; }
        public boolean applicable() { return this.applicable; }

        /** 名称解析（未知值回退 {@link #RANGE}，兼容旧存档的 damage/magazine/recoil）。 */
        public static MasterworkStat byName(String name) {
            return switch (name) {
                case "stability" -> STABILITY;
                case "handling" -> HANDLING;
                case "reload" -> RELOAD;
                case "velocity" -> VELOCITY;
                case "shield_duration" -> SHIELD_DURATION;
                case "impact" -> IMPACT;
                case "blast_radius" -> BLAST_RADIUS;
                case "draw_time" -> DRAW_TIME;
                case "charge_time" -> CHARGE_TIME;
                case null, default -> RANGE;
            };
        }

        public static final Codec<MasterworkStat> CODEC =
            Codec.STRING.xmap(MasterworkStat::byName, MasterworkStat::getSerializedName);
    }

    private static <T> Codec<List<T>> list(Codec<T> c) { return c.listOf(); }

    public static final Codec<WeaponPerkData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        ResourceLocation.CODEC.optionalFieldOf("archetype").forGetter(w -> java.util.Optional.ofNullable(w.archetype)),
        ResourceLocation.CODEC.optionalFieldOf("barrel").forGetter(w -> java.util.Optional.ofNullable(w.barrel)),
        ResourceLocation.CODEC.optionalFieldOf("magazine").forGetter(w -> java.util.Optional.ofNullable(w.magazine)),
        list(ResourceLocation.CODEC).optionalFieldOf("trait1", List.of()).forGetter(WeaponPerkData::trait1),
        Codec.INT.optionalFieldOf("trait1_selected", 0).forGetter(WeaponPerkData::trait1Selected),
        list(ResourceLocation.CODEC).optionalFieldOf("trait2", List.of()).forGetter(WeaponPerkData::trait2),
        Codec.INT.optionalFieldOf("trait2_selected", 0).forGetter(WeaponPerkData::trait2Selected),
        list(ResourceLocation.CODEC).optionalFieldOf("origin_trait", List.of()).forGetter(WeaponPerkData::originTrait),
        Codec.INT.optionalFieldOf("origin_selected", 0).forGetter(WeaponPerkData::originSelected),
        Codec.INT.optionalFieldOf("masterwork_tier", 0).forGetter(WeaponPerkData::masterworkTier),
        Codec.INT.optionalFieldOf("masterwork_progress", 0).forGetter(WeaponPerkData::masterworkProgress),
        Codec.INT.optionalFieldOf("masterwork_kills", 0).forGetter(WeaponPerkData::masterworkKills),
        MasterworkStat.CODEC.optionalFieldOf("masterwork_stat", MasterworkStat.RANGE).forGetter(WeaponPerkData::masterworkStat),
        list(ResourceLocation.CODEC).optionalFieldOf("mods", List.of()).forGetter(WeaponPerkData::mods)
    ).apply(inst, (a, b, m, t1, s1, t2, s2, o, so, mt, mp, mk, ms, mods) ->
        new WeaponPerkData(a.orElse(null), b.orElse(null), m.orElse(null),
            t1, s1, t2, s2,
            o, so, mt, mp, mk, ms, mods)));

    public static final StreamCodec<ByteBuf, WeaponPerkData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private static int safeIdx(int idx, int size) {
        return idx < 0 || idx >= size ? 0 : idx;
    }

    /** 当前激活的 trait id（越界/空安全）。 */
    public ResourceLocation selectedTrait1() { return pick(trait1, trait1Selected); }
    public ResourceLocation selectedTrait2() { return pick(trait2, trait2Selected); }
    public ResourceLocation selectedOrigin() { return pick(originTrait, originSelected); }

    private static ResourceLocation pick(List<ResourceLocation> list, int idx) {
        return list == null || list.isEmpty() ? null : list.get(safeIdx(idx, list.size()));
    }

    /** 仅替换大师杰作三元组（阶/阶内进度/总击杀），其余槽位原样保留（W5.2）。 */
    public WeaponPerkData withMasterwork(int tier, int progress, int kills) {
        return new WeaponPerkData(archetype, barrel, magazine,
            trait1, trait1Selected, trait2, trait2Selected,
            originTrait, originSelected,
            tier, progress, kills, masterworkStat, mods);
    }

    /** 仅替换聚焦属性（W5.3 调试命令 / W5.4 掉落内定用）。 */
    public WeaponPerkData withMasterworkStat(MasterworkStat stat) {
        return new WeaponPerkData(archetype, barrel, magazine,
            trait1, trait1Selected, trait2, trait2Selected,
            originTrait, originSelected,
            masterworkTier, masterworkProgress, masterworkKills,
            stat == null ? MasterworkStat.RANGE : stat, mods);
    }

    public WeaponPerkData withSelection(int column, int index) {
        return new WeaponPerkData(archetype, barrel, magazine,
            trait1, column == 1 ? index : trait1Selected, trait2, column == 2 ? index : trait2Selected,
            originTrait, column == 3 ? index : originSelected,
            masterworkTier, masterworkProgress, masterworkKills, masterworkStat, mods);
    }

    /** Empty instance. */
    public static WeaponPerkData empty() {
        return new WeaponPerkData(null, null, null, List.of(), 0, List.of(), 0, List.of(), 0, 0, 0, 0, MasterworkStat.RANGE, List.of());
    }
}
