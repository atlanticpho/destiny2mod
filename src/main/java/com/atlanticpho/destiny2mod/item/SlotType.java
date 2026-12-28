package com.atlanticpho.destiny2mod.item;

import net.minecraft.world.entity.EquipmentSlot;

/** 装备槽位类型（整合设计方案 3.2）。CLASS_ITEM 无原生装备槽，仅作物品承载。 */
public enum SlotType {
    HELMET(EquipmentSlot.HEAD),
    CHESTPLATE(EquipmentSlot.CHEST),
    LEGGINGS(EquipmentSlot.LEGS),
    BOOTS(EquipmentSlot.FEET),
    GAUNTLETS(null),
    CLASS_ITEM(null),
    WEAPON(EquipmentSlot.MAINHAND);

    private final EquipmentSlot equipmentSlot;

    SlotType(EquipmentSlot equipmentSlot) {
        this.equipmentSlot = equipmentSlot;
    }

    public EquipmentSlot equipmentSlot() {
        return equipmentSlot;
    }

    public boolean equippable() {
        return equipmentSlot != null;
    }
}
