package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.WeaponShaderService;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.atlanticpho.destiny2mod.network.SkinRequestPacket;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** The selected source, rather than whatever is held, is the server-authorized cosmetic target. */
@GameTestHolder("destiny2mod_refit") @PrefixGameTestTemplate(false)
public final class SelectedWeaponShaderTests {
    private static final String SHADER="destiny2_shared:2357830697";
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private static ServerPlayer player(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SelectedShader")){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setGameMode(GameType.SURVIVAL);IGunOperator.fromLivingEntity(p).initialData();
        p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);p.setData(ModAttachmentTypes.GUN_SHELL_START_TICK.get(),-1L);p.setData(ModAttachmentTypes.GUN_LAST_SHOOT_TIME.get(),-100L);
        return p;
    }
    private static ItemStack gun(boolean supported){
        for(var item:net.minecraft.core.registries.BuiltInRegistries.ITEM)if(item instanceof GunItem g){
            var stack=new ItemStack(item);if(WeaponShaderService.supports(stack)!=supported)continue;
            g.initializeStoredComponents(stack);stack.set(ModDataComponents.GUN_AMMO.get(),2);stack.set(ModDataComponents.GUN_RESERVE.get(),17);return stack;
        }
        throw new GameTestAssertException("registered gun for shader eligibility "+supported);
    }
    private static String snapshot(ServerPlayer p){ArmoryService.sync(p,"");return p.getData(ModAttachmentTypes.ARMORY_VIEW.get()).getString("Token");}
    private static void telemetry(ItemStack stack){var state=new CompoundTag();state.putLong("batch_x_now",42);stack.set(ModDataComponents.PERK_ACTIVE.get(),state);}
    private static ItemStack dyed(ItemStack original){var expected=original.copy();expected.set(ModDataComponents.GUN_SKIN.get(),SHADER);return expected;}
    @GameTest(template="empty") public static void selectedInventoryShaderNeverChangesMainHand(GameTestHelper h){
        var p=player(h);var held=gun(true);var source=gun(true);p.getInventory().setItem(0,held);p.getInventory().setItem(9,source);var heldBefore=held.copy();
        String token=snapshot(p);telemetry(source);var expected=dyed(source);
        ArmoryService.applyShader(p,token,"i9",ShotContext.weaponId(source),SHADER);
        check(ItemStack.matches(expected,p.getInventory().getItem(9)),"selected non-held inventory instance alone receives the shader and retains all other components");
        check(ItemStack.matches(heldBefore,p.getMainHandItem()),"unrelated main hand stays identical");
        ArmoryService.applyShader(p,token,"i9",ShotContext.weaponId(source),"factory");
        check(ItemStack.matches(expected,p.getInventory().getItem(9)),"consumed shader capability cannot replay");h.succeed();
    }
    @GameTest(template="empty") public static void selectedReserveAndVaultShaderWritesBackToStorage(GameTestHelper h){
        var p=player(h);var held=gun(true);p.getInventory().setItem(0,held);var heldBefore=held.copy();
        for(String key:new String[]{"r7","v7"}){
            var source=gun(true);var data=p.getData(ModAttachmentTypes.ARMORY.get()).copy();data.put(key,source.save(p.registryAccess()));p.setData(ModAttachmentTypes.ARMORY.get(),data);
            ArmoryService.applyShader(p,snapshot(p),key,ShotContext.weaponId(source),SHADER);
            check(ItemStack.matches(dyed(source),ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),key)),"selected "+key+" serializes the shader onto its actual stored instance");
        }
        check(ItemStack.matches(heldBefore,p.getMainHandItem()),"stored appearance changes never touch main hand");h.succeed();
    }
    @GameTest(template="empty") public static void selectedShaderRejectsWrongIdentityAndPermanentChanges(GameTestHelper h){
        var p=player(h);var held=gun(true);var source=gun(true);p.getInventory().setItem(0,held);p.getInventory().setItem(9,source);var heldBefore=held.copy();var before=source.copy();
        ArmoryService.applyShader(p,snapshot(p),"i9",ShotContext.weaponId(held),SHADER);
        check(ItemStack.matches(before,p.getInventory().getItem(9)),"main-hand UUID cannot authorize dyeing the selected different instance");
        String token=snapshot(p);source.set(ModDataComponents.GUN_AMMO.get(),1);before=source.copy();
        ArmoryService.applyShader(p,token,"i9",ShotContext.weaponId(source),SHADER);
        check(ItemStack.matches(before,p.getInventory().getItem(9)),"changed ammo rejects stale selected-source request");
        token=snapshot(p);source.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:changed_provenance");before=source.copy();
        ArmoryService.applyShader(p,token,"i9",ShotContext.weaponId(source),SHADER);
        check(ItemStack.matches(before,p.getInventory().getItem(9)),"changed provenance is still protected as a permanent component");
        check(ItemStack.matches(heldBefore,p.getMainHandItem()),"rejection never falls back to dyeing main hand");h.succeed();
    }
    @GameTest(template="empty") public static void firstEquipPublishesInitializedProvenanceBeforeNextShaderAction(GameTestHelper h){
        var p=player(h);var source=gun(true);int slot=ArmoryService.group(source);p.getInventory().selected=slot;
        source.remove(ModDataComponents.WEAPON_SOURCE.get());var displaced=gun(true);
        displaced.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:original_equipped");p.getInventory().setItem(slot,displaced);
        var data=new CompoundTag();data.put("r7",source.save(p.registryAccess()));p.setData(ModAttachmentTypes.ARMORY.get(),data);
        ArmoryService.action(p,new com.atlanticpho.destiny2mod.menu.ArmoryPacket.Action(snapshot(p),"equip","r7"));
        var actual=p.getInventory().getItem(slot);var expected=source.copy();((GunItem)expected.getItem()).initializeSelectedProvenance(expected);
        check(ItemStack.matches(expected,actual),"first equip initializes only missing selected provenance before publication");
        var view=p.getData(ModAttachmentTypes.ARMORY_VIEW.get());
        check(ItemStack.matches(actual,ArmoryService.read(p,view,"i"+slot)),"the published equipped snapshot includes the same initialized permanent components");
        ((GunItem)actual.getItem()).inventoryTick(actual,p.level(),p,slot,true);
        check(ItemStack.matches(expected,actual),"the following real selected inventory tick does not invalidate the new snapshot");
        ArmoryService.applyShader(p,view.getString("Token"),"i"+slot,ShotContext.weaponId(actual),SHADER);
        check(ItemStack.matches(dyed(expected),p.getInventory().getItem(slot)),"the very first following shader request succeeds without a stale-source retry");
        check(ItemStack.matches(displaced,ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),"r7")),"displaced provenance remains untouched");h.succeed();
    }
    @GameTest(template="empty") public static void nonselectedEquipKeepsMissingProvenanceUntilSelected(GameTestHelper h){
        var p=player(h);var source=gun(true);int slot=ArmoryService.group(source);p.getInventory().selected=slot==0?1:0;
        source.remove(ModDataComponents.WEAPON_SOURCE.get());var data=new CompoundTag();data.put("r7",source.save(p.registryAccess()));p.setData(ModAttachmentTypes.ARMORY.get(),data);
        ArmoryService.action(p,new com.atlanticpho.destiny2mod.menu.ArmoryPacket.Action(snapshot(p),"equip","r7"));
        check(ItemStack.matches(source,p.getInventory().getItem(slot)),"equipping an inactive weapon slot preserves all source components");
        check(!p.getInventory().getItem(slot).has(ModDataComponents.WEAPON_SOURCE.get()),"inactive equip does not impersonate a selected inventory tick");h.succeed();
    }
    @GameTest(template="empty") public static void selectedShaderKeepsRarityAndContainerRestrictions(GameTestHelper h){
        var p=player(h);var source=gun(false);p.getInventory().setItem(9,source);var before=source.copy();
        ArmoryService.applyShader(p,snapshot(p),"i9",ShotContext.weaponId(source),SHADER);
        check(ItemStack.matches(before,p.getInventory().getItem(9)),"green/lower/exotic restrictions still apply to selected sources");
        source=gun(true);p.getInventory().setItem(9,source);before=source.copy();String token=snapshot(p);
        p.containerMenu=net.minecraft.world.inventory.ChestMenu.threeRows(1,p.getInventory());
        ArmoryService.applyShader(p,token,"i9",ShotContext.weaponId(source),SHADER);
        check(ItemStack.matches(before,p.getInventory().getItem(9)),"open foreign container cannot use a source capability");h.succeed();
    }
    @GameTest(template="empty") public static void shaderPacketRoundTripsSelectedSourceAndLegacyCommand(GameTestHelper h){
        for(var packet:new SkinRequestPacket[]{new SkinRequestPacket(UUID.randomUUID().toString(),SHADER,"r7",UUID.randomUUID().toString()),new SkinRequestPacket(UUID.randomUUID().toString(),SHADER)}){
            var buffer=io.netty.buffer.Unpooled.buffer();
            try{SkinRequestPacket.CODEC.encode(buffer,packet);check(packet.equals(SkinRequestPacket.CODEC.decode(buffer)),"selected source/token and legacy main-hand request survive network codec");}
            finally{buffer.release();}
        }
        h.succeed();
    }
}
