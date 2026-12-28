package com.atlanticpho.destiny2mod.mixin.common;
import com.atlanticpho.destiny2mod.range.RangeService;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Also blocks standard direct drops outside the normal death event, without affecting player-tossed items. */
@Mixin(Entity.class)
public abstract class RangeDropMixin {
    @Inject(method="spawnAtLocation(Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;",at=@At("HEAD"),cancellable=true)
    private void range$noDrops(ItemStack stack,float offset,CallbackInfoReturnable<ItemEntity> ci){if(RangeService.training((Entity)(Object)this))ci.setReturnValue(null);}
}
