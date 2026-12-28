package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** Static transport model authored by the Skiff resource owner. No client hover offset. */
public final class SkiffModel extends GeoModel<FallenSkiffEntity> {
    private static final ResourceLocation GEO = ResourceLocation.fromNamespaceAndPath("destiny2mod", "geo/fallen_skiff.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/entity/fallen_skiff.png");
    // Shared empty bank: Skiff currently registers no animation controllers.
    private static final ResourceLocation EMPTY_ANIMATIONS = ResourceLocation.fromNamespaceAndPath("destiny2mod", "animations/fallen_walker_static.animation.json");

    @Override public ResourceLocation getModelResource(FallenSkiffEntity entity) { return GEO; }
    @Override public ResourceLocation getTextureResource(FallenSkiffEntity entity) { return TEXTURE; }
    @Override public ResourceLocation getAnimationResource(FallenSkiffEntity entity) { return EMPTY_ANIMATIONS; }
    @Override public RenderType getRenderType(FallenSkiffEntity entity, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
