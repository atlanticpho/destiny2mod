package com.atlanticpho.destiny2mod.client.event;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.client.other.ThirdPersonManager;
import com.atlanticpho.destiny2mod.api.client.other.GunModelTypeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.atlanticpho.destiny2mod.client.resource.ClientIndexManager;
import com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.jetbrains.annotations.NotNull;

/** 与 TACZ com.tacz.guns.client.event.ClientEvent 一致（客户端资源加载注册与模型/动画初始化）。 */
public final class ClientEvent {
    public static void onResourceReload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.WeaponBodyMips.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.gui.GuiRenderResources.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.gui.SelectionPoseAssets.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.gui.NativeSubclassScene.INSTANCE);
        event.registerReloadListener(FirstPersonRenderGunEvent.ADS_CONFIGURATION);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundAssets.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.animation.NativeGuardianAirAssets.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.animation.NativeSuperMotionResources.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.NativeSourceAudioResources.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudioResources.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets.INSTANCE);
        event.registerReloadListener(new com.atlanticpho.destiny2mod.client.render.StasisBlockMesh());
        event.registerReloadListener(new com.atlanticpho.destiny2mod.client.render.NativeTraitActors());
        event.registerReloadListener(new com.atlanticpho.destiny2mod.client.render.StasisWorldActors());
        event.registerReloadListener(new com.atlanticpho.destiny2mod.client.render.StasisCrystalSurface());
        event.registerReloadListener(new com.atlanticpho.destiny2mod.client.render.StasisDebris());
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects.DEFINITIONS);
        com.atlanticpho.destiny2mod.client.render.enemy.CaptainShotEffects.register(event);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.NativeIridescenceTexture.INSTANCE);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.NativeWeaponLayers.DEFINITIONS);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.NativeSuperReticle.DEFINITIONS);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.render.RenegadesEnergyRenderer.DEFINITIONS);
        event.registerReloadListener(com.atlanticpho.destiny2mod.client.effects.SnowstormEffects.INSTANCE);
        com.atlanticpho.destiny2mod.client.skin.ShaderFavorites.load();
        // Client preview pools and metadata have their own catalog; resource reloads
        // must never replace the actual server catalog in an integrated game.
        event.registerReloadListener(new SimplePreparableReloadListener<Runnable>() {
            @Override
            protected Runnable prepare(@NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
                return WeaponPerkRegistry.prepareClientPools(manager);
            }

            @Override
            protected void apply(Runnable data, @NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
                data.run();
            }
        });
        // 客户端也需要服务端数据（GunData/CommonGunIndex 等），此处同样初始化 CommonAssetsManager
        CommonAssetsManager instance = CommonAssetsManager.localClient();
        CommonAssetsManager.setClientInstance(instance);
        ClientAssetsManager.INSTANCE.reloadAndRegister(event::registerReloadListener);
        // PlayerAnimator 动画资源监听（安装了 playeranimator mod 时注册，否则 no-op）
        PlayerAnimatorCompat.registerReloadListener(event::registerReloadListener);
        event.registerReloadListener(new ClientIndexReloadListener());
    }

    /** 客户端初始化：注册模型类型（modern_kinetic）、第三人称动画与状态机驱动。 */
    public static void init() {
        GunModelTypeManager.registerModelType("modern_kinetic", BedrockGunModel::new);
        ThirdPersonManager.registerDefault();
        NeoForge.EVENT_BUS.addListener(ClientEvent::onRenderTickFrame);
        NeoForge.EVENT_BUS.addListener(ClientEvent::onDisconnect);
        NeoForge.EVENT_BUS.addListener(ClientEvent::onLevelUnload);
        // 枪械 tooltip 整卡配色：替换 MC 默认背景/边框为稀有度样式（详情卡深底 + 稀有度边框）
        com.atlanticpho.destiny2mod.client.tooltip.GunTooltipColorHandler.register();
    }

    /** 渲染帧序号：每帧自增一次，供「同一帧只渲染一次」的判断使用。 */
    private static long FRAME_SEQ = 0L;

    /** 当前渲染帧序号（0 表示尚未收到 RenderFrameEvent，调用方应视为「无法判断」）。 */
    public static long frameSeq() {
        return FRAME_SEQ;
    }

    /** Render-frame identity only. ADS is advanced once by ShootInputHandler's
     * game tick and interpolated by LocalPlayerAim for rendering. */
    private static void onRenderTickFrame(RenderFrameEvent.Pre event) {
        FRAME_SEQ++;
    }

    private static void onLevelUnload(net.neoforged.neoforge.event.level.LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel)) return;
        com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.clear();
        com.atlanticpho.destiny2mod.client.animation.NativeGuardianAirPose.clear();
        com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.releaseWorld();
        com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge.releaseWorld();
    }

    private static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        CommonAssetsManager.clearClientNetworkCache();
        // Rebuild the local preview without sending a held-gun draw to a closing connection.
        ClientIndexManager.restorePreview();
    }

    // Displays and common indices are published by preceding listeners.
    public static class ClientIndexReloadListener implements net.minecraft.server.packs.resources.PreparableReloadListener {
        @Override public java.util.concurrent.CompletableFuture<Void> reload(PreparationBarrier barrier,
                ResourceManager manager, ProfilerFiller preparation, ProfilerFiller application,
                java.util.concurrent.Executor background,java.util.concurrent.Executor game) {
            return barrier.wait(null).thenComposeAsync(unused->ClientIndexManager.reload(background,game),game);
        }
    }

    private ClientEvent() {
    }
}
