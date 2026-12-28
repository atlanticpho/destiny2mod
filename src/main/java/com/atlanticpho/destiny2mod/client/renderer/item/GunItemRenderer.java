package com.atlanticpho.destiny2mod.client.renderer.item;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.bedrock.SlotModel;
import com.atlanticpho.destiny2mod.client.resource.pojo.TransformScale;
import com.atlanticpho.destiny2mod.util.RenderDistance;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.Pair;
import org.joml.Vector3f;


/** 与 TACZ com.tacz.guns.client.renderer.item.GunItemRenderer 逐字一致（1.21.1 适配 switch/5 参 renderToBuffer）。 */
public class GunItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final SlotModel SLOT_GUN_MODEL = new SlotModel();

    public GunItemRenderer(BlockEntityRenderDispatcher pBlockEntityRenderDispatcher, EntityModelSet pEntityModelSet) {
        super(pBlockEntityRenderDispatcher, pEntityModelSet);
    }

    private static void applyPositioningNodeTransform(List<BedrockPart> nodePath, PoseStack poseStack, Vector3f scale) {
        if (nodePath == null) {
            return;
        }
        if (scale == null) {
            scale = new Vector3f(1.0f, 1.0f, 1.0f);
        }
        poseStack.translate(0.0, 1.5, 0.0);
        for (int i = nodePath.size() - 1; i >= 0; --i) {
            BedrockPart t = nodePath.get(i);
            // 2026-08-26 修复：BedrockPart.xRot/yRot/zRot 存的是弧度（convertRotation 已转），
            // 必须用 Axis.rotation(弧度) 而非 rotationDegrees。
            // 2026-08-26 再修复：定位组逆变换必须用负轴 XN/YN/ZN（与 TACZ 原版一致）。
            // 之前的"负负得正"推理错误——scale(-1,-1,1) 是渲染层镜像，与定位组反向变换无关，不能抵消。
            poseStack.mulPose(Axis.XN.rotation(t.xRot));
            poseStack.mulPose(Axis.YN.rotation(t.yRot));
            poseStack.mulPose(Axis.ZN.rotation(t.zRot));
            if (t.getParent() != null) {
                poseStack.translate(-t.x * scale.x() / 16.0f, -t.y * scale.y() / 16.0f, -t.z * scale.z() / 16.0f);
                continue;
            }
            poseStack.translate(-t.x * scale.x() / 16.0f, (1.5f - t.y / 16.0f) * scale.y(), -t.z * scale.z() / 16.0f);
        }
        poseStack.translate(0.0, -1.5, 0.0);
    }

    @Override
    public void renderByItem(@Nonnull ItemStack stack, @Nonnull ItemDisplayContext transformType, @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        Item item = stack.getItem();
        if (!(item instanceof IGun)) {
            return;
        }
        if((transformType==ItemDisplayContext.THIRD_PERSON_RIGHT_HAND||transformType==ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
            &&com.atlanticpho.destiny2mod.combat.RenegadesExotics.is(stack,com.atlanticpho.destiny2mod.combat.RenegadesExotics.PRAXIC)
            &&com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(stack).getBoolean("renegades_praxic_out"))return;
        IGun iGun = (IGun) item;
        // renderByItem 只服务第三人称 / 物品实体 / GUI：准星卡等 aim_only_bones 仅第一人称有意义，
        // 否则它那块「见光不透明」的发光卡会在这些上下文里被画成一块黑板。
        boolean wasFirstPerson = com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.firstPerson;
        poseStack.pushPose();
        try {
        com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.firstPerson = false;
        TimelessAPI.getGunDisplay(stack).ifPresentOrElse(gunIndex -> {
            ResourceLocation gunTexture;
            com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback.Display display=null;
            BedrockGunModel gunModel;
            if (transformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || transformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
                return;
            }
            // 与 TACZ 一致：第三人称副手不再绘制，否则同一把枪会被第二个入口再画一遍
            var heldContext=com.atlanticpho.destiny2mod.client.render.HeldWeaponRenderContext.current();
            boolean thirdPerson=transformType==ItemDisplayContext.THIRD_PERSON_RIGHT_HAND||transformType==ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
            boolean nativeBow=thirdPerson&&heldContext!=null&&heldContext.owner() instanceof net.minecraft.world.entity.player.Player owner
                &&com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance.same(stack,owner.getMainHandItem())
                &&com.atlanticpho.destiny2mod.client.animation.NativeGuardianBowPose.nativeLeftPalm(owner,heldContext.partialTick());
            if (transformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND&&!nativeBow) {
                return;
            }
            if (transformType == ItemDisplayContext.GUI) {

                poseStack.translate(0.5, 1.5, 0.5);
                poseStack.mulPose(Axis.ZN.rotationDegrees(180));
                VertexConsumer buffer = pBuffer.getBuffer(RenderType.entityTranslucentEmissive(gunIndex.getSlotTexture(), true));
                SLOT_GUN_MODEL.renderToBuffer(poseStack, buffer, pPackedLight, pPackedOverlay, 0xFFFFFFFF);

                return;
            }
            Pair<BedrockGunModel, ResourceLocation> lodModel = gunIndex.getLodModel();
            if (nativeBow || lodModel == null || RenderDistance.inRenderHighPolyModelDistance(poseStack)) {
                gunModel = gunIndex.getGunModel();
                display = com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback.displayFor(stack,gunIndex,transformType,
                    com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.sourceOpaqueAvailable());
                gunTexture=display.texture();
            } else {
                gunModel = lodModel.getLeft();
                gunTexture = lodModel.getRight();
            }
            try(var worldPose=com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.worldScope(gunModel);
                var internalHold=com.atlanticpho.destiny2mod.client.render.NativeHeldRestPose.begin(gunModel,stack);
                var bowParts=nativeBow?com.atlanticpho.destiny2mod.client.render.NativeBowWorldPose.begin(gunModel,stack):null) {
            boolean sourceSword=transformType==ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                && com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.heldRoot(poseStack,stack);
            boolean sourceBody=!sourceSword&&thirdPerson
                &&com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.heldRoot(poseStack,stack,
                    gunIndex.getTransform().getScale()==null?null:gunIndex.getTransform().getScale().getThirdPerson(),
                    transformType==ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
            if(!sourceSword&&!sourceBody) {
                poseStack.translate(0.5, 2.0, 0.5);
                poseStack.scale(-1.0f, -1.0f, 1.0f);
                this.applyPositioningTransform(transformType, gunIndex.getTransform().getScale(), gunModel, poseStack);
                this.applyScaleTransform(transformType, gunIndex.getTransform().getScale(), poseStack);
            }
            var surface=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.select(stack,gunTexture);
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current=surface;
            if(surface!=null)gunTexture=surface.color();
            RenderType renderType = surface!=null&&surface.translucent()?RenderType.entityTranslucent(gunTexture):RenderType.entityCutout(gunTexture);
            // 网格用 TRIANGLES 模式的 RenderType：顶点按 3 个一组组装，
            // 与立方体的 QUADS 批次各自独立，避免三角面被错位组装成四边形。
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE =
                surface!=null&&surface.translucent()?com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityTranslucentTriangles(gunTexture):com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityCutoutTriangles(gunTexture);
            if(surface==null||!surface.translucent())com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE=
                com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.select(gunTexture,com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE,stack,false,0);
            // PBR 附加贴图按主贴图路径推导：<base>_n = 法线，<base>_r = 粗糙度，<base>_m = 金属度
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_NORMAL_TEXTURE =
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.siblingTexture(gunTexture, "_n");
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_ROUGH_TEXTURE =
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.siblingTexture(gunTexture, "_r");
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_METAL_TEXTURE =
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.siblingTexture(gunTexture, "_m");
            var heldOwner=com.atlanticpho.destiny2mod.client.render.HeldWeaponRenderContext.current();
            try (var ownedWeaponLayer=com.atlanticpho.destiny2mod.client.render.NativeWeaponLayers.begin(gunModel,stack,
                    thirdPerson&&heldOwner!=null?heldOwner.owner():null);
                 var nativeMaterials=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.beginItem(stack,display);
                 var rigidSword=stack.getItem() instanceof com.atlanticpho.destiny2mod.item.SourceSwordItem
                    ?com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.begin(stack)
                    :(transformType==ItemDisplayContext.THIRD_PERSON_RIGHT_HAND||transformType==ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                        ?com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.beginWorldGun(stack)
                        :com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.begin(stack)) {
                if(thirdPerson){
                    com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture.captureThirdPerson(poseStack,gunModel,stack);
                    com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.capture(poseStack,gunModel,stack,false);
                }
                gunModel.render(poseStack, stack, transformType, renderType, pPackedLight, pPackedOverlay);
                com.atlanticpho.destiny2mod.client.render.RenegadesEnergyRenderer.blade(stack,poseStack,pBuffer);
            } finally {
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current=null;
                com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE = null;
                com.atlanticpho.destiny2mod.Destiny2Mod.MESH_NORMAL_TEXTURE = null;
                com.atlanticpho.destiny2mod.Destiny2Mod.MESH_ROUGH_TEXTURE = null;
                com.atlanticpho.destiny2mod.Destiny2Mod.MESH_METAL_TEXTURE = null;
            }
            }
        }, () -> {
            poseStack.translate(0.5, 1.5, 0.5);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f));
            VertexConsumer buffer = pBuffer.getBuffer(RenderType.entityCutout(MissingTextureAtlasSprite.getLocation()));
            // slot 图标用全亮度渲染
            SLOT_GUN_MODEL.renderToBuffer(poseStack, buffer, LightTexture.pack(15, 15), pPackedOverlay, 0xFFFFFFFF);
        });
        } finally {
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.firstPerson = wasFirstPerson;
            poseStack.popPose();
        }
    }

    private void applyPositioningTransform(ItemDisplayContext transformType, TransformScale scale, BedrockGunModel model, PoseStack poseStack) {
        switch (transformType) {
            case FIXED -> GunItemRenderer.applyPositioningNodeTransform(model.getFixedOriginPath(), poseStack, scale.getFixed());
            case GROUND -> GunItemRenderer.applyPositioningNodeTransform(model.getGroundOriginPath(), poseStack, scale.getGround());
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> GunItemRenderer.applyPositioningNodeTransform(model.getThirdPersonHandOriginPath(), poseStack, scale.getThirdPerson());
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
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> vector3f = scale.getThirdPerson();
            default -> {
            }
        }
        if (vector3f != null) {
            poseStack.translate(0.0, 1.5, 0.0);
            poseStack.scale(vector3f.x(), vector3f.y(), vector3f.z());
            poseStack.translate(0.0, -1.5, 0.0);
        }
    }
}
