package com.atlanticpho.destiny2mod.armor;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/** Approved base armor only. Toughness, durability and foreign equipment retain their own rules. */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class ArmorDefense {
    public static int points(ArmorSlot slot, int tier) {
        int t = Math.clamp(tier, 1, 5);
        return switch (slot) {
            case HEAD -> t <= 2 ? 2 : 3;
            case CHEST -> t == 1 ? 6 : t <= 3 ? 7 : 8;
            case LEGS -> t <= 2 ? 5 : 6;
            default -> 0;
        };
    }

    private static AttributeModifier[] plate(String name,int... amounts){
        var id=ResourceLocation.withDefaultNamespace("armor."+name);
        var result=new AttributeModifier[9];
        for(int amount:amounts)result[amount]=new AttributeModifier(id,amount,AttributeModifier.Operation.ADD_VALUE);
        return result;
    }
    private static final AttributeModifier[] HEAD=plate("helmet",0,2,3),CHEST=plate("chestplate",0,6,7,8),LEGS=plate("leggings",0,5,6);
    @SubscribeEvent public static void attributes(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof D2PlateItem item)) return;
        var slot = item.armorSlot();
        var data = event.getItemStack().get(ModDataComponents.ARMOR_DATA.get());
        var options=switch(slot){
            case HEAD->HEAD;case CHEST->CHEST;case LEGS->LEGS;
            default->throw new IllegalArgumentException("Non-plate armor");
        };
        int amount=data==null?0:points(slot,data.exotic()?5:data.tier());
        event.replaceModifier(Attributes.ARMOR,options[amount],EquipmentSlotGroup.bySlot(slot.vanilla));
    }
}
