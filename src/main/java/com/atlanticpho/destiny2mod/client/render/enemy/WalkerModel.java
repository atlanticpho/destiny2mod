package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.animation.AnimationState;

/** v3 Walker: 3780 cubes, 16 model units per block, unshifted source origin. */
public final class WalkerModel extends GeoModel<FallenWalkerEntity> {
    public static final ResourceLocation GEO = ResourceLocation.fromNamespaceAndPath("destiny2mod", "geo/fallen_walker.geo.json");
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/entity/fallen_walker.png");
    public static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath("destiny2mod", "animations/fallen_walker.animation.json");
    public static final double HANGING_TOP_BLOCKS = 3.5364125314;

    @Override public ResourceLocation getModelResource(FallenWalkerEntity entity) { return GEO; }
    @Override public ResourceLocation getTextureResource(FallenWalkerEntity entity) { return TEXTURE; }
    @Override public ResourceLocation getAnimationResource(FallenWalkerEntity entity) { return ANIMATIONS; }
    @Override public void setCustomAnimations(FallenWalkerEntity entity, long instanceId,
                                               AnimationState<FallenWalkerEntity> state) {
        super.setCustomAnimations(entity, instanceId, state);
        // The server's hit geometry and barrel sockets use this same sampler and
        // synced clock. Overwrite all retained channels, including zero values,
        // because Gecko's baked bones are shared between entity instances.
        var sampled = entity.getCombatAI().localPose(state.getPartialTick());
        for (String name : sampled.boneNames()) {
            var bone = getBone(name).orElse(null);
            if (bone == null) continue;
            var local = sampled.localPose(name);
            bone.setPosX((float) (-local.translationBlocks().x * 16));
            bone.setPosY((float) (local.translationBlocks().y * 16));
            bone.setPosZ((float) (local.translationBlocks().z * 16));
            bone.setRotX((float) local.rotationRadians().x);
            bone.setRotY((float) local.rotationRadians().y);
            bone.setRotZ((float) local.rotationRadians().z);
            bone.setScaleX((float) local.scale().x);
            bone.setScaleY((float) local.scale().y);
            bone.setScaleZ((float) local.scale().z);
        }
    }
    @Override public RenderType getRenderType(FallenWalkerEntity entity, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    /** Run on every draw: baked bones are shared between different entity instances. */
    static void applyDamageMask(BakedGeoModel model, int mask) {
        for (int leg = 0; leg < WalkerBones.ARMOR.length; leg++) {
            boolean hidden = (mask & (1 << leg)) != 0;
            for (String name : WalkerBones.ARMOR[leg]) {
                var bone = model.getBone(name).orElse(null);
                if (bone == null) continue;
                bone.setHidden(hidden);
                bone.setChildrenHidden(hidden);
            }
        }
    }
}
