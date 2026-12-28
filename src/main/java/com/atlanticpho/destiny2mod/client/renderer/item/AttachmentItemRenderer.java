package com.atlanticpho.destiny2mod.client.renderer.item;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IAttachment;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockAttachmentModel;
import com.atlanticpho.destiny2mod.client.bedrock.SlotModel;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAttachmentIndex;
import com.atlanticpho.destiny2mod.util.RenderDistance;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import javax.annotation.Nonnull;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.Pair;

/** 与 TACZ com.tacz.guns.client.renderer.item.AttachmentItemRenderer 逐字一致（1.21.1 适配 renderByItem/5 参）。 */
public class AttachmentItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final SlotModel SLOT_ATTACHMENT_MODEL = new SlotModel();

    public AttachmentItemRenderer(BlockEntityRenderDispatcher pBlockEntityRenderDispatcher, EntityModelSet pEntityModelSet) {
        super(pBlockEntityRenderDispatcher, pEntityModelSet);
    }

    @Override
    public void renderByItem(@Nonnull ItemStack stack, @Nonnull ItemDisplayContext transformType, @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        Item item = stack.getItem();
        if (item instanceof IAttachment) {
            IAttachment iAttachment = (IAttachment) item;
            ResourceLocation attachmentId = iAttachment.getAttachmentId(stack);
            poseStack.pushPose();
            TimelessAPI.getClientAttachmentIndex(attachmentId).ifPresentOrElse(attachmentIndex -> {
                if (transformType == ItemDisplayContext.GUI) {
                    poseStack.translate(0.5, 1.5, 0.5);
                    poseStack.mulPose(Axis.YP.rotationDegrees(180.0f));
                    VertexConsumer buffer = pBuffer.getBuffer(RenderType.entityCutout(attachmentIndex.getSlotTexture()));
                    SLOT_ATTACHMENT_MODEL.renderToBuffer(poseStack, buffer, pPackedLight, pPackedOverlay, 0xFFFFFFFF);
                    return;
                }
                poseStack.translate(0.5, 2.0, 0.5);
                poseStack.scale(-1.0f, -1.0f, 1.0f);
                if (transformType == ItemDisplayContext.FIXED) {
                    poseStack.mulPose(Axis.YN.rotationDegrees(90.0f));
                }
                this.renderDefaultAttachment(transformType, poseStack, pBuffer, pPackedLight, pPackedOverlay, attachmentIndex);
            }, () -> {
                poseStack.translate(0.5, 1.5, 0.5);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0f));
                VertexConsumer buffer = pBuffer.getBuffer(RenderType.entityCutout(MissingTextureAtlasSprite.getLocation()));
                SLOT_ATTACHMENT_MODEL.renderToBuffer(poseStack, buffer, pPackedLight, pPackedOverlay, 0xFFFFFFFF);
            });
            poseStack.popPose();
        }
    }

    private void renderDefaultAttachment(@Nonnull ItemDisplayContext transformType, @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay, ClientAttachmentIndex attachmentIndex) {
        BedrockAttachmentModel model = attachmentIndex.getAttachmentModel();
        ResourceLocation texture = attachmentIndex.getModelTexture();
        if (model != null && texture != null) {
            Pair<BedrockAttachmentModel, ResourceLocation> lodModel = attachmentIndex.getLodModel();
            if (lodModel != null && !RenderDistance.inRenderHighPolyModelDistance(poseStack) && !transformType.firstPerson()) {
                model = lodModel.getLeft();
                texture = lodModel.getRight();
            }
            RenderType renderType = RenderType.entityCutout(texture);
            model.render(null, poseStack, transformType, renderType, pPackedLight, pPackedOverlay);
        } else {
            poseStack.translate(0.0, 0.5, 0.0);
            if (transformType == ItemDisplayContext.FIXED) {
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            }
            VertexConsumer buffer = pBuffer.getBuffer(RenderType.entityCutout(attachmentIndex.getSlotTexture()));
            SLOT_ATTACHMENT_MODEL.renderToBuffer(poseStack, buffer, pPackedLight, pPackedOverlay, 0xFFFFFFFF);
        }
    }
}
