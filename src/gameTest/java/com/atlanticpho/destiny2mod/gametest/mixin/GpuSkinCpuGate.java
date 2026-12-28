package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.SourceSkinGpu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Same current assets and renderer, test-only CPU fallback for timing comparison. */
@Mixin(SourceSkinGpu.class)
public abstract class GpuSkinCpuGate {
    @Inject(method="supported",at=@At("HEAD"),cancellable=true,require=1)
    private static void cpu(CallbackInfoReturnable<Boolean> result){
        if(Boolean.getBoolean("destiny2mod.heldWeaponPerfCpuSkin"))result.setReturnValue(false);
    }
}
