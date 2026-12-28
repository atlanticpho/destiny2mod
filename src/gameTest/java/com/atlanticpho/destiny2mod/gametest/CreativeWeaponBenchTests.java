package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.creativebench.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_creative_bench") @PrefixGameTestTemplate(false)
public final class CreativeWeaponBenchTests {
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private static final String APPLIED="creative_bench.destiny2mod.applied";
    private record Fixture(ServerPlayer player,CreativeWeaponBenchMenu menu,BlockPos station) implements AutoCloseable {
        @Override public void close(){menu.removed(player);player.containerMenu=player.inventoryMenu;}
    }
    private static Fixture fixture(GameTestHelper h,boolean exotic){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"CreativeBench")){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setGameMode(GameType.CREATIVE);var station=h.absolutePos(new BlockPos(2,2,1));
        h.getLevel().setBlock(station,CreativeWeaponBenchRegistry.BLOCK.get().defaultBlockState(),3);
        p.setPos(station.getX()+.5,station.getY()+1,station.getZ()+.5);
        var menu=new CreativeWeaponBenchMenu(7,p.getInventory(),station);p.containerMenu=menu;
        var gun=new ItemStack(exotic?ModRegistry.SWEET_BUSINESS_GUN.get():ModRegistry.MINDBENDERS_GUN.get());
        ((GunItem)gun.getItem()).initializeStoredComponents(gun);gun.set(ModDataComponents.TIER.get(),1);
        if(!exotic){var data=gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(data.archetype(),data.barrel(),data.magazine(),
                List.of(CreativeWeaponBenchService.choices(gun,2).getFirst()),0,List.of(CreativeWeaponBenchService.choices(gun,3).getFirst()),0,
                data.originTrait(),data.originSelected(),data.masterworkTier(),data.masterworkProgress(),data.masterworkKills(),data.masterworkStat(),data.mods()));}
        var item=gun.getItem();
        p.getInventory().setItem(0,gun);
        check(!menu.quickMoveStack(p,28).isEmpty()&&menu.weapon().getItem()==item&&p.getInventory().getItem(0).isEmpty(),"real shift transfer places one gun into bench");
        return new Fixture(p,menu,station);
    }
    private static CompoundTag request(Fixture f,int tier){
        var tag=CreativeWeaponBenchService.state(f.menu(),"");tag.putInt("menu",f.menu().containerId);tag.putInt("operation",1);tag.putInt("tier",tier);
        for(int i=0;i<5;i++){
            var ids=CreativeWeaponBenchService.choices(f.menu().weapon(),i).stream().limit(CreativeWeaponBenchService.limit(f.menu().weapon(),i,tier)).toList();
            tag.put("column"+i,CreativeWeaponBenchService.strings(ids));tag.putString("active"+i,ids.isEmpty()?"":ids.getFirst().toString());
        }
        return tag;
    }
    private static void rejected(Fixture f,CompoundTag request,String expected){
        var before=f.menu().weapon().copy();int money=f.player().getData(ModAttachmentTypes.GLIMMER.get());
        String result=CreativeWeaponBenchService.execute(f.player(),request);
        check(!result.equals(APPLIED)&&result.endsWith(expected),"reject reason "+expected+", got "+result);
        check(ItemStack.matches(before,f.menu().weapon()),"rejection leaves all weapon components unchanged");
        check(money==f.player().getData(ModAttachmentTypes.GLIMMER.get()),"rejection never consumes glimmer");
    }
    @GameTest(template="empty") public static void choosesUnownedOriginalCandidatesAndActiveTrait(GameTestHelper h){
        try(var f=fixture(h,false)){
            var tag=request(f,5);var ids=CreativeWeaponBenchService.choices(f.menu().weapon(),2);
            check(ids.size()>=3,"actual Mindbender pool offers three trait-one choices");tag.putString("active2",ids.getLast().toString());
            check(CreativeWeaponBenchService.execute(f.player(),tag).equals(APPLIED),"creative original-pool transaction applies");
            var data=f.menu().weapon().get(ModDataComponents.WEAPON_PERK_DATA.get());
            check(f.menu().weapon().get(ModDataComponents.TIER.get())==5&&data.trait1().equals(ids)&&data.selectedTrait1().equals(ids.getLast()),"Tier, all original candidates and chosen active trait persist");
            check(CreativeWeaponBenchService.state(f.menu(),"").getString("active2").equals(ids.getLast().toString()),"server snapshot exposes the committed active trait");h.succeed();
        }
    }
    @GameTest(template="empty") public static void survivalAndRevokedCreativePermissionCannotApply(GameTestHelper h){
        try(var f=fixture(h,false)){
            var tag=request(f,5);f.player().setGameMode(GameType.SURVIVAL);rejected(f,tag,"creative_only");
            check(!f.menu().stillValid(f.player())&&!f.menu().getSlot(0).mayPlace(new ItemStack(ModRegistry.MINDBENDERS_GUN.get())),"survival loses menu and insert permission");h.succeed();
        }
    }
    @GameTest(template="empty") public static void rejectsPerkFromAnotherWeaponsOriginalPool(GameTestHelper h){
        try(var f=fixture(h,false)){
            var other=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());((GunItem)other.getItem()).initializeStoredComponents(other);
            var foreign=CreativeWeaponBenchService.choices(other,2).getFirst();
            check(!CreativeWeaponBenchService.choices(f.menu().weapon(),2).contains(foreign),"fixture uses an actual known perk from another gun");
            var tag=request(f,5);tag.put("column2",CreativeWeaponBenchService.strings(List.of(foreign)));tag.putString("active2",foreign.toString());
            rejected(f,tag,"invalid_pool");h.succeed();
        }
    }
    @GameTest(template="empty") public static void staleRevisionReplayHasNoSideEffects(GameTestHelper h){
        try(var f=fixture(h,false)){
            var tag=request(f,5);check(CreativeWeaponBenchService.execute(f.player(),tag).equals(APPLIED),"first revision applies");
            rejected(f,tag,"stale");check(f.menu().weapon().get(ModDataComponents.WORKSHOP_REVISION.get())==1,"one request advances revision once");h.succeed();
        }
    }
    @GameTest(template="empty") public static void rejectsIllegalTierAndTooManyCandidates(GameTestHelper h){
        try(var f=fixture(h,false)){
            var tag=request(f,1);tag.putInt("tier",0);rejected(f,tag,"invalid_tier");tag.putInt("tier",6);rejected(f,tag,"invalid_tier");
            tag=request(f,1);tag.put("column2",CreativeWeaponBenchService.strings(CreativeWeaponBenchService.choices(f.menu().weapon(),2)));
            rejected(f,tag,"invalid_candidates");h.succeed();
        }
    }
    @GameTest(template="empty") public static void weaponReplacementAndDuplicateIdentityAreRejected(GameTestHelper h){
        try(var f=fixture(h,false)){
            var tag=request(f,5);var clone=f.menu().weapon().copy();f.player().getInventory().setItem(8,clone);rejected(f,tag,"weapon_changed");
            f.player().getInventory().setItem(8,ItemStack.EMPTY);
            var replacement=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());((GunItem)replacement.getItem()).initializeStoredComponents(replacement);f.menu().getSlot(0).set(replacement);
            rejected(f,tag,"weapon_changed");h.succeed();
        }
    }
    @GameTest(template="empty") public static void rejectsWrongMenuTokenDistanceDestroyedStationAndReload(GameTestHelper h){
        try(var f=fixture(h,false)){
            var tag=request(f,5);tag.putInt("menu",8);rejected(f,tag,"invalid_session");
            tag=request(f,5);tag.putString("token",UUID.randomUUID().toString());rejected(f,tag,"weapon_changed");
            tag=request(f,5);f.player().setPos(f.station().getX()+20,f.station().getY()+1,f.station().getZ());rejected(f,tag,"invalid_session");
            f.player().setPos(f.station().getX()+.5,f.station().getY()+1,f.station().getZ()+.5);
            h.getLevel().setBlock(f.station(),Blocks.AIR.defaultBlockState(),3);rejected(f,tag,"invalid_session");
            h.getLevel().setBlock(f.station(),CreativeWeaponBenchRegistry.BLOCK.get().defaultBlockState(),3);
            f.player().setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),h.getLevel().getGameTime()+100);rejected(f,tag,"reloading");h.succeed();
        }
    }
    @GameTest(template="empty") public static void preservesIdentitySourceShaderAmmoInvestmentAndConsumesNothing(GameTestHelper h){
        try(var f=fixture(h,false)){
            var gun=f.menu().weapon();gun.set(ModDataComponents.LIGHT_LEVEL.get(),247);gun.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:raid_fixture");
            gun.set(ModDataComponents.GUN_SKIN.get(),"destiny2_shared:2357830697");gun.set(ModDataComponents.ADEPT.get(),true);
            gun.set(ModDataComponents.GUN_AMMO.get(),1);gun.set(ModDataComponents.GUN_RESERVE.get(),37);gun.set(DataComponents.CUSTOM_NAME,Component.literal("Bench investment fixture"));
            gun.set(ModDataComponents.CATALYST_GOAL.get(),1000);gun.set(ModDataComponents.CATALYST_KILLS.get(),493);gun.set(ModDataComponents.CATALYST_ACTIVE.get(),true);gun.set(ModDataComponents.CATALYST_FLINCH.get(),.75f);
            var old=gun.get(ModDataComponents.WEAPON_PERK_DATA.get());gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(old.archetype(),old.barrel(),old.magazine(),old.trait1(),old.trait1Selected(),old.trait2(),old.trait2Selected(),old.originTrait(),old.originSelected(),6,217,903,WeaponPerkData.MasterworkStat.STABILITY,List.of(ResourceLocation.parse("destiny2mod:source_1588595445"))));
            f.player().setData(ModAttachmentTypes.GLIMMER.get(),12345);f.player().getInventory().setItem(3,new ItemStack(Items.EMERALD,12));f.player().experienceLevel=21;
            var before=gun.copy();check(CreativeWeaponBenchService.execute(f.player(),request(f,5)).equals(APPLIED),"free creative apply");
            var after=f.menu().weapon();var expected=before.copy();expected.set(ModDataComponents.WEAPON_PERK_DATA.get(),after.get(ModDataComponents.WEAPON_PERK_DATA.get()));expected.set(ModDataComponents.TIER.get(),5);expected.set(ModDataComponents.WORKSHOP_REVISION.get(),1);
            check(ItemStack.matches(expected,after),"every component except requested perks/Tier/revision is byte-for-byte preserved");
            var growth=after.get(ModDataComponents.WEAPON_PERK_DATA.get());check(growth.masterworkTier()==6&&growth.masterworkProgress()==217&&growth.masterworkKills()==903&&growth.masterworkStat()==WeaponPerkData.MasterworkStat.STABILITY&&growth.mods().equals(List.of(ResourceLocation.parse("destiny2mod:source_1588595445"))),"growth and mods preserved");
            check(f.player().getData(ModAttachmentTypes.GLIMMER.get())==12345&&f.player().getInventory().getItem(3).getCount()==12&&f.player().experienceLevel==21,"no currency, material or experience consumption");h.succeed();
        }
    }
    @GameTest(template="empty") public static void duplicateCandidatesAndUnselectedActivationAreRejected(GameTestHelper h){
        try(var f=fixture(h,false)){
            var ids=CreativeWeaponBenchService.choices(f.menu().weapon(),2);var tag=request(f,5);
            tag.put("column2",CreativeWeaponBenchService.strings(List.of(ids.getFirst(),ids.getFirst())));rejected(f,tag,"invalid_pool");
            tag=request(f,5);tag.put("column2",CreativeWeaponBenchService.strings(List.of(ids.getFirst())));tag.putString("active2",ids.getLast().toString());rejected(f,tag,"invalid_candidates");h.succeed();
        }
    }
    @GameTest(template="empty") public static void fixedExoticIdentitySurvivesTierChanges(GameTestHelper h){
        try(var f=fixture(h,true)){
            var before=f.menu().weapon().get(ModDataComponents.WEAPON_PERK_DATA.get());
            check(CreativeWeaponBenchService.execute(f.player(),request(f,1)).equals(APPLIED),"creative exotic Tier test is permitted");
            var after=f.menu().weapon().get(ModDataComponents.WEAPON_PERK_DATA.get());
            check(java.util.Objects.equals(before.archetype(),after.archetype())&&before.trait1().equals(after.trait1())&&before.trait2().equals(after.trait2()),"fixed exotic archetype and identity are preserved");
            var tag=request(f,5);var foreign=ResourceLocation.parse("destiny2mod:outlaw");tag.put("column2",CreativeWeaponBenchService.strings(List.of(foreign)));tag.putString("active2",foreign.toString());rejected(f,tag,"invalid_pool");h.succeed();
        }
    }
    @GameTest(template="empty") public static void loadedOverflowReturnsToSameWeaponsReserve(GameTestHelper h){
        try(var f=fixture(h,false)){
            var gun=f.menu().weapon();int loaded=GunDataAccess.magazineSize(gun)+7;gun.set(ModDataComponents.GUN_AMMO.get(),loaded);gun.set(ModDataComponents.GUN_RESERVE.get(),37);
            check(CreativeWeaponBenchService.execute(f.player(),request(f,5)).equals(APPLIED),"customization of a weapon with legitimate overflow applies");
            var next=f.menu().weapon();check(((GunItem)next.getItem()).getCurrentAmmoCount(next)+AmmoEconomy.count(next)==loaded+37,"loaded and finite reserve rounds are conserved");
            check(((GunItem)next.getItem()).getCurrentAmmoCount(next)<=GunDataAccess.magazineSize(next),"new magazine capacity is respected");h.succeed();
        }
    }
    @GameTest(template="empty") public static void customizationClearsOldPerkTriggersButKeepsPermanentInvestment(GameTestHelper h){
        try(var f=fixture(h,false)){
            var gun=f.menu().weapon();var triggered=new CompoundTag();long until=h.getLevel().getGameTime()+1000;
            triggered.putInt("rampage",3);triggered.putLong("rampage_until",until);triggered.putLong("kill_until",until);
            triggered.putInt("rapid",5);triggered.putLong("rapid_until",until);gun.set(ModDataComponents.PERK_ACTIVE.get(),triggered);
            check(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.damage(gun,h.getLevel().getGameTime())>1.3f,"fixture has actual active three-stack rampage damage");
            gun.set(ModDataComponents.GUN_AMMO.get(),1);gun.set(ModDataComponents.GUN_RESERVE.get(),37);
            gun.set(ModDataComponents.GUN_SKIN.get(),"destiny2_shared:2357830697");gun.set(ModDataComponents.CATALYST_KILLS.get(),493);
            String id=ShotContext.weaponId(gun);var next=request(f,5);
            check(CreativeWeaponBenchService.execute(f.player(),next).equals(APPLIED),"customization with old active trigger state applies");
            var after=f.menu().weapon();check(!after.has(ModDataComponents.PERK_ACTIVE.get()),"old rampage, kill clip and rapid hit triggers are absent on the actual bench stack");
            check(Math.abs(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.damage(after,h.getLevel().getGameTime())-1f)<.0001f,"same rampage identity after customization receives no old damage boost");
            check(id.equals(ShotContext.weaponId(after))&&after.get(ModDataComponents.GUN_AMMO.get())==1&&after.get(ModDataComponents.GUN_RESERVE.get())==37
                &&after.get(ModDataComponents.GUN_SKIN.get()).equals("destiny2_shared:2357830697")&&after.get(ModDataComponents.CATALYST_KILLS.get())==493,
                "trigger cleanup preserves weapon identity, ammo, shader and catalyst investment");h.succeed();
        }
    }
    @GameTest(template="empty") public static void closingReturnsExactlyOneOriginalWeapon(GameTestHelper h){
        var f=fixture(h,false);String id=ShotContext.weaponId(f.menu().weapon());var before=f.menu().weapon().copy();
        f.close();int matches=0;
        for(int i=0;i<f.player().getInventory().getContainerSize();i++)if(id.equals(ShotContext.weaponId(f.player().getInventory().getItem(i)))){
            matches++;check(ItemStack.matches(before,f.player().getInventory().getItem(i)),"closing returns complete original stack");
        }
        check(matches==1&&f.menu().weapon().isEmpty(),"exactly one gun returned; transient bench slot is empty");h.succeed();
    }
}
