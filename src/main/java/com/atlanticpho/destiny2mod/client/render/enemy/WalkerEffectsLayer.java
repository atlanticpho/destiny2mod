package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.client.effects.EffectGeometry;
import com.atlanticpho.destiny2mod.client.effects.WalkerEffects;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerAction;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatAI;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Existing discharge geometry follows the two actual animated core drum bones. */
final class WalkerEffectsLayer extends GeoRenderLayer<FallenWalkerEntity> {
    WalkerEffectsLayer(WalkerRenderer renderer) { super(renderer); }

    @Override public void renderForBone(PoseStack pose, FallenWalkerEntity entity, GeoBone bone,
                                         RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                                         float partialTick, int light, int overlay) {
        if (!entity.isCoreExposed() || entity.isInvisible() || bone.isHidden()) return;
        double centerX;
        switch (bone.getName()) {
            case "core_drum__1" -> centerX = 4;
            case "core_drum_1" -> centerX = -4;
            default -> { return; }
        }
        // Gecko invokes this after the full animated bone transform and after
        // translating away from its pivot. Coordinates are therefore the drum's
        // absolute bind-pose coordinates /16, not pivot-relative coordinates.
        discharge(pose,buffers,entity,partialTick,bone.getName(),centerX);
    }
    static void discharge(PoseStack pose,MultiBufferSource buffers,FallenWalkerEntity entity,float partialTick,
                          String drum,double centerX){
        double distance = Math.sqrt(entity.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()));
        WalkerEffects.engine(pose, buffers, (entity.tickCount + partialTick) / 20.0, 1, distance,
                entity.getUUID().getLeastSignificantBits() ^ drum.hashCode(),
                new EffectGeometry.Point(centerX / 16, 33.76 / 16, -6.44 / 16),
                4.20 / 16, 6.50 / 16);
    }
}
