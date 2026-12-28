package com.atlanticpho.destiny2mod.client.animation.screen;

import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import java.util.Objects;
import net.minecraft.client.Minecraft;

/**
 * 与 TACZ com.tacz.guns.client.animation.screen.RefitTransform 一致。
 * 1.21.1 适配：tickInterpolation 用 ClientTickEvent 驱动（TACZ 用 Forge RenderTickEvent）。
 * 裁剪说明：项目暂未实现 GunRefitScreen（改枪界面），opening 判断恒为 false，逻辑保留待 GUI 接入。
 */
public class RefitTransform {
    /** 改枪界面（GunRefitScreen）未实现前恒为 false：refit 视图过渡不参与第一人称定位插值。 */
    public static final boolean REFIT_SCREEN_ENABLED = false;

    private static final float REFIT_SCREEN_TRANSFORM_TIMES = 250.0f;
    private static float refitScreenTransformProgress = 1.0f;
    private static long refitScreenTransformTimestamp = -1L;
    private static AttachmentType oldTransformType = AttachmentType.NONE;
    private static AttachmentType currentTransformType = AttachmentType.NONE;
    private static float refitScreenOpeningProgress = 0.0f;
    private static long refitScreenOpeningTimestamp = -1L;

    public static void init() {
        refitScreenTransformProgress = 1.0f;
        refitScreenTransformTimestamp = System.currentTimeMillis();
        oldTransformType = AttachmentType.NONE;
        currentTransformType = AttachmentType.NONE;
    }

    public static float getOpeningProgress() {
        return refitScreenOpeningProgress;
    }

    public static AttachmentType getOldTransformType() {
        return Objects.requireNonNullElse(oldTransformType, AttachmentType.NONE);
    }

    public static AttachmentType getCurrentTransformType() {
        return Objects.requireNonNullElse(currentTransformType, AttachmentType.NONE);
    }

    public static float getTransformProgress() {
        // 项目未实现 GunRefitScreen（改枪界面）：refit 视图过渡不应参与开镜定位插值。
        // 若返回 refitScreenTransformProgress（恒 1.0），FirstPersonRenderGunEvent 会把
        // refit_view（NONE=identity）以 aimingProgress 权重混入，抹掉 idle/iron_view 定位——
        // 表现为开镜时视角不变化、模型飘动。
        return 0.0f;
    }

    public static boolean changeRefitScreenView(AttachmentType type) {
        if (refitScreenTransformProgress != 1.0f || refitScreenOpeningProgress == 1.0f) {
            return false;
        }
        oldTransformType = currentTransformType;
        currentTransformType = type;
        refitScreenTransformProgress = 0.0f;
        refitScreenTransformTimestamp = System.currentTimeMillis();
        return true;
    }

    public static void tickInterpolation() {
        if (refitScreenOpeningTimestamp == -1L) {
            refitScreenOpeningTimestamp = System.currentTimeMillis();
        }
        // 项目暂未实现 GunRefitScreen（改枪界面），opening 逻辑保留待 GUI 接入。
        if (false) {
            refitScreenOpeningProgress += (float) (System.currentTimeMillis() - refitScreenOpeningTimestamp) / REFIT_SCREEN_TRANSFORM_TIMES;
            if (refitScreenOpeningProgress > 1.0f) {
                refitScreenOpeningProgress = 1.0f;
            }
        } else {
            refitScreenOpeningProgress -= (float) (System.currentTimeMillis() - refitScreenOpeningTimestamp) / REFIT_SCREEN_TRANSFORM_TIMES;
            if (refitScreenOpeningProgress < 0.0f) {
                refitScreenOpeningProgress = 0.0f;
            }
        }
        refitScreenOpeningTimestamp = System.currentTimeMillis();
        if (refitScreenTransformTimestamp == -1L) {
            refitScreenTransformTimestamp = System.currentTimeMillis();
        }
        refitScreenTransformProgress += (float) (System.currentTimeMillis() - refitScreenTransformTimestamp) / REFIT_SCREEN_TRANSFORM_TIMES;
        if (refitScreenTransformProgress > 1.0f) {
            refitScreenTransformProgress = 1.0f;
        }
        refitScreenTransformTimestamp = System.currentTimeMillis();
    }
}
