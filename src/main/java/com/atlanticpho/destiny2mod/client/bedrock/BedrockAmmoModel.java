package com.atlanticpho.destiny2mod.client.bedrock;

import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;

/** 与 TACZ com.tacz.guns.client.model.BedrockAmmoModel 逐字一致。 */
public class BedrockAmmoModel extends BedrockModel {
    private static final String FIXED_ORIGIN_NODE = "fixed";
    private static final String GROUND_ORIGIN_NODE = "ground";
    private static final String THIRD_PERSON_HAND_ORIGIN_NODE = "thirdperson_hand";
    @Nullable
    protected List<BedrockPart> fixedOriginPath;
    @Nullable
    protected List<BedrockPart> groundOriginPath;
    @Nullable
    protected List<BedrockPart> thirdPersonHandOriginPath;

    public BedrockAmmoModel(BedrockModelPOJO pojo, BedrockVersion version) {
        super(pojo, version);
        this.fixedOriginPath = this.getPath(this.modelMap.get(FIXED_ORIGIN_NODE));
        this.groundOriginPath = this.getPath(this.modelMap.get(GROUND_ORIGIN_NODE));
        this.thirdPersonHandOriginPath = this.getPath(this.modelMap.get(THIRD_PERSON_HAND_ORIGIN_NODE));
    }

    /** Authored ammo cubes belong to the submitting item/entity buffer. They
     * must not flush world batches or enter the deferred first-person gun path. */
    public void renderAmmo(PoseStack pose, ItemDisplayContext context, VertexConsumer consumer,
                           int light, int overlay) {
        pose.pushPose();
        try {
            for (BedrockPart part : shouldRender) {
                part.render(pose, context, consumer, light, overlay);
            }
        } finally {
            pose.popPose();
        }
    }

    @Nullable
    public List<BedrockPart> getFixedOriginPath() {
        return this.fixedOriginPath;
    }

    @Nullable
    public List<BedrockPart> getGroundOriginPath() {
        return this.groundOriginPath;
    }

    @Nullable
    public List<BedrockPart> getThirdPersonHandOriginPath() {
        return this.thirdPersonHandOriginPath;
    }
}
