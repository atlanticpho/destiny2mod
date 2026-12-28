package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.armor.WornArmor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Inventory clicks and local equip prediction may precede the server echo. */
@Mixin(Inventory.class)
public abstract class LocalEquipmentChangesMixin {
    @Shadow @Final public Player player;

    private void destiny2mod$slot(int index){
        if(index>=37&&index<=39&&player instanceof LocalPlayer local)
            WornArmor.equipment(local,index==39?EquipmentSlot.HEAD:index==38?EquipmentSlot.CHEST:EquipmentSlot.LEGS);
    }
    // Inventory subtracts compartment sizes from the index in-place. Record
    // the global slot before that rewrite and resolve the stack at tick end.
    @Inject(method="setItem",at=@At("HEAD"))
    private void destiny2mod$set(int index,ItemStack item,CallbackInfo ci){destiny2mod$slot(index);}
    @Inject(method="removeItem(II)Lnet/minecraft/world/item/ItemStack;",at=@At("HEAD"))
    private void destiny2mod$remove(int index,int amount,CallbackInfoReturnable<ItemStack> ci){destiny2mod$slot(index);}
    @Inject(method="removeItemNoUpdate",at=@At("HEAD"))
    private void destiny2mod$take(int index,CallbackInfoReturnable<ItemStack> ci){destiny2mod$slot(index);}
    @Inject(method={"dropAll","clearContent","replaceWith","removeItem(Lnet/minecraft/world/item/ItemStack;)V"},at=@At("RETURN"))
    private void destiny2mod$refresh(CallbackInfo ci){if(player instanceof LocalPlayer)WornArmor.local();}

    @Mixin(Player.class)
    public static abstract class Equip {
        @Inject(method="setItemSlot",at=@At("RETURN"))
        private void destiny2mod$equip(EquipmentSlot slot,ItemStack item,CallbackInfo ci){
            if((Object)this instanceof AbstractClientPlayer target&&slot.isArmor())WornArmor.equipment(target,slot);
        }
    }
}
