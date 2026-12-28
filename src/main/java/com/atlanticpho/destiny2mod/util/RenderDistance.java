package com.atlanticpho.destiny2mod.util;

import com.atlanticpho.destiny2mod.config.client.RenderConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

/** 与 TACZ com.tacz.guns.util.RenderDistance 逐字一致（1.21.1 无 @OnlyIn）。 */
public final class RenderDistance {

    public static boolean inRenderHighPolyModelDistance(PoseStack poseStack) {
        int distance = RenderConfig.GUN_LOD_RENDER_DISTANCE.get();
        if (distance <= 0) {
            return false;
        }
        Matrix4f matrix4f = poseStack.last().pose();
        float viewDistance = matrix4f.m30() * matrix4f.m30() + matrix4f.m31() * matrix4f.m31() + matrix4f.m32() * matrix4f.m32();
        return viewDistance < (float) (distance * distance);
    }

}
