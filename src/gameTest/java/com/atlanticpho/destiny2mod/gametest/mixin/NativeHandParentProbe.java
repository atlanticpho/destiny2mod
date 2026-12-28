package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.SourceReticleFrameClientSmoke;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ItemInHandRenderer.class)
public abstract class NativeHandParentProbe {
    @Inject(method="renderHandsWithItems",at=@At("HEAD"),require=1)
    private void beforeHostLook(float partial,PoseStack pose,MultiBufferSource.BufferSource buffers,
            LocalPlayer player,int light,CallbackInfo ci){
        SourceReticleFrameClientSmoke.hostParent(pose.last().pose());
    }
}
