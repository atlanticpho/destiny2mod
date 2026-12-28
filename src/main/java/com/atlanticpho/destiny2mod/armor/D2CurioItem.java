package com.atlanticpho.destiny2mod.armor;

import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import java.util.List;

public final class D2CurioItem extends Item implements D2ArmorPiece,ICurioItem {
    private final ArmorSlot slot;
    public D2CurioItem(ArmorSlot slot,Properties props){super(props.stacksTo(1));this.slot=slot;}
    public ArmorSlot armorSlot(){return slot;}
    @Override public boolean canEquip(SlotContext context,ItemStack stack) {
        return !context.cosmetic() && context.index()==0 && slot.curio.equals(context.identifier())
            && ArmorEquipment.canEquip(context.entity(),slot,stack);
    }
    @Override public boolean canEquipFromUse(SlotContext context,ItemStack stack){return canEquip(context,stack);}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){ArmorItems.tooltip(stack,lines);}
}
