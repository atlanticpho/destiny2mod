package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.FeedbackDaybreakGeometryProbe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer",remap=false)
public class FeedbackDaybreakGeometryDrawProbe {
    @Inject(method="draw(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleRenderer$Draw;)V",at=@At("RETURN"))
    private void completed(@Coerce Object draw,CallbackInfo ci){FeedbackDaybreakGeometryProbe.submitted(draw);}
}
