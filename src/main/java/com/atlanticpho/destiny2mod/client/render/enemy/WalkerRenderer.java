package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerAction;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatAI;
import com.atlanticpho.destiny2mod.client.effects.WalkerEffects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class WalkerRenderer extends GeoEntityRenderer<FallenWalkerEntity> {
    public WalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new WalkerModel());
        shadowRadius = 3.5f;
        withScale(1);
        addRenderLayer(new WalkerEffectsLayer(this));
        addRenderLayer(new WalkerEmissionLayer(this));
        addRenderLayer(new WalkerLegLightLayer(this));
    }

    @Override public void preRender(PoseStack pose, FallenWalkerEntity entity, BakedGeoModel model,
                                    MultiBufferSource buffers, VertexConsumer buffer, boolean reRender,
                                    float partialTick, int light, int overlay, int colour) {
        WalkerModel.applyDamageMask(model, entity.getBrokenLegMask());
        super.preRender(pose, entity, model, buffers, buffer, reRender, partialTick, light, overlay, colour);
    }

    @Override public void render(FallenWalkerEntity entity, float yaw, float partialTick,
                                  PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(entity, yaw, partialTick, pose, buffers, light);
        if (entity.isInvisible()) return;
        warnings(entity,partialTick,pose,buffers);
    }
    static void warnings(FallenWalkerEntity entity,float partialTick,PoseStack pose,MultiBufferSource buffers){
        // Super restores the entity-origin stack. Ground effects use world blocks,
        // independent of animated bones, renderer scale and body orientation.
        double age = entity.getAnimationElapsedTicks() + partialTick;
        if (entity.getWalkerAction() == WalkerAction.EMP) {
            boolean warning = age < WalkerCombatAI.EMP_WARNING_TICKS;
            double progress = warning ? age / WalkerCombatAI.EMP_WARNING_TICKS
                    : (age - WalkerCombatAI.EMP_WARNING_TICKS) / 18.0;
            WalkerEffects.pulse(pose, buffers, progress, entity.effectiveEmpRadius(), warning);
        }
        if (entity.getWalkerAction() == WalkerAction.FIRE_ENTER) {
            entity.getCannonTarget().ifPresent(target -> {
                pose.pushPose();
                var origin = entity.getPosition(partialTick);
                pose.translate(target.x-origin.x, target.y-origin.y, target.z-origin.z);
                WalkerEffects.pulse(pose, buffers, Math.min(1, age/40.0), 3.5, true);
                pose.popPose();
            });
        }
    }

    @Override protected void applyRotations(FallenWalkerEntity entity, PoseStack pose, float age,
                                             float bodyYaw, float partialTick, float nativeScale) {
        pose.mulPose(Axis.YP.rotationDegrees(180 - bodyYaw));
        // GeoEntityRenderer adds +0.01 after this method. Cancel it to preserve the
        // measured source origin and the server's cargo mount contract exactly.
        pose.translate(0, -0.01f, 0);
        // DD already contains the hanging rotation. No getRoll(), carried flip,
        // vanilla death roll or automatic head tracking may be added here.
    }

    @Override public void renderRecursively(PoseStack pose, FallenWalkerEntity entity, GeoBone bone,
                                            RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                                            boolean reRender, float partialTick, int light, int overlay, int colour) {
        // Full-bright only the seven core subtrees while exposed, in the original
        // textured pass. This is state emission, not shader bloom or dynamic light.
        int coreLight = entity.isCoreExposed() && WalkerBones.CORE.contains(bone.getName())
                ? LightTexture.FULL_BRIGHT : light;
        super.renderRecursively(pose, entity, bone, type, buffers, buffer, reRender, partialTick, coreLight, overlay, colour);
    }

    @Override public boolean shouldRender(FallenWalkerEntity entity, Frustum frustum, double x, double y, double z) {
        if (!entity.shouldRender(x, y, z)) return false;
        return entity.noCulling || frustum.isVisible(entity.getBoundingBoxForCulling().inflate(10));
    }
}
