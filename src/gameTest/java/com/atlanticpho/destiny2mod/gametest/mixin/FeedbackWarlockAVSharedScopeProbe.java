package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.FeedbackWarlockAVSharedObserver;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcEventParticleRenderer",remap=false)
public abstract class FeedbackWarlockAVSharedScopeProbe {
    @Inject(method="render",at=@At("HEAD"),require=1,remap=false)
    private void feedback$eventSceneBegin(List<?> live,@Coerce Object space,@Coerce Object shared,@Coerce Object targets,@Coerce Object scene,CallbackInfo ci){
        FeedbackWarlockAVSharedObserver.renderBegin(targets,scene);
    }
    @Inject(method="render",at=@At("RETURN"),require=1,remap=false)
    private void feedback$eventSceneEnd(CallbackInfo ci){FeedbackWarlockAVSharedObserver.renderEnd();}
    @WrapOperation(method="render",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleRenderer;render(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleRenderer$Frame;)V",remap=false),require=1,remap=false)
    private void feedback$sharedRender(@Coerce Object raster,@Coerce Object frame,Operation<Void> original,@Local(argsOnly=true) List<?> live){
        FeedbackWarlockAVSharedObserver.begin(frame,live);
        boolean returned=false;try{original.call(raster,frame);returned=true;}finally{FeedbackWarlockAVSharedObserver.endScope();if(!returned)FeedbackWarlockAVSharedObserver.renderEnd();}
    }
    @WrapOperation(method="render",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;clear(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;[F)V",remap=false),require=1,remap=false)
    private void feedback$eventClear(@Coerce Object targets,@Coerce Object target,float[] rgba,Operation<Void> original){
        original.call(targets,target,rgba);
        FeedbackWarlockAVSharedObserver.displayClearReturned(targets,target,rgba);
    }
    @WrapOperation(method="render",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;compose(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Composition;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;)V",remap=false),require=1,remap=false)
    private void feedback$eventDisplay(@Coerce Object targets,@Coerce Object mode,@Coerce Object base,@Coerce Object effect,@Coerce Object second,@Coerce Object output,Operation<Void> original){
        original.call(targets,mode,base,effect,second,output);
        FeedbackWarlockAVSharedObserver.displayResolveReturned(targets,mode,base,effect,second,output);
    }
    @WrapOperation(method="render",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;copy(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;)V",remap=false),require=1,remap=false)
    private void feedback$eventDisplayCopy(@Coerce Object targets,@Coerce Object source,@Coerce Object destination,Operation<Void> original){
        original.call(targets,source,destination);
        FeedbackWarlockAVSharedObserver.displayCopyReturned(targets,source,destination);
    }
}
