package com.atlanticpho.destiny2mod.client.event;

import com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.client.other.KeepingItemRenderer;
import com.atlanticpho.destiny2mod.api.event.common.GunFireEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.nbt.AttachmentItemDataAccessor;
import com.atlanticpho.destiny2mod.client.animation.screen.RefitTransform;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockAttachmentModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockModel;
import com.atlanticpho.destiny2mod.client.bedrock.functional.MuzzleFlashRender;
import com.atlanticpho.destiny2mod.client.bedrock.functional.ShellRender;
import com.atlanticpho.destiny2mod.api.client.event.RenderItemInHandBobEvent.BobView;
import com.atlanticpho.destiny2mod.client.animation.listener.constraint.ConstraintObject;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAmmoIndex;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAttachmentIndex;
import com.atlanticpho.destiny2mod.config.client.RenderConfig;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.atlanticpho.destiny2mod.util.math.Easing;
import com.atlanticpho.destiny2mod.util.math.MathUtil;
import com.atlanticpho.destiny2mod.util.math.PerlinNoise;
import com.atlanticpho.destiny2mod.util.math.SecondOrderDynamics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 与 TACZ com.tacz.guns.client.event.FirstPersonRenderGunEvent 一致（1.21.1 适配）。
 * 适配说明：
 * - RenderHandEvent：Forge → NeoForge（接口一致）。
 * - EntityKineticBullet → 项目 DestinyBullet（渲染辅助字段已补，isTracerAmmo 恒真——项目弹种单一）。
 * - GunDisplayInstance.getAnimationStateMachine() 返回项目 AnimationStateMachine<GunAnimationStateContext>（processContextIfExist 一致）。
 */
public class FirstPersonRenderGunEvent {
    /** Optional acceptance probe: posed model, before per-frame cleanup. */
    private static final SecondOrderDynamics AIMING_DYNAMICS = new SecondOrderDynamics(1.2f, 1.2f, 0.5f, 0);
    private static SecondOrderDynamics SWITCH_VIEW_DYNAMICS;
    private static final SecondOrderDynamics REFIT_OPENING_DYNAMICS = new SecondOrderDynamics(1.0f, 1.2f, 0.5f, 0);
    private static final SecondOrderDynamics JUMPING_DYNAMICS = new SecondOrderDynamics(0.28f, 1.0f, 0.65f, 0);
    private static final float JUMPING_Y_SWAY = -2.0f;
    private static final float JUMPING_SWAY_TIME = 150.0f;
    private static final float LANDING_SWAY_TIME = 300.0f;
    private static final PerlinNoise SHOOT_X_SWAY_NOISE = new PerlinNoise(-0.2f, 0.2f, 400L);
    // 开火时绕 Y 轴的随机偏转，±0.0136 rad（≈±0.78°）—— 与 TACZ 1.20.1 原值一致，不要改动。
    private static final PerlinNoise SHOOT_Y_ROTATION_NOISE = new PerlinNoise(-0.0136f, 0.0136f, 100L);
    // 开火时沿 Y 方向的平移（TACZ 原值 0.00625）。视觉量级约为上面旋转的 1/4，暂未改动。
    private static final float SHOOT_Y_SWAY = 0.00625f;
    private static final float SHOOT_ANIMATION_TIME = 300.0f;

    private static float jumpingSwayProgress;
    private static boolean lastOnGround;
    private static long jumpingTimeStamp = -1L;
    private static long shootTimeStamp = -1L;
    private static Matrix4f oldAimingViewMatrix;
    private static float oldViewIndex;
    private static int currentViewIndex = -1;
    private static BedrockGunModel positioningModel;

    /** 开镜定位调试开关：置 false 后本文件内所有 [ADSDebug] 日志不再输出（下次排查时置 true 重新启用）。 */
    private static final boolean ADS_DEBUG = false;
    private static long adsDebugLastLog = 0L;
    private static long adsDebugAnchorLastLog = 0L;
    private static long adsDebugPreLastLog = 0L;
    private static long adsDebugPostLastLog = 0L;

    /**
     * applyAnimationConstraintTransform 开关（热切换，见 config/destiny2mod_ads_offset.txt 第 4 个数）。
     *
     * 必须与「iron_view 是否已按 static_idle 预留位移」二选一，不能同时用：
     * - static_idle 把 root 位移 [0, 4.75, 5.875]，而 views → iron_view 是另一条根骨链，不随之位移。
     * - 做法 A：iron_view 直接按位移后的位置标定，本变换关闭 → 锚点天然对齐。
     * - 做法 B：iron_view 按未位移位置标定，靠本变换把 root 的位移补到锚点上 → 需本变换开启。
     * 两者同时启用会补两次，开镜视角回到错误位置。
     *
     * 当前采用做法 A 的 geo（iron_view 已烘入位移），本变换必须保持关闭。
     *
     * 曾尝试「只保留动态部分」后重新启用（getStaticConstraintBaseline 扣除 static_idle 常量位移），
     * 实测仍会乱动，原因：applyGunMovements 里的程序化摆动（射击摆动 / 跳跃摆动 / 视角摆动）
     * 也是直接写进 root.offsetX/offsetY 的，且在约束变换之前执行，
     * 约束把它们一并当成动画位移去跟随 → 摄像机追着摆动跑。
     * static_idle 只是常量那一份，程序化摆动这份无法用同样方式扣除。
     *
     * 若要真正找回换弹跟随，需把约束变换挪到 applyGunMovements 之前计算
     * （或在施加程序化摆动前先快照 root.offset），改动较大，暂不启用。
     */
    private static boolean ENABLE_CONSTRAINT_TRANSFORM = false;

    // ADS 调试偏移在资源重载时读取；修改配置后用 F3+T 应用，无需重打包。
    // 三个数分别是 poseStack 空间的 x / y / z（单位：格）。注意此刻 poseStack 处于
    // 「世界朝向、摄像机为原点」的空间（见 debugLogAnchor 对 ironGl 的说明），
    // 所以三轴是世界轴：+X 东、+Y 上、+Z 南，不是屏幕的右/上/后。
    // 该偏移把「整把枪」整体平移，按 aimingProgress 渐入（腰射不生效）。
    private static final java.nio.file.Path ADS_OFFSET_FILE =
        java.nio.file.Path.of("config", "destiny2mod_ads_offset.txt");
    private static final Vector3f ADS_OFFSET = new Vector3f(0f, 0f, 0f);
    private record AdsOffset(float x,float y,float z,boolean constraint){}
    /** Debug input follows explicit resource reload, never filesystem polling in draw. */
    public static final net.minecraft.server.packs.resources.SimplePreparableReloadListener<AdsOffset> ADS_CONFIGURATION =
        new net.minecraft.server.packs.resources.SimplePreparableReloadListener<>(){
        @Override protected AdsOffset prepare(net.minecraft.server.packs.resources.ResourceManager manager,net.minecraft.util.profiling.ProfilerFiller profiler){return prepareAdsOffset();}
        @Override protected void apply(AdsOffset value,net.minecraft.server.packs.resources.ResourceManager manager,net.minecraft.util.profiling.ProfilerFiller profiler){
            ADS_OFFSET.set(value.x(),value.y(),value.z());ENABLE_CONSTRAINT_TRANSFORM=value.constraint();
        }
    };
    private static AdsOffset prepareAdsOffset() {
        try {
            java.io.File file = ADS_OFFSET_FILE.toFile();
            if (!file.isFile()) {
                return new AdsOffset(0,0,0,false);
            }
            String raw = java.nio.file.Files.readString(file.toPath());
            // 前三个数字 = 偏移；第四个数字（可选）= applyAnimationConstraintTransform 开关（1 开 / 0 关）
            // 先剔除注释：'#' 之后到行尾一律忽略，否则注释里的数字会被误当成参数。
            StringBuilder cleaned = new StringBuilder();
            for (String line : raw.split("\\R")) {
                int hash = line.indexOf('#');
                cleaned.append(hash >= 0 ? line.substring(0, hash) : line).append(' ');
            }
            float[] values = new float[]{0f, 0f, 0f, 0f};
            int index = 0;
            for (String token : cleaned.toString().replace('=', ' ').replace(',', ' ').split("\\s+")) {
                if (token.isEmpty()) {
                    continue;
                }
                try {
                    values[index] = Float.parseFloat(token);
                } catch (NumberFormatException ignored) {
                    continue;
                }
                if (++index >= 4) {
                    break;
                }
            }
            for(float value:values)if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite ADS debug input");
            return new AdsOffset(values[0],values[1],values[2],values[3]!=0f);
        } catch (java.io.IOException error) {
            throw new IllegalStateException("Cannot prepare ADS debug input "+ADS_OFFSET_FILE,error);
        }
    }

    public static void onRenderHand(RenderHandEvent event) {
        // 高优先级处理器已取消并自行绘制时不要重复出图（否则会出现第二把枪）
        if (event.isCanceled()) {
            return;
        }
        if(com.atlanticpho.destiny2mod.client.render.armor.ArcFirstPersonRenderer.renderHand(event))return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if(event.getItemStack().getItem() instanceof IGun
                &&com.atlanticpho.destiny2mod.client.render.NativeFistsEquipmentSuppression.actualEquippedItemsSuppressed(player)){
            event.setCanceled(true);return;
        }
        if (event.getHand() == InteractionHand.OFF_HAND) {
            ItemStack stack = KeepingItemRenderer.getRenderer().getCurrentItem();
            if (stack.getItem() instanceof IGun) {
                event.setCanceled(true);
                com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge.markOffhandSuppressed();
            }
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof IGun iGun) {
            // 与 TACZ 原版一致：IGun 主手必须取消原版物品渲染，否则 vanilla item 层
            // （自带 display 变换与摆动）与 bedrock 渲染层叠加——表现为枪乱晃/位置不对/不跟视角。
            event.setCanceled(true);
            // The opaque body belongs to solid hand. The late callback consumes
            // captured muzzle effects only, without another animation traversal.
            if (com.atlanticpho.destiny2mod.client.render.IrisGunHandCompat.skipCurrentPass(stack)) return;
            var draw=WeaponResourcePreparation.forHandDraw(stack);
            if(draw==null)return;
            ItemDisplayContext displayContext = event.getHand() == InteractionHand.MAIN_HAND ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
            renderFirstPersonGun(stack,event,player,displayContext,draw.display(),draw);
        }
    }



    public static void cancelItemInHandViewBobbing(BobView event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        ItemStack stack = KeepingItemRenderer.getRenderer().getCurrentItem();
        if (IGun.getIGunOrNull(stack) != null) {
            event.setCanceled(true);
        }
    }

    public static void onGunFire(GunFireEvent event) {
        if (event.getLogicalSide().isClient()) {
            LivingEntity shooter = event.getShooter();
            LocalPlayer player = Minecraft.getInstance().player;
            if (shooter.equals(player)) {
                ItemStack stack = player.getMainHandItem();
                IGun iGun = IGun.getIGunOrNull(stack);
                if (iGun == null) {
                    return;
                }
                TimelessAPI.getClientGunIndex(iGun.getGunId(stack)).ifPresent(index -> lambda$onGunFire$5());
            }
        }
    }

    private static void lambda$onGunFire$5() {
        shootTimeStamp = System.currentTimeMillis();
        MuzzleFlashRender.onShoot();
        var mc=Minecraft.getInstance();
        if(mc.player!=null)com.atlanticpho.destiny2mod.client.render.NativeObjectChannels.shot(mc.player.getMainHandItem(),mc.level);
    }



    private static void applyFirstPersonGunTransform(LocalPlayer player, ItemStack stack, PoseStack poseStack,
                                                     BedrockGunModel model, float partialTick, Object animationController) {
        float openingProgress = REFIT_OPENING_DYNAMICS.update(RefitTransform.getOpeningProgress());
        // 直接使用原始开镜进度：clientAimingProgress 本身已按 aim_time（0.55s）lerp 平滑，
        // 再经 SecondOrderDynamics 二次滤波会被拖慢约 10 倍（实测 raw=1.0 时 dyn≈0.06 → 5.5s 才到位）。
        float aimingProgress = IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(partialTick);
        boolean nativeCameraRelative = com.atlanticpho.destiny2mod.item.GunDataAccess.isMountaintop(stack) || com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).map(d->d.isNativeCameraRelative()).orElse(false);
        // Imported clips already contain source camera-relative jump and recoil.
        // Generic procedural offsets and constraint compensation would apply
        // those movements again in a different coordinate system.
        if (!nativeCameraRelative) applyGunMovements(model, aimingProgress, partialTick);
        applyFirstPersonPositioningTransform(poseStack, model, stack, aimingProgress, openingProgress);
        debugLogAnchorStep("preConstraint", model, poseStack, player, aimingProgress);
        if (ENABLE_CONSTRAINT_TRANSFORM && !nativeCameraRelative) {
            applyAnimationConstraintTransform(poseStack, model, aimingProgress * (1.0f - openingProgress), animationController);
        }
        debugLogAnchorStep("postConstraint", model, poseStack, player, aimingProgress);
    }

    private static void applyGunMovements(BedrockGunModel model, float aimingProgress, float partialTick) {
        applyShootSwayAndRotation(model, aimingProgress);
        applyJumpingSway(model, partialTick);
    }

    private static void applyFirstPersonPositioningTransform(PoseStack poseStack, BedrockGunModel model, ItemStack stack, float aimingProgress, float openingProgress) {
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) {
            return;
        }
        Matrix4f result = new Matrix4f().identity();
        List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> idleSightPath = model.getIdleSightPath();
        List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> scopePath = null;
        ResourceLocation scopeAttachmentId = iGun.getAttachmentId(stack, AttachmentType.SCOPE);
        if (scopeAttachmentId.equals(DefaultAssets.EMPTY_ATTACHMENT_ID)) {
            scopeAttachmentId = iGun.getBuiltInAttachmentId(stack, AttachmentType.SCOPE);
        }
        CompoundTag attachmentTag = iGun.getAttachmentTag(stack, AttachmentType.SCOPE);
        int zoomNumber = AttachmentItemDataAccessor.getZoomNumberFromTag(attachmentTag);
        int viewSwitchCount = 1;
        if (DefaultAssets.isEmptyAttachmentId(scopeAttachmentId)) {
            scopePath = model.getIronSightPath();
        } else {
            List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> scopePosPath = model.getScopePosPath();
            if (scopePosPath != null) {
                scopePath = new ArrayList<>(scopePosPath);
                var indexOptional = TimelessAPI.getClientAttachmentIndex(scopeAttachmentId);
                if (indexOptional.isPresent()) {
                    ClientAttachmentIndex index = indexOptional.get();
                    BedrockAttachmentModel attachmentModel = index.getAttachmentModel();
                    int[] views = index.getViews();
                    viewSwitchCount = views[zoomNumber % views.length] - 1;
                    if (attachmentModel != null) {
                        List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> viewPath = attachmentModel.getScopeViewPath(currentViewIndex == -1 ? viewSwitchCount : currentViewIndex);
                        if (viewPath != null) {
                            scopePath.addAll(viewPath);
                        }
                    }
                }
            }
        }
        Matrix4f positioningNodeInverse = getPositioningNodeInverse(scopePath);
        if(DefaultAssets.isEmptyAttachmentId(scopeAttachmentId)){
            var art=com.atlanticpho.destiny2mod.client.render.WeaponArt.select(iGun.getGunId(stack),stack);
            // The installed iron_view includes the ADS animation. Replace just
            // its sight marker before interpolation. Never mutate the shared rig.
            if(art!=null&&art.eyeDelta()!=null)positioningNodeInverse.mulLocal(art.eyeDelta());
        }
        if (currentViewIndex == -1 || positioningModel != model) {
            positioningModel = model;
            currentViewIndex = viewSwitchCount;
            oldViewIndex = (float) viewSwitchCount;
            oldAimingViewMatrix = new Matrix4f(positioningNodeInverse);
            SWITCH_VIEW_DYNAMICS = new SecondOrderDynamics(0.35f, 1.2f, 0.3f, (float) viewSwitchCount);
        }
        float dynamicsView = SWITCH_VIEW_DYNAMICS.update((float) viewSwitchCount);
        float viewIndexDelta = (float) currentViewIndex - oldViewIndex;
        float lerp = Math.abs(viewIndexDelta) > 0.05d ? (dynamicsView - oldViewIndex) / viewIndexDelta : 1.0f;
        interpolateView(positioningNodeInverse, oldAimingViewMatrix, positioningNodeInverse, 1.0f - lerp);
        if (currentViewIndex != viewSwitchCount) {
            oldAimingViewMatrix = new Matrix4f(positioningNodeInverse);
            oldViewIndex = dynamicsView;
            currentViewIndex = viewSwitchCount;
        }
        // 与 TACZ 原版一致：idle 定位恒定全量应用（腰射基准），
        // aiming 定位以 aimingProgress 渐入（开镜=iron_view 接管）。
        float idleAlpha = 1.0f - openingProgress;
        if (idleAlpha >= 0.99f) {
            result.set(getPositioningNodeInverse(idleSightPath));
        } else {
            interpolateView(result, getPositioningNodeInverse(idleSightPath), result, idleAlpha);
        }
        var sourceCamera=TimelessAPI.getGunDisplay(stack).map(GunDisplayInstance::getNativeHandFov).orElse(null);
        float aimAlpha = (1.0f - openingProgress) * (sourceCamera==null?aimingProgress:sourceCamera.poseProgress(aimingProgress));
        if (aimAlpha >= 1.0f) {
            // 开镜到位：精确取 iron/scope 定位矩阵，避免 applyMatrixLerp 的欧拉角中转
            // （getEulerAngles 对同一矩阵存在表示歧义，会引入本地固定偏移）污染终值。
            result.set(positioningNodeInverse);
        } else if(sourceCamera!=null&&sourceCamera.hasPoseCurve()) {
            com.atlanticpho.destiny2mod.client.render.NativeCameraPose.interpolate(result,positioningNodeInverse,result,aimAlpha);
        } else {
            interpolateView(result, positioningNodeInverse, result, aimAlpha);
        }
        // 改枪界面（GunRefitScreen）未实现：refit 视图过渡不参与定位。
        // TACZ 原版权重为 refitScreenOpeningProgress（改枪界面打开进度），与 aimingProgress 无关——
        // 若误用 aimingProgress，开镜时 NONE 映射的 refit_view 会接管定位（模型甩到改枪视角）。
        // 接入 GunRefitScreen 后恢复（REFIT_SCREEN_ENABLED 置 true）。
        if (com.atlanticpho.destiny2mod.client.animation.screen.RefitTransform.REFIT_SCREEN_ENABLED) {
            float transformProgress = (float) Easing.easeOutCubic((double) RefitTransform.getTransformProgress());
            AttachmentType oldTransformType = RefitTransform.getOldTransformType();
            AttachmentType currentTransformType = RefitTransform.getCurrentTransformType();
            MathUtil.applyMatrixLerp(result, getPositioningNodeInverse(model.getRefitAttachmentViewPath(oldTransformType)), result, openingProgress);
            MathUtil.applyMatrixLerp(result, getPositioningNodeInverse(model.getRefitAttachmentViewPath(currentTransformType)), result, openingProgress * transformProgress);
        }
        debugLogAds(aimingProgress, openingProgress, idleSightPath, scopePath, positioningNodeInverse, result);
        poseStack.translate(0.0f, 1.5f, 0.0f);
        poseStack.mulPose(result);
        poseStack.translate(0.0f, -1.5f, 0.0f);
    }

    /** Rigid camera interpolation; no Euler round-trip or endpoint snap. */
    private static void interpolateView(Matrix4f from, Matrix4f to, Matrix4f result, float alpha) {
        float t = Math.clamp(alpha, 0f, 1f);
        var position = from.getTranslation(new org.joml.Vector3f()).lerp(to.getTranslation(new org.joml.Vector3f()), t);
        var rotation = from.getUnnormalizedRotation(new org.joml.Quaternionf()).normalize()
            .slerp(to.getUnnormalizedRotation(new org.joml.Quaternionf()).normalize(), t);
        var scale = from.getScale(new org.joml.Vector3f()).lerp(to.getScale(new org.joml.Vector3f()), t);
        result.translationRotateScale(position, rotation, scale);
    }

    /**
     * 开镜定位调试：每 200ms 输出一次关键量，用于判定
     * 「isAim/aimingProgress 是否生效」「iron_view 路径是否解析成功」「定位矩阵是否为期望的逆矩阵」。
     */
    private static void debugLogAds(float aimingProgress, float openingProgress,
                                    List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> idleSightPath,
                                    List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> scopePath,
                                    Matrix4f positioningNodeInverse, Matrix4f result) {
        if (!ADS_DEBUG) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - adsDebugLastLog < 200L) {
            return;
        }
        adsDebugLastLog = now;
        LocalPlayer player = Minecraft.getInstance().player;
        boolean isAim = player != null && IClientPlayerGunOperator.fromLocalPlayer(player).isAim();
        Destiny2Mod.LOGGER.info("[ADSDebug] isAim={} aimingProgress={} openingProgress={}", isAim, aimingProgress, openingProgress);
        Destiny2Mod.LOGGER.info("[ADSDebug] idlePath={}", describePath(idleSightPath));
        Destiny2Mod.LOGGER.info("[ADSDebug] aimPath ={}", describePath(scopePath));
        Destiny2Mod.LOGGER.info("[ADSDebug] aimInverse=({},{},{})", positioningNodeInverse.m30(), positioningNodeInverse.m31(), positioningNodeInverse.m32());
        Destiny2Mod.LOGGER.info("[ADSDebug] result    =({},{},{})", result.m30(), result.m31(), result.m32());
    }

    /** Opt-in diagnostics; ordinary weapon rendering must not format/log every animation track. */

    /**
     * 判定开镜定位是否真的把 iron_view 摆到了摄像机原点：
     * 取 iron_view 骨骼在模型空间的原点，用当前 poseStack 变换到视空间后输出。
     * ADS 完全到位时该值应恒为 (0, 0, 0)，且与玩家 yaw/pitch 无关；
     * 若随 yaw/pitch 变化，说明定位之后还有随视角变化的分量叠加进来。
     */
    private static void debugLogAnchor(BedrockGunModel gunModel, PoseStack poseStack, LocalPlayer player,
                                       float aimingProgress, float lookDiffX, float lookDiffY, float swayFactor) {
        if (!ADS_DEBUG) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - adsDebugAnchorLastLog < 200L) {
            return;
        }
        adsDebugAnchorLastLog = now;
        Vector3f local = new Vector3f();
        List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> path = gunModel.getIronSightPath();
        if (path != null) {
            for (com.atlanticpho.destiny2mod.client.bedrock.BedrockPart part : path) {
                local.add(part.x / 16.0f, part.y / 16.0f, part.z / 16.0f);
            }
        }
        Vector3f view = poseStack.last().pose().transformPosition(local, new Vector3f());
        Destiny2Mod.LOGGER.info("[ADSDebug] yaw={} pitch={} aim={} lookDiff=({},{}) swayF={} ironLocal=({},{},{}) -> view=({},{},{})",
                player.getYRot(), player.getXRot(), aimingProgress, lookDiffX, lookDiffY, swayFactor,
                local.x, local.y, local.z, view.x, view.y, view.z);
    }

    /**
     * 分步打印 iron_view 锚点：约束变换前 / 后各一次，用于量化 applyAnimationConstraintTransform 的贡献。
     * 同时输出 root 骨骼的动画位移（offset），可比对是否等于约束引入的偏移量。
     */
    private static void debugLogAnchorStep(String step, BedrockGunModel gunModel, PoseStack poseStack,
                                           LocalPlayer player, float aimingProgress) {
        if (!ADS_DEBUG) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean isPre = "preConstraint".equals(step);
        long anchorLast = isPre ? adsDebugPreLastLog : adsDebugPostLastLog;
        if (now - anchorLast < 400L) {
            return;
        }
        if (isPre) {
            adsDebugPreLastLog = now;
        } else {
            adsDebugPostLastLog = now;
        }
        Vector3f local = new Vector3f();
        List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> path = gunModel.getIronSightPath();
        if (path != null) {
            for (com.atlanticpho.destiny2mod.client.bedrock.BedrockPart part : path) {
                local.add(part.x / 16.0f, part.y / 16.0f, part.z / 16.0f);
            }
        }
        Vector3f gl = poseStack.last().pose().transformPosition(local, new Vector3f());
        var rootNode = gunModel.getRootNode();
        String rootOffset = rootNode == null ? "null" : String.format("(%f,%f,%f)", rootNode.offsetX, rootNode.offsetY, rootNode.offsetZ);
        Destiny2Mod.LOGGER.info("[ADSDebug] {} yaw={} pitch={} aim={} rootOffset={} ironGl=({},{},{})",
                step, player.getYRot(), player.getXRot(), aimingProgress, rootOffset, gl.x, gl.y, gl.z);
    }

    private static String describePath(List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> path) {
        if (path == null) {
            return "null";
        }
        StringBuilder builder = new StringBuilder();
        for (com.atlanticpho.destiny2mod.client.bedrock.BedrockPart part : path) {
            builder.append(part.name)
                    .append("[pos=").append(part.x).append(',').append(part.y).append(',').append(part.z)
                    .append(" parent=").append(part.getParent() != null ? part.getParent().name : "null")
                    .append("] -> ");
        }
        return builder.toString();
    }

    private static Matrix4f getPositioningNodeInverse(List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> parts) {
        Matrix4f matrix = new Matrix4f().identity();
        if (parts != null) {
            for (int i = parts.size() - 1; i >= 0; i--) {
                var part = parts.get(i);
                matrix.rotate(Axis.XN.rotation(part.xRot)).rotate(Axis.YN.rotation(part.yRot)).rotate(Axis.ZN.rotation(part.zRot));
                if (part.getParent() != null) {
                    matrix.translate(-part.x / 16.0f, -part.y / 16.0f, -part.z / 16.0f);
                } else {
                    // 根组 y 逆平移 = 1.5 - y/16（TACZ 原版公式）。
                    // 完整推导（含外层 translate(0,1.5,0)·Rz180·translate(0,±1.5,0) 复合）：
                    // 最终视觉 P = (-q.x, -q.y, q.z)，其中 q = M·(anchor_local)，
                    // 目标 P=(0,0,0)（屏幕中心）要求 M·(0.002,-0.931,0.686)=(0,0,0)
                    // → M 平移 = (-0.002, +0.931, -0.686)，即 1.5 - y/16 恰好成立。
                    matrix.translate(-part.x / 16.0f, 1.5f - part.y / 16.0f, -part.z / 16.0f);
                }
            }
        }
        return matrix;
    }

    private static void applyShootSwayAndRotation(BedrockGunModel gunModel, float aimingProgress) {
        var rootNode = gunModel.getRootNode();
        if (rootNode == null) {
            return;
        }
        float animationProgress = 1.0f - (float) (System.currentTimeMillis() - shootTimeStamp) / SHOOT_ANIMATION_TIME;
        if (animationProgress < 0.0f) {
            animationProgress = 0.0f;
        }
        animationProgress = (float) Easing.easeOutCubic((double) animationProgress);
        rootNode.offsetX += SHOOT_X_SWAY_NOISE.getValue() / 16.0f * animationProgress * (1.0f - aimingProgress);
        rootNode.offsetY += SHOOT_Y_SWAY * animationProgress * (1.0f - aimingProgress);
        // 与前两行保持一致：开镜时抑制。原实现唯独这行漏了 (1 - aimingProgress)，
        // 导致开镜射击时枪身仍做随机 Y 轴偏转，破坏机瞄稳定性。
        // 注：TACZ 原版三行都不带该系数，前两行的抑制是本项目为开镜稳定化自行加的。
        rootNode.additionalQuaternion.mul(Axis.YP.rotation(SHOOT_Y_ROTATION_NOISE.getValue() * animationProgress * (1.0f - aimingProgress)));
    }

    private static void applyJumpingSway(BedrockGunModel gunModel, float partialTick) {
        if (jumpingTimeStamp == -1L) {
            jumpingTimeStamp = System.currentTimeMillis();
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            float verticalVelocity = (float) (player.getY() - player.yo);
            if (player.onGround()) {
                if (!lastOnGround) {
                    jumpingSwayProgress = verticalVelocity / -0.1f;
                    if (jumpingSwayProgress > 1.0f) {
                        jumpingSwayProgress = 1.0f;
                    }
                    lastOnGround = true;
                } else {
                    jumpingSwayProgress -= (float) (System.currentTimeMillis() - jumpingTimeStamp) / JUMPING_SWAY_TIME;
                    if (jumpingSwayProgress < 0.0f) {
                        jumpingSwayProgress = 0.0f;
                    }
                }
            } else {
                if (lastOnGround) {
                    jumpingSwayProgress = verticalVelocity / 0.42f;
                    if (jumpingSwayProgress > 1.0f) {
                        jumpingSwayProgress = 1.0f;
                    }
                    lastOnGround = false;
                } else {
                    jumpingSwayProgress -= (float) (System.currentTimeMillis() - jumpingTimeStamp) / LANDING_SWAY_TIME;
                    if (jumpingSwayProgress < 0.0f) {
                        jumpingSwayProgress = 0.0f;
                    }
                }
            }
        }
        jumpingTimeStamp = System.currentTimeMillis();
        float jumpSway = JUMPING_DYNAMICS.update(JUMPING_Y_SWAY * jumpingSwayProgress);
        var rootNode = gunModel.getRootNode();
        if (rootNode != null) {
            rootNode.offsetY += -jumpSway / 16.0f;
        }
    }

    private static void getAnimationConstraintTransform(List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> parts, Vector3f translationOut, Vector3f rotationOut, Vector3f scaleOut) {
        if (parts == null) {
            return;
        }
        Matrix4f totalMatrix = new Matrix4f().identity();
        Matrix4f baseMatrix = new Matrix4f().identity();
        var lastPart = parts.get(parts.size() - 1);
        for (var part : parts) {
            if (part != lastPart) {
                totalMatrix.translate(part.offsetX, part.offsetY, part.offsetZ);
            }
            if (part.getParent() != null) {
                totalMatrix.translate(part.x / 16.0f, part.y / 16.0f, part.z / 16.0f);
            } else {
                totalMatrix.translate(part.x / 16.0f, part.y / 16.0f - 1.5f, part.z / 16.0f);
            }
            if (part != lastPart) {
                totalMatrix.rotate(part.additionalQuaternion);
            }
            totalMatrix.rotate(Axis.ZP.rotation(part.zRot)).rotate(Axis.YP.rotation(part.yRot)).rotate(Axis.XP.rotation(part.xRot));
            if (part.getParent() != null) {
                baseMatrix.translate(part.x / 16.0f, part.y / 16.0f, part.z / 16.0f);
            } else {
                baseMatrix.translate(part.x / 16.0f, part.y / 16.0f - 1.5f, part.z / 16.0f);
            }
            baseMatrix.rotate(Axis.ZP.rotation(part.zRot)).rotate(Axis.YP.rotation(part.yRot)).rotate(Axis.XP.rotation(part.xRot));
        }
        baseMatrix.getTranslation(translationOut);
        totalMatrix.getTranslation(rotationOut);
        Vector3f totalAngles = MathUtil.getEulerAngles(totalMatrix);
        Vector3f baseAngles = MathUtil.getEulerAngles(baseMatrix);
        totalAngles.sub(baseAngles);
        scaleOut.set(totalAngles.x, totalAngles.y, totalAngles.z);
    }

    /**
     * 静态基准缓存：static_idle 对约束骨链的常量位移（格，模型空间）。
     * 以 AnimationController 为键，避免每帧重复解析动画通道。
     */
    private static final java.util.Map<Object, Vector3f> STATIC_BASELINE_CACHE =
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /**
     * 计算 static_idle 在约束骨链上产生的「静态位移」，用于把 applyAnimationConstraintTransform
     * 的补偿限制在动态动画（换弹 / 后坐 / 拔枪等）范围内。
     *
     * 背景：static_idle 把 root 恒定位移 [0, 4.75, 5.875]，而 views → iron_view 是另一条根骨链、
     * 不随之位移。本项目已把该位移直接烘进 geo 的 iron_view，若约束变换再补一次就会重复补偿。
     * 因此这里把静态部分作为基准扣除，只保留相对静止姿态的动态偏移。
     *
     * 动画 position 到骨骼 offset 的换算（与 BedrockAnimation 一致）：X/Z 除以 16，Y 取反后除以 16。
     */
    private static Vector3f getStaticConstraintBaseline(Object animationController,
                                                        List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> path) {
        if (animationController == null) {
            return new Vector3f();
        }
        Vector3f cached = STATIC_BASELINE_CACHE.get(animationController);
        if (cached != null) {
            return cached;
        }
        Vector3f baseline = new Vector3f();
        if (animationController instanceof com.atlanticpho.destiny2mod.client.animation.AnimationController controller) {
            var staticIdle = controller.getPrototype("static_idle");
            if (staticIdle != null) {
                var channels = staticIdle.getChannels();
                // 末位骨骼自身的 offset 在 getAnimationConstraintTransform 中被排除，这里保持一致
                for (int i = 0; i < path.size() - 1; ++i) {
                    var part = path.get(i);
                    if (part.name == null) {
                        continue;
                    }
                    var list = channels.get(part.name);
                    if (list == null) {
                        continue;
                    }
                    for (var channel : list) {
                        if (channel.type != com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel.ChannelType.TRANSLATION) {
                            continue;
                        }
                        float[] value = channel.getResult(0f);
                        if (value == null || value.length < 3) {
                            continue;
                        }
                        baseline.add(value[0] / 16.0f, -value[1] / 16.0f, value[2] / 16.0f);
                    }
                }
            }
        }
        STATIC_BASELINE_CACHE.put(animationController, baseline);
        return baseline;
    }

    public static void applyAnimationConstraintTransform(PoseStack poseStack, BedrockGunModel gunModel, float animationProgress) {
        applyAnimationConstraintTransform(poseStack, gunModel, animationProgress, null);
    }

    public static void applyAnimationConstraintTransform(PoseStack poseStack, BedrockGunModel gunModel,
                                                         float animationProgress, Object animationController) {
        List<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> constraintPath = gunModel.getConstraintPath();
        if (constraintPath == null) {
            return;
        }
        ConstraintObject constraintObject = gunModel.getConstraintObject();
        if (constraintObject == null) {
            return;
        }
        Vector3f translation = new Vector3f();
        Vector3f rotation = new Vector3f();
        Vector3f scale = new Vector3f();
        Vector3f translationConstraint = constraintObject.translationConstraint;
        Vector3f rotationConstraint = constraintObject.rotationConstraint;
        getAnimationConstraintTransform(constraintPath, translation, rotation, scale);
        Vector3f translationOffset = new Vector3f(translation);
        translationOffset.sub(rotation);
        // 只保留动态部分：加回 static_idle 的静态位移基准，使其不参与补偿
        translationOffset.add(getStaticConstraintBaseline(animationController, constraintPath));
        translationOffset.mulDirection(poseStack.last().pose());
        translationOffset.mul(1.0f - translationConstraint.x, 1.0f - translationConstraint.y, 1.0f - translationConstraint.z);
        Vector3f rotationOffset = new Vector3f(scale);
        rotationOffset.mul(1.0f - rotationConstraint.x, 1.0f - rotationConstraint.y, 1.0f - rotationConstraint.z);
        poseStack.translate(rotation.x, rotation.y + 1.5f, rotation.z);
        poseStack.mulPose(Axis.XP.rotation(rotationOffset.x * animationProgress));
        poseStack.mulPose(Axis.YP.rotation(rotationOffset.y * animationProgress));
        poseStack.mulPose(Axis.ZP.rotation(rotationOffset.z * animationProgress));
        poseStack.translate(-rotation.x, -rotation.y - 1.5f, -rotation.z);
        Matrix4f poseMatrix = poseStack.last().pose();
        poseMatrix.m30(poseMatrix.m30() - translationOffset.x * animationProgress);
        poseMatrix.m31(poseMatrix.m31() - translationOffset.y * animationProgress);
        poseMatrix.m32(poseMatrix.m32() + translationOffset.z * animationProgress);
    }

    private static void lambda$onRenderHand$2(LocalPlayer player, RenderHandEvent event) {
    }

    /**
     * 同一帧的第一人称枪械只提交一次。
     *
     * <p>第一人称枪械每帧只应绘制一次：重复的那一次会带着**另一个** poseStack/视图上下文
     * 再画一遍，表现为世界里凭空多出一把悬空的枪（幽灵枪）。帧号取自
     * {@code RenderFrameEvent.Pre}，比时间桶可靠——高帧率下若干相邻帧会落进同一个 2ms 桶，
     * 会被误判成「同帧重复渲染」。
     */
    private static long FP_DRAWN_FRAME = Long.MIN_VALUE;
    private static void renderFirstPersonGun(ItemStack stack, RenderHandEvent event, LocalPlayer player, ItemDisplayContext displayContext, GunDisplayInstance display, WeaponResourcePreparation.HandDraw handDraw) {
        long frame = ClientEvent.frameSeq();
        if (frame != 0L && frame == FP_DRAWN_FRAME) {
            // 本帧已经画过；仍要取消原版渲染，否则原版物品模型会补上一把（同样是一把多余的枪）。
            event.setCanceled(true);
            return;
        }
        FP_DRAWN_FRAME = frame;
        BedrockGunModel gunModel = display.getGunModel();
        AnimationStateMachine<GunAnimationStateContext> stateMachine = display.getAnimationStateMachine();
        if (gunModel == null) {
            return;
        }
        boolean nativePose = com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.nativePose(display);
        boolean previousMuzzleSelf=MuzzleFlashRender.isSelf, previousShellSelf=ShellRender.isSelf;
        try {
            if (nativePose) {
                com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.prepare(display, stack, event.getPartialTick());
            } else {
                stateMachine.processContextIfExist(context -> {
                    context.setCurrentGunItem(stack);
                    context.setPartialTicks(event.getPartialTick());
                });
                stateMachine.update();
            }
            PoseStack poseStack = event.getPoseStack();
            boolean renderHand = gunModel.getRenderHand();
            poseStack.pushPose();
            try {
                if(nativePose) com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.neutralizeVanillaLook(
                    poseStack,player,event.getPartialTick());
                // 修复 MC 1.21.1: xBob/yBob/xBobO/yBobO 字段在 1.21.1 中从 Entity 移到了 LocalPlayer（仍为 public，可直接访问），
                // 恢复与 TACZ 原版一致的写法（此前误用 yHeadRotO/yHeadRot + getViewXRot 导致 yaw/pitch 错位、走路时枪械不动）。
                float xBob = Mth.lerp(event.getPartialTick(), player.xBobO, player.xBob);
                float yBob = Mth.lerp(event.getPartialTick(), player.yBobO, player.yBob);
                float lookDiffX = player.getViewXRot(event.getPartialTick()) - xBob;
                float lookDiffY = player.getViewYRot(event.getPartialTick()) - yBob;
                // 开镜稳定化：视差补偿/枪身摆动随 aimingProgress 线性抑制。
                // 开镜贴脸后同样的角度摆动在近距下视觉放大（整把枪+手臂晃动），机瞄需要准星稳定。
                float aimingProgress = IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(event.getPartialTick());
                // xBob/yBob are MC's delayed look followers. Native camera-relative
                // animations already provide the weapon pose, so this extra TACZ sway
                // introduced input latency and duplicated the authored movement.
                float swayFactor = nativePose ? 0.0f : 1.0f - aimingProgress;
                if (nativePose) com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.bodyConsumed(swayFactor);
                float throwTime=com.atlanticpho.destiny2mod.client.GuardianActionClient.throwTime(player,event.getPartialTick());
                float arcWeight=com.atlanticpho.destiny2mod.client.render.armor.ArcFirstPersonRenderer.gunLower(throwTime);
                // 连锁闪电施法时同样让枪下压让位（第一人称手臂在 ArcFirstPersonRenderer 里画）。
                float castTime=com.atlanticpho.destiny2mod.client.GuardianActionClient.castTime(player,event.getPartialTick());
                arcWeight=Math.max(arcWeight,com.atlanticpho.destiny2mod.client.render.armor.ArcFirstPersonRenderer.castLower(castTime));
                arcWeight=Math.max(arcWeight,com.atlanticpho.destiny2mod.client.GuardianActionClient.thrustAmount(event.getPartialTick())*.35f);
                poseStack.translate(.35f*arcWeight,-1.1f*arcWeight,.1f*arcWeight);
                poseStack.mulPose(Axis.XP.rotationDegrees(-30*arcWeight));
                // 消费已准备的 ADS 调试偏移，按开镜进度渐入。
                if ((ADS_OFFSET.x != 0f || ADS_OFFSET.y != 0f || ADS_OFFSET.z != 0f) && aimingProgress > 0f) {
                    poseStack.translate(ADS_OFFSET.x * aimingProgress, ADS_OFFSET.y * aimingProgress, ADS_OFFSET.z * aimingProgress);
                }
                poseStack.mulPose(Axis.XP.rotationDegrees(lookDiffX * -0.1f * swayFactor));
                poseStack.mulPose(Axis.YP.rotationDegrees(lookDiffY * -0.1f * swayFactor));
                var rootNode = gunModel.getRootNode();
                if (rootNode != null) {
                    float swayX = (float) Math.tanh((double) (lookDiffX / 25.0f)) * 25.0f;
                    float swayY = (float) Math.tanh((double) (lookDiffY / 25.0f)) * 25.0f;
                    rootNode.offsetX += swayY * 0.1f / 16.0f / 3.0f * swayFactor;
                    rootNode.offsetY += -swayX * 0.1f / 16.0f / 3.0f * swayFactor;
                    rootNode.additionalQuaternion.mul(Axis.XP.rotationDegrees(swayX * 0.05f * swayFactor));
                    rootNode.additionalQuaternion.mul(Axis.YP.rotationDegrees(swayY * 0.05f * swayFactor));
                }
                {
                    var slide=player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SLIDE_STATE.get());
                    float target=slide.active?com.atlanticpho.destiny2mod.client.animation.GunSlidePose.weight(player.level().getGameTime()-slide.start+event.getPartialTick(),
                        com.atlanticpho.destiny2mod.armor.SlideRules.DURATION,aimingProgress):0;
                    float w=com.atlanticpho.destiny2mod.client.animation.GunSlidePose.smooth(player,player.level().getGameTime()+event.getPartialTick(),target);
                    poseStack.translate(.6f*w,-.75f*w,0);
                    poseStack.mulPose(Axis.YP.rotationDegrees(15*w));
                    poseStack.mulPose(Axis.XP.rotationDegrees(20*w));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-5*w));
                }
                poseStack.translate(0.0f, 1.5f, 0.0f);
                poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f));
                applyFirstPersonGunTransform(player, stack, poseStack, gunModel, event.getPartialTick(),
                    stateMachine == null ? null : stateMachine.getAnimationController());
                var equippedCamera=com.atlanticpho.destiny2mod.client.render.WeaponArt.camera(stack,display.getNativeHandFov());
                com.atlanticpho.destiny2mod.client.render.NativeFocusProjection.translateEye(
                    poseStack,equippedCamera,aimingProgress);
                debugLogAnchor(gunModel, poseStack, player, aimingProgress, lookDiffX, lookDiffY, swayFactor);
                var referenceAds=stateMachine instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine nativeState
                        ? nativeState.adsReferenceAnimation() : null;
                var referenceHip=stateMachine instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine nativeState
                        ? nativeState.hipReferenceAnimation() : null;
                try(var ownedWeaponLayer=com.atlanticpho.destiny2mod.client.render.NativeWeaponLayers.begin(gunModel,stack,player);
                    var focusProjection=com.atlanticpho.destiny2mod.client.render.NativeFocusProjection.begin(
                        poseStack,gunModel,equippedCamera,aimingProgress)) {
                float neutralAim = display.getNativeHandFov() == null ? aimingProgress
                        : display.getNativeHandFov().poseProgress(aimingProgress);
                com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.capture(poseStack,gunModel,stack,
                    referenceAds,referenceHip,neutralAim);
                if(com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.alignOptic(poseStack,stack,aimingProgress))
                    com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.capture(poseStack,gunModel,stack,referenceAds,referenceHip,neutralAim);
                com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge.capture(stack,poseStack,gunModel);
                com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture.capture(poseStack,gunModel,stack);
                com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.capture(poseStack,gunModel,stack,true);
                MuzzleFlashRender.isSelf = true;
                ShellRender.isSelf = true;
                // A source scope-only ADS view has no opaque weapon body. MC skin arms
                // follow that view switch so they cannot cover its authored optic mesh.
                if (RefitTransform.getOpeningProgress() != 0.0f || display.getNativeScopeHidesHands() && aimingProgress >= .5f) {
                    gunModel.setRenderHand(false);
                }
                renderGunSurface(stack,event,player,displayContext,handDraw,gunModel,poseStack,aimingProgress);
                }
                // 曳光统一由 ClientTracerStore（S2C 包驱动）渲染；实体扫描路径已移除：
                // 子弹实体客户端同步不可靠 + 枪口骨骼矩阵空间偏差（床岩补偿未抵消 → 曳光起点偏高）。
            } finally {
                gunModel.setRenderHand(renderHand);
                poseStack.popPose();
            }

        } finally {
            try {
                gunModel.cleanAnimationTransform();
                gunModel.cleanCameraAnimationTransform();
            } finally {
                if (nativePose) com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.finished(display);
                MuzzleFlashRender.isSelf=previousMuzzleSelf;
                ShellRender.isSelf=previousShellSelf;
                event.setCanceled(true);
            }
        }
    }

    /** Own the temporary surface bindings for this draw, including setup failures. */
    private static void renderGunSurface(ItemStack stack, RenderHandEvent event, LocalPlayer player,
            ItemDisplayContext displayContext, WeaponResourcePreparation.HandDraw handDraw, BedrockGunModel gunModel,
            PoseStack poseStack, float aimingProgress) {
        var previousSurface=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current;
        var previousMeshType=Destiny2Mod.MESH_RENDER_TYPE;
        var previousNormal=Destiny2Mod.MESH_NORMAL_TEXTURE;
        var previousRough=Destiny2Mod.MESH_ROUGH_TEXTURE;
        var previousMetal=Destiny2Mod.MESH_METAL_TEXTURE;
        boolean previousFirstPerson=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.firstPerson;
        float previousAim=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.aiming;
        try {
            ResourceLocation meshTex=handDraw.texture(stack);
            var surface=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.select(stack,meshTex);
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current=surface;
            if(surface!=null)meshTex=surface.color();
            RenderType renderType = surface!=null&&surface.translucent()?RenderType.entityTranslucent(meshTex):RenderType.entityCutout(meshTex);
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE = surface!=null&&surface.translucent()?com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityTranslucentTriangles(meshTex):com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityCutoutTriangles(meshTex);
            if(surface==null||!surface.translucent())com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE=
                com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.select(meshTex,com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE,stack,true,aimingProgress);
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_NORMAL_TEXTURE =
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.siblingTexture(meshTex, "_n");
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_ROUGH_TEXTURE =
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.siblingTexture(meshTex, "_r");
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_METAL_TEXTURE =
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.siblingTexture(meshTex, "_m");
            // Capture once with render partial tick, including guns without a surface profile.
            // The .5 transition is an MC view-selection adapter, not a recovered D2 transition time.
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.aiming =
                IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(event.getPartialTick());
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.firstPerson = true;
            try (var handContext = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.begin(handDraw.layersReady());
                 var rigidMesh = com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.beginFirstPersonGun(stack)) {
                gunModel.render(poseStack, stack, displayContext, renderType,
                    event.getPackedLight(), OverlayTexture.NO_OVERLAY);
            }
        } finally {
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.firstPerson=previousFirstPerson;
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.aiming=previousAim;
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current=previousSurface;
            Destiny2Mod.MESH_RENDER_TYPE=previousMeshType;
            Destiny2Mod.MESH_NORMAL_TEXTURE=previousNormal;
            Destiny2Mod.MESH_ROUGH_TEXTURE=previousRough;
            Destiny2Mod.MESH_METAL_TEXTURE=previousMetal;
        }
    }
}
