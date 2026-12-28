package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationState;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import java.util.List;

/**
 * Mindbender's Ambition（泵动霰弹枪 / manual_action）动画状态机。
 * 基于 TACZ default_state_machine（rifle）框架，替换换弹为 m870 式泵动装填：
 * - 空膛：reload_empty_all 整段全装填（5.29s），进度与服务端换弹时长对齐。
 * - 膛内有弹：reload_intro → reload_loop × N（N = 弹匣缺口）→ reload_end 逐发装填。
 * - 射击：shoot 播在独立 GUN_KICK 轨道行（不抢占主轨道）+ popShellFrom 抛壳。
 * - 射击后泵动：INPUT_BOLT 播 bolt 动画（0.5s，与 bolt_action_time=0.55 对应）。
 * - 空挂/移动混合与默认状态机一致（动画包缺 static_bolt_caught 时跳过该轨道）。
 */
public class MindbenderGunAnimationStateMachine extends AnimationStateMachine<GunAnimationStateContext> {
    // 轨道行（同 DefaultGunAnimationStateMachine）
    private static final int STATIC_TRACK_LINE = 0;
    private static final int GUN_KICK_TRACK_LINE = 1;
    private static final int BLENDING_TRACK_LINE = 2;
    // 静态轨道
    private static final int BASE_TRACK = 0;
    private static final int BOLT_CAUGHT_TRACK = 1;
    private static final int MAIN_TRACK = 4;
    // 混合轨道
    private static final int MOVEMENT_TRACK = 0;
    // 内部输入（空挂）
    private static final String INPUT_BOLT_CAUGHT = "bolt_caught";
    private static final String INPUT_BOLT_NORMAL = "bolt_normal";

    // mindbendersambition.animation.json 各段时长（秒 → ms）
    private static final long ANIM_RELOAD_EMPTY_MS = 5292L;  // reload_empty_all
    private static final long ANIM_RELOAD_INTRO_MS = 333L;   // reload_intro
    private static final long ANIM_RELOAD_LOOP_MS = 667L;    // reload_loop（每发）
    private static final long ANIM_RELOAD_END_MS = 652L;     // reload_end

    private final BaseTrackState baseTrackState = new BaseTrackState();
    private final BoltCaughtNormalState boltCaughtNormalState = new BoltCaughtNormalState();
    private final MainTrackStartState mainTrackStartState = new MainTrackStartState();
    private final MainTrackIdleState mainTrackIdleState = new MainTrackIdleState();
    private final MainTrackReloadState mainTrackReloadState = new MainTrackReloadState();
    private final MainTrackInspectState mainTrackInspectState = new MainTrackInspectState();
    private final MainTrackFinalState mainTrackFinalState = new MainTrackFinalState();
    private final GunKickState gunKickState = new GunKickState();
    private final MovementIdleState movementIdleState = new MovementIdleState();
    private final MovementRunState movementRunState = new MovementRunState();
    private final MovementWalkState movementWalkState = new MovementWalkState();

    private int runMode = -1;
    private int walkMode = -1;

    public MindbenderGunAnimationStateMachine(AnimationController controller) {
        super(controller);
        this.setStatesSupplier(() -> List.of(
            this.baseTrackState, this.boltCaughtNormalState,
            this.mainTrackStartState, this.gunKickState, this.movementIdleState));
    }

    @Override
    public void initialize() {
        if (this.context != null) {
            this.context.ensureTrackLineSize(3);
            this.context.ensureTracksAmount(STATIC_TRACK_LINE, 5);
            this.context.ensureTracksAmount(BLENDING_TRACK_LINE, 4);
            this.runMode = -1;
            this.walkMode = -1;
        }
        super.initialize();
    }

    /** 泵动枪弹药判定（膛内有弹即不算空膛）。 */
    private static boolean isNoAmmo(GunAnimationStateContext context) {
        return !context.hasBulletInBarrel() && context.getAmmoCount() <= 0;
    }

    /** 换弹总时长：泵动枪与服务端逐发公式一致（intro + loop×发数 + end，动画节奏即真实节奏）。 */
    private static long reloadTotalMs(GunAnimationStateContext context) {
        var stack = context.getCurrentGunItem();
        if (stack == null) {
            return ANIM_RELOAD_EMPTY_MS;
        }
        int authoritative = stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_RELOAD_DURATION.get(), 0);
        if (authoritative > 0) return authoritative * 50L;

        var boltOpt = com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).map(d -> d.getBolt());
        if (boltOpt.orElse(null) == com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.MANUAL_ACTION) {
            boolean empty = isNoAmmo(context);
            if (empty) {
                return ANIM_RELOAD_EMPTY_MS;
            }
            int mag = com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack);
            int need = Math.max(1, mag - context.getAmmoCount());
            return ANIM_RELOAD_INTRO_MS + ANIM_RELOAD_LOOP_MS * need + ANIM_RELOAD_END_MS;
        }
        int ticks = com.atlanticpho.destiny2mod.item.GunDataAccess.reloadTicks(stack);
        return ticks > 0 ? ticks * 50L : ANIM_RELOAD_EMPTY_MS;
    }


    // ==================== BaseTrack ====================
    private class BaseTrackState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("static_idle", context.getTrack(STATIC_TRACK_LINE, BASE_TRACK), false,
                ObjectAnimation.PlayType.LOOP.ordinal(), 0.0f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            return null;
        }
    }

    // ==================== BoltCaught（空挂） ====================
    private class BoltCaughtNormalState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (isNoAmmo(context)) {
                context.trigger(INPUT_BOLT_CAUGHT);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            this.update(context);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_BOLT_CAUGHT)) {
                return boltCaughtState;
            }
            return null;
        }
    }

    private final BoltCaughtState boltCaughtState = new BoltCaughtState();

    private class BoltCaughtState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (!isNoAmmo(context)) {
                context.trigger(INPUT_BOLT_NORMAL);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            // mindbender 动画包没有 static_bolt_caught：缺失时跳过（保持逻辑状态，不出位姿）
            if (MindbenderGunAnimationStateMachine.this.getAnimationController().containPrototype("static_bolt_caught")) {
                context.runAnimation("static_bolt_caught", context.getTrack(STATIC_TRACK_LINE, BOLT_CAUGHT_TRACK), false,
                    ObjectAnimation.PlayType.LOOP.ordinal(), 0.0f);
            }
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_BOLT_NORMAL)) {
                context.stopAnimation(context.getTrack(STATIC_TRACK_LINE, BOLT_CAUGHT_TRACK));
                return boltCaughtNormalState;
            }
            return null;
        }
    }

    // ==================== MainTrack ====================
    private class MainTrackStartState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_DRAW)) {
                context.runAnimation("draw", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.0f);
                return mainTrackIdleState;
            }
            return null;
        }
    }

    private class MainTrackIdleState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_PUT_AWAY)) {
                return mainTrackFinalState;
            }
            if (input.equals(GunAnimationConstant.INPUT_RELOAD)) {
                return mainTrackReloadState;
            }
            if (input.equals(GunAnimationConstant.INPUT_SHOOT)) {
                // 空膛触发 shoot 时服务端会自动换弹 → 同步进入换弹动画
                if (isNoAmmo(context)) {
                    return mainTrackReloadState;
                }
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_BOLT)) {
                context.runAnimation("bolt", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_INSPECT)) {
                return mainTrackInspectState;
            }
            if (input.equals(GunAnimationConstant.INPUT_BAYONET_STOCK)) {
                context.runAnimation("melee_stock", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            return null;
        }
    }

    /**
     * 泵动换弹（m870 式复合状态）：
     * 空膛 → reload_empty_all 整段；有膛弹 → intro → loop × N → end。
     * 动画时间轴按服务端换弹时长等比缩放（progress 全局映射，段切换时才 runAnimation）。
     */
    private class MainTrackReloadState implements AnimationState<GunAnimationStateContext> {
        private long entryTime = 0L;
        private long serverTotalMs = 0L;
        private long animTotalMs = 0L;
        private boolean emptyReload = false;
        private int loopCount = 0;
        private int playedLoopIndex = -1;
        private int phase = 0; // 0=intro 1=loop 2=end

        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK);
            long elapsed = System.currentTimeMillis() - entryTime;
            if (elapsed >= serverTotalMs) {
                context.trigger(GunAnimationConstant.INPUT_RELOAD_RETREAT);
                return;
            }
            // 全局进度 → 动画时间轴映射
            long animElapsed = elapsed * animTotalMs / serverTotalMs;
            if (emptyReload) {
                context.setAnimationProgress(track, Math.min(1.0f, animElapsed / (float) ANIM_RELOAD_EMPTY_MS), true);
                return;
            }
            long introEnd = ANIM_RELOAD_INTRO_MS;
            long loopsEnd = introEnd + ANIM_RELOAD_LOOP_MS * loopCount;
            if (animElapsed < introEnd) {
                // intro 段
                if (this.phase != 0) {
                    this.phase = 0;
                    context.runAnimation("reload_intro", track, false,
                        ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                }
                context.setAnimationProgress(track, animElapsed / (float) ANIM_RELOAD_INTRO_MS, true);
            } else if (animElapsed < loopsEnd) {
                // loop 段：每发循环一次
                int loopIndex = (int) ((animElapsed - introEnd) / ANIM_RELOAD_LOOP_MS);
                if (loopIndex != this.playedLoopIndex) {
                    this.playedLoopIndex = loopIndex;
                    context.runAnimation("reload_loop", track, false,
                        ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.0f);
                }
                long inLoop = (animElapsed - introEnd) % ANIM_RELOAD_LOOP_MS;
                context.setAnimationProgress(track, inLoop / (float) ANIM_RELOAD_LOOP_MS, true);
            } else {
                // end 段
                if (this.phase != 2) {
                    this.phase = 2;
                    context.runAnimation("reload_end", track, false,
                        ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.0f);
                }
                float endProgress = (animElapsed - loopsEnd) / (float) (animTotalMs - loopsEnd);
                context.setAnimationProgress(track, Math.min(1.0f, endProgress), true);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            this.entryTime = System.currentTimeMillis();
            this.serverTotalMs = Math.max(1L, reloadTotalMs(context));
            this.playedLoopIndex = -1;
            this.phase = 0;
            int track = context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK);
            this.emptyReload = isNoAmmo(context);
            if (this.emptyReload) {
                this.animTotalMs = ANIM_RELOAD_EMPTY_MS;
                context.runAnimation("reload_empty_all", track, false,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
            } else {
                int mag = com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(context.getCurrentGunItem());
                // 与服务端口径一致：泵动枪膛内弹独立于弹匣，换弹只补弹匣缺口
                int current = context.getAmmoCount();
                this.loopCount = Math.max(1, mag - current);
                this.animTotalMs = ANIM_RELOAD_INTRO_MS + ANIM_RELOAD_LOOP_MS * this.loopCount + ANIM_RELOAD_END_MS;
                context.runAnimation("reload_intro", track, false,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
            }
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.resetCameraRotation();
            this.entryTime = 0L;
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_RELOAD_RETREAT)) {
                clearClientReloading();
                // 换弹自然完成（未被中断）：弹药已就绪，清掉射击欠账——弹匣满时不再补播 bolt
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[ReloadAnim] retreat, clear pump debt");
                com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator
                    .fromLocalPlayer(net.minecraft.client.Minecraft.getInstance().player)
                    .getDataHolder().pumpNeedsBolt = false;
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_BOLT)) {
                // 换弹被拉栓打断：停掉换弹动画，就地续播 bolt（服务端换弹会话已被取消包清除）
                clearClientReloading();
                int track = context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK);
                context.stopAnimation(track);
                context.runAnimation("bolt", track, false,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_PUT_AWAY)) {
                clearClientReloading();
                return mainTrackFinalState;
            }
            return null;
        }
    }

    private class MainTrackInspectState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (context.isStopped(context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK))) {
                context.trigger(GunAnimationConstant.INPUT_INSPECT_RETREAT);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.setShouldHideCrossHair(true);
            context.runAnimation("inspect", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false,
                ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.setShouldHideCrossHair(false);
            context.resetCameraRotation();
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_INSPECT_RETREAT)) {
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_SHOOT)) {
                context.stopAnimation(context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK));
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_PUT_AWAY)) {
                return mainTrackFinalState;
            }
            if (input.equals(GunAnimationConstant.INPUT_RELOAD)) {
                return mainTrackReloadState;
            }
            return null;
        }
    }

    private class MainTrackFinalState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("put_away", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false,
                ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.resetCameraRotation();
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_DRAW)) {
                return mainTrackStartState.transition(context, input);
            }
            return null;
        }
    }

    // ==================== GunKick（独立射击轨道行） ====================
    private class GunKickState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_SHOOT)) {
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info(
                    "[ShootAnim] received: noAmmo={} inBarrel={} ammo={}",
                    isNoAmmo(context), context.hasBulletInBarrel(), context.getAmmoCount());
            }
            if (input.equals(GunAnimationConstant.INPUT_SHOOT) && !isNoAmmo(context)) {
                int track = context.findIdleTrack(GUN_KICK_TRACK_LINE, false);
                context.runAnimation("shoot", track, true,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.0f);
                context.popShellFrom(0);
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info(
                    "[ShootAnim] track={} protoExists={}", track,
                    MindbenderGunAnimationStateMachine.this.getAnimationController().containPrototype("shoot"));
            }
            return null;
        }
    }

    // ==================== Movement（移动混合） ====================
    /** 射击打断移动动画：跳过 run_end/walk 退场动画，直接回 static_idle 混合射击。 */
    private boolean suppressMovementExit = false;

    /** 清除客户端换弹意图（换弹状态退出时调用）。 */
    private static void clearClientReloading() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null) {
            com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator
                .fromLocalPlayer(mc.player).getDataHolder().clientReloading = false;
        }
    }

    private class MovementIdleState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK);
            // 射击冷却期间不重播 idle：移动轨道保持空 → 枪回 static_idle 基础位姿混合射击动画
            if ((context.isStopped(track) || context.isHolding(track)) && context.getShootCoolDown() <= 0) {
                context.runAnimation("idle", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.0f);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_SHOOT)) {
                context.stopAnimation(context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK));
                return movementIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_RUN)) {
                return movementRunState;
            }
            if (input.equals(GunAnimationConstant.INPUT_WALK)) {
                return movementWalkState;
            }
            return null;
        }
    }

    private class MovementRunState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK);
            if (context.isHolding(track)) {
                context.runAnimation("run", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.2f);
                runMode = 0;
                context.anchorWalkDist();
            }
            if (runMode != -1) {
                if (!context.isOnGround()) {
                    if (runMode != 1) {
                        runMode = 1;
                        context.runAnimation("run_hold", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.6f);
                    }
                } else {
                    if (runMode != 0) {
                        runMode = 0;
                        context.runAnimation("run", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.2f);
                    }
                    context.setAnimationProgress(track, (context.getWalkDist() % 2.0f) / 2.0f, true);
                }
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            runMode = -1;
            context.runAnimation("run_start", context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK), true,
                ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            // 射击打断：跳过 run_end，直接清轨道回 static_idle
            if (!suppressMovementExit) {
                context.runAnimation("run_end", context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK), true,
                    ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.3f);
            }
            suppressMovementExit = false;
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_SHOOT)) {
                suppressMovementExit = true;
                context.stopAnimation(context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK));
                return movementIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_IDLE)) {
                return movementIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_WALK)) {
                return movementWalkState;
            }
            return null;
        }
    }

    private class MovementWalkState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK);
            if (context.getShootCoolDown() > 0) {
                if (walkMode != 0) {
                    walkMode = 0;
                    context.runAnimation("idle", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.3f);
                }
            } else if (!context.isOnGround()) {
                if (walkMode != 0) {
                    walkMode = 0;
                    context.runAnimation("idle", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.6f);
                }
            } else if (context.getAimingProgress() > 0.5f) {
                if (walkMode != 1) {
                    walkMode = 1;
                    context.runAnimation("walk_aiming", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.3f);
                }
            } else if (context.isInputUp()) {
                if (walkMode != 2) {
                    walkMode = 2;
                    context.runAnimation("walk_forward", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.4f);
                    context.anchorWalkDist();
                }
            } else if (context.isInputDown()) {
                if (walkMode != 3) {
                    walkMode = 3;
                    context.runAnimation("walk_backward", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.4f);
                    context.anchorWalkDist();
                }
            } else if (context.isInputLeft() || context.isInputRight()) {
                if (walkMode != 4) {
                    walkMode = 4;
                    context.runAnimation("walk_sideway", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.4f);
                    context.anchorWalkDist();
                }
            }
            if (walkMode >= 1 && walkMode <= 4) {
                context.setAnimationProgress(track, (context.getWalkDist() % 2.0f) / 2.0f, true);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            walkMode = -1;
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            // 射击打断：跳过退场 idle，直接清轨道回 static_idle
            if (!suppressMovementExit) {
                context.runAnimation("idle", context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK), true,
                    ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.4f);
            }
            suppressMovementExit = false;
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_SHOOT)) {
                suppressMovementExit = true;
                context.stopAnimation(context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK));
                return movementIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_IDLE)) {
                return movementIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_RUN)) {
                return movementRunState;
            }
            return null;
        }
    }
}
