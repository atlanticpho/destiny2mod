package com.atlanticpho.destiny2mod.client.event;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.CrosshairSet;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.atlanticpho.destiny2mod.client.render.NativeReticleRenderer;
import com.atlanticpho.destiny2mod.client.render.SourceHudReticleRenderer;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.InaccuracyType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 枪械准星（TACZ RenderCrosshairEvent 移植，1.21.1 用 RenderGuiLayerEvent）。
 * Display may select hip/sprint/ADS layers from shared texture atlases.
 * Weapons without state-specific resources retain their existing crosshair.
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class RenderCrosshairEvent {
    private RenderCrosshairEvent() {
    }

    @SubscribeEvent
    public static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            return;
        }
        if (com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.navigationActive()) {
            event.setCanceled(true); return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (com.atlanticpho.destiny2mod.client.render.NativeFistsHudOwnership.render(event.getGuiGraphics(), player)) {
            event.setCanceled(true);
            return;
        }
        if (com.atlanticpho.destiny2mod.client.render.NativeSuperReticle.render(event.getGuiGraphics(), player)) {
            event.setCanceled(true);
            return;
        }
        if (!IGun.mainHandHoldGun(player)) {
            com.atlanticpho.destiny2mod.client.render.ReticleBloomInput.clear();
            return;
        }
        // 接管准星：取消原版
        event.setCanceled(true);

        ItemStack stack = player.getMainHandItem();
        TimelessAPI.getGunDisplay(stack).ifPresent(display -> {
            if(display.getAnimationStateMachine() instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine nativeState
                && !nativeState.exposesFiringReticle())return;
            float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            float aimingProgress = IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(partialTick);
            // Hip/sprint CUI primitives are screen-centred. Only an ADS sight
            // consumes the weapon's optical motion; muzzle motion is not bloom.
            boolean firstPerson = Minecraft.getInstance().options.getCameraType().isFirstPerson();
            boolean followSight = firstPerson && aimingProgress > .9f;
            CrosshairSet set = display.getCrosshairs();
            CrosshairSet.Style style = set == null ? null : set.select(player.isSprinting(), firstPerson ? aimingProgress : 0);
            if (style != null) {
                if (style.hide) return;
                var program = style.sourceProgramRef == null ? style.sourceProgram
                        : ClientAssetsManager.INSTANCE.getReticleProgram(style.sourceProgramRef);
                float fovRadians = com.atlanticpho.destiny2mod.client.render.NativeHudCameraInputs.worldFovRadians();
                if (program != null && Float.isFinite(fovRadians)) {
                    float spread = TimelessAPI.getCommonGunIndex(IGun.getIGunOrNull(stack).getGunId(stack))
                            .map(index -> GunDataAccess.inaccuracy(stack,
                                    index.getGunData().getInaccuracy().getOrDefault(InaccuracyType.getInaccuracyType(player), 0f)))
                            .orElse(0f);
                    // Shot/spread input changes geometry around the fixed hip
                    // anchor. Only ADS below consumes optical pose displacement.
                    float errorAngle=com.atlanticpho.destiny2mod.client.render.ReticleBloomInput.errorAngleRadians(
                            stack,partialTick,(float)Math.toRadians(spread),aimingProgress<.9f);
                    float bloom = com.atlanticpho.destiny2mod.client.render.NativeHudCameraInputs.projectErrorAngle(
                            errorAngle, fovRadians);
                    if (aimingProgress < .9f && !player.isSprinting())
                        bloom += com.atlanticpho.destiny2mod.client.render.ReticleBloomInput.sample(stack,partialTick);
                    var graphics=event.getGuiGraphics();graphics.pose().pushPose();
                    try {
                        if(!followSight || com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.translateHud(graphics))
                            SourceHudReticleRenderer.draw(graphics, program,
                                Float.isFinite(bloom) ? bloom : 0, fovRadians,
                                program.usesAutoAim() ? com.atlanticpho.destiny2mod.client.render.NativeHudCameraInputs.projectAutoAim(stack,fovRadians) : 0);
                    } finally { graphics.pose().popPose(); }
                    if (style.layers.isEmpty()) return;
                }
            }
            boolean layers=style!=null&&(style.sourceProgramRef==null||!style.layers.isEmpty());
            if(!layers&&followSight&&!display.isShowCrosshair())return;
            boolean blend=GL11.glIsEnabled(GL11.GL_BLEND),depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
            int src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
            int srcA=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstA=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
            float[] color=RenderSystem.getShaderColor();
            float r=color[0],g=color[1],b=color[2],a=color[3];
            try{
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.disableDepthTest();
                if(layers&&renderLayers(event.getGuiGraphics(),style,firstPerson?aimingProgress:0))return;
                if(!followSight||display.isShowCrosshair())
                    renderCrosshair(event.getGuiGraphics(),display.getCrosshairTexture(),followSight);
            }finally{
                event.getGuiGraphics().setColor(r,g,b,a);
                RenderSystem.blendFuncSeparate(src,dst,srcA,dstA);
                if(!blend)RenderSystem.disableBlend();
                if(depth)RenderSystem.enableDepthTest();
            }
        });
    }

    private static boolean renderLayers(GuiGraphics graphics, CrosshairSet.Style style, float aimingProgress) {
        boolean rendered = style.layers.isEmpty();
        float arrowLoad=-1;

            for (CrosshairSet.Layer layer : style.layers) {
                if (layer.nativeMaterial != null) {
                    if(arrowLoad<0)arrowLoad=NativeReticleRenderer.arrowLoad();
                rendered |= NativeReticleRenderer.draw(graphics,layer,aimingProgress,arrowLoad);
                    continue;
                }
                graphics.pose().pushPose();
                try {
                if(aimingProgress > .9f && !com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.translateHud(graphics))continue;
                graphics.setColor(layer.color[0], layer.color[1], layer.color[2], layer.color[3]);
                int x = (graphics.guiWidth() - layer.size[0]) / 2 + layer.offset[0];
                int y = (graphics.guiHeight() - layer.size[1]) / 2 + layer.offset[1];
                graphics.blit(layer.texture, x, y, layer.size[0], layer.size[1], layer.uv[0], layer.uv[1],
                        layer.uv[2], layer.uv[3], layer.textureSize[0], layer.textureSize[1]);
                rendered = true;
                } finally { graphics.pose().popPose(); }
            }

        return rendered;
    }

    /** 默认准星样式（gunData 未指定 crosshair 时使用）。 */
    private static final ResourceLocation DEFAULT_CROSSHAIR_TEXTURE =
        ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/gui/dot_1.png");

    /** 准星图片（128x128），缩放渲染于屏幕中心。display 未指定 crosshair 时用默认 dot_1。 */
    private static void renderCrosshair(GuiGraphics graphics, @org.jetbrains.annotations.Nullable ResourceLocation crosshairTexture,
                                        boolean followSight) {
        ResourceLocation texture = crosshairTexture != null ? crosshairTexture : DEFAULT_CROSSHAIR_TEXTURE;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int size = 16;
        int x = (width - size) / 2;
        int y = (height - size) / 2;
        graphics.pose().pushPose();
        try {
            if(!followSight || com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.translateHud(graphics))
                graphics.blit(texture, x, y, size, size, 0.0F, 0.0F, 128, 128, 128, 128);
        } finally { graphics.pose().popPose(); }
    }
}
