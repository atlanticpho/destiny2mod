package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The actual draw, after Iris selects its FBO, and before Iris restores it. */
@Mixin(VertexBuffer.class)
public abstract class WeaponMotionVertexBufferMixin {
    @Inject(method="_drawWithShader",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/ShaderInstance;apply()V",shift=At.Shift.AFTER))
    private void destiny2mod$bindOwnedMotion(Matrix4f modelView,Matrix4f projection,ShaderInstance shader,CallbackInfo ci){
        IrisWeaponMotionBridge.afterShaderApply(shader);
    }
    @Inject(method="_drawWithShader",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/ShaderInstance;clear()V"))
    private void destiny2mod$restoreOwnedMotion(Matrix4f modelView,Matrix4f projection,ShaderInstance shader,CallbackInfo ci){
        IrisWeaponMotionBridge.beforeShaderClear();
    }
}
