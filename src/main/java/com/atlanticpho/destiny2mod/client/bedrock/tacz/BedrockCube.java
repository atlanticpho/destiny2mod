package com.atlanticpho.destiny2mod.client.bedrock.tacz;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** 与 TACZ com.tacz.guns.client.model.bedrock.BedrockCube 逐字一致。 */
public interface BedrockCube {
    void compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha);
}
