package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcLightRenderer",remap=false)
public class FeedbackRiftLightDrawProbe {
 @Inject(method="raster(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$GridResult;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Z)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$Result;",at=@At("HEAD"),require=1)
 private void before(@Coerce Object grid,@Coerce Object shared,@Coerce Object targets,boolean legacy,CallbackInfoReturnable<?> ci){NativeSolarRiftFeedback.lightsBegin();}
 @Inject(method="raster(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$GridResult;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Z)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$Result;",at=@At("RETURN"),require=1)
 private void after(@Coerce Object grid,@Coerce Object shared,@Coerce Object targets,boolean legacy,CallbackInfoReturnable<?> ci){NativeSolarRiftFeedback.lightsReturned(ci.getReturnValue());}
}
