package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Joins only the actual returned rasters to their producing Work. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleCollector",remap=false)
public class FeedbackRiftParticleOriginsProbe {
    @Inject(method="rasters(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleCollector$Work;Ljava/lang/Integer;)Ljava/util/List;",
            at=@At("RETURN"))
    private void feedback$riftOrigins(@Coerce Object work,Integer prepared,CallbackInfoReturnable<List<?>> ci){
        NativeSolarRiftFeedback.particleOrigins(work,ci.getReturnValue());
    }
}
