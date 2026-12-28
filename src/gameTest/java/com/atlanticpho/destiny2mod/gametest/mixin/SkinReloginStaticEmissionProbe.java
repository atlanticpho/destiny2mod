package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeGearRenderer;
import com.atlanticpho.destiny2mod.gametest.SkinReloginClientSmoke;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Required early observer: no test invocation or alteration of the production consumer result. */
@Mixin(value = NativeGearRenderer.class, remap = false)
public abstract class SkinReloginStaticEmissionProbe {
    @Inject(method = "integratesStaticEmission", at = @At("RETURN"), require = 1)
    private static void observe(RenderType type, ResourceLocation color, CallbackInfoReturnable<Boolean> callback) {
        SkinReloginClientSmoke.observeStaticEmissionConsumer(type, color, callback.getReturnValue());
    }
}
