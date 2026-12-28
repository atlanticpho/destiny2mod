package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;

/** 按姿态和水平位移选择散布分支。 */
public enum InaccuracyType {
    STAND,
    MOVE,
    SNEAK,
    LIE,
    AIM;

    public static InaccuracyType getInaccuracyType(LivingEntity livingEntity) {
        float aimingProgress = IGunOperator.fromLivingEntity(livingEntity).getSynAimingProgress();
        if (aimingProgress == 1.0f) {
            return AIM;
        }
        if (!livingEntity.onGround() && livingEntity.getPose() == Pose.SWIMMING) {
            return LIE;
        }
        if (livingEntity.getPose() == Pose.CROUCHING) {
            return SNEAK;
        }
        if (InaccuracyType.isMove(livingEntity)) {
            return MOVE;
        }
        return STAND;
    }

    public static Map<InaccuracyType, Float> getDefaultInaccuracy() {
        HashMap<InaccuracyType, Float> inaccuracy = Maps.newHashMap();
        inaccuracy.put(STAND, 5.0f);
        inaccuracy.put(MOVE, 5.75f);
        inaccuracy.put(SNEAK, 3.5f);
        inaccuracy.put(LIE, 2.5f);
        inaccuracy.put(AIM, 0.15f);
        return inaccuracy;
    }

    private static boolean isMove(LivingEntity livingEntity) {
        double dx = livingEntity.getX() - livingEntity.xo;
        double dz = livingEntity.getZ() - livingEntity.zo;
        return dx * dx + dz * dz > 0.05 * 0.05;
    }

    public boolean isAim() {
        return this == AIM;
    }
}
