package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Core-only emission atlas, drawn only during the damageable exposure interval. */
final class WalkerEmissionLayer extends GeoRenderLayer<FallenWalkerEntity> {
    private static final RenderType EMISSION = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(
            "destiny2mod", "textures/entity/fallen_walker_emissive.png"));
    WalkerEmissionLayer(WalkerRenderer renderer) { super(renderer); }

    @Override public void render(PoseStack pose, FallenWalkerEntity entity, BakedGeoModel model,
                                  RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                                  float partialTick, int light, int overlay) {
        if (!entity.isCoreExposed() || entity.isInvisible()) return;
        getRenderer().reRender(model, pose, buffers, entity, EMISSION, buffers.getBuffer(EMISSION),
                partialTick, LightTexture.FULL_BRIGHT, overlay, -1);
    }
}
