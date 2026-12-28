package com.atlanticpho.destiny2mod.client.bedrock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.item.ItemDisplayContext;

/** 与 TACZ com.tacz.guns.client.model.IFunctionalRenderer 逐字一致。 */
public interface IFunctionalRenderer {
    void render(PoseStack poseStack, VertexConsumer consumer, ItemDisplayContext transformType, int light, int overlay);
}
