package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeWellBdcaScene$Phase",remap=false)
public class FeedbackWellAuxiliaryPhaseProbe {
    @Inject(method="start",at=@At("RETURN")) private void start(@Coerce Object work,@Coerce Object clock,float elapsed,CallbackInfo ci){NativeWellAuxiliaryFeedback.source(this,work,clock,"start",elapsed);}
    @Inject(method="end",at=@At("RETURN")) private void end(@Coerce Object work,@Coerce Object clock,CallbackInfo ci){NativeWellAuxiliaryFeedback.source(this,work,clock,"end",0);}
    @Inject(method="stop",at=@At("RETURN")) private void stop(@Coerce Object work,@Coerce Object clock,CallbackInfo ci){NativeWellAuxiliaryFeedback.source(this,work,clock,"stop",0);}
}
