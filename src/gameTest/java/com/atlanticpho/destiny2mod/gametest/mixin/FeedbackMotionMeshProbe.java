package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockModel;
import com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockPolyMesh;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianThermalHudFeedbackSegment;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Test-only witnesses of completed operations, never another pose/render call.
 * An endBatch return is a flush boundary, not a GPU draw guarantee under Iris. */
@Mixin(value=SourceSwordMeshRender.class,remap=false)
public abstract class FeedbackMotionMeshProbe implements GuardianMotionFeedbackSegment.NativeMeshProbeInstalled {
    @Shadow(remap=false) private static SourceSwordMeshRender current;

    @Inject(method="draw",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/SourceSwordMeshRender;submit(Lcom/mojang/blaze3d/vertex/VertexBuffer;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Stream;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Values;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V",shift=At.Shift.AFTER),require=1)
    private static void residentReturned(@Coerce Object draw,CallbackInfo ci){
        GuardianMotionFeedbackSegment.swordResidentDrawReturned(current,draw);
        GuardianThermalHudFeedbackSegment.recluseResidentDrawReturned(current,draw);
    }

    @WrapOperation(method="flushModel",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/SourceSwordMeshRender;submit(Lcom/mojang/blaze3d/vertex/VertexBuffer;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Stream;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Values;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V"),require=1)
    private static void modelReturned(VertexBuffer vertices,com.atlanticpho.destiny2mod.client.render.SourceMeshDrawAttributes.Stream stream,
            com.atlanticpho.destiny2mod.client.render.SourceMeshDrawAttributes.Values values,Matrix4f view,Matrix4f projection,
            ShaderInstance shader,Operation<Void> original){
        original.call(vertices,stream,values,view,projection,shader);
        GuardianMotionFeedbackSegment.modelDrawReturned(view,projection,shader);
    }
    @Mixin(value=BedrockPolyMesh.class,remap=false)
    public abstract static class Mesh implements GuardianMotionFeedbackSegment.NativeMeshProbeInstalled {
        @Shadow(remap=false) @Final private String boneName;
        @Shadow(remap=false) @Final private int[] indices;

        @Inject(method="compile",at=@At("HEAD"),require=1)
        private void begin(PoseStack.Pose pose,VertexConsumer consumer,int light,int overlay,
                           float red,float green,float blue,float alpha,CallbackInfo ci){
            GuardianMotionFeedbackSegment.swordMeshBegin(this,boneName,indices.length);
            GuardianThermalHudFeedbackSegment.recluseMeshBegin(this,boneName,indices.length,pose.pose());
        }
        @Inject(method="compile",at=@At("RETURN"),require=1)
        private void end(CallbackInfo ci){GuardianMotionFeedbackSegment.swordMeshEnd(this);GuardianThermalHudFeedbackSegment.recluseMeshEnd(this);}

        @WrapOperation(method="compile",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),require=1)
        private VertexConsumer consumer(MultiBufferSource.BufferSource source,RenderType type,Operation<VertexConsumer> original){
            VertexConsumer result=original.call(source,type);
            GuardianMotionFeedbackSegment.swordStreamConsumer(this,source,type,result);
            GuardianThermalHudFeedbackSegment.recluseStreamConsumer(this,source,type,result);
            return result;
        }
        @Inject(method="emit",at=@At("RETURN"),require=1)
        private void submitted(int vertex,Matrix4f pose,Matrix3f normal,VertexConsumer consumer,
                               int light,int overlay,float red,float green,float blue,float alpha,CallbackInfo ci){
            GuardianMotionFeedbackSegment.swordVertexSubmitted(this,consumer);
            GuardianThermalHudFeedbackSegment.recluseVertexSubmitted(this,consumer);
        }
        @Inject(method="compile",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/SourceSwordMeshRender;defer(Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexBuffer;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Stream;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Values;Ljava/util/function/Consumer;)V",shift=At.Shift.AFTER),require=1)
        private void queued(CallbackInfo ci){
            GuardianMotionFeedbackSegment.modelQueued(this);
        }
    }

    @Mixin(value=BedrockModel.class,remap=false)
    public abstract static class Model implements GuardianMotionFeedbackSegment.NativeMeshProbeInstalled {
        @WrapOperation(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch(Lnet/minecraft/client/renderer/RenderType;)V"),require=1)
        private void flushed(MultiBufferSource.BufferSource source,RenderType type,Operation<Void> original){
            original.call(source,type);
            GuardianMotionFeedbackSegment.swordStreamFlushReturned(source,type);
            GuardianThermalHudFeedbackSegment.recluseStreamFlushReturned(source,type);
        }
    }
}
