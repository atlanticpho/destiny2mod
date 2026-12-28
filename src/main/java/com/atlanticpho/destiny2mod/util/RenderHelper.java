package com.atlanticpho.destiny2mod.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.lwjgl.opengl.GL11;

/**
 * 使用传入姿态变换贴图四角。
 * 裁剪：OptifineCompat 的 OptiFine 特殊 stencil 处理（本 mod 无 OptiFine 兼容层）。
 * 1.21.1 适配：getPositionTexShader / begin / drawWithShader / getSkinTextureLocation / renderRightHand / renderLeftHand。
 */
public final class RenderHelper {
    public static void blit(PoseStack poseStack, float x, float y, float uOffset, float vOffset, float pWidth, float height, float textureWidth, float textureHeight) {
        blit(poseStack, x, y, pWidth, height, uOffset, vOffset, pWidth, height, textureWidth, textureHeight);
    }

    private static void blit(PoseStack poseStack, float x, float y, float pWidth, float height, float uOffset, float vOffset, float uWidth, float vHeight, float textureWidth, float textureHeight) {
        innerBlit(poseStack, x, x + pWidth, y, y + height, 0.0f, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
    }

    private static void innerBlit(PoseStack poseStack, float x1, float x2, float y1, float y2, float blitOffset, float uWidth, float vHeight, float uOffset, float vOffset, float textureWidth, float textureHeight) {
        innerBlit(poseStack, x1, x2, y1, y2, blitOffset, (uOffset + 0.0f) / textureWidth, (uOffset + uWidth) / textureWidth, (vOffset + 0.0f) / textureHeight, (vOffset + vHeight) / textureHeight);
    }

    private static void innerBlit(PoseStack poseStack, float x1, float x2, float y1, float y2, float blitOffset, float minU, float maxU, float minV, float maxV) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        var pose = poseStack.last().pose();
        BufferBuilder bufferbuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferbuilder.addVertex(pose, x1, y2, blitOffset).setUv(minU, maxV);
        bufferbuilder.addVertex(pose, x2, y2, blitOffset).setUv(maxU, maxV);
        bufferbuilder.addVertex(pose, x2, y1, blitOffset).setUv(maxU, minV);
        bufferbuilder.addVertex(pose, x1, y1, blitOffset).setUv(minU, minV);
        BufferUploader.drawWithShader(bufferbuilder.build());
    }

    public static void enableItemEntityStencilTest() {
        RenderSystem.assertOnRenderThread();
        Minecraft.getInstance().getMainRenderTarget().enableStencil();
        GL11.glEnable(GL11.GL_STENCIL_TEST);
    }

    public static void disableItemEntityStencilTest() {
        RenderSystem.assertOnRenderThread();
        GL11.glDisable(GL11.GL_STENCIL_TEST);
    }

    public static void renderFirstPersonArm(LocalPlayer player, HumanoidArm hand, PoseStack matrixStack, int combinedLight) {
        renderFirstPersonArm(player, hand, matrixStack, combinedLight, false);
    }

    public static void renderFirstPersonArm(LocalPlayer player, HumanoidArm hand, PoseStack matrixStack, int combinedLight, boolean mounted) {
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
        PlayerRenderer renderer = (PlayerRenderer) renderManager.getRenderer(player);
        MultiBufferSource.BufferSource buffer = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers();
        int oldId = RenderSystem.getShaderTexture(0);
        net.minecraft.client.resources.PlayerSkin skin = Minecraft.getInstance().getSkinManager().getInsecureSkin(player.getGameProfile());
        RenderSystem.setShaderTexture(0, skin.texture());
        try(var temporal=com.atlanticpho.destiny2mod.client.render.WeaponArmTemporalScope.begin(player,buffer,mounted ? hand : null)){
            if (hand == HumanoidArm.RIGHT) {
                renderer.renderRightHand(matrixStack, buffer, combinedLight, player);
            } else {
                renderer.renderLeftHand(matrixStack, buffer, combinedLight, player);
            }
        } finally {
            RenderSystem.setShaderTexture(0, oldId);
        }
    }
}
