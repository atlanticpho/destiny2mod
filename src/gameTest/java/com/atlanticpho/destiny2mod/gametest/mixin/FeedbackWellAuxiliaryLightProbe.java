package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcLightRenderer",remap=false)
public class FeedbackWellAuxiliaryLightProbe {
    @Inject(method="prepareGrid(Ljava/util/List;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameBindings$Frame;ZLcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightFrame$GridSettings;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$GridResult;",at=@At("RETURN"))
    private void prepared(List<?> groups,@Coerce Object frame,boolean fp,@Coerce Object settings,@Coerce Object targets,CallbackInfoReturnable<Object> cir){NativeWellAuxiliaryFeedback.lightPrepared(groups,cir.getReturnValue());}
    @Inject(method="raster(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$GridResult;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$Result;",at=@At("RETURN"))
    private void raster(@Coerce Object prepared,@Coerce Object shared,@Coerce Object targets,CallbackInfoReturnable<Object> cir){NativeWellAuxiliaryFeedback.lightRaster(prepared,cir.getReturnValue());}
}
