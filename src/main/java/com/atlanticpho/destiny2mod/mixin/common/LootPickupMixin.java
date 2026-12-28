package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.loot.LootDrops;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** Preserve vanilla pre/post pickup hooks and ownership checks, without creative overflow deletion. */
@Mixin(ItemEntity.class)
public abstract class LootPickupMixin {
    @Redirect(method="playerTouch",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean destiny2$insertLoot(Inventory inventory,ItemStack stack){
        if(!LootDrops.represented((ItemEntity)(Object)this))return inventory.add(stack);
        int before=stack.getCount();
        var remainder=ItemHandlerHelper.insertItemStacked(new PlayerMainInvWrapper(inventory),stack.copy(),false);
        stack.setCount(remainder.getCount());
        if(stack.getCount()<before){inventory.setChanged();return true;}
        return false;
    }
}
