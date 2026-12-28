package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.difficulty.*;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_equipment_policy")
@PrefixGameTestTemplate(false)
public final class ConfirmedBalanceTests {
    private static void check(boolean v, String message) { if (!v) throw new AssertionError(message); }
    private static void near(double actual, double expected) { check(Math.abs(actual - expected) < .0001, actual + " != " + expected); }
    private static FakePlayer player(GameTestHelper h) {
        var p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "BalanceTest")) {
            @Override public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) { return false; }
        };
        try {
            var spawnProtection = net.minecraft.server.level.ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
            spawnProtection.setAccessible(true); spawnProtection.setInt(p, 0);
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(), GuardianClass.TITAN);
        p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(), 0f);
        return p;
    }
    private static ItemStack powered(Item item, int power) {
        var stack = new ItemStack(item); stack.set(ModDataComponents.LIGHT_LEVEL.get(), power); return stack;
    }
    private static void fourArmor(FakePlayer p) {
        p.setItemSlot(EquipmentSlot.HEAD, powered(Items.IRON_HELMET, 100));
        p.setItemSlot(EquipmentSlot.CHEST, powered(Items.IRON_CHESTPLATE, 100));
        p.setItemSlot(EquipmentSlot.LEGS, powered(Items.IRON_LEGGINGS, 100));
        p.setItemSlot(EquipmentSlot.FEET, powered(Items.IRON_BOOTS, 100));
    }
    private static ItemStack armor(ArmorSlot slot, int tier, int light) {
        return ArmorItems.create(slot, tier, GuardianClass.TITAN, ArmorArchetype.GUNNER, light, new Random(2));
    }

    @GameTest(template = "empty") public static void zeroPaddingAndAllNineHotbarSlots(GameTestHelper h) {
        var p = player(h); near(LightLevelCalculator.computeLightLevel(p), 0);
        fourArmor(p); near(LightLevelCalculator.computeLightLevel(p), 80);
        p.getInventory().setItem(8, powered(Items.BOW, 100)); near(LightLevelCalculator.computeLightLevel(p), 100);
        p.getInventory().setItem(4, powered(Items.IRON_SWORD, 300)); near(LightLevelCalculator.computeLightLevel(p), 120);
        p.getInventory().setItem(9, powered(Items.CROSSBOW, 2000));
        p.getInventory().setItem(1, powered(Items.APPLE, 2000));
        p.getInventory().setItem(2, powered(Items.DIAMOND_PICKAXE, 2000));
        p.setItemSlot(EquipmentSlot.OFFHAND, powered(Items.TRIDENT, 2000));
        for (int i = 0; i < 9; i++) { p.getInventory().selected = i; near(LightLevelCalculator.computeLightLevel(p), 120); }
        p.getInventory().getItem(4).set(ModDataComponents.LIGHT_LEVEL.get(), 100);
        near(LightLevelCalculator.computeLightLevel(p), 100);
        p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY); near(LightLevelCalculator.computeLightLevel(p), 80);
        p.getInventory().setItem(4, ItemStack.EMPTY); p.getInventory().setItem(8, ItemStack.EMPTY);
        near(LightLevelCalculator.computeLightLevel(p), 60);
        p.getInventory().clearContent(); p.getInventory().setItem(7, powered(ModRegistry.SWEET_BUSINESS_GUN.get(), 100));
        near(LightLevelCalculator.computeLightLevel(p), 20); h.succeed();
    }

    @GameTest(template = "empty") public static void sixArmorSlotsAndInvalidEquipment(GameTestHelper h) {
        var p = player(h);
        for (var slot : ArmorSlot.values()) ArmorEquipment.set(p, slot, armor(slot, 1, 100));
        p.setItemSlot(EquipmentSlot.FEET, powered(Items.DIAMOND_BOOTS, 100));
        p.getInventory().setItem(8, powered(Items.TRIDENT, 100));
        check(LightLevelCalculator.compute(p).validCount() == 7, "six armor and one weapon");
        near(LightLevelCalculator.computeLightLevel(p), 100);
        ArmorEquipment.get(p, ArmorSlot.GAUNTLET).set(ModDataComponents.LIGHT_LEVEL.get(), 250);
        near(LightLevelCalculator.computeLightLevel(p), 120);
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(), GuardianClass.HUNTER);
        near(LightLevelCalculator.computeLightLevel(p), 40); // wrong-class armor excluded, boots remain.
        p.setItemSlot(EquipmentSlot.HEAD, powered(Items.APPLE, 900));
        near(LightLevelCalculator.computeLightLevel(p), 40); h.succeed();
    }

    @GameTest(template = "empty") public static void armorAttributesUseTierAndPreserveForeignArmor(GameTestHelper h) {
        int[][] expected = {{2,6,5}, {2,7,5}, {3,7,6}, {3,8,6}, {3,8,6}};
        var slots = new ArmorSlot[]{ArmorSlot.HEAD, ArmorSlot.CHEST, ArmorSlot.LEGS};
        for (int tier = 1; tier <= 5; tier++) for (int i = 0; i < slots.length; i++) {
            var stack = armor(slots[i], tier, 100);
            var entries = stack.getAttributeModifiers().modifiers().stream().filter(e -> e.attribute().equals(Attributes.ARMOR)).toList();
            check(entries.size() == 1, "iron armor was added twice");
            near(entries.getFirst().modifier().amount(), expected[tier-1][i]);
            check(entries.getFirst().slot().test(slots[i].vanilla), "wrong attribute slot");
            stack.set(ModDataComponents.LIGHT_LEVEL.get(), 2000);
            near(stack.getAttributeModifiers().modifiers().stream().filter(e -> e.attribute().equals(Attributes.ARMOR)).findFirst().orElseThrow().modifier().amount(), expected[tier-1][i]);
        }
        var vanilla = new ItemStack(Items.DIAMOND_CHESTPLATE);
        near(vanilla.getAttributeModifiers().modifiers().stream().filter(e -> e.attribute().equals(Attributes.ARMOR)).findFirst().orElseThrow().modifier().amount(), 8);
        for (var slot : new ArmorSlot[]{ArmorSlot.GAUNTLET, ArmorSlot.CLASS_ITEM})
            check(armor(slot, 5, 100).getAttributeModifiers().modifiers().stream().noneMatch(e -> e.attribute().equals(Attributes.ARMOR)), "extra curio armor");
        h.succeed();
    }

    @GameTest(template = "empty") public static void realProtectionCapAndSharedProviderAreAppliedOnce(GameTestHelper h) {
        var p = player(h); fourArmor(p);
        var protection = h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION);
        for (var stack : p.getArmorSlots()) stack.enchant(protection, 4);
        var source = p.damageSources().generic();
        near(EnchantmentHelper.getDamageProtection(h.getLevel(), p, source), 7.5); // 30%, no per-level retuning.
        float before = p.getHealth(); p.hurt(source, 10);
        near(before - p.getHealth(), 7); // FakePlayer's equipment attributes have not ticked in this fixture.
        Consumer<SharedProtectionEvent> listener = e -> { if (e.getEntity() == p) e.setCombinedReduction(.95); };
        NeoForge.EVENT_BUS.addListener(listener);
        try {
            near(EnchantmentHelper.getDamageProtection(h.getLevel(), p, source), 20);
            p.invulnerableTime = 0; p.setHealth(p.getMaxHealth()); before = p.getHealth();
            p.hurt(source, 10); near(before - p.getHealth(), 2);
            // Mods can use the same layer without any enchantment present.
            for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) p.setItemSlot(slot, ItemStack.EMPTY);
            near(EnchantmentHelper.getDamageProtection(h.getLevel(), p, source), 20);
            p.invulnerableTime = 0; p.setHealth(p.getMaxHealth()); before = p.getHealth();
            p.hurt(p.damageSources().fellOutOfWorld(), 10); near(before - p.getHealth(), 10);
        } finally { NeoForge.EVENT_BUS.unregister(listener); }
        for (var stack : p.getInventory().items) check(stack.isEmpty(), "protection generated items");
        h.succeed();
    }

    @GameTest(template = "empty") public static void sourceSpecificProtectionAndNonPlayerControl(GameTestHelper h) {
        var p = player(h); fourArmor(p);
        var registry = h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (var stack : p.getArmorSlots()) stack.enchant(registry.getOrThrow(Enchantments.FIRE_PROTECTION), 4);
        near(EnchantmentHelper.getDamageProtection(h.getLevel(), p, p.damageSources().generic()), 0);
        near(EnchantmentHelper.getDamageProtection(h.getLevel(), p, p.damageSources().inFire()), 20);
        var zombie = EntityType.ZOMBIE.create(h.getLevel());
        for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var stack = p.getItemBySlot(slot).copy(); stack.enchant(registry.getOrThrow(Enchantments.PROTECTION), 4); zombie.setItemSlot(slot, stack);
        }
        near(EnchantmentHelper.getDamageProtection(h.getLevel(), zombie, zombie.damageSources().generic()), 16);
        h.succeed();
    }

    @GameTest(template = "empty") public static void activityCeilingKeepsFullDeficitAndZeroPowerStillScales(GameTestHelper h) {
        int[] actual = {300,400,500,600}, effective = {300,400,500,500};
        for (int i = 0; i < actual.length; i++) near(DamageScaler.effectiveLight(actual[i], 550, 50), effective[i]);
        near(DamageScaler.effectiveLight(0, 550, 50), 0);
        near(DamageScaler.effectiveLight(600, 550, -1), 600);
        near(DamageScaler.effectiveLight(600, 550, 0), 550);
        var p = player(h); var victim = EntityType.COW.create(h.getLevel());
        EnemyAttachmentTypes.setLight(victim, 550);
        float before = victim.getHealth(); victim.hurt(p.damageSources().playerAttack(p), 2);
        near(before - victim.getHealth(), 2 * DamageScaler.dealMultiplier(-550));
        h.succeed();
    }

    @GameTest(template = "empty") public static void approvedCurvesAreActiveWithFullDifference(GameTestHelper h) {
        near(DamageScaler.overpoweredDeal(0, 100), 1); near(DamageScaler.overpoweredTake(0, 100), 1);
        near(DamageScaler.overpoweredDeal(100, 100), 1.75); near(DamageScaler.overpoweredTake(100, 100), .75);
        near(DamageScaler.overpoweredDeal(10000, 100), 2.5); near(DamageScaler.overpoweredTake(10000, 100), .5);
        check(DamageScaler.overpoweredDeal(200, 100) > DamageScaler.overpoweredDeal(100, 100), "early hard cap");
        near(DifficultyConfig.overpowerHalfDistance(), 100);
        near(DifficultyConfig.underpowerHalfDistance(), 100);
        near(DamageScaler.dealMultiplier(100), 1.75); near(DamageScaler.takeMultiplier(100), .75);
        near(DamageScaler.dealMultiplier(-100), .55); near(DamageScaler.takeMultiplier(-100), 2);
        near(DamageScaler.dealMultiplier(-50), .7363961); near(DamageScaler.takeMultiplier(-50), 1.5857864);
        near(DamageScaler.dealMultiplier(-250), .2590990); near(DamageScaler.takeMultiplier(-250), 2.6464466);
        near(DamageScaler.dealMultiplier(Integer.MIN_VALUE), .1); near(DamageScaler.takeMultiplier(Integer.MIN_VALUE), 3);
        near(DamageScaler.dealMultiplier(Integer.MAX_VALUE), 2.5); near(DamageScaler.takeMultiplier(Integer.MAX_VALUE), .5);
        near(DamageScaler.dealMultiplier(0), 1); near(DamageScaler.takeMultiplier(0), 1);
        float lastOutput = DamageScaler.dealMultiplier(-1000), lastIncoming = DamageScaler.takeMultiplier(-1000);
        for (int diff = -999; diff <= 1000; diff++) {
            float output = DamageScaler.dealMultiplier(diff), incoming = DamageScaler.takeMultiplier(diff);
            check(output > lastOutput && incoming < lastIncoming, "unexpected plateau/discontinuity at " + diff);
            check(output >= .1 && output <= 2.5 && incoming >= .5 && incoming <= 3, "outside approved bounds");
            lastOutput = output; lastIncoming = incoming;
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void realActivityDamageAndGunSnapshotUseNewCurves(GameTestHelper h) {
        var p = player(h);
        for (int power : new int[]{300, 500, 600}) {
            p.getInventory().setItem(8, powered(Items.BOW, power * 5));
            near(LightLevelCalculator.computeLightLevel(p), power);
            var target = EntityType.COW.create(h.getLevel());
            EnemyAttachmentTypes.setLight(target, 550);
            target.setData(EnemyAttachmentTypes.ACTIVITY_DEFICIT.get(), 50);
            double output = power == 300 ? .2590990 : .7363961;
            double incoming = power == 300 ? 2.6464466 : 1.5857864;
            float before = target.getHealth();
            target.hurt(p.damageSources().playerAttack(p), 2);
            near(before - target.getHealth(), 2 * output);
            p.invulnerableTime = 0; p.setHealth(p.getMaxHealth()); before = p.getHealth();
            p.hurt(new net.minecraft.world.damagesource.DamageSource(p.damageSources().generic().typeHolder(), target), 2);
            near(before - p.getHealth(), 2 * incoming);
            // A projectile retains the power captured on firing even after hotbar changes.
            var shot = new ShotContext(p.getUUID(), "test", new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get()), 1, power);
            p.getInventory().setItem(8, ItemStack.EMPTY);
            target.invulnerableTime = 0; before = target.getHealth();
            target.hurt(shot.damageSource(p.damageSources().playerAttack(p), false), 2);
            near(before - target.getHealth(), 2 * output);
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void unconfiguredMobsDoNotFollowPlayersAndExplicitPowerPersists(GameTestHelper h) {
        var zombie = EntityType.ZOMBIE.create(h.getLevel());
        EnemyLightHandler.onEntityJoin(new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(zombie, h.getLevel()));
        near(EnemyAttachmentTypes.getLight(zombie), 0);
        EnemyAttachmentTypes.setLight(zombie, 550); zombie.setData(EnemyAttachmentTypes.ACTIVITY_DEFICIT.get(), 50);
        EnemyLightHandler.onEntityJoin(new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(zombie, h.getLevel()));
        near(EnemyAttachmentTypes.getLight(zombie), 550);
        var restored = EntityType.ZOMBIE.create(h.getLevel()); restored.load(zombie.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
        near(EnemyAttachmentTypes.effectivePlayerLight(restored, 600), 500); h.succeed();
    }
}
