package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockAmmoModel;
import com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/**
 * 实体子弹渲染（TACZ EntityBulletRenderer 移植）。
 * - 弹头实体：优先 ammoEntity 模型（弹药 display 配置了 ammo_entity 时），回退普通弹药模型。
 * - 曳光：第三人称用默认子弹模型拉伸为细长曳光条（第一人称曳光由 FirstPersonRenderGunEvent 处理）。
 */
public class DestinyBulletRenderer extends EntityRenderer<DestinyBullet> {
    public DestinyBulletRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(DestinyBullet bullet, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if(bullet.isBowArrow()){
            var model=bullet.arrowView();
            var velocity=bullet.getDeltaMovement();
            model.setPos(bullet.position());
            model.yRotO=(float)Math.toDegrees(Math.atan2(velocity.x,velocity.z));
            model.xRotO=(float)Math.toDegrees(Math.atan2(velocity.y,velocity.horizontalDistance()));
            model.setYRot(model.yRotO);model.setXRot(model.xRotO);
            entityRenderDispatcher.getRenderer(model).render(model,model.getYRot(),partialTick,poseStack,buffer,packedLight);
            return;
        }
        // 第一人称自机子弹不渲染（子弹生成于眼睛位置，直接画会出现"从摄像机下方射出"的残影）；
        // 自机视觉由 ClientTracerStore 的本地曳光承担。
        if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson()
            && bullet.getOwner() instanceof net.minecraft.client.player.LocalPlayer) {
            return;
        }
        ResourceLocation ammoId = bullet.getAmmoId();
        if (ammoId == null) {
            return;
        }
        TimelessAPI.getClientAmmoIndex(ammoId).ifPresent(ammoIndex -> {
            // 弹头实体模型：只认弹药 display 里配置的 ammo_entity，不做任何回退。
            // 与 TACZ lambda$render$0 一致：getAmmoEntityModel() 为 null 时直接不渲染。
            //
            // 此前这里回退到 getAmmoModel()（普通弹药模型），导致「射击时有子弹模型飞出」：
            // 枪包的三个弹药 display（primary/special/heavy）都没有配置 ammo_entity，
            // ClientAmmoIndex.checkAmmoEntity 只在 display.getAmmoEntity() != null 时赋值，
            // 故 getAmmoEntityModel() 恒为 null；TACZ 会什么都不画，而回退分支把弹药模型画了出来。
            // 若将来真要显示飞行弹头，正确做法是在弹药 display 里补 ammo_entity 段并提供模型。
            BedrockAmmoModel ammoEntityModel = ammoIndex.getAmmoEntityModel();
            ResourceLocation textureLocation = ammoIndex.getAmmoEntityTextureLocation();
            if (ammoEntityModel != null && textureLocation != null) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, bullet.yRotO, bullet.getYRot()) - 180.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, bullet.xRotO, bullet.getXRot())));
                poseStack.translate(0, 1.5, 0);
                poseStack.scale(-1, -1, 1);
                ammoEntityModel.render(poseStack, ItemDisplayContext.GROUND,
                    RenderType.entityTranslucentCull(textureLocation), packedLight, OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            }
            // 曳光：第一人称由 FirstPersonRenderGunEvent 渲染，此处仅渲染非第一人称视角
            if (bullet.isTracerAmmo() && !this.entityRenderDispatcher.options.getCameraType().isFirstPerson()) {
                float[] color = bullet.getTracerColorOverride().orElse(ammoIndex.getTracerColor());
                renderTracerAmmo(bullet, color, partialTick, poseStack, packedLight);
            }
        });
    }

    /** 曳光（第三人称）：默认子弹模型沿弹道方向拉伸成细长曳光条。 */
    private void renderTracerAmmo(DestinyBullet bullet, float[] tracerColor, float partialTick,
                                  PoseStack poseStack, int packedLight) {
        InternalAssetLoader.getBedrockModel(InternalAssetLoader.DEFAULT_BULLET_MODEL).ifPresent(model -> {
            Entity shooter = bullet.getOwner();
            if (shooter == null) {
                return;
            }
            poseStack.pushPose();
            float width = 0.005f;
            Vec3 bulletPosition = bullet.getPosition(partialTick);
            double trailLength = 0.85 * bullet.getDeltaMovement().length();
            double disToEye = bulletPosition.distanceTo(shooter.getEyePosition(partialTick));
            trailLength = Math.min(trailLength, disToEye * 0.8);
            width *= bullet.getTracerSizeOverride();
            width *= (float) Math.max(1.0, disToEye / 3.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, bullet.yRotO, bullet.getYRot()) - 180.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, bullet.xRotO, bullet.getXRot())));
            poseStack.translate(0, -0.2, trailLength / 2.0);
            poseStack.scale(width, width, (float) trailLength);
            double bulletDistance = bulletPosition.distanceTo(shooter.getEyePosition());
            if (bullet.tickCount >= 5 || bulletDistance > 2) {
                RenderType renderType = RenderType.energySwirl(InternalAssetLoader.DEFAULT_BULLET_TEXTURE, 15, 15);
                model.render(poseStack, ItemDisplayContext.NONE, renderType, packedLight, OverlayTexture.NO_OVERLAY,
                    tracerColor[0], tracerColor[1], tracerColor[2], 1);
            }
            poseStack.popPose();
        });
    }

    @Override
    public ResourceLocation getTextureLocation(DestinyBullet entity) {
        return null;
    }
}
