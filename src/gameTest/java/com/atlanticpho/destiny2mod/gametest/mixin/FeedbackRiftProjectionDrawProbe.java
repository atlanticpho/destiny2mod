package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Scopes the actual field projection render; the draw witness is separate. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarRiftFieldProjection",remap=false)
public class FeedbackRiftProjectionDrawProbe {
    @Inject(method="render(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarRiftPresentation$FieldCast;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;)V",
            at=@At("HEAD"))
    private void feedback$riftProjectionBegin(@Coerce Object cast,@Coerce Object shared,@Coerce Object targets,
            @Coerce Object scene,CallbackInfo ci){
        NativeSolarRiftFeedback.projectionBegin(cast);
    }
    @Inject(method="render(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarRiftPresentation$FieldCast;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;)V",
            at=@At("RETURN"))
    private void feedback$riftProjectionReturned(@Coerce Object cast,@Coerce Object shared,@Coerce Object targets,
            @Coerce Object scene,CallbackInfo ci){
        NativeSolarRiftFeedback.projectionReturned(cast);
    }
}
