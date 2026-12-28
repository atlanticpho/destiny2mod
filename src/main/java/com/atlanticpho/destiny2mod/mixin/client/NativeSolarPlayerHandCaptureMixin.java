package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.player.AbstractClientPlayer;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.injection.At;

import org.spongepowered.asm.mixin.injection.ModifyArg;


/** Reads vanilla's final posed hand vertices. It preserves the original draw. */
@Mixin(PlayerRenderer.class)
abstract class NativeSolarPlayerHandCaptureMixin {

    @ModifyArg(method="renderHand",at=@At(value="INVOKE",target="Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"),index=1)
    private VertexConsumer destiny2mod$captureHand(VertexConsumer original,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly=true) AbstractClientPlayer player) {
        return NativeSolarMcMeshCapture.hand(original,player);
    }
}
