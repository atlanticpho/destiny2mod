package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcScreenRenderer",remap=false)
public class FeedbackWellAuxiliaryScreenProbe {
    @Inject(method="collect",at=@At("RETURN")) private void collected(List<?> views,CallbackInfoReturnable<Object> cir){NativeWellAuxiliaryFeedback.screenCollected(views,cir.getReturnValue());}
    @Inject(method="render",at=@At("RETURN")) private void rendered(@Coerce Object frame,@Coerce Object bindings,@Coerce Object targets,@Coerce Object scene,@Coerce Object distortion,@Coerce Object settings,CallbackInfoReturnable<Object> cir){NativeWellAuxiliaryFeedback.screenRendered(frame,cir.getReturnValue());}
}
