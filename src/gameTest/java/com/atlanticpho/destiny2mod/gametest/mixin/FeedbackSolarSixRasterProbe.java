package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarSixFxClientObserver;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reads the returned packer objects and the completed draw, without replacing
 * either the production geometry, source clocks or render arguments. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleCollector",remap=false)
public class FeedbackSolarSixRasterProbe {
    @Inject(method="rasters",at=@At("RETURN"))
    private void packed(@Coerce Object work,Integer prepared,CallbackInfoReturnable<List<?>> ci){
        NativeSolarSixFxClientObserver.packed(work,ci.getReturnValue());
        com.atlanticpho.destiny2mod.gametest.feedback.NativeGoldenPoseSourceObserver.packed(work,ci.getReturnValue());
        com.atlanticpho.destiny2mod.gametest.feedback.TitanMaulMode2Feedback.packed(work,ci.getReturnValue());
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer",remap=false)
    public static class Submitted {
        @Inject(method="draw",at=@At("RETURN"))
        private void submitted(@Coerce Object draw,CallbackInfo ci){NativeSolarSixFxClientObserver.submitted(draw);com.atlanticpho.destiny2mod.gametest.feedback.NativeGoldenPoseSourceObserver.submitted(draw);com.atlanticpho.destiny2mod.gametest.feedback.TitanMaulMode2Feedback.submitted(draw);}
    }
}
