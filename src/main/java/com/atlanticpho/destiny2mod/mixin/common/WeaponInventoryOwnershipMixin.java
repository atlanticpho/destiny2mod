package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.menu.WeaponResourceOwnership;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.item.ItemStack;

/** Coalesce real inventory mutations; no recurring complete inventory polling. */
@Mixin(Inventory.class)
public abstract class WeaponInventoryOwnershipMixin {
    @Shadow @Final public Player player;
    @Inject(method={"setChanged","clearContent","dropAll","setItem","removeItem(Lnet/minecraft/world/item/ItemStack;)V"},at=@At("TAIL"))
    private void destiny2mod$resourcesChanged(CallbackInfo info){WeaponResourceOwnership.inventoryChanged(player);}
    @Inject(method={"removeItem(II)Lnet/minecraft/world/item/ItemStack;","removeItemNoUpdate"},at=@At("RETURN"))
    private void destiny2mod$resourcesRemoved(CallbackInfoReturnable<ItemStack> info){if(com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(info.getReturnValue())!=null)WeaponResourceOwnership.inventoryChanged(player);}
}
