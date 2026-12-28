package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.WeaponHandTemporalWitness;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(RenderType.class)
public abstract class WeaponHandTemporalTypeProbe {
    @Inject(method="draw",at=@At("HEAD"),require=1) private void begin(CallbackInfo ci) { WeaponHandTemporalWitness.renderTypeStart((RenderType)(Object)this); }
    @Inject(method="draw",at=@At("RETURN"),require=1) private void end(CallbackInfo ci) { WeaponHandTemporalWitness.renderTypeEnd(); }
}
