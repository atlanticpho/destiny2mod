package com.atlanticpho.destiny2mod.client.bedrock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Function;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** 与 TACZ com.tacz.guns.client.model.FunctionalBedrockPart 逐字一致（1.21.1 适配）。
 * 2026-08-26 修复：严格复刻 TACZ 字节码逻辑——
 * 功能渲染器返回非 null 时只渲染功能渲染器（如玩家手臂），跳过本骨自带立方体渲染，
 * 修复第一人称下「玩家手臂 + 模型立方体手臂」双显示。 */
public class FunctionalBedrockPart extends BedrockPart {
    public Function<BedrockPart, IFunctionalRenderer> functionalRenderer;

    public FunctionalBedrockPart(Function<BedrockPart, IFunctionalRenderer> function, String name) {
        super(name);
        this.functionalRenderer = function;
    }

    @Override
    public void render(PoseStack poseStack, ItemDisplayContext transformType, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
        int cubePackedLight = light;
        if (this.illuminated) {
            cubePackedLight = LightTexture.pack(15, 15);
        }
        if(functionalRenderer==null&&(!visible||cubes.isEmpty()&&children.isEmpty()))return;
        poseStack.pushPose();
        try {
        this.translateAndRotateAndScale(poseStack);
        if (this.functionalRenderer != null) {
            IFunctionalRenderer renderer = this.functionalRenderer.apply(this);
            if (renderer != null) {
                // TACZ 字节码：功能渲染器非 null 时仅渲染功能渲染器，不渲染本骨立方体
                renderer.render(poseStack, consumer, transformType, cubePackedLight, overlay);
            } else if (this.visible) {
                this.compile(poseStack.last(), consumer, cubePackedLight, overlay, red, green, blue, alpha);
                for (BedrockPart child : this.children) {
                    child.render(poseStack, transformType, consumer, cubePackedLight, overlay, red, green, blue, alpha);
                }
            }
        } else if (this.visible) {
            this.compile(poseStack.last(), consumer, cubePackedLight, overlay, red, green, blue, alpha);
            for (BedrockPart child : this.children) {
                child.render(poseStack, transformType, consumer, cubePackedLight, overlay, red, green, blue, alpha);
            }
        }
        }finally{poseStack.popPose();}
    }
}
