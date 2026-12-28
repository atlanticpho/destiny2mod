package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianThermalHudFeedbackSegment;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Addon-only observation of actual queue creation and a completed draw call. */
@Mixin(value=NativeLensRenderer.class,remap=false)
public abstract class FeedbackThermalLensProbe {
    @Inject(method="capture(Ljava/lang/String;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;[F[II)Z",at=@At("HEAD"),require=1,remap=false)
    private static void captureBegin(CallbackInfoReturnable<Boolean> result){GuardianThermalHudFeedbackSegment.lensCaptureBegin();}
    @Inject(method="capture(Ljava/lang/String;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;[F[II)Z",at=@At("RETURN"),require=1,remap=false)
    private static void captureEnd(CallbackInfoReturnable<Boolean> result){GuardianThermalHudFeedbackSegment.lensCaptureEnd();}
    @Inject(method="finishLenses()V",at=@At("HEAD"),require=1,remap=false)
    private static void flushBegin(CallbackInfo result){GuardianThermalHudFeedbackSegment.lensFlushBegin();}
    @WrapOperation(method="finishLenses()V",at=@At(value="FIELD",target="Lcom/atlanticpho/destiny2mod/client/render/NativeLensRenderer$Draw;layer:Lcom/atlanticpho/destiny2mod/client/render/NativeLensRenderer$Layer;",opcode=Opcodes.GETFIELD,remap=false),require=1,remap=false)
    private static NativeLensRenderer.Layer layerRead(@Coerce Object draw,Operation<NativeLensRenderer.Layer> original){
        var layer=original.call(draw);GuardianThermalHudFeedbackSegment.lensLayerRead(draw,layer);return layer;
    }
    @Inject(method="finishLenses()V",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V",shift=At.Shift.AFTER,remap=false),require=1,remap=false)
    private static void submitted(CallbackInfo result){GuardianThermalHudFeedbackSegment.lensDrawSubmitted();}
    @Inject(method="finishLenses()V",at=@At("RETURN"),require=1,remap=false)
    private static void flushEnd(CallbackInfo result){GuardianThermalHudFeedbackSegment.lensFlushEnd();}
}
