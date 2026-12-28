package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.SourceSwordRenderWitness;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observe the rendered player, without pre-sampling or warming the pose cache. */
@Mixin(PlayerRenderer.class)
public class SourceSwordPlayerRenderProbe {
    @Inject(method="render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("RETURN"))
    private void player(AbstractClientPlayer player,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light,CallbackInfo ci) {
        SourceSwordRenderWitness.player(player,((PlayerRenderer)(Object)this).getModel(),partial);
    }
}
