package com.atlanticpho.destiny2mod.event;

import com.atlanticpho.destiny2mod.component.AmmoType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

/** Server-side per-weapon pickup calculation. Change amount, never write a shared player pool.
 * Fired only for carried weapons matching the brick. Automatic reloads are not manual reloads. */
public final class WeaponAmmoPickupEvent extends Event {
    private final ServerPlayer player;
    private final ItemStack weapon;
    private final AmmoType type;
    private int amount;
    public WeaponAmmoPickupEvent(ServerPlayer player,ItemStack weapon,AmmoType type,int amount){
        this.player=player;this.weapon=weapon;this.type=type;setAmount(amount);
    }
    public ServerPlayer getPlayer(){return player;}
    public ItemStack getWeapon(){return weapon;}
    public AmmoType getAmmoType(){return type;}
    public int getAmount(){return amount;}
    public void setAmount(int amount){this.amount=Math.clamp(amount,0,100000);}
}
