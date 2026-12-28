package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.api.client.event.RenderItemInHandBobEvent;
import com.atlanticpho.destiny2mod.api.client.event.RenderLevelBobEvent;
import com.atlanticpho.destiny2mod.client.renderer.other.GunHurtBobTweak;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.joml.Matrix4f;
import com.atlanticpho.destiny2mod.client.render.NativeReticleRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 与 TACZ com.tacz.guns.mixin.client.GameRendererMixin 逐字一致（1.21.1 适配/NeoForge 事件总线）。 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Unique
    private boolean tacz$useFovSetting;

    @Shadow
    public abstract Minecraft getMinecraft();

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;clear(IZ)V"))
    private void destiny2$preserveWeaponSceneDepth(net.minecraft.client.DeltaTracker timer, CallbackInfo ci) {
        com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.captureBeforeHandClear();
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void destiny2$finishNativeLenses(net.minecraft.client.DeltaTracker timer, CallbackInfo ci) {
        com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.finishWorld();
    }

    // First local matrix is the world lens projection, before bobHurt/bobView,
    // portal distortion, or the later culling-frustum projection.
    @ModifyVariable(method = "renderLevel", at = @At("STORE"), ordinal = 0, require = 1, allow = 1)
    private Matrix4f destiny2$captureReticleLens(Matrix4f projection) {
        NativeReticleRenderer.captureLens(projection);
        com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.captureWorldProjection(projection);
        return projection;
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    public void onBobHurt(PoseStack pMatrixStack, float pPartialTicks, CallbackInfo ci) {
        LocalPlayer player;
        Entity entity = this.getMinecraft().getCameraEntity();
        if (entity instanceof LocalPlayer && !(player = (LocalPlayer) entity).isInvulnerable() && GunHurtBobTweak.onHurtBobTweak(player, pMatrixStack, pPartialTicks)) {
            ci.cancel();
            return;
        }
        if (!this.tacz$useFovSetting) {
            RenderItemInHandBobEvent.BobHurt event = new RenderItemInHandBobEvent.BobHurt();
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                ci.cancel();
            }
        } else {
            RenderLevelBobEvent.BobHurt event = new RenderLevelBobEvent.BobHurt();
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    public void onBobView(PoseStack pMatrixStack, float pPartialTicks, CallbackInfo ci) {
        if (!this.tacz$useFovSetting) {
            RenderItemInHandBobEvent.BobView event = new RenderItemInHandBobEvent.BobView();
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                ci.cancel();
            }
        } else {
            RenderLevelBobEvent.BobView event = new RenderLevelBobEvent.BobView();
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "getFov", at = @At("HEAD"))
    public void switchRenderType(Camera pActiveRenderInfo, float pPartialTicks, boolean pUseFOVSetting, CallbackInfoReturnable<Double> cir) {
        this.tacz$useFovSetting = pUseFOVSetting;
    }
}
