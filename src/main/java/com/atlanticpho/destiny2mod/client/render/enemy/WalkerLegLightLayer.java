package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Two masked source lamp surfaces per intact knee; never re-renders the model or its atlas. */
final class WalkerLegLightLayer extends GeoRenderLayer<FallenWalkerEntity> {
    private static final RenderType LAMP = RenderType.create("destiny2mod_walker_leg_light",
            DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(ResourceLocation.fromNamespaceAndPath(
                            "destiny2mod", "textures/entity/fallen_walker_leg_lights.png"), false, false))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(RenderStateShard.CULL)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .setOverlayState(RenderStateShard.OVERLAY)
                    .createCompositeState(false));

    WalkerLegLightLayer(WalkerRenderer renderer) { super(renderer); }

    @Override public void renderForBone(PoseStack pose, FallenWalkerEntity entity, GeoBone bone,
                                        RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                                        float partialTick, int light, int overlay) {
        var lamp = WalkerLegLightGeometry.forBone(bone.getName());
        if (!WalkerLegLightGeometry.enabled(lamp, entity.getBrokenLegMask(),
                entity.isInvisible(), bone.isHidden())) return;
        // A hidden ancestor may still be traversed when only its own cubes are hidden.
        for (GeoBone parent = bone.getParent(); parent != null; parent = parent.getParent()) {
            if (parent.isHidden() || parent.isHidingChildren()) return;
        }
        // Gecko has applied the animated bone and translated away from its pivot.
        // The generated points already use baked X: do NOT negate X or subtract pivot.
        VertexConsumer out = buffers.getBuffer(LAMP);
        for (var surface : lamp.surfaces()) {
            var normal = surface.normal();
            for (int i = 0; i < 4; i++) {
                var p = surface.corners().get(i);
                var uv = surface.uv().get(i);
                out.addVertex(pose.last(), p.x(), p.y(), p.z()).setColor(surface.argb())
                        .setUv(uv.u(), uv.v()).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), normal.x(), normal.y(), normal.z());
            }
        }
    }
}
