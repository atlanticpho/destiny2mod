package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.WeaponHandTemporalWitness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets = "net.irisshaders.iris.pathways.HandRenderer", remap = false)
public abstract class WeaponHandTemporalIrisProbe {
    @Inject(method="renderSolid",at=@At("HEAD"),require=1) private void solid(CallbackInfo ci) { WeaponHandTemporalWitness.handStart("solid"); }
    @Inject(method="renderTranslucent",at=@At("HEAD"),require=1) private void late(CallbackInfo ci) { WeaponHandTemporalWitness.handStart("translucent"); }
    @Inject(method={"renderSolid","renderTranslucent"},at=@At("RETURN"),require=2) private void end(CallbackInfo ci) { WeaponHandTemporalWitness.handEnd(); }
}
