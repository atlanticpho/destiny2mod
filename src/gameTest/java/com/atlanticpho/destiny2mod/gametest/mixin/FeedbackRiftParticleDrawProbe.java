package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes a normally returned production particle draw. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer",remap=false)
public class FeedbackRiftParticleDrawProbe {
    @Inject(method="draw(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleRenderer$Draw;)V",at=@At("RETURN"))
    private void feedback$riftDrawReturned(@Coerce Object draw,CallbackInfo ci){
        NativeSolarRiftFeedback.particleDrawReturned(draw);
    }
}
