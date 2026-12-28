package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.network.RefitRequestPacket;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("destiny2mod")
@PrefixGameTestTemplate(false)
public class SecondBatchTests {
    private static final ResourceLocation GUN = ResourceLocation.parse("destiny2_gunpack:mindbendersambition");
    private static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    private static WeaponPerkData roll(Rarity rarity, int tier, long seed) {
        return WeaponPerkRegistry.roll(GUN, rarity, new WeaponRollContext(tier, null, List.of(), new Random(seed)));
    }
    @GameTest(template="empty")
    public static void tierAndRarityGate(GameTestHelper h) {
        for (int t=1;t<=5;t++) for (int seed=0;seed<30;seed++) {
            var d=roll(Rarity.LEGENDARY,t,seed); int n=t==5?3:t>=3?2:1;
            check(d.trait1().size()==n && d.trait2().size()==n,"Tier count");
            check(new HashSet<>(d.trait1()).size()==n,"without replacement");
            check(d.archetype().equals(roll(Rarity.LEGENDARY,1,0).archetype()),"fixed archetype");
            check(d.equals(roll(Rarity.LEGENDARY,t,seed)),"seed reproducibility");
            check(d.masterworkStat()!=WeaponPerkData.MasterworkStat.BLAST_RADIUS,"nonexplosive gun stat pool");
        }
        var rare=roll(Rarity.RARE,5,1);check(rare.trait1().size()==1 && rare.trait2().isEmpty() && rare.originTrait().isEmpty(),"rare single trait");
        var common=roll(Rarity.COMMON,5,2);check(common.barrel()==null && common.magazine()==null,"common no attachments");
        var sweet=WeaponPerkRegistry.roll(ResourceLocation.parse("destiny2_gunpack:sweetbusiness"),Rarity.EXOTIC,new WeaponRollContext(5,null,List.of(),new Random(3)));
        check(sweet.archetype().getPath().equals("payday") && sweet.selectedTrait1().getPath().equals("business_time"),"exotic fixed identity from definition");
        var exotic=roll(Rarity.EXOTIC,5,3);check(exotic.barrel()==null && exotic.magazine()==null && exotic.trait1().isEmpty() && exotic.trait2().isEmpty() && exotic.originTrait().isEmpty(),"exotic excludes ordinary random traits");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void originsFollowSourceAndWeightsParse(GameTestHelper h) {
        var origins=List.of(ResourceLocation.parse("destiny2mod:origin_gun_and_run"),ResourceLocation.parse("destiny2mod:perpetual_motion"));
        for(int seed=0;seed<10;seed++) check(WeaponPerkRegistry.roll(GUN,Rarity.LEGENDARY,
            new WeaponRollContext(5,ResourceLocation.parse("destiny2mod:test_loot"),origins,new Random(seed))).originTrait().equals(origins),"source origin order independent of RNG");
        check(WeaponPerkRegistry.masterworkWeight(GUN,ResourceLocation.parse("minecraft:creeper"))==3,"snake-case weight override");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void masterworkConfirmationBanksOverflow(GameTestHelper h) {
        var stack=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),roll(Rarity.LEGENDARY,5,1));
        int threshold=MasterworkConfig.killsPerTier();MasterworkTracker.addProgress(stack,threshold*2+7);
        check(MasterworkBonus.tier(stack)==0,"no automatic tier");
        check(MasterworkTracker.confirm(stack,0),"confirm first");check(!MasterworkTracker.confirm(stack,0),"replay rejected");
        check(MasterworkTracker.confirm(stack,1),"confirm second");check(!MasterworkTracker.confirm(stack,2),"insufficient progress");
        check(stack.get(ModDataComponents.WEAPON_PERK_DATA.get()).masterworkProgress()==7,"overflow preserved");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void refitRejectsStaleAndForgedIntent(GameTestHelper h) {
        var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"RefitTest"));
        var stack=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),roll(Rarity.LEGENDARY,5,3));
        player.getInventory().setItem(player.getInventory().selected,stack);String id=ShotContext.ensureWeaponId(stack);
        var before=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        check(!RefitRequestPacket.apply(player,new RefitRequestPacket(id,1,0,99)),"invalid index");
        check(!RefitRequestPacket.apply(player,new RefitRequestPacket("other",1,0,1)),"wrong instance");
        check(before.equals(stack.get(ModDataComponents.WEAPON_PERK_DATA.get())),"no mutation on rejection");
        check(RefitRequestPacket.apply(player,new RefitRequestPacket(id,1,0,1)),"owned candidate accepted");
        check(!RefitRequestPacket.apply(player,new RefitRequestPacket(id,1,0,2)),"stale selection rejected");
        player.getInventory().setItem(8,stack.copy());check(!RefitRequestPacket.apply(player,new RefitRequestPacket(id,1,1,2)),"ambiguous copied instance rejected");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void staticModifiersAffectGunWithoutMutatingBase(GameTestHelper h) {
        var stack=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());int base=GunDataAccess.magazineSize(stack);
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(ResourceLocation.parse("destiny2mod:rapid_frame"),
            ResourceLocation.parse("destiny2mod:arrowhead_brake"),ResourceLocation.parse("destiny2mod:extended_mag"),
            List.of(),0,List.of(),0,List.of(ResourceLocation.parse("destiny2mod:origin_gun_and_run")),0,0,0,0,WeaponPerkData.MasterworkStat.RANGE,List.of()));
        check(GunDataAccess.magazineSize(stack)==Math.round(base*1.25f),"magazine modifier applied");
        check(GunDataAccess.magazineSize(new ItemStack(ModRegistry.MINDBENDERS_GUN.get()))==base,"base data immutable");
        check(Math.abs(WeaponStats.recoil(stack)-.85f)<.001,"recoil modifier");
        check(GunDataAccess.inaccuracy(stack,10)<10,"origin accuracy applied");
        check(WeaponStats.multiplier(stack,"fire_rate")>1,"frame rate applied");
        var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"RateTest"));
        player.getInventory().setItem(player.getInventory().selected,stack);
        check(GunDataAccess.gunData(stack).orElseThrow().getShootInterval(player,GunDataAccess.fireMode(stack))<800,"actual server cooldown uses rate modifier");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void savedCandidatesSurviveWithUnknownIds(GameTestHelper h) {
        var data=roll(Rarity.LEGENDARY,5,123);
        var stack=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),data.withSelection(1,2).withMasterwork(4,215,63));
        stack.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:test_loot");
        var restored=ItemStack.parseOptional(h.getLevel().registryAccess(),(net.minecraft.nbt.CompoundTag)stack.save(h.getLevel().registryAccess()));
        check(restored.get(ModDataComponents.WEAPON_PERK_DATA.get()).equals(stack.get(ModDataComponents.WEAPON_PERK_DATA.get())),"save reload retains selections and progress");
        check(restored.get(ModDataComponents.WEAPON_SOURCE.get()).equals("destiny2mod:test_loot"),"provenance persists");
        var broken=new WeaponPerkData(data.archetype(),data.barrel(),data.magazine(),
            List.of(ResourceLocation.parse("destiny2mod:removed"),data.trait1().getFirst()),0,data.trait2(),0,data.originTrait(),0,4,215,63,data.masterworkStat(),List.of());
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),broken);
        var loaded=ItemStack.parseOptional(h.getLevel().registryAccess(),(net.minecraft.nbt.CompoundTag)stack.save(h.getLevel().registryAccess()));
        var saved=loaded.get(ModDataComponents.WEAPON_PERK_DATA.get());
        check(broken.equals(saved),"unknown IDs must not rewrite the saved candidates or progression");
        check(WeaponPerkRegistry.getPerk(saved.selectedTrait1().getPath())==null,"removed candidate has no active definition");
        var selected=saved.withSelection(1,1);
        check(selected.selectedTrait1().equals(data.trait1().getFirst()),"earned candidate remains selectable");
        check(selected.masterworkTier()==4 && selected.masterworkProgress()==215 && selected.masterworkKills()==63,"selection retains progression");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void weightedPoolAndTierOverrides(GameTestHelper h) {
        var id=ResourceLocation.parse("destiny2mod:test_weighted");
        var pool=WeaponPerkRegistry.getPools().get(GUN);
        // Ensure fallback loading has populated this pool even when this test runs first.
        roll(Rarity.LEGENDARY,1,0);pool=WeaponPerkRegistry.getPools().get(GUN);
        var only=pool.trait1().getFirst();
        var weights=new HashMap<String,Double>();pool.trait1().forEach(perk -> weights.put(perk,0.0));weights.put(only,1.0);
        WeaponPerkRegistry.getPools().put(id,new WeaponPerkRegistry.PerkPool(pool.archetypes(),pool.barrels(),pool.magazines(),pool.trait1(),pool.trait2(),pool.origin(),pool.masterworkOverrides(),weights,Map.of("tier1",2),pool.fixedArchetype(),pool.fixedTraits()));
        try {
            var d=WeaponPerkRegistry.roll(id,Rarity.LEGENDARY,new WeaponRollContext(1,null,List.of(),new Random(5)));
            check(d.trait1().equals(List.of(ResourceLocation.parse(only))),"zero weight candidates excluded");
            check(d.trait2().size()==2,"per gun tier override");
        } finally { WeaponPerkRegistry.getPools().remove(id); }
        h.succeed();
    }
    @GameTest(template="empty")
    public static void magazineAndReloadUseSameDerivedValues(GameTestHelper h) {
        var stack=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());
        var plain=WeaponPerkData.empty();stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),plain);
        int slow=GunItem.reloadTotalTicks(stack,null,2);
        var boosted=new WeaponPerkData(null,null,ResourceLocation.parse("destiny2mod:extended_mag"),List.of(ResourceLocation.parse("destiny2mod:tactical_mag_trait")),0,List.of(),0,List.of(),0,10,0,0,WeaponPerkData.MasterworkStat.RELOAD,List.of());
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),boosted);
        check(com.atlanticpho.destiny2mod.util.AttachmentDataUtils.getAmmoCountWithAttachment(stack,GunDataAccess.gunData(stack).orElseThrow())==GunDataAccess.magazineSize(stack),"reload precheck sees expanded magazine");
        check(GunItem.reloadTotalTicks(stack,null,2)<slow,"manual reload receives trait and masterwork bonus");
        var range=boosted.withMasterworkStat(WeaponPerkData.MasterworkStat.RANGE);stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),range);
        check(Math.abs(GunDataAccess.falloffDistance(stack,30)-20)<.001,"range shifts damage falloff by earned points");
        h.succeed();
    }
}
