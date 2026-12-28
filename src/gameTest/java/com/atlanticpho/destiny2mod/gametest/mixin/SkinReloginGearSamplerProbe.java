package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeGearShader;
import com.atlanticpho.destiny2mod.gametest.SkinReloginGlWitness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Early-launch test-only observer, not part of the production mod JAR. */
@Mixin(value = NativeGearShader.class, remap = false)
public abstract class SkinReloginGearSamplerProbe {
    @Inject(method = "apply", at = @At("HEAD"), require = 1)
    private void beforeApply(CallbackInfo callback) {
        SkinReloginGlWitness.apply((NativeGearShader) (Object) this, false);
    }
    @Inject(method = "apply", at = @At("RETURN"), require = 1)
    private void afterApply(CallbackInfo callback) {
        SkinReloginGlWitness.apply((NativeGearShader) (Object) this, true);
    }
}
