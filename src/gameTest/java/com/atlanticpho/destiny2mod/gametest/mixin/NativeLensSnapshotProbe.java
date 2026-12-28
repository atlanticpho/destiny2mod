package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.gametest.NativeLensSnapshotWitness;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NativeLensRenderer.class, remap = false)
public abstract class NativeLensSnapshotProbe {
    @Inject(method = "capture", at = @At("HEAD"), require = 1)
    private static void beforeCapture(String bone, PoseStack.Pose pose, float[] vertices, int[] indices, int light, CallbackInfo callback) {
        NativeLensSnapshotWitness.captureHead(pose);
    }
    @Inject(method = "capture", at = @At("RETURN"), require = 1)
    private static void afterCapture(String bone, PoseStack.Pose pose, float[] vertices, int[] indices, int light, CallbackInfo callback) {
        NativeLensSnapshotWitness.captureReturn();
    }
    @Inject(method = "finishLenses", at = @At("HEAD"), require = 1)
    private static void beforeFlush(CallbackInfo callback) { NativeLensSnapshotWitness.flushHead(); }
}
