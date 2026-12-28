package com.atlanticpho.destiny2mod.client.tooltip;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.inventory.tooltip.GunTooltip;
import com.mojang.datafixers.util.Either;
import java.util.List;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 枪械 tooltip 整卡配色与布局（参考 ColorTooltips 方案）。
 * - GatherComponents：把本 mod 的 GunTooltip 组件移到 tooltip 第一项，
 *   移除原版物品名行（避免与详情卡头部重复），头部由 ClientGunTooltip.renderImage 画不透明稀有度底色。
 * - Color：整卡背景设为半透明稀有度色 + 稀有度边框（头部以下区域）。
 */
public final class GunTooltipColorHandler {

    private GunTooltipColorHandler() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(GunTooltipColorHandler::onGatherComponents);
        NeoForge.EVENT_BUS.addListener(GunTooltipColorHandler::onTooltipColor);
    }

    private static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        Rarity rarity = event.getItemStack().get(ModDataComponents.RARITY.get());
        if (rarity == null) {
            return;
        }
        List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
        if(event.getItemStack().getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece){
            if(elements.stream().anyMatch(e->e.right().orElse(null) instanceof com.atlanticpho.destiny2mod.inventory.tooltip.ArmorTooltip))return;
            removeItemName(event,elements);
            elements.add(0,Either.right(new com.atlanticpho.destiny2mod.inventory.tooltip.ArmorTooltip(event.getItemStack())));return;
        }
        // 找到本 mod 的 GunTooltip 组件（getTooltipImage 提供）
        int index = -1;
        for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).right().map(c -> c instanceof GunTooltip).orElse(false)) {
                index = i;
                break;
            }
        }
        if (index <= 0) {
            return;
        }
        // 把 GunTooltip 移到最前面（索引 0），并移除原版物品名行（原索引 0 文本行）
        Either<FormattedText, TooltipComponent> gunTooltip = elements.remove(index);
        removeItemName(event,elements);
        elements.add(0, gunTooltip);
    }

    private static void removeItemName(RenderTooltipEvent.GatherComponents event,List<Either<FormattedText,TooltipComponent>> elements) {
        if (!elements.isEmpty() && elements.get(0).left()
                .map(text -> text.getString().equals(event.getItemStack().getHoverName().getString())).orElse(false)) {
            elements.remove(0);
        }
    }

    private static void onTooltipColor(RenderTooltipEvent.Color event) {
        Rarity rarity = event.getItemStack().get(ModDataComponents.RARITY.get());
        if (rarity == null) {
            return;
        }
        // 头部以下区域：半透明稀有度色背景 + 稀有度边框（满阶大师杰作→金边，W5.3）
        event.setBackground(tooltipBackgroundFor(rarity));
        int border = ClientGunTooltip.borderColorFor(rarity,
            com.atlanticpho.destiny2mod.perk.MasterworkBonus.isMaxed(event.getItemStack()) || (event.getItemStack().get(ModDataComponents.ARMOR_DATA.get()) instanceof com.atlanticpho.destiny2mod.armor.D2ArmorData a && a.masterworkLevel()==5));
        event.setBorderStart(border);
        event.setBorderEnd(border);
    }

    /** 头部以下背景：稀有度色暗化（半透明，文字可读）。 */
    private static int tooltipBackgroundFor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> 0x8A404040;
            case UNCOMMON -> 0x8A1B3A1B;
            case RARE -> 0x8A0D2A5C;
            case LEGENDARY -> 0x8A3D0E5C;
            case EXOTIC -> 0x8A4D3701;
        };
    }
}
