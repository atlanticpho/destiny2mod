package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.gametest.SourceSwordRenderWitness;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(NativeLensRenderer.class)
public class SourceSwordRenderLensProbe {
    @Inject(method="capture",at=@At("HEAD"))
    private static void begin(String bone,PoseStack.Pose pose,float[] vertices,int[] indices,int light,CallbackInfo ci){SourceSwordRenderWitness.beginCapture();}
    @Inject(method="capture",at=@At("RETURN"))
    private static void end(String bone,PoseStack.Pose pose,float[] vertices,int[] indices,int light,CallbackInfo ci){SourceSwordRenderWitness.endCapture();}
}
