package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.component.AmmoType;
import com.atlanticpho.destiny2mod.component.BulletType;
import com.atlanticpho.destiny2mod.component.FireMode;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat;
import com.atlanticpho.destiny2mod.component.WeaponPerkSlot;
import com.atlanticpho.destiny2mod.perk.MasterworkBonus;
import com.atlanticpho.destiny2mod.perk.WeaponPerk;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 枪械属性统一读取（GDD 单一数据源）。
 * 替代已移除的 GUN_STATS 快照层：所有属性运行时从 gunData（data/guns/&lt;gun_id&gt;.json）读取，
 * Perk 作为动态 modifier 叠加（对应 TACZ 原版 AttachmentCacheProperty 系统）。
 * 弹药/换弹/spinup 等运行时状态仍存物品/玩家组件。
 */
public final class GunDataAccess {
    private static final ResourceLocation MOUNTAINTOP=ResourceLocation.fromNamespaceAndPath("destiny2_gunpack","mountaintop");

    /** Reading an item must not initialize its projectile's entity data accessors. */
    public static boolean isMountaintop(ItemStack stack) {
        var gun=IGun.getIGunOrNull(stack);
        return gun!=null&&MOUNTAINTOP.equals(gun.getGunId(stack));
    }

    private GunDataAccess() {
    }

    /** 该物品绑定的枪械 gunData（从 gunId 查索引）。 */
    public static Optional<GunData> gunData(ItemStack stack) {
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) {
            return Optional.empty();
        }
        ResourceLocation gunId = iGun.getGunId(stack);
        return TimelessAPI.getCommonGunIndex(gunId).map(index -> index.getGunData());
    }

    /** 基础伤害（gunData bullet.damage × perk 倍率）。 */
    public static float damage(ItemStack stack) {
        return gunData(stack)
            .map(d -> d.getBulletData().getDamageAmount() * com.atlanticpho.destiny2mod.combat.RarityDamageConversion.ratio(d, com.atlanticpho.destiny2mod.combat.RarityDamageConversion.rarity(stack)) * perkDamageMultiplier(stack))
            .orElse(0f);
    }

    /** 爆头倍率（gunData extra_damage.head_shot_multiplier，无则 1.0）。 */
    public static float headShotMultiplier(ItemStack stack) {
        return gunData(stack)
            .map(d -> {
                var extra = d.getBulletData().getExtraDamage();
                return extra != null ? extra.getHeadShotMultiplier() : 1.0f;
            }).orElse(1.0f);
    }

    /** 基础伤害（不含 perk）。 */
    public static float baseDamage(ItemStack stack) {
        return exportedBaseDamage(stack) * com.atlanticpho.destiny2mod.combat.RarityDamageConversion.ratio(stack);
    }

    /** Exported values are the reference for absolute distance-falloff columns.
     * Never divide these columns by the configurable, already scaled damage. */
    public static float exportedBaseDamage(ItemStack stack) {
        return gunData(stack).map(d -> d.getBulletData().getDamageAmount()).orElse(0f);
    }

    /** 射击间隔（tick）：60000/rpm/50（rpm 含附件缓存；spin_up 起步值在冷却链动态计算）。 */
    public static int fireRateTicks(ItemStack stack) {
        return gunData(stack).map(d -> {
            int rpm = Math.round(d.getRoundsPerMinute(fireMode(stack,d)) * com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(stack, "fire_rate"));
            return Math.max(1, Math.round(60000f / Math.max(1, rpm) / 50f*com.atlanticpho.destiny2mod.perk.SharedPerkEffects.fireInterval(stack)));
        }).orElse(20);
    }

    /** 弹匣容量（gunData ammoAmount）。 */
    public static int magazineSize(ItemStack stack) {
        return gunData(stack).map(d -> Math.max(1, Math.round(d.getAmmoAmount() * com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(stack, "magazine"))
            +com.atlanticpho.destiny2mod.perk.RollTrait.BIPOD.value(stack,1,1))).orElse(0);
    }

    /** 换弹时长（tick）：按当前弹匣/膛内状态选择空仓或战术时长。 */
    public static int reloadTicks(ItemStack stack) {
        return reloadTicks(stack, null);
    }

    /** Original initial-investment gameplay clock, before the instance's speed
     * modifiers. Only an owned, decoded reload table can separate the clip tail. */
    public static double originalReloadSeconds(ItemStack stack) {
        return gunData(stack).map(d -> {
            IGun gun = IGun.getIGunOrNull(stack);
            boolean tactical = gun != null && (gun.getCurrentAmmoCount(stack) > 0
                || (d.getBolt() != com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.OPEN_BOLT && gun.hasBulletInBarrel(stack)));
            return d.getSegmentedReload() != null || d.getSourceReloadTiming() == null ? Double.NaN
                : d.getSourceReloadTiming().originalSeconds(d.getSourceInventoryHash(), tactical);
        }).orElse(Double.NaN);
    }

    public static boolean hasNativeMagazineCompletion(ItemStack stack) {
        return gunData(stack).map(d -> d.getSegmentedReload() == null && d.getSourceReloadTiming() != null
            && d.getSourceReloadTiming().hasCompletion(d.getSourceInventoryHash())).orElse(false);
    }

    public static int magazineFeedTicks(ItemStack stack, int fullTicks) {
        return gunData(stack).map(d -> d.getSourceReloadTiming() == null ? fullTicks
            : d.getSourceReloadTiming().feedTicks(d.getSourceInventoryHash(), fullTicks)).orElse(fullTicks);
    }

    public static int magazineReadyTicks(ItemStack stack, int fullTicks) {
        return gunData(stack).map(d -> d.getSourceReloadTiming() == null ? fullTicks
            : d.getSourceReloadTiming().readyTicks(d.getSourceInventoryHash(), fullTicks)).orElse(fullTicks);
    }

    /** 换弹时长（含运行时不法之徒加速）。 */
    public static int reloadTicks(ItemStack stack, net.minecraft.world.entity.player.Player holder) {
        return gunData(stack).map(d -> {
            if(d.getSegmentedReload()!=null)
            return GunItem.reloadTotalTicks(stack, holder, Math.max(1, magazineSize(stack) - stack.getOrDefault(ModDataComponents.GUN_AMMO.get(), 0)));
            IGun gun = IGun.getIGunOrNull(stack);
            boolean tactical = gun != null && (gun.getCurrentAmmoCount(stack) > 0
                || (d.getBolt() != com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.OPEN_BOLT && gun.hasBulletInBarrel(stack)));
            var feed = d.getReloadData().getFeed();
            float seconds = tactical ? feed.getTacticalTime() : feed.getEmptyTime();
            if (d.getSourceReloadTiming() != null) seconds = d.getSourceReloadTiming().seconds(stack, tactical, seconds);
            int base = Math.max(1, Math.round(seconds * 20f));
            return perkReloadTicks(stack, base, holder);
        }).orElse(0);
    }

    public static AmmoType ammoType(ItemStack stack) {
        return gunData(stack).map(d -> ammoIdToType(d.getAmmoId())).orElse(AmmoType.PRIMARY);
    }

    public static com.atlanticpho.destiny2mod.component.WeaponElement element(ItemStack stack) {
        return com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.element(stack,stack.getOrDefault(ModDataComponents.WEAPON_ELEMENT.get(),
            gunData(stack).map(d -> d.getElement()).orElse(com.atlanticpho.destiny2mod.component.WeaponElement.KINETIC)));
    }

    public static BulletType bulletType(ItemStack stack) {
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) return BulletType.PROJECTILE;
        return TimelessAPI.getCommonGunIndex(gun.getGunId(stack))
            .map(index -> "trace_rifle".equals(index.getType()) ? BulletType.HITSCAN : BulletType.PROJECTILE)
            .orElse(BulletType.PROJECTILE);
    }

    /** 弹速（blocks/tick）；HITSCAN 返回 0。含大师杰作聚焦弹速（+1%/阶）。 */
    public static float bulletSpeed(ItemStack stack) {
        var gun = IGun.getIGunOrNull(stack);
        if(gun==null)return 0;
        var index = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElse(null);
        if(index==null||"trace_rifle".equals(index.getType()))return 0;
        float base=Math.max(0,index.getGunData().getBulletData().getSpeed())/20f;
        return base * MasterworkBonus.multiplier(stack, MasterworkStat.VELOCITY);
    }

    public static double bulletGravity(ItemStack stack) {
        var gun = IGun.getIGunOrNull(stack);
        if(gun==null)return 0;
        var index = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElse(null);
        if(index==null||"trace_rifle".equals(index.getType()))return 0;
        var bullet=index.getGunData().getBulletData();
        return bullet.getSpeed()>0?bullet.getGravity():0;
    }

    /** 有效射程（格）：life × speed（≥30）+ 大师杰作聚焦射程（+1/阶）。 */
    public static double range(ItemStack stack) {
        double base = gunData(stack)
            .map(d -> Math.max(30.0, d.getBulletData().getLifeSecond() * d.getBulletData().getSpeed()))
            .orElse(30.0);
        return base * com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(stack, "range") + MasterworkBonus.flat(stack, MasterworkStat.RANGE);
    }

    public static double falloffDistance(ItemStack stack, double distance) {
        return Math.max(0, distance - MasterworkBonus.flat(stack, MasterworkStat.RANGE))
            / com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(stack, "range");
    }

    public static double effectiveRange(ItemStack stack) {
        double base = gunData(stack).map(d -> {
            var extra = d.getBulletData().getExtraDamage();
            return extra != null && extra.getDamageAdjust() != null && !extra.getDamageAdjust().isEmpty()
                ? (double) extra.getDamageAdjust().getFirst().getDistance()
                : Math.max(30.0, d.getBulletData().getLifeSecond() * d.getBulletData().getSpeed());
        }).orElse(30.0);
        return base * com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(stack, "range")
            + MasterworkBonus.flat(stack, MasterworkStat.RANGE);
    }

    /** 射击模式（gunData fire_mode 列表，当前索引由 GUN_FIRE_MODE 组件指定）。 */
    public static com.atlanticpho.destiny2mod.api.item.gun.FireMode fireMode(ItemStack stack) {
        Optional<GunData> opt = gunData(stack);
        if (opt.isEmpty()) {
            return com.atlanticpho.destiny2mod.api.item.gun.FireMode.UNKNOWN;
        }
        return fireMode(stack,opt.get());
    }
    private static com.atlanticpho.destiny2mod.api.item.gun.FireMode fireMode(ItemStack stack,GunData data){
        List<com.atlanticpho.destiny2mod.api.item.gun.FireMode> modes = data.getFireModeSet();
        if (modes == null || modes.isEmpty()) {
            return com.atlanticpho.destiny2mod.api.item.gun.FireMode.UNKNOWN;
        }
        int idx = stack.getOrDefault(ModDataComponents.GUN_FIRE_MODE.get(), 0);
        return modes.get(Math.floorMod(idx, modes.size()));
    }

    /** 切换射击模式（fireSelect：在 gunData fire_mode 列表内循环）。 */
    public static void cycleFireMode(ItemStack stack) {
        gunData(stack).ifPresent(d -> {
            List<com.atlanticpho.destiny2mod.api.item.gun.FireMode> modes = d.getFireModeSet();
            if (modes == null || modes.isEmpty()) {
                return;
            }
            int idx = stack.getOrDefault(ModDataComponents.GUN_FIRE_MODE.get(), 0);
            stack.set(ModDataComponents.GUN_FIRE_MODE.get(), (idx + 1) % modes.size());
        });
    }

    /** 设置射击模式为指定模式（不存在则忽略）。 */
    public static void setFireMode(ItemStack stack, com.atlanticpho.destiny2mod.api.item.gun.FireMode mode) {
        gunData(stack).ifPresent(d -> {
            List<com.atlanticpho.destiny2mod.api.item.gun.FireMode> modes = d.getFireModeSet();
            if (modes == null) {
                return;
            }
            int idx = modes.indexOf(mode);
            if (idx >= 0) {
                stack.set(ModDataComponents.GUN_FIRE_MODE.get(), idx);
            }
        });
    }

    public static com.atlanticpho.destiny2mod.api.item.gun.FireMode toApiFireMode(FireMode mode) {
        return switch (mode) {
            case SEMI -> com.atlanticpho.destiny2mod.api.item.gun.FireMode.SEMI;
            case AUTO -> com.atlanticpho.destiny2mod.api.item.gun.FireMode.AUTO;
            case BURST -> com.atlanticpho.destiny2mod.api.item.gun.FireMode.BURST;
            default -> com.atlanticpho.destiny2mod.api.item.gun.FireMode.UNKNOWN;
        };
    }

    public static FireMode fromApiFireMode(com.atlanticpho.destiny2mod.api.item.gun.FireMode mode) {
        return switch (mode) {
            case SEMI -> FireMode.SEMI;
            case AUTO -> FireMode.AUTO;
            case BURST -> FireMode.BURST;
            default -> FireMode.AUTO;
        };
    }

    // ===== 弹药类型换算 =====

    public static AmmoType ammoIdToType(ResourceLocation ammoId) {
        if (ammoId == null) {
            return AmmoType.PRIMARY;
        }
        String path = ammoId.getPath();
        if (path.contains("special")) {
            return AmmoType.SPECIAL;
        }
        if (path.contains("heavy")) {
            return AmmoType.HEAVY;
        }
        return AmmoType.PRIMARY;
    }

    // ===== Perk modifier（对应 TACZ AttachmentCacheProperty） =====

    /** perk 伤害倍率：静态加成（框架/弹膛/弹匣/Trait）。 */
    public static float perkDamageMultiplier(ItemStack stack) {
        return com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(stack, "damage");
    }

    /** perk 伤害倍率（含运行时事件型 Trait）：狂暴叠层 / 杀戮弹夹 / 以一敌百。 */
    public static float perkDamageMultiplier(ItemStack stack, net.minecraft.world.entity.player.Player holder) {
        float mult = perkDamageMultiplier(stack);
        if (holder instanceof net.minecraft.server.level.ServerPlayer sp) {
            mult += runtimeDamageBonus(sp, stack);
            mult *= com.atlanticpho.destiny2mod.perk.SharedPerkEffects.damage(stack,sp.level().getGameTime());
            mult *= com.atlanticpho.destiny2mod.combat.RenegadesExotics.damageMultiplier(stack,sp.level().getGameTime());
        }
        return mult;
    }

    /** 运行时事件型伤害加成：狂暴（rampage 层数×11%）、杀戮弹夹（+30%）、以一敌百（+35%）。 */
    private static float runtimeDamageBonus(net.minecraft.server.level.ServerPlayer sp, ItemStack stack) {
        com.atlanticpho.destiny2mod.perk.PlayerPerkState state =
            com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.stateFor(sp, stack);
        WeaponPerkData perks = stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        return com.atlanticpho.destiny2mod.perk.TraitEffects.damageBonus(perks,state,sp.level().getGameTime());
    }

    /** perk 装填速度（含运行时不法之徒加速）：静态装填 perk + KILL_RELOAD 击杀后 +40%。 */
    public static int perkReloadTicks(ItemStack stack, int baseTicks) {
        return perkReloadTicks(stack, baseTicks, null);
    }

    /** perk 装填速度：静态装填 perk + 不法之徒（KILL_RELOAD 击杀后）运行时加速。 */
    public static int perkReloadTicks(ItemStack stack, int baseTicks, net.minecraft.world.entity.player.Player holder) {
        return Math.max(1, Math.round(baseTicks * perkReloadScalar(stack, holder)));
    }

    /** Unquantized duration multiplier for independently timed source stages. */
    public static float perkReloadScalar(ItemStack stack, net.minecraft.world.entity.player.Player holder) {
        WeaponPerkData data = stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        float speed = com.atlanticpho.destiny2mod.perk.WeaponStats.sum(stack, "reload_speed");
        // Activated reload traits use their configured duration reduction.
        if (holder instanceof net.minecraft.server.level.ServerPlayer sp) {
            com.atlanticpho.destiny2mod.perk.PlayerPerkState state =
                com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.stateFor(sp, stack);
            if (state.outlawUntil() > sp.level().getGameTime()
                && com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.hasType(data, "KILL_RELOAD")
                && !com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(stack,"outlaw",1168162263L,1347741687L)) {
                speed += (float)com.atlanticpho.destiny2mod.perk.TraitEffects.number(data,"KILL_RELOAD","reload_speed",.4);
            }
        }
        // 大师杰作聚焦装填（-1%/阶，REDUCE 方向 → 乘数 <1）
        float masterwork = MasterworkBonus.multiplier(stack, MasterworkStat.RELOAD);
        float result=(1.0f - speed) * com.atlanticpho.destiny2mod.perk.SharedPerkEffects.reloadScalar(stack) * masterwork * (holder==null?1:com.atlanticpho.destiny2mod.armor.ArmorStatRules.reload(com.atlanticpho.destiny2mod.armor.ArmorEffects.value(holder,com.atlanticpho.destiny2mod.armor.ArmorStat.WEAPONS)));
        if(holder!=null&&holder.hasEffect(com.atlanticpho.destiny2mod.ability.VoidStatusEffects.PROWL))result*=.8f;
        return Float.isFinite(result)?Math.max(.05f,result):1;
    }

    /** Owned initial duration, then current sockets, handling and live perk scalars. */
    public static float aimSeconds(ItemStack stack) {
        var gun=gunData(stack).orElse(null);
        float base=gun==null?.5f:gun.getAimTime();
        if(gun!=null&&gun.getNativePerkStats()!=null){
            double initial=gun.getNativePerkStats().valueFor(stack,"aim",true);
            if(Double.isFinite(initial)&&initial>0)base=(float)initial;
        }
        return Math.max(0.05f, base * com.atlanticpho.destiny2mod.perk.WeaponStats.actionTime(stack,"aim"));
    }

    /** 散布度数（inaccuracy，越小越准）：gunData 基础值 × 大师杰作聚焦稳定性（-1%/阶）。 */
    public static float inaccuracy(ItemStack stack, float baseInaccuracy) {
        return Math.max(0f, baseInaccuracy * com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(stack,"accuracy") * Math.max(.1f, 1 - com.atlanticpho.destiny2mod.perk.WeaponStats.sum(stack, "accuracy")) * MasterworkBonus.multiplier(stack, MasterworkStat.STABILITY));
    }
}
