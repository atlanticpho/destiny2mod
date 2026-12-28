package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeWellBdcaScene",remap=false)
public final class FeedbackWellBodyOverlayProbe {
    @Inject(method="bodyOverlays",at=@At("RETURN"))
    private void offered(CallbackInfoReturnable<List<?>> cir){NativeWellAuxiliaryFeedback.bodyOffered(this,cir.getReturnValue());}
}
