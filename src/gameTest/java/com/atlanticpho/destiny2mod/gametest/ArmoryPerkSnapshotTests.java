package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.ArmoryPacket;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Exercises the actual single-use armory transaction, including changes between snapshot and action. */
@GameTestHolder("destiny2mod_refit") @PrefixGameTestTemplate(false)
public final class ArmoryPerkSnapshotTests {
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private static ServerPlayer player(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"PerkSnapshot")){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setGameMode(GameType.SURVIVAL);IGunOperator.fromLivingEntity(p).initialData();
        p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);
        p.setData(ModAttachmentTypes.GUN_SHELL_START_TICK.get(),-1L);
        p.setData(ModAttachmentTypes.GUN_LAST_SHOOT_TIME.get(),-100L);
        return p;
    }
    private static ItemStack gun(){
        ItemStack s=ItemStack.EMPTY;
        for(var item:net.minecraft.core.registries.BuiltInRegistries.ITEM)if(item instanceof GunItem gun){
            var candidate=new ItemStack(item);
            if(WeaponPerkRegistry.traitCandidates(gun.getGunId(candidate),1).size()>=4){s=candidate;break;}
        }
        check(!s.isEmpty(),"a registered gun owns an original trait pool of at least four choices");
        ((GunItem)s.getItem()).initializeStoredComponents(s);
        var d=s.get(ModDataComponents.WEAPON_PERK_DATA.get());
        var owned=WeaponPerkRegistry.traitCandidates(((GunItem)s.getItem()).getGunId(s),1);
        check(owned.size()>=4,"real original pool supplies a candidate beyond the former UI cap");
        s.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(d.archetype(),d.barrel(),d.magazine(),owned,0,
            d.trait2(),d.trait2Selected(),d.originTrait(),d.originSelected(),d.masterworkTier(),d.masterworkProgress(),d.masterworkKills(),d.masterworkStat(),d.mods()));
        s.set(DataComponents.CUSTOM_NAME,Component.literal("snapshot-owned-instance"));
        s.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:armory_snapshot_fixture");
        s.set(ModDataComponents.GUN_AMMO.get(),2);s.set(ModDataComponents.GUN_RESERVE.get(),17);
        return s;
    }
    private static void telemetry(ItemStack s,long now){var tag=new CompoundTag();tag.putLong("time",now);tag.putInt("rampage",2);s.set(ModDataComponents.PERK_ACTIVE.get(),tag);}
    private static ArmoryPacket.Action snapshot(ServerPlayer p,String operation,String source){
        ArmoryService.sync(p,"");return new ArmoryPacket.Action(p.getData(ModAttachmentTypes.ARMORY_VIEW.get()).getString("Token"),operation,source);
    }
    private static int selected(ItemStack s){return s.get(ModDataComponents.WEAPON_PERK_DATA.get()).trait1Selected();}
    private static void rejected(ServerPlayer p,ArmoryPacket.Action action,ItemStack changed){
        var before=changed.copy();ArmoryService.action(p,action);
        check(ItemStack.matches(before,p.getInventory().getItem(9)),"rejected stale source preserves every current component");
    }
    @GameTest(template="empty") public static void perkAllowsLiveTelemetryChangeAndPreservesPermanentComponents(GameTestHelper h){
        var p=player(h);var s=gun();p.getInventory().setItem(9,s);telemetry(s,1);
        var action=snapshot(p,"perk:1:0:3","i9");telemetry(s,2);var expected=s.copy();
        expected.set(ModDataComponents.WEAPON_PERK_DATA.get(),expected.get(ModDataComponents.WEAPON_PERK_DATA.get()).withSelection(1,3));
        ArmoryService.action(p,action);check(selected(p.getInventory().getItem(9))==3,"fourth owned original candidate applies after live telemetry changes");
        check(ItemStack.matches(expected,p.getInventory().getItem(9)),"item/count/UUID/ammo/name and all other components survive the transaction");
        var once=p.getInventory().getItem(9).copy();ArmoryService.action(p,action);
        check(ItemStack.matches(once,p.getInventory().getItem(9)),"single-use token cannot replay");h.succeed();
    }
    @GameTest(template="empty") public static void storedReservePerkWritesToTheActualSource(GameTestHelper h){
        var p=player(h);var s=gun();var data=new CompoundTag();data.put("r7",s.save(p.registryAccess()));p.setData(ModAttachmentTypes.ARMORY.get(),data);
        var other=gun();p.getInventory().setItem(0,other);var held=other.copy();
        ArmoryService.action(p,snapshot(p,"perk:1:0:3","r7"));
        check(selected(ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),"r7"))==3,"stored source is written back");
        check(ItemStack.matches(held,p.getMainHandItem()),"stored details never mutate the unrelated main hand");h.succeed();
    }
    @GameTest(template="empty") public static void perkRejectsChangedPermanentPerkData(GameTestHelper h){
        var p=player(h);var s=gun();p.getInventory().setItem(9,s);var action=snapshot(p,"perk:1:0:3","i9");
        s.set(ModDataComponents.WEAPON_PERK_DATA.get(),s.get(ModDataComponents.WEAPON_PERK_DATA.get()).withMasterwork(1,3,4));
        rejected(p,action,s);check(selected(s)==0,"permanent perk mutation cannot pass telemetry exception");h.succeed();
    }
    @GameTest(template="empty") public static void perkRejectsChangedWeaponUuid(GameTestHelper h){
        var p=player(h);var s=gun();p.getInventory().setItem(9,s);var action=snapshot(p,"perk:1:0:3","i9");
        s.set(ModDataComponents.WEAPON_INSTANCE_ID.get(),UUID.randomUUID().toString());rejected(p,action,s);h.succeed();
    }
    @GameTest(template="empty") public static void perkRejectsChangedItemEvenWithCopiedComponents(GameTestHelper h){
        var p=player(h);var s=gun();p.getInventory().setItem(9,s);var action=snapshot(p,"perk:1:0:3","i9");
        var replacement=new ItemStack(s.getItem()==ModRegistry.MOUNTAINTOP_GUN.get()?ModRegistry.MINDBENDERS_GUN.get():ModRegistry.MOUNTAINTOP_GUN.get());replacement.applyComponents(s.getComponents());
        p.getInventory().setItem(9,replacement);rejected(p,action,replacement);h.succeed();
    }
    @GameTest(template="empty") public static void perkRejectsChangedAmmoAndCount(GameTestHelper h){
        var p=player(h);var s=gun();p.getInventory().setItem(9,s);var action=snapshot(p,"perk:1:0:3","i9");
        s.set(ModDataComponents.GUN_AMMO.get(),1);rejected(p,action,s);
        action=snapshot(p,"perk:1:0:3","i9");s.setCount(2);rejected(p,action,s);h.succeed();
    }
    @GameTest(template="empty") public static void telemetryExceptionDoesNotRelaxNonPerkSourceCas(GameTestHelper h){
        var p=player(h);var s=gun();p.getInventory().setItem(9,s);telemetry(s,1);
        var lock=snapshot(p,"lock","i9");telemetry(s,2);rejected(p,lock,s);
        check(!ArmoryService.locked(s),"lock retains strict full-component compare");
        var move=snapshot(p,"reserve","i9");telemetry(s,3);rejected(p,move,s);
        check(p.getData(ModAttachmentTypes.ARMORY.get()).isEmpty(),"storage retains strict full-component compare");h.succeed();
    }
    @GameTest(template="empty") public static void equippedSwapPreservesLiveTelemetryWithAllThreeSlotsFull(GameTestHelper h){
        var p=player(h);var source=gun();var destination=gun();int slot=ArmoryService.group(source);p.getInventory().setItem(slot,destination);telemetry(destination,1);
        for(int i=0;i<3;i++)if(i!=slot)p.getInventory().setItem(i,gun());
        var others=new ItemStack[]{p.getInventory().getItem(0).copy(),p.getInventory().getItem(1).copy(),p.getInventory().getItem(2).copy()};
        var data=new CompoundTag();data.put("r7",source.save(p.registryAccess()));p.setData(ModAttachmentTypes.ARMORY.get(),data);
        var action=snapshot(p,"equip","r7");telemetry(destination,2);var before=destination.copy();
        ArmoryService.action(p,action);check(ItemStack.matches(source,p.getInventory().getItem(slot)),"reserve weapon replaces its occupied equipped slot after the perk clock ticks");
        var stored=ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),"r7");
        var persistedBefore=ItemStack.parseOptional(p.registryAccess(),(CompoundTag)before.save(p.registryAccess()));
        check(before.get(ModDataComponents.PERK_ACTIVE.get()).getLong("time")==2,"outgoing weapon is validated and copied after the latest telemetry change");
        check(!persistedBefore.has(ModDataComponents.PERK_ACTIVE.get())&&!stored.has(ModDataComponents.PERK_ACTIVE.get()),"network-only temporary perk buffs are not persisted by reserve save/parse");
        var permanentBefore=before.copy();permanentBefore.remove(ModDataComponents.PERK_ACTIVE.get());
        check(ItemStack.matches(permanentBefore,persistedBefore),"save/parse preserves every outgoing permanent component including provenance, UUID, ammo, selected perks and name");
        check(ItemStack.matches(persistedBefore,stored),"displaced weapon returns to the exact reserve source under its real serialization contract; expected="+persistedBefore.getComponents()+" actual="+stored.getComponents());
        for(int i=0;i<3;i++)if(i!=slot)check(ItemStack.matches(others[i],p.getInventory().getItem(i)),"other occupied weapon slots remain untouched");h.succeed();
    }
    @GameTest(template="empty") public static void equippedSwapRejectsChangedPermanentDestination(GameTestHelper h){
        var p=player(h);var source=gun();var destination=gun();int slot=ArmoryService.group(source);p.getInventory().setItem(slot,destination);
        var data=new CompoundTag();data.put("r7",source.save(p.registryAccess()));p.setData(ModAttachmentTypes.ARMORY.get(),data);
        var action=snapshot(p,"equip","r7");destination.set(ModDataComponents.GUN_AMMO.get(),1);telemetry(destination,2);var before=destination.copy();
        ArmoryService.action(p,action);check(ItemStack.matches(before,p.getInventory().getItem(slot)),"changed destination ammo still rejects the entire swap");
        check(ItemStack.matches(source,ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),"r7")),"rejected swap leaves reserve source intact");h.succeed();
    }
    @GameTest(template="empty") public static void equippedInventorySwapPreservesBothLiveStates(GameTestHelper h){
        var p=player(h);var source=gun();var destination=gun();int slot=ArmoryService.group(source);p.getInventory().setItem(slot,destination);p.getInventory().setItem(9,source);
        telemetry(source,1);telemetry(destination,1);var action=snapshot(p,"equip","i9");telemetry(source,2);telemetry(destination,3);
        var incoming=source.copy();var outgoing=destination.copy();ArmoryService.action(p,action);
        check(ItemStack.matches(incoming,p.getInventory().getItem(slot)),"incoming carried weapon keeps its latest runtime state");
        check(ItemStack.matches(outgoing,p.getInventory().getItem(9)),"outgoing weapon returns to the selected inventory source with its latest runtime state");h.succeed();
    }
}
