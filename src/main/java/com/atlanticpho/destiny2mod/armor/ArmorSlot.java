package com.atlanticpho.destiny2mod.armor;

import net.minecraft.world.entity.EquipmentSlot;

/** The boots slot remains independent of the five D2 armor slots. */
public enum ArmorSlot {
    HEAD("helmet","头盔",EquipmentSlot.HEAD,null), CHEST("chest","胸甲",EquipmentSlot.CHEST,null),
    LEGS("legs","护腿",EquipmentSlot.LEGS,null), GAUNTLET("gauntlets","护手",null,"gauntlet"),
    CLASS_ITEM("class_item","职业物品",null,"class_item");
    public final String suffix,label,curio;
    public final EquipmentSlot vanilla;
    ArmorSlot(String suffix,String label,EquipmentSlot vanilla,String curio){this.suffix=suffix;this.label=label;this.vanilla=vanilla;this.curio=curio;}
}
