package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Weighted kills bank progress. Each tier requires a free, explicit server-side confirmation. */
public final class MasterworkTracker {

    /** W5.3：达到该阶才在 tooltip 显示总击杀计数（GDD §6：5 阶解锁击杀计数器）。 */
    public static final int KILL_COUNTER_TIER = 5;

    private MasterworkTracker() {
    }

    /**
     * 击杀结算：按该枪对该生物的权重累加进度，达标后由整备界面确认。
     *
     * @return 结算结果（未携带 perk 数据的武器返回 {@code null}）。
     */
    public static Result onKill(ItemStack gun, ResourceLocation gunId, LivingEntity dead) {
        return apply(gun, WeaponPerkRegistry.masterworkWeight(gunId, entityId(dead)), true);
    }

    /** 直接累加加权进度（调试命令 /d2 mw add 用；不计入总击杀）。 */
    public static Result addProgress(ItemStack gun, int weight) {
        return apply(gun, weight, false);
    }

    private static Result apply(ItemStack gun, int weight, boolean countKill) {
        WeaponPerkData data = gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null) {
            return null;
        }
        int maxTier = MasterworkConfig.maxTier();
        int tier = Math.max(0, data.masterworkTier());
        int progress = Math.max(0, data.masterworkProgress());
        int kills = (int) Math.min(Integer.MAX_VALUE, (long) Math.max(0, data.masterworkKills()) + (countKill ? 1 : 0));

        int gained = 0;
        if (tier < maxTier) {
            gained = Math.max(0, weight);
            progress = (int) Math.min(Integer.MAX_VALUE, (long) progress + gained);
        }

        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(), data.withMasterwork(tier, progress, kills));
        return new Result(tier, progress, kills, gained, tier >= maxTier);
    }

    public static boolean confirm(ItemStack gun, int expectedTier) {
        WeaponPerkData data = gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null || data.masterworkTier() != expectedTier || expectedTier < 0
            || expectedTier >= MasterworkConfig.maxTier()
            || data.masterworkProgress() < MasterworkConfig.killsPerTier()) return false;
        int tier = expectedTier + 1;
        int progress = tier == MasterworkConfig.maxTier() ? 0
            : data.masterworkProgress() - MasterworkConfig.killsPerTier();
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(), data.withMasterwork(tier, progress, data.masterworkKills()));
        return true;
    }

    /** 阶内进度百分比（0–100），满阶返回 100。 */
    public static int progressPercent(WeaponPerkData data) {
        if (data == null) {
            return 0;
        }
        if (data.masterworkTier() >= MasterworkConfig.maxTier()) {
            return 100;
        }
        int threshold = MasterworkConfig.killsPerTier();
        return Math.max(0, Math.min(100, Math.round(data.masterworkProgress() * 100f / threshold)));
    }

    /** 阶内进度文本（如 {@code 32/100}），满阶显示 MAX。 */
    public static String progressText(WeaponPerkData data) {
        if (data == null) {
            return "0/" + MasterworkConfig.killsPerTier();
        }
        if (data.masterworkTier() >= MasterworkConfig.maxTier()) {
            return "MAX";
        }
        return data.masterworkProgress() + "/" + MasterworkConfig.killsPerTier();
    }

    /** 直接写入阶数/进度（调试命令 /d2 mw set 用）。 */
    public static void setTier(ItemStack gun, int tier, int progress) {
        WeaponPerkData data = gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null) {
            return;
        }
        int maxTier = MasterworkConfig.maxTier();
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),
            data.withMasterwork(Math.max(0, Math.min(maxTier, tier)),
                Math.max(0, progress),
                Math.max(0, data.masterworkKills())));
    }

    /** 设置聚焦属性（调试命令 /d2 mw stat 用；正式流程在掉落时内定，见 W5.4）。 */
    public static void setStat(ItemStack gun, WeaponPerkData.MasterworkStat stat) {
        WeaponPerkData data = gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null || stat == null) {
            return;
        }
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(), data.withMasterworkStat(stat));
    }

    /** 整备确认成功后通知，物品同步由实际持有容器负责。 */
    public static void announceLevelUp(ServerPlayer player, ItemStack gun) {
        WeaponPerkData data = gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        String stat = data.masterworkStat() == null
            ? "?" : data.masterworkStat().getSerializedName();
        player.sendSystemMessage(Component.literal("[Destiny2Mod] 大师杰作 ★" + data.masterworkTier()
            + "（" + stat + " +" + data.masterworkTier() + "）"));
        player.displayClientMessage(Component.literal("★ 大师杰作 " + data.masterworkTier()), true);
    }

    private static ResourceLocation entityId(LivingEntity entity) {
        if (entity == null) {
            return null;
        }
        EntityType<?> type = entity.getType();
        return type == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(type);
    }

    /** 单次击杀结算结果。 */
    public record Result(int tier, int progress, int kills, int gained, boolean maxed) {
    }
}
