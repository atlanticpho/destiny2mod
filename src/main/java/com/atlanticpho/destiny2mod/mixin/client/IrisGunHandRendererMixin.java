package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.IrisGunHandCompat;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Iris otherwise classifies only translucent BlockItems for its late hand pass. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.pathways.HandRenderer", remap = false)
public abstract class IrisGunHandRendererMixin {
    @Inject(method = "isHandTranslucent", at = @At("HEAD"), cancellable = true)
    private void destiny2mod$translucentGun(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (IrisGunHandCompat.needsTranslucentHand(stack)) cir.setReturnValue(true);
    }

    /** Only the immutable flash captured by the solid pass is drawn here. */
    @Inject(method = "renderTranslucent", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/GameRenderer;resetProjectionMatrix(Lorg/joml/Matrix4f;)V"))
    private void destiny2mod$finishGunEffects(CallbackInfo ci) {
        com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.flushIrisHandEffects();
    }
    @Inject(method="renderTranslucent",at=@At("RETURN"))
    private void destiny2mod$finishSkippedHand(CallbackInfo ci){
        com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.flushIrisHandEffects();
    }
}
