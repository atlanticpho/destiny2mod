package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationState;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import java.util.List;

/**
 * 与 TACZ 数据包 assets/tacz/scripts/default_state_machine.lua 逻辑逐字一致（Lua → Java 翻译）。
 * 轨道行/轨道/状态/输入与 Lua 脚本完全对应；GunAnimationConstant 提供全局输入常量。
 * 不依赖 Lua 引擎，状态行为与转换规则均为 Java 实现。
 */
public class DefaultGunAnimationStateMachine extends AnimationStateMachine<GunAnimationStateContext> {
    /** 轨道行 */
    private static final int STATIC_TRACK_LINE = 0;
    private static final int GUN_KICK_TRACK_LINE = 1;
    private static final int BLENDING_TRACK_LINE = 2;
    /** 静态轨道（主轨道行） */
    private static final int BASE_TRACK = 0;
    private static final int BOLT_CAUGHT_TRACK = 1;
    private static final int SAFETY_TRACK = 2;
    private static final int ADS_TRACK = 3;
    private static final int MAIN_TRACK = 4;
    /** 混合轨道 */
    private static final int MOVEMENT_TRACK = 0;
    private static final int OVER_HEAT_TRACK = 1;
    private static final int OVER_HEATING_TRACK = 2;
    private static final int LOOP_TRACK = 3;
    /** 内部输入 */
    private static final String INPUT_BOLT_CAUGHT = "bolt_caught";
    private static final String INPUT_BOLT_NORMAL = "bolt_normal";
    private static final String INPUT_OVER_HEAT = "over_heat";
    private static final String INPUT_COOLING_HEAT = "cooling_heat";
    private static final String INPUT_INSPECT_RETREAT = "inspect_retreat";

    private final BaseTrackState baseTrackState = new BaseTrackState();
    private final BoltCaughtNormalState boltCaughtNormalState = new BoltCaughtNormalState();
    private final BoltCaughtState boltCaughtState = new BoltCaughtState();
    private final OverHeatNormalState overHeatNormalState = new OverHeatNormalState();
    private final OverHeatState overHeatState = new OverHeatState();
    private final MainTrackStartState mainTrackStartState = new MainTrackStartState();
    private final MainTrackIdleState mainTrackIdleState = new MainTrackIdleState();
    private final MainTrackInspectState mainTrackInspectState = new MainTrackInspectState();
    private final MainTrackFinalState mainTrackFinalState = new MainTrackFinalState();
    private final GunKickState gunKickState = new GunKickState();
    private final MovementIdleState movementIdleState = new MovementIdleState();
    private final MovementRunState movementRunState = new MovementRunState();
    private final MovementWalkState movementWalkState = new MovementWalkState();

    private int bayonetCounter = 0;
    private int runMode = -1;
    private int walkMode = -1;

    public DefaultGunAnimationStateMachine(AnimationController controller) {
        super(controller);
        this.setStatesSupplier(() -> List.of(this.baseTrackState, this.boltCaughtNormalState, this.overHeatNormalState, this.mainTrackStartState, this.gunKickState, this.movementIdleState));
    }

    /** 对应 Lua initialize：分配轨道行/轨道容量并复位模式标志。 */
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

    private static boolean isNoAmmo(GunAnimationStateContext context) {
        return !context.hasBulletInBarrel() && context.getAmmoCount() <= 0;
    }

    private static void runPutAwayAnimation(GunAnimationStateContext context) {
        float putAwayTime = context.getPutAwayTime();
        int track = context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK);
        context.runAnimation("put_away", track, false, ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), putAwayTime * 0.75f);
        context.setAnimationProgress(track, 1.0f, true);
        context.adjustAnimationProgress(track, -putAwayTime, false);
    }

    private void runReloadAnimation(GunAnimationStateContext context) {
        int track = context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK);
        String name = isNoAmmo(context) ? "reload_empty" : "reload_tactical";
        // 回退：自定义枪包（如 sweetbusiness）只提供通用 "reload" 动画时使用之，
        // 否则动画缺失导致换弹状态无法推进（卡换弹、无法射击）
        if (!this.getAnimationController().containPrototype(name)
            && this.getAnimationController().containPrototype("reload")) {
            name = "reload";
        }
        context.runAnimation(name, track, false, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
    }

    private static void runInspectAnimation(GunAnimationStateContext context) {
        int track = context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK);
        if (isNoAmmo(context)) {
            context.runAnimation("inspect_empty", track, false, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
        } else {
            context.runAnimation("inspect", track, false, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
        }
    }

    /** 基础轨道：循环播放 static_idle。 */
    private class BaseTrackState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("static_idle", context.getTrack(STATIC_TRACK_LINE, BASE_TRACK), false, ObjectAnimation.PlayType.LOOP.ordinal(), 0.0f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            return null;
        }
    }

    /** 不空挂（normal）。 */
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

    /** 空挂（bolt_caught）。 */
    private class BoltCaughtState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (!isNoAmmo(context)) {
                context.trigger(INPUT_BOLT_NORMAL);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("static_bolt_caught", context.getTrack(STATIC_TRACK_LINE, BOLT_CAUGHT_TRACK), false, ObjectAnimation.PlayType.LOOP.ordinal(), 0.0f);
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

    /** 不过热（normal）。 */
    private class OverHeatNormalState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (context.isOverHeat()) {
                context.trigger(INPUT_OVER_HEAT);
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
            if (input.equals(INPUT_OVER_HEAT)) {
                return overHeatState;
            }
            return null;
        }
    }

    /** 过热（over_heat）。 */
    private class OverHeatState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (!context.isOverHeat()) {
                context.trigger(INPUT_COOLING_HEAT);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.runAnimation("over_heat", context.getTrack(BLENDING_TRACK_LINE, OVER_HEAT_TRACK), true, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
            context.runAnimation("static_over_heating", context.getTrack(BLENDING_TRACK_LINE, OVER_HEATING_TRACK), true, ObjectAnimation.PlayType.LOOP.ordinal(), 0.0f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_COOLING_HEAT)) {
                context.stopAnimation(context.getTrack(BLENDING_TRACK_LINE, OVER_HEATING_TRACK));
                return overHeatNormalState;
            }
            return null;
        }
    }

    /** 主轨道：起始（掏枪）。 */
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
                context.runAnimation("draw", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.0f);
                return mainTrackIdleState;
            }
            return null;
        }
    }

    /** 主轨道：闲置。 */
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
                runPutAwayAnimation(context);
                return mainTrackFinalState;
            }
            if (input.equals(GunAnimationConstant.INPUT_RELOAD)) {
                runReloadAnimation(context);
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_SHOOT)) {
                context.popShellFrom(0);
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_BOLT)) {
                context.runAnimation("bolt", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_INSPECT)) {
                runInspectAnimation(context);
                return mainTrackInspectState;
            }
            if (input.equals(GunAnimationConstant.INPUT_BAYONET_MUZZLE)) {
                int counter = bayonetCounter;
                String animationName = "melee_bayonet_" + (counter + 1);
                bayonetCounter = (counter + 1) % 3;
                context.runAnimation(animationName, context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_BAYONET_STOCK)) {
                context.runAnimation("melee_stock", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_BAYONET_PUSH)) {
                context.runAnimation("melee_push", context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.2f);
                return mainTrackIdleState;
            }
            return null;
        }
    }

    /** 主轨道：检视（隐藏准心，可被射击打断）。 */
    private class MainTrackInspectState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            if (context.isStopped(context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK))) {
                context.trigger(INPUT_INSPECT_RETREAT);
            }
        }

        @Override
        public void entryAction(GunAnimationStateContext context) {
            context.setShouldHideCrossHair(true);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.setShouldHideCrossHair(false);
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(INPUT_INSPECT_RETREAT)) {
                return mainTrackIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_SHOOT)) {
                context.stopAnimation(context.getTrack(STATIC_TRACK_LINE, MAIN_TRACK));
                context.popShellFrom(0);
                return mainTrackIdleState;
            }
            return mainTrackIdleState.transition(context, input);
        }
    }

    /** 主轨道：最终态（丢枪后）。 */
    private class MainTrackFinalState implements AnimationState<GunAnimationStateContext> {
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
                return mainTrackStartState.transition(context, input);
            }
            return null;
        }
    }

    /** 射击轨道：播放 gun kick 动画。 */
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
                int track = context.findIdleTrack(GUN_KICK_TRACK_LINE, false);
                context.runAnimation("shoot", track, true, ObjectAnimation.PlayType.PLAY_ONCE_STOP.ordinal(), 0.0f);
            }
            return null;
        }
    }

    /** 移动轨道：静止。 */
    private class MovementIdleState implements AnimationState<GunAnimationStateContext> {
        @Override
        public void update(GunAnimationStateContext context) {
            int track = context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK);
            if (context.isStopped(track) || context.isHolding(track)) {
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
            if (input.equals(GunAnimationConstant.INPUT_RUN)) {
                return movementRunState;
            }
            if (input.equals(GunAnimationConstant.INPUT_WALK)) {
                return movementWalkState;
            }
            return null;
        }
    }

    /** 移动轨道：奔跑。 */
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
            context.runAnimation("run_start", context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK), true, ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.2f);
        }

        @Override
        public void exitAction(GunAnimationStateContext context) {
            context.runAnimation("run_end", context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK), true, ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.3f);
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
            if (input.equals(GunAnimationConstant.INPUT_IDLE)) {
                return movementIdleState;
            }
            if (input.equals(GunAnimationConstant.INPUT_WALK)) {
                return movementWalkState;
            }
            return null;
        }
    }

    /** 移动轨道：行走。 */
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
            context.runAnimation("idle", context.getTrack(BLENDING_TRACK_LINE, MOVEMENT_TRACK), true, ObjectAnimation.PlayType.PLAY_ONCE_HOLD.ordinal(), 0.4f);
        }

        @Override
        public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context, String input) {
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
