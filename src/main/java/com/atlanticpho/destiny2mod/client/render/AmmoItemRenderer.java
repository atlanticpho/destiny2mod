package com.atlanticpho.destiny2mod.client.render;


import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockAmmoModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.bedrock.SlotModel;
import com.atlanticpho.destiny2mod.client.resource.pojo.TransformScale;
import com.atlanticpho.destiny2mod.item.AmmoItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/** 弹药物品渲染（TACZ AmmoItemRenderer 逐字移植）：geo 模型 + 原点节点对齐 + per-context 缩放；GUI 用 slot 2D。 */
public class AmmoItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final SlotModel SLOT_AMMO_MODEL = new SlotModel();

    public AmmoItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static void applyPositioningNodeTransform(List<BedrockPart> nodePath, PoseStack poseStack, Vector3f scale) {
        if (nodePath == null) {
            return;
        }
        if (scale == null) {
            scale = new Vector3f(1, 1, 1);
        }
        // 先移到物品中心高度，再把节点链的变换从根到叶逐层叠加（倒序逆变换）
        poseStack.translate(0, 1.5, 0);
        for (int i = nodePath.size() - 1; i >= 0; i--) {
            BedrockPart t = nodePath.get(i);
            poseStack.mulPose(Axis.XN.rotation(t.xRot));
            poseStack.mulPose(Axis.YN.rotation(t.yRot));
            poseStack.mulPose(Axis.ZN.rotation(t.zRot));
            if (t.getParent() != null) {
                poseStack.translate(-t.x * scale.x() / 16.0F, -t.y * scale.y() / 16.0F, -t.z * scale.z() / 16.0F);
            } else {
                poseStack.translate(-t.x * scale.x() / 16.0F, (1.5F - t.y / 16.0F) * scale.y(), -t.z * scale.z() / 16.0F);
            }
        }
        poseStack.translate(0, -1.5, 0);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack,
                             MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        if (!(stack.getItem() instanceof AmmoItem ammo)) {
            return;
        }
        ResourceLocation ammoId = ammo.getAmmoId();
        poseStack.pushPose();
        try {
        TimelessAPI.getClientAmmoIndex(ammoId).ifPresent(ammoIndex -> {
            BedrockAmmoModel ammoModel = transformType==ItemDisplayContext.GUI?null:ammoIndex.getAmmoModel();
            ResourceLocation modelTexture = ammoModel==null?null:ammoIndex.getModelTextureLocation();
            // GUI 或模型缺失：渲染 slot 2D 贴图
            if(modelTexture==null){
                poseStack.translate(0.5, 1.5, 0.5);
                poseStack.mulPose(Axis.ZN.rotationDegrees(180));
                VertexConsumer buffer = pBuffer.getBuffer(RenderType.entityTranslucent(ammoIndex.getSlotTextureLocation()));
                SLOT_AMMO_MODEL.renderToBuffer(poseStack, buffer, pPackedLight, pPackedOverlay, 0xFFFFFFFF);
                return;
            }
            // 通用 3D：移到方块中心 → Bedrock Y 翻转 → 原点节点对齐 → per-context 缩放
            poseStack.translate(0.5, 2, 0.5);
            poseStack.scale(-1, -1, 1);
                var scale=ammoIndex.getTransform().getScale();
                applyPositioningTransform(transformType,scale,ammoModel,poseStack);
                applyScaleTransform(transformType,scale,poseStack);
            RenderType renderType = RenderType.entityCutout(modelTexture);
            ammoModel.renderAmmo(poseStack, transformType, pBuffer.getBuffer(renderType), pPackedLight, pPackedOverlay);
            });
        } finally {
            poseStack.popPose();
        }
    }

    private void applyPositioningTransform(ItemDisplayContext transformType, TransformScale scale,
                                           BedrockAmmoModel model, PoseStack poseStack) {
        switch (transformType) {
            case FIXED -> applyPositioningNodeTransform(model.getFixedOriginPath(), poseStack, scale.getFixed());
            case GROUND -> applyPositioningNodeTransform(model.getGroundOriginPath(), poseStack, scale.getGround());
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND ->
                applyPositioningNodeTransform(model.getThirdPersonHandOriginPath(), poseStack, scale.getThirdPerson());
            default -> {
            }
        }
    }

    private void applyScaleTransform(ItemDisplayContext transformType, TransformScale scale, PoseStack poseStack) {
        if (scale == null) {
            return;
        }
        Vector3f vector3f = null;
        switch (transformType) {
            case FIXED -> vector3f = scale.getFixed();
            case GROUND -> vector3f = scale.getGround();
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> vector3f = scale.getThirdPerson();
            default -> {
            }
        }
        if (vector3f != null) {
            poseStack.translate(0, 1.5, 0);
            poseStack.scale(vector3f.x(), vector3f.y(), vector3f.z());
            poseStack.translate(0, -1.5, 0);
        }
    }
}
