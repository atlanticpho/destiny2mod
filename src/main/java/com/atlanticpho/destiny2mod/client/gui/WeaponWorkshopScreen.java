package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.network.WorkshopStatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Direct launch and test entry point for the shipped weapon tab. */
public final class WeaponWorkshopScreen extends ArmorModsScreen {
    public WeaponWorkshopScreen(ItemStack gun){this(Minecraft.getInstance().screen,gun);}
    WeaponWorkshopScreen(net.minecraft.client.gui.screens.Screen parent,ItemStack gun){super(parent,false);bindWeapon(gun);}
    public static void receive(WorkshopStatePacket packet){
        // Stack updates are authoritative and delivered through the inventory menu.
        if(Minecraft.getInstance().screen instanceof ArmorModsScreen mods)mods.workshopState(packet);
    }
}
