package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.ArmorSet;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.equipment.ExoticLimitHandler;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 命运2 装备基类（整合设计方案 3.2）。
 * 默认携带 RARITY 组件；光等与武器特性由 DataComponent 承载，
 * hover 文本按稀有度着色。可装备性由子类实现 Equipable 接口提供。
 */
public class DestinyEquipmentItem extends Item {
    public final SlotType slotType;

    public DestinyEquipmentItem(SlotType slot, Properties props) {
        super(props.stacksTo(1).component(ModDataComponents.RARITY.get(), Rarity.COMMON));
        this.slotType = slot;
    }

    /**
     * 前置拦截：异域装备在同类其他槽位已有异域时，禁止放入（Shift 装备 / 拖拽放入都会先经过这里）。
     */
    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot armorType, LivingEntity entity) {
        if (stack.get(ModDataComponents.RARITY.get()) == Rarity.EXOTIC
            && !ExoticLimitHandler.canEquipExotic(entity, armorType)) {
            return false;
        }
        return super.canEquip(stack, armorType, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Rarity rarity = stack.get(ModDataComponents.RARITY.get());
        if (rarity == null) rarity = Rarity.COMMON;
        tooltip.add(Component.literal("稀有度: " + rarityCN(rarity)).withStyle(rarityColor(rarity)));

        Integer light = stack.get(ModDataComponents.LIGHT_LEVEL.get());
        if (light != null) {
            tooltip.add(Component.literal("光等: " + light).withStyle(ChatFormatting.GOLD));
        }

        // Phase 6: 枪械属性与弹药显示（gunData 唯一数据源 + Perk modifier）。
        if(stack.getItem() instanceof GunItem gi){
            int ammo=gi.getCurrentAmmoCount(stack);
        tooltip.add(Component.literal(String.format(
            "伤害=%.0f 射速=%dt 模式=%s",
            GunDataAccess.damage(stack), GunDataAccess.fireRateTicks(stack),
            GunDataAccess.fireMode(stack).name()))
            .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("弹药=" + ammo + "/" + GunDataAccess.magazineSize(stack))
                .withStyle(ChatFormatting.AQUA));
        }

        // 护甲系列（套装）
        ArmorSet armorSet = stack.get(ModDataComponents.ARMOR_SET.get());
        if (armorSet != null && !armorSet.isEmpty()) {
            com.atlanticpho.destiny2mod.perk.ArmorSetRegistry.ArmorSetDef def =
                com.atlanticpho.destiny2mod.perk.ArmorSetRegistry.get(armorSet.seriesId());
            if (def != null) {
                tooltip.add(Component.literal("套装: " + def.name())
                    .withStyle(ChatFormatting.DARK_AQUA));
            }
        }

        // 武器 perk（GDD 全槽结构）：框架/弹膛/弹匣/双列 Trait/Origin/宗师化/分层
        com.atlanticpho.destiny2mod.component.WeaponPerkData wpd =
            stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (wpd != null) {
            Integer tier = stack.get(ModDataComponents.TIER.get());
            if (tier != null) {
                tooltip.add(Component.literal("分层 T" + tier).withStyle(ChatFormatting.GOLD));
            }
            addPerkIdLine(tooltip, "框架", wpd.archetype());
            addPerkIdLine(tooltip, "弹膛", wpd.barrel());
            addPerkIdLine(tooltip, "弹匣", wpd.magazine());
            addPerkIdLine(tooltip, "特性1", wpd.selectedTrait1());
            addPerkIdLine(tooltip, "特性2", wpd.selectedTrait2());
            addPerkIdLine(tooltip, "起源", wpd.selectedOrigin());
            // W5.2/W5.3：大师杰作阶数 + 聚焦属性增益 + 阶内进度（5 阶起显示击杀计数）
            if (wpd.masterworkTier() > 0 || wpd.masterworkProgress() > 0) {
                StringBuilder mw = new StringBuilder("大师杰作 ★").append(wpd.masterworkTier())
                    .append("（").append(com.atlanticpho.destiny2mod.perk.MasterworkBonus.bonusText(stack));
                if (wpd.masterworkTier() >= com.atlanticpho.destiny2mod.perk.MasterworkTracker.KILL_COUNTER_TIER) {
                    mw.append("，击杀 ").append(wpd.masterworkKills());
                }
                if (!com.atlanticpho.destiny2mod.perk.MasterworkBonus.isMaxed(stack)) {
                    mw.append("，").append(com.atlanticpho.destiny2mod.perk.MasterworkTracker.progressText(wpd));
                }
                tooltip.add(Component.literal(mw.append("）").toString()).withStyle(ChatFormatting.YELLOW));
            }
        }
    }

    private static void addPerkIdLine(List<Component> tooltip, String label, ResourceLocation id) {
        if (id != null) {
            com.atlanticpho.destiny2mod.perk.WeaponPerk def =
                com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.getPerk(id.getPath());
            String name = def != null ? def.name() : id.getPath();
            tooltip.add(Component.literal("◆ " + label + ": " + name)
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    public static ChatFormatting rarityColor(Rarity r) {
        return switch (r) {
            case COMMON -> ChatFormatting.WHITE;
            case UNCOMMON -> ChatFormatting.GREEN;
            case RARE -> ChatFormatting.BLUE;
            case LEGENDARY -> ChatFormatting.DARK_PURPLE;
            case EXOTIC -> ChatFormatting.GOLD;
        };
    }

    public static String rarityCN(Rarity r) {
        return switch (r) {
            case COMMON -> "普通";
            case UNCOMMON -> "罕见";
            case RARE -> "稀有";
            case LEGENDARY -> "传说";
            case EXOTIC -> "异域";
        };
    }
}
