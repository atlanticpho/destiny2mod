package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;

import com.atlanticpho.destiny2mod.api.item.IGun;

import net.minecraft.client.player.LocalPlayer;

import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerInspect 一致（1.21.1 适配）。
 */
public class LocalPlayerInspect {
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;

    public LocalPlayerInspect(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public void inspect() {
        ItemStack gunItemStack = this.player.getMainHandItem();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return;
        }
        if (this.data.clientStateLock) {
            return;
        }
        TimelessAPI.getGunDisplay(gunItemStack).ifPresent(display->{
            var machine=display.getAnimationStateMachine();
            if(machine!=null)machine.trigger("inspect");
        });
    }
}
