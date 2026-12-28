package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.api.item.builder.GunItemBuilder;
import com.atlanticpho.destiny2mod.api.item.gun.GunItemManager;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.equipment.EquipmentGenerator;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.SlotType;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.component.*;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_equipment_policy")
@PrefixGameTestTemplate(false)
public final class EquipmentPolicyTests {
    private static void check(boolean v,String message){if(!v)throw new AssertionError(message);}
    private static ItemStack gun(){return new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());}
    private static ItemEnchantments enchants(GameTestHelper h){
        var values=new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        values.set(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING),3);
        return values.toImmutable();
    }
    private static void unenchanted(ItemStack s,String path){
        check(!s.has(DataComponents.ENCHANTMENTS)&&!s.has(DataComponents.STORED_ENCHANTMENTS),path+": component persisted");
        check(!s.isEnchanted(),path+": enchanted flag");
    }
    @GameTest(template="empty") public static void removedRegistrationsAndExactGunFactory(GameTestHelper h){
        for(String id:new String[]{"destiny_gun","destiny_helmet","destiny_chestplate","destiny_leggings","destiny_boots","destiny_class_item"})
            check(!BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("destiny2mod",id)),"placeholder registered: "+id);
        check(GunItemManager.getGunItemRegistryObject("default")==null,"default fallback remains");
        for(var holder:GunItemManager.getAllGunItems()){
            var item=(GunItem)holder.value();var id=item.getGunId(new ItemStack(item));
            var created=GunItemBuilder.create().setId(id).build();
            check(created.is(item),"factory substituted gun: "+id);
        }
        check(GunItemManager.forGunId(ResourceLocation.parse("destiny2mod:missing"))==null,"unknown resolved");
        h.succeed();
    }
    @GameTest(template="empty") public static void realArmorSlotsClassAndNoBootFallback(GameTestHelper h){
        for(var clazz:GuardianClass.values())for(var slot:new SlotType[]{SlotType.HELMET,SlotType.GAUNTLETS,SlotType.CHESTPLATE,SlotType.LEGGINGS,SlotType.CLASS_ITEM}){
            var s=EquipmentGenerator.generateFixedLight(Rarity.LEGENDARY,slot,231,clazz);
            check(s.getItem() instanceof D2ArmorPiece,"formal armor missing: "+slot);
            check(s.get(ModDataComponents.ARMOR_DATA.get()).guardianClass()==clazz,"wrong class: "+clazz);
            check(s.get(ModDataComponents.LIGHT_LEVEL.get())==231,"lost light");
        }
        check(EquipmentGenerator.generateFixedLight(Rarity.COMMON,SlotType.BOOTS,100).isEmpty(),"placeholder boots generated");
        check(EquipmentGenerator.generateFixedLight(Rarity.EXOTIC,SlotType.HELMET,100).isEmpty(),"invented exotic");
        check(EquipmentGenerator.generateFixedLight(Rarity.EXOTIC,SlotType.CHESTPLATE,100,GuardianClass.HUNTER).isEmpty(),"wrong-class exotic");
        var exotic=EquipmentGenerator.generateFixedLight(Rarity.EXOTIC,SlotType.CHESTPLATE,100,GuardianClass.TITAN);
        check(exotic.get(ModDataComponents.ARMOR_DATA.get()).setId().equals("actium_war_rig"),"actual exotic missing");
        for(int i=0;i<20;i++)check(EquipmentGenerator.generateFixedLight(Rarity.LEGENDARY,SlotType.WEAPON,100).getItem() instanceof GunItem,"real weapon roll failed");
        h.succeed();
    }
    @GameTest(template="empty") public static void gunComponentWritesAndLoadsBlocked(GameTestHelper h){
        var s=gun();var e=enchants(h);var registry=h.getLevel().registryAccess();
        s.set(ModDataComponents.LIGHT_LEVEL.get(),247);s.set(DataComponents.CUSTOM_NAME,Component.literal("policy fixture"));
        var before=s.copy();
        s.set(DataComponents.ENCHANTMENTS,e);unenchanted(s,"set");
        s.set(DataComponents.STORED_ENCHANTMENTS,e);unenchanted(s,"stored");
        var enchantment=registry.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING);
        s.enchant(enchantment,3);unenchanted(s,"enchant");
        EnchantmentHelper.updateEnchantments(s,m->m.set(enchantment,3));unenchanted(s,"helper");
        s.applyComponents(DataComponentPatch.builder().set(DataComponents.ENCHANTMENTS,e).set(DataComponents.STORED_ENCHANTMENTS,e).build());unenchanted(s,"patch");
        s.applyComponents(DataComponentMap.builder().set(DataComponents.ENCHANTMENTS,e).build());unenchanted(s,"map");
        check(ItemStack.isSameItemSameComponents(s,before),"unrelated weapon data changed");
        var book=new ItemStack(Items.ENCHANTED_BOOK);book.set(DataComponents.STORED_ENCHANTMENTS,e);book.set(DataComponents.ENCHANTMENTS,e);
        var encoded=(CompoundTag)book.save(registry);encoded.putString("id",BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
        var loaded=ItemStack.parse(registry,encoded).orElseThrow();unenchanted(loaded,"NBT load");
        check(s.getEnchantmentLevel(enchantment)==0&&s.getAllEnchantments(registry.lookupOrThrow(Registries.ENCHANTMENT)).isEmpty(),"gameplay enchantment query");
        check(!s.isEnchantable()&&!s.supportsEnchantment(enchantment)&&!s.isPrimaryItemFor(enchantment),"table/command eligibility");
        h.succeed();
    }
    @GameTest(template="empty") public static void realAnvilSurvivalCreativeAndForeignControls(GameTestHelper h){
        var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"EnchantPolicy"));player.giveExperienceLevels(100);
        var e=enchants(h);
        for(var mode:new GameType[]{GameType.SURVIVAL,GameType.CREATIVE}){
            player.setGameMode(mode);
            var menu=new AnvilMenu(0,player.getInventory());var book=new ItemStack(Items.ENCHANTED_BOOK);book.set(DataComponents.STORED_ENCHANTMENTS,e);
            menu.getSlot(0).set(gun());menu.getSlot(1).set(book.copy());menu.createResult();
            check(menu.getSlot(2).getItem().isEmpty(),"anvil gun accepted in "+mode);
            menu.getSlot(0).set(new ItemStack(Items.IRON_CHESTPLATE));menu.createResult();
            check(menu.getSlot(2).getItem().isEnchanted(),"vanilla armor broken in "+mode);
            menu.getSlot(0).set(new ItemStack(Items.DIAMOND_SWORD));menu.createResult();
            check(menu.getSlot(2).getItem().isEnchanted(),"vanilla weapon broken in "+mode);
        }
        var armor=ArmorItems.create(ArmorSlot.HEAD,2,GuardianClass.TITAN,ArmorArchetype.GUNNER,222,new java.util.Random(7));
        var data=armor.get(ModDataComponents.ARMOR_DATA.get());armor.set(DataComponents.ENCHANTMENTS,e);
        check(armor.isEnchanted()&&armor.get(ModDataComponents.ARMOR_DATA.get()).equals(data),"D2 armor enchantments/data damaged");
        var protection=h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION);
        armor.enchant(protection,4);check(armor.getTagEnchantments().getLevel(protection)==4,"pending protection policy changed existing behavior");
        var loaded=ItemStack.parse(h.getLevel().registryAccess(),armor.save(h.getLevel().registryAccess())).orElseThrow();
        check(ItemStack.isSameItemSameComponents(armor,loaded),"armor save/load lost enchantments");
        h.succeed();
    }
}
