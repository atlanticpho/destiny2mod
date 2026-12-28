package com.atlanticpho.destiny2mod.equipment;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.SlotType;
import com.atlanticpho.destiny2mod.light.LightConfig;
import com.atlanticpho.destiny2mod.light.LightLevelCalculator;
import com.atlanticpho.destiny2mod.light.LootLightGenerator;
import com.atlanticpho.destiny2mod.light.PlayerLightData;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import java.util.List;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 装备生成器（整合设计方案 3.2 / 3.4）。
 * 输入稀有度 / 槽位 / 玩家光等，输出带光等、Perk、异域特性的 ItemStack。
 * 光等通过 LootLightGenerator 计算；武器使用枪械 Perk 池，护甲使用正式 D2ArmorData。
 */
public final class EquipmentGenerator {
    public static ItemStack generate(Rarity rarity, SlotType slot, int playerLight, int lightCap) {
        return generate(rarity, slot, playerLight, lightCap, GuardianClass.TITAN);
    }

    public static ItemStack generate(Rarity rarity, SlotType slot, int playerLight, int lightCap, GuardianClass clazz) {
        return build(rarity, slot, LootLightGenerator.generate(playerLight, rarity, lightCap), null, null, null, clazz);
    }

    public static ItemStack generateFixedLight(Rarity rarity, SlotType slot, int light, GuardianClass clazz) {
        return build(rarity, slot, light, null, null, null, clazz);
    }

    public static ItemStack generateFixedLight(Rarity rarity, SlotType slot, int light) {
        return build(rarity, slot, light);
    }

    public static ItemStack generateRandomRarity(ServerPlayer player, SlotType slot) {
        Rarity rarity = rollRarity(false);
        int playerLight = LightLevelCalculator.computeLightLevel(player);
        int cap = PlayerLightData.getCap(player);
        return build(rarity,slot,LootLightGenerator.generate(playerLight,rarity,cap),null,null,null,player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),player);
    }

    /**
     * 怪物掉落：按击杀上下文（维度/实体/结构）roll 武器 Tier。
     * 正式护甲沿用相同 Tier 上下文，职业跟随获奖玩家。
     */
    public static ItemStack rollMonsterDrop(ServerPlayer player, boolean elite,
                                            ServerLevel level, BlockPos pos, EntityType<?> killedType) {
        SlotType slot = randomSlot();
        Rarity rarity = rollRarity(elite);
        int playerLight = LightLevelCalculator.computeLightLevel(player);
        int cap = PlayerLightData.getCap(player);
        return build(rarity, slot, LootLightGenerator.generate(playerLight, rarity, cap),
            level, pos, killedType, player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),player);
    }

    private static ItemStack build(Rarity rarity, SlotType slot, int light) {
        return build(rarity, slot, light, null, null, null, GuardianClass.TITAN);
    }

    /**
     * 核心构建。击杀上下文（level/pos/killedType）为空时表示命令/测试产出：
     * 武器 Tier 固定取 commandTier；非空时按 tier_config.json 规则 roll，
     * 且异域（EXOTIC）武器强制 exoticTier（T5）。
     */
    private static ItemStack build(Rarity rarity, SlotType slot, int light,
                                   ServerLevel level, BlockPos pos, EntityType<?> killedType, GuardianClass clazz) {
        return build(rarity,slot,light,level,pos,killedType,clazz,null);
    }
    private static ItemStack build(Rarity rarity, SlotType slot,int light,ServerLevel level,BlockPos pos,
                                   EntityType<?> killedType,GuardianClass clazz,ServerPlayer owner){
        return build(rarity,slot,light,level,pos,killedType,clazz,owner,null);
    }

    public static ItemStack legendaryCache(ServerPlayer player) {
        var random=LightConfig.random();
        var clazz=player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        int light=LootLightGenerator.generate(LightLevelCalculator.computeLightLevel(player),
                Rarity.LEGENDARY,PlayerLightData.getCap(player));
        if(random.nextBoolean()){
            var guns=GunItem.randomDropPool().stream().map(java.util.function.Supplier::get)
                    .filter(i->i instanceof GunItem gun&&gun.getFixedRarity()==Rarity.LEGENDARY).toList();
            if(!guns.isEmpty())return build(Rarity.LEGENDARY,SlotType.WEAPON,light,player.serverLevel(),
                    player.blockPosition(),null,clazz,player,guns.get(random.nextInt(guns.size())));
        }
        var slots=ArmorSlot.values();
        return ArmorItems.create(slots[random.nextInt(slots.length)],3,clazz,
                com.atlanticpho.destiny2mod.ghost.GhostMods.roll(player,random),light,random);
    }

    private static ItemStack build(Rarity rarity, SlotType slot, int light, ServerLevel level, BlockPos pos,
                                   EntityType<?> killedType, GuardianClass clazz, ServerPlayer owner, Item selectedGun){
        ItemStack stack;
        if (slot == SlotType.WEAPON) {
            // 武器掉落：从有 gunData 的枪物品随机选一把（一把枪 = 一个物品 = 一个 gunId = 一份 gunData）。
            // 稀有度固定不 roll（sweetbusiness=EXOTIC、mindbenders=LEGENDARY）；roll 该枪 perk 池。
            Item gunItem = selectedGun!=null?selectedGun:GunItem.randomGunItem().get();
            ItemStack gunStack = new ItemStack(gunItem);
            IGun iGun = IGun.getIGunOrNull(gunStack);
            if (iGun == null) {
                return ItemStack.EMPTY;
            }
            Rarity fixedRarity = gunItem instanceof GunItem gi ? gi.getFixedRarity() : rarity;
            gunStack.set(ModDataComponents.RARITY.get(), fixedRarity);
            // 物品名称着色（MC 1.21 DataComponents.RARITY 驱动）
            gunStack.set(net.minecraft.core.component.DataComponents.RARITY,
                gunItem instanceof GunItem gi2 ? gi2.toMcRarity() : net.minecraft.world.item.Rarity.COMMON);
            // GUN_AMMO 组件缺失时 getCurrentAmmoCount 会回退为满弹，无需在此预填
            int tier;
            if (level != null && killedType != null) {
                tier = TierDropConfig.rollTier(level, pos, killedType);
                if (fixedRarity == Rarity.EXOTIC) {
                    tier = TierDropConfig.exoticTier();
                }
            } else {
                tier = selectedGun!=null?3:TierDropConfig.commandTier();
            }
            if (fixedRarity == Rarity.EXOTIC) tier = TierDropConfig.exoticTier();
            var source = level == null ? net.minecraft.resources.ResourceLocation.parse("destiny2mod:command")
                : level.dimension().location();
            gunStack.set(ModDataComponents.WEAPON_PERK_DATA.get(), WeaponPerkRegistry.roll(
                iGun.getGunId(gunStack), fixedRarity,
                new com.atlanticpho.destiny2mod.perk.WeaponRollContext(tier, source, List.of(), LightConfig.random())));
            gunStack.set(ModDataComponents.WEAPON_SOURCE.get(), source.toString());
            gunStack.set(ModDataComponents.TIER.get(), tier);
            gunStack.set(ModDataComponents.LIGHT_LEVEL.get(), light);
            stack = gunStack;
        } else {
            ArmorSlot armorSlot = switch (slot) {
                case HELMET -> ArmorSlot.HEAD;
                case CHESTPLATE -> ArmorSlot.CHEST;
                case LEGGINGS -> ArmorSlot.LEGS;
                case GAUNTLETS -> ArmorSlot.GAUNTLET;
                case CLASS_ITEM -> ArmorSlot.CLASS_ITEM;
                default -> null;
            };
            // Vanilla/foreign boots remain usable, but there is no generated D2 boot item.
            if (armorSlot == null) return ItemStack.EMPTY;
            int tier = level == null ? TierDropConfig.commandTier() : TierDropConfig.rollTier(level, pos, killedType);
            if (rarity == Rarity.EXOTIC) {
                if (armorSlot != ArmorSlot.CHEST || clazz != GuardianClass.TITAN) return ItemStack.EMPTY;
                return ArmorItems.create(owner,"actium_war_rig", armorSlot, 5, light, LightConfig.random());
            }
            // Use the real set's fixed rarity; do not recolor a generic placeholder.
            stack = ArmorItems.create(armorSlot, tier, clazz,
                com.atlanticpho.destiny2mod.ghost.GhostMods.roll(owner,LightConfig.random()), light, LightConfig.random());
        }
        return stack;
    }

    private static SlotType randomSlot() {
        SlotType[] all={SlotType.HELMET,SlotType.CHESTPLATE,SlotType.LEGGINGS,SlotType.GAUNTLETS,SlotType.CLASS_ITEM,SlotType.WEAPON};
        return all[LightConfig.random().nextInt(all.length)];
    }

    // 光等奖励档位权重；实际装备稀有度由正式枪械或护甲套装决定。
    private static Rarity rollRarity(boolean elite) {
        int roll = LightConfig.random().nextInt(100);
        if (!elite) {
            if (roll < 40) return Rarity.COMMON;
            if (roll < 70) return Rarity.UNCOMMON;
            if (roll < 90) return Rarity.RARE;
            return Rarity.LEGENDARY;
        } else {
            if (roll < 20) return Rarity.COMMON;
            if (roll < 50) return Rarity.UNCOMMON;
            if (roll < 80) return Rarity.RARE;
            return Rarity.LEGENDARY;
        }
    }

}
