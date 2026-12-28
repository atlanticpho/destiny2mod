package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat;
import net.minecraft.world.item.ItemStack;

/**
 * 大师杰作十阶增益读取（W5.3）：聚焦属性在掉落时确定，每阶按该属性的 {@link MasterworkStat#perPoint()} 累加，
 * 十阶封顶（+10 档）。
 *
 * <pre>
 * 稳定性/操控/装填/弹速/护盾时长 +1%；射程 +1；
 * 冲击（仅爆炸武器）+0.2；爆炸半径（仅爆炸武器）+0.4；
 * 拉弓时间（仅弓）+1%；蓄力时间（融合/线性）+0.8%。
 * </pre>
 *
 * 用法：
 * <ul>
 *   <li>{@code MasterworkBonus.multiplier(stack, Stat.RELOAD)} — 百分比类，聚焦命中时返回
 *       {@code 1±tier×perPoint}，否则 1（时间类 REDUCE 返回小于 1 的乘数）。</li>
 *   <li>{@code MasterworkBonus.flat(stack, Stat.RANGE)} — 平增类，聚焦命中时返回
 *       {@code tier×perPoint}，否则 0。</li>
 * </ul>
 */
public final class MasterworkBonus {

    private MasterworkBonus() {
    }

    /** 该武器的聚焦属性（无 perk 数据或满阶前也返回；未设置时回退 RANGE）。 */
    public static MasterworkStat stat(ItemStack stack) {
        WeaponPerkData data = stack == null ? null : stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null || data.masterworkStat() == null) {
            return MasterworkStat.RANGE;
        }
        return data.masterworkStat();
    }

    /** 当前阶数（0–10）。 */
    public static int tier(ItemStack stack) {
        WeaponPerkData data = stack == null ? null : stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null) {
            return 0;
        }
        return Math.max(0, Math.min(MasterworkConfig.maxTier(), data.masterworkTier()));
    }

    /** 是否已达十阶封顶（金边 + 多杀光球的触发条件）。 */
    public static boolean isMaxed(ItemStack stack) {
        return stack != null && tier(stack) >= MasterworkConfig.maxTier();
    }

    /**
     * 百分比类增益的乘数：聚焦属性命中时返回 {@code 1 ± tier×perPoint}，
     * REDUCE 方向（时间/散布）返回小于 1，INCREASE 方向（速度/时长）返回大于 1；未命中返回 1。
     */
    public static float multiplier(ItemStack stack, MasterworkStat target) {
        if (stack == null || target == null || target.kind() != MasterworkStat.BonusKind.PERCENT) {
            return 1f;
        }
        if (stat(stack) != target) {
            return 1f;
        }
        float amount = tier(stack) * target.perPoint();
        return target.direction() == MasterworkStat.Direction.REDUCE ? 1f - amount : 1f + amount;
    }

    /**
     * 平增类增益值：聚焦命中时返回 {@code tier×perPoint}（如射程 +1/阶），否则 0。
     */
    public static float flat(ItemStack stack, MasterworkStat target) {
        if (stack == null || target == null || target.kind() != MasterworkStat.BonusKind.FLAT) {
            return 0f;
        }
        if (stat(stack) != target) {
            return 0f;
        }
        return tier(stack) * target.perPoint();
    }

    /** 聚焦属性在当前阶的加成文本（tooltip 用，如 {@code 射程 +7}）。 */
    public static String bonusText(ItemStack stack) {
        if (stack == null) {
            return "";
        }
        MasterworkStat s = stat(stack);
        int t = tier(stack);
        if (t <= 0) {
            return s.label();
        }
        if (s.kind() == MasterworkStat.BonusKind.PERCENT) {
            float pct = t * s.perPoint() * 100f;
            return String.format("%s %s%.1f%%", s.label(), s.direction() == MasterworkStat.Direction.REDUCE ? "-" : "+", pct);
        }
        float v = t * s.perPoint();
        return s.label()+" +"+(v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v));
    }
}
