package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer$Session",remap=false)
public class FeedbackWellAuxiliaryFrameProbe {
    @Inject(method="finishFrame",at=@At("RETURN")) private void completed(CallbackInfo ci){NativeWellAuxiliaryFeedback.frameCompleted();com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarPersistentFeedback.frameCompleted();com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback.frameCompleted();}
}
