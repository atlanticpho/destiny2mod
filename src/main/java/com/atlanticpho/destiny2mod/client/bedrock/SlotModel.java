package com.atlanticpho.destiny2mod.client.bedrock;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.FaceUVsItem;
import com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockCubePerFace;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;

/** 与 TACZ com.tacz.guns.client.model.SlotModel 逐字一致。 */
public class SlotModel extends EntityModel<Entity> {
    private final BedrockPart bone = new BedrockPart("slot");

    public SlotModel(boolean illuminated) {
        this.bone.setPos(8.0f, 24.0f, -10.0f);
        BedrockCubePerFace cube = new BedrockCubePerFace(-16.0f, -16.0f, 9.5f, 16.0f, 16.0f, 0.0f, 0.0f, 16.0f, 16.0f, FaceUVsItem.singleSouthFace());
        this.bone.cubes.add(cube);
        this.bone.illuminated = illuminated;
    }

    public SlotModel() {
        this(false);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int packedColor) {
        this.bone.render(poseStack, ItemDisplayContext.GUI, buffer, packedLight, packedOverlay,
                ((packedColor>>>16)&255)/255f,((packedColor>>>8)&255)/255f,(packedColor&255)/255f,(packedColor>>>24)/255f);
    }
}
