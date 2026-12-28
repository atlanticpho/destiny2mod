package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;

/** Preserve the actual ModelPart initial hierarchy alongside its real draw.
 * Custom non-cube consumers keep their existing posed-world capture. */
@Mixin(ModelPart.class)
abstract class NativeSolarModelPartBindCaptureMixin {
    @WrapMethod(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V")
    private void destiny2mod$restHierarchy(PoseStack pose,VertexConsumer buffer,int light,int overlay,int colour,
            Operation<Void> draw) {
        try(var scope=NativeSolarMcMeshCapture.beginModelPart((ModelPart)(Object)this,buffer)){
            draw.call(pose,buffer,light,overlay,colour);
        }
    }
    @WrapMethod(method="compile(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V")
    private void destiny2mod$actualAffine(PoseStack.Pose pose,VertexConsumer buffer,int light,int overlay,int colour,
            Operation<Void> draw) {
        try(var scope=NativeSolarMcMeshCapture.beginModelPartCompile((ModelPart)(Object)this,pose,buffer)){
            draw.call(pose,buffer,light,overlay,colour);
        }
    }
}
