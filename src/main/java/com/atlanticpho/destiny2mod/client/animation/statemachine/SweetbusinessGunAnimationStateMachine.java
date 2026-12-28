package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationState;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext;

import java.util.List;

import static com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationConstant.*;

/**
 * sweetbusiness（甜茶 / 转管机枪）动画状态机。
 * 由 destiny2_gunpack 的 sweetbusiness_state_machine.lua 1:1 转译（区别于标准 rifle 的 DefaultGunAnimationStateMachine）：
 * - 转管系统：连射加速（spin_fire）→ 停火减速（spin_low → spin），独立 SPIN_TRACK。
 * - 过热系统：连射时长（holdTime）累积 → over_heat 冒烟 + 转速恢复，独立 OVER_HEAT_TRACK。
 * - 射击使用独立 GUN_KICK 轨道行（多轨道叠加，不抢占主轨道）+ popShellFrom 抛壳。
 * - 换弹不分空/满，均播 "reload"（该枪 Lua 的 runReloadAnimation 两个分支相同）。
 * - 移动混合：run_start/run/run_end/run_hold + 四向 walk + walk_aiming + 空中稳定 + walkDist 脚步锚点。
 * - 空挂：static_bolt_caught。
 */
public class SweetbusinessGunAnimationStateMachine extends AnimationStateMachine<GunAnimationStateContext> {
    // 轨道行（Lua: TRACK_LINE）
    private static final int BASE_TRACK_LINE = 0;
    private static final int BOLT_CAUGHT_TRACK_LINE = 1;
    private static final int MAIN_TRACK_LINE = 2;
    private static final int GUN_KICK_TRACK_LINE = 3;
    private static final int MOVEMENT_TRACK_LINE = 4;
    private static final int OVER_HEAT_TRACK_LINE = 5;
    private static final int SPIN_TRACK_LINE = 6;
    // 轨道（Lua: TRACK）
    private static final int BASE_TRACK = 1;
    private static final int BOLT_CAUGHT_TRACK = 2;
    private static final int MAIN_TRACK = 3;
    private static final int GUN_KICK_TRACK = 4;
    private static final int MOVEMENT_TRACK = 5;
    private static final int OVER_HEAT_TRACK = 6;
    private static final int SPIN_TRACK = 7;

    private static final String INPUT_BOLT_NORMAL = "bolt_normal";
    private static final int STATIC_TRACK_LINE = BASE_TRACK_LINE;
    private static final long OVER_HEAT_HOLD_TIME = 230000L;

    /** Lua over_heat_states.holdTime：连射时长累积（跨状态保留）。 */
    private static long holdTime = 0L;

    private final BaseTrackState baseTrackState = new BaseTrackState();
    private final BoltCaughtNormalState boltCaughtNormalState = new BoltCaughtNormalState();
    private final BoltCaughtState boltCaughtState = new BoltCaughtState();
    private final OverHeatNormalState overHeatNormalState = new OverHeatNormalState();
    private final OverHeatState overHeatState = new OverHeatState();
    private final SpinNormalState spinNormalState = new SpinNormalState();
    private final SpinFireState spinFireState = new SpinFireState();
    private final MainTrackStartState mainTrackStartState = new MainTrackStartState();
    private final MainTrackIdleState mainTrackIdleState = new MainTrackIdleState();
    private final MainTrackReloadState mainTrackReloadState = new MainTrackReloadState();
    private final MainTrackInspectState mainTrackInspectState = new MainTrackInspectState();
    private final MainTrackFinalState mainTrackFinalState = new MainTrackFinalState();
    private final GunKickState gunKickState = new GunKickState();
    private final MovementIdleState movementIdleState = new MovementIdleState();
    private final MovementRunState movementRunState = new MovementRunState();
    private final MovementWalkState movementWalkState = new MovementWalkState();

    public SweetbusinessGunAnimationStateMachine(AnimationController controller) {
        super(controller);
        // Lua initialize 初始状态含 spin_normal（转管待机——sweetbusiness 特有轨道行状态）
        this.setStatesSupplier(() -> List.of(
            this.baseTrackState, this.boltCaughtNormalState, this.overHeatNormalState,
            this.spinNormalState,
            this.mainTrackStartState, this.gunKickState, this.movementIdleState));
    }

    /** 对应 Lua initialize：分配 7 个轨道行/轨道容量（容量 = 该行最大轨道 index + 1）。 */
    @Override
    public void initialize() {
        if (this.context != null) {
            this.context.ensureTrackLineSize(7);
            this.context.ensureTracksAmount(BASE_TRACK_LINE, 2);
            this.context.ensureTracksAmount(BOLT_CAUGHT_TRACK_LINE, 3);
            this.context.ensureTracksAmount(MAIN_TRACK_LINE, 4);
            this.context.ensureTracksAmount(GUN_KICK_TRACK_LINE, 5);
            this.context.ensureTracksAmount(MOVEMENT_TRACK_LINE, 6);
            this.context.ensureTracksAmount(OVER_HEAT_TRACK_LINE, 7);
            this.context.ensureTracksAmount(SPIN_TRACK_LINE, 8);
        }
        super.initialize();
    }

    /** Lua: runReloadAnimation（该枪两个分支相同，均播 "reload"；播在主轨道）。 */
    private void runReloadAnimation(GunAnimationStateContext context) {
        context.runAnimation("reload", context.getTrack(MAIN_TRACK_LINE, MAIN_TRACK), false,
            ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
    }

    /**
     * 重置相机骨骼旋转：camera 动画（换弹/拔枪）被 PLAY_ONCE_STOP 提前停止时，
     * rotationQuaternion 会残留在动画中途的非零值，CameraSetupEvent 每帧叠加到世界相机
     * → 摄像机在 iron_view 定位基础上被永久偏转（位置不对/画面抖动）。
     * 动画状态退出时归零。
     */

    /** 换弹总时长（客户端 gunData reloadTicks；无数据默认 2s）。 */
    private static long reloadTotalMs(GunAnimationStateContext context) {
        var stack = context.getCurrentGunItem();
        if (stack == null) {
            return 2000L;
        }
        int authoritative = stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_RELOAD_DURATION.get(), 0);
        if (authoritative > 0) return authoritative * 50L;

        int ticks = com.atlanticpho.destiny2mod.item.GunDataAccess.reloadTicks(stack);
        return ticks > 0 ? ticks * 50L : 2000L;
    }

    /** Lua: isNoAmmo。 */
    private static boolean isNoAmmo(GunAnimationStateContext context) {
        return context.hasBulletInBarrel() ? context.getAmmoCount() <= 0 : context.getAmmoCount() == 0;
    }

    // ==================== BaseTrack ====================
    private class BaseTrackState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("static_idle", context.getTrack(BASE_TRACK_LINE, BASE_TRACK), false,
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
            // 与参考 Lua bolt_caught_states.normal.entry 一致：什么都不做，直接进状态。
            // 此前这里额外在 BOLT_CAUGHT 轨道上循环播放 static_idle，多余且有害：见 OverHeatNormalState 注释。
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

    private class BoltCaughtState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (!isNoAmmo(context)) {
                context.trigger(INPUT_BOLT_NORMAL);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("static_bolt_caught", context.getTrack(BOLT_CAUGHT_TRACK_LINE, BOLT_CAUGHT_TRACK), false,
                ObjectAnimation.PlayType.LOOP.ordinal(), 0.0f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_BOLT_NORMAL)) {
                context.stopAnimation(context.getTrack(BOLT_CAUGHT_TRACK_LINE, BOLT_CAUGHT_TRACK));
                return boltCaughtNormalState;
            }
            return null;
        }
    }

    // ==================== OverHeat（过热） ====================
    private class OverHeatNormalState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (context.isOverHeat()) {
                context.trigger(INPUT_OVER_HEAT);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            // 与参考 Lua over_heat_states 一致：静态位姿只由 base_track_state 在 BASE 轨道(1)播放。
            //
            // 此前这里在 OVER_HEAT 轨道(26)上重复播放 static_idle，是换弹动画失效的根因：
            // track 索引 BASE(1) < BOLT_CAUGHT(4) < MAIN(8) < ... < OVER_HEAT(26)，
            // AnimationController 按轨道升序更新，而 static_idle 与 reload 都带 blending=false（覆盖模式），
            // 且两者共有 root / righthand / lefthand / righthand_pos 四个节点，
            // 于是后更新的 static_idle 把 reload 写进这些节点的位移/旋转全冲掉 ——
            // 表现就是换弹时只有 reload 独有的节点（constraint / grip / basket / mag2）在动。
            // 转管待机由独立的 SpinNormalState 负责，此处无需播放任何动画。
            this.update(context);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_OVER_HEAT)) {
                return overHeatState;
            }
            return null;
        }
    }

    private class OverHeatState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (!context.isOverHeat()) {
                context.trigger(INPUT_STOP_SHOOT);
                return;
            }
            // Lua: holdTime 累积，转速逐步恢复
            holdTime = Math.min(holdTime + 600000L / 20, OVER_HEAT_HOLD_TIME);
            if (holdTime >= OVER_HEAT_HOLD_TIME) {
                context.runAnimation("spin_low", context.getTrack(SPIN_TRACK_LINE, SPIN_TRACK), true,
                    ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.2f);
            } else {
                context.runAnimation("hold", context.getTrack(SPIN_TRACK_LINE, SPIN_TRACK), true,
                    ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.2f);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("over_heat", context.getTrack(OVER_HEAT_TRACK_LINE, OVER_HEAT_TRACK), false,
                ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
            // 参考 Lua：runAnimation("static_over_heating", getTrack(BLENDING_TRACK_LINE, OVER_HEATING_TRACK), true, LOOP, 0)
            context.runAnimation("static_over_heating", context.getTrack(SPIN_TRACK_LINE, SPIN_TRACK), true,
                ObjectAnimation.PlayType.LOOP.ordinal(), 0.0f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            holdTime = 0L;
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_STOP_SHOOT)) {
                return overHeatNormalState;
            }
            return null;
        }
    }

    // ==================== Spin（转管） ====================
    private class SpinNormalState implements AnimationState<GunAnimationStateContext> {
        // Lua spin_states.normal：entry/update 均为空（待机不转，等 SHOOT 输入）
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
            if (input.equals(INPUT_SHOOT)) {
                return spinFireState;
            }
            return null;
        }
    }

    private class SpinFireState implements AnimationState<GunAnimationStateContext> {
        private float spinProgress = 0f;
        /** 连射加速（与服务端同步的客户端估算）：连射 spin_up.time 秒后从起步射速线性升满。 */
        private long spinupMs = 0L;
        private long prevShootTs = -1L;
        private long baseIntervalMs = 0L;
        private long targetIntervalMs = 0L;
        private long spinupTimeMs = 3000L;

        /** 从 gunData.spin_up 读取参数（与服务端同源）；无 spin_up 回退 GUN_STATS 恒定间隔。 */
        private void loadSpinUpParams(GunAnimationStateContext context) {
            net.minecraft.world.item.ItemStack stack = context.getCurrentGunItem();
            baseIntervalMs = 250L;
            targetIntervalMs = 250L;
            spinupTimeMs = 3000L;
            if (stack != null) {
                var iGun = com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                if (iGun != null) {
                    var indexOpt = com.atlanticpho.destiny2mod.api.TimelessAPI.getClientGunIndex(iGun.getGunId(stack));
                    if (indexOpt.isPresent() && indexOpt.get().getGunData().getSpinUp() != null) {
                        var d = indexOpt.get().getGunData();
                        var su = d.getSpinUp();
                        baseIntervalMs = Math.max(1L, 60000L / Math.max(1, su.getBaseRpm()));
                        targetIntervalMs = Math.max(1L, 60000L / Math.max(1, d.getRoundsPerMinute()));
                        spinupTimeMs = Math.max(1L, (long) (su.getTime() * 1000f));
                        return;
                    }
                }
                int fireRateTicks = com.atlanticpho.destiny2mod.item.GunDataAccess.fireRateTicks(stack);
                if (fireRateTicks > 0) {
                    baseIntervalMs = fireRateTicks * 50L;
                    targetIntervalMs = baseIntervalMs;
                }
            }
        }

        /** 基础射击间隔（ms）。 */
        private long baseInterval(GunAnimationStateContext context) {
            return baseIntervalMs;
        }

        /** 当前有效射击间隔（随连射时长从 base 插值到满速）。 */
        private long effectiveInterval(GunAnimationStateContext context) {
            return baseIntervalMs + (targetIntervalMs - baseIntervalMs) * Math.min(spinupMs, spinupTimeMs) / spinupTimeMs;
        }

        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(SPIN_TRACK_LINE, SPIN_TRACK);
            // 按射击间隔累积连射时长（与服务端同公式）
            long lastShoot = context.getLastShootTimestamp();
            if (lastShoot > 0 && lastShoot != prevShootTs) {
                if (prevShootTs > 0 && lastShoot - prevShootTs <= baseInterval(context) * 2) {
                    spinupMs = Math.min(spinupMs + (lastShoot - prevShootTs), 3000L);
                } else {
                    spinupMs = 0L;
                }
                prevShootTs = lastShoot;
            }
            long interval = effectiveInterval(context);
            // 停射判定：窗口固定按基础间隔（不随加速缩小），避免满速时偶发帧波动误停 spin
            long stopWindow = baseInterval(context) + 200L;
            if (context.getCurrentTimestamp() - lastShoot > stopWindow) {
                spinProgress = 0f;
                context.trigger(INPUT_STOP_SHOOT);
                return;
            }
            // 归一化循环推进：spin 素材 540°/s；10 管 → 每发 36°；倍速 = 36000/(interval*540)
            float speedMult = 36000.0f / (interval * 540.0f);
            long now = System.currentTimeMillis();
            float dt = Math.min((now - (lastSpinUpdate == 0L ? now : lastSpinUpdate)) / 1000f, 0.1f);
            lastSpinUpdate = now;
            spinProgress = (spinProgress + dt * speedMult) % 1.0f;
            context.setAnimationProgress(track, spinProgress, true);
        }

        private long lastSpinUpdate = 0L;

        @Override
        public void entryAction(GunAnimationStateContext context) {
            spinProgress = 0f;
            lastSpinUpdate = 0L;
            spinupMs = 0L;
            prevShootTs = -1L;
            loadSpinUpParams(context);
            // 必须 LOOP：PLAY_ONCE_HOLD 播完 1s 后 hold() 会清 running/pausing，
            // setAnimationProgress 的进度钉制将被静默丢弃 → 枪管冻结在末帧。
            context.runAnimation("spin", context.getTrack(SPIN_TRACK_LINE, SPIN_TRACK), true,
                ObjectAnimation.PlayType.LOOP.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            spinProgress = 0f;
            lastSpinUpdate = 0L;
            spinupMs = 0L;
            prevShootTs = -1L;
            context.stopAnimation(context.getTrack(SPIN_TRACK_LINE, SPIN_TRACK));
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_STOP_SHOOT)) {
                return spinNormalState;
            }
            return null;
        }
    }

    // ==================== MainTrack ====================
    private class MainTrackStartState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            // 参考 Lua 的 main_track_states 只有 start.transition，没有 start.update —— 此处应为空。
            // 原实现 `isStopped(MAIN) && isHolding(MAIN)` 永假：
            // isStopped 判定 progressNs == maxEnd*1e9+2，isHolding 判定 == maxEnd*1e9+1，二者互斥。
            // start → idle 由 transition(INPUT_DRAW) 负责（见下）。
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("draw", context.getTrack(MAIN_TRACK_LINE, MAIN_TRACK), false,
                ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.resetCameraRotation();
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_IDLE)) {
                return mainTrackIdleState;
            }
            if (input.equals(INPUT_PUT_AWAY)) {
                return mainTrackFinalState;
            }
            if (input.equals(INPUT_RELOAD)) {
                return mainTrackReloadState;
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
            // 参考 Lua 中 main_track_states 只有 idle.transition，没有 idle.entry —— 此处应为空。
            // 此前在这里于 MAIN 轨道(8) 上以覆盖模式(blending=false)循环播放默认的 idle
            // （TACZ 默认动画，只含 root、长 7.267s），导致一旦进入本状态（如换弹结束后触发 INPUT_IDLE），
            // root.offset 就被 idle 的值覆盖，static_idle 的基础位移丢失。
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_PUT_AWAY)) {
                return mainTrackFinalState;
            }
            if (input.equals(INPUT_RELOAD)) {
                return mainTrackReloadState;
            }
            if (input.equals(INPUT_SHOOT)) {
                // 镜像服务端：服务端在收到 shoot 且弹药空时自动换弹 → 客户端同步进入换弹动画
                if (isNoAmmo(context)) {
                    return mainTrackReloadState;
                }
                // 参考 Lua 原文注释：「这里不播放射击动画是因为射击动画应该在 gun_kick 状态里播」。
                // 此前这里额外在 GUN_KICK 轨道上跑了一次 shoot，与 GunKickState 重复：
                // MainTrackIdleState 在首次换弹后才成为当前状态，此后每次开火都会叠加两份 shoot，
                // 表现为后坐位移/镜头微动被放大（blend=true 叠加语义下直接翻倍）。
                // 转管机枪弹链供弹，不抛壳（popShellFrom 不调用）。
                return mainTrackIdleState;
            }
            if (input.equals(INPUT_BOLT)) {
                context.runAnimation("bolt", context.getTrack(MAIN_TRACK_LINE, MAIN_TRACK), false,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            if (input.equals(INPUT_INSPECT)) {
                return mainTrackInspectState;
            }
            if (input.equals(INPUT_BAYONET_MUZZLE) || input.equals(INPUT_BAYONET_STOCK) || input.equals(INPUT_BAYONET_PUSH)) {
                context.runAnimation(input, context.getTrack(MAIN_TRACK_LINE, MAIN_TRACK), false,
                    ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            return null;
        }
    }

    /** 换弹状态：动画进度归一化跟随换弹时长（reload 动画匹配换弹速度）；播完/完成回 idle；SHOOT/PUT_AWAY 打断。 */
    private class MainTrackReloadState implements AnimationState<GunAnimationStateContext> {
        private long entryTime = 0L;

        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(MAIN_TRACK_LINE, MAIN_TRACK);
            long total = reloadTotalMs(context);
            long elapsed = System.currentTimeMillis() - entryTime;
            if (elapsed >= total) {
                // 用专用退出信号，不要用 INPUT_IDLE —— 后者由 GunAnimationStateMachineDriver
                // 按玩家移动状态每 tick 触发，若在此监听会导致玩家一站住就中断换弹动画。
                context.trigger(INPUT_RELOAD_RETREAT);
                return;
            }
            // 归一化进度 = 已用时/总时长（动画进度严格跟随换弹速度）
            // 注意：这里不能每帧 runAnimation——每次调用都会创建 transition，
            // ObjectAnimationChannel.update 在 transitioning 期间被跳过（if (!this.transitioning)），
            // 导致 reload 动画的所有 channel（root/手部位移、camera 旋转）永不生效。
            // entryAction 已播放一次，update 只需钉进度。
            float progress = Math.min(1.0f, elapsed / (float) total);
            context.setAnimationProgress(track, progress, true);
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            this.entryTime = System.currentTimeMillis();
            runReloadAnimation(context);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.resetCameraRotation();
            this.entryTime = 0L;
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            // 换弹结束时由 update 触发 INPUT_RELOAD_RETREAT；不监听 INPUT_IDLE（那是移动信号）
            if (input.equals(INPUT_RELOAD_RETREAT)) {
                return mainTrackIdleState;
            }
            if (input.equals(INPUT_SHOOT)) {
                // 打空自动换弹期间，客户端仍会持续发 shoot 触发（背包有弹 → canShoot=true），
                // 弹药未恢复前不得打断换弹动画，否则动画每 50ms 被重置回过渡起点（视觉上"没有动画"）。
                return isNoAmmo(context) ? null : mainTrackIdleState;
            }
            if (input.equals(INPUT_PUT_AWAY)) {
                return mainTrackFinalState;
            }
            return null;
        }
    }

    private class MainTrackInspectState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            // 参考 Lua：if (context:isStopped(getTrack(STATIC_TRACK_LINE, MAIN_TRACK)))
            //           then context:trigger(INPUT_INSPECT_RETREAT) end
            // 只判 isStopped 单条件。原实现多加了一个 `&& isHolding(...)`，
            // 但 isStopped(maxEnd*1e9+2) 与 isHolding(maxEnd*1e9+1) 互斥，条件永假 → 检视态退不出去。
            if (context.isStopped(context.getTrack(MAIN_TRACK_LINE, MAIN_TRACK))) {
                context.trigger(INPUT_INSPECT_RETREAT);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.setShouldHideCrossHair(true);
            context.runAnimation("inspect", context.getTrack(MAIN_TRACK_LINE, MAIN_TRACK), false,
                ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.setShouldHideCrossHair(false);
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            // 检视播完由 update 触发 INPUT_INSPECT_RETREAT；不监听 INPUT_IDLE（那是移动信号）
            if (input.equals(INPUT_INSPECT_RETREAT)) {
                return mainTrackIdleState;
            }
            if (input.equals(INPUT_SHOOT)) {
                return mainTrackIdleState;
            }
            if (input.equals(INPUT_PUT_AWAY)) {
                return mainTrackFinalState;
            }
            if (input.equals(INPUT_RELOAD)) {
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
            context.runAnimation("put_away", context.getTrack(MAIN_TRACK_LINE, MAIN_TRACK), false,
                ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.resetCameraRotation();
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_DRAW)) {
                mainTrackStartState.entryAction(context);
                return mainTrackIdleState;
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
            if (input.equals(INPUT_SHOOT) && !isNoAmmo(context)) {
                // 转管机枪弹链供弹，不抛壳
                int track = context.findIdleTrack(GUN_KICK_TRACK_LINE, true);
                context.runAnimation("shoot", track, true,
                    ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.2f);
            }
            return null;
        }
    }

    // ==================== Movement（移动混合） ====================
    // 模式位，对应参考 Lua 的 movement_track_states.run.mode / walk.mode
    private int runMode = -1;
    private int walkMode = -1;
    /** 射击打断移动动画：跳过 run_end/walk 退场动画，直接回 static_idle 混合射击。 */
    private boolean suppressMovementExit = false;

    private class MovementIdleState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            // 参考 Lua movement_track_states.idle.update：
            // 实时检测轨道是否空闲（用 'or' 不是 'and'），空闲则循环播放 idle。
            // 放在 update 而非 entry，是为了从 run/walk 退回后能重新接管轨道。
            // 射击冷却期间不重播 idle：移动轨道保持空 → 枪回 static_idle 基础位姿混合射击动画。
            int track = context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK);
            if ((context.isStopped(track) || context.isHolding(track)) && context.getShootCoolDown() <= 0) {
                // blending 必须为 true（叠加）：MOVEMENT 轨道(19) 在 BASE(1) / MAIN(8) 之后更新，
                // 若用覆盖模式，这个只含 root、长 7.267s 的默认 idle 动画会每帧把 root.offset 冲掉 ——
                // 既抹掉 static_idle 的基础位移，也抹掉 reload 对 root 的动画。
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
            if (input.equals(INPUT_SHOOT)) {
                context.stopAnimation(context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK));
                return movementIdleState;
            }
            if (input.equals(INPUT_RUN)) {
                return movementRunState;
            }
            if (input.equals(INPUT_WALK)) {
                return movementWalkState;
            }
            return null;
        }
    }

    private class MovementRunState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK);
            // 等 run_start 播完（轨道进入 hold）再循环播放 run，故 entry 用 PLAY_ONCE_HOLD
            if (context.isHolding(track)) {
                context.runAnimation("run", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.2f);
                runMode = 0;
                context.anchorWalkDist();
            }
            if (runMode != -1) {
                if (!context.isOnGround()) {
                    // 腾空：切 run_hold 稳住枪身
                    if (runMode != 1) {
                        runMode = 1;
                        context.runAnimation("run_hold", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.6f);
                    }
                } else {
                    if (runMode != 0) {
                        runMode = 0;
                        context.runAnimation("run", track, true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.2f);
                    }
                    // 按 walkDist 对齐脚步
                    context.setAnimationProgress(track, (context.getWalkDist() % 2.0f) / 2.0f, true);
                }
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            runMode = -1;
            context.runAnimation("run_start", context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK), true,
                ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            // 射击打断：跳过 run_end，直接清轨道回 static_idle
            if (!suppressMovementExit) {
                context.runAnimation("run_end", context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK), true,
                    ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.3f);
            }
            suppressMovementExit = false;
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_SHOOT)) {
                suppressMovementExit = true;
                context.stopAnimation(context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK));
                return movementIdleState;
            }
            if (input.equals(INPUT_IDLE)) {
                return movementIdleState;
            }
            if (input.equals(INPUT_WALK)) {
                return movementWalkState;
            }
            return null;
        }
    }

    private class MovementWalkState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK);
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
            // 手动播一次 idle 以打断 walk 的循环；射击打断时跳过，直接清轨道回 static_idle
            if (!suppressMovementExit) {
                context.runAnimation("idle", context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK), true,
                    ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.4f);
            }
            suppressMovementExit = false;
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_SHOOT)) {
                suppressMovementExit = true;
                context.stopAnimation(context.getTrack(MOVEMENT_TRACK_LINE, MOVEMENT_TRACK));
                return movementIdleState;
            }
            if (input.equals(INPUT_RUN)) {
                return movementRunState;
            }
            if (input.equals(INPUT_IDLE)) {
                return movementIdleState;
            }
            return null;
        }
    }
}

