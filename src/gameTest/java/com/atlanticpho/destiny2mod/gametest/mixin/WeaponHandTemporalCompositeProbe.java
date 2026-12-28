package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.WeaponHandTemporalWitness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="net.irisshaders.iris.pipeline.IrisRenderingPipeline",remap=false)
public abstract class WeaponHandTemporalCompositeProbe {
    @Inject(method="finalizeLevelRendering",at=@At("HEAD"),require=1)
    private void before(CallbackInfo ci) { WeaponHandTemporalWitness.beforeComposite(this); }
}
