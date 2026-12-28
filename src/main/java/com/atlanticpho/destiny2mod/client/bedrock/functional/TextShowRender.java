package com.atlanticpho.destiny2mod.client.bedrock.functional;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockModel;
import com.atlanticpho.destiny2mod.client.bedrock.IFunctionalRenderer;
import com.atlanticpho.destiny2mod.client.model.papi.PapiManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.Align;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.TextShow;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.StringUtils;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/** 与 TACZ com.tacz.guns.client.model.functional.TextShowRender 逐字一致（1.21.1 适配 Font 绘制）。 */
public class TextShowRender implements IFunctionalRenderer {
    private final BedrockModel bedrockModel;
    private final TextShow textShow;
    private final ItemStack gunStack;

    public TextShowRender(BedrockModel bedrockModel, TextShow textShow, ItemStack gunStack) {
        this.bedrockModel = bedrockModel;
        this.textShow = textShow;
        this.gunStack = gunStack;
    }

    @Override
    public void render(PoseStack poseStack, VertexConsumer vertexBuffer, ItemDisplayContext transformType, int light, int overlay) {
        if (!transformType.firstPerson()) {
            return;
        }
        String text = PapiManager.getTextShow(this.textShow.getTextKey(), this.gunStack);
        if (StringUtils.isBlank(text)) {
            return;
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f));

        Matrix4f pose = new Matrix4f(poseStack.last().pose());
        this.bedrockModel.delegateRender((transformType1, light1, overlay1) -> {
            Font font = Minecraft.getInstance().font;
            boolean shadow = this.textShow.isShadow();
            int color = this.textShow.getColorInt();
            float scale = this.textShow.getScale();
            int packLight = LightTexture.pack((int) this.textShow.getTextLight(), (int) this.textShow.getTextLight());

            int xOffset = switch (this.textShow.getAlign()) {
                case CENTER -> font.width(text) / 2;
                case RIGHT -> font.width(text);
                default -> 0;
            };
            pose.scale(0.006666667f * scale, -0.006666667f * scale, -0.006666667f);
            MultiBufferSource.BufferSource bufferSource = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers();
            float f = -xOffset;
            font.drawInBatch(text, f, -9.0f / 2.0f, color, shadow, pose, bufferSource, Font.DisplayMode.NORMAL, 0, packLight);

        });
    }
}
