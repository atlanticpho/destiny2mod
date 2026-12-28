package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.IrisGunHandCompat;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Iris adds this method; it is absent when the optional mod is not installed. */
@Mixin(value = ItemInHandRenderer.class, priority = 500)
public abstract class IrisGunSolidHandMixin {
    @Shadow private ItemStack mainHandItem;

    @Inject(method = "iris$isAnyHandSolid", at = @At("HEAD"), cancellable = true,
        remap = false, require = 0)
    private void destiny2mod$solidWeaponBody(CallbackInfoReturnable<Boolean> cir) {
        // A translucent offhand must not suppress the gun's solid callback.
        if (IrisGunHandCompat.needsSolidHand(mainHandItem)) cir.setReturnValue(true);
    }
}
