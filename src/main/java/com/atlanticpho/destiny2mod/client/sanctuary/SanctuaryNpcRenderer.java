package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcEntity;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.VertexConsumer;
import software.bernie.geckolib.cache.object.GeoCube;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@EventBusSubscriber(modid = Destiny2Mod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SanctuaryNpcRenderer extends GeoEntityRenderer<SanctuaryNpcEntity> {
    public SanctuaryNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        shadowRadius = 0.4F;
        addRenderLayer(new NpcEmissionLayer(this));
        addRenderLayer(new NpcPropLayer(this));
    }
    @Override protected void applyRotations(SanctuaryNpcEntity entity, PoseStack pose,
            float age, float yaw, float partialTick, float scale) {
        orient(entity,pose,partialTick);
    }
    static void orient(SanctuaryNpcEntity entity, PoseStack pose, float partialTick) {
        float yaw=net.minecraft.util.Mth.rotLerp(partialTick,entity.yRotO,entity.getYRot());
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        SanctuaryNpcRegistry.TYPES.values().forEach(type ->
                event.registerEntityRenderer(type.get(), SanctuaryNpcRenderer::new));
    }
    private static final class Model extends GeoModel<SanctuaryNpcEntity> {
        private static ResourceLocation asset(String path) {
            return ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, path);
        }
        @Override public ResourceLocation getModelResource(SanctuaryNpcEntity entity) {
            return asset("geo/npc/" + entity.characterId() + ".geo.json");
        }
        @Override public ResourceLocation getTextureResource(SanctuaryNpcEntity entity) {
            return NpcTextures.texture(entity.characterId());
        }
        @Override public ResourceLocation getAnimationResource(SanctuaryNpcEntity entity) {
            return asset("animations/npc_static.animation.json");
        }
        @Override public void setCustomAnimations(SanctuaryNpcEntity entity,long id,
                software.bernie.geckolib.animation.AnimationState<SanctuaryNpcEntity> state) {
            super.setCustomAnimations(entity,id,state);
            NpcPerformance.of(entity).pose(this,state.getPartialTick());
        }
        @Override public RenderType getRenderType(SanctuaryNpcEntity entity, ResourceLocation texture) {
            return RenderType.entityCutoutNoCull(texture);
        }
    }

    // Gecko owns animation, bone visibility, the layer order and the consumer.
    // Each imported polygon surface is one bone-local mesh, including flat faces.
    @Override public void renderCube(PoseStack stack,GeoCube cube,VertexConsumer out,int light,int overlay,int color){
        var faces=cube.quads();
        if(faces.length>0&&faces[0].vertices()[0].position() instanceof NpcMeshFactory.Surface s){
            s.mesh.draw(stack.last(),out,color,overlay,light);
        }else super.renderCube(stack,cube,out,light,overlay,color);
    }
}
