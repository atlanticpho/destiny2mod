package com.atlanticpho.destiny2mod.api.client.other;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** 与 TACZ com.tacz.guns.api.client.other.ThirdPersonManager 逐字一致。 */
public final class ThirdPersonManager {
    private static final Map<String, IThirdPersonAnimation> CACHE = Maps.newHashMap();
    private static final String RESERVED_DEFAULT_NAME = "default";
    private static final IThirdPersonAnimation DEFAULT = new IThirdPersonAnimation() {
        @Override
        public void animateGunHold(LivingEntity entity, ModelPart rightArm, ModelPart leftArm, ModelPart body, ModelPart head) {
            // 2026-08-26 修复：xRot/yRot 赋值原先对调，导致手臂抬举/左右摆动互换，枪管朝向错误。
            rightArm.yRot = -0.3f + head.yRot;
            leftArm.yRot = 0.8f + head.yRot;
            rightArm.xRot = -1.4f + head.xRot;
            leftArm.xRot = -1.4f + head.xRot;
        }

        @Override
        public void animateGunAim(LivingEntity entity, ModelPart rightArm, ModelPart leftArm, ModelPart body, ModelPart head, float aimProgress) {
            float lerp1 = Mth.lerp(aimProgress, 0.3f, 0.35f);
            float lerp2 = Mth.lerp(aimProgress, 1.4f, 1.6f);
            rightArm.yRot = -lerp1 + head.yRot;
            leftArm.yRot = 0.8f + head.yRot;
            rightArm.xRot = -lerp2 + head.xRot;
            leftArm.xRot = -lerp2 + head.xRot;
        }
    };

    private static final String MINI_GUN_NAME = "minigun";
    private static final IThirdPersonAnimation MINI_GUN = new IThirdPersonAnimation() {
        @Override
        public void animateGunHold(LivingEntity entity, ModelPart rightArm, ModelPart leftArm, ModelPart body, ModelPart head) {
            body.yRot = head.yRot + 0.8f;

            double cosTheta = Math.cos(-body.yRot);
            double sinTheta = Math.sin(-body.yRot);

            float x = rightArm.getInitialPose().x;
            rightArm.x = (float) (x * cosTheta);
            rightArm.z = (float) (x * sinTheta);

            rightArm.yRot = -1.0f + body.yRot;
            rightArm.xRot = -0.1f + body.xRot;

            float x2 = leftArm.getInitialPose().x;
            leftArm.x = (float) (x2 * cosTheta);
            leftArm.z = (float) (x2 * sinTheta);

            leftArm.yRot = -0.1f + body.yRot;
            leftArm.xRot = -1.0f + body.xRot;
        }

        @Override
        public void animateGunAim(LivingEntity entity, ModelPart rightArm, ModelPart leftArm, ModelPart body, ModelPart head, float aimProgress) {
            this.animateGunHold(entity, rightArm, leftArm, body, head);
        }
    };

    public static void registerDefault() {
        CACHE.put(RESERVED_DEFAULT_NAME, DEFAULT);
        CACHE.put(MINI_GUN_NAME, MINI_GUN);
    }

    public static void register(String name, IThirdPersonAnimation animation) {
        if (name.equals(RESERVED_DEFAULT_NAME)) {
            return;
        }
        CACHE.put(name, animation);
    }

    public static IThirdPersonAnimation getAnimation(String name) {
        return CACHE.getOrDefault(name, DEFAULT);
    }
}
