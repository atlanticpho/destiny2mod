package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.FeedbackWarlockAVSharedObserver;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer",remap=false)
public abstract class FeedbackWarlockAVSharedRasterProbe {
    @Inject(method="draw",at=@At("HEAD"),require=1,remap=false)
    private void feedback$drawBegin(@Coerce Object draw,CallbackInfo ignored){FeedbackWarlockAVSharedObserver.drawBegin(draw);}
    @WrapOperation(method="draw",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMaterialGl;bindRaster(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMaterialGl$RasterPipeline;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarOwnedMaterialBindings$BoundStage;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarOwnedMaterialBindings$BoundStage;)V",remap=false),require=1,remap=false)
    private void feedback$bound(@Coerce Object device,@Coerce Object pipeline,@Coerce Object vertex,@Coerce Object pixel,Operation<Void> original){
        original.call(device,pipeline,vertex,pixel);FeedbackWarlockAVSharedObserver.bound(pipeline,vertex,pixel);
    }
    @Inject(method="draw",at=@At("RETURN"),require=1,remap=false)
    private void feedback$drawReturned(@Coerce Object draw,CallbackInfo ignored){FeedbackWarlockAVSharedObserver.drawReturned(draw);}
}
