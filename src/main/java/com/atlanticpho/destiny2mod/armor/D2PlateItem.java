package com.atlanticpho.destiny2mod.armor;

import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.*;
import net.minecraft.network.chat.Component;
import java.util.List;

/** D2 plate armor. ArmorDefense supplies tier armor points; material retains existing durability rules. */
public final class D2PlateItem extends ArmorItem implements D2ArmorPiece {
    private final ArmorSlot slot;
    public D2PlateItem(ArmorSlot slot,Properties props) {
        super(ArmorMaterials.IRON,switch(slot){case HEAD->Type.HELMET;case CHEST->Type.CHESTPLATE;case LEGS->Type.LEGGINGS;default->throw new IllegalArgumentException();},props);
        this.slot=slot;
    }
    public ArmorSlot armorSlot(){return slot;}
    @Override public boolean canEquip(ItemStack stack,EquipmentSlot target,LivingEntity entity) {
        return target==slot.vanilla && ArmorEquipment.canEquip(entity,slot,stack) && super.canEquip(stack,target,entity);
    }
    @Override public net.minecraft.resources.ResourceLocation getArmorTexture(ItemStack stack,Entity entity,EquipmentSlot slot,ArmorMaterial.Layer layer,boolean inner) {
        var data=stack.get(com.atlanticpho.destiny2mod.component.ModDataComponents.ARMOR_DATA.get());
        return ArmorVisuals.texture(data==null?GuardianClass.TITAN:data.guardianClass(),inner);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        if(!ArmorEquipment.canEquip(player,slot,player.getItemInHand(hand)))return InteractionResultHolder.fail(player.getItemInHand(hand));
        return super.use(level,player,hand);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag) {
        super.appendHoverText(stack,context,lines,flag);ArmorItems.tooltip(stack,lines);
    }
}
