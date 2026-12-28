package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class SkiffRenderer extends GeoEntityRenderer<FallenSkiffEntity> {
    public SkiffRenderer(EntityRendererProvider.Context context) {
        super(context, new SkiffModel());
        shadowRadius = 0;
        withScale(1);
    }

    @Override protected void applyRotations(FallenSkiffEntity entity, PoseStack pose, float age,
                                             float ignoredBodyYaw, float partialTick, float nativeScale) {
        // Gecko 4 uses zero bodyYaw for non-LivingEntity; use this Entity's yaw.
        float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.translate(0, -0.01f, 0);
    }

    @Override public boolean shouldRender(FallenSkiffEntity entity, Frustum frustum, double x, double y, double z) {
        if (!entity.shouldRender(x, y, z)) return false;
        return entity.noCulling || frustum.isVisible(entity.getBoundingBoxForCulling().inflate(14));
    }
}
