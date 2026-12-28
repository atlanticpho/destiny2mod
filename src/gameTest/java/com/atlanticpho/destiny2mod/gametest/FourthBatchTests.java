package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.network.ArmorRequestPacket;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.BlockPos;
import top.theillusivec4.curios.api.*;
import java.util.*;

@GameTestHolder("destiny2mod")
@PrefixGameTestTemplate(false)
public final class FourthBatchTests {
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static ServerPlayer player(GameTestHelper h) {
        var p=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"ArmorTest")) {
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setPos(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(new BlockPos(1,2,1))));
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);return p;
    }
    private static ItemStack armor(ArmorSlot slot,int tier,GuardianClass clazz) {
        return ArmorItems.create(slot,tier,clazz,ArmorArchetype.GUNNER,100,new Random(slot.ordinal()));
    }
    private static ItemStack exotic(ArmorSlot slot) {
        var stack=armor(slot,5,GuardianClass.TITAN);
        var d=D2ArmorData.roll(5,GuardianClass.TITAN,ArmorArchetype.GUNNER,"",true,"test",new Random(1));
        ArmorItems.write(stack,d);return stack;
    }
    @GameTest(template="empty")
    public static void everyArchetypeRespectsTierBudgets(GameTestHelper h) {
        int[] mins={0,52,58,64,70,75};
        check(ArmorArchetype.values().length==12,"twelve explicit archetypes");
        for(int tier=1;tier<=5;tier++)for(var a:ArmorArchetype.values())for(int seed=0;seed<100;seed++) {
            var d=D2ArmorData.roll(tier,GuardianClass.TITAN,a,"techsec",false,"test",new Random(seed));
            int sum=d.baseStats().stream().mapToInt(Integer::intValue).sum();
            check(sum>=mins[tier] && sum<= (tier==5?75:mins[tier]+5),"tier budget");
            check(d.baseStats().stream().filter(v->v>0).count()==3,"exactly three base stats");
            if(tier==5)check(d.baseStats().get(a.primary)==30 && d.baseStats().get(a.secondary)==25 && d.baseStats().contains(20),"perfect T5");
            check(d.energyCapacity()==(tier>=4?11:10),"energy capacity");
        }
        h.succeed();
    }
    @GameTest(template="empty")
    public static void componentRoundTripAndImmutableLayers(GameTestHelper h) {
        var stack=armor(ArmorSlot.CLASS_ITEM,5,GuardianClass.HUNTER);var d=stack.get(ModDataComponents.ARMOR_DATA.get());
        var grown=d.withGrowth(5,List.of(10,0,0,0,0,0),new D2ArmorData.Tuning(d.tuning().tunedStat(),"balance",-1));
        ArmorItems.write(stack,grown);
        check(grown.baseStats().equals(d.baseStats()),"base unchanged by investment");
        check(grown.effectiveStats().stream().mapToInt(Integer::intValue).sum()==103,"75+15+10+3");
        var restored=ItemStack.parseOptional(h.getLevel().registryAccess(),(net.minecraft.nbt.CompoundTag)stack.save(h.getLevel().registryAccess()));
        check(restored.get(ModDataComponents.ARMOR_DATA.get()).equals(grown),"NBT armor layers");
        check(restored.get(ModDataComponents.GUARDIAN_CLASS.get())==GuardianClass.HUNTER && restored.get(ModDataComponents.TIER.get())==5,"exposed class/tier");
        boolean immutable=false;try{grown.baseStats().set(0,999);}catch(UnsupportedOperationException expected){immutable=true;}
        check(immutable,"immutable stat list");h.succeed();
    }
    @GameTest(template="empty")
    public static void curiosSlotsAndClassAdmission(GameTestHelper h) {
        var p=player(h);var inv=CuriosApi.getCuriosInventory(p).orElseThrow();
        for(var slot:new ArmorSlot[]{ArmorSlot.GAUNTLET,ArmorSlot.CLASS_ITEM}) {
            var handler=inv.getStacksHandler(slot.curio).orElseThrow();check(handler.getStacks().getSlots()==1,"one dedicated slot");
            var correct=armor(slot,1,GuardianClass.TITAN);var wrong=armor(slot,1,GuardianClass.HUNTER);
            var context=new SlotContext(slot.curio,p,0,false,true);
            check(CuriosApi.isStackValid(context,correct) && CuriosApi.getCurio(correct).orElseThrow().canEquip(context),"native curio admission");
            check(!CuriosApi.getCurio(wrong).orElseThrow().canEquip(context),"wrong class blocked by curio capability");
            check(!CuriosApi.getCurio(correct).orElseThrow().canEquip(new SlotContext(slot.curio,p,1,false,true)),"extra index denied");
            check(!CuriosApi.getCurio(correct).orElseThrow().canEquip(new SlotContext(slot.curio,p,0,true,true)),"cosmetic duplication denied");
        }
        var head=armor(ArmorSlot.HEAD,1,GuardianClass.HUNTER);
        check(!head.getItem().canEquip(head,EquipmentSlot.HEAD,p),"vanilla armor slot rejects wrong class");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void fiveSlotStatsExcludeBootsAndRemoveImmediately(GameTestHelper h) {
        var p=player(h);
        for(var slot:ArmorSlot.values())ArmorEquipment.set(p,slot,armor(slot,5,GuardianClass.TITAN));
        check(ArmorEquipment.validEquipment(p).size()==5 && ArmorEquipment.stats(p).get(0)==150,"five slots aggregate");
        var boots=new ItemStack(Items.DIAMOND_BOOTS);ArmorItems.write(boots,D2ArmorData.roll(5,GuardianClass.TITAN,ArmorArchetype.GUNNER,"techsec",false,"test",new Random(0)));
        p.setItemSlot(EquipmentSlot.FEET,boots);
        check(ArmorEquipment.stats(p).get(0)==150 && ArmorEquipment.sets(p).get("techsec")==5,"boots excluded");
        ArmorEquipment.set(p,ArmorSlot.GAUNTLET,ItemStack.EMPTY);
        check(ArmorEquipment.stats(p).get(0)==120 && ArmorEquipment.sets(p).get("techsec")==4,"removal immediately reflected");h.succeed();
    }
    @GameTest(template="empty")
    public static void fourPlusOneAndMixedSets(GameTestHelper h) {
        var p=player(h);for(var slot:ArmorSlot.values())ArmorEquipment.set(p,slot,armor(slot,5,GuardianClass.TITAN));
        ArmorEquipment.set(p,ArmorSlot.CLASS_ITEM,exotic(ArmorSlot.CLASS_ITEM));
        check(ArmorEquipment.sets(p).get("techsec")==4 && ArmorEquipment.validEquipment(p).size()==5,"4+1");
        for(var slot:new ArmorSlot[]{ArmorSlot.HEAD,ArmorSlot.CHEST}) {
            var stack=ArmorEquipment.get(p,slot);var d=D2ArmorData.roll(5,GuardianClass.TITAN,ArmorArchetype.GUNNER,"bushido",false,"test",new Random(0));ArmorItems.write(stack,d);
        }
        check(ArmorEquipment.sets(p).get("techsec")==2 && ArmorEquipment.sets(p).get("bushido")==2,"2+2 independent thresholds");h.succeed();
    }
    @GameTest(template="empty")
    public static void crossSlotExoticLimitAndReturn(GameTestHelper h) {
        var p=player(h);ArmorEquipment.set(p,ArmorSlot.HEAD,exotic(ArmorSlot.HEAD));
        var second=exotic(ArmorSlot.GAUNTLET);var expected=second.copy();
        check(!ArmorEquipment.canEquip(p,ArmorSlot.GAUNTLET,second),"vanilla to curios exotic limit");
        ArmorEquipment.set(p,ArmorSlot.GAUNTLET,second);check(ArmorEquipment.enforce(p),"bypass corrected");
        check(ArmorEquipment.get(p,ArmorSlot.GAUNTLET).isEmpty(),"excess removed");
        check(p.getInventory().items.stream().filter(s->ItemStack.isSameItemSameComponents(s,expected)).mapToInt(ItemStack::getCount).sum()==1,"original returned exactly once");
        check(!ArmorEquipment.enforce(p),"idempotent enforcement");h.succeed();
    }
    @GameTest(template="empty")
    public static void wrongClassBypassReturnsAndClassSelectionIsGuarded(GameTestHelper h) {
        var p=player(h);var wrong=armor(ArmorSlot.CHEST,1,GuardianClass.HUNTER);ArmorEquipment.set(p,ArmorSlot.CHEST,wrong);
        check(ArmorEquipment.stats(p).equals(D2ArmorData.ZERO),"invalid class never grants stats");
        ArmorEquipment.enforce(p);check(ArmorEquipment.get(p,ArmorSlot.CHEST).isEmpty(),"invalid class returned");
        check(ArmorRequestPacket.execute(p,2).equals("职业已选择"),"class changes when empty");
        ArmorEquipment.set(p,ArmorSlot.CHEST,armor(ArmorSlot.CHEST,1,GuardianClass.HUNTER));
        check(!ArmorRequestPacket.execute(p,1).equals("职业已选择"),"cannot reclass equipped armor");
        check(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER,"authoritative class");
        check(!ArmorRequestPacket.execute(p,999).equals("职业已选择"),"invalid packet rejected");h.succeed();
    }
    @GameTest(template="empty")
    public static void curiosAndClassSurviveSave(GameTestHelper h) {
        var p=player(h);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.WARLOCK);
        ArmorEquipment.set(p,ArmorSlot.GAUNTLET,armor(ArmorSlot.GAUNTLET,4,GuardianClass.WARLOCK));
        var inv=CuriosApi.getCuriosInventory(p).orElseThrow();var saved=inv.saveInventory(false);
        var restored=player(h);restored.load(p.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
        CuriosApi.getCuriosInventory(restored).orElseThrow().loadInventory(saved);
        check(restored.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.WARLOCK,"class saved");
        check(ArmorEquipment.get(restored,ArmorSlot.GAUNTLET).get(ModDataComponents.ARMOR_DATA.get()).tier()==4,"curio saved");h.succeed();
    }
    @GameTest(template="empty")
    public static void fiveSlotLightUsesCurios(GameTestHelper h) {
        var p=player(h);for(var slot:ArmorSlot.values())ArmorEquipment.set(p,slot,armor(slot,1,GuardianClass.TITAN));
        check(LightLevelCalculator.compute(p).validCount()==5 && LightLevelCalculator.computeLightLevel(p)==80,"curios light included, missing weapon retains zero share");
        ArmorEquipment.get(p,ArmorSlot.CLASS_ITEM).set(ModDataComponents.LIGHT_LEVEL.get(),200);
        check(LightLevelCalculator.computeLightLevel(p)==96,"independent power field");h.succeed();
    }
    @GameTest(template="empty")
    public static void armorInfusionPreservesAllStatLayers(GameTestHelper h) {
        var p=player(h);var target=armor(ArmorSlot.HEAD,5,GuardianClass.TITAN);var data=target.get(ModDataComponents.ARMOR_DATA.get());
        data=data.withGrowth(5,D2ArmorData.ZERO,new D2ArmorData.Tuning(0,"balance",-1));ArmorItems.write(target,data);
        var material=armor(ArmorSlot.HEAD,1,GuardianClass.TITAN);material.set(ModDataComponents.LIGHT_LEVEL.get(),200);
        var menu=new com.atlanticpho.destiny2mod.menu.InfusionMenu(42,p.getInventory());p.containerMenu=menu;p.experienceLevel=100;
        menu.getSlot(0).set(target);menu.getSlot(1).set(material);menu.getSlot(2).set(new ItemStack(com.atlanticpho.destiny2mod.infusion.InfusionConfig.materialItem(),64));
        check(menu.getSlot(0).mayPlace(target) && menu.canInfuse(),"new armor accepted");menu.infuse(p);
        check(target.get(ModDataComponents.LIGHT_LEVEL.get())==200 && target.get(ModDataComponents.ARMOR_DATA.get()).equals(data),"only light changes");h.succeed();
    }
    @GameTest(template="empty")
    public static void tuningSwapConservesPointsAndDoesNotAccumulate(GameTestHelper h) {
        var d=D2ArmorData.roll(5,GuardianClass.TITAN,ArmorArchetype.GUNNER,"techsec",false,"test",new Random(0));
        var grown=d.withGrowth(5,D2ArmorData.ZERO,new D2ArmorData.Tuning(0,"swap",3));
        check(grown.effectiveStats().stream().mapToInt(Integer::intValue).sum()==90,"swap conserves total");
        check(grown.effectiveStats().equals(grown.effectiveStats()) && d.baseStats().get(0)==30,"repeated reads immutable");
        check(grown.effectiveStats().get(0)==35 && grown.effectiveStats().get(3)==20,"donor transfer");h.succeed();
    }
    @GameTest(template="empty")
    public static void malformedComponentsAreRejectedWithoutThrowing(GameTestHelper h) {
        var d=D2ArmorData.roll(1,GuardianClass.TITAN,ArmorArchetype.GUNNER,"techsec",false,"test",new Random(0));
        var json=D2ArmorData.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE,d).getOrThrow().getAsJsonObject();
        var invalid=json.deepCopy();invalid.addProperty("schema_version",99);
        check(D2ArmorData.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,invalid).error().isPresent(),"future schema rejected");
        invalid=json.deepCopy();invalid.addProperty("exotic",true);
        check(D2ArmorData.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,invalid).error().isPresent(),"non-T5 exotic rejected");
        invalid=json.deepCopy();invalid.getAsJsonObject("tuning").addProperty("mode","invalid");
        check(D2ArmorData.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,invalid).error().isPresent(),"unknown tuning rejected");
        invalid=json.deepCopy();invalid.getAsJsonArray("base_stats").remove(0);
        check(D2ArmorData.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,invalid).error().isPresent(),"wrong stat length rejected");h.succeed();
    }
    @GameTest(template="empty")
    public static void totalCapsAndInactiveSlots(GameTestHelper h) {
        var p=player(h);for(var slot:ArmorSlot.values()) {
            var stack=armor(slot,5,GuardianClass.TITAN);var d=stack.get(ModDataComponents.ARMOR_DATA.get());
            ArmorItems.write(stack,d.withGrowth(5,List.of(10,0,0,0,0,0),new D2ArmorData.Tuning(0,"swap",3)));
            ArmorEquipment.set(p,slot,stack);
        }
        check(ArmorEquipment.stats(p).get(0)==200,"aggregate caps at 200");
        var inv=CuriosApi.getCuriosInventory(p).orElseThrow();inv.setSlotActive("gauntlet",0,false);
        check(ArmorEquipment.stats(p).get(0)==180,"inactive slot contributes nothing");
        check(!ArmorEquipment.chooseClass(p,GuardianClass.HUNTER),"inactive equipped pieces still block class change");
        inv.setSlotActive("gauntlet",0,true);check(ArmorEquipment.stats(p).get(0)==200,"reactivation restores contribution");h.succeed();
    }

}
