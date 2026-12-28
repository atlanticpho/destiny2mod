package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.WeaponHandTemporalWitness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="net.irisshaders.iris.targets.RenderTargets",remap=false)
public abstract class WeaponHandTemporalDepthProbe {
    @Inject(method="copyPreTranslucentDepth",at=@At("RETURN"),require=1)
    private void copied(CallbackInfo ci) { WeaponHandTemporalWitness.depthCopied(this); }
}
