package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.gl.program.ProgramBuilder", remap = false)
public abstract class IrisWeaponTemporalUniformMixin {
    @Inject(method = "begin", at = @At("RETURN"), require = 0)
    private static void destiny2mod$handTemporalUniforms(String name, String vertex, String geometry,
        String fragment, @Coerce Object reservedUnits, CallbackInfoReturnable<Object> cir) {
        IrisWeaponTemporalBridge.registerUniforms(cir.getReturnValue(), fragment);
    }

    @Inject(method = "build", at = @At("HEAD"), require = 0)
    private void destiny2mod$ownedMotionSampler(CallbackInfoReturnable<Object> cir) {
        IrisWeaponTemporalBridge.registerMotionSampler(this);
    }
}
