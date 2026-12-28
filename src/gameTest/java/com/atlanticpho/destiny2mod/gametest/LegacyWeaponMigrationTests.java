package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.gametest.*;

/** Real save-compatible aliases must migrate only their actual carried slot. */
@GameTestHolder("destiny2mod_volley")
@PrefixGameTestTemplate(false)
public final class LegacyWeaponMigrationTests {
    @GameTest(template="empty")
    public static void oldItemsBecomeLatestWithoutLosingInstance(GameTestHelper h) {
        var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"LegacyWeaponTest"));
        Item[] aliases={ModRegistry.SWEET_BUSINESS_GUN.get(),ModRegistry.SUNSHOT_GUN.get()};
        String[] ids={"weapon_1345867570","weapon_2907129557"};
        for(int slot=0;slot<aliases.length;slot++) {
            var old=new ItemStack(aliases[slot]);String instance=ShotContext.ensureWeaponId(old);
            old.set(ModDataComponents.GUN_AMMO.get(),7);
            old.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("preserved save"));
            player.getInventory().setItem(slot,old);
            // A menu-owned copy must never mutate this player's similarly numbered slot.
            var detached=old.copy();old.getItem().inventoryTick(detached,h.getLevel(),player,slot,false);
            if(player.getInventory().getItem(slot)!=old)throw new AssertionError("Detached stack migrated a different slot");
            old.getItem().inventoryTick(old,h.getLevel(),player,slot,false);
            var migrated=player.getInventory().getItem(slot);
            if(!migrated.is(ModRegistry.GENERATED_GUNS.get(ids[slot]).value())
                ||!ShotContext.weaponId(migrated).equals(instance)
                ||!migrated.getHoverName().getString().equals("preserved save")
                ||IGun.getIGunOrNull(migrated).getCurrentAmmoCount(migrated)!=7)
                throw new AssertionError("Latest weapon migration lost save components: "+ids[slot]);
        }
        h.succeed();
    }
}
