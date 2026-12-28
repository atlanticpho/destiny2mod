package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorInteraction;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Scoped to a vendor screen; does not mutate player camera options or shared combat lens state. */
@Mixin(GameRenderer.class)
public abstract class SanctuaryVendorGameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void destiny2mod$vendorLens(Camera camera, float partial, boolean configured, CallbackInfoReturnable<Double> callback) {
        if (configured && SanctuaryVendorInteraction.active()) callback.setReturnValue(SanctuaryVendorInteraction.verticalDegrees());
    }
    @Inject(method = {"bobHurt", "bobView"}, at = @At("HEAD"), cancellable = true)
    private void destiny2mod$vendorStableView(PoseStack pose, float partial, CallbackInfo callback) {
        if (SanctuaryVendorInteraction.active()) callback.cancel();
    }
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void destiny2mod$vendorNoHands(Camera camera, float partial, Matrix4f projection, CallbackInfo callback) {
        // The journal owns a vendor screen without owning an NPC camera session.
        if (net.minecraft.client.Minecraft.getInstance().screen
                instanceof com.atlanticpho.destiny2mod.client.gui.SanctuaryVendorScreen) callback.cancel();
    }
}
