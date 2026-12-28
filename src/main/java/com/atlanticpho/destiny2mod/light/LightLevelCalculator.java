package com.atlanticpho.destiny2mod.light;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

/** One character power: hotbar weapons 20%, at least four armor contributions 80%. */
public final class LightLevelCalculator {
    public static final TagKey<Item> WEAPONS = TagKey.create(Registries.ITEM, ResourceLocation.parse("destiny2mod:light_weapons"));
    public static final TagKey<Item> EXCLUDED_WEAPONS = TagKey.create(Registries.ITEM, ResourceLocation.parse("destiny2mod:light_weapon_exclusions"));
    public static final TagKey<Item> ARMOR = TagKey.create(Registries.ITEM, ResourceLocation.parse("destiny2mod:light_armor"));
    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static boolean isWeapon(ItemStack stack) {
        if (stack.isEmpty() || stack.is(EXCLUDED_WEAPONS)) return false;
        return stack.getItem() instanceof GunItem || stack.getItem() instanceof SwordItem
            || stack.getItem() instanceof ProjectileWeaponItem || stack.getItem() instanceof TridentItem || stack.is(WEAPONS);
    }

    private static final ArmorSlot[] EXTRA_SLOTS={ArmorSlot.GAUNTLET,ArmorSlot.CLASS_ITEM};
    public static int computeLightLevel(Player player) { return compute(player,null); }

    public static LightResult compute(Player player) {
        LightResult[] details=new LightResult[1];
        compute(player,details);
        return details[0];
    }
    private static int compute(Player player,LightResult[] details) {
        long weaponSum = 0, armorSum = 0;
        int weapons = 0, armor = 0;
        for (int i = 0; i < 9; i++) {
            var stack = player.getInventory().getItem(i);
            if (!isWeapon(stack)) continue;
            int light = getStackLight(stack);
            if (light <= 0) continue;
            weapons++;
            weaponSum += usableLight(stack, light);
        }
        var valid = ArmorEquipment.validEquipment(player);
        for (var slot : ARMOR_SLOTS) {
            var stack = player.getItemBySlot(slot);
            if (stack.getItem() instanceof D2ArmorPiece piece) {
                if (piece.armorSlot().vanilla != slot || !valid.containsKey(piece.armorSlot())) continue;
            } else {
                var equipable = Equipable.get(stack);
                if (!(stack.getItem() instanceof ArmorItem) && !stack.is(ARMOR)) continue;
                if (equipable != null ? equipable.getEquipmentSlot() != slot : !stack.canEquip(slot, player)) continue;
            }
            int light = getStackLight(stack);
            if (light <= 0) continue;
            armor++;
            armorSum += usableLight(stack, light);
        }
        for (var slot : EXTRA_SLOTS) {
            var stack = valid.get(slot);
            if (stack == null) continue;
            int light = getStackLight(stack);
            if (light <= 0) continue;
            armor++;
            armorSum += usableLight(stack, light);
        }
        long weaponDivisor = Math.max(1, weapons), armorDivisor = Math.max(4, armor);
        int finalLight = (int) ((weaponSum * armorDivisor + 4 * armorSum * weaponDivisor) / (5 * weaponDivisor * armorDivisor));
        if(details==null)return finalLight;
        double weaponAverage = weapons == 0 ? 0 : (double) weaponSum / weapons;
        double armorAverage = (double) armorSum / Math.max(4, armor);
        // Divide last; equivalent to .2 W + .8 A without rounding each group first.
        double weighted = weaponAverage + 4 * armorAverage;
        details[0]=new LightResult(finalLight, weapons + armor, weighted, 5,
            "weapons=" + weapons + ":" + weaponAverage + " armor=" + armor + ":" + armorAverage);
        return finalLight;
    }

    private static int usableLight(ItemStack stack, int light) {
        return stack.getMaxDamage() > 0 && stack.getDamageValue() >= stack.getMaxDamage() ? 0 : light;
    }

    public static int getStackLight(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Integer component = stack.get(ModDataComponents.LIGHT_LEVEL.get());
        return Math.max(0, component != null ? component : LightConfig.placeholderLight(stack.getItem()));
    }

    public record LightResult(int finalLight, int validCount, double sum, double weightSum, String detail) {
        @Override public String toString() {
            return String.format("有效装备=%d, 加权和=%.1f, 权重和=%.1f, 光等=%d | %s", validCount, sum, weightSum, finalLight, detail);
        }
    }
}
