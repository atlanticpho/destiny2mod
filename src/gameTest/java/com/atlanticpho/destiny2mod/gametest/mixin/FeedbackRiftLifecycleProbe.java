package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarRiftPresentation",remap=false)
public class FeedbackRiftLifecycleProbe {
 @Inject(method="receive",at=@At("RETURN"),require=1) private static void actual(@Coerce Object packet,CallbackInfo ci){NativeSolarRiftFeedback.lifecycleReturned(packet);}
}
