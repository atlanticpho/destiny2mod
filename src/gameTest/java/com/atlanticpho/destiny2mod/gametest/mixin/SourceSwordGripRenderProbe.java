package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.animation.SourceSwordPose;
import com.atlanticpho.destiny2mod.client.renderer.item.GunItemRenderer;
import com.atlanticpho.destiny2mod.gametest.SourceSwordRenderWitness;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Test-only matrix witness inside the actual item renderer, including shadow. */
@Mixin(GunItemRenderer.class)
public class SourceSwordGripRenderProbe {
    @WrapOperation(method="*",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/animation/SourceSwordPose;heldRoot(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean grip(PoseStack pose,ItemStack stack,Operation<Boolean> original) {
        var palm=new org.joml.Matrix4f(pose.last().pose()).translate(.5f,.5f,.5f)
            .translate(-1f/16,-.125f,.625f)
            .rotate(com.mojang.math.Axis.YN.rotationDegrees(180))
            .rotate(com.mojang.math.Axis.XP.rotationDegrees(90)).translate(0,.625f,0)
            .transformPosition(new Vector3f());
        boolean applied=original.call(pose,stack);
        if(applied&&SourceSwordRenderWitness.enabled()) {
            // Source mesh origin passes through Bedrock's Y=24 pixel frame.
            var actual=pose.last().pose().transformPosition(new Vector3f(0,1.5f,0));
            SourceSwordRenderWitness.grip(palm.distance(actual));
        }
        return applied;
    }
}
