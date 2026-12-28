package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.client.mobility.EmoteFacing;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerRenderer.class)
public abstract class EmoteFacingMixin {
    @org.spongepowered.asm.mixin.injection.Inject(
            method="scale(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;F)V",
            at=@org.spongepowered.asm.mixin.injection.At("TAIL"))
    private void destiny2mod$effigyGround(AbstractClientPlayer player,PoseStack pose,float partial,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.groundRecovery(player,partial,pose);
    }
    @WrapMethod(method="render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void destiny2mod$emoteFacing(AbstractClientPlayer player,float yaw,float partial,PoseStack pose,
                                        MultiBufferSource buffers,int light,Operation<Void> original) {
        Float facing=EmoteClient.facingYaw(player,partial);
        if(facing==null)original.call(player,yaw,partial,pose,buffers,light);
        else EmoteFacing.render(player,facing,()->original.call(player,facing,partial,pose,buffers,light));
    }
}
