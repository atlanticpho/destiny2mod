package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Inventory synchronization replaces stacks without replacing the weapon instance. */
public final class NativeWeaponInstance {
    public static boolean same(ItemStack rendered,ItemStack held) {
        if(rendered==held)return true;
        if(rendered==null||held==null||rendered.isEmpty()||held.isEmpty()||rendered.getItem()!=held.getItem())return false;
        String id=ShotContext.weaponId(rendered);
        if(id.isEmpty()||!id.equals(ShotContext.weaponId(held)))return false;
        var a=IGun.getIGunOrNull(rendered);var b=IGun.getIGunOrNull(held);
        return a!=null&&b!=null&&a.getGunId(rendered).equals(b.getGunId(held));
    }
    // Remote players synchronize MAINHAND equipment, not their inventory selection.
    public static int slot(LivingEntity entity){return entity==net.minecraft.client.Minecraft.getInstance().player&&entity instanceof Player player?player.getInventory().selected:-1;}
    private NativeWeaponInstance(){}
}
