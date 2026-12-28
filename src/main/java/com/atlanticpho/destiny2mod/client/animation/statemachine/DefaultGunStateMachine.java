package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation.PlayType;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner;
import java.util.Map;

/**
 * 默认枪械动画状态机（对齐 TACZ 状态机行为）：
 *   IDLE       → static_idle (LOOP)
 *   SHOOT      → shoot (PLAY_ONCE_STOP)，播完回 IDLE
 *   RELOAD     → reload (PLAY_ONCE_STOP)，播完回 IDLE
 *   INSPECT    → inspect (PLAY_ONCE_STOP)，播完回 IDLE
 *   DRAW       → draw (PLAY_ONCE_STOP)
 *   PUT_AWAY   → put_away (PLAY_ONCE_STOP)
 *   BOLT       → bolt (PLAY_ONCE_STOP)，播完回 IDLE
 *   FIRE_SELECT→ fire_select (PLAY_ONCE_STOP)，播完回 IDLE
 * 动画不存在时跳过（AnimationController.runAnimation 对缺失 prototype 安全返回）。
 * 子类覆盖 onEnterState/onUpdate 可实现命运 2 特殊机制。
 */
public class DefaultGunStateMachine extends AbstractGunStateMachine {
    public static final String SHOOT = "shoot";
    public static final String RELOAD = "reload";
    public static final String INSPECT = "inspect";
    public static final String DRAW = "draw";
    public static final String PUT_AWAY = "put_away";
    public static final String BOLT = "bolt";
    public static final String FIRE_SELECT = "fire_select";

    private static final Map<String, String> STATE_ANIMATION = Map.of(
        IDLE, "static_idle",
        SHOOT, "shoot",
        RELOAD, "reload",
        INSPECT, "inspect",
        DRAW, "draw",
        PUT_AWAY, "put_away",
        BOLT, "bolt",
        FIRE_SELECT, "fire_select"
    );

    public DefaultGunStateMachine() {
        // IDLE 的转移表
        Map<GunAnimationEvent, String> idle = new java.util.HashMap<>();
        idle.put(GunAnimationEvent.SHOOT, SHOOT);
        idle.put(GunAnimationEvent.RELOAD_START, RELOAD);
        idle.put(GunAnimationEvent.INSPECT, INSPECT);
        idle.put(GunAnimationEvent.DRAW, DRAW);
        idle.put(GunAnimationEvent.PUT_AWAY, PUT_AWAY);
        idle.put(GunAnimationEvent.BOLT, BOLT);
        idle.put(GunAnimationEvent.FIRE_SELECT, FIRE_SELECT);
        this.transitions.put(IDLE, idle);

        Map<GunAnimationEvent, String> shoot = new java.util.HashMap<>();
        shoot.put(GunAnimationEvent.RELOAD_START, RELOAD);
        shoot.put(GunAnimationEvent.INSPECT, INSPECT);
        shoot.put(GunAnimationEvent.DRAW, DRAW);
        shoot.put(GunAnimationEvent.PUT_AWAY, PUT_AWAY);
        this.transitions.put(SHOOT, shoot);

        Map<GunAnimationEvent, String> reload = new java.util.HashMap<>();
        reload.put(GunAnimationEvent.RELOAD_END, IDLE);
        reload.put(GunAnimationEvent.PUT_AWAY, PUT_AWAY);
        this.transitions.put(RELOAD, reload);

        Map<GunAnimationEvent, String> inspect = new java.util.HashMap<>();
        inspect.put(GunAnimationEvent.INSPECT_END, IDLE);
        inspect.put(GunAnimationEvent.PUT_AWAY, PUT_AWAY);
        this.transitions.put(INSPECT, inspect);

        Map<GunAnimationEvent, String> draw = new java.util.HashMap<>();
        this.transitions.put(DRAW, draw);
        Map<GunAnimationEvent, String> putAway = new java.util.HashMap<>();
        this.transitions.put(PUT_AWAY, putAway);
        Map<GunAnimationEvent, String> bolt = new java.util.HashMap<>();
        this.transitions.put(BOLT, bolt);
        Map<GunAnimationEvent, String> fireSelect = new java.util.HashMap<>();
        this.transitions.put(FIRE_SELECT, fireSelect);
    }

    @Override
    protected void onEnterState(String state) {
        String animation = STATE_ANIMATION.get(state);
        if (animation == null || this.controller == null) {
            return;
        }
        boolean loop = state.equals(IDLE);
        PlayType playType = loop ? PlayType.LOOP : PlayType.PLAY_ONCE_STOP;
        if (this.controller.containPrototype(animation)) {
            this.controller.runAnimation(0, animation, playType, 0.1f);
        }
    }

    @Override
    protected void onUpdate() {
        // 一次性动画播完自动回 IDLE（static_idle 循环播放不触发）
        ObjectAnimationRunner runner = this.controller == null ? null : this.controller.getAnimation(0);
        if (runner != null && runner.isStopped() && !IDLE.equals(this.currentState)) {
            this.transition(IDLE);
        }
    }
}
